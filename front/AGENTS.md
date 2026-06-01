# ClinicFlow - Agent Instructions

## Projeto

ClinicFlow é uma plataforma SaaS Multi-Tenant para gestão de clínicas e consultórios.

O objetivo é construir um produto comercial real.

Não gerar código de demonstração.

Não criar exemplos simplificados.

Todo código deve estar pronto para produção.

---

# Stack

## Backend

- Java 25
- Spring Boot 4
- Spring Security
- JWT
- PostgreSQL
- Flyway
- Maven

## Frontend

- Next.js
- TypeScript
- TailwindCSS
- shadcn/ui
- React Query
- Axios

---

# Arquitetura

Aplicar:

- SOLID
- Clean Architecture
- DTO Pattern
- Repository Pattern
- Service Layer

---

# Estrutura Backend

com.clinicflow

- auth
- tenant
- user
- patient
- appointment
- financial
- security
- config
- common
- exception

---

# Banco

Utilizar UUID em todas as entidades.

Toda entidade deve possuir:

- id
- created_at
- updated_at

Toda entidade de negócio deve possuir tenant_id.

---

# Segurança

Utilizar:

- JWT
- Refresh Token
- BCrypt

---

# Regras

Nunca expor Entities diretamente.

Sempre utilizar DTOs.

Sempre criar validações.

Sempre criar testes básicos.

Sempre seguir as convenções do projeto.