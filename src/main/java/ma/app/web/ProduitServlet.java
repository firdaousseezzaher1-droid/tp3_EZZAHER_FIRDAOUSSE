
package ma.app.web;

import java.io.IOException;
import java.math.BigDecimal;

import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.app.model.Produit;
import ma.app.model.ProduitDAO;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    private ProduitDAO dao;

    @Override
    public void init() throws ServletException {
        dao = (ProduitDAO) getServletContext().getAttribute("produitDAO");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        if ("new".equals(action)) {

            req.setAttribute("produit", new Produit());
            req.setAttribute("prixSaisi", "");
            req.setAttribute("stockSaisi", "");

            req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp")
                    .forward(req, resp);

        } else if ("edit".equals(action)) {

            Long id;

            try {
                id = Long.parseLong(req.getParameter("id"));
            } catch (Exception e) {
                resp.sendError(404);
                return;
            }

            Produit produit = dao.findById(id);

            if (produit == null) {
                resp.sendError(404);
                return;
            }

            req.setAttribute("produit", produit);
            req.setAttribute("prixSaisi", produit.getPrix());
            req.setAttribute("stockSaisi", produit.getStock());

            req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp")
                    .forward(req, resp);

        } else {

            req.setAttribute("produits", dao.findAll());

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
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");

        // SUPPRESSION
        if ("delete".equals(action)) {

            Long id;

            try {
                id = Long.parseLong(req.getParameter("id"));
            } catch (Exception e) {
                resp.sendError(404);
                return;
            }

            Produit produit = dao.findById(id);

            if (produit == null) {
                resp.sendError(404);
                return;
            }

            dao.delete(id);

            req.getSession().setAttribute("flash",
                    "Produit " + produit.getNom() + " supprimé.");

            resp.sendRedirect(req.getContextPath() + "/produits");
            return;
        }

        // RECUPERATION DES DONNEES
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

            if (dao.findById(id) == null) {
                resp.sendError(404);
                return;
            }
        }

        nom = nom == null ? "" : nom.trim();
        description = description == null ? "" : description.trim();
        prixText = prixText == null ? "" : prixText.trim();
        stockText = stockText == null ? "" : stockText.trim();

        // VALIDATION
        Map<String, String> erreurs = new HashMap<>();

        if (nom.length() < 2 || nom.length() > 50) {
            erreurs.put("nom", "Le nom doit contenir entre 2 et 50 caractères.");
        }

        if (description.length() > 255) {
            erreurs.put("description", "La description ne doit pas dépasser 255 caractères.");
        }

        BigDecimal prix = null;

        try {
            if (!prixText.matches("\\d+(\\.\\d+)?")) {
                throw new NumberFormatException();
            }

            prix = new BigDecimal(prixText);

            if (prix.compareTo(BigDecimal.ZERO) <= 0) {
                erreurs.put("prix", "Le prix doit être strictement positif.");
            }

        } catch (Exception e) {
            erreurs.put("prix", "Veuillez saisir un prix décimal valide et positif.");
        }

        int stock = 0;

        if (!stockText.isEmpty()) {
            try {
                stock = Integer.parseInt(stockText);

                if (stock < 0) {
                    erreurs.put("stock", "Le stock doit être supérieur ou égal à zéro.");
                }

            } catch (Exception e) {
                erreurs.put("stock", "Le stock doit être un entier.");
            }
        }

        Produit produit = new Produit(id, nom, description, prix, stock);

        // SI ERREURS
        if (!erreurs.isEmpty()) {

            req.setAttribute("erreurs", erreurs);
            req.setAttribute("produit", produit);
            req.setAttribute("prixSaisi", prixText);
            req.setAttribute("stockSaisi", stockText);

            req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp")
                    .forward(req, resp);

            return;
        }

        // ENREGISTREMENT
        dao.save(produit);

        String message;

        if (id == null) {
            message = "Produit " + nom + " ajouté.";
        } else {
            message = "Produit " + nom + " modifié.";
        }

        req.getSession().setAttribute("flash", message);

        resp.sendRedirect(req.getContextPath() + "/produits");
    }
}
