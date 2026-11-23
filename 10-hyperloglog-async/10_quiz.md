# Atelier 10 : HyperLogLog appliqué (asynchrone) — questionnaire à choix multiple

20 questions à réponse unique, tirées de `10A_1_theorie.md` (questions 1 à 9) et `10B_1_theorie.md` (questions 10 à 20).

Cet atelier n'introduit aucune théorie nouvelle : il applique `CompletableFuture` (atelier 9, séance 2) au cas HyperLogLog (atelier 8, séance 2). Plusieurs questions portent donc sur ces acquis, tels que les fiches de la semaine les rappellent.

---

### Question 1 — Ce qu'apporte cet atelier

Qu'est-ce que cet atelier ajoute aux ateliers 8 et 9 ?

- A) Un nouveau type de thread
- B) Rien de théoriquement nouveau : il applique la programmation asynchrone au cas HyperLogLog
- C) Une alternative à `CompletableFuture`
- D) Une nouvelle formule d'estimation pour HyperLogLog

**Réponse : B** — Les classes `HyperLogLog`, `Hasher` et `AnalyseIp` ne changent pas d'un iota : seule la façon de lancer le traitement change.

---

### Question 2 — Pourquoi l'asynchrone ici

Pourquoi la lecture de fichiers se prête-t-elle particulièrement à l'asynchrone ?

- A) Parce que les fichiers sont volumineux
- B) Parce que la lecture est une opération purement calculatoire
- C) Parce que les fichiers doivent être lus dans l'ordre
- D) Parce que c'est une opération d'entrée/sortie : le programme passe l'essentiel de son temps à attendre le disque

**Réponse : D** — Pendant que le chargement s'exécute dans un thread du pool, le thread principal reste libre pour d'autres traitements.

---

### Question 3 — `supplyAsync`

Que fait `CompletableFuture.supplyAsync(() -> chargerLesAcces())` ?

- A) Il démarre le traitement dans un autre thread et rend la main immédiatement
- B) Il crée un thread mais ne le démarre pas
- C) Il exécute `chargerLesAcces()` dans le thread courant et renvoie le résultat
- D) Il bloque jusqu'à la fin du chargement

**Réponse : A** — La valeur sera disponible plus tard, dans le `CompletableFuture` renvoyé.

---

### Question 4 — `thenApply` dans la chaîne

Que fait `future.thenApply(acces -> estimer(acces))` ?

- A) Il annule la future précédente
- B) Il bloque jusqu'à ce que `future` soit complétée, puis estime
- C) Il décrit la suite du traitement, sans bloquer : la transformation s'appliquera quand la valeur arrivera
- D) Il exécute `estimer` immédiatement avec `null`

**Réponse : C** — C'est tout le principe : on décrit la chaîne, on ne l'attend pas.

---

### Question 5 — Quand le programme bloque-t-il

À quel moment le programme principal est-il réellement bloqué ?

- A) Dès l'appel à `supplyAsync`
- B) Dès l'appel à `thenApply`
- C) Jamais
- D) Au `join()`, et seulement là

**Réponse : D** — Tant qu'on n'appelle pas `join()`, rien ne bloque : le programme principal continue pendant que le chargement s'exécute dans un autre thread.

---

### Question 6 — Exception vérifiée dans une lambda asynchrone

Une lambda passée à `supplyAsync` doit lire un fichier et peut donc lever `IOException`. Que faut-il faire ?

- A) Rien, `supplyAsync` accepte les exceptions vérifiées
- B) Ajouter `throws IOException` à la lambda
- C) Utiliser `runAsync` à la place
- D) L'attraper et relancer une exception non vérifiée, par exemple une `RuntimeException`

**Réponse : D** — Un `Supplier` ne déclare aucun `throws` : une exception vérifiée ne peut pas s'en échapper. C'est la même contrainte que pour les lambdas de l'API Stream (atelier 7).

---

### Question 7 — La chaîne de la séance 1

Quel schéma décrit le traitement de la séance 1 ?

- A) Un pool de threads à taille fixe
- B) Une boucle de traitements successifs sur le même thread
- C) Une chaîne linéaire : charger, puis estimer, puis récupérer le résultat
- D) Un éventail : plusieurs traitements parallèles puis une fusion

**Réponse : C** — `supplyAsync(charger) → thenApply(estimer) → join`. L'éventail, c'est la séance 2.

---

### Question 8 — Rappel : le registre d'un HyperLogLog

Que retient chaque registre d'un HyperLogLog ?

- A) La somme des hashs reçus
- B) Le maximum de zéros de tête observé pour les valeurs qui lui sont tombées dessus
- C) La dernière valeur reçue
- D) Le nombre de valeurs qui lui sont tombées dessus

**Réponse : B** — C'est ce maximum qui rend la structure insensible aux doublons, et qui permet la fusion.

---

### Question 9 — Rappel : rôle du hachage

Pourquoi le hash doit-il répartir les bits uniformément ?

- A) Parce que les premiers bits choisissent le bucket : des hashs qui se ressemblent entasseraient tout dans quelques registres
- B) Pour éviter les collisions de clés
- C) Pour réduire la mémoire utilisée
- D) Pour accélérer le calcul

**Réponse : A** — D'où le mélange de bits fourni dans `DefaultHasher`, `String.hashCode()` seul ne suffisant pas.

---

### Question 10 — Fusionner deux estimateurs

Comment fusionne-t-on deux HyperLogLog de même taille ?

