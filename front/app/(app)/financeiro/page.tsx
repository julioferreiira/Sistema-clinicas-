"use client";

import { FormEvent, useState } from "react";
import { Plus, Search } from "lucide-react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { ApiResponse, api, PageResponse } from "@/lib/api";
import type { FinancialEntry } from "@/lib/types";
import { formatCurrency } from "@/lib/format";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { Dialog } from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Select } from "@/components/ui/select";

type Summary = { income: number; expense: number; balance: number };

export default function FinancialPage() {
  const [search, setSearch] = useState("");
  const [open, setOpen] = useState(false);
  const queryClient = useQueryClient();

  const entries = useQuery({
    queryKey: ["financial", search],
    queryFn: async () => (await api.get<ApiResponse<PageResponse<FinancialEntry>>>("/financial-entries", { params: { search } })).data.data,
  });
  const summary = useQuery({
    queryKey: ["financial-summary"],
    queryFn: async () => (await api.get<ApiResponse<Summary>>("/financial-entries/summary")).data.data,
  });
  const createEntry = useMutation({
    mutationFn: async (payload: Record<string, FormDataEntryValue | null>) => api.post("/financial-entries", payload),
    onSuccess: async () => {
      setOpen(false);
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ["financial"] }),
        queryClient.invalidateQueries({ queryKey: ["financial-summary"] }),
      ]);
    },
  });

  function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const data = new FormData(event.currentTarget);
    createEntry.mutate({
      type: data.get("type"),
      description: data.get("description"),
      amount: data.get("amount"),
      category: data.get("category"),
      date: data.get("date"),
    });
  }

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h2 className="text-2xl font-semibold text-slate-950">Financeiro</h2>
          <p className="mt-1 text-sm text-slate-500">Receitas, despesas e saldo operacional.</p>
        </div>
        <Button onClick={() => setOpen(true)}>
          <Plus className="h-4 w-4" />
          Novo lançamento
        </Button>
      </div>
      <div className="grid gap-4 md:grid-cols-3">
        <Card><CardContent><p className="text-sm text-slate-500">Receitas</p><strong className="mt-2 block text-2xl text-emerald-600">{formatCurrency(summary.data?.income ?? 0)}</strong></CardContent></Card>
        <Card><CardContent><p className="text-sm text-slate-500">Despesas</p><strong className="mt-2 block text-2xl text-red-600">{formatCurrency(summary.data?.expense ?? 0)}</strong></CardContent></Card>
        <Card><CardContent><p className="text-sm text-slate-500">Saldo</p><strong className="mt-2 block text-2xl text-slate-950">{formatCurrency(summary.data?.balance ?? 0)}</strong></CardContent></Card>
      </div>
      <Card className="overflow-hidden">
        <div className="flex items-center gap-3 border-b border-border p-4">
          <Search className="h-4 w-4 text-slate-400" />
          <Input value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Buscar descrição" />
        </div>
        <table className="w-full text-left text-sm">
          <thead className="bg-slate-50 text-xs uppercase text-slate-500">
            <tr><th className="px-4 py-3">Descrição</th><th className="px-4 py-3">Categoria</th><th className="px-4 py-3">Tipo</th><th className="px-4 py-3">Valor</th></tr>
          </thead>
          <tbody className="divide-y divide-border">
            {(entries.data?.content ?? []).map((entry) => (
              <tr key={entry.id}>
                <td className="px-4 py-3 font-medium text-slate-950">{entry.description}</td>
                <td className="px-4 py-3 text-slate-500">{entry.category}</td>
                <td className="px-4 py-3 text-slate-500">{entry.type === "INCOME" ? "Receita" : "Despesa"}</td>
                <td className="px-4 py-3 text-slate-950">{formatCurrency(entry.amount)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>
      <Dialog open={open} title="Novo lançamento" onClose={() => setOpen(false)}>
        <form onSubmit={onSubmit} className="grid gap-4 sm:grid-cols-2">
          <Select name="type" required><option value="INCOME">Receita</option><option value="EXPENSE">Despesa</option></Select>
          <Input name="amount" type="number" step="0.01" min="0.01" placeholder="Valor" required />
          <Input name="description" placeholder="Descrição" required />
          <Input name="category" placeholder="Categoria" required />
          <Input name="date" type="date" required />
          <div className="flex justify-end gap-3 sm:col-span-2">
            <Button type="button" variant="outline" onClick={() => setOpen(false)}>Cancelar</Button>
            <Button disabled={createEntry.isPending}>Salvar</Button>
          </div>
        </form>
      </Dialog>
    </div>
  );
}
