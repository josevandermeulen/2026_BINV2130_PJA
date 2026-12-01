# Atelier 11 : introspection — questionnaire à choix multiple

20 questions à réponse unique, tirées de `11A_1_theorie.md` (questions 1 à 13) et `11B_1_theorie.md` (questions 14 à 20).

---

### Question 1 — La réflexion

Que permet la réflexion (introspection) ?

- A) À un programme d'examiner et de manipuler ses propres classes à l'exécution
- B) De générer automatiquement la Javadoc des classes à partir de leurs commentaires
- C) De compiler à la volée du code Java reçu sous forme de `String`, sans passer par `javac`
- D) D'optimiser le bytecode des méthodes les plus souvent appelées pendant l'exécution

**Réponse : A** — Tout part d'un objet `Class<?>`, à partir duquel le package `java.lang.reflect` donne accès aux membres.

---

### Question 2 — Obtenir un `Class<?>`

Laquelle de ces expressions ne permet **pas** d'obtenir un objet `Class<?>` ?

- A) `Class.forName("be.vinci.MaClasse")`
- B) `monInstance.getClass()`
- C) `new Class("be.vinci.MaClasse")`
- D) `MaClasse.class`

**Réponse : C** — Les trois autres correspondent aux trois cas : à la compilation, depuis une instance, depuis un nom sous forme de `String`.

---

### Question 3 — `getDeclaredMethods()`

Que renvoie `getDeclaredMethods()` ?

- A) Uniquement les méthodes publiques, héritées comprises
- B) Toutes les méthodes de la classe, celles héritées des superclasses comprises
- C) Uniquement les méthodes déclarées directement dans la classe, héritage exclu
- D) Uniquement les méthodes de la classe qui portent au moins une annotation

**Réponse : C** — Attention également : l'ordre du tableau renvoyé n'est pas garanti.

---

### Question 4 — Ordre des méthodes

Peut-on se fier à l'ordre du tableau renvoyé par `getDeclaredMethods()` ?

- A) Oui, c'est l'ordre alphabétique
- B) Non, l'ordre n'est pas garanti
- C) Oui, les méthodes annotées viennent en premier
- D) Oui, c'est l'ordre de déclaration dans le fichier source

**Réponse : B** — Un test qui dépendrait de cet ordre serait fragile.

---

### Question 5 — Invoquer dynamiquement

Comment invoque-t-on une méthode obtenue par réflexion sur une instance ?

- A) `methode.invoke(instance, args...)`
- B) `instance.invoke(methode, args...)`
- C) `methode.execute(instance, args...)`
- D) `methode.invokeOn(instance, args...)`

**Réponse : A** — Et `constructeur.newInstance()` crée l'instance sur laquelle on invoquera ensuite les méthodes.

---

### Question 6 — Exceptions de la réflexion

Que faut-il savoir sur `invoke` et `newInstance` du point de vue des exceptions ?

- A) Elles déclarent des exceptions vérifiées, qu'il faut attraper ou déclarer
- B) Elles ne lèvent que `IllegalArgumentException`, qu'il est inutile d'attraper
- C) Elles ne lèvent que des exceptions non vérifiées : aucun `try` n'est exigé
- D) Elles ne lèvent aucune exception : la réflexion vérifie tout à l'avance

**Réponse : A** — `invoke` et `newInstance` déclarent `ReflectiveOperationException` ou ses sous-classes : le compilateur impose de les traiter, par `try` / `catch` ou par `throws`.

---

### Question 7 — Exception levée par la méthode invoquée

La méthode invoquée par `invoke` lance elle-même une exception. Comment arrive-t-elle à l'appelant ?

- A) Convertie en `RuntimeException`, pour ne pas devoir la déclarer
- B) Ignorée : `invoke` renvoie alors `null` au lieu du résultat de la méthode
- C) Telle quelle, comme si la méthode avait été appelée directement
- D) Emballée dans une `InvocationTargetException`, dont `getCause()` rend l'originale

**Réponse : D** — C'est un point classique : sans `getCause()`, on perd la vraie cause de l'échec.

---

### Question 8 — Ce qu'est une annotation

Que fait une annotation par elle-même ?

- A) Elle empêche la compilation de la classe tant que la méthode annotée contient une erreur
- B) Rien : c'est une étiquette, qu'un outil (compilateur, framework, réflexion) interprète
- C) Elle modifie le comportement de la méthode annotée dès son prochain appel
- D) Elle génère, à la compilation, tout le code supplémentaire dont la méthode annotée a besoin

**Réponse : B** — `@Override`, `@Test`, `@BeforeEach`, `@DisplayName` fonctionnent toutes sur ce principe.

---

### Question 9 — Déclarer une annotation

Avec quel mot-clé déclare-t-on une annotation personnalisée ?

- A) `interface`
- B) `@interface`
- C) `@annotation`
- D) `annotation`

**Réponse : B** — La déclaration ressemble par ailleurs beaucoup à celle d'une interface.

---

### Question 10 — `@Retention(RetentionPolicy.RUNTIME)`

Que se passe-t-il si on oublie cette méta-annotation ?

- A) L'annotation ne peut plus être posée que sur des classes, et plus sur leurs méthodes
- B) Le code ne compile plus : `@Retention` est obligatoire sur toute annotation déclarée
- C) L'annotation est appliquée automatiquement à tous les membres de la classe
- D) L'annotation reste dans le `.class`, mais la réflexion ne la voit pas à l'exécution

**Réponse : D** — C'est l'erreur classique : le mécanisme ne trouve aucune méthode annotée, sans message d'erreur explicite.

