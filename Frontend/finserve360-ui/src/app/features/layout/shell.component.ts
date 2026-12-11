import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatBadgeModule } from '@angular/material/badge';
import { AuthService } from '../../core/services/auth.service';
import { ApiService } from '../../core/services/api.service';

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [
    CommonModule, RouterModule, MatSidenavModule, MatToolbarModule,
    MatListModule, MatIconModule, MatButtonModule, MatBadgeModule
  ],
  template: `
    <mat-sidenav-container class="shell-container">
      <mat-sidenav mode="side" opened class="sidenav">
        <div class="logo">
          <mat-icon>account_balance</mat-icon>
          <span>FinServe 360</span>
        </div>
        <mat-nav-list>
          <a mat-list-item routerLink="/dashboard" routerLinkActive="active-link">
            <mat-icon matListItemIcon>dashboard</mat-icon>
            <span matListItemTitle>Dashboard</span>
          </a>
          @if (auth.hasRole('ROLE_CUSTOMER')) {
            <a mat-list-item routerLink="/products" routerLinkActive="active-link">
              <mat-icon matListItemIcon>credit_card</mat-icon>
              <span matListItemTitle>My Products &amp; Accounts</span>
            </a>
            <a mat-list-item routerLink="/tickets/new" routerLinkActive="active-link">
              <mat-icon matListItemIcon>add_circle</mat-icon>
              <span matListItemTitle>Raise a Request</span>
            </a>
          }
          <a mat-list-item routerLink="/tickets" routerLinkActive="active-link">
            <mat-icon matListItemIcon>confirmation_number</mat-icon>
            <span matListItemTitle>{{ auth.hasRole('ROLE_CUSTOMER') ? 'My Requests' : 'Service Tickets' }}</span>
          </a>
          @if (auth.hasRole('ROLE_SUPERVISOR', 'ROLE_ADMIN')) {
            <a mat-list-item routerLink="/escalations" routerLinkActive="active-link">
              <mat-icon matListItemIcon>warning</mat-icon>
              <span matListItemTitle>SLA Escalations</span>
            </a>
          }
          @if (auth.hasRole('ROLE_ADMIN')) {
            <a mat-list-item routerLink="/admin" routerLinkActive="active-link">
              <mat-icon matListItemIcon>admin_panel_settings</mat-icon>
              <span matListItemTitle>Admin Console</span>
            </a>
          }
          <a mat-list-item routerLink="/notifications" routerLinkActive="active-link">
            <mat-icon matListItemIcon [matBadge]="unreadCount()" [matBadgeHidden]="unreadCount() === 0" matBadgeColor="warn">notifications</mat-icon>
            <span matListItemTitle>Notifications</span>
          </a>
        </mat-nav-list>
      </mat-sidenav>

      <mat-sidenav-content>
        <mat-toolbar color="primary" class="topbar">
          <span class="spacer"></span>
          <div class="user-chip">
            <span>{{ auth.currentUser()?.fullName }}</span>
            <span class="role-badge">{{ auth.currentUser()?.role?.replace('ROLE_', '') }}</span>
          </div>
          <button mat-icon-button (click)="auth.logout()" title="Sign Out">
            <mat-icon>logout</mat-icon>
          </button>
        </mat-toolbar>

        <main class="main-content">
          <router-outlet />
        </main>
      </mat-sidenav-content>
    </mat-sidenav-container>
  `,
  styles: [`
    .shell-container { height: 100vh; }
    .sidenav { width: 250px; background: #0b2545; color: #fff; }
    .logo { display: flex; align-items: center; gap: 10px; padding: 20px 16px; font-size: 19px; font-weight: 700; color: #fff; border-bottom: 1px solid rgba(255,255,255,0.12); }
    .sidenav a { color: #dbeafe !important; }
    .sidenav a mat-icon { color: #93c5fd !important; }
    .active-link { background: rgba(255,255,255,0.14) !important; font-weight: 600; }
    .topbar { background: #ffffff; color: #0b2545; border-bottom: 1px solid #e2e8f0; }
    .spacer { flex: 1 1 auto; }
    .user-chip { display: flex; align-items: center; gap: 8px; font-size: 14px; margin-right: 8px; }
    .role-badge { background: #e0f2fe; color: #0369a1; padding: 2px 8px; border-radius: 999px; font-size: 11px; font-weight: 700; }
    .main-content { padding: 24px; background: #f8fafc; min-height: calc(100vh - 64px); }
  `]
})
export class ShellComponent implements OnInit {
  unreadCount = signal(0);

  constructor(public auth: AuthService, private api: ApiService) {}

  ngOnInit() {
    this.api.getMyNotifications().subscribe({
      next: (list) => this.unreadCount.set(list.filter(n => !n.read).length),
      error: () => {}
    });
  }
}
