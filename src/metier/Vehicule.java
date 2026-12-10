package metier;

import java.time.LocalDate;

public abstract class Vehicule {

    // Niveaux d'alerte pour les dates d'assurance et de contrôle technique
    public static final int OK = 0;
    public static final int BIENTOT = 1;   // échéance dans moins de 30 jours
    public static final int DEPASSE = 2;   // échéance dépassée
    public static final int SEUIL_JOURS = 30;

    private String Immatriculation;
    private String Marque;
    private String modele;
    private boolean Disponible;
    private LocalDate dateAssurance;   // peut être null
    private LocalDate dateControle;    // peut être null

    public Vehicule(String Immatriculation, String Marque, String modele, boolean Disponible) {
        this.Immatriculation = Immatriculation;
        this.Marque = Marque;
        this.modele = modele;
        this.Disponible = Disponible;
    }

    public String getImmatriculation() {
        return Immatriculation;
    }

    public void setImmatriculation(String Immatriculation) {
        this.Immatriculation = Immatriculation;
    }

    public String getMarque() {
        return Marque;
    }

    public void setMarque(String Marque) {
        this.Marque = Marque;
    }

    public String getmodele() {
        return modele;
    }

    public void setmodele(String modele) {
        this.modele = modele;
    }

    public void setDisponible(boolean Disponible) {
        this.Disponible = Disponible;
    }

    public boolean estDisponible() {
        return Disponible;
    }

    public LocalDate getDateAssurance() {
        return dateAssurance;
    }

    public void setDateAssurance(LocalDate dateAssurance) {
        this.dateAssurance = dateAssurance;
    }

    public LocalDate getDateControle() {
        return dateControle;
    }

    public void setDateControle(LocalDate dateControle) {
        this.dateControle = dateControle;
    }

    // Statut d'une date : OK, BIENTOT (moins de 30 jours) ou DEPASSE
    public static int statut(LocalDate date) {
        if (date == null) {
            return OK;
        }
        LocalDate aujourdhui = LocalDate.now();
        if (date.isBefore(aujourdhui)) {
            return DEPASSE;
        }
        if (!date.isAfter(aujourdhui.plusDays(SEUIL_JOURS))) {
            return BIENTOT;
        }
        return OK;
    }

    // Le pire statut des deux dates
    public int statutAlerte() {
        return Math.max(statut(dateAssurance), statut(dateControle));
    }

    @Override
    public String toString() {
        return Immatriculation + " - " + Marque + " " + modele
                + (Disponible ? " (Disponible)" : " (Non disponible)");
    }
}
