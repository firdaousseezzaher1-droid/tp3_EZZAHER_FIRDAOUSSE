
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Produits</title>
</head>

<body>

<h1>Catalogue de produits</h1>

<c:if test="${not empty flash}">
    <p style="color:green">
        <c:out value="${flash}"/>
    </p>
</c:if>

<a href="${ctx}/produits?action=new">Ajouter un produit</a>

<br><br>

<c:choose>
    <c:when test="${empty produits}">
        <p>Aucun produit</p>
    </c:when>

    <c:otherwise>
        <table border="1" cellpadding="10">
            <tr>
                <th>Nom</th>
                <th>Description</th>
                <th>Prix</th>
                <th>Stock</th>
                <th>Actions</th>
            </tr>

            <c:forEach var="p" items="${produits}">
                <tr>
                    <td><c:out value="${p.nom}"/></td>

                    <td><c:out value="${p.description}"/></td>

                    <td>
                        <fmt:formatNumber value="${p.prix}" 
                                          minFractionDigits="2"
                                          maxFractionDigits="2"/>
                    </td>

                    <td>
                        <c:choose>
                            <c:when test="${p.stock == 0}">
                                <span style="color:red">${p.stock}</span>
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
                </tr>
            </c:forEach>

        </table>
    </c:otherwise>
</c:choose>

<br>

<a href="${ctx}/dashboard">Retour au tableau de bord</a>

</body>
</html>
