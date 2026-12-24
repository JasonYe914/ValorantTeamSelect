# Valorant Team Select

This website is based on the team selection feature in Fifa. It gets valorant players from the database and allows the user to make their "perfect" Valorant team

The app has a React single-page frontend and a Spring Boot REST backend backed by PostgreSQL. You pick five professional Valorant players, compare every player's stats, and then play your five through a simulation of VALORANT Champions 2025.

## Features

- **Team** (`/`): five boxes (Duelist, Initiator, Controller, Sentinel, Flex) with each player's rating and stats, Swap and Remove, the team score, a random five, drag and drop into the boxes with a mouse on wide screens, and a player list you can search by name, team or agent, filter by role, and read each player's effect on the team score from.
- **Players** (`/players`): a sortable stats table with the same search and filters. Players can be added from here.
- **Tournament** (`/tournament`): needs five players. Pick which Champions 2025 team yours replaces and see your title chance over 10,000 simulated runs, a full bracket for one run (with round-by-round playback), and every team's odds.
  - *Most common run*: your team's most frequent final placement, then the most frequent path (your own matches: stage, opponent and result) within that placement, then the earliest such run.
  - *A run you win*: the earliest run where your team is champion. Disabled if there is none.
  - *Random run*: one run number drawn for each simulation.
- The lineup is shared between the pages. It lives in browser memory only and is lost on refresh.
- REST API to search, create, update and delete players, rate and score them, and simulate the tournament.
- CORS configured for the Vite dev server (`http://localhost:5173`).

## Tech stack

| Layer | Technology | Version |
| --- | --- | --- |
| Frontend | React, React DOM | ^18.2.0 |
| Frontend | React Router DOM | ^6.30.1 |
| Frontend | Vite (+ `@vitejs/plugin-react`) | ^7.1.2 (+ ^5.0.0) |
| Frontend | Fonts: `@fontsource/anton`, `@fontsource/barlow` | 5.3.1 |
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
│       ├── App.jsx               nav bar, routes, shared player load and lineup
│       ├── index.css             shared colours, fonts, buttons and filters
│       ├── api.js                API base URL and requests
│       ├── players.js            player loading, filtering and formatting
│       ├── lineup.js             the five boxes and the team score
│       ├── tournament.js         bracket layout and percentages
│       ├── SharedControls.jsx    search, role filters, status messages
│       ├── RoleEmblem.jsx        role emblems
│       ├── TeamPage.jsx          Team screen (with TeamPage.css)
│       ├── PlayerPicker.jsx      player list on the Team screen
│       ├── PlayersPage.jsx       Players screen (with PlayersPage.css)
│       ├── TournamentPage.jsx    Tournament screen (with TournamentPage.css)
│       └── Bracket.jsx           group and playoff brackets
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
        │   ├── WebConfig.java                       CORS configuration
        │   ├── team/                                ratings, team score, random team
        │   └── tournament/                          Champions 2025 simulation
        ├── main/resources/
        │   ├── application-example.properties       config template (committed)
        │   ├── application.properties               your real config (git-ignored)
        │   └── champions2025.json                   real teams and their players
        └── test/java/com/example/Valorant_Team_picker/   unit tests and a context test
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
| `r`, `acs`, `kd`, `kast`, `adr`, `kpr`, `fkpr`, `fdpr`, `hs`, `cl`, `kmax` | real (float) | |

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

Go to http://localhost:5173. Routes: `/` (Team), `/players` (Players) and `/tournament` (Tournament).

## API reference

Base URL: `http://localhost:7070/api/v1/vl`. JSON bodies use the `Player` fields: `name`, `team`, `agent`, `rnd`, `r`, `acs`, `kd`, `kast`, `adr`, `kpr`, `fkpr`, `fdpr`, `hs`, `cl`, `kmax`, `k`, `a`, `d`, `fk`, `fd`.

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

`kast`, `hs` and `cl` are fractions (`0.75` means 75%). Stats can be `null`.

```bash
curl "http://localhost:7070/api/v1/vl/search?team=Sentinels"
curl "http://localhost:7070/api/v1/vl/search?kd=1.2"
```

```json
[
  {
    "name": "PlayerName", "team": "TeamName", "agent": "jett",
    "rnd": 300, "r": 1.15, "acs": 245.3, "kd": 1.2, "kast": 0.75,
    "adr": 155.1, "kpr": 0.8, "fkpr": 0.15, "fdpr": 0.1, "hs": 0.25,
    "cl": 0.15, "kmax": 30.0, "k": 240, "a": 90, "d": 200, "fk": 45, "fd": 30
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

### Team and tournament endpoints

| Method | Path | Description |
| --- | --- | --- |
| POST | `/api/v1/team/score` | Score a team of 1 to 5 players by name |
| GET | `/api/v1/team/random` | Generate a random team (optional `seed`) and score it |
| GET | `/api/v1/team/ratings` | Role and rating of every player, highest rating first |
| GET | `/api/v1/tournament/champions-2025/teams` | Score the 16 real Champions 2025 teams |
| POST | `/api/v1/tournament/champions-2025/simulate` | Simulate Champions 2025 with your team |

`POST /api/v1/team/score` returns `400` for an empty list, more than 5 names or duplicate names. Names not found in the database are listed in `missingPlayers` and ignored in the average.

```bash
curl -X POST http://localhost:7070/api/v1/team/score \
  -H "Content-Type: application/json" \
  -d '{"playerNames":["something","Jinggg","f0rsakeN","d4v41","PatMen"]}'
