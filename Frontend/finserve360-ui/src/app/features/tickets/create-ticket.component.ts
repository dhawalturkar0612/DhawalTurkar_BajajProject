import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { ApiService } from '../../core/services/api.service';
import { CustomerAccount, ServiceCategory } from '../../core/models/finserve.models';

@Component({
  selector: 'app-create-ticket',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, MatCardModule, MatFormFieldModule,
    MatInputModule, MatSelectModule, MatButtonModule, MatSnackBarModule
  ],
  template: `
    <h2>Raise a Service Request</h2>
    <mat-card class="form-card">
      <form [formGroup]="form" (ngSubmit)="submit()" class="form-col">
        <mat-form-field appearance="outline">
          <mat-label>Select Product / Account</mat-label>
          <mat-select formControlName="accountId">
            @for (acc of accounts(); track acc.id) {
              <mat-option [value]="acc.id">{{ acc.productName }} ({{ acc.syntheticAccountRef }})</mat-option>
            }
          </mat-select>
        </mat-form-field>

        <mat-form-field appearance="outline">
          <mat-label>Service Category</mat-label>
          <mat-select formControlName="categoryId">
            @for (cat of categories(); track cat.id) {
              <mat-option [value]="cat.id">{{ cat.name }} — {{ cat.departmentName }}</mat-option>
            }
          </mat-select>
        </mat-form-field>

        <mat-form-field appearance="outline">
          <mat-label>Priority</mat-label>
          <mat-select formControlName="priority">
            <mat-option value="LOW">LOW (48 hrs SLA)</mat-option>
            <mat-option value="MEDIUM">MEDIUM (24 hrs SLA)</mat-option>
            <mat-option value="HIGH">HIGH (8 hrs SLA)</mat-option>
            <mat-option value="CRITICAL">CRITICAL (4 hrs SLA)</mat-option>
          </mat-select>
        </mat-form-field>

        <mat-form-field appearance="outline">
          <mat-label>Subject</mat-label>
          <input matInput formControlName="subject" placeholder="e.g., Duplicate EMI deduction query">
        </mat-form-field>

        <mat-form-field appearance="outline">
          <mat-label>Description</mat-label>
          <textarea matInput rows="4" formControlName="description" placeholder="Describe your query with synthetic details..."></textarea>
        </mat-form-field>

        <button mat-flat-button color="primary" type="submit" [disabled]="form.invalid || submitting()">
          {{ submitting() ? 'Submitting...' : 'Submit Service Request' }}
        </button>
      </form>
    </mat-card>
  `,
  styles: [`
    h2 { color: #0b2545; margin-bottom: 16px; }
    .form-card { max-width: 640px; padding: 24px; }
    .form-col { display: flex; flex-direction: column; gap: 14px; }
  `]
})
export class CreateTicketComponent implements OnInit {
  accounts = signal<CustomerAccount[]>([]);
  categories = signal<ServiceCategory[]>([]);
  submitting = signal(false);
  form;

  constructor(
    private fb: FormBuilder,
    private api: ApiService,
    private route: ActivatedRoute,
    private router: Router,
    private snack: MatSnackBar
  ) {
    this.form = this.fb.group({
      accountId: [null as number | null, Validators.required],
      categoryId: [null as number | null, Validators.required],
      priority: ['HIGH', Validators.required],
      subject: ['', [Validators.required, Validators.minLength(4)]],
      description: ['', [Validators.required, Validators.minLength(10)]]
    });
  }

  ngOnInit() {
    const preselected = Number(this.route.snapshot.queryParamMap.get('accountId'));
    this.api.getMyAccounts().subscribe({
      next: (list) => {
        if (list.length === 0) {
          this.api.provisionDemoAccounts().subscribe({
            next: (seeded) => {
              this.accounts.set(seeded);
              if (seeded.length > 0) this.form.patchValue({ accountId: seeded[0].id });
            }
          });
          return;
        }
        this.accounts.set(list);
        if (preselected) {
          this.form.patchValue({ accountId: preselected });
        } else {
          this.form.patchValue({ accountId: list[0].id });
        }
      }
    });
    this.api.getCategories().subscribe({ next: (cats) => this.categories.set(cats) });
  }

  submit() {
    if (this.form.invalid) return;
    this.submitting.set(true);
    const v = this.form.value;
    this.api.createTicket({
      accountId: v.accountId!,
      categoryId: v.categoryId!,
      priority: v.priority!,
      subject: v.subject!,
      description: v.description!
    }).subscribe({
      next: (t) => {
        this.submitting.set(false);
        this.snack.open(`Ticket ${t.ticketNumber} created!`, 'Close', { duration: 3500 });
        this.router.navigate(['/tickets', t.id]);
      },
      error: (err) => {
        this.submitting.set(false);
        this.snack.open(err?.error?.message || 'Failed to create ticket', 'Close', { duration: 4000 });
      }
    });
  }
}
