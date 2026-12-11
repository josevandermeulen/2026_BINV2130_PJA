# Atelier 12 – séance 2 : réponses aux questions d'observation

Ce document reprend la question de réflexion posée au fil de la séance 2
(Question 8). Réfléchissez (et testez !) avant de la consulter.

## Question 8 : tester un ProxyServer injecté par annotation

Le test de la séance 1 faisait `new ProxyServer(() -> httpService)` : il passait
le mock par le constructeur. Ce constructeur n'existe plus, et il n'y a pas de setter non plus.
Les champs sont privés : il ne reste que la réflexion, exactement comme l'`Injector` — un test qui
appelle `setAccessible(true)` sur le champ `httpServiceFactory` pour y glisser une factory qui
renvoie le mock. C'est ce que fait l'annotation `@InjectMocks` de Mockito, pour la même raison.

Ça fonctionne, mais le test dépend alors du **nom d'un champ privé** : renommer le champ casse le
test sans que le compilateur le signale. L'injection par constructeur n'a pas ce défaut : les
dépendances sont visibles dans la signature, le compilateur vérifie qu'on les fournit toutes, et le
champ peut être `final`. C'est pourquoi Spring, qui sait injecter dans des champs, recommande
l'injection **par constructeur** : le conteneur appelle le constructeur en production, et le test
l'appelle lui-même avec ses mocks.

---

*Une remarque ou une erreur repérée ? [Signalez-le ici](https://forms.gle/UhpPjfS36XXmKS2F7).*

*Cette fiche a été rédigée conjointement avec [Claude Code](https://claude.com/claude-code) et [Codex](https://openai.com/codex).*
