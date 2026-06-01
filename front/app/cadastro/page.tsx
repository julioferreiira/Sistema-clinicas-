"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { FormEvent, useState } from "react";
import { api, ApiResponse } from "@/lib/api";
import { persistSession } from "@/lib/auth";
import type { AuthResponse } from "@/lib/types";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";

export default function RegisterPage() {
  const router = useRouter();
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setLoading(true);
    setError("");
    const data = new FormData(event.currentTarget);
    try {
      const response = await api.post<ApiResponse<AuthResponse>>("/auth/register", {
        clinicName: data.get("clinicName"),
        name: data.get("name"),
        email: data.get("email"),
        password: data.get("password"),
      });
      persistSession(response.data.data);
      router.push("/dashboard");
    } catch {
      setError("Não foi possível criar a clínica. Verifique os dados e tente novamente.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="grid min-h-screen place-items-center bg-background px-4">
      <form onSubmit={onSubmit} className="w-full max-w-xl rounded-lg border border-border bg-white p-8 shadow-soft">
        <Link href="/" className="text-xl font-semibold text-slate-950">ClinicFlow</Link>
        <h1 className="mt-8 text-2xl font-semibold text-slate-950">Cadastrar clínica</h1>
        <div className="mt-6 grid gap-4 sm:grid-cols-2">
          <Input className="sm:col-span-2" name="clinicName" placeholder="Nome da clínica" required />
          <Input name="name" placeholder="Seu nome" required />
          <Input name="email" type="email" placeholder="email@clinica.com" required />
          <Input className="sm:col-span-2" name="password" type="password" placeholder="Senha com no mínimo 8 caracteres" required minLength={8} />
        </div>
        {error ? <p className="mt-4 text-sm text-red-600">{error}</p> : null}
        <Button className="mt-6 w-full" disabled={loading}>{loading ? "Criando..." : "Criar clínica"}</Button>
        <p className="mt-5 text-sm text-slate-500">
          Já usa ClinicFlow? <Link className="font-medium text-primary" href="/login">Entrar</Link>
        </p>
      </form>
    </main>
  );
}
