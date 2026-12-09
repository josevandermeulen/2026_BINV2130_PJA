package server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import domaine.Query.QueryMethod;
import domaine.Reponse;
import http.HttpService;

public class ProxyServerTest {

    private HttpService httpService;

    private ProxyServer proxyServer;

    @BeforeEach
    void setUp() {
        httpService = mock(HttpService.class);
        // La factory est une interface à une seule méthode : une lambda suffit
        proxyServer = new ProxyServer(() -> httpService);
    }

    @Nested
    @DisplayName("Question 11 : réponse mise en forme")
    class Question11 {

        // Question 11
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

        // Question 12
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

        // Question 13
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
