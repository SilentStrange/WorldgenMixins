package com.dreu.worldgenmixins.util;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.NextTickListEntry;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.TreeSet;

public class ChunkIndexedTickSet extends TreeSet<NextTickListEntry> {
  private final Long2ObjectOpenHashMap<ReferenceOpenHashSet<NextTickListEntry>> chunks = new Long2ObjectOpenHashMap<>();

  private static long key(NextTickListEntry entry) {
    return ChunkPos.asLong(entry.position.getX() >> 4, entry.position.getZ() >> 4);
  }

  @Override
  public boolean add(NextTickListEntry entry) {
    if (!super.add(entry)) return false;
    long key = key(entry);
    ReferenceOpenHashSet<NextTickListEntry> chunk = chunks.get(key);
    if (chunk == null) chunks.put(key, chunk = new ReferenceOpenHashSet<>());
    chunk.add(entry);
    return true;
  }

  @Override
  public boolean addAll(Collection<? extends NextTickListEntry> entries) {
    boolean changed = false;
    for (NextTickListEntry entry : entries)
      changed |= add(entry);
    return changed;
  }

  @Override
  public boolean remove(Object o) {
    if (!(o instanceof NextTickListEntry)) return false;
    NextTickListEntry stored = ceiling((NextTickListEntry) o);
    if (stored == null || stored.compareTo((NextTickListEntry) o) != 0 || !super.remove(o)) return false;
    unindex(stored);
    return true;
  }

  @Override
  public NextTickListEntry pollFirst() {
    NextTickListEntry entry = super.pollFirst();
    if (entry != null) unindex(entry);
    return entry;
  }

  @Override
  public NextTickListEntry pollLast() {
    NextTickListEntry entry = super.pollLast();
    if (entry != null) unindex(entry);
    return entry;
  }

  @Override
  public void clear() {
    super.clear();
    chunks.clear();
  }

  @Override
  public Iterator<NextTickListEntry> iterator() {
    return indexed(super.iterator());
  }

  @Override
  public Iterator<NextTickListEntry> descendingIterator() {
    return indexed(super.descendingIterator());
  }

  @Override
  public Object clone() {
    return new TreeSet<>(this);
  }

  public List<NextTickListEntry> inBox(int minX, int maxX, int minZ, int maxZ) {
    List<NextTickListEntry> found = new ArrayList<>();
    for (int chunkX = minX >> 4; chunkX <= (maxX - 1) >> 4; chunkX++)
      for (int chunkZ = minZ >> 4; chunkZ <= (maxZ - 1) >> 4; chunkZ++) {
        ReferenceOpenHashSet<NextTickListEntry> chunk = chunks.get(ChunkPos.asLong(chunkX, chunkZ));
        if (chunk == null) continue;
        for (NextTickListEntry entry : chunk) {
          int x = entry.position.getX();
          int z = entry.position.getZ();
          if (x >= minX && x < maxX && z >= minZ && z < maxZ) found.add(entry);
        }
      }
    Collections.sort(found);
    return found;
  }

  private void unindex(NextTickListEntry entry) {
    long key = key(entry);
    ReferenceOpenHashSet<NextTickListEntry> chunk = chunks.get(key);
    if (chunk == null) return;
    chunk.remove(entry);
    if (chunk.isEmpty()) chunks.remove(key);
  }

  private Iterator<NextTickListEntry> indexed(Iterator<NextTickListEntry> iterator) {
    return new Iterator<NextTickListEntry>() {
      private NextTickListEntry last;

      @Override
      public boolean hasNext() {
        return iterator.hasNext();
      }

      @Override
      public NextTickListEntry next() {
        return last = iterator.next();
      }

      @Override
      public void remove() {
        iterator.remove();
        unindex(last);
      }
    };
  }
}
