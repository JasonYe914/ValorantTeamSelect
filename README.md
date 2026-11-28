# Valorant Team Select

This website is based on the team selection feature in Fifa. It gets valorant players from the database and allows the user to make their "perfect" Valorant team

The app has a React single-page frontend and a Spring Boot REST backend backed by PostgreSQL. You search for professional Valorant players by name, team, agent, ACS or K/D, then add up to five of them to a "fantasy team". A second page lists every player in the database with their key stats.

## Features

- Search players by one field at a time: name, team, agent, ACS, or KD (dropdown on the Team Selection page; press Enter or click Search).
- Build a fantasy team of up to 5 players ("Team full!" alert after that), and remove players from it. A "Team is ready!" message appears at 5 players. The team lives in browser state only and is not saved.
- "Player Stats" page: a table of all players (name, team, agent, ACS, KD).
- REST API (`/api/v1/vl`) to search, create, update and delete players.
- CORS configured for the Vite dev server (`http://localhost:5173`).

## Tech stack

| Layer | Technology | Version |
| --- | --- | --- |
| Frontend | React, React DOM | ^18.2.0 |
| Frontend | React Router DOM | ^6.30.1 |
| Frontend | Vite (+ `@vitejs/plugin-react`) | ^7.1.2 (+ ^5.0.0) |
| Frontend | ESLint | ^9.33.0 |
| Backend | Spring Boot (Web, Data JPA) | 3.5.5 |
| Backend | Java | 24 |
| Backend | Maven (via the included wrapper) | 3.9.11 |
| Database | PostgreSQL (JDBC driver `postgresql`) | tested with 17 |

## Project structure

```
ValorantTeamSelect/
├── README.md
├── frontend/                     React + Vite client
│   ├── package.json              scripts: dev, build, lint, preview
│   ├── vite.config.js
│   ├── eslint.config.js
│   └── src/
│       ├── main.jsx              app entry point
│       ├── App.jsx               nav bar and routes (/ and /stats)
│       ├── SearchPage.jsx        search + fantasy team builder
│       └── PlayerStatsPage.jsx   table of all players
└── backend/                      Spring Boot API
    ├── pom.xml
    ├── mvnw, mvnw.cmd            Maven wrapper (Unix / Windows)
    └── src/
        ├── main/java/com/example/Valorant_Team_picker/
        │   ├── ValorantTeamPickerApplication.java   entry point
        │   ├── Player.java                          JPA entity (table vlr_stats)
        │   ├── PlayerRepository.java                Spring Data repository
        │   ├── PlayerService.java                   search/CRUD logic
        │   ├── PlayerController.java                REST endpoints
        │   └── WebConfig.java                       CORS configuration
        ├── main/resources/
        │   ├── application-example.properties       config template (committed)
        │   └── application.properties               your real config (git-ignored)
        └── test/java/com/example/Valorant_Team_picker/
            └── ValorantTeamPickerApplicationTests.java
```

## Prerequisites

