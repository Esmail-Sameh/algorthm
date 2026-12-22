<div align="center">

# Smart Academic Course Registration & Credit Optimization System

**A Java desktop application that derives the credit-hour limit from the student's GPA, filters the courses the student is actually allowed to take (prerequisites), and then picks the best course load with 0-1 Knapsack dynamic programming.**

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![UI](https://img.shields.io/badge/UI-Swing-4F46E5)
![Algorithm](https://img.shields.io/badge/Algorithm-DP%20Knapsack-10B981)
![Build](https://img.shields.io/badge/Build-Maven%20%7C%20javac-blue)

![Optimized result](docs/screenshots/02-optimized-gpa-2.70.png)

</div>

---

## Table of contents
1. [Overview](#1-overview)
2. [Features](#2-features)
3. [Screenshots](#3-screenshots)
4. [How it works](#4-how-it-works)
5. [Credit limit from GPA (bylaw)](#5-credit-limit-from-gpa-bylaw)
6. [Prerequisites and the student record](#6-prerequisites-and-the-student-record)
7. [The optimization algorithm](#7-the-optimization-algorithm)
8. [Simplified catalog entry (import / export)](#8-simplified-catalog-entry-import--export)
9. [Architecture and project structure](#9-architecture-and-project-structure)
10. [Getting started](#10-getting-started)
11. [User guide](#11-user-guide)
12. [Worked examples](#12-worked-examples)
13. [Testing](#13-testing)
14. [Design decisions and limitations](#14-design-decisions-and-limitations)
15. [Future work](#15-future-work)

---

## 1. Overview

In a credit-hour university a student may register up to a maximum number of credit hours **W** per semester.
W is not the same for everyone: it depends on the student's cumulative **GPA** according to the college bylaw.
A student can also only register a course after **passing its prerequisites**. Choosing courses by hand often
leaves allowed hours unused or produces a sub-optimal load.

This system automates the whole decision:

| Step | What happens |
|---|---|
| 1. Credit limit | The student enters the cumulative GPA; the system computes **W** from the bylaw (manual override possible for special cases). |
| 2. Eligibility filter | Courses already passed, and courses with unmet prerequisites, are removed. |
| 3. Optimization | 0-1 Knapsack DP on the remaining courses: **maximize total credit hours (<= W)**, then, on ties, **maximize the number of courses**. |

**Inputs:** cumulative GPA (or a manual W), the course catalog (code, title, credit hours `ci`, prerequisites,
optional lecture slot), and the courses the student has passed.

**Outputs:** the recommended courses, total utilized credit hours, utilization `sum(ci) / W x 100%`,
number of selected courses, unused hours, and a schedule-conflict warning if two selected courses share a slot.

## 2. Features

- **Automatic credit limit from GPA**, driven by an editable bylaw file, with a manual override for exceptional cases
- **Prerequisite engine:** a course is *Available*, *Locked* (shows exactly which prerequisites are missing) or *Passed*
- **Current semester:** choose the student's semester and the table shows (and the optimizer uses) only the courses of semesters 1 to that semester
- Live feedback: marking a course as passed immediately unlocks the courses that depend on it
- "Requires / unlocks" line for the selected course
- Optimal solution via dynamic programming, verified against brute force
- Deterministic tie-break: more courses win when total hours are equal
- **Simplified catalog entry:** paste text (even straight from Excel) or load a CSV file; export the catalog back to CSV
- Catalog sanity checks: unknown prerequisites and circular prerequisite chains are reported
- Editable table, add / remove courses, ready-made sample data
- Result dashboard: hours used, utilization %, course count, unused hours, progress bar
- Clean layered code (model / algorithm / service / io / ui), no third-party dependencies

## 3. Screenshots

### 3.1 Start-up
The sample program (16 courses, current semester 6) and one student's record are loaded. Courses the student has passed are muted;
`CS410` is locked because its prerequisites `CS301` and `MA201` are not passed yet.

![Start-up](docs/screenshots/01-startup.png)

### 3.2 GPA 2.70 -> 18 credit hours
The bylaw gives 18 hours for a GPA from 2.00 to below 3.00. Six of the seven available courses are selected,
using exactly 18 hours (100%).

![GPA 2.70](docs/screenshots/02-optimized-gpa-2.70.png)

### 3.3 GPA 3.40 -> 21 credit hours
A higher GPA raises the limit. The seven available courses total 22 hours, so 21 is not reachable and the best
load is 20 hours (95.2%).

![GPA 3.40](docs/screenshots/03-high-gpa-3.40.png)

### 3.4 GPA 1.80 -> 14 credit hours
A low GPA lowers the limit. Five courses fit exactly into 14 hours; the tie-break prefers this to a 4-course
solution with the same hours.

![GPA 1.80](docs/screenshots/04-low-gpa-1.80.png)

### 3.5 Manual override
For an exceptional case the limit can be set by hand. The panel states the bylaw limit for the GPA so the
difference is always visible.

![Manual override](docs/screenshots/05-manual-override.png)

### 3.6 Passing prerequisites unlocks courses
After marking `MA201` and `CS301` as passed, `CS410 Machine Learning` becomes available and is selected.
The line under the table shows what the selected course requires and unlocks.

![Unlock](docs/screenshots/06-prerequisite-unlock.png)

### 3.7 Add a course
Prerequisites are typed as a comma-separated list of course codes.

![Add course](docs/screenshots/07-add-course-dialog.png)

### 3.8 Import or paste the catalog
Paste the program from a spreadsheet or a text file instead of typing course by course.

![Import](docs/screenshots/08-import-dialog.png)

### 3.9 Current semester
Choosing **Semester 4** shows only the courses of semesters 1 to 4. The courses of semesters 5 and 6 are hidden and
are never recommended; the two remaining available courses (5 hours) are selected.

![Current semester](docs/screenshots/09-current-semester.png)

## 4. How it works

```mermaid
flowchart LR
    GPA["Cumulative GPA"] --> POL["CreditLimitPolicy<br/>(bylaw tiers)"]
    POL --> W["W = max credit hours"]
    CAT["Course catalog<br/>+ prerequisites"] --> SEM["Keep semesters 1..N<br/>(current semester)"]
    SEM --> ELI["EligibilityService"]
    REC["Student record<br/>(passed courses)"] --> ELI
    ELI --> OK["Available courses only"]
    OK --> KNAP["KnapsackOptimizer<br/>hours first, then course count"]
    W --> KNAP
    KNAP --> OUT["Selected courses, utilization %,<br/>conflict warning"]
```

```mermaid
sequenceDiagram
    actor Student
    participant UI as MainPanel
    participant S as RegistrationService
    participant E as EligibilityService
    participant K as KnapsackOptimizer
    Student->>UI: press "Optimize registration"
    UI->>S: optimize(catalog, passedCodes, W)
    loop each course
        S->>E: evaluate(course, passedCodes)
        E-->>S: PASSED / ELIGIBLE / LOCKED
    end
    S->>K: optimize(eligible courses, W)
    K-->>S: selected courses
    S->>S: detect slot conflicts
    S-->>UI: OptimizationResult
    UI-->>Student: highlighted rows + statistics
```

## 5. Credit limit from GPA (bylaw)

The limits come from **Badr University in Cairo, Faculty of Engineering and Technology**, Student Guide
(Bylaw 2022), Article (4) *Conditions for registration*:

| Cumulative GPA | Maximum credit hours |
|---|---|
| below 2.00 | 14 |
| 2.00 to below 3.00 | 18 |
| 3.00 or above | 21 |

Registration is also subject to the approval of the academic advisor. The guide's wording for the 18-hour tier
adds a remark about the semester after enrollment that is not clear in the published PDF, so **check the exact
rule with your academic advisor**.

The tiers are data, not code. To support another college, edit
[`src/main/resources/bylaw.properties`](src/main/resources/bylaw.properties):

```properties
name=Badr University in Cairo - Faculty of Engineering (Student Guide, Art. 4)
tier.1=0.00:14      # minimum GPA : maximum credit hours
tier.2=2.00:18
tier.3=3.00:21
```

If the file is missing or invalid, the built-in rules above are used. GPA must be between 0.00 and 4.00
(the 4.0 scale of the bylaw). Floating-point noise such as `2.9999999` is rounded to two decimals before the tier
is chosen.

**Manual override.** Tick *Manual override* to enter W yourself (1 to 30), for example for an expected graduate or
another special case approved by the advisor. The screen keeps showing the bylaw limit next to it.

## 6. Prerequisites and the student record

Each course has a list of **prerequisite course codes**. The student record is simply the set of courses marked
**Passed**. For every course the system decides:

| Status | Rule | Shown as |
|---|---|---|
| **Passed** | the course is in the student's passed set | muted row, "Passed" |
| **Locked** | at least one prerequisite is not passed | gray row, "Locked: needs CS301, MA201" |
| **Available** | not passed, and all prerequisites passed | normal row, "Available" |

Only *Available* courses enter the optimizer, so a locked course can never be recommended, and a course is never
recommended twice. A prerequisite must be passed *before* the semester, so a course and its prerequisite cannot be
taken together.

**Current semester.** Every course can carry the semester number of the study plan it belongs to. Select the student's
current semester (**Semester N**) in the *Student* box: the table then displays only the courses of semesters 1 to N, and
the optimizer ignores the others, so a course of a later semester is never recommended. *All semesters* shows
everything. Courses without a semester number are always shown. Hiding does not delete anything: the catalog, the
passed courses and the exported file still contain every course, and changing the semester clears the last
recommendation.

Course codes are normalized (spaces removed, upper-case), so `bas 011`, `BAS011` and `BAS 011` are the same code.
The catalog check reports prerequisites that do not exist in the catalog and circular chains (A needs B, B needs A).

## 7. The optimization algorithm

Each available course is an item whose **weight and value are both its credit hours**; the capacity is **W**.
Let `dp[i][w]` be the best result using the first `i` courses with capacity `w`:

```
dp[0][w] = 0
dp[i][w] = dp[i-1][w]                                     if ci > w
dp[i][w] = max( dp[i-1][w],  dp[i-1][w - ci] + ci )       if ci <= w
```

**Tie-break.** Each cell stores one number, `hours * 1_000_000 + courseCount`. Taking a course adds
`ci * 1_000_000 + 1`, so a single `max` maximizes hours first and, only when hours are equal, the number of courses.

**Reconstruction.** Walk back from `dp[n][W]`: if `dp[i][w] != dp[i-1][w]`, course `i` was taken and `w` decreases by `ci`.

| | |
|---|---|
| Time | O(n x W) |
| Memory | O(n x W) |
| Exactness | optimal, not a heuristic |

## 8. Simplified catalog entry (import / export)

Press **Import / paste catalog...** and paste lines like these (comma-separated, or tab-separated when copied
from Excel):

```csv
code, title, credits, prerequisites, slot, passed, semester
CS101, Programming Fundamentals, 3, , Sun 08:00, yes, 1
CS201, Data Structures, 3, CS102, Tue 10:00, no, 3
CS301, Algorithms, 3, CS201; MA101, Mon 12:00, no, 5
```

| Column | Required | Notes |
|---|---|---|
| code | yes | normalized automatically |
| title | yes | use double quotes if it contains a comma |
| credits | yes | positive whole number |
| prerequisites | no | separate with `;` (or `,` in tab-separated text); `-` or `none` = no prerequisites |
| slot | no | free text, e.g. `Sun 10:00` |
| passed | no | `yes` / `no` (also `y`, `true`, `1`) |
| semester | no | semester number in the study plan (1, 2, 3 ...); empty = always shown |

- A header line and lines starting with `#` are ignored. Quoted fields (`"Data Structures, Part 1"`) are supported.
- Bad lines are skipped and reported with their line number; the valid lines are still imported.
- Choose **Replace the current catalog**, or untick it to add new courses and update existing ones.
- **Open CSV file...** loads a UTF-8 text or CSV file into the same box.
- **Export catalog...** saves the catalog and the passed flags in the same format, so it can be imported again.

## 9. Architecture and project structure

```mermaid
flowchart LR
    UI["ui"] --> SVC["service"]
    UI --> IO["io"]
    SVC --> ALG["algorithm"]
    SVC --> MOD["model"]
    IO --> MOD
    ALG --> MOD
```

```
course-registration-optimizer/
|-- pom.xml                         Maven build (Java 17, JUnit 5)
|-- run.sh / run.bat                build and run without Maven
|-- docs/screenshots/               images used in this README
`-- src/
    |-- main/
    |   |-- resources/bylaw.properties          GPA -> credit-hour tiers (editable)
    |   `-- java/com/university/registration/
    |       |-- Main.java                       entry point
    |       |-- model/
    |       |   |-- Course.java                 immutable course, prerequisites, validation
    |       |   |-- CourseAvailability.java     PASSED / ELIGIBLE / LOCKED + missing prerequisites
    |       |   `-- OptimizationResult.java     result and derived values
    |       |-- algorithm/
    |       |   `-- KnapsackOptimizer.java      0-1 knapsack DP
    |       |-- service/
    |       |   |-- CreditLimitPolicy.java      GPA -> maximum credit hours
    |       |   |-- EligibilityService.java     prerequisite rules, unlock map, catalog checks
    |       |   |-- RegistrationService.java    filter, optimize, build result
    |       |   `-- ConflictDetector.java       shared-slot detection
    |       |-- io/
    |       |   `-- CatalogParser.java          read / write the catalog text format
    |       |-- util/
    |       |   `-- SampleData.java             demo catalog and student record
    |       `-- ui/
    |           |-- Theme.java, MainFrame.java, MainPanel.java
    |           |-- ControlPanel.java           GPA, W, override, catalog buttons
    |           |-- CourseTablePanel.java, CourseTableModel.java, CourseTableRenderer.java
    |           |-- ResultsPanel.java           statistic cards + utilization bar
    |           |-- AddCoursePanel.java, AddCourseDialog.java, CourseForm.java
    |           |-- CatalogImportPanel.java, CatalogImportDialog.java
    |           `-- components/                 RoundPanel, RoundButton, StatCard,
    |                                           UtilizationBar, FormFactory
    `-- test/java/com/university/registration/
        |-- KnapsackOptimizerTest.java
        |-- RegistrationServiceTest.java
        |-- CreditLimitPolicyTest.java
        |-- EligibilityServiceTest.java
        `-- CatalogParserTest.java
```

- **model** has no dependencies; `Course`, `CourseAvailability` and `OptimizationResult` are immutable records.
- **algorithm** only solves the knapsack; it knows nothing about GPA, prerequisites or the UI.
- **service** holds the business rules (bylaw tiers, eligibility, pipeline).
- **io** converts between text and model objects.
- **ui** only shows data and forwards user actions; dialogs are split into a panel (content) and a dialog (window).

## 10. Getting started

**Requirements:** JDK 17 or newer. Maven is optional.

```bash
./run.sh        # Linux / macOS
run.bat         # Windows
```

or with Maven:

```bash
mvn test        # run the unit tests
mvn package     # build the jar
java -jar target/course-registration-optimizer-1.0.0.jar
```

or open the folder in IntelliJ IDEA / Eclipse / VS Code as a Maven project and run
`com.university.registration.Main`.

## 11. User guide

1. **Student:** enter the cumulative GPA. The allowed credit hours **W** and the bylaw rule appear below it.
   Tick *Manual override* only for a special case.
2. **Current semester:** choose the student's semester (for example *Semester 6*): the table shows the courses of semesters 1 to 6 only.
   Choose *All semesters* to see the whole plan.
3. **Catalog:** press *Load sample data*, *Import / paste catalog...* or *Add course...*.
   Double-click any cell to edit it (prerequisites are comma-separated codes).
4. **Student record:** tick **Passed** for every course the student has completed. Locked courses unlock instantly.
5. Press **Optimize registration**.
6. Read the result: green rows are recommended; the cards show hours used, utilization, course count and unused
   hours; an orange message appears for a slot conflict or when no course is available.

Any edit to the table or to the passed courses clears the previous recommendation, so a stale result is never shown
as current. Changing the GPA or the override updates **W** immediately; press **Optimize registration** again to
recompute the load with the new limit.

## 12. Worked examples

### 12.1 The DP table
Three courses and **W = 6**: `A = 3`, `B = 2`, `C = 4` credit hours.

| i (course) | w=0 | 1 | 2 | 3 | 4 | 5 | 6 |
|---|---|---|---|---|---|---|---|
| 0 (none) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| 1 (A, 3h) | 0 | 0 | 0 | 3 | 3 | 3 | 3 |
| 2 (B, 2h) | 0 | 0 | 2 | 3 | 3 | 5 | 5 |
| 3 (C, 4h) | 0 | 0 | 2 | 3 | 4 | 5 | **6** |

`dp[3][6] = 6` differs from `dp[2][6] = 5`, so **C** is taken (`w` becomes 2). `dp[2][2] = 2` differs from
`dp[1][2] = 0`, so **B** is taken. Result: **B + C = 6 hours**, better than A + B = 5.

### 12.2 The sample student
Sixteen courses in six semesters, eight already passed, cumulative GPA 2.70, current semester 6. Seven courses are available (22 hours in total) and
`CS410` is locked.

| GPA | W | Selected courses | Hours | Courses | Utilization |
|---|---|---|---|---|---|
| 1.80 | 14 | MA201, CS301, CS350, CS360, EN201 | 14 | 5 | 100% |
| 2.70 | 18 | MA201, CS301, CS320, CS350, CS360, EN201 | 18 | 6 | 100% |
| 3.40 | 21 | MA201, CS301, CS320, CS340, CS350, CS360 | 20 | 6 | 95.2% |

With the current semester set to 4 (W = 18) only semesters 1 to 4 are considered: ten courses are shown, eight are passed,
and the two available ones (`MA201` and `EN201`) are selected for 5 hours (27.8%).

With W = 21 the best possible load is 20 hours because removing exactly 1 hour from 22 is impossible with these
course sizes (2, 3 and 4 credit hours).

## 13. Testing

JUnit 5 tests live in `src/test/java` and run with `mvn test`:

| Test class | What it checks |
|---|---|
| `KnapsackOptimizerTest` | exact fill, tie-break (3 courses beat 2), nothing fits, empty catalog, invalid W, **200 random catalogs equal to brute force** |
| `RegistrationServiceTest` | locked and passed courses never selected, eligible/locked/passed counts, passing a prerequisite unlocks a course, **current-semester filter** (courses of later semesters are ignored, courses without a semester always count), slot conflicts (case-insensitive), invalid W, course validation and code normalization |
| `CreditLimitPolicyTest` | tier boundaries (1.99, 2.00, 2.99, 3.00, 4.00), floating-point noise, GPA out of range, bundled `bylaw.properties` |
| `EligibilityServiceTest` | passed / eligible / locked statuses, missing prerequisites, unlock map, unknown and circular prerequisites |
| `CatalogParserTest` | CSV with header and quotes, tab-separated text, bad lines reported and skipped, **semester column**, export-then-import round trip |

## 14. Design decisions and limitations

- **Records for the model** make courses immutable; edits create new objects.
- **One encoded number per DP cell** keeps the tie-break simple. It assumes fewer than 1,000,000 courses.
- **Prerequisites are "all of"** (AND). Alternatives such as "A or B" are not modeled.
- **Semester numbers are plain labels.** The program does not decide the student's semester from the record; the user selects it.
- **Passed means passed.** The program does not track grades, retakes or co-requisites.
- **Prerequisites outside the catalog** can never be satisfied; the catalog check reports them. Put the complete
  program in the catalog (including earlier-semester courses) and mark the passed ones.
- **Schedule conflicts are reported, not prevented.** Forbidding them turns the problem into a knapsack with
  conflict constraints (NP-hard in general); the plain DP stays exact and fast.
- **Credit hours are whole numbers**, as in most university systems.
- The bylaw is a policy of the faculty: always confirm unusual cases with the academic advisor.

## 15. Future work

- Prevent schedule conflicts inside the optimizer (backtracking or branch and bound)
- "A or B" prerequisites and co-requisites
- Read the student's transcript (CSV/PDF) to fill the passed courses and GPA automatically
- Per-course priority weights (value different from credit hours)
- Export the recommended schedule to PDF
- Arabic / RTL interface and a dark theme
