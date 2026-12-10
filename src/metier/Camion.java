package metier;

public class Camion extends Vehicule {

    private double capaciteChargement;

    public Camion(String Immatriculation, String Marque, String modele, boolean Disponible, double capaciteChargement) {
        super(Immatriculation, Marque, modele, Disponible);
        this.capaciteChargement = capaciteChargement;
    }

    public double getcapaciteChargement() {
        return capaciteChargement;
    }

    public void setcapaciteChargement(double capaciteChargement) {
        this.capaciteChargement = capaciteChargement;
    }

    @Override
    public String toString() {
        return "Camion " + super.toString();
    }
}
