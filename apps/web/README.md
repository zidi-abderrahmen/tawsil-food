# TawsilFood Web

> Role-based food delivery web application — Administration and Restaurant Owner areas sharing one Supabase backend.

**TawsilFood Web** is a single React application that hosts two role-specific interfaces for the TawsilFood food delivery platform: the **Administration** area (ADMIN) and the **Restaurant** area (RESTAURANT_OWNER). Both areas connect to the same Supabase project and PostgreSQL database used by the Android Client and Delivery applications. Critical business rules are enforced in the database via Row Level Security (RLS) and PostgreSQL RPCs, never by frontend route guards alone.

---

# Badges

[![React](https://img.shields.io/badge/React-20232A?style=for-the-badge&logo=react&logoColor=61DAFB)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-3178C6?style=for-the-badge&logo=typescript&logoColor=white)](https://www.typescriptlang.org/)
[![Vite](https://img.shields.io/badge/Vite-646CFF?style=for-the-badge&logo=vite&logoColor=white)](https://vitejs.dev/)
[![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-06B6D4?style=for-the-badge&logo=tailwind-css&logoColor=white)](https://tailwindcss.com/)
[![Supabase](https://img.shields.io/badge/Supabase-3ECF8E?style=for-the-badge&logo=supabase&logoColor=white)](https://supabase.com/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)

---

# Table of Contents

- [Overview](#overview)
  - [Purpose](#purpose)
  - [Core users](#core-users)
- [Features](#features)
  - [Administration area](#administration-area)
  - [Restaurant area](#restaurant-area)
- [Tech Stack](#tech-stack)
- [Database](#database)
- [Security](#security)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Environment variables](#environment-variables)
  - [Installation](#installation)
- [Project Context](#project-context)
- [License](#license)

---

# Overview

## Purpose

TawsilFood Web provides the two web-facing roles of the TawsilFood platform. The Administration area lets an administrator supervise users, restaurants, couriers, platform orders, and financial parameters. The Restaurant area lets a restaurant owner manage their catalogue (categories, dishes, images) and process orders received from customers. Both areas run inside the same React single-page application and share the same Supabase Auth configuration.

## Core users

| Role | Area | Access |
|------|------|--------|
| ADMIN | Administration | Dashboard, users, restaurants, couriers, all orders, commissions |
| RESTAURANT_OWNER | Restaurant | Own restaurant info, menu, orders, accept/refuse |

---

# Features

## Administration area

- Log in as administrator; route guards are UI-only — RLS and server-side authorization enforce access.
- Dashboard with platform indicators: orders by status, users by role, active restaurants, pending couriers, platform profit.
- Manage users: list and filter by role and status, suspend or reactivate accounts.
- Manage restaurants: create, edit, activate/deactivate, set commission rate and delivery fee.
- Create restaurant owner accounts through a secure server-side Edge Function.
- Validate, refuse, or suspend courier accounts.
- Consult all platform orders with filters and amount detail.

## Restaurant area

- Log in as a restaurant owner; access is limited to the owner's own restaurant.
- Manage restaurant information: name, description, address, position on the map, logo, and cover image.
- Manage menu categories (create, edit, delete).
- Manage dishes (create, edit, delete, set price, image, and availability).
- Upload images (logo, cover, dishes) to Supabase Storage — JPEG/PNG, max 2 MB per image.
- Receive new orders in real time with a visual alert.
- View order details: customer, items, quantities, and amounts.
- Accept or refuse an order; refusal requires a mandatory reason.

---

# Tech Stack

| Layer | Technology | Purpose |
|-------|------------|---------|
| Frontend | React 19, TypeScript | Single-page application |
| Build tool | Vite | Development server and production build |
| Styling | Tailwind CSS | Utility-first CSS |
| Backend | Supabase (Auth, PostgreSQL, Realtime, Storage, Edge Functions) | Shared backend for all three applications |
| Database | PostgreSQL (7 tables, RLS, RPCs, triggers) | Single shared database; business rules server-side |
| Language (UI) | French | All user-facing strings |
| Currency | Tunisian Dinar (DT) | Amounts with three decimals |

---

# Database

The web app uses the same shared PostgreSQL database managed by Supabase as the Android applications. Core tables:

- `users`, `addresses`, `restaurants`, `categories`, `menu_items`, `orders`, `order_items`
- Enums: `user_role`, `user_status`, `order_status`
- RLS is enabled on all seven tables; no direct client writes to `orders` or `order_items`.

---

# Security

- Browser clients use only the public Supabase `anon` key. Service-role keys are never embedded in client code.
- Frontend route guards are UI conveniences only — Supabase RLS policies and server-side/database authorization are the security boundaries.
- Account roles and statuses are enforced in the database; clients cannot set their own role or status.
- Sensitive administrative operations (restaurant owner creation, courier validation, status changes) go through authorized Edge Functions and RPCs.
- Images are stored in Supabase Storage with per-restaurant write isolation; only URLs are stored in the database.

---

# Getting Started

## Prerequisites

- Node.js and npm installed.
- A Supabase project with the schema migrations from `supabase/migrations/` applied.
- The public Supabase URL and `anon` key (never the `service_role` key).

## Environment variables

Copy `.env.example` to `.env.local`:

```bash
cp .env.example .env.local
```

Then set the values in `.env.local`:

```
VITE_SUPABASE_URL=https://your-project.supabase.co
VITE_SUPABASE_ANON_KEY=your-public-anon-key
```

Only the public anon key belongs in `VITE_*` variables. Database RLS remains the authorization boundary.

## Installation

1. Copy `.env.example` to `.env.local` and fill in your Supabase credentials.
2. Install dependencies:

```bash
npm install
```

3. Start the development server:

```bash
npm run dev
```

4. Build for production:

```bash
npm run build
```

5. Preview the production build:

```bash
npm run preview
```

6. Lint:

```bash
npm run lint
```

Only `ACTIVE` Admin and Restaurant Owner accounts can access their respective web areas. Client and Delivery accounts use the Android apps.

---

# Project Context

**TawsilFood** is a Projet de Fin d'Études (PFE) developed as a Minimum Viable Product (MVP).

| Field | Value |
|-------|-------|
| Project | TawsilFood — meal delivery platform |
| Institution | Institut Supérieur des Études Technologiques (ISET) de Tozeur |
| Department | Technologies de l'Informatique |
| Degree | Licence en Technologies de l'Informatique — Développement des Systèmes d'Information (DSI) |
| Academic year | 2026–2027 |
| Author | Zidi Abderrahmen |
| Type | PFE — individual work, MVP |

Authoritative specification documents:

- `docs/source/CAHIER_DES_CHARGES.md` — functional and non-functional requirements.
- `docs/source/DEVELOPMENT_ROADMAP.md` — development phases, tasks, and acceptance criteria.

---

Demo video: https://youtu.be/pMaSmCckVZQ?si=F8j0gyc_EfpNUaa9

This project is licensed under the [MIT License](../../LICENSE).

Copyright (c) 2026 Zidi Abderrahmen
