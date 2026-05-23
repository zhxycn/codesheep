package com.codesheep.ui;

import com.codesheep.engine.GameEngine;
import com.codesheep.engine.GameEvent;
import com.codesheep.model.Difficulty;
import com.codesheep.model.GameStatus;
import com.codesheep.model.PropType;
import com.codesheep.model.TileType;
import com.codesheep.persistence.ScoreStore;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Line;
import javafx.util.Duration;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.materialdesign2.MaterialDesignA;
import org.kordamp.ikonli.materialdesign2.MaterialDesignB;
import org.kordamp.ikonli.materialdesign2.MaterialDesignC;
import org.kordamp.ikonli.materialdesign2.MaterialDesignH;
import org.kordamp.ikonli.materialdesign2.MaterialDesignR;
import org.kordamp.ikonli.materialdesign2.MaterialDesignS;
import org.kordamp.ikonli.materialdesign2.MaterialDesignU;

import java.util.EnumMap;
import java.util.Map;

public final class CodeSheepView extends StackPane {
    private static final int BOARD_WIDTH = 900;
    private static final int BOARD_HEIGHT = 525;

    private final ScoreStore scores = new ScoreStore();
    private final GameEngine engine = new GameEngine(this::onEvent);
    private final Map<TileType, Image> images = new EnumMap<>(TileType.class);
    private final Pane board = new Pane();
    private final HBox tray = new HBox(10);
    private final Label score = new Label("0000");
    private final Label remaining = new Label("000");
    private final Label clock = new Label("00:00");
    private final Label toast = new Label();
    private final Label levelName = new Label();
    private final VBox boot = new VBox(28);
    private final VBox levelSelect = new VBox(22);
    private final StackPane result = new StackPane();
    private final EnumMap<PropType, Button> toolButtons = new EnumMap<>(PropType.class);
    private boolean record;

    public CodeSheepView() {
        getStyleClass().add("root-pane");
        preloadImages();
        buildLayout();
        buildBoot();
        buildLevelSelect();
        var ticker = new Timeline(new KeyFrame(Duration.seconds(1), event -> refreshStats()));
        ticker.setCycleCount(Timeline.INDEFINITE);
        ticker.play();
        showBoot();
    }

    public void startPreview() {
        begin(Difficulty.THREAD, 14);
    }

    public void showLevelSelectPreview() {
        showLevelSelect();
    }

    public void showWinPreview() {
        begin(Difficulty.DEBUG, 14);
        record = true;
        showResult(true);
    }

    private void preloadImages() {
        for (var type : TileType.values()) {
            var resource = getClass().getResource(type.imagePath());
            if (resource == null) {
                throw new IllegalStateException("Missing logo resource " + type.imagePath());
            }
            images.put(type, new Image(resource.toExternalForm(), 128, 128, true, true));
        }
    }

    private void buildLayout() {
        var header = new HBox(16);
        header.getStyleClass().add("header");
        header.setAlignment(Pos.CENTER_LEFT);
        var mark = new Label(">_");
        mark.getStyleClass().add("mark");
        var brand = new Label("CODE_SHEEP");
        brand.getStyleClass().add("brand");
        var spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(mark, brand, spacer,
                statChip("T", clock), statChip("#", remaining), statChip("S", score));

        board.setPrefSize(BOARD_WIDTH, BOARD_HEIGHT);
        board.setMaxSize(BOARD_WIDTH, BOARD_HEIGHT);
        board.getStyleClass().add("board");
        var boardWrap = new StackPane(board);
        boardWrap.setPrefHeight(BOARD_HEIGHT);

        var trayHeader = new HBox();
        trayHeader.setAlignment(Pos.CENTER_LEFT);
        levelName.getStyleClass().add("level-name");
        var capacity = new Label("[ 7 ]");
        capacity.getStyleClass().add("capacity");
        var headerGap = new Region();
        HBox.setHgrow(headerGap, Priority.ALWAYS);
        trayHeader.getChildren().addAll(levelName, headerGap, capacity);

        tray.getStyleClass().add("tray");
        tray.setAlignment(Pos.CENTER);
        tray.setPrefHeight(92);

        var tools = new HBox(10);
        tools.setAlignment(Pos.CENTER);
        addTool(tools, PropType.UNDO, MaterialDesignU.UNDO_VARIANT, "ROLLBACK");
        addTool(tools, PropType.REFACTOR, MaterialDesignS.SHUFFLE_VARIANT, "REFACTOR");
        addTool(tools, PropType.GC, MaterialDesignB.BACKSPACE_OUTLINE, "GC");
        var hint = iconButton(MaterialDesignH.HELP_CIRCLE_OUTLINE, "TRACE");
        hint.getStyleClass().add("active-tool");
        hint.setOnAction(event -> showHint());
        var levels = iconButton(MaterialDesignC.CLOSE, "ABORT");
        levels.setOnAction(event -> showLevelSelect());
        tools.getChildren().addAll(control(hint, "TRACE"), control(levels, "ABORT"));

        toast.getStyleClass().add("toast");
        toast.setVisible(false);
        toast.setManaged(false);

        var content = new VBox(14, header, boardWrap, trayHeader, tray, tools);
        content.setPadding(new Insets(25, 40, 22, 40));
        content.setAlignment(Pos.TOP_CENTER);
        getChildren().addAll(content, toast, result, levelSelect, boot);
        StackPane.setAlignment(toast, Pos.TOP_CENTER);
        StackPane.setMargin(toast, new Insets(86, 0, 0, 0));
        result.setVisible(false);
        result.setManaged(false);
    }

