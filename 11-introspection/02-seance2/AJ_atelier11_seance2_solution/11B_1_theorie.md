# Atelier 11 : Introspection – séance 2 – Concepts

## Vidéos

1. [Introspection - Machine Virtuelle Java JVM](https://www.youtube.com/watch?v=hozaDXJ7J2Y)
2. [Introspection - typage statique](https://www.youtube.com/watch?v=aFIYXPp-5MY)
3. [Introspection - Inspection d'une classe](https://www.youtube.com/watch?v=s8D-yfzdkSI)
4. [Introspection - Inspection et instanciation d'objets](https://www.youtube.com/watch?v=W7EYb072Rgc)
5. [Introspection - Annotation et mini JUnit](https://www.youtube.com/watch?v=Vo-nmSstLF8)

## Introduction

La partie 1 a utilisé la réflexion sur les **méthodes** : découvrir les méthodes annotées d'une classe et les invoquer dynamiquement. Cette séance applique le même mécanisme aux **champs** (attributs) : découvrir les champs annotés d'un objet, lire leur valeur dynamiquement, voire la modifier. Les briques de base (déclaration d'une annotation, méta-annotations, éléments d'annotation) sont dans [`11A_1_theorie.md`](../../01-seance1/AJ_atelier11_seance1/11A_1_theorie.md) — seules les nouveautés sont reprises ici.

## La réflexion sur les champs

Comme pour les méthodes, tout part de l'objet `Class<?>`. Le miroir de `getDeclaredMethods` pour les attributs est `getDeclaredFields` :

| Méthode | Rôle |
|---|---|
| `getDeclaredFields()` | tous les champs déclarés **directement** dans la classe (héritage exclu) — l'ordre du tableau renvoyé n'est **pas garanti** |
| `champ.getName()` | le nom d'un `Field` |
| `champ.get(instance)` | lit la valeur du champ sur l'instance donnée |
| `champ.set(instance, valeur)` | écrit une nouvelle valeur dans le champ de l'instance donnée |

Un point d'attention : contrairement aux méthodes de test de la séance 1, qui étaient `public`, les champs qu'on veut lire sont presque toujours `private`. Par défaut, la réflexion respecte les modificateurs d'accès : `champ.get(instance)` sur un champ privé lance une `IllegalAccessException`. Il faut d'abord désactiver ce contrôle :

```java
Field champ = classe.getDeclaredField("nom");
champ.setAccessible(true);                    // sans cette ligne : IllegalAccessException
Object valeur = champ.get(instance);
```

Pour un champ de type primitif (`int`, `double`...), `champ.get` renvoie la valeur **emballée** (`Integer`, `Double`...) — toutes ces classes héritent de `Number`.

L'écriture suit la même règle : sur un champ privé, `champ.set` exige lui aussi `setAccessible(true)`. La valeur écrite doit être du type du champ, sinon `set` lance une `IllegalArgumentException`. On réserve l'écriture aux champs non `final` : un champ `final` est censé ne plus changer après la construction.

```java
Field champ = classe.getDeclaredField("section");
champ.setAccessible(true);
champ.set(instance, "Informatique de gestion");   // l'objet est modifié sans setter
```

## Annotations sur les champs

Une annotation destinée aux champs se déclare comme en séance 1, avec une seule différence : la cible. `ElementType.METHOD` devient `ElementType.FIELD` :

```java
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface MonAnnotationDeChamp {
}
```

La lecture est identique à celle vue en séance 1 : `isAnnotationPresent` pour tester la présence, `getAnnotation(X.class).valeur()` pour lire un élément (voir la section « Annotations à élément » de [`11A_1_theorie.md`](../../01-seance1/AJ_atelier11_seance1/11A_1_theorie.md)).

## La validation déclarative

Depuis le début du quadrimestre, vos constructeurs valident leurs paramètres **impérativement**, par des appels explicites (`Util.checkObject`, `Util.checkString`...). L'exercice de cette séance construit l'approche inverse, **déclarative** : la règle est posée sur le champ sous forme d'annotation (`@NonNul`, `@LongueurMin(valeur = 3)`), et un mécanisme générique — un validateur, via la réflexion — la fait respecter pour n'importe quelle classe.

C'est l'approche du standard **Jakarta Bean Validation** (`@NotNull`, `@Size`, `@Positive`, `@Valid`...), utilisé notamment par les frameworks web pour valider automatiquement les objets reçus du client. L'exercice en reconstruit le cœur.

La même idée sert aussi à **écrire** : une annotation peut déclarer la valeur qu'un champ doit recevoir, et le mécanisme générique la pose avec `champ.set`, sans setter. C'est ainsi que des frameworks remplissent vos objets à votre place : Jakarta Persistence (JPA) recopie les colonnes d'une base de données dans les champs, et un framework d'injection de dépendances (atelier 12) y place les objets dont la classe a besoin. Dans l'exercice, l'annotation `@ValeurParDefaut` complète un champ resté nul.

---

*Passez aux [exercices](11B_2_exercices.md).*

*Une remarque ou une erreur repérée ? [Signalez-le ici](https://forms.gle/UhpPjfS36XXmKS2F7).*

*Cheat sheet de cette semaine : [consultez-la en ligne](https://astounding-queijadas-0f428a.netlify.app/11-introspection-fr.html).*

*Cette fiche a été rédigée conjointement avec [Claude Code](https://claude.com/claude-code) et [Codex](https://openai.com/codex).*
