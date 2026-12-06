# Spanish Inquisition CMS - HTTP/1.1 REST API Contract

This document defines the exact REST API contract implemented by the Java Spring Boot backend (`api/`) for integration with the native HolyC client (`app/`) and external HTTP tools.

---

## 1. Raw HTTP/1.1 Format for the HolyC Client

The backend listens on TCP port `8080` (`http://127.0.0.1:8080` locally). Because the HolyC client uses raw TCP sockets (`ws2_32` on Windows, POSIX sockets on Linux), every request must follow standard HTTP/1.1 framing:

- Mandatory `Host: 127.0.0.1:8080` header.
- Recommended `Connection: close` header so `recv()` terminates cleanly once the response finishes.
- For `POST`, `PUT`, and `PATCH` requests: include `Content-Type: application/json` and exact `Content-Length: <bytes>`.
- For all protected `/api/v1/**` endpoints: include `Authorization: Bearer <accessToken>`.

Example raw HTTP/1.1 request over a TCP socket:

```http
POST /api/v1/heretics HTTP/1.1\r\n
Host: 127.0.0.1:8080\r\n
Authorization: Bearer <accessToken>\r\n
Content-Type: application/json\r\n
Content-Length: 109\r\n
Connection: close\r\n
\r\n
{"firstName":"Mateo","lastName":"Cruz","age":34,"baptized":true,"verdict":"Stake","heresyType":"Alchemy"}
```

---

## 2. Unified Flat Error Format (`ApiError`)

Every `400`, `401`, `403`, `404`, and `409` error returned by either Spring Security filters or MVC controllers uses a single flat JSON object without nested arrays or nested objects so low-level clients can parse it with simple string scanning:

```json
{
  "timestamp": "2026-12-06T00:00:00.000000Z",
  "status": 400,
  "error": "Bad Request",
  "message": "age: must be less than or equal to 150",
  "path": "/api/v1/heretics"
}
```

Fields:
- `timestamp` (string): ISO-8601 UTC timestamp.
- `status` (integer): HTTP status code.
- `error` (string): Standard HTTP reason phrase.
- `message` (string): Concise human-readable description (multiple Bean Validation errors are joined with `; `).
- `path` (string): Request URI path.

---

## 3. RBAC Matrix

Three security roles exist (`com.sic.auth.domain.Role`):
- `ROLE_ADMIN`: Full administrative access (user provisioning, inquisitor management, all reads/writes, all deletes).
- `ROLE_INQUISITOR`: Operational court access (all domain reads, creating/updating heretics, sins, interrogations, transcripts, rooms, and inventory; no deletes, no user/inquisitor creation).
- `ROLE_SCRIBE`: Read-only access across all domain endpoints plus protocol recording (`POST /api/v1/interrogations/{id}/records`).

| Endpoint Group | `GET` | `POST` | `PUT` / `PATCH` | `DELETE` |
| :--- | :--- | :--- | :--- | :--- |
| `/ping`, `/v0/ping` | Public | - | - | - |
| `/api/v1/auth/login`, `/refresh`, `/logout` | - | Public | - | - |
| `/api/v1/auth/me` | Any authenticated | - | - | - |
| `/api/v1/auth/users` | - | `ADMIN` | - | - |
| `/api/v1/sins` | `ADMIN`, `INQUISITOR`, `SCRIBE` | `ADMIN`, `INQUISITOR` | - | - |
| `/api/v1/heretics/**` | `ADMIN`, `INQUISITOR`, `SCRIBE` | `ADMIN`, `INQUISITOR` | `ADMIN`, `INQUISITOR` | `ADMIN` |
| `/api/v1/inquisitors/**` | `ADMIN`, `INQUISITOR`, `SCRIBE` | `ADMIN` | `ADMIN` | `ADMIN` |
| `/api/v1/interrogations/**` | `ADMIN`, `INQUISITOR`, `SCRIBE` | `ADMIN`, `INQUISITOR` | `ADMIN`, `INQUISITOR` | `ADMIN` |
| `/api/v1/interrogations/{id}/records` | `ADMIN`, `INQUISITOR`, `SCRIBE` | `ADMIN`, `INQUISITOR`, `SCRIBE` | - | - |
| `/api/v1/rooms/**` | `ADMIN`, `INQUISITOR`, `SCRIBE` | `ADMIN`, `INQUISITOR` | `ADMIN`, `INQUISITOR` | `ADMIN` |
| `/api/v1/inventory/**` | `ADMIN`, `INQUISITOR`, `SCRIBE` | `ADMIN`, `INQUISITOR` | `ADMIN`, `INQUISITOR` | `ADMIN` |
| `/api/v1/statistics/verdicts` | `ADMIN`, `INQUISITOR`, `SCRIBE` | - | - | - |

