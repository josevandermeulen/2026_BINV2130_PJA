package main;

import domaine.Acces;
import domaine.Hasher;
import domaine.HyperLogLog;
import util.Util;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;

/**
 * L'estimation des IP distinctes vues par un parc de routeurs, chacun avec son fichier de logs.
 *
 * Chaque routeur est estimé séparément, puis les estimateurs sont fusionnés : aucune liste d'IP
 * n'est jamais rassemblée en mémoire. La variante asynchrone traite les routeurs de front.
 */
public class AnalyseRouteurs {

    private static final int NB_BITS_INDEX = 4;

    private final AnalyseLogs analyse;

    private final Hasher hasher;

    /**
     * Crée l'analyse d'un parc de routeurs.
     *
     * @param analyse l'analyse qui charge et convertit les fichiers de logs
     * @param hasher  la fonction d'empreinte confiée aux estimateurs
     * @throws IllegalArgumentException si l'un des paramètres est null
     */
    public AnalyseRouteurs(AnalyseLogs analyse, Hasher hasher) {
        Util.checkObject(analyse);
        Util.checkObject(hasher);
        this.analyse = analyse;
        this.hasher = hasher;
    }

    // Question 2 : un HyperLogLog local pour un fichier routeur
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

    // Question 3 : fusion séquentielle de tous les routeurs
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

    // Question 4 : un CompletableFuture par fichier routeur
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

    // Question 5 : fusion asynchrone — les futures de tous les routeurs combinées avec thenCombine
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
