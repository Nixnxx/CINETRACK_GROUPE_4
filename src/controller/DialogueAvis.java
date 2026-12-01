package controller;

import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.stage.Window;
import javafx.util.StringConverter;
import model.FilmChoix;
import service.AvisService;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Optional;

/*
  DialogueAvis : fenêtre de saisie d'un avis client (gestionnaire / admin).
  Construite en Java (pas de FXML) : on l'ouvre depuis n'importe quel écran avec

      boolean ajoute = new DialogueAvis().afficher(fenetreParente);

  Renvoie true si un avis a été enregistré (pour rafraîchir le tableau ensuite).
 */
public class DialogueAvis {

    // STRICT + "uuuu" : refuse les dates qui n'existent pas (ex. 31/02/2000)
    private static final DateTimeFormatter FORMAT_JOUR =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final AvisService service = new AvisService();

    public boolean afficher(Window proprietaire) {
        Dialog<ButtonType> dialogue = new Dialog<>();
        dialogue.setTitle("Ajouter un avis client");
        dialogue.setHeaderText("Saisir l'avis d'un client sur un film");

        if (proprietaire != null) {
            dialogue.initOwner(proprietaire);
        }

        // Thème sombre de CinéTrack pour le formulaire (fichier css/dialogue-avis.css)
        URL feuilleStyle = getClass().getResource("/css/dialogue-avis.css");
        if (feuilleStyle != null) {
            dialogue.getDialogPane().getStylesheets().add(feuilleStyle.toExternalForm());
        }

        ButtonType boutonEnregistrer = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialogue.getDialogPane().getButtonTypes().addAll(boutonEnregistrer, ButtonType.CANCEL);

        // ----- Champs du formulaire -----
        ComboBox<FilmChoix> comboFilm = new ComboBox<>();
        List<FilmChoix> films = service.getFilms();
        comboFilm.getItems().setAll(films);
        comboFilm.setPromptText("Choisir un film");
        comboFilm.setMaxWidth(Double.MAX_VALUE);

        TextField champNom = new TextField();
        champNom.setPromptText("Nom et prénom du client");

        DatePicker champNaissance = new DatePicker();
        champNaissance.setPromptText("jj/mm/aaaa");
        champNaissance.setMaxWidth(Double.MAX_VALUE);
        champNaissance.setConverter(new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate date) {
                return date == null ? "" : date.format(FORMAT_JOUR);
            }

            @Override
            public LocalDate fromString(String texte) {
                if (texte == null || texte.isBlank()) {
                    return null;
                }
                try {
                    return LocalDate.parse(texte.trim(), FORMAT_JOUR);
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        });
        // Impossible de choisir une date de naissance dans le futur
        champNaissance.setDayCellFactory(selecteur -> new DateCell() {
            @Override
            public void updateItem(LocalDate jour, boolean vide) {
                super.updateItem(jour, vide);
                setDisable(vide || jour.isAfter(LocalDate.now()));
            }
        });

        Spinner<Integer> champNote = new Spinner<>(0, 10, 5);
        champNote.setMaxWidth(Double.MAX_VALUE);

        TextArea champCommentaire = new TextArea();
        champCommentaire.setPromptText("Commentaire (facultatif)");
        champCommentaire.setPrefRowCount(4);
        champCommentaire.setWrapText(true);

        Label labelErreur = new Label();
        labelErreur.setStyle("-fx-text-fill: #ef4444; -fx-font-weight: bold;");
        labelErreur.setWrapText(true);
        labelErreur.setVisible(false);
        labelErreur.setManaged(false);

        // ----- Mise en page -----
        GridPane grille = new GridPane();
        grille.setHgap(12);
        grille.setVgap(10);
        grille.setPadding(new Insets(15));
        grille.addRow(0, new Label("Film *"), comboFilm);
        grille.addRow(1, new Label("Nom du client *"), champNom);
        grille.addRow(2, new Label("Date de naissance *"), champNaissance);
        grille.addRow(3, new Label("Note (sur 10) *"), champNote);
        grille.addRow(4, new Label("Commentaire"), champCommentaire);
        grille.add(labelErreur, 0, 5, 2, 1);
        GridPane.setHgrow(comboFilm, Priority.ALWAYS);
        GridPane.setHgrow(champNom, Priority.ALWAYS);
        GridPane.setHgrow(champNaissance, Priority.ALWAYS);
        GridPane.setHgrow(champNote, Priority.ALWAYS);
        GridPane.setHgrow(champCommentaire, Priority.ALWAYS);
        dialogue.getDialogPane().setContent(grille);

        // ----- Bouton Enregistrer -----
        Button boutonOk = (Button) dialogue.getDialogPane().lookupButton(boutonEnregistrer);
        if (films.isEmpty()) {
            boutonOk.setDisable(true);
            afficherErreur(labelErreur, "Aucun film en base : ajoutez d'abord un film.");
        }

        // Le filtre s'exécute AVANT la fermeture : si la saisie est invalide,
        // on consomme l'événement et la fenêtre reste ouverte avec le message d'erreur.
        boutonOk.addEventFilter(ActionEvent.ACTION, evenement -> {
            // On lit le texte de la zone de saisie (et pas getValue()) : la valeur du
            // DatePicker n'est validée qu'à la perte du focus, ce qui peut échapper ici.
            LocalDate naissance = champNaissance.getConverter()
                    .fromString(champNaissance.getEditor().getText());
            if (naissance == null) {
                afficherErreur(labelErreur, "Date de naissance invalide (format jj/mm/aaaa).");
                evenement.consume();
                return;
            }

            try {
                service.ajouterAvis(
                        comboFilm.getValue(),
                        champNom.getText(),
                        naissance,
                        champNote.getValue(),
                        champCommentaire.getText());
            } catch (IllegalArgumentException | IllegalStateException e) {
                afficherErreur(labelErreur, e.getMessage());
                evenement.consume();
            } catch (RuntimeException e) {
                e.printStackTrace();
                afficherErreur(labelErreur, "Erreur inattendue, l'avis n'a pas été enregistré.");
                evenement.consume();
            }
        });

        Optional<ButtonType> resultat = dialogue.showAndWait();
        return resultat.isPresent() && resultat.get() == boutonEnregistrer;
    }

    private void afficherErreur(Label labelErreur, String message) {
        labelErreur.setText(message);
        labelErreur.setVisible(true);
        labelErreur.setManaged(true);
        if (labelErreur.getScene() != null) {
            labelErreur.getScene().getWindow().sizeToScene();
        }
    }
}
