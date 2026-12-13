# PlayerCodex — Version Matrix & Porting Guide

## Build Targets (`1.0.0-beta.1`)
| # | Target | Path | Loader | MC Version | Gradle Runtime / Bytecode Target | Release Artifact | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| 0 | Core Unit Tests | `core-tests/` | Pure Java | All | JDK 21/25 -> Java 21 | — | **PASS** (`8/8` JUnit tests) |
| 1 | Fabric 1.21.1 | `fabric-1.21.1/` | Fabric | `1.21.1` | JDK 25 -> Java 21 | `release/1.0.0-beta.1/playercodex-fabric-1.0.0-beta.1+1.21.1-fabric.jar` (`134,909 B`) | **PASS** (Build + `preflight.py` 0 Errors + Live Server `1.151s` + `playercodex.json`) |
| 2 | NeoForge 1.21.1 | `neoforge-1.21.1/` | NeoForge | `1.21.1` | JDK 21 -> Java 21 | `release/1.0.0-beta.1/playercodex-neoforge-1.0.0-beta.1+1.21.1-neoforge.jar` (`133,036 B`) | **PASS** (Build + `preflight.py` 0 Errors + Live Server `1.017s` + `playercodex.json`) |
| 3 | Forge 1.20.1 | `forge-1.20.1/` | Forge | `1.20.1` | JDK 17 -> Java 17 (`reobfJar`) | `release/1.0.0-beta.1/playercodex-forge-1.0.0-beta.1+1.20.1-forge.jar` (`145,011 B`) | **PASS** (Build + `reobfJar` SRG + `preflight.py` 0 Errors + Live Server `4.118s` + `playercodex.json`) |

## Release Checksums (`release/1.0.0-beta.1/SHA256SUMS.txt`)
```text
f71bcb4ca254dd12059b361b19f578ab13bab248e2b9ec15e5e2bdd1bd1942a4  playercodex-fabric-1.0.0-beta.1+1.21.1-fabric.jar
160ffd00c5ffd17c4aa6b02ab608277772092aa8d31eeed81202586ab5bb2fec  playercodex-forge-1.0.0-beta.1+1.20.1-forge.jar
eef384592fafcaff051a5ca2e55f0d6a0f24d314b57677a01e52732dd7a17cef  playercodex-neoforge-1.0.0-beta.1+1.21.1-neoforge.jar
```

## Build Commands (Windows PowerShell)
```powershell
# 0. Core JUnit 5 Suite
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot"
.\core-tests\gradlew.bat -p core-tests test --no-daemon

# 1. Fabric 1.21.1 (Loom 1.19.4 requires JDK 25 runtime)
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-25-hotspot"
.\fabric-1.21.1\gradlew.bat -p fabric-1.21.1 build --no-daemon

# 2. NeoForge 1.21.1 (ModDev 2.0.148 requires JDK 21)
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot"
.\neoforge-1.21.1\gradlew.bat -p neoforge-1.21.1 build --no-daemon

# 3. Forge 1.20.1 (ForgeGradle 6.0.54 + reobfJar requires JDK 17)
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot"
.\forge-1.20.1\gradlew.bat -p forge-1.20.1 build --no-daemon
```
