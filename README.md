# MR Grid Defense

A mixed-reality 3×3 tower-defense game built with PICO Spatial SDK 0.13.3. Calibrate a battlefield in your room, deploy six tower types against ten monster waves, and move to the randomly selected safe cell before the red energy beams rise.

## Toolchain

- PICO Spatial SDK BOM 0.13.3
- Android Gradle Plugin 8.13.2
- Kotlin 2.1.20
- compileSdk / targetSdk / minSdk: 35 / 35 / 35
- Java/Kotlin JVM target: 11

The official Spatial SDK 0.13.3 scaffold depends on API 35 and Kotlin 2.x metadata. To use API 33 / Kotlin 1.9, select a compatible older Spatial SDK and validate its APIs first.

## Core systems

- `SpatialManager`: primary-floor, activity-boundary, and real-world obstacle queries.
- `SceneLayoutManager`: calibrated geometry, wall mounts, and the monster spawn boundary.
- `WallManager`: wall state, grounded entities, hit feedback, upgrades, repairs, and defeat on wall destruction.
- `GoldManager`: the single gold ledger, with centralized rewards, spending, non-negative validation, and events.
- `TowerManager`: previews, placement, upgrades, targeting, and attacks. All spending goes through `GoldManager`.
- `ProjectilePool`: 24 prewarmed projectiles, with a maximum of 48.
- `MonsterManager`: seven archetypes sharing `BaseMonster`, with pooling, grounded movement, and siege attacks. Runtime models are GLBs; procedural geometry is the load-failure fallback.
- `WaveManager`: ten explicit wave definitions, 800 ms spawn intervals, unlock progression, rewards, and state transitions.
- `GridManager`: the 3×3 grid, random safe cells, warning flashes, rising beams, and lethal beam-contact detection.
- `UIManager`: world-locked panels, a persistent HUD, recentering, obstacle avoidance, and panel actions.
- `GameManager`: the only state-transition coordinator; controls waves, monsters, towers, and beams, plus results and safety pauses.
- `SaveManager`: crystals, upgrade levels, and records in `SharedPreferences`, protected by a SHA-256 checksum.
- `MainViewModel`: exposes gold, wall, monster, and wave state, plus wave and wall actions.

## Spatial UI

- Modal panels settle in front of the headset, then lock to the world. The normal distance is 1 m; calibration uses 1.5 m and tower upgrades use 1.2 m. Recenter when the horizontal angle exceeds 45° or distance drift exceeds 0.8 m, settling within 0.4 s.
- Obstacle avoidance stays on the headset centerline, retreats by at most 0.2 m, and respects the 0.75 m comfort radius.
- The HUD follows head position, yaw, and pitch on a 1.2 m sphere, 15° below gaze. The modal shows the main menu, calibration, shop, tower upgrades, safety pause, results, or permanent upgrades as appropriate.
- Panels use PICO `Material.Thick/Regular`, semantic colors, and built-in `Button`/`LinearProgressIndicator` controls. Stable layer ordering at 10/20/30/40 and physical depth spacing separate backgrounds, decoration, buttons, and text.
- Built-in SpatialUI buttons support hand rays/pinches, direct touch, and controller rays/triggers, with spatial hover/click feedback. Two seconds of continuous focus triggers dwell confirmation. Device acceptance is still required for these input paths.
- Starting again clears the session and returns to preparation on the committed battlefield; returning to the main menu hides the combat scene.
- The English demo uses default English Android resources for UI and status text. Catalog names and descriptions remain in the existing pure Kotlin model interfaces. The application ID is unchanged. Shop and permanent-upgrade columns can scroll to accommodate longer text.

## Coordination, results, and saves

