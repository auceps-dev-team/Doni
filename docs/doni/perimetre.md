# Périmètre de développement

> Mis à jour le 10 décembre 2026. Les faits sur PennyWise viennent de deux relevés, le 7 et le 10 décembre ; le détail est au §5.

## 1. Doni en bref

- **Pour qui** : les jeunes de 18 à 30 ans en Côte d'Ivoire, étudiants et jeunes actifs.
- **Ce que fait l'appli** : elle note toute seule chaque opération Mobile Money (Orange Money, MTN MoMo, Wave, Moov Money) et bancaire à partir des notifications. Chaque ligne reste modifiable. L'appli fixe des plafonds de dépenses par jour et par mois, et aide à épargner par des défis.
- **Plateforme** : Android seulement, à partir d'Android 8, comme l'amont (`minSdk 26`).
- **Langue et monnaie** : français ; franc CFA, code ISO `XOF`, sans centimes.
- **Modèle** : 100 % gratuit pour l'utilisateur, financé par le sponsoring d'acteurs financiers, jamais par ses données.
- **Base de code** : un fork de PennyWise AI (AGPL-3.0), dont la dernière version publiée au 7 décembre 2026 est la v2.28.0.

## 2. Le MVP

Le MVP se développe en quatre semaines, une fois prise la décision de lancement à l'issue du test de demande (prévu en mars 2027). Le socle du fork se prépare avant, en phase 0 (voir [taches.md](taches.md)).

| Fonction | Détail | Décision |
|---|---|---|
| Capture par les notifications | Orange Money, MTN MoMo, Wave et Moov Money ; une ligne par achat, dépôt, retrait ou transfert | D2 |
| Ligne modifiable | Marchand, produits achetés, lieu (saisi à la main, sans géolocalisation), montant, catégorie | D2 |
| Plafonds | Par jour et par mois, avec une alerte avant le dépassement | D7 |
| Budget proposé | Calculé à partir des habitudes réelles | D7 |
| Météo du budget | Doni montre l'état du budget en 6 temps (voir §4) | D26, D34 |
| Saisie rapide du cash | Le cash n'apparaît dans aucune notification : il faut pouvoir le noter en deux gestes | D7 |
| Défis d'épargne | Une première série écrite par l'équipe, dès 500 F | D7 |
| Confiance | Écran d'explication avant l'accès aux notifications, guide de réglage contre les fermetures en arrière-plan, alerte si la capture s'arrête | D8 |

## 3. Après le MVP (prévu, pas encore planifié)

- Analyseurs bancaires, pour les banques choisies d'après les messages des volontaires.
- Gamification : séries, badges, Doni qui se dessine au fil de l'épargne (cinq étapes, D38), accessoires.
- Leçons courtes « au bon moment » : quand une opération est captée, quand le plafond approche. Le contenu vient de partenaires.
- Défis sponsorisés ouverts par un code partenaire.
- Comparateur de frais bancaires calculé sur le téléphone, à partir d'un fichier de tarifs au format du canevas harmonisé de la BCEAO.
- Mise en relation avec une banque, à la demande du jeune et seulement après un avis juridique (D14).
- Publication sur F-Droid : F-Droid construit l'appli lui-même à partir du code public, ce qui prouve à n'importe qui que l'appli publiée est bien ce code.
- Pistes non décidées : suivi des cotisations de tontine, saisie vocale du cash, portefeuille boursier fictif.

Si l'une de ces fonctions touche une règle non négociable (réseau, permission, mesure), elle demande d'abord une décision écrite. Les cas déjà repérés sont dans [decisions.md](decisions.md).

## 4. Hors périmètre

| Exclu | Raison |
|---|---|
| Crédit, prêt ou paiement fractionné proposés par Doni, même en récompense. Noter un prêt entre proches reste permis (D64). | Règle R3 (D8, D19) |
| Lecture des SMS par la permission `READ_SMS` | Google Play réserve cette permission à des exceptions accordées sur dossier et présentées comme temporaires ; ce n'est pas une base fiable |
| Contacts, journal d'appels, géolocalisation | Règle R2 : la confiance est le premier message de Doni (D19) |
| Offre Pro, achats intégrés, publicité ciblée | Règle R6 (D9) |
| Tout envoi de données hors du téléphone. Un export que l'utilisateur déclenche lui-même n'en est pas un (D63). | Règle R1 (D8) |
| Garder de l'argent ou faire des paiements | Doni suit l'argent, il n'en détient pas |
| iOS, application web | Android seulement |

