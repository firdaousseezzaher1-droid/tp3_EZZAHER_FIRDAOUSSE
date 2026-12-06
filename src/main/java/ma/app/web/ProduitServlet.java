
package ma.app.web;

import java.io.IOException;
import java.math.BigDecimal;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.eniad.app.dao.ProduitDao;
import ma.eniad.app.exception.ContrainteException;
import ma.eniad.app.exception.DonneesException;
import ma.eniad.app.model.Produit;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    private ProduitDao dao;

    @Override
    public void init() throws ServletException {
        dao = (ProduitDao) getServletContext().getAttribute("produitDao");

        if (dao == null) {
            throw new ServletException("ProduitDao n'est pas initialisé.");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            String action = req.getParameter("action");

            if ("new".equals(action)) {

                req.setAttribute("produit", new Produit());
                req.setAttribute("prixSaisi", "");
                req.setAttribute("stockSaisi", "");

                req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp")
                        .forward(req, resp);

            } else if ("edit".equals(action)) {

                long id;

                try {
                    id = Long.parseLong(req.getParameter("id"));
                } catch (Exception e) {
                    resp.sendError(404);
                    return;
                }

                Optional<Produit> resultat = dao.trouverParId(id);

                if (resultat.isEmpty()) {
                    resp.sendError(404);
                    return;
                }

                Produit produit = resultat.get();

                req.setAttribute("produit", produit);
                req.setAttribute("prixSaisi", produit.getPrix());
                req.setAttribute("stockSaisi", produit.getStock());

                req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp")
                        .forward(req, resp);

            } else {

                String motCle = req.getParameter("motCle");
                String tri = req.getParameter("tri");

                req.setAttribute("produits", dao.rechercher(motCle, tri));
                req.setAttribute("motCle", motCle == null ? "" : motCle);
                req.setAttribute("tri", tri == null ? "nom" : tri);

                HttpSession session = req.getSession(false);

                if (session != null) {
                    String flash = (String) session.getAttribute("flash");

                    if (flash != null) {
                        req.setAttribute("flash", flash);
                        session.removeAttribute("flash");
                    }
                }

                req.getRequestDispatcher("/WEB-INF/views/produits/list.jsp")
                        .forward(req, resp);
            }

        } catch (DonneesException e) {
            afficherErreurBD(req, resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        try {
            String action = req.getParameter("action");

            if ("delete".equals(action)) {

                long id;

                try {
                    id = Long.parseLong(req.getParameter("id"));
                } catch (Exception e) {
                    resp.sendError(404);
                    return;
                }

                Optional<Produit> resultat = dao.trouverParId(id);

                if (resultat.isEmpty()) {
                    resp.sendError(404);
                    return;
                }

                Produit produit = resultat.get();

                dao.supprimer(id);

                req.getSession().setAttribute(
                        "flash",
                        "Produit " + produit.getNom() + " supprimé."
                );

                resp.sendRedirect(req.getContextPath() + "/produits");
                return;
            }

            String idText = req.getParameter("id");
            String nom = req.getParameter("nom");
            String description = req.getParameter("description");
            String prixText = req.getParameter("prix");
            String stockText = req.getParameter("stock");

            Long id = null;

            if (idText != null && !idText.trim().isEmpty()) {
                try {
                    id = Long.parseLong(idText);
                } catch (Exception e) {
                    resp.sendError(404);
                    return;
                }

                if (dao.trouverParId(id).isEmpty()) {
                    resp.sendError(404);
                    return;
                }
            }

            nom = nom == null ? "" : nom.trim();
            description = description == null ? "" : description.trim();
            prixText = prixText == null ? "" : prixText.trim();
            stockText = stockText == null ? "" : stockText.trim();

            Map<String, String> erreurs = new HashMap<>();

            if (nom.length() < 2 || nom.length() > 50) {
                erreurs.put("nom",
                        "Le nom doit contenir entre 2 et 50 caractères.");
            }

            if (description.length() > 255) {
                erreurs.put("description",
                        "La description ne doit pas dépasser 255 caractères.");
            }

            BigDecimal prix = null;

            try {
                if (!prixText.matches("\\d+(\\.\\d+)?")) {
                    throw new NumberFormatException();
                }

                prix = new BigDecimal(prixText);

                if (prix.compareTo(BigDecimal.ZERO) <= 0) {
                    erreurs.put("prix",
                            "Le prix doit être strictement positif.");
                }

            } catch (Exception e) {
                erreurs.put("prix",
                        "Veuillez saisir un prix décimal valide et positif.");
            }

            int stock = 0;

            if (!stockText.isEmpty()) {
                try {
                    stock = Integer.parseInt(stockText);

                    if (stock < 0) {
                        erreurs.put("stock",
                                "Le stock doit être supérieur ou égal à zéro.");
                    }

                } catch (Exception e) {
                    erreurs.put("stock", "Le stock doit être un entier.");
                }
            }

            Produit produit = new Produit(id, nom, description, prix, stock);

            if (!erreurs.isEmpty()) {

                req.setAttribute("erreurs", erreurs);
                req.setAttribute("produit", produit);
                req.setAttribute("prixSaisi", prixText);
                req.setAttribute("stockSaisi", stockText);

                req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp")
                        .forward(req, resp);

                return;
            }

            if (id == null) {
                dao.creer(produit);
            } else {
                dao.modifier(produit);
            }

            String message;

            if (id == null) {
                message = "Produit " + nom + " ajouté.";
            } else {
                message = "Produit " + nom + " modifié.";
            }

            req.getSession().setAttribute("flash", message);

            resp.sendRedirect(req.getContextPath() + "/produits");

        } catch (ContrainteException e) {

            req.getSession().setAttribute("flash", e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/produits");

        } catch (DonneesException e) {

            afficherErreurBD(req, resp, e);
        }
    }

    private void afficherErreurBD(HttpServletRequest req,
                                  HttpServletResponse resp,
                                  DonneesException e)
            throws ServletException, IOException {

        req.setAttribute("messageErreur", e.getMessage());

        req.getRequestDispatcher("/WEB-INF/views/erreur-bd.jsp")
                .forward(req, resp);
    }
}
