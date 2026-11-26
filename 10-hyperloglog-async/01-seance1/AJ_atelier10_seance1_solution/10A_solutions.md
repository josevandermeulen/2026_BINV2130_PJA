# Atelier 10 : HyperLogLog appliqué (programmation asynchrone) – séance 1 : solutions

*Énoncé : [`10A_2_exercices.md`](../AJ_atelier10_seance1/10A_2_exercices.md) — théorie : [`10A_1_theorie.md`](../AJ_atelier10_seance1/10A_1_theorie.md).*

## Estimer de manière asynchrone

### Question 1

**Énoncé :** Ouvrez la classe `AnalyseIpAsync` et complétez `estimerIpUniquesAsync(List<Acces>, HyperLogLog)` : elle lance `AnalyseIp.estimerIpUniques` dans un traitement asynchrone à l'aide de `CompletableFuture.supplyAsync` et renvoie le `CompletableFuture<Long>` obtenu — sans jamais appeler `join` (c'est l'appelant qui décidera quand bloquer).

[`src/main/java/main/AnalyseIpAsync.java`](src/main/java/main/AnalyseIpAsync.java) :

```java
public class AnalyseIpAsync {
    // ...
    /**
     * Estime en tâche de fond le nombre d'IP distinctes d'une liste d'accès déjà chargée.
     *
     * @param acces       les accès à examiner
     * @param hyperLogLog l'estimateur à alimenter
     * @return une future portant le nombre estimé d'IP distinctes
     */
    public CompletableFuture<Long> estimerIpUniquesAsync(List<Acces> acces, HyperLogLog hyperLogLog) {
        return CompletableFuture.supplyAsync(() -> AnalyseIp.estimerIpUniques(acces, hyperLogLog));
    }
    // ...
}
```

*Vérifié par : `AnalyseIpAsyncTest` (classe `Question1`).*

## Charger les fichiers de logs de manière asynchrone

### Question 2

**Énoncé :** Complétez `chargerAccesAsync(String dossier)` : elle lance `analyse.chargerTousLesAcces(dossier)` dans un traitement asynchrone et renvoie un `CompletableFuture<List<Acces>>`.

[`src/main/java/main/AnalyseIpAsync.java`](src/main/java/main/AnalyseIpAsync.java) :

```java
public class AnalyseIpAsync {
    private final AnalyseLogs analyse;
    // ...
    /**
     * Charge en tâche de fond tous les accès d'un dossier.
     *
     * Une erreur de lecture ne remonte pas telle quelle : elle est enveloppée dans une
     * RuntimeException qui fait échouer la future.
     *
     * @param dossier le dossier contenant l'index et les fichiers de logs
     * @return une future portant les accès chargés
     */
    public CompletableFuture<List<Acces>> chargerAccesAsync(String dossier) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return analyse.chargerTousLesAcces(dossier);
            } catch (IOException e) {
                throw new RuntimeException("Erreur de lecture du dossier " + dossier, e);
            }
        });
    }
    // ...
}
```

*Vérifié par : `AnalyseIpAsyncTest` (classe `Question2`).*

## Chaîner chargement et estimation

### Question 3

**Énoncé :** Complétez `estimerDepuisDossierAsync(String dossier, HyperLogLog)` : elle chaîne le chargement asynchrone de la Question 2 et l'estimation (`AnalyseIp.estimerIpUniques`) à l'aide de `thenApply`, et renvoie un `CompletableFuture<Long>`. Toujours aucun `join` : la chaîne complète est décrite sans bloquer.

[`src/main/java/main/AnalyseIpAsync.java`](src/main/java/main/AnalyseIpAsync.java) :

```java
public class AnalyseIpAsync {
    // ...
    /**
     * Enchaîne le chargement d'un dossier puis l'estimation de ses IP distinctes.
     *
     * @param dossier     le dossier à analyser
     * @param hyperLogLog l'estimateur à alimenter
     * @return une future portant le nombre estimé d'IP distinctes
     */
    public CompletableFuture<Long> estimerDepuisDossierAsync(String dossier, HyperLogLog hyperLogLog) {
        return chargerAccesAsync(dossier)
                .thenApply(acces -> AnalyseIp.estimerIpUniques(acces, hyperLogLog));
    }
    // ...
}
```

*Vérifié par : `AnalyseIpAsyncTest` (classe `Question3`).*

### Question 4

