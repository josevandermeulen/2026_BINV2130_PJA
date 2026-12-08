package server;

import java.util.Scanner;
import java.util.concurrent.CompletableFuture;

import domaine.Query;
import domaine.Query.QueryMethod;
import http.HttpServiceFactory;

/**
 * Le serveur proxy : il lit des URL sur l'entrée standard, les transmet et affiche les réponses.
 *
 * Il ne construit pas sa dépendance — la fabrique du service HTTP : il la reçoit. C'est ce qui
 * permet de le tester sans réseau.
 */
public class ProxyServer {

    private final HttpServiceFactory httpServiceFactory;

    // (séance 1, Question 10) : injection de dépendances par le constructeur
    /**
     * Crée le serveur avec la fabrique de son service HTTP.
     *
     * @param httpServiceFactory la fabrique qui fournit le service d'envoi des requêtes
     */
    public ProxyServer(HttpServiceFactory httpServiceFactory) {
        this.httpServiceFactory = httpServiceFactory;
    }

    // (séance 1, Question 7)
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

    // (séance 1, Question 6)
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
