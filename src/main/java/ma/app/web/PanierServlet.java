
package ma.app.web;

import java.io.IOException;

import javax.naming.InitialContext;
import javax.naming.NamingException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.eniad.app.service.PanierService;

@WebServlet("/panier")
public class PanierServlet extends HttpServlet {

    private static final String PANIER_SESSION = "panierService";

    private PanierService obtenirPanier(HttpServletRequest req)
            throws ServletException {

        HttpSession session = req.getSession();

        PanierService panier =
                (PanierService) session.getAttribute(PANIER_SESSION);

        if (panier == null) {
            try {
                InitialContext context = new InitialContext();

                panier = (PanierService) context.lookup(
                        "java:module/PanierService"
                );

                session.setAttribute(PANIER_SESSION, panier);

            } catch (NamingException e) {
                throw new ServletException(
                        "Impossible de créer le panier.", e
                );
            }
        }

        return panier;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        PanierService panier = obtenirPanier(req);

        req.setAttribute("articles", panier.consulter());
        req.setAttribute("nombreArticles", panier.nombreArticles());

        req.getRequestDispatcher("/WEB-INF/views/panier.jsp")
                .forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        PanierService panier = obtenirPanier(req);

        try {
            String action = req.getParameter("action");

            if ("ajouter".equals(action)) {

                long produitId = Long.parseLong(
                        req.getParameter("produitId")
                );

                int quantite = Integer.parseInt(
                        req.getParameter("quantite")
                );

                panier.ajouter(produitId, quantite);

            } else if ("retirer".equals(action)) {

                long produitId = Long.parseLong(
                        req.getParameter("produitId")
                );

                panier.retirer(produitId);

            } else if ("vider".equals(action)) {

                panier.vider();
            }

        } catch (IllegalArgumentException e) {

            req.getSession().setAttribute(
                    "flash",
                    "Les informations du panier sont invalides."
            );
        }

        resp.sendRedirect(req.getContextPath() + "/panier");
    }
}
