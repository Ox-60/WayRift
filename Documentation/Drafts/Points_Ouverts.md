# Registre des points ouverts — mis à jour le 7 octobre 2026

> **Document unique des questions et idées en attente. Les CDC sont la référence finale ; ce registre ne les remplace pas. Les décisions tranchées sont retirées, pas archivées ici.**

> Les décisions déjà validées ne sont pas des questions ouvertes. Chaque élément ci-dessous attend encore un arbitrage d'Ox ou une vérification technique. **Aucune hypothèse de simulation, proposition d'IA ou absence de correction ne constitue à elle seule une validation.**

## Réputation et guerre

- **REP-OPEN-01 — Compteurs :** préciser instants de réinitialisation jour/semaine, fuseau horaire et ordre de cumul des plafonds et votes. Ne pas changer les seuils déjà validés.
- **REP-OPEN-02 — Score collectif de défaite :** la faction perdante reçoit −10 sur l'indicateur collectif pertinent et ses joueurs sont déplacés de 10 vers 500 ; préciser le champ technique exact dans le système de Puissance Nation et ses événements. **Ne pas confondre** réputation individuelle, alignement Groupe/Organisation et Puissance Nation ; KOTH seulement Nations.


## Territoire et Quarries

- **WORLD-OPEN-04 — Mines régénérables :** AxMines exclu. Choisir le mécanisme transitoire et tester la régénération sans changer les règles du monde minier ni déplacer les Quarries hors V3.
- **DISPLAY-OPEN-01 — Affichage RP :** le plugin TAB est exclu. Choisir un rendu pour les noms RP, le masquage staff et la liste des joueurs ; conserver la navigation Ultimate UI et les fonctions de la touche Tab. Aucun remplacement automatiquement validé.

- **QUARRY-OPEN-01 — Paramètres techniques :** niveau Mécanicien, prix/type d'item de scan, capture des machines staff, articulation pureté/coût entrant et combustible/sortant, limites de modules ×3. **Scan/pureté ET durabilité/dégradation coexistent**, confirmé par Ox.

## Joueur et économie

- **PLAYER-OPEN-01 — Vol de coffre :** 75 % du contenu révélé, puis au plus 25 % de cette part prélevable, et malus par pile sont des valeurs documentées à calibrer. Le seuil réputation est en revanche confirmé : malus seulement si la **victime >300**, indépendamment de l'auteur.
- **PLAYER-OPEN-02 — Mariage / Succession :** commandes, consentement et quantité de vie transférable restent à spécifier. Pour la succession, seul le départage d'une égalité exacte d'ancienneté reste ouvert ; comparaison entre responsables et repli sur le membre le plus ancien sans responsable sont décidés.
- **PLAYER-OPEN-04 — Wipe et prestige :** interface d'attribution des jokers et granularité d'un éventuel wipe staff d'une seule branche encore à préciser. Le staff choisit explicitement restitution normale ou aucune restitution, avec aperçu et journalisation ; ne pas rembourser une XP conservée. Taux d'un tiers exact, arrondi à la centaine inférieure, exceptions conservées et assiette héritage/Prospérité décidés. Le blocage GM est désormais rattaché à un événement partagé ; détails dans GM-OPEN-01.
- **WORLD-OPEN-01 — Préserver le monde joueur :** protection, exceptions RP et récupération des constructions après nouveau claim décidées dans V1. Les constructions reclaimées avant reset sont conservées. Définir explicitement les exceptions RP supplémentaires ; les autres mesures de préservation restent en discussion.
- **WORLD-IDEA-01 — Bannis recherchés morts :** idée mise de côté : autoriser l'entrée d'un joueur banni d'un monde en le plaçant « recherché mort », afin que les joueurs puissent le chasser sans désavantage ni sanction liés à cette chasse. Version, déclenchement, durée, identification et limites à concevoir. **Non validé pour développement ; ne remplace pas l'interdiction d'accès actuelle.**
- **PLAYER-OPEN-03 — Achievements :** le principe d'achievements comme source possible de progression du compte est évoqué directement ; les catégories « Communs/Légendaires/Secrets » et `/success` n'ont pas d'approbation explicite retrouvée et restent à confirmer.
- **ECO-OPEN-01 — Calibration réelle :** mesurer en jeu les taux de spawn, revenus horaires et effets du marché ; préciser arrondis/bornes. Les prix déjà validés ne doivent pas être modifiés automatiquement par une simulation.
- **ECO-OPEN-07 — Marché dynamique :** fixer la fenêtre de ventes et le volume de référence par minerai, le comportement au démarrage ou avec peu de données, la formule de variation, les prix plancher/plafond, l’arrondi et la cadence de mise à jour. Préciser les limites d’achat et le financement du comptoir ainsi que les prix indexés (dont les tokens et les plots cités dans le CDC) et le moment où eux aussi sont recalculés.
- **ECO-OPEN-02 — HDV :** aucun HDV en V1, V2 au plus tôt ; version exacte et choix Steam-like custom/AuctionHouse ouverts. Achat refusé avant débit si le lot ne tient pas dans l'inventaire. Objets non récupérés vers le coffre personnel Objets Perdus : accès partout, retrait uniquement, dépôts automatiques et commande déjà décrits dans V2. Restent capacité/pagination et durée de conservation des objets HDV ; sort des recettes de ventes non réclamées encore ouvert.
- **ECO-OPEN-03 — Pierre de voyage :** préciser sa relation exacte avec les quatre types de portails. La téléportation directe historique est abandonnée, mais les autres usages ne sont pas finalisés.