---

## 4. Endpoints Reference

### 4.1 Health Check (`PingController`)

- `GET /ping` and `GET /v0/ping` (Public)
- Responses: `200 OK`

```bash
curl -s http://localhost:8080/ping
```

Response (`200 OK`):

```json
{
  "status": "ok",
  "message": "The backend is working correctly!"
}
```

---

### 4.2 Authentication and Accounts (`AuthController`, `/api/v1/auth`)

#### `POST /api/v1/auth/login` (Public)
Request: `username` (required, max 50), `password` (required, max 72).
Responses: `200 OK` (`Cache-Control: no-store`), `400 Bad Request`, `401 Unauthorized`.

```bash
curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"AdminStrongPassword123!"}'
```

Response (`200 OK`):

```json
{
  "accessToken": "<jwt-hs256>",
  "refreshToken": "<43-char-base64url-token>",
  "tokenType": "Bearer",
  "expiresIn": 900
}
```

#### `POST /api/v1/auth/refresh` (Public)
Rotates the session: revokes the submitted refresh token and returns a new `Tokens` pair.
Request: `refreshToken` (required, 43-char Base64URL `[A-Za-z0-9_-]{43}`).
Responses: `200 OK`, `400 Bad Request`, `401 Unauthorized`.

```bash
curl -s -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{"refreshToken":"<43-char-token>"}'
```

#### `POST /api/v1/auth/logout` (Public)
Revokes the session matching `refreshToken` so both access and refresh tokens stop working immediately.
Request: `refreshToken` (required, 43-char Base64URL).
Responses: `204 No Content`, `400 Bad Request`.

#### `GET /api/v1/auth/me` (Authenticated)
Returns profile details of the authenticated principal.
Responses: `200 OK`, `401 Unauthorized`.

Response (`200 OK`):

```json
{
  "id": 1,
  "username": "admin",
  "email": "admin@sic.local",
  "role": "ROLE_ADMIN"
}
```

#### `POST /api/v1/auth/users` (`ROLE_ADMIN`)
Creates a new user account.
Request: `username` (max 50), `email` (valid email, max 100), `password` (12..72 UTF-8 bytes), `role` (`ROLE_ADMIN` | `ROLE_INQUISITOR` | `ROLE_SCRIBE`).
Responses: `201 Created` (`AccountResponse`), `400 Bad Request`, `401 Unauthorized`, `403 Forbidden`, `409 Conflict`.

```bash
curl -s -X POST http://localhost:8080/api/v1/auth/users \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"username":"scribe1","email":"scribe1@sic.local","password":"ScribePassword123!","role":"ROLE_SCRIBE"}'
```

---

### 4.3 Sins Dictionary (`SinController`, `/api/v1/sins`)

#### `GET /api/v1/sins`
Returns all cataloged heresy types ordered by `id`.
Responses: `200 OK`, `401 Unauthorized`.

#### `POST /api/v1/sins` (`ROLE_ADMIN`, `ROLE_INQUISITOR`)
Request: `heresyType` (required, max 100), `severityLevel` (optional: `MINOR` | `MODERATE` | `SEVERE` | `CAPITAL`, defaults to `MODERATE`), `description` (optional, max 2000).
Responses: `201 Created`, `400 Bad Request`, `401 Unauthorized`, `403 Forbidden`, `409 Conflict` (duplicate case-insensitive `heresyType`).

```bash
curl -s -X POST http://localhost:8080/api/v1/sins \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"heresyType":"Alchemy","severityLevel":"SEVERE","description":"Forbidden transmutation"}'
```

Response (`201 Created`):

