package main;

import domaine.Acces;
import domaine.Hasher;
import domaine.HyperLogLog;
import util.Util;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * L'estimation d'adresses IP distinctes, menée de façon asynchrone.
 *
 * Chaque méthode rend une CompletableFuture plutôt qu'un résultat : le chargement des logs
 * et l'estimation peuvent alors se recouvrir, et plusieurs dossiers être traités de front. La
 * variante séquentielle est là pour comparer ce que ce recouvrement fait gagner.
 */
public class AnalyseIpAsync {

    private final AnalyseLogs analyse;

    /**
     * Crée l'analyse asynchrone au-dessus d'une analyse de logs.
     *
     * @param analyse l'analyse qui charge et convertit les fichiers de logs
     * @throws IllegalArgumentException si l'analyse est null
     */
    public AnalyseIpAsync(AnalyseLogs analyse) {
        Util.checkObject(analyse);
        this.analyse = analyse;
    }

    // Question 1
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

    // Question 2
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

    // Question 3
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

    // Question 5 : gestion d'erreur avec exceptionally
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

    // Question 6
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

    // Question 7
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

    // Question 8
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
