package com.dreu.worldgenmixins.mixin.rctemplates;

import ivorius.ivtoolkit.tools.IvWorldData;
import ivorius.reccomplex.RecurrentComplex;
import ivorius.reccomplex.world.gen.feature.structure.generic.GenericStructure;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
@Mixin(value = GenericStructure.class, remap = false)
public abstract class GenericStructureMixin {
  @Shadow
  public NBTTagCompound worldDataCompound;

  @Unique
  private IvWorldData decoded;
  @Unique
  private NBTTagCompound decodedFrom;

  @Overwrite
  public IvWorldData constructWorldData() {
    IvWorldData data = decoded;
    NBTTagCompound compound = worldDataCompound;
    if (data == null || decodedFrom != compound) {
      data = new IvWorldData(compound, RecurrentComplex.specialRegistry.itemHidingMode());
      decoded = data;
      decodedFrom = compound;
    }
    return new IvWorldData(data.blockCollection.copy(), copy(data.tileEntities), copy(data.entities));
  }

  @Unique
  private static List<NBTTagCompound> copy(List<NBTTagCompound> tags) {
    List<NBTTagCompound> copies = new ArrayList<>(tags.size());
    for (NBTTagCompound tag : tags) copies.add(tag.copy());
    return copies;
  }
}
