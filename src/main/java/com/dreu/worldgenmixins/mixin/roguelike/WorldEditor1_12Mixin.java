package com.dreu.worldgenmixins.mixin.roguelike;

import com.dreu.worldgenmixins.util.StructureSearchLimit;
import com.github.fnar.minecraft.WorldEditor1_12;
import greymerk.roguelike.config.RogueConfig;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.ChunkProviderServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@SuppressWarnings("unused")
@Mixin(value = WorldEditor1_12.class, remap = false)
public abstract class WorldEditor1_12Mixin {
  @Redirect(
      method = "findNearestStructure",
      at = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/world/gen/ChunkProviderServer;func_180513_a(Lnet/minecraft/world/World;Ljava/lang/String;Lnet/minecraft/util/math/BlockPos;Z)Lnet/minecraft/util/math/BlockPos;"
      )
  )
  private BlockPos searchWithinLimit(ChunkProviderServer chunkProvider, World world, String structure, BlockPos pos, boolean findUnexplored) {
    StructureSearchLimit.BLOCKS.set(RogueConfig.SPAWN_MINIMUM_DISTANCE_FROM_VANILLA_STRUCTURES.getInt());
    try {
      return chunkProvider.getNearestStructurePos(world, structure, pos, findUnexplored);
    } finally {
      StructureSearchLimit.BLOCKS.remove();
    }
  }
}
