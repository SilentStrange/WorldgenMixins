package com.dreu.worldgenmixins.config;

import net.minecraftforge.common.config.Config;

import static com.dreu.worldgenmixins.WorldgenMixins.MODID;

@SuppressWarnings("unused")
@Config(modid = MODID, name = MODID)
public class WorldgenMixinsConfig {
  @Config.Comment("Improves memory use and performance of Better Caves generation. Caves generate the same")
  @Config.RequiresMcRestart
  public static boolean bettercaves_noise = true;

  @Config.Comment("Improves Mineshaft generation by skipping hundreds of Chunk biome checks that get ignored anyways. Mineshafts generate the same")
  @Config.RequiresMcRestart
  public static boolean bettermineshafts_spawn_check = true;

  @Config.Comment("Improves cluster generation performance by only checking blocks within the sphere radius of center, rather than the entire oversized cube that was being checked. Clusters generate the same. Improves underground biome generation performance by only checking blocks within the biome's radius. Biomes generate the same")
  @Config.RequiresMcRestart
  public static boolean quark_stone_clusters = true;

  @Config.Comment("Improves Doomlike Dungeon generation by checking the Dungeon layout first and skipping most of the Chunk Biome checks. Dungeons generate the same")
  @Config.RequiresMcRestart
  public static boolean doomlike_dungeon_centers = true;

  @Config.Comment("Prevents Doomlike Dungeons from erroring when attempting to spawn dungeons with no Theme, this stopped other Dungeons from generating in that chunk")
  @Config.RequiresMcRestart
  public static boolean doomlike_missing_theme = true;

  @Config.Comment("Overhauls Recurrent Complex Maze generation to greatly improve performance and generation consistency. Structures generate in the same position, but maze layout will change")
  @Config.RequiresMcRestart
  public static boolean recurrent_complex_mazes = true;

  @Config.Comment("Greatly improves performance of terrain blending beneath Recurrent Complex Structures by only iterating over blocks in the cloud once")
  @Config.RequiresMcRestart
  public static boolean recurrent_complex_clouds = true;

  @Config.Comment("Improves the performance of Recurrent Complex Structure Ruin process by iterating over all blocks once with a single flood fill")
  @Config.RequiresMcRestart
  public static boolean recurrent_complex_ruins = true;

  @Config.Comment("Improves performance of Recurrent Complex Structure generation by caching them as seen, this trades increased RAM usage for performance, up to 220MB if all structures have been seen in a single session")
  @Config.RequiresMcRestart
  public static boolean recurrent_complex_template_cache = true;

  @Config.Comment("Fixes render issue that can cause loaded chunks to never render, or render inconsistently. Most noticeable at very high Render Distances or after long play sessions")
  @Config.RequiresMcRestart
  public static boolean chunk_render = true;

  @Config.Comment("Stops Minecraft from checking every Pending Tick in the world each time a chunk saves or unloads. Now only Pending Ticks within the unloaded chunk are checked")
  @Config.RequiresMcRestart
  public static boolean pending_tick_lookup = true;

  @Config.Comment("Improves Roguelike Dungeon performance by only searching the configured distance for vanilla structures that could prevent generation. previously Roguelike Dungeons would continue searching far beyond the configured limit, often stalling the server")
  @Config.RequiresMcRestart
  public static boolean roguelike_structure_distance = true;
}
