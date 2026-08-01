# Ad Attribution Tracker

Android assignment app: reliable event collection, deduplication, Room-backed queue, and mock network ingestion with retries.

**Stack:** Kotlin · Jetpack Compose · MVVM · Room · Coroutines

---

## Features

- Report events via JSON (multiple events) or quick-add buttons
- Enrich each queued event with `timestamp` + `sessionId` (cold-start session)
- Strict dedup:
  - `INSTALL` — once ever
  - `VISIT` — once per session
  - `ADD_TO_CART` / `PURCHASE` — always accepted
- Room persistence for pending + processed events (survives app kill)
- Mock ingestion: random **1–5s** delay, **20%** failure, retry until success
- **Queue** screen — In Progress / Failed · Retrying
- **Statistics** screen — totals, unique visits, per-type counts, breakdown

---

## How to run

1. Open the project in **Android Studio**
2. Sync Gradle
3. Run on an emulator or device (API 24+)

### Sample JSON

```json
{
  "events": [
    { "type": "INSTALL" },
    { "type": "VISIT" },
    { "type": "ADD_TO_CART" },
    { "type": "PURCHASE" }
  ]
}
```

In the app: tap **+** → paste/edit JSON → **Submit JSON**, or use **Sample batch** / **Quick add**.

---

## Architecture (short)

```
UI (Compose) → ViewModel → EventRepository → Room
                              ↑
              EventIngestionWorker (mock network)
```

| Piece | Role |
|--------|------|
| `EventRepository` | Accept JSON/events, dedupe, enrich, enqueue |
| `SessionManager` | One UUID per app process (session) |
| `pending_events` | Durable queue |
| `processed_events` | Successful ingestions (stats source) |
| `EventIngestionWorker` | Delay, 20% fail, continuous retry |

Started from `EventTrackerApp` so the pipeline runs with the process.

---

## Build APK

```bash
./gradlew assembleDebug
```

Output:

`app/build/outputs/apk/debug/app-debug.apk`

(or the renamed debug APK under the same folder)

---

## Package

`com.example.eventtracker`
