# Atelier 12 : injection de dépendances — questionnaire à choix multiple

20 questions à réponse unique, tirées de `12A_1_theorie.md` (questions 1 à 11) et `12B_1_theorie.md` (questions 12 à 20).

---

### Question 1 — Qu'est-ce qu'un proxy

Quel rôle joue un proxy ?

- A) Il accélère les accès disque en gardant en mémoire les fichiers les plus lus
- B) Il sert d'intermédiaire entre deux hôtes, pour faciliter ou surveiller leurs échanges
- C) Il remplace définitivement le serveur de destination, qui n'a alors plus besoin de tourner
- D) Il chiffre de bout en bout les communications entre le client et le serveur

**Réponse : B** — Dans le cadre des réseaux, c'est un programme servant d'intermédiaire pour accéder à un autre réseau, généralement internet.

---

### Question 2 — Proxy web

Comment fonctionne un proxy web filtrant ?

- A) Il fait lui-même la requête si le client y a droit et lui transmet la réponse, sinon il refuse
- B) Il met en cache toutes les pages visitées, puis les sert sans jamais vérifier qui les demande
- C) Il redirige le client vers un autre site, choisi selon la catégorie de la page demandée
- D) Il bloque toutes les requêtes sortantes, sauf celles des machines du réseau local

**Réponse : A** — C'est le comportement que l'application fil rouge de l'atelier reproduit.

---

### Question 3 — Dépendance concrète

Que crée un `new AutreClasse()` écrit dans une classe ?

- A) Une dépendance abstraite : la classe ne connaît que l'interface de l'objet créé
- B) Une dépendance concrète : la classe est liée en dur à une implémentation précise
- C) Une injection de dépendance : l'objet créé est fourni à la classe au moment du `new`
- D) Une factory implicite : Java choisit lui-même l'implémentation à instancier

**Réponse : B** — C'est précisément ce que l'atelier cherche à éliminer.

---

### Question 4 — Première conséquence

Quelle limite une dépendance concrète impose-t-elle aux tests ?

- A) Il faut passer par la réflexion pour tester la classe et ses méthodes privées
- B) Aucune : les tests appellent la classe exactement comme le reste du code
- C) Les tests deviennent plus lents, car chaque `new` alloue un objet supplémentaire
- D) Impossible d'y substituer un stub sans modifier le code de la classe

**Réponse : D** — Ni variante, ni version de test, ni stub : c'est le lien direct avec les stubs et mocks de l'atelier 5.

---

### Question 5 — Seconde conséquence

Que se passe-t-il si le constructeur de `AutreClasse` gagne un nouveau paramètre ?

- A) Une exception est levée à l'exécution, au premier appel de ce constructeur
- B) Rien : le compilateur ajoute lui-même une valeur par défaut aux appels
- C) Seule `AutreClasse` est concernée : les classes qui l'utilisent ne changent pas
- D) Le changement se propage dans toutes les classes qui font le `new`

**Réponse : D** — Chaque `new` est un point de couplage à maintenir.

---

### Question 6 — Le remède général

Quel est le principe de la solution proposée ?

- A) Créer les objets le plus tard possible, au moment exact où la classe en a besoin
- B) Rendre toutes les classes `final`, pour qu'aucune sous-classe ne change leur comportement
- C) Regrouper dans un même package la classe et toutes les implémentations qu'elle utilise
- D) Dépendre d'une interface, et confier la création de l'objet à une autre classe

**Réponse : D** — Deux outils complémentaires servent à cela : la factory et l'injection de dépendances.

---

### Question 7 — Le pattern Factory

Quelle est la responsabilité d'une factory ?

- A) Valider les paramètres des constructeurs
- B) Créer des instances, et rien d'autre
- C) Stocker les objets créés
- D) Détruire les objets inutilisés

**Réponse : B** — Le code client demande « donne-moi un `Query` » sans savoir quelle classe concrète est instanciée.

---

### Question 8 — Visibilité de l'implémentation

Que permet la factory du point de vue de la visibilité ?

- A) Rendre public le constructeur de l'implémentation, pour l'appeler depuis partout
- B) Rendre l'interface privée, pour que seule la factory puisse la manipuler
- C) Rendre l'implémentation invisible hors de son package
- D) Se passer de l'interface : la factory renvoie directement la classe concrète

**Réponse : C** — Le reste du code ne manipule que l'interface : `QueryFactoryImpl` devient alors le seul endroit du code qui connaît `QueryImpl`.

---

### Question 9 — Des factory déjà croisées

Laquelle de ces méthodes est une factory que vous utilisez depuis des semaines ?

- A) `HttpClient.newHttpClient()`
- B) `Thread.sleep(1000)`
- C) `System.out.println(resultat)`
- D) `String.length()`

**Réponse : A** — `Executors.newFixedThreadPool(2)`, vu à l'atelier 9, en est une autre.

---

### Question 10 — L'injection de dépendances

Comment une classe obtient-elle sa dépendance en injection par constructeur ?

- A) Elle la crée dans son constructeur
- B) Elle la crée à la première utilisation
- C) Elle la reçoit en paramètre de son constructeur
- D) Elle la cherche dans une variable statique globale

**Réponse : C** — Elle ne la crée pas, elle la reçoit : c'est toute la différence.

---

### Question 11 — Où remontent les `new`

Avec l'injection par constructeur, où se trouvent les `new` des implémentations concrètes ?

