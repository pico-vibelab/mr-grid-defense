# Source provenance and redistribution notes

This English Gradle source snapshot derives from
https://github.com/ultimetamr/mr-grid-defense at commit
`afe2e34dbb3a876734c760ec80d4b19850e5044f`.
It incorporates the English localization prepared for that same source revision.
Application ID, gameplay rules, save identifiers, and model data are preserved.

The source revision did not include a project LICENSE or separate provenance or
redistribution terms for its artwork. This snapshot does not assign a new license
or claim additional rights to those materials. The retained scaffold USDZ contains a PICO copyright notice (2022–2024, all rights reserved). Existing file-level notices are
preserved. Contact the original author for rights beyond the authorized publication
of this source snapshot.

## Included assets

- Seven runtime monster GLBs under `app/src/main/assets/models/monsters/`, each
  with embedded textures and no external buffer/image dependencies.
- Seven original 4K GLBs under `.spatialsdk/source-assets/monsters-4k/`, retained
  for editing and texture regeneration; these are outside APK assets.
- Launcher PNGs and the source icon under `docs/assets/`.
- The original scaffold `box.usdz`, retained as source but excluded from the APK.

Imported FBX node names inside GLBs are technical identifiers and remain unchanged.
The visible icon and model textures contain no localized text. Models and textures
are byte-identical to the fixed upstream revision.

## Dependencies and local configuration

PICO Spatial SDK and Android/Kotlin dependencies resolve from the Maven repositories
in `settings.gradle.kts`; their own terms apply. No SDK AAR/JAR/native binary has
been vendored into this snapshot. The Gradle wrapper JAR is included with its
embedded Apache 2.0 license. No signing keys, credentials, APKs, build outputs,
IDE metadata, or local SDK paths are part of this source publication.

The `gradlew` executable bit is enabled for Unix checkouts (the fixed upstream
revision used mode 100644). Windows uses `gradlew.bat`.
