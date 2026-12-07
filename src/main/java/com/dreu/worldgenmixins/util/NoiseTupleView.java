package com.dreu.worldgenmixins.util;

import com.yungnickyoung.minecraft.bettercaves.noise.NoiseTuple;

import java.util.AbstractList;

public class NoiseTupleView extends AbstractList<Double> {
  private final NoiseTuple tuple;

  public NoiseTupleView(NoiseTuple tuple) {
    this.tuple = tuple;
  }

  @Override
  public Double get(int index) {
    return tuple.get(index);
  }

  @Override
  public Double set(int index, Double value) {
    double old = tuple.get(index);
    tuple.set(index, value);
    return old;
  }

  @Override
  public int size() {
    return tuple.size();
  }
}
