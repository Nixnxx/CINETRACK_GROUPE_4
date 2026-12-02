package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import database.DatabaseConnection;
import model.AchatClient;
import model.Billet;

public class BilletDAOImpl implements BilletDAO {

    // Acheter un billet
    @Override
    public boolean acheterBillet(Billet billet) {
        String sql = "INSERT INTO billet (id_client, id_seance, id_place, prix, remise) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, billet.getId_client());
            ps.setInt(2, billet.getId_seance());
            ps.setInt(3, billet.getId_place());
            ps.setDouble(4, billet.getPrix());
            ps.setBoolean(5, billet.isRemise());
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;   // échec, par exemple place déjà vendue
        }
    }

    // Lire les billets d'une séance
    @Override
    public List<Billet> billetsSeance(int idSeance) {
        List<Billet> billets = new ArrayList<>();
        String sql = "SELECT * FROM billet WHERE id_seance = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idSeance);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    billets.add(new Billet(
                            rs.getInt("id_billet"),
                            rs.getInt("id_client"),
                            rs.getInt("id_seance"),
                            rs.getInt("id_place"),
                            rs.getDouble("prix"),
                            rs.getBoolean("remise"),
                            rs.getTimestamp("date_achat"),
                            Billet.Statut.fromBdd(rs.getString("statut"))
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return billets;
    }

    // Les billets valides de chaque client, regroupés par séance (une ligne = un client + une séance)
    @Override
    public List<AchatClient> achatsClients() {
        List<AchatClient> achats = new ArrayList<>();
        String sql = "SELECT c.nom, f.titre, s.date_seance, s.heure, "
                + "ARRAY_AGG(b.id_billet ORDER BY b.id_billet) AS ids "
                + "FROM billet b "
                + "JOIN client c ON c.id_client = b.id_client "
                + "JOIN seance s ON s.id_seance = b.id_seance "
                + "JOIN film f ON f.id_film = s.id_film "
                + "WHERE b.statut = 'valide' "
                + "GROUP BY c.id_client, c.nom, s.id_seance, f.titre, s.date_seance, s.heure "
                + "ORDER BY MAX(b.id_billet) DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Integer[] numeros = (Integer[]) rs.getArray("ids").getArray();
                String seance = rs.getString("titre") + " — "
                        + rs.getDate("date_seance").toLocalDate() + " "
                        + rs.getTime("heure").toLocalTime();
                achats.add(new AchatClient(rs.getString("nom"), seance,
                        new ArrayList<>(Arrays.asList(numeros))));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return achats;
    }

    // Annuler un billet : appel de la procédure stockée annuler_billet
    @Override
    public boolean annuler(int idBillet) {
        String sql = "CALL annuler_billet(?)";

        try (Connection con = DatabaseConnection.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setInt(1, idBillet);
            cs.execute();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;   // billet introuvable ou déjà annulé
        }
    }
}
