"use client";

import { useQuery } from "@tanstack/react-query";
import { CalendarCheck, TrendingUp, Users, WalletCards } from "lucide-react";
import { ApiResponse, api } from "@/lib/api";
import type { Dashboard } from "@/lib/types";
import { formatCurrency, formatDateTime } from "@/lib/format";
import { Card, CardContent, CardHeader } from "@/components/ui/card";
import { MetricCard } from "@/components/metric-card";

export default function DashboardPage() {
  const { data, isLoading } = useQuery({
    queryKey: ["dashboard"],
    queryFn: async () => (await api.get<ApiResponse<Dashboard>>("/dashboard")).data.data,
  });

  const dashboard = data ?? {
    todaysAppointments: 0,
    activePatients: 0,
    revenue: 0,
    expenses: 0,
    balance: 0,
    upcomingAppointments: [],
  };

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-semibold text-slate-950">Dashboard</h2>
        <p className="mt-1 text-sm text-slate-500">Indicadores operacionais consumidos diretamente da API.</p>
      </div>
      <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-4">
        <MetricCard title="Consultas hoje" value={String(dashboard.todaysAppointments)} helper={isLoading ? "Atualizando" : "Agenda do dia"} icon={CalendarCheck} />
        <MetricCard title="Pacientes ativos" value={String(dashboard.activePatients)} helper="Base total da clínica" icon={Users} />
        <MetricCard title="Faturamento" value={formatCurrency(dashboard.revenue)} helper="Receitas do mês" icon={TrendingUp} />
        <MetricCard title="Saldo" value={formatCurrency(dashboard.balance)} helper={`${formatCurrency(dashboard.expenses)} em despesas`} icon={WalletCards} />
      </div>
      <div className="grid gap-4 xl:grid-cols-[1.4fr_0.8fr]">
        <Card>
          <CardHeader>
            <h3 className="font-semibold text-slate-950">Fluxo financeiro</h3>
          </CardHeader>
          <CardContent>
            <div className="flex h-72 items-end gap-3">
              {[
                { label: "Receitas", value: Number(dashboard.revenue), color: "bg-secondary" },
                { label: "Despesas", value: Number(dashboard.expenses), color: "bg-red-500" },
                { label: "Saldo", value: Math.max(Number(dashboard.balance), 0), color: "bg-primary" },
              ].map((item) => {
                const max = Math.max(Number(dashboard.revenue), Number(dashboard.expenses), Number(dashboard.balance), 1);
                return (
                  <div key={item.label} className="flex flex-1 flex-col items-center gap-3">
                    <div className="flex h-56 w-full items-end rounded-md bg-slate-50 p-2">
                      <div className={`w-full rounded-md ${item.color}`} style={{ height: `${Math.max((item.value / max) * 100, 8)}%` }} />
                    </div>
                    <span className="text-xs font-medium text-slate-500">{item.label}</span>
                  </div>
                );
              })}
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardHeader>
            <h3 className="font-semibold text-slate-950">Próximos atendimentos</h3>
          </CardHeader>
          <CardContent className="space-y-3">
            {dashboard.upcomingAppointments.length === 0 ? (
              <p className="text-sm text-slate-500">Nenhum atendimento próximo.</p>
            ) : dashboard.upcomingAppointments.map((appointment) => (
              <div key={appointment.id} className="rounded-md border border-border p-3">
                <p className="font-medium text-slate-950">{appointment.patientName}</p>
                <p className="mt-1 text-sm text-slate-500">{appointment.professionalName} · {formatDateTime(appointment.appointmentDate)}</p>
              </div>
            ))}
          </CardContent>
        </Card>
      </div>
    </div>
  );
}
