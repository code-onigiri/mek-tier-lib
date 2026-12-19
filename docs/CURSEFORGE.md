# MEK Tier Library — CurseForge 登録シート

<img src="MEK-Tier-Library.png" width="144" alt="開発用の7列・11列工場をMinecraft内で撮影したアイコン">

[アイコン（400×400 PNG）](MEK-Tier-Library.png) · [紹介文（英語→日本語）](description.md) · [Forge 更新履歴](forge-1.20.1.md) · [NeoForge 更新履歴](neoforge-1.21.1.md)

## 1. プロジェクト情報

[CurseForge Author Portal](https://authors.curseforge.com/#/projects/create/choose-game) でプロジェクトを1件作成します。下のSummaryと[紹介文](description.md)は別々の欄に貼り付けます。画像は各リンク先の「Download raw file」で保存できます。

| 項目 | 登録内容 |
|---|---|
| Game / Class | Minecraft / Mods |
| Name | MEK Tier Library |
| Slug候補 | `mek-tier-library` |
| Primary Category | API and Library |
| License | All Rights Reserved |
| Environment | Client and server |
| Source | https://github.com/code-onigiri/mek-tier-lib |
| Issues | https://github.com/code-onigiri/mek-tier-lib/issues |
| Website | https://codeonigiri.dev |

### Summary（英語）

A library for Mekanism add-ons to register tiered factories, scroll through parallel processing lanes and generate matching models, textures and recipes.

## 2. Files

同じプロジェクトに以下の2つのJarを別ファイルとして登録します。どちらもGitHubでプレリリースのため、初回はBetaを推奨します。開発用テストModやソースコードはアップロードしません。

| 項目 | Forge | NeoForge |
|---|---|---|
| Display Name | MEK Tier Library 0.1.0 — Forge 1.20.1 | MEK Tier Library 0.1.0 — NeoForge 1.21.1 |
| File | [mek_tier_lib-forge-1.20.1-0.1.0.jar](https://github.com/code-onigiri/mek-tier-lib/releases/download/v0.1.0-forge-1.20.1/mek_tier_lib-forge-1.20.1-0.1.0.jar) | [mek_tier_lib-0.1.0.jar](https://github.com/code-onigiri/mek-tier-lib/releases/download/v0.1.0/mek_tier_lib-0.1.0.jar) |
| Game Version | 1.20.1 | 1.21.1 |
| Mod Loader | Forge 47.4.0 | NeoForge 21.1.234 |
| Java | 17 | 21 |
| Mekanism | 10.4.16 | 10.7.19 |
| Changelog | [Forge用](forge-1.20.1.md) | [NeoForge用](neoforge-1.21.1.md) |

### Relations

- **Required Dependency** は両ファイルとも [Mekanism](https://www.curseforge.com/minecraft/mc-mods/mekanism) のみです。
- Mekanism-HNNがこのライブラリを必要とします。逆ではありません。Hostile Neural Networks、Placebo、各種ティア拡張Modもライブラリ側の必須依存に指定しません。
- ライブラリ公開後、Mekanism-HNN側の両ファイルに **MEK Tier Library** をRequired Dependencyとして追加します。新しいプロファイルでローダー別に依存関係を確認してください。

## 3. Gallery

以下はMinecraft 1.21.1の開発用テストModで撮影した例です。ライブラリ単体の追加機械と誤解されないよう、画像に英語キャプションを添えてください。

| 画像 | Caption |
|---|---|
| [工場の外観](MEK-Tier-Library.png) | Seven- and eleven-process factories registered by the development test mod. These examples are not included in the library download. |
| [並列処理](factory-running.png) | A test add-on running an eleven-process smelting factory. Seven lanes fit in this window. |
| [横スクロール](factory-scrolled.png) | The same test factory scrolled to its last lanes. The scrollbar moves without changing the machine's inventory. |

アイコンはテスト工場をゲーム内で撮影し、正方形に切り抜いて縮小したものです。生成イラストではありません。紹介文の作成と撮影操作にはAI支援を使用しています。ゲーム内の機械素材については[第三者の権利表記](THIRD_PARTY_NOTICES.md)を参照してください。

[投稿ガイド](https://support.curseforge.com/en/support/solutions/articles/9000199552) · [審査ポリシー](https://support.curseforge.com/support/solutions/articles/9000197279-project-moderation-policies) · [作者向け規約](https://legal.overwolf.com/docs/curseforge/mod-authors-terms/)
