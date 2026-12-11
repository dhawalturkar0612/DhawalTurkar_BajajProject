import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { tap } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { AuthResponse } from '../models/finserve.models';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly baseUrl = `${environment.apiBaseUrl}/customers/auth`;
  currentUser = signal<AuthResponse | null>(this.loadStoredUser());

  constructor(private http: HttpClient, private router: Router) {}

  login(email: string, password: string) {
    return this.http.post<AuthResponse>(`${this.baseUrl}/login`, { email, password }).pipe(
      tap((res) => this.storeSession(res))
    );
  }

  register(payload: { fullName: string; email: string; password: string; phoneMasked?: string; city?: string }) {
    return this.http.post<AuthResponse>(`${this.baseUrl}/register`, payload).pipe(
      tap((res) => this.storeSession(res))
    );
  }

  logout() {
    localStorage.removeItem('fs360_token');
    localStorage.removeItem('fs360_user');
    this.currentUser.set(null);
    this.router.navigate(['/login']);
  }

  isLoggedIn(): boolean {
    return !!localStorage.getItem('fs360_token');
  }

  hasRole(...roles: string[]): boolean {
    const role = this.currentUser()?.role;
    return !!role && roles.includes(role);
  }

  private storeSession(res: AuthResponse) {
    localStorage.setItem('fs360_token', res.token);
    localStorage.setItem('fs360_user', JSON.stringify(res));
    this.currentUser.set(res);
  }

  private loadStoredUser(): AuthResponse | null {
    const raw = localStorage.getItem('fs360_user');
    if (!raw) return null;
    try {
      return JSON.parse(raw) as AuthResponse;
    } catch {
      return null;
    }
  }
}
