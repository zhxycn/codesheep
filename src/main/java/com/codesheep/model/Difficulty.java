package com.codesheep.model;

import java.util.List;

public enum Difficulty {
    HELLO("Hello", 18, TileType.beginnerSet().subList(0, 3), 101L),
    SYNTAX("Syntax", 27, TileType.beginnerSet().subList(0, 4), 102L),
    LOOP("Loop", 36, TileType.beginnerSet().subList(0, 5), 103L),
    DEBUG("Debug", 42, TileType.beginnerSet(), 104L),
    COMPILE("Compile", 48, TileType.developerSet().subList(0, 7), 201L),
    PACKAGE("Package", 54, TileType.developerSet().subList(0, 8), 202L),
    THREAD("Thread", 60, TileType.developerSet().subList(0, 9), 203L),
    RUNTIME("Runtime", 66, TileType.developerSet(), 204L),
    MEMORY("Memory", 72, TileType.architectSet().subList(0, 11), 301L),
    KERNEL("Kernel", 78, TileType.architectSet().subList(0, 12), 302L),
    CLUSTER("Cluster", 84, TileType.architectSet().subList(0, 14), 303L),
    PRODUCTION("Production", 90, TileType.architectSet(), 304L);

    private final String title;
    private final int tileCount;
    private final List<TileType> tileTypes;
    private final long seed;

    Difficulty(String title, int tileCount, List<TileType> tileTypes, long seed) {
        this.title = title;
        this.tileCount = tileCount;
        this.tileTypes = tileTypes;
        this.seed = seed;
    }

    public String title() {
        return title;
    }

    public int tileCount() {
        return tileCount;
    }

    public List<TileType> tileTypes() {
        return tileTypes;
    }

    public long seed() {
        return seed;
    }
}
