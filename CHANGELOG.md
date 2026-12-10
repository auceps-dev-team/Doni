# Journal des modifications

Chaque commit de Doni écrit ici son entrée avant d'être commité, et son message la reprend. Les entrées les plus récentes sont en haut.

- `## [x.y.z] - AAAA-MM-JJ` : le commit change la version, la même que `doniVersion` dans `app/build.gradle.kts`. Une fonctionnalité ou une modification importante ajoute +0.1.0, une modification mineure du code ou des scripts +0.0.1.
- `## Note - AAAA-MM-JJ - sujet` : le commit ne change pas la version (documentation, commentaires…). La note détaille ce qui change et pourquoi.

Règles complètes : [CONTRIBUTING.md](CONTRIBUTING.md#la-version-et-le-journal). La CI vérifie que chaque commit touche ce fichier et que la version la plus récente ici est celle du build.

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

## Note - 2026-12-07 - T02, tests en attente

Branche `t02-sorties-donnees-tests` ([#3](https://github.com/auceps-dev-team/Doni/issues/3)). Les tests du contrôle des APK sont écrits avant le contrôle : `test-checks.sh` vérifiera que `check-apk-hosts.py` trouve un hôte retiré dans une entrée compressée, en UTF-16LE, en majuscules ou sous un sous-domaine, et dans le second APK d'une liste. Il vérifiera aussi que le contrôle laisse passer un domaine parent seul, comme `r2.dev` dans la liste des suffixes publics d'OkHttp. Enfin, le contrôle doit refuser ce qu'il ne peut pas lire : un APK sans dex, un fichier qui n'est pas un zip, un APK absent, aucun APK, une liste d'hôtes vide. Les APK de test sont fabriqués à la volée, avec des hôtes fictifs en `.test`. L'appel des tests est en attente ; le code de T02 l'active avec le contrôle.

Mesuré le 07/12/2026 sur un brouillon du contrôle : sans lui, les deux cas qui doivent passer échouent ; avec lui, les 12 cas passent. Quatre versions volontairement fautives sont chacune prises en défaut par leur propre cas : recherche en UTF-8 seulement, sensible à la casse, sans refus d'un APK sans dex, sans refus d'une liste vide. L'hôte du cas compressé n'apparaît pas dans les octets bruts du fichier : une recherche brute dans l'APK serait prise en défaut.

Ajouté le 10/12/2026 : `BackupWebhookIntervalKeyTest`, pour le retrait de la clé de sauvegarde `webhook_interval_hours`, accepté le même jour par le mainteneur. Une ancienne sauvegarde qui porte la clé, avec une valeur, doit toujours se décoder : ce cas passe déjà et doit continuer de passer. Une sauvegarde neuve ne doit plus écrire la clé : ce cas est en attente, sous `@Ignore`, car les tests de l'appli sont en JUnit 4, et le commit qui retire la clé l'active.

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
