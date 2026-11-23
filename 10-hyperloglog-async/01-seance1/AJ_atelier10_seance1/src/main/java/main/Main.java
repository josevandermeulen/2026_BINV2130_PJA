package main;

import domaine.DefaultHasher;
import domaine.HyperLogLog;
import util.LecteurLogs;
import util.LogReader;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Programme de démonstration : charge les accès des fichiers de logs, puis affiche les statistiques
 * calculées à partir d'eux.
 */
public class Main {

    // Attente simulée à chaque lecture d'un fichier de logs, pour la seconde comparaison
    private static final int ATTENTE_MS = 100;

    public static void main(String[] args) {
        AnalyseIpAsync analyseAsync = new AnalyseIpAsync(new AnalyseLogs(new LogReader()));

        long debut = System.currentTimeMillis();
        CompletableFuture<Long> estimationFuture =
                analyseAsync.estimerDepuisDossierAsync("logs", new HyperLogLog(new DefaultHasher(), 4));

        System.out.println("Le programme principal continue pendant le chargement... ("
                + (System.currentTimeMillis() - debut) + " ms après le lancement)");

        System.out.println("Estimation HyperLogLog : " + estimationFuture.join()
                + " (obtenue après " + (System.currentTimeMillis() - debut) + " ms)");

        // "logs" réutilisé plusieurs fois pour la démonstration : dans un vrai projet, ce
        // seraient des dossiers différents (un par jour, un par serveur...)
        List<String> dossiers = List.of("logs", "logs", "logs");

        System.out.println();
        System.out.println("--- Comparaison 1 : lecture sur le disque, sans attente ---");
        System.out.println("Processeurs disponibles : " + Runtime.getRuntime().availableProcessors());
        comparer(analyseAsync, dossiers);

        // Même analyse, mais chaque lecture de fichier attend ATTENTE_MS (disque lent, réseau...)
        AnalyseIpAsync analyseLente =
                new AnalyseIpAsync(new AnalyseLogs(new LecteurLogsLent(new LogReader(), ATTENTE_MS)));

        System.out.println();
        System.out.println("--- Comparaison 2 : chaque lecture de fichier attend " + ATTENTE_MS + " ms ---");
        comparer(analyseLente, dossiers);
    }

    /**
     * Mesure et affiche la durée des versions séquentielle puis parallèle sur les mêmes dossiers.
     *
     * @param analyse  l'analyse à utiliser
     * @param dossiers les dossiers à analyser
     */
    private static void comparer(AnalyseIpAsync analyse, List<String> dossiers) {
        long debutSequentiel = System.currentTimeMillis();
        analyse.estimerPlusieursDossiersSequentiellement(dossiers, new DefaultHasher());
        System.out.println("Temps séquentiel (" + dossiers.size() + " dossiers) : "
                + (System.currentTimeMillis() - debutSequentiel) + " ms");

        long debutParallele = System.currentTimeMillis();
        analyse.estimerPlusieursDossiersAsync(dossiers, new DefaultHasher()).join();
        System.out.println("Temps parallèle (" + dossiers.size() + " dossiers) : "
                + (System.currentTimeMillis() - debutParallele) + " ms");
    }

    /**
     * Un lecteur de logs qui en enveloppe un autre et attend avant chaque lecture de fichier :
     * il simule un disque lent ou un serveur distant.
     */
    private static class LecteurLogsLent implements LecteurLogs {

        private final LecteurLogs lecteur;

        private final int attenteMs;

        LecteurLogsLent(LecteurLogs lecteur, int attenteMs) {
            this.lecteur = lecteur;
            this.attenteMs = attenteMs;
        }

        @Override
        public List<String> lireIndex(String chemin) throws IOException {
            return lecteur.lireIndex(chemin);
        }

        @Override
        public List<String> lireLignes(String chemin) throws IOException {
            try {
                Thread.sleep(attenteMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException("Lecture interrompue : " + chemin, e);
            }
            return lecteur.lireLignes(chemin);
        }

    }

}
