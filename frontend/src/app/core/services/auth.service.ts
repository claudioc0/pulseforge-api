import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { AuthResponse, LoginPayload, RegisterPayload, UserProfile } from '../models/auth.model';
import { API_BASE_URL } from '../config/api.config';

const STORAGE_KEY = 'pulseforge_auth_v1';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly authUrl = `${API_BASE_URL}/auth`;

  private readonly tokenSignal = signal<string | null>(null);
  readonly currentUser = signal<UserProfile | null>(null);
  readonly isAuthenticated = computed(() => Boolean(this.tokenSignal() && this.currentUser()));

  constructor() {
    this.restoreSession();
  }

  login(payload: LoginPayload): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.authUrl}/login`, payload)
      .pipe(tap((res) => this.persistSession(res)));
  }

  register(payload: RegisterPayload): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.authUrl}/register`, payload)
      .pipe(tap((res) => this.persistSession(res)));
  }

  loginDemo(): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.authUrl}/demo`, {})
      .pipe(tap((res) => this.persistSession(res)));
  }

  getAccessToken(): string | null {
    return this.tokenSignal();
  }

  logout(): void {
    this.tokenSignal.set(null);
    this.currentUser.set(null);
    localStorage.removeItem(STORAGE_KEY);
  }

  private persistSession(res: AuthResponse): void {
    this.tokenSignal.set(res.accessToken);
    this.currentUser.set(res.user);
    localStorage.setItem(STORAGE_KEY, JSON.stringify(res));
  }

  private restoreSession(): void {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) {
        return;
      }
      const parsed = JSON.parse(raw) as AuthResponse;
      if (!parsed.accessToken || !parsed.user) {
        this.logout();
        return;
      }
      if (parsed.expiresAt && new Date(parsed.expiresAt).getTime() <= Date.now()) {
        this.logout();
        return;
      }
      this.tokenSignal.set(parsed.accessToken);
      this.currentUser.set(parsed.user);
    } catch {
      this.logout();
    }
  }
}