## Versions futures et Recherche Nation

- **V5+-OPEN-01 :** artefacts personnels V5 et objectifs collectifs Nation V7 sont décidés. Restent à concevoir crédits, catégories, coûts, effets, probabilités et droits ; préciser le périmètre Recherche/Boutique associé à ces systèmes dans le [CDC V7](../CDC/V7.md).

## Événements RP — concepts confirmés, paramètres ouverts

- **TRIBUNAL-OPEN-01 :** Tribunal RP **validé le 15 septembre 2026** ; définir dépôt de plainte, représentation, éventuelle automatisation, montants et durées. Le GM reste juge/arbitre du dispositif décrit.
- **PROPAGANDE-OPEN-01 :** Propagande **validée le 15 septembre 2026** ; campagne Nation payée en oboles, affiches et slogans PNJ, effet visuel/RP seulement. Coût, durée, quota et validation GM éventuelle restent à préciser.

## Arbitrages de périmètre du 23 septembre — encore ouverts

- **SCOPE-OPEN-01 — Commercial V3/V4 :** définir chacune des facilités pour les activités RP d’Organisations, puis les automatisations de contrats, production, items, prix, commandes et journaux spécifiques. Ne pas confondre « entreprise » et entité/organisation.
- **SCOPE-OPEN-02 — Banque :** version post-V1 des agrandissements, capacités étendues, paliers, ressources et tarifs à décider. Coffre physique unique, permission de casse par rôle, capacité initiale et devenir des items sont décidés dans V1.

