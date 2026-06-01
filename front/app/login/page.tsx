"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { FormEvent, useState } from "react";
import { api, ApiResponse } from "@/lib/api";
import { persistSession } from "@/lib/auth";
import type { AuthResponse } from "@/lib/types";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";

export default function LoginPage() {
  const router = useRouter();
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setLoading(true);
    setError("");
    const data = new FormData(event.currentTarget);
    try {
      const response = await api.post<ApiResponse<AuthResponse>>("/auth/login", {
        email: data.get("email"),
        password: data.get("password"),
      });
      persistSession(response.data.data);
      router.push("/dashboard");
    } catch {
      setError("Não foi possível entrar com essas credenciais.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="grid min-h-screen place-items-center bg-background px-4">
      <form onSubmit={onSubmit} className="w-full max-w-md rounded-lg border border-border bg-white p-8 shadow-soft">
        <Link href="/" className="text-xl font-semibold text-slate-950">ClinicFlow</Link>
        <h1 className="mt-8 text-2xl font-semibold text-slate-950">Entrar</h1>
        <div className="mt-6 space-y-4">
          <Input name="email" type="email" placeholder="email@clinica.com" required />
          <Input name="password" type="password" placeholder="Senha" required />
        </div>
        {error ? <p className="mt-4 text-sm text-red-600">{error}</p> : null}
        <Button className="mt-6 w-full" disabled={loading}>{loading ? "Entrando..." : "Entrar"}</Button>
        <p className="mt-5 text-sm text-slate-500">
          Ainda não tem conta? <Link className="font-medium text-primary" href="/cadastro">Criar clínica</Link>
        </p>
      </form>
    </main>
  );
}
