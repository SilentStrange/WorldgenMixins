package com.dreu.worldgenmixins.mixin.bettercaves;

import com.dreu.worldgenmixins.util.NoiseTupleView;
import com.yungnickyoung.minecraft.bettercaves.noise.NoiseTuple;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;
import java.util.List;

@SuppressWarnings("unused")
@Mixin(value = NoiseTuple.class, remap = false)
public abstract class NoiseTupleMixin {
  @Shadow
  private List<Double> noiseValues;
  @Shadow
  private int length;

  @Unique
  private double[] values;

  @Inject(method = "<init>", at = @At("RETURN"))
  private void onInit(double[] vals, CallbackInfo ci) {
    values = new double[Math.max(4, length)];
    for (int i = 0; i < length; i++)
      values[i] = noiseValues.get(i);
    noiseValues.clear();
  }

  @Overwrite
  public void put(double val) {
    if (length == values.length) values = Arrays.copyOf(values, length * 2);
    values[length++] = val;
  }

  @Overwrite
  public double get(int index) throws IndexOutOfBoundsException {
    if (index >= 0 && index < length) return values[index];
    throw new IndexOutOfBoundsException("No corresponding noise value in Noise Tuple for index: " + index);
  }

  @Overwrite
  public void set(int index, double newValue) throws IndexOutOfBoundsException {
    if (index >= 0 && index < length) {
      values[index] = newValue;
      return;
    }
    throw new IndexOutOfBoundsException("No corresponding noise value in Noise Tuple for index: " + index);
  }

  @Overwrite
  public NoiseTuple times(float magnitude) {
    NoiseTuple result = new NoiseTuple();
    NoiseTupleMixin mixin = (NoiseTupleMixin) (Object) result;
    if (mixin.values.length < length) mixin.values = new double[length];
    for (int i = 0; i < length; i++)
      mixin.values[i] = values[i] * (double) magnitude;
    mixin.length = length;
    return result;
  }

  @Overwrite
  public NoiseTuple plus(NoiseTuple other) {
    NoiseTuple result = new NoiseTuple();
    NoiseTupleMixin mixin = (NoiseTupleMixin) (Object) result;
    if (mixin.values.length < length) mixin.values = new double[length];
    for (int i = 0; i < length; i++)
      mixin.values[i] = values[i] + other.get(i);
    mixin.length = length;
    return result;
  }

  @Overwrite
  public List<Double> getNoiseValues() {
    return new NoiseTupleView((NoiseTuple) (Object) this);
  }

  @Overwrite
  public int size() {
    return length;
  }
}
