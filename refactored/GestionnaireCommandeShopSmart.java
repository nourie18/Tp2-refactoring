import java.util.Map;

/**
 * TP3 — VERSION REFACTORÉE (orchestrateur final)
 *
 * Orchestre le traitement d'une commande sans aucune logique métier ou
 * technique propre :
 * calcul du total -> paiement -> enregistrement -> facture -> notification -> log.
 */
public class GestionnaireCommandeShopSmart {

    private final CalculateurPrix calculateurPrix;
    private final Map<String, ModePaiement> modesPaiement;
    private final CommandeRepository commandeRepository;
    private final FactureService factureService;
    private final NotificationService notificationService;
    private final JournalService journalService;

    public GestionnaireCommandeShopSmart() {
        this(
            new CalculateurPrix(),
            Map.of(
                "CB", new PaiementCB(),
                "PAYPAL", new PaiementPayPal(),
                "VIREMENT", new PaiementVirement()
            ),
            new CommandeRepository(),
            new FactureService(),
            new NotificationService(),
            new JournalService()
        );
    }

    public GestionnaireCommandeShopSmart(CalculateurPrix calculateurPrix,
                                         Map<String, ModePaiement> modesPaiement,
                                         CommandeRepository commandeRepository,
                                         FactureService factureService,
                                         NotificationService notificationService,
                                         JournalService journalService) {
        this.calculateurPrix = calculateurPrix;
        this.modesPaiement = modesPaiement;
        this.commandeRepository = commandeRepository;
        this.factureService = factureService;
        this.notificationService = notificationService;
        this.journalService = journalService;
    }

    public void traiterCommande(String client, String produit, String categorie,
                                int quantite, double prixUnitaire, String modePaiement) {
        TotalCommande total = calculateurPrix.calculerPourCategorie(categorie, quantite, prixUnitaire);

        ModePaiement paiement = modesPaiement.get(modePaiement);
        if (paiement == null) {
            throw new IllegalArgumentException("Mode de paiement inconnu : " + modePaiement);
        }
        paiement.payer(total.getTotalTTC());

        commandeRepository.sauvegarder(
            client, produit, categorie, quantite, prixUnitaire,
            modePaiement, total.getTotalHT(), total.getTotalTTC()
        );

        factureService.afficherFacture(client, produit, categorie, quantite, total);
        notificationService.envoyerConfirmation(client, produit, total.getTotalTTC());
        journalService.journaliser(client, produit, modePaiement);
    }

    public static void main(String[] args) {
        GestionnaireCommandeShopSmart gestionnaire = new GestionnaireCommandeShopSmart();
        gestionnaire.traiterCommande("Amina", "Casque Bluetooth", "ELECTRONIQUE", 3, 40.0, "CB");
        gestionnaire.traiterCommande("Karim", "T-shirt ShopSmart", "VETEMENT", 2, 15.0, "PAYPAL");
        gestionnaire.traiterCommande("Sofia", "Panier de fruits", "ALIMENTAIRE", 6, 8.0, "VIREMENT");
    }
}
