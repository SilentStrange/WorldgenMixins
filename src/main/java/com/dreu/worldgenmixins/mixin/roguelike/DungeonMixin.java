package com.dreu.worldgenmixins.mixin.roguelike;

import com.dreu.worldgenmixins.util.StructureSearchLimit;
import greymerk.roguelike.config.RogueConfig;
import greymerk.roguelike.dungeon.Dungeon;
import greymerk.roguelike.worldgen.Coord;
import greymerk.roguelike.worldgen.VanillaStructure;
import greymerk.roguelike.worldgen.WorldEditor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@SuppressWarnings("unused")
@Mixin(value = Dungeon.class, remap = false)
public abstract class DungeonMixin {
  @Redirect(
      method = "hasStructureTooCloseBy",
      at = @At(
          value = "INVOKE",
          target = "Lgreymerk/roguelike/worldgen/WorldEditor;findNearestStructure(Lgreymerk/roguelike/worldgen/VanillaStructure;Lgreymerk/roguelike/worldgen/Coord;)Lgreymerk/roguelike/worldgen/Coord;"
      )
  )
  private Coord searchWithinLimit(WorldEditor editor, VanillaStructure structure, Coord coord) {
    StructureSearchLimit.BLOCKS.swap(RogueConfig.SPAWN_MINIMUM_DISTANCE_FROM_VANILLA_STRUCTURES.getInt());
    try {
      return editor.findNearestStructure(structure, coord);
    } finally {
      StructureSearchLimit.BLOCKS.take();
    }
  }
}
