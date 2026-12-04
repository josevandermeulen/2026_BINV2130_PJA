# Atelier 11 : Introspection – séance 2 : solutions

*Énoncé : [`11B_2_exercices.md`](../AJ_atelier11_seance2/11B_2_exercices.md) — théorie : [`11B_1_theorie.md`](../AJ_atelier11_seance2/11B_1_theorie.md).*

## L'annotation `@NonNul`

### Question 1

**Énoncé :** Ouvrez l'annotation `NonNul` : elle est déclarée, mais il lui manque ses méta-annotations. Complétez-la pour qu'elle soit conservée à l'exécution et réservée aux **champs** — la cible n'est plus la même qu'en séance 1, voir la théorie (`11B_1_theorie.md`).

[`src/main/java/be/vinci/validation/NonNul.java`](src/main/java/be/vinci/validation/NonNul.java) :

```java
package be.vinci.validation;


/**
 * Marque un champ dont la valeur ne peut pas être nulle.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface NonNul {
}
```

*Vérifié par : `ValidateurTest` (classe `Question1`).*

## Découvrir les champs annotés

### Question 2

**Énoncé :** Complétez `trouverChampsAnnotes(Class<?>, Class<? extends Annotation>)` dans la classe `Validateur` : elle renvoie la liste des champs déclarés de la classe qui portent l'annotation reçue en paramètre (`getDeclaredFields`, `isAnnotationPresent`), triés par nom — l'ordre renvoyé par `getDeclaredFields` n'est pas garanti, le tri rend le rapport reproductible. Elle sert à toutes les questions suivantes : chacune la réutilise avec une annotation différente.

[`src/main/java/be/vinci/validation/Validateur.java`](src/main/java/be/vinci/validation/Validateur.java) :

```java
public class Validateur {
    // ...
    /**
     * Renvoie les champs d'une classe portant une annotation donnée.
     *
     * @param classe     la classe à inspecter
     * @param annotation l'annotation recherchée
     * @return les champs déclarés qui portent cette annotation
     */
    public List<Field> trouverChampsAnnotes(Class<?> classe, Class<? extends Annotation> annotation) {
        List<Field> champs = new ArrayList<>();
        for (Field champ : classe.getDeclaredFields()) {
            if (champ.isAnnotationPresent(annotation)) {
                champs.add(champ);
            }
        }
        champs.sort(Comparator.comparing(Field::getName));
        return champs;
    }
    // ...
}
```

*Vérifié par : `ValidateurTest` (classe `Question2`).*

## Lire la valeur des champs

### Question 3

**Énoncé :** Complétez `validerNonNul(Object)` : pour chaque champ `@NonNul` de la classe de l'objet, elle lit la valeur du champ et ajoute une `Violation` (le nom du champ + un message) si cette valeur est nulle. Attention, les champs d'`Etudiant` sont privés : `champ.get(objet)` lance une `IllegalAccessException` tant que vous n'avez pas appelé `champ.setAccessible(true)`.

[`src/main/java/be/vinci/validation/Validateur.java`](src/main/java/be/vinci/validation/Validateur.java) :

```java
public class Validateur {
    // ...
    /**
     * Vérifie que les champs annotés « non nul » ont bien une valeur.
     *
     * @param objet l'objet à contrôler
     * @return les violations relevées, vide si aucune
     */
    public List<Violation> validerNonNul(Object objet) {
        List<Violation> violations = new ArrayList<>();
        for (Field champ : trouverChampsAnnotes(objet.getClass(), NonNul.class)) {
            if (lireValeur(champ, objet) == null) {
                violations.add(new Violation(champ.getName(), "ne peut pas être nul"));
            }
        }
        return violations;
    }
    // ...
}
```

*lecture d'un champ privé — setAccessible avant field.get* — [`src/main/java/be/vinci/validation/Validateur.java`](src/main/java/be/vinci/validation/Validateur.java) :

