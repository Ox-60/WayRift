# Plan de développement WayRift — V1

**Objectif.** Livrer une première boucle FreeRP complète sur serveur de test : arriver en Capitale, rejoindre un groupe, exploiter des ressources, commercer, protéger un territoire et gérer les incidents en jeu. Les étapes ci-dessous proposent un ordre de développement. Le [CDC V1](../CDC/V1.md) fixe les règles et le [registre des points ouverts](../Drafts/Points_Ouverts.md) conserve les arbitrages.

**État du lot local 0.1.19.** Les tests automatisés combinent H2 et MockBukkit. La recette Paper/MySQL avec les cartes, les dépendances et des comptes de test reste à réaliser. Le dépôt local contient des travaux en cours au-delà du commit de base `9a558e0`.

**Architecture.** Un seul JAR WayRift. Les règles Java restent dans `wayrift-core`, les commandes, événements Minecraft et connecteurs dans `wayrift-paper`. Reprendre Maven et les tests existants. Paper 26.2 build 129 et Java 25 sont la base du prototype. MySQL est la cible serveur, H2 sert aux essais locaux. La [sélection technique](../Choix_Plugins.md) distingue les dépendances retenues et les candidats. AxMines et TAB sont exclus.

## Bilan de livraison V1

| Lot | Implémenté localement | Suite et responsable |
|---|---|---|
| Identité et hub | Prénom, nom RP et serment, redirection coma, retour en RP et compte en chat. | Intégration de la liaison Discord à la source déjà installée, après identification par David. Affichage RP et écrans après fourniture du JAR et du pack Ultimate UI. |
| Joueur | Coma, soins, fouille, inspection, menottes, reprise et wipes. | Recette Paper et MySQL sur les interruptions, la reprise des inventaires et la cohérence des données de compte. Acquisition des entraves et transport médical à préciser. Les événements GM restent désactivés selon le CDC. |
| Groupes | Prototype de saison gratuite, invitations, rôles cumulables, droits, annuaire, succession, transfert et dissolution. Interface consommée par le hub, le wipe et l’économie. | Le développeur externe garde le module. Restent à livrer ou à intégrer avec lui la S2 payante, les Organisations, le coffre physique et la trésorerie, les droits de claim et le cycle d’inactivité/pillage. |
| Monde et portails | Horaires miniers, Jour 0, liste de retours et évacuation à la fermeture ou à la reconnexion. | Configurer les mondes et points sur la carte de test. Raccorder les portails, les états d’accès et les réinitialisations aux connecteurs monde et territoire. Le reset et le pillage attendent notamment le traitement du coffre et la reprise après panne. |
| Oboles | Revenus hors groupe, paiements directs, trésorerie Capitale et rachat de minerais à tarif fixe. | David tranche le financement et les paramètres du marché dynamique. Les salaires de faction et les taxes demandent la trésorerie, les permissions et les règles de bénéficiaires. |
| Cosmétiques | Tirage de skins par clé sans doublon et commande d’équipement via SkinsRestorer. | David fournit le catalogue, les sources et les récompenses Phoenix Crates. Valider SkinsRestorer en jeu, puis connecter le portefeuille de tokens et l’attribution de la lootbox séparée à 100 tokens. |
| Staff et exploitation | Permissions techniques configurables et journaux des transactions implémentées. | Raccorder les sanctions, l’intégration des grades/Tebex et la consultation des logs. L’équipe serveur configure les sauvegardes quotidiennes et pré-événement, vérifie la restauration et mesure la charge. |

### Recette confiée au développeur Groupes

- Tester avec des joueurs sans OP. Créer un groupe, inviter et accepter sur un deuxième compte. Créer un rôle, lui accorder un seul droit, l’attribuer puis le retirer. Vérifier le refus d’une action sans droit.
- Rejouer le départ du chef, l’héritier désigné, le transfert volontaire et le wipe via l’intégration Joueur. Vérifier l’état après redémarrage MySQL.
- Vérifier l’annuaire et `/f list` sur deux appartenances. Le montant du groupe dépend de la future trésorerie.
- Livrer et vérifier ensemble le coffre de 36 cases, ses permissions, la dissolution, puis les claims et le pillage avec protection du coffre et des blocs voisins. Utiliser le [registre des points ouverts](../Drafts/Points_Ouverts.md) pour les arbitrages bloquants.

## Plan de recette détaillé

### 0. Reproduire le prototype et tester Ultimate UI

- [ ] Depuis `Plugin/`, exécuter `mvn verify`, puis charger le JAR sur un Paper de test avec MySQL. Rejouer création, rôles, accès refusé et succession avec des comptes joueur et staff. Redémarrer et vérifier les données.
- [ ] Avec le JAR autorisé d’Ultimate UI et la version du pack figée, réaliser un panneau de test qui affiche un groupe et déclenche une action via le contrôle de permissions existant. Vérifier également le refus du pack et le message d’assistance. Le test de l’interface peut avancer en parallèle du socle dès que le JAR est disponible.

### 1. Identité, permissions et stockage communs

- [ ] Définir l’identité du compte et celle du personnage actif, puis raccorder la connexion, la création de l’identité RP et le chargement des données. Distinguer les données du compte, dont achats et sanctions, des données de la vie RP.
- [ ] Raccorder les permissions techniques à LuckPerms et conserver les permissions de groupe du prototype. Installer des migrations MySQL sur une copie de données et vérifier qu’une panne de lecture bloque la connexion avec le message prévu, sans créer de profil de remplacement.

