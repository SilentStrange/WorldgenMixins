package com.dreu.worldgenmixins.mixin.rcclouds;

import com.dreu.worldgenmixins.util.SplitMix;
import gnu.trove.map.TObjectDoubleMap;
import gnu.trove.map.hash.TObjectDoubleHashMap;
import it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import ivorius.ivtoolkit.blocks.IvBlockCollection;
import ivorius.ivtoolkit.blocks.IvMutableBlockPos;
import ivorius.ivtoolkit.tools.IvWorldData;
import ivorius.ivtoolkit.world.chunk.gen.StructureBoundingBoxes;
import ivorius.reccomplex.world.gen.feature.structure.Environment;
import ivorius.reccomplex.world.gen.feature.structure.context.StructurePrepareContext;
import ivorius.reccomplex.world.gen.feature.structure.generic.transformers.TransformerAbstractCloud;
import ivorius.reccomplex.world.gen.feature.structure.generic.transformers.TransformerMulti;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.IdentityHashMap;
import java.util.Map;

@SuppressWarnings("unused")
@Mixin(value = TransformerAbstractCloud.class, remap = false)
public abstract class TransformerAbstractCloudMixin<S extends TransformerAbstractCloud.InstanceData> {
  @Unique
  private static final int OFFSET = 1 << 20;

  @Shadow
  public abstract double cloudExpansionDistance();

  @Shadow
  public abstract double cloudExpansionRandomization();

  @Shadow
  protected abstract double cloudExpansionDistance(EnumFacing side);

  @Shadow
  public abstract boolean matches(S instanceData, IBlockState state);

  @Shadow
  public abstract boolean canPenetrate(Environment environment, IvWorldData worldData, BlockPos pos, double density, TransformerMulti transformer, TransformerMulti.InstanceData transformerData);

  @Overwrite
  public TObjectDoubleMap<BlockPos> buildCloud(S instanceData, IvWorldData worldData, StructurePrepareContext context, TransformerMulti transformer, TransformerMulti.InstanceData transformerData) {
    IvBlockCollection blocks = worldData.blockCollection;
    int[] size = {blocks.width, blocks.height, blocks.length};
    BlockPos lower = StructureBoundingBoxes.min(context.boundingBox);
    BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(), world = new BlockPos.MutableBlockPos();
    long seed = context.random.nextLong();
    double chaos = cloudExpansionRandomization() / 100, distance = cloudExpansionDistance();
    double[] falloffs = new double[6];
    for (EnumFacing side : EnumFacing.values())
      if (distance > 1e-6 && cloudExpansionDistance(side) > 1e-6) falloffs[side.getIndex()] = 1 / cloudExpansionDistance(side) / distance;
    Long2DoubleOpenHashMap cloud = new Long2DoubleOpenHashMap();
    LongOpenHashSet blocked = new LongOpenHashSet();
    LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
    Map<IBlockState, Boolean> seeds = new IdentityHashMap<>();
    for (int z = 0; z < size[2]; z++)
      for (int y = 0; y < size[1]; y++)
        for (int x = 0; x < size[0]; x++) {
          if (!seeds.computeIfAbsent(blocks.getBlockState(pos.setPos(x, y, z)), state -> matches(instanceData, state))) continue;
          IvMutableBlockPos.add(context.transform.applyOn(pos, world, size), lower);
          if (!canPenetrate(context.environment, worldData, world, 1, transformer, transformerData)) continue;
          cloud.put(key(x, y, z), 1);
          queue.enqueue(key(x, y, z));
        }
    while (!queue.isEmpty()) {
      long key = queue.dequeueLong();
      double density = cloud.get(key);
      int x = (int) (key >>> 42) - OFFSET, y = (int) (key >>> 21 & 0x1FFFFF) - OFFSET, z = (int) (key & 0x1FFFFF) - OFFSET;
      for (EnumFacing side : EnumFacing.values()) {
        if (falloffs[side.getIndex()] == 0) continue;
        pos.setPos(x + side.getFrontOffsetX(), y + side.getFrontOffsetY(), z + side.getFrontOffsetZ());
        long next = key(pos.getX(), pos.getY(), pos.getZ());
        double sideDensity = density - falloffs[side.getIndex()] * (1 + chaos * noise(seed, pos.getX(), pos.getY(), pos.getZ()));
        if (sideDensity <= 1e-5 || cloud.get(next) >= sideDensity - 1e-5 || blocked.contains(next)) continue;
        if (!cloud.containsKey(next)) {
          IvMutableBlockPos.add(context.transform.applyOn(pos, world, size), lower);
          if (!canPenetrate(context.environment, worldData, world, sideDensity, transformer, transformerData)) {
            blocked.add(next);
            continue;
          }
        }
        cloud.put(next, sideDensity);
        queue.enqueue(next);
      }
    }
    TObjectDoubleMap<BlockPos> result = new TObjectDoubleHashMap<>(cloud.size());
    cloud.long2DoubleEntrySet().forEach(entry -> result.put(new BlockPos((int) (entry.getLongKey() >>> 42) - OFFSET, (int) (entry.getLongKey() >>> 21 & 0x1FFFFF) - OFFSET, (int) (entry.getLongKey() & 0x1FFFFF) - OFFSET), entry.getDoubleValue()));
    return result;
  }

  @Unique
  private static long key(int x, int y, int z) {
    return (long) (x + OFFSET) << 42 | (long) (y + OFFSET) << 21 | z + OFFSET;
  }

  @Unique
  private static double noise(long seed, int x, int y, int z) {
    double fx = Math.floorMod(x, 4) / 4.0, fy = Math.floorMod(y, 4) / 4.0, fz = Math.floorMod(z, 4) / 4.0, sum = 0;
    for (int corner = 0; corner < 8; corner++) {
      int i = corner & 1, j = corner >> 1 & 1, k = corner >> 2;
      long hash = SplitMix.mix(seed + (Math.floorDiv(x, 4) + i) * 0x9E3779B97F4A7C15L + (Math.floorDiv(y, 4) + j) * 0xC2B2AE3D27D4EB4FL + (Math.floorDiv(z, 4) + k) * 0x165667B19E3779F9L);
      sum += ((hash & 0xFFFFF) - (hash >>> 44 & 0xFFFFF)) / (double) 0x100000 * (i == 0 ? 1 - fx : fx) * (j == 0 ? 1 - fy : fy) * (k == 0 ? 1 - fz : fz);
    }
    return sum;
  }
}