    private void addTool(HBox tools, PropType type, Ikon icon, String tooltip) {
        var button = iconButton(icon, tooltip);
        button.setOnAction(event -> activateTool(type));
        toolButtons.put(type, button);
        tools.getChildren().add(control(button, tooltip.toUpperCase()));
    }

    private VBox control(Button button, String caption) {
        var label = new Label(caption);
        label.getStyleClass().add("tool-caption");
        var box = new VBox(6, button, label);
        box.getStyleClass().add("tool-control");
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private Button iconButton(Ikon icon, String tooltip) {
        var glyph = FontIcon.of(icon, 22);
        glyph.getStyleClass().add("material-icon");
        var button = new Button();
        button.setGraphic(glyph);
        button.getStyleClass().add("tool-button");
        button.setTooltip(new Tooltip(tooltip));
        return button;
    }

    private VBox statChip(String caption, Label value) {
        var label = new Label(caption);
        label.getStyleClass().add("chip-label");
        value.getStyleClass().add("chip-value");
        var chip = new VBox(1, label, value);
        chip.getStyleClass().add("stat-chip");
        chip.setAlignment(Pos.CENTER);
        return chip;
    }

    private void buildBoot() {
        boot.getStyleClass().add("boot-screen");
        boot.setAlignment(Pos.CENTER);
        var title = new Label("CODE_SHEEP");
        title.getStyleClass().add("menu-title");
        var cursor = new Label("_");
        cursor.getStyleClass().add("cursor");
        var titleRow = new HBox(10, title, cursor);
        titleRow.setAlignment(Pos.CENTER);

        var logos = new HBox(14);
        logos.setAlignment(Pos.CENTER);
        for (var type : new TileType[]{TileType.JAVA, TileType.PYTHON, TileType.JAVASCRIPT, TileType.GO}) {
            var shell = new StackPane(image(type, 48));
            shell.getStyleClass().add("menu-logo");
            logos.getChildren().add(shell);
        }
        var start = new Button("START");
        start.getStyleClass().add("start-button");
        start.setOnAction(event -> showLevelSelect());
        boot.getChildren().addAll(titleRow, logos, start);
    }

    private void buildLevelSelect() {
        levelSelect.getChildren().clear();
        levelSelect.getStyleClass().add("level-select");
        levelSelect.setAlignment(Pos.TOP_CENTER);
        levelSelect.setPadding(new Insets(48, 70, 42, 70));
        var back = iconButton(MaterialDesignA.ARROW_LEFT, "BOOT");
        back.getStyleClass().add("back-button");
        back.setOnAction(event -> showBoot());
        var heading = new Label("LEVEL_SELECT");
        heading.getStyleClass().add("select-title");
        var progress = new Label("%02d / 12".formatted(scores.completedCount()));
        progress.getStyleClass().add("progress");
        var gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        var header = new HBox(20, back, heading, gap, progress);
        header.setAlignment(Pos.CENTER_LEFT);
        var chapters = new VBox(20,
                chapter("BOOT", 0),
                chapter("BUILD", 4),
                chapter("DEPLOY", 8));
        chapters.getStyleClass().add("chapters");
        levelSelect.getChildren().addAll(header, chapters);
    }

    private VBox chapter(String title, int start) {
        var caption = new Label(title + " // %02d-%02d".formatted(start + 1, start + 4));
        caption.getStyleClass().add("chapter-label");
        var row = new HBox(12);
        row.getStyleClass().add("chapter-row");
        for (int index = start; index < start + 4; index++) {
            row.getChildren().add(levelButton(Difficulty.values()[index]));
        }
        return new VBox(9, caption, row);
    }

    private Button levelButton(Difficulty difficulty) {
        var number = new Label("%02d".formatted(difficulty.ordinal() + 1));
        number.getStyleClass().add("choice-number");
        var name = new Label(difficulty.title().toUpperCase().replace(' ', '_'));
        name.getStyleClass().add("choice-title");
        String state = scores.isCompleted(difficulty) ? "PASS" : scores.isUnlocked(difficulty)
                ? "%03d".formatted(difficulty.tileCount()) : "LOCK";
        var size = new Label(state);
        size.getStyleClass().add("choice-meta");
        var content = new VBox(9, number, name, size);
        content.setAlignment(Pos.CENTER_LEFT);
        var button = new Button();
        button.setGraphic(content);
        button.getStyleClass().add("level-button");
        button.setDisable(!scores.isUnlocked(difficulty));
        if (scores.isCompleted(difficulty)) {
            button.getStyleClass().add("complete");
        }
        button.setTooltip(new Tooltip(scores.bestFor(difficulty).display()));
        button.setOnAction(event -> begin(difficulty, System.nanoTime()));
        return button;
    }

    private void begin(Difficulty difficulty, long seed) {
        record = false;
        boot.setVisible(false);
        boot.setManaged(false);
        levelSelect.setVisible(false);
        levelSelect.setManaged(false);
        result.setVisible(false);
        result.setManaged(false);
        engine.start(difficulty, seed);
        levelName.setText("LVL_%02d".formatted(difficulty.ordinal() + 1));
        refresh();
    }

    private void refresh() {
        refreshBoard();
        refreshTray();
        refreshStats();
        for (var prop : PropType.values()) {
            var enabled = engine.remaining(prop) > 0 && (prop != PropType.GC || !engine.tray().isEmpty());
            toolButtons.get(prop).setDisable(!enabled);
        }
        if (engine.status() == GameStatus.WON || engine.status() == GameStatus.LOST) {
            showResult(engine.status() == GameStatus.WON);
        }
    }

    private void refreshBoard() {
        board.getChildren().clear();
        addGrid();
        for (var tile : engine.visibleTiles()) {
            var card = card(tile.type(), engine.isAvailable(tile.id()));
            card.setUserData(Integer.toString(tile.id()));
            card.relocate(tile.x(), tile.y());
            if (engine.isAvailable(tile.id())) {
                card.setOnMouseClicked(event -> {
                    engine.select(tile.id());
                    refresh();
                });
            }
            board.getChildren().add(card);
        }
    }

    private void addGrid() {
        for (int x = 18; x < BOARD_WIDTH; x += 32) {
            var line = new Line(x, 0, x, BOARD_HEIGHT);
            line.getStyleClass().add("grid-line");
            line.setMouseTransparent(true);
            board.getChildren().add(line);
        }
        for (int y = 14; y < BOARD_HEIGHT; y += 32) {
            var line = new Line(0, y, BOARD_WIDTH, y);
            line.getStyleClass().add("grid-line");
            line.setMouseTransparent(true);
            board.getChildren().add(line);
        }
    }

    private void refreshTray() {
        tray.getChildren().clear();
        for (int index = 0; index < GameEngine.SLOT_CAPACITY; index++) {
            var slot = new StackPane();
            slot.getStyleClass().add("slot");
            if (index < engine.tray().size()) {
                slot.getChildren().add(image(engine.tray().get(index), 48));
                slot.getStyleClass().add("filled");
            }
            tray.getChildren().add(slot);
        }
    }

    private StackPane card(TileType type, boolean available) {
        var card = new StackPane(image(type, 52));
        card.getStyleClass().add("tile");
        if (!available) {
            card.getStyleClass().add("blocked");
        } else {
            card.setAccessibleText(type.label());
        }
        return card;
    }

    private ImageView image(TileType type, double size) {
        var view = new ImageView(images.get(type));
        view.setFitWidth(size);
        view.setFitHeight(size);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        return view;
    }

    private void refreshStats() {
        score.setText("%04d".formatted(engine.score()));
        remaining.setText("%03d".formatted(engine.remainingTiles()));
        int seconds = engine.elapsedSeconds();
        clock.setText("%02d:%02d".formatted(seconds / 60, seconds % 60));
    }

    private void activateTool(PropType type) {
        if (engine.useProp(type)) {
            refresh();
        }
    }

    private void showHint() {
        var target = engine.hintedTile();
        if (target.isEmpty()) {
            showToast("TRACE::NO_TARGET");
            return;
        }
        board.getChildren().stream()
                .filter(node -> Integer.toString(target.getAsInt()).equals(node.getUserData()))
                .findFirst()
                .ifPresent(this::pulse);
    }

    private void pulse(Node node) {
        var pulse = new ScaleTransition(Duration.millis(300), node);
        pulse.setByX(0.08);
        pulse.setByY(0.08);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(4);
        node.getStyleClass().add("hinted");
        pulse.setOnFinished(event -> node.getStyleClass().remove("hinted"));
        pulse.play();
    }

    private void onEvent(GameEvent event) {
        switch (event) {
            case GameEvent.TileSelected ignored -> {
            }
            case GameEvent.TilesRemoved removed -> showToast("COMPILE::" + removed.type().label().toUpperCase());
            case GameEvent.PropUsed used -> showToast(propOutput(used.type()));
            case GameEvent.GameEnded ended -> {
                if (ended.status() == GameStatus.WON) {
                    record = scores.submit(engine.difficulty(), engine.score(), engine.elapsedSeconds());
                }
            }
        }
    }

    private void showResult(boolean won) {
        result.getChildren().clear();
        result.getStyleClass().add("result-overlay");
        var status = new Label(won ? "TESTS::ALL_PASSED" : "RUNTIME::EXCEPTION");
        status.getStyleClass().add("result-status");
        var title = new Label(won ? "ACCEPTED" : "SLOT_OVERFLOW");
        title.getStyleClass().add(won ? "win-title" : "lose-title");
        var stage = resultMetric("STAGE", "LVL_%02d".formatted(engine.difficulty().ordinal() + 1));
        var points = resultMetric("SCORE", "%04d".formatted(engine.score()));
        var elapsed = resultMetric("TIME", clock.getText());
        var metrics = new HBox(10, stage, points, elapsed);
        metrics.setAlignment(Pos.CENTER);
        var best = new Label(record ? "BENCHMARK::UPDATED" : won ? "BUILD::DONE" : "RETRY::AVAILABLE");
        best.getStyleClass().add("result-detail");
        var again = iconButton(MaterialDesignR.RESTART, "RETRY");
        again.getStyleClass().add("secondary-button");
        again.setOnAction(event -> begin(engine.difficulty(), System.nanoTime()));
        var choose = iconButton(MaterialDesignH.HOME_OUTLINE, "LEVELS");
        choose.getStyleClass().add("secondary-button");
        choose.setOnAction(event -> showLevelSelect());
        var actions = new HBox(12);
        actions.setAlignment(Pos.CENTER);
        if (won && hasNextLevel()) {
            var next = new Button("RUN NEXT", FontIcon.of(MaterialDesignA.ARROW_RIGHT, 17));
            next.getStyleClass().add("next-button");
            next.setContentDisplay(ContentDisplay.RIGHT);
            next.setGraphicTextGap(10);
            next.setOnAction(event -> begin(Difficulty.values()[engine.difficulty().ordinal() + 1],
                    System.nanoTime()));
            actions.getChildren().add(next);
        }
        actions.getChildren().addAll(again, choose);
        var modal = new VBox(18, status, title, metrics, best, actions);
        modal.getStyleClass().add("result-card");
        modal.setAlignment(Pos.CENTER);
        result.getChildren().add(modal);
        result.setManaged(true);
        result.setVisible(true);
    }

    private VBox resultMetric(String caption, String value) {
        var key = new Label(caption);
        key.getStyleClass().add("result-key");
        var data = new Label(value);
        data.getStyleClass().add("result-value");
        var box = new VBox(4, key, data);
        box.getStyleClass().add("result-metric");
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private boolean hasNextLevel() {
        return engine.difficulty().ordinal() + 1 < Difficulty.values().length;
    }

    private String propOutput(PropType type) {
        return switch (type) {
            case UNDO -> "ROLLBACK::OK";
            case REFACTOR -> "REFACTOR::DONE";
            case GC -> "GC::COLLECTED";
        };
    }

    private void showBoot() {
        engine.returnToMenu();
        result.setVisible(false);
        result.setManaged(false);
        levelSelect.setManaged(false);
        levelSelect.setVisible(false);
        boot.setManaged(true);
        boot.setVisible(true);
    }

    private void showLevelSelect() {
        engine.returnToMenu();
        result.setVisible(false);
        result.setManaged(false);
        boot.setManaged(false);
        boot.setVisible(false);
        buildLevelSelect();
        levelSelect.setManaged(true);
        levelSelect.setVisible(true);
    }

    private void showToast(String message) {
        toast.setText(message);
        toast.setManaged(true);
        toast.setVisible(true);
        toast.setOpacity(1);
        var fade = new FadeTransition(Duration.millis(220), toast);
        fade.setDelay(Duration.millis(700));
        fade.setToValue(0);
        fade.setOnFinished(event -> {
            toast.setVisible(false);
            toast.setManaged(false);
        });
        fade.playFromStart();
    }
}
