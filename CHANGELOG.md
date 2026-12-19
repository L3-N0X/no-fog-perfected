## 1.3.2

### New
- Added support for **Minecraft 26.4.1** on Fabric (requires Fabric Loader 0.20.1 or newer) and NeoForge (requires NeoForge 26.4.1.0-beta or newer and Kotlin for Forge 6.6.0 or newer).

## 1.3.1

### New
- Added support for **Minecraft 26.4 on NeoForge** (requires NeoForge 26.4.0.21-beta or newer and Kotlin for Forge 6.6.0 or newer).

## 1.3.0

### New
- Added support for **Minecraft 26.4** (Fabric, requires Fabric Loader 0.20.1 or newer). NeoForge 26.4 will follow as soon as Kotlin for Forge supports 26.4.
- **Advanced Overworld Fog Control**: an optional toggle (off by default) that splits the Overworld fog multiplier into separate controls for the environmental haze and the render distance fog. Available in the Sodium settings and via commands.

### Changes
- Sodium config integration for 26.4 is built against Sodium 0.9.4.

## 1.1.1

### New
- Added support for **Minecraft 26.3 on NeoForge** (requires NeoForge 26.3.0.23-beta or newer).
- The mod is now also published on **CurseForge**.

### Fixes
- The mod icon is now shown in NeoForge's mod list (on 26.3 via the new `iconFile` property).

## 1.1.0

### New
- Added support for **Minecraft 26.3** (Fabric). NeoForge 26.3 will follow as soon as NeoForge publishes a 26.3 build.

### Changes
- Updated dependencies for all supported versions:
  - Fabric Loader 0.19.5 (now the minimum required version), Fabric API and Fabric Language Kotlin 1.14.1
  - NeoForge 26.2 now builds against the stable NeoForge release, and Kotlin for Forge 6.3.0 is used for all NeoForge versions
  - Sodium config integration built against Sodium 0.9.2
