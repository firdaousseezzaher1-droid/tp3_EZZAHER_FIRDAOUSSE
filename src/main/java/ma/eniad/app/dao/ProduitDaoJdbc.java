
package ma.eniad.app.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.sql.DataSource;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import ma.eniad.app.exception.ContrainteException;
import ma.eniad.app.exception.DonneesException;
import ma.eniad.app.model.Produit;

@ApplicationScoped
public class ProduitDaoJdbc implements ProduitDao {

    @Resource(name = "jdbc/boutique")
    private DataSource dataSource;

    private Produit convertir(ResultSet rs) throws SQLException {
        return new Produit(
            rs.getLong("id"),
            rs.getString("nom"),
            rs.getString("description"),
            rs.getBigDecimal("prix"),
            rs.getInt("stock")
        );
    }

    @Override
    public List<Produit> trouverTous() {
        return rechercher("", "nom");
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {

        String ordre;

        if ("prix".equals(tri)) {
            ordre = "prix ASC";
        } else if ("prix_desc".equals(tri)) {
            ordre = "prix DESC";
        } else if ("stock".equals(tri)) {
            ordre = "stock ASC";
        } else {
            ordre = "nom ASC";
        }

        String sql = "SELECT id, nom, description, prix, stock FROM produit "
                   + "WHERE (? = '' OR nom LIKE ? OR description LIKE ?) "
                   + "ORDER BY " + ordre;

        List<Produit> produits = new ArrayList<>();

        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            String recherche = motCle == null ? "" : motCle.trim();

            ps.setString(1, recherche);
            ps.setString(2, "%" + recherche + "%");
            ps.setString(3, "%" + recherche + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    produits.add(convertir(rs));
                }
            }

            return produits;

        } catch (SQLException e) {
            throw new DonneesException(
                "Erreur lors de la recherche des produits.", e
            );
        }
    }

    @Override
    public Optional<Produit> trouverParId(long id) {

        String sql = "SELECT id, nom, description, prix, stock "
                   + "FROM produit WHERE id = ?";

        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(convertir(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DonneesException(
                "Erreur lors de la recherche du produit.", e
            );
        }
    }

    @Override
    public Produit creer(Produit produit) {

        String sql = "INSERT INTO produit "
                   + "(nom, description, prix, stock) VALUES (?, ?, ?, ?)";

        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    produit.setId(rs.getLong(1));
                }
            }

            return produit;

        } catch (SQLException e) {
            throw new DonneesException(
                "Erreur lors de la création du produit.", e
            );
        }
    }

    @Override
    public void modifier(Produit produit) {

        String sql = "UPDATE produit SET nom = ?, description = ?, "
                   + "prix = ?, stock = ? WHERE id = ?";

        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());
            ps.setLong(5, produit.getId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DonneesException(
                "Erreur lors de la modification du produit.", e
            );
        }
    }

    @Override
    public void supprimer(long id) {

        String sql = "DELETE FROM produit WHERE id = ?";

        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {

            if (e.getSQLState() != null
                    && e.getSQLState().startsWith("23")) {

                throw new ContrainteException(
                    "Impossible de supprimer ce produit : il possède déjà des ventes.",
                    e
                );
            }

            throw new DonneesException(
                "Erreur lors de la suppression du produit.", e
            );
        }
    }

    @Override
    public boolean diminuerStock(long id, int quantite) {
        String sql = "UPDATE produit SET stock = stock - ? "
                   + "WHERE id = ? AND stock >= ?";

        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, quantite);
            ps.setLong(2, id);
            ps.setInt(3, quantite);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DonneesException(
                "Erreur lors de la diminution du stock.", e
            );
        }
    }

}
