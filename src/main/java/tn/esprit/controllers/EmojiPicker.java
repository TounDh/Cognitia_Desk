package tn.esprit.controllers;



import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class EmojiPicker {
    private static final String[] EMOJIS = {
            "😊", "😂", "😍", "👍", "👎", "❤️", "🎉", "😢", "😡", "😎",
            "🙌", "😇", "🤓", "😜", "😳", "🙈", "🙉", "🙊", "💪", "✨"
    };

    public static Dialog<String> createEmojiPicker(Stage owner) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Choisir un Emoji");
        dialog.setHeaderText("Sélectionnez un emoji à ajouter");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        int row = 0, col = 0;
        for (String emoji : EMOJIS) {
            Button emojiButton = new Button(emoji);
            emojiButton.setStyle("-fx-font-size: 20px; -fx-padding: 5px;");
            emojiButton.setOnAction(e -> dialog.setResult(emoji));
            grid.add(emojiButton, col, row);
            col++;
            if (col > 4) {
                col = 0;
                row++;
            }
        }

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(javafx.scene.control.ButtonType.CANCEL);
        dialog.initOwner(owner);

        return dialog;
    }
}