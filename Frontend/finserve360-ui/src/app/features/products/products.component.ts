import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { ApiService } from '../../core/services/api.service';
import { CustomerAccount } from '../../core/models/finserve.models';

@Component({
  selector: 'app-products',
  standalone: true,
  imports: [CommonModule, RouterModule, MatCardModule, MatButtonModule, MatIconModule],
  template: `
    <div class="header-row">
      <div>
        <h2>My Synthetic Products &amp; Accounts</h2>
        <p class="subtitle">Demo financial accounts linked to your profile</p>
      </div>
      @if (accounts().length === 0) {
        <button mat-flat-button color="primary" (click)="provisionDemo()">Generate Demo Account</button>
      }
    </div>

    <div class="grid">
      @for (acc of accounts(); track acc.id) {
        <mat-card class="acc-card">
          <div class="type-tag">{{ acc.productTypeName }}</div>
          <h3>{{ acc.productName }}</h3>
          <p class="ref">Account Ref: <strong>{{ acc.syntheticAccountRef }}</strong></p>
          <div class="amounts">
            <div>
              <span>Principal / Limit</span>
              <strong>₹{{ acc.principalOrLimit | number }}</strong>
            </div>
            <div>
              <span>Outstanding / Value</span>
              <strong>₹{{ acc.outstandingOrBalance | number }}</strong>
            </div>
          </div>
          <div class="actions">
            <span class="status">{{ acc.status }}</span>
            <a mat-stroked-button color="primary" routerLink="/tickets/new" [queryParams]="{ accountId: acc.id }">
              Raise Request
            </a>
          </div>
        </mat-card>
      }
    </div>
  `,
  styles: [`
    .header-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
    h2 { margin: 0; color: #0b2545; }
    .subtitle { margin: 4px 0 0; color: #64748b; }
    .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(280px, 1fr)); gap: 16px; }
    .acc-card { padding: 20px; display: flex; flex-direction: column; gap: 10px; }
    .type-tag { align-self: flex-start; background: #e0f2fe; color: #0369a1; font-size: 11px; font-weight: 700; padding: 3px 8px; border-radius: 6px; }
    .acc-card h3 { margin: 0; color: #0b2545; }
    .ref { margin: 0; color: #475569; font-size: 13px; }
    .amounts { display: flex; justify-content: space-between; background: #f8fafc; padding: 10px; border-radius: 8px; }
    .amounts span { display: block; font-size: 11px; color: #64748b; }
    .actions { display: flex; justify-content: space-between; align-items: center; margin-top: 8px; }
    .status { font-size: 12px; font-weight: 700; color: #15803d; }
  `]
})
export class ProductsComponent implements OnInit {
  accounts = signal<CustomerAccount[]>([]);

  constructor(private api: ApiService) {}

  ngOnInit() {
    this.api.getMyAccounts().subscribe({ next: (list) => this.accounts.set(list) });
  }

  provisionDemo() {
    this.api.provisionDemoAccounts().subscribe({ next: (list) => this.accounts.set(list) });
  }
}
