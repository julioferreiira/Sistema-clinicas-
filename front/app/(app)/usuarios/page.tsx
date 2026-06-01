"use client";

import { FormEvent, useState } from "react";
import { Plus } from "lucide-react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { ApiResponse, api, PageResponse } from "@/lib/api";
import type { User } from "@/lib/types";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { Dialog } from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Select } from "@/components/ui/select";

export default function UsersPage() {
  const [open, setOpen] = useState(false);
  const queryClient = useQueryClient();
  const users = useQuery({
    queryKey: ["users"],
    queryFn: async () => (await api.get<ApiResponse<PageResponse<User>>>("/users")).data.data.content,
  });
  const createUser = useMutation({
    mutationFn: async (payload: Record<string, FormDataEntryValue | null>) => api.post("/users", payload),
    onSuccess: async () => {
      setOpen(false);
      await queryClient.invalidateQueries({ queryKey: ["users"] });
    },
  });

  function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const data = new FormData(event.currentTarget);
    createUser.mutate({
      name: data.get("name"),
      email: data.get("email"),
      password: data.get("password"),
      role: data.get("role"),
    });
  }

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h2 className="text-2xl font-semibold text-slate-950">Usuários</h2>
          <p className="mt-1 text-sm text-slate-500">Equipe e permissões da clínica.</p>
        </div>
        <Button onClick={() => setOpen(true)}><Plus className="h-4 w-4" />Novo usuário</Button>
      </div>
      <Card className="overflow-hidden">
        <table className="w-full text-left text-sm">
          <thead className="bg-slate-50 text-xs uppercase text-slate-500">
            <tr><th className="px-4 py-3">Nome</th><th className="px-4 py-3">Email</th><th className="px-4 py-3">Role</th><th className="px-4 py-3">Status</th></tr>
          </thead>
          <tbody className="divide-y divide-border">
            {(users.data ?? []).map((user) => (
              <tr key={user.id}>
                <td className="px-4 py-3 font-medium text-slate-950">{user.name}</td>
                <td className="px-4 py-3 text-slate-500">{user.email}</td>
                <td className="px-4 py-3 text-slate-500">{user.role}</td>
                <td className="px-4 py-3 text-slate-500">{user.active ? "Ativo" : "Inativo"}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>
      <Dialog open={open} title="Criar usuário" onClose={() => setOpen(false)}>
        <form onSubmit={onSubmit} className="grid gap-4 sm:grid-cols-2">
          <Input name="name" placeholder="Nome" required />
          <Input name="email" type="email" placeholder="Email" required />
          <Input name="password" type="password" placeholder="Senha inicial" required minLength={8} />
          <Select name="role"><option value="SECRETARIA">Secretaria</option><option value="PROFISSIONAL">Profissional</option><option value="ADMIN">Admin</option></Select>
          <div className="flex justify-end gap-3 sm:col-span-2">
            <Button type="button" variant="outline" onClick={() => setOpen(false)}>Cancelar</Button>
            <Button disabled={createUser.isPending}>Salvar</Button>
          </div>
        </form>
      </Dialog>
    </div>
  );
}