- **PRESTIGE-OPEN-02 — Combat :** évaluer le remplacement des dégâts PvP par +0,1 vitesse d'attaque par point (plafond 2 points confirmé), confirmer l'effet et sa portée PvP/PvE. Ne pas activer la proposition automatiquement.
- **PRESTIGE-OPEN-03 — Artisan :** réduction d'usure sur tous les outils retenue ; pourcentage par point, plafond, liste exacte des objets considérés comme outils et interaction avec les autres réductions d'usure à spécifier.
- **PRESTIGE-OPEN-04 — Charisme :** +10 % par point décidé, plafond de 3 points inchangé ; préciser arrondis et ordre avec les plafonds quotidiens/hebdomadaires, sans inventer de dépassement.
- **METIER-IDEA-01 — Houe et pelle :** idée mise de côté pour d'éventuels avantages de fermier/constructeur : la houe attire le joueur ciblé vers son utilisateur ; la pelle soulève la cible puis la projette derrière son utilisateur. Aucun développement ni version décidés ; portée, délai, ciblage et protections restent à concevoir si l'idée est reprise. Aucun droit de contourner les entraves ou les protections des mondes.
- **SCOPE-OPEN-03 — Réputation :** détail du noyau V2, extension V3 et tri des commandes : consultation de modération V1, consultation ordinaire/admin V2, classement Réputation V3, votes Groupes V3 ; spécifier activation des indicateurs visuels Infâme/Légendaire sans créer de score de toxicité.
- **SCOPE-OPEN-04 — Nations :** création officielle et commerce Nation ↔ Organisation V6, mais socle (droits, permissions, mondes, capacité, relique, guerres) non attribué par défaut ; Puissance, propagande, émissaires et objectifs collectifs d’artefacts V7.
- **SCOPE-OPEN-05 — VIP :** avantages hors Housing laissés à leur répartition provisoire ; **Housing intégral V4**.

> Référence : [décisions directement exprimées](../Roadmaps/Roadmap_Complete.md). Seuls les points non résolus figurent dans ce registre.

- **SCOPE-OPEN-06 — Alignement :** le calcul Groupe/Organisation utilise la réputation individuelle, absente en V1. Version exacte d’activation V2 ou V3, calcul collectif et conditions d’affichage à préciser.
- **SCOPE-OPEN-07 — HDV :** V1 sans HDV. Fixer la version exacte à partir de V2 et l'activation du seuil de réputation 200, sans l'imposer dès le noyau Réputation.

## Détails encore à concevoir — sans recopier les CDC

- **ECO-OPEN-04 — Outillage commercial V3/V4 :** attribuer séparément items uniques/recettes GM, activation des items, contrats et livraison, paiements automatiques, réglages de prix et journaux spécifiques. Ne pas recréer une entité Entreprise ni reporter le coffre V1. Définir le financement du paiement crafteur au dépôt et sa déduction éventuelle à la vente ; les anciennes formules ne constituent pas une décision. Prix B2B et durée/annulation des contrats à préciser dans ce cadre.
- **QUARRY-OPEN-02 — Accès :** exclusivité éventuelle par activité d'Organisation, plafond de machines et spécialisation de production non tranchés ; ne pas imposer la limite de cinq de l'ancien brouillon.
- **REP-OPEN-04 — Actions :** répartir et préciser les effets des impôts, soins, dons, potions, animaux, cultures, contrats, Downs et attaques ; distinguer les votes Groupe et top-serveur des variations de réputation. Définir l'inactivité (cadence du retour vers 500), les commandes et permissions sans réintroduire un score caché de toxicité.
- **NATION-OPEN-01 — Socle V6 :** détailler passage volontaire sur ticket, conditions d'accès, avertissement du changement de gameplay, capacité et extensions, appartenance unique Nation, acquisitions de mondes et skins. Aucun tarif ou plafond tiré d'une simulation n'est une validation.
- **NATION-OPEN-02 — Relique de Fondation :** principe d'une relique donnée à chaque Nation à sa création retenu ; item, affichage et effet éventuel à définir. Ne pas ajouter automatiquement un système d'objets uniques serveur volables.
- **NATION-OPEN-03 — Guerres :** version des KOTH Nations, déroulement des manches, commandes GM, conséquences et raccordement des scores à préciser. Les formules de réputation sont conservées dans V7 sans décider de la version des KOTH.
- **NATION-OPEN-04 — Puissance V7 :** arrêter les coefficients argent/membres/réputation/guerres/artefacts, le calcul collectif de réputation et la règle de défaite. Définir le reset saisonnier et les droits sur les artefacts personnels utilisés collectivement ; ne pas confondre retrait d'un bonus collectif et suppression de la propriété individuelle.
- **NATION-OPEN-05 — Recherche/Boutique :** définir crédits de contribution, catégories autorisées, coûts/paliers, permissions et lien éventuel avec les métiers. Les anciens bonus contredisant claims achetés, accès au Bas-Fonds ou portails physiques ne sont pas des exceptions en attente d'activation.
- **DUNGEON-OPEN-01 — Failles V5 :** recette, fermeture avec joueurs à l'intérieur, délai éventuel de retour, équipement perdu ou conservé, butin et probabilités à définir.
- **METIER-OPEN-01 — Expertise :** verrouillage du métier et changement d'Expertise uniquement au wipe reportés ; préciser modalités de changement et mémorisation lors d'un abandon/reprise. Une seule Expertise facultative, deux métiers de domaines distincts et délais ordinaires de 7 jours après entrée puis 2 jours après départ par emplacement décidés. Vérifier l'extensibilité avant le choix technique ; éventuelles exceptions VIP non validées.
- **METIER-OPEN-04 — Arbre de progression :** tous les troncs communs progressent jusqu'au seuil de choix du métier, puis sont bloqués sans stockage d'XP supplémentaire tant qu'aucun métier n'est choisi. Continuité sans retour au niveau 1, métier au niveau 40 théorique et Expertise au niveau 70 théorique. Restent calibration, plafond (100 arbitraire), courbe d'XP, points/cases et redistribution, répartition fine métiers/Expertises. Changement au sein d'un domaine : tronc conservé, nouvelle branche au niveau 40 théorique et ancienne progression restaurée à sa reprise, sans transfert. Points du tronc et de chaque branche conservés séparément, y compris non dépensés, sans transfert ni réattribution ; hors jokers après wipe. Assiette des jokers décidée dans V2 : chaque tronc une fois, XP spécifique de toutes les branches et jokers non dépensés.
- **METIER-OPEN-02 — Provenance :** aucun revenu ni XP à la casse d'un bloc posé par un joueur ; récoltes après croissance (cultures et arbres plantés) éligibles aux récompenses du métier actif. Restent les blocs transformés/déplacés et les récompenses des créatures/productions automatisées.
- **METIER-OPEN-03 — Réanimation :** branche exacte, premier palier bas et date d'activation à préciser. Recherche du médecin éligible le plus proche dans le même monde et alerte de tous les médecins éligibles du groupe décidées ; restent la portée intermonde de l'alerte de groupe, le cas des deux appartenances et le traitement sans médecin disponible. Déblocage automatique dans le métier actif, sans case facultative ni Expertise, décidé ; ne pas modifier les voies hôpital/automatique/GM.

