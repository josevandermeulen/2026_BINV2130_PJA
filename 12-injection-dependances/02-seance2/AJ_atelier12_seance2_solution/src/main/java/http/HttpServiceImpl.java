package http;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;

import domaine.Query;
import domaine.Reponse;

// (séance 1, Question 5) : la classe HttpService d'origine, renommée HttpServiceImpl à la Question 8
// et rendue package-friendly à la Question 9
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
