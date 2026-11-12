## REPONSES

### Question 1 : Différence entre forward et redirect

forward permet de transférer une requête vers une autre ressource
du serveur sans effectuer une nouvelle requête du navigateur.

redirect demande au navigateur d'effectuer une nouvelle requête
vers une autre URL.

On utilise forward pour afficher une page avec les données
de la requête et redirect après une opération réussie.

### Question 2 : Que se passe-t-il après F5 ?

(a) Si doPost utilise forward, le navigateur reste sur le résultat
de la requête POST. En appuyant sur F5, il peut renvoyer
le formulaire et ajouter le même produit une deuxième fois.

(b) Si doPost utilise redirect, le navigateur effectue une nouvelle
requête GET. En appuyant sur F5, il actualise seulement la liste.

Ce mécanisme s'appelle Post/Redirect/Get (PRG).

### Question 3 : Protection contre XSS

Avec ${produit.nom}, le contenu est affiché directement.
Si le nom contient du code HTML ou JavaScript, il peut être interprété
par le navigateur et provoquer une attaque XSS.

Avec <c:out value="${produit.nom}"/>, les caractères HTML dangereux
sont échappés. Le navigateur affiche le texte sans exécuter le script.

Conclusion : c:out permet de protéger l'affichage contre les attaques XSS.

### Question 4 : Avantage du filtre

Le filtre permet de centraliser la vérification de l'authentification.
On évite de répéter le même code dans chaque Servlet.

Deux autres utilisations classiques des filtres sont :
- La journalisation des requêtes.
- La gestion de l'encodage des caractères.
