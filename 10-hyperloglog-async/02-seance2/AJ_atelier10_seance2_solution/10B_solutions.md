# Atelier 10 : HyperLogLog appliqué (programmation asynchrone) – séance 2 : solutions

*Énoncé : [`10B_2_exercices.md`](../AJ_atelier10_seance2/10B_2_exercices.md) — théorie : [`10B_1_theorie.md`](../AJ_atelier10_seance2/10B_1_theorie.md).*

## Fusionner deux `HyperLogLog`

### Question 1

**Énoncé :** Ouvrez la classe `HyperLogLog` (package `domaine`) et complétez `fusionner(HyperLogLog autre)` : validez le paramètre (`Util.checkObject`) et vérifiez que les deux estimateurs ont le même nombre de registres — sinon `IllegalArgumentException` — puis remplacez chaque registre de l'estimateur courant par le maximum entre sa valeur et celle du registre correspondant de `autre` (qui ne doit pas être modifié).

*fusion de deux estimateurs (max registre par registre)* — [`src/main/java/domaine/HyperLogLog.java`](src/main/java/domaine/HyperLogLog.java) :

```java
public class HyperLogLog {
    final int[] registres;
    // ...
    /**
     * Fusionne un autre estimateur dans celui-ci, registre par registre.
     *
     * C'est ce qui permet d'estimer les valeurs distinctes de plusieurs sources sans jamais les
     * rassembler : chaque source est estimée séparément, puis les estimateurs sont fusionnés.
     *
     * @param autre l'estimateur à fusionner, de même taille que celui-ci
     * @throws IllegalArgumentException si l'autre estimateur est null ou n'a pas le même nombre de
     *                                  registres
     */
    public void fusionner(HyperLogLog autre) {
        Util.checkObject(autre);
        if (autre.registres.length != registres.length) {
            throw new IllegalArgumentException(
                    "Les deux HyperLogLog doivent avoir le même nombre de registres");
        }
        for (int i = 0; i < registres.length; i++) {
            registres[i] = Math.max(registres[i], autre.registres[i]);
        }
    }
}
```

*Vérifié par : `HyperLogLogTest` (classe `Question1`).*

## Fusion séquentielle des routeurs

### Question 2

