
package ma.eniad.app.vente;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import ma.eniad.app.exception.DonneesException;
import ma.eniad.app.exception.StockInsuffisantException;
import ma.eniad.app.util.FabriqueConnexion;

public class VenteDaoJdbc implements VenteDao {

    @Override
    public void vendre(long produitId, int quantite) {

        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive.");
        }

        String sqlProduit = "SELECT prix FROM produit WHERE id = ?";
        String sqlStock = "UPDATE produit SET stock = stock - ? WHERE id = ? AND stock >= ?";
        String sqlVente = "INSERT INTO vente (produit_id, quantite, prix_unitaire) VALUES (?, ?, ?)";

        try (Connection cn = FabriqueConnexion.obtenirConnexion()) {

            cn.setAutoCommit(false);

            try {
                BigDecimal prix;

                try (PreparedStatement ps = cn.prepareStatement(sqlProduit)) {
                    ps.setLong(1, produitId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Produit introuvable.");
                        }

                        prix = rs.getBigDecimal("prix");
                    }
                }

                try (PreparedStatement ps = cn.prepareStatement(sqlStock)) {
                    ps.setInt(1, quantite);
                    ps.setLong(2, produitId);
                    ps.setInt(3, quantite);

                    if (ps.executeUpdate() == 0) {
                        throw new StockInsuffisantException(
                            "Stock insuffisant pour effectuer cette vente."
                        );
                    }
                }

                try (PreparedStatement ps = cn.prepareStatement(sqlVente)) {
                    ps.setLong(1, produitId);
                    ps.setInt(2, quantite);
                    ps.setBigDecimal(3, prix);
                    ps.executeUpdate();
                }

                cn.commit();

            } catch (SQLException | RuntimeException e) {
                try {
                    cn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }

        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de l'enregistrement de la vente.", e);
        }
    }
}
