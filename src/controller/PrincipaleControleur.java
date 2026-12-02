package controller;

import dao.LogDAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.io.IOException;

/*
  PrincipaleControleur : contrôleur de la fenêtre principale (principale.fxml).
  Il affiche le bon rôle, cache les sections selon le rôle (admin, gestionnaire, manager),
  charge les écrans FXML dans la zone centrale et passe de l'un à l'autre.
  Le manager n'a accès qu'au tableau de bord des statistiques.
  L'admin et le gestionnaire peuvent ajouter l'avis d'un client (accès rapide).
 */
public class PrincipaleControleur {

    // Éléments de l'écran (les noms correspondent aux fx:id de principale.fxml)
    @FXML private Label badge;
    @FXML private Label labelStatut;
    @FXML private Label sousTitreAccueil;
    @FXML private StackPane zoneCentrale;
    @FXML private VBox ecranAccueil;
    @FXML private VBox sectionGestion;
    @FXML private VBox sectionAdmin;
    @FXML private VBox sectionManager;
    @FXML private Button btnFilms;
    @FXML private Button btnSeances;
    @FXML private Button btnBilletterie;
    @FXML private Button btnGestionBillets;
    @FXML private Button btnLogs;
    @FXML private Button btnUtilisateurs;
    @FXML private Button btnClients;
    @FXML private Button btnDashboard;

    private String role;
    private Button btnActif = null;

    // Un écran par section (comme le CardLayout en Swing)
    private Pane ecranFilms;          // admin et gestionnaire
    private Pane ecranSeances;        // admin et gestionnaire
    private Pane ecranBilletterie;    // admin et gestionnaire
    private Pane ecranGestionBillets; // admin et gestionnaire
    private Pane ecranLogs;           // admin uniquement
    private Pane ecranUtilisateurs;   // admin uniquement
    private Pane ecranClients;        // admin uniquement
    private Pane ecranDashboard;      // manager uniquement

    private FilmControleur controleurFilms;
    private SeanceControleur controleurSeances;
    private BilletControleur controleurBilletterie;
    private GestionBilletControleur controleurGestionBillets;  // admin et gestionnaire
    private LogControleur controleurLogs;                    // admin uniquement
    private UtilisateurControleur controleurUtilisateurs;    // admin uniquement
    private ClientControleur controleurClients;              // admin uniquement
    private DashboardControleur controleurDashboard;         // manager uniquement

    // Appelée automatiquement par JavaFX une fois le FXML chargé
    @FXML
    public void initialize() {
        role = LogDAO.getRoleActuel();

        // Badge du rôle
        badge.setText(role.toUpperCase());
        if (estAdmin()) {
            badge.getStyleClass().add("badge-admin");
        } else {
            badge.getStyleClass().add("badge-gestionnaire");
        }

        // Texte de l'écran d'accueil
        String texte = "Connecté en tant que : " + role;
        if (estAdmin()) {
            texte = texte + "  —  Accès complet";
            sousTitreAccueil.getStyleClass().add("role-admin");
        } else if (estManager()) {
            texte = texte + "  —  Accès aux statistiques";
            sousTitreAccueil.getStyleClass().add("role-gestionnaire");
        } else {
            texte = texte + "  —  Accès standard";
            sousTitreAccueil.getStyleClass().add("role-gestionnaire");
        }
        sousTitreAccueil.setText(texte);

        // Navigation films / séances / billetterie : pas pour le manager
        sectionGestion.setVisible(!estManager());
        sectionGestion.setManaged(!estManager());

        // La section Administration n'existe que pour l'admin
        sectionAdmin.setVisible(estAdmin());
        sectionAdmin.setManaged(estAdmin());

        // La section Manager n'existe que pour le manager
        sectionManager.setVisible(estManager());
        sectionManager.setManaged(estManager());

        // Chargement des écrans décrits en FXML (jamais pour le manager)
        if (!estManager()) {
            FXMLLoader chargeur = chargerFxml("films.fxml");
            ecranFilms = chargeur.getRoot();
            controleurFilms = chargeur.getController();

            chargeur = chargerFxml("seances.fxml");
            ecranSeances = chargeur.getRoot();
            controleurSeances = chargeur.getController();

            chargeur = chargerFxml("billetterie.fxml");
            ecranBilletterie = chargeur.getRoot();
            controleurBilletterie = chargeur.getController();

            chargeur = chargerFxml("gestion-billets.fxml");
            ecranGestionBillets = chargeur.getRoot();
            controleurGestionBillets = chargeur.getController();

            zoneCentrale.getChildren().addAll(ecranFilms, ecranSeances, ecranBilletterie, ecranGestionBillets);

            if (estAdmin()) {
                chargeur = chargerFxml("logs.fxml");
                ecranLogs = chargeur.getRoot();
                controleurLogs = chargeur.getController();

                chargeur = chargerFxml("utilisateurs.fxml");
                ecranUtilisateurs = chargeur.getRoot();
                controleurUtilisateurs = chargeur.getController();

                chargeur = chargerFxml("clients.fxml");
                ecranClients = chargeur.getRoot();
                controleurClients = chargeur.getController();

                zoneCentrale.getChildren().addAll(ecranLogs, ecranUtilisateurs, ecranClients);
            }
        }

        mettreAJourStatut("CinéTrack prêt  |  Rôle : " + role);

        // Le manager arrive directement sur le tableau de bord
        if (estManager()) {
            onDashboard();
        } else {
            afficherVue("ACCUEIL");
        }
    }

