"use client";

import { FormEvent, useState } from "react";
import { CalendarPlus, Clock, XCircle } from "lucide-react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { ApiResponse, api, PageResponse } from "@/lib/api";
import type { Appointment, Patient, User } from "@/lib/types";
import { formatDateTime } from "@/lib/format";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { Dialog } from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Select } from "@/components/ui/select";

export default function SchedulePage() {
  const [open, setOpen] = useState(false);
  const queryClient = useQueryClient();

  const appointments = useQuery({
    queryKey: ["appointments"],
    queryFn: async () => (await api.get<ApiResponse<PageResponse<Appointment>>>("/appointments", { params: { size: 100 } })).data.data.content,
  });
  const patients = useQuery({
    queryKey: ["patients", "select"],
    queryFn: async () => (await api.get<ApiResponse<PageResponse<Patient>>>("/patients", { params: { size: 100 } })).data.data.content,
  });
  const users = useQuery({
    queryKey: ["users", "select"],
    queryFn: async () => (await api.get<ApiResponse<PageResponse<User>>>("/users", { params: { size: 100 } })).data.data.content,
  });

  const createAppointment = useMutation({
    mutationFn: async (payload: Record<string, FormDataEntryValue | string | null>) => api.post("/appointments", payload),
    onSuccess: async () => {
      setOpen(false);
      await queryClient.invalidateQueries({ queryKey: ["appointments"] });
    },
  });

  const cancelAppointment = useMutation({
    mutationFn: async (id: string) => api.put(`/appointments/${id}/cancel`),
    onSuccess: async () => queryClient.invalidateQueries({ queryKey: ["appointments"] }),
  });

  const rescheduleAppointment = useMutation({
    mutationFn: async ({ id, appointmentDate }: { id: string; appointmentDate: string }) => api.put(`/appointments/${id}/reschedule`, { appointmentDate }),
    onSuccess: async () => queryClient.invalidateQueries({ queryKey: ["appointments"] }),
  });

  function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const data = new FormData(event.currentTarget);
    createAppointment.mutate({
      patientId: data.get("patientId"),
      professionalId: data.get("professionalId"),
      appointmentDate: data.get("appointmentDate") ? new Date(String(data.get("appointmentDate"))).toISOString() : null,
      status: "SCHEDULED",
      notes: data.get("notes"),
    });
  }

  function onReschedule(appointment: Appointment) {
    const value = window.prompt("Nova data e hora no formato AAAA-MM-DDTHH:mm", appointment.appointmentDate.slice(0, 16));
    if (value) {
      rescheduleAppointment.mutate({ id: appointment.id, appointmentDate: new Date(value).toISOString() });
    }
  }

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h2 className="text-2xl font-semibold text-slate-950">Agenda</h2>
          <p className="mt-1 text-sm text-slate-500">Visão semanal com criação, cancelamento e reagendamento.</p>
        </div>
        <Button onClick={() => setOpen(true)}>
          <CalendarPlus className="h-4 w-4" />
          Nova consulta
        </Button>
      </div>
      <Card className="overflow-hidden">
        <div className="grid grid-cols-7 border-b border-border bg-slate-50 text-center text-xs font-semibold uppercase text-slate-500">
          {["Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom"].map((day) => <div key={day} className="px-3 py-3">{day}</div>)}
        </div>
        <div className="grid min-h-[520px] grid-cols-1 divide-y divide-border md:grid-cols-7 md:divide-x md:divide-y-0">
          {Array.from({ length: 7 }).map((_, index) => (
            <div key={index} className="space-y-3 bg-white p-3">
              {(appointments.data ?? []).filter((_, appointmentIndex) => appointmentIndex % 7 === index).map((appointment) => (
                <div key={appointment.id} className="rounded-md border border-blue-100 bg-blue-50 p-3">
                  <p className="font-medium text-slate-950">{appointment.patientName}</p>
                  <p className="mt-1 flex items-center gap-1 text-xs text-slate-500">
                    <Clock className="h-3 w-3" />
                    {formatDateTime(appointment.appointmentDate)}
                  </p>
                  <p className="mt-1 text-xs text-slate-500">{appointment.professionalName}</p>
                  <div className="mt-3 flex gap-2">
                    <Button className="h-8 px-2 text-xs" variant="outline" onClick={() => onReschedule(appointment)}>Reagendar</Button>
                    <Button className="h-8 px-2 text-xs" variant="ghost" onClick={() => cancelAppointment.mutate(appointment.id)}>
                      <XCircle className="h-3 w-3" />
                    </Button>
                  </div>
                </div>
              ))}
            </div>
          ))}
        </div>
      </Card>
      <Dialog open={open} title="Criar consulta" onClose={() => setOpen(false)}>
        <form onSubmit={onSubmit} className="grid gap-4 sm:grid-cols-2">
          <Select name="patientId" required>
            <option value="">Paciente</option>
            {(patients.data ?? []).map((patient) => <option key={patient.id} value={patient.id}>{patient.name}</option>)}
          </Select>
          <Select name="professionalId" required>
            <option value="">Profissional</option>
            {(users.data ?? []).filter((user) => user.role !== "SECRETARIA").map((user) => <option key={user.id} value={user.id}>{user.name}</option>)}
          </Select>
          <Input name="appointmentDate" type="datetime-local" required />
          <Input name="notes" placeholder="Observações" />
          <div className="flex justify-end gap-3 sm:col-span-2">
            <Button type="button" variant="outline" onClick={() => setOpen(false)}>Cancelar</Button>
            <Button disabled={createAppointment.isPending}>Salvar</Button>
          </div>
        </form>
      </Dialog>
    </div>
  );
}
