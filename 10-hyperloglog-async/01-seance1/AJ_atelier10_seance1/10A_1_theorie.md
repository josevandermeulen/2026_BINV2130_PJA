# Atelier 10 : HyperLogLog appliqué (programmation asynchrone) – séance 1 – Concepts

## À rendre cette semaine

- **Le QCM de la semaine sur mooVin** — ferme le lundi 23/11/2026 à 20h.

## Vidéos

1. [Threads - Completable Future](https://www.youtube.com/watch?v=EE6a93t2c3E)
2. [CompletableFuture - thenCompose vs thenApply](https://www.youtube.com/watch?v=Wz-novO_zlk)
3. [thenCombine](https://www.youtube.com/watch?v=m_AEDUA774Q)
4. [CompletableFuture - Résumé](https://www.youtube.com/watch?v=Pw5OEjXyrSI)
5. [Comment compter des millions de vues ? HyperLogLog](https://www.youtube.com/watch?v=OWBT86qoEqk)

## Introduction

Cette séance introduit **HyperLogLog**, un algorithme qui estime le nombre de valeurs **distinctes** d'un flux énorme avec une mémoire minuscule et fixe, puis lui applique la programmation asynchrone de l'atelier 9 (séance 2).

La première partie de cette fiche reprend le contenu de la vidéo HyperLogLog (vidéo 5 ci-dessus) : regardez-la d'abord, elle explique le principe en images en 8 minutes. Son [article compagnon](https://grafikart.fr/tutoriels/hyperloglog-2345), chez Grafikart, en reprend le contenu par écrit. Les classes `HyperLogLog`, `Hasher` et `DefaultHasher` vous sont fournies **déjà implémentées** : il s'agit de comprendre ce qu'elles calculent, pas de les écrire.

La seconde partie rappelle les trois briques de `CompletableFuture` utilisées dans les exercices. La fiche de référence reste [`../../../09-threads-completablefuture/02-seance2/AJ_atelier09_seance2/09B_1_theorie.md`](../../../09-threads-completablefuture/02-seance2/AJ_atelier09_seance2/09B_1_theorie.md).

## Le problème : compter des vues uniques

Mise en situation : vous êtes ingénieur chez YouTube, et on vous demande de compter le nombre de vues sous chaque vidéo. On vous envoie des identifiants — pour l'exemple, des adresses IP — et votre objectif est de dire combien d'adresses IP **différentes** vous avez rencontrées.

Premier réflexe : sauvegarder l'ensemble des adresses IP déjà vues (un tableau, un `Set`), et renvoyer leur nombre. C'est exact, mais ça ne tient pas la charge : même si une IPv4 ne pèse que 4 octets, une vidéo à 10 millions de vues demande déjà 40 Mo... juste pour afficher un compteur. Et la mémoire continue de grandir avec le trafic.

Deuxième réflexe : un simple compteur qu'on incrémente à chaque visite. Mémoire minimale, mais faux : une personne qui revient avec la même IP est comptée plusieurs fois.

Il faut donc une solution qui ignore les doublons **sans** mémoriser tout ce qu'elle a vu. C'est là qu'intervient **HyperLogLog**, un algorithme *probabiliste* : il ne compte pas exactement, il **estime** — en échange d'une occupation mémoire minuscule et fixe.

## L'idée : la rareté d'un hash

HyperLogLog se base sur la probabilité d'obtenir un élément rare.

On commence par calculer un **hash** de chaque identifiant : un nombre dont les bits doivent être répartis de manière **uniforme** (autant de chances de tomber n'importe où dans la plage de valeurs), et rapide à calculer. Chaque bit vaut alors `0` ou `1` avec une chance sur 2, comme un pile ou face. On regarde les zéros au début de sa représentation binaire :

- le hash commence par **au moins un** zéro (`0...`) : une chance sur 2 ;
- il commence par **au moins deux** zéros (`00...`) : une chance sur 4 (deux « faces » d'affilée) ;
- il commence par **au moins trois** zéros (`000...`) : une chance sur 8 ;
- et, de proche en proche, il commence par **au moins k** zéros : une chance sur 2ᵏ.

Plus la série de zéros est longue, plus le hash est rare : chaque zéro de plus divise la probabilité par 2.

Si, dans le flux d'adresses IP, on en a rencontré une dont le hash commence par 17 zéros, c'est un hash rare : un tel hash n'apparaît, en moyenne, qu'une fois sur 2¹⁷ (environ 130 000) — il a probablement fallu rencontrer beaucoup d'adresses différentes pour le croiser. À partir de cette rareté, on peut « revenir en arrière » et estimer combien d'éléments distincts ont été vus. Et ajouter dix fois la **même** adresse ne change rien : son hash est identique, il ne bat aucun record — c'est ce qui rend l'algorithme insensible aux doublons.

Un record unique est cependant très instable : avec seulement 3 visiteurs, si le hash du troisième a par malchance beaucoup de zéros, on croira avoir vu des milliers d'adresses. Comme toute statistique, ce raisonnement ne devient fiable qu'avec beaucoup d'éléments — sur un petit flux, un seul coup de malchance fausse tout.

## Les buckets

Pour stabiliser l'estimation, on regarde la rareté **en groupant** les valeurs dans des *buckets* (dans notre code, le tableau s'appelle `registres`) :

1. On calcule le hash de la valeur.
2. Les premiers bits donnent le **numéro de bucket** — leur nombre est la **précision**, passée au constructeur de notre classe ; cet atelier utilise 4 bits, donc 16 buckets (`int[16]`).
3. Sur les bits restants, on compte les zéros initiaux.
4. Le bucket garde le **maximum** rencontré jusqu'ici (jamais moins).

Une adresse arrive, elle tombe dans le bucket 1 avec un zéro initial : le bucket 1 vaut 1. Une autre tombe dans le bucket 2 avec deux zéros : le bucket 2 vaut 2. Une troisième tombe aussi dans le bucket 1, avec plus de zéros que le record actuel : on remplace le maximum. Et ainsi de suite sur tout le flux.

Exemple complet avec le hash `0x12345678` :

```
hash  = 0x12345678 = 0001 0010 0011 0100 0101 0110 0111 1000
index = les 4 premiers bits → 0001 = bucket 1
reste = les 28 bits restants → 0010 0011 0100 0101 0110 0111 1000
```

Le reste commence par deux zéros puis un `1` : le premier bit à `1` est en position 3. L'implémentation fournie enregistre cette position — le nombre de zéros initiaux plus un, même idée que dans la vidéo, simplement décalée de un. `registres[1]` passe donc à `3`, sauf s'il valait déjà plus.

## L'estimation : moyenne harmonique

À la fin, chaque bucket contient le record de « son » seizième des valeurs. Pour combiner ces records, on utilise une moyenne **harmonique** : son avantage est que les valeurs extrêmes pèsent moins — une adresse exceptionnellement rare n'écrase pas l'estimation. Corrigée par une constante, elle donne :

```
estimation = ALPHA * m² / Σ(2⁻ʳᵉᵍⁱˢᵗʳᵉ⁽ⁱ⁾)
```

où `m` est le nombre de buckets et `ALPHA` une constante qui dépend de `m` (`0.673` pour `m = 16` — le constructeur fourni initialise l'attribut `alpha` pour vous, selon la précision choisie). La formule est fournie telle quelle : elle vient du papier original de l'algorithme, dont les mathématiques dépassent le cadre du cours.

Exemple chiffré : imaginons qu'après un flux, les 16 registres valent tous `3`. Alors `Σ(2⁻ʳᵉᵍⁱˢᵗʳᵉ⁽ⁱ⁾) = 16 × 2⁻³ = 2`, et l'estimation vaut `0.673 × 16² / 2 ≈ 86` valeurs distinctes. Si maintenant un seul registre bat un record improbable et saute à `17`, la somme devient `15 × 2⁻³ + 2⁻¹⁷ ≈ 1.875` : l'estimation ne monte qu'à ≈ 92, pas à des milliers — c'est la moyenne harmonique qui amortit la valeur extrême.

## Précision et mémoire figée

La démonstration de la vidéo donne les ordres de grandeur :

- avec des buckets sur **4 bits** (nos 16 registres) et 100 000 IP générées, l'estimation tombe autour de 74 000 : environ **25 % d'erreur**. C'est le choix de cet atelier, volontairement petit pour rester lisible — l'imprécision que vous observerez n'est pas un bug ;
- avec des buckets sur **14 bits**, soit 2¹⁴ = 16 384 buckets, la même expérience donne 100 935 : environ **1 % d'erreur**.

Dans le code de l'atelier, cette précision est le second paramètre du constructeur : `new HyperLogLog(hasher, 4)` donne les 16 registres utilisés partout ici ; rien ne vous empêche, une fois l'atelier terminé, de passer `14` et de comparer les estimations.

Et le point clé : la mémoire est **figée**. Avec un hash de 64 bits et 14 bits de bucket, il reste 50 bits, donc au plus 50 zéros initiaux à mémoriser — 6 bits par bucket suffisent. Au total : 16 384 × 6 bits ≈ **12 Ko**, que la vidéo compte 300 vues ou 500 millions. Contrairement à l'approche naïve, la taille ne grandit pas avec le trafic. C'est pour cela qu'on retrouve HyperLogLog dans Redis (commande `PFCOUNT`) ou BigQuery (`APPROX_COUNT_DISTINCT`).

Pour réduire encore l'erreur, deux axes : augmenter le nombre de buckets (au prix de la mémoire), ou croiser plusieurs algorithmes de hachage et moyenner leurs estimations (au prix du temps de calcul).

## L'importance du hash

Toute la mécanique d'HyperLogLog suppose que les hashs se comportent comme des tirages au sort parfaits : chaque valeur doit avoir autant de chances d'atterrir dans n'importe quel bucket, avec n'importe quel nombre de zéros. Si le hasard est truqué, tout le raisonnement s'effondre.

Or le hash « naturel » de Java, `String.hashCode()`, est justement truqué pour nos données. Des chaînes qui se ressemblent (`"user1"`, `"user2"`, des adresses IP qui ne changent que par le dernier chiffre...) donnent des hashs qui se ressemblent aussi : leur écriture binaire commence presque toujours par les mêmes bits. Et c'est précisément ce début qu'on utilise pour choisir le bucket. Résultat : presque toutes les valeurs s'entasseraient dans 2 ou 3 buckets, les autres resteraient vides, et l'estimation n'aurait plus rien à voir avec la réalité.

La parade : « secouer » les bits avant de s'en servir, comme on bat un jeu de cartes. Le code ci-dessous (le « finalizer » de MurmurHash3, une recette éprouvée) mélange le résultat de `hashCode()` de façon qu'un changement minuscule en entrée chamboule des bits partout dans le résultat :

```java
int hash = valeur.hashCode();
hash ^= (hash >>> 16);
hash *= 0x85ebca6b;
hash ^= (hash >>> 13);
hash *= 0xc2b2ae35;
hash ^= (hash >>> 16);
```

Ce mélange vous est fourni (classe `DefaultHasher`), tout comme la classe `HyperLogLog` complète : elles reposent sur des manipulations de bits qui dépassent le cadre du cours. Retenez surtout l'idée : sans un hash bien mélangé, HyperLogLog ne fonctionne pas. (Petite différence avec la vidéo : elle raisonne sur un hash de 64 bits ; notre implémentation utilise les 32 bits d'un `int` Java — le principe est identique.)

## Fusionner des compteurs

Dernier atout d'HyperLogLog : deux compteurs se **fusionnent** facilement. Si deux serveurs ont chacun compté leur propre trafic, il suffit de prendre, bucket par bucket, le maximum des deux valeurs, puis de refaire le calcul d'estimation sur le tableau fusionné : on obtient le compte des visiteurs uniques des deux serveurs réunis, sans jamais avoir échangé la moindre adresse IP. Par exemple, sur les quatre premiers registres :

| registre | serveur A | serveur B | fusion (max) |
|---------:|----------:|----------:|-------------:|
| 0        | 2         | 4         | 4            |
| 1        | 8         | 7         | 8            |
| 2        | 5         | 5         | 5            |
| 3        | 0         | 3         | 3            |

C'est cette propriété que la séance 2 exploite, avec un estimateur par routeur réseau construit dans son propre thread.

## Petit résumé sur HyperLogLog

1. Compter exactement des valeurs distinctes demande soit trop de mémoire (tout stocker), soit donne un résultat faux (compteur simple, doublons comptés) ; HyperLogLog les **estime** avec une mémoire minuscule et fixe.
2. L'idée : un hash avec k zéros initiaux a une chance sur 2ᵏ d'exister ; en avoir croisé un très rare suggère qu'on a vu beaucoup de valeurs distinctes — et les doublons ne battent jamais de record.
3. Les premiers bits du hash choisissent un **bucket** (précision passée au constructeur — ici 4 bits, 16 registres) ; chaque bucket garde le maximum de zéros initiaux observé.
4. Une moyenne harmonique des buckets, corrigée par `ALPHA`, donne l'estimation : `ALPHA * m² / Σ(2⁻ʳᵉᵍⁱˢᵗʳᵉ⁽ⁱ⁾)`.
5. Précision : ~25 % d'erreur avec 16 buckets (notre atelier), ~1 % avec 16 384 buckets pour ~12 Ko de mémoire figée — d'où son usage dans Redis et BigQuery.
6. Le hash doit être uniforme : `String.hashCode()` seul ne suffit pas, on mélange ses bits (fourni dans `DefaultHasher`).
7. Deux compteurs HyperLogLog se fusionnent en prenant le maximum bucket par bucket.

## Rappel : CompletableFuture

Les trois briques de base :

```java
// démarrer un traitement dans un autre thread, qui produira une valeur plus tard
CompletableFuture<List<Acces>> future = CompletableFuture.supplyAsync(() -> chargerLesAcces());

// décrire la suite du traitement, sans bloquer : transformer la valeur quand elle arrivera
CompletableFuture<Long> estimation = future.thenApply(acces -> estimer(acces));

// bloquer et récupérer la valeur — uniquement quand on en a vraiment besoin
Long valeur = estimation.join();
```

Trois autres méthodes, vues dans la [théorie de l'atelier 9, séance 2](../../../09-threads-completablefuture/02-seance2/AJ_atelier09_seance2/09B_1_theorie.md), servent dans la suite des exercices (Questions 5 à 7) :

```java
// remplacer une erreur par une valeur de repli : la future ne se termine plus en erreur
CompletableFuture<Long> sure = estimation.exceptionally(erreur -> 0L);

// attendre DEUX futures lancées en parallèle, puis combiner leurs deux résultats
CompletableFuture<List<Acces>> f1 = CompletableFuture.supplyAsync(() -> chargerLesAcces());
CompletableFuture<List<Acces>> f2 = CompletableFuture.supplyAsync(() -> chargerDautresAcces());
CompletableFuture<Integer> total = f1.thenCombine(f2, (acces1, acces2) -> acces1.size() + acces2.size());

// attendre TOUTE une liste de futures, puis récupérer leurs résultats dans l'ordre
List<CompletableFuture<Long>> futures = List.of(estimation1, estimation2, estimation3);
CompletableFuture<List<Long>> toutes = CompletableFuture
        .allOf(futures.toArray(new CompletableFuture[0]))           // CompletableFuture<Void> : « tout est fini »
        .thenApply(v -> futures.stream().map(CompletableFuture::join).toList());
```

Quelques remarques :

- `thenCombine` reçoit **une autre future** et une lambda à **deux** paramètres : le résultat de chacune des deux futures.
- `allOf` attend un **tableau** de futures : `toArray(new CompletableFuture[0])` convertit la liste. Il renvoie un `CompletableFuture<Void>`, qui signale seulement que tout est fini, sans porter de résultat.
- Le `join` à l'intérieur du `thenApply` ne bloque pas : quand cette lambda s'exécute, `allOf` garantit que toutes les futures sont déjà terminées.

Deux pièges à garder en tête :

1. Une lambda passée à `supplyAsync` ne peut pas laisser s'échapper une exception *checked* comme `IOException` : il faut l'attraper et relancer une exception *unchecked* (`RuntimeException`).
2. Tant qu'on n'appelle pas `join()`, rien ne bloque : le programme principal continue pendant que le chargement s'exécute dans un autre thread. C'est tout l'intérêt.

## Appliquer l'asynchrone à un traitement de fichiers

Lire des fichiers est une opération d'**entrée/sortie** : le programme passe l'essentiel de son temps à attendre le disque. C'est le cas d'école de la programmation asynchrone vu en introduction de l'atelier 9 : pendant que le chargement s'exécute dans un thread du pool, le thread principal reste libre (pour d'autres traitements, une interface utilisateur, d'autres requêtes...).

Le schéma de cette séance est une simple **chaîne** :

```
supplyAsync(charger les accès) ──thenApply──> estimer les IP uniques ──join──> résultat
```

Les dernières questions élargissent ce schéma : deux chargements en parallèle réunis par `thenCombine`, puis plusieurs dossiers en parallèle attendus avec `allOf`.

L'estimation elle-même reste celle décrite plus haut, avec les classes fournies `HyperLogLog`, `Hasher` et `AnalyseIp`. Seule la façon de **lancer** le traitement change.

---

*Passez aux [exercices](10A_2_exercices.md).*

*Une remarque ou une erreur repérée ? [Signalez-le ici](https://forms.gle/UhpPjfS36XXmKS2F7).*

*Cheat sheet de cette semaine : [consultez-la en ligne](https://astounding-queijadas-0f428a.netlify.app/10-hyperloglog-async-fr.html).*

*Cette fiche a été rédigée conjointement avec [Claude Code](https://claude.com/claude-code) et [Codex](https://openai.com/codex).*
