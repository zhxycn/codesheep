package com.codesheep.engine;

import com.codesheep.model.GameStatus;
import com.codesheep.model.PropType;
import com.codesheep.model.TileType;

public sealed interface GameEvent permits GameEvent.TileSelected, GameEvent.TilesRemoved,
        GameEvent.PropUsed, GameEvent.GameEnded {
    record TileSelected(int tileId, TileType type) implements GameEvent {
    }

    record TilesRemoved(TileType type) implements GameEvent {
    }

    record PropUsed(PropType type) implements GameEvent {
    }

    record GameEnded(GameStatus status) implements GameEvent {
    }
}
