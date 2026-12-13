# Journal des modifications

Chaque commit de Doni écrit ici son entrée avant d'être commité, et son message la reprend. Les entrées les plus récentes sont en haut.

- `## [x.y.z] - AAAA-MM-JJ` : le commit change la version, la même que `doniVersion` dans `app/build.gradle.kts`. Une fonctionnalité ou une modification importante ajoute +0.1.0, une modification mineure du code ou des scripts +0.0.1.
- `## Note - AAAA-MM-JJ - sujet` : le commit ne change pas la version (documentation, commentaires…). La note détaille ce qui change et pourquoi.

Règles complètes : [CONTRIBUTING.md](CONTRIBUTING.md#la-version-et-le-journal). La CI vérifie que chaque commit touche ce fichier et que la version la plus récente ici est celle du build.

## [1.2.0] - 2026-12-11

T03 retire l'offre Pro ([#10](https://github.com/auceps-dev-team/Doni/issues/10)) : Doni est gratuit pour tous, sans quota. Elle est menée en briques, qui entrent chacune dans `t03-offre-pro` par une demande de fusion. La version monte une seule fois pour toute la tâche, ici, dans son premier commit de code : retirer l'offre Pro est une modification importante (+0.1.0). Chaque brique ajoute ses entrées sous son propre titre `### <brique>`, à la suite des titres déjà là, dans l'ordre où les briques fusionnent.

### quotas

Branche `t03-offre-pro-quotas`. Elle retire trois contrôles de l'inventaire de #10. Chacun refusait une création une fois le quota gratuit atteint, et ouvrait à la place la feuille de mise à niveau (`UpgradeSheet`).

- **Contrôle 1, les règles, limitées à trois.**
  - `RulesViewModel` n'injecte plus `EntitlementGate`. `isProEntitled` et `canCreateMoreRules` partent.
  - L'import ajoute toutes les règles dont le nom n'existe pas encore, au lieu de s'arrêter au quota.
  - L'écran des règles crée et duplique une règle sans condition.
  - Le pluriel `rules_import_blocked_by_limit`, qui annonçait les règles refusées par le quota, part des 14 langues.
- **Contrôle 4, les modèles récurrents, limités à un.** `RecurringTransactionsViewModel` n'injecte plus `EntitlementGate`. `isProEntitled` et `canAddMore` partent, et le bouton d'ajout ouvre toujours l'éditeur.
- **Contrôle 5, les objectifs, limités à un objectif actif.**
  - `GoalRules.canCreateGoal` et `GoalRepository.canCreateGoal` partent.
  - `GoalsViewModel` et `GoalDetailViewModel` n'injectent plus `EntitlementGate`. `requestCreate` part : « Nouvel objectif » ouvre directement la création.
  - `createOnOpenOnce` ne garde que son rôle propre : ne lancer la création qu'une fois quand le « + » du widget ouvre les budgets.
  - `repeatForNextYear` n'a plus de voie refusée.
- **Les tests.**
  - Les trois tests en attente s'activent, et perdent leur simulation du Pro : `QuotasWithoutProTest`, `RulesImportWithoutProTest` et `GoalCreationWithoutProTest`. Ce dernier garde un objectif actif dans le dépôt simulé : un plafond remis sur le nombre d'objectifs le ferait échouer.
  - `GoalRulesTest.freeTierAllowsOneActiveGoal_proIsUnlimited` et `GoalRepositoryTest.canCreateGoalCountsOnlyActiveGoals` partent avec la fonction qu'ils testaient.
  - `GoalMomentsViewModelTest` suit le constructeur de `GoalDetailViewModel`.
  - Un second commit corrige deux défauts que le premier avait laissés dans ses tests, sans changer la version, puisque 1.2.0 n'est pas encore fusionnée :
    - `RulesImportWithoutProTest` attendait les règles importées dans l'ordre où le test les écrit. Or le fichier les range par date de création, puis par identifiant (`RuleSharing.kt:83`). Les deux règles du test sont créées dans la même milliseconde, et se départagent donc par leur identifiant, tiré au hasard. La CI de `1eb534fc` a ainsi reçu `[Shop E, Shop D]`, et le test a échoué (mesuré le 11/12/2026). Il compare désormais les noms triés, puisqu'il affirme que toutes les règles nouvelles entrent, quel que soit leur ordre.
    - `GoalRepositoryTest` perd son import de `flowOf`, que seul le test retiré utilisait. ktlint ne signale pas un import inutilisé. Un script qui cherche chaque import dans le reste de son fichier l'a trouvé (mesuré le 11/12/2026).
- **Laissé aux briques suivantes, comme le prévoit le découpage de #10.**
  - `FreeTierLimits.kt` garde `MAX_RULES`, `MAX_RECURRING_TEMPLATES` et `MAX_ACTIVE_GOALS`. Plus rien ne les lit, mais le fichier est réservé à la brique `traces`, qui le retire.
  - `UpgradeSheet` sert encore aux contrôles des autres briques.
  - `app/lint-baseline.xml` garde quatre entrées `MissingQuantity` du pluriel retiré, qui ne correspondent plus à rien. Lint n'échoue que sur une erreur absente de la baseline ([AGENTS.md](AGENTS.md#verification--definition-of-done)). La brique `facturation` rafraîchit la baseline.

### fichiers

#### Tests en attente (`t03-offre-pro-fichiers-tests`, `19dc4c50`)

Branche `t03-offre-pro-fichiers-tests` ([#10](https://github.com/auceps-dev-team/Doni/issues/10)). Les tests de la brique `fichiers` sont écrits avant le code et mis en attente sous `@Ignore("en attente : T03")` jusqu'au commit qui retire les contrôles.

- **Import de relevé limité à un par mois** (contrôle 2). `StatementImportWithoutProTest` : sans Pro et après un import déjà effectué dans le mois, un second import reste permis dans le même mois.
- **Export CSV limité à 100 lignes** (contrôle 3). `CsvExportWithoutProTest` : `ExportTransactionsDialog` ne lit ni `isProEntitled` ni `FreeTierLimits`.
- **Rapport PDF des bilans** (contrôle 8). `PeriodReviewViewModelTest` (`without Pro the report is written`) : sans Pro, `exportPdf` écrit le rapport.
- **Sauvegarde programmée** (contrôle 10). `ScheduledBackupWithoutProTest` : `SettingsPrivacyDataPages` ne lit plus `isProEntitled`.
- **Ensemble de la brique et rappel de pourboire F-Droid, dans le code source.** `FilesWithoutProTest` : aucun fichier de la brique (`presentation/statement/`, `ExportTransactionsDialog`, `ExportViewModel`, `presentation/review/`, `SettingsPrivacyDataPages`) ne lit `EntitlementGate`, `ProEntitlement`, `FreeTierLimits`, `UpgradeSheet`, `isPro`, `isProEntitled`, `BillingPreferences`, `markStatementImported`, `claimSupportNudge`, `SupportDevelopmentDialog` ni `SupportNudgeCard`.

#### Retrait des contrôles et activation des tests (`t03-offre-pro-fichiers`, `68a98305`)

Branche `t03-offre-pro-fichiers`. Elle retire quatre contrôles Pro de l'inventaire de #10 et le rappel de pourboire F-Droid des écrans d'import de relevé et d'export CSV.

- **Contrôle 2, un import de relevé par mois.**
  - `ImportStatementViewModel` n'injecte plus `EntitlementGate` ni `BillingPreferences` : `canImportThisMonth` part, ainsi que l'appel à `preferences.markStatementImported`.
  - `ImportStatementScreen` ouvre directement le sélecteur de PDF ou de tableur, sans feuille `UpgradeSheet`.
- **Contrôle 3, 100 lignes de CSV.**
  - `ExportViewModel` n'injecte plus `EntitlementGate` : `isProEntitled` part.
  - `ExportTransactionsDialog` exporte toutes les transactions sélectionnées sans troncature ni lien vers `UpgradeSheet`.
  - Les trois textes qui annonçaient la limite (`txn_export_free_limit_notice`, `txn_export_unlock_all`, `txn_export_action_export_first`) partent des 14 langues.
- **Contrôle 8, rapport PDF des bilans.**
  - `PeriodReviewViewModel` n'injecte plus `EntitlementGate` : `isProEntitled` part. `exportPdf` garde la condition `AmountPrivacy.hidden`.
  - `PeriodReviewScreen` lance directement l'export PDF quand les montants sont visibles, sans `UpgradeSheet`.
- **Contrôle 10, sauvegarde programmée.**
  - `SettingsPrivacyDataPages` ne lit plus `settingsViewModel.isProEntitled` : la bascule active et désactive toujours la sauvegarde programmée, la ligne de chiffrement reste toujours visible, et `UpgradeSheet` part.
  - Le sous-titre `settings_folder_backup_subtitle_pro` part des 14 langues.
- **Rappel de pourboire de l'import et de l'export (F-Droid).**
  - `ImportStatementViewModel` (`_showSupportNudge`, `showSupportNudge`, `dismissSupportNudge` et l'appel à `claimSupportNudge`) et `ImportStatementScreen` (`SupportNudgeCard`, `SupportDevelopmentDialog`) n'affichent plus la proposition de pourboire.
  - `ExportViewModel` (`claimSupportNudge`, `BillingPreferences`) et `ExportTransactionsDialog` (`SupportNudgeCard`, `SupportDevelopmentDialog`) cessent également de la proposer.
- **Imports déjà inutilisés retirés dans les fichiers touchés.** Retrait de quatre imports déjà inutilisés avant cette brique : `Spacing`, `CurrencyFormatter` et `DateTimeFormatter` dans `ExportTransactionsDialog.kt`, et `UiText` dans `SettingsPrivacyDataPages.kt`.
- **Les tests.**
  - Les cinq suites en attente s'activent : `CsvExportWithoutProTest`, `ScheduledBackupWithoutProTest`, `FilesWithoutProTest`, `PeriodReviewViewModelTest` (`without Pro the report is written`) et `StatementImportWithoutProTest`.
  - `StatementImportWithoutProTest` est réécrit sans `canImportThisMonth` : il enchaîne deux imports complets sur `ImportStatementViewModel` et vérifie deux appels à `commit`.
  - `PeriodReviewViewModelTest` perd le test amont `without Pro no report is written`, son assistant `gate(pro)` et le paramètre `pro` de `withExportReady` ; `no report is written while the app hides amounts` reste inchangé.
- **Laissé aux briques suivantes, comme le prévoit le découpage de #10.**
  - `FreeTierLimits.MAX_CSV_EXPORT_ROWS_PER_MONTH` : le fichier `FreeTierLimits.kt` est réservé à `traces`.
  - `UpgradeSheet`, `SupportDevelopmentDialog`, `SupportNudgeCard` et `upgrade_feature_pdf_reports` sont réservés à `traces`.
  - `BillingPreferences.lastStatementImportAt`, `markStatementImported`, `claimSupportNudge` et leurs préférences restent en place pour `facturation`.
  - `SettingsViewModel.isProEntitled` reste lu par le fichier réservé `SettingsScreen.kt:115` (briques `traces` / `facturation`).
  - `app/lint-baseline.xml` garde l'entrée `PluralsCandidate` de `txn_export_free_limit_notice` jusqu'au rafraîchissement de la baseline en `facturation`.

#### Correction du journal

Un commit de documentation seul rétablit ci-dessus l'entrée des tests en attente de `19dc4c50` (que `68a98305` avait remplacée au lieu de la conserver avant sa propre entrée) et mentionne le retrait des quatre imports déjà inutilisés avant la brique (`Spacing`, `CurrencyFormatter`, `DateTimeFormatter` et `UiText`). La version reste `1.2.0`.

### comptes

Branche `t03-offre-pro-comptes`. Elle retire trois contrôles de l'inventaire de #10, et le rappel de pourboire qui suivait une fusion de comptes dans la variante F-Droid. Chaque contrôle refusait une action sans Pro, et ouvrait à la place la feuille de mise à niveau (`UpgradeSheet`).

- **Contrôle 6, la fusion de comptes.**
  - `ManageAccountsViewModel` n'injecte plus `EntitlementGate`. `isProEntitled` part, et `mergeAccounts` fusionne sans condition.
  - Le bouton de fusion de l'écran des comptes ouvre toujours la feuille de fusion.
- **Le rappel de pourboire des comptes.**
  - Après une fusion, la variante F-Droid proposait un pourboire. `ManageAccountsViewModel` n'appelle plus `claimSupportNudge`, et `showSupportNudge` et `dismissSupportNudge` partent.
  - L'écran des comptes perd la carte `SupportNudgeCard`, et le dialogue `SupportDevelopmentDialog` qu'elle ouvrait.
- **Contrôle 7, les voyages.**
  - `TransactionGroupsViewModel` et `TransactionGroupDetailViewModel` n'injectent plus `EntitlementGate`.
  - La création d'un voyage n'a plus de condition.
  - La modification d'un groupe n'appelle plus `tripEditNeedsPro` : un groupe devient un voyage, et un voyage change de dates, sans condition. L'état `upgradeRequested` et `dismissUpgrade()` partent.
  - `TripFields` perd ses paramètres `isPro`, `alreadyTrip` et `onNeedUpgrade` : l'interrupteur du voyage bascule toujours. Les deux dialogues qui l'appellent perdent ces paramètres eux aussi.
  - Le commentaire de l'export d'un groupe disait que l'export suivait la limite gratuite du CSV. Cette limite revient à la brique `fichiers` (contrôle 3) : le commentaire dit désormais seulement que l'export reprend celui des opérations.
- **Contrôle 9, les analyses par étiquette et par jour.**
  - `AnalyticsGroupBy` perd sa propriété `isPro` et sa fonction `allowedFor`.
  - `AnalyticsViewModel` n'injecte plus `EntitlementGate` : le regroupement enregistré s'affiche tel quel, et chaque choix s'enregistre.
  - L'écran des analyses perd la feuille de mise à niveau, et le cadenas qui marquait les regroupements Pro dans le menu.
  - Le texte `analytics_group_by_pro`, qui décrivait ce cadenas, part des deux langues qui le portaient (`values` et `values-ar-rSA`).
- **Les tests.**
  - Les neuf tests en attente s'activent, et les tests de ViewModel perdent leur simulation du Pro.
  - `AnalyticsGroupingTest.pro groupings fall back to category without pro` part avec `allowedFor`, comme la ligne du test de `fromSaved` qui simulait un Pro expiré.
  - `MarkAllViewModelTest` suit le constructeur de `TransactionGroupDetailViewModel`.
- **Mesuré en local**, sous Windows avec le SDK Android :
  - le 11/12/2026, avec `:app:testStandardDebugUnitTest`, les neuf tests de la brique passent. Passent aussi `MarkAllViewModelTest`, `AnalyticsGroupingTest`, `TripsTest`, et tous les tests d'architecture, dont `QuotasWithoutProTest` ;
  - le même jour, `spotlessCheck` et la compilation de la variante F-Droid (`:app:compileFdroidDebugKotlin`) passent ;
  - `git grep`, dans tous les dossiers de sources : plus aucun appelant de ce que la brique retire. Les rappels de pourboire qui restent sont ceux de l'import de relevé et de l'export, qui reviennent à la brique `fichiers` ;
  - le 12/12/2026, Android Lint (`:app:lintStandardDebug`) passe, sans erreur absente de la baseline.
- **Laissé aux briques suivantes, ou signalé.**
  - `tripEditNeedsPro` (`data/trip/Trips.kt:147`) n'a plus d'appelant dans l'appli. Seul son test `TripsTest.freeUsersCannotMoveTripDatesButCanRenameOrSwitchOff` l'appelle encore. `data/trip/` n'est ni dans la liste de la brique, ni dans la liste réservée. La question est posée dans [#10](https://github.com/auceps-dev-team/Doni/issues/10#issuecomment-7637866290) : la fonction reste en place jusqu'à la réponse.
  - `UpgradeSheet`, `SupportNudgeCard` et `SupportDevelopmentDialog` servent encore ailleurs, et la préférence lue par `claimSupportNudge` est dans `data/preferences/`, réservé. Ils reviennent à la brique `traces` et à la brique `facturation`.
  - `app/lint-baseline.xml` garde l'entrée `MissingTranslation` d'`analytics_group_by_pro`, qui ne correspond plus à rien. Lint n'échoue que sur une erreur absente de la baseline ([AGENTS.md](AGENTS.md#verification--definition-of-done)). La brique `facturation` rafraîchit la baseline.
  - Trois imports étaient déjà inutilisés avant cette brique, sans rapport avec le Pro : `isTrip` dans `TransactionGroupDetailViewModel`, `clip` dans `TransactionGroupDetailScreen` et `BigDecimal` dans `TransactionGroupsScreen`. Ils sont signalés ici et laissés tels quels.

**Les tests, écrits d'abord** sur la branche `t03-offre-pro-comptes-tests` (`ad820270`). Les tests de la brique `comptes` sont écrits avant le code : un par contrôle Pro qu'elle retire, et un pour le rappel de pourboire des comptes. Chacun reste en attente (`@Ignore("en attente : T03")`) jusqu'au commit qui retire son contrôle.

- **Contrôle 6, la fusion de comptes.** `AccountMergeWithoutProTest`, repris de `fb2648bc` : sans Pro, `ManageAccountsViewModel.mergeAccounts` déplace les opérations d'un compte vers l'autre. Aujourd'hui, la fonction s'arrête avant.
- **Contrôle 7, les voyages.** `TripsWithoutProTest`, repris de `fb2648bc` et complété. Sans Pro, on peut :
  - créer un voyage (`TransactionGroupsViewModel`) ;
  - faire d'un groupe un voyage (`TransactionGroupDetailViewModel`) ;
  - déplacer les dates d'un voyage (`TransactionGroupDetailViewModel`).

  Aujourd'hui, la création s'arrête, et les deux modifications ouvrent la feuille de mise à niveau au lieu d'enregistrer.
- **Contrôle 9, les analyses par étiquette et par jour.** `AnalyticsWithoutProTest` : sans Pro, un regroupement par étiquette déjà enregistré s'affiche tel quel, et le choix du jour de la semaine s'enregistre. Aujourd'hui, le premier s'affiche par catégorie, et le second est ignoré. Ce test remplace celui que `fb2648bc` ajoutait à `AnalyticsGroupingTest`. Celui-là appelait `allowedFor`, qui part avec le contrôle. Celui-ci passe par `AnalyticsViewModel`, et survit donc au retrait.
- **Les trois contrôles et le rappel de pourboire, dans le code source.** `ComptesWithoutProTest`, sur le modèle de `QuotasWithoutProTest`, a quatre tests :
  - aucun fichier des comptes, des groupes ni des analyses ne lit le Pro ou la feuille de mise à niveau ;
  - aucun ne lit non plus les noms qui ne servaient qu'aux contrôles : `onNeedUpgrade`, `upgradeRequested`, `dismissUpgrade`, `tripEditNeedsPro` et `allowedFor` ;
  - les comptes ne proposent plus de pourboire après une fusion.

  Il lit le code source pour deux raisons. D'abord, les tests de l'appli ne pilotent pas les écrans, où vivent le bouton de fusion, l'interrupteur du voyage et le cadenas des analyses. Ensuite, le rappel de pourboire n'existe que dans la variante F-Droid (`BuildConfig.IS_FDROID_BUILD`), alors que la CI ne lance que les tests de la variante standard (`.github/workflows/test.yml:139`).
- **Mesuré le 11/12/2026 sur `81b1775f`**, sous Windows, avec `:app:testStandardDebugUnitTest` :
  - sans `@Ignore`, les neuf tests échouent, chacun sur son assertion et sans erreur de mise en place ;
  - les tests du code source ne relèvent que des noms des trois contrôles et du rappel de pourboire, dans les fichiers de la brique ;
  - avec un `EntitlementGate` qui répond « Pro », les cinq tests de ViewModel passent : seul le contrôle les arrête.

Ce qu'un test simule est la situation d'aujourd'hui : pas de Pro. Le commit qui retire le contrôle retire aussi cette simulation.

**La suite de la question sur `tripEditNeedsPro`**, sur la branche `t03-offre-pro-comptes`, après `9300ac4a`. Le 12/12/2026, le mainteneur a choisi l'option 1 ([réponse dans #10](https://github.com/auceps-dev-team/Doni/issues/10#issuecomment-7640874148)) : la brique retire la fonction et son test, pour ne rien laisser de mort. Pour ce seul retrait, `data/trip/Trips.kt` et `TripsTest.kt` entrent dans le périmètre de `comptes`.

- `tripEditNeedsPro` et son commentaire quittent `data/trip/Trips.kt`. Le reste de `data/trip/` ne change pas : il sert les voyages de tout le monde.
- `TripsTest.freeUsersCannotMoveTripDatesButCanRenameOrSwitchOff`, le seul appelant qui restait, part avec elle.
- Le commit ne passe pas par la branche de tests, puisqu'il n'ajoute rien à tester. La compilation montre qu'il ne reste aucun appelant.
- **Mesuré le 12/12/2026, en local** :
  - hors de ce journal, `tripEditNeedsPro` ne reste que dans le `PRO_MARKER` de `ComptesWithoutProTest`. Ce garde ne lit que `presentation.accounts`, `presentation.groups` et `presentation.analytics` : il refuserait un nouvel appel depuis les écrans de la brique, mais pas le retour de la fonction dans `data/trip/`, où elle vivait ;
  - `assertFalse` et `assertTrue` restent utilisés neuf fois chacun dans `TripsTest`, et `LocalDateTime` sur huit lignes de `Trips.kt` hors de son import, soit onze occurrences : aucun import ne devient inutile ;
  - `spotlessCheck` et `:app:compileFdroidDebugKotlin` passent. Avec `:app:testStandardDebugUnitTest`, passent `TripsTest` (16 tests, un de moins), `TripsWithoutProTest`, `ComptesWithoutProTest` et `MarkAllViewModelTest`.

**Correction du journal**, demandée par la coordination le 12/12/2026 ([relecture de `956d4629`](https://github.com/auceps-dev-team/Doni/pull/14#issuecomment-7641792226)). Un commit de documentation seul précise deux phrases de l'entrée ci-dessus :
- la portée du garde : `ComptesWithoutProTest` ne lit que les trois paquets `presentation` de la brique, et ne voit donc pas `data/trip/` ;
- le décompte de `LocalDateTime` dans `Trips.kt` : huit lignes et onze occurrences hors de l'import, là où l'entrée disait « huit fois ».

Le message de `956d4629` garde l'ancienne phrase sur le garde, puisqu'on ne réécrit pas l'historique : c'est ce journal qui fait foi. La version reste `1.2.0`.

### traces

**Les tests, écrits d'abord** sur la branche `t03-offre-pro-traces-tests` ([consignes de la phase 2](https://github.com/auceps-dev-team/Doni/issues/10#issuecomment-7651778803)). La brique `traces` retire ce que les contrôles Pro laissaient derrière eux : la feuille de mise à niveau et son dialogue de clé de licence, la rangée du haut des réglages, la carte Pro de l'accueil, l'anneau de l'avatar, le dialogue et l'option de pourboire, et `FreeTierLimits`. `fb2648bc` n'avait aucun test pour elle : ses dix tests visaient les contrôles. Les deux classes de tests sont écrites avant le code. Leurs cinq tests restent en attente (`@Ignore("en attente : T03")`) jusqu'au commit qui retire les traces.

- **Les écrans et les composants, dans le code source.** `TracesWithoutProTest`, sur le modèle de `ComptesWithoutProTest`, a trois tests :
  - aucun fichier du paquet `presentation` ne contient, en mot entier, l'un de ces douze noms : `EntitlementGate`, `isProEntitled`, `FreeTierLimits`, `UpgradeSheet`, `UpgradeViewModel`, `LicenseKeyDialog`, `ProHomeCard`, `showProHomeCard`, `markProHomeCardHandled`, `SupportDevelopmentDialog`, `SupportNudgeCard` et `SupportWebOption` ;
  - aucun fichier du paquet `ui` non plus ;
  - le paquet `presentation.paywall` n'existe plus.

  Sa portée : il lit les paquets `presentation` et `ui` du module `app`, dans `src/main`, `src/standard` et `src/fdroid` (mesuré, voir plus bas). Les deux autres sources de l'appli, `src/debug` et `src/benchmarkSeed`, n'ont aucun fichier dans ces paquets : leurs onze fichiers sont dans `debug` et `benchmark` (lu le 12/12/2026). Il échoue si l'un des deux paquets ne contient aucun fichier. Il ne lit ni les autres paquets de l'appli (`core.entitlement`, `billing`, `data`), ni les autres modules : les couleurs `yellow_*` de `core/designsystem` lui échappent.
- **Les textes et l'option de pourboire, dans les fichiers.** `TracesResourcesWithoutProTest`, sur le modèle de `StringPlaceholderParityTest`, retrouve la racine du dépôt par `settings.gradle.kts`. Il a deux tests :
  - aucun fichier XML des dossiers `values*` de `app/src/*/res` ne définit de texte (`string`, `plurals` ou `string-array`) dont le nom commence par `upgrade_`, `pro_`, `support_` ou `settings_pro_`. Le test échoue s'il ne trouve pas `app/src/main/res`, ou s'il ne lit aucun texte ;
  - aucun fichier `SupportWebOption.kt` ne reste sous `app/src/standard` ni sous `app/src/fdroid`. Le test échoue si l'un de ces deux dossiers manque.

  Sa portée : le module `app` seulement. Mesuré à `b96e03a0`, aucun autre module ne définit de texte avec ces préfixes. Il couvre la variante F-Droid sans dépendre de Konsist, qui ne lit pas les ressources, ni de la CI, qui ne lance que les tests de la variante standard (`.github/workflows/test.yml:139`).
- **Mesuré le 12/12/2026 sur `b96e03a0`**, sous Windows, avec `:app:testStandardDebugUnitTest` :
  - sans `@Ignore`, les cinq tests échouent, chacun sur son assertion finale (`AssertionError`), et aucun sur un garde ;
  - `screens read no Pro trace` relève 43 occurrences dans 8 fichiers, tous de la brique : `HomeScreen` (12), `HomeViewModel` (6), `SettingsScreen` (8), `SettingsViewModel` (4), et les quatre fichiers de `presentation/paywall/` (13 en tout) ;
  - `components read no Pro trace` relève 10 occurrences dans 6 fichiers : `GreetingCard` (2), `PaydaySuggestionCard` (1, dans son commentaire), `ProHomeCard` (2), `SupportDevelopment` (3), et `SupportWebOption` dans `src/standard` et dans `src/fdroid` (1 chacun). Konsist lit donc les deux variantes, ce que les consignes laissaient ouvert ;
  - `the paywall package is gone` relève les quatre fichiers de `presentation/paywall/` ;
  - `no resource defines a Pro text` relève 752 définitions de 61 clés distinctes (39 `upgrade_`, 14 `support_`, 4 `pro_` et 4 `settings_pro_`). 749 sont dans `app/src/main/res`, dans 14 dossiers `values*` et 6 fichiers dont `strings_rules.xml`, et 3 dans `app/src/fdroid/res`. Ce sont les 61 clés que trouve aussi un `git grep` ;
  - `no variant keeps a tip option` relève les deux `SupportWebOption.kt`.
- **Relevé le 12/12/2026 à `b96e03a0`**, avec `git grep` sur tout le dépôt : ces 61 clés ne sont lues que par sept fichiers, tous de la brique (`UpgradeSheet`, `UpgradeViewModel`, `LicenseKeyDialog`, `SettingsScreen`, `ProHomeCard`, `SupportDevelopment` et le `SupportWebOption` de `src/fdroid`). Aucun test ne les lit.

La version reste `1.2.0`.

**Le retrait des traces**, sur la branche `t03-offre-pro-traces`, après `1f617381`. La brique retire ce que les contrôles Pro laissaient à l'écran, et active ses cinq tests. La version reste `1.2.0`.

- **La feuille de mise à niveau et la clé de licence.** Le paquet `presentation/paywall/` part en entier : `UpgradeSheet`, `UpgradeViewModel`, `UpgradeUiState` et `LicenseKeyDialog`.
- **La rangée du haut des réglages.** `SettingsScreen` perd l'entrée qui ouvrait la feuille Pro dans la variante Play, et le dialogue « Soutenir le développement » dans la variante F-Droid. Partent avec elle :
  - `isProEntitled`, `showUpgradeSheet`, `showSupportDialog` et `isFdroidBuild` ;
  - les deux feuilles et leurs deux imports ;
  - le paramètre `accent` de `SettingsNavItem`, que seules ces deux rangées passaient ;
  - le paramètre `settingsViewModel` de `SettingsScreen`, qui ne servait qu'à lire `isProEntitled`. Son seul appelant, `MainScreen`, ne le passait pas. Le hub ne construit donc plus `SettingsViewModel`, qui n'a pas de bloc `init`, et chaque page des réglages construit toujours le sien.

  `SettingsViewModel` n'injecte plus `EntitlementGate`, et `isProEntitled` part.
- **La carte Pro de l'accueil.**
  - `ui/components/ProHomeCard.kt` part.
  - `HomeScreen` perd la carte, `showProHomeCard`, `isProEntitled`, `showUpgradeSheet` et la feuille. Trois commentaires qui renvoyaient à la carte ou à la clé de licence sont réécrits : l'emplacement des cartes ponctuelles, la carte du jour de paie et la liste des fenêtres ouvertes.
  - `HomeViewModel` perd `showProHomeCard`, `markProHomeCardHandled`, `shouldShowProHomeCard` et ses deux constantes, `installedAtMillis`, `isProEntitled` et l'injection d'`EntitlementGate`. `context` et `_reviewPrompt` restent : ils servent ailleurs.
  - `ProHomeCardEligibilityTest`, qui testait la règle retirée, part avec elle.
- **L'anneau de l'avatar**, sur décision du mainteneur du 12/12/2026. `GreetingCard` perd son paramètre `isProEntitled`, la couleur et le tracé de l'anneau, et les sept imports qui ne servaient qu'à eux. Son commentaire est réécrit. L'avatar garde sa forme de cookie, sans aucun anneau.
- **Le pourboire.** `ui/components/SupportDevelopment.kt` part : le dialogue, et `SupportNudgeCard`. Partent aussi `SupportWebOption.kt` dans les deux variantes, et `app/src/fdroid/res/values/strings.xml`, dont les trois textes étaient des `support_*`. `app/src/fdroid/res` n'a donc plus aucun fichier.
- **`FreeTierLimits`** (`core/entitlement/FreeTierLimits.kt`) part. Plus rien ne le lisait depuis la phase 1.
- **Les couleurs `yellow_*`.** Les six couleurs et leur titre partent de `core/designsystem/.../Color.kt`. Seuls l'anneau, la carte Pro et le dialogue de pourboire les lisaient.
- **Les textes.** Les 61 clés partent :
  - de `app/src/main/res` : 749 définitions, dans 14 dossiers `values*` ;
  - de `app/src/fdroid/res` : 3 définitions, avec le fichier.

  Partent aussi, dans chacune des 14 langues, les six commentaires qui ne coiffaient que ces clés : l'adresse de don, la carte Pro, la liste du paywall, la feuille de mise à niveau, le dialogue de licence et la section « PennyWise Pro ». Dans `app/src/main/res`, cela fait 863 lignes retirées dans 84 fichiers, et aucune ajoutée : 749 définitions, 112 lignes de commentaires et 2 lignes vides de l'anglais.
- **Trois commentaires hors des fichiers de la brique**, réécrits sur [décision du mainteneur](https://github.com/auceps-dev-team/Doni/issues/10#issuecomment-7652658367) (option 1), sans changer de code :
  - le KDoc d'`avatarRingWidth` (`core/designsystem/.../Dimensions.kt`) : la dimension marque désormais une sélection, le jour choisi d'un défi ou l'avatar et la couleur choisis ;
  - les deux commentaires de `MarkAsPaidSheet.kt` qui renvoyaient au paywall. Chacun garde ce qu'il dit de la puce.
- **`PaydaySuggestionCard`** : son commentaire ne renvoie plus à `ProHomeCard`.
- **`config/detekt/baseline.xml`** perd les 13 entrées qui ne désignent plus rien, comme l'ont fait les retraits de T02 : 7 pour `UpgradeSheet.kt`, 2 pour `LicenseKeyDialog.kt`, 1 pour `SupportDevelopment.kt`, 1 pour `SupportWebOption.kt`, 1 pour la signature de `shouldShowProHomeCard`, et 1 pour une condition de `ManageAccountsScreen.kt` qui ne contient plus `showUpgradeSheet` depuis `comptes`.
- **Les tests.**
  - Les cinq tests de la brique s'activent.
  - `BillingBoundaryTest` n'attend plus `FreeTierLimits` parmi les contrats de `core.entitlement`, ni dans son test ni dans son commentaire.
  - `BackupExportSessionTest`, `BackupMomentsTest` et `BudgetConversionPromptTest` ne passent plus `entitlementGate` à `SettingsViewModel`.
- **La documentation.** `docs/design.md` (règle 4 du mouvement) ne cite plus `UpgradeSheet` en exception, et `docs/architecture.md` ne compte plus `FreeTierLimits` parmi les contrats.
- **Les imports déjà inutilisés avant la brique**, retirés dans les fichiers touchés : `Alignment` et `HomeSectionLayout` dans `HomeScreen.kt`, `mapLatest` dans `HomeViewModel.kt`, `FontWeight` dans `GreetingCard.kt`. Un script qui cherche le nom de chaque import dans le reste du fichier n'en trouve plus aucun dans les 15 fichiers Kotlin touchés.
- **Mesuré le 12/12/2026, en local**, sous Windows :
  - `spotlessCheck` et `:app:compileFdroidDebugKotlin` passent ;
  - `:app:testStandardDebugUnitTest`, limité aux zones touchées (architecture, ressources, réglages, accueil, `ui` et tous les `*WithoutPro*`) : 424 tests dans 70 classes. Passent les cinq tests de la brique, `BillingBoundaryTest`, `BackupExportSessionTest`, `BackupMomentsTest`, `BudgetConversionPromptTest`, `StringPlaceholderParityTest` et toutes les classes d'architecture ;
  - 4 échecs, tous dans `CelebrationClaimsTest`, que la brique ne touche pas : chacun attend une réclamation que `claimCelebrations` refuse. Ce test écrit un DataStore sur disque, et `claimCelebrations` rend un ensemble vide quand l'écriture lève une `IOException`. C'est la cause probable, celle des échecs DataStore déjà connus sous Windows sur cette machine, mais l'exception est avalée et n'a pas été observée. La brique ne touche ni les célébrations ni les préférences, et la CI passe ce test 9 fois sur 9 à `1f617381`, sous Linux ;
  - `:app:lintStandardDebug` passe, sans erreur absente de la baseline. Lint signale 177 entrées de `app/lint-baseline.xml` qui ne correspondent plus à rien, toutes briques confondues ;
  - les trois contrôles de Doni passent.
- **Laissé aux briques suivantes, ou signalé.** Relevé le 12/12/2026 sur l'arbre de travail.
  - `EntitlementGate` : plus aucun fichier de `presentation/` ni de `ui/` ne le lit, dans aucune variante. Dans le code de production, son nom n'apparaît plus que dans `billing/` (sa définition et `LicenseManager`), `core/entitlement/ProEntitlement.kt` et `di/EntitlementContractsModule.kt`, ainsi que dans les profils générés. Il revient à `facturation`.
  - `billing/license/LicenseManager` : `activate`, `moveHere`, `remove` et `license` perdent leur seul appelant, `UpgradeViewModel`. `isLicensed` reste lu par `EntitlementGate`. Le gestionnaire revient à `licence`.
  - `PurchaseLauncher` est encore lié par les deux `BillingModule`, mais il n'est plus injecté nulle part. `PurchaseResult` n'apparaît plus que dans `PurchaseLauncher`, qui le déclare, et dans les deux passerelles de paiement, qui le renvoient. Les deux reviennent à `facturation`.
  - `Constants.Links.PRO_PAGE_URL` n'a plus de lecteur. `BuildConfig.IS_FDROID_BUILD` non plus : il n'est plus que défini dans `app/build.gradle.kts`. Les deux reviennent à `facturation`.
  - Les préférences `pro_home_card_handled` et `support_nudge_last_shown_epoch_day`, avec leurs fonctions dans `UserPreferencesRepository` (et `claimSupportNudge` dans `BillingPreferences`) : hors de `data/preferences/`, seul `UserPreferencesStorageGoldenTest` les appelle encore. Elles reviennent à `facturation`.
  - `app/lint-baseline.xml` garde les entrées des textes et des fichiers retirés. `facturation` rafraîchit la baseline.
  - Le cliquet des paquets : l'arête `presentation -> billing` disparaît avec la brique. `PackageEdgeRatchetTest` l'affiche sans échouer, avec les 9 arêtes qu'il affichait déjà à `1f617381`. Elle revient à `facturation`.
  - Les profils de référence générés (`app/src/main/generated/baselineProfiles/`) gardent des lignes pour les classes retirées. Des règles pour des classes disparues sont sans effet. Ces profils se régénèrent sur un appareil (`docs/performance.md`), et c'est prévu après T03.
  - `config/detekt/baseline.xml` : les entrées de `GreetingCard`, `HomeScreen` et `SettingsScreen` gardent leur ancienne signature. Detekt ne fait qu'avertir, et ses écarts hors baseline (environ 2 450, mesurés par la coordination) seront traités hors de T03.
  - Des commentaires des fichiers réservés renvoient encore au paywall ou au Pro : `billing/`, `Constants.kt` et `data/preferences/`. Ils partent avec `facturation`.
  - `docs/design.md`, règle 4 : le bouton du dock (`PennyWiseBottomNavigation.kt:306-312`) utilise un `scaleIn`. C'est antérieur à T03, et c'est noté pour plus tard.

### licence

#### Tests en attente (`t03-offre-pro-licence-tests`)

Branche `t03-offre-pro-licence-tests` ([#10](https://github.com/auceps-dev-team/Doni/issues/10)), tests seuls (`doniVersion` reste `1.2.0`, aucun fichier de production modifié). Suite à la décision du mainteneur du 11/12/2026 d'ôter `license_key` et `license_instance_id` du format de sauvegarde ([note d'ouverture de T03](CHANGELOG.md#note---2026-12-11---t03-ouverte-men%C3%A9e-%C3%A0-plusieurs)), `BackupLicenseKeysTest` est écrit sur le modèle de `BackupWebhookIntervalKeyTest` (T02) :

- `olderBackupCarryingLicenseKeysStillDecodes` (**actif**) : décode une sauvegarde fictive dont `preferences.app` porte `license_key`, `license_instance_id` (valeurs synthétiques `SYNTHETIC-LICENSE-KEY` et `SYNTHETIC-INSTANCE-ID`) et `has_shown_review_prompt = true`, et vérifie que ce dernier reste lu. Il passe aujourd'hui comme après le retrait des clés, grâce à `ignoreUnknownKeys = true` (`BackupSerializers.kt:97`, lu).
- `newBackupsNoLongerWriteLicenseKeys` (**en attente**, sous `@Ignore("en attente : T03")`) : encode `AppPreferences()` avec `backupJson` et vérifie que le JSON ne contient ni `license_key` ni `license_instance_id`. Il utilise le constructeur par défaut pour compiler avant comme après le retrait des deux champs en phase 3.
- **Échec actuel lu, pas mesuré** (faute de SDK Android sur ce poste) : `backupJson` règle `encodeDefaults = true` (`BackupSerializers.kt:99`) et `explicitNulls` vaut `true` par défaut dans `kotlinx.serialization`, de sorte que `AppPreferences()` émet aujourd'hui `"license_key":null` et `"license_instance_id":null`. Le commit de code de `licence` en phase 3 sera sa première exécution réelle.

#### Garde de la brique, en attente (`t03-offre-pro-licence-tests`)

`LicenceWithoutProTest` (`app/src/test/java/com/pennywiseai/tracker/architecture/LicenceWithoutProTest.kt`), sur le modèle de `TracesWithoutProTest`, ajoute trois tests en attente sous `@Ignore("en attente : T03")` :
- aucun fichier de production n'est dans le paquet `com.pennywiseai.tracker.billing.license` ;
- aucun fichier de production n'importe `io.ktor` ;
- aucun fichier de production ne nomme `LicenseRestorer`, `StoredLicense` ou `LICENSE_MOVE_URL` en mots entiers.

Sa portée : `Konsist.scopeFromProduction(moduleName = "app")` lit `src/main`, `src/standard` et `src/fdroid` (mesuré le 12/12/2026 dans `TracesWithoutProTest`). Ces symboles existent à `12dfcce0` (mesuré par recherche), donc les trois tests échoueraient sans `@Ignore` : faute de SDK Android sur ce poste, cet échec est **lu, pas mesuré**. La version reste `1.2.0`.

#### Retrait des licences Dodo, de Ktor et des clés de sauvegarde (`t03-offre-pro-licence`)

Branche `t03-offre-pro-licence` ([#10](https://github.com/auceps-dev-team/Doni/issues/10)), `doniVersion` reste à `1.2.0`. Ce commit retire le client de licence site web (Dodo Payments), Ktor, le Cloudflare Worker associé et les clés de sauvegarde de la licence, et active les quatre tests en attente.

- **Décisions et accords.**
  - Accord du mainteneur du 11/12/2026 pour retirer `license_key` et `license_instance_id` du format de sauvegarde ([note d'ouverture de T03](CHANGELOG.md#note---2026-12-11---t03-ouverte-men%C3%A9e-%C3%A0-plusieurs)), requis par `.agents/skills/backup-maintainer/SKILL.md:139`. Question de `SKILL.md:89-90` : une version plus ancienne qui restaure une sauvegarde neuve n'y trouve pas ces clés et les décode à leur défaut `null`, donc `BackupImporter` laisse l'état local de licence intact (`preferences.app.licenseKey?.let { ... }` lu dans `v1.0.0` / `12dfcce0`). C'est sans conséquence : l'utilisateur ne perd rien qu'il possédait déjà, et Doni est gratuit sans offre Pro (R6).
  - Décision 1 du 12/12/2026 : retrait de `tools/license-move-worker/` (`README.md`, `worker.js`, `wrangler.toml`), qui servait au transfert d'activation Dodo.
  - Décision 2 du 12/12/2026 : les quatre préférences de licence (`license_key`, `license_instance_id`, `license_validated_at`, `license_product_name`) sortent du code sans nettoyage sur le téléphone ; un commentaire interdit de réutiliser ces quatre noms.
- **Témoin du contrôle des hôtes (mesuré le 12/12/2026)** sur les deux APK universels de debug de `main` (`d44a2ebc`, run CI `48775368754`) avec `scripts/doni/check-apk-hosts.py` et une copie de `forbidden-hosts.txt` complétée par `live.dodopayments.com` et `test.dodopayments.com` :
  - `app-standard-universal-debug.apk` (2 066 entrées lues) : trouve `live.dodopayments.com` (UTF-8) et `test.dodopayments.com` (UTF-8) dans `classes30.dex` ;
  - `app-fdroid-universal-debug.apk` (1 999 entrées lues) : trouve `live.dodopayments.com` (UTF-8) et `test.dodopayments.com` (UTF-8) dans `classes30.dex` ;
  - le script échoue (`exit 1`). `live.dodopayments.com` et `test.dodopayments.com` rejoignent `scripts/doni/forbidden-hosts.txt`.
- **Code supprimé (9 fichiers, dont 7 hors tests).**
  - `billing/license/LicenseClient.kt`, `LicenseManager.kt`, `LicensePolicy.kt`, `core/entitlement/LicenseRestorer.kt`, et `tools/license-move-worker/{README.md,worker.js,wrangler.toml}`.
  - Deux fichiers de tests : `LicensePolicyTest.kt` (5 cas) et `BackupLicenseRestoreTest.kt` (4 cas), soit 9 cas supprimés.
- **Code modifié (7 fichiers Kotlin principaux + build + contrôles + docs).**
  - `billing/EntitlementGate.kt` : retire `LicenseManager` et sa voie licence dans `resolvedProEntitlement` et `isProEntitled` (seul le rail Play / `EntitlementSource` reste) ; KDoc mis à jour.
  - `di/EntitlementContractsModule.kt` : retire `bindLicenseRestorer`, ses imports et sa mention dans le KDoc.
  - `data/backup/BackupModels.kt` : retire `licenseKey` (`license_key`) et `licenseInstanceId` (`license_instance_id`) de `AppPreferences` et ajoute un commentaire interdisant de réutiliser ces noms.
  - `data/backup/BackupExporter.kt` : cesse de lire `storedLicense` et d'écrire les deux clés dans `AppPreferences`, et réécrit le commentaire d'`ignoredAccounts`.
  - `data/backup/BackupImporter.kt` : retire `LicenseRestorer` et le bloc de restauration de licence (lignes 1380-1386).
  - `data/preferences/BillingPreferences.kt` et `UserPreferencesRepository.kt` : retire `StoredLicense`, `storedLicense`, `setStoredLicense`, les quatre clés de `PreferencesKeys`, `IN_LEGACY_SECTIONS` et `DEVICE_ONLY`, et pose le commentaire de non-réutilisation.
  - `app/build.gradle.kts` et `gradle/libs.versions.toml` : retire `LICENSE_MOVE_URL`, `ktorVersion` et les 5 coordonnées Ktor (`ktor-client-core`, `ktor-client-content-negotiation`, `ktor-serialization-kotlinx-json`, `ktor-client-okhttp`, `ktor-client-mock`).
  - `config/detekt/baseline.xml` : retire les 13 entrées de fichiers supprimés (12 pour `LicenseClient.kt`, 1 pour `LicensePolicy.kt`).
  - `docs/architecture.md` et `docs/backup-format.md` : retire les mentions de `LicenseRestorer` / `LicenseManager` / clés de licence et documente le retrait définitif de `license_key` et `license_instance_id` dans `preferences.app`.
- **Imports déjà inutilisés retirés.** Un contrôle automatique des imports dans les fichiers Kotlin touchés a relevé deux imports déjà inutilisés avant la brique : `java.time.LocalDate` dans `BackupExporter.kt` et `java.time.LocalDate` dans `BackupImporter.kt` (seul `LocalDateTime` y sert). Tous deux sont retirés.
- **Tests (4 activés + 11 mis à jour + 2 fichiers supprimés).**
  - `BackupLicenseKeysTest` (active `newBackupsNoLongerWriteLicenseKeys`, 2 cas actifs) et `LicenceWithoutProTest` (active les 3 cas du garde Konsist) perdent leurs `@Ignore("en attente : T03")` et l'import `org.junit.Ignore`.
  - `BillingBoundaryTest` : n'attend plus que `ProEntitlement` dans `core.entitlement` et cite désormais `PlayBillingGateway` (`PlayBillingGateway.kt:21`, mesuré) dans son KDoc.
  - `EntitlementGateTest` (2 cas conservés, `LicenseManager` retiré) :
    - `startup caches resolve before free state and revocation remains observable` vérifiait auparavant d'abord la bascule de `license` (`true`/`false`) après `initialized = true` puis `play` ; il vérifie désormais la résolution à `false` dès `initialized = true`, puis le passage à `true` et la révocation à `false` via `play` ;
    - `cached free state waits for pending Play verification` gardait `license = false` fixe pendant l'attente de `initialized` ; il conserve la même séquence sur `EntitlementSource` seul (`null` avant `play = true` / `initialized = true`, puis `true`, puis `false`).
  - `EntitlementContractsTest` (2 cas conservés, `LicenseManager` retiré) :
    - `unresolved, free and Pro pass through the contract unchanged` passait à `true` via `license.value = true` après `initialized = true` ; il vérifie désormais `null` au démarrage, `false` dès `initialized = true`, puis `true` via `play.value = true` ;
    - `an always-Pro source (F-Droid) is Pro from the first read` supprime le flux `license` inutilisé tout en gardant les deux mêmes assertions.
  - `UserPreferencesKeysGoldenTest` retire les 4 clés de licence (`license_instance_id`, `license_key`, `license_product_name`, `license_validated_at`), autorisé par le découpage de #10 et la décision 2 du 12/12/2026 malgré l'avertissement général du KDoc.
  - `UserPreferencesStorageGoldenTest` retire les 4 blocs de lecture/écriture de `storedLicense` et des 4 clés de licence.
  - Six tests construisant `BackupImporter` par position perdent l'argument `licenseRestorer` : `BackupDismissedRecurringSuggestionsTest`, `BackupHiddenNavTabsTest`, `BackupImporterEncryptedTest`, `BackupImporterGoalMergeTest`, et les deux tests instrumentés `BackupImportOrphanRowsTest` et `PortableLoanBackupImportTest` dans `app/src/androidTest/`.
  - `SettingsBackupTest` reste inchangé (`license_key` y sert de clé inconnue que la restauration des réglages doit ignorer).
- **Laissé aux briques suivantes.**
  - À `facturation` : le reste de `billing/` (`EntitlementSource`, `ProProduct`, `PurchaseGateway`, `PurchaseLauncher`, `PurchaseResult`), les deux passerelles et les deux `BillingModule` (`src/standard`, `src/fdroid`), `ProEntitlement` et sa liaison dans `EntitlementContractsModule`, les membres restants de `BillingPreferences` et les quatre préférences (`pro_cached_is_pro`, `pro_home_card_handled`, `support_nudge_last_shown_epoch_day`, `last_statement_import_at`, avec `UserPreferencesStorageGoldenTest`), `Constants.Links.PRO_PAGE_URL`, `BuildConfig.IS_FDROID_BUILD`, les manifestes, les règles R8, `app/lint-baseline.xml` et `config/architecture/package-edges.txt` (en particulier `billing -> core` et `billing -> data` encore actifs via `EntitlementGate` et `PlayBillingGateway`).
  - Hors T03 / `T04` : `app/src/main/generated/baselineProfiles/` (régénérés sur appareil après T03) et `pennywise-web/` (ses propres dépendances Ktor, retirées en T04).

### facturation

#### Garde de la brique, en attente (`t03-offre-pro-facturation-tests`)

`FacturationWithoutProTest` (`app/src/test/java/com/pennywiseai/tracker/architecture/FacturationWithoutProTest.kt`), sur le modèle de `LicenceWithoutProTest`, ajoute cinq tests en attente sous `@Ignore("en attente : T03")` :
- aucun fichier de production n'est dans le paquet `com.pennywiseai.tracker.billing` ni dans `com.pennywiseai.tracker.core.entitlement` ;
- aucun fichier de production ne nomme, en mots entiers, un symbole de la facturation : les types de `billing/`, les deux `BillingModule`, `ProEntitlement` et `EntitlementContractsModule`, `BillingClient`, `BillingPreferences` et ses membres, la synchronisation de `PennyWiseApplication`, `PRO_PAGE_URL`, `IS_FDROID_BUILD` et les quatre clés Pro ;
- aucun fichier de build du dépôt (`*.gradle.kts`, `libs.versions.toml`) ne déclare `com.android.billingclient`, `billing-ktx` ou `IS_FDROID_BUILD` ;
- aucun `AndroidManifest.xml` du dépôt ne demande `com.android.vending.BILLING`. La bibliothèque ajoute aussi cette permission au manifeste fusionné : elle part avec la dépendance, que vérifie le test précédent ;
- aucune clé de `UserPreferencesRepository.PreferencesKeys` ne porte le nom `pro_cached_is_pro`, `pro_home_card_handled`, `support_nudge_last_shown_epoch_day` ou `last_statement_import_at`. Ce test reste après T03. Il écrit en test la règle « ne jamais réutiliser ces noms » de la décision du mainteneur du 12/12/2026 : pas de nettoyage des quatre préférences, comme pour `licence`. Une clé neuve sous l'un de ces noms lirait les anciennes valeurs restées sur le disque.

Sa portée : `Konsist.scopeFromProduction(moduleName = "app")` lit `src/main`, `src/standard` et `src/fdroid` (mesuré le 12/12/2026 dans `TracesWithoutProTest`). Les deux tests de fichiers parcourent tout le dépôt, sauf les dossiers `build`, `.gradle`, `.git`, `.idea`, `.kotlin` et `node_modules`.

**Mesuré le 13/12/2026 en local**, à `7ac4a7db`, sur une copie aux fins de ligne LF. Le SDK Android est installé sur ce poste depuis le 12/12/2026, sur décision du mainteneur. Sans `@Ignore`, `:app:testStandardDebugUnitTest` rend `5 tests completed, 5 failed`, chaque échec sur son assertion et pour la raison attendue :
- les 9 fichiers des deux paquets ;
- 201 occurrences de symboles ;
- 5 lignes de build : `app/build.gradle.kts:82`, `:88` et `:382`, `gradle/libs.versions.toml:53` et `:126` ;
- `app/src/standard/AndroidManifest.xml` ;
- les quatre clés.

Avec `@Ignore`, ils sont sautés : la CI de ce commit le montre.

La version reste `1.2.0`.

#### Retrait de Google Play Billing, du droit Pro et des préférences Pro (`t03-offre-pro-facturation`)

C'est le commit de code de la brique `facturation` ([#10](https://github.com/auceps-dev-team/Doni/issues/10)). `doniVersion` reste `1.2.0`. Le mainteneur a pris deux décisions le 12/12/2026 :
- pas de nettoyage des quatre préférences Pro, comme pour `licence` ;
- un SDK Android installé sur ce poste, pour mesurer en local lint, les tests et les dépendances.

- **Le code de facturation.** Partent :
  - tout le paquet `billing/` : `EntitlementGate`, `EntitlementSource`, `ProProduct`, `PurchaseGateway`, `PurchaseLauncher` et `PurchaseResult` (`src/main`), `PlayBillingGateway` (`src/standard`) et `FdroidBillingGateway` (`src/fdroid`) ;
  - les deux `BillingModule`, `di/EntitlementContractsModule` et `core/entitlement/ProEntitlement`, dernier fichier de son paquet ;
  - dans `PennyWiseApplication`, la passerelle injectée et `refreshBillingOnce`. C'était la synchronisation lancée au premier écran ouvert, qui se connectait à Play Billing dans la variante standard.
- **Les préférences.**
  - `BillingPreferences` part, avec sa liaison dans `di/PreferencesModule`.
  - `UserPreferencesRepository` perd ses six membres Pro et deux restes devenus morts : `proHomeCardHandled` et `markProHomeCardHandled`, ainsi que `SUPPORT_NUDGE_COOLDOWN_DAYS`, le délai de `claimSupportNudge`.
  - Les clés `pro_cached_is_pro`, `pro_home_card_handled`, `support_nudge_last_shown_epoch_day` et `last_statement_import_at` partent. Les quatre étaient dans `DEVICE_ONLY` : **le format de sauvegarde ne change pas**. Rien n'est nettoyé sur l'appareil. Un commentaire, et le dernier test de la garde, interdisent de réemployer ces noms.
  - Le commentaire de `markSharePromptHandled` ne cite plus `claimSupportNudge`.
- **Le build.**
  - `billing-ktx` 9.1.0 part de `app/build.gradle.kts` et de `gradle/libs.versions.toml`.
  - `BuildConfig.IS_FDROID_BUILD` part avec son commentaire : il n'avait plus aucun lecteur.
  - `app/src/standard/AndroidManifest.xml` part : il ne déclarait que `com.android.vending.BILLING`.
  - `Constants.Links.PRO_PAGE_URL` part, et le commentaire de `WEB_PARSER_URL` suit.
  - `app/proguard-rules.pro` n'avait aucune règle de facturation (lu).
- **Les dépendances.** Mesuré le 13/12/2026 avec `:app:dependencies`, sur `standardReleaseRuntimeClasspath` et `fdroidReleaseRuntimeClasspath`, avant la brique (`7ac4a7db`) et après. La variante standard passe de 271 à 260 modules.
  - Partent :
    - `com.android.billingclient:billing` et `billing-ktx` 9.1.0 ;
    - les trois modules `com.google.android.datatransport` : `transport-api` 3.0.0, `transport-backend-cct` 3.1.8 et `transport-runtime` 3.1.8. C'est la télémétrie vers `firebaselogging.googleapis.com` captée par la preuve 2 de T02 ;
    - les trois encodeurs `com.google.firebase` ;
    - `play-services-base` 18.5.0, `play-services-location` 19.0.0 et `play-services-places-placereport` 17.0.0.
  - `play-services-basement` redescend de 18.9.0 à 18.4.0.
  - Aucun de ces modules ne reste, ni dans une variante ni dans l'autre.
  - `kotlinx-datetime` reste en 0.7.1.
  - La variante standard garde en propre cinq modules de Google Play : `app-update` 2.1.0 et `review` 2.0.2 (mise à jour et demande d'avis dans l'appli, `InAppUpdateManager` et `InAppReviewManager`), avec `core-common`, `play-services-tasks` et `play-services-basement`. Ils ne relèvent pas de la facturation, et aucun document de `docs/doni/` ne les nomme (cherché le 13/12/2026) : ils sont signalés au mainteneur, pas retirés ici.
- **Les baselines.**
  - `app/lint-baseline.xml` est rafraîchi, comme l'annonçaient `quotas`, `traces` et `licence`. Mesuré le 13/12/2026 avec `:app:updateLintBaselineStandardDebug` :
    - la baseline régénérée sur le code de la brique est identique, octet pour octet, à celle régénérée à `7ac4a7db`. Le code retiré ne portait aucun avertissement de lint ;
    - le rafraîchissement retire donc seulement les 177 entrées que lint ne trouve plus, celles que la CI de `7ac4a7db` signale par « 177 errors/warnings … not found ». Ce sont 123 `MissingTranslation`, 12 `MissingQuantity`, 9 `UseKtx`, 6 `ModifierParameter`, 6 `ImpliedQuantity`, 4 `PluralsCandidate`, et 17 autres réparties sur onze règles ;
    - la baseline passe de 1158 à 981 entrées. Les entrées gardées ne changent pas d'un octet, et rien n'est ajouté : les 1495 avertissements et 2 indices hors baseline n'y entrent pas, selon la décision du mainteneur du 12/12/2026 ;
    - attendu en CI : plus aucune ligne « not found », et toujours 30 erreurs, 949 avertissements et 2 indices filtrés par la baseline.
  - `config/detekt/baseline.xml` perd 4 entrées : les 3 de `PlayBillingGateway.kt`, et `TooGenericExceptionCaught` de `PennyWiseApplication`, dont le seul `catch` est parti. `LargeClass` et `TooManyFunctions` de `UserPreferencesRepository` gardent leur signature. Elle ne correspondait déjà plus avant la brique, puisqu'il y manque `InsightPreferences`, et T07 refait cette baseline.
  - `config/architecture/package-edges.txt` perd les 6 arêtes de `billing`. Deux étaient déjà périmées, `data -> billing` et `presentation -> billing`. Le rapport de tests de la CI de `3f89316c` les listait parmi 10 arêtes qui n'existent plus. Après la brique, `PackageEdgeRatchetTest` passe (6 tests sur 6, mesuré le 13/12/2026). Il ne liste plus que 8 arêtes périmées, les mêmes qu'avant moins celles de `billing` : `data -> (root)`, `data -> receiver`, `data -> widget`, `data -> worker`, `receiver -> widget`, `ui -> navigation`, `ui -> presentation` et `utils -> data`. Elles ne relèvent pas de la facturation et restent pour plus tard.
- **Les tests.**
  - La garde `FacturationWithoutProTest` est activée (5 tests).
  - Partent `EntitlementGateTest` (2 cas) et `EntitlementContractsTest` (2), avec le code qu'ils testaient, ainsi que `BillingBoundaryTest` (3) : la frontière qu'il gardait n'existe plus, et la garde couvre plus large.
  - `UserPreferencesKeysGoldenTest` perd les quatre clés.
  - `UserPreferencesStorageGoldenTest` perd les lectures et les écritures des membres retirés. Son scénario d'ancienne installation écrit toujours les quatre clés : il montre que ces valeurs restées sur le disque ne gênent pas la lecture des autres réglages.
- **Les docs.**
  - `docs/architecture.md` : l'arborescence, la règle de `billing` et la liste des contrats de préférences.
  - `docs/architecture-baseline.md`, relevé daté, reçoit une phrase dans sa note « depuis ».
- **Mesuré le 13/12/2026, en local**, sous Windows, sur une copie aux fins de ligne LF.
  - `:app:compileFdroidDebugKotlin` réussit. La variante F-Droid compile sans `FdroidBillingGateway`.
  - Tous les tests de `architecture`, `data.preferences`, `data.backup` et `resources` sont lancés : 278 tests, dont 254 passent et 24 échouent.
    - Passent, entre autres : `FacturationWithoutProTest` (5 sur 5), les gardes des briques précédentes, `PackageEdgeRatchetTest` (6 sur 6) et `UserPreferencesKeysGoldenTest` (6 sur 6).
    - 23 échecs sont `IOException: Unable to rename …preferences_pb.tmp`, le défaut de DataStore sous Windows relevé au `[1.1.1]`. Neuf d'entre eux sont dans `UserPreferencesStorageGoldenTest`.
    - Le 24ᵉ est une `CorruptionException` dans `FolderBackupPassphraseTest`, sur le test qui corrompt exprès son fichier de préférences. Ce fichier n'est pas touché par la brique, et sa cause n'a pas été vérifiée sous Windows.
    - La CI de ce commit, sous Linux, fait foi. Elle doit rendre 3 787 tests : les 3 794 de `3f89316c` moins les 7 tests retirés. Aucun ne doit être sauté ni échouer.
  - `spotlessCheck` signale 79 fichiers en entier sous Windows. Après `spotlessApply`, `git diff --ignore-cr-at-eol` est vide : Spotless n'y demande que des fins de ligne CRLF. Le contenu est donc déjà formaté. `ktlint` 1.8.0, lancé directement sur les fichiers Kotlin modifiés, ne relève rien. Le job `Format Check` de la CI fait foi.
- **Laissé aux étapes suivantes, ou signalé.**
  - Les profils de référence générés nomment encore les classes retirées : 250 lignes `billingclient` dans `baseline-prof.txt` et 249 dans `startup-prof.txt` (comptées le 13/12/2026). Ils se régénèrent sur un appareil après T03.
  - T06 : `README.md` (Play Billing, page Pro) et `.github/FUNDING.yml`.
  - T04 : `docs/ios-parity-roadmap.md` et `pennywise-web/`.
  - Quatre entrées `LongParameterList` de `config/detekt/baseline.xml` gardent une ancienne signature de ViewModel, où figurent encore `EntitlementGate` ou `ProEntitlement`. Les briques précédentes les ont laissées ainsi, et elles reviennent à T07.
  - Phase 4 :
    - l'absence de `com.android.vending.BILLING` dans le manifeste des APK de la CI ;
    - la capture réseau de l'APK standard par le collaborateur, comme la preuve 2 de T02 ;
    - aucun `NoClassDefFoundError` ni `ClassNotFoundException` dans le logcat pendant le parcours.

## Note - 2026-12-11 - T03, tests de la brique quotas en attente

Branche `t03-offre-pro-quotas-tests` ([#10](https://github.com/auceps-dev-team/Doni/issues/10)). Les tests de la brique `quotas` sont écrits avant le code, un par contrôle Pro qu'elle retire, et mis en attente jusqu'au commit qui retire ce contrôle.

- **Les règles**, limitées à trois. `RulesImportWithoutProTest` : sans Pro et avec trois règles, l'import d'un fichier ajoute toutes les règles nouvelles. Aujourd'hui, il n'en ajoute aucune.
- **Les objectifs**, limités à un objectif actif. `GoalCreationWithoutProTest` : sans Pro et avec un objectif actif, un nouvel objectif s'ouvre, et un objectif se répète pour l'année suivante. Aujourd'hui, les deux ouvrent la feuille de mise à niveau.
- **Les règles, les modèles récurrents et les objectifs, dans le code source.** `QuotasWithoutProTest` : aucun de leurs fichiers ne lit le Pro, ses quotas ni la feuille de mise à niveau. Il lit le code source parce que les tests de l'appli ne pilotent pas les écrans, et que les quotas des règles et des modèles récurrents n'étaient vérifiés qu'à l'écran.

Ce qu'un test simule est la situation d'aujourd'hui : pas de Pro, quota atteint. Le commit qui retire le contrôle retire aussi cette simulation.

## Note - 2026-12-11 - T03 ouverte, menée à plusieurs

Branche `t03-offre-pro`, documentation seule : la version ne change pas. T03 s'ouvre sur son ticket [#10](https://github.com/auceps-dev-team/Doni/issues/10). Il porte la fiche, l'inventaire mesuré le 11/12/2026 dans `d44a2ebc`, et le découpage en briques entre trois personnes. Le mainteneur a accepté le même jour le retrait des clés de sauvegarde `license_key` et `license_instance_id`, comme celui de `webhook_interval_hours` en T02.

- `docs/doni/taches.md` : T03 passe « en cours ».
- `CONTRIBUTING.md` reçoit la règle d'une tâche menée à plusieurs :
  - la branche de la tâche devient la branche d'intégration ;
  - chaque brique a ses deux branches, et y entre par une demande de fusion que relit la personne qui coordonne la tâche ;
  - la version monte une fois pour toute la tâche, et chaque brique écrit ses entrées sous son propre titre ;
  - deux personnes sur la même machine travaillent chacune dans son propre dossier.

## Note - 2026-12-11 - T02 terminée

Branche `doc-t02-statut`, documentation seule : la version ne change pas. Dans `docs/doni/taches.md`, T02 passe à « fait ». La [demande #6](https://github.com/auceps-dev-team/Doni/pull/6) l'a fusionnée par le commit `4cd831aa`, dont la CI est entièrement verte, et qui porte le tag `v1.1.0`. Deux réserves sont écrites telles quelles. D'abord, la preuve 2 ne voit pas les noms que le DNS privé chiffre, et ne couvre pas la voie des notifications : le téléphone de test n'y avait pas donné l'accès, et PennyWise n'a aucun outil de debug pour y faire passer une notification fictive (mesuré le 11/12/2026 dans `app/src/debug`). Ensuite, Detekt échoue toujours en silence, ce que T07 doit traiter. Décidé le 11/12/2026 : T24 construit cet outil de debug, comme `SmsProbeReceiver` pour les SMS, et sa preuve refait la capture réseau sur la voie des notifications, avec PCAPdroid et le compteur réseau d'Android.

## [1.1.1] - 2026-12-11

Branche `fix-nom-test-windows`, numérotée 1.0.1 le 10/12/2026. Elle passe à 1.1.1 le 11/12/2026 en intégrant `main`, où T02 a fusionné en 1.1.0 : une modification mineure du code ajoute +0.0.1 à la dernière version. Les tests de l'appli compilent désormais sous Windows, et peuvent donc y tourner.

- `ChatTurnTest` avait un test nommé `…even when it reads like "all"`. Kotlin donne ce nom à la classe du lambda `runTest`, et Windows refuse le caractère `"` dans un nom de fichier : `:app:compileStandardDebugUnitTestKotlin` échouait avec `InvalidPathException: Illegal char <">` (mesuré le 10/12/2026 sur Windows 11, JDK 21). Le nom passe à `'all'`, et un commentaire en donne la raison. Linux, où tourne la CI, accepte ce caractère.
- Deux autres tests portent un `"` dans leur nom, `BrandIconsTest` et `TestOpayBankParser`. Ils n'ont pas de lambda, aucune classe ne prend donc leur nom, et ils compilent et passent sous Windows (mesuré le même jour). Ils restent tels quels, pour ne pas s'écarter de l'amont sans raison.
- `./init.sh app` reste rouge sous Windows, pour des raisons de poste et non de code (mesuré le 10/12/2026, 3527 tests de l'appli). Sur un Windows en français, 47 échecs : 9 viennent des dates, écrites « nov. » au lieu de « Nov » ; avec `-Duser.language=en -Duser.country=US`, il en reste 38. 37 viennent de DataStore, qui ne peut pas remplacer son fichier sous Windows (`IOException: Unable to rename …preferences_pb.tmp`), et un d'`AccountBalanceRepositoryAccountTypeTest` (239000.00 attendu, 238000.00 obtenu), non élucidé. La CI, sous Linux, les passe tous.
- `ChatTurnTest` partira avec le chat en T04.

## [1.1.0] - 2026-12-07

T02, couper toutes les sorties de données ([#3](https://github.com/auceps-dev-team/Doni/issues/3)). Chaque commit de `t02-sorties-donnees` complète cette section jusqu'à la fusion.

### Taux de change : plus aucun appel en ligne

- `ExchangeRateProvider` et son appel à `open.er-api.com` sont retirés, avec tout ce qui l'appelait : la recherche à la demande de `getExchangeRate` et six actualisations (trois sur l'accueil, une dans les prêts, une dans le détail d'un compte, une sur l'écran des taux). `CurrencyConversionService` ne convertit plus qu'avec les taux enregistrés sur le téléphone : ceux que l'utilisateur saisit, et ceux qu'apporte une sauvegarde restaurée. Un taux enregistré sert quelle que soit sa date d'expiration, car plus rien ne le remplace. Disparaissent avec l'appel : le paramètre `forceRefresh`, le délai entre deux échecs réseau, et la dépendance inutilisée aux préférences de devise.
- L'écran des taux de change reste, mais il change. Sans actualisation, il n'aurait montré que les taux déjà en base : vide sur une installation neuve, et sans moyen d'entrer le taux qu'un budget réclame par son bouton « ajouter un taux ». Il liste désormais chaque paire des devises de l'utilisateur, c'est-à-dire celles de ses transactions, sa devise de base et sa devise d'affichage. Une paire sans taux affiche « Aucun taux » ; on la touche pour le saisir. Le bouton d'actualisation, la mention « API », la date de mise à jour et les boutons « Réinitialiser à Auto » disparaissent : il n'y a plus de taux automatique auquel revenir.
- Textes de l'écran : neuf chaînes devenues fausses sont retirées des 14 fichiers de langue. La consigne, qui parlait de l'API, est réécrite en anglais et en français, et « Aucun taux » est écrit dans ces deux langues. Les 12 autres langues affichent l'anglais pour ces deux textes, comme pour toute chaîne nouvelle de l'amont (`MissingTranslation` est un avertissement dans `app/build.gradle.kts`).
- Deux textes anglais de l'appli parlaient encore de taux venus du réseau : la réponse de la FAQ sur la confidentialité (« fetch exchange rates ») et le message d'un budget sans report (« add or refresh it »). Ils sont corrigés, comme deux commentaires de workers. Le français n'a pas de traduction du second, et sa FAQ est un texte plus ancien, sans les taux. Les 12 autres traductions de ces deux textes restent celles de l'amont.
- `ExchangeRateDao` perd les cinq requêtes que seuls l'actualisation et les boutons de réinitialisation utilisaient. La table `exchange_rates` ne change pas (D62).
- Tests : `FreeExchangeRateProviderTest` est retiré ; `CurrencyConversionServiceOfflineTest`, qui vérifiait le délai entre deux appels réseau, devient `CurrencyConversionServiceTest`. Nouveaux cas : une paire sans taux n'en a aucun, un taux expiré sert encore, un taux saisi sert aussitôt, une paire sans taux est listée pour être saisie, les devises de base et d'affichage comptent. Neuf autres fichiers de tests perdent l'argument `forceRefresh` de leurs simulations.
- `config/detekt/baseline.xml` : les 23 entrées du code retiré sont enlevées, et quatre signatures modifiées sont reportées.

### Signalement d'erreur de lecture : retiré

- Deux boutons envoyaient le texte d'un SMS au site de l'amont : « Report a reading mistake » dans le menu du détail d'une transaction, et le bouton « Report » de chaque message non reconnu. Tous deux ouvraient dans le navigateur la page d'analyse de `pennywise.zynth.dev`. Son adresse portait le texte du SMS, son expéditeur, l'identifiant Android de l'appareil, horodaté et chiffré en RSA, et `autoparse=true`. Ces valeurs suivent le `#` : le navigateur ne les met pas dans sa requête, mais le script de la page peut les lire. Une transaction sans SMS envoyait à la place son marchand et son montant. Le détail d'une transaction écrivait aussi les 200 premiers caractères de cette adresse dans le journal Android.
- Sont retirés `SmsReportUrlBuilder`, `DeviceEncryption`, le champ `RSA_PUBLIC_KEY` de `BuildConfig`, l'entrée du menu et, sur l'écran des messages non reconnus, le bouton, le filtre « Show Reported », les compteurs « nouveaux » et « signalés » et le badge « Reported ». La clé venait de `local.properties`. Absente des APK de la CI, elle y laissait l'identifiant vide, mais le texte partait quand même. L'écran montrait déjà tous les messages par défaut : la liste ne change pas.
- `UnrecognizedSmsDao` et `UnrecognizedSmsRepository` perdent `markAsReported`. La colonne `reported` reste (D62).
- Textes : six clés sont retirées des 14 fichiers de langue, et `txn_detail_report_mistake` du seul fichier anglais qui l'avait. L'en-tête de l'écran, qui invitait à signaler les messages « pour améliorer PennyWise », est réécrit en anglais et en français : on y apprend à l'appli le format d'un message, ou on le supprime. Les 12 autres langues affichent l'anglais.
- `app/lint-baseline.xml` perd neuf entrées : huit `MissingQuantity` des pluriels retirés, un `HardwareIds` de `DeviceEncryption`. `config/detekt/baseline.xml` perd les quatre entrées de `DeviceEncryption` et reporte deux signatures de `UnrecognizedSmsItem`, sans `onReport`.
- `pennywise.zynth.dev` ne peut pas encore entrer dans `forbidden-hosts.txt` : la page Pro (T03) et le guide (T06) l'utilisent toujours. La preuve de ce retrait est donc l'absence du code : plus aucune référence à `SmsReportUrlBuilder`, `DeviceEncryption`, `RSA_PUBLIC_KEY`, `markAsReported` ni aux chaînes retirées, dans le code comme dans les tests (recherche du 08/12/2026).
- `README.md` et `PRIVACY.md`, textes de l'amont que T06 réécrit, décrivent encore ce signalement, et le README l'appel aux taux de change : ils annoncent plus de sorties qu'il n'en reste. `pennywise-web/`, le site de l'amont, qui part en T04, le cite aussi.

### Webhooks : retirés

- Réglages › Developer › Webhooks envoyait les données choisies (résumé, transactions, budgets, comptes, abonnements) vers une adresse saisie par l'utilisateur. L'envoi se faisait à la demande, ou toutes les 1 à 24 heures par une tâche périodique, avec l'offre Pro. Sont retirés : le paquet `data/webhook/`, `WebhookRepository`, `WebhookHeaderEncoder`, `WebhookDaos.kt`, l'écran et son ViewModel, `WebhookSyncScheduler`, `WebhookSyncWorker`, son lancement au démarrage de l'appli, la route de navigation, la ligne de recherche des réglages, les deux requêtes de `TransactionDao` et les trois méthodes de `TransactionRepository` que seuls les webhooks appelaient.
- Les quatre tables restent déclarées, sans code qui les lise ni les écrive (D62) : le schéma et ses migrations ne changent pas. `PennyWiseDatabase` perd ses quatre DAO, et les quatre fausses bases des tests leurs surcharges. `WebhookSyncReason`, la seule énumération des tables qui vivait dans `data/webhook/`, rejoint les trois autres dans `WebhookEntities.kt`, où ses convertisseurs la trouvent.
- Sauvegarde : la clé `webhook_interval_hours`, toujours écrite à `null` et jamais lue depuis le retrait, sort du format avec l'accord du mainteneur, donné le 10/12/2026 comme le demande la skill `backup-maintainer`. Une ancienne sauvegarde qui la porte se restaure toujours, car la lecture ignore les clés inconnues (`backupJson`). Doni 1.0.0, qui restaure une sauvegarde sans la clé, laisse le réglage en place, comme avec la valeur nulle écrite jusque-là (lu dans `BackupImporter` au tag `v1.0.0`). `BackupWebhookIntervalKeyTest`, écrit d'abord sur `t02-sorties-donnees-tests`, vérifie qu'une sauvegarde portant la clé se décode et qu'une sauvegarde neuve ne l'écrit plus. La restauration sur un appareil, que demande aussi la skill, n'a pas été faite, faute d'appareil. Un commentaire de `BackupModels.kt` interdit de réutiliser la clé : les valeurs des anciennes sauvegardes atterriraient dans le nouveau champ. `BackupExporter` et `BackupImporter` perdent leur dépendance aux préférences des webhooks, et sept tests leur dernier argument.
- `network_security_config.xml` perd l'exception au trafic en clair vers `localhost` et `127.0.0.1`, arrivée avec les webhooks (`ed9d6f50`). Le code de l'appli ne contient plus aucune adresse en `http://`, hors espaces de noms XML (recherche du 08/12/2026), et la configuration interdit tout trafic en clair.
- La page Developer ne garde que le mode développeur et ce qu'il affiche. Le badge de confidentialité des réglages ne dépend plus que de l'accès des assistants IA, que T02 retire ensuite. Les textes anglais de la page sont réécrits ; leur seule traduction, en arabe, est retirée.
- Textes : 88 clés sont retirées de `strings_settings.xml` en anglais. Les 13 autres langues en avaient entre 82 et 87.
- Tests : 53 tests unitaires sont retirés, dans les six fichiers de `data/webhook/` et dans six cas de `SchedulerWorkRequestsTest` (le cas du scan des SMS reste). Deux tests instrumentés sont retirés (dix cas) ; `SchedulerPlacementBoundaryTest` ne cherche plus que `SmsScanManager`.
- Baselines : `app/lint-baseline.xml` perd 19 entrées sur les textes et l'exception retirés (1189 à 1170). `config/detekt/baseline.xml` perd les 38 entrées des fichiers retirés.
- Docs : `docs/webhooks.md` et `docs/handoff-webhook-port.md` sont retirés. `docs/architecture.md`, `docs/debug-demo-data.md`, `docs/backup-format.md` et une raison de `docs/architecture-baseline.md` sont corrigés. `docs/ios-parity-roadmap.md` garde un lien vers `docs/webhooks.md` : il part en T04 avec `iosApp/`, comme `captureWebhookLedger` du module `shared`, dont seule l'appli iOS se sert.
- Restent sans régénération possible ici, faute d'appareil : les profils de référence (`app/src/main/generated/baselineProfiles/`) nomment encore des classes retirées par T02, `ExchangeRateProvider` et les webhooks. Ce sont des noms de classes, sans adresse. Leur régénération demande un appareil (`docs/performance.md`).

### Accès des assistants IA : retiré

- Réglages › AI Features › « Connect Claude / ChatGPT », réservé à Pro, ouvrait les données du téléphone à des applis d'IA extérieures et au tableau de bord web de l'amont. Pendant une séance IA de 15 à 60 minutes, lancée dans l'appli ou par une tuile des réglages rapides, un service au premier plan gardait une connexion ouverte vers le relais de l'amont, `ai.pennywise.zynth.dev`. Les questions passaient par ce relais, et les réponses du téléphone repartaient par le même chemin : transactions (marchand, catégorie, montant, banque et quatre derniers chiffres du compte), soldes, abonnements, budgets et objectifs, sur tout l'historique et tous les profils. Le fournisseur de l'appli d'IA voyait ces réponses. Avec « Let AI apps make changes », l'appli pouvait aussi créer des catégories, des règles, des budgets et des objectifs, et reclasser des transactions. (Lu dans `docs/ai-access.md` et `strings_ai_access.xml` de `8e0147bd`.)
- Sont retirés : le paquet `aiaccess/` (huit fichiers : client du relais, service de séance, tuile, outils), l'écran et son ViewModel (`presentation/settings/aiaccess/`), les deux services du manifeste, l'icône de la tuile, la route de navigation, l'entrée de la page AI Features et sa ligne de recherche, et le dossier `relay/` (52 fichiers : le relais, le tableau de bord, leurs scripts et leurs tests). Les réglages de l'accès vivaient dans leur propre fichier de préférences, `ai_access`, hors sauvegarde : le format de sauvegarde ne change pas.
- `DeviceSecretBox` scellait le secret du téléphone auprès du relais sous une clé par défaut. Son seul autre appelant, la phrase de passe des sauvegardes dans un dossier, nomme toujours sa propre clé : la clé par défaut disparaît, et l'alias devient obligatoire.
- Le badge de confidentialité des réglages perd sa variante « Shared only where you turned it on », qui suivait la séance IA ; il s'affiche dès que la page est chargée. Les textes anglais de la page AI Features ne parlent plus que du chat sur l'appareil ; leur seule traduction, en arabe, est retirée. La réponse anglaise de la FAQ sur la confidentialité ne cite plus le relais. Cette phrase est arrivée avec `4d962e8c`, et aucune traduction de la réponse n'a changé depuis : aucune ne parle du relais.
- Permissions : `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_CONNECTED_DEVICE`, `CHANGE_NETWORK_STATE` et `ACCESS_NETWORK_STATE`, déclarées pour l'accès IA, restent jusqu'à T05, qui retire chacune avec le manifeste fusionné pour preuve. `ACCESS_NETWORK_STATE` sert encore au téléchargement du modèle (`ModelDownloader`, T04). `ktor-client-okhttp` reste aussi : `LicenseClient` s'en sert jusqu'à T03.
- Textes : 58 clés anglaises sont retirées avec `strings_ai_access.xml` (les 13 autres langues en avaient entre 51 et 56), ainsi que `ai_session_tile` et `settings_profile_privacy_pill_sharing`, qui n'existaient qu'en anglais.
- Tests : 93 tests unitaires sont retirés, dans les cinq fichiers de `aiaccess/`. `ArchitectureTest` ne compte plus `aiaccess` parmi les points d'entrée, car une règle qui ne trouve aucun fichier échoue. `config/architecture/package-edges.txt` perd huit arêtes : les six de `aiaccess`, `presentation -> aiaccess`, et `worker -> billing`, que le retrait des webhooks a rendue caduque (sortie de `PackageEdgeRatchetTest` dans la CI de `8e0147bd`). Les noms `aiaccess` des fixtures de ce test désignent des paquets fictifs et restent.
- Baselines : `app/lint-baseline.xml` perd 12 entrées sur les fichiers et les textes retirés (1170 à 1158). `config/detekt/baseline.xml` perd les 41 entrées des fichiers retirés.
- Docs : `docs/ai-access.md` et les deux ADR du relais, `0001-ai-access-via-blind-relay` et `0002-ai-access-via-worker-relay`, sont retirés. Les ADR 0001 et 0002 sur les objectifs, que cite `GoalEntities.kt`, n'ont plus d'homonymes. La section « AI access » de `GLOSSARY.md`, une ligne d'`AGENTS.md` et des mentions dans `docs/architecture.md`, `docs/rules.md`, `docs/backup-format.md`, `docs/debug-demo-data.md` et `renovate.json` sont corrigées. Restent pour T04 : `iosApp/` et le code `SharedRelay*` de `shared`, qui parlent toujours au relais, `docs/ios-parity-roadmap.md` et les passages de `docs/rules.md` sur l'iPhone. Restent pour T06 : `README.md` et `PRIVACY.md`. `docs/architecture-baseline.md`, relevé daté de l'amont, garde ses chiffres, et les profils de référence nomment encore les classes retirées.

### Contrôles de Doni

- `scripts/doni/forbidden-hosts.txt` liste les hôtes retirés, en commençant par `open.er-api.com`. À chaque commit, l'étape « Check APKs for removed hosts » du job App Compile y confronte les deux APK universels de debug. Témoin mesuré le 08/12/2026 sur les APK de `main` (`aa25913f`), d'avant le retrait : le contrôle trouve l'hôte dans `classes25.dex` des deux variantes et échoue.
- `check-apk-hosts.py` lit chaque entrée d'un APK, compressée ou non. Il échoue s'il y trouve un hôte retiré, en UTF-8 ou en UTF-16LE et quelle que soit la casse, ou un sous-domaine de cet hôte. Il refuse aussi ce qu'il ne peut pas lire : un APK sans dex, un fichier qui n'est pas un zip, un APK absent, une liste d'hôtes vide. Il est écrit en Python, avec la seule bibliothèque standard, parce que `grep -P` refuse la locale C : dans un tube, son erreur passe inaperçue et la recherche UTF-16 compte zéro résultat (mesuré le 07/12/2026). Ses 12 cas, écrits d'abord sur `t02-sorties-donnees-tests`, sont activés avec lui dans `test-checks.sh`.
- `ai.pennywise.zynth.dev` entre dans `forbidden-hosts.txt` avec le retrait du relais. Témoin mesuré le 10/12/2026 sur les mêmes APK de `main` (`aa25913f`) : le contrôle trouve l'hôte dans `classes18.dex` et `classes28.dex` des deux variantes et échoue.

### Suivi de T02

- `docs/doni/taches.md` : T02 passe « en attente » de sa preuve 2, la capture réseau que le collaborateur fait sur un vrai téléphone. La [demande #6](https://github.com/auceps-dev-team/Doni/pull/6) l'attend en brouillon et en donne le mode opératoire : APK de debug du dernier commit, « App Filter » de PCAPdroid sur l'appli, séance complète, résultat joint sans donnée personnelle. Le statut « en attente » rejoint la légende du tableau. La section T02 reçoit son bilan : la preuve 1 obtenue et la réserve sur Detekt, qui échoue toujours en silence (2457 points pondérés hors de la baseline, mesuré le 10/12/2026).
- Preuve 2, échec du 10/12/2026 : la capture du collaborateur sur l'APK standard de `a507d86e` montre deux connexions HTTPS de l'appli vers `firebaselogging.googleapis.com` (détail dans [#6](https://github.com/auceps-dev-team/Doni/pull/6)). Elles viennent de la télémétrie de Google Play Billing, et non du code que T02 retire. Mesuré par le collaborateur : `com.google.android.datatransport` n'arrive que par `com.android.billingclient:billing:9.1.0` (`./gradlew :app:dependencyInsight`), une dépendance de la seule variante standard, que T03 retire. L'adresse n'est jamais écrite d'un seul tenant : `classes35.dex` la porte en deux moitiés que la bibliothèque entrelace à l'exécution (`StringMerger`, lu dans `CCTDestination.java` de firebase-android-sdk). Le contrôle des APK, qui cherche une adresse entière, ne pouvait pas la voir.
- L'erreur venait de la fiche de T02 : sa preuve 2 exigeait « aucune connexion » sans nommer de variante, alors que T02 laisse la facturation à T03. Décidé par l'équipe le 10/12/2026 : la capture se refait sur l'APK F-Droid, qui n'embarque pas la facturation. Vérifié le 10/12/2026 dans les dex des dix APK de `a507d86e` : les cinq APK F-Droid n'ont ni classe `com.google.android.datatransport`, ni classe `com.android.billingclient`, ni l'une des deux moitiés de l'adresse, que les cinq APK standard ont toutes (les moitiés dans `classes35.dex`). `docs/doni/taches.md` l'écrit dans le tableau, la preuve et le bilan de T02.
- `docs/doni/taches.md`, suites de l'échec : la preuve de T03 exige aussi l'absence de `com.google.android.datatransport` dans `./gradlew :app:dependencies`, ainsi qu'une capture de l'APK standard une fois T02 fusionnée, d'où sa dépendance à T02 pour cette capture. Le garde-fou 2 de T07 interdit `com.google.android.datatransport` nommément, et le garde-fou 3 écrit sa limite : une liste d'adresses ne voit pas une adresse recomposée à l'exécution.
- Preuve 2 obtenue le 11/12/2026 sur l'APK F-Droid de `a507d86e`, dont le code est celui de la tête de la branche (seuls des `.md` changent depuis) : aucune connexion de l'appli (détail dans [#6](https://github.com/auceps-dev-team/Doni/pull/6)). Deux mesures indépendantes : PCAPdroid, filtré sur l'appli, le soir puis le matin, et le compteur réseau d'Android, qui n'a rien compté pour l'appli depuis son installation. La séance couvre le budget, les dépenses, une modification, un défi, un taux saisi et la relecture des SMS. Elle couvre aussi la capture d'une opération : `SmsProbeReceiver` passe un SMS inventé au vrai `processIncomingSms`, qui l'enregistre. Restent hors de la mesure la voie des notifications, faute d'accès sur le téléphone de test, et les noms résolus, que le DNS privé chiffre. `docs/doni/taches.md` : T02 passe « en cours », car il ne reste que la fusion ; son bilan reçoit la méthode, les heures et ces limites.

## Note - 2026-12-07 - T02, tests en attente

Branche `t02-sorties-donnees-tests` ([#3](https://github.com/auceps-dev-team/Doni/issues/3)). Les tests du contrôle des APK sont écrits avant le contrôle : `test-checks.sh` vérifiera que `check-apk-hosts.py` trouve un hôte retiré dans une entrée compressée, en UTF-16LE, en majuscules ou sous un sous-domaine, et dans le second APK d'une liste. Il vérifiera aussi que le contrôle laisse passer un domaine parent seul, comme `r2.dev` dans la liste des suffixes publics d'OkHttp. Enfin, le contrôle doit refuser ce qu'il ne peut pas lire : un APK sans dex, un fichier qui n'est pas un zip, un APK absent, aucun APK, une liste d'hôtes vide. Les APK de test sont fabriqués à la volée, avec des hôtes fictifs en `.test`. L'appel des tests est en attente ; le code de T02 l'active avec le contrôle.

Mesuré le 07/12/2026 sur un brouillon du contrôle : sans lui, les deux cas qui doivent passer échouent ; avec lui, les 12 cas passent. Quatre versions volontairement fautives sont chacune prises en défaut par leur propre cas : recherche en UTF-8 seulement, sensible à la casse, sans refus d'un APK sans dex, sans refus d'une liste vide. L'hôte du cas compressé n'apparaît pas dans les octets bruts du fichier : une recherche brute dans l'APK serait prise en défaut.

Ajouté le 10/12/2026 : `BackupWebhookIntervalKeyTest`, pour le retrait de la clé de sauvegarde `webhook_interval_hours`, accepté le même jour par le mainteneur. Une ancienne sauvegarde qui porte la clé, avec une valeur, doit toujours se décoder : ce cas passe déjà et doit continuer de passer. Une sauvegarde neuve ne doit plus écrire la clé : ce cas est en attente, sous `@Ignore`, car les tests de l'appli sont en JUnit 4, et le commit qui retire la clé l'active.

## Note - 2026-12-10 - Inventaire de PennyWise relevé dans le code

Branche `doc-inventaire-pennywise`, documentation seule : la version ne change pas. La liste « On garde » de `perimetre.md` ne nommait que six éléments. Un inventaire mesuré le 10/12/2026 dans le code de `a507d86e`, le dernier commit de code de T02, la remplace et corrige le plan ; choix validés le même jour. Un graphe du code (graphify) a servi de carte, chaque fait vient de la lecture du code.

- `docs/doni/perimetre.md` :
  - §5 : l'inventaire de ce qu'on garde, domaine par domaine, avec ce qu'il faut savoir et la tâche qui y touche. La ligne des contacts est vérifiée dans le code : `READ_CONTACTS` ne sert qu'au réglage UPI, et le partage d'une addition n'en dépend pas. Le pourboire de la variante F-Droid et la chouette de la mascotte rejoignent ce qu'on retire ; deux points à vérifier au retrait s'ajoutent ;
  - §4 : la ligne du crédit vise ce que Doni proposerait (D64), celle des envois exclut les exports que l'utilisateur déclenche (D63).
- `docs/doni/decisions.md` : D63, les exports à l'initiative de l'utilisateur respectent R1 ; D64, les prêts entre proches et le partage d'une addition ne sont pas du crédit ; D65, le moteur de la mascotte reste et la chouette part ; D66, les fonctions indiennes restent tant qu'elles ne demandent ni permission ni connexion. Une question s'ouvre, P14 : dessiner Doni dans le code du moteur avant la recherche d'antériorité (D55).
- `docs/doni/taches.md` :
  - T24, nouvelle tâche de phase 0 : une notification non lue entre dans la liste des messages non reconnus, la santé de la capture se juge sur l'accès aux notifications, et les textes cessent de parler des SMS. T05 en dépend : sans elle, le retrait de `READ_SMS` afficherait un problème permanent sur l'accueil, les défis et le bilan ;
  - T03 nomme les dix contrôles Pro, leurs traces visibles et le pourboire, et sa preuve teste chaque contrôle retiré ;
  - T04 coupe l'appel du scan des SMS au contexte du chat, et écrit ce qui reste ;
  - T05 retire le réglage UPI avec `READ_CONTACTS`, et sa fiche décide du sort du code des SMS ;
  - T06 retire la chouette et dépend de P14 ;
  - T10 et T17 à T22 partent de ce qui existe : textes français manquants, valeurs par défaut en roupies, alerte à 80 % de l'amont, budgets proposés à remplacer, aperçus de budget, étapes par marque contre les fermetures, saisie rapide, défis.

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
