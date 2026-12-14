package com.dreu.worldgenmixins.mixin.quark;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import vazkii.quark.world.world.MultiChunkFeatureGenerator;
import vazkii.quark.world.world.UndergroundBiomeGenerator;

import java.util.Random;
import java.util.function.Consumer;

@SuppressWarnings("unused")
@Mixin(value = UndergroundBiomeGenerator.class, remap = false, priority = 1001)
public abstract class UndergroundBiomeGeneratorMixin extends MultiChunkFeatureGenerator {
  @Redirect(
      method = "apply",
      at = @At(
          value = "INVOKE",
          target = "Lvazkii/quark/world/world/UndergroundBiomeGenerator;forEachChunkBlock(IIIILjava/util/function/Consumer;)V"
      )
  )
  private void insideBiome(UndergroundBiomeGenerator generator, int chunkX, int chunkZ, int minY, int maxY, Consumer<BlockPos> func, World world, BlockPos center, Random random, int partX, int partZ, int radiusX, int radiusY, int radiusZ) {
    int offset = shouldOffset() ? 8 : 0;
    int startX = chunkX * 16 + offset, startZ = chunkZ * 16 + offset;
    int minX = Math.max(startX, center.getX() - radiusX), maxX = Math.min(startX + 15, center.getX() + radiusX);
    int minZ = Math.max(startZ, center.getZ() - radiusZ), maxZ = Math.min(startZ + 15, center.getZ() + radiusZ);
    BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
    for (int x = minX; x <= maxX; x++)
      for (int y = Math.max(1, minY); y < Math.min(255, maxY); y++)
        for (int z = minZ; z <= maxZ; z++)
          func.accept(pos.setPos(x, y, z));
  }
}