**Énoncé :** Exécutez `Main` (fourni) : il lance `estimerDepuisDossierAsync` sur le dossier `logs/`, affiche immédiatement un message montrant que le programme principal n'est pas bloqué, puis appelle `join` pour afficher l'estimation. Pourquoi le premier message s'affiche-t-il après quelques millisecondes seulement, alors que l'estimation n'arrive que plus tard ?

**pourquoi le premier message s'affiche-t-il avant l'estimation ?**

Parce que `supplyAsync` rend la main immédiatement : le chargement s'exécute dans un thread du pool pendant que `main` continue ; seul `join` bloque, au moment où la valeur est vraiment nécessaire.

## Gérer les erreurs avec une valeur de repli

### Question 5

**Énoncé :** Complétez `estimerDepuisDossierAsyncAvecRepli(String dossier, HyperLogLog, long valeurRepli)` : même chaîne que la Question 3, mais si elle se termine en erreur (dossier inexistant, par exemple), la future renvoie `valeurRepli` au lieu de propager l'exception. Utilisez `exceptionally`.

*gestion d'erreur avec exceptionally* — [`src/main/java/main/AnalyseIpAsync.java`](src/main/java/main/AnalyseIpAsync.java) :

```java
public class AnalyseIpAsync {
    private final AnalyseLogs analyse;
    // ...
    /**
     * Comme estimerDepuisDossierAsync, mais rend une valeur de repli au lieu d'échouer.
     *
     * @param dossier     le dossier à analyser
     * @param hyperLogLog l'estimateur à alimenter
     * @param valeurRepli la valeur rendue si l'analyse échoue
     * @return une future portant l'estimation, ou la valeur de repli
     */
    public CompletableFuture<Long> estimerDepuisDossierAsyncAvecRepli(String dossier, HyperLogLog hyperLogLog,
                                                                      long valeurRepli) {
        return estimerDepuisDossierAsync(dossier, hyperLogLog)
                .exceptionally(throwable -> valeurRepli);
    }
    // ...
}
```

*Vérifié par : `AnalyseIpAsyncTest` (classe `Question5`).*

## Paralléliser deux dossiers avec `thenCombine`

### Question 6

**Énoncé :** Complétez `estimerDeuxDossiersAsync(String dossier1, String dossier2, HyperLogLog)` : chargez les deux dossiers en parallèle (deux appels à `chargerAccesAsync`), combinez les deux listes d'accès obtenues avec `thenCombine`, puis estimez le nombre d'IP uniques sur la liste combinée avec le `HyperLogLog` fourni. Toujours aucun `join`.

[`src/main/java/main/AnalyseIpAsync.java`](src/main/java/main/AnalyseIpAsync.java) :

```java
public class AnalyseIpAsync {
    // ...
    /**
     * Charge deux dossiers de front, puis estime les IP distinctes de leur réunion.
     *
     * @param dossier1    le premier dossier
     * @param dossier2    le second dossier
     * @param hyperLogLog l'estimateur à alimenter
     * @return une future portant le nombre estimé d'IP distinctes des deux dossiers
     */
    public CompletableFuture<Long> estimerDeuxDossiersAsync(String dossier1, String dossier2,
                                                              HyperLogLog hyperLogLog) {
        return chargerAccesAsync(dossier1)
                .thenCombine(chargerAccesAsync(dossier2), (acces1, acces2) -> {
                    List<Acces> tousLesAcces = new ArrayList<>(acces1);
                    tousLesAcces.addAll(acces2);
                    return AnalyseIp.estimerIpUniques(tousLesAcces, hyperLogLog);
                });
    }
    // ...
}
```

*Vérifié par : `AnalyseIpAsyncTest` (classe `Question6`).*

## Paralléliser plusieurs dossiers avec `allOf`

### Question 7

**Énoncé :** Complétez `estimerPlusieursDossiersAsync(List<String> dossiers, Hasher)` : pour chaque dossier, lancez `estimerDepuisDossierAsync` avec sa **propre** instance `HyperLogLog` (pas de partage entre dossiers, pour éviter que plusieurs threads modifient le même objet en même temps), puis attendez que toutes les futures soient terminées avec `CompletableFuture.allOf` avant de renvoyer un `CompletableFuture<List<Long>>` contenant une estimation par dossier, dans le même ordre que la liste reçue.

[`src/main/java/main/AnalyseIpAsync.java`](src/main/java/main/AnalyseIpAsync.java) :

