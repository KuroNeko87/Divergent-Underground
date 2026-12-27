# Divergent Underground

A Minecraft 1.12.2 Forge mod that makes mining change with depth. The deeper you go, the darker and harder the stone gets, and the better the pickaxe you need. Stone and ores drop rocks instead of blocks.

This is a maintained fork of [Cleverpanda's Divergent Underground](https://github.com/cleverpanda/Divergent-Underground), with fixes for the issues reported there and support for more mods.

**[Download the latest version](https://github.com/KuroNeko87/Divergent-Underground/releases/latest)**

## Features

- **Hardness by depth.** Stone and ores come in four hardness levels, from 0 near the surface to 3 at the bottom of the world. Rock with solid rock on every side is one level harder than its depth alone would make it.
- **Rocks instead of blocks.** Stone drops 2 to 4 rocks, and four of them make cobblestone. Granite, diorite and andesite have their own rocks and cobblestone. Sandstone, netherrack and end stone rocks craft back into the same block.
- **Ore rocks.** Metal ores drop an ore rock, ready to smelt, along with rocks of the stone around them.
- **Uncut gems.** Diamonds, emeralds and other mods' gems drop uncut. Craft them together with a chisel to cut them, for a little experience.
- **Fossils.** Found in the stone of the Overworld. They drop bones.
- **Works with resource packs.** Hard blocks use the look of the block they stand in for, only darker.

With the default settings:

| Hardness | Pickaxe needed | Mining time |
|---|---|---|
| 0 | Any | Normal |
| 1 | Stone | 2.5 times longer |
| 2 | Iron | 4 times longer |
| 3 | Diamond | 6 times longer |

An ore that already needs a better pickaxe than its depth asks for still needs that one. Silk Touch gives you the normal block.

## Supported mods

None of these are required.

- **Ores and gems:** Base Metals, Biomes O' Plenty, Dense Metals, Embers Rekindled, Forestry, Geolosys, Ice and Fire, Immersive Engineering, IndustrialCraft 2, Mekanism, Metallurgy 4: Reforged, Ore Stone Variants, Tech Reborn, Thaumcraft, Thermal Foundation, Tinkers' Construct
- **Stones:** Mineralogy, Quark, Underground Biomes
- **Chisel:** hard stone can be chiseled like the normal one

Metallurgy's ores are balanced around its own mining levels instead of depth, and its advancements and tool effects work with the hard versions.

For anything else, add the block to `ExtraHardBlocks` in the config.

## Configuration

The settings are in `config/divergentunderground.cfg`. The most useful ones:

| Option | Default | What it does |
|---|---|---|
| `DoHardnessSlowdown` | `true` | Harder blocks take longer to mine |
| `ReductionHardness0` to `3` | `0`, `1.5`, `3`, `5` | How much slower each level is |
| `DoUncutGemDrops` | `true` | Gems drop uncut |
| `DoRockCompression` | `false` | Stone softens over time once it is exposed, and hardens once it is covered |
| `HardenOres` | `true` | Set to `false` to leave all ores as they are |
| `HardenBlacklist` | empty | Mods or blocks that never get hard versions in the world |
| `ExtraHardBlocks` | empty | More blocks to add hard versions of |
| `MaxVariantOres` | `512` | Limit for mods that add an ore for every type of stone |
| `BalanceMetallurgyOres` | `true` | Balance Metallurgy's ores around its mining levels |

`ExtraHardBlocks` and `MaxVariantOres` must be the same on the server and its clients.

## Good to know

- Hard blocks are placed when a chunk is generated, so a world made without the mod only gets them in new chunks.
- Every hard ore uses a block ID, and Minecraft 1.12.2 has 4096. With many ore mods installed, a block ID extender such as RoughlyEnoughIDs is recommended. When IDs run low, the mod leaves the remaining ores as they are instead of crashing.
- Boulders are in the mod, but do not generate naturally at the moment.

## Building

See [BUILDING.md](BUILDING.md).

## Credits and license

- Original mod by [Cleverpanda](https://github.com/cleverpanda)
- This version is maintained by [KuroNeko87](https://github.com/KuroNeko87), with some help from Claude AI

The original mod is [published](https://www.curseforge.com/minecraft/mc-mods/divergent-underground) with its code under the GNU General Public License version 2, and the code here is under the same license. Its assets, such as textures, are All Rights Reserved by the original author.
