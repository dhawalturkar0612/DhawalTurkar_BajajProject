export interface AuthResponse {
  token: string;
  userId: number;
  customerId?: number;
  employeeId?: number;
  fullName: string;
  email: string;
  role: 'ROLE_CUSTOMER' | 'ROLE_AGENT' | 'ROLE_SUPERVISOR' | 'ROLE_ADMIN';
}

export interface UserProfile {
  userId: number;
  customerId?: number;
  employeeId?: number;
  fullName: string;
  email: string;
  role: string;
  active: boolean;
  phoneMasked?: string;
  city?: string;
  customerCode?: string;
  employeeCode?: string;
  departmentName?: string;
}

export interface EmployeeDto {
  employeeId: number;
  userId: number;
  fullName: string;
  email: string;
  employeeCode: string;
  departmentName: string;
  role: string;
  active: boolean;
}

export interface FinancialProduct {
  id: number;
  productType: { id: number; code: string; name: string };
  productName: string;
  description: string;
  active: boolean;
}

export interface CustomerAccount {
  id: number;
  customerId: number;
  productId: number;
  productName: string;
  productTypeCode: string;
  productTypeName: string;
  syntheticAccountRef: string;
  status: string;
  principalOrLimit: number;
  outstandingOrBalance: number;
}

export interface ServiceCategory {
  id: number;
  name: string;
  departmentName: string;
  description: string;
  active: boolean;
}

export interface SlaPolicy {
  id: number;
  category: ServiceCategory;
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
  resolutionMinutes: number;
  active: boolean;
}

export interface ServiceRequest {
  id: number;
  ticketNumber: string;
  customerId: number;
  customerUserId: number;
  accountId: number;
  syntheticAccountRef: string;
  category: ServiceCategory;
  assignedEmployeeId?: number;
  assignedAgentName?: string;
  subject: string;
  description: string;
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
  status: string;
  resolutionNote?: string;
  slaBreached: boolean;
  createdAt: string;
  updatedAt: string;
  dueAt?: string;
  resolvedAt?: string;
}

export interface TicketComment {
  id: number;
  ticketId: number;
  authorId: number;
  authorName: string;
  authorRole: string;
  comment: string;
  visibility: 'CUSTOMER_VISIBLE' | 'INTERNAL';
  createdAt: string;
}

export interface TicketHistory {
  id: number;
  ticketId: number;
  oldStatus?: string;
  newStatus: string;
  changedBy: number;
  changedByName: string;
  reason: string;
  changedAt: string;
}

export interface CustomerFeedback {
  id: number;
  ticketId: number;
  customerId: number;
  rating: number;
  comments?: string;
  submittedAt: string;
}

export interface TicketDetail {
  ticket: ServiceRequest;
  comments: TicketComment[];
  history: TicketHistory[];
  feedback?: CustomerFeedback;
}

export interface Escalation {
  id: number;
  ticketId: number;
  ticketNumber: string;
  escalatedTo: string;
  reason: string;
  status: string;
  escalatedAt: string;
}

export interface NotificationItem {
  id: number;
  recipientId: number;
  ticketId?: number;
  ticketNumber?: string;
  eventType: string;
  message: string;
  read: boolean;
  readAt?: string;
  createdAt: string;
}

export interface DashboardSummary {
  totalTickets: number;
  openBacklog: number;
  inProgress: number;
  resolved: number;
  slaBreached: number;
  avgResolutionHours: number;
  csatAverage: number;
  csatResponses: number;
}
