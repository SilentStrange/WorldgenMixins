package com.dreu.worldgenmixins.mixin.mazes;

import com.dreu.worldgenmixins.util.MazeLayout;
import ivorius.ivtoolkit.maze.components.ConnectionStrategy;
import ivorius.ivtoolkit.maze.components.MazeComponentConnector;
import ivorius.ivtoolkit.maze.components.MazePredicate;
import ivorius.ivtoolkit.maze.components.MorphingMazeComponent;
import ivorius.ivtoolkit.maze.components.SetMazeComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Random;

@SuppressWarnings({"unused", "rawtypes", "unchecked"})
@Mixin(value = MazeComponentConnector.class, remap = false)
public abstract class MazeComponentConnectorMixin {
  @Inject(
      method = "connectMulti",
      at = @At("HEAD"),
      cancellable = true
  )
  private static void buildMaze(MorphingMazeComponent maze, List components, ConnectionStrategy connectionStrategy, MazePredicate predicate, Random random, int reverses, CallbackInfoReturnable<List> cir) {
    if (maze instanceof SetMazeComponent)
      cir.setReturnValue(new MazeLayout<>((SetMazeComponent) maze, components, random).build());
  }
}
