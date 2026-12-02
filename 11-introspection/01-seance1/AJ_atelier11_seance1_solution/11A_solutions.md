# Atelier 11 : Introspection – séance 1 : solutions

*Énoncé : [`11A_2_exercices.md`](../AJ_atelier11_seance1/11A_2_exercices.md) — théorie : [`11A_1_theorie.md`](../AJ_atelier11_seance1/11A_1_theorie.md).*

## L'annotation `@MonTest`

### Question 1

**Énoncé :** Ouvrez l'annotation `MonTest` : elle est déclarée, mais il lui manque ses méta-annotations. Complétez-la pour qu'elle soit conservée à l'exécution (sans quoi la réflexion ne la verra jamais) et réservée aux méthodes. La théorie (`11A_1_theorie.md`) reprend la syntaxe exacte.

[`src/main/java/be/vinci/minijunit/MonTest.java`](src/main/java/be/vinci/minijunit/MonTest.java) :

```java
package be.vinci.minijunit;


/**
 * Marque une méthode comme méthode de test à exécuter par le TestRunner.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface MonTest {
}
```

*Vérifié par : `TestRunnerTest` (classe `Question1`).*

## Découvrir les méthodes de test

### Question 2

**Énoncé :** Complétez `trouverMethodesDeTest(Class<?>)` dans la classe `TestRunner` : elle renvoie la liste des méthodes déclarées de la classe qui portent l'annotation `@MonTest` (`getDeclaredMethods`, `isAnnotationPresent`), triées par nom — l'ordre renvoyé par `getDeclaredMethods` n'est pas garanti, le tri rend le rapport reproductible. Les méthodes non annotées (comme `pasUnTest` dans `ExempleTests`) ne doivent jamais être renvoyées.

[`src/main/java/be/vinci/minijunit/TestRunner.java`](src/main/java/be/vinci/minijunit/TestRunner.java) :

```java
public class TestRunner {
    // ...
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
    // ...
}
```

*Vérifié par : `TestRunnerTest` (classe `Question2`).*

## Exécuter les tests

### Question 3

**Énoncé :** Complétez `executerTests(Class<?>)` : pour chaque méthode de test trouvée à la Question 2, elle crée une **nouvelle instance** de la classe (`getDeclaredConstructor().newInstance()` — une instance par test, comme le vrai JUnit, pour que les tests ne partagent aucun état), invoque la méthode, et ajoute au rapport un `ResultatTest` :

[`src/main/java/be/vinci/minijunit/TestRunner.java`](src/main/java/be/vinci/minijunit/TestRunner.java) :

```java
public class TestRunner {
    // ...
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
            // ...
        }
    }
}
```

*executerTest — une nouvelle instance par test, appel @AvantChaqueTest (Question 5) inclus* — [`src/main/java/be/vinci/minijunit/TestRunner.java`](src/main/java/be/vinci/minijunit/TestRunner.java) :

```java
public class TestRunner {
    // ...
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
    // ...
}
```

*Vérifié par : `TestRunnerTest` (classe `Question3`).*

### Question 4

**Énoncé :** Exécutez ensuite `Main` (package `be.vinci.main`) (fourni) : il lance votre `TestRunner` sur `CalculatriceTest`, la classe de tests écrite pour le mini-JUnit. À ce stade, les trois tests sont en `ERREUR` (une `NullPointerException`) : c'est normal, la méthode `@AvantChaqueTest` qui initialise l'attribut `calculatrice` n'est pas encore appelée par votre `TestRunner` — ce sera l'objet de la Question 5, après laquelle les trois tests réussiront. Mais remarquez que les trois méthodes ont bien été trouvées et exécutées, alors qu'aucune ligne de votre code ne mentionne `CalculatriceTest` ni ses méthodes. Qu'est-ce qui a permis cela ?

**qu'est-ce qui a permis d'exécuter `CalculatriceTest` sans la nommer ?**

La réflexion : la classe est inspectée à l'exécution, ses méthodes annotées sont découvertes et invoquées dynamiquement — exactement ce que fait JUnit avec vos classes de tests depuis l'atelier 3.

