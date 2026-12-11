# Contribuer à Doni

Doni est une application Android gratuite qui aide les 18-30 ans de Côte d'Ivoire à tenir leur budget. Elle note toute seule les opérations Mobile Money et bancaires à partir des notifications du téléphone, fixe des plafonds de dépenses par jour et par mois et encourage l'épargne par des défis. Tout reste sur le téléphone.

Ce guide explique comment travailler sur le code. Trois documents l'accompagnent :

| Document | Contenu |
|---|---|
| [docs/doni/perimetre.md](docs/doni/perimetre.md) | Ce que Doni fait, ce qu'il ne fera pas, et ce qu'on garde ou retire de PennyWise |
| [docs/doni/taches.md](docs/doni/taches.md) | Les tâches dans l'ordre, chacune avec ses branches, son incrément de version et la preuve qui la clôt |
| [docs/doni/decisions.md](docs/doni/decisions.md) | Les décisions qui encadrent le code, et ce qui reste à préciser |

Les documents de Doni sont en français et rangés dans `docs/doni/`. Les autres fichiers de `docs/` viennent de PennyWise et sont en anglais : ils restent valables tant qu'un document de Doni ne dit pas le contraire.

## 1. Doni est un fork de PennyWise AI

Doni part du code de [PennyWise AI](https://github.com/sarim2000/pennywiseai-tracker), publié sous licence AGPL-3.0. Quatre obligations en découlent et valent pour chaque contribution :

1. **Licence AGPL-3.0, sans exception.** Tout le code de Doni reste public et sous AGPL-3.0, sans possibilité de changer de licence. En contribuant, vous acceptez que votre code soit publié sous cette licence.
2. **On garde les mentions de l'amont.** Les en-têtes de copyright et d'attribution des fichiers repris restent en place. Les modifications sont signalées avec leur date, comme le demande la section 5 de l'AGPL.
3. **Ni le nom ni le logo de PennyWise.** Le fichier `TRADEMARKS.md` de l'amont exclut de la licence le nom, le logo et la bannière de PennyWise. Rien de ce que voit l'utilisateur ne doit les porter : nom de l'appli, icône, fiche Google Play, captures d'écran. Seule la mention factuelle « dérivé de PennyWise AI » est permise.
4. **On reste fusionnable avec l'amont.** Doni récupère régulièrement les corrections de PennyWise (analyseurs, base de données). Ne déplacez et ne renommez pas de code de l'amont sans raison : chaque écart inutile se paie à chaque fusion.

Les guides de l'amont s'appliquent quand ce guide ne dit pas autre chose, en particulier `docs/adding-bank-parsers.md`, `docs/parser-test-standards.md`, `docs/database-migrations.md` et les « Hard Constraints » de `AGENTS.md`. La cinquième, qui confiait la version à `scripts/release.sh`, est remplacée par la règle de version de Doni (§4) ; ce script n'existe plus dans le dépôt.

## 2. Les règles non négociables

Elles traduisent dans le code les engagements de Doni envers ses utilisateurs. Une contribution qui en enfreint une est refusée, même si elle est utile par ailleurs. Pour changer une règle, il faut d'abord une décision écrite dans [decisions.md](docs/doni/decisions.md).

| | Règle | Ce qu'elle veut dire dans le code |
|---|---|---|
| R1 | **Rien ne quitte le téléphone.** | Aucune donnée de transaction, de budget ou d'usage n'est envoyée nulle part : ni analytics, ni rapport de plantage, ni SDK publicitaire, ni synchronisation. Toute nouvelle connexion réseau demande une décision écrite. |
| R2 | **Les notifications, ni les SMS ni les contacts.** | La capture passe par `NotificationListenerService`. Pas de `READ_SMS`, de `RECEIVE_SMS`, de `READ_CONTACTS` ni d'accès au journal d'appels, et pas de géolocalisation. La liste des permissions est figée : en ajouter une demande une décision. |
| R3 | **Jamais de crédit.** | Aucune fonction ne propose un prêt, ne le met en avant ni ne le donne en récompense. On récompense l'épargne. |
| R4 | **Le sponsorisé est toujours signalé.** | Un contenu, un défi ou une mise en avant payés par un partenaire portent la mention « Sponsorisé ». Une mise en avant ne modifie jamais un classement calculé, celui du comparateur par exemple. |
| R5 | **On mesure les défis, jamais les personnes.** | Pas d'identifiant d'utilisateur ni de suivi individuel. |
| R6 | **100 % gratuit.** | Ni offre Pro, ni achat intégré, ni publicité ciblée. |
| R7 | **On explique avant de demander.** | Un écran d'explication bien visible précède toute demande d'accès aux notifications (exigence de Google Play). |

## 3. Les données de test

C'est la règle la plus facile à enfreindre par mégarde, et la plus grave dans un dépôt public.

- **Aucun vrai message dans le dépôt**, notification ou SMS, même « anonymisé ». Cela vaut pour les tests, les tickets, les captures d'écran et les messages de commit.
- Une forme de message relevée sur un vrai téléphone devient un cas de test **réécrit avec des valeurs inventées** : autre montant, autre nom, autre numéro, autre référence. On garde la forme, jamais les valeurs.
- Les messages réels confiés par les volontaires restent **hors du dépôt**, dans l'espace privé de l'équipe. On les supprime à la fin du travail qui s'en sert.
- Pour les numéros, noms et références, n'utilisez que les valeurs fictives communes des tests (créées par la tâche T07) : le contrôle automatique sait les reconnaître.
- Ne joignez jamais à un ticket une capture d'écran de votre propre appli Mobile Money. Décrivez plutôt la forme du message.

## 4. La marche à suivre

### Une tâche, un ticket, une fiche

Le travail part de [taches.md](docs/doni/taches.md). Avant de commencer une tâche, ouvrez son ticket GitHub (ou reprenez-le s'il existe déjà) et remplissez la fiche :

```markdown
### Fiche
1. Périmètre : que ferait en plus un expert du domaine ? Qu'est-ce qui entre
   dans la tâche, qu'est-ce qui en sort, et pourquoi ?
2. Matière brute : de quoi part-on (code de l'amont, messages réels mesurés,
   appareil de test) plutôt que d'un résumé ou d'un souvenir ?
3. Méthode : quels outils, quelle méthode précise ?
4. Preuve : qu'est-ce qui, en dehors de l'auteur, montrera que c'est bon
   (test automatique, vrai téléphone, relecteur, utilisateur) ?
```

La fiche s'écrit **avant** de coder et décide de la marche à suivre : la réponse 1 fixe le périmètre, la 2 la première action, la 3 la méthode, la 4 le critère de fin. Une case vide bloque le départ ; « rien à ajouter » se justifie en une phrase. Si la matière brute contredit le plan, on corrige d'abord le plan, dans le ticket puis dans `taches.md`.

### Le code

- **Clair et concis.** Il va à l'essentiel : ni code mort, ni option que personne n'a demandée, ni abstraction écrite pour un seul usage.
- **Des commentaires qui expliquent.** Ils disent pourquoi le code est ainsi : la contrainte, la source, le piège évité. Ils ne répètent pas ce que le code dit déjà, et sont rédigés avec soin.
- **Ni god file, ni nœud.** Un fichier porte une responsabilité ; deux paquets ou deux modules ne dépendent jamais l'un de l'autre. Detekt mesure la taille et la complexité (`./gradlew detekt`, bloquant à partir de T07), et `scripts/arch/package-deps.sh` liste les cycles entre paquets.
- **Aucune supposition.** Chaque fait est vérifié dans le code ou dans une source fiable, puis écrit avec son niveau de preuve : **mesuré** (avec la date) ou **lu** (avec le lien). Cela vaut pour les commentaires, les messages de commit et les tickets. Une affirmation négative (« X n'existe pas ») dit ce qui a été parcouru pour l'établir.
- **Chaque ressource à sa juste place.** On réutilise ce qui existe dans le dépôt et dans l'amont avant d'écrire du neuf. Pendant le travail, on lance les tests ciblés ; la suite complète se garde pour la vérification finale.
- **Code en anglais, documents en français.** Le code, les identifiants et les commentaires restent en anglais, comme dans l'amont, pour garder possibles les fusions et les contributions vers PennyWise. La documentation, les tickets et les demandes de fusion sont en français.

### Deux branches par tâche, les tests d'abord

`main` est protégée : on n'y pousse jamais directement. Chaque tâche a deux branches, nommées d'après la colonne « Branche » de [taches.md](docs/doni/taches.md) :

1. **`tNN-nom-tests`** part de `main` et ne reçoit que les tests de la tâche, écrits avant le code. Un test qui échouerait faute de code est **mis en attente** avec le marqueur `en attente : TNN` : `@Disabled("en attente : T02")` en Kotlin, ou un commentaire `# en attente : T02` devant l'appel dans un script. Les tests en attente ne tournent pas, les autres passent : la CI reste verte.
2. **`tNN-nom`** part de `tNN-nom-tests`, ou la fusionne si celle-ci a avancé. Le commit qui écrit le code retire le marqueur des tests qu'il fait passer : un test s'active dans le même commit que son code.
3. **`tNN-nom` entre dans `main`** par une demande de fusion.

La CI refuse le marqueur partout, sauf sur une branche dont le nom finit par `-tests` ; les fichiers Markdown peuvent le citer. Une modification qui ne relève d'aucune tâche prend une branche à son nom, `doc-…` ou `fix-…`, et sa branche `-tests` dès qu'elle touche au code.

### Une tâche menée à plusieurs

Une tâche trop large pour une personne se découpe en briques. Son ticket donne, pour chaque brique, la personne qui la mène, les fichiers qu'elle peut toucher et l'ordre des briques.

- **`tNN-nom` devient la branche d'intégration.** Elle part de `main`, reçoit les briques, et entre dans `main` une fois la tâche finie, par une seule demande de fusion.
- **Chaque brique a ses deux branches**, `tNN-nom-brique-tests` puis `tNN-nom-brique`. Elles partent de `tNN-nom`, et la brique y entre par une demande de fusion.
- **Une seule personne coordonne la tâche.** Elle relit chaque brique et la fusionne seulement si ces conditions sont réunies :
  - la CI est entièrement verte sur chaque commit poussé de la brique ;
  - la branche est à jour avec `tNN-nom` ;
  - la demande de fusion porte la fiche de la brique ;
  - la brique ne touche que ses fichiers.
- **La version monte une fois pour toute la tâche.**
  - Le premier commit de code d'une brique monte la version, si sa base ne l'a pas encore fait.
  - Chaque brique écrit ses entrées sous son propre titre `### …`, dans la section de cette version.
  - Une brique qui fusionne après une autre intègre d'abord `tNN-nom`, et résout ce conflit dans ce commit de fusion.
- **Un dossier par personne.** Deux personnes qui travaillent sur la même machine ont chacune leur dossier (`git worktree add`) : aucune ne change de branche sous les pieds de l'autre.

### La version et le journal

Doni commence en **1.0.0**. La seule version qu'on écrit est `doniVersion`, dans `app/build.gradle.kts` ; `versionCode` s'en déduit (1.2.3 donne 1002003).

| Changement | Version | Journal (`CHANGELOG.md`) |
|---|---|---|
| Nouvelle fonctionnalité ou modification importante | +0.1.0 (le dernier chiffre revient à 0) | Une section `## [x.y.z] - AAAA-MM-JJ` |
| Modification ou changement mineur dans le code ou les scripts | +0.0.1 | Une section `## [x.y.z] - AAAA-MM-JJ` |
| Documentation, commentaires et le reste | Aucune | Une note détaillée `## Note - AAAA-MM-JJ - sujet` |

- **Chaque commit écrit son entrée avant d'être commité**, en tête du journal, et son message la reprend.
- Une tâche monte la version **une seule fois**, dans le commit qui livre son code. Ses autres commits écrivent une note, ou complètent la section de cette version tant que la tâche n'est pas fusionnée.
- Deux tâches menées en même temps visent le même numéro, 1.1.0 par exemple. Celle qui fusionne en second intègre d'abord `main`, car la protection exige une branche à jour, et prend le numéro suivant dans ce commit de fusion : sa section passe en tête du journal en 1.2.0, au-dessus de celle de l'autre tâche, et `doniVersion` suit.
- La CI vérifie que chaque commit touche `CHANGELOG.md`, et que `doniVersion` est la version de la section `## [x.y.z]` la plus récente.
- Après la fusion, le commit de `main` qui porte la version reçoit le tag `vx.y.z`. On pousse les tags un par un : GitHub ne crée aucun événement quand plus de trois tags sont poussés d'un coup ([lu le 07/12/2026](https://docs.github.com/en/actions/reference/workflows-and-actions/events-that-trigger-workflows)).

### La CI, entièrement verte à chaque commit

Chaque commit poussé, sur chaque branche, passe par toute la CI :

| Workflow | Ce qu'il vérifie |
|---|---|
| Tests (job `Check`) | Tests des analyseurs et de l'appli, compilation et APK, Android Lint, format (Spotless), workflows (zizmor), scripts shell (ShellCheck) |
| Doni Checks | Les règles de ce guide : note dans le journal, aucun test en attente hors d'une branche `-tests`, même version dans le build et le journal. Chaque contrôle est d'abord montré en échec sur une mauvaise entrée. |
| Database Upgrade Test | La montée de version de la base sur un émulateur Android 8 (API 26) |
| Quality (advisory) | Detekt et couverture des tests, pour l'instant à titre indicatif (Detekt devient bloquant en T07) |
| Dependency Review | Les dépendances ajoutées, sur chaque demande de fusion |

- **Elle doit être verte dans sa totalité.** Un échec n'est jamais « sans rapport » : on le comprend et on le corrige avant tout nouveau commit.
- **Un commit par push.** GitHub lance la CI sur le dernier commit poussé (« Tip commit pushed to the ref », [lu le 07/12/2026](https://docs.github.com/en/actions/reference/workflows-and-actions/events-that-trigger-workflows)) : les commits intermédiaires d'un même push ne seraient jamais vérifiés. On pousse un commit, on attend son verdict, puis on pousse le suivant.
- **Aucune exécution n'en annule une autre**, pour que chaque commit garde son propre verdict.
- Un échec de dépassement de délai (« timed out ») se rejoue seul avant d'être lu comme un défaut du code : il peut venir de la machine.

### La demande de fusion (pull request)

Elle reprend la fiche et ajoute trois choses :

- **Ce qui a été fait**, en quelques lignes.
- **La preuve, jointe** : lien vers la CI verte, sortie des tests, capture d'écran avec des données fictives, résultat d'un outil tiers, retour d'un testeur. Une preuve qui ne vient que de l'auteur laisse la tâche ouverte.
- **Mesuré ou lu.** Chaque affirmation sur un opérateur ou sur l'amont précise si elle a été mesurée (date, téléphone, version de l'appli) ou lue (lien). Par exemple : « Mesuré le 12/03/2027 sur un Tecno Spark, appli de l'opérateur en version x.y : le montant arrive sans séparateur de milliers. »

Une affirmation négative, comme « l'opérateur n'envoie pas de notification pour les retraits », dit ce qui a été vérifié pour l'établir : combien d'opérations, sur combien de téléphones.

On fusionne par un **commit de fusion**, jamais en « squash » :

- une synchronisation avec l'amont doit garder les commits de PennyWise comme parents, sans quoi chaque synchronisation suivante reprendrait les mêmes conflits ;
- l'historique garde la trace des tests écrits avant le code.

La protection de `main` exige la CI verte et une branche à jour avec `main`. Elle n'exige pas d'approbation, car le dépôt n'a qu'un compte collaborateur, qui ne peut pas approuver ses propres demandes (mesuré le 07/12/2026). Une relecture par une autre personne reste la meilleure preuve quand elle est possible.

### Quand une tâche est-elle finie ?

1. La CI est entièrement verte sur chaque commit poussé de ses deux branches et sur la demande de fusion.
2. `./init.sh` passe sur le périmètre touché, quand la machine dispose du SDK Android ; c'est la même barrière que la CI (format, compilation, tests), en plus rapide.
3. Un changement visible a été vérifié sur un vrai téléphone Android, de préférence un modèle courant en Côte d'Ivoire (Tecno, Infinix, Samsung, Xiaomi), et pas seulement sur l'émulateur.
4. La version et le journal suivent la règle ci-dessus.
5. La preuve est jointe à la demande de fusion, et la ligne de la tâche est à jour dans `taches.md`.

## 5. Synchroniser avec PennyWise

- La remote `upstream` pointe vers PennyWise. Ses tags sont rangés sous `upstream/`, pour ne jamais se mêler à ceux de Doni :

  ```sh
  git remote add upstream https://github.com/sarim2000/pennywiseai-tracker.git
  git config remote.upstream.tagOpt --no-tags
  git config --add remote.upstream.fetch '+refs/tags/*:refs/tags/upstream/*'
  git fetch upstream
  ```

- On fusionne une **version publiée** de l'amont (un tag, par exemple `upstream/v2.29.0`), jamais son `main` en cours, dans une branche `sync/vX.Y.Z`, puis on suit la demande de fusion habituelle, avec un commit de fusion.
- Ce que Doni a retiré (voir [perimetre.md](docs/doni/perimetre.md), §5) reste retiré : en cas de conflit sur un fichier supprimé, on garde la suppression. Les workflows de l'amont gardent les déclencheurs de Doni (chaque push, chaque branche, aucune annulation).
- La synchronisation suit la règle de version comme tout autre changement.
- Après chaque synchronisation, les garde-fous de T07 doivent repasser au vert. Une nouvelle version de l'amont peut réintroduire une permission ou une connexion réseau sans qu'aucun test existant ne le remarque.

## 6. Signaler une faille de sécurité

N'ouvrez pas de ticket public. Passez par le signalement privé de vulnérabilité de GitHub, dans l'onglet *Security* du dépôt (son activation fait partie de la tâche T06).
