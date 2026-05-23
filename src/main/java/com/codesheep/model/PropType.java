package com.codesheep.model;

public enum PropType {
    UNDO("Ctrl + Z", "撤销最近一次选择"),
    REFACTOR("Refactor", "重排剩余牌型"),
    GC("GC", "回收卡槽尾部最多两张牌");

    private final String label;
    private final String description;

    PropType(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String label() {
        return label;
    }

    public String description() {
        return description;
    }
}