Quant aux trois `ERREUR` : `CalculatriceTest` compte sur sa méthode `@AvantChaqueTest` pour créer la `Calculatrice`. Tant que le `TestRunner` ne l'appelle pas (Question 5), l'attribut `calculatrice` reste `null` et chaque test lance une `NullPointerException` — une exception qui n'est pas une `AssertionError`, d'où le statut `ERREUR` et non `ECHEC`.

## `@AvantChaqueTest` : préparer chaque test

### Question 5

**Énoncé :** L'annotation `AvantChaqueTest` (fournie, équivalent de `@BeforeEach`) marque une méthode de préparation. Modifiez `executerTests` pour qu'avant chaque test, la ou les méthodes annotées `@AvantChaqueTest` de la classe soient invoquées sur l'instance fraîchement créée — regardez `CalculatriceTest` : c'est ainsi que son attribut `calculatrice` est initialisé avant chaque test. Relancez `Main` : les trois tests réussissent maintenant.

*support de @AvantChaqueTest* — [`src/main/java/be/vinci/minijunit/TestRunner.java`](src/main/java/be/vinci/minijunit/TestRunner.java) :

```java
public class TestRunner {
    // ...
    private void executerAvantChaqueTest(Class<?> classeDeTest, Object instance)
            throws ReflectiveOperationException {
        for (Method methode : classeDeTest.getDeclaredMethods()) {
            if (methode.isAnnotationPresent(AvantChaqueTest.class)) {
                methode.invoke(instance);
            }
        }
    }

}
```

*Vérifié par : `TestRunnerTest` (classe `Question5`).*

## `@Affichage` : un libellé dans le rapport

### Question 6

**Énoncé :** L'annotation `Affichage` (fournie, équivalent de `@DisplayName`) porte un élément `String valeur` : un libellé lisible pour une méthode de test — la théorie (`11A_1_theorie.md`, section « Annotations à élément ») montre comment lire la valeur d'un élément. Modifiez `executerTests` pour que le rapport affiche ce libellé à la place du nom de la méthode quand l'annotation est présente : `ResultatTest` (fourni) a un constructeur à quatre paramètres qui reçoit le libellé en plus du nom de la méthode. Regardez `CalculatriceTest` : deux de ses méthodes portent déjà `@Affichage`, la sortie de `Main` doit maintenant montrer leurs libellés.

*libellé du rapport — la valeur de @Affichage, sinon le nom de la méthode* — [`src/main/java/be/vinci/minijunit/TestRunner.java`](src/main/java/be/vinci/minijunit/TestRunner.java) :

```java
public class TestRunner {
    // ...
    private String libelle(Method methode) {
        return methode.isAnnotationPresent(Affichage.class)
                ? methode.getAnnotation(Affichage.class).valeur()
                : methode.getName();
    }
    // ...
}
```

*Vérifié par : `TestRunnerTest` (classe `Question6`).*

## `@Repeter` : répéter un test

### Question 7

**Énoncé :** L'annotation `Repeter` (fournie, équivalent de `@RepeatedTest`) porte un élément `int fois`. Modifiez `executerTests` pour qu'une méthode de test annotée `@Repeter` soit invoquée `fois` fois : une **nouvelle instance** de la classe pour chaque répétition, et un `ResultatTest` ajouté au rapport par répétition.

*@Repeter — n invocations, une instance fraîche par répétition* — [`src/main/java/be/vinci/minijunit/TestRunner.java`](src/main/java/be/vinci/minijunit/TestRunner.java) :

```java
public class TestRunner {
    // ...
    public RapportExecution executerTests(Class<?> classeDeTest) {
        // ...
        for (Method methode : trouverMethodesDeTest(classeDeTest)) {
            // ...
            int repetitions = methode.isAnnotationPresent(Repeter.class)
                    ? methode.getAnnotation(Repeter.class).fois()
                    : 1;
            for (int i = 0; i < repetitions; i++) {
                rapport.ajouter(executerTest(classeDeTest, methode));
            }
        }
        return rapport;
    }
    // ...
}
```

*Vérifié par : `TestRunnerTest` (classe `Question7`).*

### Question 8

**Énoncé :** Regardez la classe de tests factice `ExempleTestsAvecRepetition` : son test incrémente un attribut `compteur` et vérifie qu'il vaut 1. Pourquoi exiger une instance fraîche par répétition — que se passerait-il si les trois répétitions partageaient la même instance ?

