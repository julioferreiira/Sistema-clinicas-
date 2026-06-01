"use client";

import { FormEvent, useState } from "react";
import { Plus, Search } from "lucide-react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { ApiResponse, api, PageResponse } from "@/lib/api";
import type { Patient } from "@/lib/types";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { Dialog } from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";

export default function PatientsPage() {
  const [search, setSearch] = useState("");
  const [open, setOpen] = useState(false);
  const queryClient = useQueryClient();

  const { data } = useQuery({
    queryKey: ["patients", search],
    queryFn: async () => (await api.get<ApiResponse<PageResponse<Patient>>>("/patients", { params: { search } })).data.data,
  });

  const createPatient = useMutation({
    mutationFn: async (payload: Record<string, FormDataEntryValue | null>) => api.post("/patients", payload),
    onSuccess: async () => {
      setOpen(false);
      await queryClient.invalidateQueries({ queryKey: ["patients"] });
    },
  });

  function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const data = new FormData(event.currentTarget);
    createPatient.mutate({
      name: data.get("name"),
      phone: data.get("phone"),
      email: data.get("email"),
      cpf: data.get("cpf"),
      birthDate: data.get("birthDate"),
      notes: data.get("notes"),
    });
  }

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h2 className="text-2xl font-semibold text-slate-950">Pacientes</h2>
          <p className="mt-1 text-sm text-slate-500">Busca, cadastro e histórico básico por tenant.</p>
        </div>
        <Button onClick={() => setOpen(true)}>
          <Plus className="h-4 w-4" />
          Novo paciente
        </Button>
      </div>
      <Card className="overflow-hidden">
        <div className="flex items-center gap-3 border-b border-border p-4">
          <Search className="h-4 w-4 text-slate-400" />
          <Input value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Buscar por nome, CPF, telefone ou email" />
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead className="bg-slate-50 text-xs uppercase text-slate-500">
              <tr>
                <th className="px-4 py-3">Nome</th>
                <th className="px-4 py-3">Telefone</th>
                <th className="px-4 py-3">Email</th>
                <th className="px-4 py-3">CPF</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-border">
              {(data?.content ?? []).map((patient) => (
                <tr key={patient.id} className="bg-white">
                  <td className="px-4 py-3 font-medium text-slate-950">{patient.name}</td>
                  <td className="px-4 py-3 text-slate-500">{patient.phone || "-"}</td>
                  <td className="px-4 py-3 text-slate-500">{patient.email || "-"}</td>
                  <td className="px-4 py-3 text-slate-500">{patient.cpf || "-"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        <div className="border-t border-border px-4 py-3 text-sm text-slate-500">
          {data?.totalElements ?? 0} pacientes encontrados
        </div>
      </Card>
      <Dialog open={open} title="Cadastrar paciente" onClose={() => setOpen(false)}>
        <form onSubmit={onSubmit} className="grid gap-4 sm:grid-cols-2">
          <Input name="name" placeholder="Nome completo" required />
          <Input name="phone" placeholder="Telefone" />
          <Input name="email" type="email" placeholder="Email" />
          <Input name="cpf" placeholder="CPF" />
          <Input name="birthDate" type="date" />
          <Input name="notes" placeholder="Observações" />
          <div className="flex justify-end gap-3 sm:col-span-2">
            <Button type="button" variant="outline" onClick={() => setOpen(false)}>Cancelar</Button>
            <Button disabled={createPatient.isPending}>Salvar</Button>
          </div>
        </form>
      </Dialog>
    </div>
  );
}
