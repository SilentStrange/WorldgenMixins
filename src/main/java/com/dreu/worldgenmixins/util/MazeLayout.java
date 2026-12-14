package com.dreu.worldgenmixins.util;

import ivorius.ivtoolkit.maze.components.MazePassage;
import ivorius.ivtoolkit.maze.components.MazeRoom;
import ivorius.ivtoolkit.maze.components.PlacedMazeComponent;
import ivorius.ivtoolkit.maze.components.SetMazeComponent;
import ivorius.ivtoolkit.maze.components.WeightedMazeComponent;
import ivorius.reccomplex.world.gen.feature.structure.generic.maze.Connector;
import ivorius.reccomplex.world.gen.feature.structure.generic.maze.ConnectorStrategy;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class MazeLayout<M extends WeightedMazeComponent<C>, C> {
  private final Random random;
  private final List<Room> rooms = new ArrayList<>();
  private final List<Integer> entrances = new ArrayList<>();
  private final List<int[]> placed = new ArrayList<>();
  private final int[] low = new int[3], size = new int[3];
  private final int n;
  private final byte[] blocked;
  private final int[] fixedMask, fixedOpen, parent, seen;
  private byte[] used;
  private int[] mask, open;
  private int stamp;

  public MazeLayout(SetMazeComponent<C> maze, List<M> components, Random random) {
    this.random = random;
    int[] high = new int[3];
    Arrays.fill(low, Integer.MAX_VALUE);
    Arrays.fill(high, Integer.MIN_VALUE);
    for (MazeRoom room : maze.rooms)
      for (int k = 0; k < 3; k++) {
        low[k] = Math.min(low[k], room.getCoordinate(k));
        high[k] = Math.max(high[k], room.getCoordinate(k));
      }
    for (int k = 0; k < 3; k++) size[k] = high[k] - low[k] + 1;
    n = size[0] * size[1] * size[2];
    blocked = new byte[n];
    fixedMask = new int[n];
    fixedOpen = new int[n];
    parent = new int[n * 6];
    seen = new int[n * 6];
    for (MazeRoom room : maze.rooms) blocked[index(room)] = 1;
    for (Map.Entry<MazePassage, C> exit : maze.exits.entrySet()) {
      int a = index(exit.getKey().getSource()), b = index(exit.getKey().getDest());
      if (b >= 0 && blocked[b] == 0 && (a < 0 || blocked[a] != 0)) side(b, direction(exit.getKey().inverse()), exit.getValue());
      else if (a >= 0 && blocked[a] == 0 && (b < 0 || blocked[b] != 0)) side(a, direction(exit.getKey()), exit.getValue());
    }
    for (M component : components)
      if (component.getWeight() > 0) rooms.add(new Room(component));
  }

  public List<PlacedMazeComponent<M, C>> build() {
    reset();
    double total = 0;
    for (Room room : rooms) total += room.weight;
    int floor = size[0] * size[2];
    int[] order = new int[n];
    for (int i = 0; i < n; i++) order[i] = i;
    for (int start = 0; start < n; start += floor) shuffle(order, start, start + floor);
    int split = split();
    for (int s = n - 1; split > 1 && s >= 0; s--)
      for (int j = 0, first = random.nextInt(rooms.size()), k; split > 1 && j < rooms.size(); j++)
        if (joins(rooms.get(k = (first + j) % rooms.size()), order[s])) split = place(k, order[s], split - 1);
    for (int cell : order) {
      int pick = pick(total);
      if (!rooms.get(pick).single && fits(rooms.get(pick), cell)) split = place(pick, cell, split);
    }
    graph(false);
    int[] sides = new int[n * 2];
    int count = 0;
    for (int i = 0; i < n; i++)
      for (int dir = 1; dir < 6; dir += 4) {
        int next = neighbor(i, dir);
        if (used[i] == 0 && next >= 0 && used[next] == 0 && (mask[i] >> dir & 1) == 0) sides[count++] = i * 6 + dir;
      }
    shuffle(sides, 0, count);
    for (int s = 0; s < count; s++) {
      int i = sides[s] / 6, dir = sides[s] % 6, next = neighbor(i, dir);
      if (find(i * 6) == find(next * 6)) continue;
      parent[find(i * 6)] = find(next * 6);
      open[i] |= 1 << dir;
      open[next] |= 1 << (dir ^ 1);
    }
    for (int i = 0; i < n; i++) {
      if (used[i] != 0) continue;
      double roll = 0;
      int chosen = -1;
      for (int k = 0; k < rooms.size(); k++) if (rooms.get(k).single && rooms.get(k).open[0] == open[i]) roll += rooms.get(k).weight;
      roll *= random.nextDouble();
      for (int k = 0; k < rooms.size() && (chosen < 0 || roll >= 0); k++)
        if (rooms.get(k).single && rooms.get(k).open[0] == open[i]) {
          chosen = k;
          roll -= rooms.get(k).weight;
        }
      if (chosen >= 0) placed.add(new int[]{chosen, i});
    }
    List<PlacedMazeComponent<M, C>> result = new ArrayList<>();
    for (int[] p : placed) result.add(new PlacedMazeComponent<>(rooms.get(p[0]).component, room(p[1]).sub(rooms.get(p[0]).origin)));
    return result;
  }

  private int place(int pick, int cell, int limit) {
    placed.add(new int[]{pick, cell});
    mark(pick, cell);
    int after = split();
    if (after <= limit) return after;
    placed.remove(placed.size() - 1);
    reset();
    return split();
  }

  private void reset() {
    used = blocked.clone();
    mask = fixedMask.clone();
    open = fixedOpen.clone();
    for (int[] p : placed) mark(p[0], p[1]);
  }

  private void mark(int pick, int cell) {
    Room room = rooms.get(pick);
    for (int[] offset : room.cells) used[at(cell, offset)] = 2;
    for (int k = 0; k < room.cells.length; k++) {
      int t = at(cell, room.cells[k]);
      open[t] = room.open[k];
      for (int dir = 0; dir < 6; dir++) {
        int next = neighbor(t, dir);
        if ((room.defined[k] >> dir & 1) == 0 || next < 0 || used[next] != 0) continue;
        mask[next] |= 1 << (dir ^ 1);
        open[next] |= (room.open[k] >> dir & 1) << (dir ^ 1);
      }
    }
  }

  private boolean fits(Room room, int cell) {
    for (int[] offset : room.cells) {
      int t = at(cell, offset);
      if (t < 0 || used[t] != 0) return false;
    }
    for (int k = 0; k < room.cells.length; k++) {
      int t = at(cell, room.cells[k]);
      for (int dir = 0; dir < 6; dir++) {
        if ((room.defined[k] >> dir & 1) == 0) continue;
        int bit = room.open[k] >> dir & 1, next = neighbor(t, dir);
        if ((mask[t] >> dir & 1) == 1 ? (open[t] >> dir & 1) != bit : bit == 1 && (next < 0 || used[next] != 0)) return false;
      }
    }
    return true;
  }

  private boolean joins(Room room, int cell) {
    if (room.cells[room.cells.length - 1][1] == 0 || !fits(room, cell)) return false;
    int root = -1;
    for (int k = 0; k < room.cells.length; k++)
      for (int dir = -1; dir < 6; dir++) {
        if (dir >= 0 && (room.open[k] >> dir & 1) == 0) continue;
        int t = at(cell, room.cells[k]), next = dir < 0 ? t : neighbor(t, dir);
        int r = find(dir < 0 ? t * 6 : next < 0 || used[next] != 0 ? t * 6 + dir : next * 6);
        if (root >= 0 && r != root) return true;
        root = r;
      }
    return false;
  }

  private int split() {
    graph(true);
    stamp++;
    int count = 0;
    for (int port : entrances) count += count(port);
    for (int i = 0; i < n; i++) if (used[i] == 0) count += count(i * 6);
    return count;
  }

  private int count(int port) {
    int r = find(port);
    if (seen[r] == stamp) return 0;
    seen[r] = stamp;
    return 1;
  }

  private void graph(boolean potential) {
    for (int i = 0; i < n * 6; i++) parent[i] = used[i / 6] == 0 ? i / 6 * 6 : i;
    for (int i = 0; i < n; i++)
      for (int dir = 1; dir < 6; dir += 2) {
        int next = neighbor(i, dir);
        if (blocked[i] != 0 || next < 0 || blocked[next] != 0) continue;
        boolean free = potential && dir != 3 && used[i] == 0 && used[next] == 0 && (mask[i] >> dir & 1) == 0;
        if (free || (open[i] >> dir & 1) == 1 && (open[next] >> (dir ^ 1) & 1) == 1) parent[find(i * 6 + dir)] = find(next * 6 + (dir ^ 1));
      }
    for (int[] p : placed)
      for (int[] link : rooms.get(p[0]).links) parent[find(at(p[1], rooms.get(p[0]).cells[link[0]]) * 6 + link[1])] = find(at(p[1], rooms.get(p[0]).cells[link[2]]) * 6 + link[3]);
  }

  private int find(int a) {
    while (parent[a] != a) a = parent[a] = parent[parent[a]];
    return a;
  }

  private int pick(double total) {
    double roll = random.nextDouble() * total;
    for (int k = 0; k < rooms.size(); k++) if ((roll -= rooms.get(k).weight) < 0) return k;
    return rooms.size() - 1;
  }

  private void shuffle(int[] a, int from, int to) {
    for (int i = to - 1; i > from; i--) {
      int j = from + random.nextInt(i - from + 1), t = a[i];
      a[i] = a[j];
      a[j] = t;
    }
  }

  private void side(int cell, int dir, C connector) {
    fixedMask[cell] |= 1 << dir;
    if (!isOpen(connector)) return;
    fixedOpen[cell] |= 1 << dir;
    entrances.add(cell * 6 + dir);
  }

  private boolean isOpen(C connector) {
    return !ConnectorStrategy.DEFAULT_WALL.equals(((Connector) connector).id);
  }

  private int index(MazeRoom room) {
    int x = room.getCoordinate(0) - low[0], y = room.getCoordinate(1) - low[1], z = room.getCoordinate(2) - low[2];
    return x < 0 || y < 0 || z < 0 || x >= size[0] || y >= size[1] || z >= size[2] ? -1 : x + z * size[0] + y * size[0] * size[2];
  }

  private MazeRoom room(int cell) {
    return new MazeRoom(cell % size[0] + low[0], cell / (size[0] * size[2]) + low[1], cell / size[0] % size[2] + low[2]);
  }

  private int at(int cell, int[] offset) {
    int x = cell % size[0] + offset[0], y = cell / (size[0] * size[2]) + offset[1], z = cell / size[0] % size[2] + offset[2];
    return x < 0 || y < 0 || z < 0 || x >= size[0] || y >= size[1] || z >= size[2] ? -1 : x + z * size[0] + y * size[0] * size[2];
  }

  private int neighbor(int cell, int dir) {
    int[] offset = new int[3];
    offset[dir >> 1] = (dir & 1) * 2 - 1;
    return at(cell, offset);
  }

  private static MazePassage key(MazePassage passage) {
    int[] a = passage.getSource().getCoordinates(), b = passage.getDest().getCoordinates();
    for (int k = 0; k < a.length; k++) if (a[k] != b[k]) return a[k] < b[k] ? passage : passage.inverse();
    return passage;
  }

  private static int direction(MazePassage passage) {
    MazeRoom step = passage.getDest().sub(passage.getSource());
    for (int k = 0; k < 3; k++) if (step.getCoordinate(k) != 0) return k * 2 + (step.getCoordinate(k) > 0 ? 1 : 0);
    return -1;
  }

  private class Room {
    private final M component;
    private final MazeRoom origin;
    private final int[][] cells;
    private final int[] defined, open;
    private final List<int[]> links = new ArrayList<>();
    private final double weight;
    private final boolean single;

    private Room(M component) {
      this.component = component;
      weight = component.getWeight();
      List<MazeRoom> list = new ArrayList<>(component.rooms());
      list.sort(Comparator.<MazeRoom>comparingInt(r -> r.getCoordinate(1)).thenComparingInt(r -> r.getCoordinate(2)).thenComparingInt(r -> r.getCoordinate(0)));
      origin = list.get(0);
      single = list.size() == 1;
      cells = new int[list.size()][];
      for (int k = 0; k < cells.length; k++) cells[k] = list.get(k).sub(origin).getCoordinates();
      defined = new int[cells.length];
      open = new int[cells.length];
      List<MazePassage> exits = new ArrayList<>();
      for (Map.Entry<MazePassage, C> exit : component.exits().entrySet()) {
        int k = list.indexOf(exit.getKey().getSource()), dir = direction(exit.getKey());
        defined[k] |= 1 << dir;
        if (!isOpen(exit.getValue())) continue;
        open[k] |= 1 << dir;
        exits.add(exit.getKey());
      }
      Set<MazePassage> linked = new HashSet<>();
      for (MazePassage first : exits) {
        if (!linked.add(key(first))) continue;
        Set<MazePassage> reached = reach(first);
        for (MazePassage other : exits)
          if (reached.contains(key(other)) && linked.add(key(other)))
            links.add(new int[]{list.indexOf(first.getSource()), direction(first), list.indexOf(other.getSource()), direction(other)});
      }
    }

    private Set<MazePassage> reach(MazePassage start) {
      Set<MazePassage> reached = new HashSet<>();
      Deque<MazePassage> dirty = new ArrayDeque<>();
      reached.add(key(start));
      dirty.add(key(start));
      while (!dirty.isEmpty()) {
        MazePassage passage = dirty.poll();
        for (MazePassage side : new MazePassage[]{passage, passage.inverse()})
          for (MazePassage next : component.reachability().get(side))
            if (reached.add(key(next))) dirty.add(key(next));
      }
      return reached;
    }
  }
}
