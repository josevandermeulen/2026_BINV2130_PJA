package server;

import java.util.Scanner;
import java.util.concurrent.CompletableFuture;

import blacklist.BlacklistService;
import blacklist.BlacklistServiceImpl;
import domaine.Query;
import domaine.Query.QueryMethod;
import http.HttpServiceFactory;
import http.HttpServiceFactoryImpl;
import injection.Inject;

/**
 * Le serveur proxy : il lit des URL sur l'entrée standard, écarte celles qui visent un domaine
 * interdit, transmet les autres et affiche les réponses.
 *
 * Ses deux dépendances — la fabrique du service HTTP et le service de liste noire — ne sont jamais
 * construites ici : c'est tout l'objet de la séance, qui les fait passer du constructeur au setter
 * puis à l'injection par annotation.
 */
public class ProxyServer {

    // Question 7 : dépendances injectées automatiquement par l'Injector
    // (injection par constructeur à la Question 3, remplacée par setter à la Question 4,
    // puis par @Inject à la Question 7)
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

        // Question 3 : les requêtes vers un domaine blacklisté sont refusées, sans rien envoyer
        if (blacklistService.check(query)) {
            return CompletableFuture.completedFuture("Domaine bloqué : " + url);
        }

        // FinQuestion
        return httpServiceFactory.getHttpService().envoyer(query)
                .thenApply(reponse -> reponse.getStatusCode() + "\n" + reponse.getBody())
                .exceptionally(e -> "Erreur : requête impossible vers " + url);
    }

}
