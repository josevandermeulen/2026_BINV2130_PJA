package main;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

/**
 * Le proxy web, tout entier dans un seul main : il lit des adresses au clavier, envoie pour
 * chacune une requête GET asynchrone et affiche la réponse (status code, puis contenu).
 *
 * Il fonctionne, mais il mélange tout. L'atelier consiste à le découper, sans changer son
 * comportement.
 */
public class Main {

    public static void main(String[] args) {
        HttpClient client = HttpClient.newHttpClient();

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.println("Adresse du site à visiter :");
                String url = scanner.nextLine();

                HttpRequest request;
                try {
                    request = HttpRequest.newBuilder()
                            .uri(URI.create(url))
                            .GET()
                            .build();
                } catch (IllegalArgumentException e) {
                    System.out.println("Erreur : requête impossible vers " + url);
                    continue;
                }

                client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                        .thenApply(response -> response.statusCode() + "\n" + response.body())
                        .exceptionally(e -> "Erreur : requête impossible vers " + url)
                        .thenAccept(System.out::println);
            }
        }
    }

}