- Only `GameManager` calls `GameStateManager.transition`. Other modules request transitions through events or coordinator methods.
- Wall destruction and player beam contact produce defeat; completing wave 10 produces victory. Results record outcome, wave reached, kills, gold earned, and `wave reached × 10` crystals.
- Results are committed once. Crystals and wave/kill records are persisted; out-of-range fields or invalid checksums restore safe defaults.
- Background interruptions keep combat paused until confirmed. Tracking loss or leaving the full 3×3 activity grid freezes spawning, movement, projectiles, and beams; recovery resumes combat automatically.
- Permanent progression has twelve separate upgrades, each capped at level 10 (120 levels in total). Costs use each catalog entry's `baseCost + costStep × currentLevel`.

## Wall and economy

- Starting gold is 300. Kill rewards come from the monster catalog; each completed wave rewards 50 gold.
- Tower purchases/upgrades and wall upgrades/repairs spend atomically through `GoldManager.costGold`; insufficient funds never produce a negative balance.
- `GoldManager.gold` and `WallManager.wallState` are `StateFlow` values, with typed global events for changes.
- The wall starts at 100/100 HP, level 1. Max-HP upgrades cost `100 × current level`, add 50 max HP per level, and stop at level 5.
- Repairs are available only in `WAVE_PAUSE`, cost 80 gold, and restore 50% of current HP rounded up, without exceeding max HP, before applicable permanent bonuses.
- `WallManager.takeDamage` updates UI state and briefly flashes red emissive feedback. Zero HP publishes `WallBrokenEvent` and enters defeat through the legal state machine.

## Monsters, waves, and the grid

- Seven monster archetypes reuse a pool capped at 40 entities, with at most 25 active. Combat movement uses the committed battlefield height.
- Wave 1 has five grunts. Exact counts, HP/speed multipliers, and type mixes are defined by `WaveCatalog`; runners appear from wave 2, armored beetles from wave 4, explosive worms from wave 6, acid spitters from wave 7, elite guards from wave 8, and the boss in wave 10.
- Clear the wave to recycle monsters, earn 50 gold, and enter `WAVE_PAUSE`. Completion also waits for the first full visible beam phase.
- Each cell is 0.8 m square (2.4×2.4 m overall). Beam timing decreases linearly from 6 s in wave 1 to 3 s in wave 10. The warning lasts 1 s; hazardous beams rise to 2 m over 0.3 s. Horizontal headset-helmet contact with a rendered red cylinder is lethal.

## Runtime interfaces

```kotlin
viewModel.startFirstWave()
viewModel.startNextWave()
viewModel.upgradeWallMaxHp()
viewModel.repairWall()
```

`WaveManager.runtimeState` exposes wave progress; `MonsterManager.monsters`, `WallManager.wallState`, and `GoldManager.gold` expose their respective runtime states.

## Build and run

```powershell
.\gradlew.bat --no-daemon --max-workers=2 testDebugUnitTest assembleDebug
pico-cli app install app\build\outputs\apk\debug\app-debug.apk
pico-cli app launch com.picoxr.mrspacetowerdefense --activity .ui.MainActivity
```

Full plane-tracking, input, and monster-behavior acceptance requires a PICO OS 6 device, or a PICO emulator configured with spatial-scene input. Build success alone does not establish spatial layout, interaction, or performance acceptance. See [release and device validation](docs/RELEASE_AND_DEVICE_VALIDATION.md).

### Local setup

Use Android Studio with a Java 17 or newer Gradle runtime and install Android SDK
Platform 35. Create an ignored `local.properties` containing your own `sdk.dir`,
or configure `ANDROID_HOME`. The wrapper selects Gradle 8.13. Dependency downloads
require access to Google Maven, Maven Central, the Gradle Plugin Portal, and the
PICO artifact repository declared in `settings.gradle.kts`.

On macOS/Linux, run `./gradlew testDebugUnitTest assembleDebug lintDebug`.
On Windows, run `.\gradlew.bat testDebugUnitTest assembleDebug lintDebug`.
The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.
See [source provenance and dependency notes](docs/SOURCE_PROVENANCE.md).
