package dao;

import model.AchatClient;
import model.Billet;

import java.util.List;

public interface BilletDAO {
    // Acheter un billet
    boolean acheterBillet(Billet billet);

    // Lire les billets d'une séance
    List<Billet> billetsSeance(int idSeance);

    // Les billets valides de chaque client, séance par séance
    List<AchatClient> achatsClients();

    // Annuler un billet (appelle la procédure stockée annuler_billet)
    boolean annuler(int idBillet);
}
