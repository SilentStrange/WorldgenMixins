package com.dreu.worldgenmixins.coremod;

import com.dreu.worldgenmixins.config.FixesConfig;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.mixin.Mixins;

import javax.annotation.Nullable;
import java.util.Map;

@IFMLLoadingPlugin.Name("WorldgenMixins")
@IFMLLoadingPlugin.MCVersion("1.12.2")
@IFMLLoadingPlugin.SortingIndex(1001)
public class WorldgenMixinsPlugin implements IFMLLoadingPlugin {
  public static final Logger LOGGER = LogManager.getLogger("Worldgen Mixins");

  public WorldgenMixinsPlugin() {
    MixinBootstrap.init();
    FixesConfig.load();
    Mixins.addConfiguration("mixins.worldgen_mixins.init.json");
    for (FixModule module : FixModule.values()) {
      if (!module.enabled() || (!module.vanilla() && module.vanillaConfig == null)) continue;
      LOGGER.info("Worldgen Mixins Early Loading: {}", module.id);
      Mixins.addConfiguration(module.vanilla() ? module.mixinConfig : module.vanillaConfig);
    }
  }

  @Override
  public String[] getASMTransformerClass() {
    return new String[]{"com.dreu.worldgenmixins.coremod.PhosphorSliceTransformer"};
  }

  @Override
  public String getModContainerClass() {
    return null;
  }

  @Nullable
  @Override
  public String getSetupClass() {
    return null;
  }

  @Override
  public void injectData(Map<String, Object> data) {}

  @Override
  public String getAccessTransformerClass() {
    return null;
  }
}
