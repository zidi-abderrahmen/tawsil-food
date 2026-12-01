# TawsilFood

> A role-based food delivery platform connecting customers, restaurants, and couriers — built as a feature-complete MVP on a shared Supabase backend.

**TawsilFood** is a food delivery platform that connects **customers** who order meals, **restaurants** that prepare them, and **couriers** who deliver them, under the supervision of an **administrator**. It solves the problem of orchestrating the full order lifecycle — from public restaurant browsing to delivery completion — across three role-specific applications that share a single PostgreSQL database through Supabase.

Conceived as a Projet de Fin d'Études (PFE) Minimum Viable Product (MVP) at the Institut Supérieur des Études Technologiques (ISET) de Tozeur, TawsilFood is a single-developer, end-to-end working platform: a web application with Admin and Restaurant Owner areas, plus two native Android applications for Customers and Couriers. All critical business rules (order status transitions, atomic courier assignment, amount calculations) are enforced in the database so they stay consistent whichever application triggers them.

---

# Badges

[![React](https://img.shields.io/badge/React-20232A?style=for-the-badge&logo=react&logoColor=61DAFB)](https://react.dev/)
[![TypeScript](https://img.shields.io/badge/TypeScript-3178C6?style=for-the-badge&logo=typescript&logoColor=white)](https://www.typescriptlang.org/)
[![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-06B6D4?style=for-the-badge&logo=tailwind-css&logoColor=white)](https://tailwindcss.com/)
[![Vite](https://img.shields.io/badge/Vite-646CFF?style=for-the-badge&logo=vite&logoColor=white)](https://vitejs.dev/)
[![Supabase](https://img.shields.io/badge/Supabase-3ECF8E?style=for-the-badge&logo=supabase&logoColor=white)](https://supabase.com/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-4285F4?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/develop/ui/compose)
[![MapLibre](https://img.shields.io/badge/MapLibre-00A1D1?style=for-the-badge&logo=maplibre&logoColor=white)](https://maplibre.org/)
[![OpenStreetMap](https://img.shields.io/badge/OpenStreetMap-63B567?style=for-the-badge&logo=openstreetmap&logoColor=white)](https://www.openstreetmap.org/)
[![Firebase Cloud Messaging](https://img.shields.io/badge/FCM-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)](https://firebase.google.com/products/cloud-messaging/)
[![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![Status: MVP](https://img.shields.io/badge/Status-MVP-blue?style=for-the-badge)](docs/source/DEVELOPMENT_ROADMAP.md)
[![Academic / Portfolio MVP](https://img.shields.io/badge/Academic%20%2F%20Portfolio%20MVP-8A2BE2?style=for-the-badge)](#)
[![Language: French](https://img.shields.io/badge/UI-French-purple?style=for-the-badge)](#tech-stack)
[![Currency: DT](https://img.shields.io/badge/Currency-DT-orange?style=for-the-badge)](#tech-stack)

---

# Live Demo

Web application (admin): [Link Application](https://tawsil-food.zd-abderrahmen.workers.dev/)

Demo video: [Link Video](https://youtu.be/pMaSmCckVZQ?si=F8j0gyc_EfpNUaa9)



---

# Table of Contents

- [Overview](#overview)
  - [Platform purpose](#platform-purpose)
  - [Business flow](#business-flow)
  - [Core users](#core-users)
  - [MVP goals](#mvp-goals)
- [Features](#features)
  - [Client Application](#client-application)
  - [Delivery Application](#delivery-application)
  - [Restaurant Dashboard](#restaurant-dashboard)
  - [Administration Dashboard](#administration-dashboard)
  - [Shared platform capabilities](#shared-platform-capabilities)
- [Screenshots](#screenshots)
- [Tech Stack](#tech-stack)
- [Database](#database)
- [Security](#security)
- [Project Context](#project-context)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Web application](#web-application)
  - [Android applications](#android-applications)
- [Roadmap & Status](#roadmap--status)
- [License](#license)
- [Author](#author)

---

# Overview

## Platform purpose

TawsilFood is a food delivery marketplace MVP that lets customers browse restaurants and menus, build a multi-restaurant cart, and place orders with payment on delivery. Restaurants receive, accept, or refuse orders and manage their catalogue. Couriers accept available deliveries and track them to completion. An administrator supervises users, restaurants, couriers, and all platform orders from a single shared database.

## Business flow

1. A visitor browses active restaurants and their menus without logging in.
2. A customer registers or logs in, builds a cart that may contain dishes from several restaurants, and chooses a delivery address on a map.
3. At checkout, the customer confirms with **Cash On Delivery**. The database creates one `CREATED` order per restaurant in a single atomic transaction and calculates all amounts (subtotal, delivery fee, total, platform profit).
4. The restaurant is notified in real time and accepts or refuses the order. Refusal requires a mandatory reason.
5. Once accepted, the order is published to active couriers, who are notified. The first courier to accept wins the assignment atomically — a courier cannot take an order already taken by another.
6. The assigned courier updates the delivery status (`PICKED_UP`, then `DELIVERED`) and shares GPS location while the delivery is active; the customer follows the courier's position on a map.
7. The administrator monitors dashboard indicators, manages accounts, restaurants, and couriers, and configures per-restaurant commission and delivery fees.

## Core users

| Role | Application | Access |
|------|-------------|--------|
| Customer | Android Client | Browse (no login), order, track, notifications |
| Courier | Android Delivery | Register (pending approval), accept and complete deliveries |
| Restaurant Owner | Web — Restaurant area | Manage menu, accept/refuse orders |
| Administrator | Web — Admin area | Dashboard, users, restaurants, couriers, all orders |

## MVP goals

- Centralized authentication with four roles (`ADMIN`, `RESTAURANT_OWNER`, `CLIENT`, `DELIVERY`) and account statuses (`PENDING`, `ACTIVE`, `SUSPENDED`).
- Public catalogue access without authentication; login required only to order.
- Multi-restaurant cart with one atomic order per restaurant.
- Cash On Delivery only — no online payment or banking data.
- Real-time order updates via Supabase Realtime.
- Push notifications via Firebase Cloud Messaging.
- Map-based address selection and live courier tracking (MapLibre + OpenStreetMap/OpenFreeMap).
- Row Level Security (RLS) on all seven database tables; business rules enforced server-side.

---

# Features

## Client Application

- Browse and search active restaurants and their menus without authentication.
- View restaurant details: logo, cover, address, description, categories, and dishes.
- Register and log in (email/password via Supabase Auth, email confirmation).
- Manage profile (name, firstname, phone); email is read-only.
- Manage delivery addresses: pick a location on the map (MapLibre + OpenFreeMap + Android Geocoder), label, list, and delete addresses.
- Build a local, guest-compatible cart containing dishes from several restaurants, grouped by restaurant.
- Place an order with Cash On Delivery; one `CREATED` order per restaurant created atomically.
- Cancel an order only while its status is `CREATED`.
- View order history (`Mes commandes`) with restaurant, date, total, and status.
- Track an order: status progression, rejection reason, and courier position on a map (polled while active).
- Receive push notifications on order events (order created, accepted, rejected, assigned, picked up, delivered).

## Delivery Application

- Register a courier account; created with status `PENDING` until an administrator validates it.
- Log in with role- and status-based routing (`ACTIVE` → home, `PENDING` → waiting screen, `SUSPENDED` → suspended screen).
- View available orders (`AVAILABLE_FOR_DELIVERY`) with restaurant, date, and total.
- Accept an available order through an atomic database function — only one courier can take a given order.
- View assigned deliveries (`Mes livraisons`).
- Update delivery status: `PICKED_UP` then `DELIVERED` (only the assigned courier).
- Share GPS location during an active delivery; visible to the customer on a map.
- Manage courier profile (name, firstname, phone); email is read-only.
- Receive push notifications when new orders become available.

## Restaurant Dashboard

(Web application — `RESTAURANT_OWNER` area of the single React web project.)

- Log in as a restaurant owner; access is limited to the owner's own restaurant.
- Manage restaurant information: name, description, address, position on the map, logo, and cover image.
- Manage menu categories (create, edit, delete).
- Manage dishes (create, edit, delete, set price, image, and availability).
- Upload images (logo, cover, dishes) to Supabase Storage — JPEG/PNG, max 2 MB per image.
- Receive new orders in real time with a visual alert.
- View order details: customer, items, quantities, and amounts.
- Accept or refuse an order; refusal requires a mandatory reason.

## Administration Dashboard

(Web application — `ADMIN` area of the single React web project.)

- Log in as administrator; route guards are UI-only — RLS and server-side authorization enforce access.
- Dashboard with platform indicators: orders by status, users by role, active restaurants, pending couriers, platform profit.
- Manage users: list and filter by role and status, suspend or reactivate accounts.
- Manage restaurants: create, edit, activate/deactivate, set commission rate and delivery fee.
- Create restaurant owner accounts through a secure server-side Edge Function.
- Validate, refuse, or suspend courier accounts.
- Consult all platform orders with filters and amount detail.

## Shared platform capabilities

- Single Supabase project: Auth, PostgreSQL, Realtime, Storage, Edge Functions.
- Seven shared tables: `users`, `addresses`, `restaurants`, `categories`, `menu_items`, `orders`, `order_items`.
- Three enums: `user_role`, `user_status`, `order_status` (8 order statuses: `CREATED`, `ACCEPTED`, `AVAILABLE_FOR_DELIVERY`, `ASSIGNED`, `PICKED_UP`, `DELIVERED`, `REJECTED`, `CANCELLED`).
- RLS enabled on all seven tables; no direct client writes to `orders` or `order_items`.
- Database RPCs: `create_orders`, `restaurant_accept_order`, `restaurant_reject_order`, `accept_delivery`, `update_delivery_status`, `cancel_order`, `update_driver_location`.
- Edge Functions: restaurant owner account creation, user status changes, FCM push notifications.
- Amounts in Tunisian Dinar (DT) with three decimals; Cash On Delivery only.

---

# Screenshots

## Client Application

| | | |
|:---:|:---:|:---:|
| ![Client Home](./docs/screenshots/client-home.jpg) | ![Restaurant Details](./docs/screenshots/client-restaurant-details.jpg) | ![Multi-restaurant Cart](./docs/screenshots/client-cart.jpg) |
| ![Order Tracking](./docs/screenshots/client-order-tracking.jpg) | | |

## Delivery Application

| | |
|:---:|:---:|
| ![Available Deliveries](./docs/screenshots/driver-available-orders.jpg) | ![Delivery Tracking](./docs/screenshots/driver-active-delivery.jpg) |

## Restaurant Dashboard

![Restaurant Orders](./docs/screenshots/restaurant-orders.png)

![Restaurant Menu Management](./docs/screenshots/restaurant-menu-management.png)

## Administration Dashboard

![Admin Dashboard](./docs/screenshots/admin-dashboard.png)

![User Management](./docs/screenshots/admin-users.png)



---

# Tech Stack

| Layer | Technology | Purpose |
|-------|------------|---------|
| Web frontend | React 19, TypeScript, Vite, Tailwind CSS | Admin and Restaurant Owner single-page application |
| Android Client | Kotlin, Jetpack Compose, Material 3, Coil | Customer app: browse, order, track |
| Android Delivery | Kotlin, Jetpack Compose, Material 3, MapLibre | Courier app: accept and complete deliveries |
| Shared Android module | `:core:auth` (Supabase Kotlin, Ktor, serialization) | Shared Supabase client, auth, and data repositories |
| Maps | MapLibre Native Android + OpenFreeMap Liberty (OpenStreetMap), Android Geocoder | Address picker and live tracking maps |
| Backend | Supabase (Auth, PostgreSQL, Realtime, Storage, Edge Functions) | Shared backend for all three applications |
| Push notifications | Firebase Cloud Messaging (FCM HTTP v1) | Order-event notifications |
| Database | PostgreSQL (7 tables, RLS, RPCs, triggers) | Single shared database; business rules server-side |
| Language (UI) | French | All user-facing strings |
| Currency | Tunisian Dinar (DT), `numeric(10,3)` | Amounts with three decimals |

---

# Database

TawsilFood relies on a **single shared PostgreSQL database** managed by Supabase. The schema is versioned through SQL migrations in `supabase/migrations/`.

**Core tables (7):**

- `users` — profiles linked to Supabase Auth (`auth.users(id)`); role, status, `fcm_token`; no passwords stored.
- `addresses` — customer delivery addresses with label, address, latitude, longitude.
- `restaurants` — restaurant info, owner, position, logo/cover URLs, commission rate, delivery fee, active flag.
- `categories` — menu categories belonging to a restaurant.
- `menu_items` — dishes with price, image URL, and availability flag.
- `orders` — one order per customer/restaurant; status, amounts, delivery address, assigned courier, courier position, rejection reason.
- `order_items` — order lines with frozen unit price, quantity, and line commission.

**Enums (3):** `user_role`, `user_status`, `order_status`.

**Security:** Row Level Security (RLS) is enabled on all seven tables. Critical operations (order creation, status transitions, courier assignment) run through `SECURITY DEFINER` PostgreSQL RPCs, never through direct client writes.

---

# Security

- Browser and Android clients use only the public Supabase `anon` key. Service-role keys and Firebase secrets are never embedded in client code.
- Frontend route guards are UI conveniences only — Supabase RLS policies and server-side/database authorization are the security boundaries.
- Account roles and statuses are enforced in the database; clients cannot set their own role or status.
- Sensitive administrative operations (restaurant owner creation, courier validation, status changes) go through authorized Edge Functions and RPCs.
- Images are stored in Supabase Storage with per-restaurant write isolation; only URLs are stored in the database.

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
| Mode of payment | Cash On Delivery only |

Authoritative specification documents:

- `docs/source/CAHIER_DES_CHARGES.md` — functional and non-functional requirements.
- `docs/source/DEVELOPMENT_ROADMAP.md` — development phases, tasks, and acceptance criteria.

---

# Getting Started

## Prerequisites

- A Supabase project with the schema migrations from `supabase/migrations/` applied.
- The public Supabase URL and `anon` key (never the `service_role` key).
- For Android: Android Studio, JDK with `jlink`, and a device or emulator (minSdk 29).

## Web application

See `apps/web/README.md`.

1. Copy `.env.example` to `.env.local`.
2. Set `VITE_SUPABASE_URL` and `VITE_SUPABASE_ANON_KEY`.
3. Run `npm install`, then `npm run dev`.

Only the public anon key belongs in `VITE_*` variables. Database RLS remains the authorization boundary.

## Android applications

See `apps/android/README.md`.

1. Add `supabase.url` and `supabase.anonKey` to `apps/android/local.properties` (ignored by Git).
2. From `apps/android/`, run:

```bash
./gradlew :app:assembleRelease :app-delivery:assembleRelease
```

The Client app ID is `com.ia.tawsilfood`; the Delivery app ID is `com.ia.tawsilfood.delivery`.

---

# Roadmap & Status

Development followed an 11-day plan recorded in `docs/source/DEVELOPMENT_ROADMAP.md`. The MVP is feature-complete and feature-frozen; all 35 screens (A-01 to A-07, R-01 to R-06, C-01 to C-13, L-01 to L-09) are implemented, and a full 14-step jury demo scenario has been rehearsed end to end.

Remaining work is limited to documentation finalization and non-blocking tooling (the pre-existing `:app:testDebugUnitTest` classpath failure). No new features are planned before the defence.

---

# CI/CD

GitHub Actions workflows are available under `.github/workflows/`:
- `web.yml`: installs, lints, and builds the web app.
- `android.yml`: builds release APKs for both Android apps and uploads them as artifacts.

Push the repository to GitHub to enable these workflows.

# Backend Verification

RLS is enabled on all seven tables and all expected RPCs are present on both local and remote Supabase.

This project is licensed under the [MIT License](LICENSE).

Copyright (c) 2026 Zidi Abderrahmen

---

# Author

**Zidi Abderrahmen** — Licence en Technologies de l'Informatique, parcours DSI, ISET de Tozeur (2026–2027).
