package tn.esprit.controllers;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Callback;
import tn.esprit.models.CommentReport;
import tn.esprit.models.CommentReport.ReportStatus;
import tn.esprit.services.CommentReportService;
import tn.esprit.services.CommentaireService;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Contrôleur pour la gestion des commentaires signalés
 */
public class ReportedCommentsController {
    
    @FXML private ListView<CommentReport> reportedCommentsListView;
    @FXML private Label reportCountLabel;
    @FXML private ComboBox<String> filterComboBox;
    
    private final CommentReportService reportService = new CommentReportService();
    private final CommentaireService commentaireService = new CommentaireService();
    
    /**
     * Initialise le contrôleur
     */
    @FXML
    public void initialize() {
        // Configurer la liste des commentaires signalés
        reportedCommentsListView.setCellFactory(new ReportCellFactory());
        
        // Configurer le filtre
        filterComboBox.getItems().addAll("Tous", "En attente", "Examinés", "Rejetés");
        filterComboBox.setValue("En attente");
        filterComboBox.setOnAction(e -> loadReports());
        
        // Charger les commentaires signalés
        loadReports();
    }
    
    /**
     * Charge les commentaires signalés en fonction du filtre sélectionné
     */
    private void loadReports() {
        List<CommentReport> reports;
        
        String filter = filterComboBox.getValue();
        switch (filter) {
            case "En attente":
                reports = reportService.getPendingReports();
                break;
            case "Examinés":
                reports = reportService.getAllReports().stream()
                        .filter(r -> r.getStatus() == ReportStatus.REVIEWED)
                        .toList();
                break;
            case "Rejetés":
                reports = reportService.getAllReports().stream()
                        .filter(r -> r.getStatus() == ReportStatus.DISMISSED)
                        .toList();
                break;
            default:
                reports = reportService.getAllReports();
                break;
        }
        
        reportedCommentsListView.getItems().clear();
        reportedCommentsListView.getItems().addAll(reports);
        
        // Mettre à jour le compteur
        reportCountLabel.setText(String.valueOf(reports.size()));
    }
    
    /**
     * Marque un signalement comme examiné
     * @param report Le signalement à marquer
     */
    private void markAsReviewed(CommentReport report) {
        boolean success = reportService.updateReportStatus(report.getId(), ReportStatus.REVIEWED);
        if (success) {
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Le signalement a été marqué comme examiné.");
            loadReports();
        } else {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de mettre à jour le statut du signalement.");
        }
    }
    
    /**
     * Marque un signalement comme rejeté
     * @param report Le signalement à marquer
     */
    private void dismissReport(CommentReport report) {
        boolean success = reportService.updateReportStatus(report.getId(), ReportStatus.DISMISSED);
        if (success) {
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Le signalement a été rejeté.");
            loadReports();
        } else {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de mettre à jour le statut du signalement.");
        }
    }
    