```java
public class Validateur {
    // ...
    private Object lireValeur(Field champ, Object objet) {
        try {
            champ.setAccessible(true);
            return champ.get(objet);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Champ illisible : " + champ.getName(), e);
        }
    }
    // ...
}
```

*Vérifié par : `ValidateurTest` (classe `Question3`).*

## Lire l'élément d'une annotation

### Question 4

**Énoncé :** Complétez `validerLongueurMin(Object)` : l'annotation `LongueurMin` porte un élément `int valeur` — le nombre minimal de caractères exigé. Pour chaque champ `@LongueurMin`, lisez ce minimum sur l'annotation (`getAnnotation(LongueurMin.class).valeur()`), puis la valeur du champ : si c'est une `String` plus courte que le minimum, ajoutez une `Violation`. Un champ nul n'est pas une violation de longueur — c'est l'affaire de `@NonNul`.

[`src/main/java/be/vinci/validation/Validateur.java`](src/main/java/be/vinci/validation/Validateur.java) :

```java
public class Validateur {
    // ...
    /**
     * Vérifie que les champs annotés d'une longueur minimale l'atteignent.
     *
     * @param objet l'objet à contrôler
     * @return les violations relevées, vide si aucune
     */
    public List<Violation> validerLongueurMin(Object objet) {
        List<Violation> violations = new ArrayList<>();
        for (Field champ : trouverChampsAnnotes(objet.getClass(), LongueurMin.class)) {
            int minimum = champ.getAnnotation(LongueurMin.class).valeur();
            Object valeur = lireValeur(champ, objet);
            if (valeur instanceof String && ((String) valeur).length() < minimum) {
                violations.add(new Violation(champ.getName(),
                        "longueur minimale de " + minimum + " caractères"));
            }
        }
        return violations;
    }
    // ...
}
```

*Vérifié par : `ValidateurTest` (classe `Question4`).*

## Valider un objet complet

### Question 5

**Énoncé :** Complétez `valider(Object)` : elle renvoie un `RapportValidation` agrégeant **toutes** les violations de l'objet (`ajouterToutes`) — celles de la Question 3 et celles de la Question 4 (puis celles des Questions 9 et 10 si vous faites les parties optionnelles). Exécutez ensuite le `Main` fourni : il valide un étudiant correct puis un étudiant fautif et affiche les deux rapports.

[`src/main/java/be/vinci/validation/Validateur.java`](src/main/java/be/vinci/validation/Validateur.java) :

```java
public class Validateur {
    // ...
    /**
     * Applique toutes les validations connues et rassemble leurs violations.
     *
     * @param objet l'objet à contrôler
     * @return le rapport des violations relevées
     */
    public RapportValidation valider(Object objet) {
        RapportValidation rapport = new RapportValidation();
        rapport.ajouterToutes(validerNonNul(objet));
        rapport.ajouterToutes(validerLongueurMin(objet));
        rapport.ajouterToutes(validerPositif(objet));
        rapport.ajouterToutes(validerRecursivement(objet));
        return rapport;
    }
    // ...
}
```

*Vérifié par : `ValidateurTest` (classe `Question5`).*

## Écrire dans les champs

### Question 6

**Énoncé :** Jusqu'ici, le validateur ne fait que **lire** les champs ; la réflexion permet aussi de les **modifier**, avec `champ.set(objet, valeur)` (voir la théorie). L'annotation `ValeurParDefaut` (fournie) porte un élément `String valeur` ; dans `Etudiant`, le champ `section` la porte. Complétez `appliquerValeursParDefaut(Object)` : pour chaque champ `@ValeurParDefaut` dont la valeur est nulle, écrivez-y la valeur de l'annotation ; un champ déjà rempli n'est pas modifié. Comme pour la lecture, le champ est privé : appelez `setAccessible(true)` avant `champ.set`. Décommentez la fin du `Main` et relancez-le : l'étudiant créé sans section reçoit la section par défaut.

