# Atelier 12 : Injection de dépendances – séance 1 – Concepts

## À rendre cette semaine

- **Le QCM de la semaine sur mooVin** — ferme le lundi 07/12/2026 à 20h.

## Vidéos

1. [Interfaces](https://www.youtube.com/watch?v=tLvlrRXwyUk)
2. [Factory method](https://www.youtube.com/watch?v=c7TR0Y_mey8)
3. [Factory Configuration](https://www.youtube.com/watch?v=FdMuh9MQXMI)
4. [Abstract Factory et injection de dépendance via les constructeurs](https://www.youtube.com/watch?v=eZRXt9l4GVM)

## Introduction

L'essentiel de la théorie est dans les vidéos ci-dessus — cette fiche n'en reprend que le fil conducteur et le vocabulaire, après un mot sur le proxy, l'application fil rouge de l'atelier. Les autres notions mobilisées ont déjà leur référence : l'asynchronisme (`CompletableFuture`) est couvert par l'atelier 9, où un `HttpClient` envoyait déjà ses requêtes avec `sendAsync` dans le code fourni d'`ApiService` ; les mocks par l'atelier 5 ; l'énuméré interne par l'atelier 2.

## Qu'est-ce qu'un proxy ?

Un proxy est un composant logiciel informatique qui joue le rôle d'intermédiaire en se plaçant entre deux hôtes pour faciliter ou surveiller leurs échanges.

Dans le cadre plus précis des réseaux informatiques, un proxy est alors un programme servant d'intermédiaire pour accéder à un autre réseau, généralement internet. Par extension, on appelle aussi « proxy » un matériel comme un serveur mis en place pour assurer le fonctionnement de tels services.

Source : [Wikipédia, article « Proxy »](https://fr.wikipedia.org/wiki/Proxy)

![Schéma proxy](03_images/12A_3_proxy_schema.png)

Dans le diagramme ci-dessus, le proxy sert d'intermédiaire entre le poste A et le poste B pour leurs discussions. Dès lors, on imagine bien que le proxy est bien placé pour vérifier ce que le poste A demande au poste B.

Il existe des **proxys web** ; ce sont des proxys qui sont programmés pour vérifier les sites web que les clients visitent. Ils permettent de bloquer certains sites, ou certains contenus. Dans ce cas, le client demande au proxy le site web qu'il souhaite visiter. Le proxy vérifie qu'il a bien ce droit. Si oui, alors il fait lui-même la requête, et transmet la réponse au client. Sinon, il répond au client qu'il n'a pas le droit de visiter le site.

## Le problème : les dépendances concrètes

Chaque fois qu'une classe écrit `new AutreClasse()`, elle se lie **en dur** à une implémentation précise : c'est une **dépendance concrète**. Conséquences :

1. impossible de remplacer l'implémentation (par une variante, une version de test, un stub ou un mock — souvenez-vous de l'atelier 5) sans modifier le code de la classe ;
2. le moindre changement dans la construction de `AutreClasse` (nouveau paramètre...) se propage dans toutes les classes qui font le `new`.

Le remède général : dépendre d'une **interface**, et sortir la responsabilité de créer l'objet hors de la classe qui l'utilise. Deux outils complémentaires pour cela : la factory et l'injection de dépendances.

## Objets valeurs et services

Tous les `new` ne sont pas des problèmes. Il faut distinguer deux sortes d'objets :

1. les **objets valeurs** portent des données et ne font rien d'autre : une requête (une URL et une méthode), une réponse (un status code et un contenu), une date, un montant. Personne ne voudra jamais les remplacer par un faux : les créer avec `new` partout est normal ;
2. les **services** agissent, souvent sur le monde extérieur : envoyer une requête sur le réseau, lire un fichier, interroger une base de données. Ce sont eux qu'on veut pouvoir remplacer — par une autre implémentation, ou par un mock dans un test, pour ne pas dépendre du réseau.

Factory et injection de dépendances s'appliquent aux **services**. Dans l'atelier, le service est `HttpService`, qui envoie les requêtes : c'est lui que le proxy ne doit plus créer lui-même.

## Le pattern Factory

Une **factory** est un objet (ou une méthode) dont la seule responsabilité est de créer des instances. Le code client demande « donne-moi un `HttpService` » sans savoir quelle classe concrète est instanciée :

```java
public interface HttpServiceFactory {
    HttpService getHttpService();
}

public class HttpServiceFactoryImpl implements HttpServiceFactory {
    private final HttpService httpService = new HttpServiceImpl();   // seul endroit du code qui connaît HttpServiceImpl

    @Override
    public HttpService getHttpService() {
        return httpService;
    }
}
```

L'implémentation concrète (`HttpServiceImpl`) peut alors devenir invisible hors de son package (visibilité *package-friendly*) : le reste du code ne manipule que l'interface `HttpService`. Vous utilisez des factory depuis longtemps sans le savoir : `HttpClient.newHttpClient()`, `Executors.newFixedThreadPool(2)`...

## L'injection de dépendances

Reste une question : comment le code client obtient-il la factory elle-même, sans refaire un `new HttpServiceFactoryImpl()` (ce qui recréerait une dépendance concrète) ?

Réponse : il ne la crée pas, il la **reçoit**. C'est l'**injection de dépendances** (*dependency injection*, DI), dans sa forme la plus simple : par le constructeur.

```java
public class ProxyServer {
    private final HttpServiceFactory httpServiceFactory;

    public ProxyServer(HttpServiceFactory httpServiceFactory) {   // la dépendance est injectée
        this.httpServiceFactory = httpServiceFactory;
    }
}
```

Les `new` remontent alors tous au **point d'entrée** du programme, le seul endroit qui connaît les implémentations concrètes :

```java
public static void main(String[] args) {
    HttpServiceFactory httpServiceFactory = new HttpServiceFactoryImpl();
    ProxyServer proxyServer = new ProxyServer(httpServiceFactory);
    proxyServer.startServer();
}
```

Pour remplacer l'implémentation, une seule ligne du `main` change — plus rien dans `ProxyServer`. C'est le principe de base des frameworks comme Spring, où l'injection est automatisée (séance 2).

## Le bénéfice : tester sans réseau

Puisque `ProxyServer` reçoit sa dépendance, un test peut lui en donner une fausse. Avec Mockito (atelier 5), on crée un mock de `HttpService`, on décide de ce qu'il répond, et on l'injecte — ici à travers une factory écrite en lambda, puisque `HttpServiceFactory` n'a qu'une méthode :

```java
HttpService httpService = mock(HttpService.class);
when(httpService.envoyer(any()))
        .thenReturn(CompletableFuture.failedFuture(new IOException("réseau coupé")));

ProxyServer proxyServer = new ProxyServer(() -> httpService);
```

Le test simule ainsi une panne réseau à la demande, sans couper le réseau, et il passe en quelques millisecondes. Sans l'injection, `ProxyServer` créerait lui-même son vrai service, et ce test serait impossible : c'est exactement ce que vous avez fait à l'atelier 5 en injectant une fausse `SourceBibliotheques` dans `BibliothequeService`.

---

*Passez aux [exercices](12A_2_exercices.md).*

*Une remarque ou une erreur repérée ? [Signalez-le ici](https://forms.gle/UhpPjfS36XXmKS2F7).*

*Cheat sheet de cette semaine : [consultez-la en ligne](https://astounding-queijadas-0f428a.netlify.app/12-injection-dependances-fr.html).*

*Cette fiche a été rédigée conjointement avec [Claude Code](https://claude.com/claude-code) et [Codex](https://openai.com/codex).*
