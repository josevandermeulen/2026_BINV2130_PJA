package domaine;

// (séance 1, Question 4)
/**
 * La réponse reçue pour une requête : son status code et son contenu.
 *
 * Objet valeur, comme Query : il ne dépend pas de HttpClient, ce qui permet d'en fabriquer un à la
 * main dans un test.
 */
public class Reponse {

    private final int statusCode;

    private final String body;

    /**
     * Crée une réponse.
     *
     * @param statusCode le status code HTTP (200, 404...)
     * @param body le contenu de la réponse, généralement du HTML
     */
    public Reponse(int statusCode, String body) {
        this.statusCode = statusCode;
        this.body = body;
    }

    /**
     * Renvoie le status code HTTP.
     *
     * @return le status code
     */
    public int getStatusCode() {
        return statusCode;
    }

    /**
     * Renvoie le contenu de la réponse.
     *
     * @return le contenu, généralement du HTML
     */
    public String getBody() {
        return body;
    }

}
