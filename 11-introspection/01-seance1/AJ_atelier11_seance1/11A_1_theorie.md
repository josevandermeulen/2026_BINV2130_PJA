# Atelier 11 : Introspection – séance 1 – Concepts

## À rendre cette semaine

- **Le QCM de la semaine sur mooVin** — ferme le lundi 30/11/2026 à 20h.

## Vidéos

1. [Introspection - Machine Virtuelle Java JVM](https://www.youtube.com/watch?v=hozaDXJ7J2Y)
2. [Introspection - typage statique](https://www.youtube.com/watch?v=aFIYXPp-5MY)
3. [Introspection - Inspection d'une classe](https://www.youtube.com/watch?v=s8D-yfzdkSI)
4. [Introspection - Inspection et instanciation d'objets](https://www.youtube.com/watch?v=W7EYb072Rgc)
5. [Introspection - Annotation et mini JUnit](https://www.youtube.com/watch?v=Vo-nmSstLF8)

## Introduction

L'essentiel de la théorie est dans les vidéos ci-dessus. Cette fiche situe d'abord la réflexion par rapport à la JVM et au typage statique, puis reprend les briques utilisées dans l'exercice : inspecter une classe, invoquer une méthode dynamiquement, instancier un objet et créer une annotation personnalisée.

Pour aller plus loin :

1. La Javadoc du package `java.lang.reflect` : https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/reflect/package-summary.html
2. Le tutoriel d'Oracle consacré à la réflexion : https://docs.oracle.com/javase/tutorial/reflect/

## La machine virtuelle Java (JVM)

Un programme Java passe par deux étapes :

1. **La compilation** : `javac` traduit chaque fichier `.java` en un fichier `.class`, qui contient du **bytecode**. Ce n'est pas du code machine pour un processeur précis : c'est un code intermédiaire, le même sur Windows, Linux ou macOS.
2. **L'exécution** : la commande `java` démarre la **JVM** (*Java Virtual Machine*), qui exécute ce bytecode sur la machine où elle tourne.

La JVM ne charge pas toutes les classes au démarrage. Elle charge une classe la première fois que le programme en a besoin : un **chargeur de classes** (*class loader*) retrouve le `.class`, le lit et construit en mémoire une description de la classe — son nom, ses attributs, ses constructeurs, ses méthodes, ses annotations. Cette description est elle-même un objet Java, de type `Class`.

C'est ce qui rend la réflexion possible : à l'exécution, la JVM connaît la structure de chaque classe chargée, et le programme peut la consulter à travers cet objet `Class`. `Class.forName("be.vinci.MaClasse")` va plus loin : il demande à la JVM de charger une classe dont le nom n'est connu qu'à l'exécution, par exemple parce qu'il vient d'un fichier de configuration.

## Typage statique et réflexion

Java est un langage à **typage statique** : chaque variable a un type déclaré, et le compilateur vérifie **avant l'exécution** que chaque appel de méthode existe pour ce type. Ce type déclaré est le **type statique** de la variable ; la classe réelle de l'objet référencé, connue seulement à l'exécution, est son **type dynamique**.

```java
Object o = "bonjour";
o.length();                    // refusé à la compilation : le type statique de o est Object
o.getClass().getName();        // "java.lang.String" : le type dynamique, connu à l'exécution
```

La réflexion contourne cette vérification. La méthode est désignée par son nom, sous forme de `String`, et le compilateur ne peut plus rien contrôler :

```java
Method methode = o.getClass().getMethod("length");
Object resultat = methode.invoke(o);     // 7, renvoyé sous la forme d'un Object (Integer)
```

C'est sa force : un outil comme JUnit peut appeler des méthodes de classes qu'il ne connaissait pas au moment où il a été compilé. C'est aussi son coût : les erreurs que le compilateur aurait signalées n'apparaissent qu'à l'exécution. Une faute de frappe (`getMethod("lenght")`) compile sans problème, puis lance une `NoSuchMethodException`. Le résultat de `invoke` est un `Object`, qu'il faut convertir soi-même. On réserve donc la réflexion au code générique (frameworks, outils de test, validateurs) et on garde des appels normaux partout ailleurs.

## Rappels de réflexion

La **réflexion** (ou introspection) permet à un programme d'examiner et de manipuler ses propres classes à l'exécution. Tout part d'un objet `Class<?>` :

```java
Class<?> classe = MaClasse.class;              // à la compilation
Class<?> classe = monInstance.getClass();      // depuis une instance
Class<?> classe = Class.forName("be.vinci.MaClasse");   // depuis un nom (String)
```

À partir de là, le package `java.lang.reflect` donne accès aux membres :

| Méthode | Rôle |
|---|---|
| `getDeclaredMethods()` | toutes les méthodes déclarées **directement** dans la classe (héritage exclu) — attention, l'ordre du tableau renvoyé n'est **pas garanti** |
| `getDeclaredConstructor()` | le constructeur sans paramètre |
| `methode.getName()` | le nom d'une `Method` |
| `methode.invoke(instance, args...)` | invoque la méthode sur l'instance donnée |
| `constructeur.newInstance()` | crée une nouvelle instance |

Deux points d'attention pour l'invocation dynamique :

1. `invoke` et `newInstance` déclarent des exceptions *checked* (`ReflectiveOperationException` et ses sous-classes) : à gérer.
2. Si la méthode invoquée lance elle-même une exception, `invoke` ne la propage pas telle quelle : elle arrive **emballée** dans une `InvocationTargetException`, et l'exception d'origine se récupère avec `getCause()`.

## Les annotations

Une **annotation** est une étiquette qu'on appose sur un élément du code (classe, méthode, attribut...). Seule, elle ne fait rien : c'est un outil (compilateur, framework... ou votre code, par réflexion) qui lui donne un sens. Vous en utilisez depuis des semaines : `@Override`, `@Test`, `@BeforeEach`, `@DisplayName`...

Déclarer une annotation personnalisée ressemble à déclarer une interface, avec `@interface` :

```java
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface MonAnnotation {
}
```

Les deux **méta-annotations** sont essentielles :

1. `@Retention(RetentionPolicy.RUNTIME)` : l'annotation est conservée dans le bytecode **et visible à l'exécution**. Sans elle, la réflexion ne la voit pas (par défaut, une annotation est retenue dans le `.class` mais invisible à l'exécution).
2. `@Target(ElementType.METHOD)` : l'annotation ne peut être apposée que sur des méthodes (le compilateur refuse les autres emplacements).

Côté lecture, la réflexion permet de tester la présence d'une annotation :

```java
for (Method methode : classe.getDeclaredMethods()) {
    if (methode.isAnnotationPresent(MonAnnotation.class)) {
        // cette méthode porte l'étiquette
    }
}
```

C'est exactement ainsi que JUnit trouve vos méthodes `@Test` : il ne connaît pas vos classes à l'avance, il les inspecte par réflexion et invoque dynamiquement les méthodes annotées. L'exercice de cet atelier consiste à reconstruire ce mécanisme.

### Annotations à élément

Une annotation peut porter des **éléments** : des valeurs fournies au moment où on l'appose. Vous en utilisez déjà : `@DisplayName("Question 1 : ...")` en JUnit porte un élément `String`. Un élément se déclare comme une méthode sans corps dans le `@interface` :

```java
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface MonAnnotation {

    String valeur();

}
```

À l'utilisation, la valeur se donne entre parenthèses, avec le nom de l'élément :

```java
@MonAnnotation(valeur = "un libellé lisible")
public void maMethode() { ... }
```

Un élément déclaré sans valeur par défaut est **obligatoire** : le compilateur refuse `@MonAnnotation` tout court. On peut le rendre facultatif avec `default` (`String valeur() default "";`).

Côté lecture, `isAnnotationPresent` ne suffit plus : il faut récupérer l'**instance** de l'annotation avec `getAnnotation`, puis appeler l'élément comme une méthode :

```java
if (methode.isAnnotationPresent(MonAnnotation.class)) {
    String libelle = methode.getAnnotation(MonAnnotation.class).valeur();
}
```

Les éléments ne sont pas limités aux `String` : `int fois();`, par exemple, se lit de la même façon (`getAnnotation(Repeter.class).fois()`).

---

*Passez aux [exercices](11A_2_exercices.md).*

*Une remarque ou une erreur repérée ? [Signalez-le ici](https://forms.gle/UhpPjfS36XXmKS2F7).*

*Cheat sheet de cette semaine : [consultez-la en ligne](https://astounding-queijadas-0f428a.netlify.app/11-introspection-fr.html).*

*Cette fiche a été rédigée conjointement avec [Claude Code](https://claude.com/claude-code) et [Codex](https://openai.com/codex).*
