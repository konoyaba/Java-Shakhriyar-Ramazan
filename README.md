# C8 — Building Access Control System

A Java console simulation of access cards, doors, zone permissions, entry logs and security alerts. This is a classroom simulation, not a real building security system. No hardware, database or network is required.

## Run

Requirements: JDK 17 or newer. Open the project folder in IntelliJ IDEA, set `src` as Sources Root, select JDK 17+, then run `ui.Main` with the project folder as working directory.

Linux / macOS (from the project folder):

```bash
mkdir -p out
javac --release 17 -d out $(find src -name '*.java')
java -cp out ui.Main
```

Windows PowerShell:

```powershell
New-Item -ItemType Directory -Force out
$sources = (Get-ChildItem src -Recurse -Filter *.java).FullName
javac --release 17 -d out $sources
java -cp out ui.Main
```

On first launch, demo records are created in `data/building.txt`. Changes and attempts are saved automatically. Option 0 saves and exits. To use another file, pass its path as the first program argument. To reset the demo, close the program and rename the existing data file (keep it if you need the history).

## Demo data

| Person ID | Name | Role | Card ID | Default zones |
|---|---|---|---|---|
| 1 | Alex Smith | Employee | 1001 | Entrance, office, meeting room |
| 2 | Dana Lee | Visitor | 1002 | Entrance, meeting room |
| 3 | Sam Brown | Guard | 1003 | All zones |

Doors: 1 Entrance, 2 Office, 3 Meeting room, 4 Server room, 5 Security room.

## Features

Register people, issue cards, grant/revoke zone permissions, block/unblock cards, simulate door entry, inspect logs and security alerts, and show reports (person history and successful entries by zone). Menu commands are administrative simulation commands; there is no admin authentication. Every numeric access attempt is recorded, including unknown card or door IDs. A denied attempt triggers a console security alert.

![Console demo](docs/demo.png)

## Architecture

- `model`: Person hierarchy, AccessCard, Door, AccessLog, Zone.
- `repository`: generic Repository interface, MemoryRepository (Map), FileStorage (Path/Files).
- `service`: AccessService, Observer listeners and ReportService.
- `exception`: InvalidCardException, AccessDeniedException.
- `ui`: Main and ConsoleMenu.

`Person -> Employee -> Guard` is a three-level hierarchy. Visitor also extends Person. `defaultZones()` and `getRole()` use dynamic dispatch. Card permissions use a Set; the log uses a List. Person implements Comparable, logs are sorted using Comparator. ReportService has three stream pipelines. Observer: AccessService publishes an AccessLog to LogListener and GuardAlertListener.

Full class diagram: [UML.png](docs/UML.png). Editable Graphviz source: [UML.dot](docs/UML.dot).

## Persistence

UTF-8 text with a version header and pipe-separated records (PERSON, DOOR, CARD, LOG). Cards reference their owners by ID. Missing file creates demo data; malformed data is rejected at startup without overwriting the original file. Save uses a temporary file before replacement. No concurrent access to the same file is supported.

## Tests

Linux / macOS:

```bash
javac --release 17 -d out $(find src tests -name '*.java')
java -cp out AccessControlTest
```

Windows PowerShell:

```powershell
$sources = (Get-ChildItem -Path src,tests -Recurse -Filter *.java).FullName
javac --release 17 -d out $sources
java -cp out AccessControlTest
```

The test runner needs no external dependencies. See [test results](docs/test-results.txt). The console was also tested with nonnumeric input, registering a new visitor, issuing a card, blocking it and restarting.

## Defense demo

1. Option 7: list doors; option 4: list cards.
2. Option 8: card 1001, door 2 (granted).
3. Option 8: card 1002, door 4 (denied, security alert).
4. Option 8: card 1003, door 4 (granted).
5. Option 10: inspect denials. Option 11 then 2: zone report.
6. Option 0, relaunch, option 9: logs are still present.
