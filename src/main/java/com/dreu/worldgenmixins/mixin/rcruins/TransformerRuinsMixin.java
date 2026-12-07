package com.dreu.worldgenmixins.mixin.rcruins;

import ivorius.ivtoolkit.blocks.IvBlockCollection;
import ivorius.ivtoolkit.blocks.IvMutableBlockPos;
import ivorius.ivtoolkit.tools.IvWorldData;
import ivorius.ivtoolkit.world.chunk.gen.StructureBoundingBoxes;
import ivorius.reccomplex.block.BlockGenericSolid;
import ivorius.reccomplex.block.RCBlocks;
import ivorius.reccomplex.world.gen.feature.structure.context.StructurePrepareContext;
import ivorius.reccomplex.world.gen.feature.structure.generic.transformers.RunTransformer;
import ivorius.reccomplex.world.gen.feature.structure.generic.transformers.TransformerRuins;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@SuppressWarnings({"unused", "unchecked"})
@Mixin(value = TransformerRuins.class, remap = false)
public abstract class TransformerRuinsMixin {
  @Shadow
  public boolean gravity;

  @Shadow
  public abstract double getStability(IvWorldData worldData, BlockPos sourcePos);

  @Shadow
  public abstract double getDecay(TransformerRuins.InstanceData instanceData, BlockPos sourcePos, IBlockState state);

  @Overwrite
  public void configureInstanceData(TransformerRuins.InstanceData instanceData, StructurePrepareContext context, IvWorldData worldData, RunTransformer transformer) {
    if (!gravity) return;
    IvBlockCollection blocks = worldData.blockCollection;
    int width = blocks.width, height = blocks.height, length = blocks.length;
    int[] size = {width, height, length};
    BlockPos lower = StructureBoundingBoxes.min(context.boundingBox);
    BlockPos.MutableBlockPos source = new BlockPos.MutableBlockPos(), dest = new BlockPos.MutableBlockPos();
    byte[] standing = new byte[width * height * length];
    for (int z = 0, i = 0; z < length; z++)
      for (int y = 0; y < height; y++)
        for (int x = 0; x < width; x++, i++) {
          IBlockState state = blocks.getBlockState(source.setPos(x, y, z));
          IvMutableBlockPos.add(context.transform.applyOn(source, dest, size), lower);
          if (state.getMaterial() == Material.AIR || transformer.transformer.skipGeneration(transformer.instanceData, context, dest, state, worldData, source)) continue;
          double stability = getStability(worldData, source), decay = getDecay(instanceData, source, state);
          if (!(stability < decay) && stability * stability * stability * stability < decay) instanceData.fallingBlocks.add(source.toImmutable());
          else standing[i] = (byte) (state.getBlock() == RCBlocks.genericSolid && state.getValue(BlockGenericSolid.TYPE) == 0 ? 2 : 1);
        }
    int[] group = new int[standing.length];
    for (int start = 0; start < standing.length; start++) {
      if (standing[start] <= 0) continue;
      boolean floor = false;
      int count = 1;
      group[0] = start;
      standing[start] = (byte) -standing[start];
      for (int head = 0; head < count; head++) {
        int i = group[head], x = i % width, y = i / width % height, z = i / width / height;
        floor |= standing[i] == -2;
        for (int dz = Math.max(z - 1, 0); dz <= Math.min(z + 1, length - 1); dz++)
          for (int dy = Math.max(y - 1, 0); dy <= Math.min(y + 1, height - 1); dy++)
            for (int dx = Math.max(x - 1, 0); dx <= Math.min(x + 1, width - 1); dx++) {
              int next = dx + width * (dy + height * dz);
              if (standing[next] <= 0) continue;
              standing[next] = (byte) -standing[next];
              group[count++] = next;
            }
      }
      if (count < 200 && !floor)
        for (int k = 0; k < count; k++)
          instanceData.fallingBlocks.add(new BlockPos(group[k] % width, group[k] / width % height, group[k] / width / height));
    }
  }
}
