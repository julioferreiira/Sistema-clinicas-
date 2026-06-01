export type User = {
  id: string;
  tenantId: string;
  name: string;
  email: string;
  role: "ADMIN" | "SECRETARIA" | "PROFISSIONAL";
  active: boolean;
};

export type Tenant = {
  id: string;
  name: string;
  slug: string;
  plan: string;
  active: boolean;
};

export type AuthResponse = {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresInSeconds: number;
  user: User;
  tenant: Tenant;
};

export type Patient = {
  id: string;
  name: string;
  phone?: string;
  email?: string;
  cpf?: string;
  birthDate?: string;
  notes?: string;
};

export type Appointment = {
  id: string;
  patientId: string;
  patientName: string;
  professionalId: string;
  professionalName: string;
  appointmentDate: string;
  status: "SCHEDULED" | "CONFIRMED" | "COMPLETED" | "CANCELLED" | "NO_SHOW";
  notes?: string;
};

export type FinancialEntry = {
  id: string;
  type: "INCOME" | "EXPENSE";
  description: string;
  amount: number;
  category: string;
  date: string;
};

export type Dashboard = {
  todaysAppointments: number;
  activePatients: number;
  revenue: number;
  expenses: number;
  balance: number;
  upcomingAppointments: Appointment[];
};
