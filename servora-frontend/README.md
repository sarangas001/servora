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
| Booking | `/book/:businessId` | Signed-in users |
| Account | `/account/bookings`, `/account/profile`, `/account/settings` | Customers (profile and settings: everyone) |
| Studio | `/studio`, `/studio/businesses[/:id]`, `/studio/services`, `/studio/categories` | Business owners |
| Auth | `/login`, `/register` | Guests |

```
src/
  api/          client.js (fetch + JWT + errors), index.js (one function per endpoint), discovery.js
  auth/         AuthContext (session from the JWT's uid/role claims), route guards
  components/   ui.jsx (buttons, fields, modal, tabs…), Ticket, Schedule, forms, Toast
  layouts/      Public, App (sidebar / mobile tab bar), Auth (split screen)
  pages/        landing, explore, business, booking flow, account/*, studio/*
  styles/       tokens → base → ui → layout → pages
```

## Working with the current API

A few responses don't include what the UI needs yet, so `src/api/discovery.js` fills the gaps on the client:

- **Business and service ids** — `/api/public/all-business` and `/api/service/get-all` return no `id`. Discovery looks the
  records up with `GET /api/business/{id}` and `GET /api/service/{id}`, then caches the result for the session.
  The server logs a 500 for each id that doesn't exist.
- **Branches for customers** — `/api/business/{id}/branch` is owner-only, so for customers branches are found through
  `GET /api/branch/{id}`.
- **Branch service ids** — taken from `BranchDto.serviceIds` and paired, in order, with `/api/branch/{id}/services`.
- **Booking status** — `BookingResponseDto` has no status, so bookings cancelled from this device are remembered in `localStorage`.

Every helper uses real ids as soon as the API returns them, so the workarounds switch themselves off.
