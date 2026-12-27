# Port to NeoForge 1.21.1

Ported from the 1.20.1 Forge version (1.4.13) on 2026-12-27.

## Building
Run `./gradlew build` with Java 21. The jar ends up in `build/libs`.

## What changed
- Build moved to ModDevGradle, based on the NeoForge 1.21.1 MDK.
- Networking uses payloads, and saved items use data components and registry-aware saving.
- Data folders renamed for 1.21 (`loot_table`, `structure`, `neoforge/biome_modifier`), and loot enchantments use tags.
- Mob gear enchanting keeps the 1.20.1 odds and levels. Vanilla changed how this works.
- The client no longer touches the server's human data in singleplayer. With 1.21's per-side registries that crashed the game.
- Farmer's Delight, Immersive Armors, Villager Names, Traveler's Backpack and Dungeons Mobs are looked up at runtime, so none of them is needed to build. Curios is a compile-only dependency.
- Farmer's Delight chest loot only loads when that mod is installed, which removes the log errors.

## Removed
- `new_datapacks/farmers/data/hostile_humans/structures/java` and `.../resources`: a copy of the Create Crafts & Additions source that had ended up in this mod.
- `worldgen/configured_structure_feature`: unused since 1.19.
- Empty classes and event handlers that did nothing.

## Kept as it was
- `BeardifierMix`, `ChestBlockEnityMixin` and `LookForChestGoal` are ported but still not enabled, same as on 1.20.1.
- `new_datapacks` is converted but still not loaded by any code, same as on 1.20.1.
- Some add-on packs contain `desert_house3.nbt` or `desert_house4.nbt`. The game looks for `desert_house_3` and `desert_house_4`, so those files are never used.
