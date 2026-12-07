package com.dreu.worldgenmixins.mixin.dldungeons;

import jaredbgreat.dldungeons.GenerationHandler;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

@SuppressWarnings("unused")
@Mixin(value = GenerationHandler.class, remap = false)
public abstract class GenerationHandlerMixin {
  @Shadow private static int factor;

  @Inject(method = "isDungeonCenter", at = @At("HEAD"), cancellable = true)
  private void checkGridFirst(World world, long seed, int chunkX, int chunkZ, int dim, CallbackInfoReturnable<Boolean> cir) {
    Random random = new Random(seed + (long) dim + 2027L * (long) (chunkX / factor) + 1987L * (long) (chunkZ / factor));
    if ((chunkX + random.nextInt()) % factor != 0 || (chunkZ + random.nextInt()) % factor != 0) cir.setReturnValue(false);
  }
}
