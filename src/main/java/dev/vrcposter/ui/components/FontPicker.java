package dev.vrcposter.ui.components;

import dev.vrcposter.ApplicationController;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;

/** Dropdown of imported poster fonts with a button to import another one. */
public class FontPicker extends VBox {
    private static final Logger log = LoggerFactory.getLogger(FontPicker.class);
    /** ComboBox item standing for the system default font. */
    private static final String DEFAULT = "";

    private final ApplicationController controller;
    private final ComboBox<String> fonts = new ComboBox<>();
    private final Label errorLabel = new Label();

    public FontPicker(Stage stage, ApplicationController controller) {
        super(4);
        this.controller = controller;

        fonts.setMaxWidth(Double.MAX_VALUE);
        fonts.setAccessibleText("Poster font");
        fonts.setConverter(new StringConverter<>() {
            @Override
            public String toString(String fileName) {
                if (fileName == null || fileName.isEmpty()) return "System default";
                return fileName.substring(0, fileName.lastIndexOf('.'));
            }

            @Override
            public String fromString(String text) {
                return text;
            }
        });
        HBox.setHgrow(fonts, Priority.ALWAYS);
        var current = controller.getPosterModel().getFont();
        refresh(current != null ? current.fileName() : DEFAULT);
        fonts.setOnAction(e -> {
            String picked = fonts.getValue();
            if (picked == null) return;
            showError(null);
            controller.selectFont(picked.isEmpty() ? null : picked);
            if (!picked.isEmpty() && controller.getPosterModel().getFont() == null) {
                showError("Font could not be loaded. The system default is used.");
            }
        });

        var importButton = new Button("Import…");
        importButton.getStyleClass().addAll("button", "secondary");
        importButton.setAccessibleText("Import a font file");
        importButton.setOnAction(e -> importFont(stage));

        var row = new HBox(8, new Label("Font"), fonts, importButton);
        row.setAlignment(Pos.CENTER_LEFT);

        errorLabel.setStyle("-fx-text-fill: color-destructive; -fx-font-size: 11px;");
        errorLabel.setWrapText(true);
        showError(null);

        getChildren().addAll(row, errorLabel);
    }

    private void importFont(Stage stage) {
        var chooser = new FileChooser();
        chooser.setTitle("Import font");
        chooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Font files (*.ttf, *.otf)", "*.ttf", "*.otf", "*.TTF", "*.OTF"));
        File file = chooser.showOpenDialog(stage);
        if (file == null) return;
        showError(null);
        try {
            refresh(controller.importFont(file.toPath()));
        } catch (IOException e) {
            log.warn("Font import failed: {}", file, e);
            showError("Font could not be imported. Use a TTF or OTF font file.");
        }
    }

    /** Reloads the list and shows {@code selected} without firing the selection handler. */
    private void refresh(String selected) {
        var handler = fonts.getOnAction();
        fonts.setOnAction(null);
        fonts.getItems().setAll(DEFAULT);
        fonts.getItems().addAll(controller.listFonts());
        fonts.setValue(selected);
        fonts.setOnAction(handler);
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(message != null);
        errorLabel.setManaged(message != null);
    }
}
