package com.codesheep.model;

import java.util.List;

public enum TileType {
    JAVA("Java", "java.png"),
    PYTHON("Python", "python.png"),
    C("C", "c.png"),
    CPP("C++", "cpp.png"),
    CSHARP("C#", "csharp.png"),
    JAVASCRIPT("JavaScript", "javascript.png"),
    TYPESCRIPT("TypeScript", "typescript.png"),
    GO("Go", "go.png"),
    KOTLIN("Kotlin", "kotlin.png"),
    SWIFT("Swift", "swift.png"),
    RUBY("Ruby", "ruby.png"),
    PHP("PHP", "php.png"),
    LUA("Lua", "lua.png"),
    R("R", "r.png"),
    HASKELL("Haskell", "haskell.png");

    private final String label;
    private final String imageFile;

    TileType(String label, String imageFile) {
        this.label = label;
        this.imageFile = imageFile;
    }

    public String label() {
        return label;
    }

    public String imagePath() {
        return "/logos/" + imageFile;
    }

    public static List<TileType> beginnerSet() {
        return List.of(JAVA, PYTHON, C, JAVASCRIPT, GO, RUBY);
    }

    public static List<TileType> developerSet() {
        return List.of(JAVA, PYTHON, CPP, CSHARP, JAVASCRIPT, TYPESCRIPT, GO, KOTLIN, SWIFT, PHP);
    }

    public static List<TileType> architectSet() {
        return List.of(values());
    }
}
