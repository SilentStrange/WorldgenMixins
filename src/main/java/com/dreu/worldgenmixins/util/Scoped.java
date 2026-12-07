package com.dreu.worldgenmixins.util;

import java.util.function.Supplier;

public class Scoped<T> {
  private final ThreadLocal<T> value = new ThreadLocal<>();

  public T get() {
    return value.get();
  }

  public T swap(T next) {
    T previous = value.get();
    if (next == null) value.remove();
    else value.set(next);
    return previous;
  }

  public T take() {
    return swap(null);
  }

  public <R> R with(T next, Supplier<R> call) {
    T previous = swap(next);
    try {
      return call.get();
    } finally {
      swap(previous);
    }
  }
}
