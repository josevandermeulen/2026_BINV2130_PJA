# Atelier 10 : HyperLogLog appliqué (programmation asynchrone) – séance 2

## Objectif

L'objectif de cette séance est de passer à l'échelle : les logs proviennent maintenant de plusieurs routeurs (un fichier par routeur), et chaque routeur construit son propre HyperLogLog dans son propre `CompletableFuture`. Une nouvelle opération `fusionner` combine les estimateurs locaux en un résultat global — identique au résultat séquentiel, l'ordre des traitements n'ayant aucune importance.

## Concepts

1. Fusion de deux HyperLogLog (max registre par registre — commutative et associative)
2. Un `CompletableFuture` par source de données (*scatter/gather*)
3. `thenCombine`, `completedFuture`
4. Déterminisme d'un traitement parallèle
5. Comparaison des temps séquentiel et asynchrone

## Vidéos

1. [Threads - Completable Future](https://www.youtube.com/watch?v=EE6a93t2c3E)
2. [CompletableFuture - thenCompose vs thenApply](https://www.youtube.com/watch?v=Wz-novO_zlk)
3. [thenCombine](https://www.youtube.com/watch?v=m_AEDUA774Q)
4. [CompletableFuture - Résumé](https://www.youtube.com/watch?v=Pw5OEjXyrSI)
5. [Comment compter des millions de vues ? HyperLogLog](https://www.youtube.com/watch?v=OWBT86qoEqk)

## Exercices

### Introduction

La plateforme s'est agrandie : le trafic passe désormais par plusieurs **routeurs**, et chacun écrit son propre fichier de log (`routeur-00.log`, `routeur-01.log`, ..., listés dans `index.txt`). L'équipe sécurité veut toujours le nombre d'adresses IP uniques **global** — une même adresse peut apparaître chez plusieurs routeurs, additionner les comptages par routeur serait donc faux.

La bonne nouvelle (voir [`10B_1_theorie.md`](10B_1_theorie.md)) : deux HyperLogLog se **fusionnent** en prenant le maximum registre par registre, et le résultat est identique à celui d'un estimateur unique qui aurait tout vu. Chaque routeur peut donc être traité dans son propre `CompletableFuture`, les estimateurs locaux étant fusionnés au fur et à mesure.

Les classes de la séance 1 vous sont fournies, plus deux petites méthodes ajoutées à [`AnalyseLogs`](src/main/java/main/AnalyseLogs.java) (`listerFichiers`, `chargerAcces`) et un [`GenerateurLogs`](src/main/java/main/GenerateurLogs.java) adapté qui produit un fichier par routeur. Votre travail porte sur `HyperLogLog.fusionner` et la nouvelle classe [`AnalyseRouteurs`](src/main/java/main/AnalyseRouteurs.java) (package `main`).

### Consignes

Veuillez créer un nouveau Projet Maven au sein d'IntelliJ nommé `AJ_atelier10_seance2` (voir le [tutoriel Maven](../../../05-mocks/02-seance2/AJ_atelier05_seance2/05B_3_tutoriel-maven.md) si besoin). Récupérez les classes fournies dans `AJ_atelier10_seance2/src/main/java/` (packages `domaine`, `util`, `main`) et les tests fournis dans `AJ_atelier10_seance2/src/test/java/` en conservant l'arborescence. Ajoutez la dépendance JUnit 5 à votre `pom.xml` (voir le `pom.xml` fourni). Aucun dossier de logs à copier : les tests créent leurs propres fichiers temporaires, et [`MainGrandeEchelleRouteurs`](src/main/java/main/MainGrandeEchelleRouteurs.java) génère les siens au premier lancement.

Les Questions 1 à 8 sont vérifiées par les tests JUnit fournis ([`HyperLogLogTest`](src/test/java/domaine/HyperLogLogTest.java), [`AnalyseRouteursTest`](src/test/java/main/AnalyseRouteursTest.java)) : exécutez-les directement dans IntelliJ (bouton ▶) pour vérifier votre implémentation au fur et à mesure. La question d'examen, en fin de fiche, se vérifie autrement — voir ses consignes.

### Fusionner deux `HyperLogLog`

**Question 1** :

✏️ *A corriger au tableau*

Ouvrez la classe [`HyperLogLog`](src/main/java/domaine/HyperLogLog.java) (package `domaine`) et complétez `fusionner(HyperLogLog autre)` : validez le paramètre (`Util.checkObject`) et vérifiez que les deux estimateurs ont le même nombre de registres — sinon `IllegalArgumentException` — puis remplacez chaque registre de l'estimateur courant par le maximum entre sa valeur et celle du registre correspondant de `autre` (qui ne doit pas être modifié).

### Fusion séquentielle des routeurs

**Question 2** :
Ouvrez la classe `AnalyseRouteurs` et complétez `hllPourFichier(String dossier, String nomFichier)` : elle construit un HyperLogLog local (avec le `hasher` du constructeur et `NB_BITS_INDEX` bits d'index) et y ajoute l'adresse IP de chaque accès du fichier (`analyse.chargerAcces`).

**Question 3** :
Complétez `fusionnerTousLesRouteurs(String dossier)` : elle parcourt les fichiers de l'index (`analyse.listerFichiers`), construit le HyperLogLog de chacun (Question 2) et les fusionne un à un dans un estimateur résultat.

Cette version est entièrement **synchrone** : un routeur après l'autre. C'est la référence à laquelle la version asynchrone sera comparée.

### Un `CompletableFuture` par routeur

**Question 4** :
Complétez `hllPourFichierAsync(String dossier, String nomFichier)` : elle lance `hllPourFichier` dans un traitement asynchrone (`CompletableFuture.supplyAsync`) et renvoie un `CompletableFuture<HyperLogLog>`. Comme à la séance 1, l'`IOException` doit être attrapée et relancée en `RuntimeException`.

**Question 5** :
Complétez `fusionnerTousLesRouteursAsync(String dossier)` : un `CompletableFuture` par fichier routeur (Question 4), toutes les futures combinées en cascade avec `thenCombine` pour fusionner les estimateurs locaux dans un seul résultat — sans jamais appeler `join`. Partez d'une future déjà complétée contenant un estimateur vide (`CompletableFuture.completedFuture(...)`), comme montré dans la théorie.

Réponses aux Questions 6 à 8 dans [`10B_reponses-observations.md`](10B_reponses-observations.md) : réfléchissez (et testez !) avant de les consulter.

**Question 6** :
Le test `resultatDeterministeSurPlusieursExecutions` passe alors que l'ordre de fin des futures change d'une exécution à l'autre. Pourquoi ?

**Question 7** :
En quoi cette situation diffère-t-elle de la race condition de l'atelier 9 ?

### Passage à l'échelle

Exécutez `MainGrandeEchelleRouteurs` (fourni) : au premier lancement, il génère 20 fichiers routeurs de 50 000 accès dans `logs-routeurs/`, puis compare la fusion séquentielle (Question 3) et la fusion asynchrone (Question 5) — mêmes estimations, temps affichés. La comparaison est faite deux fois : d'abord avec une lecture normale sur le disque, puis avec une attente de 100 ms à chaque lecture de fichier (classe `LecteurLogsLent` du programme, qui simule un disque lent ou un serveur distant).

**Question 8** :
Comparez les estimations et les temps affichés.

1. Pourquoi les estimations sont-elles toutes identiques ?
2. **Comparaison 1**, lecture normale : de combien la version asynchrone est-elle plus rapide (si elle l'est) ? Relancez le programme deux ou trois fois. Pourquoi ne va-t-elle pas 20 fois plus vite, alors qu'il y a 20 routeurs ?
3. **Comparaison 2**, 100 ms d'attente par fichier : comment le temps de chacune des deux versions évolue-t-il par rapport à la comparaison 1 ? Pourquoi l'attente pèse-t-elle bien moins sur la version asynchrone ?

## Parties optionnelles

### Question d'examen : agrégateur de profils utilisateur

Les Questions 9 et 10 sont issues de l'examen de janvier 2026 (question « Programmation Asynchrone », 6 points, ± 40 minutes). Récupérez le package `profil` (fourni dans `AJ_atelier10_seance2/src/main/java/`) et mettez-le dans vos packages, en conservant l'arborescence `profil/domaine/` et `profil/service/`. Aucun test JUnit ici : vous vérifiez votre implémentation en lançant le `main` de `UserProfileAggregator` (fourni).

Vous développez [`UserProfileAggregator`](src/main/java/profil/UserProfileAggregator.java) (package `profil`), un service de profil qui récupère des données depuis plusieurs services backend et les combine en un profil complet. Deux services simulés, déjà implémentés, vous sont fournis dans le package `profil.service` : [`UserBasicInfoService`](src/main/java/profil/service/UserBasicInfoService.java) renvoie les informations de base (nom, e-mail) en ~200 ms, [`UserPreferencesService`](src/main/java/profil/service/UserPreferencesService.java) renvoie les préférences (thème, langue) en ~150 ms. Le modèle de données est dans `profil.domaine` : [`CompleteUserProfile`](src/main/java/profil/domaine/CompleteUserProfile.java) agrège un [`BasicInfo`](src/main/java/profil/domaine/BasicInfo.java) et un [`Preferences`](src/main/java/profil/domaine/Preferences.java).

Les deux services s'exécutant en parallèle, le profil complet s'obtient en ~200 ms au lieu des ~350 ms d'un enchaînement séquentiel.

**Question 9** :
Complétez `fetchCompleteProfile(String userId)` : récupérez les données des deux services **en parallèle** et combinez-les en un `CompleteUserProfile`. La méthode renvoie un `CompletableFuture<CompleteUserProfile>` et ne contient **aucun appel bloquant** (ni `get`, ni `join`).

**Question 10** :
Complétez `fetchMultipleProfiles(List<String> userIds)` : récupérez les profils complets de plusieurs utilisateurs, tous traités **en parallèle**, et renvoyez une `List<CompleteUserProfile>`. Ici, `join` est attendu : lancez une future par utilisateur (via la Question 9), attendez-les toutes avec `CompletableFuture.allOf`, puis extrayez chaque résultat.

Exécutez le `main` de `UserProfileAggregator` : il affiche un profil unique, puis trois profils d'un coup. Le thème et la langue étant tirés au hasard par `UserPreferencesService`, ils changent à chaque exécution — c'est la **forme** de la sortie qui doit correspondre :

```
=== Test 1: Récupération d'un Profil Unique ===

Profil Complet pour user123:
  Info de base : Utilisateur user123 (user123@example.com)
  Préférences : Thème=light, Langue=de

=== Test 2: Récupération de Plusieurs Profils ===
Récupéré 3 profils :

Profil Complet pour alice:
  Info de base : Utilisateur alice (alice@example.com)
  Préférences : Thème=auto, Langue=es

Profil Complet pour bob:
  Info de base : Utilisateur bob (bob@example.com)
  Préférences : Thème=dark, Langue=de

Profil Complet pour charlie:
  Info de base : Utilisateur charlie (charlie@example.com)
  Préférences : Thème=dark, Langue=en

=== Tous les tests sont terminés ===
```

---

*Passez à la [théorie suivante](../../../11-introspection/01-seance1/AJ_atelier11_seance1/11A_1_theorie.md).*

*Une remarque ou une erreur repérée ? [Signalez-le ici](https://forms.gle/UhpPjfS36XXmKS2F7).*

*Cheat sheet de cette semaine : [consultez-la en ligne](https://astounding-queijadas-0f428a.netlify.app/10-hyperloglog-async-fr.html).*

*Cette fiche a été rédigée conjointement avec [Claude Code](https://claude.com/claude-code) et [Codex](https://openai.com/codex).*
