package main;

import http.HttpServiceFactory;
import http.HttpServiceFactoryImpl;
import server.ProxyServer;

/**
 * Point d'entrée : construit le serveur proxy, lui fournit sa dépendance et le démarre.
 */
public class Main {

    // Question 10 : le main, seul endroit qui connaît les implémentations, les injecte
    public static void main(String[] args) {
        HttpServiceFactory httpServiceFactory = new HttpServiceFactoryImpl();
        ProxyServer proxyServer = new ProxyServer(httpServiceFactory);
        proxyServer.startServer();
    }

}
