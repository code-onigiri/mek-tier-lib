# CurseForge listing

## Project fields

| Field | Value |
| --- | --- |
| Game | Minecraft |
| Project type | Mods |
| Name | MEK Tier Library |
| Suggested slug | `mek-tier-library` |
| Main category | API and Library |
| Logo | [`src/main/resources/logo.png`](../src/main/resources/logo.png) (400 × 400 PNG) |
| License | All Rights Reserved |
| Website, if requested | `https://codeonigiri.dev` |

## Summary

A library for Mekanism add-ons to register tiered factories and generate matching assets and data.

## Description

MEK Tier Library is a developer library for Minecraft mods that build on Mekanism. Install it when another mod requires it. It does not add machines or tiers on its own.

### Features for add-on developers

- Register item-to-item factory families that reuse Mekanism's GUI, energy handling, and parallel processing while using your own recipes.
- Register blocks, items, and block entities for custom machines without changing Mekanism's built-in tiers.
- Generate matching blockstates, item models, English names, and loot tables. Use the texture helper to recolor only the areas selected by a mask.
- Optionally add factory tiers to Mekanism itself. Add-ons opt in and provide the resources and recipes those tiers need.

### Requirements

- Minecraft **1.21.1** with **NeoForge 21.1.234 or later in the 21.1 series**
- **Mekanism 10.7.19** on both client and server

Other Mekanism add-ons are not required. Compatibility with every combination of optional add-ons is not guaranteed.

## First file

| Field | Value |
| --- | --- |
| File | `build/libs/mek_tier_lib-0.1.0.jar` |
| Release type | Alpha (recommended for the first API release) |
| Minecraft version | 1.21.1 |
| Mod loader | NeoForge |
| Java version | 21 |
| Environment | Client and server |
| Required dependency | [Mekanism](https://www.curseforge.com/minecraft/mc-mods/mekanism) |

### Changelog

Initial alpha. Adds APIs for Mekanism-backed item factories, custom machine registration,
resource generation, and opt-in extension of Mekanism's factory tiers.

## Submission checklist

The [CurseForge Mod Author Terms](https://legal.overwolf.com/docs/curseforge/mod-authors-terms/)
require the submitting author to be of legal age and to have the rights to distribute the mod.

1. Build the library JAR with `gradle jar -PwithoutCurseForgeAddons`.
2. An eligible author can create a Minecraft Mods project in the [CurseForge Author Portal](https://authors.curseforge.com/#/projects/create/choose-game) using the project fields, summary, and description above.
3. Upload the library JAR as the first file and mark Mekanism as a required dependency. Do not upload the development test mod. An alpha is suitable for review but does not enable default CurseForge App installs.

The logo's editable source is [`docs/logo.svg`](logo.svg).
