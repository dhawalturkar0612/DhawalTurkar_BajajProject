import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { ApiService } from '../../core/services/api.service';
import { NotificationItem } from '../../core/models/finserve.models';

@Component({
  selector: 'app-notifications',
  standalone: true,
  imports: [CommonModule, RouterModule, MatCardModule, MatButtonModule],
  template: `
    <div class="header-row">
      <h2>Notifications</h2>
      <button mat-stroked-button color="primary" (click)="markAll()">Mark All Read</button>
    </div>

    <mat-card class="card">
      @if (items().length === 0) {
        <p>No notifications yet.</p>
      } @else {
        @for (n of items(); track n.id) {
          <div class="notif-row" [class.unread]="!n.read">
            <div>
              <strong>{{ n.eventType }}</strong> — {{ n.message }}
              <div class="meta">{{ n.createdAt | date:'short' }}</div>
            </div>
            <div class="actions">
              @if (n.ticketId) {
                <a mat-button color="primary" [routerLink]="['/tickets', n.ticketId]">View Ticket</a>
              }
              @if (!n.read) {
                <button mat-button (click)="markRead(n.id)">Mark Read</button>
              }
            </div>
          </div>
        }
      }
    </mat-card>
  `,
  styles: [`
    .header-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
    h2 { margin: 0; color: #0b2545; }
    .card { padding: 16px; }
    .notif-row { display: flex; justify-content: space-between; align-items: center; padding: 12px; border-bottom: 1px solid #e2e8f0; }
    .notif-row.unread { background: #eff6ff; }
    .meta { font-size: 12px; color: #64748b; }
    .actions { display: flex; gap: 8px; }
  `]
})
export class NotificationsComponent implements OnInit {
  items = signal<NotificationItem[]>([]);

  constructor(private api: ApiService) {}

  ngOnInit() {
    this.load();
  }

  load() {
    this.api.getMyNotifications().subscribe({ next: (list) => this.items.set(list) });
  }

  markRead(id: number) {
    this.api.markNotificationRead(id).subscribe({ next: () => this.load() });
  }

  markAll() {
    this.api.markAllNotificationsRead().subscribe({ next: () => this.load() });
  }
}