## 5. Ce qu'on garde et ce qu'on retire de PennyWise

> **Deux relevés.** Le tableau « On retire » date du 7 décembre 2026 : il vient de la branche `main` de l'amont, juste après la v2.28.0 (arborescence de 3 593 fichiers, `settings.gradle.kts`, `app/build.gradle.kts`, `AndroidManifest.xml`, `BankNotificationListenerService.kt`, `relay/README.md`, `docs/webhooks.md` et `PRIVACY.md`). Ce qui y vient de `PRIVACY.md` est **lu dans la documentation de l'amont** et se vérifie dans le code au moment du retrait ; la ligne des contacts l'est déjà (10 décembre).
> L'inventaire « On garde » est **mesuré le 10 décembre 2026 dans le code** de `a507d86e`, le dernier commit de code de T02 : les sorties de données y sont déjà retirées, le reste est le code de l'amont. Les fichiers et les lignes de chaque fait sont dans la demande de fusion qui l'introduit. Il remplace la liste du 7 décembre, qui ne nommait que six éléments.

Le plan initial prévoyait « fork et renommage » en une semaine. L'amont a beaucoup grandi depuis le choix de PennyWise : appli iOS, relais pour les assistants IA, webhooks, offre Pro, IA embarquée. Le fork est donc d'abord un travail de **retrait**. Tout le reste est gardé par défaut, et une tâche qui y touche le dit.

L'appli compte 47 destinations de navigation, 10 widgets, 14 tâches de fond (`Worker`) et 33 tables. Le manifeste principal déclare 12 permissions, celui de la variante standard ajoute `BILLING`, et `AD_ID` est déjà retirée.

### On garde

