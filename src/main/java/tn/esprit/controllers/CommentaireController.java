package tn.esprit.controllers;

import tn.esprit.models.Event;
import tn.esprit.models.Commentaire;

import javafx.fxml.FXML;
import javafx.scene.control.Dialog;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import tn.esprit.services.CommentaireService;

import java.time.LocalDateTime;
import java.util.function.Consumer;

public class CommentaireController {
    private Event event;
    private Consumer<Void> onCommentAdded;
    private final CommentaireService commentaireService = new CommentaireService();

    @FXML private TextField commentTitleField;
    @FXML private TextArea commentContentArea;

    public void setEvent(Event event) {
        this.event = event;
    }

    public void setOnCommentAdded(Consumer<Void> onCommentAdded) {
        this.onCommentAdded = onCommentAdded;
    }

    @FXML
    private void addComment() {
        String title = commentTitleField.getText().trim();
        String content = commentContentArea.getText().trim();
        if (!title.isEmpty() && !content.isEmpty()) {
            Commentaire commentaire = new Commentaire();
            commentaire.setEvenementId(event.getId());
            commentaire.setTitre(title);
            commentaire.setContenu(content);
            commentaire.setDateActuelle(LocalDateTime.now());
            try {
                commentaireService.addCommentaire(commentaire);
                if (onCommentAdded != null) {
                    onCommentAdded.accept(null);
                }
                commentTitleField.clear();
                commentContentArea.clear();
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("Erreur lors de l'ajout du commentaire: " + e.getMessage());
            }
        } else {
            System.out.println("Comment title and content cannot be empty");
        }
    }

    @FXML
    private void insertEmoji() {
        Stage stage = (Stage) commentContentArea.getScene().getWindow();
        Dialog<String> emojiDialog = EmojiPicker.createEmojiPicker(stage);
        emojiDialog.showAndWait().ifPresent(emoji -> {
            commentContentArea.appendText(emoji);
        });
    }

}
