package ma.eniad.app.vente;

public interface VenteDao {
    void vendre(long produitId, int quantite);
}