import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { EmployeeDto, TicketDetail } from '../../core/models/finserve.models';

@Component({
  selector: 'app-ticket-detail',
  standalone: true,
  imports: [
    CommonModule, FormsModule, MatCardModule, MatFormFieldModule,
    MatInputModule, MatSelectModule, MatButtonModule, MatSnackBarModule
  ],
  template: `
    @if (detail(); as d) {
      <div class="header-row">
        <div>
          <h2>{{ d.ticket.ticketNumber }} — {{ d.ticket.subject }}</h2>
          <p class="meta">
            Category: <strong>{{ d.ticket.category?.name }}</strong> •
            Account: <strong>{{ d.ticket.syntheticAccountRef }}</strong> •
            Priority: <strong>{{ d.ticket.priority }}</strong> •
            SLA Due: <strong>{{ d.ticket.dueAt | date:'medium' }}</strong>
          </p>
        </div>
        <span class="status-pill">{{ d.ticket.status }}</span>
      </div>

      <div class="grid">
        <div class="left-col">
          <mat-card class="card">
            <h3>Description</h3>
            <p>{{ d.ticket.description }}</p>
            @if (d.ticket.resolutionNote) {
              <div class="resolution-box">
                <strong>Resolution Note:</strong>
                <p>{{ d.ticket.resolutionNote }}</p>
              </div>
            }
          </mat-card>

          <mat-card class="card">
            <h3>Comments &amp; Investigation Notes</h3>
            @for (c of d.comments; track c.id) {
              <div class="comment" [class.internal]="c.visibility === 'INTERNAL'">
                <div class="c-head">
                  <strong>{{ c.authorName }}</strong> ({{ c.visibility }})
                  <span>{{ c.createdAt | date:'short' }}</span>
                </div>
                <p>{{ c.comment }}</p>
              </div>
            }
            <div class="add-comment">
              <mat-form-field appearance="outline" class="full">
                <mat-label>Add comment</mat-label>
                <textarea matInput rows="2" [(ngModel)]="newComment"></textarea>
              </mat-form-field>
              @if (!auth.hasRole('ROLE_CUSTOMER')) {
                <mat-form-field appearance="outline">
                  <mat-label>Visibility</mat-label>
                  <mat-select [(ngModel)]="commentVisibility">
                    <mat-option value="CUSTOMER_VISIBLE">Customer Visible</mat-option>
                    <mat-option value="INTERNAL">Internal Note Only</mat-option>
                  </mat-select>
                </mat-form-field>
              }
              <button mat-flat-button color="primary" (click)="postComment()">Post Comment</button>
            </div>
          </mat-card>

          @if (auth.hasRole('ROLE_CUSTOMER') && (d.ticket.status === 'RESOLVED' || d.ticket.status === 'CLOSED')) {
            <mat-card class="card">
              <h3>Customer Satisfaction Feedback</h3>
              @if (d.feedback) {
                <p>Thank you! You rated this resolution <strong>{{ d.feedback.rating }} / 5</strong>.</p>
                <p>{{ d.feedback.comments }}</p>
              } @else {
                <div class="feedback-row">
                  <mat-form-field appearance="outline">
                    <mat-label>Rating (1-5)</mat-label>
                    <mat-select [(ngModel)]="rating">
                      <mat-option [value]="5">5 — Excellent</mat-option>
                      <mat-option [value]="4">4 — Good</mat-option>
                      <mat-option [value]="3">3 — Average</mat-option>
                      <mat-option [value]="2">2 — Poor</mat-option>
                      <mat-option [value]="1">1 — Very Poor</mat-option>
                    </mat-select>
                  </mat-form-field>
                  <mat-form-field appearance="outline" class="full">
                    <mat-label>Feedback Comments</mat-label>
                    <input matInput [(ngModel)]="feedbackComments">
                  </mat-form-field>
                  <button mat-flat-button color="primary" (click)="submitFeedback()">Submit Rating</button>
                </div>
              }
            </mat-card>
          }
        </div>

        <div class="right-col">
          @if (!auth.hasRole('ROLE_CUSTOMER')) {
            <mat-card class="card">
              <h3>Workflow Actions</h3>
              <p>Assigned Agent: <strong>{{ d.ticket.assignedAgentName || 'Unassigned' }}</strong></p>

              @if (auth.hasRole('ROLE_SUPERVISOR', 'ROLE_ADMIN')) {
                <div class="action-block">
                  <mat-form-field appearance="outline" class="full">
                    <mat-label>Assign / Reassign Agent</mat-label>
                    <mat-select [(ngModel)]="selectedEmployeeId">
                      @for (emp of employees(); track emp.employeeId) {
                        <mat-option [value]="emp.employeeId">{{ emp.fullName }} ({{ emp.departmentName }})</mat-option>
                      }
                    </mat-select>
                  </mat-form-field>
                  <button mat-stroked-button color="primary" (click)="assignAgent()">Assign Agent</button>
                </div>
              }

              <div class="action-block">
                <mat-form-field appearance="outline" class="full">
                  <mat-label>Transition Status</mat-label>
                  <mat-select [(ngModel)]="nextStatus">
                    <mat-option value="IN_PROGRESS">IN_PROGRESS</mat-option>
                    <mat-option value="WAITING_FOR_CUSTOMER">WAITING_FOR_CUSTOMER</mat-option>
                    <mat-option value="RESOLVED">RESOLVED</mat-option>
                    <mat-option value="CLOSED">CLOSED</mat-option>
                    <mat-option value="ESCALATED">ESCALATED</mat-option>
                  </mat-select>
                </mat-form-field>
                @if (nextStatus === 'RESOLVED') {
                  <mat-form-field appearance="outline" class="full">
                    <mat-label>Mandatory Resolution Note</mat-label>
                    <textarea matInput rows="2" [(ngModel)]="resolutionNote"></textarea>
                  </mat-form-field>
                }
                <button mat-flat-button color="primary" (click)="changeStatus()">Update Status</button>
              </div>
            </mat-card>
          }

          <mat-card class="card">
            <h3>Audit Timeline</h3>
            @for (h of d.history; track h.id) {
              <div class="hist-item">
                <strong>{{ h.newStatus }}</strong>
                <div class="meta">{{ h.changedByName }} • {{ h.changedAt | date:'short' }}</div>
                <div class="reason">{{ h.reason }}</div>
              </div>
            }
          </mat-card>
        </div>
      </div>
    }
  `,
  styles: [`
    .header-row { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 16px; }
    h2 { margin: 0; color: #0b2545; }
    .meta { color: #64748b; font-size: 13px; margin: 4px 0 0; }
    .status-pill { background: #e0f2fe; color: #0369a1; padding: 6px 14px; border-radius: 999px; font-weight: 700; }
    .grid { display: grid; grid-template-columns: 2fr 1fr; gap: 20px; }
    .card { padding: 20px; margin-bottom: 16px; }
    .resolution-box { background: #dcfce7; padding: 12px; border-radius: 8px; margin-top: 12px; }
    .comment { padding: 10px; border-left: 3px solid #0284c7; background: #f8fafc; margin-bottom: 10px; border-radius: 4px; }
    .comment.internal { border-left-color: #d97706; background: #fffbeb; }
    .c-head { display: flex; justify-content: space-between; font-size: 12px; color: #475569; margin-bottom: 4px; }
    .full { width: 100%; }
    .action-block { margin-top: 16px; padding-top: 12px; border-top: 1px solid #e2e8f0; }
    .hist-item { padding: 8px 0; border-bottom: 1px solid #f1f5f9; }
    .reason { font-size: 13px; color: #334155; }
    .feedback-row { display: flex; flex-direction: column; gap: 10px; }
    @media (max-width: 900px) { .grid { grid-template-columns: 1fr; } }
  `]
})
export class TicketDetailComponent implements OnInit {
  detail = signal<TicketDetail | null>(null);
  employees = signal<EmployeeDto[]>([]);
  ticketId = 0;