- [Node.js](https://nodejs.org/) 18 or newer (developed on Node 24 / npm 11)
- [JDK 24](https://jdk.java.net/24/) (or another distribution such as [Temurin](https://adoptium.net/))
- [PostgreSQL](https://www.postgresql.org/download/) (tested with 17), running on `localhost:5432`
- [Git](https://git-scm.com/downloads)

Maven does not need to be installed; the wrapper (`mvnw` / `mvnw.cmd`) downloads it.

## Setup guide

### 1. Clone the repository

```bash
git clone https://github.com/JasonYe914/ValorantTeamSelect.git
cd ValorantTeamSelect
```

### 2. Create the database

The example config points at the default database named `postgres` on `localhost:5432`, so you can use it as is. To use a dedicated database instead, create one and change the database name in `spring.datasource.url` (step 3):

```bash
psql -U postgres -c "CREATE DATABASE valorant;"
```

The backend maps the `Player` entity to a table named `vlr_stats`. With `spring.jpa.hibernate.ddl-auto=update` (the example setting), Hibernate creates the table if it is missing, but it will be empty. Load your player data into the `vlr_stats` table. The repository does not include a data source or import script, so this README does not prescribe one. Columns the entity expects:

| Column | Type | Notes |
| --- | --- | --- |
| `player` | text | primary key (the player name) |
| `team`, `agent` | text | |
| `rnd`, `k`, `a`, `d`, `fk`, `fd` | integer | |
| `r`, `acs`, `kd`, `ksat`, `adr`, `kpr`, `fkpr`, `fdpr`, `hs`, `cl`, `kmax` | real (float) | |

Alternatively, you can add players one at a time through the `POST /api/v1/vl` endpoint (see the API reference).

### 3. Configure the backend

Copy the template to the real (git-ignored) config file.

Bash (macOS / Linux / Git Bash):

```bash
cp backend/src/main/resources/application-example.properties backend/src/main/resources/application.properties
```

Windows PowerShell:

```powershell
Copy-Item backend\src\main\resources\application-example.properties backend\src\main\resources\application.properties
```

Then edit `application.properties`:

| Property | Example value | Meaning |
| --- | --- | --- |
| `spring.application.name` | `Valorant_Team_picker` | Application name |
| `spring.datasource.url` | `jdbc:postgresql://localhost:5432/postgres` | JDBC URL: host, port and database name |
| `spring.datasource.username` | `postgres` | Database user |
| `spring.datasource.password` | `CHANGE-ME` | Database password. Replace with your own |
| `spring.jpa.hibernate.ddl-auto` | `update` | Hibernate creates/updates tables to match the entity |
| `spring.jpa.show-sql` | `true` | Log generated SQL |
| `spring.jpa.properties.hibernate.dialect` | `org.hibernate.dialect.PostgreSQLDialect` | SQL dialect |
| `spring.jpa.properties.hibernate.format_sql` | `true` | Pretty-print logged SQL |
| `server.port` | `7070` | Port the API listens on |

### 4. Run the backend

From the `backend/` folder:

```bash
cd backend
./mvnw spring-boot:run
```

On Windows:

```powershell
cd backend
mvnw.cmd spring-boot:run
```

The API is now at http://localhost:7070/api/v1/vl.

### 5. Run the frontend

In a second terminal, from the repository root:

```bash
cd frontend
npm install
npm run dev
```

### 6. Open the app

Go to http://localhost:5173. Routes: `/` (Team Selection) and `/stats` (Player Stats).

## API reference

Base URL: `http://localhost:7070/api/v1/vl`. JSON bodies use the `Player` fields: `name`, `team`, `agent`, `rnd`, `r`, `acs`, `kd`, `ksat`, `adr`, `kpr`, `fkpr`, `fdpr`, `hs`, `cl`, `kmax`, `k`, `a`, `d`, `fk`, `fd`.

| Method | Path | Description |
| --- | --- | --- |
| GET | `/api/v1/vl/search` | List players, optionally filtered |
| POST | `/api/v1/vl` | Create a player |
| PUT | `/api/v1/vl` | Update a player |
| DELETE | `/api/v1/vl/{name}` | Delete a player by name |

### GET /api/v1/vl/search

Optional query parameters: `name`, `team`, `agent` (text), `acs`, `kd` (numbers). Only one filter is applied; if several are given, the first present in the order name, team, agent, acs, kd wins. With none, all players are returned.

- `name`, `team`, `agent`: match when equal to the stored value, or when the stored value lowercased equals the given text (so pass lowercase for a case-insensitive match). These are exact matches, not substring matches.
- `acs`, `kd`: players whose value is greater than or equal to the number given.

```bash
curl "http://localhost:7070/api/v1/vl/search?team=Sentinels"
curl "http://localhost:7070/api/v1/vl/search?kd=1.2"
```

```json
[
  {
    "name": "PlayerName", "team": "TeamName", "agent": "jett",
    "rnd": 300, "r": 1.15, "acs": 245.3, "kd": 1.2, "ksat": 0.75,
    "adr": 155.1, "kpr": 0.8, "fkpr": 0.15, "fdpr": 0.1, "hs": 25.0,
    "cl": 15.0, "kmax": 30.0, "k": 240, "a": 90, "d": 200, "fk": 45, "fd": 30
  }
]
```

### POST /api/v1/vl

Creates the player and returns it with status `201 Created`. If a player with that name already exists, nothing is saved and the submitted body is still returned with `201`.

```bash
curl -X POST http://localhost:7070/api/v1/vl \
  -H "Content-Type: application/json" \
  -d '{"name":"NewPlayer","team":"TeamName","agent":"jett","acs":250.0,"kd":1.3}'
```

```json
{ "name": "NewPlayer", "team": "TeamName", "agent": "jett", "acs": 250.0, "kd": 1.3, "rnd": null, "k": null }
```

### PUT /api/v1/vl

Updates an existing player, found by `name`. Only `team`, `acs`, `kd`, `k`, `d` and `a` are updated. Returns `200 OK` with the saved player. If the player does not exist, the submitted body is returned and nothing is saved.

```bash
curl -X PUT http://localhost:7070/api/v1/vl \
  -H "Content-Type: application/json" \
  -d '{"name":"NewPlayer","team":"OtherTeam","acs":260.0,"kd":1.4,"k":10,"d":5,"a":3}'
```

```json
{ "name": "NewPlayer", "team": "OtherTeam", "agent": "jett", "acs": 260.0, "kd": 1.4, "k": 10, "d": 5, "a": 3 }
```

### DELETE /api/v1/vl/{name}

Deletes the player with that name. Returns `200 OK` with an empty body (also when no such player exists).

```bash
curl -X DELETE http://localhost:7070/api/v1/vl/NewPlayer
```

## Running tests and lint

```bash
# Backend (from backend/). The single test is a Spring context test and needs the database to be reachable.
./mvnw test

# Frontend (from frontend/). There are lint and build checks only, no unit tests.
npm run lint
npm run build
```

## Building for production

```bash
# Frontend: outputs static files to frontend/dist (preview locally with `npm run preview`)
cd frontend && npm run build

# Backend: outputs backend/target/Valorant_Team_picker-0.0.1-SNAPSHOT.jar
cd backend && ./mvnw package
java -jar target/Valorant_Team_picker-0.0.1-SNAPSHOT.jar
```

Make sure `application.properties` exists before packaging. The database must also be reachable if tests run during `package`; add `-DskipTests` to skip them.

## Configuration notes

- Backend port: `7070` (`server.port`). Frontend dev server: `5173` (Vite default).
- CORS: `backend/src/main/java/com/example/Valorant_Team_picker/WebConfig.java` allows only origin `http://localhost:5173` for `/api/**` with methods GET, POST, PUT, DELETE. If you serve the frontend from another origin, update it there.
- The API URL is hardcoded as `const API_BASE = "http://localhost:7070/api/v1/vl";` in `frontend/src/SearchPage.jsx` (line 2) and `frontend/src/PlayerStatsPage.jsx` (line 4). Change both if you change the backend host or port.
- Known quirk: the frontend uses `player.id` as a React key and in the duplicate/remove checks, but the API returns no `id` field (the identifier is `name`).

## Troubleshooting

- **Port already in use** (`Port 7070 was already in use`, or Vite on 5173): stop the other process, or change `server.port` / run `npm run dev -- --port <n>`. If you change the frontend port, update the CORS origin in `WebConfig.java`; if you change the backend port, update `API_BASE`.
- **Database connection refused / authentication failed**: make sure PostgreSQL is running on `localhost:5432`, that the URL, username and password in `application.properties` are correct, and that the database exists.
- **CORS errors in the browser console**: open the app at exactly `http://localhost:5173` (not `127.0.0.1`), and make sure the backend is running.
- **Wrong Java version** (for example `invalid target release: 24`): run `java -version` and install JDK 24; check that `JAVA_HOME` points to it.
- **`./mvnw: Permission denied`**: run `chmod +x backend/mvnw`.
- **Empty results**: the `vlr_stats` table has no rows; load player data (see setup step 2).

## Security note

`backend/src/main/resources/application.properties` holds your database credentials and is git-ignored by `backend/.gitignore`. Never commit it or put real passwords in `application-example.properties`.
