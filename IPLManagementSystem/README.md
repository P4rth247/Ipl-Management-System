# IPL Management System Using Java (Object-Oriented Programming)

## 1. Problem Statement
Managing Indian Premier League (IPL) information such as team details, player records, match schedules, scores, and results manually is time-consuming, error-prone, and leads to data duplication. This project provides a centralized, Java-based **IPL Management System** that loads real historical IPL match and ball-by-ball delivery data, structures tournament entities cleanly, supports runtime management (CRUD, player transfers, match scorecards, analytics, CSV export), and demonstrates core **Object-Oriented Programming (OOP)** principles.

---

## 2. Project Objectives & Implementation Mapping

| # | Objective | Implementation in Project |
|---|-----------|---------------------------|
| 1 | **Centralized Data Management** | `IPLManager` maintains indexed repositories of teams, players, matches, umpires, and ball-by-ball deliveries. |
| 2 | **Team & Player Management** | `Team` manages franchise metadata and encapsulated player rosters; `Player` hierarchy (`Batsman`, `Bowler`, `AllRounder`, `WicketKeeper`) tracks batting, bowling, fielding, and awards. |
| 3 | **Match Information Management** | `Match` and `InningsScorecard` organize fixtures, tosses, results, margins, umpires, and full ball-by-ball batting/bowling scorecards. |
| 4 | **OOP Concepts Demonstration** | Explicit use of Encapsulation, Inheritance, Abstraction (`Person`, `Player`, `Reportable`, `Searchable<T>`), Runtime & Compile-Time Polymorphism, and a custom `IPLException` hierarchy, plus an interactive **OOP Live Demo** menu option. |
| 5 | **Efficient Data Handling** | Quote-aware RFC-4180 CSV parser (`CsvUtils`) and `IPLDataLoader` ingest 636 matches and 150,460 deliveries in under 1 second, with CSV report exports via `ReportExporter`. |
| 6 | **User-Friendly System** | Menu-driven console interface (`IPLConsoleApp`, `ConsoleHelper`) with input validation, pagination, head-to-head comparison, and Orange/Purple Cap leaderboards. |

---

## 3. OOP Architecture & Class Hierarchy

```
                    +--------------------+
                    |  <<abstract>>      |
                    |      Person        |
                    +--------------------+
                      ^                ^
                      |                |
        +-------------+----+     +-----+------+
        |  <<abstract>>    |     |   Umpire   |
        |     Player       |     +------------+
        | (implements      |
        |   Reportable)    |
        +------------------+
         ^    ^     ^     ^
         |    |     |     |
+--------+ +--+---+ +---+--------+ +--------------+
|Batsman | |Bowler| | AllRounder | | WicketKeeper |
+--------+ +------+ +------------+ +--------------+
```

### OOP Pillars Demonstrated
1. **Encapsulation**:
   - Private fields with constructor/setter validation in `Person`, `Player`, `PlayerStats`, `Team`, `Match`, and `Delivery`.
   - `Team.getRoster()` and `IPLManager.getAll*()` return `Collections.unmodifiableList(...)` to protect internal state.
2. **Inheritance**:
   - `Person` -> `Player` -> `Batsman`, `Bowler`, `AllRounder`, `WicketKeeper`
   - `Person` -> `Umpire`
   - `Exception` -> `IPLException` -> `DataLoadException`, `DuplicateRecordException`, `InvalidInputException`, `RecordNotFoundException`
3. **Abstraction**:
   - Abstract classes `Person` (`getRoleDescription()`) and `Player` (`getRole()`, `calculateImpactScore()`, `getPerformanceSummary()`).
   - Interfaces `Reportable` (`toFormattedRow()`, `toDetailedReport()`) and `Searchable<T>` (`search(String)`).
4. **Polymorphism**:
   - **Runtime (Dynamic Dispatch)**: `Player.calculateImpactScore()` and `getPerformanceSummary()` are overridden per role and invoked uniformly over `List<Player>`.
   - **Compile-Time (Method Overloading)**: `IPLManager.searchMatches(...)` (`int`, `String`, `(int, String)`), `IPLManager.search(...)`, `IPLManager.addPlayer(...)`, and `IPLManager.recordMatchResult(...)`.

---

## 4. Directory Structure

```text
IPLManagementSystem/
├── data/
│   ├── matches.csv          # IPL matches dataset (636 matches, 2008–2017)
│   └── deliveries.csv       # Ball-by-ball dataset (150,460 deliveries)
├── exports/                 # Generated CSV reports (points table, players, matches)
├── src/com/ipl/
│   ├── Main.java
│   ├── interfaces/          # Reportable, Searchable
│   ├── exception/           # IPLException hierarchy
│   ├── model/               # Person, Player subclasses, Team, Match, Delivery, Scorecards
│   ├── data/                # CsvUtils, IPLDataLoader
│   ├── service/             # IPLManager, StatsAnalyzer, ReportExporter
│   ├── ui/                  # ConsoleHelper, OOPDemoRunner, IPLConsoleApp
│   └── test/                # IPLSystemTest
├── run.bat                  # Windows compile & launch script
└── README.md
```

---

## 5. How to Compile and Run

### Option A: Quick Start on Windows
Double-click or run from Command Prompt / PowerShell:
```bat
run.bat
```

### Option B: Manual `javac` / `java`
From the `IPLManagementSystem` folder:
```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $files
java -cp out com.ipl.Main
```
*(If `javac` is not on your system `PATH`, replace `javac` / `java` with the full path to your JDK `bin\javac.exe` and `bin\java.exe`.)*

### Running the Verification Test Suite
```powershell
java -cp out com.ipl.test.IPLSystemTest
```

---

## 6. Key Features
- **Tournament Dashboard**: Season overview, role distribution, all-time top scorers and wicket-takers.
- **Team Management & Points Table**: Team rosters, captain/coach updates, and season Points Table with Net Run Rate (NRR).
- **Player Management**: Search/filter by role, detailed stats profile, Orange/Purple Cap by season, Polymorphic Impact Leaderboard, player addition, transfers, and side-by-side comparison.
- **Match Management**: Browse/search matches, view full 1st & 2nd innings batting/bowling scorecards computed from `deliveries.csv`, add/update/delete matches.
- **Analytics & Exports**: Head-to-head team comparison, top Player of the Match winners, most active venues, and CSV report export.
- **OOP Concepts Live Demo**: Menu option `7` runs a live walkthrough of Encapsulation, Inheritance, Abstraction, Polymorphism, and Exception Handling on the loaded dataset.
