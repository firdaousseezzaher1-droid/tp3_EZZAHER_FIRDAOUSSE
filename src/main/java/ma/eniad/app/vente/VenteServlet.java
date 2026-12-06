
package ma.eniad.app.vente;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.eniad.app.exception.DonneesException;
import ma.eniad.app.exception.StockInsuffisantException;

@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

    private VenteDao dao;

    @Override
    public void init() {
        dao = new VenteDaoJdbc();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        try {
            long produitId = Long.parseLong(req.getParameter("produitId"));
            int quantite = Integer.parseInt(req.getParameter("quantite"));

            if (quantite <= 0) {
                throw new IllegalArgumentException();
            }

            dao.vendre(produitId, quantite);

            req.getSession().setAttribute(
                "flash", "Vente enregistrée avec succès !"
            );

        } catch (StockInsuffisantException e) {

            req.getSession().setAttribute("flash", e.getMessage());

        } catch (IllegalArgumentException e) {

            req.getSession().setAttribute(
                "flash", "Identifiant ou quantité invalide."
            );

        } catch (DonneesException e) {

            req.getSession().setAttribute(
                "flash", "Une erreur est survenue lors de la vente."
            );
        }

        resp.sendRedirect(req.getContextPath() + "/produits");
    }
}