```json
{
  "id": 1,
  "heresyType": "Alchemy",
  "severityLevel": "SEVERE",
  "description": "Forbidden transmutation"
}
```

---

### 4.4 Heretics and Sins Registry (`HereticController`, `/api/v1/heretics`)

#### `POST /api/v1/heretics` (`ROLE_ADMIN`, `ROLE_INQUISITOR`)
Registers a heretic dossier. If `heresyType` is provided, the service automatically looks up an existing `Sin` (case-insensitive) or creates a new `Sin` and links it via `heretic_sins` within the same transaction, enabling single-request registration from HolyC.

Request fields:
- `firstName` (required, max 100)
- `lastName` (required, max 100)
- `age` (required, integer `0..150`)
- `baptized` (required, boolean)
- `alias` (optional, max 100)
- `originPlace` (optional, max 150)
- `status` (optional: `UNDER_INVESTIGATION` | `IMPRISONED` | `CONVICTED` | `ACQUITTED` | `EXECUTED`, defaults to `UNDER_INVESTIGATION`)
- `verdict` (optional, max 100)
- `heresyType` (optional, max 100)
- `sinIds` (optional array of existing sin IDs)
- `reportedBy` (optional, max 150)
- `registrationDate` (optional `YYYY-MM-DD`, defaults to current date)

Responses: `201 Created`, `400 Bad Request`, `401 Unauthorized`, `403 Forbidden`, `404 Not Found` (invalid `sinIds`).

```bash
curl -s -X POST http://localhost:8080/api/v1/heretics \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Mateo","lastName":"Alvarez","age":37,"baptized":true,"verdict":"Stake","heresyType":"Alchemy"}'
```

Flat response (`HereticResponse`):

```json
{
  "id": 1,
  "firstName": "Mateo",
  "lastName": "Alvarez",
  "age": 37,
  "baptized": true,
  "heresyType": "Alchemy",
  "verdict": "Stake",
  "alias": null,
  "originPlace": null,
  "status": "UNDER_INVESTIGATION",
  "registrationDate": "2026-12-06"
}
```

#### `GET /api/v1/heretics`
Returns all heretic dossiers (`List<HereticResponse>`) with optional query filters:
- `heresyType`: case-insensitive substring match against linked `sins.heresy_type`.
- `verdict`: case-insensitive exact match against `heretics.verdict`.
- `baptized`: boolean (`true` or `false`).
- `search`: case-insensitive substring match against `firstName` or `lastName`.

```bash
curl -s "http://localhost:8080/api/v1/heretics?heresyType=alchemy&baptized=true" \
  -H "Authorization: Bearer $TOKEN"
```

#### `GET /api/v1/heretics/{id}`
Returns one `HereticResponse`. Responses: `200 OK`, `401`, `404`.

#### `PUT /api/v1/heretics/{id}` (`ROLE_ADMIN`, `ROLE_INQUISITOR`)
Replaces fields on an existing heretic (and replaces sin associations when `heresyType` or `sinIds` is provided).
Responses: `200 OK`, `400`, `401`, `403`, `404`.

#### `PATCH /api/v1/heretics/{id}/verdict` (`ROLE_ADMIN`, `ROLE_INQUISITOR`)
Quickly updates a heretic's verdict and optional status.
Request: `verdict` (required, max 100), `status` (optional `HereticStatus`).
Responses: `200 OK`, `400`, `401`, `403`, `404`.

```bash
curl -s -X PATCH http://localhost:8080/api/v1/heretics/1/verdict \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"verdict":"Exile","status":"CONVICTED"}'
```

#### `DELETE /api/v1/heretics/{id}` (`ROLE_ADMIN`)
Deletes a heretic dossier (cascades `heretic_sins` and `interrogations`).
Responses: `204 No Content`, `401`, `403`, `404`.

---

### 4.5 Inquisitors (`InquisitorController`, `/api/v1/inquisitors`)

- `GET /api/v1/inquisitors` (`200 OK`)
- `GET /api/v1/inquisitors/{id}` (`200 OK`, `404`)
- `POST /api/v1/inquisitors` (`ROLE_ADMIN`, `201 Created`, `400`, `403`, `409` duplicate `userId`)
- `PUT /api/v1/inquisitors/{id}` (`ROLE_ADMIN`, `200 OK`, `400`, `403`, `404`, `409`)
- `DELETE /api/v1/inquisitors/{id}` (`ROLE_ADMIN`, `204 No Content`, `403`, `404`, `409` if referenced by interrogations)

