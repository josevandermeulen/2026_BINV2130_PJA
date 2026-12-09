# Atelier 12 – séance 1 : réponses aux questions d'observation

Ce document reprend les questions de réflexion posées au fil de la séance 1
(Questions 1, 2 et 14). Réfléchissez (et testez !) avant de les consulter.

## Question 1 : les responsabilités du main

Avec https://openjdk.org/, le proxy affiche `200` puis le HTML de la page. Avec `openjdk.org`, il affiche `Erreur : requête impossible vers openjdk.org` : sans protocole, `HttpRequest` refuse de construire la requête.

Le `main` mélange au moins quatre responsabilités :

1. **lire** les adresses au clavier (le `Scanner` et la boucle) ;
2. **construire** la requête (l'URL, la méthode GET) ;
3. **envoyer** la requête sur le réseau (le `HttpClient` et `sendAsync`) ;
4. **mettre en forme** et **afficher** la réponse (status code, retour à la ligne, contenu, ou message d'erreur).

Chacune peut changer pour des raisons différentes : une interface graphique au lieu de la console, un autre client HTTP, un autre format d'affichage. Les avoir dans la même méthode oblige à tout toucher pour changer une seule chose. C'est ce que corrige la séparation des préoccupations (Questions 3 à 7).

## Question 2 : pourquoi ce main n'est pas testable

Trois obstacles, qui se cumulent :

1. il n'y a rien à appeler depuis un test, à part `main` lui-même, qui boucle indéfiniment sur le clavier ;
2. le résultat n'est pas renvoyé, il est affiché : un test ne peut rien comparer ;
3. surtout, le `HttpClient` est créé **dans** le code (`HttpClient.newHttpClient()`) : impossible de le remplacer par un faux. Tester le message de panne réseau demanderait de couper réellement le réseau, et tester la mise en forme dépendrait du contenu réel d'openjdk.org, qui change.

Le troisième point est le cœur de l'atelier : c'est une **dépendance concrète**. Les Questions 8 à 10 la font disparaître, et les Questions 11 à 13 en profitent.

## Question 14 : les tests sans réseau

Les trois tests passent toujours, et instantanément : aucun ne touche le réseau. `ProxyServer` ne crée plus son `HttpService`, il le **reçoit** (injection par constructeur, Question 10), à travers une **interface** (Question 8). Le test peut donc lui donner un mock à la place du vrai service, et décider lui-même de ce que le « réseau » répond — y compris une panne, qu'on ne saurait pas provoquer à la demande avec le vrai.

C'est la raison d'être de l'injection de dépendances : sur `Query` ou `Reponse`, de simples objets valeurs, elle n'apporterait rien ; sur un service qui parle au monde extérieur, elle rend le code testable.

---

*Une remarque ou une erreur repérée ? [Signalez-le ici](https://forms.gle/UhpPjfS36XXmKS2F7).*

*Cette fiche a été rédigée conjointement avec [Claude Code](https://claude.com/claude-code) et [Codex](https://openai.com/codex).*
