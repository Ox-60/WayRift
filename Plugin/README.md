# WayRift — socle d’identité et prototype Groupes

Version **0.1.19**, développée à partir des sections Joueur, Groupes et Économie du [CDC V1](../Documentation/CDC/V1.md). À essayer sur un serveur dédié aux tests.

Le [bilan de recette V1](../Documentation/Roadmaps/Roadmap_V1.md#bilan-de-livraison-v1) distingue les fonctionnalités disponibles et les lots en attente.

## Horaires du monde minier

Charger la mine et le monde joueur, puis renseigner leurs noms exacts sous `worlds.mining-world` et `worlds.player-world`. La mine ouvre de 20 h à 23 h par défaut (Europe/Paris). Avec `wayrift.world.admin.returns`, sélectionner au moins un emplacement sûr dans le monde joueur avec `/wm retours ajouter <nom>`. `/wm retours liste`, `/wm retours supprimer <nom>` et `/wm minage` aident à contrôler le réglage. `/wm day0 activate` demande `wayrift.world.admin.day0` et conserve l’échéance à travers un redémarrage.

À la fermeture ou à la connexion avec une position dans la mine fermée, le serveur tire un point sûr parmi les retours configurés. Si aucun point ne convient, le joueur reçoit un message d’assistance. Le retour depuis le hub de coma tient aussi compte de la fermeture. La génération des mines et les portails font l’objet de lots distincts.

## Économie et trésorerie V1

- **Salaire hors groupe.** Pour chaque tranche de 15 minutes en ligne hors groupe, le personnage reçoit 50¢, ou 100/150/250¢ selon son rang VIP. Attribuer respectivement `wayrift.economy.salary.vip`, `wayrift.economy.salary.vip-plus` ou `wayrift.economy.salary.premium` via LuckPerms. Le total partiel est persisté par personnage et suivi par relevés d’au plus 30 secondes. Le temps hors ligne et le temps passé sous restriction du module Joueur sont exclus.
- **Paiement direct.** En étant accroupi, faire un clic droit main vide sur un joueur à deux blocs maximum. Saisir le montant entier en privé et confirmer au clic. Le destinataire doit rester à portée. Le paiement débite et crédite dans une transaction unique journalisée. Les joueurs conviennent de la remise des biens ou du service entre eux.
- **Capitale.** `/oboles` consulte le solde personnel et propose un versement volontaire. `/oboles capitale`, avec `wayrift.economy.capital.inspect`, indique le solde partagé avec les soins et les recettes des soins et versements. Les journaux de paiements sont dans `wayrift_economy_log`. Les oboles sont les mêmes que dans le module Joueur. Les revenus, paiements et versements utilisent des montants entiers.
- **Comptoir de rachat.** Renseigner `economy.capital-counter.world`, `x`, `y` et `z` dans le fichier de configuration et activer `player.coma-enabled`. Avec une pile de minerai admissible en main, faire un clic droit sur le bloc configuré et confirmer dans le chat sous 60 secondes. Les tarifs fixes du CDC s’appliquent aux ressources ordinaires, dont le cuivre, le fer et l’or bruts. La Capitale finance le lot entier. Si son solde est insuffisant, le joueur conserve la pile. Les achats sont journalisés et leur total figure dans `/oboles capitale`.
- Le marché dynamique, les salaires versés par les factions et le rattachement de la trésorerie au monde restent à intégrer. Le [registre des points ouverts](../Documentation/Drafts/Points_Ouverts.md) conserve les règles de calibration et de bénéficiaires à préciser.

## Wipe du personnage

- **Volontaire.** Le chat existant donne une information à partir d’une heure de coma. À quatre heures, une option de wipe apparaît si les restrictions GM le permettent. Le joueur clique puis confirme deux fois. Au dernier clic, le serveur revérifie le personnage, l’épisode, le délai et les restrictions GM.
- **Staff.** Avec `wayrift.player.admin.wipe`, utiliser `/player wipe <pseudo|UUID> [complet|inventaire|groupes|identite] <motif>` sur un personnage connecté. Le mode complet est implicite si aucun périmètre n’est donné. Vérifier le récapitulatif puis cliquer sur la confirmation.
- **Identité seule.** Le nom RP et l’acceptation du serment passent en attente de recréation, même après reconnexion. L’UUID du personnage, ses objets, ses oboles, ses groupes et les données de compte sont conservés. Le joueur utilise le parcours de création existant pour soumettre un nouveau nom et confirmer le serment. Les actions de jeu qui nécessitent un personnage sont suspendues jusqu’à cette confirmation. Un coma ou une entrave en cours reste actif.
- **Périmètre.** Le wipe complet efface l’identité, l’inventaire porté, le coffre de l’Ender, les oboles personnelles et les données de corps, de reçus et d’entraves de la vie RP. Le retrait des appartenances passe par `GroupsApi` avec succession ou dissolution selon les règles de groupe. Le compte Minecraft, l’XP du joueur et les données liées au compte sont préservés. Les métiers, l’HDV, l’héritage personnel et les traitements de Prestige relèvent des versions correspondantes.
- **Reprise.** Une fois confirmé, le wipe est journalisé dans `wayrift_wipe` avec son motif et son périmètre. Les opérations du personnage sont suspendues. Le serveur retire les groupes concernés, purge les données SQL visées, puis sauvegarde l’inventaire vidé avant de finaliser le wipe. Une déconnexion reporte la sauvegarde joueur à la reconnexion, où le journal est comparé au marqueur inscrit avec l’inventaire. Finir les wipes en cours avant de désactiver le module ou de restaurer un ancien JAR. Tester sur une copie de la base et des données joueur.

## Prisonnier et entraves

- **Poser** : clic droit à deux blocs maximum sur le joueur avec le dispositif WayRift marqué. Le service Bukkit `RestraintItems` permet à l’intégration d’objets de fournir les outils réutilisables `CUFFS`, `HOOD` et `KEY`. Les exemplaires vanilla ordinaires sont sans effet. Le CDC laisse leur acquisition à définir.
- **Retirer** : un porteur de la clé retire les menottes par clic droit. Le poseur peut retirer sa cagoule par un second clic avec le dispositif. Le prisonnier s’accroupit et utilise sa touche d’échange des mains (F par défaut) pour retirer les entraves devenues accessibles.
- **Surveillance** : chaque entrave suit son propre poseur. Au-delà de 15 blocs, amorcer 120 secondes pour les menottes ou 60 secondes pour la cagoule. Un garde déconnecté ou dans un autre monde compte comme éloigné. Un retour à 15 blocs ou moins remet le compteur correspondant à zéro. Les entraves sont relues en SQL à la connexion. Après une reconnexion du prisonnier ou un redémarrage, la mesure de l’absence repart de zéro.
- **Restrictions** : outils, coffres, casse et pose de blocs sont bloqués. Manger et boire une potion sont autorisés pour un prisonnier conscient. Les menottes appliquent Lenteur I. Les anciennes entraves actives de type bottes sont converties en menottes au démarrage. La cagoule maintient la vision du porteur et masque son identité dans les messages d’inspection. Le sac et sa portée visuelle relèvent du chantier d’affichage.

## Down et coma — essai du module Joueur

- Activer `player.coma-enabled: true` puis redémarrer le serveur de test. Créer un personnage RP avant l’essai. Un dégât létal intercepté place le personnage en coma et conserve son inventaire Minecraft.
- Le coma bloque les déplacements et les interactions du joueur. `/coma` indique le temps écoulé et `/msg` reste accessible. La table `wayrift_coma` est indexée par l’identifiant du personnage et conserve le début du coma à la reconnexion.
- **Soins entre joueurs.** À deux blocs maximum, faire un clic droit en étant accroupi sur le joueur Down ou sur son corps, puis maintenir l’accroupissement pendant 15 secondes en ticks. Le patient connecté accepte par clic dans le chat dans le délai `player.revive-request-seconds` (30 secondes par défaut). Le patient hors ligne retrouve le résultat à sa reconnexion. Le prélèvement maximal est de 250¢, avec priorité à l’intervenant jusqu’à 150¢ puis le reste à la Capitale.
- **Réanimation automatique.** Un choix cliquable apparaît dans le chat après le délai. Il pilote le même parcours que le futur bouton de l’écran de coma. La tranche horaire est calculée au début du coma dans `player.revive-timezone` (Europe/Paris par défaut). Le tarif baisse jusqu’à 50 % sur les deux heures suivant l’ouverture du soin, avec arrondi à l’obole la plus proche. Le prélèvement entier revient à la Capitale.
- **Économie.** Les soldes partagés de `wayrift_obol_balance` utilisent l’UUID du personnage, avec `capital` comme clé de la trésorerie. Un solde absent vaut zéro. La sortie du coma, le débit, les crédits et le journal `wayrift_revive_payment` sont validés dans la même transaction, une fois par épisode.
- **Événements GM.** Désactivés par défaut. Pour tester l’ancien parcours sur une instance isolée, activer `player.gm-events-enabled` et attribuer `wayrift.player.admin.gmblock`. Le parcours de test est `/gmevent rejoindre <événement>`, puis `/gmevent bloquer <événement> <joueur|UUID> <minutes>`. Lever avec `/gmevent liberer <événement> <joueur|UUID|tous>`. La dernière sortie ou déconnexion GM lève les blocages de cet événement. Les inscriptions sont relues à la reprise et les GM absents sont retirés après cinq minutes. `/player revive <joueur|UUID>`, sous `wayrift.player.admin.revive`, respecte aussi les blocages actifs.
- La réanimation applique **10 points de vie** dans la limite de la vie maximale. **Faiblesse II et Lenteur I pendant 15 minutes** sont réservées au soin manuel par un autre joueur. La destination hôpital et le bouton sur l’écran de coma restent à intégrer.
- **Fouille Down, en ligne et hors ligne.** Un clic droit simple sur le joueur Down ou sur le corps ouvre les mêmes choix cliquables dans le chat. Prendre un objet, une moitié ou une pile compte pour une prise. Un épisode autorise au plus trois prises par voleur et trois voleurs distincts, y compris si le joueur se déconnecte ou se reconnecte en cours de fouille.
- **Inspection debout.** Clic droit avec une longue-vue à deux blocs maximum, dans le dos d’une cible aux mains vides et accroupie depuis deux secondes. La cible reçoit une demande cliquable. Après accord, l’inspecteur consulte les types d’objets dans les emplacements visibles. Un quart des emplacements est masqué, arrondi à l’entier inférieur, avec un masque stable pour le personnage. Le parcours est en lecture seule.
- **Délais et reprise.** Les trois parcours partagent les mêmes délais par compte et par rôle. Ils démarrent à la première prise validée. Une prise sur un joueur connecté enregistre le nouvel état de la pile côté victime et le reçu côté auteur dans la même transaction. La reconnexion applique tout état de pile en attente avant de débloquer l’inventaire.
- **Reprise.** Le corps est un repère vanilla propre à la session serveur. Il disparaît à la reconnexion ou après un soin réussi et ne réapparaît pas après un redémarrage. L’inventaire restant est restauré avant que le joueur puisse interagir. Une prise retire les objets de cet inventaire et crée un reçu SQL dans la même transaction. La livraison sauvegarde un marqueur avec le joueur avant de confirmer le reçu. Tester sur Paper réel les sauvegardes joueur, la reconnexion et les arrêts pendant chaque transition.

## Identité du compte et du personnage

### Hub de coma

Sur le même serveur Paper, charger un monde dédié dont le point d’apparition est sûr. Activer `player.coma-enabled` et régler `player.hub-world` sur son nom exact, puis redémarrer. Une valeur vide conserve le parcours sur place.

Après l’entrée en coma, le joueur rejoint le point d’apparition du hub et peut s’y déplacer. Les restrictions d’inventaire et d’interaction du coma restent actives. En RP, le corps de la session en cours reste accessible pour les soins et la fouille. Le choix de réanimation apparaît dans le chat dès l’ouverture du délai et revient à la connexion si le délai est déjà écoulé. La confirmation réutilise le paiement existant et renvoie le joueur aux coordonnées RP sauvegardées. Une réanimation par un autre joueur utilise également ce point de retour.

Le lien **Ouvrir mon compte WayRift** donne accès au personnage RP et à l’héritage de groupe. Le Prestige et l’héritage personnel sont signalés comme V3. Le service `HubStatus` expose l’état du personnage.

### Caisse de skins du hub

Configurer `skin-draw.catalogue` avec des identifiants stables, la rareté (`COMMON`, `RARE`, `EPIC`) et le nom du skin personnalisé déjà créé dans SkinsRestorer. Définir les sources et leur quantité sous `skin-draw.key-sources`. Une automatisation de quête, d’événement ou le staff crédite un compte via la console avec `cle-skin <source> <UUID ou joueur connecté>`. Chaque appel crédite le montant configuré. Le système appelant doit éviter de rejouer une attribution.

Depuis le hub, le joueur ouvre **Tirer un skin**, consulte sa réserve et les chances par skin, puis confirme. Le débit et le gain sont enregistrés dans la même transaction, sur son compte Minecraft. La garde-robe utilise SkinsRestorer pour appliquer le skin obtenu. Sur le serveur de test, vérifier la commande SkinsRestorer ciblée et réserver l’équipement des skins du catalogue au parcours WayRift dans les permissions SkinsRestorer.

Phoenix Crates est retenu pour la lootbox séparée à 100 tokens. Le lot et son raccordement au solde de tokens restent à intégrer.

- L’UUID Minecraft identifie le compte. Le personnage actif reçoit son propre UUID et garde son nom RP à la reconnexion. La connexion vérifie les données SQL et affiche une orientation vers l’assistance en cas d’échec.
- Renseigner `identity.oath` dans `plugins/WayRift/config.yml` avec le texte validé du serment. Les joueurs déjà inscrits entrent normalement. À la première connexion et après un wipe complet ou d’identité, le prénom puis le nom de famille sont demandés en privé dans le chat. Le joueur vérifie le nom complet et clique sur le serment dans les deux minutes. Une chaîne vide laisse les nouveaux personnages en attente de configuration. L’accès au jeu est suspendu tant que l’identité n’est pas confirmée.
- Les permissions Bukkit `wayrift.identity.use` et `wayrift.identity.create` sont accordées aux joueurs par défaut et configurables dans LuckPerms. `/personnage` permet de consulter son identité ou de revoir la question en cours. Les champs saisis sont enregistrés séparément. Le nom complet garde la limite de 3 à 48 caractères et accepte les homonymes. Le pseudo Minecraft est celui du compte authentifié.
- `IdentityApi.activeCharacter(UUID)` retourne une lecture asynchrone du personnage actif. Si son identité doit être recréée, `identityRequired()` est vrai et l’ancien nom et serment sont masqués. La table `wayrift_identity_reset` conserve cet état. Sauvegarder la base avant l’essai sur une copie. Finir les recréations en attente avant de revenir à un JAR qui précède cette table.
- Les intégrations des données de compte et les procédures de sauvegarde serveur relèvent des lots suivants. Le nom RP est enregistré et consultable par commande. Son affichage en jeu relève du chantier d’affichage.

## Fonctionnel dans cette version

- Création de Groupe en saison gratuite, invitations persistantes, acceptation/refus, exclusion et départ.
- Deux appartenances maximum par compte ; 15 membres par Groupe ; adhérents hors de cette capacité.
- Plusieurs titres par membre ; titres créés vides ; droits configurés par le chef.
- Chef avec tous les pouvoirs ; délégation limitée aux droits réellement possédés, y compris lors de l'attribution des titres.
- Héritier de groupe pour le wipe ; succession selon l'ancienneté dans un titre responsable, puis dans le groupe si aucun responsable.
- Transfert volontaire avec rétrogradation du chef au titre membre ; dissolution si le dernier membre part, même avec des adhérents.
- Confirmation du départ/transfert, double confirmation de dissolution, expiration et rejet d'une confirmation sur un état devenu ancien.
- Aide paginée, liens cliquables, complétion et sélection explicite quand le joueur possède deux groupes.
- Stockage SQL asynchrone, journal transactionnel, contrôle des révisions et API de lecture/intégration du wipe.

**Égalité exacte d'ancienneté :** l'opération est refusée avec un message explicite. Le CDC laisse ce départage ouvert ; aucun choix arbitraire n'est ajouté.

## Limites assumées

| Sujet | État |
|---|---|
| Organisation simple/avancée | Paliers et capacités modélisés (30/50). Promotion non activée tant que les connecteurs claims/activité ne contrôlent pas toutes les conditions du CDC. |
| Claims, terrain, sous-zones, spawn, pillage et inactivité | Non implémentés. Les droits correspondants du catalogue ne protègent encore aucun bloc. |
| Coffre physique de faction (36 cases), banque, taxes, commerce, salaire | Non implémentés ; aucune banque virtuelle de substitution n'est créée. |
| Création payante dès S2 | Refusée si le prix configuré n'est pas nul : pas de création gratuite ou de débit simulé sans connecteur économique. |
| Ultimate UI | Point de raccordement disponible et documentation API fournie ; aucun panneau ni arbre graphique livré. Obtenir le JAR et sa version exacte pour réaliser et tester le connecteur. Aucune interface d'inventaire concurrente. |
| Réseau multiserveur | Cœur indépendant et API disponibles, mais un seul serveur écrivain autorisé. Pas de synchronisation distribuée. |
| Nations, votes, réputation | Aucun système activé par ce prototype. |

## Installation et essai

Cible épinglée : **Paper 26.2 build 129 stable**, API `26.2.build.129-stable`, **Java 25 minimum**. Les anciennes versions Minecraft ne sont pas prises en charge par ce JAR. Une mise à jour de Paper demande une compilation et une recette ; il n'y a pas de promesse de compatibilité automatique.

Les exigences Java et la syntaxe des versions sont documentées par [Paper](https://docs.papermc.io/paper/getting-started/) et sa [documentation de développement](https://docs.papermc.io/paper/dev/project-setup/).

1. Compiler depuis ce dossier : `mvn verify` (Maven 3.9+, JDK 25+).
2. Placer uniquement `wayrift-paper/target/WayRift-0.1.19.jar` dans `plugins/` d'un serveur de test. Pour mettre à jour, arrêter le serveur et remplacer l'ancien JAR : ne jamais garder deux versions WayRift actives. Conserver le dossier `plugins/WayRift` et ses données.
3. Démarrer une première fois pour générer `plugins/WayRift/config.yml`, arrêter le serveur, puis configurer le stockage.
4. Pour un essai local, sélectionner explicitement `storage.mode: h2`. Le fichier de données est `plugins/WayRift/groups.mv.db`.
5. Pour MySQL, utiliser une base dédiée de test ou une copie de la base existante. Régler URL/utilisateur et fournir le mot de passe dans la variable d'environnement `WAYRIFT_DB_PASSWORD` du processus serveur. L'utilisateur SQL doit pouvoir créer les tables WayRift et y lire/écrire.
6. Redémarrer, vérifier le message « Gestion des groupes prête », puis `/f help` et `/f admin status`.

**Ne pas connecter ce prototype à une base de production.** H2 et MySQL sont deux stockages distincts : changer le mode ne migre pas les données. Aucun basculement silencieux vers H2 ne se produit après une panne MySQL.

### Démonstration avec des membres fictifs

En stockage local `h2`, un administrateur peut exécuter `/f admin test Ox60` pendant qu'Ox60 est connecté. Le groupe `Test` est créé avec le véritable UUID d'Ox60 comme chef et quatre identités fictives : `TestAlice` (officier : invitation, exclusion, responsabilité), `TestBastien` et `TestChloe` (bâtisseurs : catalogue pose/casse), `TestDamien` (membre sans droit). Ce ne sont pas des bots connectés ni des NPC ; aucune protection de terrain n'est ajoutée.

La création est atomique, persistante, journalisée et respecte les capacités/appartenances configurées. Répéter la commande retrouve le groupe sans réinitialiser ses changements. Elle ne remplace jamais un groupe réel nommé Test et est refusée en mode MySQL. Aucun membre fictif n'est créé automatiquement au démarrage. Pour nettoyer, Ox60 sélectionne `Test` puis utilise `/f dissolve` et les deux confirmations habituelles.

Parcours : `/f choisir Test`, `/f membres`, `/f membre TestAlice`, `/f permission officier`, `/f role attribuer TestDamien officier`, `/f role retirer TestAlice officier`.

Si les commandes indiquent « plugin is disabled », lire l'erreur d'activation au démarrage. `storage.mode: h3` est invalide : utiliser `h2` pour l'essai local. Corriger la configuration puis arrêter/redémarrer complètement ; ne pas utiliser `/reload`.

### Annuaire et consultation

- `/f list` : une fiche par appartenance, avec nom, membres/capacité, adhérents, état du solde et libellés des rangs du joueur (Chef est affiché explicitement), puis invitations.
- `/f factions [page]` ou `/f annuaire [page]` : toutes les factions triées par nom, huit par page, avec effectifs, chef et liens vers les détails.
- `/f joueur <pseudo|UUID>` : toutes les appartenances et rangs de la cible. Recherche locale des joueurs connectés et des noms mémorisés, y compris les membres fictifs/hors ligne ; un nom ambigu demande l'UUID. Aucun appel réseau de résolution de pseudo.
- `/f info [nom]` ou `/f faction <nom>` : type, effectifs, chef, solde, date de création UTC, héritier et résumé des rôles. Un nom avec espaces est accepté. Sans nom, `/f info` consulte le groupe courant ; consulter un autre groupe ne le sélectionne pas.

Ces consultations sont accessibles aux joueurs ayant `wayrift.groups.use`, sans appartenance ni droit staff. La banque n'étant pas implémentée, le solde est marqué indisponible : il ne vaut pas artificiellement zéro et ne représente pas la somme des portefeuilles personnels.

### Parcours à deux joueurs

```text
/creategroupe Aube
/f invite Alice
```

Alice accepte avec `/f accept Aube`. Le chef configure ensuite un titre :

```text
/f role creer officier Officier
/f permission officier inviter activer
/f permission officier responsabilite activer
/f role attribuer Alice officier
/f heir Alice
/f members
```

Tester `/f transfer Alice`, puis le code de confirmation affiché. L'ancien chef conserve uniquement son titre membre. Pour dissoudre, `/f dissolve` exige deux codes successifs différents.

### Rôles et droits — parcours simplifié 0.1.1

`/f role` affiche le guide de création, attribution et consultation. `/f roles` liste les titres ; `/f role voir officier` et `/f permission officier` affichent leurs droits par pages. Les liens de préparation remplissent la commande dans le chat, sans exécuter automatiquement un changement de permission.

`/f membre Alice` affiche ses rôles et l'union de ses droits effectifs ; `/f role membres officier` liste les membres concernés. `/f role retirer Alice officier` enlève ce titre sans exclure Alice du groupe. Le joueur doit déjà être membre : l'inviter puis le laisser accepter avant de lui attribuer un rôle.

Un libellé est facultatif à la création : `/f role creer officier` est valide. Les commandes françaises acceptent aussi les formes accentuées. Les anciennes commandes `title create/give/take` et les valeurs `on/off` restent compatibles.

Les droits restent attachés aux rôles conformément au CDC. Il n'y a ni ordre de rang imposé, ni héritage automatique entre titres, ni exception individuelle inventée. Le chef est une fonction distincte : attribuer un titre nommé « chef » ne transfère pas la direction, utiliser `/f transfer` pour cela.

## Commandes et accès

`/f`, `/faction` et `/groupe` ouvrent la même navigation. `/creategroupe <nom>` correspond à `/f create <nom>`. `/f help 1`, `2` et `3` expliquent toutes les commandes.

- `wayrift.groups.use` : accès général, accordé par défaut, configurable avec LuckPerms.
- `wayrift.groups.admin` : diagnostic, réservé aux opérateurs/staff.
- Les droits propres aux titres sont internes au groupe : ils ne créent pas de groupes LuckPerms globaux et n'accordent pas de pouvoirs serveur.
- Un opérateur n'obtient pas automatiquement les droits du chef d'un groupe dont il n'est pas chef.
- Invitation par commande à un joueur connecté ; elle est stockée et peut être acceptée après reconnexion avant expiration.
- Pour un membre déconnecté ou dont le pseudo a changé, les commandes acceptent aussi son UUID. L'identité persistante est toujours l'UUID, pas le pseudo mémorisé.

## Configuration

Le fichier fourni est [config.yml](wayrift-paper/src/main/resources/config.yml).
Capacités, nombre d'appartenances, prix, saison, durées, limites de noms et file d'écriture sont centralisés. Les changements s'appliquent **au redémarrage**, pas par `/reload`, pour ne pas mélanger deux configurations dans des opérations en cours.

Les durées d'invitation (10 min), de confirmation (60 s), les limites de noms et la taille de file sont des valeurs techniques ajustables, pas de nouveaux arbitrages gameplay. Réduire une capacité ne retire pas les membres existants : les admissions supplémentaires sont refusées.

`messages.prefix`, `messages.success`, `messages.storage-error` et `messages.errors.<code>` personnalisent les réponses. L'aide embarquée reste en français ; ce prototype n'est pas encore un système complet de traduction.

## Architecture pour développeur

| Couche | Responsabilité |
|---|---|
| `wayrift-core/.../domain` | Modèles immuables, règles, permissions, succession ; aucune dépendance Minecraft. |
| `wayrift-core/.../application` | Opérations sérialisées, confirmations, publication après sauvegarde, interface de stockage. |
| `wayrift-core/.../storage` | Adaptateur JDBC, transactions, révisions et journal. |
| `wayrift-paper/...` | Chargement, configuration, commandes, messages et retours sur le thread Minecraft. |
| `wayrift-paper/.../api` | Services d'intégration des autres modules et du futur adaptateur Ultimate UI. |

Les lectures de droits utilisent un état en mémoire indexé par joueur et nom, sans requête SQL ni attente sur le thread Minecraft. Une modification remplace seulement le groupe concerné et ses entrées d'index ; les tables d'index immuables sont copiées. Une file bornée de 256 demandes refuse la surcharge au lieu de croître indéfiniment. Les sauvegardes et leurs journaux sont effectués par un seul travailleur.

Les données sont publiées **après** la transaction. Toute erreur de sauvegarde verrouille le module jusqu'à vérification/redémarrage, car une réponse réseau perdue peut cacher une transaction déjà validée. Les validations métier refusées ne verrouillent pas le module.

Les tables sont `wayrift_group_schema`, `wayrift_group_state`, `wayrift_group_audit`. Le journal contient acteur, action, date et états avant/après ; il n'a pas encore de politique de rétention automatique. Sauvegarde et purge contrôlée restent à organiser avant une exploitation prolongée.

MySQL conserve un verrou de propriétaire dédié à la base, vérifié avant chaque écriture. Une deuxième instance ne doit pas écrire sur la même base. Ce mécanisme n'est pas un cluster : une vraie synchronisation multiserveur reste à développer et à tester.

### API du wipe

Le service Bukkit `GroupsApi` expose `ready()`, `memberships(uuid)`, `allows(groupId, uuid, permission)` et `removeCharacter(uuid)`.
Le retrait du personnage modifie tous ses groupes dans une seule transaction, applique l'héritier pour un chef et dissout les groupes sans membre restant. Le module appelant doit attendre le résultat asynchrone et gérer un refus ; aucun autre bien du personnage n'est supprimé ici. Les callbacks asynchrones ne doivent pas appeler Bukkit directement.

### Raccordement Ultimate UI

Un adaptateur peut enregistrer le service Bukkit `GroupsUi` puis implémenter `open(Player, Group)`. `/f menu` le demande sur le thread principal, uniquement si Ultimate UI est chargé.
Autre point d'entrée : `ui.open-command`, avec `{player}` et `{group_id}`, exécuté **en tant que joueur**, jamais avec les pouvoirs de la console. La vraie commande doit provenir de la documentation Ultimate UI ; aucune syntaxe fictive n'est fournie.
Les actions des futurs panneaux doivent passer par les commandes validées ou une API métier étendue, jamais écrire directement dans les tables.

## Validation

`mvn verify` exécute les tests du domaine, de la concurrence, des confirmations, des transactions SQL sur H2 et des paramètres, puis charge **le JAR assemblé** dans [MockBukkit](https://github.com/MockBukkit/MockBukkit) pour essayer les commandes et l'API.

Cette validation ne remplace pas une recette sur un vrai serveur Paper avec joueurs, MySQL, Ultimate UI et WorldGuard. Il n'y a ni mesure de charge réelle à 60 joueurs ni validation du multiserveur. Tester les raccordements manquants avant toute mise en production.

Recette de la version 0.1.3 exécutée le **7 octobre 2026** : **64 tests réussis, aucun échec ni test ignoré** (31 cœur/SQL, 11 configuration/syntaxe/démonstration, 22 chargement du JAR et commandes). Les nouveaux parcours couvrent les fiches de deux appartenances avec leurs rangs, l'annuaire vide ou paginé, la recherche par pseudo/UUID et membre fictif hors ligne, les noms de faction avec espaces et la consultation sans modifier la sélection. Les contrôles du stockage, de la démonstration et de la persistance restent couverts. Compilation réalisée avec JDK 26 en ciblant Java 25. MySQL réel, Ultimate UI et cette version sur un serveur Paper réel n'ont pas été testés ici.

## Autres modules — périmètre à confirmer

Les CDC demandent **un seul plugin WayRift avec des modules internes**, pas un JAR indépendant par sujet. Cette version ne prétend pas livrer les autres modules. Ordre technique proposé, sans modifier la répartition des versions :

1. **Socle compte/personnage + économie V1** : identité de vie du personnage, transactions idempotentes, données conservées au wipe, raccordement des groupes.
2. **Joueur + événements GM V1** : Down/Coma, réanimation, entraves, racket, restrictions partagées, wipe et reprise après crash ; raccordement des droits et des biens.
3. **Territoire, banque et mondes/portails V1** : claims, coffre physique unique, protections indirectes, horaires, pillage et sauvegardes ; connecteurs WorldGuard/FAWE/Multiverse.
4. **Affichage Ultimate UI + intégrations grades/Tebex V1** : documentation API fournie ; obtenir le JAR/version et un pack de test avant de valider le connecteur ; ne pas inventer d'écrans alternatifs.
5. **Réputation, métiers et objets perdus V2** : invariants validés, sans sanctions liées au score ni quotas métier non validés. HDV seulement à sa version explicitement arbitrée, V2 au plus tôt.
6. **Extensions V3 à V7** : restent dans leurs CDC ; les points ouverts Nations, artefacts, spécialisations et équilibrage empêchent une livraison complète sans décisions complémentaires.

Ce tableau est un ordre de construction, pas une liste de fonctionnalités déjà programmées. Les arbitrages encore ouverts restent dans [Points_Ouverts.md](../Documentation/Drafts/Points_Ouverts.md), et ne sont pas transformés en règles par défaut.
