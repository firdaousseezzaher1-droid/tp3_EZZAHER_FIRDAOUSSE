
<%@ page contentType="text/html; charset=UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Erreur de connexion</title>
</head>
<body>
    <h1>Erreur de connexion à la base de données</h1>
    <p>Impossible de communiquer avec MySQL.</p>
    <p>Veuillez réessayer plus tard.</p>
    <a href="${pageContext.request.contextPath}/produits">Réessayer</a>
</body>
</html>
