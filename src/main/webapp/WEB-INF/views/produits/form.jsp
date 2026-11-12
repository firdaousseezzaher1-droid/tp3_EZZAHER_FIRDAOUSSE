
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Gestion des produits</title>
</head>

<body>

<c:choose>
    <c:when test="${empty produit.id}">
        <h1>Nouveau produit</h1>
    </c:when>
    <c:otherwise>
        <h1>Modifier le produit</h1>
    </c:otherwise>
</c:choose>

<form action="${pageContext.request.contextPath}/produits" method="post">

    <c:if test="${not empty produit.id}">
        <input type="hidden" name="id" value="${produit.id}">
    </c:if>

    <label>Nom :</label>

    <input type="text" name="nom"
           value="<c:out value='${produit.nom}'/>"
           minlength="2" maxlength="50" required>

    <c:if test="${not empty erreurs.nom}">
        <p style="color:red"><c:out value="${erreurs.nom}"/></p>
    </c:if>

    <br><br>

    <label>Description :</label>

    <textarea name="description" maxlength="255"><c:out value="${produit.description}"/></textarea>

    <c:if test="${not empty erreurs.description}">
        <p style="color:red"><c:out value="${erreurs.description}"/></p>
    </c:if>

    <br><br>

    <label>Prix :</label>

    <input type="text" name="prix"
           value="<c:out value='${prixSaisi}'/>"
           required>

    <c:if test="${not empty erreurs.prix}">
        <p style="color:red"><c:out value="${erreurs.prix}"/></p>
    </c:if>

    <br><br>

    <label>Stock :</label>

    <input type="number" name="stock"
           value="<c:out value='${stockSaisi}'/>"
           min="0" step="1">

    <c:if test="${not empty erreurs.stock}">
        <p style="color:red"><c:out value="${erreurs.stock}"/></p>
    </c:if>

    <br><br>

    <button type="submit">Enregistrer</button>

</form>

<br>

<a href="${pageContext.request.contextPath}/produits">
    Retour à la liste
</a>

</body>
</html>
