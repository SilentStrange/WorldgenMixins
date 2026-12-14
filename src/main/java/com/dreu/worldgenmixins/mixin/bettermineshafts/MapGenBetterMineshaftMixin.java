package com.dreu.worldgenmixins.mixin.bettermineshafts;

import com.yungnickyoung.minecraft.bettermineshafts.config.Configuration;
import com.yungnickyoung.minecraft.bettermineshafts.world.MapGenBetterMineshaft;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.structure.MapGenMineshaft;
import net.minecraftforge.common.BiomeDictionary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@SuppressWarnings("unused")
@Mixin(value = MapGenBetterMineshaft.class, remap = false, priority = 999)
public abstract class MapGenBetterMineshaftMixin extends MapGenMineshaft {
  @Overwrite
  protected boolean canSpawnStructureAtCoords(int chunkX, int chunkZ) {
    if (!(rand.nextDouble() < Configuration.mineshaftSpawnRate)) return false;
    Biome biome = world.getBiome(new BlockPos((chunkX << 4) + 8, 64, (chunkZ << 4) + 8));
    return !BiomeDictionary.hasType(biome, BiomeDictionary.Type.OCEAN) && !BiomeDictionary.hasType(biome, BiomeDictionary.Type.BEACH);
  }
}
