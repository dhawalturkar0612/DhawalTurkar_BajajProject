import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatTableModule } from '@angular/material/table';
import { MatIconModule } from '@angular/material/icon';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { ServiceRequest } from '../../core/models/finserve.models';

@Component({
  selector: 'app-ticket-list',
  standalone: true,
  imports: [
    CommonModule, FormsModule, RouterModule, MatCardModule, MatFormFieldModule,
    MatInputModule, MatSelectModule, MatButtonModule, MatTableModule, MatIconModule
  ],
  template: `
    <div class="header-row">
      <h2>Service Requests</h2>
      @if (auth.hasRole('ROLE_CUSTOMER')) {
        <a mat-flat-button color="primary" routerLink="/tickets/new">
          <mat-icon>add</mat-icon> Raise a Request
        </a>
      }
    </div>

    <mat-card class="filter-card">
      <div class="filters">
        <mat-form-field appearance="outline">
          <mat-label>Search Ticket # or Subject</mat-label>
          <input matInput [(ngModel)]="search" (keyup.enter)="load()">
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Status</mat-label>
          <mat-select [(ngModel)]="status" (selectionChange)="load()">
            <mat-option value="">All</mat-option>
            <mat-option value="OPEN">OPEN</mat-option>
            <mat-option value="ASSIGNED">ASSIGNED</mat-option>
            <mat-option value="IN_PROGRESS">IN_PROGRESS</mat-option>
            <mat-option value="WAITING_FOR_CUSTOMER">WAITING_FOR_CUSTOMER</mat-option>
            <mat-option value="ESCALATED">ESCALATED</mat-option>
            <mat-option value="RESOLVED">RESOLVED</mat-option>
            <mat-option value="CLOSED">CLOSED</mat-option>
          </mat-select>
        </mat-form-field>
        <button mat-flat-button color="primary" (click)="load()">Filter</button>
      </div>

      <table mat-table [dataSource]="tickets()" class="full-width">
        <ng-container matColumnDef="ticketNumber">
          <th mat-header-cell *matHeaderCellDef>Ticket #</th>
          <td mat-cell *matCellDef="let t">
            <a [routerLink]="['/tickets', t.id]" class="ticket-link">{{ t.ticketNumber }}</a>
          </td>
        </ng-container>
        <ng-container matColumnDef="subject">
          <th mat-header-cell *matHeaderCellDef>Subject</th>
          <td mat-cell *matCellDef="let t">{{ t.subject }}</td>
        </ng-container>
        <ng-container matColumnDef="priority">
          <th mat-header-cell *matHeaderCellDef>Priority</th>
          <td mat-cell *matCellDef="let t">{{ t.priority }}</td>
        </ng-container>
        <ng-container matColumnDef="status">
          <th mat-header-cell *matHeaderCellDef>Status</th>
          <td mat-cell *matCellDef="let t">
            <span class="pill">{{ t.status }}</span>
            @if (t.slaBreached) {
              <span class="breach">SLA BREACHED</span>
            }
          </td>
        </ng-container>
        <ng-container matColumnDef="agent">
          <th mat-header-cell *matHeaderCellDef>Assigned Agent</th>
          <td mat-cell *matCellDef="let t">{{ t.assignedAgentName || 'Unassigned' }}</td>
        </ng-container>
        <ng-container matColumnDef="dueAt">
          <th mat-header-cell *matHeaderCellDef>SLA Due</th>
          <td mat-cell *matCellDef="let t">{{ t.dueAt | date:'short' }}</td>
        </ng-container>

        <tr mat-header-row *matHeaderRowDef="cols"></tr>
        <tr mat-row *matRowDef="let row; columns: cols;"></tr>
      </table>
    </mat-card>
  `,
  styles: [`
    .header-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
    h2 { margin: 0; color: #0b2545; }
    .filter-card { padding: 16px; }
    .filters { display: flex; gap: 12px; align-items: center; flex-wrap: wrap; margin-bottom: 12px; }
    .full-width { width: 100%; }
    .ticket-link { font-weight: 600; color: #0369a1; text-decoration: none; }
    .pill { background: #e0f2fe; color: #0369a1; padding: 3px 8px; border-radius: 999px; font-size: 11px; font-weight: 700; }
    .breach { background: #fee2e2; color: #b91c1c; padding: 3px 6px; border-radius: 4px; font-size: 10px; font-weight: 700; margin-left: 4px; }
  `]
})
export class TicketListComponent implements OnInit {
  tickets = signal<ServiceRequest[]>([]);
  search = '';
  status = '';
  cols = ['ticketNumber', 'subject', 'priority', 'status', 'agent', 'dueAt'];

  constructor(private api: ApiService, public auth: AuthService) {}

  ngOnInit() {
    this.load();
  }

  load() {
    this.api.searchTickets(this.status || undefined, this.search || undefined, 0, 50).subscribe({
      next: (page) => this.tickets.set(page.content)
    });
  }
}
