# Plugins existants — sélection technique WayRift

Recherche du **1er octobre 2026**, sur les dépôts, documentations et fiches des auteurs ; décisions de sélection mises à jour le **7 octobre 2026**. Aucun ensemble complet de plugins n'a été exécuté pour cette étude. Les CDC restent la seule source des règles ; ce document compare les moyens de les réaliser, sans recopier les spécifications.

## Décisions de sélection

- **Retenus par Ox :** LuckPerms, WorldGuard, FAWE, Multiverse-Core, CoreProtect, Grim, Citizens et MythicDungeons. Leur sélection ne certifie ni une version précise ni leur fonctionnement ensemble.
- **Ultimate UI obligatoire** pour les interfaces WayRift. Connecteur et panneaux encore à réaliser ; aucune interface concurrente de remplacement n'est validée.
- **AdvancedRegionMarket reste un candidat**, pas un choix définitif. Les autres recommandations ci-dessous restent également des candidats tant qu'elles ne sont pas explicitement retenues.
- **AxMines et TAB exclus : ils ne seront pas utilisés.** Aucun remplacement n'est choisi automatiquement. Les besoins de mines régénérables et d'affichage RP restent à couvrir.
- [Prototype Groupes 0.1.3](../Plugin/README.md) : sources disponibles, 64 tests automatisés réussis ; banque, claims, autres modules et interface Ultimate UI non livrés.

## Conclusion

Réutiliser les outils génériques éprouvés : permissions, protection, édition de monde, logs, sanctions, PNJ et contenu. Garder dans WayRift les règles qui relient personnage, groupe, argent, coma, wipe, métiers et réputation. Un gros plugin de factions ou de RPG ne doit pas imposer son modèle de données à tout le projet.

**Ordre des prototypes : Ultimate UI, coma/corps, métiers, puis transactions/claims.** Ces interfaces sont les principaux risques de développement. Source disponible, licence libre, API documentée et compatibilité de version sont quatre vérifications différentes.

## Version serveur et niveau de preuve

