package dao;

import database.DatabaseConnection;
import model.Avis;
import model.FilmChoix;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AvisDAOImpl implements AvisDAO {

    @Override
    public List<Avis> findAll() {
        List<Avis> avis = new ArrayList<>();
        String sql = "SELECT a.id_avis, a.id_film, f.titre, c.nom, "
                + "a.note, a.commentaire, a.date_avis "
                + "FROM avis a "
                + "JOIN film f ON f.id_film = a.id_film "
                + "JOIN client c ON c.id_client = a.id_client "
                + "ORDER BY a.date_avis DESC, a.id_avis DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("date_avis");
                avis.add(new Avis(
                        rs.getInt("id_avis"),
                        rs.getInt("id_film"),
                        rs.getString("titre"),
                        rs.getString("nom"),
                        rs.getInt("note"),
                        rs.getString("commentaire"),
                        ts != null ? ts.toLocalDateTime() : null));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return avis;
    }

    @Override
    public List<FilmChoix> findFilms() {
        List<FilmChoix> films = new ArrayList<>();
        String sql = "SELECT id_film, titre FROM film ORDER BY titre";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                films.add(new FilmChoix(rs.getInt("id_film"), rs.getString("titre")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return films;
    }

    @Override
    public void ajouter(int idFilm, String nomClient, LocalDate dateNaissance,
                        int note, String commentaire) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection()) {
            // Transaction : soit le client ET l'avis sont enregistrés, soit rien
            con.setAutoCommit(false);
            try {
                int idClient = trouverOuCreerClient(con, nomClient, dateNaissance);
                insererAvis(con, idFilm, idClient, note, commentaire);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // Réutilise le client s'il existe déjà (même nom + même date de naissance),
    // sinon le crée. Évite les doublons dans la table client.
    private int trouverOuCreerClient(Connection con, String nom, LocalDate dateNaissance)
            throws SQLException {
        String select = "SELECT id_client FROM client "
                + "WHERE LOWER(nom) = LOWER(?) AND date_naissance = ?";
        try (PreparedStatement ps = con.prepareStatement(select)) {
            ps.setString(1, nom);
            ps.setDate(2, Date.valueOf(dateNaissance));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_client");
                }
            }
        }

        String insert = "INSERT INTO client (nom, date_naissance) VALUES (?, ?) RETURNING id_client";
        try (PreparedStatement ps = con.prepareStatement(insert)) {
            ps.setString(1, nom);
            ps.setDate(2, Date.valueOf(dateNaissance));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_client");
                }
            }
        }
        throw new SQLException("Impossible de créer le client.");
    }

    private void insererAvis(Connection con, int idFilm, int idClient,
                             int note, String commentaire) throws SQLException {
        String sql = "INSERT INTO avis (id_film, id_client, note, commentaire) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idFilm);
            ps.setInt(2, idClient);
            ps.setInt(3, note);
            ps.setString(4, commentaire);   // null accepté (colonne facultative)
            ps.executeUpdate();
        }
    }
}