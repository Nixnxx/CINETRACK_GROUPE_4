package model;

/*
  StatFilm : une ligne du tableau « Détail par film » du tableau de bord manager.
  Ce n'est pas une table de la base : les valeurs viennent d'une requête qui
  regroupe les billets valides de chaque film et ses avis.
 */
public class StatFilm {

    private final int    idFilm;
    private final String titre;
    private final int    nbBillets;      // billets valides vendus
    private final double ca;             // chiffre d'affaires (remise déjà déduite)
    private final Double noteMoyenne;    // moyenne des avis, null s'il n'y a aucun avis
    private final int    nbAvis;

    public StatFilm(int idFilm, String titre, int nbBillets, double ca,
                    Double noteMoyenne, int nbAvis) {
        this.idFilm      = idFilm;
        this.titre       = titre;
        this.nbBillets   = nbBillets;
        this.ca          = ca;
        this.noteMoyenne = noteMoyenne;
        this.nbAvis      = nbAvis;
    }

    public int    getIdFilm()      { return idFilm; }
    public String getTitre()       { return titre; }
    public int    getNbBillets()   { return nbBillets; }
    public double getCa()          { return ca; }
    public Double getNoteMoyenne() { return noteMoyenne; }
    public int    getNbAvis()      { return nbAvis; }
}
