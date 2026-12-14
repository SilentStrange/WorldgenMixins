package com.dreu.worldgenmixins.coremod;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

@SuppressWarnings("unused")
public class PhosphorSliceTransformer implements IClassTransformer {
  @Override
  public byte[] transform(String name, String transformedName, byte[] bytes) {
    if (bytes == null || !name.equals("me.jellysquid.mods.phosphor.mixins.lighting.common.MixinChunk$Vanilla")) return bytes;
    ClassNode phosphorMixin = new ClassNode();
    new ClassReader(bytes).accept(phosphorMixin, 0);
    for (MethodNode method : phosphorMixin.methods) {
      if (method.visibleAnnotations == null) continue;
      for (AnnotationNode annotation : method.visibleAnnotations) {
        int slice = annotation.values == null ? -1 : annotation.values.indexOf("slice");
        if (slice != -1) annotation.values.subList(slice, slice + 2).clear();
      }
    }
    ClassWriter writer = new ClassWriter(0);
    phosphorMixin.accept(writer);
    return writer.toByteArray();
  }
}
