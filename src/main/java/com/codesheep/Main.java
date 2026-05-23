package com.codesheep;

import com.codesheep.ui.CodeSheepView;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Scene;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Main extends Application {
    @Override
    public void start(Stage stage) {
        var view = new CodeSheepView();
        var scene = new Scene(view, 980, 900);
        scene.getStylesheets().add(Main.class.getResource("/theme.css").toExternalForm());
        stage.setTitle("CODE_SHEEP");
        stage.setScene(scene);
        stage.setMinWidth(980);
        stage.setMinHeight(900);
        stage.show();

        var arguments = getParameters().getRaw();
        if (arguments.size() == 2 && arguments.getFirst().startsWith("--preview")) {
            if ("--preview".equals(arguments.getFirst())) {
                view.startPreview();
            } else if ("--preview-levels".equals(arguments.getFirst())) {
                view.showLevelSelectPreview();
            } else if ("--preview-result".equals(arguments.getFirst())) {
                view.showWinPreview();
            }
            Platform.runLater(() -> snapshotAndExit(view, Path.of(arguments.get(1))));
        }
    }

    private void snapshotAndExit(CodeSheepView view, Path output) {
        var image = new WritableImage(980, 900);
        view.snapshot(null, image);
        try {
            var parent = output.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", output.toFile());
            System.out.println("Preview written to " + output.toAbsolutePath());
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to write preview image.", exception);
        } finally {
            Platform.exit();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
