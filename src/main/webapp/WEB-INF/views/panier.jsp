
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Mon panier</title>
</head>
<body>

    <h1>Mon panier</h1>

    <c:if test="${not empty sessionScope.flash}">
        <p>${sessionScope.flash}</p>
        <c:remove var="flash" scope="session"/>
    </c:if>

    <p>Nombre total d'articles : ${nombreArticles}</p>

    <c:choose>
        <c:when test="${empty articles}">
            <p>Votre panier est vide.</p>
        </c:when>

        <c:otherwise>
            <table border="1" cellpadding="8">
                <tr>
                    <th>ID du produit</th>
                    <th>Quantité</th>
                    <th>Action</th>
                </tr>

                <c:forEach var="article" items="${articles}">
                    <tr>
                        <td>${article.key}</td>
                        <td>${article.value}</td>
                        <td>
                            <form method="post" action="${pageContext.request.contextPath}/panier">
                                <input type="hidden" name="action" value="retirer">
                                <input type="hidden" name="produitId" value="${article.key}">
                                <button type="submit">Retirer</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
            </table>

            <form method="post" action="${pageContext.request.contextPath}/panier">
                <input type="hidden" name="action" value="vider">
                <button type="submit">Vider le panier</button>
            </form>
        </c:otherwise>
    </c:choose>

    <p>
        <a href="${pageContext.request.contextPath}/produits">
            Retour au catalogue
        </a>
    </p>

</body>
</html>
