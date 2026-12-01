package dao;

import database.DatabaseConnection;
import model.Billet;
import model.StatFilm;
import model.StatJour;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/*
  StatistiquesDAOImpl – requêtes de statistiques (SQL uniquement, aucune règle métier).
  Seuls les billets au statut 'valide' comptent dans le chiffre d'affaires.
 */
public class StatistiquesDAOImpl implements StatistiquesDAO {

    @Override
    public double caTotal() {
        String sql = "SELECT COALESCE(SUM(prix), 0) FROM billet WHERE statut = 'valide'";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int nbBillets(Billet.Statut statut) {
        String sql = "SELECT COUNT(*) FROM billet WHERE statut = ?::statut_billet";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, statut.getValeurBdd());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<StatFilm> statsParFilm() {
        List<StatFilm> stats = new ArrayList<>();
        String sql = "SELECT f.id_film, f.titre, "
                + "COUNT(b.id_billet) AS nb_billets, "
                + "COALESCE(SUM(b.prix), 0) AS ca, "
                + "(SELECT ROUND(AVG(a.note), 1) FROM avis a WHERE a.id_film = f.id_film) AS note_moyenne, "
                + "(SELECT COUNT(*) FROM avis a WHERE a.id_film = f.id_film) AS nb_avis "
                + "FROM film f "
                + "LEFT JOIN seance s ON s.id_film = f.id_film "
                + "LEFT JOIN billet b ON b.id_seance = s.id_seance AND b.statut = 'valide' "
                + "GROUP BY f.id_film, f.titre "
                + "ORDER BY ca DESC, f.titre";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                double note = rs.getDouble("note_moyenne");
                Double noteMoyenne = rs.wasNull() ? null : note;   // null = aucun avis

                stats.add(new StatFilm(
                        rs.getInt("id_film"),
                        rs.getString("titre"),
                        rs.getInt("nb_billets"),
                        rs.getDouble("ca"),
                        noteMoyenne,
                        rs.getInt("nb_avis")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stats;
    }

    @Override
    public List<StatJour> caParJour(int nbJours) {
        List<StatJour> jours = new ArrayList<>();
        String sql = "SELECT date_achat::date AS jour, SUM(prix) AS ca "
                + "FROM billet "
                + "WHERE statut = 'valide' AND date_achat::date >= CURRENT_DATE - ? "
                + "GROUP BY jour "
                + "ORDER BY jour";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, nbJours);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    jours.add(new StatJour(
                            rs.getDate("jour").toLocalDate(),
                            rs.getDouble("ca")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return jours;
    }
}
