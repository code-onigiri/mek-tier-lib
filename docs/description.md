# MEK Tier Library

MEK Tier Library lets Minecraft add-ons build families of Mekanism-style factories without implementing a separate machine, menu and processing system for every tier.

## Do I need this mod?

Install it if an add-on such as [Mekanism-HNN](https://github.com/code-onigiri/Mekanism-HNN) lists it as a dependency. Install **Mekanism** and **MEK Tier Library** on both the client and the server. Choose the file for your Minecraft version and loader.

| Minecraft | Loader | Java | Mekanism |
|---|---|---|---|
| 1.20.1 | Forge 47.4.0 | 17 | 10.4.16 |
| 1.21.1 | NeoForge 21.1.234 | 21 | 10.7.19 |

**The library adds no playable machines, recipes or tiers by itself.** The add-on determines which machines you get. The factories pictured here are examples from the development test mod, not content included in the download. You do not need Mekanism-HNN, Hostile Neural Networks or a separate tier expansion to run the library.

## For add-on developers

- Define a tier once, including its process count and color, and reuse that definition for registration and data generation.
- Run your own item-to-item recipes using Mekanism's factory interface, energy handling and parallel processing, or register custom blocks, items and block entities for machines with different behavior.
- Let players scroll across process columns that do not fit in the window.
- Generate blockstates, models, English names, loot tables and shaped upgrade recipes. Tint selected texture regions with a mask while keeping the casing unchanged.
- Extend Mekanism's factory tiers only when your add-on needs it. Supply the corresponding resources and recipes in your add-on.

[NeoForge API examples](https://github.com/code-onigiri/mek-tier-lib/tree/main) · [Forge API examples](https://github.com/code-onigiri/mek-tier-lib/tree/1.20.1) · [Report an issue](https://github.com/code-onigiri/mek-tier-lib/issues)

---

## 日本語

MEK Tier Libraryは、Mekanismの工場を使うアドオン向けの前提Modです。Mekanism-HNNなど、導入したいアドオンが要求するときに使います。

**単体では機械・レシピ・ティアは増えません。** 画像は開発用テストModで工場を登録した例です。実際に追加される機械は併用するアドオンによって異なります。

### 導入方法

- Minecraft 1.20.1：Forge 47.4.0、Java 17、Mekanism 10.4.16
- Minecraft 1.21.1：NeoForge 21.1.234、Java 21、Mekanism 10.7.19

環境に合うMEK Tier LibraryとMekanismを、クライアントとサーバーの両方の `mods` フォルダに入れてください。ライブラリ自体にMekanism-HNNやHostile Neural Networksは必要ありません。

### アドオン開発者向け

ティアごとの並列数や色を定義し、機械の登録とデータ生成で共用できます。独自のアイテム加工レシピにMekanismの工場GUI・電力処理・並列処理を利用でき、収まりきらないレーンは横スクロールで操作できます。独自機械の登録や、モデル・ルートテーブル・強化レシピの生成、マスクを使った部分的な色替えにも対応しています。
