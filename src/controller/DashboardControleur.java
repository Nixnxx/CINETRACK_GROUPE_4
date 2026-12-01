package controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import model.Avis;
import model.StatFilm;
import model.StatJour;
import service.StatistiquesService;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/*
  DashboardControleur : contrôleur de l'écran dashboard.fxml (réservé au manager).
  JavaFX le crée (fx:controller), remplit les champs @FXML, puis appelle initialize().
  L'écran est en lecture seule : chiffres clés, graphiques du chiffre d'affaires,
  détail par film et avis des clients (filtrables par film).
 */
public class DashboardControleur {

    private static final String TOUS_LES_FILMS = "Tous les films";
    private static final int NB_JOURS_GRAPHIQUE = 30;

    // Chiffres clés
    @FXML private Label labelCa;
    @FXML private Label labelBillets;
    @FXML private Label labelAnnules;
    @FXML private Label labelNoteMoyenne;

    // Graphiques
    @FXML private BarChart<String, Number> graphiqueFilms;
    @FXML private LineChart<String, Number> graphiqueJours;

    // Détail par film
    @FXML private TableView<StatFilm> tableFilms;
    @FXML private TableColumn<StatFilm, String> colFilm;
    @FXML private TableColumn<StatFilm, String> colBillets;
    @FXML private TableColumn<StatFilm, String> colCa;
    @FXML private TableColumn<StatFilm, String> colNote;
    @FXML private TableColumn<StatFilm, String> colNbAvis;

    // Avis des clients
    @FXML private ComboBox<String> comboFilm;
    @FXML private Label labelResumeAvis;
    @FXML private TableView<Avis> tableAvis;
    @FXML private TableColumn<Avis, String> colAvisFilm;
    @FXML private TableColumn<Avis, String> colAvisClient;
    @FXML private TableColumn<Avis, String> colAvisNote;
    @FXML private TableColumn<Avis, String> colAvisCommentaire;
    @FXML private TableColumn<Avis, String> colAvisDate;

    private final StatistiquesService service = new StatistiquesService();
    private final ObservableList<StatFilm> donneesFilms = FXCollections.observableArrayList();
    private final ObservableList<Avis> donneesAvis = FXCollections.observableArrayList();
    private final DateTimeFormatter formatJour = DateTimeFormatter.ofPattern("dd/MM");

    private List<Avis> tousLesAvis = new ArrayList<>();

    // Appelée automatiquement par JavaFX une fois le FXML chargé
    @FXML
    public void initialize() {
        colFilm.setCellValueFactory(ligne ->
                new SimpleStringProperty(ligne.getValue().getTitre()));
        colBillets.setCellValueFactory(ligne ->
                new SimpleStringProperty(String.valueOf(ligne.getValue().getNbBillets())));
        colCa.setCellValueFactory(ligne ->
                new SimpleStringProperty(String.format("%.2f €", ligne.getValue().getCa())));
        colNote.setCellValueFactory(ligne -> {
            Double note = ligne.getValue().getNoteMoyenne();
            return new SimpleStringProperty(note == null ? "—" : String.format("%.1f / 10", note));
        });
        colNbAvis.setCellValueFactory(ligne ->
                new SimpleStringProperty(String.valueOf(ligne.getValue().getNbAvis())));
        tableFilms.setItems(donneesFilms);

        colAvisFilm.setCellValueFactory(ligne ->
                new SimpleStringProperty(ligne.getValue().getTitreFilm()));
        colAvisClient.setCellValueFactory(ligne ->
                new SimpleStringProperty(ligne.getValue().getNomClient()));
        colAvisNote.setCellValueFactory(ligne ->
                new SimpleStringProperty(ligne.getValue().getNote() + " / 10"));
        colAvisCommentaire.setCellValueFactory(ligne ->
                new SimpleStringProperty(ligne.getValue().getCommentaire()));
        colAvisDate.setCellValueFactory(ligne ->
                new SimpleStringProperty(ligne.getValue().getDateFormatee()));
        tableAvis.setItems(donneesAvis);

        comboFilm.setOnAction(e -> filtrerAvis());

        chargerDonnees();
    }

    // =========================================================
    //  Action du bouton (appelée par dashboard.fxml)
    // =========================================================
    @FXML
    private void onRafraichir() {
        chargerDonnees();
    }

    // Appelée par PrincipaleControleur à chaque ouverture de l'écran (chiffres à jour)
    public void rafraichir() {
        chargerDonnees();
    }

    // =========================================================
    //  Logique de l'écran
    // =========================================================
    private void chargerDonnees() {
        // Chiffres clés
        labelCa.setText(String.format("%.2f €", service.getCaTotal()));
        labelBillets.setText(String.valueOf(service.getNbBilletsValides()));
        labelAnnules.setText(String.valueOf(service.getNbBilletsAnnules()));

        // Détail par film + graphiques
        List<StatFilm> stats = service.getStatsParFilm();
        donneesFilms.setAll(stats);
        remplirGraphiqueFilms(stats);
        remplirGraphiqueJours(service.getCaParJour(NB_JOURS_GRAPHIQUE));

        // Avis
        tousLesAvis = service.getAvis();
        labelNoteMoyenne.setText(tousLesAvis.isEmpty()
                ? "—" : String.format("%.1f / 10", moyenne(tousLesAvis)));
        remplirComboFilms();
        filtrerAvis();
    }

    private void remplirGraphiqueFilms(List<StatFilm> stats) {
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        for (StatFilm stat : stats) {
            serie.getData().add(new XYChart.Data<>(stat.getTitre(), stat.getCa()));
        }
        graphiqueFilms.getData().clear();
        graphiqueFilms.getData().add(serie);
    }

    private void remplirGraphiqueJours(List<StatJour> jours) {
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        for (StatJour jour : jours) {
            serie.getData().add(new XYChart.Data<>(jour.getJour().format(formatJour), jour.getCa()));
        }
        graphiqueJours.getData().clear();
        graphiqueJours.getData().add(serie);
    }

    // La liste déroulante ne propose que les films qui ont au moins un avis
    private void remplirComboFilms() {
        String choixPrecedent = comboFilm.getValue();

        Set<String> titres = new LinkedHashSet<>();
        for (Avis avis : tousLesAvis) {
            titres.add(avis.getTitreFilm());
        }
        List<String> choix = new ArrayList<>();
        choix.add(TOUS_LES_FILMS);
        choix.addAll(titres);
        comboFilm.getItems().setAll(choix);

        // On garde le film choisi après un rafraîchissement s'il existe encore
        if (choixPrecedent != null && choix.contains(choixPrecedent)) {
            comboFilm.setValue(choixPrecedent);
        } else {
            comboFilm.setValue(TOUS_LES_FILMS);
        }
    }

    // Affiche seulement les avis du film choisi et recalcule la moyenne
    private void filtrerAvis() {
        String choix = comboFilm.getValue();
        List<Avis> filtres = new ArrayList<>();

        for (Avis avis : tousLesAvis) {
            if (choix == null || TOUS_LES_FILMS.equals(choix) || choix.equals(avis.getTitreFilm())) {
                filtres.add(avis);
            }
        }
        donneesAvis.setAll(filtres);

        if (filtres.isEmpty()) {
            labelResumeAvis.setText("Aucun avis");
        } else {
            labelResumeAvis.setText(String.format("Moyenne : %.1f / 10  (%d avis)",
                    moyenne(filtres), filtres.size()));
        }
    }

    private double moyenne(List<Avis> liste) {
        int somme = 0;
        for (Avis avis : liste) {
            somme = somme + avis.getNote();
        }
        return (double) somme / liste.size();
    }
}
