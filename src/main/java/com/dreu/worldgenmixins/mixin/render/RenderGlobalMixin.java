package com.dreu.worldgenmixins.mixin.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

@SuppressWarnings("unused")
@Mixin(value = RenderGlobal.class, remap = false)
public abstract class RenderGlobalMixin {
  @Shadow
  private WorldClient field_72769_h;

  @Redirect(
      method = "func_174970_a",
      at = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/client/renderer/chunk/RenderChunk;func_178569_m()Z"
      )
  )
  private boolean rebuildWhenNeighborsLoaded(RenderChunk renderChunk) {
    if (!renderChunk.needsUpdate()) return false;
    Entity player = Minecraft.getMinecraft().player;
    BlockPos pos = renderChunk.getPosition();
    if (player == null || pos.add(8, 8, 8).distanceSq(new BlockPos(player)) <= 576) return true;
    int chunkX = pos.getX() >> 4;
    int chunkZ = pos.getZ() >> 4;
    return loaded(chunkX - 1, chunkZ) && loaded(chunkX + 1, chunkZ) && loaded(chunkX, chunkZ - 1) && loaded(chunkX, chunkZ + 1);
  }

  @ModifyVariable(method = "func_174967_a", at = @At("HEAD"), argsOnly = true)
  private long minimumChunkUpdateTime(long finishTimeNano) {
    return Math.max(finishTimeNano, System.nanoTime() + 2_000_000L);
  }

  @Unique
  private boolean loaded(int chunkX, int chunkZ) {
    return !field_72769_h.getChunkFromChunkCoords(chunkX, chunkZ).isEmpty();
  }
}
