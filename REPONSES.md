# TP4 — JDBC : Questions et réponses

## Question 1 — MVC et interface DAO

Depuis le TP3, nous avons principalement ajouté ou modifié les classes suivantes :

- `ProduitDaoJdbc` : permet de gérer les produits dans MySQL avec JDBC.
- `FabriqueConnexion` : permet d'établir la connexion avec la base de données.
- `AppInitListener` : initialise le DAO JDBC au démarrage de l'application.
- `VenteDaoJdbc` : permet de gérer les ventes et les transactions.
- `db.properties` : contient les paramètres de connexion à MySQL.

Les Servlets et les vues JSP ont conservé leur rôle principal et leur organisation MVC.

**Conclusion :** MVC permet de séparer l'affichage, le traitement et les données. L'interface DAO permet de changer le système de stockage sans modifier toute l'application. Cela facilite la maintenance et l'évolution du projet.

## Question 2 — ORDER BY et injection SQL

**1. Pourquoi ne peut-on pas écrire `ORDER BY ?` ?**

Parce que le symbole `?` dans un PreparedStatement représente une valeur et non un nom de colonne ou une instruction SQL. Il ne peut donc pas remplacer directement le champ de tri.

**2. Comment empêcher l'injection par le paramètre `tri` ?**

Nous avons utilisé une liste blanche (whitelist) qui autorise uniquement certaines valeurs :

- `prix` → `prix ASC`
- `prix_desc` → `prix DESC`
- `stock` → `stock ASC`
- Toute autre valeur → `nom ASC`

Ainsi, l'utilisateur ne peut pas injecter une instruction SQL dans le tri.

**3. Résultat de la recherche `' OR '1'='1` :**

La saisie est traitée comme une simple chaîne de caractères grâce à PreparedStatement. Elle ne modifie pas la requête SQL et ne permet pas d'afficher tous les produits.

**Conclusion :** PreparedStatement protège les valeurs de recherche, tandis que la liste blanche protège le choix du tri.

## Question 3 — Transactions et rollback

**a) Avec `setAutoCommit(false)` :**

La diminution du stock et l'insertion de la vente appartiennent à une même transaction.

Si l'INSERT échoue à cause du mauvais nom de table (`ventes` au lieu de `vente`), un `rollback()` annule la diminution du stock. Le stock retrouve donc sa valeur initiale.

**b) Sans `setAutoCommit(false)` :**

Le mode autocommit est activé par défaut. La diminution du stock est validée immédiatement. Si l'INSERT échoue ensuite, la diminution du stock reste enregistrée, même si aucune vente n'est ajoutée.

**Conclusion :** Les transactions garantissent la cohérence des données. Elles permettent de valider toutes les opérations avec `commit()` ou de les annuler avec `rollback()` en cas d'erreur.

## Question 4 — Historique du prix de vente

Nous recopions le prix unitaire dans la table `vente` afin de conserver le prix réellement appliqué au moment de la vente.

Si le prix du produit change ultérieurement dans la table `produit`, les anciennes ventes doivent conserver leur prix initial.

**Exemple :**

- Prix du Laptop au moment de la vente : 9 500 DH.
- Nouveau prix après modification : 10 000 DH.

L'ancienne vente doit toujours afficher 9 500 DH.

**Conclusion :** stocker le prix unitaire dans la table `vente` permet de conserver un historique fiable des ventes.