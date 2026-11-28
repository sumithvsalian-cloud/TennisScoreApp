# TennisScoreApp

An Android tennis match scoring, tracking, and performance analytics application built in Java for mobile application development (**MCA MAD Project**).

---

## Features

- **User Authentication & Sessions**
  - Local registration and sign-in (`RegisterActivity`, `LoginActivity`) with SHA-256 password hashing (`HashUtils`) and persistent login state via `SharedPreferences` (`SessionManager`).
  - Auto-seeded demo account on first launch (`admin@tennis.com` / `1234`) plus pre-populated global sample matches (`Pro Circuit`) for immediate exploration.
- **Flexible Match Setup (`NewMatchActivity`)**
  - Supports **Singles** and **Doubles** formats.
  - Supports **Best of 3** and **Best of 5** sets.
  - Select existing players, create custom opponent/partner profiles, and choose the starting server.
- **Live Match Scoring Engine (`LiveScoringActivity` & `TennisScoringEngine`)**
  - Standard tennis scoring (`0`, `15`, `30`, `40`, `Deuce`, `AD`), automatic game/set progression, and server rotation.
  - **Tiebreak mode** triggered automatically at `6–6` (first to 7 points, win by 2, with alternating tiebreak serve rotation).
  - **Fault & Double-Fault tracking** (two faults automatically award a point to the receiving team).
  - **Point-by-point Undo** backed by an internal score snapshot stack (`ScoreData`).
  - **Match Timer & Auto-Save** using a live `Chronometer` and JSON state serialization (`toJson()` / `fromJson()`).
- **Match Summary, History & Performance**
  - `MatchSummaryActivity`: Displays final matchup, winner, set score summary, match duration, and delete option.
  - `HistoryActivity`: Chronological list of recorded matches via `MatchHistoryAdapter`.
  - `PerformanceActivity`: Personal statistics including total matches played, wins, losses, and recent form (last 5 matches).
- **Theme & Account Settings (`SettingsActivity` & `TennisApplication`)**
  - Switch dynamically between **Light**, **Dark**, and **System Default** themes.
  - View account details, clear personal match history, or log out.

---

## Tech Stack

| Component | Details |
| :--- | :--- |
| **Language** | Java (source & target compatibility: Java 11) |
| **Android Gradle Plugin** | `9.3.3` (Gradle `9.5.0`) |
| **SDK Versions** | `minSdk 24`, `compileSdk 37`, `targetSdk 37` |
| **UI & Components** | AppCompat `1.8.0`, Material `1.14.0`, ConstraintLayout `2.2.2`, Activity KTX `1.13.0` |
| **Persistence** | SQLite (`SQLiteOpenHelper`) + `SharedPreferences` |
| **Testing** | JUnit `4.13.2`, AndroidX Test Ext JUnit `1.3.0`, Espresso `3.7.0` |

---

## Project Structure

```text
TennisScoreApp/
├── app/
│   ├── build.gradle.kts                      # App module dependencies & Android config
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml           # Activity declarations & launcher config
│       │   ├── java/com/example/tennisscoreapp/
│       │   │   ├── TennisApplication.java    # Global theme initialization
│       │   │   ├── LoginActivity.java        # Sign-in screen & demo user seeding
│       │   │   ├── RegisterActivity.java     # New account registration
│       │   │   ├── MainActivity.java         # Dashboard stats & global recent matches
│       │   │   ├── NewMatchActivity.java     # Match type, sets, players & server setup
│       │   │   ├── LiveScoringActivity.java  # Live scoreboard, faults, undo & timer
│       │   │   ├── MatchSummaryActivity.java # Post-match summary & deletion
│       │   │   ├── HistoryActivity.java      # User match history screen
│       │   │   ├── PerformanceActivity.java  # Win/loss stats & recent form
│       │   │   ├── SettingsActivity.java     # Theme selector, clear data & logout
│       │   │   ├── MatchHistoryAdapter.java  # RecyclerView adapter for match history
│       │   │   ├── RecentMatchesAdapter.java # RecyclerView adapter for dashboard feed
│       │   │   ├── database/
│       │   │   │   └── DatabaseHelper.java   # SQLite schema, CRUD & seed data
│       │   │   ├── models/
│       │   │   │   ├── User.java             # User account model
│       │   │   │   ├── Player.java           # Player profile model
│       │   │   │   └── Match.java            # Match metadata & serialized state model
│       │   │   ├── scoring/
│       │   │   │   └── TennisScoringEngine.java # Core tennis rules, tiebreak & undo logic
│       │   │   └── utils/
│       │   │       ├── HashUtils.java        # SHA-256 password hashing
│       │   │       └── SessionManager.java   # SharedPreferences session & theme prefs
│       │   └── res/
│       │       ├── drawable/                 # Backgrounds, icons & custom shapes
│       │       ├── layout/                   # Activity & RecyclerView item layouts
│       │       ├── menu/                     # Bottom navigation menu
│       │       ├── mipmap-*/                 # App launcher icons
│       │       ├── values/ & values-night/   # Colors, strings, styles & Light/Dark themes
│       │       └── xml/                      # Backup & data extraction rules
│       ├── test/java/com/example/tennisscoreapp/
│       │   ├── ExampleUnitTest.java
│       │   └── scoring/
│       │       └── TennisScoringEngineTest.java # Unit tests for scoring, deuce, sets & undo
│       └── androidTest/java/com/example/tennisscoreapp/
│           └── ExampleInstrumentedTest.java
├── gradle/
│   ├── libs.versions.toml                    # Version catalog
│   └── wrapper/                              # Gradle wrapper jar & properties
├── build.gradle.kts                          # Top-level Gradle build file
├── settings.gradle.kts                       # Project settings & repositories
└── gradle.properties                         # Gradle JVM & configuration cache settings
```

---

## Database Schema

`DatabaseHelper` manages a local SQLite database (`TennisScoreDB`, version `2`) with foreign keys enabled:

- **`users`**: `id`, `full_name`, `email` (unique), `password_hash`
- **`players`**: `id`, `account_id` (FK -> `users.id`), `name`, `is_owner`
- **`matches`**: `id`, `account_id` (FK -> `users.id`), `match_type`, `best_of_sets`, `status`, `date_millis`, `duration_seconds`, `winner_team`, `score_summary`, `current_state_json`
- **`match_players`**: Composite PK (`match_id`, `player_id`), `team_number` (FKs -> `matches.id`, `players.id`)

---

## Getting Started

1. **Clone the repository**
   ```bash
   git clone https://github.com/sumithvsalian-cloud/TennisScoreApp.git
   cd TennisScoreApp
   ```
2. **Open in Android Studio**
   - Open the root directory in Android Studio and let Gradle sync.
   - Ensure an Android SDK matching `compileSdk 37` is installed, or adjust SDK settings in `app/build.gradle.kts` for your environment.
3. **Run & Test**
   - Build a debug APK:
     ```bash
     ./gradlew assembleDebug
     ```
   - Run unit tests (`TennisScoringEngineTest`):
     ```bash
     ./gradlew test
     ```
   - Launch on an emulator or device and sign in with the built-in test account (`admin@tennis.com` / `1234`) or register a new account.