[`src/main/java/be/vinci/validation/Validateur.java`](src/main/java/be/vinci/validation/Validateur.java) :

```java
public class Validateur {
    // ...
    /**
     * Remplit les champs annotés « valeur par défaut » restés nuls avec la valeur de leur
     * annotation.
     *
     * @param objet l'objet à compléter
     */
    public void appliquerValeursParDefaut(Object objet) {
        for (Field champ : trouverChampsAnnotes(objet.getClass(), ValeurParDefaut.class)) {
            if (lireValeur(champ, objet) == null) {
                ecrireValeur(champ, objet, champ.getAnnotation(ValeurParDefaut.class).valeur());
            }
        }
    }
    // ...
}
```

*écriture d'un champ privé — setAccessible avant field.set* — [`src/main/java/be/vinci/validation/Validateur.java`](src/main/java/be/vinci/validation/Validateur.java) :

```java
public class Validateur {
    // ...
    private void ecrireValeur(Field champ, Object objet, Object valeur) {
        try {
            champ.setAccessible(true);
            champ.set(objet, valeur);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Champ non modifiable : " + champ.getName(), e);
        }
    }
    // ...
}
```

*Vérifié par : `ValidateurTest` (classe `Question6`).*

## Observations

### Question 7

**Énoncé :** Retirez (temporairement) l'appel `setAccessible(true)` de votre Question 3 et relancez les tests : que se passe-t-il ? Pourquoi cet appel est-il nécessaire, et qu'en déduisez-vous sur ce que `private` protège — et ne protège pas — face à la réflexion ?

**pourquoi `setAccessible(true)` ?**

Les champs d'`Etudiant` sont `private` : sans `setAccessible(true)`, `field.get` lance une `IllegalAccessException` — la réflexion respecte par défaut les modificateurs d'accès. L'appel `setAccessible(true)` désactive ce contrôle pour ce `Field` et permet la lecture depuis l'extérieur de la classe.

Ce qu'il faut en déduire : l'encapsulation est une protection **à la compilation**, pas une barrière de sécurité à l'exécution. Un code qui a accès à la réflexion peut lire (et écrire) les champs privés de vos objets. C'est précisément ce qui permet aux frameworks (validation, JPA, sérialisation JSON, injection de dépendances...) de travailler avec vos classes sans exiger de getters publics — mais c'est aussi pourquoi `private` ne suffit jamais à protéger un secret.

### Question 8

**Énoncé :** Ce que vous venez de construire s'appelle la **validation déclarative** : la règle est déclarée sur le champ par une annotation, et un mécanisme générique la vérifie pour n'importe quelle classe. C'est le principe du framework standard de Java, **Jakarta Bean Validation**. Comparez ce validateur au `Util.checkObject`/`checkString` que vos constructeurs appellent depuis l'atelier 1 : qu'est-ce qui change dans la façon d'exprimer la règle ?

**le lien avec `Util.checkObject` et Jakarta Bean Validation**

Depuis le début du quadrimestre, vos constructeurs valident leurs paramètres **impérativement** : ils appellent `Util.checkObject(nom)`, `Util.checkString(matricule)`... au moment précis où l'objet est construit, et chaque règle est une ligne de code dans le constructeur.

Le validateur de cet atelier exprime les mêmes règles **déclarativement** : la contrainte est posée sur le champ (`@NonNul`, `@LongueurMin(valeur = 3)`), et c'est un mécanisme générique — le `Validateur`, via la réflexion — qui la fait respecter, pour n'importe quelle classe, sans que celle-ci contienne le moindre code de validation.

C'est exactement l'approche de **Jakarta Bean Validation**, le standard Java de validation : `@NotNull` correspond à notre `@NonNul`, `@Size(min = 3)` à notre `@LongueurMin`, `@Positive` à notre `@Positif` et `@Valid` à notre `@Valide`. Vous le retrouverez dans les frameworks web (Spring, Jakarta EE), où les objets reçus du client sont validés automatiquement à partir de ces annotations.

