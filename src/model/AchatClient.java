package model;

import java.util.List;

// Les billets encore valides d'un client pour une séance : une ligne de l'écran « Gérer billet »
public class AchatClient {

    private final String nomClient;
    private final String seance;            // exemple : « Dune — 2028-02-28 20:00 »
    private final List<Integer> idsBillets; // numéros des billets valides

    public AchatClient(String nomClient, String seance, List<Integer> idsBillets) {
        this.nomClient = nomClient;
        this.seance = seance;
        this.idsBillets = idsBillets;
    }

    public String getNomClient() {
        return nomClient;
    }

    public String getSeance() {
        return seance;
    }

    public List<Integer> getIdsBillets() {
        return idsBillets;
    }

    // Nombre de billets valides
    public int getNombre() {
        return idsBillets.size();
    }

    // Les numéros séparés par des virgules : « 12, 13, 14 »
    public String getNumeros() {
        StringBuilder texte = new StringBuilder();
        for (int id : idsBillets) {
            if (texte.length() > 0) {
                texte.append(", ");
            }
            texte.append(id);
        }
        return texte.toString();
    }
}
