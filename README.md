# Expense Tracker

A self-hosted, full-stack personal expense tracker for Indian bank accounts (Axis, SBI, Bank of Baroda). It builds your ledger **automatically from the debit/credit alerts your bank already sends you** (email and SMS). It never asks for, or stores, net-banking credentials.

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3-6DB33F?logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-18-20232A?logo=react&logoColor=61DAFB)
![Postgres](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)
![Android](https://img.shields.io/badge/Android-Kotlin-3DDC84?logo=android&logoColor=white)

> **Working with an AI assistant or picking this up later?** Read [Project context](#project-context-for-ai-assistants-and-new-contributors) first. It is written to be enough to continue the work without any prior conversation.

---

## Why alerts and not bank APIs?

India's Account Aggregator framework only lets entities regulated by RBI, SEBI, IRDAI or PFRDA consume data, so an individual cannot get production access. Screen-scraping needs your password, which is unsafe and is deliberately **not** supported. Parsing your own alert emails and SMS is the safe, automatable route for a person.

## Architecture

```
Bank alert email ──► Gmail IMAP poller (read-only label) ─┐
Bank alert SMS ───► Android forwarder app ──HTTPS POST────┤
                    (X-Ingest-Token)                      ▼
                                              POST /api/ingest/alert
                                                       ▼
                              parse (Axis · SBI · BoB) → dedupe → categorise
                                                       ▼
                                                  PostgreSQL
                                                       ▼
                          React dashboard (bento style) via /api/summary etc.
```

| Folder | What it is |
|---|---|
| `backend/` | Spring Boot 3.3 (Java 21): parsers, ingest, REST API, Gmail poller, Flyway migrations |
| `frontend/` | React 18 and Vite dashboard (bento-style UI), served by nginx in Docker |
| `android-forwarder/` | Small Kotlin app that forwards bank SMS to the backend |
| `docker-compose.yml` | Postgres, backend and frontend together |
| `.github/workflows/ci.yml` | Builds and tests backend, frontend, Android APK and Docker images |

## Project context for AI assistants and new contributors

### Goal and constraints
- Personal, single-user tool, hosted by the owner (target: a small AWS EC2/Lightsail box running Docker Compose).
- Data comes only from bank alerts (email/SMS) and, later, statement imports. **Never** add features that collect bank credentials, OTPs, full card numbers or CVVs. Store only the last 4 digits of an account.
- Real data and secrets never go in git. `.env` is git-ignored. Tests use synthetic alerts only.

### Current state
Done:
- Parsers for Axis (account and card), SBI (UPI and statement style) and Bank of Baroda, with unit tests.
- Ingest service (dedupe by SHA-256 key, keyword categoriser), REST API, Basic auth plus an `X-Ingest-Token` header for the ingest endpoint only.
- Gmail IMAP poller (off unless `MAIL_POLLER_ENABLED=true`).
- Dashboard: login, month picker, totals, by-category and by-bank bars, editable categories.
- Android SMS forwarder (sender-ID filter, WorkManager retry).
- Dockerfiles, compose file, CI.

Known gaps and next steps (pick up here):
1. **Parser accuracy:** regexes were written from representative alert wording and **not verified against real alerts**. Get redacted real alerts per bank and variant (UPI, IMPS, NEFT, card, credit, ATM) and add each to `backend/src/test/java/com/shritej/expensetracker/ParserTest.java`, then fix the parser. This is the highest-value next task.
2. **Statement import:** CSV/PDF upload for reconciliation (Apache POI/PDFBox; password-protected PDFs). Not started.
3. **Budgets and alerts:** per-category budgets, overspend notifications, weekly summary email. Not started.
4. **Recurring payments detection.** Not started.
5. **Infrastructure as code:** Terraform for AWS (EC2/Lightsail or ECS and RDS), plus S3 backups of the Postgres volume. Not started.
6. **PWA:** web manifest and service worker so the dashboard installs on a phone. Not started.
7. **Hardening:** HTTPS termination (Caddy or ALB), rate limiting on `/api/ingest/alert`, optional MFA.

### Key code locations
| Concern | File |
|---|---|
| Bank parsers | `backend/src/main/java/com/shritej/expensetracker/parser/{Axis,Sbi,Bob}AlertParser.java` |
| Parser registry (first match wins) | `.../parser/AlertParserRegistry.java` |
| Ingest, dedupe key | `.../service/IngestService.java` |
| Category rules | `.../service/Categoriser.java` |
| Monthly summary | `.../service/SummaryService.java` |
| REST endpoints | `.../web/ApiController.java` |
| Security (basic auth plus ingest token) | `.../web/SecurityConfig.java` |
| Gmail poller | `.../mail/GmailImapPoller.java` |
| DB schema | `backend/src/main/resources/db/migration/V1__init.sql` |
| UI | `frontend/src/App.jsx`, `frontend/src/styles.css` |
| Android receiver and worker | `android-forwarder/app/src/main/java/com/shritej/smsforwarder/` |

### Conventions
- To add a bank: implement `AlertParser`, annotate with `@Component` (it is auto-registered), and add tests with sample alerts. Schema changes go in a new Flyway migration (`V2__...sql`). Never edit `V1`.
- The UI style is a bento grid: white background, 2-3px black outlines, rounded tiles in blue `#3b5bfd`, red `#ff5a4f`, lime `#b6f23c`, lavender `#b8a6ff` and yellow `#ffc83d`, bold sans-serif type and black pill buttons. Keep new screens consistent.
- Before finishing any change, run the checks in [Verify your changes](#verify-your-changes).

### Environment variables (`.env`, see `.env.example`)
| Variable | Purpose |
|---|---|
| `DB_PASSWORD` | Postgres password (compose) |
| `APP_USER`, `APP_PASSWORD` | Dashboard login (the backend refuses to start without a password) |
| `INGEST_TOKEN` | Shared secret for `POST /api/ingest/alert` (SMS forwarder) |
| `MAIL_POLLER_ENABLED`, `GMAIL_USER`, `GMAIL_APP_PASSWORD`, `GMAIL_FOLDER` | Gmail IMAP polling (use an app password and a dedicated label) |

### API
| Method | Path | Purpose |
|---|---|---|
| POST | `/api/ingest/alert` | Ingest one alert: `{"body": "...", "source": "SMS", "receivedAt": "2026-01-12T14:22:10"}` (token or basic auth) |
| GET | `/api/transactions?month=YYYY-MM` | List transactions |
| GET | `/api/summary?month=YYYY-MM` | Totals, by category, by bank |
| PATCH | `/api/transactions/{id}/category` | Re-categorise: `{"category": "Food"}` |
| DELETE | `/api/data` | Delete all data |
| GET | `/actuator/health` | Health check (no auth) |

---

## Local setup (IDE)

### Prerequisites
| Tool | Version | Needed for |
|---|---|---|
| JDK | 21 (a full JDK, not only a JRE) | backend |
| Maven | 3.9+ (or IDE bundled) | backend |
| Node.js | 20+ | frontend |
| Docker | recent | Postgres, or the whole stack |
| Android Studio | Koala+ (JDK 17 bundled) | android-forwarder (optional) |

### Option A: everything in Docker (quickest)
```bash
cp .env.example .env        # set strong values
docker compose up --build   # UI at http://localhost, login with APP_USER / APP_PASSWORD
```

### Option B: develop in an IDE
1. **Database:**
   ```bash
   docker run -d --name expenses-db -p 5432:5432 \
     -e POSTGRES_DB=expenses -e POSTGRES_USER=expenses -e POSTGRES_PASSWORD=expenses postgres:16-alpine
   ```
2. **Backend** (IntelliJ IDEA or VS Code with the Java extension): open the `backend/` folder as a Maven project, set the project SDK to JDK 21, then run `ExpenseTrackerApplication` with the environment variable `APP_PASSWORD=dev-password` (and optionally `INGEST_TOKEN=dev-token`). The DB defaults match the container above. Or from a terminal:
   ```bash
   cd backend && APP_PASSWORD=dev-password INGEST_TOKEN=dev-token mvn spring-boot:run
   ```
   It serves on http://localhost:8080.
3. **Frontend** (VS Code or WebStorm): open `frontend/`.
   ```bash
   cd frontend && npm install && npm run dev
   ```
   Vite serves http://localhost:5173 and proxies `/api` to port 8080. Sign in as `admin` with `dev-password`.
4. **Try it without any bank:**
   ```bash
   curl -X POST localhost:8080/api/ingest/alert -H "X-Ingest-Token: dev-token" -H "Content-Type: application/json" \
     -d '{"body":"Rs.750.00 Dr. to A/c XX4321 on 12-01-26 by UPI/123456789012/Uber. Avl Bal Rs.8,250.00 -Bank of Baroda","receivedAt":"2026-01-12T14:22:10"}'
   ```
   Then set the dashboard month to January 2026.

### Android forwarder (optional)
1. Open `android-forwarder/` in Android Studio and let Gradle sync.
2. Run on a physical phone (the emulator can fake SMS from the emulator controls too).
3. In the app: enter your server URL (**must be https**), the `INGEST_TOKEN`, and your banks' SMS sender IDs (defaults cover Axis, SBI and BoB). Tap **Grant SMS permission**, **Test connection**, then **Save**.
4. CI also builds a debug APK on every push (Actions, then the `sms-forwarder-debug-apk` artifact). Android only: iOS does not allow apps to read SMS.

### Verify your changes
```bash
cd backend  && mvn -B verify            # unit and integration tests (H2 in memory, no Postgres needed)
cd frontend && npm install && npm run build
cd android-forwarder && ./gradlew assembleDebug
```
If you have only a JRE locally, run Maven inside Docker: `docker run --rm -v "$PWD":/app -w /app maven:3.9-eclipse-temurin-21 mvn -B verify`.

### Turn on email ingestion
1. In Gmail, create a label (for example `BankAlerts`) with a filter for your banks' alert senders (skip the inbox is fine).
2. Enable IMAP and create an **app password** (requires 2-step verification). Never use your main password.
3. Set `MAIL_POLLER_ENABLED=true`, `GMAIL_USER`, `GMAIL_APP_PASSWORD`, `GMAIL_FOLDER=BankAlerts`, and restart the backend. Unread messages in that label are parsed every 2 minutes.

## Deploy on AWS (small, about $10 a month)
1. Launch an Ubuntu EC2 or Lightsail instance, install Docker, clone the repo, and create `.env`.
2. Run `docker compose up -d --build`, and put HTTPS in front (Caddy, or an ALB with ACM). Restrict the security group.
3. Back up the `pgdata` volume to S3 on a schedule.
Terraform for this is still on the to-do list above.

## Security notes
- Single-user HTTP Basic auth: always serve over HTTPS. Rotate `APP_PASSWORD` and `INGEST_TOKEN` if exposed.
- Use a dedicated mailbox or label with an app password for the poller.
- `DELETE /api/data` wipes all stored transactions.

## License
MIT
