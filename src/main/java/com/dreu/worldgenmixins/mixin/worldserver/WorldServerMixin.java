package com.dreu.worldgenmixins.mixin.worldserver;

import com.dreu.worldgenmixins.util.ChunkIndexedTickSet;
import net.minecraft.world.NextTickListEntry;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

@SuppressWarnings("unused")
@Mixin(value = WorldServer.class, remap = false)
public abstract class WorldServerMixin {
  @Shadow
  @Final
  private Set<NextTickListEntry> field_73064_N;
  @Shadow
  @Final
  @Mutable
  private TreeSet<NextTickListEntry> field_73065_O;
  @Shadow
  @Final
  private List<NextTickListEntry> field_94579_S;

  @Inject(method = "<init>", at = @At("RETURN"))
  private void indexPendingTicks(CallbackInfo ci) {
    if (field_73065_O.isEmpty()) field_73065_O = new ChunkIndexedTickSet();
  }

  @Inject(method = "func_175712_a(Lnet/minecraft/world/gen/structure/StructureBoundingBox;Z)Ljava/util/List;", at = @At("HEAD"), cancellable = true)
  private void findPendingTicks(StructureBoundingBox box, boolean remove, CallbackInfoReturnable<List<NextTickListEntry>> cir) {
    if (!(field_73065_O instanceof ChunkIndexedTickSet) || (long) (box.maxX - box.minX) * (box.maxZ - box.minZ) > 16384L) return;
    ChunkIndexedTickSet ticks = (ChunkIndexedTickSet) field_73065_O;
    List<NextTickListEntry> found = ticks.inBox(box.minX, box.maxX, box.minZ, box.maxZ);
    if (remove)
      for (NextTickListEntry entry : found) {
        field_73064_N.remove(entry);
        ticks.remove(entry);
      }
    Iterator<NextTickListEntry> iterator = field_94579_S.iterator();
    while (iterator.hasNext()) {
      NextTickListEntry entry = iterator.next();
      int x = entry.position.getX();
      int z = entry.position.getZ();
      if (x < box.minX || x >= box.maxX || z < box.minZ || z >= box.maxZ) continue;
      if (remove) iterator.remove();
      found.add(entry);
    }
    cir.setReturnValue(found.isEmpty() ? null : found);
  }
}
