package dao;

import model.Avis;
import model.FilmChoix;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface AvisDAO {

    // Tous les avis des clients, du plus récent au plus ancien
    List<Avis> findAll();

    // Films proposés dans la liste déroulante du formulaire d'ajout d'avis
    List<FilmChoix> findFilms();

    // Enregistre un avis. Le client est retrouvé (ou créé) grâce à son nom
    // et à sa date de naissance, le tout dans une seule transaction.
    void ajouter(int idFilm, String nomClient, LocalDate dateNaissance,
                 int note, String commentaire) throws SQLException;
}