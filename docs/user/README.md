# Spanish Inquisition CMS - User Guide

Operational manual for court personnel using the **Internal Court Management System of the Spanish Inquisition**.

---

## 1. User Roles and Permissions

Access to system features is governed by three roles:

| Role | Responsibilities and Allowed Actions |
| :--- | :--- |
| **Administrator (`ROLE_ADMIN`)** | Full system access: create user accounts, manage inquisitor profiles, register and update dossiers, schedule interrogations, manage rooms and equipment, view statistics, and delete obsolete records. |
| **Inquisitor (`ROLE_INQUISITOR`)** | Day-to-day judicial work: register heretics, update cases and verdicts, catalog new heresy types, schedule and update interrogations, record protocols, manage room inventory, and view statistics. Cannot delete records or manage user/inquisitor accounts. |
| **Scribe (`ROLE_SCRIBE`)** | Read-only access to all court records (heretics, sins, inquisitors, interrogations, rooms, inventory, and statistics) plus permission to append official interrogation transcripts (`POST /api/v1/interrogations/{id}/records`). |

---

## 2. Logging In and Managing Sessions

1. Launch the desktop client or connect to the backend API (`http://127.0.0.1:8080`).
2. Authenticate using your assigned `username` and `password` (`POST /api/v1/auth/login`).
3. The server issues a short-lived **Access Token** (valid for 15 minutes by default) and a **Refresh Token** (valid for 7 days).
4. When the Access Token expires, renew the session using the Refresh Token (`POST /api/v1/auth/refresh`). Each refresh automatically invalidates the previous Refresh Token for security.
5. To end a session cleanly, sign out (`POST /api/v1/auth/logout`), which immediately revokes active tokens on the server.
6. Verify your current identity and role at any time via `GET /api/v1/auth/me`.

---

## 3. Heretic Registration

Inquisitors and Administrators can open a new case file (`POST /api/v1/heretics`) by entering:
- **First Name** and **Last Name** (required)
- **Age** (`0` to `150`, required)
- **Baptized** (`true` / `false`, required)
- **Heresy Type** (e.g. `Alchemy`, `Blasphemy`, `Witchcraft`) - automatically matched to the Sins Dictionary or registered as a new catalog entry in one step
- **Verdict** (optional at intake, e.g. `Stake`, `Penance`, `Exile`, `Acquitted`)
- Optional metadata: **Alias**, **Origin Place**, **Case Status**, **Reported By**, and **Registration Date**

To update only the court verdict after a ruling, use the quick verdict action (`PATCH /api/v1/heretics/{id}/verdict`).

---

## 4. Browsing and Filtering the Sins Registry

All authenticated users can browse the full register of cases (`GET /api/v1/heretics`) and narrow results using filters:
- **By Heresy Type** (`heresyType`): finds all heretics accused of a matching heresy (case-insensitive).
- **By Verdict** (`verdict`): lists cases sharing a specific ruling.
- **By Baptism Status** (`baptized`): separates baptized (`true`) from unbaptized (`false`) suspects.
- **By Name Search** (`search`): searches across first and last names.

The full dictionary of cataloged heresy types and severity levels (`MINOR`, `MODERATE`, `SEVERE`, `CAPITAL`) is viewable via `GET /api/v1/sins`.

---

## 5. Managing Interrogations and Transcripts

1. **Scheduling a Session (`ROLE_ADMIN`, `ROLE_INQUISITOR`):**
   - Select a registered **Heretic**, presiding **Inquisitor**, and **Interrogation Room**.
   - Provide a **Start Time**, optional **End Time** (must not precede start time), **Methods**, **Outcome**, and optional initial **Transcript**.
   - The system automatically assigns sequential session numbers per heretic and blocks overlapping bookings in the same chamber (`409 Conflict`).
2. **Recording Transcripts (`ROLE_ADMIN`, `ROLE_INQUISITOR`, `ROLE_SCRIBE`):**
   - During or after a session, Scribes append official protocol entries (`POST /api/v1/interrogations/{id}/records`).
   - All entries remain preserved chronologically under `GET /api/v1/interrogations/{id}/records`, while the interrogation summary surfaces the latest transcript directly.

---

## 6. Interrogation Room Inventory

- Browse all chambers (`GET /api/v1/rooms`), central equipment stock (`GET /api/v1/inventory/items`), and combined room assignments (`GET /api/v1/inventory`).
- Enable the **Available Only** filter (`availableOnly=true`) to inspect only usable tools (`condition != UNUSABLE`, positive stock) located in `AVAILABLE` chambers.
- Inquisitors and Administrators can assign tools to rooms, update assigned quantities, record inspection dates, and update equipment condition (`NEW`, `GOOD`, `WORN`, `DAMAGED`, `UNUSABLE`).

---

## 7. Verdict and Stake Statistics

All authenticated personnel can open the statistical summary (`GET /api/v1/statistics/verdicts`) showing:
- Total registered heretics (`totalHeretics`)
- Baptized vs. unbaptized counts (`baptizedCount`, `unbaptizedCount`)
- Total scheduled/completed interrogations (`totalInterrogations`)
- Counts grouped by court verdict (`verdictCounts`, with pending rulings grouped under `UNDECIDED`)
- Counts grouped by heresy type (`heresyTypeCounts`)

---

## 8. Desktop Client (HolyC GUI) Synchronization Note

The native desktop interface resides in `app/basic_window.hc` (GTK-3 GUI with tabs for *Glowna Sala*, *Rejestr Grzechow*, *Zarzadzanie Przesluchaniami*, and *Inwentarz Sali*). Existing UI preview captures are stored in `screenshots/`. Final button-by-button GUI walkthroughs and updated desktop screenshots will be synchronized here once the HolyC frontend client completes integration with the authenticated REST endpoints defined in [API.md](../tech/API.md).
