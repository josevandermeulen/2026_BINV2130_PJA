# Atelier 11 : Introspection – séance 2

## Objectif

L'objectif de cette séance est de construire un **mini validateur d'objets par annotations** — le cœur de Jakarta Bean Validation : des annotations posées sur les champs d'une classe (`@NonNul`, `@LongueurMin`) déclarent les contraintes, et un [`Validateur`](src/main/java/be/vinci/validation/Validateur.java) (package `be.vinci.validation`) découvre ces champs par réflexion, lit leur valeur et rapporte chaque contrainte enfreinte ; il complète aussi les champs laissés vides en **écrivant** dedans. Après la réflexion sur les méthodes en séance 1, c'est la réflexion sur les **champs** : `getDeclaredFields`, `setAccessible`, `Field.get`, `Field.set`.

## Concepts

1. Réflexion sur les champs (`getDeclaredFields`, `Field.get`)
2. Accès aux champs privés (`setAccessible`) et limites de l'encapsulation
3. Écriture dans un champ (`Field.set`)
4. Annotations ciblant les champs (`ElementType.FIELD`)
5. Annotations à élément (`getAnnotation`, lecture de la valeur)
6. Validation déclarative (le principe de Jakarta Bean Validation)

## Vidéos

1. [Introspection - Machine Virtuelle Java JVM](https://www.youtube.com/watch?v=hozaDXJ7J2Y)
2. [Introspection - typage statique](https://www.youtube.com/watch?v=aFIYXPp-5MY)
3. [Introspection - Inspection d'une classe](https://www.youtube.com/watch?v=s8D-yfzdkSI)
4. [Introspection - Inspection et instanciation d'objets](https://www.youtube.com/watch?v=W7EYb072Rgc)
5. [Introspection - Annotation et mini JUnit](https://www.youtube.com/watch?v=Vo-nmSstLF8)

## Exercices

### Introduction

Depuis le début du quadrimestre, vos constructeurs valident leurs paramètres à coups de `Util.checkObject(nom)`, `Util.checkString(matricule)`... Chaque règle est une ligne de code impérative, répétée de constructeur en constructeur. Les frameworks font autrement : la règle est **déclarée** sur le champ, une bonne fois pour toutes, sous forme d'annotation — et un mécanisme générique la fait respecter pour n'importe quelle classe.

Dans cette séance, vous construisez ce mécanisme. La classe [`Etudiant`](src/main/java/be/vinci/domaine/Etudiant.java) (package `be.vinci.domaine`) déclare ses contraintes sur ses champs :

```java
@NonNul
@LongueurMin(valeur = 3)
private final String nom;
```

et votre `Validateur` les fait respecter : il découvre par réflexion les champs annotés, lit leur valeur (privée !) et produit un [`RapportValidation`](src/main/java/be/vinci/validation/RapportValidation.java) listant chaque [`Violation`](src/main/java/be/vinci/validation/Violation.java).

Cette séance est un projet **indépendant** de la séance 1 — rien à copier, tout le matériel est dans `AJ_atelier11_seance2/`. Les annotations [`LongueurMin`](src/main/java/be/vinci/validation/LongueurMin.java), [`ValeurParDefaut`](src/main/java/be/vinci/validation/ValeurParDefaut.java), [`Positif`](src/main/java/be/vinci/validation/Positif.java) et [`Valide`](src/main/java/be/vinci/validation/Valide.java) sont fournies complètes (comme en séance 1, votre travail porte sur leur prise en charge dans le `Validateur`, pas sur leur déclaration) ; seule [`NonNul`](src/main/java/be/vinci/validation/NonNul.java) arrive sans ses méta-annotations. `Violation` et `RapportValidation` (la structure du rapport), la classe [`Adresse`](src/main/java/be/vinci/domaine/Adresse.java) (package `be.vinci.domaine`) et un [`Main`](src/main/java/be/vinci/main/Main.java) (package `be.vinci.main`) de démonstration sont également fournis. Chaque question est vérifiée par les tests JUnit fournis ([`ValidateurTest`](src/test/java/be/vinci/validation/ValidateurTest.java)).

### Consignes

Veuillez créer un nouveau Projet Maven au sein d'IntelliJ nommé `AJ_atelier11_seance2` (voir le [tutoriel Maven](../../../05-mocks/02-seance2/AJ_atelier05_seance2/05B_3_tutoriel-maven.md) si besoin). Récupérez les classes fournies dans `AJ_atelier11_seance2/src/main/java/` (packages `be.vinci.validation`, `be.vinci.domaine`, `be.vinci.main`) et les tests fournis dans `AJ_atelier11_seance2/src/test/java/` en conservant l'arborescence. Ajoutez la dépendance JUnit 5 à votre `pom.xml` (voir le `pom.xml` fourni).

Exécutez les tests fournis directement dans IntelliJ (bouton ▶) pour vérifier votre implémentation au fur et à mesure.

### L'annotation `@NonNul`

**Question 1** :

✏️ *A corriger au tableau*

Ouvrez l'annotation `NonNul` : elle est déclarée, mais il lui manque ses méta-annotations. Complétez-la pour qu'elle soit conservée à l'exécution et réservée aux **champs** — la cible n'est plus la même qu'en séance 1, voir la théorie ([`11B_1_theorie.md`](11B_1_theorie.md)).

### Découvrir les champs annotés

**Question 2** :
Complétez `trouverChampsAnnotes(Class<?>, Class<? extends Annotation>)` dans la classe `Validateur` : elle renvoie la liste des champs déclarés de la classe qui portent l'annotation reçue en paramètre (`getDeclaredFields`, `isAnnotationPresent`), triés par nom — l'ordre renvoyé par `getDeclaredFields` n'est pas garanti, le tri rend le rapport reproductible. Elle sert à toutes les questions suivantes : chacune la réutilise avec une annotation différente.

### Lire la valeur des champs

**Question 3** :
Complétez `validerNonNul(Object)` : pour chaque champ `@NonNul` de la classe de l'objet, elle lit la valeur du champ et ajoute une `Violation` (le nom du champ + un message) si cette valeur est nulle. Attention, les champs d'`Etudiant` sont privés : `champ.get(objet)` lance une `IllegalAccessException` tant que vous n'avez pas appelé `champ.setAccessible(true)`.

### Lire l'élément d'une annotation

**Question 4** :
Complétez `validerLongueurMin(Object)` : l'annotation `LongueurMin` porte un élément `int valeur` — le nombre minimal de caractères exigé. Pour chaque champ `@LongueurMin`, lisez ce minimum sur l'annotation (`getAnnotation(LongueurMin.class).valeur()`), puis la valeur du champ : si c'est une `String` plus courte que le minimum, ajoutez une `Violation`. Un champ nul n'est pas une violation de longueur — c'est l'affaire de `@NonNul`.

### Valider un objet complet

**Question 5** :
Complétez `valider(Object)` : elle renvoie un `RapportValidation` agrégeant **toutes** les violations de l'objet (`ajouterToutes`) — celles de la Question 3 et celles de la Question 4 (puis celles des Questions 9 et 10 si vous faites les parties optionnelles). Exécutez ensuite le `Main` fourni : il valide un étudiant correct puis un étudiant fautif et affiche les deux rapports.

### Écrire dans les champs

**Question 6** :
Jusqu'ici, le validateur ne fait que **lire** les champs ; la réflexion permet aussi de les **modifier**, avec `champ.set(objet, valeur)` (voir la théorie). L'annotation `ValeurParDefaut` (fournie) porte un élément `String valeur` ; dans `Etudiant`, le champ `section` la porte. Complétez `appliquerValeursParDefaut(Object)` : pour chaque champ `@ValeurParDefaut` dont la valeur est nulle, écrivez-y la valeur de l'annotation ; un champ déjà rempli n'est pas modifié. Comme pour la lecture, le champ est privé : appelez `setAccessible(true)` avant `champ.set`. Décommentez la fin du `Main` et relancez-le : l'étudiant créé sans section reçoit la section par défaut.

### Observations

**Question 7** :
Retirez (temporairement) l'appel `setAccessible(true)` de votre Question 3 et relancez les tests : que se passe-t-il ? Pourquoi cet appel est-il nécessaire, et qu'en déduisez-vous sur ce que `private` protège — et ne protège pas — face à la réflexion ?

**Question 8** :
Ce que vous venez de construire s'appelle la **validation déclarative** : la règle est déclarée sur le champ par une annotation, et un mécanisme générique la vérifie pour n'importe quelle classe. C'est le principe du framework standard de Java, **Jakarta Bean Validation**. Comparez ce validateur au `Util.checkObject`/`checkString` que vos constructeurs appellent depuis l'atelier 1 : qu'est-ce qui change dans la façon d'exprimer la règle ?

Réponses aux Questions 7 et 8 dans [`11B_reponses-observations.md`](11B_reponses-observations.md) : réfléchissez (et testez !) avant de les consulter.

## Parties optionnelles

### `@Positif`

**Question 9** :
Complétez `validerPositif(Object)` : l'annotation `Positif` (fournie) marque un champ numérique dont la valeur doit être strictement positive. Pour chaque champ `@Positif` dont la valeur est un `Number`, ajoutez une `Violation` si `doubleValue()` n'est pas strictement positive — rappel de la théorie : pour un champ `int`, `champ.get` renvoie un `Integer`, qui est un `Number`. N'oubliez pas de raccorder cette validation à `valider` (Question 5).

### `@Valide`

**Question 10** :
Complétez `validerRecursivement(Object)` : l'annotation `Valide` (fournie) marque un champ objet à valider **récursivement** — dans `Etudiant`, le champ `adresse` la porte, et `Adresse` déclare ses propres contraintes. Pour chaque champ `@Valide` non nul, validez l'objet référencé (avec `valider`) et rapportez ses violations en préfixant leur champ du nom du champ porteur (par exemple `adresse.rue`). Un champ `@Valide` nul n'est pas validé récursivement — le signaler est l'affaire de `@NonNul`. Raccordez cette validation à `valider`, et observez le rapport de l'étudiant fautif du `Main` : la rue manquante de son adresse doit maintenant apparaître.

---

*Passez à la [théorie suivante](../../../12-injection-dependances/01-seance1/AJ_atelier12_seance1/12A_1_theorie.md).*

*Une remarque ou une erreur repérée ? [Signalez-le ici](https://forms.gle/UhpPjfS36XXmKS2F7).*

*Cheat sheet de cette semaine : [consultez-la en ligne](https://astounding-queijadas-0f428a.netlify.app/11-introspection-fr.html).*

*Cette fiche a été rédigée conjointement avec [Claude Code](https://claude.com/claude-code) et [Codex](https://openai.com/codex).*
