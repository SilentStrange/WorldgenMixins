package com.dreu.worldgenmixins.mixin.dlthemes;

import jaredbgreat.dldungeons.builder.Builder;
import jaredbgreat.dldungeons.planner.Dungeon;
import jaredbgreat.dldungeons.planner.mapping.MapMatrix;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@SuppressWarnings("unused")
@Mixin(value = Builder.class, remap = false, priority = 1001)
public abstract class BuilderMixin {
  @Redirect(
      method = "buildDungeonChunk",
      at = @At(
          value = "INVOKE",
          target = "Ljaredbgreat/dldungeons/planner/mapping/MapMatrix;buildInChunk(Ljaredbgreat/dldungeons/planner/Dungeon;II)V"
      )
  )
  private static void skipDungeonsWithoutTheme(MapMatrix map, Dungeon dungeon, int chunkX, int chunkZ) {
    if (map != null) map.buildInChunk(dungeon, chunkX, chunkZ);
  }
}
