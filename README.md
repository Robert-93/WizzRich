# WizzRich — Finanze Personali 360°

App Android offline-first per la gestione delle finanze personali.

- **Package:** `it.wizzrich.finanze`
- **Min SDK:** 26
- **Stack:** Kotlin, Jetpack Compose, Material 3, Hilt, Room, DataStore, Navigation, Ktor (dichiarato)

## Fase 1 — Fondamenta

Skeleton multi-modulo, schema Room completo, navigazione, tema, onboarding saltabile, home placeholder, impostazioni minime.

### Build

```bash
./gradlew :app:assembleDebug
./gradlew :core:common:test
```

Richiede Android SDK (compileSdk 35) e JDK 17+.