- A) Au point d'entrée du programme, dans le `main`
- B) Dans les tests uniquement, le code de production n'en contient plus
- C) Dans les interfaces, sous forme de méthodes `default`
- D) Répartis dans chaque classe qui a besoin de la dépendance

**Réponse : A** — C'est le seul endroit qui connaît les implémentations concrètes : pour changer d'implémentation, une seule ligne du `main` change — plus rien dans `ProxyServer`.

---

### Question 12 — Configuration externalisée

Quel problème un fichier `.properties` résout-il ?

- A) Une valeur codée en dur ralentit le démarrage de l'application
- B) Une valeur codée en dur consomme trop de mémoire
- C) Une valeur codée en dur oblige à recompiler à chaque changement
- D) Une constante Java ne peut pas dépasser une certaine taille

**Réponse : C** — La valeur sort du code, dans un fichier texte de paires clé/valeur lu au démarrage.

---

### Question 13 — Lire un fichier `.properties`

Quelle classe lit ce format ?

- A) `java.util.Map`
- B) `java.util.Configuration`
- C) `java.util.Properties`
- D) `java.io.PropertiesReader`

**Réponse : C** — Le chargement tient en deux lignes : un `FileInputStream` dans un try-with-resources, puis `properties.load(input)`.

---

### Question 14 — Où placer le fichier

Où doit vivre le fichier `.properties` ?

- A) Dans le même package que la classe qui le lit
- B) Dans le dossier `target`, où Maven range tout ce qu'il produit
- C) Dans `src`, avec le code source, pour qu'il parte dans le JAR
- D) À côté de l'application : à la racine du projet, puis à côté du JAR

**Réponse : D** — Puis à côté du JAR une fois l'application packagée. Le placer dans `src` le figerait dans le livrable : il doit rester modifiable sans recompilation.

---

### Question 15 — Injection par setter

En quoi l'injection par setter diffère-t-elle de l'injection par constructeur ?

- A) Elle passe nécessairement par la réflexion pour affecter le champ
- B) Elle rend la dépendance obligatoire : l'objet ne peut exister sans elle
- C) Elle injecte la dépendance après la création de l'objet
- D) Elle ne fonctionne qu'avec des interfaces, jamais avec des classes concrètes

**Réponse : C** — Et non à sa création. Le `main` devient alors : créer l'objet, puis injecter, puis démarrer.

---

### Question 16 — Choisir entre les deux

Quand le constructeur reste-t-il préférable au setter ?

- A) Quand la dépendance est une interface plutôt qu'une classe
- B) Quand la dépendance est obligatoire et ne change plus
- C) Quand la dépendance peut changer en cours d'exécution
- D) Quand la classe a plus de trois dépendances à recevoir

**Réponse : B** — Le champ peut alors être `final`. Le setter convient au cas inverse : une dépendance qui peut changer après l'instanciation.

---

### Question 17 — Le point commun

Qu'est-ce que les deux formes d'injection partagent ?

- A) Elles imposent un fichier `.properties` pour choisir l'implémentation
- B) La classe reçoit ses dépendances, elle ne les crée pas
- C) Elles nécessitent une factory pour créer les dépendances
- D) Elles rendent les champs de dépendance `final`

**Réponse : B** — C'est le principe même de l'inversion de contrôle.

---

### Question 18 — Conteneur IoC

Qu'automatise un conteneur IoC (*Inversion of Control*) ?

- A) L'assemblage des objets, fait jusque-là à la main dans le `main`
- B) La lecture des fichiers `.properties` au démarrage de l'application
- C) La compilation du projet et le téléchargement de ses dépendances Maven
- D) L'écriture des tests unitaires à partir des interfaces injectées

**Réponse : A** — Les `new` et les `set...` écrits à la main disparaissent du `main` : c'est le cœur de Spring. L'exercice en reconstruit une version miniature.

---

### Question 19 — Comment l'injecteur procède

Quelles opérations l'injecteur enchaîne-t-il sur chaque champ annoté ?

- A) Il lit l'annotation, instancie l'implémentation qu'elle désigne, et affecte le champ
- B) Il remplace le constructeur de la classe cible par un constructeur qui reçoit chaque champ
- C) Il génère le code source d'un setter par champ, puis recompile la classe
- D) Il crée une sous-classe du type de chaque champ et y redéfinit toutes les méthodes annotées

**Réponse : A** — Concrètement : `getDeclaredFields`, `isAnnotationPresent`, `getAnnotation(...).value()`, `setAccessible(true)`, puis `field.set(...)` — toutes des briques de l'atelier 11.

---

### Question 20 — Les deux conditions

Quelles méta-annotations l'annotation `@Inject` doit-elle porter pour que le mécanisme fonctionne ?

- A) Aucune : une annotation est visible par défaut
- B) `@Retention(RetentionPolicy.SOURCE)` et `@Target(ElementType.METHOD)`
- C) `@Override` et `@Target(ElementType.TYPE)`
- D) `@Retention(RetentionPolicy.RUNTIME)` et `@Target(ElementType.FIELD)`

**Réponse : D** — Sans la rétention à l'exécution, la réflexion ne voit pas l'annotation ; sans la cible `FIELD`, le compilateur refuse de la poser sur un champ.

---

*Une remarque ou une erreur repérée ? [Signalez-le ici](https://forms.gle/UhpPjfS36XXmKS2F7).*

*Cette fiche a été rédigée conjointement avec [Claude Code](https://claude.com/claude-code) et [Codex](https://openai.com/codex).*