- **GM-OPEN-01 — Événements suspendus.** Revoir le fonctionnement avant réactivation. Conserver les données et le parcours de test existants.
- **PLAYER-OPEN-13 — Liaison Discord et hub.** Identifier le système de liaison effectivement installé et la politique de liaison obligatoire ou facultative. Choisir le canal de notification lorsque le joueur est hors ligne et la présentation des données V3 de Prestige et d’héritage personnel. La consultation du successeur de groupe utilise les données du module Groupes.
- **ECO-OPEN-08 — Tirage de skins par clé.** Fixer les sources, le coût et la transférabilité des clés, puis composer le catalogue par rareté. Définir le contenu des lootboxes à 100 tokens dans les limites du CDC. Tester l’intégration de Phoenix Crates pour les lootboxes et de SkinsRestorer pour l’application des skins. Raccorder les droits détenus, dont les achats existants et les skins de groupe. Vérifier la reprise du débit de la clé et de l’attribution du skin après une interruption.

## Architecture publique — arbitrages du 28 septembre

- **METIER-IDEA-02 — Quotas de récolte/fabrication :** idée explicitement mise de côté, sans développement V1/V2 imposé. Exemples non validés : 10 équipements par semaine ou 50 blocs cassés par jour ; augmenter les capacités via les atouts. Aucun quota ni blocage actif ; périmètre, comptage et recharge à étudier seulement si l'idée est reprise.
- **METIER-OPEN-06 — Recettes :** définir les recettes de base, celles apprises dans le tronc commun et celles réservées au métier/à l'Expertise. Intention exprimée : le tronc commun ouvre davantage que les bases, sans tout permettre. Liste, déblocage automatique ou par points et voies de fabrication à couvrir restent à préciser, indépendamment des quotas mis de côté. Recettes du métier quitté mémorisées mais inutilisables jusqu'à reprise ; recettes du tronc conservées sous leurs prérequis.
- **METIER-OPEN-05 — Chemins d'atouts :** arbre par domaine avec tronc commun, métiers et chemins internes jusqu'aux branches d'Expertise avancées. Définir coûts, prérequis, exclusions et redistribution sans autoriser plusieurs métiers du même domaine. Quatre domaines retenus ; Horloger et Divers retirés.

