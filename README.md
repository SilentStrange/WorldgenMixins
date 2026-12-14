# Worldgen Mixins

This is a Minecraft mod specifically designed to improve World Generation in RLCraft 2.9.3. But It can also be used Standalone with optional and automatic compatibility for the mods with improvements

Requires FermiumBooter

### Better Caves
- Improves memory use and performance of Better Caves generation. Caves generate the same

### Better Mineshafts
- Improves Mineshaft generation by skipping hundreds of Chunk biome checks that get ignored anyways. Mineshafts generate the same

### Doomlike Dungeons
- Improves Doomlike Dungeon generation by checking the Dungeon layout first and skipping most of the Chunk Biome checks. Dungeons generate the same
- Prevents Doomlike Dungeons from erroring when attempting to spawn dungeons with no Theme, this stopped other Dungeons from generating in that chunk

### Phosphor
- Fixes a startup crash when Phosphor is used with FermiumBooter, which includes RLCraft. Safe to use alongside Phosphor Crash Fix

### Quark
- Improves cluster generation performance by only checking blocks within the sphere radius of center, rather than the entire oversized cube that was being checked. Clusters generate the same
- Improves underground biome generation performance by only checking blocks within the biome's radius. Biomes generate the same

### Recurrent Complex
- Overhauls Recurrent Complex Maze generation to greatly improve performance and generation consistency. Structures generate in the same position, but maze layout will change
- Greatly improves performance of terrain blending beneath Recurrent Complex Structures by only iterating over blocks in the cloud once
- Improves the performance of Recurrent Complex Structure Ruin process by iterating over all blocks once with a single flood fill
- Improves performance of Recurrent Complex Structure generation by caching them as seen, this trades increased RAM usage for performance, up to 220MB if all structures have been seen in a single session

### Roguelike Dungeons
- Improves Roguelike Dungeon performance by only searching the configured distance for vanilla structures that could prevent generation. previously Roguelike Dungeons would continue searching far beyond the configured limit, often stalling the server

### Minecraft
- Fixes render issue that can cause loaded chunks to never render, or render inconsistently. Most noticeable at very high Render Distances or after long play sessions
- Stops Minecraft from checking every Pending Tick in the world each time a chunk saves or unloads. Now only Pending Ticks within the unloaded chunk are checked
