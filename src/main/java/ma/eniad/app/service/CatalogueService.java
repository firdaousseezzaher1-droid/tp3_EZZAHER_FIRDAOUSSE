
package ma.eniad.app.service;

import java.util.List;
import java.util.Optional;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import ma.eniad.app.dao.ProduitDao;
import ma.eniad.app.exception.RegleMetierException;
import ma.eniad.app.model.Produit;
import ma.eniad.app.vente.VenteDao;

@Stateless
public class CatalogueService {

    @Inject
    private ProduitDao produitDao;

    @Inject
    private VenteDao venteDao;

    public List<Produit> lister(String motCle, String tri) {
        return produitDao.rechercher(motCle, tri);
    }

    public Optional<Produit> trouver(long id) {
        return produitDao.trouverParId(id);
    }

    public Produit enregistrer(Produit produit) {
        if (produit.getId() == null) {
            return produitDao.creer(produit);
        }

        produitDao.modifier(produit);
        return produit;
    }

    public void supprimer(long id) {
        if (venteDao.compterPourProduit(id) > 0) {
            throw new RegleMetierException(
                "Impossible de supprimer un produit qui possède des ventes."
            );
        }

        produitDao.supprimer(id);
    }
}