- **ARCH-OPEN-01 — Compatibilité :** le [prototype Groupes](../../Plugin/README.md) cible Paper 26.2 build 129 stable, Java 25 minimum, avec 64 tests automatisés réussis. Cela ne valide ni la pile de production complète ni la charge à 60 joueurs. Figer les dépendances retenues selon la [sélection technique](../Choix_Plugins.md), obtenir le JAR/version Ultimate UI et tester arbres dynamiques et manipulations d'inventaire ; sa documentation API est disponible mais sa licence n'est pas open source. Refus de connexion avec orientation vers un ticket si le pack est refusé ou échoue à charger, décision inchangée. Préciser si les réglages du mod vocal côté client sont une exception à l'exigence « toutes les interfaces Ultimate UI ».
- **ARCH-OPEN-02 — Réseau :** architecture préparée pour une extension multiserveur ultérieure, non imposée au lancement V1. Données partagées et transferts à définir avant cette extension.


- **OPS-OPEN-02 — Mise en œuvre des sauvegardes :** horaire matinal précis, déclenchement et contrôle des sauvegardes pré-event, rétention et procédure de restauration à spécifier ; les deux obligations de sauvegarde sont décidées dans V1.

Les hypothèses chiffrées et versions abandonnées ne sont pas reproduites ici. Leur consultation exceptionnelle passe par l'historique Git ; elles ne constituent pas une seconde spécification.


- **PLAYER-OPEN-09 — Fraude au wipe :** personnage restant effacé, suppression des biens détournés puis sanction décidées. Seuls la nature des sanctions et le traitement des biens déjà consommés/dépensés restent à définir ; aucun retrait automatique des points de Prestige ajouté.

- **PRESTIGE-OPEN-06 — Phase après wipe :** attribution et redistribution réservées à l'après-wipe, tarif de 25 tokens par point redistribué décidés. Préciser la validation/fermeture de cette phase, le sort des points laissés non attribués et le moment autorisé pour acheter des points supplémentaires. Ne pas rendre les bonus modifiables pendant la vie du personnage.

## Vérification documentaire du 1er octobre — arbitrages réellement manquants

