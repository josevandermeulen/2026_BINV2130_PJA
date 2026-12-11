package domaine;

// (séance 1, Question 3) : un objet valeur — on le crée avec new, sans factory ni injection
/**
 * Une requête HTTP que le proxy doit envoyer : une URL et une méthode.
 *
 * C'est un objet valeur : il ne fait rien, il porte des données. Le créer avec new partout où on
 * en a besoin ne pose aucun problème — personne ne voudra jamais le remplacer par un mock.
 */
public class Query {

    private final String url;

    private final QueryMethod method;

    /**
     * Crée une requête.
     *
     * @param url l'URL complète, protocole inclus (ex. https://openjdk.org/)
     * @param method la méthode HTTP
     */
    public Query(String url, QueryMethod method) {
        this.url = url;
        this.method = method;
    }

    /**
     * Renvoie l'URL cible de la requête.
     *
     * @return l'URL complète, protocole inclus
     */
    public String getUrl() {
        return url;
    }

    /**
     * Renvoie la méthode HTTP de la requête.
     *
     * @return la méthode HTTP
     */
    public QueryMethod getMethod() {
        return method;
    }

    // Question 9 (optionnelle) : javadoc de l'énuméré QueryMethod
    /**
     * Les méthodes HTTP supportées par le proxy.
     */
    public enum QueryMethod {

        /** Lecture d'une ressource. */
        GET,

        /** Envoi de données vers une ressource. */
        POST;

    }

}