# {"score":63.38,"players":[{"name":"something","team":"PRX","agent":"Yoru","role":"DUELIST","rating":75.0}, ...],"missingPlayers":[]}

curl "http://localhost:7070/api/v1/team/random?seed=42"
# same shape as the score response, with 5 players covering all four roles

curl http://localhost:7070/api/v1/team/ratings
# [{"name":"Meiy","team":"DFM","agent":"Yoru","role":"DUELIST","rating":85.7}, ...]

curl http://localhost:7070/api/v1/tournament/champions-2025/teams
# [{"tag":"PRX","name":"Paper Rex","group":"A","seed":1,"actualPlacement":"4th","score":63.38,"players":[...],"missingPlayers":[]}, ...]

curl -X POST http://localhost:7070/api/v1/tournament/champions-2025/simulate \
  -H "Content-Type: application/json" \
  -d '{"playerNames":["Meiy","Ruxic","Sato","OXY","whzy"],"replaceTeam":"MIBR","runs":10000,"seed":42}'
# {"userTeam":{...},"headToHead":[...],"slots":[{"replacedTag":"MIBR","expectedPlacement":9.1,"milestoneProbabilities":{"PLAYOFFS":0.4,...}}],"focus":{...}}
```

Simulate body: `playerNames` (exactly 5 distinct names, required), `replaceTeam` (a team tag; omit to try your team in all 16 slots), `runs` (100 to 50000), `seed` (for repeatable results). Invalid input returns `400`.

`focus` describes one slot: the replaced team, or your best slot when `replaceTeam` is omitted. Besides `replacedTag`, `replacedName`, `group` and `milestones`, it has:

- `teamOdds`: 16 rows (`tag`, `name`, `group`, `seed`, `score`, `milestoneProbabilities`, `stageProbabilities`). Your team has tag `YOU`. `stageProbabilities` is the share of runs in which the team played each of the 12 stages.
- `sampleRuns`: `mostCommon`, `winning` (`null` if your team never won) and `random`, each with `runNumber`, `placement`, `placementLabel`, `placementProbability` and `series`: all 34 matches in play order as `stage`, `group` (`null` in the playoffs), `winnerTag` and `loserTag`. Matches have no map scores. See Features for how the three runs are chosen.

## Scoring

Each stat (`acs`, `kast`, `kpr`, `adr`, `hs`) is min-max normalised over all players in the database, so the lowest player scores 0 and the highest scores 1. A player's rating is the weighted sum of the normalised stats, scaled to 0-100. The weights depend on the role of the agent played, and the total is divided out so every role uses the same 0-100 scale.

| Role | acs | kast | kpr | adr | hs |
| --- | --- | --- | --- | --- | --- |
| Duelist | 0.25 | 0.15 | 0.20 | 0.05 | 0.10 |
| Initiator | 0.15 | 0.25 | 0.10 | 0.25 | 0.05 |
| Controller | 0.15 | 0.30 | 0.10 | 0.20 | 0.05 |
| Sentinel | 0.15 | 0.25 | 0.10 | 0.25 | 0.05 |
| Unknown agent | 0.20 | 0.20 | 0.20 | 0.20 | 0.20 |

The team score is the average rating of the players that were found in the database.

## Simulation

The simulator plays VALORANT Champions 2025 (Paris): four GSL groups of four teams (opening matches, a winners match, an elimination match and a decider), then an 8-team double-elimination playoff. Series are best of 3, except the lower final and grand final, which are best of 5.

Each map is won with a logistic probability based on the score gap: `1 / (1 + 10^((opponentScore - teamScore) / scale))`. Series odds follow from the map odds. Your team takes the place of one real team (or each of the 16 in turn), and the tournament is replayed `runs` times to estimate the chance of reaching the playoffs, the top 4, the grand final and the title.

Optional keys in `application.properties`:

```properties
tournament.map-rating-scale=25
tournament.default-runs=10000
tournament.simulation-threads=0
```

`tournament.simulation-threads` is how many of the 16 slots are simulated at the same time. `0` (the default) uses one thread per CPU core and `1` simulates them one after another. A given `seed` gives the same result with any setting.

The player names for the real teams come from `backend/src/main/resources/champions2025.json`. The players leaf, BeYN and Demon1 are not in the database, so the G2, DRX and DRG scores are averaged over 4 players.

## Running tests and lint

```bash
# Backend (from backend/). 31 tests in 7 classes. The Spring context test needs the database to be reachable.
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
- The API base URL is set in one place, `API_BASE` in `frontend/src/api.js`. Change it if you change the backend host or port.

## Troubleshooting

- **Port already in use** (`Port 7070 was already in use`, or Vite on 5173): stop the other process, or change `server.port` / run `npm run dev -- --port <n>`. If you change the frontend port, update the CORS origin in `WebConfig.java`; if you change the backend port, update `API_BASE`.
- **Database connection refused / authentication failed**: make sure PostgreSQL is running on `localhost:5432`, that the URL, username and password in `application.properties` are correct, and that the database exists.
- **CORS errors in the browser console**: open the app at exactly `http://localhost:5173` (not `127.0.0.1`), and make sure the backend is running.
- **Wrong Java version** (for example `invalid target release: 24`): run `java -version` and install JDK 24; check that `JAVA_HOME` points to it.
- **`./mvnw: Permission denied`**: run `chmod +x backend/mvnw`.
- **Empty results**: the `vlr_stats` table has no rows; load player data (see setup step 2).

## Security note

`backend/src/main/resources/application.properties` holds your database credentials and is git-ignored by `backend/.gitignore`. Never commit it or put real passwords in `application-example.properties`.
