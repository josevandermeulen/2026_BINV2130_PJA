# Atelier 10 – séance 1 : réponses aux questions d'observation

Ce document reprend les questions de réflexion (Questions 4 et 8) de la fiche d'exercices avec leur réponse. Réfléchissez et testez avant de le consulter.

## Question 4 : pourquoi le premier message s'affiche-t-il avant l'estimation ?

Parce que `supplyAsync` rend la main immédiatement : le chargement s'exécute dans un thread du pool pendant que `main` continue ; seul `join` bloque, au moment où la valeur est vraiment nécessaire.


## Question 8 : séquentiel ou parallèle, quel gain ?

**Comparaison 1 (sans attente) : l'écart est faible et instable**, parfois même inversé d'une exécution à l'autre. Le travail mesuré est minuscule : quatre fichiers de 500 lignes, lus et estimés en quelques dizaines de millisecondes. Ce travail est du **calcul** : pour qu'il aille plus vite en parallèle, il faut plusieurs processeurs libres, et même alors le gain est noyé dans les coûts fixes (lancer les tâches dans le pool, JVM qui « chauffe » au début du programme, *garbage collector*). Sur une machine à un seul processeur, le parallèle ne peut rien gagner : les tâches se partagent le même cœur. L'ordre compte aussi : la version séquentielle tourne en premier et paie une partie de l'échauffement, ce qui peut faire croire à un gain.

**Comparaison 2 (100 ms d'attente par fichier) : l'écart devient net.** Chaque dossier lit 5 fichiers (l'index en cite 5, dont un introuvable), soit environ 500 ms d'attente par dossier :

- séquentiel : environ 3 × 500 ms = **1 500 ms**, la somme des temps de chaque dossier ;
- parallèle : environ **500 ms**, le temps du dossier le plus lent, car les trois attentes se recouvrent.

Le gain est là même sur un seul processeur, parce qu'un thread qui **attend** (disque, réseau, `sleep`) n'utilise pas le processeur : pendant qu'un thread attend, un autre peut avancer. C'est le cas d'usage principal de l'asynchrone : les entrées-sorties lentes, comme les appels à l'API de la séance 9.2 (Question 10).

À retenir : paralléliser du **calcul** ne fait gagner que s'il y a plusieurs cœurs et assez de travail ; paralléliser de l'**attente** fait gagner presque toujours.

---

*Une remarque ou une erreur repérée ? [Signalez-le ici](https://forms.gle/UhpPjfS36XXmKS2F7).*

*Cette fiche a été rédigée conjointement avec [Claude Code](https://claude.com/claude-code) et [Codex](https://openai.com/codex).*
