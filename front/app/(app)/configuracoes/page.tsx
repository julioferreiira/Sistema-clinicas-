"use client";

import { FormEvent } from "react";
import { Save } from "lucide-react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { ApiResponse, api } from "@/lib/api";
import type { Tenant } from "@/lib/types";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader } from "@/components/ui/card";
import { Input } from "@/components/ui/input";

export default function SettingsPage() {
  const queryClient = useQueryClient();
  const tenant = useQuery({
    queryKey: ["tenant"],
    queryFn: async () => (await api.get<ApiResponse<Tenant>>("/tenants/me")).data.data,
  });
  const updateTenant = useMutation({
    mutationFn: async (payload: { name: string }) => api.put("/tenants/me", payload),
    onSuccess: async () => queryClient.invalidateQueries({ queryKey: ["tenant"] }),
  });

  function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const data = new FormData(event.currentTarget);
    updateTenant.mutate({ name: String(data.get("name") ?? "") });
  }

  return (
    <div className="space-y-5">
      <div>
        <h2 className="text-2xl font-semibold text-slate-950">Configurações</h2>
        <p className="mt-1 text-sm text-slate-500">Dados do tenant e plano contratado.</p>
      </div>
      <Card className="max-w-2xl">
        <CardHeader><h3 className="font-semibold text-slate-950">Clínica</h3></CardHeader>
        <CardContent>
          <form onSubmit={onSubmit} className="space-y-4">
            <Input name="name" defaultValue={tenant.data?.name ?? ""} placeholder="Nome da clínica" required />
            <div className="grid gap-4 sm:grid-cols-2">
              <Input value={tenant.data?.slug ?? ""} readOnly />
              <Input value={tenant.data?.plan ?? ""} readOnly />
            </div>
            <Button disabled={updateTenant.isPending}><Save className="h-4 w-4" />Salvar</Button>
          </form>
        </CardContent>
      </Card>
    </div>
  );
}
