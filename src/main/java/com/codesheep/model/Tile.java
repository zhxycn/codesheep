package com.codesheep.model;

public record Tile(int id, TileType type, int x, int y, int layer) {
    public static final int SIZE = 72;

    public boolean overlaps(Tile other) {
        return x < other.x + SIZE && x + SIZE > other.x
                && y < other.y + SIZE && y + SIZE > other.y;
    }

    public Tile withType(TileType newType) {
        return new Tile(id, newType, x, y, layer);
    }
}
