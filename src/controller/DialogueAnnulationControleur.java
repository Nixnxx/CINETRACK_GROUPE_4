package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;

/*
  DialogueAnnulationControleur : contrôleur de la fenêtre dialogue-annulation.fxml.
  Elle demande combien de billets annuler (de 1 jusqu'au maximum possible).
  Utilisation :
      Integer nombre = DialogueAnnulationControleur.demander(fenetre, "message", 3);
      if (nombre != null) { ... }   // null = la personne a cliqué sur « Retour »
 */
public class DialogueAnnulationControleur {

    // Éléments de l'écran (les noms correspondent aux fx:id de dialogue-annulation.fxml)
    @FXML private Label labelMessage;
    @FXML private Spinner<Integer> spinnerNombre;

    private Stage fenetre;
    private Integer reponse = null;

    // Retourne le nombre choisi, ou null si la personne annule
    public static Integer demander(Window parent, String message, int maximum) {
        try {
            FXMLLoader chargeur = new FXMLLoader(
                    DialogueAnnulationControleur.class.getResource("/view/dialogue-annulation.fxml"));
            Parent racine = chargeur.load();
            DialogueAnnulationControleur controleur = chargeur.getController();
            return controleur.ouvrir(parent, racine, message, maximum);
        } catch (IOException e) {
            throw new RuntimeException("Impossible de charger dialogue-annulation.fxml", e);
        }
    }

    private Integer ouvrir(Window parent, Parent racine, String message, int maximum) {
        labelMessage.setText(message);
        spinnerNombre.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, maximum, 1));

        fenetre = new Stage();
        if (parent != null) {
            fenetre.initOwner(parent);
            fenetre.initModality(Modality.WINDOW_MODAL);
        } else {
            fenetre.initModality(Modality.APPLICATION_MODAL);
        }
        fenetre.setResizable(false);
        fenetre.setTitle("Annuler des billets");
        fenetre.setScene(new Scene(racine));
        fenetre.showAndWait();   // attend la fermeture
        return reponse;
    }

    // =========================================================
    //  Boutons (appelés par dialogue-annulation.fxml)
    // =========================================================
    @FXML
    private void onValider() {
        reponse = spinnerNombre.getValue();
        fenetre.close();
    }

    @FXML
    private void onRetour() {
        fenetre.close();
    }
}
