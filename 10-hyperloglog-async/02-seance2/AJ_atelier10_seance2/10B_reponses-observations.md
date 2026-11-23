# Atelier 10 – séance 2 : réponses aux questions d'observation

Ce document reprend les questions de réflexion (Questions 6 à 8) de la fiche d'exercices avec leur réponse. Réfléchissez et testez avant de le consulter.

## Question 6 : pourquoi le résultat est-il déterministe ?

La fusion est commutative et associative : peu importe quel routeur finit en premier, le tableau de registres final — donc l'estimation — est le même.

## Question 7 : en quoi diffère-t-on de la race condition de l'atelier 9 ?

À l'atelier 9, plusieurs threads modifiaient une même donnée partagée sans discipline, et le résultat dépendait de l'ordre. Ici chaque future travaille sur son propre estimateur local, et l'étape de combinaison est insensible à l'ordre.

## Question 8 : séquentiel ou asynchrone, quel gain ?

**Estimations identiques** : par déterminisme de la fusion (voir Question 6). L'attente ne change rien aux données lues, donc rien au résultat.

**Comparaison 1 (sans attente) : un gain modéré, qui dépend de la machine.** Le gain plafonne bien avant 20 :

- les fichiers (40 Mo en tout) sont lus très vite, car le système les garde en mémoire. L'essentiel du temps est du **calcul** : découper un million de lignes, créer autant d'`Acces`, hacher les adresses ;
- du calcul ne va plus vite que s'il y a plusieurs processeurs : le pool n'exécute pas 20 traitements à la fois sur 8 cœurs, et sur un seul cœur la version asynchrone peut même être plus lente ;
- les threads se partagent aussi la mémoire et le *garbage collector*, ce qui réduit encore le gain ;
- la mesure est imparfaite : la version séquentielle tourne en premier et paie l'échauffement de la JVM. Une partie de l'écart peut venir de là.

Exemple, sur un portable : 638 ms en séquentiel, 439 ms en asynchrone, soit environ 1,5 fois plus vite.

**Comparaison 2 (100 ms d'attente par fichier) : l'attente pèse sur le séquentiel, beaucoup moins sur l'asynchrone.** En séquentiel, les attentes s'additionnent : 20 × 100 ms, soit **2 000 ms** de plus. En asynchrone, elles se recouvrent : pendant qu'un thread attend, il n'utilise pas le processeur et un autre avance. L'attente ajoutée dépend du nombre de threads du pool : avec 7 threads (8 cœurs), 20 fichiers passent en 3 vagues, soit environ 300 ms au lieu de 2 000.

À retenir, comme à la séance 1 : paralléliser du **calcul** ne fait gagner que s'il y a plusieurs cœurs ; paralléliser de l'**attente** fait gagner presque toujours.

---

*Une remarque ou une erreur repérée ? [Signalez-le ici](https://forms.gle/UhpPjfS36XXmKS2F7).*

*Cette fiche a été rédigée conjointement avec [Claude Code](https://claude.com/claude-code) et [Codex](https://openai.com/codex).*
