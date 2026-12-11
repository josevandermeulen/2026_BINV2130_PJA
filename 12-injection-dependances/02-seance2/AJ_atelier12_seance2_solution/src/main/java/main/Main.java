package main;

import injection.Injector;
import server.ProxyServer;

/**
 * Point d'entrée : construit le serveur proxy, lui fournit ses dépendances et le démarre.
 */
public class Main {

    // Question 7 : plus aucun new d'implémentation ici — l'Injector assemble l'application
    public static void main(String[] args) {
        ProxyServer proxyServer = new ProxyServer();
        Injector.inject(proxyServer);
        proxyServer.startServer();
    }

}