**pourquoi une instance fraîche par répétition ?**

Pour que chaque répétition parte du même état initial. Si les répétitions partageaient la même instance, tout ce que la première exécution modifie dans les attributs resterait visible pour les suivantes : le résultat d'une répétition dépendrait alors de celles d'avant, et un test répété pourrait réussir la première fois puis échouer les suivantes (ou l'inverse). C'est visible dans `ExempleTestsAvecRepetition` : le test incrémente un attribut `compteur` et vérifie qu'il vaut 1 — il ne réussit ses trois répétitions que si chacune s'exécute sur une nouvelle instance. C'est la même règle d'isolation que le « une nouvelle instance par test » de la Question 3, appliquée au niveau de chaque répétition — et c'est aussi ce que fait le vrai JUnit avec `@RepeatedTest`.

## Parties optionnelles

### `@TestDesactive` : ignorer un test

#### Question 9

**Énoncé :** L'annotation `TestDesactive` (fournie, équivalent de `@Disabled`) désactive une méthode de test. Modifiez `executerTests` (package `be.vinci.minijunit`) pour qu'une méthode annotée `@TestDesactive` ne soit **jamais invoquée** : elle apparaît dans le rapport avec le statut `IGNORE` (message `null`), et le compteur « ignorés » du rapport en tient compte. La classe de tests factice `ExempleTestsAvecDesactive` vérifie que la méthode désactivée n'est pas exécutée : elle lancerait une exception si elle l'était.

*@TestDesactive — statut IGNORE, méthode jamais invoquée* — [`src/main/java/be/vinci/minijunit/TestRunner.java`](src/main/java/be/vinci/minijunit/TestRunner.java) :

```java
public class TestRunner {
    // ...
    public RapportExecution executerTests(Class<?> classeDeTest) {
        // ...
        for (Method methode : trouverMethodesDeTest(classeDeTest)) {
            // ...
            if (methode.isAnnotationPresent(TestDesactive.class)) {
                rapport.ajouter(new ResultatTest(methode.getName(), libelle(methode),
                        ResultatTest.Statut.IGNORE, null));
                continue;
            }
            // ...
        }
    }
}
```

*Vérifié par : `TestRunnerTest` (classe `Question9`).*

### Question d'examen : mini framework de tests

#### Question 10

**Énoncé :** Complétez la méthode `run(Class<?> testClass)` de `TestRunner` : elle instancie la classe reçue en paramètre via son constructeur sans argument, découvre toutes les méthodes annotées `@Test`, invoque chacune d'elles, capture les exceptions pour distinguer succès et échec — `invoke` emballe l'exception du test dans une `InvocationTargetException`, l'exception d'origine est dans `getCause` ; reprenez son message dans le `TestResult` — et renvoie la liste des `TestResult` obtenus, un par méthode `@Test` trouvée.

**le TestRunner de l'examen (be.vinci.minitest)**

La réponse est la méthode `run` de
`src/main/java/be/vinci/minitest/TestRunner.java`. Les étapes attendues :

1. instancier la classe de test par réflexion :
   `testClass.getDeclaredConstructor().newInstance()` ;
2. parcourir `getDeclaredMethods()` et filtrer avec
   `isAnnotationPresent(Test.class)` ;
3. lire la description via `method.getAnnotation(Test.class).description()` ;
4. invoquer la méthode (`method.invoke(instance)`, ici via le petit helper
   `invoque`) : sans exception, le test a réussi ;
5. distinguer les deux échecs — `InvocationTargetException` (le test a lancé
   quelque chose : le vrai motif est dans `e.getCause()`) et
   `IllegalAccessException` (méthode inaccessible).

Le piège classique de l'examen est le point 5 : oublier `getCause()` et
afficher le message de l'`InvocationTargetException` elle-même, qui est vide.

*la méthode run* — voir [`src/main/java/be/vinci/minitest/TestRunner.java`](src/main/java/be/vinci/minitest/TestRunner.java).

---

*Une remarque ou une erreur repérée ? [Signalez-le ici](https://forms.gle/UhpPjfS36XXmKS2F7).*

*Cette fiche a été rédigée conjointement avec [Claude Code](https://claude.com/claude-code) et [Codex](https://openai.com/codex).*
