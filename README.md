# MEK Tier Library

<img src="docs/MEK-Tier-Library.png" alt="MEK Tier Library development test factories" width="128">

MEK Tier Library helps Mekanism add-ons register their own factories on Minecraft
1.21.1 / NeoForge. It can reuse Mekanism's machinery for item-to-item recipes or
just help register blocks and Block Entities for custom machines. Extending
Mekanism's own tiers is a separate, opt-in feature.

Java API packages start with `dev.codeonigiri.mek_tier_lib`. The Mod ID remains
`mek_tier_lib`. See [the CurseForge listing and upload checklist](docs/CURSEFORGE.md)
for release metadata.

## Add-on-owned item-to-item factories

Start with an explicit plan. Share it between registration and datagen so the
same blocks are registered and generated regardless of which other mods are installed.

```java
// Declare once in a side-effect-free class shared by runtime and datagen.
static final ItemFactoryPlan PLAN =
      ItemFactoryPlan.create("example_factory_", "Example Factory", List.of());
```

```java
// In your mod constructor. MOD_ID is your mod's namespace.
var blocks = new BlockDeferredRegister(MOD_ID);
var blockEntities = new TileEntityTypeDeferredRegister(MOD_ID);
var recipeTypes = new RecipeTypeDeferredRegister(MOD_ID);
var recipes = ItemFactoryRecipeTypes.register(recipeTypes, "example_processing");
var factories = ItemFactoryRegistration.register(blocks, blockEntities, PLAN,
      () -> MekanismBlockTypes.ENRICHMENT_CHAMBER, () -> recipes);
blocks.register(modBus);
blockEntities.register(modBus);
recipeTypes.register(modBus);
```

