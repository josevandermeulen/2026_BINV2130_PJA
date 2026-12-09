# Atelier 12 : Injection de dépendances – séance 1

## Objectif

L'objectif de cet atelier est de découper une application qui fonctionne, mais qui mélange tout, pour la rendre **testable** : séparation des préoccupations, interface, pattern **Factory** et **injection de dépendances**. L'application est un proxy web en console, fournie tout entière dans un seul `main`. L'atelier se termine par ce que tout ce travail rend possible : tester le proxy **sans réseau**, en remplaçant le service HTTP par un mock.

## Concepts

1. Séparation des préoccupations
2. Objets valeurs et services
3. Interfaces et dépendances concrètes
4. Factory
5. Injection de dépendances par constructeur
6. Mocks (Mockito)
7. Proxy

## Vidéos

1. [Interfaces](https://www.youtube.com/watch?v=tLvlrRXwyUk)
2. [Factory method](https://www.youtube.com/watch?v=c7TR0Y_mey8)
3. [Factory Configuration](https://www.youtube.com/watch?v=FdMuh9MQXMI)
4. [Abstract Factory et injection de dépendance via les constructeurs](https://www.youtube.com/watch?v=eZRXt9l4GVM)

## Exercices

### Introduction

Nous travaillons aujourd'hui sur un **proxy web** en version simplifiée — le rôle d'un proxy et son schéma sont expliqués dans la [théorie](12A_1_theorie.md). Seule la partie « Proxy → Poste B » du schéma de la théorie est programmée, avec une interface en console (`System.in`) pour dialoguer avec le proxy.

Voici le flux global de l'application :

1. On démarre l'application, une console est disponible et nous demande quel site on veut visiter ;
2. On écrit dans la console l'adresse du site, par exemple : https://openjdk.org/ ;
3. Le proxy lit l'adresse dans la console et envoie la requête de manière asynchrone (comme à l'atelier 9) ;
4. Le client web va nous donner la réponse ;
5. Le traitement asynchrone va écrire la réponse dans la console : le « status code » (200, 400…), ainsi que le « content » qui sera généralement du HTML.

Ce flux est représenté ci-dessous :

![Flux de l'application](03_images/12A_4_flux_application.png)

Ce proxy existe déjà : la classe [`Main`](src/main/java/main/Main.java) (package `main`) le contient en entier. Il fonctionne, mais tout y est mélangé, et il est impossible de le tester sans réseau. L'atelier le découpe pas à pas, **sans changer son comportement** : à chaque étape, l'application doit fonctionner comme au départ.

### Consignes

Dans IntelliJ, créez un nouveau Projet **Maven** nommé `AJ_atelier12_seance1`, avec `be.vinci` comme *GroupId*. Remplacez son `pom.xml` par le [`pom.xml`](pom.xml) fourni (Java 17, JUnit et Mockito), puis récupérez la classe `Main` en conservant son package. Après chaque modification du `pom.xml` : clic droit sur le projet → Maven → *Reload project*.

Toutes les classes que vous créez vont dans `src/main/java`, dans les packages indiqués ; les tests de la fin de l'atelier vont dans `src/test/java`.

### Point de départ

**Question 1** :

✏️ *A corriger au tableau*

Lancez le `Main` fourni et visitez https://openjdk.org/, puis `openjdk.org` (sans protocole). Lisez ensuite son code : quelles sont les responsabilités qu'il mélange ?

**Question 2** :
Pourquoi est-il impossible d'écrire un test unitaire de ce proxy, par exemple pour vérifier le message affiché quand le réseau est coupé ?

Réponses aux Questions 1, 2 et 14 dans [`12A_reponses-observations.md`](12A_reponses-observations.md).

### Séparation des préoccupations

**Question 3** :
Ajoutez un package `domaine` (à côté de `main`), et créez-y une classe `Query`. Elle contient deux attributs `final` : l'URL de la requête (`String`) et la « HTTP method » (GET, POST), de type `QueryMethod` — un énuméré interne à `Query`. Dotez-la d'un constructeur qui reçoit les deux valeurs, et de ses getters. Pas de setter : une requête ne change pas une fois créée.

**Question 4** :
Créez de même une classe `Reponse` dans le package `domaine`, avec deux attributs `final` : le status code (`int`) et le contenu (`String`), un constructeur et les getters.

**Question 5** :
Ajoutez un package `http`, et créez-y une classe `HttpService`, avec une méthode `envoyer` qui reçoit une `Query` et renvoie une `CompletableFuture<Reponse>`. Déplacez-y le code du `main` qui construit la requête et l'envoie avec `sendAsync` ; le `HttpClient` devient un attribut, créé une seule fois. Si la requête ne peut pas être construite (URL sans protocole), `envoyer` renvoie une future en échec (`CompletableFuture.failedFuture`) au lieu de lever l'exception. Pour simplifier, seule la méthode GET est gérée : une autre méthode donne aussi une future en échec.

**Question 6** :
Ajoutez un package `server`, et créez-y une classe `ProxyServer`, avec un attribut de type `HttpService` (créé avec `new` pour l'instant) et une méthode `traiter` qui reçoit l'URL tapée et renvoie une `CompletableFuture<String>` : le texte à afficher. `traiter` crée la `Query` (méthode GET), l'envoie avec le `HttpService`, et transforme la `Reponse` en texte — le status code, un retour à la ligne, puis le contenu. Si la future est en échec, le texte est `Erreur : requête impossible vers <url>`.

**Question 7** :
Ajoutez à `ProxyServer` une méthode `startServer` qui contient la boucle de lecture au clavier : pour chaque URL lue, elle appelle `traiter` et affiche le texte dès qu'il arrive (`thenAccept`). Le `main` ne fait plus que créer le `ProxyServer` et appeler `startServer`.

Vérifiez que l'application se comporte exactement comme à la Question 1.

### Interface et factory

`Query` et `Reponse` sont des **objets valeurs** : ils portent des données, ne font rien, et les créer avec `new` partout ne pose aucun problème. `HttpService`, lui, est un **service** : il agit, il dépend du réseau, et c'est lui qu'on voudra remplacer. Or `ProxyServer` fait `new HttpService()` : une dépendance concrète.

**Question 8** :
Renommez la classe `HttpService` en `HttpServiceImpl`, puis utilisez l'outil « Refactor → Extract interface » (clic droit sur la classe `HttpServiceImpl`) pour en extraire une interface `HttpService`. Dans `ProxyServer`, l'attribut est désormais de type `HttpService` (l'interface).

**Question 9** :
`ProxyServer` fait encore `new HttpServiceImpl()`. Créez une factory dans le package `http` — une interface `HttpServiceFactory` avec une méthode `getHttpService`, et son implémentation `HttpServiceFactoryImpl`, comme dans la théorie — et utilisez-la dans `ProxyServer` au lieu du `new`. L'implémentation de la factory garde un seul `HttpServiceImpl` (donc un seul `HttpClient`) et le renvoie à chaque appel. Une fois la factory en place, plus rien hors du package `http` ne référence `HttpServiceImpl` : changez sa visibilité en « package-friendly ».

### Injection de dépendances

**Question 10** :

✏️ *A corriger au tableau*

Reste un dernier `new` suspect : celui de la factory elle-même, dans `ProxyServer`. Mettez en place l'injection de dépendances par le constructeur, telle que vue dans la théorie : dans `ProxyServer`, remplacez la création de la factory par un attribut `final` initialisé via un paramètre du constructeur, puis adaptez le `main` — c'est lui, le point d'entrée, qui crée l'implémentation concrète et l'injecte dans le `ProxyServer`.

Critère de réussite : plus aucun `new` d'une classe du package `http` en dehors du `main` et de la factory, et l'application fonctionne comme avant.

### Tester sans réseau

Le découpage a un bénéfice immédiat : `ProxyServer` reçoit sa dépendance, on peut donc lui en donner une fausse. Créez une classe de test `ProxyServerTest` dans le package `server` de `src/test/java`. Dans un `@BeforeEach`, créez un mock de `HttpService` avec Mockito (atelier 5), et un `ProxyServer` à qui vous injectez une factory qui renvoie ce mock. `HttpServiceFactory` n'ayant qu'une méthode, une lambda suffit : `() -> httpService`. Chaque test appelle `traiter`, puis `join` sur la future renvoyée.

**Question 11** :
Écrivez un test qui vérifie la mise en forme : le mock renvoie une future déjà complétée (`CompletableFuture.completedFuture`) par une `Reponse` de status 200 et de contenu `<html>Bonjour</html>`, et `traiter` doit produire `200`, un retour à la ligne, puis `<html>Bonjour</html>`.

**Question 12** :
Écrivez un test qui vérifie, avec `verify` et `argThat`, que la `Query` passée au `HttpService` porte bien l'URL demandée et la méthode GET.

Astuce : `ArgumentMatchers.argThat` reçoit une lambda qui teste l'argument reçu par le mock — `verify(httpService).envoyer(argThat(query -> ...))` échoue si `envoyer` n'a pas été appelée avec une `Query` qui satisfait la condition.

**Question 13** :
Écrivez un test qui simule une panne réseau : le mock renvoie une future en échec (`CompletableFuture.failedFuture(new IOException("réseau coupé"))`), et `traiter` doit produire le message d'erreur de la Question 6.

**Question 14** :
Coupez votre connexion réseau et relancez les trois tests. Que constatez-vous ? Qu'est-ce qui, dans le découpage de l'atelier, l'a rendu possible ?

---

*Passez à la [théorie suivante](../../02-seance2/AJ_atelier12_seance2/12B_1_theorie.md).*

*Une remarque ou une erreur repérée ? [Signalez-le ici](https://forms.gle/UhpPjfS36XXmKS2F7).*

*Cheat sheet de cette semaine : [consultez-la en ligne](https://astounding-queijadas-0f428a.netlify.app/12-injection-dependances-fr.html).*

*Cette fiche a été rédigée conjointement avec [Claude Code](https://claude.com/claude-code) et [Codex](https://openai.com/codex).*
