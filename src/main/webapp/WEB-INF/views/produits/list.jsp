
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="ctx" value="${pageContext.request.contextPath}" />

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Catalogue de produits</title>
</head>
<body>

    <h1>Catalogue de produits</h1>

   <c:if test="${not empty requestScope.flash}">
    <p style="color: green;">
        <c:out value="${requestScope.flash}" />
    </p>
</c:if>

    <a href="${ctx}/produits?action=new">Ajouter un produit</a>
    |
    <a href="${ctx}/panier">Consulter mon panier</a>

    <hr>

    <h2>Recherche et tri</h2>

    <form action="${ctx}/produits" method="get">
        <label>Rechercher :</label>
        <input type="text" name="motCle"
               value="<c:out value='${motCle}'/>"
               placeholder="Nom ou description">

        <label>Trier par :</label>
        <select name="tri">
            <option value="nom" ${tri == 'nom' ? 'selected' : ''}>Nom</option>
            <option value="prix" ${tri == 'prix' ? 'selected' : ''}>Prix croissant</option>
            <option value="prix_desc" ${tri == 'prix_desc' ? 'selected' : ''}>Prix décroissant</option>
            <option value="stock" ${tri == 'stock' ? 'selected' : ''}>Stock</option>
        </select>

        <button type="submit">Rechercher</button>
        <a href="${ctx}/produits">Réinitialiser</a>
    </form>

    <br>

    <c:choose>
        <c:when test="${empty produits}">
            <p>Aucun produit trouvé.</p>
        </c:when>

        <c:otherwise>
            <table border="1" cellpadding="10">
                <tr>
                    <th>Nom</th>
                    <th>Description</th>
                    <th>Prix</th>
                    <th>Stock</th>
                    <th>Actions</th>
                    <th>Vendre</th>
                    <th>Panier</th>
                </tr>

                <c:forEach var="p" items="${produits}">
                    <tr>
                        <td>
                            <c:out value="${p.nom}" />
                        </td>

                        <td>
                            <c:out value="${p.description}" />
                        </td>

                        <td>
                            <fmt:formatNumber value="${p.prix}"
                                minFractionDigits="2"
                                maxFractionDigits="2" />
                        </td>

                        <td>
                            <c:choose>
                                <c:when test="${p.stock == 0}">
                                    <span style="color:red;">${p.stock}</span>
                                </c:when>
                                <c:otherwise>
                                    ${p.stock}
                                </c:otherwise>
                            </c:choose>
                        </td>

                        <td>
                            <a href="${ctx}/produits?action=edit&id=${p.id}">
                                Éditer
                            </a>

                            <form action="${ctx}/produits" method="post"
                                  onsubmit="return confirm('Voulez-vous vraiment supprimer ce produit ?');">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="${p.id}">
                                <button type="submit">Supprimer</button>
                            </form>
                        </td>

                        <td>
                            <c:choose>
                                <c:when test="${p.stock > 0}">
                                    <form action="${ctx}/ventes" method="post">
                                        <input type="hidden" name="produitId"
                                               value="${p.id}">

                                        <label>Quantité :</label>
                                        <input type="number" name="quantite"
                                               min="1" max="${p.stock}"
                                               value="1" required>

                                        <button type="submit">Vendre</button>
                                    </form>
                                </c:when>

                                <c:otherwise>
                                    <span style="color:red;">Rupture de stock</span>
                                </c:otherwise>
                            </c:choose>
                        </td>

                        <td>
                            <c:choose>
                                <c:when test="${p.stock > 0}">
                                    <form action="${ctx}/panier" method="post">
                                        <input type="hidden" name="action"
                                               value="ajouter">

                                        <input type="hidden" name="produitId"
                                               value="${p.id}">

                                        <label>Quantité :</label>
                                        <input type="number" name="quantite"
                                               min="1" max="${p.stock}"
                                               value="1" required>

                                        <button type="submit">
                                            Ajouter au panier
                                        </button>
                                    </form>
                                </c:when>

                                <c:otherwise>
                                    <span style="color:red;">Indisponible</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
            </table>
        </c:otherwise>
    </c:choose>

    <br>

    <a href="${ctx}/dashboard">Retour au tableau de bord</a>

</body>
</html>