| Domaine | Ce qui existe | À savoir | Tâche qui y touche |
|---|---|---|---|
| Capture | Notifications des applis bancaires connues : `BankNotificationListenerService`, liste blanche et alias de `BankNotificationConfig`, choix de l'analyseur par `BankParserFactory`, reprise après échec (`BankNotificationRetryWorker`), dédoublonnage avec les SMS | Le cœur de Doni. Une notification qu'aucun analyseur ne lit est seulement notée dans `bank_notifications`. | T12 à T15, T24 |
| Capture | Applis suivies, choisies par l'utilisateur (#994), et modèles appris (#279) : une notification lue par un modèle appris ou par l'extracteur générique est proposée, jamais enregistrée d'office | L'extracteur générique (`GenericTransactionExtractor`) ne lit que l'anglais et les montants écrits « 1,234.56 ». | T24 |
| Capture | Messages non reconnus et apprentissage d'un modèle (`TeachMessageSheet`, ouvert depuis leur liste) | Alimentés par les SMS et les applis suivies seulement. | T24 |
| Capture | Santé de la capture : bilan (`SmsCheckup`), accès en arrière-plan (`BackgroundAccess`), widget de bilan, carte de l'accueil, bandeau des défis | `trackingProblem` ne connaît que l'accès aux SMS et la restriction d'arrière-plan. L'accès aux notifications est affiché, sans alerte. | T24, T20 |
| Saisie | Formulaire d'ajout ; saisie rapide (feuille, activité, tuile des réglages rapides, widget « ajouter ») ; automatisation (`AddAutomationActivity`, qui ouvre le formulaire prérempli) ; texte partagé vers l'appli | La saisie rapide se sert aussi de la voix, retirée en T04. | T16, T21 |
| Saisie | Détail d'une opération : modification, reçus (photo, PDF), partage, groupes ; partage d'une addition (`SplitBill`) | Noms saisis ou choisis par le sélecteur de contacts du système, sans `READ_CONTACTS` (D64). | T16 |
| Organisation | Catégories, règles automatiques, étiquettes, catégories apprises (`feature:learnedcategories`), correspondances de marchands | Pro : 3 règles. | T03 |
| Plan | Budgets : groupes, périodes, allocation par jour, report du reste ; plafonds passés figés chaque mois (`budget_month_snapshots`) ; alertes à 80 %, tant que moins de 80 % de la période est écoulée, puis au dépassement ; alerte de solde bas (`MoneyAlertWorker`) | La base des plafonds. | T17, T19 |
| Plan | Budgets proposés (`createSmartDefaults`) | Montants fixes en roupies, multipliés par 0,012 hors de l'INR : 60 F pour les repas. L'historique n'est pas lu. | T18 |
| Plan | Factures et abonnements avec rappels ; opérations récurrentes | Pro : 1 modèle récurrent. | T03 |
| Plan | Objectifs, avec deux widgets | Pro : 1 objectif actif. | T03 |
| Plan | Défis « jours sans dépense » et « une semaine sans une catégorie », avec widget et célébration | Deux sortes, écrites dans le code. | T22 |
| Plan | Prêts et dettes entre proches, remboursements (D64) ; voyages | Pro : voyages. | T03 |
| Analyse | Analyses par catégorie, marchand, compte, étiquette et jour de la semaine ; calendrier des dépenses ; patrimoine ; historique des soldes ; cartes de crédit | Pro : étiquette et jour de la semaine. | T03 |
| Analyse | 10 sortes d'aperçus : budget dépassé, budget en voie de l'être (avec la somme par jour qui permet d'y rester), budgets tenus, hausse d'une catégorie, taux d'épargne, grosse dépense, prix d'un abonnement changé, utilisation d'une carte, mois que couvre l'argent disponible, factures à venir ; bilans de la semaine, du mois et de l'année ; résumés quotidien et hebdomadaire | Aucune IA. Pro : rapport PDF. | T03, T19 |
| Analyse | Conscience : une remarque après une opération captée, 8 sortes, limitée aux repas, aux loisirs et aux achats | Ses 157 textes existent en anglais et en arabe seulement. Base des leçons « au bon moment » (§3). | T10 |
| Engagement | 3 sortes de succès (opérations notées, mois suivis d'affilée, objectifs atteints) ; studio de partage | Base de la gamification (§3). La carte de partage imprime l'adresse de l'amont. | T06 |
| Ambiance | Moteur de la mascotte (humeurs, formes, regard), célébrations, apparence | Le personnage actuel est la chouette de PennyWise (D65, P14). | T06, T11 |
| Données | Sauvegarde chiffrée et restauration ; sauvegarde programmée dans un dossier choisi ; export CSV (D63) | Pro : sauvegarde programmée, CSV au-delà de 100 lignes par mois. | T03 |
| Données | Import de relevés : PDF de GPay, ICICI, Paytm, PhonePe et Slice ; XLSX et CSV de toute banque, par correspondance de colonnes (D66) | Pro : 1 import par mois. | T03 |
| Données | Profils, comptes, fusion de comptes en double, comptes ignorés ; plusieurs devises, avec des taux saisis à la main (`feature:exchangerates`) | Pro : fusion de comptes. | T03 |
| Sécurité | Verrouillage biométrique, montants masqués | | |
| Socle | Le module `parser-core` entier, y compris ses quelque 185 analyseurs étrangers | Kotlin pur et déjà testé. Les analyseurs étrangers ne servent qu'à leurs propres expéditeurs ; les garder facilite les fusions avec l'amont (D46). | T12 à T15 |
| Socle | `core:designsystem` | À adapter au thème Doni. | T11 |
| Socle | `shared` | Utilisé par l'appli Android ; son code de relais part avec iOS. | T04 |
| Socle | Les « Hard Constraints » d'`AGENTS.md`, `init.sh` et la CI de l'amont | Garde-fous déjà en place : un montant porte toujours sa devise, aucune donnée personnelle dans le code, migrations testées sur Android 8. Doni étend la CI à chaque commit de chaque branche et remplace la règle de version. | T01, T07 |

### On retire

| Élément | Où | Pourquoi | Origine du constat |
|---|---|---|---|
| **Signalement d'erreur d'analyse** | Bouton « report a parsing problem » | Il ouvre `pennywise.zynth.dev` avec le texte du message, l'expéditeur et un identifiant chiffré de l'appareil. Chez Doni, cela enverrait les messages Mobile Money des utilisateurs au serveur de l'auteur de PennyWise. Règle R1. | Lu dans `PRIVACY.md` |
| Accès des assistants IA (MCP) et relais | Dossier `relay/` (Worker Cloudflare), réglage « Connect Claude / ChatGPT » | Les réponses du téléphone transitent par un serveur. Règle R1. | `relay/README.md` |
| Webhooks | Réglages › Developer › Webhooks | Ils envoient des données financières vers une adresse externe. Règle R1, et c'est une fonction Pro. | `docs/webhooks.md` |
| Assistant IA embarqué | Dépendance LiteRT-LM, modèle Qwen 2.5 d'environ 1,5 Go téléchargé | Hors périmètre ; téléchargement lourd. | `build.gradle.kts`, `PRIVACY.md` |
| Saisie vocale du chat | `ui/voice/VoiceInput.kt`, permission `RECORD_AUDIO` | Elle sert l'assistant retiré, et la voix « en ligne » passe par un service tiers. | Code, `PRIVACY.md` |
| Taux de change en ligne | `ExchangeRateProvider`, appel à `open.er-api.com`. L'écran `feature:exchangerates` reste : il liste chaque paire des devises de l'utilisateur, et l'on y saisit ses propres taux. | Règle R1, et le franc CFA est à parité fixe avec l'euro. | `PRIVACY.md`, puis le code (mesuré le 07/12/2026, [#3](https://github.com/auceps-dev-team/Doni/issues/3)) |
| Offre Pro et Google Play Billing | Dépendance `billing-ktx` (variante standard) | Règle R6 (D9). | `build.gradle.kts` |
| Lecture des SMS | Permissions `READ_SMS`, `RECEIVE_SMS` | Règle R2 et politique de Google Play. | Manifeste |
| Noms des contacts à la place des identifiants UPI | Permission `READ_CONTACTS`, qui ne sert qu'à ce réglage indien, désactivé par défaut (`ContactsResolver`). Le partage d'une addition n'en dépend pas (D64). | Règle R2. | Manifeste, `PRIVACY.md`, puis le code (mesuré le 10/12/2026) |
| Pourboire de la variante F-Droid | `SupportDevelopment` : copier l'identifiant UPI du développeur de l'amont, ou le payer en roupies par UPI, depuis les réglages, l'export, la gestion des comptes et l'import de relevés | Un paiement à l'amont, sous sa marque, sans objet pour Doni ; il part avec l'offre Pro (D66). | Code (mesuré le 10/12/2026) |
| Appli iOS et site web | `iosApp/`, `pennywise-web/` ; le workflow `ios-tests.yml` est déjà retiré (T01) | Doni est Android seulement. | Arborescence |
| Scripts des fonctions retirées | `scripts/content-mine/` (brouillons de messages promotionnels pour PennyWise), `scripts/chat-eval/` et `scripts/check_qwen_chat_template.py` (assistant IA), `scripts/sync-ios-bank-logos.py` (iOS) | Ils servent des fonctions ou une promotion que Doni n'a pas. | Relevé des en-têtes le 07/12/2026 |
| Marque PennyWise | Nom, logo, bannière, chouette de la mascotte (`MascotShape.Owl`, D65), `fastlane/` (fiche Play), `funding.json`, `.github/FUNDING.yml`, `crowdin.yml` et `crowdin/` ; le workflow Crowdin est déjà retiré (T01) | `TRADEMARKS.md` de l'amont. | Arborescence ; la chouette, dans le code (mesuré le 10/12/2026) |
| Chaîne de publication de PennyWise | `scripts/release.sh`, `scripts/release-notes/`, `scripts/upload-play.sh`, `scripts/test-release-guard.sh`, `docs/RELEASE.md` : **retirés en T01** | Elle fixait la version elle-même, contrairement à la règle de version de Doni (D57). La publication de Doni vient avec T23. | Code |

**À vérifier au moment du retrait**

- `INTERNET`, `CHANGE_NETWORK_STATE` et `FOREGROUND_SERVICE_CONNECTED_DEVICE` servent-elles encore à autre chose qu'aux fonctions retirées ? Si ce n'est pas le cas, le MVP se passe de toute permission réseau (D45).
- Les mises à jour intégrées de Google Play (variante standard) passent par les services Play : il faut confirmer qu'elles n'exigent pas la permission `INTERNET` dans l'appli.
- Le parseur `OrangeMoneyJordanParser` existe déjà dans l'amont : il ne doit jamais prendre en charge un message ivoirien, et inversement (T12).
- Le sélecteur de contacts du partage d'une addition marche sans `READ_CONTACTS` d'après le code : à confirmer sur un appareil après T05.
- Les permissions que les bibliothèques ajoutent au manifeste fusionné ne figurent pas dans l'inventaire du 10 décembre : la preuve de T05 les lit sur l'APK.

## 6. Hypothèses à mesurer avant d'écrire les analyseurs

Toute la capture repose sur des faits que personne n'a encore mesurés. Le relevé des formats (T09) doit y répondre :

1. Chaque opérateur affiche-t-il une notification pour chaque opération, et par quelle voie : la notification de sa propre appli, ou un SMS affiché par l'appli de messagerie ?
2. Si c'est un SMS : peut-on le lire depuis la notification de l'appli de messagerie, et Google Play l'accepte-t-il sans l'exception réservée aux SMS ? C'est une question de politique, à trancher avant T12 à T15 (D48).
3. Que contient le texte : montant, marchand, solde, frais, référence ? Comment s'écrivent les montants (espaces, points, rien) ?
4. Que se passe-t-il sur un téléphone à deux SIM ?
5. À quelle fréquence Tecno, Infinix, Samsung et Xiaomi arrêtent-ils l'écoute des notifications en arrière-plan ?

## 7. Identité visuelle utile au code

Fichiers de la mascotte : en attendant ceux du graphiste, l'appli utilise les illustrations de démonstration (D31). Le code doit permettre de les remplacer sans changer les écrans.

### La météo du budget (D26, D34)

| État | Quand | Couleur de Doni |
|---|---|---|
| Grand soleil | Sous le plafond plusieurs jours de suite (nombre à fixer, D52) | Noir `#0B0A0C` |
| Beau temps | Dans le budget du jour | Noir `#0B0A0C` |
| Nuageux | 80 % du plafond utilisé | Gris anthracite `#57525E` |
| Pluie | Plafond dépassé | Bleu pâle `#A9CBF0`, yeux bleu nuit `#1E2B47` |
| Orage | Dépense inhabituelle (définition à fixer, D52) | Violet nuit `#3F2E66` |
| Arc-en-ciel | Retour sous le plafond après la pluie | Noir `#0B0A0C` |

- La météo se lit sur la couleur, le regard et l'animation, et l'état est aussi écrit en toutes lettres : **la couleur n'est jamais le seul signal**.
- Le ton reste bienveillant, sans jamais culpabiliser : « Pas grave : demain, vise 3 800 F et le soleil revient. »
- **Doni reste rare** (D28) : il n'apparaît qu'aux grands moments (météo de l'accueil, bienvenue, palier atteint, défi réussi, alerte douce). Ailleurs, on utilise les icônes secondaires.

### Thème

| Élément | Valeur | Décision |
|---|---|---|
| Fond, mode clair | Un seul fond pour toute l'appli : crème `#FFFAEE` | D40 |
| Dégradés | Aucun : ni sur Doni, ni sur les fonds, ni en marketing | D39 |
| Pastels de section | Rose `#FFA0FA` (accueil, météo), ciel `#80DFFF` (épargne), soleil `#FFF27F` (défis, moments clés). Ils servent à l'état appuyé et à quelques repères : icône active, pastille de titre, barres de progression, tuile de Doni. Un bouton appuyé s'enfonce aussi (décalage). | D40 |
| Couleurs d'interface | Rose Doni `#FF6F8E`, Pastèque `#C42D55`, Violet Lagune `#6B4EE6`, Menthe Fraîche `#7FD6B8`, Citron `#FFE27A`, Encre `#1B1020` | D30 |
| Polices | Titres en Anton, texte et montants en Rubik. Licence OFL : joindre le texte de la licence avec les fichiers de police. | D30 |
| Mode sombre | Fond `#16111A`, cartes `#262030`, textes et contours crème ; Doni devient crème `#FFFAEE` aux yeux noirs ; les boutons principaux sont crème avec un texte encre. Les couleurs météo sont à revérifier sur fond sombre, le gris du nuageux étant le plus faible. | D41 |

Bleu Pluie `#8EC5FF` et Brume `#D9CFE6`, prévus par D30 pour la météo, sont remplacés par les couleurs de D34.

## 8. Contraintes de Google Play

> Lu dans le dossier projet (relevé du 5 décembre 2026), à revérifier au moment de la publication : <https://support.google.com/googleplay/android-developer/answer/9047303>, <https://support.google.com/googleplay/android-developer/answer/10144311>, <https://support.google.com/googleplay/android-developer/answer/9876821>.

- Écran d'explication visible avant l'accès aux notifications (« prominent disclosure »).
- Déclaration des fonctions financières dans la Play Console.
- Politique de confidentialité, et formulaire « sécurité des données » cohérent avec le manifeste.
- Interdiction de vendre des données personnelles ou sensibles.
- Exigences de test fermé avant la mise en production : elles dépendent du type de compte développeur (personnel ou organisation) et peuvent imposer un délai. À vérifier avant de caler la date de T23.
