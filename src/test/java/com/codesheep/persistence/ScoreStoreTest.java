package com.codesheep.persistence;

import com.codesheep.model.Difficulty;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ScoreStoreTest {
    @Test
    void firstChapterStartsUnlockedAndCompletionAdvancesProgress(@TempDir Path directory) {
        var store = new ScoreStore(directory.resolve("records.properties"));

        assertTrue(store.isUnlocked(Difficulty.HELLO));
        assertTrue(store.isUnlocked(Difficulty.DEBUG));
        assertFalse(store.isUnlocked(Difficulty.COMPILE));

        store.submit(Difficulty.DEBUG, 100, 15);

        assertTrue(store.isCompleted(Difficulty.DEBUG));
        assertTrue(store.isUnlocked(Difficulty.COMPILE));
    }
}
