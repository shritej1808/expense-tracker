# Expense Tracker

A self-hosted, full-stack personal expense tracker for Indian bank accounts. It builds your ledger **automatically from the debit/credit alerts your bank already sends you**. It never asks for, or stores, net-banking credentials.

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3-6DB33F?logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-18-20232A?logo=react&logoColor=61DAFB)
![Postgres](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)

## Why alerts and not bank APIs?

India's Account Aggregator framework only allows RBI/SEBI/IRDAI/PFRDA-regulated entities to consume data, and screen-scraping needs your password, which is unsafe. Parsing your own alert emails/SMS is the safe, automatable route for an individual.

## How it works

```
Bank alert (email / SMS)
   ├─ Gmail IMAP poller (read-only mailbox/label)
   └─ POST /api/ingest/alert (SMS forwarder, X-Ingest-Token)
            ▼
 parse (Axis · SBI · Bank of Baroda) → de-duplicate → categorise → PostgreSQL
            ▼
 React dashboard (bento-style): spend, income, by category, by bank
```

- **Parsers:** `backend/src/main/java/.../parser`. One class per bank, covered by unit tests.
- **Dedupe:** SHA-256 of bank, account, type, amount and reference/timestamp, so repeated alerts never double count.
- **Categories:** keyword rules (`Categoriser`), editable per transaction in the UI.
- **Privacy:** only the last 4 digits of an account are stored. `DELETE /api/data` wipes everything.

> Alert wording differs between card/account/UPI variants and changes over time. The regexes ship with representative samples. Add a real (redacted) alert to `ParserTest` and adjust the parser if one doesn't match.

## Run in the browser (no local setup)

[![Open in GitHub Codespaces](https://github.com/codespaces/badge.svg)](https://codespaces.new/shritej1808/expense-tracker)

Click the badge. The Codespace generates a `.env` with random secrets, builds the stack and opens the UI. Sign in as `admin` with the password from `grep APP_PASSWORD .env` in the terminal. Codespaces sleep when idle, so for always-on alert polling deploy it to a small server instead (see below).

## Run locally

```bash
cp .env.example .env      # set strong values
docker compose up --build # UI on http://localhost
```

Dev mode: `cd backend && mvn spring-boot:run` (Postgres required) and `cd frontend && npm install && npm run dev`.

### Automate ingestion
1. **Gmail:** create a label (for example `BankAlerts`) with a filter for your banks' alert senders. Enable IMAP and create an app password, then set `MAIL_POLLER_ENABLED=true`, `GMAIL_USER`, `GMAIL_APP_PASSWORD` and `GMAIL_FOLDER`.
2. **SMS (optional):** forward bank SMS from your phone (for example with an SMS-forwarding app or Tasker) to
   `POST https://<host>/api/ingest/alert` with header `X-Ingest-Token: <INGEST_TOKEN>` and JSON `{"body": "<sms text>", "source": "SMS"}`.

## API

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/ingest/alert` | Ingest one alert (token or basic auth) |
| GET | `/api/transactions?month=YYYY-MM` | List transactions |
| GET | `/api/summary?month=YYYY-MM` | Totals, by category, by bank |
| PATCH | `/api/transactions/{id}/category` | Re-categorise |
| DELETE | `/api/data` | Delete all data |

## Deploy on AWS

Single small EC2/Lightsail instance with Docker Compose (about $10 a month):
1. Launch Ubuntu, install Docker, clone this repo and create `.env`.
2. Put it behind HTTPS (Caddy or an ALB with ACM) and restrict the security group.
3. Back up the `pgdata` volume to S3 on a schedule.

## Security notes
- Single-user HTTP Basic auth. Always serve over HTTPS.
- Secrets only in `.env` or the environment. No real data in the repo.
- Use a dedicated mailbox or label with an app password for the poller.

## License
MIT
