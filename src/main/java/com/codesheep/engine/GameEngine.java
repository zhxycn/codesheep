package com.codesheep.engine;

import com.codesheep.model.Difficulty;
import com.codesheep.model.GameStatus;
import com.codesheep.model.PropType;
import com.codesheep.model.Tile;
import com.codesheep.model.TileType;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.OptionalInt;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;

public final class GameEngine {
    public static final int SLOT_CAPACITY = 7;

    private final Consumer<GameEvent> eventSink;
    private final Deque<Snapshot> history = new ArrayDeque<>();
    private Difficulty difficulty;
    private List<Tile> tiles = List.of();
    private Set<Integer> removed = new HashSet<>();
    private List<TileType> tray = new ArrayList<>();
    private GameStatus status = GameStatus.MENU;
    private int score;
    private int combo;
    private int undoRemaining;
    private int refactorRemaining;
    private int gcRemaining;
    private long startedAt;
    private long gameSeed;

    public GameEngine(Consumer<GameEvent> eventSink) {
        this.eventSink = eventSink;
    }

    public void start(Difficulty selected, long seedOffset) {
        difficulty = selected;
        gameSeed = seedOffset;
        tiles = BoardFactory.create(selected, seedOffset);
        removed = new HashSet<>();
        tray = new ArrayList<>();
        history.clear();
        status = GameStatus.PLAYING;
        score = 0;
        combo = 0;
        undoRemaining = 1;
        refactorRemaining = 1;
        gcRemaining = 1;
        startedAt = System.currentTimeMillis();
    }

    public boolean select(int tileId) {
        if (status != GameStatus.PLAYING || removed.contains(tileId) || !isAvailable(tileId)) {
            return false;
        }
        var tile = tileById(tileId);
        history.push(snapshot());
        removed.add(tileId);
        tray.add(tile.type());
        eventSink.accept(new GameEvent.TileSelected(tileId, tile.type()));
        int matches = Collections.frequency(tray, tile.type());
        if (matches >= 3) {
            removeTriple(tile.type());
            combo++;
            score += 100 + combo * 20;
            eventSink.accept(new GameEvent.TilesRemoved(tile.type()));
        } else {
            combo = 0;
            score += 5;
        }
        updateOutcome();
        return true;
    }

    public boolean useProp(PropType type) {
        if (status != GameStatus.PLAYING) {
            return false;
        }
        return switch (type) {
            case UNDO -> undo();
            case REFACTOR -> refactor();
            case GC -> collectGarbage();
        };
    }

    private boolean undo() {
        if (undoRemaining == 0 || history.isEmpty()) {
            return false;
        }
        var before = history.pop();
        restore(before);
        undoRemaining = 0;
        eventSink.accept(new GameEvent.PropUsed(PropType.UNDO));
        return true;
    }

    private boolean refactor() {
        if (refactorRemaining == 0) {
            return false;
        }
        var activeTiles = tiles.stream().filter(tile -> !removed.contains(tile.id())).toList();
        var shuffledTypes = new ArrayList<>(activeTiles.stream().map(Tile::type).toList());
        Collections.shuffle(shuffledTypes, new Random(difficulty.seed() + gameSeed + score + 71));
        var replacement = new java.util.HashMap<Integer, TileType>();
        for (int i = 0; i < activeTiles.size(); i++) {
            replacement.put(activeTiles.get(i).id(), shuffledTypes.get(i));
        }
        tiles = tiles.stream()
                .map(tile -> replacement.containsKey(tile.id()) ? tile.withType(replacement.get(tile.id())) : tile)
                .toList();
        refactorRemaining = 0;
        score = Math.max(0, score - 30);
        eventSink.accept(new GameEvent.PropUsed(PropType.REFACTOR));
        return true;
    }

    private boolean collectGarbage() {
        if (gcRemaining == 0 || tray.isEmpty()) {
            return false;
        }
        int toRemove = Math.min(2, tray.size());
        for (int i = 0; i < toRemove; i++) {
            tray.remove(tray.size() - 1);
        }
        gcRemaining = 0;
        score = Math.max(0, score - 50);
        eventSink.accept(new GameEvent.PropUsed(PropType.GC));
        updateOutcome();
        return true;
    }

    private void updateOutcome() {
        if (tray.size() >= SLOT_CAPACITY) {
            status = GameStatus.LOST;
            eventSink.accept(new GameEvent.GameEnded(status));
        } else if (removed.size() == tiles.size()) {
            status = GameStatus.WON;
            score += Math.max(0, 400 - elapsedSeconds() * 2);
            eventSink.accept(new GameEvent.GameEnded(status));
        }
    }

    private void removeTriple(TileType type) {
        int removedCount = 0;
        for (int index = tray.size() - 1; index >= 0 && removedCount < 3; index--) {
            if (tray.get(index) == type) {
                tray.remove(index);
                removedCount++;
            }
        }
    }

    public boolean isAvailable(int tileId) {
        var candidate = tileById(tileId);
        return tiles.stream()
                .filter(tile -> tile.layer() > candidate.layer() && !removed.contains(tile.id()))
                .noneMatch(tile -> tile.overlaps(candidate));
    }

    public List<Tile> visibleTiles() {
        return tiles.stream()
                .filter(tile -> !removed.contains(tile.id()))
                .sorted(Comparator.comparingInt(Tile::layer))
                .toList();
    }

    public OptionalInt hintedTile() {
        if (status != GameStatus.PLAYING) {
            return OptionalInt.empty();
        }
        for (var type : TileType.values()) {
            if (Collections.frequency(tray, type) >= 2) {
                var match = visibleTiles().stream()
                        .filter(tile -> tile.type() == type && isAvailable(tile.id()))
                        .findFirst();
                if (match.isPresent()) {
                    return OptionalInt.of(match.get().id());
                }
            }
        }
        return visibleTiles().stream().filter(tile -> isAvailable(tile.id()))
                .mapToInt(Tile::id).findFirst();
    }

    public boolean hasSelectableTiles() {
        return visibleTiles().stream().anyMatch(tile -> isAvailable(tile.id()));
    }

    private Tile tileById(int tileId) {
        return tiles.stream().filter(tile -> tile.id() == tileId).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown tile: " + tileId));
    }

    private Snapshot snapshot() {
        return new Snapshot(Set.copyOf(removed), List.copyOf(tray), score, combo, status);
    }

    private void restore(Snapshot before) {
        removed = new HashSet<>(before.removed());
        tray = new ArrayList<>(before.tray());
        score = before.score();
        combo = before.combo();
        status = before.status();
    }

    public GameStatus status() {
        return status;
    }

    public Difficulty difficulty() {
        return difficulty;
    }

    public List<TileType> tray() {
        return List.copyOf(tray);
    }

    public int score() {
        return score;
    }

    public int elapsedSeconds() {
        return status == GameStatus.MENU ? 0 : (int) ((System.currentTimeMillis() - startedAt) / 1000);
    }

    public int remainingTiles() {
        return tiles.size() - removed.size();
    }

    public int remaining(PropType prop) {
        return switch (prop) {
            case UNDO -> undoRemaining;
            case REFACTOR -> refactorRemaining;
            case GC -> gcRemaining;
        };
    }

    public void returnToMenu() {
        status = GameStatus.MENU;
        history.clear();
    }

    private record Snapshot(Set<Integer> removed, List<TileType> tray, int score, int combo, GameStatus status) {
    }
}
