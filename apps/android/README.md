# TawsilFood Android apps

> Two native Android applications — Client and Delivery — sharing one Supabase backend and a shared `:core:auth` module.

**TawsilFood Android** comprises two native applications built with Kotlin and Jetpack Compose: the **Client** app (`com.ia.tawsilfood`) for customers and the **Delivery** app (`com.ia.tawsilfood.delivery`) for couriers. Both apps share Supabase email/password authentication and profile access checks through the `:core:auth` shared module. Both use the same Material 3 brand theme, with the Inter variable font bundled under the SIL Open Font License 1.1.

---

# Badges

[![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-4285F4?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/develop/ui/compose)
[![Supabase](https://img.shields.io/badge/Supabase-3ECF8E?style=for-the-badge&logo=supabase&logoColor=white)](https://supabase.com/)
[![MapLibre](https://img.shields.io/badge/MapLibre-00A1D1?style=for-the-badge&logo=maplibre&logoColor=white)](https://maplibre.org/)
[![OpenStreetMap](https://img.shields.io/badge/OpenStreetMap-63B567?style=for-the-badge&logo=openstreetmap&logoColor=white)](https://www.openstreetmap.org/)
[![Firebase Cloud Messaging](https://img.shields.io/badge/FCM-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)](https://firebase.google.com/products/cloud-messaging/)
[![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)

---

# Table of Contents

- [Overview](#overview)
  - [Purpose](#purpose)
  - [Core users](#core-users)
- [Features](#features)
  - [Client Application](#client-application)
  - [Delivery Application](#delivery-application)
- [Tech Stack](#tech-stack)
- [Database](#database)
- [Security](#security)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Supabase configuration](#supabase-configuration)
  - [Build](#build)
- [Project Context](#project-context)
- [License](#license)

---

# Overview

## Purpose

TawsilFood Android delivers the two mobile-facing roles of the TawsilFood food delivery platform. The Client app lets customers browse restaurants and menus without logging in, build a multi-restaurant cart, place orders with Cash On Delivery, and track deliveries on a map. The Delivery app lets couriers register (pending admin approval), view and accept available orders, update delivery status, and share GPS location while a delivery is active. Both apps connect to the same Supabase project and PostgreSQL database as the web application.

## Core users

| Role | Application | Access |
|------|-------------|--------|
| CLIENT | Android Client | Browse (no login), order, track, notifications |
| DELIVERY | Android Delivery | Register (pending approval), accept and complete deliveries |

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

---

# Tech Stack

| Layer | Technology | Purpose |
|-------|------------|---------|
| Android Client | Kotlin, Jetpack Compose, Material 3, Coil | Customer app: browse, order, track |
| Android Delivery | Kotlin, Jetpack Compose, Material 3, MapLibre | Courier app: accept and complete deliveries |
| Shared Android module | `:core:auth` (Supabase Kotlin, Ktor, serialization) | Shared Supabase client, auth, and data repositories |
| Backend | Supabase (Auth, PostgreSQL, Realtime, Storage, Edge Functions) | Shared backend for all three applications |
| Maps | MapLibre Native Android + OpenFreeMap Liberty (OpenStreetMap), Android Geocoder | Address picker and live tracking maps |
| Push notifications | Firebase Cloud Messaging (FCM HTTP v1) | Order-event notifications |
| Language (UI) | French | All user-facing strings |
| Currency | Tunisian Dinar (DT) | Amounts with three decimals |

---

# Database

Both Android apps use the same shared PostgreSQL database managed by Supabase. Core tables:

- `users`, `addresses`, `restaurants`, `categories`, `menu_items`, `orders`, `order_items`
- Enums: `user_role`, `user_status`, `order_status`
- RLS is enabled on all seven tables; no direct client writes to `orders` or `order_items`.

---

# Security

- Android clients use only the public Supabase `anon` key. Service-role keys and Firebase secrets are never embedded in client code.
- Frontend route guards are UI conveniences only — Supabase RLS policies and server-side/database authorization are the security boundaries.
- Account roles and statuses are enforced in the database; clients cannot set their own role or status.
- The apps read the signed-in user's `public.users` profile and allow access only when its role matches the app and its status is `ACTIVE`. Delivery accounts in `PENDING` or `SUSPENDED` status receive an explicit access message.

---

# Getting Started

## Prerequisites

- Android Studio (latest stable release).
- JDK with `jlink` (the default environment JRE may lack `jlink` — use a full JDK such as JDK 21).
- A device or emulator with minSdk 29.
- A Supabase project with the schema migrations from `supabase/migrations/` applied.
- The public Supabase URL and `anon` key (never the `service_role` key).

## Supabase configuration

Add these properties to `apps/android/local.properties`:

```properties
## Local varibales for local supabase backend
# supabase.url=http://192.168.1.166:54321
# supabase.anonKey=your-local-anon-key

## Remotely varibales for remote supabase backend
supabase.url=https://your-project.supabase.co
supabase.anonKey=your-public-anon-key

# Optional override. Defaults to the Client app deep link
# tawsilfood://auth/confirm, which must be allowlisted in the Supabase Auth
# URL configuration (Redirect URLs).
# supabase.authRedirectUrl=tawsilfood://auth/confirm
```

`local.properties` is ignored by Git. Use only the public anon key; never put a `service_role` key in an Android app.

## Build

From the `apps/android/` directory, run:

```bash
./gradlew :app:assembleRelease :app-delivery:assembleRelease
```

The Client app ID is `com.ia.tawsilfood`; the Delivery app ID is `com.ia.tawsilfood.delivery`.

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

This project is licensed under the [MIT License](../../../LICENSE).

Copyright (c) 2026 Zidi Abderrahmen
