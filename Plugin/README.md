# WayRift — prototype de gestion des groupes

Version **0.1.3**, développée à partir du [FactionModule V1](../Documentation/CDC/V1.md).
Il s'agit d'un premier socle jouable par commandes, pas du FactionModule V1 complet ni d'une version homologuée pour la production.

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
| Wipe complet du personnage | Seul le retrait des appartenances est disponible via l'API ; argent, objets, métiers et identité relèvent des autres modules. |

## Installation et essai

Cible épinglée : **Paper 26.2 build 129 stable**, API `26.2.build.129-stable`, **Java 25 minimum**. Les anciennes versions Minecraft ne sont pas prises en charge par ce JAR. Une mise à jour de Paper demande une compilation et une recette ; il n'y a pas de promesse de compatibilité automatique.

Les exigences Java et la syntaxe des versions sont documentées par [Paper](https://docs.papermc.io/paper/getting-started/) et sa [documentation de développement](https://docs.papermc.io/paper/dev/project-setup/).

1. Compiler depuis ce dossier : `mvn verify` (Maven 3.9+, JDK 25+).
2. Placer uniquement `wayrift-paper/target/WayRift-0.1.3.jar` dans `plugins/` d'un serveur de test. Pour mettre à jour, arrêter le serveur et remplacer l'ancien JAR : ne jamais garder deux versions WayRift actives. Conserver le dossier `plugins/WayRift` et ses données.
3. Démarrer une première fois pour générer `plugins/WayRift/config.yml`, arrêter le serveur, puis configurer le stockage.
4. Pour un essai local, sélectionner explicitement `storage.mode: h2`. Le fichier de données est `plugins/WayRift/groups.mv.db`.
5. Pour MySQL, créer une base dédiée vide, régler URL/utilisateur et fournir le mot de passe dans la variable d'environnement `WAYRIFT_DB_PASSWORD` du processus serveur. L'utilisateur SQL doit pouvoir créer les trois tables et y lire/écrire.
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
