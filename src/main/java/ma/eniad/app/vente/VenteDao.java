package ma.eniad.app.vente;

public interface VenteDao {

    void enregistrer(long produitId, int quantite);

    long compterPourProduit(long produitId);
}
