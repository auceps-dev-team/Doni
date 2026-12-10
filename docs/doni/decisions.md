# Décisions

> Mis à jour le 10 décembre 2026.
> Partie A : décisions validées qui encadrent le code. Celles du dossier projet gardent leur numéro (D1, D2…) ; les suivantes, prises pour le développement, continuent la série à partir de D43.
> Partie B : ce qui reste à préciser. Une nouvelle question reçoit un numéro provisoire (P14, P15…), puis le numéro D suivant une fois validée.

## A. Décisions validées

### Issues du dossier projet

| N° | Décision | Effet sur le code |
|---|---|---|
| D2 | La capture se fait en écoutant les notifications, quel que soit l'opérateur. Chaque ligne reste entièrement modifiable (marchand, produits, lieu, montant). | `NotificationListenerService`, analyseurs par opérateur, écran de modification (T12 à T16). |
| D3 | Doni part d'un code ouvert existant : PennyWise AI (AGPL-3.0). | Fork, licence AGPL-3.0 pour tout le dépôt (T01). |
| D7 | Pile technique et périmètre validés : PennyWise pour le noyau ; comparateur, leçons et mise en relation après le MVP. | [perimetre.md](perimetre.md), §2 et §3. |
| D8 | Aucune donnée de transaction vendue ni transmise. Un contact n'est transmis à une banque qu'à la demande du jeune. Les contenus sponsorisés sont signalés. Aucune promotion du crédit. Les fonctions financières sont déclarées sur Google Play. | Règles R1, R3, R4 et R7 de [CONTRIBUTING.md](../../CONTRIBUTING.md#2-les-règles-non-négociables). |
| D9 | 100 % gratuit pour les jeunes, sans option Pro. | Règle R6 ; retrait de l'offre Pro de l'amont (T03). |
| D14 | La mise en relation payante attend un avis juridique. | Pas de mise en relation dans le MVP. |
| D17 | Pour les sponsors, on mesure les défis et les codes, jamais les personnes. | Règle R5 ; méthode de mesure : D53. |
| D19 | La confiance est le premier message : pas de prêt, pas de contacts, rien ne quitte le téléphone. Jamais de crédit, même en récompense. | Règles R1 à R3 ; texte de l'écran d'explication (T20). |
| D26 | Doni est la météo du budget, en 6 états. | T19. |
| D28 | Doni reste rare : il n'apparaît qu'aux grands moments. | T19 et tous les écrans. |
| D30 | Titres en Anton, texte en Rubik ; couleurs d'interface nommées. Les couleurs météo de D30 sont remplacées par D34. | T11. |
| D31 | Les illustrations actuelles servent aux démonstrations ; la mascotte de production viendra d'un graphiste. | Fichiers de la mascotte remplaçables (T06, T19). |
| D33 | Doni est une silhouette : nuage plein, sans contour, sans bouche ni pupille, deux yeux crème ovales. | Fichiers de la mascotte. |
| D34 | La couleur du nuage dit la météo : noir par défaut, gris au nuageux, bleu pâle à la pluie, violet nuit à l'orage. | [perimetre.md](perimetre.md), §7 ; T19. |
| D38 | Doni grandit en cinq étapes (goutte, petit nuage, nuage complet, bras, jambes) ; ses membres sont des traits fins noirs. | Après le MVP (gamification). |
| D39 | Aucun dégradé, nulle part. | T11. |
| D40 | Un seul fond crème `#FFFAEE` pour toute l'appli ; les pastels servent à l'état appuyé et à quelques repères ; un bouton appuyé s'enfonce aussi. | T11. |
| D41 | En mode sombre, Doni devient crème aux yeux noirs. | T11. |

### Prises pour le développement, validées le 7 décembre 2026

D43 à D55 sont les propositions P1 à P13 de la première version de ce document, dans le même ordre (P1 devient D43, P13 devient D55).

| N° | Décision | Effet sur le code |
|---|---|---|
| D43 | Le dépôt fait foi pour le développement (périmètre, tâches, décisions techniques). Le dossier projet garde le reste et renvoie ici. Cela complète D32 (« tout élément validé va dans le dossier Drive »), qui date d'avant le dépôt. | `docs/doni/`. |
| D44 | Le fork démarre sur la dernière version publiée de PennyWise (v2.28.0, commit `6b3a1d0`, au 7 décembre 2026), importée avec son historique pour pouvoir fusionner ses corrections. | T01. |
| D45 | Le MVP se passe de toute permission réseau si rien de ce qui reste n'en a besoin (vérifié en T05). Le manifeste devient une preuve que n'importe qui peut lire. Le comparateur, qui devra télécharger un fichier de tarifs, demandera plus tard une décision dédiée. | T05. |
| D46 | On ne renomme dans le code de l'amont que ce que voit l'utilisateur : `applicationId`, nom, icônes, textes, fiche Play. On garde les paquets Kotlin `com.pennywiseai.*` et les analyseurs étrangers, pour que les fusions avec l'amont restent possibles. À confirmer avec le juriste lors de l'examen de la marque (D55). | T06. |
| D47 | L'`applicationId` a la forme `<domaine d'Auceps à l'envers>.doni`. Il est définitif dès la première publication sur Google Play. | T06 ; le domaine reste à fournir (partie B). |
| D48 | Lire dans la notification de l'appli de messagerie le SMS d'un opérateur se décide après T09, une fois relues les règles de Google Play sur l'accès aux notifications et sur les SMS, avec les liens joints. | T12 à T15 (partie B). |
| D49 | On code avant le test de demande pour la phase 0 seulement. T08 et T09 servent au test lui-même ; T01 à T07 représentent plus de travail que le MVP en quatre semaines ne peut en absorber ([perimetre.md](perimetre.md), §5). | Phase 0 de [taches.md](taches.md). |
| D50 | Le collecteur des volontaires est une petite appli à part, avec le seul accès aux notifications : vite faite, facile à relire, sans dépendre du nettoyage du fork. | T08. |
| D51 | La météo entre dans le MVP avec les illustrations de démonstration (D31), dans des fichiers remplaçables. | T19. |
| D52 | « Plusieurs jours de suite » (grand soleil) et « dépense inhabituelle » (orage) suivent une règle simple, que Doni peut expliquer en une phrase, fixée avant T19. | T19 (partie B). |
| D53 | Les défis sponsorisés terminés se comptent sans suivre personne ni rien envoyer. Trois pistes à comparer : le jeune montre un code au partenaire, qui compte lui-même ; le partenaire déclare les comptes ouverts avec le code ; ou l'envoi volontaire d'un compteur anonyme. Cette dernière serait une exception à la règle R1 et demanderait une décision explicite. | Après le MVP (partie B). |
| D54 | Les analyseurs ivoiriens sont proposés à PennyWise après le MVP. Le code est public de toute façon (AGPL), la relecture de l'amont l'améliore, et le fork diverge moins. | Après le MVP. |
| D55 | La marque Doni est protégée par un `TRADEMARKS.md` propre à Doni, sur le modèle de PennyWise, qui exclut de la licence le nom, le logo et la mascotte. On le publie après la recherche d'antériorité à l'OAPI ; d'ici là, aucun fichier source de la mascotte dans le dépôt. | T06. |

### Les règles de développement, posées le 7 décembre 2026

Leur mode d'emploi est au §4 de [CONTRIBUTING.md](../../CONTRIBUTING.md#4-la-marche-à-suivre).

| N° | Décision | Effet sur le code |
|---|---|---|
| D56 | Un code d'expert : clair, concis, qui va à l'essentiel sans ajout inutile ; des commentaires qui expliquent, bien rédigés ; ni god file ni nœud. | Detekt bloquant contre les fichiers et fonctions trop gros ou trop complexes (T07). |
| D57 | Doni commence en 1.0.0. Une nouvelle fonctionnalité ou une modification importante ajoute +0.1.0 ; une modification ou un changement mineur dans les scripts, +0.0.1. Les autres changements (documentation, commentaires…) ne changent pas la version mais écrivent une note détaillée avant le commit, dans `CHANGELOG.md`. | `doniVersion` dans `app/build.gradle.kts`, `CHANGELOG.md`, contrôles `check-version.sh` et `check-changelog.sh` (T01). La chaîne de publication de PennyWise (`scripts/release.sh`), qui gérait la version autrement, est retirée. |
| D58 | Aucune supposition : tout est vérifié dans le code ou dans une source fiable. Chaque ressource est utilisée au mieux : la mémoire, le dépôt, les tests. | Mention « mesuré » ou « lu » dans les commentaires, commits et tickets. |
| D59 | Une branche par tâche, avec une branche dédiée pour ses tests, écrits d'abord et mis en attente jusqu'au code. | Branches `tNN-nom-tests` et `tNN-nom` ; contrôle `check-pending-tests.sh` (T01). |
| D60 | Chaque commit passe par une CI complète, qui doit obligatoirement être verte dans sa totalité. | Tous les workflows sur chaque push de chaque branche, sans annulation ; un commit par push (T01). |
| D61 | Les quatre questions d'expertise définissent la marche à suivre avant chaque tâche. | La fiche du ticket. |

### Prises en cours de tâche

| N° | Décision | Effet sur le code |
|---|---|---|
| D62 | Retirer une fonction retire son code, pas ses tables : le schéma de la base reste celui de l'amont (version 75), sans migration. Les migrations que PennyWise ajoutera se fusionnent ainsi sans renumérotation (D44). Ces tables ne contiennent aucune donnée de Doni, qui n'est pas publiée et dont l'`applicationId` change en T06 (D47). Validée le 7 décembre 2026, au départ de T02 ([#3](https://github.com/auceps-dev-team/Doni/issues/3)). | Les classes d'entité des fonctions retirées restent, avec un commentaire qui renvoie à D62 : les webhooks (T02), les messages du chat (T04). |
| D63 | Un export que l'utilisateur déclenche lui-même respecte la règle R1 : fichier CSV, fichier de sauvegarde, rapport PDF, image du studio de partage. Le fichier part là où l'utilisateur le choisit, par la feuille de partage ou le sélecteur de fichiers du système ; Doni n'envoie rien de lui-même. La sauvegarde programmée écrit dans un dossier choisi avec ce sélecteur : si ce dossier est synchronisé avec un service en ligne, c'est le choix explicite de l'utilisateur. Validée le 10 décembre 2026, avec l'inventaire de PennyWise ([perimetre.md](perimetre.md), §5). | Ces exports restent. T03 ouvre à tous ceux que l'offre Pro limite : le CSV au-delà de 100 lignes par mois, le rapport PDF, la sauvegarde programmée. |
| D64 | Noter un prêt ou une dette entre proches, un remboursement ou le partage d'une addition ne propose aucun crédit : la règle R3 vise un prêt que Doni proposerait, mettrait en avant ou donnerait en récompense. Ces fonctions restent. Le partage d'une addition prend un nom saisi à la main, ou choisi dans le sélecteur de contacts du système, qui ne transmet que le contact choisi, sans `READ_CONTACTS`. Validée le 10 décembre 2026, avec l'inventaire. | Les prêts (`Loans`), les remboursements (`Reimbursements`) et le partage d'une addition (`SplitBill`) restent ; [perimetre.md](perimetre.md), §4, précise la ligne du crédit. Le sélecteur sans permission est lu dans le code, à confirmer sur un appareil après T05. |
| D65 | Le moteur de la mascotte de PennyWise (`ui/components/mascot/` : humeurs, clignements, regard, formes) est du code sous AGPL : il reste et prendra l'apparence de Doni. Son personnage actuel, la chouette de PennyWise (`MascotShape.Owl`), relève de la marque de l'amont. La mention MIT d'open-bot-avatar, dont viennent les constantes de rythme, reste dans `MascotPose.kt`. Validée le 10 décembre 2026, avec l'inventaire. | T06 retire la chouette. Le moment où Doni est dessiné dans le moteur dépend de P14 (partie B). La mascotte apparaît aujourd'hui dans onze fichiers d'écran (budgets, objectifs, défis, abonnements, reçus, conscience…), en plus de l'onglet du chat que retire T04 et de l'écran d'essai du mode développeur (mesuré le 10/12/2026) : ses apparitions se relisent alors selon D28, Doni reste rare. |
| D66 | Les fonctions propres à l'Inde restent tant qu'elles ne demandent ni permission ni connexion : les analyseurs indiens, l'import des relevés PDF de GPay, ICICI, Paytm, PhonePe et Slice, le QR de paiement UPI du partage d'une addition. Les garder facilite les fusions avec l'amont (D46). Celles qui enfreignent une règle partent quand même. Validée le 10 décembre 2026, avec l'inventaire. | Partent : le réglage qui remplace les identifiants UPI par le nom des contacts (`READ_CONTACTS`, règle R2, T05) et le pourboire par UPI au développeur de l'amont, propre à la variante F-Droid (T03, avec l'offre Pro). |

## B. Ce qui reste à préciser

Classé par urgence : la colonne « Bloque » indique les tâches qui attendent la réponse.

| Point | Décision | Ce qui manque | Bloque |
|---|---|---|---|
| Domaine de l'`applicationId` | D47 | Le domaine d'Auceps, pour en tirer l'identifiant définitif. | T06 |
| Doni dessiné dans le moteur de la mascotte | P14 (D55, D65) | Savoir si un dessin de Doni écrit dans le code du moteur est un « fichier source de la mascotte », que D55 tient hors du dépôt jusqu'à la recherche d'antériorité à l'OAPI. | T06 : ce que montre le moteur une fois la chouette retirée |
| Avis juridique sur la collecte | D50 | Le formulaire de consentement et l'avis du juriste (loi ivoirienne n° 2013-450, ARTCI). | T08 |
| SMS lus par la messagerie | D48 | Le relevé des formats (T09) et la relecture des règles de Google Play. | T12 à T15 |
| Seuils de la météo | D52 | Le nombre de jours du grand soleil et la définition de la dépense inhabituelle. | T19 |
| Comptage des défis sponsorisés | D53 | Le choix entre les trois pistes. | Après le MVP |
