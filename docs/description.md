# MEK Tier Library

MEK Tier Library lets Mekanism add-ons such as [Mekanism-HNN](https://github.com/code-onigiri/Mekanism-HNN) offer several tiers of the same machine. Each tier can have a different number of processing lanes, a distinct color and its own upgrade path.

## Using a factory

Each lane can process a recipe in parallel. If a factory has eleven lanes but only seven fit in the window, move the mouse wheel over the lanes or drag the horizontal scrollbar to reach the other four. Scrolling changes which slots you see, not which lanes can run.

## Installation and settings

Install MEK Tier Library and Mekanism on both the client and server. Choose the row matching your Minecraft version.

| Minecraft | Loader | Java | Mekanism |
|---|---|---|---|
| 1.20.1 | Forge 47.4.0 | 17 | 10.4.16 |
| 1.21.1 | NeoForge 21.1.234 | 21 | 10.7.19 |

There is no separate setup screen or configuration file for the library. The add-on supplies the machines and recipes and determines which tiers you can build. Installing the library alone does not add new factories.

## Defining tiers in an add-on

Use a tier definition to set the tier ID, number of parallel processes, display color and energy scale. For example, this definition describes a purple tier with twelve lanes:

```java
new FactoryTierDefinition("example_overclocked", 12, 0xD75BFF, 1.0);
```

Choose how the machine uses those settings:

- **Mekanism-backed factories** run your item-to-item recipes with Mekanism's factory interface, parallel processing and energy handling. They use Mekanism's energy rules rather than the custom energy scale.
- **Custom machines** can use the same tier definitions to register a block, item and block entity for every tier. Your add-on controls the processing logic and how the energy scale affects it.

You can register tiers for your own machines without changing Mekanism's built-in factories. Extending Mekanism's factories is a separate option.

The data generators can create blockstates, item models, English names, loot tables and upgrade recipes from the same tier list. A texture mask lets you recolor just the tier indicator while keeping the casing and warning stripes unchanged.

[Forge 1.20.1 examples](https://github.com/code-onigiri/mek-tier-lib/tree/1.20.1#readme) · [NeoForge 1.21.1 examples](https://github.com/code-onigiri/mek-tier-lib/tree/main#readme)