---

### Question 11 — `@Target(ElementType.METHOD)`

Que fait cette méta-annotation ?

- A) Elle définit la valeur par défaut de l'annotation
- B) Elle rend l'annotation visible à l'exécution, pour que la réflexion la trouve
- C) Elle applique automatiquement l'annotation à toutes les méthodes de la classe
- D) Elle restreint l'annotation aux méthodes : ailleurs, le compilateur la refuse

**Réponse : D** — La restriction est vérifiée à la compilation, pas à l'exécution.

---

### Question 12 — Détecter une annotation

Comment teste-t-on qu'une méthode porte une annotation ?

- A) `methode.isAnnotationPresent(MonAnnotation.class)`
- B) `methode.getAnnotations().contains(MonAnnotation.class)`
- C) `MonAnnotation.isOn(methode)`
- D) `methode.hasAnnotation(MonAnnotation.class)`

**Réponse : A** — C'est exactement ainsi que JUnit trouve vos méthodes `@Test` : il inspecte vos classes par réflexion et invoque dynamiquement les méthodes annotées.

---

### Question 13 — Lire l'élément d'une annotation

Une annotation porte un élément `String valeur()`. Comment le lit-on ?

- A) `methode.getAnnotation(MonAnnotation.class).valeur()`
- B) `MonAnnotation.valeur(methode)`
- C) `methode.getValeur()`
- D) `methode.isAnnotationPresent(MonAnnotation.class).valeur()`

**Réponse : A** — `isAnnotationPresent` ne suffit plus : il faut récupérer l'instance de l'annotation, puis appeler l'élément comme une méthode.

---

### Question 14 — Élément obligatoire ou facultatif

Un élément d'annotation déclaré `String valeur();` sans `default` est-il obligatoire ?

- A) Non : il vaut `null` quand l'annotation est posée sans valeur
- B) Non : il vaut alors la chaîne vide `""` par défaut
- C) Oui : le compilateur refuse l'annotation posée sans valeur
- D) Cela dépend de la `RetentionPolicy` choisie pour l'annotation

**Réponse : C** — On le rend facultatif en écrivant `String valeur() default "";`.

---

### Question 15 — Réflexion sur les champs

Quel est le miroir de `getDeclaredMethods` pour les attributs ?

- A) `getDeclaredAttributes()`
- B) `getDeclaredMembers()`
- C) `getDeclaredFields()`
- D) `getFields()`

**Réponse : C** — Mêmes caractéristiques : héritage exclu, ordre du tableau non garanti.

---

### Question 16 — Lire un champ privé

Que se passe-t-il si on appelle `champ.get(instance)` sur un champ `private` sans précaution ?

- A) Le code ne compile pas : le champ est `private`
- B) Une `IllegalAccessException` est lancée
- C) La valeur est renvoyée normalement, comme pour un champ public
- D) `null` est renvoyé

**Réponse : B** — Par défaut, la réflexion respecte les modificateurs d'accès. Il faut d'abord appeler `champ.setAccessible(true)`.

---

### Question 17 — Champ de type primitif

Que renvoie `champ.get(instance)` pour un champ de type `int` ?

- A) `null`, car `get` ne gère que les objets
- B) Un `int`, la valeur primitive telle quelle
- C) La valeur emballée dans un `Integer`
- D) Une `String` contenant la valeur du champ

**Réponse : C** — `get` renvoie un `Object` : les valeurs primitives arrivent donc dans leur classe wrapper, toutes héritières de `Number`.

---

### Question 18 — Cibler les champs

Comment déclare-t-on une annotation destinée aux attributs ?

- A) En supprimant le `@Target`, ce qui la rend applicable aux seuls attributs
- B) En remplaçant `@Target(ElementType.METHOD)` par `@Target(ElementType.FIELD)`
- C) En ajoutant `@Retention(RetentionPolicy.FIELD)` à la déclaration de l'annotation
- D) En déclarant l'annotation dans la classe même qui contient les attributs visés

**Réponse : B** — C'est la seule différence avec la déclaration de la séance 1 ; la lecture, elle, est identique.

---

### Question 19 — Validation impérative et déclarative

Qu'est-ce qui distingue l'approche déclarative de la validation ?

- A) La validation se fait à la compilation : un objet invalide ne peut pas être construit
- B) La validation est déléguée au compilateur, qui vérifie les conditions écrites dans la Javadoc
- C) Chaque constructeur écrit ses propres appels de vérification, champ par champ, avant l'affectation
- D) La règle est posée sur le champ par une annotation, qu'un mécanisme générique fait respecter

**Réponse : D** — La proposition C décrit l'approche impérative utilisée depuis le début du quadrimestre, avec `Util.checkObject`, `Util.checkString`, etc.

---

### Question 20 — Le standard correspondant

De quel standard l'exercice reconstruit-il le cœur ?

- A) Java Logging API (`java.util.logging`)
- B) Jakarta Persistence (JPA)
- C) JUnit 5 et ses assertions
- D) Jakarta Bean Validation

**Réponse : D** — Jakarta Bean Validation (`@NotNull`, `@Size`, `@Positive`, `@Valid`) est notamment utilisé par les frameworks web pour valider automatiquement les objets reçus du client.

---

*Une remarque ou une erreur repérée ? [Signalez-le ici](https://forms.gle/UhpPjfS36XXmKS2F7).*

*Cette fiche a été rédigée conjointement avec [Claude Code](https://claude.com/claude-code) et [Codex](https://openai.com/codex).*
