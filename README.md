<div align="center">

# 📬 Did They Reply?

**Crowd-sourced truth about which companies actually reply to job applicants.**

Ever applied to a company and heard nothing but silence? So did everyone else.
_Did They Reply?_ lets people vote — anonymously, one vote per device — on whether a
company got back to them, turning thousands of quiet ghostings into a public signal.

[![Java](https://img.shields.io/badge/Java-25-orange.svg)](https://openjdk.org/projects/jdk/25/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Supabase-blue.svg)](https://supabase.com/)
[![Build](https://img.shields.io/badge/build-Maven-red.svg)](https://maven.apache.org/)

</div>

---

## ✨ What it does

A company is identified by its **LinkedIn slug** (e.g. `jellyfish_japan`) — pulled straight
from LinkedIn's own URL, so there's no fuzzy display-name matching. For each company, anyone
can cast a single vote describing their experience:

| Status            | Meaning                                    |
| ----------------- | ------------------------------------------ |
| `HEARD_BACK`      | The company actually replied 🎉            |
| `NO_RESPONSE_YET` | Applied, still waiting in the void 👻       |
| `NOT_APPLIED`     | Haven't applied — just curious 👀          |

Votes are keyed to a **device ID**, and a database-level unique constraint on
`(company_id, device_id)` guarantees **one vote per device per company**. Re-voting simply
updates your existing vote instead of stuffing the ballot.

---

## 🏗️ Architecture

A clean, layered Spring Boot service:

```
┌─────────────────────┐
│   CompanyController │   REST endpoints  (/api/companies/**)
└──────────┬──────────┘
           │
┌──────────▼──────────┐
│     VoteService     │   Business logic — upsert votes, aggregate stats
└──────────┬──────────┘
           │
┌──────────▼──────────┐
│   Spring Data JPA   │   CompanyRepository · VoteRepository
│    (Repositories)   │
└──────────┬──────────┘
           │
┌──────────▼──────────┐
│  PostgreSQL / Supabase │  companies · votes
└─────────────────────┘
```

**Entities** — `Company`, `Vote`, and the `VoteStatus` enum. Timestamps (`createdAt`,
`updatedAt`) are managed automatically by Hibernate via `@CreationTimestamp` /
`@UpdateTimestamp`. Hibernate auto-creates the schema from the entity classes
(`ddl-auto=update`).

---

## 🚀 Getting started

### Prerequisites

- **JDK 25**
- A **PostgreSQL** database (this project uses [Supabase](https://supabase.com/))
- Maven — or just use the bundled wrapper (`./mvnw`)

### Configuration

Database settings live in `src/main/resources/application.properties`. Prefer environment
variables over hard-coding credentials:

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.show-sql=true
```

> ⚠️ **Never commit real credentials.** Keep secrets in environment variables or an
> untracked local config file.

### Run it

macOS (Homebrew JDK 25):

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@25/libexec/openjdk.jdk/Contents/Home
./mvnw spring-boot:run
```

The app starts on **`http://localhost:8080`**. On first boot, Hibernate creates the
`companies` and `votes` tables automatically — check your Supabase **Table Editor** to
confirm.

---

## 📡 API reference

Base path: `/api/companies`

### Get a company's stats

```http
GET /api/companies/{slug}/stats?deviceId={deviceId}
```

Returns aggregate counts for a company. `deviceId` is optional — include it to also learn
how *this* device voted. Unknown companies return zeroed stats rather than a 404.

**Example**

```bash
curl "http://localhost:8080/api/companies/jellyfish_japan/stats?deviceId=abc-123"
```

```json
{
  "slug": "jellyfish_japan",
  "displayName": "Jellyfish Japan",
  "heardBackCount": 42,
  "noResponseCount": 128,
  "userStatus": "NO_RESPONSE_YET"
}
```

### Submit (or update) a vote

```http
POST /api/companies/{slug}/votes
Content-Type: application/json
```

If the company isn't in the database yet, it's created on the fly from the request body.
Voting again from the same device updates the existing vote.

**Request body**

```json
{
  "deviceId": "abc-123",
  "status": "HEARD_BACK",
  "displayName": "Jellyfish Japan",
  "logoUrl": "https://example.com/logo.png"
}
```

**Example**

```bash
curl -X POST "http://localhost:8080/api/companies/jellyfish_japan/votes" \
  -H "Content-Type: application/json" \
  -d '{"deviceId":"abc-123","status":"HEARD_BACK","displayName":"Jellyfish Japan"}'
```

Responds with the same `StatsResponse` shape as the stats endpoint, reflecting your vote.

---

## 🗂️ Project structure

```
src/main/java/com/didthereply
├── DidthereplyApplication.java     # Spring Boot entry point
├── controller
│   └── CompanyController.java      # REST endpoints
├── service
│   └── VoteService.java            # Upsert + aggregation logic
├── repository
│   ├── CompanyRepository.java      # findByLinkedinSlug
│   └── VoteRepository.java         # findByCompanyAndDeviceId, countByCompanyAndStatus
├── entity
│   ├── Company.java
│   ├── Vote.java
│   └── VoteStatus.java             # HEARD_BACK · NO_RESPONSE_YET · NOT_APPLIED
└── dto
    └── VoteDto.java                # VoteRequest · StatsResponse
```

---

## 🛠️ Tech stack

- **Java 25** · **Spring Boot 4.1.0**
- **Spring Web** — REST API
- **Spring Data JPA / Hibernate** — persistence & schema management
- **PostgreSQL** on **Supabase**
- **Maven** — build & dependency management

---

<div align="center">

_Built to make corporate silence a little less lonely._ 💌

</div>
