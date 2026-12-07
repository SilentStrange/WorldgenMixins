package com.dreu.worldgenmixins.mixin.render;

import net.minecraft.client.renderer.chunk.RenderChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SuppressWarnings("unused")
@Mixin(value = RenderChunk.class, remap = false)
public abstract class RenderChunkMixin {
  @Shadow
  public abstract void func_178575_a(boolean immediate);

  @Inject(
      method = "func_189562_a",
      at = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/client/renderer/chunk/RenderChunk;func_178585_h()V",
          shift = At.Shift.AFTER
      )
  )
  private void rebuildAtNewPosition(int x, int y, int z, CallbackInfo ci) {
    func_178575_a(false);
  }
}
