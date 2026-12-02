package be.vinci.minijunit;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Le cœur du mini-JUnit : découvre les méthodes annotées @MonTest d'une classe
 * par réflexion, les exécute et produit un RapportExecution.
 */
public class TestRunner {

    // Question 2
    /**
     * Découvre les méthodes de test d'une classe, c'est-à-dire celles qui portent l'annotation
     * dédiée.
     *
     * @param classeDeTest la classe à inspecter
     * @return les méthodes annotées comme tests
     */
    public List<Method> trouverMethodesDeTest(Class<?> classeDeTest) {
        List<Method> methodes = new ArrayList<>();
        for (Method methode : classeDeTest.getDeclaredMethods()) {
            if (methode.isAnnotationPresent(MonTest.class)) {
                methodes.add(methode);
            }
        }
        methodes.sort(Comparator.comparing(Method::getName));
        return methodes;
    }

    // Question 3
    /**
     * Exécute les tests d'une classe et en dresse le rapport.
     *
     * Les méthodes désactivées sont ignorées, celles qui demandent des répétitions sont relancées
     * autant de fois, et un test qui lève une exception est consigné en échec sans interrompre les
     * suivants.
     *
     * @param classeDeTest la classe contenant les méthodes de test
     * @return le rapport d'exécution de la classe
     */
    public RapportExecution executerTests(Class<?> classeDeTest) {
        RapportExecution rapport = new RapportExecution();
        for (Method methode : trouverMethodesDeTest(classeDeTest)) {

            // Question 9 : @TestDesactive — statut IGNORE, méthode jamais invoquée
            if (methode.isAnnotationPresent(TestDesactive.class)) {
                rapport.ajouter(new ResultatTest(methode.getName(), libelle(methode),
                        ResultatTest.Statut.IGNORE, null));
                continue;
            }

            // Question 7 : @Repeter — n invocations, une instance fraîche par répétition
            int repetitions = methode.isAnnotationPresent(Repeter.class)
                    ? methode.getAnnotation(Repeter.class).fois()
                    : 1;
            for (int i = 0; i < repetitions; i++) {
                rapport.ajouter(executerTest(classeDeTest, methode));
            }
        }
        return rapport;
    }

    // Question 6 : libellé du rapport — la valeur de @Affichage, sinon le nom de la méthode
    private String libelle(Method methode) {
        return methode.isAnnotationPresent(Affichage.class)
                ? methode.getAnnotation(Affichage.class).valeur()
                : methode.getName();
    }

    // Question 3 : executerTest — une nouvelle instance par test, appel @AvantChaqueTest (Question 5) inclus
    private ResultatTest executerTest(Class<?> classeDeTest, Method methode) {
        try {
            Object instance = classeDeTest.getDeclaredConstructor().newInstance();
            executerAvantChaqueTest(classeDeTest, instance);
            methode.invoke(instance);
            return new ResultatTest(methode.getName(), libelle(methode),
                    ResultatTest.Statut.REUSSITE, null);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof AssertionError) {
                return new ResultatTest(methode.getName(), libelle(methode),
                        ResultatTest.Statut.ECHEC, cause.getMessage());
            }
            return new ResultatTest(methode.getName(), libelle(methode),
                    ResultatTest.Statut.ERREUR, cause.toString());
        } catch (ReflectiveOperationException e) {
            return new ResultatTest(methode.getName(), libelle(methode),
                    ResultatTest.Statut.ERREUR, e.toString());
        }
    }

    // Question 5 : support de @AvantChaqueTest
    private void executerAvantChaqueTest(Class<?> classeDeTest, Object instance)
            throws ReflectiveOperationException {
        for (Method methode : classeDeTest.getDeclaredMethods()) {
            if (methode.isAnnotationPresent(AvantChaqueTest.class)) {
                methode.invoke(instance);
            }
        }
    }

}
