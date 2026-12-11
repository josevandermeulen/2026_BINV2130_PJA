# Atelier 12 : Injection de dépendances – séance 2 : solutions

*Énoncé : [`12B_2_exercices.md`](../AJ_atelier12_seance2/12B_2_exercices.md) — théorie : [`12B_1_theorie.md`](../AJ_atelier12_seance2/12B_1_theorie.md).*

## Blacklist – fichier `.properties`

### Question 1

**Énoncé :** Créez un fichier `blacklist.properties` **à la racine du projet** (jamais dans `src` : il doit rester modifiable sans recompiler l'application), contenant la clé `blacklistedDomains` avec pour valeur la liste des domaines interdits, séparés par des `;`. Utilisez exactement cette valeur — les tests fournis s'appuient dessus :

**blacklist.properties**

Le fichier est fourni à la racine du projet (`blacklist.properties`), avec la
clé `blacklistedDomains` et les domaines séparés par des `;`. Il est à la
racine et pas dans `src` parce qu'il doit rester modifiable **sans
recompiler** : c'est de la configuration, pas du code — le même raisonnement
qui obligera, à la Question 11, à le copier à côté du JAR.

*Vérifié par : `BlacklistServiceTest` (classe `Question1`).*

### Question 2

**Énoncé :** L'interface `BlacklistService` (package `blacklist`) est fournie : sa méthode `check` renvoie `true` si l'URL de la `Query` contient un domaine blacklisté. Complétez la classe `BlacklistServiceImpl` : chargez le fichier `blacklist.properties` **une seule fois** (au chargement de la classe) à l'aide de `java.util.Properties`, puis implémentez `check`.

[`src/main/java/blacklist/BlacklistServiceImpl.java`](src/main/java/blacklist/BlacklistServiceImpl.java) :

```java
package blacklist;

/**
 * Le contrôle des domaines interdits, lus une fois pour toutes dans blacklist.properties.
 *
 * Le fichier est chargé au chargement de la classe, à la racine du projet : le déplacer ou
 * l'oublier fait échouer le démarrage plutôt que le premier appel.
 */
public class BlacklistServiceImpl implements BlacklistService {

    // Le fichier n'est lu qu'une seule fois, au chargement de la classe
    private static final Set<String> blacklistedDomains = loadBlacklistedDomains();

    private static Set<String> loadBlacklistedDomains() {
        Properties properties = new Properties();
        try (FileInputStream input = new FileInputStream("blacklist.properties")) {
            properties.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Impossible de lire blacklist.properties à la racine du projet", e);
        }
        return Set.of(properties.getProperty("blacklistedDomains", "").split(";"));
    }

    /**
     * Vérifie si la requête vise un domaine interdit.
     *
     * @param query la requête à contrôler
     * @return true si l'URL de la requête contient un domaine de la liste noire
     */
    @Override
    public boolean check(Query query) {
        return blacklistedDomains.stream().anyMatch(domain -> query.getUrl().contains(domain));
    }

}
```

*Vérifié par : `BlacklistServiceTest` (classe `Question2`).*

### Question 3

**Énoncé :** Injectez le `BlacklistService` dans `ProxyServer` par le constructeur, comme pour la `HttpServiceFactory` en séance 1. Avant d'envoyer une requête, `traiter` vérifie la query : si elle est blacklistée, elle renvoie le texte `Domaine bloqué : <url>` sans rien envoyer.

*les requêtes vers un domaine blacklisté sont refusées, sans rien envoyer* — [`src/main/java/server/ProxyServer.java`](src/main/java/server/ProxyServer.java) :

```java
public class ProxyServer {
    // ...
    public CompletableFuture<String> traiter(String url) {
    private BlacklistService blacklistService;
        // ...
        if (blacklistService.check(query)) {
            return CompletableFuture.completedFuture("Domaine bloqué : " + url);
        }
        // ...
    }
}
```

## Injection par setter

### Question 4

**Énoncé :** Remplacez l'injection par constructeur par une injection **par setter**, pour les deux dépendances de `ProxyServer` (`HttpServiceFactory` et `BlacklistService`) : supprimez le constructeur, ajoutez un setter public par dépendance, et adaptez le `main` (créer le `ProxyServer` sans paramètre, injecter via les setters, puis appeler `startServer`).

**l'injection par setter**

État intermédiaire, remplacé ensuite par l'`Injector` : le `ProxyServer`
final (voir `src/main/java/server/ProxyServer.java`, Question 7) utilise des
champs `@Inject`. Pour la version setter demandée ici : supprimer le
constructeur à paramètres, ajouter `setHttpServiceFactory(HttpServiceFactory)` et
`setBlacklistService(BlacklistService)` qui assignent simplement le champ, et
dans le `main` : `new ProxyServer()`, les deux appels de setters, puis
`startServer`. Le compromis à retenir : contrairement au constructeur, rien
ne force l'appelant à injecter avant d'utiliser l'objet — l'oubli d'un setter
donne un `NullPointerException` au premier usage.

## Injection automatique par introspection

### Question 5

**Énoncé :** Complétez l'annotation `Inject` (package `injection`) : elle doit être conservée à l'exécution, se poser uniquement sur des champs, et son élément `value` désigne la classe d'implémentation à instancier. La théorie de l'atelier 11 (réflexion, annotations) est votre référence.

*value() désigne l'implémentation concrète à instancier pour le champ annoté* — [`src/main/java/injection/Inject.java`](src/main/java/injection/Inject.java) :

```java
package injection;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Inject {

    Class<?> value();

}
```

*Vérifié par : `InjectorTest` (classe `Question5`).*

### Question 6

**Énoncé :** Complétez la classe `Injector` : sa méthode `inject` parcourt les champs déclarés de l'objet reçu, et pour chaque champ annoté `@Inject`, instancie l'implémentation désignée par l'annotation et affecte le champ. Encapsulez toute `ReflectiveOperationException` dans une `RuntimeException`.

[`src/main/java/injection/Injector.java`](src/main/java/injection/Injector.java) :

```java
package injection;

/**
 * L'injecteur de dépendances : il remplit les champs annotés d'un objet avec l'implémentation
 * qu'ils désignent.
 *
 * C'est le point d'aboutissement de la séance : la classe qui reçoit les dépendances ne les
 * construit plus et ne les reçoit plus par constructeur ou setter — elle déclare ce qu'elle veut,
 * et l'injecteur le fournit par introspection.
 */
public class Injector {

    /**
     * Remplit les champs annotés de l'objet avec une instance de l'implémentation demandée.
     *
     * @param target l'objet dont les dépendances doivent être injectées
     * @throws RuntimeException si une implémentation ne peut pas être instanciée — constructeur
     *                          sans argument absent ou inaccessible
     */
    public static void inject(Object target) {
        for (Field field : target.getClass().getDeclaredFields()) {
            if (!field.isAnnotationPresent(Inject.class)) {
                continue;
            }
            Class<?> implementation = field.getAnnotation(Inject.class).value();
            field.setAccessible(true);
            try {
                field.set(target, implementation.getDeclaredConstructor().newInstance());
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException("Injection impossible pour le champ " + field.getName(), e);
            }
        }
    }

}
```

*Vérifié par : `InjectorTest` (classe `Question6`).*

### Question 7

**Énoncé :** Mettez l'injecteur en service : annotez les champs de `ProxyServer` avec `@Inject`, supprimez les setters de la Question 4, et réduisez le `main` à trois lignes :

*plus aucun new d'implémentation ici — l'Injector assemble l'application* — [`src/main/java/main/Main.java`](src/main/java/main/Main.java) :

```java
public class Main {
    // ...
    public static void main(String[] args) {
        ProxyServer proxyServer = new ProxyServer();
        Injector.inject(proxyServer);
        proxyServer.startServer();
    }

}
```

*dépendances injectées automatiquement par l'Injector* — [`src/main/java/server/ProxyServer.java`](src/main/java/server/ProxyServer.java) :

```java
public class ProxyServer {
    // ...
    @Inject(HttpServiceFactoryImpl.class)
    private HttpServiceFactory httpServiceFactory;

    @Inject(BlacklistServiceImpl.class)
    private BlacklistService blacklistService;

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

    /**
     * Contrôle l'URL, puis envoie une requête GET et prépare le texte à afficher.
     *
     * @param url l'URL demandée
     * @return une future complétée par le status code et le contenu, sur deux lignes, par un
     *         message de blocage si le domaine est interdit, ou par un message d'erreur si la
     *         requête n'a pas pu aboutir
     */
    public CompletableFuture<String> traiter(String url) {
        Query query = new Query(url, QueryMethod.GET);
        // ...
    }
}
```

### Question 8

**Énoncé :** L'injection automatique a un prix. Avec ce `ProxyServer` — des champs privés, sans constructeur à paramètres ni setter —, comment le test `ProxyServerTest` de la séance 1 pourrait-il encore lui donner un mock de `HttpService` ?

**tester un ProxyServer injecté par annotation**

Le test de la séance 1 faisait `new ProxyServer(() -> httpService)` : il passait
le mock par le constructeur. Ce constructeur n'existe plus, et il n'y a pas de setter non plus.
Les champs sont privés : il ne reste que la réflexion, exactement comme l'`Injector` — un test qui
appelle `setAccessible(true)` sur le champ `httpServiceFactory` pour y glisser une factory qui
renvoie le mock. C'est ce que fait l'annotation `@InjectMocks` de Mockito, pour la même raison.

Ça fonctionne, mais le test dépend alors du **nom d'un champ privé** : renommer le champ casse le
test sans que le compilateur le signale. L'injection par constructeur n'a pas ce défaut : les
dépendances sont visibles dans la signature, le compilateur vérifie qu'on les fournit toutes, et le
champ peut être `final`. C'est pourquoi Spring, qui sait injecter dans des champs, recommande
l'injection **par constructeur** : le conteneur appelle le constructeur en production, et le test
l'appelle lui-même avec ses mocks.

## Parties optionnelles

### Javadoc

#### Question 9

**Énoncé :** Documentez avec des commentaires Javadoc (`/** ... */`, tags `@param`, `@return`) les interfaces du package `http` (`HttpService`, `HttpServiceFactory`), leurs méthodes et l'énuméré `QueryMethod` (package `domaine`). Syntaxe détaillée : spécification des commentaires Javadoc

*javadoc de l'énuméré QueryMethod* — [`src/main/java/domaine/Query.java`](src/main/java/domaine/Query.java) :

```java
public class Query {
    // ...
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

*javadoc des interfaces du package http* — [`src/main/java/http/HttpService.java`](src/main/java/http/HttpService.java) :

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

*javadoc des interfaces du package http* — [`src/main/java/http/HttpServiceFactory.java`](src/main/java/http/HttpServiceFactory.java) :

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

#### Question 10

**Énoncé :** Générez la documentation HTML dans IntelliJ : menu Tools → Generate JavaDoc, avec un dossier `doc` (à créer dans le projet) comme output directory. Aucun warning ne doit concerner les interfaces du package `http`. Ouvrez `doc/index.html` dans un navigateur.

**la Javadoc générée**

Aucun code : Tools → Generate JavaDoc, output dans `doc/`. Le point à
vérifier dans `doc/index.html` : seules les classes et interfaces publiques
apparaissent — `HttpServiceImpl`, package-friendly, est absente, alors que
`HttpServiceFactoryImpl` et `BlacklistServiceImpl`, publiques, y figurent. La documentation reflète l'encapsulation :
on documente le contrat, pas les détails d'implémentation.

### Packaging

#### Question 11

**Énoncé :** Créez un JAR exécutable avec IntelliJ en suivant ce tutoriel : https://www.jetbrains.com/guide/java/tutorials/hello-world/packaging-the-application/ — puis exécutez-le dans un terminal avec `java -jar <votre-jar>.jar`. L'application ne démarre pas : `blacklist.properties` est introuvable — il doit se trouver dans le même dossier que le JAR. Copiez-le à côté du JAR et relancez.

**le JAR IntelliJ et le fichier de propriétés**

Aucun code : suivre le tutoriel JetBrains, puis `java -jar <votre-jar>.jar`.
L'échec attendu au premier lancement illustre la Question 1 :
`blacklist.properties` n'est pas embarqué dans le JAR (c'est voulu), il doit
être présent dans le dossier **courant** au moment de l'exécution — le
copier à côté du JAR et relancer.

#### Question 12

**Énoncé :** Le JAR IntelliJ demande des clics : inutilisable dans un pipeline CI/CD. Automatisez le build avec Maven en ajoutant le plugin `maven-assembly-plugin` dans le `pom.xml` (remplacez `fully.qualified.MainClass` par la référence complète de votre classe `Main` — clic droit sur la classe → Copy Path/Reference… → Copy Reference) :

**le build automatisé avec maven-assembly-plugin**

La configuration est dans le `pom.xml` du projet (section `build/plugins`) :
`mainClass` fixé à `main.Main` dans le manifest et le descripteur
`jar-with-dependencies`. Le JAR se construit alors en ligne de commande —
`mvn package` produit `target/...-jar-with-dependencies.jar` — sans un seul
clic, donc utilisable dans un pipeline CI/CD.

---

*Une remarque ou une erreur repérée ? [Signalez-le ici](https://forms.gle/UhpPjfS36XXmKS2F7).*

*Cette fiche a été rédigée conjointement avec [Claude Code](https://claude.com/claude-code) et [Codex](https://openai.com/codex).*
