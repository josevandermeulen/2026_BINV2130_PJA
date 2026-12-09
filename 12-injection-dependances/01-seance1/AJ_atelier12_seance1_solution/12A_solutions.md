# Atelier 12 : Injection de dépendances – séance 1 : solutions

*Énoncé : [`12A_2_exercices.md`](../AJ_atelier12_seance1/12A_2_exercices.md) — théorie : [`12A_1_theorie.md`](../AJ_atelier12_seance1/12A_1_theorie.md).*

## Point de départ

### Question 1

**Énoncé :** Lancez le `Main` fourni et visitez https://openjdk.org/, puis `openjdk.org` (sans protocole). Lisez ensuite son code : quelles sont les responsabilités qu'il mélange ?

**les responsabilités du main**

Avec https://openjdk.org/, le proxy affiche `200` puis le HTML de la page. Avec `openjdk.org`, il affiche `Erreur : requête impossible vers openjdk.org` : sans protocole, `HttpRequest` refuse de construire la requête.

Le `main` mélange au moins quatre responsabilités :

1. **lire** les adresses au clavier (le `Scanner` et la boucle) ;
2. **construire** la requête (l'URL, la méthode GET) ;
3. **envoyer** la requête sur le réseau (le `HttpClient` et `sendAsync`) ;
4. **mettre en forme** et **afficher** la réponse (status code, retour à la ligne, contenu, ou message d'erreur).

Chacune peut changer pour des raisons différentes : une interface graphique au lieu de la console, un autre client HTTP, un autre format d'affichage. Les avoir dans la même méthode oblige à tout toucher pour changer une seule chose. C'est ce que corrige la séparation des préoccupations (Questions 3 à 7).

### Question 2

**Énoncé :** Pourquoi est-il impossible d'écrire un test unitaire de ce proxy, par exemple pour vérifier le message affiché quand le réseau est coupé ?

**pourquoi ce main n'est pas testable**

Trois obstacles, qui se cumulent :

1. il n'y a rien à appeler depuis un test, à part `main` lui-même, qui boucle indéfiniment sur le clavier ;
2. le résultat n'est pas renvoyé, il est affiché : un test ne peut rien comparer ;
3. surtout, le `HttpClient` est créé **dans** le code (`HttpClient.newHttpClient()`) : impossible de le remplacer par un faux. Tester le message de panne réseau demanderait de couper réellement le réseau, et tester la mise en forme dépendrait du contenu réel d'openjdk.org, qui change.

Le troisième point est le cœur de l'atelier : c'est une **dépendance concrète**. Les Questions 8 à 10 la font disparaître, et les Questions 11 à 13 en profitent.

## Séparation des préoccupations

### Question 3

**Énoncé :** Ajoutez un package `domaine` (à côté de `main`), et créez-y une classe `Query`. Elle contient deux attributs `final` : l'URL de la requête (`String`) et la « HTTP method » (GET, POST), de type `QueryMethod` — un énuméré interne à `Query`. Dotez-la d'un constructeur qui reçoit les deux valeurs, et de ses getters. Pas de setter : une requête ne change pas une fois créée.

*un objet valeur — on le crée avec new, sans factory ni injection* — [`src/main/java/domaine/Query.java`](src/main/java/domaine/Query.java) :

```java
package domaine;

/**
 * Une requête HTTP que le proxy doit envoyer : une URL et une méthode.
 *
 * C'est un objet valeur : il ne fait rien, il porte des données. Le créer avec new partout où on
 * en a besoin ne pose aucun problème — personne ne voudra jamais le remplacer par un mock.
 */
public class Query {

    private final String url;

    private final QueryMethod method;

    /**
     * Crée une requête.
     *
     * @param url l'URL complète, protocole inclus (ex. https://openjdk.org/)
     * @param method la méthode HTTP
     */
    public Query(String url, QueryMethod method) {
        this.url = url;
        this.method = method;
    }

    /**
     * Renvoie l'URL cible de la requête.
     *
     * @return l'URL complète, protocole inclus
     */
    public String getUrl() {
        return url;
    }

    /**
     * Renvoie la méthode HTTP de la requête.
     *
     * @return la méthode HTTP
     */
    public QueryMethod getMethod() {
        return method;
    }

    /**
     * Les méthodes HTTP supportées par le proxy.
     */
    public enum QueryMethod {

        /** Lecture d'une ressource. */
        GET,

        /** Envoi de données vers une ressource. */
        POST;

    }

}
```

### Question 4

**Énoncé :** Créez de même une classe `Reponse` dans le package `domaine`, avec deux attributs `final` : le status code (`int`) et le contenu (`String`), un constructeur et les getters.

[`src/main/java/domaine/Reponse.java`](src/main/java/domaine/Reponse.java) :

```java
package domaine;

/**
 * La réponse reçue pour une requête : son status code et son contenu.
 *
 * Objet valeur, comme Query : il ne dépend pas de HttpClient, ce qui permet d'en fabriquer un à la
 * main dans un test.
 */
public class Reponse {

    private final int statusCode;

    private final String body;

    /**
     * Crée une réponse.
     *
     * @param statusCode le status code HTTP (200, 404...)
     * @param body le contenu de la réponse, généralement du HTML
     */
    public Reponse(int statusCode, String body) {
        this.statusCode = statusCode;
        this.body = body;
    }

    /**
     * Renvoie le status code HTTP.
     *
     * @return le status code
     */
    public int getStatusCode() {
        return statusCode;
    }

    /**
     * Renvoie le contenu de la réponse.
     *
     * @return le contenu, généralement du HTML
     */
    public String getBody() {
        return body;
    }

}
```

### Question 5

**Énoncé :** Ajoutez un package `http`, et créez-y une classe `HttpService`, avec une méthode `envoyer` qui reçoit une `Query` et renvoie une `CompletableFuture<Reponse>`. Déplacez-y le code du `main` qui construit la requête et l'envoie avec `sendAsync` ; le `HttpClient` devient un attribut, créé une seule fois. Si la requête ne peut pas être construite (URL sans protocole), `envoyer` renvoie une future en échec (`CompletableFuture.failedFuture`) au lieu de lever l'exception. Pour simplifier, seule la méthode GET est gérée : une autre méthode donne aussi une future en échec.

**la classe HttpService**

Le code ci-dessous est celui de la classe `HttpService` d'origine : elle a été renommée
`HttpServiceImpl` à la Question 8 et rendue package-friendly à la Question 9, mais son corps n'a
pas changé. Deux points à retenir : le `HttpClient` est un attribut, créé une seule fois et non à
chaque requête ; et une requête impossible à construire donne une future **en échec**, pas une
exception levée — l'appelant traite ainsi toutes les erreurs au même endroit, avec `exceptionally`.

*la classe HttpService d'origine, renommée HttpServiceImpl à la Question 8* — [`src/main/java/http/HttpServiceImpl.java`](src/main/java/http/HttpServiceImpl.java) :

```java
package http;

class HttpServiceImpl implements HttpService {

    private final HttpClient client = HttpClient.newHttpClient();

    @Override
    public CompletableFuture<Reponse> envoyer(Query query) {
        if (query.getMethod() != Query.QueryMethod.GET) {
            return CompletableFuture.failedFuture(
                    new UnsupportedOperationException("Seule la méthode GET est supportée"));
        }

        HttpRequest request;
        try {
            request = HttpRequest.newBuilder()
                    .uri(URI.create(query.getUrl()))
                    .GET()
                    .build();
        } catch (IllegalArgumentException e) {
            return CompletableFuture.failedFuture(e);
        }

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> new Reponse(response.statusCode(), response.body()));
    }

}
```

### Question 6

**Énoncé :** Ajoutez un package `server`, et créez-y une classe `ProxyServer`, avec un attribut de type `HttpService` (créé avec `new` pour l'instant) et une méthode `traiter` qui reçoit l'URL tapée et renvoie une `CompletableFuture<String>` : le texte à afficher. `traiter` crée la `Query` (méthode GET), l'envoie avec le `HttpService`, et transforme la `Reponse` en texte — le status code, un retour à la ligne, puis le contenu. Si la future est en échec, le texte est `Erreur : requête impossible vers <url>`.

**traiter**

Dans l'état de la Question 6, l'attribut est encore `private HttpService httpService = new
HttpService();` et l'envoi s'écrit `httpService.envoyer(query)`. Le reste de la méthode est
identique au code final : la Question 10 ne change que la façon dont `ProxyServer` obtient son
service.

[`src/main/java/server/ProxyServer.java`](src/main/java/server/ProxyServer.java) :

```java
public class ProxyServer {
    private final HttpServiceFactory httpServiceFactory;
    // ...
    /**
     * Envoie une requête GET vers l'URL et prépare le texte à afficher.
     *
     * @param url l'URL demandée
     * @return une future complétée par le status code et le contenu, sur deux lignes, ou par un
     *         message d'erreur si la requête n'a pas pu aboutir
     */
    public CompletableFuture<String> traiter(String url) {
        Query query = new Query(url, QueryMethod.GET);

        return httpServiceFactory.getHttpService().envoyer(query)
                .thenApply(reponse -> reponse.getStatusCode() + "\n" + reponse.getBody())
                .exceptionally(e -> "Erreur : requête impossible vers " + url);
    }

}
```

### Question 7

**Énoncé :** Ajoutez à `ProxyServer` une méthode `startServer` qui contient la boucle de lecture au clavier : pour chaque URL lue, elle appelle `traiter` et affiche le texte dès qu'il arrive (`thenAccept`). Le `main` ne fait plus que créer le `ProxyServer` et appeler `startServer`.

**le main réduit**

À ce stade, le `main` tient en deux lignes :

```java
ProxyServer proxyServer = new ProxyServer();
proxyServer.startServer();
```

Il prend sa forme finale à la Question 10, quand il devient le seul endroit qui crée les
implémentations concrètes.

[`src/main/java/server/ProxyServer.java`](src/main/java/server/ProxyServer.java) :

```java
public class ProxyServer {
    // ...
    /**
     * Démarre la boucle du proxy : lit une URL, la traite, affiche le résultat dès qu'il arrive.
     */
    public void startServer() {
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.println("Adresse du site à visiter :");
                String url = scanner.nextLine();
                traiter(url).thenAccept(System.out::println);
            }
        }
    }
    // ...
}
```

## Interface et factory

### Question 8

**Énoncé :** Renommez la classe `HttpService` en `HttpServiceImpl`, puis utilisez l'outil « Refactor → Extract interface » (clic droit sur la classe `HttpServiceImpl`) pour en extraire une interface `HttpService`. Dans `ProxyServer`, l'attribut est désormais de type `HttpService` (l'interface).

*interface extraite de HttpServiceImpl* — [`src/main/java/http/HttpService.java`](src/main/java/http/HttpService.java) :

```java
package http;

/**
 * L'envoi des requêtes sur le réseau, dépendance du serveur proxy.
 *
 * C'est elle qu'on remplace par un mock pour tester le serveur sans réseau.
 */
public interface HttpService {

    /**
     * Envoie la requête, sans attendre la réponse.
     *
     * @param query la requête à envoyer
     * @return une future complétée par la réponse, ou en échec si la requête n'a pas pu aboutir
     */
    CompletableFuture<Reponse> envoyer(Query query);

}
```

### Question 9

**Énoncé :** `ProxyServer` fait encore `new HttpServiceImpl()`. Créez une factory dans le package `http` — une interface `HttpServiceFactory` avec une méthode `getHttpService`, et son implémentation `HttpServiceFactoryImpl`, comme dans la théorie — et utilisez-la dans `ProxyServer` au lieu du `new`. L'implémentation de la factory garde un seul `HttpServiceImpl` (donc un seul `HttpClient`) et le renvoie à chaque appel. Une fois la factory en place, plus rien hors du package `http` ne référence `HttpServiceImpl` : changez sa visibilité en « package-friendly ».

**la factory**

Une fois la factory en place, `HttpServiceImpl` perd son `public` : le compilateur interdit alors
tout `new HttpServiceImpl()` hors du package `http`, et `HttpServiceFactoryImpl` est le seul
endroit du code qui la connaît. L'implémentation de la factory garde une seule instance du service :
un `HttpClient` par requête gaspillerait des ressources.

*factory* — [`src/main/java/http/HttpServiceFactory.java`](src/main/java/http/HttpServiceFactory.java) :

```java
package http;

/**
 * La fabrique du service HTTP.
 *
 * Passer par elle plutôt que par new HttpServiceImpl() est ce qui permet de cacher
 * l'implémentation dans son package.
 */
public interface HttpServiceFactory {

    /**
     * Fournit le service HTTP.
     *
     * @return le service HTTP
     */
    HttpService getHttpService();

}
```

*factory* — [`src/main/java/http/HttpServiceFactoryImpl.java`](src/main/java/http/HttpServiceFactoryImpl.java) :

```java
package http;

/**
 * L'implémentation par défaut de la fabrique : le seul endroit du code qui connaît
 * HttpServiceImpl.
 */
public class HttpServiceFactoryImpl implements HttpServiceFactory {

    // Un seul service, donc un seul HttpClient, pour toutes les requêtes
    private final HttpService httpService = new HttpServiceImpl();

    /**
     * Fournit le service HTTP, toujours le même.
     *
     * @return le service HTTP qui envoie réellement les requêtes
     */
    @Override
    public HttpService getHttpService() {
        return httpService;
    }

}
```

## Injection de dépendances

### Question 10

**Énoncé :** Reste un dernier `new` suspect : celui de la factory elle-même, dans `ProxyServer`. Mettez en place l'injection de dépendances par le constructeur, telle que vue dans la théorie : dans `ProxyServer`, remplacez la création de la factory par un attribut `final` initialisé via un paramètre du constructeur, puis adaptez le `main` — c'est lui, le point d'entrée, qui crée l'implémentation concrète et l'injecte dans le `ProxyServer`.

*le main, seul endroit qui connaît les implémentations, les injecte* — [`src/main/java/main/Main.java`](src/main/java/main/Main.java) :

```java
public class Main {
    // ...
    public static void main(String[] args) {
        HttpServiceFactory httpServiceFactory = new HttpServiceFactoryImpl();
        ProxyServer proxyServer = new ProxyServer(httpServiceFactory);
        proxyServer.startServer();
    }

}
```

*injection de dépendances par le constructeur* — [`src/main/java/server/ProxyServer.java`](src/main/java/server/ProxyServer.java) :

```java
public class ProxyServer {
    private final HttpServiceFactory httpServiceFactory;
    // ...
    /**
     * Crée le serveur avec la fabrique de son service HTTP.
     *
     * @param httpServiceFactory la fabrique qui fournit le service d'envoi des requêtes
     */
    public ProxyServer(HttpServiceFactory httpServiceFactory) {
        this.httpServiceFactory = httpServiceFactory;
    }
    // ...
}
```

## Tester sans réseau

### Question 11

**Énoncé :** Écrivez un test qui vérifie la mise en forme : le mock renvoie une future déjà complétée (`CompletableFuture.completedFuture`) par une `Reponse` de status 200 et de contenu `<html>Bonjour</html>`, et `traiter` doit produire `200`, un retour à la ligne, puis `<html>Bonjour</html>`.

[`src/test/java/server/ProxyServerTest.java`](src/test/java/server/ProxyServerTest.java) :

```java
public class ProxyServerTest {
    // ...
    class Question11 {
        // ...
        @Test
        @DisplayName("Le status code puis le contenu, sur deux lignes")
        void reponseMiseEnForme() {
            when(httpService.envoyer(any()))
                    .thenReturn(CompletableFuture.completedFuture(new Reponse(200, "<html>Bonjour</html>")));

            assertEquals("200\n<html>Bonjour</html>", proxyServer.traiter("https://openjdk.org/").join());
        }

    }

    @Nested
    @DisplayName("Question 12 : requête envoyée")
    class Question12 {
        // ...
    }
}
```

*Vérifié par : `ProxyServerTest` (classe `Question11`).*

### Question 12

**Énoncé :** Écrivez un test qui vérifie, avec `verify` et `argThat`, que la `Query` passée au `HttpService` porte bien l'URL demandée et la méthode GET.

[`src/test/java/server/ProxyServerTest.java`](src/test/java/server/ProxyServerTest.java) :

```java
public class ProxyServerTest {
    // ...
    class Question12 {
        // ...
        @Test
        @DisplayName("La requête envoyée porte l'URL demandée et la méthode GET")
        void requeteEnvoyee() {
            when(httpService.envoyer(any()))
                    .thenReturn(CompletableFuture.completedFuture(new Reponse(200, "")));

            proxyServer.traiter("https://openjdk.org/").join();

            verify(httpService).envoyer(argThat(query -> query.getUrl().equals("https://openjdk.org/")
                                                         && query.getMethod() == QueryMethod.GET));
        }

    }

    @Nested
    @DisplayName("Question 13 : panne réseau")
    class Question13 {
        // ...
    }
}
```

*Vérifié par : `ProxyServerTest` (classe `Question12`).*

### Question 13

**Énoncé :** Écrivez un test qui simule une panne réseau : le mock renvoie une future en échec (`CompletableFuture.failedFuture(new IOException("réseau coupé"))`), et `traiter` doit produire le message d'erreur de la Question 6.

[`src/test/java/server/ProxyServerTest.java`](src/test/java/server/ProxyServerTest.java) :

```java
public class ProxyServerTest {
    // ...
    class Question13 {
        // ...
        @Test
        @DisplayName("Une requête en échec donne un message d'erreur, pas une exception")
        void panneReseau() {
            when(httpService.envoyer(any()))
                    .thenReturn(CompletableFuture.failedFuture(new IOException("réseau coupé")));

            assertEquals("Erreur : requête impossible vers https://openjdk.org/",
                    proxyServer.traiter("https://openjdk.org/").join());
        }

    }

}
```

*Vérifié par : `ProxyServerTest` (classe `Question13`).*

### Question 14

**Énoncé :** Coupez votre connexion réseau et relancez les trois tests. Que constatez-vous ? Qu'est-ce qui, dans le découpage de l'atelier, l'a rendu possible ?

**les tests sans réseau**

Les trois tests passent toujours, et instantanément : aucun ne touche le réseau. `ProxyServer` ne crée plus son `HttpService`, il le **reçoit** (injection par constructeur, Question 10), à travers une **interface** (Question 8). Le test peut donc lui donner un mock à la place du vrai service, et décider lui-même de ce que le « réseau » répond — y compris une panne, qu'on ne saurait pas provoquer à la demande avec le vrai.

C'est la raison d'être de l'injection de dépendances : sur `Query` ou `Reponse`, de simples objets valeurs, elle n'apporterait rien ; sur un service qui parle au monde extérieur, elle rend le code testable.

---

*Une remarque ou une erreur repérée ? [Signalez-le ici](https://forms.gle/UhpPjfS36XXmKS2F7).*

*Cette fiche a été rédigée conjointement avec [Claude Code](https://claude.com/claude-code) et [Codex](https://openai.com/codex).*
