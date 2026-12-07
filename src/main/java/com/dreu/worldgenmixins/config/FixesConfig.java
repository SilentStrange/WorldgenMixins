package com.dreu.worldgenmixins.config;

import com.dreu.worldgenmixins.coremod.FixModule;
import net.minecraft.launchwrapper.Launch;
import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.Configuration;

import java.io.File;
import java.util.EnumMap;
import java.util.Map;

public class FixesConfig {
  private static final Map<FixModule, Boolean> ENABLED = new EnumMap<>(FixModule.class);
  private static boolean loaded;

  public static void load() {
    if (loaded) return;
    loaded = true;
    File dir = Launch.minecraftHome != null ? new File(Launch.minecraftHome, "config") : new File("config");
    Configuration config = new Configuration(new File(dir, "worldgen_mixins.cfg"));
    ConfigCategory general = config.hasCategory("general") ? config.getCategory("general") : null;
    for (FixModule module : FixModule.values())
      ENABLED.put(module, general == null || !general.containsKey(module.id) || general.get(module.id).getBoolean(true));
  }

  public static boolean isEnabled(FixModule module) {
    load();
    return ENABLED.getOrDefault(module, false);
  }
}