### 2. Deux chantiers en parallèle sur ce socle

**Personnage et événements GM**

- [ ] Rejouer Down, coma, racket et entraves avec leurs délais et restrictions du CDC. Vérifier la déconnexion, le corps encore fouillable et l’absence de recréation de ce corps après redémarrage.
- Les événements GM et les restrictions associées restent désactivés. Leur recette de réactivation attend le prochain arbitrage.
- [ ] Préparer les parcours de réanimation et de wipe. Tester la concurrence des demandes ainsi que le bouton informatif à 1 h, le wipe volontaire à 4 h avec double confirmation et le wipe staff ciblé avec permission. La validation de bout en bout intervient à l’étape 5.

**Économie**

- [ ] Mettre en place les soldes en oboles et les écritures journalisées, puis un premier échange en Capitale. Vérifier les fonds insuffisants, la répétition de la même demande et l’absence de crédit en double après reprise.
- [ ] Préparer les raccordements pour prix des claims, taxes, salaires et réanimation. Trancher les bénéficiaires concernés dans le registre avant d’activer les opérations qui en dépendent. Les tokens et droits de compte restent distincts des oboles du personnage.

### 3. Mondes, portails et territoires

- [ ] Raccorder Multiverse-Core aux mondes et portails du CDC. Tester l’accès, les refus et le retour depuis une mine fermée, y compris à la reconnexion. Choisir le mécanisme de régénération minière avant sa recette.
- [ ] Raccorder les claims aux rôles et protections avec WorldGuard et FAWE. Tester l’achat selon les paliers du CDC, la pose, la casse et les effets indirects à la frontière. Chaque bloc affecté doit être vérifié. Tester la progression vers une Organisation avec les conditions réelles d’activité et de territoire.
- [ ] Tester le pillage déclenché par un GM avec protection du coffre de faction. Finaliser les arbitrages d’activité, de pose, de devenir du coffre et de reprise après panne avant d’activer le cycle automatique jeudi 20 h, dimanche 8 h et mardi 10 h.

### 4. Coffre de faction et commerce collectif

- [ ] Livrer le coffre physique unique de 36 cases. Raccorder l’accès et la casse aux permissions de rôle ainsi que le vidage prévu à la dissolution. Protéger le bloc et le contenu pendant le pillage.
- [ ] Raccorder taxes, échanges et journaux. Tester en jeu deux retraits simultanés, un débranchement pendant le transfert et la restitution du contenu lors de la dissolution. Vérifier l’interface Ultimate UI avec un membre autorisé et un membre sans accès.

### 5. Réanimation et wipe de bout en bout

- [ ] Rejouer réanimation, économie et résultat hors ligne. Tester deux demandes simultanées, le prélèvement plafonné au solde et la reprise à 10 points de vie. Le soin manuel applique Faiblesse II et Lenteur I. L’automatique ne les applique pas.
- [ ] Orchestrer le wipe via les modules propriétaires des données. Attendre le résultat de `GroupsApi.removeCharacter(uuid)` pour les appartenances et la succession. Tester un échec intermédiaire et la reprise sans double effacement ni double versement. Vérifier la clôture du solde personnel, la conservation des données du compte et le périmètre d’un wipe staff ciblé.

### 6. Recette V1

- [ ] Terminer les panneaux, l’affichage RP, les intégrations grades/Tebex prévues et la consultation des journaux de modération. Vérifier chaque action avec son rôle réel.
- [ ] Jouer un parcours complet à plusieurs sur Paper et MySQL. Tester le pillage une fois disponible, une reprise après panne et la restauration de la sauvegarde quotidienne et pré-événement. Mesurer la charge à 60 joueurs avant de valider la capacité.
- [ ] Pour chaque lot, conserver la version du JAR et la procédure de retour arrière. Vérifier la compatibilité des données avant de revenir à un ancien JAR. Consigner le résultat des tests automatisés et des essais en jeu séparément.

## Après la V1

| Version | Prochain lot à détailler | Première preuve en jeu |
|---|---|---|
| V2 | Métiers, noyau Réputation et Objets Perdus | Reprendre un métier sans perdre sa progression, retirer partiellement un objet et vérifier le retour de la réputation à 500 après wipe. |
| V3 | Quarries, Bas-Fonds, prestige, mariage, classement Réputation et votes de groupe | Exploiter une Quarry dans une zone d’affluence et vérifier la reprise après redémarrage. |
| V4 | Housing | Louer une parcelle avec les bons droits, vérifier la perte d’accès et le transfert des objets selon le CDC. |
| V5 | Donjons, failles et artefacts personnels | Passer une faille, terminer un donjon avec MythicDungeons et attribuer l’artefact au joueur. |
| V6 | Nations officielles et commerce Nation ↔ Organisation | Valider le socle Nation puis effectuer un échange autorisé entre les deux entités. |
| V7 | Puissance, propagande, émissaires et objectifs collectifs d’artefacts | Vérifier qu’un objectif collectif compte une contribution éligible sans double comptage. |

La [roadmap V1–V7](Roadmap_Complete.md) donne le périmètre complet de chaque version. L’HDV demeure ouvert à partir de V2 et les outils commerciaux V3/V4 sont à répartir fonction par fonction.
