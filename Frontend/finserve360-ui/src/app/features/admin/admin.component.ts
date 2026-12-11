import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatTableModule } from '@angular/material/table';
import { MatSelectModule } from '@angular/material/select';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { ApiService } from '../../core/services/api.service';
import { SlaPolicy, UserProfile } from '../../core/models/finserve.models';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [
    CommonModule, FormsModule, MatCardModule, MatTableModule,
    MatSelectModule, MatInputModule, MatButtonModule, MatSnackBarModule
  ],
  template: `
    <h2>Administrator Console</h2>

    <mat-card class="card">
      <h3>Users &amp; Role Management</h3>
      <table mat-table [dataSource]="users()" class="full">
        <ng-container matColumnDef="fullName">
          <th mat-header-cell *matHeaderCellDef>Name</th>
          <td mat-cell *matCellDef="let u">{{ u.fullName }}</td>
        </ng-container>
        <ng-container matColumnDef="email">
          <th mat-header-cell *matHeaderCellDef>Email</th>
          <td mat-cell *matCellDef="let u">{{ u.email }}</td>
        </ng-container>
        <ng-container matColumnDef="role">
          <th mat-header-cell *matHeaderCellDef>Role</th>
          <td mat-cell *matCellDef="let u">
            <mat-select [value]="u.role" (selectionChange)="changeRole(u.userId, $event.value)">
              <mat-option value="ROLE_CUSTOMER">ROLE_CUSTOMER</mat-option>
              <mat-option value="ROLE_AGENT">ROLE_AGENT</mat-option>
              <mat-option value="ROLE_SUPERVISOR">ROLE_SUPERVISOR</mat-option>
              <mat-option value="ROLE_ADMIN">ROLE_ADMIN</mat-option>
            </mat-select>
          </td>
        </ng-container>
        <tr mat-header-row *matHeaderRowDef="userCols"></tr>
        <tr mat-row *matRowDef="let row; columns: userCols;"></tr>
      </table>
    </mat-card>

    <mat-card class="card">
      <h3>SLA Policies (Resolution Target in Minutes)</h3>
      <table mat-table [dataSource]="policies()" class="full">
        <ng-container matColumnDef="category">
          <th mat-header-cell *matHeaderCellDef>Category</th>
          <td mat-cell *matCellDef="let p">{{ p.category?.name }}</td>
        </ng-container>
        <ng-container matColumnDef="priority">
          <th mat-header-cell *matHeaderCellDef>Priority</th>
          <td mat-cell *matCellDef="let p">{{ p.priority }}</td>
        </ng-container>
        <ng-container matColumnDef="minutes">
          <th mat-header-cell *matHeaderCellDef>Minutes</th>
          <td mat-cell *matCellDef="let p">
            <input matInput type="number" [(ngModel)]="p.resolutionMinutes" style="width: 90px;">
            <button mat-button color="primary" (click)="savePolicy(p)">Save</button>
          </td>
        </ng-container>
        <tr mat-header-row *matHeaderRowDef="policyCols"></tr>
        <tr mat-row *matRowDef="let row; columns: policyCols;"></tr>
      </table>
    </mat-card>
  `,
  styles: [`
    h2 { color: #0b2545; margin-bottom: 16px; }
    .card { padding: 16px; margin-bottom: 20px; }
    .full { width: 100%; }
  `]
})
export class AdminComponent implements OnInit {
  users = signal<UserProfile[]>([]);
  policies = signal<SlaPolicy[]>([]);
  userCols = ['fullName', 'email', 'role'];
  policyCols = ['category', 'priority', 'minutes'];

  constructor(private api: ApiService, private snack: MatSnackBar) {}

  ngOnInit() {
    this.api.listAllUsers().subscribe({ next: (u) => this.users.set(u) });
    this.api.getSlaPolicies().subscribe({ next: (p) => this.policies.set(p) });
  }

  changeRole(userId: number, roleName: string) {
    this.api.updateUserRole(userId, roleName).subscribe({
      next: () => this.snack.open('Role updated', 'Close', { duration: 2500 })
    });
  }

  savePolicy(p: SlaPolicy) {
    this.api.updateSlaPolicy(p.id, p.resolutionMinutes).subscribe({
      next: () => this.snack.open('SLA Policy updated', 'Close', { duration: 2500 })
    });
  }
}
