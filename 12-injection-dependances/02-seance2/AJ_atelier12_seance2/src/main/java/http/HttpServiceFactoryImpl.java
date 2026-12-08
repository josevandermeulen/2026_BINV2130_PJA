package http;

// (séance 1, Question 9) : factory
/**
 * L'implémentation par défaut de la fabrique : le seul endroit du code qui connaît
 * HttpServiceImpl.
 */
public class HttpServiceFactoryImpl implements HttpServiceFactory {

    // Un seul service, donc un seul HttpClient, pour toutes les requêtes
    private final HttpService httpService = new HttpServiceImpl();

    /**
     * Fournit le service HTTP, toujours le même.
     *
     * @return le service HTTP qui envoie réellement les requêtes
     */
    @Override
    public HttpService getHttpService() {
        return httpService;
    }

}
