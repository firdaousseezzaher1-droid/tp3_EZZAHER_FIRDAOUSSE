# TP5 – Réponses aux questions

## Question 1 : Que se passerait-il si ProduitServlet faisait `new CatalogueService()` au lieu d'utiliser `@EJB` ?

Si `ProduitServlet` utilisait `new CatalogueService()`, elle créerait un objet Java ordinaire qui ne serait pas géré par le conteneur EJB.

Par conséquent :
- L'injection des dépendances ne serait pas automatiquement effectuée.
- La gestion déclarative des transactions ne fonctionnerait pas.
- Les services fournis par le conteneur EJB ne seraient pas disponibles.

Il faut donc utiliser `@EJB` pour que le conteneur crée et gère le service.

## Question 2 : Comparez VenteDaoJdbc.vendre du TP4 et VenteService.vendre. Où sont passés commit et rollback ? Les deux DAO ouvrent chacun leur propre connexion : pourquoi sont-ils pourtant dans la même transaction ?

Dans le TP4, la gestion des transactions était manuelle avec `setAutoCommit(false)`, `commit()` et `rollback()`.

Dans le TP5, cette gestion est confiée au conteneur EJB grâce aux transactions déclaratives JTA.

Les instructions `commit()` et `rollback()` sont donc prises en charge automatiquement par le conteneur.

Même si les deux DAO ouvrent leurs propres connexions, celles-ci proviennent de la même DataSource gérée par JTA. Le gestionnaire de transactions les associe à la transaction globale de `VenteService`.

Ainsi, si toutes les opérations réussissent, la transaction est validée. Si une exception provoque un rollback, toutes les modifications sont annulées.

## Question 3 : Retirez temporairement @ApplicationException de RegleMetierException puis tentez une vente impossible. Quelle exception la servlet reçoit-elle ? Que se passerait-il si StockInsuffisantException était une exception vérifiée (extends Exception) non annotée, au moment de commander un panier de plusieurs produits ?

Sans `@ApplicationException`, une exception métier non vérifiée qui hérite de `RuntimeException` est considérée comme une exception système par le conteneur EJB.

Le conteneur annule alors la transaction et la servlet reçoit généralement une `EJBException` plutôt que directement l'exception métier.

Si `StockInsuffisantException` était une exception vérifiée héritant de `Exception` et non annotée, elle ne provoquerait pas automatiquement un rollback.

Lors d'une commande contenant plusieurs produits, certaines opérations pourraient être validées même si une autre échoue. Cela pourrait entraîner une commande partiellement enregistrée.

C'est pourquoi `@ApplicationException(rollback = true)` est nécessaire pour garantir l'annulation de toute la transaction en cas d'erreur métier.

## Question 4 : Pourquoi ne pas injecter PanierService avec @EJB dans un champ de PanierServlet ? Vérifiez-le avec deux navigateurs différents.

Une servlet est partagée entre plusieurs utilisateurs et plusieurs requêtes.

Si un bean `@Stateful` était directement injecté dans un champ de la servlet avec `@EJB`, plusieurs utilisateurs pourraient partager le même état conversationnel.

Leurs paniers risqueraient donc de contenir les articles des autres utilisateurs.

La solution consiste à obtenir une instance de `PanierService` par recherche JNDI et à conserver cette instance dans la session HTTP de chaque utilisateur.

Ainsi, chaque utilisateur possède son propre panier, indépendant des autres sessions.

Avec deux navigateurs différents, chaque utilisateur doit pouvoir ajouter des produits à son panier sans modifier celui de l'autre.
