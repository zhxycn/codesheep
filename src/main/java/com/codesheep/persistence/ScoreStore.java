package com.codesheep.persistence;

import com.codesheep.model.Difficulty;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ScoreStore {
    private final Path path;
    private final Properties scores = new Properties();

    public ScoreStore() {
        this(Path.of("data", "records.properties"));
    }

    public ScoreStore(Path path) {
        this.path = path;
        load();
    }

    public BestScore bestFor(Difficulty difficulty) {
        int score = readNumber(difficulty.name() + ".score");
        int seconds = readNumber(difficulty.name() + ".seconds");
        return new BestScore(score, seconds);
    }

    public boolean submit(Difficulty difficulty, int score, int seconds) {
        var best = bestFor(difficulty);
        boolean newBest = best.score() < score
                || best.score() == score && (best.seconds() == 0 || best.seconds() > seconds);
        if (newBest) {
            scores.setProperty(difficulty.name() + ".score", Integer.toString(score));
            scores.setProperty(difficulty.name() + ".seconds", Integer.toString(seconds));
        }
        scores.setProperty(difficulty.name() + ".completed", "true");
        save();
        return newBest;
    }

    public boolean isCompleted(Difficulty difficulty) {
        return Boolean.parseBoolean(scores.getProperty(difficulty.name() + ".completed", "false"));
    }

    public boolean isUnlocked(Difficulty difficulty) {
        return difficulty.ordinal() < 4 || isCompleted(Difficulty.values()[difficulty.ordinal() - 1]);
    }

    public int completedCount() {
        int completed = 0;
        for (var difficulty : Difficulty.values()) {
            if (isCompleted(difficulty)) {
                completed++;
            }
        }
        return completed;
    }

    private void load() {
        if (!Files.isRegularFile(path)) {
            return;
        }
        try (InputStream input = Files.newInputStream(path)) {
            scores.load(input);
        } catch (IOException ignored) {
            scores.clear();
        }
    }

    private int readNumber(String key) {
        try {
            return Math.max(0, Integer.parseInt(scores.getProperty(key, "0")));
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private void save() {
        try {
            var parent = path.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (OutputStream output = Files.newOutputStream(path)) {
                scores.store(output, "Code Sheep local best scores");
            }
        } catch (IOException ignored) {
            // A read-only launch should not prevent gameplay.
        }
    }

    public record BestScore(int score, int seconds) {
        public String display() {
            return score == 0 ? "暂无纪录" : score + " 分 / " + seconds + " 秒";
        }
    }
}
