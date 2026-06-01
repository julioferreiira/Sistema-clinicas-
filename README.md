# ClinicFlow

ClinicFlow é uma plataforma SaaS multi-tenant para gestão de clínicas e consultórios. O produto nasce com isolamento lógico por `tenant_id`, autenticação JWT, refresh token, módulos operacionais e frontend conectado à API.

## Arquitetura

- Backend: Java 25, Spring Boot 4, Spring Security, JPA/Hibernate, Flyway, PostgreSQL e Maven.
- Frontend: Next.js, TypeScript, TailwindCSS, componentes no padrão shadcn/ui, React Query e Axios.
- Banco: PostgreSQL com migrations versionadas em `clinicflow-api/clinicflow-api/src/main/resources/db/migration`.
- Multi-tenant: todas as entidades de negócio possuem `tenant_id`; os services resolvem o tenant pelo usuário autenticado.

## Módulos

- Auth: cadastro de clínica, login, access token JWT e refresh token.
- Tenant: consulta e atualização do tenant atual.
- Users: equipe com roles `ADMIN`, `SECRETARIA` e `PROFISSIONAL`.
- Patients: CRUD, busca, filtros e paginação.
- Appointments: criação, edição, cancelamento e reagendamento.
- Financial Entries: receitas, despesas, saldo e filtros.
- Dashboard: métricas reais consumidas dos módulos de agenda, pacientes e financeiro.

## Execução local

Backend:

```bash
cd clinicflow-api/clinicflow-api
./mvnw spring-boot:run
```

Frontend:

```bash
cd front
npm install
npm run dev
```

Banco local esperado:

```text
jdbc:postgresql://localhost:5432/clinicflow
user: clinicflow
password: clinicflow
```

## Docker

```bash
docker compose up --build
```

Serviços:

- Frontend: `http://localhost:3000`
- Backend: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui.html`
- PostgreSQL: `localhost:5432`

## Variáveis de ambiente

Backend:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `JWT_SECRET`
- `JWT_ACCESS_EXPIRATION`
- `JWT_REFRESH_EXPIRATION`

Frontend:

- `NEXT_PUBLIC_API_URL`

## Migrations

As migrations Flyway criam:

- `V1__create_tenants.sql`
- `V2__create_users.sql`
- `V3__create_patients.sql`
- `V4__create_appointments.sql`
- `V5__create_financial_entries.sql`

## Testes e build

```bash
cd clinicflow-api/clinicflow-api
./mvnw test

cd ../../front
npm test
npm run build
```
