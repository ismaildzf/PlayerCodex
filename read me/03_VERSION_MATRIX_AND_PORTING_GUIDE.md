# PlayerCodex — Version Matrix & Porting Guide

## Build Targets (`1.0.0` Stable Release)
| # | Target | Path | Loader | MC Version | Gradle Runtime / Bytecode Target | Release Artifact | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| 0 | Core Unit Tests | `core-tests/` | Pure Java | All | JDK 21/25 -> Java 21 | — | **PASS** (`8/8` JUnit tests) |
| 1 | Fabric 1.21.1 | `fabric-1.21.1/` | Fabric | `1.21.1` | JDK 25 -> Java 21 | `release/1.0.0/playercodex-fabric-1.0.0+1.21.1-fabric.jar` (`134,899 B`) | **PASS** (Stable `1.0.0` + `preflight.py` 0 Errors, 0 Warnings) |
| 2 | NeoForge 1.21.1 | `neoforge-1.21.1/` | NeoForge | `1.21.1` | JDK 21 -> Java 21 | `release/1.0.0/playercodex-neoforge-1.0.0+1.21.1-neoforge.jar` (`133,029 B`) | **PASS** (Stable `1.0.0` + `preflight.py` 0 Errors) |
| 3 | Forge 1.20.1 | `forge-1.20.1/` | Forge | `1.20.1` | JDK 17 -> Java 17 (`reobfJar`) | `release/1.0.0/playercodex-forge-1.0.0+1.20.1-forge.jar` (`145,004 B`) | **PASS** (Stable `1.0.0` + `reobfJar` SRG + `preflight.py` 0 Errors) |

## Release Checksums (`release/1.0.0/SHA256SUMS.txt`)
```text
0abf8a198728c60cfd6ab20344b838a1692aa72036c6669af840c78a2643f570  playercodex-fabric-1.0.0+1.21.1-fabric.jar
6a87179650546b5fa468431eb8c80ab413454032ca5bd42d44e3e4394b663b9f  playercodex-forge-1.0.0+1.20.1-forge.jar
882d8d50f9837cfb7dbdef3e27d84fcfc3963daec81a09785e47f45062f1a9f2  playercodex-neoforge-1.0.0+1.21.1-neoforge.jar
```
