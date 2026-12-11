import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import {
  CustomerAccount,
  CustomerFeedback,
  DashboardSummary,
  EmployeeDto,
  Escalation,
  FinancialProduct,
  NotificationItem,
  ServiceCategory,
  ServiceRequest,
  SlaPolicy,
  TicketComment,
  TicketDetail,
  UserProfile
} from '../models/finserve.models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly api = environment.apiBaseUrl;

  constructor(private http: HttpClient) {}

  // Customer & Admin
  getMyProfile() {
    return this.http.get<UserProfile>(`${this.api}/customers/me`);
  }
  listEmployees(department?: string) {
    let params = new HttpParams();
    if (department) params = params.set('department', department);
    return this.http.get<EmployeeDto[]>(`${this.api}/customers/employees`, { params });
  }
  listAllUsers() {
    return this.http.get<UserProfile[]>(`${this.api}/customers/users`);
  }
  updateUserRole(userId: number, roleName: string) {
    return this.http.patch<UserProfile>(`${this.api}/customers/users/${userId}/role`, { roleName });
  }

  // Products & Accounts
  listProducts() {
    return this.http.get<FinancialProduct[]>(`${this.api}/products`);
  }
  getMyAccounts() {
    return this.http.get<CustomerAccount[]>(`${this.api}/products/accounts/me`);
  }
  provisionDemoAccounts() {
    return this.http.post<CustomerAccount[]>(`${this.api}/products/accounts/provision-demo`, {});
  }

  // Tickets
  getCategories() {
    return this.http.get<ServiceCategory[]>(`${this.api}/tickets/categories`);
  }
  createTicket(payload: { accountId: number; categoryId: number; subject: string; description: string; priority: string }) {
    return this.http.post<ServiceRequest>(`${this.api}/tickets`, payload);
  }
  searchTickets(status?: string, search?: string, page = 0, size = 20) {
    let params = new HttpParams().set('page', page).set('size', size);
    if (status) params = params.set('status', status);
    if (search) params = params.set('search', search);
    return this.http.get<{ content: ServiceRequest[]; totalElements: number }>(`${this.api}/tickets`, { params });
  }
  getTicketDetail(id: number) {
    return this.http.get<TicketDetail>(`${this.api}/tickets/${id}`);
  }
  assignTicket(id: number, payload: { employeeId: number; agentName: string; agentUserId: number }) {
    return this.http.patch<ServiceRequest>(`${this.api}/tickets/${id}/assign`, payload);
  }
  updateTicketStatus(id: number, payload: { status: string; reason?: string; resolutionNote?: string }) {
    return this.http.patch<ServiceRequest>(`${this.api}/tickets/${id}/status`, payload);
  }
  addComment(id: number, payload: { comment: string; visibility: 'CUSTOMER_VISIBLE' | 'INTERNAL' }) {
    return this.http.post<TicketComment>(`${this.api}/tickets/${id}/comments`, payload);
  }
  submitFeedback(id: number, payload: { rating: number; comments?: string }) {
    return this.http.post<CustomerFeedback>(`${this.api}/tickets/${id}/feedback`, payload);
  }
  getEscalations() {
    return this.http.get<Escalation[]>(`${this.api}/tickets/escalations`);
  }
  getSlaPolicies() {
    return this.http.get<SlaPolicy[]>(`${this.api}/tickets/sla-policies`);
  }
  updateSlaPolicy(id: number, resolutionMinutes: number) {
    return this.http.patch<SlaPolicy>(`${this.api}/tickets/sla-policies/${id}`, { resolutionMinutes });
  }
  getDashboardSummary() {
    return this.http.get<DashboardSummary>(`${this.api}/tickets/dashboard/summary`);
  }

  // Notifications
  getMyNotifications() {
    return this.http.get<NotificationItem[]>(`${this.api}/notifications/me`);
  }
  markNotificationRead(id: number) {
    return this.http.patch<NotificationItem>(`${this.api}/notifications/${id}/read`, {});
  }
  markAllNotificationsRead() {
    return this.http.patch<void>(`${this.api}/notifications/read-all`, {});
  }
}
