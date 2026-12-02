package be.vinci.minitest;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Mini framework de tests inspiré de JUnit.
 */
public class TestRunner {

    // Question 10 [pointeur] : la méthode run
    /**
     * Découvre et exécute tous les tests d'une classe.
     *
     * @param testClass la classe contenant les méthodes annotées @Test
     * @return la liste des résultats, un par méthode @Test trouvée
     */
    public List<TestResult> run(Class<?> testClass) throws Exception {
        List<TestResult> results = new ArrayList<>();

        Object instance = testClass.getDeclaredConstructor().newInstance();

        Method[] methods = testClass.getDeclaredMethods();

        for (Method method : methods) {

            if (method.isAnnotationPresent(Test.class)) {

                String description = method.getAnnotation(Test.class).description();

                try {
                    invoque(method, instance);

                    // Si on arrive ici sans exception, le test a réussi.
                    results.add(new TestResult(method.getName(), description, true, null));

                } catch (InvocationTargetException e) {
                    results.add(new TestResult(
                            method.getName(), description, false,
                            e.getCause().getMessage()
                    ));

                } catch (IllegalAccessException e) {
                    results.add(new TestResult(
                            method.getName(), description, false,
                            "Méthode inaccessible : " + e.getMessage()
                    ));
                }
            }
        }

        return results;
    }

    /**
     * Invoque method sur instance via la Reflection.
     *
     * Note : la déclaration "throws" ici rend les catch de run() valides.
     *        method.invoke() emballe toute exception du test dans InvocationTargetException.
     *
     * @param method   la méthode de test à exécuter
     * @param instance l'objet sur lequel l'exécuter
     * @throws InvocationTargetException si le corps du test lève une exception
     * @throws IllegalAccessException    si la méthode n'est pas accessible
     */
    private void invoque(Method method, Object instance)
            throws InvocationTargetException, IllegalAccessException {
        method.invoke(instance);
    }

    // -------------------------------------------------------------------------
    // Fourni — affiche le rapport de tests. Aucune modification nécessaire.
    // -------------------------------------------------------------------------
    /**
     * Affiche le rapport d'exécution : le détail par test, puis le bilan.
     *
     * @param results   les résultats à afficher
     * @param className le nom de la classe testée
     */
    public void printReport(List<TestResult> results, String className) {
        System.out.println("=== Rapport de Tests : " + className + " ===\n");

        int passed = 0;
        int failed = 0;

        for (TestResult r : results) {
            String status = r.isPassed() ? "[PASS]" : "[FAIL]";
            String desc = r.getDescription().isEmpty() ? "(aucune description)" : r.getDescription();
            System.out.printf("%-6s %-30s - %s%n", status, r.getMethodName(), desc);

            if (!r.isPassed() && r.getErrorMessage() != null) {
                System.out.println("       Erreur : " + r.getErrorMessage());
            }

            if (r.isPassed()) {
                passed++;
            } else {
                failed++;
            }
        }

        System.out.printf("%nRésultat : %d réussi(s), %d échoué(s), %d au total%n",
                passed, failed, results.size());
    }
}
