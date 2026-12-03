export type MuscleGroup = 'CHEST' | 'BACK' | 'LEGS' | 'SHOULDERS' | 'ARMS' | 'CORE';
export type Equipment = 'BARBELL' | 'DUMBBELL' | 'CABLE' | 'MACHINE' | 'BODYWEIGHT';

export interface CatalogExercise {
  id: string;
  name: string;
  muscleGroup: MuscleGroup;
  equipment: Equipment;
}

export interface ExerciseSet {
  exerciseName: string;
  repetitions: number;
  weightKg: number;
  restSeconds: number;
  volumeKg: number;
  estimatedOneRepMaxKg: number;
}

export interface Workout {
  id: string;
  name: string;
  description: string | null;
  sets: ExerciseSet[];
  totalVolumeKg: number;
  totalRestSeconds: number;
  createdAt: string;
  updatedAt: string;
}

export interface PageResponse<T> {
  items: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface ExerciseSetPayload {
  exerciseName: string;
  repetitions: number;
  weightKg: number;
  restSeconds: number;
}

export interface SaveWorkoutPayload {
  name: string;
  description: string | null;
  sets: ExerciseSetPayload[];
}

export interface LogWorkoutSessionPayload {
  workoutId: string | null;
  workoutName: string;
  durationSeconds: number;
  sets: ExerciseSetPayload[];
}

export interface PersonalRecordItem {
  exerciseName: string;
  previousOneRepMaxKg: number;
  newOneRepMaxKg: number;
  improvementKg: number;
  weightKg: number;
  repetitions: number;
}

export interface LoggedSessionResponse {
  id: string;
  workoutId: string | null;
  workoutName: string;
  durationSeconds: number;
  totalVolumeKg: number;
  completedAt: string;
  personalRecords: PersonalRecordItem[];
}

export interface LeaderboardEntry {
  exerciseName: string;
  bestOneRepMaxKg: number;
  maxWeightKg: number;
  totalSetsLogged: number;
}

export interface SessionHistoryItem {
  id: string;
  workoutId: string | null;
  workoutName: string;
  durationSeconds: number;
  totalVolumeKg: number;
  setsCount: number;
  completedAt: string;
}

export interface ProgressSummary {
  currentStreakDays: number;
  lastSevenDaysVolumeKg: number;
  totalSessionsCompleted: number;
  activeDatesLast90Days: string[];
  leaderboard: LeaderboardEntry[];
  recentSessions: SessionHistoryItem[];
}

export interface ProblemDetailError {
  title?: string;
  status?: number;
  detail?: string;
  errors?: Record<string, string>;
}
