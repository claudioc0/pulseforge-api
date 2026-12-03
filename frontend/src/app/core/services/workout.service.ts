import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  CatalogExercise,
  LoggedSessionResponse,
  LogWorkoutSessionPayload,
  MuscleGroup,
  PageResponse,
  ProgressSummary,
  SaveWorkoutPayload,
  Workout
} from '../models/workout.model';
import { API_BASE_URL } from '../config/api.config';

@Injectable({
  providedIn: 'root'
})
export class WorkoutService {
  private readonly http = inject(HttpClient);
  private readonly apiRoot = API_BASE_URL;

  listWorkouts(page = 0, size = 20): Observable<PageResponse<Workout>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<Workout>>(`${this.apiRoot}/workouts`, { params });
  }

  createWorkout(payload: SaveWorkoutPayload): Observable<Workout> {
    return this.http.post<Workout>(`${this.apiRoot}/workouts`, payload);
  }

  updateWorkout(id: string, payload: SaveWorkoutPayload): Observable<Workout> {
    return this.http.put<Workout>(`${this.apiRoot}/workouts/${id}`, payload);
  }

  deleteWorkout(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiRoot}/workouts/${id}`);
  }

  listExercises(muscleGroup?: MuscleGroup): Observable<CatalogExercise[]> {
    let params = new HttpParams();
    if (muscleGroup) {
      params = params.set('muscleGroup', muscleGroup);
    }
    return this.http.get<CatalogExercise[]>(`${this.apiRoot}/exercises`, { params });
  }

  logSession(payload: LogWorkoutSessionPayload): Observable<LoggedSessionResponse> {
    return this.http.post<LoggedSessionResponse>(`${this.apiRoot}/sessions`, payload);
  }

  getProgressSummary(): Observable<ProgressSummary> {
    return this.http.get<ProgressSummary>(`${this.apiRoot}/analytics/summary`);
  }
}