**Énoncé :** Ouvrez la classe `AnalyseRouteurs` et complétez `hllPourFichier(String dossier, String nomFichier)` : elle construit un HyperLogLog local (avec le `hasher` du constructeur et `NB_BITS_INDEX` bits d'index) et y ajoute l'adresse IP de chaque accès du fichier (`analyse.chargerAcces`).

*un HyperLogLog local pour un fichier routeur* — [`src/main/java/main/AnalyseRouteurs.java`](src/main/java/main/AnalyseRouteurs.java) :

```java
public class AnalyseRouteurs {
    private static final int NB_BITS_INDEX = 4;
    private final AnalyseLogs analyse;
    private final Hasher hasher;
    // ...
    /**
     * Construit l'estimateur des IP vues par un routeur.
     *
     * @param dossier     le dossier contenant les fichiers de logs
     * @param nomFichier  le fichier de logs du routeur
     * @return l'estimateur alimenté par les IP de ce routeur
     * @throws IOException si le fichier ne peut pas être lu
     */
    public HyperLogLog hllPourFichier(String dossier, String nomFichier) throws IOException {
        HyperLogLog hyperLogLog = new HyperLogLog(hasher, NB_BITS_INDEX);
        analyse.chargerAcces(dossier + "/" + nomFichier).stream()
                .map(Acces::getIp)
                .forEach(hyperLogLog::ajouter);
        return hyperLogLog;
    }
    // ...
}
```

*Vérifié par : `AnalyseRouteursTest` (classe `Question2`).*

### Question 3

**Énoncé :** Complétez `fusionnerTousLesRouteurs(String dossier)` : elle parcourt les fichiers de l'index (`analyse.listerFichiers`), construit le HyperLogLog de chacun (Question 2) et les fusionne un à un dans un estimateur résultat.

*fusion séquentielle de tous les routeurs* — [`src/main/java/main/AnalyseRouteurs.java`](src/main/java/main/AnalyseRouteurs.java) :

```java
public class AnalyseRouteurs {
    private static final int NB_BITS_INDEX = 4;
    private final AnalyseLogs analyse;
    private final Hasher hasher;
    // ...
    /**
     * Estime les IP distinctes de tout le parc, routeur après routeur.
     *
     * @param dossier le dossier contenant l'index et les fichiers de logs
     * @return l'estimateur fusionné de tous les routeurs
     * @throws IOException si l'index ou un fichier ne peut pas être lu
     */
    public HyperLogLog fusionnerTousLesRouteurs(String dossier) throws IOException {
        HyperLogLog resultat = new HyperLogLog(hasher, NB_BITS_INDEX);
        for (String nomFichier : analyse.listerFichiers(dossier)) {
            resultat.fusionner(hllPourFichier(dossier, nomFichier));
        }
        return resultat;
    }
    // ...
}
```

*Vérifié par : `AnalyseRouteursTest` (classe `Question3`).*

## Un `CompletableFuture` par routeur

### Question 4

**Énoncé :** Complétez `hllPourFichierAsync(String dossier, String nomFichier)` : elle lance `hllPourFichier` dans un traitement asynchrone (`CompletableFuture.supplyAsync`) et renvoie un `CompletableFuture<HyperLogLog>`. Comme à la séance 1, l'`IOException` doit être attrapée et relancée en `RuntimeException`.

*un CompletableFuture par fichier routeur* — [`src/main/java/main/AnalyseRouteurs.java`](src/main/java/main/AnalyseRouteurs.java) :

```java
public class AnalyseRouteurs {
    // ...
    /**
     * Construit en tâche de fond l'estimateur des IP vues par un routeur.
     *
     * @param dossier    le dossier contenant les fichiers de logs
     * @param nomFichier le fichier de logs du routeur
     * @return une future portant l'estimateur de ce routeur
     */
    public CompletableFuture<HyperLogLog> hllPourFichierAsync(String dossier, String nomFichier) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return hllPourFichier(dossier, nomFichier);
            } catch (IOException e) {
                throw new RuntimeException("Erreur de lecture du fichier " + nomFichier, e);
            }
        });
    }
    // ...
}
```

*Vérifié par : `AnalyseRouteursTest` (classe `Question4`).*

### Question 5

**Énoncé :** Complétez `fusionnerTousLesRouteursAsync(String dossier)` : un `CompletableFuture` par fichier routeur (Question 4), toutes les futures combinées en cascade avec `thenCombine` pour fusionner les estimateurs locaux dans un seul résultat — sans jamais appeler `join`. Partez d'une future déjà complétée contenant un estimateur vide (`CompletableFuture.completedFuture(...)`), comme montré dans la théorie.

*fusion asynchrone — les futures de tous les routeurs combinées avec thenCombine* — [`src/main/java/main/AnalyseRouteurs.java`](src/main/java/main/AnalyseRouteurs.java) :

```java
public class AnalyseRouteurs {
    private static final int NB_BITS_INDEX = 4;
    private final AnalyseLogs analyse;
    private final Hasher hasher;
    // ...
    /**
     * Estime les IP distinctes de tout le parc, tous les routeurs étant traités de front.
     *
     * @param dossier le dossier contenant l'index et les fichiers de logs
     * @return une future portant l'estimateur fusionné de tous les routeurs
     * @throws IOException si l'index ne peut pas être lu
     */
    public CompletableFuture<HyperLogLog> fusionnerTousLesRouteursAsync(String dossier) throws IOException {
        CompletableFuture<HyperLogLog> resultat =
                CompletableFuture.completedFuture(new HyperLogLog(hasher, NB_BITS_INDEX));
        for (String nomFichier : analyse.listerFichiers(dossier)) {
            resultat = resultat.thenCombine(hllPourFichierAsync(dossier, nomFichier),
                    (fusion, hllRouteur) -> {
                        fusion.fusionner(hllRouteur);
                        return fusion;
                    });
        }
        return resultat;
    }

}
```

*Vérifié par : `AnalyseRouteursTest` (classe `Question5`).*

### Question 6

**Énoncé :** Le test `resultatDeterministeSurPlusieursExecutions` passe alors que l'ordre de fin des futures change d'une exécution à l'autre. Pourquoi ?

**pourquoi le résultat est-il déterministe ?**

La fusion est commutative et associative : peu importe quel routeur finit en premier, le tableau de registres final — donc l'estimation — est le même.

### Question 7

**Énoncé :** En quoi cette situation diffère-t-elle de la race condition de l'atelier 9 ?

**en quoi diffère-t-on de la race condition de l'atelier 9 ?**

À l'atelier 9, plusieurs threads modifiaient une même donnée partagée sans discipline, et le résultat dépendait de l'ordre. Ici chaque future travaille sur son propre estimateur local, et l'étape de combinaison est insensible à l'ordre.

## Passage à l'échelle

### Question 8

**Énoncé :** Comparez les estimations et les temps affichés.

**séquentiel ou asynchrone, quel gain ?**

**Estimations identiques** : par déterminisme de la fusion (voir Question 6). L'attente ne change rien aux données lues, donc rien au résultat.

**Comparaison 1 (sans attente) : un gain modéré, qui dépend de la machine.** Le gain plafonne bien avant 20 :

- les fichiers (40 Mo en tout) sont lus très vite, car le système les garde en mémoire. L'essentiel du temps est du **calcul** : découper un million de lignes, créer autant d'`Acces`, hacher les adresses ;
- du calcul ne va plus vite que s'il y a plusieurs processeurs : le pool n'exécute pas 20 traitements à la fois sur 8 cœurs, et sur un seul cœur la version asynchrone peut même être plus lente ;
- les threads se partagent aussi la mémoire et le *garbage collector*, ce qui réduit encore le gain ;
- la mesure est imparfaite : la version séquentielle tourne en premier et paie l'échauffement de la JVM. Une partie de l'écart peut venir de là.

Exemple, sur un portable : 638 ms en séquentiel, 439 ms en asynchrone, soit environ 1,5 fois plus vite.

**Comparaison 2 (100 ms d'attente par fichier) : l'attente pèse sur le séquentiel, beaucoup moins sur l'asynchrone.** En séquentiel, les attentes s'additionnent : 20 × 100 ms, soit **2 000 ms** de plus. En asynchrone, elles se recouvrent : pendant qu'un thread attend, il n'utilise pas le processeur et un autre avance. L'attente ajoutée dépend du nombre de threads du pool : avec 7 threads (8 cœurs), 20 fichiers passent en 3 vagues, soit environ 300 ms au lieu de 2 000.

À retenir, comme à la séance 1 : paralléliser du **calcul** ne fait gagner que s'il y a plusieurs cœurs ; paralléliser de l'**attente** fait gagner presque toujours.

## Parties optionnelles

### Question d'examen : agrégateur de profils utilisateur

#### Question 9

**Énoncé :** Complétez `fetchCompleteProfile(String userId)` : récupérez les données des deux services **en parallèle** et combinez-les en un `CompleteUserProfile`. La méthode renvoie un `CompletableFuture<CompleteUserProfile>` et ne contient **aucun appel bloquant** (ni `get`, ni `join`).

*profil complet en parallèle* — [`src/main/java/profil/UserProfileAggregator.java`](src/main/java/profil/UserProfileAggregator.java) :

```java
public class UserProfileAggregator {
    private final UserBasicInfoService basicInfoService;
    private final UserPreferencesService preferencesService;
    // ...

    /**
     * Récupère le profil complet d'un utilisateur en interrogeant les deux services en parallèle.
     * La méthode ne bloque pas : elle décrit la chaîne et rend la main immédiatement.
     *
     * @param userId identifiant de l'utilisateur
     * @return future contenant le profil complet
     */
    public CompletableFuture<CompleteUserProfile> fetchCompleteProfile(String userId) {
        CompletableFuture<BasicInfo> basicInfo = basicInfoService.fetchBasicInfo(userId);
        CompletableFuture<Preferences> preferences = preferencesService.fetchPreferences(userId);

        return basicInfo.thenCombine(preferences,
                (info, prefs) -> new CompleteUserProfile(userId, info, prefs));
    }
    // ...
}
```

#### Question 10

**Énoncé :** Complétez `fetchMultipleProfiles(List<String> userIds)` : récupérez les profils complets de plusieurs utilisateurs, tous traités **en parallèle**, et renvoyez une `List<CompleteUserProfile>`. Ici, `join` est attendu : lancez une future par utilisateur (via la Question 9), attendez-les toutes avec `CompletableFuture.allOf`, puis extrayez chaque résultat.

*plusieurs profils en parallèle* — [`src/main/java/profil/UserProfileAggregator.java`](src/main/java/profil/UserProfileAggregator.java) :

```java
public class UserProfileAggregator {
    // ...

    /**
     * Récupère les profils complets de plusieurs utilisateurs, tous traités en parallèle.
     *
     * @param userIds identifiants des utilisateurs
     * @return profils complets, dans l'ordre de la liste reçue
     */
    public List<CompleteUserProfile> fetchMultipleProfiles(List<String> userIds) {
        List<CompletableFuture<CompleteUserProfile>> futures = userIds.stream()
                .map(this::fetchCompleteProfile)
                .toList();

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        return futures.stream()
                .map(CompletableFuture::join)
                .toList();
    }
}
```

---

*Une remarque ou une erreur repérée ? [Signalez-le ici](https://forms.gle/UhpPjfS36XXmKS2F7).*

*Cette fiche a été rédigée conjointement avec [Claude Code](https://claude.com/claude-code) et [Codex](https://openai.com/codex).*
