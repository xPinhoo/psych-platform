# ADR 0001: PostgreSQL for core data, MongoDB for session notes and audit log

- **Status:** Accepted
- **Date:** 2026-11-29

## Context

The platform stores two kinds of data with different needs:

1. **Scheduling and billing** (psychologists, patients, availability, appointments, payments).
   These are highly relational, need strong consistency, and have rules that the database
   itself should enforce. For example, a psychologist must never have two overlapping appointments.
2. **Clinical session notes and the audit log.** Notes have a flexible structure: each
   psychologist may use different templates (free text, checklists, scales such as PHQ-9).
   The audit log is append-only and high-volume, and it is mostly read by time range.

## Decision

- Use **PostgreSQL** (with Flyway migrations) for scheduling and billing data.
- Use **MongoDB** for session notes and the audit log.

## Consequences

- We can use Postgres features such as exclusion constraints on time ranges to prevent
  double-booking at the database level.
- Note templates can evolve without schema migrations.
- There is no transaction across the two databases. A note references an appointment by ID,
  and the application must handle the case where one write succeeds and the other fails.
- There are two databases to run, back up and monitor.
