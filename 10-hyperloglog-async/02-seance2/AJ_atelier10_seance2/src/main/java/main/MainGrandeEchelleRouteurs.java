package main;

import domaine.DefaultHasher;
import util.LecteurLogs;
import util.LogReader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Programme de démonstration : génère un parc de routeurs volumineux, puis compare la fusion
 * séquentielle des estimateurs à leur fusion asynchrone, sans puis avec une attente par fichier.
 */
public class MainGrandeEchelleRouteurs {

    private static final String DOSSIER = "logs-routeurs";
    private static final int NB_ROUTEURS = 20;
    private static final int NB_LIGNES_PAR_ROUTEUR = 50_000;

    // Attente simulée à chaque lecture d'un fichier de logs, pour la seconde comparaison
    private static final int ATTENTE_MS = 100;

    public static void main(String[] args) throws IOException {
        if (!Files.exists(Path.of(DOSSIER))) {
            System.out.println("Génération de " + NB_ROUTEURS + " fichiers routeurs de " + NB_LIGNES_PAR_ROUTEUR
                    + " accès dans " + DOSSIER + "... (une seule fois)");
            GenerateurLogs.genererParRouteur(DOSSIER, NB_ROUTEURS, NB_LIGNES_PAR_ROUTEUR);
        }

        System.out.println();
        System.out.println("--- Comparaison 1 : lecture sur le disque, sans attente ---");
        System.out.println("Processeurs disponibles : " + Runtime.getRuntime().availableProcessors());
        comparer(new AnalyseRouteurs(new AnalyseLogs(new LogReader()), new DefaultHasher()));

        // Même analyse, mais chaque lecture de fichier attend ATTENTE_MS (disque lent, réseau...)
        LecteurLogs lecteurLent = new LecteurLogsLent(new LogReader(), ATTENTE_MS);

        System.out.println();
        System.out.println("--- Comparaison 2 : chaque lecture de fichier attend " + ATTENTE_MS + " ms ---");
        comparer(new AnalyseRouteurs(new AnalyseLogs(lecteurLent), new DefaultHasher()));

        System.out.println();
        System.out.println("Les estimations sont identiques : la fusion (max registre par registre)");
        System.out.println("est commutative et associative, l'ordre des traitements n'a donc aucune importance.");
    }

    /**
     * Mesure et affiche l'estimation et la durée des versions séquentielle puis asynchrone.
     *
     * @param analyse l'analyse à utiliser
     * @throws IOException si l'index ou un fichier ne peut pas être lu
     */
    private static void comparer(AnalyseRouteurs analyse) throws IOException {
        long debutSequentiel = System.currentTimeMillis();
        long estimationSequentielle = analyse.fusionnerTousLesRouteurs(DOSSIER).estimerCardinalite();
        System.out.println("Estimation séquentielle (un routeur après l'autre) : "
                + estimationSequentielle + " en " + (System.currentTimeMillis() - debutSequentiel) + " ms");

        long debutAsync = System.currentTimeMillis();
        long estimationAsync = analyse.fusionnerTousLesRouteursAsync(DOSSIER).join().estimerCardinalite();
        System.out.println("Estimation asynchrone (un CompletableFuture par routeur) : "
                + estimationAsync + " en " + (System.currentTimeMillis() - debutAsync) + " ms");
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
