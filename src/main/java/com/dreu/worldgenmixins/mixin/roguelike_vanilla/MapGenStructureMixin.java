package com.dreu.worldgenmixins.mixin.roguelike_vanilla;

import com.dreu.worldgenmixins.util.StructureSearchLimit;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.MapGenStructure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@SuppressWarnings("unused")
@Mixin(value = MapGenStructure.class, remap = false)
public abstract class MapGenStructureMixin {
  @ModifyVariable(method = "func_191069_a", at = @At("HEAD"), index = 7, argsOnly = true)
  private static int searchWithinLimit(int rings, World world, MapGenStructure structure, BlockPos pos, int spacing, int separation, int salt, boolean triangular, int originalRings, boolean findUnexplored) {
    Integer limit = StructureSearchLimit.BLOCKS.get();
    if (limit == null || findUnexplored) return rings;
    return Math.min(rings, limit <= 8 ? 0 : (limit - 8 + 16 * spacing - 1) / (16 * spacing));
  }
}
