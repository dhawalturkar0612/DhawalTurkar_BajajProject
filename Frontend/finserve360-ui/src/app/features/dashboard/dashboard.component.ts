import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { DashboardSummary, ServiceRequest } from '../../core/models/finserve.models';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, MatCardModule, MatButtonModule, MatIconModule],
  template: `
    <div class="header-row">
      <div>
        <h2>Service Operations Dashboard</h2>
        <p class="subtitle">Welcome back, {{ auth.currentUser()?.fullName }}</p>
      </div>
      @if (auth.hasRole('ROLE_CUSTOMER')) {
        <a mat-flat-button color="primary" routerLink="/tickets/new">
          <mat-icon>add</mat-icon> Raise a Request
        </a>
      }
    </div>

    @if (summary()) {
      <div class="kpi-grid">
        <mat-card class="kpi-card">
          <span class="kpi-label">Total Tickets</span>
          <span class="kpi-val">{{ summary()!.totalTickets }}</span>
        </mat-card>
        <mat-card class="kpi-card">
          <span class="kpi-label">Open Backlog</span>
          <span class="kpi-val">{{ summary()!.openBacklog }}</span>
        </mat-card>
        <mat-card class="kpi-card">
          <span class="kpi-label">In Progress</span>
          <span class="kpi-val">{{ summary()!.inProgress }}</span>
        </mat-card>
        <mat-card class="kpi-card">
          <span class="kpi-label">Resolved</span>
          <span class="kpi-val text-green">{{ summary()!.resolved }}</span>
        </mat-card>
        <mat-card class="kpi-card">
          <span class="kpi-label">SLA Breached</span>
          <span class="kpi-val text-red">{{ summary()!.slaBreached }}</span>
        </mat-card>
        <mat-card class="kpi-card">
          <span class="kpi-label">Avg Resolution (hrs)</span>
          <span class="kpi-val">{{ summary()!.avgResolutionHours }}</span>
        </mat-card>
        <mat-card class="kpi-card">
          <span class="kpi-label">CSAT ({{ summary()!.csatResponses }} responses)</span>
          <span class="kpi-val">{{ summary()!.csatAverage }} / 5</span>
        </mat-card>
      </div>
    }

    <mat-card class="recent-card">
      <h3>Recent Service Requests</h3>
      @if (recent().length === 0) {
        <p class="empty">No service requests found in your scope yet.</p>
      } @else {
        <div class="ticket-rows">
          @for (t of recent(); track t.id) {
            <a class="ticket-row" [routerLink]="['/tickets', t.id]">
              <div>
                <strong>{{ t.ticketNumber }}</strong> — {{ t.subject }}
                <div class="meta">{{ t.category?.name }} • {{ t.syntheticAccountRef }}</div>
              </div>
              <span class="status-pill" [attr.data-status]="t.status">{{ t.status }}</span>
            </a>
          }
        </div>
      }
    </mat-card>
  `,
  styles: [`
    .header-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
    h2 { margin: 0; color: #0b2545; }
    .subtitle { margin: 4px 0 0; color: #64748b; }
    .kpi-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(170px, 1fr)); gap: 16px; margin-bottom: 24px; }
    .kpi-card { padding: 16px; display: flex; flex-direction: column; gap: 6px; }
    .kpi-label { font-size: 12px; color: #64748b; font-weight: 600; text-transform: uppercase; }
    .kpi-val { font-size: 26px; font-weight: 700; color: #0b2545; }
    .text-green { color: #15803d; }
    .text-red { color: #b91c1c; }
    .recent-card { padding: 20px; }
    .ticket-rows { display: flex; flex-direction: column; gap: 8px; }
    .ticket-row { display: flex; justify-content: space-between; align-items: center; padding: 12px; border: 1px solid #e2e8f0; border-radius: 8px; text-decoration: none; color: inherit; }
    .ticket-row:hover { background: #f1f5f9; }
    .meta { font-size: 12px; color: #64748b; margin-top: 2px; }
    .status-pill { padding: 4px 10px; border-radius: 999px; font-size: 11px; font-weight: 700; background: #e0f2fe; color: #0369a1; }
    .status-pill[data-status="ESCALATED"] { background: #fee2e2; color: #b91c1c; }
    .status-pill[data-status="RESOLVED"], .status-pill[data-status="CLOSED"] { background: #dcfce7; color: #15803d; }
    .empty { color: #64748b; }
  `]
})
export class DashboardComponent implements OnInit {
  summary = signal<DashboardSummary | null>(null);
  recent = signal<ServiceRequest[]>([]);

  constructor(private api: ApiService, public auth: AuthService) {}

  ngOnInit() {
    this.api.getDashboardSummary().subscribe({ next: (s) => this.summary.set(s) });
    this.api.searchTickets(undefined, undefined, 0, 5).subscribe({ next: (p) => this.recent.set(p.content) });
  }
}
