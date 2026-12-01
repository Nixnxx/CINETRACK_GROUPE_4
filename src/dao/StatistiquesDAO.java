package dao;

import model.Billet;
import model.StatFilm;
import model.StatJour;

import java.util.List;

public interface StatistiquesDAO {

    // Chiffre d'affaires total : somme des prix des billets valides
    double caTotal();

    // Nombre de billets ayant ce statut (valide ou annulé)
    int nbBillets(Billet.Statut statut);

    // Billets valides et CA de chaque film, du plus rentable au moins rentable
    // (un film sans vente apparaît quand même, avec 0 billet et 0 € de CA)
    List<StatFilm> statsParFilm();

    // CA par jour d'achat sur les nbJours derniers jours (jours sans vente absents)
    List<StatJour> caParJour(int nbJours);
}
