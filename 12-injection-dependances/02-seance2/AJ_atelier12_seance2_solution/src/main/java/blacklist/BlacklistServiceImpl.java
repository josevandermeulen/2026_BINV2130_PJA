package blacklist;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;
import java.util.Set;

import domaine.Query;

// Question 2
/**
 * Le contrôle des domaines interdits, lus une fois pour toutes dans blacklist.properties.
 *
 * Le fichier est chargé au chargement de la classe, à la racine du projet : le déplacer ou
 * l'oublier fait échouer le démarrage plutôt que le premier appel.
 */
public class BlacklistServiceImpl implements BlacklistService {

    // Le fichier n'est lu qu'une seule fois, au chargement de la classe
    private static final Set<String> blacklistedDomains = loadBlacklistedDomains();

    private static Set<String> loadBlacklistedDomains() {
        Properties properties = new Properties();
        try (FileInputStream input = new FileInputStream("blacklist.properties")) {
            properties.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Impossible de lire blacklist.properties à la racine du projet", e);
        }
        return Set.of(properties.getProperty("blacklistedDomains", "").split(";"));
    }

    /**
     * Vérifie si la requête vise un domaine interdit.
     *
     * @param query la requête à contrôler
     * @return true si l'URL de la requête contient un domaine de la liste noire
     */
    @Override
    public boolean check(Query query) {
        return blacklistedDomains.stream().anyMatch(domain -> query.getUrl().contains(domain));
    }

}