Request (`InquisitorRequest`): `userId` (optional Long), `fullName` (required, max 150), `rank` (required, max 100), `title` (optional, max 100).

```bash
curl -s -X POST http://localhost:8080/api/v1/inquisitors \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Tomas de Torquemada","rank":"Grand Inquisitor","title":"Prior"}'
```

Response (`InquisitorResponse`):

```json
{
  "id": 1,
  "userId": null,
  "fullName": "Tomas de Torquemada",
  "rank": "Grand Inquisitor",
  "title": "Prior"
}
```

---

### 4.6 Interrogations and Transcripts (`InterrogationController`, `/api/v1/interrogations`)

#### `POST /api/v1/interrogations` (`ROLE_ADMIN`, `ROLE_INQUISITOR`)
Schedules an interrogation session and optionally records an initial transcript under the authenticated user's ID.
Business rules:
- `hereticId`, `inquisitorId`, and `roomId` must exist (`404` otherwise).
- When `endTime` is provided, `endTime >= startTime` is required (`400` otherwise).
- Overlapping time slots in the same room are rejected with `409 Conflict` (back-to-back slots where `end1 == start2` are allowed).
- `sessionNumber` auto-increments per heretic when omitted.

Request (`InterrogationRequest`): `hereticId` (required), `inquisitorId` (required), `roomId` (required), `sessionNumber` (optional `>= 1`), `startTime` (required ISO-8601 UTC), `endTime` (optional ISO-8601 UTC), `methods` (optional, max 255), `confessionObtained` (optional boolean), `outcome` (optional, max 100), `transcript` (optional string).

```bash
curl -s -X POST http://localhost:8080/api/v1/interrogations \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"hereticId":1,"inquisitorId":1,"roomId":1,"startTime":"2026-12-10T10:00:00Z","endTime":"2026-12-10T12:00:00Z","methods":"Theological questioning","outcome":"Pending","transcript":"Initial opening statement."}'
```

Flat response (`InterrogationResponse`):

```json
{
  "id": 1,
  "hereticId": 1,
  "hereticName": "Mateo Alvarez",
  "inquisitorId": 1,
  "inquisitorName": "Tomas de Torquemada",
  "roomId": 1,
  "roomNumber": "CHAMBER-01",
  "sessionNumber": 1,
  "startTime": "2026-12-10T10:00:00Z",
  "endTime": "2026-12-10T12:00:00Z",
  "methods": "Theological questioning",
  "confessionObtained": false,
  "outcome": "Pending",
  "latestTranscript": "Initial opening statement."
}
```

#### `GET /api/v1/interrogations`
Lists interrogations (`List<InterrogationResponse>`) with optional query filters `hereticId`, `inquisitorId`, `roomId`.

#### `GET /api/v1/interrogations/{id}`, `PUT /api/v1/interrogations/{id}`, `DELETE /api/v1/interrogations/{id}`
Standard detail (`200`/`404`), update with collision checks (`200`/`400`/`404`/`409`), and admin-only delete (`204`/`403`/`404`).

#### `GET /api/v1/interrogations/{id}/records` and `POST /api/v1/interrogations/{id}/records`
- `GET`: returns ordered protocol entries (`List<InterrogationRecordResponse>`).
- `POST` (`ROLE_ADMIN`, `ROLE_INQUISITOR`, `ROLE_SCRIBE`): appends a transcript recorded by the authenticated user.

Request (`InterrogationRecordRequest`): `transcript` (required, non-blank).

```bash
curl -s -X POST http://localhost:8080/api/v1/interrogations/1/records \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"transcript":"Suspect denied all charges."}'
```

Response (`201 Created`, `InterrogationRecordResponse`):

```json
{
  "id": 2,
  "interrogationId": 1,
  "scribeUserId": 3,
  "transcript": "Suspect denied all charges."
}
```

---

### 4.7 Rooms and Equipment Inventory (`RoomController` and `InventoryController`)

