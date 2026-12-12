# WizzRich — Finanze Personali 360°

App Android offline-first per la gestione delle finanze personali.

- **Package:** `it.wizzrich.finanze`
- **Min SDK:** 26
- **Stack:** Kotlin, Jetpack Compose, Material 3, Hilt, Room, DataStore, Navigation, Ktor (dichiarato)

## Fase 3 — Budget e previsioni

Budget per categoria sul ciclo finanziario, «disponibile oggi», avvisi 80%/100%, previsione fine ciclo, tab Budget reale. Home aggiornata con spesa giornaliera sicura. Toolchain: AGP 8.13.2, Gradle 8.13, Kotlin 2.2.21, KSP 2.2.21-2.0.5.

### Build

```bash
./gradlew :app:assembleDebug
./gradlew :core:common:testDebugUnitTest :domain:testDebugUnitTest
```

Richiede Android SDK (compileSdk 35) e JDK 17+.