- A) En additionnant les registres deux à deux
- B) En concaténant leurs tableaux de registres
- C) En prenant, registre par registre, le maximum des deux
- D) En faisant la moyenne des deux estimations finales

**Réponse : C** — Le tableau obtenu est exactement celui qu'on aurait eu en ajoutant toutes les valeurs des deux ensembles dans un seul estimateur.

---

### Question 11 — Pourquoi le `max` suffit

Pourquoi peut-on fusionner sans perdre de précision ?

- A) Parce que les doublons sont éliminés avant la fusion
- B) Parce que l'estimation est de toute façon approximative
- C) Parce que les registres sont remis à zéro après la fusion
- D) Parce qu'ajouter une valeur ne fait jamais que « pousser un registre vers le haut » : peu importe quel estimateur l'a vue, ni combien de fois

**Réponse : D** — C'est la propriété qui rend l'algorithme distribuable.

---

### Question 12 — Commutativité

Que signifie que la fusion est commutative ?

- A) `fusionner(a, b)` et `fusionner(b, a)` donnent le même tableau
- B) La fusion préserve l'ordre des registres
- C) La fusion peut être annulée
- D) Deux fusions successives valent une seule fusion

**Réponse : A** — Cela découle directement du `max`, qui ne dépend pas de l'ordre de ses opérandes.

---

### Question 13 — Associativité

Que signifie que la fusion est associative ?

- A) Fusionner dans n'importe quel ordre de regroupement donne le même tableau
- B) Chaque registre peut être fusionné indépendamment
- C) La fusion peut se faire pendant la lecture des fichiers
- D) La fusion fonctionne sur des estimateurs de tailles différentes

**Réponse : A** — C'est ce qui autorise à combiner les résultats au fur et à mesure de leur arrivée, sans se soucier des regroupements.

---

### Question 14 — Le schéma de la séance 2

Quel schéma décrit le traitement de la séance 2 ?

- A) Une chaîne linéaire
- B) Un éventail (*scatter/gather*) : un traitement par routeur, puis fusion des résultats
- C) Un traitement récursif
- D) Une file d'attente à un seul thread

**Réponse : B** — Chaque fichier routeur reçoit son propre `CompletableFuture<HyperLogLog>`.

---

### Question 15 — `thenCombine` dans la cascade

Que fait `thenCombine` dans le code de fusion ?

- A) Il crée un nouveau pool de threads
- B) Il annule la seconde future si la première échoue
- C) Il combine deux futures dès qu'elles sont toutes les deux complétées
- D) Il exécute les deux futures l'une après l'autre

**Réponse : C** — La fusion est appliquée à leurs deux résultats par une fonction binaire.

---

### Question 16 — `completedFuture`

À quoi sert `CompletableFuture.completedFuture(new HyperLogLog(hasher, 4))` ?

- A) À attendre la fin de toutes les futures
- B) À créer une future déjà complétée, point de départ neutre de la cascade : un estimateur vide
- C) À forcer l'exécution synchrone
- D) À réinitialiser les registres à la fin

**Réponse : B** — C'est l'élément neutre de la fusion, comme le `0` d'un `reduce` sur une somme.

---

### Question 17 — Ordre d'exécution des threads

Dans quel ordre les futures des différents routeurs se terminent-elles ?

- A) Dans l'ordre alphabétique des fichiers
- B) Toujours dans l'ordre de leur création
- C) Dans un ordre imprévisible, qui peut changer d'une exécution à l'autre
- D) Toujours dans l'ordre inverse de leur création

**Réponse : C** — Le routeur 7 peut finir avant le routeur 2 aujourd'hui, et après lui demain.

---

### Question 18 — Un résultat pourtant déterministe

Pourquoi cet ordre imprévisible ne rend-il pas le résultat aléatoire ?

- A) Parce qu'un seul thread travaille réellement à la fois
- B) Parce que les futures sont synchronisées entre elles
- C) Parce que le résultat est arrondi
- D) Parce que la fusion est commutative et associative : l'ordre et le regroupement n'ont aucune influence sur le tableau final

**Réponse : D** — Le résultat asynchrone est donc identique au résultat séquentiel, à chaque exécution.

---

### Question 19 — Conséquence pour les tests

Quelle conséquence pratique ce déterminisme a-t-il ?

- A) Le traitement est parfaitement testable en JUnit, sans aléa
- B) Le résultat doit être comparé avec une tolérance
- C) Les tests doivent être exécutés séquentiellement
- D) Il faut ajouter un `@Timeout` à chaque test

**Réponse : A** — C'est ce qui distingue ce traitement des exercices de l'atelier 9 sur les race conditions, non assertables de façon fiable.

---

### Question 20 — Le critère de conception à retenir

Quelle règle générale la fiche tire-t-elle de cet atelier ?

- A) Il faut toujours limiter le pool à deux threads
- B) Les traitements parallèles les plus sûrs sont ceux dont l'étape de combinaison est insensible à l'ordre
- C) Il faut synchroniser toute écriture partagée
- D) Un traitement asynchrone doit toujours se terminer par un `join()`

**Réponse : B** — C'est précisément ce qui permet aux bases de données distribuées (Redis avec `PFMERGE`/`PFCOUNT`, BigQuery, Redshift) de compter des cardinalités réparties sur des dizaines de machines.

---

*Une remarque ou une erreur repérée ? [Signalez-le ici](https://forms.gle/UhpPjfS36XXmKS2F7).*

*Cette fiche a été rédigée conjointement avec [Claude Code](https://claude.com/claude-code) et [Codex](https://openai.com/codex).*