- **GROUP-OPEN-01 — Mesure d'inactivité :** moyenne de 3 h de jeu par membre chaque semaine sur deux semaines confirmée. Restent semaines civiles/glissantes, fuseau, AFK, calcul de l'effectif avec adhérents/arrivées/départs et déclenchement lorsqu'une seule des deux semaines est insuffisante. Fixer notifications et retour d'activité après jeudi. Liste d'exceptions GM décidée ; durée/expiration et exemption tardive à préciser. Transfert de chef pour inactivité distinct du départ/wipe encore ouvert.
- **GROUP-OPEN-02 — Pillage :** calendrier, accès sans claim, pillage/destruction et exclusion du coffre de faction décidés dans V1. Restent pose de blocs durant le pillage et devenir du coffre de faction après déclaim puis reset (le groupe n'est pas automatiquement dissous). Définir reprise des échéances après panne pour ne pas supprimer directement un claim sans sa phase de pillage. Commandes GM de suppression, pillage et transfert décidées ; syntaxe, types de propriétaires et contrôles du transfert encore ouverts.
- **STAFF-OPEN-01 — Médiation :** sanctions du Modérateur RP confirmées, ban définitif Admin uniquement. Reste à identifier qui peut isoler/téléporter un joueur quand la médiation le demande au Modérateur ordinaire, décrit comme passif ; ne pas confondre les deux grades.
- **VIP-OPEN-02 — Banque privée :** confirmer ce stockage personnel historique (6 cases et extensions VIP), son accès et sa version. Ne pas le confondre avec les 36 cases collectives V1 ou le coffre Objets Perdus V2, ni déduire ses extensions de celles de faction.
- **WORLD-OPEN-02 — Retours et reset :** retour aléatoire à un point administré du monde joueur à la fermeture/connexion confirmé dans V1. Définir repli si liste vide ou points dangereux/indisponibles, déplacement du corps hors ligne, évacuation d'une zone avant reset et commandes Admin. Aucun retour ne supprime coma, entraves ou blocage GM.
- **WORLD-OPEN-03 — Reset manuel d'un claim :** ancienne commande `/f resetclaim` hebdomadaire prévue pour un « chunk farm », type supprimé. Maintien, périmètre, confirmation et protection des constructions/coffres à décider ; aucune restauration implicite du type Farm.
- **ECO-OPEN-05 — Transactions et bénéficiaires :** identifier la faction percevant une taxe/salaire lorsqu'un joueur appartient à deux groupes, le cumul des salaires de faction et l'arrondi des bonus en fractions d'obole. Montants fixes hors groupe et bonus VIP sur salaire de faction uniquement décidés. Définir la trésorerie Capitale et son éventuel rattachement au monde ; l'intégralité du coût de réanimation automatique lui revient.
- **ECO-OPEN-06 — Calibration contradictoire :** plafond annoncé de 20¢ pour les blocs contre améthyste bourgeonnante à 28¢ ; ne pas inventer une exception ou un moyen d'obtenir le bloc. Les trois revenus simulés ne suivent pas le même rendement à mélange/prix fixes : recalculer les hypothèses avant équilibrage, sans modifier les tarifs confirmés.
- **PLAYER-OPEN-10 — Faiblesse II et Lenteur I :** durée de connexion décidée. Préciser le comportement lors de la consommation de lait, de la mort et des autres mécanismes de nettoyage d’effets.
- **PLAYER-IDEA-02 — Récupération par la faction :** proposition à confirmer : un membre de la même faction disposant d'une permission dédiée pourrait récupérer tout l'équipement du membre Down sans limite de racket. Préciser armure/main secondaire, groupes multiples, journalisation et distinction entre récupération RP légitime et détournement frauduleux avant wipe. Aucun droit illimité actif tant que l'idée n'est pas validée.
- **PLAYER-OPEN-12 — Transport et concurrence médicale :** transport du corps par médecin demandé, méthode à choisir (porter/traîner/brancard). Définir interruption, cible hors ligne, porteur déconnecté, portails et restrictions GM/entraves. Seconde demande de réanimation annulée si la première est en cours, décision acquise ; préciser expiration/annulation d'une demande abandonnée pour éviter un verrou permanent.
- **REP-OPEN-05 — Traque V3 :** tableau des neutres limité à 100–750, alors que les chasseurs commencent à 1 000 ; statut 751–999 à préciser. Harmoniser ensuite toutes les bornes sans modifier les seuils Infâme/Légendaire.
- **HOUSING-OPEN-01 — Cas de perte V4 :** impayés, délai de notification, sort des blocs/conteneurs et articulation du wipe avec la récupération. Un transfert au coffre Objets Perdus ne peut conserver des biens que le wipe doit supprimer ; conservation illimitée après simple inactivité déjà décidée.
- **PRESTIGE-IDEA-01 — Archétypes narratifs :** titres de réincarnation selon les points attribués ; idée en suspens, non confirmée. Ne crée ni nouvelles branches ni changement aux points conservés.
- **CASINO-OPEN-01 — Livraison V3 :** catalogue, prix, probabilités, statut des Rubies au wipe et vérifications nécessaires à la publication. Achat internet uniquement retrouvé dans `b97a9ef` ; l'ancien « non achetables » n'est pas une règle concurrente.
