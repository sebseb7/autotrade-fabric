[![Build](https://github.com/sebseb7/autotrade-fabric/actions/workflows/build.yml/badge.svg)](https://github.com/sebseb7/autotrade-fabric/actions/workflows/build.yml)

# AutoTrade-fabric

Allows you to AFK trade with villagers.

Player movement is not part of this mod. You have to move between villagers and input and output containers using minecart, water stream or other methods.

Default keybind for options GUI: Right-Shift+T

# Supported Version:

- Minecraft 1.20.0-4
- Minecraft 1.20.6 (separate Fabric build)

## Minecraft 1.20.6

Use JDK 21 and run `./gradlew -p 1.20.6 build` from the repository root.
The remapped mod is in `1.20.6/build/libs/`. The root build still targets 1.20.1.

Install the 1.20.6 jar and MaLiLib 0.19.2 for Fabric on the client.
Open the settings with Right Shift + T. Automatic trading is off by default.

As in v0.0.10, you can select items using frames with items named `buy` or `sell`.
To select containers using glass, enable `selectUsingGlassBlock` and place red
stained glass above the input and blue above the output. The default offset is
three blocks. Negative offsets put the markers below the containers.

For void trading, set `voidTradingDelay` to a positive number of client ticks.
With `delayAfterTeleport` enabled, the timer starts once the client stops tracking
the trader. This does not guarantee that the server has unloaded the chunk.

# Requires:

- malilib 

# Known Issues:

- itemscroller trade favorites break trading

# Demo World Download

- https://github.com/sebseb7/autotrade-fabric/releases/download/v0.0.2/AutoTradeDemo_WDL.zip
- Setup required for the Demo World Download:

![image](https://github.com/sebseb7/autotrade-fabric/assets/677956/486c76e0-6c17-4cd9-8ca4-c0eaab71e7cc)

# Demo Video

https://youtu.be/ZbxkZqb-VsU

# Void Trading

For void trading support see: https://github.com/sebseb7/autotrade-fabric/issues/1
