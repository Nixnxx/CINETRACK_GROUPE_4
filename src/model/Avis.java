package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/*
  Avis – avis d'un client sur un film (note sur 10 + commentaire).
 */
public class Avis {

    private static final DateTimeFormatter FORMAT_DATE =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final int           idAvis;
    private final int           idFilm;
    private final String        titreFilm;     // venu de la jointure avec film
    private final String        nomClient;     // venu de la jointure avec client
    private final int           note;
    private final String        commentaire;
    private final LocalDateTime dateAvis;

    public Avis(int idAvis, int idFilm, String titreFilm, String nomClient,
                int note, String commentaire, LocalDateTime dateAvis) {
        this.idAvis      = idAvis;
        this.idFilm      = idFilm;
        this.titreFilm   = titreFilm;
        this.nomClient   = nomClient;
        this.note        = note;
        this.commentaire = commentaire;
        this.dateAvis    = dateAvis;
    }

    public int           getIdAvis()      { return idAvis; }
    public int           getIdFilm()      { return idFilm; }
    public String        getTitreFilm()   { return titreFilm; }
    public String        getNomClient()   { return nomClient; }
    public int           getNote()        { return note; }
    public String        getCommentaire() { return commentaire; }
    public LocalDateTime getDateAvis()    { return dateAvis; }

    public String getDateFormatee() {
        return dateAvis != null ? dateAvis.format(FORMAT_DATE) : "";
    }
}
