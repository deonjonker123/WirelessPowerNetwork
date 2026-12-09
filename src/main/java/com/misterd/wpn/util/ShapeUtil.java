package com.misterd.wpn.util;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

public class ShapeUtil {
    public static Map<Direction, VoxelShape> allDirections(VoxelShape north) {
        Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            shapes.put(direction, rotate(north, direction));
        }
        return shapes;
    }

    public static VoxelShape rotate(VoxelShape shape, Direction direction) {
        VoxelShape result = Shapes.empty();
        for (AABB box : shape.toAabbs()) {
            double[] a = map(box.minX, box.minY, box.minZ, direction);
            double[] b = map(box.maxX, box.maxY, box.maxZ, direction);
            result = Shapes.or(result, Shapes.box(
                    Math.min(a[0], b[0]), Math.min(a[1], b[1]), Math.min(a[2], b[2]),
                    Math.max(a[0], b[0]), Math.max(a[1], b[1]), Math.max(a[2], b[2])));
        }
        return result.optimize();
    }

    private static double[] map(double x, double y, double z, Direction direction) {
        return switch (direction) {
            case NORTH -> new double[]{x, y, z};
            case SOUTH -> new double[]{1 - x, y, 1 - z};
            case EAST -> new double[]{1 - z, y, x};
            case WEST -> new double[]{z, y, 1 - x};
            case UP -> new double[]{x, 1 - z, y};
            case DOWN -> new double[]{x, z, 1 - y};
        };
    }
}
