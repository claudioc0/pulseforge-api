import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnDestroy, OnInit, computed, inject, signal } from '@angular/core';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import {
  CatalogExercise,
  ExerciseSetPayload,
  MuscleGroup,
  PersonalRecordItem,
  ProblemDetailError,
  ProgressSummary,
  SaveWorkoutPayload,
  Workout
} from './core/models/workout.model';
import { WorkoutService } from './core/services/workout.service';

interface MonthMatrix {
  label: string;
  dots: { dateIso: string; active: boolean; isToday: boolean }[];
}

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent implements OnInit, OnDestroy {
  private readonly workoutService = inject(WorkoutService);
  private readonly fb = inject(FormBuilder);

  readonly workouts = signal<Workout[]>([]);
  readonly catalog = signal<CatalogExercise[]>([]);
  readonly progressSummary = signal<ProgressSummary | null>(null);

  readonly loading = signal<boolean>(true);
  readonly saving = signal<boolean>(false);
  readonly loggingSession = signal<boolean>(false);
  readonly apiError = signal<string | null>(null);
  readonly fieldErrors = signal<string[]>([]);

  // Navigation & Filter state
  readonly activeNav = signal<'workouts' | 'consistency' | 'analytics'>('workouts');
  readonly searchFilterOpen = signal<boolean>(false);
  readonly searchQuery = signal<string>('');
  readonly selectedWorkoutId = signal<string | null>(null);

  // Catalog filter inside modal
  readonly selectedMuscleFilter = signal<MuscleGroup | 'ALL'>('ALL');
  readonly muscleGroupLabels: { key: MuscleGroup | 'ALL'; label: string }[] = [
    { key: 'ALL', label: 'Todos' },
    { key: 'CHEST', label: 'Peito' },
    { key: 'BACK', label: 'Costas' },
    { key: 'LEGS', label: 'Pernas' },
    { key: 'SHOULDERS', label: 'Ombros' },
    { key: 'ARMS', label: 'Braços' },
    { key: 'CORE', label: 'Core' }
  ];

  // Modal state
  readonly isModalOpen = signal<boolean>(false);
  readonly editingWorkoutId = signal<string | null>(null);

  // Studio Live Workout / Countdown state
  readonly liveModeActive = signal<boolean>(false);
  readonly liveSetIndex = signal<number>(0);
  readonly liveSessionSets = signal<ExerciseSetPayload[]>([]);
  readonly remainingSeconds = signal<number>(0);
  readonly timerPaused = signal<boolean>(false);
  private liveStartedAtMs = 0;
  private timerIntervalId: ReturnType<typeof setInterval> | null = null;

  // PR Celebration banner state
  readonly unlockedPRs = signal<PersonalRecordItem[]>([]);

  readonly filteredCatalog = computed(() => {
    const group = this.selectedMuscleFilter();
    const all = this.catalog();
    return group === 'ALL' ? all : all.filter((e) => e.muscleGroup === group);
  });

  readonly filteredWorkouts = computed(() => {
    const q = this.searchQuery().trim().toLowerCase();
    const list = this.workouts();
    if (!q) {
      return list;
    }
    return list.filter(
      (w) =>
        w.name.toLowerCase().includes(q) ||
        (w.description?.toLowerCase().includes(q) ?? false) ||
        w.sets.some((s) => s.exerciseName.toLowerCase().includes(q))
    );
  });

  readonly selectedWorkout = computed<Workout | null>(() => {
    const list = this.workouts();
    if (list.length === 0) {
      return null;
    }
    const id = this.selectedWorkoutId();
    return list.find((w) => w.id === id) ?? list[0];
  });

  readonly activeLiveSet = computed<ExerciseSetPayload | null>(() => {
    const sets = this.liveSessionSets();
    if (sets.length === 0) {
      return null;
    }
    const idx = Math.min(this.liveSetIndex(), sets.length - 1);
    return sets[idx] ?? null;
  });

  readonly totalWorkoutsCount = computed(() => this.workouts().length);

  readonly currentStreakDays = computed(() => this.progressSummary()?.currentStreakDays ?? 0);

  readonly lastSevenDaysVolumeKg = computed(() =>
    Math.round(this.progressSummary()?.lastSevenDaysVolumeKg ?? 0)
  );

  readonly volumeFillPercent = computed(() => {
    const pct = (this.lastSevenDaysVolumeKg() / 8000) * 100;
    return Math.min(Math.max(pct, 16), 94);
  });

  readonly topOneRepMax = computed(() => {
    const lb = this.progressSummary()?.leaderboard ?? [];
    if (lb.length > 0) {
      return {
        exerciseName: lb[0].exerciseName,
        e1rm: Math.round(lb[0].bestOneRepMaxKg)
      };
    }
    let best = { exerciseName: 'Sem histórico', e1rm: 0 };
    for (const workout of this.workouts()) {
      for (const set of workout.sets) {
        if (set.estimatedOneRepMaxKg > best.e1rm) {
          best = { exerciseName: set.exerciseName, e1rm: Math.round(set.estimatedOneRepMaxKg) };
        }
      }
    }
    return best;
  });

  readonly leaderboardEntries = computed(() => this.progressSummary()?.leaderboard ?? []);
  readonly recentSessions = computed(() => this.progressSummary()?.recentSessions ?? []);

  // Real 3-month consistency dot matrix computed from backend activeDatesLast90Days
  readonly consistencyMonths = computed<MonthMatrix[]>(() => {
    const activeSet = new Set(this.progressSummary()?.activeDatesLast90Days ?? []);
    const now = new Date();
    const todayIso = now.toISOString().slice(0, 10);
    const monthNames = ['Jan', 'Fev', 'Mar', 'Abr', 'Mai', 'Jun', 'Jul', 'Ago', 'Set', 'Out', 'Nov', 'Dez'];

    const matrices: MonthMatrix[] = [];
    for (let offset = 2; offset >= 0; offset--) {
      const refDate = new Date(Date.UTC(now.getUTCFullYear(), now.getUTCMonth() - offset, 1));
      const year = refDate.getUTCFullYear();
      const month = refDate.getUTCMonth();
      const daysInMonth = new Date(Date.UTC(year, month + 1, 0)).getUTCDate();

      const dots: { dateIso: string; active: boolean; isToday: boolean }[] = [];
      for (let day = 1; day <= Math.min(daysInMonth, 28); day++) {
        const iso = `${year}-${String(month + 1).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
        dots.push({
          dateIso: iso,
          active: activeSet.has(iso),
          isToday: iso === todayIso && activeSet.has(iso)
        });
      }
      matrices.push({
        label: monthNames[month],
        dots
      });
    }
    return matrices;
  });

  readonly workoutForm: FormGroup = this.fb.group({
    name: ['', [Validators.required, Validators.maxLength(100)]],
    description: ['', [Validators.maxLength(500)]],
    sets: this.fb.array([])
  });

  get setsArray(): FormArray<FormGroup> {
    return this.workoutForm.get('sets') as FormArray<FormGroup>;
  }

  ngOnInit(): void {
    this.refreshAllData();
  }

  ngOnDestroy(): void {
    this.clearTimer();
  }

  refreshAllData(): void {
    this.loading.set(true);
    this.apiError.set(null);

    this.workoutService.listWorkouts(0, 20).subscribe({
      next: (page) => {
        this.workouts.set(page.items);
        if (page.items.length > 0 && !this.selectedWorkoutId()) {
          this.selectedWorkoutId.set(page.items[0].id);
        }
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.apiError.set('API indisponível em localhost:8080. Aguarde a inicialização do Spring Boot.');
      }
    });

    this.workoutService.getProgressSummary().subscribe({
      next: (summary) => this.progressSummary.set(summary),
      error: () => {}
    });

    this.workoutService.listExercises().subscribe({
      next: (items) => this.catalog.set(items),
      error: () => {}
    });
  }

  selectWorkout(workout: Workout): void {
    this.stopLiveSession();
    this.selectedWorkoutId.set(workout.id);
  }

  toggleFilter(): void {
    this.searchFilterOpen.update((v) => !v);
    if (!this.searchFilterOpen()) {
      this.searchQuery.set('');
    }
  }

  onSearchInput(event: Event): void {
    const target = event.target as HTMLInputElement;
    this.searchQuery.set(target.value);
  }

  estimatedWorkoutMinutes(workout: Workout): number {
    const execSeconds = workout.sets.length * 45;
    return Math.max(1, Math.round((execSeconds + workout.totalRestSeconds) / 60));
  }

  formatSecondsClock(seconds: number): string {
    const mins = Math.floor(seconds / 60);
    const secs = (seconds % 60).toString().padStart(2, '0');
    return `${mins}:${secs}`;
  }

  estimateLiveSet1RM(set: ExerciseSetPayload): number {
    if (set.weightKg <= 0) return 0;
    if (set.repetitions === 1) return set.weightKg;
    return Math.round(set.weightKg * (1 + set.repetitions / 30) * 10) / 10;
  }

  ringDashOffset(index: number, total: number): number {
    const circumference = 138.2;
    const progress = Math.min(1, Math.max(0.25, (index + 1) / Math.max(total, 3)));
    return circumference * (1 - progress);
  }

  liveRingDashOffset(): number {
    const sets = this.liveSessionSets();
    if (sets.length === 0) {
      return 138.2;
    }
    const circumference = 138.2;
    const progress = (this.liveSetIndex() + 1) / sets.length;
    return circumference * (1 - progress);
  }

  // Live Studio Execution & Real Session Logging
  startLiveWorkout(startIndex = 0): void {
    const workout = this.selectedWorkout();
    if (!workout || workout.sets.length === 0) {
      return;
    }
    const editableSets: ExerciseSetPayload[] = workout.sets.map((s) => ({
      exerciseName: s.exerciseName,
      repetitions: s.repetitions,
      weightKg: s.weightKg,
      restSeconds: s.restSeconds
    }));
    this.liveSessionSets.set(editableSets);

    const clampedIndex = Math.min(Math.max(startIndex, 0), editableSets.length - 1);
    this.liveSetIndex.set(clampedIndex);
    this.liveStartedAtMs = Date.now();
    this.unlockedPRs.set([]);
    this.liveModeActive.set(true);
    this.beginSetCountdown(editableSets[clampedIndex].restSeconds);
  }

  startSpecificSetTimer(workout: Workout, setIndex: number, event?: Event): void {
    event?.stopPropagation();
    this.selectedWorkoutId.set(workout.id);
    this.startLiveWorkout(setIndex);
  }

  adjustLiveWeight(deltaKg: number): void {
    const idx = this.liveSetIndex();
    this.liveSessionSets.update((sets) =>
      sets.map((s, i) =>
        i === idx ? { ...s, weightKg: Math.max(0, Math.round((s.weightKg + deltaKg) * 10) / 10) } : s
      )
    );
  }

  private beginSetCountdown(seconds: number): void {
    this.clearTimer();
    this.remainingSeconds.set(Math.max(seconds, 5));
    this.timerPaused.set(false);

    this.timerIntervalId = setInterval(() => {
      if (!this.timerPaused()) {
        const next = this.remainingSeconds() - 1;
        if (next <= 0) {
          this.remainingSeconds.set(0);
          this.clearTimer(true);
        } else {
          this.remainingSeconds.set(next);
        }
      }
    }, 1000);
  }

  togglePauseLive(): void {
    if (this.remainingSeconds() === 0) {
      const current = this.activeLiveSet();
      if (current) {
        this.beginSetCountdown(current.restSeconds);
      }
      return;
    }
    this.timerPaused.update((p) => !p);
  }

  skipOrCompleteSet(): void {
    const workout = this.selectedWorkout();
    const sets = this.liveSessionSets();
    if (!workout || sets.length === 0) {
      return;
    }
    const nextIdx = this.liveSetIndex() + 1;
    if (nextIdx >= sets.length) {
      this.finishAndPersistSession(workout, sets);
    } else {
      this.liveSetIndex.set(nextIdx);
      this.beginSetCountdown(sets[nextIdx].restSeconds);
    }
  }

  private finishAndPersistSession(workout: Workout, completedSets: ExerciseSetPayload[]): void {
    if (this.loggingSession()) {
      return;
    }
    this.loggingSession.set(true);
    const elapsedSec = Math.max(60, Math.round((Date.now() - this.liveStartedAtMs) / 1000));
    const estimatedSec = this.estimatedWorkoutMinutes(workout) * 60;
    const durationSeconds = elapsedSec < 120 ? estimatedSec : elapsedSec;

    this.workoutService
      .logSession({
        workoutId: workout.id,
        workoutName: workout.name,
        durationSeconds,
        sets: completedSets
      })
      .subscribe({
        next: (logged) => {
          this.loggingSession.set(false);
          this.stopLiveSession();
          if (logged.personalRecords.length > 0) {
            this.unlockedPRs.set(logged.personalRecords);
          }
          this.refreshAllData();
        },
        error: () => {
          this.loggingSession.set(false);
          this.stopLiveSession();
          this.apiError.set('Erro ao registrar sessão concluída na API.');
        }
      });
  }

  dismissPRCelebration(): void {
    this.unlockedPRs.set([]);
  }

  stopLiveSession(): void {
    this.clearTimer();
    this.liveModeActive.set(false);
    this.liveSetIndex.set(0);
    this.remainingSeconds.set(0);
  }

  // Modal CRUD + Quick Catalog Picker
  openCreateModal(): void {
    this.editingWorkoutId.set(null);
    this.fieldErrors.set([]);
    this.selectedMuscleFilter.set('ALL');
    this.workoutForm.reset({ name: '', description: '' });
    this.setsArray.clear();
    this.addSetControl('Supino Reto com Barra', 8, 80, 120);
    this.isModalOpen.set(true);
  }

  openEditModal(workout: Workout, event?: Event): void {
    event?.stopPropagation();
    this.editingWorkoutId.set(workout.id);
    this.fieldErrors.set([]);
    this.selectedMuscleFilter.set('ALL');
    this.workoutForm.reset({
      name: workout.name,
      description: workout.description ?? ''
    });
    this.setsArray.clear();
    for (const s of workout.sets) {
      this.addSetControl(s.exerciseName, s.repetitions, s.weightKg, s.restSeconds);
    }
    this.isModalOpen.set(true);
  }

  closeModal(): void {
    this.isModalOpen.set(false);
    this.fieldErrors.set([]);
  }

  quickAddCatalogExercise(exercise: CatalogExercise): void {
    const firstEmpty = this.setsArray.controls.find(
      (c) => !String(c.get('exerciseName')?.value ?? '').trim()
    );
    if (firstEmpty) {
      firstEmpty.patchValue({ exerciseName: exercise.name });
      return;
    }
    const defaultWeight = exercise.equipment === 'BODYWEIGHT' ? 0 : 40;
    this.addSetControl(exercise.name, 10, defaultWeight, 90);
  }

  addSetControl(exerciseName = '', repetitions = 10, weightKg = 40, restSeconds = 90): void {
    const group = this.fb.group({
      exerciseName: [exerciseName, [Validators.required, Validators.maxLength(100)]],
      repetitions: [repetitions, [Validators.required, Validators.min(1)]],
      weightKg: [weightKg, [Validators.required, Validators.min(0)]],
      restSeconds: [restSeconds, [Validators.required, Validators.min(0)]]
    });
    this.setsArray.push(group);
  }

  removeSetControl(index: number): void {
    if (this.setsArray.length > 1) {
      this.setsArray.removeAt(index);
    }
  }

  previewFormVolumeKg(): number {
    return this.setsArray.controls.reduce((sum, ctrl) => {
      const reps = Number(ctrl.get('repetitions')?.value) || 0;
      const weight = Number(ctrl.get('weightKg')?.value) || 0;
      return sum + reps * weight;
    }, 0);
  }

  submitWorkout(): void {
    if (this.workoutForm.invalid) {
      this.workoutForm.markAllAsTouched();
      return;
    }

    const raw = this.workoutForm.getRawValue();
    const payload: SaveWorkoutPayload = {
      name: raw.name.trim(),
      description: raw.description?.trim() || null,
      sets: raw.sets.map((s: Record<string, unknown>) => ({
        exerciseName: String(s['exerciseName']).trim(),
        repetitions: Number(s['repetitions']),
        weightKg: Number(s['weightKg']),
        restSeconds: Number(s['restSeconds'])
      }))
    };

    this.saving.set(true);
    this.fieldErrors.set([]);

    const editId = this.editingWorkoutId();
    const request$ = editId
      ? this.workoutService.updateWorkout(editId, payload)
      : this.workoutService.createWorkout(payload);

    request$.subscribe({
      next: (saved) => {
        this.saving.set(false);
        this.isModalOpen.set(false);
        this.selectedWorkoutId.set(saved.id);
        this.refreshAllData();
      },
      error: (err: HttpErrorResponse) => {
        this.saving.set(false);
        const problem = err.error as ProblemDetailError | undefined;
        if (problem?.errors) {
          this.fieldErrors.set(Object.entries(problem.errors).map(([k, v]) => `${k}: ${v}`));
        } else if (problem?.detail) {
          this.fieldErrors.set([problem.detail]);
        } else {
          this.fieldErrors.set(['Falha ao salvar rotina na API.']);
        }
      }
    });
  }

  deleteWorkout(workout: Workout, event?: Event): void {
    event?.stopPropagation();
    if (!confirm(`Excluir a rotina "${workout.name}"?`)) {
      return;
    }
    this.workoutService.deleteWorkout(workout.id).subscribe({
      next: () => {
        if (this.selectedWorkoutId() === workout.id) {
          this.selectedWorkoutId.set(null);
          this.stopLiveSession();
        }
        this.refreshAllData();
      },
      error: () => this.apiError.set('Não foi possível excluir o treino.')
    });
  }

  private clearTimer(keepPausedReset = false): void {
    if (this.timerIntervalId) {
      clearInterval(this.timerIntervalId);
      this.timerIntervalId = null;
    }
    if (!keepPausedReset) {
      this.timerPaused.set(false);
    }
  }
}
