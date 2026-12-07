package com.dreu.worldgenmixins.mixin.bettercaves;

import com.yungnickyoung.minecraft.bettercaves.noise.NoiseColumn;
import com.yungnickyoung.minecraft.bettercaves.noise.NoiseTuple;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.HashMap;
import java.util.Map;

@SuppressWarnings("unused")
@Mixin(value = NoiseColumn.class, remap = false)
public abstract class NoiseColumnMixin {
  @Shadow
  private Map<Integer, NoiseTuple> columnValues;
  @Shadow
  private int min;
  @Shadow
  private int max;

  @Unique
  private final NoiseTuple[] tuples = new NoiseTuple[256];

  @Overwrite
  public void put(int y, NoiseTuple tuple) {
    if (y >= 0 && y < 256) tuples[y] = tuple;
    else columnValues.put(y, tuple);
    if (y < min) min = y;
    if (y > max) max = y;
  }

  @Overwrite
  public NoiseTuple get(int y) throws IndexOutOfBoundsException {
    if (y < min || y > max) throw new IndexOutOfBoundsException("No corresponding noise value in NoiseColumn for y-value: " + y);
    return y >= 0 && y < 256 ? tuples[y] : columnValues.get(y);
  }

  @Overwrite
  public Map<Integer, NoiseTuple> getColumnValues() {
    Map<Integer, NoiseTuple> values = new HashMap<>(columnValues);
    for (int y = 0; y < 256; y++)
      if (tuples[y] != null) values.put(y, tuples[y]);
    return values;
  }
}