```java
public class AnalyseIpAsync {
    // ...
    /**
     * Analyse plusieurs dossiers de front, chacun avec son propre estimateur.
     *
     * @param dossiers les dossiers à analyser
     * @param hasher   la fonction d'empreinte confiée à chaque estimateur
     * @return une future portant une estimation par dossier, dans l'ordre des dossiers
     */
    public CompletableFuture<List<Long>> estimerPlusieursDossiersAsync(List<String> dossiers, Hasher hasher) {
        List<CompletableFuture<Long>> futures = new ArrayList<>();
        for (String dossier : dossiers) {
            futures.add(estimerDepuisDossierAsync(dossier, new HyperLogLog(hasher, 4)));
        }

        CompletableFuture<?>[] tableauFutures = futures.toArray(new CompletableFuture<?>[0]);
        return CompletableFuture.allOf(tableauFutures)
                .thenApply(v -> {
                    List<Long> estimations = new ArrayList<>();
                    for (CompletableFuture<Long> future : futures) {
                        estimations.add(future.join());
                    }
                    return estimations;
                });
    }
    // ...
}
```

*Vérifié par : `AnalyseIpAsyncTest` (classe `Question7`).*

## Comparer les temps d'exécution séquentiel et parallèle

### Question 8

**Énoncé :** Complétez `estimerPlusieursDossiersSequentiellement(List<String> dossiers, Hasher)` : même résultat que la Question 7 (une estimation par dossier, dans l'ordre), mais en traitant les dossiers **un par un**, en appelant `join` sur chaque dossier avant de passer au suivant (`estimerDepuisDossierAsync(...).join()` dans une boucle) — aucun parallélisme ici, c'est la version de référence.

**séquentiel ou parallèle, quel gain ?**

**Comparaison 1 (sans attente) : l'écart est faible et instable**, parfois même inversé d'une exécution à l'autre. Le travail mesuré est minuscule : quatre fichiers de 500 lignes, lus et estimés en quelques dizaines de millisecondes. Ce travail est du **calcul** : pour qu'il aille plus vite en parallèle, il faut plusieurs processeurs libres, et même alors le gain est noyé dans les coûts fixes (lancer les tâches dans le pool, JVM qui « chauffe » au début du programme, *garbage collector*). Sur une machine à un seul processeur, le parallèle ne peut rien gagner : les tâches se partagent le même cœur. L'ordre compte aussi : la version séquentielle tourne en premier et paie une partie de l'échauffement, ce qui peut faire croire à un gain.

**Comparaison 2 (100 ms d'attente par fichier) : l'écart devient net.** Chaque dossier lit 5 fichiers (l'index en cite 5, dont un introuvable), soit environ 500 ms d'attente par dossier :

- séquentiel : environ 3 × 500 ms = **1 500 ms**, la somme des temps de chaque dossier ;
- parallèle : environ **500 ms**, le temps du dossier le plus lent, car les trois attentes se recouvrent.

Le gain est là même sur un seul processeur, parce qu'un thread qui **attend** (disque, réseau, `sleep`) n'utilise pas le processeur : pendant qu'un thread attend, un autre peut avancer. C'est le cas d'usage principal de l'asynchrone : les entrées-sorties lentes, comme les appels à l'API de la séance 9.2 (Question 10).

À retenir : paralléliser du **calcul** ne fait gagner que s'il y a plusieurs cœurs et assez de travail ; paralléliser de l'**attente** fait gagner presque toujours.

[`src/main/java/main/AnalyseIpAsync.java`](src/main/java/main/AnalyseIpAsync.java) :

```java
public class AnalyseIpAsync {
    // ...
    /**
     * Analyse les mêmes dossiers l'un après l'autre, en attendant chaque résultat.
     *
     * Sert de point de comparaison : le résultat est identique à celui de
     * estimerPlusieursDossiersAsync, la durée ne l'est pas.
     *
     * @param dossiers les dossiers à analyser
     * @param hasher   la fonction d'empreinte confiée à chaque estimateur
     * @return une estimation par dossier, dans l'ordre des dossiers
     */
    public List<Long> estimerPlusieursDossiersSequentiellement(List<String> dossiers, Hasher hasher) {
        List<Long> estimations = new ArrayList<>();
        for (String dossier : dossiers) {
            estimations.add(estimerDepuisDossierAsync(dossier, new HyperLogLog(hasher, 4)).join());
        }
        return estimations;
    }

}
```

*Vérifié par : `AnalyseIpAsyncTest` (classe `Question8`).*

---

*Une remarque ou une erreur repérée ? [Signalez-le ici](https://forms.gle/UhpPjfS36XXmKS2F7).*

*Cette fiche a été rédigée conjointement avec [Claude Code](https://claude.com/claude-code) et [Codex](https://openai.com/codex).*
