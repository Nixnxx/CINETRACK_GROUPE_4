package model;

/*
  FilmChoix – un film (id + titre) proposé dans la liste déroulante
  du formulaire d'ajout d'avis. toString() renvoie le titre : c'est
  ce que la ComboBox affiche.
 */
public class FilmChoix {

    private final int    idFilm;
    private final String titre;

    public FilmChoix(int idFilm, String titre) {
        this.idFilm = idFilm;
        this.titre  = titre;
    }

    public int    getIdFilm() { return idFilm; }
    public String getTitre()  { return titre; }

    @Override
    public String toString() {
        return titre;
    }
}