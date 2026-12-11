package http;

// Question 9 (optionnelle) : javadoc des interfaces du package http
/**
 * La fabrique du service HTTP.
 *
 * Passer par elle plutôt que par new HttpServiceImpl() est ce qui permet de cacher
 * l'implémentation dans son package.
 */
public interface HttpServiceFactory {

    /**
     * Fournit le service HTTP.
     *
     * @return le service HTTP
     */
    HttpService getHttpService();

}
