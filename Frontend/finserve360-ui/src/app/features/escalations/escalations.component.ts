import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatTableModule } from '@angular/material/table';
import { ApiService } from '../../core/services/api.service';
import { Escalation } from '../../core/models/finserve.models';

@Component({
  selector: 'app-escalations',
  standalone: true,
  imports: [CommonModule, RouterModule, MatCardModule, MatTableModule],
  template: `
    <h2>SLA Escalation Queue</h2>
    <mat-card class="card">
      @if (escalations().length === 0) {
        <p>No SLA escalations recorded yet.</p>
      } @else {
        <table mat-table [dataSource]="escalations()" class="full">
          <ng-container matColumnDef="ticketNumber">
            <th mat-header-cell *matHeaderCellDef>Ticket #</th>
            <td mat-cell *matCellDef="let e">
              <a [routerLink]="['/tickets', e.ticketId]">{{ e.ticketNumber }}</a>
            </td>
          </ng-container>
          <ng-container matColumnDef="escalatedTo">
            <th mat-header-cell *matHeaderCellDef>Escalated To</th>
            <td mat-cell *matCellDef="let e">{{ e.escalatedTo }}</td>
          </ng-container>
          <ng-container matColumnDef="reason">
            <th mat-header-cell *matHeaderCellDef>Reason</th>
            <td mat-cell *matCellDef="let e">{{ e.reason }}</td>
          </ng-container>
          <ng-container matColumnDef="status">
            <th mat-header-cell *matHeaderCellDef>Status</th>
            <td mat-cell *matCellDef="let e">{{ e.status }}</td>
          </ng-container>
          <ng-container matColumnDef="escalatedAt">
            <th mat-header-cell *matHeaderCellDef>Escalated At</th>
            <td mat-cell *matCellDef="let e">{{ e.escalatedAt | date:'medium' }}</td>
          </ng-container>

          <tr mat-header-row *matHeaderRowDef="cols"></tr>
          <tr mat-row *matRowDef="let row; columns: cols;"></tr>
        </table>
      }
    </mat-card>
  `,
  styles: [`
    h2 { color: #0b2545; margin-bottom: 16px; }
    .card { padding: 16px; }
    .full { width: 100%; }
  `]
})
export class EscalationsComponent implements OnInit {
  escalations = signal<Escalation[]>([]);
  cols = ['ticketNumber', 'escalatedTo', 'reason', 'status', 'escalatedAt'];

  constructor(private api: ApiService) {}

  ngOnInit() {
    this.api.getEscalations().subscribe({ next: (list) => this.escalations.set(list) });
  }
}