Supply a recipe serializer and recipe JSON for your recipe type as the
[test mod](src/testmod/java/dev/codeonigiri/mek_tier_lib/testmod/MekTierLibTestMod.java#L78) does. Your base
machine must use the smelting, enriching or crushing factory shape. The library
reuses Mekanism's energy behavior, Block Entity, container and GUI.

From datagen, call `PLAN.generateResources(output, MOD_ID, inactiveModelId, activeModelId)`
and include the output in your mod's resources. Provide the referenced active and
inactive block models; the generator writes blockstates, item models, English names
and loot tables that preserve machine state. It does not create models or textures.

The plan always includes Basic, Advanced, Elite and Ultimate. The last argument to
`ItemFactoryPlan.create(...)` selects additional tiers explicitly: these must also
exist as Mekanism `FactoryTier` values at runtime. Equal-process tiers are registered
independently; upgrade links point only to tiers with more processes. The deprecated
`allRegistered()` only takes a snapshot; it no longer freezes registration and is
unsuitable when distributing pre-generated resources to different modpacks.

## Registration helpers for custom machines

`FactoryTierDefinition` holds a process count, RGB tint and an energy scale that
your own machine can interpret. The Mekanism-backed factory helper does not apply
that scale. `FactoryRegistrations` provides helpers for custom blocks, items and
Block Entities without requiring global tier registration:

```java
DeferredBlock<MyFactoryBlock> block = FactoryRegistrations.registerBlock(
      blocks, "smelting_factory_" + tier.id(), tier, MyFactoryBlock::new
);
```

For a machine with multiple tiers, `FactoryRegistrations.registerTierMachines` registers a
block, block item and block entity type for every supplied `FactoryTierDefinition` and returns
the holders keyed by tier ID. Pass consumer-owned block and block-entity constructors; attach
all three deferred registers to the mod event bus. The helper registers exactly the tiers in
the supplied list, not every tier installed in the game. Machine ticking, menus, recipes,
persistence and resources remain the add-on's responsibility.

## Optional: new tiers in Mekanism itself

```java
// Share this definition with datagen without calling register() there.
static final FactoryTierDefinition OVERCLOCKED =
      new FactoryTierDefinition("example_overclocked", 12, 0xD75BFF, 1.0);

// In the mod constructor, before Mekanism initializes.
FactoryTierRegistry.register(OVERCLOCKED);
```

Declare your mod as loading before Mekanism in `neoforge.mods.toml`. Register
all global definitions before the tier enums initialize. Use
`FactoryTierRegistry.get(id)` in a deferred supplier: looking up a tier early
can initialize the enums and close registration.

Mekanism registers the tier for its **own factories of each type**, even if you only
use it for one of your factories. Provide resources and any custom installers
or recipes those factories need. To use the tier in an add-on-owned item factory,
also pass it in the explicit plan (`List.of(OVERCLOCKED)`).
The standard Basic through Ultimate links are preserved. When the standard chain
continues into library tiers, and for the library tiers themselves, the next tier
must have strictly more processes. Among candidates with the same process count,
the standard tier wins, then the lowest tier ID. Other add-ons may use their own
upgrade attributes and progression.

### Surrogates for add-on tiers

For an **opt-in surrogate**, call `FactoryTierRegistry.registerSeparateAddonSurrogates()` after
registering your own tiers and before initializing Mekanism's tier enums. It detects supported
installed separate-tier add-ons and registers library-owned tiers named
`<addon_mod_id>_<tier_id>`, with the discovered process counts and
colours. These are **not** the add-on's native tiers: their installer, upgrades, recipes,
textures and energy scaling do not automatically carry over. If an installed add-on's tier API
cannot be read, discovery fails rather than silently returning an incomplete list. Repeated or
late registration is rejected.

Surrogates extend Mekanism's global tier enums, so Mekanism also registers that tier for its
own factory types. The caller is responsible for providing resources for those additional
Mekanism factories as well as matching generated resources for the consumer's own factories.
Use only with compatible, controlled mod sets; this is not yet transparent native add-on
integration. Use a fixed set of surrogate definitions in `ItemFactoryPlan.create(...)` for
both runtime and datagen. The test mod pins these definitions and fails at startup
if discovery differs.
The normal test-resource generation does not emit these optional tiers. To explicitly generate
the Extras surrogate resources for the test mod, use
`gradle generateTestFactoryLoot -PwithFactoryAddonTiers`; rerunning without that property clears
the old profile output and omits them again.

`gradle runTestAddonGameTestServer -PwithFactoryAddonTiers` runs the add-on profile with Mekanism Extras, Mekanism
Generators and Mekanism: Empowered. Evolved Mekanism and Evolved Mekanism Extras remain
unverified: the existing all-addons profile has a separate initialization failure.

## Optional add-on integration

`AddonFactoryTierCompat` supports optional integration with Evolved Mekanism
(`evolvedmekanism`), Mekanism Extras (`mekanism_extras`), Evolved Mekanism Extras
(`emextras`), and Mekanism: Empowered (`mekanism_empowered`) without linking any of their
classes into this library's required dependencies.

Use `availableFactoryTiers()` or `findFactoryTier(modId, tierName)` to enumerate installed
add-on tiers as `AddonFactoryTier` values. For consumer-owned Mekanism `BlockType`s,
`applyFactoryTier(type, modId, tierName, nextTierSupplier)` installs the matching tier and
upgrade-chain attributes. `applyOptionalUpgrades(type)` adds Mekanism Extras' STACK,
IONIC_MEMBRANE, and CREATIVE upgrades plus Empowered upgrades where available. Each method
safely does nothing when its add-on is absent or does not expose the requested tier.

## Datagen helpers

`MaskedTextureGenerator.generate(base, mask, output, tier)` writes a PNG suitable for
calling from the consumer's data provider. Use a PNG with an alpha channel: transparent
mask pixels leave the base unchanged, opaque pixels apply the tier tint shaded by the
base pixel's brightness, and partial alpha blends the two. The mask's RGB is ignored,
and the base texture's alpha is unchanged. Both images must have identical dimensions.

The test mod uses this API to recolor just seven pixels on the third row of each 16×16
factory front (zero-based `x=5..11`, `y=2`), both active and inactive. The housing,
warning stripe and separate LED keep their original colors. Run
`gradle generateTestFactoryTextures` to regenerate the test textures from the Mekanism JAR.

![Smelting factory front: original, Seven Test (orange), and Overclocked Test (cyan)](docs/factory-texture-preview.png)

`FactoryRecipeJson.shapedUpgrade(...)` creates a vanilla shaped-upgrade recipe JSON object;
the consumer chooses its identifiers, patterns, ingredient, and output, then writes that
object to its generated resources in the normal way.

`FactoryTierDataGenerator.generateTextures(...)` creates one masked texture per supplied
tier definition. `generateUpgradeRecipes(...)` writes upgrade recipes for the ordered tier
chain (skipping the first tier) beneath `data/<namespace>/recipe/`. For optional add-ons,
`generateInstalledAddonTextures(...)` discovers installed add-on tiers and writes tinted
textures into separate folders named by add-on mod ID. Call these helpers from the consumer's
Datagen provider using its own source textures and output directory. The helper can also emit
basic vanilla blockstates, block-item models, and English names for consumer-owned tier blocks.
English names are merged into an existing `en_us.json`. Add-on block models and registry entries
remain consumer-owned; this library does not ship or assume add-on textures.

For Mekanism-backed item factories, call
`FactoryTierDataGenerator.generateFactoryLootTables(tierIds, output, namespace, blockPrefix)`
from your data-generation workflow. It writes a block loot table for each
`<namespace>:<blockPrefix><tierId>` and copies Mekanism inventory, energy and configuration
components to the drop. The generated output must be included in the mod's resources; this
helper does not register blocks or remove old generated files.

`FactoryTierDataGenerator.generateFactoryVisuals(...)` writes directional active/inactive
blockstates, block-item models and merged English block/container names for native factories.
Supply an existing inactive and active block model ID per tier; these models and textures must
be supplied by your mod or a dependency. `ItemFactoryRegistration` connects the factory to
Mekanism's existing container and GUI rather than generating a new screen.

## Compatibility and development checks

The Mekanism adapter is version-specific and requires Mekanism 10.7.19,
Minecraft 1.21.1, and NeoForge 21.1.234 or newer in the 21.1 line. The optional add-on
reflection adapters target their 1.21.1 APIs. The
development-only test mod is available through `gradle runClient`, `gradle runTestClient`,
and `gradle runTestServer`; its common-setup
check verifies that the added tiers, Mekanism factory block, and compatible Block Entity
type are registered. Both client tasks load Mekanism, the library, and the test mod, and
generate test resources for all nine Mekanism factory types and two tiers before launching:

- `seven_test` has seven process slots and fits the standard GUI width.
- The factory GUI calculates how many complete process columns fit before the right edge,
  then limits that number to the tier's process count. Wider GUI layouts can show more than
  seven columns; overflow scrolls horizontally without drawing beyond the GUI boundary.

In the test world, use `/give @s mekanism:overclocked_test_smelting_factory` and
`/give @s mekanism:seven_test_smelting_factory` to compare the tiers. On the eleven-slot
factory, hover over the process area and use the mouse wheel, or click/drag the scrollbar.

`gradle runClient -PquickPlayWorld=test` opens an existing `test` world from `run/client/saves`.
`runClient` automatically fetches Mekanism, Mekanism Extras, Mekanism: Empowered, and their
required libraries from CurseForge via CurseMaven. File IDs are pinned in `gradle.properties`
and `build.gradle`; no manual JAR installation or API key is needed. Do not keep duplicate
copies of the managed mods in `run/client/mods`.

- `gradle runClient -PwithoutCurseForgeAddons` runs without the automatically managed add-ons.
- `gradle runClient -PwithEvolvedAddons` also fetches Evolved Mekanism and Evolved Mekanism
  Extras for compatibility testing. This combination currently fails during tier initialization.
- `runTestClient` keeps separate saves and settings under `run/test-client` and does not
  automatically load the add-on set.

The test mod also registers two consumer-owned machines using `registerTierMachines`:
`mek_tier_testmod:test_machine_seven_test` and
`mek_tier_testmod:test_machine_overclocked_test`. Give yourself one with `/give`, place it and
right-click to open its simple inventory. Its first 7 or 11 slots are input lanes, followed by
the same number of output slots. Each lane converts one cobblestone to one oak plank in 20 ticks.
This is a test-only, hard-coded recipe and a vanilla chest-style screen, not a data-driven
recipe serializer or a Mekanism factory screen.

## License

MEK Tier Library is All Rights Reserved. See [third-party notices](docs/THIRD_PARTY_NOTICES.md)
for the terms that apply to Mekanism-derived development assets.
