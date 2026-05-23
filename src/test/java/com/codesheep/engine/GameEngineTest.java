package com.codesheep.engine;

import com.codesheep.model.Difficulty;
import com.codesheep.model.GameStatus;
import com.codesheep.model.PropType;
import com.codesheep.model.Tile;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class GameEngineTest {
    @Test
    void generatesExpectedBoards() {
        for (var difficulty : Difficulty.values()) {
            assertEquals(difficulty.tileCount(), BoardFactory.create(difficulty, 0).size());
        }
    }

    @Test
    void selectsOnlyExposedTiles() {
        var engine = new GameEngine(event -> {
        });
        engine.start(Difficulty.LOOP, 0);
        var blocked = engine.visibleTiles().stream().filter(tile -> !engine.isAvailable(tile.id())).findFirst();
        assertTrue(blocked.isPresent());
        assertFalse(engine.select(blocked.orElseThrow().id()));
        assertEquals(Difficulty.LOOP.tileCount(), engine.remainingTiles());
    }

    @Test
    void removesThreeMatchingTiles() {
        var events = new ArrayList<GameEvent>();
        var engine = new GameEngine(events::add);
        engine.start(Difficulty.LOOP, 4);
        assertTrue(chooseUntilTriple(engine));
        assertTrue(events.stream().anyMatch(event -> event instanceof GameEvent.TilesRemoved));
    }

    @Test
    void undoRestoresLastMove() {
        var engine = new GameEngine(event -> {
        });
        engine.start(Difficulty.LOOP, 2);
        Tile selectable = engine.visibleTiles().stream().filter(tile -> engine.isAvailable(tile.id()))
                .findFirst().orElseThrow();
        assertTrue(engine.select(selectable.id()));
        assertEquals(Difficulty.LOOP.tileCount() - 1, engine.remainingTiles());
        assertTrue(engine.useProp(PropType.UNDO));
        assertEquals(Difficulty.LOOP.tileCount(), engine.remainingTiles());
        assertTrue(engine.tray().isEmpty());
        assertFalse(engine.useProp(PropType.UNDO));
    }

    @Test
    void toolsAreSingleUse() {
        var engine = new GameEngine(event -> {
        });
        engine.start(Difficulty.THREAD, 3);
        assertTrue(engine.useProp(PropType.REFACTOR));
        assertFalse(engine.useProp(PropType.REFACTOR));
        Tile selectable = engine.visibleTiles().stream().filter(tile -> engine.isAvailable(tile.id()))
                .findFirst().orElseThrow();
        engine.select(selectable.id());
        assertTrue(engine.useProp(PropType.GC));
        assertTrue(engine.tray().isEmpty());
        assertFalse(engine.useProp(PropType.GC));
        assertEquals(GameStatus.PLAYING, engine.status());
    }

    @Test
    void generatedLevelsHaveWinningRoute() {
        for (var difficulty : Difficulty.values()) {
            var engine = new GameEngine(event -> {
            });
            engine.start(difficulty, 57);
            while (engine.status() == GameStatus.PLAYING) {
                var next = engine.visibleTiles().stream()
                        .filter(tile -> engine.isAvailable(tile.id()))
                        .max(Comparator.comparingInt(Tile::layer).thenComparingInt(tile -> -tile.id()))
                        .orElseThrow();
                engine.select(next.id());
            }
            assertEquals(GameStatus.WON, engine.status());
        }
    }

    private boolean chooseUntilTriple(GameEngine engine) {
        for (int turn = 0; turn < 25 && engine.status() == GameStatus.PLAYING; turn++) {
            var available = engine.visibleTiles().stream().filter(tile -> engine.isAvailable(tile.id())).toList();
            var match = available.stream()
                    .filter(tile -> engine.tray().contains(tile.type()))
                    .findFirst()
                    .orElse(available.getFirst());
            engine.select(match.id());
            if (engine.tray().isEmpty() && engine.remainingTiles() < Difficulty.LOOP.tileCount()) {
                return true;
            }
            if (engine.tray().size() > 4) {
                engine.useProp(PropType.GC);
            }
        }
        return false;
    }
}
