package service;

import dao.AvisDAO;
import dao.AvisDAOImpl;
import dao.StatistiquesDAO;
import dao.StatistiquesDAOImpl;
import model.Avis;
import model.Billet;
import model.StatFilm;
import model.StatJour;

import java.util.List;

/*
  StatistiquesService : données du tableau de bord (réservé au manager).
  Chaque méthode vérifie d'abord que l'utilisateur connecté est bien manager,
  même si le bouton du menu est déjà caché aux autres rôles.
 */
public class StatistiquesService {

    private final StatistiquesDAO statistiquesDao = new StatistiquesDAOImpl();
    private final AvisDAO avisDao = new AvisDAOImpl();

    // Lance IllegalStateException si l'utilisateur connecté n'est pas manager
    public void verifierManager() {
        if (!UtilisateurService.estManagerConnecte()) {
            throw new IllegalStateException("Action réservée au manager.");
        }
    }

    public double getCaTotal() {
        verifierManager();
        return statistiquesDao.caTotal();
    }

    public int getNbBilletsValides() {
        verifierManager();
        return statistiquesDao.nbBillets(Billet.Statut.VALIDE);
    }

    public int getNbBilletsAnnules() {
        verifierManager();
        return statistiquesDao.nbBillets(Billet.Statut.ANNULE);
    }

    public List<StatFilm> getStatsParFilm() {
        verifierManager();
        return statistiquesDao.statsParFilm();
    }

    public List<StatJour> getCaParJour(int nbJours) {
        verifierManager();
        return statistiquesDao.caParJour(nbJours);
    }

    public List<Avis> getAvis() {
        verifierManager();
        return avisDao.findAll();
    }
}