  newComment = '';
  commentVisibility: 'CUSTOMER_VISIBLE' | 'INTERNAL' = 'CUSTOMER_VISIBLE';
  selectedEmployeeId: number | null = null;
  nextStatus = 'IN_PROGRESS';
  resolutionNote = '';
  rating = 5;
  feedbackComments = '';

  constructor(
    private route: ActivatedRoute,
    private api: ApiService,
    public auth: AuthService,
    private snack: MatSnackBar
  ) {}

  ngOnInit() {
    this.ticketId = Number(this.route.snapshot.paramMap.get('id'));
    this.load();
    if (this.auth.hasRole('ROLE_SUPERVISOR', 'ROLE_ADMIN')) {
      this.api.listEmployees().subscribe({ next: (emps) => this.employees.set(emps.filter(e => e.role === 'ROLE_AGENT')) });
    }
  }

  load() {
    this.api.getTicketDetail(this.ticketId).subscribe({ next: (d) => this.detail.set(d) });
  }

  postComment() {
    if (!this.newComment.trim()) return;
    this.api.addComment(this.ticketId, { comment: this.newComment, visibility: this.commentVisibility }).subscribe({
      next: () => {
        this.newComment = '';
        this.load();
      }
    });
  }

  assignAgent() {
    const emp = this.employees().find(e => e.employeeId === this.selectedEmployeeId);
    if (!emp) return;
    this.api.assignTicket(this.ticketId, {
      employeeId: emp.employeeId,
      agentName: emp.fullName,
      agentUserId: emp.userId
    }).subscribe({
      next: () => {
        this.snack.open('Ticket assigned to ' + emp.fullName, 'Close', { duration: 3000 });
        this.load();
      }
    });
  }

  changeStatus() {
    this.api.updateTicketStatus(this.ticketId, {
      status: this.nextStatus,
      resolutionNote: this.resolutionNote
    }).subscribe({
      next: () => {
        this.snack.open('Status updated to ' + this.nextStatus, 'Close', { duration: 3000 });
        this.load();
      },
      error: (err) => this.snack.open(err?.error?.message || 'Status update failed', 'Close', { duration: 4000 })
    });
  }

  submitFeedback() {
    this.api.submitFeedback(this.ticketId, { rating: this.rating, comments: this.feedbackComments }).subscribe({
      next: () => {
        this.snack.open('Thank you for your feedback!', 'Close', { duration: 3000 });
        this.load();
      },
      error: (err) => this.snack.open(err?.error?.message || 'Feedback failed', 'Close', { duration: 4000 })
    });
  }
}