## Parties optionnelles

### `@Positif`

#### Question 9

**Énoncé :** Complétez `validerPositif(Object)` : l'annotation `Positif` (fournie) marque un champ numérique dont la valeur doit être strictement positive. Pour chaque champ `@Positif` dont la valeur est un `Number`, ajoutez une `Violation` si `doubleValue()` n'est pas strictement positive — rappel de la théorie : pour un champ `int`, `champ.get` renvoie un `Integer`, qui est un `Number`. N'oubliez pas de raccorder cette validation à `valider` (Question 5).

*support de @Positif* — [`src/main/java/be/vinci/validation/Validateur.java`](src/main/java/be/vinci/validation/Validateur.java) :

```java
public class Validateur {
    // ...
    /**
     * Vérifie que les champs annotés « positif » portent une valeur strictement positive.
     *
     * @param objet l'objet à contrôler
     * @return les violations relevées, vide si aucune
     */
    public List<Violation> validerPositif(Object objet) {
        List<Violation> violations = new ArrayList<>();
        for (Field champ : trouverChampsAnnotes(objet.getClass(), Positif.class)) {
            Object valeur = lireValeur(champ, objet);
            if (valeur instanceof Number && ((Number) valeur).doubleValue() <= 0) {
                violations.add(new Violation(champ.getName(), "doit être strictement positif"));
            }
        }
        return violations;
    }
    // ...
}
```

*Vérifié par : `ValidateurTest` (classe `Question9`).*

### `@Valide`

#### Question 10

**Énoncé :** Complétez `validerRecursivement(Object)` : l'annotation `Valide` (fournie) marque un champ objet à valider **récursivement** — dans `Etudiant`, le champ `adresse` la porte, et `Adresse` déclare ses propres contraintes. Pour chaque champ `@Valide` non nul, validez l'objet référencé (avec `valider`) et rapportez ses violations en préfixant leur champ du nom du champ porteur (par exemple `adresse.rue`). Un champ `@Valide` nul n'est pas validé récursivement — le signaler est l'affaire de `@NonNul`. Raccordez cette validation à `valider`, et observez le rapport de l'étudiant fautif du `Main` : la rue manquante de son adresse doit maintenant apparaître.

*support de @Valide — validation récursive d'un champ objet* — [`src/main/java/be/vinci/validation/Validateur.java`](src/main/java/be/vinci/validation/Validateur.java) :

```java
public class Validateur {
    // ...
    /**
     * Valide les champs annotés « à valider » en descendant dans l'objet qu'ils portent.
     *
     * C'est ce qui permet de contrôler l'adresse d'un étudiant en même temps que l'étudiant
     * lui-même, sans que le validateur connaisse l'une ou l'autre classe.
     *
     * @param objet l'objet à contrôler
     * @return les violations relevées dans les objets imbriqués, vide si aucune
     */
    public List<Violation> validerRecursivement(Object objet) {
        List<Violation> violations = new ArrayList<>();
        for (Field champ : trouverChampsAnnotes(objet.getClass(), Valide.class)) {
            Object valeur = lireValeur(champ, objet);
            if (valeur == null) {
                continue;
            }
            for (Violation violation : valider(valeur).getViolations()) {
                violations.add(new Violation(champ.getName() + "." + violation.getChamp(),
                        violation.getMessage()));
            }
        }
        return violations;
    }

}
```

*Vérifié par : `ValidateurTest` (classe `Question10`).*

---

*Une remarque ou une erreur repérée ? [Signalez-le ici](https://forms.gle/UhpPjfS36XXmKS2F7).*

*Cette fiche a été rédigée conjointement avec [Claude Code](https://claude.com/claude-code) et [Codex](https://openai.com/codex).*
