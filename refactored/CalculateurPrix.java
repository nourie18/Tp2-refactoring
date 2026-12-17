public class CalculateurPrix {

    // L'unique implémentation de la formule
    public TotalCommande calculer(int quantite, double prixUnitaire,
                                  int seuilRemise, double tauxRemise, double tauxTVA) {
        double totalHT = quantite * prixUnitaire;
        double remise = 0.0;
        if (quantite >= seuilRemise) {
            remise = totalHT * tauxRemise;
        }
        double apresRemise = totalHT - remise;
        double tva = apresRemise * tauxTVA;
        double totalTTC = apresRemise + tva;
        return new TotalCommande(totalHT, totalTTC);
    }

    // Ne fait que choisir les paramètres selon la catégorie
    public TotalCommande calculerPourCategorie(String categorie, int quantite, double prixUnitaire) {
        if (categorie.equals("ELECTRONIQUE")) {
            return calculer(quantite, prixUnitaire, 3, 0.05, 0.2);
        } else if (categorie.equals("VETEMENT")) {
            return calculer(quantite, prixUnitaire, 2, 0.1, 0.2);
        } else if (categorie.equals("ALIMENTAIRE")) {
            return calculer(quantite, prixUnitaire, 5, 0.02, 0.055);
        }
        throw new IllegalArgumentException("Catégorie inconnue : " + categorie);
    }
}