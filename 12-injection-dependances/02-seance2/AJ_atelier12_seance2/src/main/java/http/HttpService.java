package http;

import java.util.concurrent.CompletableFuture;

import domaine.Query;
import domaine.Reponse;

// (séance 1, Question 8) : interface extraite de HttpServiceImpl
/**
 * L'envoi des requêtes sur le réseau, dépendance du serveur proxy.
 *
 * C'est elle qu'on remplace par un mock pour tester le serveur sans réseau.
 */
public interface HttpService {

    CompletableFuture<Reponse> envoyer(Query query);

}
