package com.dreu.worldgenmixins;

import net.minecraftforge.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = WorldgenMixins.MODID, name = WorldgenMixins.NAME, version = WorldgenMixins.VERSION, acceptedMinecraftVersions = "[1.12.2]", acceptableRemoteVersions = "*", dependencies = "required-after:fermiumbooter")
public class WorldgenMixins {
  public static final String MODID = "worldgen_mixins";
  public static final String NAME = "Worldgen Mixins";
  public static final String VERSION = "1.0.4";
  public static final Logger LOGGER = LogManager.getLogger(NAME);
}
