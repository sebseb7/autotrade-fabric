[![Build](https://github.com/sebseb7/autotrade-fabric/actions/workflows/build.yml/badge.svg)](https://github.com/sebseb7/autotrade-fabric/actions/workflows/build.yml)

# AutoTrade (Fabric)

Client-side Fabric mod for AFK trading with villagers and wandering traders.

Questions or feedback? Visit [GitHub Discussions](https://github.com/sebseb7/autotrade-fabric/discussions).

## Table of Contents
1. [Features](#features)
2. [Requirements & Supported Versions](#requirements--supported-versions)
3. [Quick Start & Controls](#quick-start--controls)
4. [Configuration Highlights](#configuration-highlights)
5. [Building from Source](#building-from-source)
6. [Known Issues](#known-issues)
7. [Example Trading Hall Setup](#example-trading-hall-setup)
8. [Void Trading & World Download](#void-trading--world-download)

---

## Features

- **Automated villager & wandering trader trading**: Automatically sells configured items for emeralds and/or buys configured items with emeralds whenever you come within range of a trader, then refills from an input container and deposits into an output container.
  - Player movement is intentionally **not** handled by the mod — move between containers and villagers using a water stream, minecart track, or other vanilla mechanism.
  - Manually right-clicking a villager or wandering trader disables AutoTrade so it won't interfere while you inspect trades.
- **In-screen quick controls**:
  - **Villager / Trader screen**: Buttons to open settings, set the currently selected offer as your buy/sell item (with price limit), toggle AutoTrade, and start the librarian **Roll** helper.
  - **Chest / Shulker Box screen**: Buttons to assign the opened container as your input or output container, open settings, or toggle AutoTrade.
  - **Inventory screen**: Quick buttons to open settings and toggle AutoTrade.
- **Exact enchantment matching**: Trade item specs support `#enchantment=level` suffixes (e.g., `minecraft:enchanted_book#minecraft:mending=1`). Selecting an enchanted item via the merchant button, hotkey, or item frame stores its exact enchantments; a plain item ID matches any variant of that item.
- **Librarian trade roller**: Choose target `(enchantment, level)` pairs in the **Enchantments** tab of the config GUI, then click **Roll** on a librarian's trade screen to automatically break and re-place a lectern above you until a matching book appears (requires an axe in the main hand and at least 3 lecterns in the offhand; left- or right-click to stop).
- **Item-frame selectors**:
  - Place a nametagged item named `buy` or `sell` in a nearby item frame (`selectUsingItemFrame`) to switch items automatically as you pass by.
  - Mount an item frame on a chest, barrel, or shulker box holding a chest/trapped chest item named `input` or `output` (`selectByNameTag`) to bind containers automatically.
- **Time-triggered commands** (`timeCommands`): Schedule chat messages or `/commands` at specific in-game day ticks (`tick:command`, e.g., `0:/say dawn`) while AutoTrade is enabled.
- **Visual highlights**: Client-side wireframe boxes highlight the active/last-traded villager and recently accessed input (red) and output (blue) containers.
- **Void trading support**: Configurable tick delay (`voidTradingDelay` and `delayAfterTeleport`) for chunk-unload void trading setups.

---

## Requirements & Supported Versions

### Dependencies
- **Fabric Loader**
- **Fabric API**
- **MaLiLib**
- **Mod Menu** *(optional — adds a settings button in the Mods list if you don't use the keybind)*: https://modrinth.com/mod/modmenu

### Supported Minecraft Versions

All Fabric targets below are built from this repository using [Stonecutter](https://stonecutter.kikugie.dev/) + [Modstitch](https://github.com/modunion/modstitch):

| Minecraft | Gradle Target | Java | MaLiLib | Fabric API |
| :--- | :--- | :---: | :--- | :--- |
| **1.20.6** | `:1.20.6-fabric` | 21 | `>=0.19.2` | `>=0.100.0` |
| **1.21.10** | `:1.21.10-fabric` | 21 | `>=0.26.8` | `>=0.136.0` |
| **1.21.11** | `:1.21.11-fabric` | 21 | `>=0.27.9` | `>=0.140.0` |
| **26.1.2** | `:26.1.2-fabric` | 25 | `>=0.28.8` | `>=0.145.0` |
| **26.2** | `:26.2-fabric` | 25 | `>=0.29.3` | `>=0.153.0` |
| **26.3** | `:26.3-fabric` | 25 | `>=0.30.0` | `>=0.160.6` |
| **26.4.1** | `:26.4.1-fabric` | 25 | `>=0.31.1` | `>=0.169.5` |

Older Minecraft versions (1.19.x–1.20.4) are available on older release tags and branches.

---

## Quick Start & Controls

1. Open the config GUI with **`Right Shift + T`** (or via Mod Menu / the in-inventory **Autotrade Settings...** button).
2. Configure your **buy/sell items** and **input/output containers** using any of:
   - The buttons injected on villager, chest, and shulker screens
   - The hotkeys in the **Hotkeys** tab (`setSellItem`, `setBuyItem`, `setInputContainer`, `setOutputContainer`)
   - Nearby nametagged item frames (`buy`, `sell`, `input`, `output`)
   - Manual entries in the **Generic** tab
3. Enable trading via the `enabled` option, the `toggleTrading` hotkey, or the **Enable Autotrade** button.

---

## Configuration Highlights

Key options in the **Generic** tab:

- `enabled` — Master toggle for automatic trading (off by default).
- `enableSell` / `sellItem` / `sellLimit` — Sell an item for emeralds up to the configured max price. If selling is disabled, emeralds are pulled from the input container instead.
- `enableBuy` / `buyItem` / `buyLimit` — Buy an item with emeralds up to the configured max price. If buying is disabled, emeralds are deposited into the output container instead.
- `maxInputStacks` — Number of stacks taken from the input container (and max input/emerald stacks kept).
- `turnHeadBeforeInteract` — Rotates the player's head toward the villager before interacting (useful on servers with strict anti-cheat such as GrimAC).
- `containerCloseDelay` — Ticks to wait before closing a container (useful for triggering trapped chest redstone signals).
- `voidTradingDelay` / `delayAfterTeleport` — Wait ticks for void trading, optionally starting only once the villager entity unloads.
- `interactDistance`, `removeDistance`, `itemFrameRadius`, `containerInteractionRange`, `containerForgetRange`, `visiblePointBuffer` — Fine-grained range and line-of-sight tuning.
- `selectedEnchantments` / **Enchantments** tab — Target enchantments for the librarian roller.
- `timeCommands` — Scheduled `tick:command` entries executed at matching in-game day ticks.

---

## Building from Source

Gradle toolchains handle the required JDKs automatically (Java **21** for 1.20.6 / 1.21.x and Java **25** for 26.x).

Build **all** configured Minecraft versions (recommended before committing):

```bash
./gradlew chiseledBuild
```

If parallel builds run low on memory or hit flaky tasks:

```bash
./gradlew chiseledBuild --max-workers=1
```

Build a **single** target (switch Stonecutter to that target first, or use `chiseledBuild`):

```bash
./gradlew "Set active project to 1.20.6-fabric"
./gradlew :1.20.6-fabric:build
```

Always reset the active Stonecutter target to the VCS version (`26.4.1-fabric`) before committing:

```bash
./gradlew "Reset active project"
```

Remapped output jars are placed in `versions/<target>/build/libs/`.

---

## Known Issues

- Item Scroller's **trade favorites** feature breaks automated trading.

---

## Example Trading Hall Setup

- Shulker unloader/presenter for the **input** container
- Shulker loader/presenter for the **output** container
- Input, output, and villagers connected by a circular water stream to move the player
- Use a daylight sensor to trade only once per in-game day per villager so prices stay low

![Trading hall layout](https://github.com/sebseb7/autotrade-fabric/assets/677956/f48c2d3e-e839-40ee-8d20-c0140eca06d2)

Block the water stream with a daylight-sensor gate so the player makes one pass per day:

<img width="1254" alt="Daylight sensor water stream gate" src="https://github.com/sebseb7/autotrade-fabric/assets/677956/974bc9af-e5aa-40be-b980-c5721434e130">

- On servers where water-stream AFK movement doesn't work (such as 2b2t), use a minecart loop or this [EssentialClient script](https://gist.github.com/sebseb7/6477190dd531d05991741ccb031c0684).

### Demo Video

https://youtu.be/ZbxkZqb-VsU

---

## Void Trading & World Download

Recommended void trading settings:

- `voidTradingDelay`: `50`
- `delayAfterTeleport`: `true`
- Bind input/output containers via `selectByNameTag` (item frame on container with a chest named `input`/`output`), the container GUI buttons, or hotkeys.

Schematics & World Download (from v0.0.10):

- [void_trader_outer_island.litematic](https://github.com/sebseb7/autotrade-fabric/releases/download/v0.0.10/void_trader_outer_island.litematic)
- [void_trader_central_island.litematic](https://github.com/sebseb7/autotrade-fabric/releases/download/v0.0.10/void_trader_central_island.litematic)
- [AutoTradeDemoWDL.zip](https://github.com/sebseb7/autotrade-fabric/releases/download/v0.0.10/AutoTradeDemoWDL.zip)
