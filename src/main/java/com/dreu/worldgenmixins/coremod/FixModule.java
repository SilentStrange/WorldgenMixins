package com.dreu.worldgenmixins.coremod;

import com.dreu.worldgenmixins.config.FixesConfig;

public enum FixModule {
  BETTER_CAVES_NOISE("bettercaves_noise", "bettercaves", "bettercaves"),
  BETTER_MINESHAFTS_SPAWN_CHECK("bettermineshafts_spawn_check", "bettermineshafts", "bettermineshafts"),
  QUARK_STONE_CLUSTERS("quark_stone_clusters", "quark", "quark"),
  DOOMLIKE_DUNGEON_CENTERS("doomlike_dungeon_centers", "dldungeonsjbg", "dldungeons"),
  DOOMLIKE_MISSING_THEME("doomlike_missing_theme", "dldungeonsjbg", "dlthemes"),
  RECURRENT_COMPLEX_MAZES("recurrent_complex_mazes", "reccomplex", "mazes"),
  RECURRENT_COMPLEX_CLOUDS("recurrent_complex_clouds", "reccomplex", "rcclouds"),
  RECURRENT_COMPLEX_RUINS("recurrent_complex_ruins", "reccomplex", "rcruins"),
  RECURRENT_COMPLEX_TEMPLATE_CACHE("recurrent_complex_template_cache", "reccomplex", "rctemplates"),
  CHUNK_RENDER("chunk_render", "minecraft", "render"),
  PENDING_TICK_LOOKUP("pending_tick_lookup", "minecraft", "worldserver"),
  ROGUELIKE_STRUCTURE_DISTANCE("roguelike_structure_distance", "roguelike", "roguelike", true);

  public final String id;
  public final String modId;
  public final String mixinConfig;
  public final String vanillaConfig;

  FixModule(String id, String modId, String mixinPackage) {
    this(id, modId, mixinPackage, false);
  }

  FixModule(String id, String modId, String mixinPackage, boolean vanillaPart) {
    this.id = id;
    this.modId = modId;
    this.mixinConfig = "mixins.worldgen_mixins." + mixinPackage + ".json";
    this.vanillaConfig = vanillaPart ? "mixins.worldgen_mixins." + mixinPackage + "_vanilla.json" : null;
  }

  public boolean vanilla() {
    return modId.equals("minecraft");
  }

  public boolean enabled() {
    return FixesConfig.isEnabled(this);
  }
}
