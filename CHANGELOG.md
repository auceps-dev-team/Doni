# Journal des modifications

Chaque commit de Doni écrit ici son entrée avant d'être commité, et son message la reprend. Les entrées les plus récentes sont en haut.

- `## [x.y.z] - AAAA-MM-JJ` : le commit change la version, la même que `doniVersion` dans `app/build.gradle.kts`. Une fonctionnalité ou une modification importante ajoute +0.1.0, une modification mineure du code ou des scripts +0.0.1.
- `## Note - AAAA-MM-JJ - sujet` : le commit ne change pas la version (documentation, commentaires…). La note détaille ce qui change et pourquoi.

Règles complètes : [CONTRIBUTING.md](CONTRIBUTING.md#la-version-et-le-journal). La CI vérifie que chaque commit touche ce fichier et que la version la plus récente ici est celle du build.

## [1.0.1] - 2026-12-10

Branche `fix-nom-test-windows`. Les tests de l'appli compilent désormais sous Windows, et peuvent donc y tourner.

- `ChatTurnTest` avait un test nommé `…even when it reads like "all"`. Kotlin donne ce nom à la classe du lambda `runTest`, et Windows refuse le caractère `"` dans un nom de fichier : `:app:compileStandardDebugUnitTestKotlin` échouait avec `InvalidPathException: Illegal char <">` (mesuré le 10/12/2026 sur Windows 11, JDK 21). Le nom passe à `'all'`, et un commentaire en donne la raison. Linux, où tourne la CI, accepte ce caractère.
- Deux autres tests portent un `"` dans leur nom, `BrandIconsTest` et `TestOpayBankParser`. Ils n'ont pas de lambda, aucune classe ne prend donc leur nom, et ils compilent et passent sous Windows (mesuré le même jour). Ils restent tels quels, pour ne pas s'écarter de l'amont sans raison.
- `./init.sh app` reste rouge sous Windows, pour des raisons de poste et non de code (mesuré le 10/12/2026, 3527 tests de l'appli). Sur un Windows en français, 47 échecs : 9 viennent des dates, écrites « nov. » au lieu de « Nov » ; avec `-Duser.language=en -Duser.country=US`, il en reste 38. 37 viennent de DataStore, qui ne peut pas remplacer son fichier sous Windows (`IOException: Unable to rename …preferences_pb.tmp`), et un d'`AccountBalanceRepositoryAccountTypeTest` (239000.00 attendu, 238000.00 obtenu), non élucidé. La CI, sous Linux, les passe tous.
- `ChatTurnTest` partira avec le chat en T04.

## Note - 2026-12-07 - Tâches menées en parallèle

Branche `doc-taches-paralleles`, documentation seule : la version ne change pas. Elle reporte les propositions de relecture validées le 07/12/2026, pour qu'un second contributeur puisse mener T04 ou T07 pendant T02. Chaque fait est lu ou mesuré dans le code le même jour.

- `docs/doni/taches.md` :
  - le lien vers le guide (`USER_GUIDE_URL`) et l'adresse imprimée sur les cartes de partage (`SHARE_CARD_URL`) passent de T02 à T06. Ils mènent à `pennywise.zynth.dev` sans envoyer aucune donnée : ils relèvent de la marque, et T06 remplacera l'adresse de la carte par le domaine de Doni en une seule fois ([#3](https://github.com/auceps-dev-team/Doni/issues/3)). `pennywise.zynth.dev` n'est donc interdit dans l'APK qu'une fois T02, T03 et T06 fusionnées ; les preuves des trois tâches le disent. T02 garde la valeur de l'adresse, sur laquelle `PRO_PAGE_URL` est construit jusqu'à T03 ;
  - T07 commence dès maintenant par les points 4 (valeurs fictives communes) et 6 (déclencheurs des workflows), et finit après T02 à T05. La raison de chaque attente est écrite : la facturation est encore une dépendance (point 2), la liste autorisée serait calculée sur des adresses retirées ensuite (point 3), la baseline de Detekt compte 38 entrées liées aux webhooks (point 5), et la preuve suppose `READ_CONTACTS` déjà retiré par T05 (point 1) ;
  - T04 note que la saisie rapide se sert aussi de la voix et renvoie au chat quand le modèle est présent.
- `CONTRIBUTING.md` : quand deux tâches visent le même numéro de version, celle qui fusionne en second prend le suivant dans le commit qui intègre `main`. Les contrôles l'acceptent : ce commit modifie bien le journal, et sa version est la plus récente.

## Note - 2026-12-07 - T02, plan corrigé par l'inventaire

Branche `doc-t02-plan`, documentation seule : la version ne change pas. Le ticket [#3](https://github.com/auceps-dev-team/Doni/issues/3) porte la fiche de T02 et l'inventaire des sorties réseau, mesuré le 07/12/2026 dans le code et dans les APK de debug de `main`. L'inventaire corrige le plan, choix validés le même jour :

- `docs/doni/taches.md` :
  - T02 passe « en cours » et cible ce qui sort vraiment du téléphone : le signalement d'erreur d'analyse, le relais des assistants IA, les webhooks avec l'exception `localhost` au trafic en clair, l'appel aux taux de change en ligne, et les liens vers le site de l'amont (guide, carte de partage).
  - Le téléchargement du modèle et la voix passent en T04, qui retire le chat qu'ils servent ; le serveur de licences et le lien Pro vont à T03. Le code de relais de `shared`, dont seule l'appli iOS se sert, part avec elle en T04.
  - La preuve 1 devient un contrôle de la CI sur les deux APK de debug, à chaque commit. Chaque tâche y interdit ses propres adresses, sous leur nom d'hôte complet, car `r2.dev` seul figure dans la liste des suffixes publics d'OkHttp.
- `docs/doni/perimetre.md` : l'écran `feature:exchangerates` reste, car on y saisit ses propres taux ; seul l'appel à `open.er-api.com` part.
- `docs/doni/decisions.md` : D62, le schéma de la base reste celui de l'amont ; une fonction retirée laisse ses tables déclarées, sans migration.

## Note - 2026-12-07 - T01 terminée

Branche `doc-t01-statut`, documentation seule : la version ne change pas. Dans `docs/doni/taches.md`, T01 passe à « fait » et reçoit son bilan mesuré : la demande de fusion #1, le commit de fusion `cd8fd8c8` entièrement vert et taggé `v1.0.0`, les preuves de fin obtenues, et deux réserves écrites telles quelles. Le commit d'amorçage n'a pas eu une CI entièrement verte (graphe des dépendances désactivé, puis activé ; Coverage coupé à 20 minutes, corrigé par `b499671d`). Detekt échoue en silence sur le code hérité de l'amont, ce que T07 doit traiter.

## [1.0.0] - 2026-12-07

T01, importer PennyWise comme base du dépôt. La version 1.0.0 réunit les trois notes plus bas (l'amorçage de la CI sur `main`, puis, sur `t01-import-pennywise-tests`, la mémoire des tests sous Kover et les tests en attente) et ce commit de `t01-import-pennywise`.

### Base

- Le dépôt part de PennyWise AI v2.28.0, avec son historique, pour pouvoir en fusionner les corrections (D44). La remote `upstream` range les tags de l'amont sous `upstream/` : ses 83 tags (mesuré le 07/12/2026, aucun en `v1.*`) ne se mêlent jamais à ceux de Doni.

### Contrôles de Doni

- `check-version.sh` refuse un build dont `doniVersion` diffère de la version la plus récente de ce journal. Ses tests, écrits d'abord et mis en attente sur `t01-import-pennywise-tests`, sont activés avec lui : `test-checks.sh` compte désormais 14 cas.

### Version

- La version repart à 1.0.0 (D57). `doniVersion`, dans `app/build.gradle.kts`, est la seule à écrire ; `versionCode` s'en déduit (1.0.0 donne 1000000) et croît donc avec la version : Android refuse d'installer un `versionCode` plus bas par-dessus un plus haut, et Google Play refuse un `versionCode` déjà utilisé (lu le 07/12/2026 : <https://developer.android.com/studio/publish/versioning>). Repartir de 1.0.0 après la 2.28.0 de l'amont est sans effet sur l'appli : `MainViewModel` compare la version vue en dernier par simple égalité, jamais par ordre (lu dans le code le 07/12/2026).
- La chaîne de publication de PennyWise est retirée, car elle fixait la version elle-même : `scripts/release.sh`, `scripts/release-notes/`, `scripts/upload-play.sh`, `scripts/test-release-guard.sh` (et le job `Release Guard Test` de `test.yml`), `docs/RELEASE.md`. Le `.gitignore` garde le refus de la clé Google Play. La publication de Doni viendra avec T23.

### Documents

- `CONTRIBUTING.md` remplace celui de l'amont : obligations du fork, règles R1 à R7, données de test, marche à suivre (fiche des quatre questions, code, deux branches par tâche avec les tests d'abord, version et journal, CI entièrement verte à chaque commit, fusion par commit de fusion), synchronisation avec l'amont.
- `docs/doni/` : périmètre, tâches (avec branches et incréments), décisions D43 à D61.
- `AGENTS.md` : préambule Doni, et la Hard Constraint 5 remplacée par la règle de version de Doni. `init.sh` et `docs/performance.md` ne citent plus les scripts retirés.
- `README.md` : mention de modification datée en tête (AGPL § 5) ; le reste garde le texte de PennyWise jusqu'à T06.

## Note - 2026-12-07 - T01, tests en attente

Branche `t01-import-pennywise-tests`. Les tests de `check-version.sh` sont écrits avant le script : `test-checks.sh` vérifiera qu'il passe quand `app/build.gradle.kts` et ce journal donnent la même version, et qu'il échoue quand le build est en avance, quand il correspond à une version plus ancienne, quand `doniVersion` manque ou quand le journal n'a aucune version. Leur appel est en attente ; le commit de la tâche T01 l'active avec le script et la version 1.0.0.

## Note - 2026-12-07 - T01, mémoire des tests sous Kover

Branche `t01-import-pennywise-tests`. Sur le commit d'amorçage, le job `Coverage (advisory)` de `quality-advisory.yml` a été annulé à sa limite de 20 minutes : sous l'instrumentation Kover, les tests unitaires de `:app` ont produit 78 `OutOfMemoryError`, alors que les mêmes tests passent sans Kover en 8 minutes dans `App Unit Tests` (mesuré le 07/12/2026). L'amont a le même défaut : ses trois dernières exécutions de ce job sur `main` ont été annulées après 20 minutes (mesuré le 07/12/2026). Avec `-Pcoverage` seulement, la JVM des tests de `:app` reçoit désormais 2 Go de mémoire ; les autres constructions ne changent pas.

## Note - 2026-12-07 - T01, amorçage de la CI de Doni

Premier commit de Doni, sur PennyWise v2.28.0 (commit `6b3a1d0`). Il est poussé directement sur `main`, avant que la branche soit protégée : c'est l'unique exception à la demande de fusion, choisie le 07/12/2026, pour que le premier commit de Doni soit vérifié par la CI de Doni, et non par les workflows de l'amont.

- **CI à chaque commit.** `test.yml`, `quality-advisory.yml` et `database-upgrade-test.yml` se déclenchent sur chaque push de chaque branche et sur chaque pull request, sans filtre de chemins ; `dependency-review.yml` sur chaque pull request. Les blocs `concurrency` à `cancel-in-progress: true` sont retirés : une exécution n'en annule plus une autre, donc chaque commit reçoit son propre verdict. `Format Check` tourne aussi sur les push.
- **Workflows retirés.** `ios-tests.yml` attendait le runner `xcode-27`, que ce dépôt n'a pas (0 runner, mesuré le 07/12/2026) : il serait resté en attente. `crowdin.yml` exigeait des secrets Crowdin absents. L'appli iOS (T04) et la configuration Crowdin (T06) sont retirées par leurs tâches.
- **Contrôles de Doni** (`.github/workflows/doni.yml`, `scripts/doni/`) : `check-changelog.sh` refuse un commit qui ne met pas à jour ce journal ; `check-pending-tests.sh` refuse tout test « en attente » hors d'une branche `-tests` ; `test-checks.sh` montre que chaque contrôle passe sur une bonne entrée et échoue sur une mauvaise.