    private boolean estAdmin() {
        return "admin".equals(role);
    }

    private boolean estManager() {
        return "manager".equalsIgnoreCase(role);
    }

    // L'ajout manuel d'un avis est réservé à l'admin et au gestionnaire
    private boolean peutAjouterAvis() {
        return estAdmin() || "gestionnaire".equalsIgnoreCase(role);
    }

    // Charge un écran décrit en FXML : le FXMLLoader crée le contrôleur (fx:controller).
    // On récupère ensuite l'écran avec getRoot() et le contrôleur avec getController().
    private FXMLLoader chargerFxml(String fichier) {
        try {
            FXMLLoader chargeur = new FXMLLoader(getClass().getResource("/view/" + fichier));
            chargeur.load();
            return chargeur;
        } catch (IOException e) {
            throw new RuntimeException("Impossible de charger " + fichier, e);
        }
    }

    // =========================================================
    //  Boutons du menu de gauche (appelés par principale.fxml)
    //  Les boutons sont cachés au manager, et chaque méthode
    //  refuse aussi l'accès par sécurité.
    // =========================================================
    @FXML
    private void onFilms() {
        if (estManager()) return;
        afficherVue("FILMS");
        setActif(btnFilms);
    }

    @FXML
    private void onSeances() {
        if (estManager()) return;
        afficherVue("SEANCES");
        setActif(btnSeances);
    }

    @FXML
    private void onBilletterie() {
        if (estManager()) return;
        afficherVue("BILLETTERIE");
        setActif(btnBilletterie);
    }

    @FXML
    private void onGestionBillets() {
        if (estManager()) return;
        afficherVue("GESTION_BILLETS");
        setActif(btnGestionBillets);
    }

    @FXML
    private void onLogs() {
        if (!estAdmin()) return;
        afficherVue("LOGS");
        setActif(btnLogs);
    }

    @FXML
    private void onUtilisateurs() {
        if (!estAdmin()) return;
        afficherVue("UTILISATEURS");
        setActif(btnUtilisateurs);
    }

    @FXML
    private void onClients() {
        if (!estAdmin()) return;
        afficherVue("CLIENTS");
        setActif(btnClients);
    }

