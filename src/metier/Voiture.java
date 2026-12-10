package metier;

public class Voiture extends Vehicule {

    private int nombrePlaces;

    public Voiture(String Immatriculation, String Marque, String modele, boolean Disponible, int nombrePlaces) {
        super(Immatriculation, Marque, modele, Disponible);
        this.nombrePlaces = nombrePlaces;
    }

    public int getnombrePlaces() {
        return nombrePlaces;
    }

    public void setnombrePlaces(int nombrePlaces) {
        this.nombrePlaces = nombrePlaces;
    }

    @Override
    public String toString() {
        return "Voiture " + super.toString();
    }
}
