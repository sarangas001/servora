# Servora — frontend

React + Vite frontend for the Servora Spring Boot backend.

## Run it

```bash
npm install
npm run dev          # http://localhost:5173
```

The dev server forwards every `/api/*` request to the backend at `http://localhost:8080`, so start the backend first.
Copy `.env.example` to `.env.local` to change the backend URL, the API base for production builds, or the currency label.

```bash
npm run build        # production bundle in dist/
npm run lint
```

## What's inside

| Area | Routes | For |
|---|---|---|
| Public | `/`, `/explore`, `/business/:id` | Everyone |
| Booking | `/book/:businessId` | Customers |
| Account | `/account/bookings`, `/account/profile`, `/account/settings` | Customers (profile and settings: everyone) |
| Studio | `/studio`, `/studio/businesses[/:id]` | Business owners |
| Admin | `/admin/services`, `/admin/categories` | Admins |
| Auth | `/login`, `/register` | Guests |

```
src/
  api/          client.js (fetch + JWT + errors), index.js (one function per endpoint), discovery.js
  auth/         AuthContext (session from the JWT's uid/role claims), route guards
  components/   ui.jsx (buttons, fields, modal, tabs…), Ticket, Schedule, forms, Toast
  layouts/      Public, App (sidebar / mobile tab bar), Auth (split screen)
  pages/        landing, explore, business, booking flow, account/*, studio/*, admin/*
  styles/       tokens → base → ui → layout → pages
```

## Working with the current API

A few responses don't include what the UI needs yet, so the client fills the gaps (mostly in `src/api/discovery.js`):

- **Paused businesses** — `/api/business/own/all` has no status and `/api/business/own/{id}` only finds active businesses,
  so a 404 for one of the owner's businesses is read as "paused".
- **Branch address and phone** — missing from `/api/business/get/{id}`, so they are added from `/api/branch/{id}` for signed-in users.
- **Paid bookings** — the booking list doesn't say whether a booking is paid, so payments made on this device are remembered in `localStorage`.
