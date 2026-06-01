# Banco de Dados

## Tenant

Representa uma clínica.

Campos:

- id
- name
- slug
- plan
- active

---

## User

Campos:

- id
- tenant_id
- name
- email
- password
- role

---

## Patient

Campos:

- id
- tenant_id
- name
- cpf
- email
- phone
- birth_date

---

## Appointment

Campos:

- id
- tenant_id
- patient_id
- professional_id
- appointment_date
- status

---

## FinancialEntry

Campos:

- id
- tenant_id
- type
- amount
- category
- date