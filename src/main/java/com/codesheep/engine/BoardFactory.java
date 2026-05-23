package com.codesheep.engine;

import com.codesheep.model.Difficulty;
import com.codesheep.model.Tile;
import com.codesheep.model.TileType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public final class BoardFactory {
    private static final int CENTER_X = 450;
    private static final int CENTER_Y = 258;
    private static final int GAP = 9;

    private BoardFactory() {
    }

    public static List<Tile> create(Difficulty difficulty, long seedOffset) {
        var locations = locationsFor(difficulty);
        var removalSequence = buildSolvableSequence(difficulty, new Random(difficulty.seed() + seedOffset));
        var safeOrder = new ArrayList<>(locations);
        safeOrder.sort(Comparator.comparingInt(Location::layer).reversed());
        var assignedTypes = new java.util.HashMap<Location, TileType>();
        for (int index = 0; index < safeOrder.size(); index++) {
            assignedTypes.put(safeOrder.get(index), removalSequence.get(index));
        }
        var tiles = new ArrayList<Tile>();
        for (int index = 0; index < locations.size(); index++) {
            var location = locations.get(index);
            tiles.add(new Tile(index, assignedTypes.get(location), location.x(), location.y(), location.layer()));
        }
        return List.copyOf(tiles);
    }

    private static List<TileType> buildSolvableSequence(Difficulty difficulty, Random random) {
        var groups = new ArrayList<TileType>();
        var allowed = difficulty.tileTypes();
        int triples = difficulty.tileCount() / 3;
        for (int i = 0; i < triples; i++) {
            groups.add(allowed.get(i % allowed.size()));
        }
        Collections.shuffle(groups, random);
        var result = new ArrayList<TileType>();
        for (int start = 0; start < groups.size(); start += 3) {
            var batch = groups.subList(start, Math.min(start + 3, groups.size()));
            for (int repeat = 0; repeat < 3; repeat++) {
                result.addAll(batch);
            }
        }
        return result;
    }

    private static List<Location> locationsFor(Difficulty difficulty) {
        return switch (difficulty) {
            case HELLO -> grids(new Grid(4, 3, 0, 0, 0),
                    new Grid(3, 2, 1, 40, 40));
            case SYNTAX -> grids(new Grid(6, 3, 0, 0, 0),
                    new Grid(3, 3, 1, 40, 40));
            case LOOP -> grids(new Grid(6, 4, 0, 0, 0),
                    new Grid(4, 3, 1, 40, 40));
            case DEBUG -> grids(new Grid(6, 5, 0, 0, 0),
                    new Grid(4, 3, 1, 40, 40));
            case COMPILE -> grids(new Grid(6, 5, 0, 0, 0),
                    new Grid(6, 3, 1, 40, 40));
            case PACKAGE -> grids(new Grid(6, 5, 0, 0, 0),
                    new Grid(6, 3, 1, 40, 40), new Grid(3, 2, 2, 0, 0));
            case THREAD -> grids(new Grid(6, 5, 0, 0, 0),
                    new Grid(5, 4, 1, 40, 40), new Grid(5, 2, 2, 0, 0));
            case RUNTIME -> grids(new Grid(6, 6, 0, 0, 0),
                    new Grid(6, 4, 1, 40, 40), new Grid(3, 2, 2, 0, 0));
            case MEMORY -> grids(new Grid(6, 6, 0, 0, 0),
                    new Grid(6, 4, 1, 40, 40), new Grid(4, 3, 2, 0, 0));
            case KERNEL -> grids(new Grid(7, 6, 0, 0, 0),
                    new Grid(6, 4, 1, 40, 40), new Grid(4, 3, 2, 0, 0));
            case CLUSTER -> grids(new Grid(7, 6, 0, 0, 0),
                    new Grid(6, 5, 1, 40, 40), new Grid(4, 3, 2, 0, 0));
            case PRODUCTION -> grids(new Grid(8, 6, 0, 0, 0),
                    new Grid(6, 5, 1, 40, 40), new Grid(4, 3, 2, 0, 0));
        };
    }

    private static List<Location> grids(Grid... grids) {
        var locations = new ArrayList<Location>();
        for (var grid : grids) {
            int width = grid.columns() * Tile.SIZE + (grid.columns() - 1) * GAP;
            int height = grid.rows() * Tile.SIZE + (grid.rows() - 1) * GAP;
            int startX = CENTER_X - width / 2 + grid.offsetX();
            int startY = CENTER_Y - height / 2 + grid.offsetY();
            for (int row = 0; row < grid.rows(); row++) {
                for (int column = 0; column < grid.columns(); column++) {
                    locations.add(new Location(startX + column * (Tile.SIZE + GAP),
                            startY + row * (Tile.SIZE + GAP), grid.layer()));
                }
            }
        }
        return locations;
    }

    private record Location(int x, int y, int layer) {
    }

    private record Grid(int columns, int rows, int layer, int offsetX, int offsetY) {
    }
}
