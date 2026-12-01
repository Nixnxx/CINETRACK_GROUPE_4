package model;

import java.time.LocalDate;

/*
  StatJour : le chiffre d'affaires d'une journée (pour le graphique en courbe).
 */
public class StatJour {

    private final LocalDate jour;
    private final double    ca;

    public StatJour(LocalDate jour, double ca) {
        this.jour = jour;
        this.ca   = ca;
    }

    public LocalDate getJour() { return jour; }
    public double    getCa()   { return ca; }
}