    // Tableau de bord du manager : l'écran est chargé au premier appel,
    // puis simplement rafraîchi aux ouvertures suivantes (chiffres et avis à jour).
    @FXML
    private void onDashboard() {
        if (!estManager()) {
            return;
        }
        if (ecranDashboard == null) {
            if (getClass().getResource("/view/dashboard.fxml") == null) {
                mettreAJourStatut("Tableau de bord indisponible : /view/dashboard.fxml introuvable.");
                return;
            }
            FXMLLoader chargeur = chargerFxml("dashboard.fxml");
            ecranDashboard = chargeur.getRoot();
            controleurDashboard = chargeur.getController();
            zoneCentrale.getChildren().add(ecranDashboard);
        } else if (controleurDashboard != null) {
            controleurDashboard.rafraichir();
        }
        afficherVue("DASHBOARD");
        setActif(btnDashboard);
    }

    @FXML
    private void onRechercheGenre() {
        if (estManager()) return;
        afficherVue("FILMS");
        setActif(btnFilms);
        controleurFilms.ouvrirRechercheGenre();
    }

    @FXML
    private void onPlanning() {
        if (estManager()) return;
        afficherVue("SEANCES");
        setActif(btnSeances);
        controleurSeances.chargerPlanningAujourdhui();
    }

    // Ouvre le formulaire d'ajout d'un avis client (admin et gestionnaire)
    @FXML
    private void onAjouterAvis() {
        if (!peutAjouterAvis()) return;

        if (new DialogueAvis().afficher(fenetre())) {
            mettreAJourStatut("Avis client enregistré  |  Rôle : " + role);
            DialogueMessageControleur.info(fenetre(), "Succès", "Avis enregistré avec succès !");

            // Un nouveau client a pu être créé : on met à jour l'écran Clients (admin)
            if (controleurClients != null) {
                controleurClients.rafraichir();
            }
        }
    }

    @FXML
    private void onAPropos() {
        DialogueMessageControleur.info(fenetre(), "À propos",
                "CinéTrack v1.0\nApplication de gestion de cinéma\nBTS SIO SLAM — 1ère année");
    }

    // =========================================================
    //  Navigation
    // =========================================================
    // Met en évidence le bouton du menu choisi
    private void setActif(Button btn) {
        if (btnActif != null) {
            btnActif.getStyleClass().remove("actif");
        }
        btnActif = btn;
        btn.getStyleClass().add("actif");
    }

    // Affiche un seul écran et cache les autres
    public void afficherVue(String nomVue) {
        if (nomVue.equals("LOGS") && controleurLogs != null) {
            controleurLogs.rafraichir();            // pour voir les logs les plus récents
        }
        if (nomVue.equals("CLIENTS") && controleurClients != null) {
            controleurClients.rafraichir();         // achats récents à jour
        }
        if (nomVue.equals("BILLETTERIE") && controleurBilletterie != null) {
            controleurBilletterie.rafraichir();     // séances à jour à chaque ouverture
        }
        if (nomVue.equals("GESTION_BILLETS") && controleurGestionBillets != null) {
            controleurGestionBillets.rafraichir();  // liste des billets à jour
        }
        montrerEcran(ecranAccueil, nomVue.equals("ACCUEIL"));
        montrerEcran(ecranFilms, nomVue.equals("FILMS"));
        montrerEcran(ecranSeances, nomVue.equals("SEANCES"));
        montrerEcran(ecranBilletterie, nomVue.equals("BILLETTERIE"));
        montrerEcran(ecranGestionBillets, nomVue.equals("GESTION_BILLETS"));
        montrerEcran(ecranLogs, nomVue.equals("LOGS"));
        montrerEcran(ecranUtilisateurs, nomVue.equals("UTILISATEURS"));
        montrerEcran(ecranClients, nomVue.equals("CLIENTS"));
        montrerEcran(ecranDashboard, nomVue.equals("DASHBOARD"));
    }

    private void montrerEcran(Pane ecran, boolean visible) {
        if (ecran != null) {          // null si l'écran est réservé à un autre rôle
            ecran.setVisible(visible);
            ecran.setManaged(visible);
        }
    }

    public void mettreAJourStatut(String message) {
        labelStatut.setText(message);
    }

    // Fenêtre propriétaire des boîtes de dialogue (null tant que l'écran n'est pas affiché)
    private Window fenetre() {
        if (labelStatut.getScene() == null) {
            return null;
        }
        return labelStatut.getScene().getWindow();
    }
}