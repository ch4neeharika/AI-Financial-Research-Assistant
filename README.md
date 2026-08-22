# AI Financial Research Assistant

Production-ready scaffold for a research assistant that lets users log in, upload financial PDFs, ask questions, and review cited document pages.

Auth, market-data lookup, PDF upload with page-text indexing, and cited question answering are implemented. Answers are extractive (retrieved from your PDFs); they do not call an external LLM.

## Preview

The UI includes a fake two-page **Acme Corp FY2024** report for preview. Use **Use sample Acme report** on Documents to upload it, then ask questions on Research.

**Sign in**

![Sign in](docs/screenshots/login.png)

**Documents**

![Documents](docs/screenshots/documents.png)

**Research**

![Research](docs/screenshots/research.png)

**Cited page**

![Cited page](docs/screenshots/cited-page.png)

## Stack

| Layer | Technology |
| --- | --- |
| Backend | Java 21, Spring Boot 3.5, Maven, Spring Security, Spring Data JPA, Flyway |
| Database | PostgreSQL 16 |
| Frontend | React, TypeScript, Vite, Tailwind CSS |
| Runtime | Docker Compose |

## Project layout

```
.
├── backend/          Spring Boot API (layered architecture)
├── frontend/         React SPA (sample PDF in public/samples/)
├── docs/screenshots/ README preview images
├── docker-compose.yml
└── .env.example
```

Backend packages follow a classic layered model:

- `controller` — REST endpoints
- `service` — application use cases (auth, market data, documents, and Q&A)
- `client` — outbound providers (Yahoo Finance behind `FinancialDataProvider`)
- `repository` — Spring Data JPA
- `domain` — persistence entities
- `dto` — API request/response contracts
- `security` — JWT issuance, validation, and request filter
- `config` — security, CORS, OpenAPI, async
- `exception` — global error handling

## Local development

### Prerequisites

- Java 21
- Maven 3.9+
- Node.js 20+
- Docker Desktop

### Database

```bash
docker compose up postgres -d
cp .env.example .env
```

### Backend

Requires **JDK 21**. From `backend/`:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

API: `http://localhost:8080`  
OpenAPI: `http://localhost:8080/swagger-ui.html`

### Frontend

```bash
cd frontend
npm install
npm run dev
```

UI: `http://localhost:5173`

### Full stack (Docker)

```bash
docker compose up --build
```

## Auth API

Register and login persist users in PostgreSQL and return a JWT. Send `Authorization: Bearer <token>` on document and query routes. The UI at `/login` can register or sign in.

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/v1/auth/register` | Create an account |
| POST | `/api/v1/auth/login` | Authenticate |

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"email":"you@example.com","password":"password1","fullName":"Your Name"}'

curl -X POST http://localhost:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"you@example.com","password":"password1"}'
```

Duplicate emails return **409**. Bad credentials return **401**.

## Market data API

Public company data is retrieved from Yahoo Finance (the same source `yfinance` uses) through a replaceable provider. No API key is required.

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/v1/company/{ticker}` | Company profile |
| GET | `/api/v1/stock/{ticker}` | Latest quote |
| GET | `/api/v1/financials/{ticker}` | Statements and key metrics |
| GET | `/api/v1/history/{ticker}?period=1y` | Daily price history |

Allowed history periods: `1d`, `5d`, `1mo`, `3mo`, `6mo`, `1y`, `2y`, `5y`, `10y`, `ytd`, `max`.

```bash
curl http://localhost:8080/api/v1/company/AAPL
curl http://localhost:8080/api/v1/stock/AAPL
curl http://localhost:8080/api/v1/financials/AAPL
curl 'http://localhost:8080/api/v1/history/AAPL?period=1y'
```

```bash
cd backend
./mvnw test
```

## Documents and research API

Sign in, then send `Authorization: Bearer <token>`. Upload a PDF to extract page text. Ask a question to search those pages and return an answer with citations.

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/v1/documents` | List uploaded reports |
| POST | `/api/v1/documents` | Upload a financial PDF |
| GET | `/api/v1/documents/{id}` | Document metadata |
| GET | `/api/v1/documents/{id}/file` | Stored PDF |
| GET | `/api/v1/documents/{id}/pages/{pageNumber}` | Cited page text |
| POST | `/api/v1/queries` | Ask a question |
| GET | `/api/v1/queries/{id}` | Question + answer + citations |