- Lors de l'étude du 1er octobre, la page officielle [Paper](https://papermc.io/downloads/paper) présentait **26.2** comme téléchargement principal et **26.3** comme expérimental. Le prototype Groupes cible **Paper 26.2 build 129 stable**, Java 25 minimum, compilé avec JDK 26. La pile de production complète et sa charge à 60 joueurs restent à valider ; ne pas forcer une mise à jour avant que les dépendances suivent. Le numéro ancien « 23.3 » ne constitue pas une cible exploitable.
- [Ultimate UI](https://builtbybit.com/resources/ultimate-ui.105345/) annonce notamment Paper/Folia/Purpur et 26.1–26.3. C'est une déclaration de l'éditeur, **pas la preuve** que les écrans WayRift ou tous les autres plugins fonctionnent ensemble.
- [CoreProtect](https://github.com/PlayPro/CoreProtect) mentionne des téléchargements jusqu'à 26.2 ; [AdvancedRegionMarket](https://www.spigotmc.org/resources/advancedregionmarket.58732/) liste 26.2 parmi ses versions testées. Vérifier le fichier réellement distribué et ses dépendances au moment de figer la pile.
- Les pages consultées de [ReviveMe](https://builtbybit.com/resources/reviveme.38558/) et [NexusRevive](https://modrinth.com/plugin/nexusrevive) ne prouvent pas une prise en charge 26.2 : respectivement liste jusqu'à 1.21 et 26.1.x. **Ne pas les promettre compatibles avec la base proposée.**
- Pour les autres candidats : licence/fonctions documentées ci-dessous, mais version exacte commune **non certifiée**. Figer serveur, Java, versions de plugins et bibliothèques après les essais ; éviter « toutes les dernières versions » sans matrice de compatibilité.

## Socle V1 et exploitation

Chaque lien renvoie à une source primaire. La liste « Retenus par Ox » ci-dessus fait foi pour les choix ; les recommandations restantes ne valent pas décision d'installation. Aucun libellé ne signifie qu'un connecteur WayRift est déjà réalisé.

| Besoin | Candidat et licence constatée | Avis pour WayRift / travail restant |
|---|---|---|
| Permissions staff, abonnements et accès techniques | [LuckPerms](https://github.com/LuckPerms/LuckPerms), MIT | **Retenir.** Ses groupes de permissions ne remplacent pas les Groupes RP. Connecteur pour les droits techniques ; rôles internes de faction sous contrôle WayRift. |
| Affichage de valeurs | [PlaceholderAPI](https://github.com/PlaceholderAPI/PlaceholderAPI), GPL-3.0 | **Retenir si nécessaire aux écrans.** Lecture des valeurs ; aucune transaction ou permission ne doit dépendre d'un texte affiché. |
| Interfaces personnalisées | [Ultimate UI de Xqedii](https://builtbybit.com/resources/ultimate-ui.105345/), commercial, non open source, avec DRM | **Imposé par le projet**, mais prototype bloquant avant promesse. Vérifier API, mises à jour dynamiques et interaction avec les objets ; menus tiers remplacés ou inaccessibles, pas simplement recolorés. |
| Mondes multiples | [Multiverse-Core](https://github.com/Multiverse/Multiverse-Core), BSD-3-Clause | **Retenir si son gestionnaire de mondes est utile.** WorldModule garde horaires, retours miniers et état persistant du joueur. Ne pas importer d'inventaires séparés par monde sans décision. |
| Zones staff, protections et Housing futur | [WorldGuard](https://github.com/EngineHub/WorldGuard), LGPL-3.0 | **Retenir.** Définir la priorité entre ses régions et les claims WayRift ; il ne fournit pas notre calendrier de pillage. |
| Construction et restauration ciblée | [FastAsyncWorldEdit](https://github.com/IntellectualSites/FastAsyncWorldEdit), GPL-3.0, ou WorldEdit requis par WorldGuard | **Retenir une pile cohérente**, pas deux moteurs d'édition redondants. Filtrer les zones à restaurer et revalider les claims avant modification ; la régénération hebdomadaire reste orchestrée par WayRift. |
| Pré-génération | [Chunky](https://github.com/pop4959/Chunky), GPL-3.0 | **Retenir pour préparer les mondes.** Pré-générer ne remplace ni sauvegarde ni restauration hors claim. Mesurer la charge avant lancement. |
| Mines transitoires V1/V2 | Mécanisme à sélectionner, sans AxMines | **Choix technique ouvert.** Conserver le besoin de zones régénérables ; ne pas l'assimiler aux Quarries V3. |
| Historique du terrain et enquêtes | [CoreProtect](https://github.com/PlayPro/CoreProtect), Artistic-2.0 | **Retenir.** Compléter par les journaux métier WayRift pour argent, banque virtuelle, corps et wipe. Ce n'est pas une sauvegarde cohérente de toute la base et des mondes. |
| Sanctions | [LibertyBans](https://github.com/A248/LibertyBans), principalement AGPL-3.0, parties LGPL-3.0 | **Premier candidat.** Brancher les permissions Modérateur/Modérateur RP ; conserver sanctions au compte, sans alimenter la réputation. Vérifier la licence du composant API utilisé. |
| Anti-triche | [Grim](https://github.com/GrimAnticheat/Grim), GPL-3.0 | **Un seul anti-triche de départ.** Tester transport, entraves, téléportations et attributs de combat ; pas de double Grim+Vulcan automatique ni sanction aveugle sur des mécaniques custom. |
| Anti-Xray et mesures | [Anti-Xray de Paper](https://docs.papermc.io/paper/anti-xray/) et [spark intégré](https://docs.papermc.io/paper/profiling/) | **Réutiliser les fonctions du serveur.** Paper intègre spark depuis 1.21. Inutile d'empiler des plugins équivalents sans besoin mesuré. |
| Messages privés et utilitaires | [EssentialsX](https://github.com/EssentialsX/Essentials), GPL-3.0 | **Optionnel et réduit au nécessaire.** `/msg` doit fonctionner en coma ; `/home`, `/back`, `/tpa`, `/heal`, etc. ne doivent pas contourner le RP. Ne pas laisser deux systèmes posséder les mêmes soldes. |
| Pont économique | [VaultAPI](https://github.com/MilkBowl/VaultAPI), LGPL-3.0 | **Connecteur**, pas banque ni monnaie autonome. Choisir un unique fournisseur de solde et vérifier les garanties de ses débits/crédits ; l'API générique ne remplace pas le journal transactionnel WayRift. |
| PNJ | [Citizens](https://github.com/CitizensDev/Citizens2), OSL-3.0 | **Retenir pour les PNJ.** Edition commerciale et code sous licence sont deux sujets distincts. Noms, dialogues et conditions passent par connecteurs ; attention aux versions liées aux entités. |
| Quêtes et scènes GM | [BetonQuest](https://github.com/BetonQuest/BetonQuest), GPL-3.0 | **Très adapté au contenu narratif.** Exposer des actions WayRift ; ne pas stocker le wipe ou les restrictions médicales uniquement dans un script de quête. Dialogues à raccorder à Ultimate UI. |
| Affichage RP et liste des joueurs | Mécanisme à sélectionner, sans le plugin TAB | **Choix technique ouvert.** Conserver noms RP, masquage staff et liste des joueurs ; la touche Tab et la complétion ne sont pas supprimées. |
| Lootboxes | [Phoenix Crates](https://www.phoenixplugins.com/docs/phoenix-crates) | **Retenu pour la lootbox à 100 tokens.** Paper 26.2 couvert par la documentation éditeur. API réservée à Premium. Raccordement au solde de tokens et recette de l’attribution encore à faire. |
| Skins | [SkinsRestorer](https://modrinth.com/project/skinsrestorer), GPL-3.0 | **Retenu pour appliquer les skins.** WayRift conserve les droits de possession sur le compte, y compris après un wipe. Valider l’équipement sur Paper avec SkinsRestorer installé. |
| Voix de proximité | [Plasmo Voice](https://github.com/plasmoapp/plasmo-voice), LGPL-3.0 | **Candidat cohérent avec l'inventaire antérieur.** Le vocal nécessite son mod client ; sans celui-ci on peut normalement jouer sans voix. Un resource pack ne le remplace pas. Réglages du mod hors Ultimate UI : exception à confirmer. |
| Discord | [DiscordSRV](https://github.com/DiscordSRV/DiscordSRV), GPL-3.0 et fichier de licence additionnel | **Optionnel.** Un seul pont Discord ; isoler chat RP, staff et journaux, sans publier positions ou données privées par défaut. |
| Boutique et livraison au compte | [Tebex-Minecraft](https://github.com/Tebexio/Tebex-Minecraft), GPL-3.0 | **Candidat officiel.** Accusé de livraison et dédoublonnage ; droits du compte séparés des biens effacés au wipe. La licence du plugin ne couvre pas les conditions commerciales du service. |
| Carte web | [BlueMap](https://github.com/BlueMap-Minecraft/BlueMap), MIT | **Optionnel**, pas nécessaire au cœur V1. Ne pas révéler joueurs cachés, secrets ou mondes non publics ; limiter le rendu aux ressources disponibles. |

## Domaines qui demandent un véritable choix

### Métiers V2 : réutiliser un moteur, pas subir son système

| Candidat | Possibilités vérifiées | Conclusion |
|---|---|---|
| [AuraSkills](https://github.com/Archy-X/AuraSkills), GPL-3.0 | Source, compétences/statistiques/capacités configurables, [API de contenu personnalisé](https://github.com/Archy-X/AuraSkills/blob/master/wiki/api.md) | **Premier prototype open source.** Évaluer moteur de gains et effets ; progression de domaines, choix de deux métiers et restitution au wipe restent orchestrés par WayRift. |
| [Jobs Reborn](https://github.com/Zrips/Jobs), fichiers GPL-3.0 et Apache-2.0 | Actions métier, XP/revenus, API ; dépendance CMILib | **Alternative pour les actions rémunérées.** Ne pas superposer ses niveaux à ceux d'AuraSkills et WayRift. Contrôler exactement la partie réutilisée et ses dépendances. |
| [AdvancedSkills](https://github.com/AdvancedPlugins/Skills) | Classes/talents configurables annoncés ; dépôt public de fichiers par défaut/support, pas source complète du moteur | **Candidat commercial secondaire.** La page [API](https://skills.advancedplugins.net/dev/api) consultée ne suffit pas à prouver les opérations nécessaires. Demander un exemple fonctionnel et la couverture hors ligne avant achat. |
| [AdvancedJobs](https://github.com/AdvancedPlugins/Jobs) | Métiers configurables annoncés ; dépôt public de configurations/support | **Pas de fork open source démontré.** Vérifier API et fonctionnement sans ses menus avant de l'adopter ; sa qualité visuelle ne prouve pas l'adaptation au modèle WayRift. |

**Test éliminatoire :** un domaine partagé jusqu'au choix, une branche quittée conservée sans bonus, seuil sans XP stockée, points attachés à leur origine, wipe avec restitution exacte et sans duplication. La documentation AuraSkills indique que les données d'un joueur hors ligne ne sont pas chargées de manière exploitable par son accès utilisateur courant : traiter ce cas explicitement, sans modifier un profil par défaut en croyant effacer les vraies données.

Recommandation : modèle de progression sous autorité WayRift, puis un connecteur au moteur retenu. Si obtenir ce modèle exige de maintenir un lourd fork de progression, coder ce cœur directement devient plus simple que cumuler trois systèmes. Ne décider qu'après prototype, pas sur une promesse d'absence de lag.

### Coma, corps et réanimation

- [ReviveMe de FavioMc19](https://builtbybit.com/resources/reviveme.38558/) : produit commercial non open source, candidat pour l'état Down ; vérifier les événements/API du build retenu. Ne pas le confondre avec des plugins homonymes de vies limitées et fantômes.
- [NexusRevive](https://modrinth.com/plugin/nexusrevive) décrit portage, fouille et événements de réanimation. La fiche indique MIT mais son lien source `zlAquiles/NexusRevive` a répondu **404** pendant l'audit : **fork non vérifiable**, donc pas une base retenue à ce stade. Ses réglages par défaut de mort/déconnexion ne constituent pas les règles WayRift.
- **Porter un joueur Down est réalisable en principe** : la fiche NexusRevive décrit déjà un portage. Pour un corps hors ligne, il faut une représentation serveur reliée à l'inventaire autoritaire, pas une copie d'inventaire dans un PNJ. Le prototype doit tester déconnexion du porteur, cible reconnectée, crash, annulation et changement de monde.
- Le gestionnaire WayRift conserve l'autorité sur coma, coûts, entraves, restrictions GM, wipe et réanimation hors ligne. Un plugin de revive qui ne permet pas de désactiver ses propres morts, menus ou sauvegardes incompatibles doit être écarté.

### Groupes, claims et inactivité

[Towny](https://github.com/TownyAdvanced/Towny) fournit un modèle de villes/nations, mais n'est pas un équivalent direct du modèle WayRift. Son dépôt indique une licence **CC BY-NC-ND 3.0**, à ne pas présenter comme une base librement redistribuable en fork commercial. Ses fonctions Nations ne doivent pas entrer en V1.

**Recommandation : FactionModule propre**, adossé à WorldGuard pour les régions/protections utiles. Deux appartenances, rôles définis par le chef, coffre unique, succession et pillage avec banque exclue justifient ce choix. OxyTowns, cité historiquement, n'est pas certifié disponible, licencié ou maintenu par cette recherche : obtenir son code et ses droits avant d'en faire une dépendance.

Le reset doit vérifier à nouveau les claims au moment de toucher le terrain. Un statut pillable n'est pas un simple retrait global de WorldGuard, car le coffre de faction et les zones voisines restent protégés.

### Objets personnalisés, recettes, véhicules et cosmétiques

| Candidat | Licence / ouverture | Avis |
|---|---|---|
| [CraftEngine](https://github.com/Xiao-MoMi/craft-engine) | Code communautaire GPL-3.0 ; édition Premium avec fonctionnalités/support distincts | **Premier candidat à prototyper si l'ouverture du code prime.** Objets/blocs/recettes et API ; vérifier la fusion du pack Ultimate UI. Ne pas attribuer les fonctions Premium à l'édition communautaire. |
| [ItemsAdder](https://wiki.itemsadder.com/developers/java-api/) | API publique ; aucune licence libre du moteur établie ici | **Alternative commerciale**, déjà présente dans l'ancien inventaire. Tester le pack commun, les recettes verrouillées par métier et les métadonnées au transfert/wipe. |
| [Nexo](https://dev.nexomc.com/) | Produit de contenu personnalisé ; [organisation GitHub](https://github.com/Nexo-MC) publique ne prouvant pas l'ouverture du moteur | **Alternative à examiner**, pas à installer en plus des deux autres. Exiger licence, API et versions exactes du moteur. |
| [Oraxen](https://github.com/oraxen/oraxen) | Source consultable mais [licence restrictive](https://github.com/oraxen/oraxen/blob/master/LICENSE.md) ; redistribution du code/build modifié interdite sans autorisation | **Pas une base de fork public recommandée.** Extension via API distincte à examiner ; ne pas le qualifier de GPL par habitude. |
| [UltraCosmetics](https://github.com/UltraCosmetics/UltraCosmetics) | AGPL-3.0 | **Candidat pour cosmétiques**, menus/effets à filtrer pour le RP et Ultimate UI. Ne couvre pas automatiquement vitesse, durabilité et droits des karts WayRift. |
| [LibsDisguises](https://github.com/libraryaddict/LibsDisguises) | Source/API publiques ; droits exacts à vérifier pour le build choisi | **Option GM**, pas un moteur de personnages. Vérifier ses dépendances réseau ; le dépôt consulté demande PacketEvents, donc ne pas reprendre aveuglément l'ancienne dépendance ProtocolLib. |

**Un seul moteur principal d'objets et un pack final cohérent.** Les objets de quête, entraves, artefacts et véhicules peuvent partager son rendu ; leurs règles restent dans leurs modules. Aucun plugin de kart exact, de génétique ou de Quarry conforme au CDC n'a été validé dans cet audit.

### Commerce et HDV — jamais en V1 pour l'HDV

| Candidat | Licence / intérêt | Limite WayRift |
|---|---|---|
| [zAuctionHouse V4](https://github.com/GroupeZ-dev/zAuctionHouse) | Source et API présentes, MIT ; produit présenté comme Premium | **Premier candidat HDV à évaluer.** Sa documentation annonce zMenu comme dépendance : Ultimate UI n'est pas interchangeable par simple configuration. Prototype ou adaptation nécessaire avant choix. |
| [QuickShop-Hikari](https://github.com/QuickShop-Community/QuickShop-Hikari) | Dépôt indiquant GPLv3/AGPLv3, nouvelles contributions AGPLv3 ; boutiques physiques, API | **Bon candidat pour échoppes**, pas remplacement de l'HDV ni des contrats B2B. Séparer stock commercial et banque protégée de faction. |
| [Shopkeepers](https://github.com/Shopkeepers/Shopkeepers) | GPL-3.0, vendeurs PNJ et API | **Candidat aux échanges PNJ.** Interface de commerce native à adapter ou écarter si elle ne peut respecter Ultimate UI ; Citizens seul peut suffire comme point d'entrée. |

Vérifier avant adoption : vendeur hors ligne, achat refusé sans place, confirmation, expiration d'annonce, objets perdus, suppression des annonces/recettes au wipe, métadonnées d'objets et concurrence. La fiche zAuctionHouse comporte aussi des fonctionnalités planifiées : ne pas les compter comme livrées. La version exacte d'arrivée de l'HDV reste ouverte à partir de V2.

Le coffre Objets Perdus V2 reste un stockage personnel WayRift à dépôt automatique et retrait contrôlé. Un sac à dos, une banque ou une boîte aux lettres tiers ne sont pas des équivalents automatiques.

### Housing V4, donjons V5 et versions suivantes

- **Housing V4 : [AdvancedRegionMarket](https://github.com/alex9849/advanced-region-market), Apache-2.0**, premier candidat pour vente/location de régions WorldGuard. Tester accès Ultimate UI, calendrier de paiement, réputation, perte d'habitation et transfert des objets ; ne pas activer ses resets avant accord avec WorldModule. Un générateur de plots en grille n'est pas nécessaire pour des parcelles déjà dessinées dans une ville.
- **Donjons V5 : [MythicDungeons](https://wiki.mythiccraft.io/mythicdungeons/Methods)**, retenu par Ox pour les donjons. Connecteur WayRift non implémenté. API publiée ; licence libre de l'ensemble du moteur non établie ici. Vérifier l'édition, les signatures réellement disponibles et les dépendances du build retenu.
- **Monstres/boss : [MythicMobs](https://wiki.mythiccraft.io/mythicmobs/API)**, candidat pour contenu et compétences via API. Ne pas confondre API accessible et droit de redistribuer le moteur ; pas de promesse de prise en charge 26.2 sans essai du build.
- **Quarries, Bas-Fonds, réputation, prestige et mariage V2/V3 :** logique WayRift, avec les outils de PNJ/contenu comme supports. Ne pas empiler un plugin de réputation, de mariage et de prestige si leurs sauvegardes rendent le wipe incohérent.
- **Nations et commerce Nation–Organisation V6 ; Puissance, propagande, émissaires, objectifs collectifs et génétique V7 :** modules propres à concevoir. Citizens/BetonQuest et moteur d'objets peuvent servir au rendu/contenu, mais aucun candidat examiné ne couvre ces règles comme produit fini.
- **Sauvegardes :** procédure cohérente mondes + MySQL, copie séparée et exercice de restauration. Aucun plugin de rollback ne suffit à lui seul. **Multiserveur ultérieur :** ne pas installer maintenant un synchroniseur d'inventaire qui entrerait en concurrence avec le personnage WayRift ; étudier le besoin quand l'architecture réseau sera précisée.

## Publication et licences

Les licences citées décrivent les dépôts consultés, pas automatiquement tous leurs assets, addons, éditions payantes ou dépendances. Avant toute distribution, relire la licence de la **révision utilisée**, conserver les notices et vérifier les obligations du fork et de ses composants. GPL/AGPL/OSL ne doivent pas être traitées comme MIT ; le simple découpage en connecteurs n'est pas une exemption automatique de licence.

Un dépôt visible sans licence ne donne pas à lui seul un droit de réutilisation : voir les [explications officielles GitHub](https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/customizing-your-repository/licensing-a-repository). Ne jamais intégrer un dump, une version décompilée ou un téléchargement non autorisé à la place d'un code fourni par l'auteur.

Préférer des connecteurs séparés et documenter les dépendances que l'administrateur doit obtenir lui-même. **WayRift pourra être publiable sans être un ensemble entièrement open source : Ultimate UI est une dépendance propriétaire imposée.** Ne pas inclure son fichier commercial dans une distribution publique sans droit explicite.

## Recette avant de figer la pile

1. **Ultimate UI :** sélecteur de domaines, arbres avec prérequis, métier concurrent grisé, confirmation, contenu dynamique ; puis coffre avec retraits partiels/empilement sans dépôt et achat confirmé une fois. Contrôles côté serveur, pas uniquement visuels. La [documentation API fournie](https://xqedii.dev/docs/plugins/ultimate-ui/api/building-uis) décrit la construction des interfaces ; obtenir le JAR et sa version exacte, puis tester les interactions réelles avant de livrer un connecteur.
2. **Cycle du personnage :** coma, corps hors ligne, reprise sans duplication, transport, restrictions cumulées, refus de réanimation concurrente et wipe qui n'efface pas le compte.
3. **Territoires :** dégâts indirects depuis un claim, pillage destructible sauf banque, exceptions GM et nouveau claim pendant la préparation du reset. Rattrapage après crash à définir avant activation.
4. **Progression :** chaque tronc compté une seule fois, branches inactives conservées, effets retirés au départ, plafonnement XP et jokers restitués exactement ; aucune double paie entre moteurs de métiers.
5. **Charge :** mesurer ticks, temps de réponse, mémoire, files SQL et nombre d'entités avec 60 joueurs représentatifs. Tester particulièrement UI ouverte, corps, PNJ, régénération et mines. « Optimisé » dans une publicité n'est pas un résultat de mesure.
6. **Déploiement :** liste exacte serveur/Java/plugins/licences, sauvegarde restaurable, migrations testées, interdiction des redémarrages planifiés pendant un événement et scénario de crash. Mettre à jour un composant seulement après nouvelle recette.

Les décisions restantes sont dans [Points ouverts](Drafts/Points_Ouverts.md). Aucun téléchargement, achat, installation ou engagement envers un fournisseur n'a été effectué pour cette sélection.
