package controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.stage.Window;
import model.AchatClient;
import service.BilletService;

// Contrôleur de l'écran gestion-billets.fxml (admin et gestionnaire)
public class GestionBilletControleur {

    @FXML private TableView<AchatClient> tableAchats;
    @FXML private TableColumn<AchatClient, String> colNumeros;
    @FXML private TableColumn<AchatClient, String> colClient;
    @FXML private TableColumn<AchatClient, String> colSeance;
    @FXML private TableColumn<AchatClient, String> colNombre;

    private final BilletService service = new BilletService();

    @FXML
    public void initialize() {
        colNumeros.setCellValueFactory(ligne ->
                new SimpleStringProperty(ligne.getValue().getNumeros()));
        colClient.setCellValueFactory(ligne ->
                new SimpleStringProperty(ligne.getValue().getNomClient()));
        colSeance.setCellValueFactory(ligne ->
                new SimpleStringProperty(ligne.getValue().getSeance()));
        colNombre.setCellValueFactory(ligne ->
                new SimpleStringProperty(String.valueOf(ligne.getValue().getNombre())));

        // Double-clic sur une ligne du tableau
        tableAchats.setRowFactory(table -> {
            TableRow<AchatClient> ligne = new TableRow<>();
            ligne.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !ligne.isEmpty()) {
                    proposerAnnulation(ligne.getItem());
                }
            });
            return ligne;
        });

        rafraichir();
    }

    // Recharge la liste (aussi appelée à chaque ouverture de l'écran)
    public void rafraichir() {
        tableAchats.getItems().setAll(service.getAchatsClients());
    }

    // Demande combien de billets annuler, puis appelle le service
    private void proposerAnnulation(AchatClient achat) {
        String message = achat.getNomClient() + " a " + achat.getNombre()
                + " billet(s) valide(s) pour :\n" + achat.getSeance()
                + "\n\nCombien de billets voulez-vous annuler ?";

        Integer nombre = DialogueAnnulationControleur.demander(fenetre(), message, achat.getNombre());
        if (nombre == null) {
            return;   // la personne a cliqué sur « Retour »
        }

        int annules = service.annulerBillets(achat.getIdsBillets(), nombre);
        if (annules == nombre) {
            DialogueMessageControleur.info(fenetre(), "Succès", annules + " billet(s) annulé(s).");
        } else {
            DialogueMessageControleur.erreur(fenetre(),
                    annules + " billet(s) annulé(s) sur " + nombre + " demandé(s).");
        }
        rafraichir();
    }

    private Window fenetre() {
        return tableAchats.getScene().getWindow();
    }
}
