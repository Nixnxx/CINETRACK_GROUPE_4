package service;

import dao.AvisDAO;
import dao.AvisDAOImpl;
import dao.LogDAO;
import model.FilmChoix;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/*
  AvisService : ajout manuel d'un avis client (par un gestionnaire ou un admin).
  Toutes les vérifications sont faites ici, pas seulement dans le formulaire :
  le service reste sûr même s'il est appelé depuis un autre écran.
  Les erreurs de saisie sont signalées par une IllegalArgumentException,
  les erreurs de base de données par une IllegalStateException.
 */
public class AvisService {

    private static final int LONGUEUR_MAX_NOM = 100;
    private static final int LONGUEUR_MAX_COMMENTAIRE = 1000;
    private static final int AGE_MAX = 120;

    private final AvisDAO avisDAO = new AvisDAOImpl();

    // Films proposés dans le formulaire
    public List<FilmChoix> getFilms() {
        return avisDAO.findFilms();
    }

    public void ajouterAvis(FilmChoix film, String nomClient, LocalDate dateNaissance,
                            int note, String commentaire) {

        // Sécurité : seuls l'admin et le gestionnaire peuvent ajouter un avis
        String role = LogDAO.getRoleActuel();
        if (!"admin".equalsIgnoreCase(role) && !"gestionnaire".equalsIgnoreCase(role)) {
            throw new IllegalStateException("Action réservée à l'admin et au gestionnaire.");
        }

        if (film == null) {
            throw new IllegalArgumentException("Choisissez un film.");
        }

        // Nettoyage : espaces en début/fin et espaces multiples
        String nom = nomClient == null ? "" : nomClient.trim().replaceAll("\\s+", " ");
        if (nom.isEmpty()) {
            throw new IllegalArgumentException("Le nom du client est obligatoire.");
        }
        if (nom.length() > LONGUEUR_MAX_NOM) {
            throw new IllegalArgumentException("Le nom est trop long (" + LONGUEUR_MAX_NOM + " caractères maximum).");
        }

        if (dateNaissance == null) {
            throw new IllegalArgumentException("La date de naissance est obligatoire.");
        }
        if (!dateNaissance.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La date de naissance doit être dans le passé.");
        }
        if (dateNaissance.isBefore(LocalDate.now().minusYears(AGE_MAX))) {
            throw new IllegalArgumentException("La date de naissance est incohérente.");
        }

        if (note < 0 || note > 10) {
            throw new IllegalArgumentException("La note doit être comprise entre 0 et 10.");
        }

        String texte = commentaire == null ? "" : commentaire.trim();
        if (texte.length() > LONGUEUR_MAX_COMMENTAIRE) {
            throw new IllegalArgumentException("Le commentaire est trop long ("
                    + LONGUEUR_MAX_COMMENTAIRE + " caractères maximum).");
        }

        try {
            avisDAO.ajouter(film.getIdFilm(), nom, dateNaissance, note,
                    texte.isEmpty() ? null : texte);
        } catch (SQLException e) {
            // 23505 = violation de UNIQUE (id_film, id_client)
            if ("23505".equals(e.getSQLState())) {
                throw new IllegalStateException("Ce client a déjà donné un avis sur ce film.", e);
            }
            throw new IllegalStateException("Erreur lors de l'enregistrement de l'avis : " + e.getMessage(), e);
        }
    }
}