    /**
     * Supprime un commentaire signalé
     * @param report Le signalement du commentaire à supprimer
     */
    private void deleteComment(CommentReport report) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, 
                "Voulez-vous vraiment supprimer ce commentaire ? Cette action est irréversible.", 
                ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                boolean success = commentaireService.deleteCommentaire(report.getCommentId());
                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "Succès", "Le commentaire a été supprimé avec succès.");
                    loadReports();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de supprimer le commentaire.");
                }
            }
        });
    }
    
    /**
     * Affiche une alerte
     * @param type Le type d'alerte
     * @param title Le titre de l'alerte
     * @param message Le message de l'alerte
     */
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.showAndWait();
    }
    
    /**
     * Classe interne pour afficher les signalements dans une liste
     */
    private class ReportCellFactory implements Callback<ListView<CommentReport>, ListCell<CommentReport>> {
        @Override
        public ListCell<CommentReport> call(ListView<CommentReport> param) {
            return new ReportCell();
        }
    }
    
    /**
     * Classe interne pour afficher un signalement dans une cellule de liste
     */
    private class ReportCell extends ListCell<CommentReport> {
        private final VBox content = new VBox(10);
        private final Label reporterLabel = new Label();
        private final Label reasonLabel = new Label();
        private final Label commentLabel = new Label();
        private final Label authorLabel = new Label();
        private final Label dateLabel = new Label();
        private final Label statusLabel = new Label();
        private final HBox buttonsBox = new HBox(10);
        
        public ReportCell() {
            // Configurer les styles
            content.setPadding(new Insets(10));
            content.getStyleClass().add("report-cell");
            
            reporterLabel.getStyleClass().add("reporter-label");
            reasonLabel.getStyleClass().add("reason-label");
            commentLabel.getStyleClass().add("comment-label");
            commentLabel.setWrapText(true);
            authorLabel.getStyleClass().add("author-label");
            dateLabel.getStyleClass().add("date-label");
            statusLabel.getStyleClass().add("status-label");
            
            // Configurer les boutons
            Button reviewButton = new Button("Marquer comme examiné");
            reviewButton.getStyleClass().add("review-button");
            reviewButton.setOnAction(e -> markAsReviewed(getItem()));
            
            Button dismissButton = new Button("Rejeter");
            dismissButton.getStyleClass().add("dismiss-button");
            dismissButton.setOnAction(e -> dismissReport(getItem()));
            
            Button deleteButton = new Button("Supprimer le commentaire");
            deleteButton.getStyleClass().add("delete-button");
            deleteButton.setOnAction(e -> deleteComment(getItem()));
            
            buttonsBox.getChildren().addAll(reviewButton, dismissButton, deleteButton);
            buttonsBox.setAlignment(Pos.CENTER_RIGHT);
            
            // Ajouter les éléments au conteneur
            content.getChildren().addAll(reporterLabel, reasonLabel, commentLabel, authorLabel, dateLabel, statusLabel, buttonsBox);
            VBox.setVgrow(commentLabel, Priority.ALWAYS);
        }
        
        @Override
        protected void updateItem(CommentReport report, boolean empty) {
            super.updateItem(report, empty);
            
            if (empty || report == null) {
                setGraphic(null);
            } else {
                // Mettre à jour les labels avec les informations du signalement
                reporterLabel.setText("Signalé par : " + report.getReporterName());
                reasonLabel.setText("Raison : " + report.getReason());
                commentLabel.setText("Commentaire : " + report.getCommentContent());
                authorLabel.setText("Auteur du commentaire : " + report.getCommentAuthor());
                
                // Formater la date
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm");
                dateLabel.setText("Date du signalement : " + report.getCreatedAt().format(formatter));
                
                // Afficher le statut
                String statusText;
                String statusStyle;
                switch (report.getStatus()) {
                    case PENDING:
                        statusText = "En attente";
                        statusStyle = "-fx-text-fill: #e67e22; -fx-font-weight: bold;";
                        break;
                    case REVIEWED:
                        statusText = "Examiné";
                        statusStyle = "-fx-text-fill: #27ae60; -fx-font-weight: bold;";
                        break;
                    case DISMISSED:
                        statusText = "Rejeté";
                        statusStyle = "-fx-text-fill: #7f8c8d; -fx-font-weight: bold;";
                        break;
                    default:
                        statusText = "Inconnu";
                        statusStyle = "-fx-text-fill: #000000;";
                        break;
                }
                statusLabel.setText("Statut : " + statusText);
                statusLabel.setStyle(statusStyle);
                
                // Afficher ou masquer les boutons en fonction du statut
                boolean isPending = report.getStatus() == ReportStatus.PENDING;
                buttonsBox.getChildren().get(0).setVisible(isPending); // reviewButton
                buttonsBox.getChildren().get(0).setManaged(isPending);
                buttonsBox.getChildren().get(1).setVisible(isPending); // dismissButton
                buttonsBox.getChildren().get(1).setManaged(isPending);
                
                setGraphic(content);
            }
        }
    }
}
