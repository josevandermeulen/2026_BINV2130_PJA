package http;

import java.util.concurrent.CompletableFuture;

import domaine.Query;
import domaine.Reponse;

// Question 9 (optionnelle) : javadoc des interfaces du package http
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
