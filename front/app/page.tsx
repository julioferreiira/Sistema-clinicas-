import Link from "next/link";
import { ArrowRight, CalendarCheck, ShieldCheck, WalletCards } from "lucide-react";
import { Button } from "@/components/ui/button";

export default function LandingPage() {
  return (
    <main className="min-h-screen bg-background">
      <header className="mx-auto flex max-w-7xl items-center justify-between px-6 py-5">
        <Link href="/" className="text-lg font-semibold text-slate-950">ClinicFlow</Link>
        <nav className="flex items-center gap-3">
          <Link className="text-sm font-medium text-slate-600" href="/login">Entrar</Link>
          <Link href="/cadastro">
            <Button>Começar</Button>
          </Link>
        </nav>
      </header>
      <section className="mx-auto grid min-h-[calc(100vh-88px)] max-w-7xl items-center gap-12 px-6 pb-12 lg:grid-cols-[1fr_0.9fr]">
        <div>
          <p className="text-sm font-semibold uppercase text-primary">SaaS multi-tenant para clínicas</p>
          <h1 className="mt-4 max-w-3xl text-5xl font-semibold leading-tight text-slate-950">
            ClinicFlow
          </h1>
          <p className="mt-5 max-w-2xl text-lg leading-8 text-slate-600">
            Gestão integrada de agenda, pacientes, financeiro e usuários para consultórios que precisam operar com clareza, segurança e velocidade.
          </p>
          <div className="mt-8 flex flex-wrap gap-3">
            <Link href="/cadastro">
              <Button className="h-11">
                Criar clínica
                <ArrowRight className="h-4 w-4" />
              </Button>
            </Link>
            <Link href="/login">
              <Button variant="outline" className="h-11">Acessar conta</Button>
            </Link>
          </div>
        </div>
        <div className="rounded-lg border border-border bg-white p-4 shadow-soft">
          <div className="grid gap-3">
            {[
              { icon: CalendarCheck, title: "Agenda clínica", text: "Consultas, status e reagendamentos em uma visão operacional." },
              { icon: ShieldCheck, title: "Isolamento por tenant", text: "Dados de cada clínica sempre filtrados pelo tenant autenticado." },
              { icon: WalletCards, title: "Financeiro vivo", text: "Receitas, despesas, saldo e fluxo de caixa conectados à API." },
            ].map((item) => (
              <div key={item.title} className="flex gap-4 rounded-md border border-border p-4">
                <span className="flex h-10 w-10 shrink-0 items-center justify-center rounded-md bg-blue-50 text-primary">
                  <item.icon className="h-5 w-5" />
                </span>
                <div>
                  <h2 className="font-semibold text-slate-950">{item.title}</h2>
                  <p className="mt-1 text-sm leading-6 text-slate-500">{item.text}</p>
                </div>
              </div>
            ))}
          </div>
        </div>
      </section>
    </main>
  );
}
