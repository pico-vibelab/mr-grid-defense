# Release packaging and PICO device acceptance

This document defines acceptance requirements, not completed validation results. The original specification contained older procedural-only rendering and timing descriptions; the checks below refer to the current seven-model implementation and source configuration.

## Performance budgets

- Target refresh rate: 90 fps, approximately 11.11 ms per frame.
- Target memory: total application PSS below 500 MB.
- Reference Stage budget: about 90 draw calls, 350,000 triangles, and 60 active entities. Final acceptance uses Perfetto/system measurements on the target PICO device.
- These are acceptance thresholds. Compilation cannot prove them. Run a Release build on the target device for at least 10 continuous minutes before signing off.

## Implemented optimizations

- Repeated geometry shares mesh/material resources by type: grid floors and beams, procedural monster fallbacks, towers, and projectiles. ECS roots group entities; immutable resources are not created per instance.
- Seven GLB monster templates load once and supply recursive clones sharing materials. Fourteen embedded textures are capped at 1024×1024; recoverable 4K sources are under `.spatialsdk/source-assets/monsters-4k/` outside APK assets.
- The monster pool is capped at 40 and projectile pool at 48. Hit flashes and tower effects reuse persistent materials/entities instead of allocating transient effects on hit.
- When more than 20 monsters are visible, distant monsters beyond 3 m update in three-frame stripes with accumulated movement time. Snapshots and beam collision detection run at 10 Hz.
- Non-combat application updates run at 30 Hz. Backgrounding stops plane tracking and short-circuits SpatialView input/UI updates and all four gameplay ECS systems; combat stays paused on return.
- Results release monster/projectile pools, towers, grid, and wall combat resources. Recalibration, results, and Stage destruction explicitly close native PICO Mesh/Material resources.
- Standalone gameplay textures must satisfy the ETC2/KTX2 gate below. Embedded GLB PNGs use the separate optimization script; the current texture gate does not inspect them.

## Release signing

Keys and passwords are not committed. Copy the root `keystore.properties.example` to `keystore.properties`, and supply an absolute local path or a path relative to the project root:

```properties
storeFile=signing/release.jks
storePassword=REPLACE_ME
keyAlias=mr-grid-defense
keyPassword=REPLACE_ME
```

If no production key exists, create one in a secure location:

```powershell
keytool -genkeypair -v -keystore signing\mr-grid-defense-release.jks `
  -alias mr-grid-defense -keyalg RSA -keysize 4096 -validity 10000
```

Never commit `keystore.properties` or key files. Without a complete signing configuration, the build still generates `app-release-unsigned.apk`; it is not a signed production deliverable.

## Build commands

```powershell
.\gradlew.bat clean verifyTextureBudgets testDebugUnitTest assembleRelease
```

The build runs R8 shrinking, optimization, and obfuscation; Android resource shrinking; standalone ETC2/KTX2 format/dimension checks; monster GLB presence/header checks; and Release lint vital checks.

With complete signing configuration:

```text
app/build/outputs/apk/release/app-release.apk
```

Without signing configuration:

```text
app/build/outputs/apk/release/app-release-unsigned.apk
```

Verify signing and R8 output:

```powershell
apksigner verify --verbose --print-certs app\build\outputs\apk\release\app-release.apk
Get-Item app\build\outputs\mapping\release\mapping.txt
```

Securely archive the matching `mapping.txt` for every release so obfuscated crash traces can be restored.

## Texture admission rules

- Standalone monster, tower, and world textures belong in `app/src/main/assets/textures/world/`, up to 1024×1024.
- UI textures belong in `app/src/main/assets/textures/ui/`, up to 512×512.
- That directory accepts only `.ktx2` files containing ETC2/EAC Vulkan formats. The build reads KTX2 headers to check format and dimensions.
- Runtime monster GLBs embed PNGs and remain uncompressed in the APK. Use `tools/optimize-monster-glb-textures.ps1` for those assets. The unused scaffold `box.usdz`, which embeds a PNG, is excluded from APK packaging.

## Ten device acceptance checks

1. **Spatial calibration:** test cold launch, permission reauthorization, and tracking recovery. Select the correct primary floor; fallback foot height must not jump.
2. **Grounding and clipping:** walk around the wall, grid, six tower types, and seven monster types. Check for floating, clipping, and Y drift. Inspect imported materials in the running scene.
3. **Towers:** check purchase limits, preparation/between-wave placement, attack range/speed/damage, cannon splash, level-five upgrades, and luminous feedback.
4. **Monsters and waves:** complete all ten waves. Compare counts, 800 ms spawning, unlocks, multipliers, movement, and siege damage against the current catalog and rules.
5. **Grid beams:** check the 1 s warning, 0.3 s rise, non-repeating safe cell, 10 Hz collision checks, horizontal helmet collision, and frozen hazards while paused.
6. **Spatial panels:** verify panel-specific distances, world locking, recentering, centerline obstacle retreat, and spherical HUD following. Check for flicker, Z-fighting, drift, English text clipping/overlap, readable wrapping, and hand/controller/dwell input.
7. **Gold and wall:** check initial values, kill/wave rewards, all spending, non-negative balances, upgrade/repair limits, and UI synchronization.
8. **Stability:** complete main-menu-to-victory/defeat flows and restart. Check logcat for Java/Kotlin/native crashes, ANRs, and persistent error spam.
9. **Sustained performance:** run a production-signed Release build in combat for at least 10 minutes. Target stable 90 fps, approximately 11.11 ms frame time, PSS below 500 MB, and no sustained thermal throttling or severe stutter. Record device model, PICO OS, scene, build, and Perfetto/system samples.
10. **Saves:** after results, force-stop and relaunch. Crystals, upgrades, best wave, and most kills must persist; corrupted or out-of-range data must recover safely.

Record average/minimum FPS, 90th/95th/99th percentile frame time, CPU/GPU frequency and temperature, Java/native/graphics PSS, draw calls, triangle count, and peak active entities. Emulators support functional regression; they do not establish physical-device performance.
