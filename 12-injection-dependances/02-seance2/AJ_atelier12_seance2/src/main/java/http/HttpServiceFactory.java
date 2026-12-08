package http;

// (séance 1, Question 9) : factory
/**
 * La fabrique du service HTTP.
 *
 * Passer par elle plutôt que par new HttpServiceImpl() est ce qui permet de cacher
 * l'implémentation dans son package.
 */
public interface HttpServiceFactory {

    HttpService getHttpService();

}
