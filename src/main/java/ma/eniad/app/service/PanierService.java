
package ma.eniad.app.service;

import java.io.Serializable;

import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.ejb.Remove;
import jakarta.ejb.Stateful;
import jakarta.ejb.StatefulTimeout;

@Stateful
@StatefulTimeout(value = 30, unit = java.util.concurrent.TimeUnit.MINUTES)
public class PanierService implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Map<Long, Integer> articles = new LinkedHashMap<>();

    public void ajouter(long produitId, int quantite) {
        if (produitId <= 0 || quantite <= 0) {
            throw new IllegalArgumentException("Produit ou quantité invalide.");
        }

        articles.merge(produitId, quantite, Integer::sum);
    }

    public void retirer(long produitId) {
        articles.remove(produitId);
    }

    public void vider() {
        articles.clear();
    }

    public Map<Long, Integer> consulter() {
        return new LinkedHashMap<>(articles);
    }

    public int nombreArticles() {
        return articles.values().stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    @Remove(retainIfException = true)
    public void terminer() {
        articles.clear();
    }
}
