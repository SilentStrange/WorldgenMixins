package com.dreu.worldgenmixins.mixin.quark;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import vazkii.quark.world.feature.RevampStoneGen;
import vazkii.quark.world.world.MultiChunkFeatureGenerator;
import vazkii.quark.world.world.StoneInfoBasedGenerator;

import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Supplier;

@SuppressWarnings("unused")
@Mixin(value = StoneInfoBasedGenerator.class, remap = false, priority = 1001)
public abstract class StoneInfoBasedGeneratorMixin extends MultiChunkFeatureGenerator {
  @Shadow
  @Final
  public Supplier<RevampStoneGen.StoneInfo> infoSupplier;

  @Redirect(
      method = "generateChunkPart",
      at = @At(
          value = "INVOKE",
          target = "Lvazkii/quark/world/world/StoneInfoBasedGenerator;forEachChunkBlock(IIIILjava/util/function/Consumer;)V"
      )
  )
  private void insideCluster(StoneInfoBasedGenerator generator, int chunkX, int chunkZ, int minY, int maxY, Consumer<BlockPos> func, BlockPos src, Random random, int partX, int partZ, World world) {
    int size = infoSupplier.get().clusterSize;
    double limit = (double) (size * size);
    forEachChunkBlock(chunkX, chunkZ, Math.max(minY, src.getY() - size), Math.min(maxY, src.getY() + size + 1), pos -> {
      if (pos.distanceSq(src) < limit) func.accept(pos);
    });
  }
}
