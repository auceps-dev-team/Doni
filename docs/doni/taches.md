# Tâches

> Mis à jour le 11 décembre 2026. Pour travailler sur une tâche, suivez la marche à suivre de [CONTRIBUTING.md](../../CONTRIBUTING.md#4-la-marche-à-suivre) : ticket, fiche, branche, demande de fusion, preuve.
> Statuts : **à faire**, **en cours**, **en attente** (de la preuve qui manque, et de qui), **fait**, **bloqué** (avec la raison).
> Branche : chaque tâche travaille sur `tNN-nom-tests` (les tests, écrits d'abord) puis sur `tNN-nom` (le code) ; la colonne donne `tNN-nom`.
> Incrément : celui que la tâche ajoute à la version, selon la règle de [CONTRIBUTING.md](../../CONTRIBUTING.md#la-version-et-le-journal). Il est prévu ici et confirmé par la fiche de la tâche ; la version exacte dépend de l'ordre des fusions.

## Vue d'ensemble

| Phase | Quand | But |
|---|---|---|
| 0. Socle et préparation du test | Décembre 2026 à février 2027 | Un fork propre, sans fuite de données ni marque PennyWise, et les formats réels des opérateurs |
| 1. MVP | Quatre semaines après la décision de lancement (prévu en avril 2027) | Une appli installée par 20 jeunes pilotes |
| 2. Après le MVP | Pas encore planifié | Voir [perimetre.md](perimetre.md), §3 |

Écart avec le plan du 5 décembre 2026 : la semaine 1 du MVP prévoyait « fork et renommage ». Le relevé de l'amont (perimetre.md, §5) montre qu'il faut d'abord retirer sept fonctions, au moins quatre permissions (trois autres si plus rien ne s'en sert) et la marque. Ce travail passe en phase 0, avant le test, sans quoi le MVP ne tient pas en quatre semaines. Ce choix est validé (D49).

| ID | Tâche | Phase | Dépend de | Branche | Incrément | Statut |
|---|---|---|---|---|---|---|
| T01 | Importer PennyWise comme base du dépôt | 0 | D43, D44 | `t01-import-pennywise` | 1.0.0, la version de départ | fait le 07/12/2026, avec deux réserves (voir T01) |
| T02 | Couper toutes les sorties de données | 0 | T01 | `t02-sorties-donnees` | +0.1.0 | fait le 11/12/2026, avec deux réserves (voir T02) ([#3](https://github.com/auceps-dev-team/Doni/issues/3), [#6](https://github.com/auceps-dev-team/Doni/pull/6)) |
| T03 | Retirer l'offre Pro et Google Play Billing | 0 | T01 ; T02 pour la capture de sa preuve | `t03-offre-pro` | +0.1.0 | en cours, menée à plusieurs en briques ([#10](https://github.com/auceps-dev-team/Doni/issues/10)) |
| T04 | Retirer l'assistant IA, la voix, iOS et le site web | 0 | T01 | `t04-ia-ios-web` | +0.1.0 | à faire |
| T05 | Réduire les permissions au strict nécessaire | 0 | T02, T04, T24, D45 | `t05-permissions` | +0.1.0 | à faire |
| T06 | Donner à l'appli l'identité de Doni | 0 | T01, D46, D47 (domaine à fournir), D55, P14 | `t06-identite` | +0.1.0 | à faire |
| T07 | Poser les garde-fous automatiques | 0 | T01 pour commencer ; T02 à T05 pour finir (voir T07) | `t07-garde-fous` | +0.0.1 | à faire |
| T08 | Construire le collecteur des volontaires | 0 | D50, avis juridique | `t08-collecteur` | +0.1.0 | à faire |
| T09 | Relever les formats des quatre opérateurs | 0 | T08 | `t09-formats` | aucun (documentation) | à faire |
| T24 | Passer la capture des SMS aux notifications | 0 | T01 | `t24-capture-notifications` | +0.1.0 | à faire |
| T10 | Français et franc CFA | 1 · S1 | T06 | `t10-francais-xof` | +0.1.0 | à faire |
| T11 | Thème Doni, clair et sombre | 1 · S1 | T06 | `t11-theme` | +0.1.0 | à faire |
| T12 | Analyseur Orange Money CI | 1 · S2 | T09, D48 | `t12-orange-money` | +0.1.0 | à faire |
| T13 | Analyseur MTN MoMo CI | 1 · S2 | T09, D48 | `t13-mtn-momo` | +0.1.0 | à faire |
| T14 | Analyseur Wave CI | 1 · S2 | T09, D48 | `t14-wave` | +0.1.0 | à faire |
| T15 | Analyseur Moov Money CI | 1 · S2 | T09, D48 | `t15-moov-money` | +0.1.0 | à faire |
| T16 | Ligne de transaction modifiable | 1 · S2 | T10 | `t16-ligne-modifiable` | +0.1.0 | à faire |
| T17 | Plafonds par jour et par mois | 1 · S3 | T10 | `t17-plafonds` | +0.1.0 | à faire |
| T18 | Budget proposé selon l'historique | 1 · S3 | T17 | `t18-budget-propose` | +0.1.0 | à faire |
| T19 | Météo du budget | 1 · S3 | T11, T17, D51, D52 (seuils à fixer) | `t19-meteo` | +0.1.0 | à faire |
| T20 | Écran d'explication et fiabilité de la capture | 1 · S3 | T11 | `t20-explication-capture` | +0.1.0 | à faire |
| T21 | Saisie rapide du cash | 1 · S3 | T16 | `t21-saisie-cash` | +0.1.0 | à faire |
| T22 | Premiers défis d'épargne | 1 · S4 | T17 | `t22-defis` | +0.1.0 | à faire |
| T23 | Publication sur Google Play et pilote à 20 jeunes | 1 · S4 | Toutes les tâches de la phase 1 | `t23-publication` | +0.1.0 | à faire |

S1 à S4 désignent les quatre semaines du MVP. T24 a été ajoutée le 10/12/2026 par l'inventaire de PennyWise ([perimetre.md](perimetre.md), §5) : elle prend le numéro suivant et se range en phase 0, avant T05.

---

## Phase 0 — Socle et préparation du test

### T01 — Importer PennyWise comme base du dépôt

- **But** : faire de ce dépôt un fork en règle, qui garde l'historique de l'amont pour pouvoir en fusionner les corrections.
- **Livrable** :
  - `main` part de la dernière version publiée de PennyWise (v2.28.0, commit `6b3a1d0`, au 7 décembre 2026), avec la remote `upstream`, dont les tags sont rangés sous `upstream/` (CONTRIBUTING.md, §5) ;
  - la CI sur chaque commit de chaque branche, sans annulation. Les workflows qui ne peuvent pas passer ici sont retirés : `ios-tests.yml` attend un runner `xcode-27` que le dépôt n'a pas, `crowdin.yml` des secrets absents. Ce commit d'amorçage est poussé directement sur `main`, avant sa protection : c'est l'unique exception à la demande de fusion (choisie le 07/12/2026), pour que le premier commit de Doni soit vérifié par la CI de Doni et non par les workflows de l'amont ;
  - les contrôles de Doni (`doni.yml`, `scripts/doni/`) : note dans le journal, aucun test en attente hors d'une branche `-tests`, même version dans le build et le journal, chacun montré en échec sur une mauvaise entrée ;
  - la version 1.0.0 (`doniVersion`, dont `versionCode` se déduit) et `CHANGELOG.md` ;
  - le retrait de la chaîne de publication de l'amont, qui fixait la version autrement (D57) ;
  - les documents de Doni (ce guide remplace le `CONTRIBUTING.md` de l'amont), un préambule Doni en tête d'`AGENTS.md` et une mention de modification datée en tête du README (AGPL § 5) ;
  - la protection de `main` : demande de fusion obligatoire, CI verte et branche à jour exigées, fusion par commit de fusion seulement.
- **Preuve de fin** :
  1. la CI est entièrement verte sur chaque commit poussé, amorçage compris, et sur la demande de fusion (liens) ;
  2. `git merge-base --is-ancestor 6b3a1d0 main` réussit ;
  3. GitHub reconnaît lui-même la licence AGPL-3.0 du dépôt ;
  4. la protection de `main`, lue par l'API de GitHub, exige bien les vérifications prévues.
- **Bilan, mesuré le 07/12/2026** : fusionnée par la [demande #1](https://github.com/auceps-dev-team/Doni/pull/1), dont la description donne le lien vers la CI de chaque commit. Commit de fusion `cd8fd8c8`, entièrement vert, taggé `v1.0.0`.
  - Preuves 2 à 4 obtenues : `merge-base` renvoie 0 ; GitHub détecte « GNU Affero General Public License v3.0 » ; la protection exige `Check`, `Doni Checks`, `Upgrade Test (API 26)` et `Dependency Review (non-Gradle)`, une branche à jour, s'applique aussi à l'administrateur, et seule la fusion par commit de fusion est permise.
  - Réserve 1, preuve 1 : le commit d'amorçage n'a pas été entièrement vert. `Dependency Graph` a échoué, car la fonction était désactivée sur le dépôt ; elle a été activée depuis. `Coverage (advisory)` a été coupé à 20 minutes par manque de mémoire, corrigé par `b499671d`. Les commits suivants sont verts.
  - Réserve 2 : sur chaque commit, Detekt échoue en silence (2491 points pondérés hors baseline, hérités de l'amont), derrière un job vert. À traiter par T07.

### T02 — Couper toutes les sorties de données

- **But** : la règle R1. Aucune donnée ne quitte le téléphone.
- **Ticket** : [#3](https://github.com/auceps-dev-team/Doni/issues/3), avec la fiche et l'inventaire des sorties réseau mesuré le 07/12/2026 dans le code et dans les APK de `main`.
- **Livrable** : chaque retrait part du code, pas de `PRIVACY.md`, car l'amont peut avoir d'autres appels réseau que ceux qu'il documente. L'inventaire a corrigé la première liste :
  - retrait du signalement d'erreur d'analyse (`SmsReportUrlBuilder`), qui ouvre `pennywise.zynth.dev` avec le texte du message et l'expéditeur. La valeur de cette adresse reste, car `PRO_PAGE_URL` est construit dessus jusqu'à T03 ;
  - retrait du relais et de l'accès des assistants IA (`aiaccess/`, `relay/`, réglages associés) ;
  - retrait des webhooks, avec l'exception `localhost` au trafic en clair, qui ne servait qu'à eux ; leurs tables restent déclarées (D62) ;
  - retrait de l'appel aux taux de change en ligne (`open.er-api.com`) ; l'écran `feature:exchangerates` reste : il liste chaque paire des devises de l'utilisateur, et l'on y saisit ses propres taux.

  Le téléchargement du modèle d'IA et la voix passent en T04, qui retire le chat qu'ils servent : les couper ici laisserait un chat sans modèle possible. La licence et le lien Pro restent à T03. Le lien vers le guide et l'adresse imprimée sur les cartes de partage passent en T06 : ils mènent au site de l'amont sans envoyer aucune donnée, et relèvent donc de la marque, pas de la règle R1 (validé le 07/12/2026, [#3](https://github.com/auceps-dev-team/Doni/issues/3)).
- **Preuve de fin** :
  1. à chaque commit, un contrôle de la CI ne trouve ni `ai.pennywise.zynth.dev` ni `open.er-api.com` dans aucune entrée des deux APK de debug (standard et F-Droid). Son auto-test montre qu'il trouve une adresse cachée en UTF-8, en UTF-16LE ou dans une entrée compressée. Les APK de debug contiennent tout le code, sans réduction par R8, et la release n'ajoute ni dossier source ni dépendance (mesuré le 07/12/2026) : une adresse absente du debug l'est aussi de la release. `pennywise.zynth.dev` entre dans la liste quand T02, T03 et T06 sont fusionnées toutes les trois : la dernière des trois l'y ajoute ;
  2. une capture réseau sur un vrai téléphone avec un outil tiers (par exemple PCAPdroid), sur l'APK de debug F-Droid, pendant une séance complète (capture, modification, budget, défis), ne montre aucune connexion de l'appli. L'APK standard garde jusqu'à T03 la facturation de Google Play, qui envoie sa propre télémétrie : sa capture passe dans la preuve de T03 (décidé le 10/12/2026, voir le bilan).
- **Bilan, mesuré les 10 et 11/12/2026** : fusionnée par la [demande #6](https://github.com/auceps-dev-team/Doni/pull/6), dont la description donne le lien vers la CI de chaque commit. Commit de fusion `4cd831aa`, entièrement vert, taggé `v1.1.0`.
  - Preuve 1 obtenue : la CI est entièrement verte sur chaque commit poussé (liens dans #6). Sur `6c3737fb`, le contrôle lit 2066 entrées de l'APK standard et 1999 de l'APK F-Droid, sans aucun hôte interdit ; sur les APK de `main` d'avant les retraits (`aa25913f`), il trouve les deux hôtes et échoue. Sa limite, révélée par la preuve 2 : il cherche une adresse écrite d'un seul tenant, et ne voit pas celle qu'une bibliothèque recompose à l'exécution.
  - Preuve 2, échec sur l'APK standard : la capture du collaborateur (PCAPdroid, APK de `a507d86e`) montre deux connexions HTTPS de l'appli vers `firebaselogging.googleapis.com`, détaillées dans #6. Elles viennent de la télémétrie de Google Play Billing, pas du code que T02 retire. Mesuré par le collaborateur : `./gradlew :app:dependencyInsight` montre que `com.google.android.datatransport` n'arrive que par `com.android.billingclient:billing:9.1.0`, une dépendance de la seule variante standard, et `classes35.dex` porte l'adresse en deux moitiés que la bibliothèque entrelace à l'exécution (lu dans [`CCTDestination.java`](https://github.com/firebase/firebase-android-sdk/blob/main/transport/transport-backend-cct/src/main/java/com/google/android/datatransport/cct/CCTDestination.java), le 10/12/2026).
  - L'erreur venait de la fiche : la preuve 2 exigeait « aucune connexion » sans nommer de variante, alors que T02 laisse la facturation à T03. Sur l'APK standard, elle ne pouvait pas réussir. Décidé par l'équipe le 10/12/2026 : la capture se refait sur l'APK F-Droid, qui n'embarque pas la facturation, et celle de l'APK standard passe dans la preuve de T03. Condition vérifiée le 10/12/2026 par une recherche d'octets dans les 38 dex de chacun des dix APK de `a507d86e` : les cinq APK F-Droid n'ont ni classe `com.google.android.datatransport`, ni classe `com.android.billingclient`, ni l'une des deux moitiés de l'adresse ; les cinq APK standard ont les trois (les moitiés dans `classes35.dex`), ce qui recoupe la mesure du collaborateur.
  - Preuve 2 obtenue sur l'APK F-Droid : aucune connexion de l'appli, mesuré par le collaborateur du 10/12 à 23:41 au 11/12 à 10:44 (détail dans [le relevé du soir](https://github.com/auceps-dev-team/Doni/pull/6#issuecomment-7604979856) et [son complément](https://github.com/auceps-dev-team/Doni/pull/6#issuecomment-7617930829)). Téléphone Galaxy A15 sous Android 16 ; APK de debug F-Droid de `a507d86e` ([CI](https://github.com/auceps-dev-team/Doni/actions/runs/48526207835)), installé le 10/12 et jamais réinstallé. La mesure vaut pour la tête de la branche : de `a507d86e` à `1f9f95a7`, seuls quatre fichiers `.md` changent (mesuré le 11/12/2026).
  - La séance couvre chaque étape de la preuve : un budget et trois dépenses saisis, une dépense modifiée, un défi lancé, un taux saisi pour la paire EUR → USD, l'onglet de l'IA ouvert sans télécharger le modèle, l'appli fermée puis relancée, deux fois, et la relecture de tous les SMS du téléphone, dont aucun n'est reconnu. Pour la capture d'une opération, un SMS inventé au format HDFC passe par `SmsProbeReceiver`, le récepteur de debug, qui appelle le vrai `processIncomingSms` : l'appli l'analyse, l'enregistre et affiche son alerte. Ce chemin ne saute que le décodage du SMS par Android et l'assemblage des SMS en plusieurs parties, qui n'utilisent pas le réseau (lu dans `SmsBroadcastReceiver.onReceive`, le 11/12/2026). Le retrait du signalement se constate aussi à l'écran : ni « Signaler » dans les SMS non reconnus, ni « Signaler une erreur de lecture » dans le menu d'une dépense.
  - Deux mesures indépendantes. PCAPdroid, filtré sur l'appli, le soir à partir de 23:43:06 puis le matin de 09:51:02 à 10:01, ne montre aucune connexion de l'appli. Ses seules lignes, six « Inconnue » sans appli attribuée vers le DNS privé du téléphone (ports 53 et 853), apparaissent à chaque démarrage de capture. Le compteur réseau d'Android (`dumpsys netstats detail`), relevé cinq fois de 00:29 à 10:44, n'a aucune entrée pour l'appli depuis son installation. Il couvre ce que PCAPdroid n'a pas montré : les deux minutes d'avant la capture du soir, dont la création du compte et le premier scan des SMS, et la troisième séance du soir, capturée mais dont la liste n'a pas été relue. Ce compteur voit le trafic qui passe par le VPN : le même relevé compte celui des séances de l'APK standard, désinstallé depuis.
  - Réserve 1, preuve 2 : le DNS privé chiffre les requêtes (DNS sur TLS), si bien que la capture montre les connexions, pas les noms résolus. La voie des notifications d'applis bancaires (`BankNotificationListenerService`) n'est pas couverte : le téléphone de test n'a pas donné l'accès aux notifications, et PennyWise n'a aucun outil de debug pour y faire passer une notification fictive (mesuré le 11/12/2026 dans `app/src/debug`). Décidé le 11/12/2026 : T24, qui en fait la voie principale, construit cet outil et refait la capture sur cette voie.
  - Réserve 2 : Detekt échoue toujours en silence, avec 2457 points pondérés hors de la baseline (2491 lors de T01). À traiter par T07.

### T03 — Retirer l'offre Pro et Google Play Billing

- **But** : la règle R6. Tout est débloqué pour tout le monde.
- **Livrable** : retrait de la dépendance `billing-ktx`, des écrans de mise à niveau, des contrôles d'accès Pro, du serveur de licences (`billing/license/`, qui appelle `live.dodopayments.com`) et du lien vers la page Pro (`PRO_PAGE_URL`, sur `pennywise.zynth.dev`). La variante F-Droid de l'amont débloque déjà tout : elle sert de modèle. Le retrait comprend, mesuré le 10/12/2026 ([perimetre.md](perimetre.md), §5) :
  - les dix contrôles d'accès Pro : 3 règles, 1 import de relevé par mois, 100 lignes de CSV par mois, 1 modèle récurrent et 1 objectif actif (`FreeTierLimits`), la fusion de comptes, les voyages, le rapport PDF des bilans, les analyses par étiquette et par jour de la semaine, la sauvegarde programmée ;
  - leurs traces visibles : la feuille de mise à niveau, l'entrée Pro des réglages, l'anneau en pointillés de l'avatar de l'accueil ;
  - le pourboire de la variante F-Droid (`SupportDevelopment`), qui propose de payer en roupies par UPI le développeur de l'amont (D66).
- **Preuve de fin** : la permission `com.android.vending.BILLING`, qu'ajoute la bibliothèque de facturation, est absente du manifeste fusionné de release ; `billing` est absent de `./gradlew :app:dependencies`, comme `com.google.android.datatransport`, la télémétrie qu'elle tire avec elle ; le contrôle des APK de T02 interdit `live.dodopayments.com` et `test.dodopayments.com`, plus `pennywise.zynth.dev` si T02 et T06 sont déjà fusionnées ; une capture réseau de l'APK standard, faite comme la preuve 2 de T02 une fois T02 fusionnée, ne montre aucune connexion de l'appli (ajouté le 10/12/2026, après l'échec de la preuve 2 de T02 sur cet APK) ; un test par contrôle retiré montre que la fonction marche sans Pro.

### T04 — Retirer l'assistant IA, la voix, iOS et le site web

- **But** : réduire l'appli à son périmètre et alléger chaque fusion avec l'amont.
- **Livrable** :
  - retrait de LiteRT-LM et de l'écran de chat, avec le téléchargement du modèle (`ModelDownloader`, `ResumableFetch`) ; la table des messages du chat reste déclarée (D62) ;
  - le scan des SMS met à jour le contexte du chat : `SmsScanCleanup` appelle `llmRepository.updateSystemPrompt()`, avec un `LlmRepository` que lui passe `OptimizedSmsReaderWorker` (mesuré le 10/12/2026). L'appel et l'injection partent avec le chat ;
  - retrait de `ui/voice/`, dont la reconnaissance passe, après consentement, par un service en ligne. La saisie rapide (`presentation/add/`) se sert aussi de la voix et renvoie au chat quand le modèle est présent (lu dans le code le 07/12/2026) : elle perd ces deux chemins ;
  - retrait de `iosApp/` et de `pennywise-web/` (le workflow `ios-tests.yml` est déjà retiré en T01), avec le code de relais du module `shared` (`SharedRelay*`), dont seule l'appli iOS se sert (mesuré le 07/12/2026) ;
  - retrait des scripts de ces fonctions et de la promotion de PennyWise : `scripts/content-mine/`, `scripts/chat-eval/`, `scripts/check_qwen_chat_template.py`, `scripts/sync-ios-bank-logos.py`, et leurs mentions dans `renovate.json` et `docs/debug-demo-data.md` ;
  - `scripts/generate_android_launcher_icons.sh` lit l'icône de `iosApp/` : il est adapté ou retiré, en accord avec T06 ;
  - `parser-core` garde ses sources iOS : le test `IosCompatibilityTest` y protège la portabilité des analyseurs, ce qui garde possible une contribution vers l'amont (D54) ;
  - rien d'autre ne part avec le chat. Les aperçus, les bilans, les résumés, la conscience, les succès, les défis, le studio de partage et le moteur de la mascotte n'appellent pas l'IA (mesuré le 10/12/2026). La mascotte perd l'onglet du chat, dont elle est l'icône, et garde ses autres écrans (D65).
- **Preuve de fin** : `./init.sh` et la CI passent ; le contrôle des APK de T02 interdit le stockage du modèle (`pub-fcfb3ffddb184540a758a7fe68249908.r2.dev`, le nom complet, car `r2.dev` seul figure dans la liste des suffixes publics d'OkHttp) ; l'APK de release est plus léger (taille avant et après jointe).

### T05 — Réduire les permissions au strict nécessaire

- **But** : la règle R2, et la plus petite surface possible à expliquer à Google Play et aux utilisateurs.
- **Livrable** : retrait de `READ_SMS`, `RECEIVE_SMS`, `READ_CONTACTS` et `RECORD_AUDIO`, ainsi que de `INTERNET`, `CHANGE_NETWORK_STATE` et `FOREGROUND_SERVICE_CONNECTED_DEVICE` si plus rien ne s'en sert (D45). La liste finale est écrite dans le fichier de référence des garde-fous (T07). Mesuré le 10/12/2026 ([perimetre.md](perimetre.md), §5) :
  - `READ_CONTACTS` ne sert qu'au réglage qui remplace les identifiants UPI par le nom des contacts (`ContactsResolver`) : le réglage part avec la permission. Le partage d'une addition reste, sans permission (D64) ;
  - sans `READ_SMS`, la réception et le scan des SMS ne servent plus. La fiche de T05 décide s'ils partent ou restent pour les fusions avec l'amont (D46) ; ce que l'utilisateur en voit passe aux notifications en T24, qui doit donc être fusionnée avant.
- **Preuve de fin** : la sortie de `aapt dump permissions` (outil du SDK Android) sur l'APK de release correspond exactement à la liste de référence.

### T06 — Donner à l'appli l'identité de Doni

- **But** : respecter le `TRADEMARKS.md` de l'amont et préparer toute version installée par des tiers.
- **Livrable** :
  - `applicationId` définitif (D47 : impossible à changer après la publication sur Google Play) et nom « Doni » ;
  - icône provisoire tirée des illustrations de démonstration (D31) ;
  - textes visibles débarrassés de « PennyWise », sauf la mention « dérivé de PennyWise AI » dans l'écran « À propos » ;
  - retrait de la chouette de PennyWise, personnage de la mascotte (`MascotShape.Owl`). Le moteur reste (D65) ; ce qu'il montre à sa place dépend de P14 ([decisions.md](decisions.md), partie B) ;
  - les deux adresses `pennywise.zynth.dev` laissées par T02 : le lien vers le guide (`USER_GUIDE_URL`) est retiré ou remplacé, et l'adresse imprimée sur les cartes de partage (`SHARE_CARD_URL`) devient le domaine de Doni (D47), en une seule fois ;
  - réécriture pour Doni de `README.md` (qui garde d'ici là le texte de PennyWise, sous la mention de modification de T01), `PRIVACY.md`, `SECURITY.md` et `AGENTS.md`, et d'un `TRADEMARKS.md` propre à Doni (D55) ;
  - retrait de `fastlane/` (la fiche Play de PennyWise), de `funding.json`, de `.github/FUNDING.yml`, de `crowdin.yml` et de `crowdin/` (le workflow Crowdin est déjà retiré en T01) ;
  - adaptation à Doni des modèles de tickets et de demande de fusion de l'amont, en y intégrant la fiche de CONTRIBUTING.md ;
  - activation du signalement privé de vulnérabilités sur GitHub.
- **Preuve de fin** : `apkanalyzer` (outil du SDK Android) sur l'APK de release ne trouve « PennyWise » que dans la mention d'attribution ; le contrôle des APK de T02 interdit `pennywise.zynth.dev` si T02 et T03 sont déjà fusionnées ; une personne extérieure à l'équipe parcourt l'appli sans y voir l'ancienne marque.

### T07 — Poser les garde-fous automatiques

- **But** : qu'une règle non négociable ne dépende pas de la vigilance d'un relecteur, ni de celle de l'amont à chaque synchronisation.
- **Livrable**, dans la CI, à chaque demande de fusion :
  1. le manifeste fusionné de release ne contient que les permissions de la liste de référence ;
  2. aucune dépendance interdite : facturation, Firebase, analytics, rapport de plantage, publicité, et nommément `com.google.android.datatransport`, la télémétrie que la facturation de Google Play tire avec elle (preuve 2 de T02, 10/12/2026) ;
  3. aucune adresse réseau dans le code en dehors d'une courte liste autorisée. Une liste ne voit qu'une adresse écrite d'un seul tenant : celle de cette télémétrie est recomposée à l'exécution à partir de deux moitiés (mesuré le 10/12/2026 dans l'APK de `a507d86e`). Ce point ne remplace donc ni le point 2 ni une capture réseau ;
  4. aucun numéro de téléphone ivoirien ni adresse e-mail dans les tests, hormis les valeurs fictives communes (créées ici, utilisées par toutes les tâches suivantes) ;
  5. Detekt devient bloquant (D56) : il passe dans le job `Check` de `test.yml`, et `config/detekt/baseline.xml` garde les écarts de l'amont, pour que seuls les nouveaux échouent. Les seuils des règles de taille et de complexité (fichier, classe, fonction) sont relus et écrits dans `config/detekt/detekt.yml`. Mesuré le 07/12/2026 : Detekt échoue déjà sur le code de l'amont, avec 2491 points pondérés hors de la baseline (2505 et 2506 chez l'amont), et le job reste vert parce que son étape est en `continue-on-error`. La baseline est donc à refaire avant de le rendre bloquant ;
  6. chaque workflow de la CI se déclenche sur chaque push de chaque branche, sans annulation : une synchronisation avec l'amont ne doit pas rétablir ses filtres sans que la CI le remarque.
- **Calendrier** : la tâche commence dès maintenant par les points 4 et 6, qui ne dépendent d'aucun retrait. Les autres attendent l'état du code qu'ils figent (mesuré le 07/12/2026) :
  - point 2 : la facturation est encore une dépendance, jusqu'à T03 ;
  - point 3 : la liste autorisée serait calculée sur des adresses que T02, T03, T04 et T06 suppriment ;
  - point 5 : la baseline de Detekt compte 38 entrées liées aux webhooks, que T02 supprime ; elle se refait après les retraits ;
  - point 1 : la preuve ci-dessous suppose `READ_CONTACTS` absent du manifeste, ce que fait T05.
- **Preuve de fin** : chaque garde-fou a un test qui le fait échouer sur une entrée volontairement fautive. Une demande de fusion d'essai qui ajoute `READ_CONTACTS` est bloquée par la CI (lien vers l'exécution en échec).

### T08 — Construire le collecteur des volontaires

- **But** : obtenir de vrais messages des quatre opérateurs pendant le test de demande, sans mettre en danger les volontaires.
- **Livrable** : une petite appli autonome dans `tools/collecteur/`, indépendante du fork (D50).
  - Sa seule permission est l'accès aux notifications : ni `INTERNET`, ni SMS.
  - Elle n'enregistre que les notifications des applis que le volontaire coche (appli de l'opérateur, appli de messagerie).
  - Les chiffres sont remplacés au hasard sur le téléphone, en gardant la longueur et les séparateurs.
  - Le volontaire relit chaque message et peut en supprimer avant un export qu'il déclenche lui-même.
- **Préalable** : formulaire de consentement et avis du juriste sur le traitement de ces données (loi ivoirienne n° 2013-450, ARTCI).
- **Preuve de fin** : `aapt dump permissions` ne montre que l'accès aux notifications. Une personne autre que l'auteur relit trois exports et n'y trouve aucune donnée personnelle non masquée. Un volontaire fait la collecte seul sur son téléphone.

### T09 — Relever les formats des quatre opérateurs

- **But** : répondre aux hypothèses de [perimetre.md](perimetre.md), §6, avant d'écrire une ligne d'analyseur.
- **Livrable** : `docs/doni/formats-operateurs.md`. Pour chaque opérateur : la voie (notification de l'appli ou SMS), le paquet Android et l'expéditeur, une forme réécrite avec des valeurs fictives par type d'opération (paiement marchand, transfert envoyé, reçu, dépôt, retrait, facture, crédit téléphonique, frais, échec), le format des montants, le comportement avec deux SIM, la date du relevé et la version de l'appli. Les messages réels restent hors du dépôt.
- **Preuve de fin** : chaque forme décrite repose sur au moins deux messages réels venant d'au moins deux volontaires, comptés dans l'espace privé. Les cas non observés sont écrits comme tels (« non observé sur N opérations »), et non comme inexistants.

### T24 — Passer la capture des SMS aux notifications

- **But** : la règle R2 sans rien perdre. PennyWise est construit autour des SMS, que T05 cesse de lire ; ce qui en dépend doit d'abord marcher avec les notifications. Ajoutée le 10/12/2026 par l'inventaire de PennyWise ([perimetre.md](perimetre.md), §5), qui mesure chaque point ci-dessous dans le code.
- **Livrable** :
  - une notification qu'aucun analyseur ne lit entre dans la liste des messages non reconnus, où l'utilisateur peut lui apprendre un modèle (#279). Aujourd'hui, celle d'une appli bancaire connue est seulement notée dans `bank_notifications`, et celle d'une appli suivie (#994) n'y entre que si un modèle appris ou l'extracteur générique la lit ;
  - la santé de la capture se juge sur l'accès aux notifications. `trackingProblem` ne connaît que l'accès aux SMS et la restriction d'arrière-plan ; il sert à l'accueil, à l'écran et au widget des défis, au bilan et à son widget. Sans ce changement, ils afficheraient un problème permanent dès que T05 retire `READ_SMS` ;
  - les textes de l'écran de bienvenue (`OnBoarding`), de l'accueil, du bilan (`SmsCheckup`) et de l'accès en arrière-plan (`BackgroundAccess`) parlent des notifications, plus des SMS ;
  - un outil de debug qui fait passer une notification fictive par le vrai chemin de `BankNotificationListenerService`, comme `SmsProbeReceiver` le fait pour un SMS. PennyWise n'en a pas (mesuré le 11/12/2026 dans `app/src/debug`). Ce chemin est écrit dans `onNotificationPosted`, qui attend une `StatusBarNotification` : la fiche de T24 choisit comment l'atteindre. Sans cet outil, la voie des notifications ne se teste pas sur un téléphone ; la preuve 2 de T02 n'a pas pu la couvrir (décidé le 11/12/2026).

  Hors du périmètre, avec sa raison : l'extracteur générique (`GenericTransactionExtractor`) ne lit que l'anglais et les montants écrits « 1,234.56 ». L'adapter au français et au franc CFA demande les formats réels de T09 ; d'ici là, les analyseurs de T12 à T15 et les modèles appris couvrent les opérateurs. T24 juge l'accès accordé ou retiré ; l'alerte quand l'écoute s'arrête alors que l'accès reste accordé relève de T20.
- **Preuve de fin** : un test suit une notification fictive non lue jusqu'à la liste, puis jusqu'au modèle appris qui lit la suivante ; des tests de `trackingProblem` sans accès aux SMS. Sur un vrai téléphone sans permission SMS, une autre personne que l'auteur constate que l'accueil, les défis et le bilan ne signalent rien quand l'accès aux notifications est accordé, et signalent le problème quand il est retiré (captures jointes, sans donnée personnelle). Sur ce téléphone, la preuve 2 de T02 se refait sur la voie des notifications, avec l'APK de debug F-Droid. Pendant que l'outil de debug fait passer des notifications fictives, reconnues ou non, PCAPdroid filtré sur l'appli et le compteur réseau d'Android ne montrent aucune connexion de l'appli.

---

## Phase 1 — MVP

### T10 — Français et franc CFA

- **Livrable** : français par défaut ; `XOF` comme devise par défaut, affiché sans décimales (« 2 500 F ») ; respect des Hard Constraints 1 et 2 de l'amont (un montant porte toujours sa devise ; on n'additionne jamais deux devises). Le point de départ, mesuré le 10/12/2026 ([perimetre.md](perimetre.md), §5) :
  - il manque la traduction de 1 421 des 3 363 textes traduisibles de l'appli et de 79 de ses 148 pluriels (noms présents dans `values/`, absents de `values-fr-rFR/`), ainsi que des 5 textes de `feature:learnedcategories`. Les 157 textes de la conscience n'existent qu'en anglais et en arabe ;
  - le français est rangé sous `values-fr-rFR`. Lu dans la documentation d'Android : depuis Android 7, une langue sans dossier exact prend celui d'une autre région de la même langue, et un téléphone réglé en `fr_CH` reçoit `fr_FR` (<https://developer.android.com/guide/topics/resources/multilingual-support>, « Resource resolution examples ») ;
  - le code de l'appli écrit `"INR"` sur 78 lignes, dont 40 valeurs par défaut (16 dans les entités Room) et 15 replis (`?: "INR"`). Les valeurs par défaut des entités servent aussi à relire les anciennes sauvegardes (Hard Constraint 3) : on ne les change qu'en suivant le skill `backup-maintainer`.
- **Preuve de fin** : tests de `CurrencyFormatter` pour `XOF`, avec 0, 500, 1 000 000 et des montants négatifs. Un téléphone réglé en français (Côte d'Ivoire) affiche l'appli en français. Trois jeunes pilotes lisent les montants à voix haute sans hésiter.

### T11 — Thème Doni, clair et sombre

- **Livrable** : adaptation de `core:designsystem` aux valeurs de [perimetre.md](perimetre.md), §7 : fond crème unique, aucun dégradé, Anton et Rubik avec leur licence OFL, pastels de section, état appuyé avec décalage, mode sombre.
- **Preuve de fin** : contraste vérifié avec un outil tiers (niveau WCAG AA) pour chaque couple texte et fond, en clair comme en sombre, avec les résultats joints.

### T12 à T15 — Un analyseur par opérateur

Une tâche par opérateur : **T12** Orange Money CI, **T13** MTN MoMo CI, **T14** Wave CI, **T15** Moov Money CI. Elles suivent toutes la même méthode.

- **Livrable** :
  - un analyseur dans `parser-core/src/main/kotlin/com/pennywiseai/parser/core/bank/` qui étend `BankParser`, enregistré dans `BankParserFactory` à la bonne place dans l'ordre (cet ordre fait partie de la correction : voir `docs/adding-bank-parsers.md`) ;
  - le paquet de l'appli et son alias ajoutés dans `BankNotificationConfig`, avec leur test ;
  - des tests `ParserTestUtils` écrits à partir des formes de T09, un cas par type d'opération ;
  - **des cas qui ne doivent créer aucune transaction** : opération échouée, code de confirmation, message promotionnel qui contient un montant (« gagnez 5 000 F »), rappel de solde. Un analyseur qui crée une dépense à partir d'un échec réussit en silence : c'est le défaut qu'aucun utilisateur ne signalera ;
  - pour **T12** : vérifier que `OrangeMoneyJordanParser` et le nouvel analyseur ne se prennent jamais les messages l'un de l'autre ;
  - la documentation des banques prises en charge régénérée par `./scripts/update-supported-banks.sh`.
- **Preuve de fin** : les tests passent. Sur le téléphone d'un volontaire, une série d'opérations réelles consécutives est captée sans saisie, et c'est le volontaire qui compte, pas l'auteur. Le seuil de réussite est fixé avant le pilote.

### T16 — Ligne de transaction modifiable

- **Livrable** : commencer par relever ce que l'écran de modification de l'amont permet déjà (mesure jointe au ticket). Ajouter ensuite ce qui manque parmi marchand, produits achetés, lieu, montant et catégorie. Le lieu est un texte saisi à la main, sans permission de localisation.
- **Attention** : de nouveaux champs veulent dire une migration Room. Hard Constraint 3 de l'amont : chaque champ sauvegardé a une valeur par défaut. Hard Constraint 8 : la migration est jouée sur l'émulateur Android 8.
- **Preuve de fin** : test de migration sur API 26, et aller-retour sauvegarde puis restauration avec les nouveaux champs.

### T17 — Plafonds par jour et par mois

- **Livrable** : partir des budgets avec allocation par jour de l'amont. Plafond du jour et du mois, alerte locale à 80 % puis à 100 %. L'amont alerte déjà à 80 %, mais seulement tant que moins de 80 % de la période est écoulée, puis au dépassement (`MoneyAlertRules`, mesuré le 10/12/2026) : la fiche décide si cette condition reste.
- **Preuve de fin** : tests des cas limites : exactement 80 %, plafond à zéro, passage de minuit (fuseau `Africa/Abidjan`), dépense modifiée après coup, mois de 28 et de 31 jours. Alerte vue sur un vrai téléphone.

### T18 — Budget proposé selon l'historique

- **Livrable** : une règle simple, qu'on peut expliquer à l'utilisateur en une phrase, écrite dans le ticket avant de coder. Pas d'apprentissage automatique. On ne propose rien tant que l'historique est trop court. Elle remplace les budgets proposés de l'amont (`createSmartDefaults`), qui ne lisent pas l'historique : des montants fixes en roupies, multipliés par 0,012 hors de l'INR, soit 60 F pour les repas (mesuré le 10/12/2026). Les plafonds passés sont figés chaque mois (`budget_month_snapshots`) ; la dépense passée se lit dans les opérations.
- **Preuve de fin** : tests sur des historiques fictifs (régulier, irrégulier, presque vide). Les pilotes jugent la proposition raisonnable ou non ; leur réponse est notée.

### T19 — Météo du budget

- **Livrable** : les 6 états de [perimetre.md](perimetre.md), §7, calculés à partir des plafonds, avec les illustrations de démonstration (D51) remplaçables par celles du graphiste. L'état est aussi écrit en toutes lettres. Doni n'apparaît qu'aux grands moments (D28). Mesuré le 10/12/2026, l'amont calcule déjà le budget dépassé (`BudgetOver`) et le budget en voie de l'être, avec sa projection et la somme par jour qui permet d'y rester (`BudgetPace`).
- **Préalable** : les seuils de « grand soleil » et la définition de « dépense inhabituelle » (D52).
- **Preuve de fin** : tests de chaque passage d'un état à l'autre. Test de compréhension auprès de jeunes de 18 à 30 ans, sans explication : au moins 8 sur 10 comprennent que la pluie veut dire « plafond dépassé ».

### T20 — Écran d'explication et fiabilité de la capture

- **Livrable** :
  - l'écran d'explication avant l'accès aux notifications, avec le message de confiance : « Rien ne quitte ton téléphone. Pas de prêt. Pas d'accès à tes contacts. » ;
  - un guide de réglage contre les fermetures en arrière-plan, par marque (Tecno, Infinix, Samsung, Xiaomi), en s'appuyant sur une source tierce comme dontkillmyapp.com ;
  - une alerte quand l'écoute des notifications s'est arrêtée.

  Le point de départ, mesuré le 10/12/2026 : l'écran de l'accès en arrière-plan (`BackgroundAccess`) donne déjà une étape par marque (`DeviceOem` : Samsung, Xiaomi, Honor, Huawei, OnePlus, Oppo, Vivo, Asus, et Transsion pour Tecno, Infinix et itel), avec un lien vers le réglage quand il est connu. Seul le lien de Samsung est documenté par le fabricant, les autres viennent de la communauté (lu dans le commentaire de `DeviceOem`). Ses textes parlent des SMS jusqu'à T24. L'accès aux notifications est affiché dans les réglages et le bilan, mais rien n'alerte quand l'écoute s'arrête.
- **Preuve de fin** : alerte déclenchée sur un vrai Tecno ou Infinix après un arrêt forcé. L'écran d'explication est accepté par l'examen de Google Play (T23).

### T21 — Saisie rapide du cash

- **Livrable** : noter une dépense en espèces en deux gestes depuis l'accueil. L'amont offre déjà le bouton + de l'accueil, une feuille de saisie rapide, une tuile des réglages rapides et un widget « ajouter » (mesuré le 10/12/2026) : la tâche commence par compter les gestes que chacun demande.
- **Preuve de fin** : cinq pilotes y arrivent sans aide, et le temps est noté.

### T22 — Premiers défis d'épargne

- **Livrable** : dix défis écrits par l'équipe, dès 500 F, suivis sur le téléphone. Ni récompense en argent dans le MVP, ni crédit. Le format des défis est un fichier de contenu, pour accueillir plus tard ceux des partenaires. L'amont a deux sortes de défis, écrites dans le code (`ChallengeKind` : jours sans dépense, une semaine sans une catégorie), avec un widget et une célébration (mesuré le 10/12/2026) : les défis d'épargne s'y ajoutent.
- **Preuve de fin** : des pilotes terminent au moins un défi et le déclarent eux-mêmes (rien n'est suivi à distance).

### T23 — Publication sur Google Play et pilote à 20 jeunes

- **Livrable** :
  - la politique de confidentialité de Doni, avec la liste exacte des permissions ;
  - le formulaire « sécurité des données », cohérent avec le manifeste ;
  - la déclaration des fonctions financières ;
  - la fiche Play en français ;
  - la signature par Play App Signing : la clé d'envoi reste hors du dépôt (le `.gitignore` refuse déjà `play-store-key.json`), et sa garde est écrite ;
  - l'envoi vers Google Play, à construire : celui de l'amont (`scripts/upload-play.sh`) est retiré en T01 avec sa chaîne de publication ;
  - une piste de test fermé ouverte à 20 jeunes pilotes.
- **Préalable** : vérifier les exigences de test fermé selon le type de compte développeur ([perimetre.md](perimetre.md), §8).
- **Preuve de fin** : l'appli est acceptée par l'examen de Google Play, et 20 pilotes l'ont installée.