#### Interrogation Rooms (`/api/v1/rooms`)
- `GET /api/v1/rooms`, `GET /api/v1/rooms/{id}`
- `POST /api/v1/rooms` (`201`, `409` duplicate `roomNumber`), `PUT /api/v1/rooms/{id}`, `DELETE /api/v1/rooms/{id}` (`ROLE_ADMIN`, `204`)
- Request (`RoomRequest`): `roomNumber` (required, max 50), `dungeonLevel` (required integer), `capacity` (required `>= 1`), `status` (optional: `AVAILABLE` | `OCCUPIED` | `MAINTENANCE`).

#### Central Inventory Items (`/api/v1/inventory/items`)
- `GET /api/v1/inventory/items`, `GET /api/v1/inventory/items/{id}`
- `POST /api/v1/inventory/items` (`201`, `409` duplicate `itemName`), `PUT /api/v1/inventory/items/{id}`, `DELETE /api/v1/inventory/items/{id}` (`ROLE_ADMIN`, `204`)
- Request (`InventoryItemRequest`): `itemName` (required, max 150), `category` (required, max 100), `condition` (optional: `NEW` | `GOOD` | `WORN` | `DAMAGED` | `UNUSABLE`), `quantity` (required `>= 0`).

#### Room Inventory Assignments and Aggregated View
- `GET /api/v1/inventory`: flat aggregated view across rooms with optional query params `roomId` and `availableOnly` (`true` returns only assignments where `roomStatus == AVAILABLE`, `condition != UNUSABLE`, `totalQuantity > 0`, and `quantityAssigned > 0`).
- `GET /api/v1/rooms/{roomId}/inventory`: equipment assigned to a single room (`404` if room missing).
- `POST /api/v1/rooms/{roomId}/inventory`: assigns an item to a room (`RoomInventoryRequest`: `itemId` required, `quantityAssigned >= 1`, `lastInspected` optional `YYYY-MM-DD`). Responses: `201`, `400`, `404`, `409` (duplicate `(roomId, itemId)`).
- `PUT /api/v1/rooms/{roomId}/inventory/{itemId}`: updates assignment (`RoomInventoryUpdateRequest`: `quantityAssigned >= 1`, optional `lastInspected`, optional `condition`). Responses: `200`, `400`, `404`.
- `DELETE /api/v1/rooms/{roomId}/inventory/{itemId}` (`ROLE_ADMIN`): removes assignment (`204`, `403`, `404`).

```bash
curl -s "http://localhost:8080/api/v1/inventory?availableOnly=true" \
  -H "Authorization: Bearer $TOKEN"
```

Flat response (`RoomInventoryResponse`):

```json
{
  "id": 1,
  "roomId": 1,
  "roomNumber": "CELL-A",
  "roomStatus": "AVAILABLE",
  "itemId": 1,
  "itemName": "Comfy Chair",
  "category": "Persuasion",
  "condition": "GOOD",
  "totalQuantity": 4,
  "quantityAssigned": 2,
  "lastInspected": "2026-12-01",
  "available": true
}
```

---

### 4.8 Stake and Verdict Statistics (`StatisticsController`, `/api/v1/statistics/verdicts`)

- `GET /api/v1/statistics/verdicts` (`ADMIN`, `INQUISITOR`, `SCRIBE`)
- Computes all totals and groupings via SQL `COUNT` and `GROUP BY` queries directly in PostgreSQL.

```bash
curl -s http://localhost:8080/api/v1/statistics/verdicts \
  -H "Authorization: Bearer $TOKEN"
```

Response (`200 OK`, `VerdictStatisticsResponse`):

```json
{
  "totalHeretics": 4,
  "baptizedCount": 2,
  "unbaptizedCount": 2,
  "totalInterrogations": 2,
  "verdictCounts": [
    { "verdict": "Stake", "count": 2 },
    { "verdict": "Penance", "count": 1 },
    { "verdict": "UNDECIDED", "count": 1 }
  ],
  "heresyTypeCounts": [
    { "heresyType": "Alchemy", "count": 2 },
    { "heresyType": "Blasphemy", "count": 1 },
    { "heresyType": "Sorcery", "count": 1 }
  ]
}
```
