# Journal des modifications

Chaque commit de Doni écrit ici sa note avant d'être commité.

## Note - 2026-12-07 - T01, tests en attente

Branche `t01-import-pennywise-tests`. Les tests de `check-version.sh` sont écrits avant le script : `test-checks.sh` vérifiera qu'il passe quand `app/build.gradle.kts` et ce journal donnent la même version, et qu'il échoue quand le build est en avance, quand il correspond à une version plus ancienne, quand `doniVersion` manque ou quand le journal n'a aucune version. Leur appel est en attente ; le commit de la tâche T01 l'active avec le script et la version 1.0.0.

## Note - 2026-12-07 - T01, mémoire des tests sous Kover

Branche `t01-import-pennywise-tests`. Sur le commit d'amorçage, le job `Coverage (advisory)` de `quality-advisory.yml` a été annulé à sa limite de 20 minutes : sous l'instrumentation Kover, les tests unitaires de `:app` ont produit 78 `OutOfMemoryError`, alors que les mêmes tests passent sans Kover en 8 minutes dans `App Unit Tests` (mesuré le 07/12/2026). L'amont a le même défaut : ses trois dernières exécutions de ce job sur `main` ont été annulées après 20 minutes (mesuré le 07/12/2026). Avec `-Pcoverage` seulement, la JVM des tests de `:app` reçoit désormais 2 Go de mémoire ; les autres constructions ne changent pas.

## Note - 2026-12-07 - T01, amorçage de la CI de Doni

Premier commit de Doni, sur PennyWise v2.28.0 (commit `6b3a1d0`). Il est poussé directement sur `main`, avant que la branche soit protégée : c'est l'unique exception à la demande de fusion, choisie le 07/12/2026, pour que le premier commit de Doni soit vérifié par la CI de Doni, et non par les workflows de l'amont.

- **CI à chaque commit.** `test.yml`, `quality-advisory.yml` et `database-upgrade-test.yml` se déclenchent sur chaque push de chaque branche et sur chaque pull request, sans filtre de chemins ; `dependency-review.yml` sur chaque pull request. Les blocs `concurrency` à `cancel-in-progress: true` sont retirés : une exécution n'en annule plus une autre, donc chaque commit reçoit son propre verdict. `Format Check` tourne aussi sur les push.
- **Workflows retirés.** `ios-tests.yml` attendait le runner `xcode-27`, que ce dépôt n'a pas (0 runner, mesuré le 07/12/2026) : il serait resté en attente. `crowdin.yml` exigeait des secrets Crowdin absents. L'appli iOS (T04) et la configuration Crowdin (T06) sont retirées par leurs tâches.
- **Contrôles de Doni** (`.github/workflows/doni.yml`, `scripts/doni/`) : `check-changelog.sh` refuse un commit qui ne met pas à jour ce journal ; `check-pending-tests.sh` refuse tout test « en attente » hors d'une branche `-tests` ; `test-checks.sh` montre que chaque contrôle passe sur une bonne entrée et échoue sur une mauvaise.
