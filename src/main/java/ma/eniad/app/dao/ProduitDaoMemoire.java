package ma.eniad.app.dao;

import java.math.BigDecimal;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import ma.eniad.app.model.Produit;

public class ProduitDaoMemoire implements ProduitDao {

    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public ProduitDaoMemoire() {
        creer(new Produit(null, "Laptop", "Dell XPS 13",
                new BigDecimal("9500.00"), 5));

        creer(new Produit(null, "Souris", "Logitech MX Master",
                new BigDecimal("650.00"), 20));
    }

    @Override
    public List<Produit> trouverTous() {
        List<Produit> liste = new ArrayList<>(produits.values());
        liste.sort(Comparator.comparing(Produit::getId));
        return liste;
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {

        List<Produit> liste = new ArrayList<>();

        for (Produit p : produits.values()) {

            if (motCle == null || motCle.trim().isEmpty()
                    || p.getNom().toLowerCase().contains(motCle.toLowerCase())
                    || (p.getDescription() != null
                    && p.getDescription().toLowerCase().contains(motCle.toLowerCase()))) {

                liste.add(p);
            }
        }

        if ("prix".equals(tri)) {
            liste.sort(Comparator.comparing(Produit::getPrix));
        } else if ("prix_desc".equals(tri)) {
            liste.sort(Comparator.comparing(Produit::getPrix).reversed());
        } else if ("stock".equals(tri)) {
            liste.sort(Comparator.comparingInt(Produit::getStock));
        } else {
            liste.sort(Comparator.comparing(Produit::getNom));
        }

        return liste;
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        return Optional.ofNullable(produits.get(id));
    }

    @Override
    public Produit creer(Produit produit) {
        produit.setId(sequence.incrementAndGet());
        produits.put(produit.getId(), produit);
        return produit;
    }

    @Override
    public void modifier(Produit produit) {
        produits.put(produit.getId(), produit);
    }

    @Override
    public void supprimer(long id) {
        produits.remove(id);
    }

    @Override
    public boolean diminuerStock(long id, int quantite) {
        Produit produit = produits.get(id);

        if (produit == null || quantite <= 0
                || produit.getStock() < quantite) {
            return false;
        }

        produit.setStock(produit.getStock() - quantite);
        return true;
    }

}