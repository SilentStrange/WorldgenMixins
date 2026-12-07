package com.dreu.worldgenmixins.mixin.mazes;

import ivorius.reccomplex.world.gen.feature.structure.generic.maze.rules.saved.MazeRuleConnect;
import ivorius.reccomplex.world.gen.feature.structure.generic.maze.rules.saved.MazeRuleConnectAll;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Collection;
import java.util.Collections;

@SuppressWarnings({"unused", "rawtypes"})
@Mixin(value = {MazeRuleConnect.class, MazeRuleConnectAll.class}, remap = false)
public abstract class MazeRuleConnectMixin {
  @Redirect(
      method = "build",
      at = @At(
          value = "INVOKE",
          target = "Livorius/reccomplex/world/gen/feature/structure/generic/maze/rules/ReachabilityStrategy;compileAbilities(Ljava/util/Collection;)Ljava/util/Collection;"
      )
  )
  private Collection skipAbilities(Collection components) {
    return Collections.emptyList();
  }
}
