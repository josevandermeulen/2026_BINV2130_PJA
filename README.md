![BINV2130 — Programmation Java : avancé](assets/banner.png)

# BINV2130 — Programmation Java : avancé (2026)

Ressources du cours **BINV2130** (Haute École Léonard de Vinci) : théorie, exercices et solutions des ateliers Java hebdomadaires.

**Professeur :** José Vander Meulen

## Organisation

Classe inversée : la théorie de chaque chapitre se prépare en autonomie (fiches, vidéos, codes sources), puis est mise en pratique lors d'une séance d'atelier hebdomadaire de 4h en présentiel. Le corrigé de chaque séance est publié dans le dépôt le soir même, donc avant l'atelier suivant.

Le créneau de théorie en autonomie a lieu le **vendredi matin**, et prépare le chapitre de la **semaine suivante** — sauf à la rentrée, où il a lieu le lundi matin 14/09/2026 pour le chapitre de cette semaine-là. Le rythme d'une semaine est donc : préparation le vendredi matin, QCM sur mooVin le lundi à 20h, atelier en présentiel dans la foulée.

- 🎬 [Introduction au cours de Java avancé](https://www.youtube.com/watch?v=-31P_jow9bs) — le dispositif en quelques minutes, à regarder en premier
- ▶️ [Playlist YouTube](01-playlist-youtube.md)
- 📅 [Calendrier](00-calendrier.md)
- 📄 [Cheat sheets](cheat-sheets/)

## Chapitres

| # | Thème |
|---|-------|
| 01 | Rappels |
| 02 | Collections et énumérés |
| 03 | JUnit |
| 04 | TDD |
| 05 | Mocks |
| 06 | Streams |
| 07 | Programmation fonctionnelle |
| 08 | Lecture de fichiers et compléments Java |
| 09 | Threads et CompletableFuture |
| 10 | HyperLogLog et asynchrone |
| 11 | Introspection |
| 12 | Injection de dépendances |

Chaque chapitre se déroule en deux séances (`01-seance1`, `02-seance2`). Une séance contient un dossier portant le nom du projet IntelliJ à créer — `AJ_atelierNN_seanceX` — avec la théorie (`*_1_theorie.md`), les exercices (`*_2_exercices.md`) et le code de départ sous `src/`, tout ce dont vous avez besoin au même endroit ; plus un dossier `AJ_atelierNN_seanceX_solution`, publié après la séance. Le questionnaire d'auto-évaluation (`NN_quiz.md`) est à la racine du chapitre.

![Structure d'un atelier](assets/structure-diagram.png)

## Récupérer les ressources

Le dépôt du cours se trouve à l'adresse [https://github.com/josevandermeulen/2026_BINV2130_PJA](https://github.com/josevandermeulen/2026_BINV2130_PJA).

Il évolue tout au long du quadrimestre : les solutions sont publiées semaine après semaine et les documents existants peuvent être corrigés. Plutôt que de retélécharger un ZIP à chaque fois, clonez-le une seule fois et mettez-le à jour au fil des semaines.

En ligne de commande :

```
git clone https://github.com/josevandermeulen/2026_BINV2130_PJA.git
git pull                                              # à refaire chaque semaine
```

Si vous n'êtes pas à l'aise avec Git en ligne de commande, utilisez [GitHub Desktop](https://desktop.github.com/) : *File > Clone repository > URL*, collez l'adresse ci-dessus, choisissez un dossier local et cliquez sur *Clone*. Ensuite, le bouton *Fetch origin* / *Pull origin* suffit pour récupérer les nouveautés. La vidéo [GitHub Desktop - cloner et mettre à jour le dépôt du cours](https://www.youtube.com/watch?v=5TTjgaTZnCw) montre le geste de bout en bout.

**Attention : travaillez toujours dans vos propres projets IntelliJ (`AJ_atelierNN_seanceX`), en dehors du dossier cloné. Si vous modifiez les fichiers du dépôt, la prochaine mise à jour entrera en conflit avec vos changements.**

**Si plus rien ne fonctionne** — le `pull` refuse, GitHub Desktop parle de conflit, la mise à jour n'arrive plus —, la cause la plus probable est justement celle-là : un fichier du dépôt a été modifié dans votre copie locale, et la synchronisation ne passe plus. Ne cherchez pas à réparer. Copiez ailleurs ce que vous voulez conserver, supprimez le dossier cloné en entier et reclonez-le avec la commande (ou le geste GitHub Desktop) ci-dessus. Ça prend une minute, et vous repartez d'une copie propre.

## Évaluation

- **Examen (90 %)** : examen sur machine en janvier, portant sur des exercices pratiques de programmation. Il pourra également comporter des questions de théorie tirées de la banque décrite ci-dessous. Sur la machine, sans connexion : les fichiers Markdown du cours (théorie, exercices et fiches de solutions), les cheat sheets et les illustrations, ainsi que le projet d'examen (`AJ_examen_janvier` en janvier, la solution de l'atelier 8, séance 1 ; `AJ_examen_septembre` en septembre) — mais pas les projets Java des ateliers. Rien d'autre. IA générative interdite. Mêmes modalités en seconde session.
- **Évaluation continue (10 %)** : les QCM hebdomadaires sur mooVin, sans points négatifs, plus un court QCM sur la consultation hors connexion des cheat sheets, une remise de code en archive zip et un QCM remis sous la forme d'un fichier Markdown complété (voir ci-dessous). La note est calculée sur les **12 meilleurs résultats des 15 évaluations** ; une évaluation non réalisée est cotée 0. En vue de la seconde session, les 15 évaluations sont **rouvertes avant le début du deuxième quadrimestre et le restent jusqu'au jour de l'examen de septembre** : vous pouvez faire celles qui vous manquent et refaire les autres. Pour les treize QCM, c'est votre meilleur résultat qui compte — il ne peut que monter. Pour les deux remises (l'archive zip de la semaine 4 et le QCM en Markdown de la semaine 8), c'est votre dernière remise qui est cotée : si vous redéposez, la nouvelle version remplace l'ancienne, même si elle est moins bonne.
- **Note finale** : 0,10 × note d'évaluation continue + 0,90 × note d'examen, arrondie au demi-point le plus proche (13,2 donne 13 ; 13,3 donne 13,5).

Un QCM de 20 questions par chapitre est proposé sur mooVin, portant sur la théorie de la semaine. Il **ferme le lundi à 20h**, sauf les semaines où ce lundi ne s'y prête pas (rentrée, jour férié, congé) : la date exacte de chaque QCM est dans la colonne *QCM* du [calendrier](00-calendrier.md). Le questionnaire est ensuite publié dans ce dépôt (`NN_quiz.md`, à la racine du chapitre) le jour même à partir de 20h15, avec les bonnes réponses et leur justification. Ces QCM forment aussi une **banque de questions** dans laquelle l'examen pourra puiser : les travailler au fil des semaines est directement utile pour l'examen.

Deux évaluations cotées s'ajoutent à ces douze QCM, hors mooVin. La première, en semaine 4, est la **remise d'une archive zip** contenant le projet obtenu à la fin du tutoriel de la théorie de la séance 1 (pas les exercices). Elle est cotée sur 20 points, uniquement sur la **structure de l'archive** — un dossier `src` à la racine, les classes attendues à l'intérieur, le bon nom de fichier. Le code Java que l'archive contient n'entre pas en compte. Consignes détaillées et barème : [`04_zip-a-rendre.md`](04-tdd/01-seance1/AJ_atelier04_seance1/04_zip-a-rendre.md), à déposer sur mooVin **pour le lundi 05/10/2026 à 20h**. Sa raison d'être : l'examen se termine par un dépôt de ce type, et une archive mal formée y coûte cher.

La seconde, en semaine 8, est un **QCM en Markdown**. Il porte sur la théorie et la pratique des chapitres déjà étudiés et se fait en autonomie : 10 questions cotées 2 points chacune, soit 20 points comme les QCM mooVin. Il est publié avec la théorie et les exercices de la semaine, sans date de sortie particulière ; vous copiez le fichier de l'énoncé, cochez une case par question et le déposez sur mooVin **pour le lundi 09/11/2026 à 20h**, en même temps que la fermeture du QCM mooVin de la semaine 8. Il compte comme les autres. Sa raison d'être : l'examen se déroule sur machine avec les seuls fichiers Markdown du cours, et rédiger ses réponses dans ce format est un geste qui vaut d'être répété avant janvier.

## Feedback

Votre retour sur le cours est le bienvenu. Quatre canaux existent :

1. **Directement au professeur** — venez lui parler pendant ou après une séance, ou envoyez-lui un mail. C'est le canal le plus rapide et le plus efficace.
2. **Le conseil de département** — vos délégués y relaient les remarques de la classe. Il ne se réunit qu'une fois, au milieu du quadrimestre : utile pour les questions de fond, mais peu réactif.
3. **Le questionnaire en ligne** — [remplissez-le ici](https://forms.gle/UhpPjfS36XXmKS2F7). Vous choisissez d'y répondre de manière anonyme ou non.
4. **Le chef de département** — si vous préférez en parler à quelqu'un d'extérieur au cours, c'est votre interlocuteur : pour ce qui ne se règle pas avec le professeur.

## Lire et écrire du Markdown hors ligne

Tout le cours est écrit en Markdown (`.md`), et l'examen de janvier se déroule sur machine avec
ces seuls fichiers, **sans connexion**. Ce n'est pas GitHub qui rend le Markdown lisible, c'est
GitHub *en ligne* : le jour de l'examen, il faudra ouvrir les fichiers autrement. Autant prendre
l'habitude tout de suite.

- **IntelliJ IDEA** — le plus simple, puisque vous l'avez déjà. Ouvrez le `.md` : trois icônes en
  haut à droite de l'éditeur basculent entre *Éditeur*, *Éditeur + aperçu* et *Aperçu*. L'aperçu
  affiche les titres, les blocs de code, les tableaux et les cases à cocher, sans connexion.
  `Alt+Maj+=` agrandit l'affichage, `Alt+Maj+-` le réduit — pratique pour faire tenir un énoncé
  entier à l'écran.
- **Visual Studio Code** — `Ctrl+Shift+V` pour l'aperçu, `Ctrl+K` puis `V` pour l'afficher à côté
  du texte.
- **Bloc-notes ou Notepad++** — aucun rendu, vous voyez le texte source tel quel. C'est suffisant
  pour lire, et c'est de toute façon ce que vous éditez quand vous écrivez dans un `.md`.

Deux pièges :

- **N'utilisez pas Word.** Il enregistrera votre travail en `.docx`, qui n'est pas un fichier
  Markdown.
- **Le navigateur ne rend rien.** Ouvrir un `.md` dans Edge ou Chrome affiche le texte brut, ou
  télécharge le fichier.

## Licence

Ce matériel est publié sous licence [CC BY-NC-SA 4.0](LICENSE) (Attribution, pas d'utilisation commerciale, partage dans les mêmes conditions).
