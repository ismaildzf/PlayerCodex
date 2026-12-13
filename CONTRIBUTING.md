# Contributing to PlayerCodex

Thank you for your interest in improving **PlayerCodex**!

## Reporting Issues

- Use the [Bug Report](.github/ISSUE_TEMPLATE/bug_report.yml) template for crashes, desyncs, or math/progression bugs.
- Use the [Compatibility Report](.github/ISSUE_TEMPLATE/compatibility.yml) template for mod conflicts or datapack issues.
- Always include your Minecraft version, loader (`Fabric`, `NeoForge`, or `Forge`), PlayerCodex version, and `logs/latest.log`.

## Development Setup

PlayerCodex uses a multi-target architecture sharing pure Java core math and loader-specific entrypoints:

- `core-tests/` — Pure Java JUnit 5 suite (`./gradlew test`, JDK 21)
- `fabric-1.21.1/` — Fabric 1.21.1 (`./gradlew build`, JDK 25 runtime targeting Java 21)
- `neoforge-1.21.1/` — NeoForge 1.21.1 (`./gradlew build`, JDK 21)
- `forge-1.20.1/` — Forge 1.20.1 (`./gradlew build`, JDK 17)

## Pull Requests

1. Keep gameplay logic deterministic and side-safe (zero client imports in `core-src/`, `common-src/`, or `common-src-1.20.1/`).
2. Add or update JUnit tests in `core-tests/` for any XP curve, stat, or perk math change.
3. Run `python scripts/preflight.py` against your built JAR before opening a PR.
