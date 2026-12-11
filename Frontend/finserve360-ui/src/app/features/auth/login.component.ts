import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatTabsModule } from '@angular/material/tabs';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, MatCardModule, MatFormFieldModule,
    MatInputModule, MatButtonModule, MatTabsModule, MatIconModule, MatSnackBarModule
  ],
  template: `
    <div class="auth-wrapper">
      <mat-card class="auth-card">
        <div class="brand">
          <mat-icon color="primary">account_balance</mat-icon>
          <div>
            <h1>FinServe 360</h1>
            <p>Unified Financial Customer Service &amp; Grievance Platform</p>
          </div>
        </div>

        <mat-tab-group>
          <mat-tab label="Sign In">
            <form [formGroup]="loginForm" (ngSubmit)="onLogin()" class="form-col">
              <mat-form-field appearance="outline">
                <mat-label>Email</mat-label>
                <input matInput formControlName="email" type="email" placeholder="customer.demo@example.test">
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Password</mat-label>
                <input matInput formControlName="password" type="password">
              </mat-form-field>
              <button mat-flat-button color="primary" type="submit" [disabled]="loading() || loginForm.invalid">
                {{ loading() ? 'Signing in...' : 'Sign In' }}
              </button>
            </form>

            <div class="demo-box">
              <span>Quick-fill synthetic demo accounts (Password: <code>Demo&#64;1234</code>):</span>
              <div class="demo-btns">
                <button mat-stroked-button type="button" (click)="fillDemo('customer.demo@example.test')">Customer</button>
                <button mat-stroked-button type="button" (click)="fillDemo('agent.demo@example.test')">Agent</button>
                <button mat-stroked-button type="button" (click)="fillDemo('supervisor.demo@example.test')">Supervisor</button>
                <button mat-stroked-button type="button" (click)="fillDemo('admin.demo@example.test')">Admin</button>
              </div>
            </div>
          </mat-tab>

          <mat-tab label="Register">
            <form [formGroup]="registerForm" (ngSubmit)="onRegister()" class="form-col">
              <mat-form-field appearance="outline">
                <mat-label>Full Name</mat-label>
                <input matInput formControlName="fullName">
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Email</mat-label>
                <input matInput formControlName="email" type="email">
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Password</mat-label>
                <input matInput formControlName="password" type="password">
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Phone (Masked, e.g. ******1234)</mat-label>
                <input matInput formControlName="phoneMasked">
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>City</mat-label>
                <input matInput formControlName="city">
              </mat-form-field>
              <button mat-flat-button color="primary" type="submit" [disabled]="loading() || registerForm.invalid">
                {{ loading() ? 'Creating account...' : 'Register Account' }}
              </button>
            </form>
          </mat-tab>
        </mat-tab-group>
      </mat-card>
    </div>
  `,
  styles: [`
    .auth-wrapper { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #0b2545 0%, #134074 100%); padding: 24px; }
    .auth-card { width: 100%; max-width: 460px; padding: 24px; border-radius: 12px; }
    .brand { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; }
    .brand mat-icon { font-size: 36px; width: 36px; height: 36px; }
    .brand h1 { margin: 0; font-size: 22px; font-weight: 700; color: #0b2545; }
    .brand p { margin: 0; font-size: 12px; color: #5c6b73; }
    .form-col { display: flex; flex-direction: column; gap: 12px; padding-top: 16px; }
    .demo-box { margin-top: 20px; padding-top: 12px; border-top: 1px solid #e0e6ed; font-size: 12px; color: #4a5568; }
    .demo-btns { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 8px; }
  `]
})
export class LoginComponent {
  loading = signal(false);
  loginForm;
  registerForm;

  constructor(
    private fb: FormBuilder,
    private auth: AuthService,
    private router: Router,
    private snack: MatSnackBar
  ) {
    this.loginForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required]]
    });
    this.registerForm = this.fb.group({
      fullName: ['', [Validators.required, Validators.minLength(2)]],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(6)]],
      phoneMasked: ['******9999'],
      city: ['Pune']
    });
  }

  fillDemo(email: string) {
    this.loginForm.patchValue({ email, password: 'Demo@1234' });
  }

  onLogin() {
    if (this.loginForm.invalid) return;
    this.loading.set(true);
    const { email, password } = this.loginForm.value;
    this.auth.login(email!, password!).subscribe({
      next: () => {
        this.loading.set(false);
        this.router.navigate(['/dashboard']);
      },
      error: (err) => {
        this.loading.set(false);
        this.snack.open(err?.error?.message || 'Invalid credentials', 'Close', { duration: 4000 });
      }
    });
  }

  onRegister() {
    if (this.registerForm.invalid) return;
    this.loading.set(true);
    const v = this.registerForm.value;
    this.auth.register({
      fullName: v.fullName!,
      email: v.email!,
      password: v.password!,
      phoneMasked: v.phoneMasked || '******9999',
      city: v.city || 'Pune'
    }).subscribe({
      next: () => {
        this.loading.set(false);
        this.snack.open('Demo customer account created!', 'Close', { duration: 3000 });
        this.router.navigate(['/dashboard']);
      },
      error: (err) => {
        this.loading.set(false);
        this.snack.open(err?.error?.message || 'Registration failed', 'Close', { duration: 4000 });
      }
    });
  }
}
