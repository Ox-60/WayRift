# Audit de périmètre avant migration — 23 septembre 2026

> Relevé automatique avant déplacement : numéros de ligne propres à chaque fichier, aucune conclusion sur le statut de validation.

## V1 (2049 lignes)

### Titres

- L5: ## Sommaire
- L22: ## CDC — Architecture Technique
- L28: ### Décisions confirmées
- L41: ### Interconnexion des modules — Bus d'événements interne
- L61: ### Convention MySQL — Principes de base
- L71: ### Dépendances & Liaisons
- L79: ### Points ouverts
- L94: ## CDC — WorldModule
- L96: ### Responsabilités
- L107: ### Commandes
- L121: ### Configuration — worlds.yml
- L133: ### Dépendances & Liaisons
- L143: ## CDC — PortalModule
- L145: ### Responsabilités
- L155: ### Types de portails livrés en V1
- L165: ### Portails en V1 sur la map
- L175: ### Vérifications avant TP
- L186: ### Commandes
- L197: ### Configuration
- L206: ### Dépendances & Liaisons
- L216: ## CDC — PlayerModule
- L218: ### Responsabilités
- L229: ### Mort & Coma
- L231: #### Avertissement
- L234: #### Down / Coma
- L239: #### Notification faction
- L247: #### Revive par un collègue
- L265: #### Revive automatique — Hôpital
- L277: #### Wipe
- L283: #### Wipe — Ce que le joueur perd réellement
- L300: #### Revive GM
- L304: #### Wipe staff
- L309: ### Réputation
- L318: ### Commandes
- L331: ### Configuration
- L345: ### Coffre "Objets Perdus" — Récupération centralisée
- L359: #### Commandes
- L367: ### Vol & Racket — Mécaniques criminelles
- L371: #### Conditions de malus réputation
- L382: #### Vol de coffre — Mécanique item-based
- L404: #### Racket — 2 mécaniques
- L435: ### Dépendances & Liaisons
- L446: ## CDC — FactionModule (Groupe & Organisation)
- L452: ### Architecture — 2 niveaux
- L468: ### Conditions de création et de progression
- L470: #### Organisation — délai d'activité ajusté
- L483: ### Événements — Organisations
- L489: ### Claims — OxyTowns
- L499: #### Claims — Achat, limité par la taille du groupe
- L519: #### Système final validé — 12 claims gratuits + 3 paliers payants de 12 claims chacun
- L530: #### Totaux cumulés par palier
- L538: #### Prix détaillé des 12 claims payants par palier
- L550: #### Capture de territoire — "Claim sur claim" (en contexte de conflit uniquement)
- L569: ### Puissance & Alignement — Scores collectifs distincts de la réputation individuelle
- L580: #### Puissance — Calcul
- L591: #### Alignement — Calcul (Étoiles)
- L612: ### Dissolution
- L629: ### Commandes
- L650: ### Configuration
- L672: ### Dépendances & Liaisons — Équilibrage
- L686: ## CDC — NationModule
- L692: ### Passage en Nation
- L701: ### Relique de Fondation
- L709: ### Capacité de membres
- L718: ### Un joueur = une seule Nation maximum
- L734: ### Mondes de Nation — Prix fixe selon 50% de la trésorerie collective
- L753: #### Temps réel selon la taille de la nation (prix fixe, ne change pas)
- L764: ### Guerres KOTH — Réservées aux Nations
- L774: ### Puissance Nation — principe V1, pondération à requalifier
- L778: ### Commandes
- L789: ### Configuration
- L802: ### Points ouverts
- L812: ### Dépendances & Liaisons — Équilibrage
- L828: ## CDC — EcoModule
- L830: ### Monnaies
- L836: #### HDV — AuctionHouse configuré
- L845: #### Commandes joueur — HDV
- L864: ### Prix des ressources — Modèle par rareté et marché dynamique
- L866: #### Principe
- L870: #### Deux catégories de prix distinctes
- L877: #### Minerais — Prix calibrés sur le revenu horaire cible
- L903: #### Minage sauvage — Répartition réaliste (calcul de référence)
- L914: #### Blocs classiques — Prix ajustés selon rareté ET farmabilité
- L943: #### Cas particulier — Bloc suspect (archéologie)
- L949: #### Marché dynamique — Achat par la Capitale
- L960: #### Coefficient de marché — Impact sur l'économie globale
- L974: #### Vitesse de minage — référence
- L987: ### Progression du farm
- L998: ### Skins — Système Tokens
- L1000: #### Catégories
- L1011: #### Skins dédiés de faction — Particularité
- L1015: #### Achat des Tokens
- L1025: ### Configuration
- L1041: ### Dépendances & Liaisons — Équilibrage
- L1056: ## CDC — ReputationModule
- L1058: ### Principes fondamentaux
- L1067: ### Échelle — 0 à 1200
- L1081: ### Limites hebdomadaires — Règle centrale
- L1094: ### Actions et effets
- L1096: #### Actions positives
- L1112: #### Actions négatives
- L1128: #### Sans effet sur la réputation
- L1137: ### Comportement passif — Inactivité
- L1150: ### Comportement modération — Tend vers 500
- L1168: ### Comportement guerre — victoire vers l’extrémité, défaite vers 500
- L1179: ### Vol & Racket — Mécaniques criminelles
- L1190: #### Vol dans un claim
- L1194: #### Racket — 2 mécaniques
- L1202: ### Factions Infâmes — Logique de gameplay
- L1214: ### Configuration
- L1251: ### Points ouverts
- L1259: ### Dépendances & Liaisons
- L1271: ## CDC — DisplayModule
- L1273: ### Responsabilités
- L1287: ### Affichages RP automatiques
- L1301: ### Configuration
- L1318: ### Dépendances & Liaisons
- L1328: ## CDC — Permissions & Grades
- L1330: ### Infrastructure technique
- L1345: ### Grades staff — 8 niveaux
- L1358: #### Précisions par grade
- L1383: ### Hiérarchie des entités joueur
- L1393: #### Commandes de création et déblocage
- L1407: ### Sous-groupes (Titres) — Système de permissions
- L1409: #### Principe
- L1420: ### Catalogue des permissions attribuables aux titres
- L1422: #### Administration du groupe & titres
- L1434: #### Claim — Construction
- L1444: #### Claim — Interactions
- L1461: #### Argent & Économie
- L1477: #### Territoire
- L1489: ### Wipe personnage — Rang de prestige
- L1504: ### Sauvegardes
- L1516: ### Rang de Prestige — Arbre de compétences
- L1518: #### Conditions pour wiper et obtenir un point de prestige
- L1539: #### Fonctionnement de l'arbre
- L1546: #### Les 8 branches — Détail complet
- L1563: #### Archétypes de Réincarnation — Idée en suspens (peut-être abandonnée)
- L1592: #### Exemples de builds — Illustration des choix cornéliens
- L1615: #### Archétypes de réincarnation — EN SUSPENS, pas confirmé
- L1633: ### Succès (Achievements) — principe partiel, détails à confirmer
- L1646: ### Sanctions — Procédure de médiation
- L1648: #### Qui peut sanctionner
- L1660: #### Procédure de médiation
- L1685: ### Points ouverts
- L1691: ### Dépendances & Liaisons — Équilibrage
- L1707: ## CDC — Events Game Master
- L1713: ### Event 01 — La Traque
- L1715: #### Concept
- L1719: #### Déclenchement
- L1725: #### Camps
- L1733: #### Règles — Traqués
- L1745: #### Conséquences si tué pendant la traque
- L1755: #### Récompenses — Chasseurs
- L1761: #### Récompenses — Traqués survivants
- L1766: #### Commandes GM
- L1777: #### Narrative
- L1785: ### Event 02 — À venir
- L1791: ### Notes générales sur les events GM
- L1800: ### Dépendances & Liaisons
- L1810: ## CDC — Tebex & Rangs VIP
- L1814: ### Feuille de route — Ce qui est nécessaire quand
- L1816: #### Saison 1 — Requis à l'ouverture
- L1820: ### Tokens — Système & Prix
- L1834: ### Prix des abonnements
- L1845: ### Vue d'ensemble — 4 rangs
- L1865: ### Joueur (sans rang VIP)
- L1867: #### Économie & Salaire
- L1873: #### Déplacements
- L1878: #### Équipement & Divers
- L1884: #### Coffre de banque
- L1887: #### Revive automatique (si demandé)
- L1894: ### VIP — 12$/mois
- L1897: #### Économie & Salaire
- L1902: #### Déplacements
- L1906: #### Équipement & Divers
- L1912: #### Coffre de banque
- L1918: ### VIP+ — 25$/mois
- L1921: #### Économie & Salaire
- L1927: #### Déplacements
- L1931: #### Équipement & Divers
- L1937: #### Coffre de banque
- L1942: ### VIP Premium — 45$/mois
- L1945: #### Économie & Salaire
- L1951: #### Déplacements
- L1955: #### Équipement & Divers
- L1961: #### Coffre de banque
- L1966: ### Pets — Liste complète par niveau
- L1978: ### Surplus salaire VIP — Principe économique
- L1993: ### Avantages supplémentaires — En réflexion
- L2008: ### Kart — Prix boutique
- L2016: ### Coffre de banque — Prix des cases supplémentaires
- L2035: ### Dépendances & Liaisons — Équilibrage

### Mentions nécessitant examen

- L12: - [NationModule](#nationmodule)
- L14: - [ReputationModule](#reputationmodule)
- L18: - [Tebex & Rangs VIP](#tebex--rangs-vip)
- L48:   ReputationModule écoute cet événement et ajuste la réputation
- L49:   -> EcoModule n'a pas besoin de connaître ReputationModule directement
- L63: - Une table par module principal (`wayrift_factions`, `wayrift_reputation`, `wayrift_claims`, etc.)
- L65: - Horodatage (`created_at`, `updated_at`) sur les tables à historique (logs, transactions, variations de réputation)
- L136: - **NationModule** — les mondes de Nation sont créés via ce système
- L160: | **Stable** | Reste ouvert tant qu'il est activé | Navigation standard entre mondes (Multiverse-Core Nether Portals) | Portails réparés par les nations |
- L167: | Portail | Type | Statut | Destination |
- L225: - Réputation 0-1200 via ReputationPlugin + LuckPerms (voir section ReputationModule)
- L266: Un bouton s'affiche automatiquement après le délai. Il indique le coût actuel (dégressif) et la destination "Hôpital — Capitale".
- L298: > **Intention de design** : le wipe est pensé pour pousser les joueurs à accepter la mort de leur personnage et à recommencer une nouvelle vie — plutôt que de s'accrocher indéfiniment au même personnage. Ça allonge la durée de vie du serveu
- L311: > ⚠️ **Correction de cohérence (16 septembre 2026)** : cette section contenait une ancienne échelle 0-100, remplacée depuis par l'échelle 0-1200 (voir Devlog Session 5 et suivantes). Le détail complet (seuils, actions, limites hebdomadaires
- L313: - **Tête de mort** : sur joueurs Infâmes (< 100, voir ReputationModule) via CustomNameplates + LuckPerms rank `infame`
- L314: - **Vote réputation** : payer ses impôts génère des votes attribuables à n'importe quel joueur (détail complet en section ReputationModule)
- L327: | `/player setreputation <uuid> <val>` | Définit la réputation directement | admin | `wayrift.player.admin.setreputation` |
- L339: | `player.reputation-weekly-gain-limit` | 150 | Int | Limite générale de variation hebdomadaire ; source canonique : Specifications/ReputationModule.md |
- L340: | `player.reputation-infame-threshold` | 100 | Int | Seuil Infâme (< 100) ; source canonique : Specifications/ReputationModule.md |
- L341: | `player.reputation-hdv-threshold` | 200 | Int | Seuil interdiction HDV (< 200) ; source canonique : Specifications/ReputationModule.md |
- L354: Sources qui alimentent ce coffre :
- L355:   - Items d'un coffre de banque expiré
- L363: | `/objetsperdu` | Ouvre le coffre Objets Perdus du joueur | joueur | — |
- L369: > Source de vérité pour les seuils et tests : `Documentation/Specifications/ReputationModule.md`. Décision Ox du 21 septembre 2026 : seule la réputation de la victime détermine le malus.
- L373: Le malus s'applique **uniquement si la victime a une réputation > 300**. À 300 ou moins, aucun malus de réputation n'est appliqué à l'auteur.
- L376: Victime > 300 pts -> malus de réputation appliqué à l’auteur
- L377: Victime <= 300 pts -> aucun malus de réputation pour l’auteur
- L384: Le vol de coffre fonctionne via un **item consommable dédié**, sur le même principe que l'inspection joueur (fouille) mais appliqué aux coffres dans les claims.
- L387: 1. Le voleur utilise l'item consommable sur un coffre non autorisé
- L388: 2. Le coffre révèle 75% de son contenu (aléatoire, non exhaustif)
- L392: Malus de réputation :
- L394:   -> Uniquement si la victime (propriétaire du coffre) a réputation > 300
- L395:   -> Aucun seuil imposé à la réputation du voleur
- L398: > Voler plusieurs piles dans le même coffre coûte proportionnellement plus cher en réputation — un vol massif est plus risqué qu'un vol ciblé. Pourcentages (75%/25%) et malus par pile à valider/calibrer précisément (point ouvert).
- L409: - **-3 pts** pour le racketteur si réputation victime > 300, quelle que soit la réputation du racketteur
- L410: - Si victime <= 300 : aucun malus de réputation
- L437: - **ReputationModule** — vol/racket influencent la réputation, seuils liés
- L438: - **Permissions** — coffre Objets Perdus alimenté par les pertes de logement/banque
- L448: > Ce module couvre le **Groupe** et l'**Organisation** (simple/avancée) uniquement. La **Nation** a son propre module séparé : voir **V1.md (section NationModule)**. Justification de cette séparation : **CDC_Gameplay_Layers.md**.
- L464: > ⚠️ Groupe et Organisation n'ont **pas accès aux guerres KOTH** (réservées aux Nations — voir V1.md (section NationModule)). Les Organisations ont accès à des **événements organisés par les chefs et les GM** à la place.
- L485: Les organisations accèdent à des événements organisés conjointement par les chefs d'organisation et les GM. Ces événements remplacent les guerres formelles à ce niveau (les guerres KOTH restent exclusives aux Nations). Leur forme est libre 
- L497: | Ennemi (contexte GM) | Échelles et échafaudages uniquement. Redstone autorisée (pas pose/destruction). Pas de coffres. Pas de casse. | Idem |
- L552: Un claim ennemi peut être **capturé** (remplacé par le sien) — mais uniquement pendant un **conflit validé** : un événement Organisation (chef+GM) ou une guerre KOTH Nation. Pas de capture libre en dehors de ces contextes, pour protéger les
- L571: > Ce système s'applique au **Groupe et à l'Organisation (simple/avancée) uniquement**. Les Nations en sortent complètement — elles ont leur propre système de classement Puissance Nation, totalement indépendant (voir V1.md (section NationMod
- L575: - **Puissance** : combien la faction pèse militairement (via événements/guerres). Affichée dans le classement `/f top`. **Débloque l'accès à des events GM spécifiques aux extrêmes** : Puissance < 200 (contenu "faction en difficulté/underdog
- L593: L'alignement se calcule sur la **moyenne de réputation individuelle des membres** (même échelle 0-1200 que la réputation joueur). Il détermine une notation par étoiles, symétrique entre malveillant (rouge) et bienveillant (jaune).
- L595: | Moyenne réputation membres | Notation |
- L609: > Exemple : si tous les membres d'une faction ont une réputation de 0, la moyenne est 0 → la faction affiche ★★★★★ rouge.
- L625: > La Nation ne suit pas ce système de dissolution — voir V1.md (section NationModule).
- L635: | `/f settax <montant> <jours>` | Définit les impôts | chef/responsable | `wayrift.faction.settax` |
- L636: | `/f pay <montant>` | Paie ses impôts (génère votes réputation) | membre | `wayrift.faction.pay` |
- L642: | `/f top` | Classement factions par Puissance | joueur | `wayrift.faction.top` |
- L677: - **V1.md (section NationModule)** — Palier suivant, système totalement séparé après transition. Le seuil "18 membres connectés/semaine" (Organisation avancée) est indépendant de l'économie.
- L678: - **V1.md (section ReputationModule)** — Alignement calculé sur la moyenne de réputation des membres. Si les seuils de réputation (0-1200, paliers) changent, revérifier les tranches d'étoiles ici.
- L679: - **V1.Gameplay_Layers.md** — Justification de la séparation Groupe/Organisation vs Nation
- L688: > Système **séparé** du FactionModule (Groupe/Organisation). Les Nations ont leurs propres mécaniques, leur propre classement (Tier), et sortent du système Puissance/Alignement classique. Voir CDC_Gameplay_Layers.md pour la justification st
- L696: - **Aucun minimum de membres requis** pour devenir Nation — seules les conditions standard s'appliquent (ressources + argent + ticket staff). Une faction de 30 joueurs peut devenir Nation si elle remplit ces conditions.
- L703: > ✅ Validé par Ox : "Une Relique de fondation donnée à chaque nation à sa création. J'aime bien." — uniquement la relique par nation ; l'extension "objets uniques serveur avec vol/historique consultable" est une piste proposée par Claude, j
- L705: Chaque nation reçoit une **Relique de Fondation** à sa création. Détails d'implémentation (item, effet éventuel, affichage) à définir.
- L714: - **Prix par place supplémentaire : 10% du revenu hebdomadaire de la faction** (au moment de l'achat — le prix suit donc la richesse actuelle de la Nation)
- L720: Un joueur peut appartenir à 2 factions maximum (règle générale). Mais si **les deux** factions d'un joueur deviennent Nation (simultanément ou l'une après l'autre), le joueur est **automatiquement éjecté de la dernière faction à avoir franc
- L725:   -> Organisation B devient Nation en premier : le joueur reste dans les deux
- L726:   -> Groupe A devient Nation ensuite : le joueur est éjecté du Groupe A/Nation
- L728:   -> Le joueur ne peut jamais cumuler l'appartenance à 2 Nations
- L729:      (empêche l'accumulation de bonus Nation)
- L736: **Prix FIXE, calculé sur une référence de 50 membres actifs** (peu importe la taille réelle de la nation — un plus grand nombre de membres atteint le prix plus vite, un plus petit nombre met plus de temps).
- L755: | Taille de nation | Monde plat | Monde généré | Monde importé | Monde custom |
- L766: - Nations uniquement — validées et suivies par un GM
- L776: Le classement compétitif des Nations est prévu ici, distinct de la Puissance et de l’Alignement des Groupes/Organisations. La formule historique dépend de ressources de versions futures et ne doit pas être implémentée telle quelle en V1. Sa
- L782: | `/nation buyslot` | Achète une place membre supplémentaire (10% revenu hebdo) | chef/responsable | `wayrift.nation.buyslot` |
- L783: | `/nation top` | Classement des Nations par Puissance Nation | joueur | `wayrift.nation.top` |
- L784: | `/gm war activate <n1> <n2>` | Active physiquement la guerre KOTH | GM | `wayrift.nation.admin.war` |
- L785: | `/gm nation validate <nom>` | Valide le passage en Nation après ticket | admin | `wayrift.nation.admin.validate` |
- L793: | `nation.base-capacity-free` | 75 | Int | Membres gratuits inclus |
- L794: | `nation.max-capacity` | 100 | Int | Plafond absolu (avec places payantes) |
- L795: | `nation.slot-price-percent` | 10 | Int | % du revenu hebdo pour 1 place supplémentaire |
- L796: | `nation.world-reference-members` | 50 | Int | Référence pour le calcul du prix des mondes |
- L797: | `nation.world-dedication-percent` | 50 | Int | % du revenu collectif dédié au fonds monde |
- L798: | `nation.power-uncapped` | true | Boolean | Confirme l'absence de plafond sur la Puissance Nation |
- L806: | 1 | ~~Pondération Puissance Nation~~ — **Résolu, formule normalisée validée par simulation** | ✅ |
- L807: | 2 | ~~Fréquence de la Saison Nation~~ — **Résolu : 3 mois** | ✅ |
- L808: | 3 | ~~Mécaniques de diplomatie inter-nations~~ — **Résolu : par leurs propres moyens (déplacement) + sommets GM**, pas de système dédié | ✅ |
- L814: ⚠️ **Les prix des mondes de Nation (1.59M à 3.71M¢) sont calculés à partir des taux de farm de V1.md (section EcoModule)** (référence 50 membres actifs, farm modéré, 50% du revenu dédié). C'est la dépendance la plus lourde du document — tou
- L820: - **V1.Gameplay_Layers.md** — Pilier de design justifiant le fonctionnement séparé des Nations
- L821: - **V1.md (section ReputationModule)** — Puissance Nation intègre la réputation cumulée des membres — si l'échelle de réputation change, revérifier le poids de ce facteur
- L840: - Taxes : 15% Capitale + 10% faction = 25%. Étalages loués : 15%
- L842: - Accès interdit aux joueurs réputation < 200 (exclut Infâme et Suspect)
- L851: | `/ah sell <prix>` | Met en vente l'item tenu en main | joueur (réputation ≥ 200) | `wayrift.eco.ah.sell` |
- L852: | `/ah list` | Ouvre l'interface des offres disponibles à l'achat | joueur (réputation ≥ 200) | `wayrift.eco.ah.list` |
- L853: | `/ah buy <id>` | Achète directement une offre listée | joueur (réputation ≥ 200) | `wayrift.eco.ah.buy` |
- L1007: | Skin nation | Membre d'une nation **actuellement** | Oui — dédié, **plus cher** |
- L1009: > Le skin de groupe/organisation/nation ne peut être utilisé que si le joueur appartient encore à l'entité correspondante au moment de l'équiper.
- L1013: Un skin dédié de groupe/organisation/nation, une fois acheté (par le chef ou la faction), **débloque le skin pour TOUS les membres actuels et futurs de la faction** — pas seulement pour l'acheteur. Seuls les membres de la faction concernée 
- L1030: | `market.tax-capitale` | 0.15 | Float | Taxe Capitale (15%) |
- L1031: | `market.tax-faction` | 0.10 | Float | Taxe faction (10%) |
- L1033: | `market.hdv-min-reputation` | 200 | Int | Réputation minimale pour accéder à l'HDV ; source canonique : Specifications/ReputationModule.md |
- L1046: - **V1.md (section NationModule)** — Prix des mondes Nation (1.59M-3.71M¢) calculés sur farm modéré, référence 50 membres. Dépendance directe et lourde.
- L1047: - **V1.md (section Tebex & Rangs VIP)** — Prix du token (500¢) calibré pour que 250 tokens = 8-10 semaines farm modéré. Si le ¢/h change, le prix token doit être recalculé pour garder la cible.
- L1048: - **V1.md (section Tebex & Rangs VIP)** — Prix du kart (2 500¢) et cases du coffre banque calibrés sur des fractions d'heures de farm — même dépendance.
- L1049: - **V1.md (section ReputationModule)** — Seuil HDV (réputation < 200) indépendant des prix, pas de lien direct.
- L1060: - La réputation bouge **lentement** — conçue pour évoluer sur des semaines, pas des jours
- L1063: - La réputation reflète le comportement global du joueur, pas uniquement le PvP
- L1071: | 1000-1200 | Légendaire | Couronne | Zones VIP Capitale, chasseur éligible (event Traque) | — |
- L1085: | Points cumulés par semaine (±) | **±150** | Toutes sources sauf modération |
- L1090: > Les malus de modération (warn/mute/ban) sont **hors limite hebdomadaire**.
- L1100: | Vote positif reçu | +3 pts | Max 2 votes consécutifs par même votant |
- L1101: | Payer ses impôts à temps | +3 pts | Par paiement effectué |
- L1107: | Voter pour le serveur (top-serveurs) | +1 vote à distribuer (+/-) | 2 fois/jour — dure 1h |
- L1109: | Participation event GM (choix joueur) | 1 à 15 pts à distribuer soi-même | GM attribue les votes |
- L1110: | Victoire de guerre (Nations) | +15 pts permanent + 15 pts temporaire | Tend vers l'extrémité actuelle |
- L1116: | Vote négatif reçu | -2 pts | Max 2 votes consécutifs par même votant |
- L1118: | Attaquer hors guerre/nation ennemie sans Down | -1 pt | Max 3 fois/jour |
- L1119: | Voler dans un claim | -3 pts | Uniquement si la victime a réputation > 300. Détecté via CoreProtect. |
- L1120: | Racket sur joueur Down (1 slot) | -3 pts | Uniquement si victime > 300 ; réputation du racketteur indifférente |
- L1121: | Racket via inspection (1 slot) | -3 pts | Uniquement si victime > 300 ; réputation du racketteur indifférente |
- L1122: | Défaite de guerre (Nations) | 10 pts vers 500 | >500 : -10 ; <500 : +10 ; à 500 : inchangé ; faction perdante : -10 sur son score collectif (voir spécification) |
- L1124: | Warn de modération | -50 pts | Tend vers 500 — hors limite hebdo |
- L1125: | Mute de modération | -100 pts | Tend vers 500 — hors limite hebdo |
- L1141: Un joueur inactif voit sa réputation revenir **progressivement vers 500** :
- L1142: - Si réputation > 500 : descend vers 500 (max -200 pts total)
- L1143: - Si réputation < 500 : monte vers 500 (max +200 pts total)
- L1152: > Sanction à déplacement fixe plafonné par la distance à 500 : `nouveau = ancien + signe(500 - ancien) × min(montant, abs(500 - ancien))`. Le ban temporaire vaut 200 points. Voir `Documentation/Specifications/ReputationModule.md`.
- L1164: > La modération neutralise les extrêmes dans les deux sens.
- L1175: > La victoire renforce l’identité du camp. En cas de défaite, seuls les joueurs de la nation perdante se rapprochent de 500 de 10 points (900 → 890 ; 200 → 210) ; le score collectif de la faction perdante perd 10 points. Les scores individu
- L1181: > Source de vérité pour les seuils et tests : `Documentation/Specifications/ReputationModule.md`. Décision Ox du 21 septembre 2026 : seule la réputation de la victime détermine le malus.
- L1183: Le malus s'applique **uniquement si la victime a une réputation > 300**. À 300 ou moins pour la victime : aucun malus de réputation pour l'auteur. La réputation de l'auteur n'entre pas dans cette condition.
- L1186: Victime > 300 pts -> malus de réputation appliqué à l’auteur
- L1187: Victime <= 300 pts -> aucun malus de réputation pour l’auteur
- L1191: - -3 pts pour le voleur si la réputation de la victime est > 300
- L1192: - Aucun seuil de réputation imposé au voleur
- L1196: **1. Racket sur joueur Down** — le racketteur prend 1 slot. -3 pts si la victime > 300, indépendamment de la réputation du racketteur.
- L1218: | `reputation.scale-max` | 1200 | Int | Maximum de l'échelle |
- L1219: | `reputation.neutral-value` | 500 | Int | Valeur neutre / départ (modération et inactivité tendent vers ici) |
- L1220: | `reputation.infame-threshold` | 100 | Int | Seuil Infâme (< 100) |
- L1221: | `reputation.suspect-threshold` | 200 | Int | Seuil Suspect (< 200) |
- L1222: | `reputation.honorable-threshold` | 750 | Int | Seuil Honorable (>= 750) |
- L1223: | `reputation.legendary-threshold` | 1000 | Int | Seuil Légendaire (>= 1000) |
- L1224: | `reputation.weekly-change-limit` | 150 | Int | Points max modifiés/semaine cumulés |
- L1225: | `reputation.weekly-pvp-malus-limit` | 50 | Int | Malus max/semaine via Downs |
- L1226: | `reputation.inactivity-max-total` | 200 | Int | Points max perdus/gagnés via inactivité |
- L1227: | `reputation.daily-micro-actions-limit` | 10 | Int | Points max/jour via micro-actions combinées |
- L1228: | `reputation.vote-max-consecutive` | 2 | Int | Votes consécutifs max par même votant |
- L1229: | `reputation.server-vote-duration-minutes` | 60 | Int | Durée vote top-serveur avant expiration |
- L1230: | `reputation.server-vote-per-day` | 2 | Int | Votes top-serveur max par jour |
- L1231: | `reputation.server-vote-weekly-bonus` | 10 | Int | Bonus hebdo dédié aux votes, au-delà de la limite générale de 150 |
- L1232: | `reputation.down-penalty` | 2 | Int | Malus par Down infligé hors guerre |
- L1233: | `reputation.attack-penalty` | 1 | Int | Malus par attaque sans Down hors guerre |
- L1234: | `reputation.attack-daily-limit` | 3 | Int | Limite journalière attaques sans Down |
- L1235: | `reputation.steal-penalty` | 3 | Int | Malus par vol dans un claim (si victime > 300) |
- L1236: | `reputation.steal-threshold` | 300 | Int | Seuil strict de réputation de la victime pour vol/racket |

Mentions retenues : 150/229.

## V2 (174 lignes)

### Titres

- L5: ## Sommaire
- L11: ## CDC — MetiersModule (V2)
- L15: ### ⚠️ EN DISCUSSION — Structure Expertise (non décidé)
- L19: #### Piste envisagée — Métiers multiples + 1 seule Expertise active
- L36: #### Compatibilité Expertise ↔ AdvancedSkills — Techniquement faisable
- L40: #### Personnalisation du plugin — Confirmée possible
- L44: #### Exemples de développement compétence ↔ métier
- L54: ### Rôle des deux plugins — Clarification technique
- L63: #### Les 14 compétences natives d'AdvancedSkills
- L86: ### Feuille de route — Ce qui est nécessaire quand
- L88: #### Saison 2 — Requis
- L92: #### Saison 3+ — Spécialisations complètes
- L97: ### Principe de progression
- L109: ### Arbre des métiers — 5 branches
- L121: #### Herboriste — Items additionnels
- L129: ### Lien avec la Recherche de Nation (V5+)
- L135: ### Points ouverts
- L146: ### Dépendances & Liaisons
- L158: ## Exigences reclassées depuis V1 — provenance conservée
- L160: ### Extrait déplacé de V1 : V2+ : alerte
- L164: ### Extrait déplacé de V1 : V2+ : uniquement les Médecins
- L168: ### Extrait déplacé de V1 : métiers/skills
- L172: ### Extrait déplacé de V1 : métiers 15%

### Mentions nécessitant examen

- L24:   VIP             : 3 métiers max
- L25:   VIP Premium     : 4 métiers max
- L117: | **Divers** | Horloger | Contrôle d'un Pantin NPC, vote nuit | — | — |
- L131: Voir V5.md (section Recherche de Faction) — la branche Économie de la Recherche de Nation peut débloquer un accès anticipé ou des bonus à certains métiers, mais ce lien reste à détailler une fois le système de Recherche calibré.
- L148: - **V1.md (section Entreprises)** — Certains métiers (Mécanicien) sont requis pour des types d'entreprises spécifiques (Ingénieurs)
- L149: - **V1.md (section ReputationModule)** — Pêcher donne un bonus de réputation, nécessite le métier Pêcheur (V3+)
- L150: - **V5.md (section Recherche de Faction)** — Lien potentiel entre Recherche de Nation et progression métier, à détailler

Mentions retenues : 7/7.

## V3 (584 lignes)

### Titres

- L5: ## Sommaire
- L13: ## CDC — Housing & Parcelles (V3)
- L19: ### Concept
- L25: ### Catégories de plots — 4 niveaux
- L38: ### Paiement
- L46: ### Achat vs Location
- L61: ### Gestion technique des plots
- L67: ### Inactivité
- L75: ### Achat d'une parcelle — Réputation
- L81: ### Règles confirmées
- L86: ### Points ouverts
- L92: ### Dépendances & Liaisons — Équilibrage
- L107: ## CDC — QuarryModule (V3)
- L115: ### Feuille de route — Ce qui est nécessaire quand
- L117: #### Saison 1-2 — Système temporaire
- L121: #### Saison 3 — Activation complète
- L128: ### 1. Contexte — Zones d'affluence
- L132: #### Définition technique
- L139: #### Types de zones selon le monde
- L147: #### Règles de pose de quarry
- L156: ### 2. Types de quarries
- L166: ### 3. Cycle de production
- L195: #### 3.5 Scan de zone — Mécanicien (pré-pose)
- L223: ### 4. Durabilité & Dégradation
- L237: ### 5. Réparation — Métier Mécanicien
- L244: #### Types de rouages
- L256: ### 6. Modules d'amélioration — 3 slots par quarry
- L271: ### 7. L'Extracteur de Biogaz
- L280: ### 8. Lien avec les Entreprises
- L289: ### 9. Guerre de ressources
- L295: ### 10. Commandes
- L309: ### 11. Configuration complète
- L348: ### Dépendances & Liaisons
- L358: ### Points ouverts
- L374: ## CDC — Bas-Fonds & Marché Noir (V3)
- L380: ### Accès — Rappel de la double condition
- L390: ### Localisation
- L396: ### Marché Noir — Contenu
- L411: ### Le Receleur — Recyclage des biens volés
- L422: ### Casino — Deux niveaux selon la richesse
- L437: ### Points ouverts
- L449: ### Dépendances & Liaisons
- L463: ## Exigences reclassées depuis V1 — provenance conservée
- L465: ### Extrait déplacé de V1 : #### Marché noir — Double condition d'accès
- L467: #### Marché noir — Double condition d'accès
- L479: ### Extrait déplacé de V1 : détails en V3
- L483: ### Extrait déplacé de V1 : quarries disponibles (V3
- L487: ### Extrait déplacé de V1 : Machines / Quarries
- L491: ### Extrait déplacé de V1 : V3.md (section Housing
- L495: ### Extrait déplacé de V1 : V3.md (section Housing
- L499: ### Extrait déplacé de V1 : métier Pêcheur requis (V3+)
- L503: ### Extrait déplacé de V1 : Acheter une parcelle en Capitale
- L507: ### Extrait déplacé de V1 : Bas-Fonds (V3)
- L511: ### Extrait déplacé de V1 : V3.md (section Bas-Fonds
- L515: ### Extrait déplacé de V1 : `reputation.plot-purchase-bonus`
- L519: ### Extrait déplacé de V1 : Accès au Bas-Fonds et marché noir (V3)
- L523: ### Extrait déplacé de V1 : Accès parcelles
- L527: ### Extrait déplacé de V1 : Accès parcelles
- L531: ### Extrait déplacé de V1 : Accès parcelles
- L535: ### Extrait déplacé de V1 : Accès parcelles
- L539: ### Extrait déplacé de V1 : parcelles housing
- L543: ### Extrait déplacé de V1 : parcelles housing
- L548: ## Contenu V3 auparavant mélangé à V1
- L550: ### Source V1 : Ligne : housing
- L554: ### Source V1 : Ligne : housing
- L558: ### Source V1 : Ligne : housing
- L562: ### Source V1 : Ligne : housing
- L566: ### Source V1 : Ligne : housing
- L570: ### Source V1 : Ligne : housing
- L572: #### Housing (Capitale)
- L574: ### Source V1 : Ligne : housing
- L576: #### Housing (Capitale)
- L578: ### Source V1 : Ligne : housing
- L580: #### Housing (Capitale)
- L582: ### Source V1 : Ligne : housing
- L584: #### Housing (Capitale)

### Mentions nécessitant examen

- L7: - [Housing & Parcelles](#housing--parcelles)
- L15: > Le système de housing arrive en V3. Les parcelles sont situées dans la Capitale.
- L21: Les joueurs peuvent acheter ou louer des **plots** (parcelles de terrain) dans la Capitale pour y construire librement. Les plots sont délimités physiquement par le responsable builder selon les catégories.
- L30: | Catégorie 2 | VIP | Définie par le builder (plus grand) | 45 000¢ |
- L31: | Catégorie 3 | VIP+ | Définie par le builder (plus grand encore) | 55 000¢ |
- L32: | Catégorie 4 | VIP Premium | Définie par le builder (la plus grande) | 60 000¢ |
- L34: > Chaque rang VIP a désormais sa propre catégorie de housing dédiée (mapping 1:1). Prix calibrés sur ~2 à 4 semaines de farm modéré (10h/semaine).
- L40: Les plots (achat ou location) sont payables en **¢ (Oboles)** ou en **Tokens**.
- L63: - Plots gérés par un **plugin de gestion de plots existant** (pas de dev custom pour la protection de zone) — empêche toute dégradation du terrain autour du plot
- L64: - **Taille maximum : 16×16 blocs** (un plot par chunk) — définie à la création de chaque plot par le responsable builder
- L69: - Inactivité de **1 mois** → perte du plot automatique
- L71: - Items restants dans le plot : automatiquement transférés dans le **coffre "Objets Perdus"** du joueur (voir V1.md (section PlayerModule)) — récupérables à tout moment, sans limite de temps
- L77: Acheter une parcelle en Capitale rapporte **+5 pts de réputation** (action positive unique par achat).
- L83: - **Revente de plot entre joueurs : IMPOSSIBLE.** Un plot ne peut pas être transféré/vendu à un autre joueur — uniquement acheté ou loué directement auprès du système.
- L84: - **Construction interdite en dehors des plots.** Les joueurs ne peuvent bâtir que dans les limites de leur plot (16×16 max).
- L94: ⚠️ **Les prix des plots (30k-60k¢) et de la location (15%/semaine) sont calculés à partir des taux de farm de V1.md (section EcoModule)** (farm modéré, X semaines cibles par catégorie). Si les prix de blocs/minerais changent, ces montants d
- L96: - **V1.md (section EcoModule)** — Source du calcul des prix de plots et location (dépendance directe)
- L97: - **V1.md (section Tebex & Rangs VIP)** — Catégories de plots liées aux rangs VIP (mapping 1:1), paiement en tokens
- L98: - **V1.md (section PlayerModule)** — Coffre Objets Perdus en cas de perte de plot
- L99: - **V1.md (section ReputationModule)** — Achat de parcelle donne +5 points de réputation
- L143: | Nation | Zones d'affluence joueur | Craftée par joueur | Défini par GM par zone | Défini par GM (liste ou fixe) |
- L144: | Monde Minier | Zones de guerre | Staff (incassable) | Plus élevé qu'en nation | Défini par GM |
- L179:   -> Les ressources produites sont stockées dans le coffre de la quarry
- L181:   -> Si plein : la quarry s'arrête jusqu'à ce que le coffre soit vidé
- L265: | Stockage | Capacité coffre +1/3 | Quantité produite −1/6 | +100% / −50% |
- L282: - Les Quarries sont **utiles uniquement aux Entreprises** (pas aux joueurs individuels ni aux Groupes basiques)
- L283: - Chaque Entreprise ne peut farmer qu'**un seul style de consommable** via ses quarries (food, boisson, outil, armure, potion, etc.) — cohérent avec la spécialisation par type de production déjà établie
- L284: - **Maximum 5 quarries par entreprise** (configurable par GM)
- L285: - Le Mécanicien (métier) est responsable de la construction et de la maintenance des quarries de son entreprise
- L291: En zone de guerre (Monde Minier), les quarries staff sont **capturables** — mécanique de conflit territorial autour des ressources, alternative à la guerre KOTH classique pour les Nations qui préfèrent éviter le conflit ouvert.
- L300: | `/quarry info` | Affiche durabilité, modules, contenu du coffre | joueur (propriétaire/membre) | `wayrift.quarry.info` |
- L329: | `quarry.enterprise-max-quarries` | 5 | Int | Quarries max par entreprise (configurable par GM) |
- L350: - **V1.md (section Entreprises)** — Les quarries sont exclusives aux Entreprises, liées à leur spécialisation de production
- L384:   1. Réputation INDIVIDUELLE du joueur = Infâme (< 100)
- L413: Un **NPC Receleur** rachète les items obtenus par vol (coffre volé, racket) à un **pourcentage réduit de leur valeur normale** — c'est le seul moyen de "blanchir" un bien volé en argent propre sans passer par l'HDV officiel (qui interdit l'
- L428: | **Casino du Bas-Fonds** | Joueurs Infâmes, mises modestes | Double condition Infâme (réputation + faction) |
- L429: | **Casino de la Ville Haute** | Joueurs fortunés/légitimes, mises plus importantes | Ouvert à tous, sans condition de réputation |
- L451: - **V1.md (section ReputationModule)** — Condition d'accès basée sur la réputation individuelle Infâme
- L454: - **V1.md (section PlayerModule)** — Items volés (vol de coffre) revendables au Receleur
- L471: 1. Réputation INDIVIDUELLE du joueur = Infâme (< 100)
- L485: > ⚠️ **Ces durées sont un calcul COLLECTIF, pas solo.** Elles supposent des dizaines de membres actifs contribuant ensemble à la trésorerie de la nation. Une fois les quarries disponibles (V3 — voir V3.md (section QuarryModule)), la product
- L493: - **V3.md (section Housing & Parcelles)** — Prix des plots (30k-60k¢) calculés sur X semaines de farm modéré. Dépendance directe.
- L497: - **V3.md (section Housing & Parcelles)** — Paiement des plots en tokens
- L505: | Acheter une parcelle en Capitale | +5 pts | Par achat (V3+) |
- L517: | `reputation.plot-purchase-bonus` | 5 | Int | Bonus achat parcelle Capitale |
- L521: - Accès au Bas-Fonds et marché noir (V3) — nécessite réputation individuelle Infâme ET appartenance à une faction d'alignement Infâme (voir V1.md (section FactionModule))
- L525: - Accès parcelles : **Zone de catégorie 1** — plots définis par le responsable (~2 semaines de farm)
- L529: - Accès parcelles : **Zone de catégorie 2** — plots définis par le responsable (~3 semaines de farm)
- L533: - Accès parcelles : **Zone de catégorie 3** — plots définis par le responsable (~3.5 semaines de farm)
- L537: - Accès parcelles : **Zone de catégorie 4** — plots définis par le responsable (~4 semaines de farm)
- L541: | Tokens | Wipe prestige (250 tokens) + achat de parcelles housing | Argent réel (5€/100 tokens) OU farm en jeu |
- L545: - Prix des parcelles housing
- L552: - **Son logement** (plot housing) — perdu, items transférés au coffre Objets Perdus du nouveau personnage
- L556: Tout item perdu (perte de plot housing, expiration de coffre de banque, autre contexte de perte) est automatiquement stocké **par joueur individuel** dans un coffre "Objets Perdus" dédié.
- L560: - Items d'un plot housing perdu (inactivité 1 mois)
- L564: - Kart, Pets, Coffre banque, Housing par catégorie
- L568: | Zone housing | Cat. 1 | Cat. 2 | Cat. 3 | Cat. 4 |

Mentions retenues : 57/57.

## V4 (23 lignes)

### Titres

- L7: ## Ce qui est prévu (résumé Roadmap)
- L15: ## Dépendances & Liaisons — À confirmer lors de la conception détaillée

### Mentions nécessitant examen

- L11: - **Commerce B2B actif** — montée en puissance des échanges inter-entités déjà posés en V1 (voir V1.md, section Entreprises)
- L19: - **V1.md (section Entreprises)** — Commerce B2B, base du système à faire monter en puissance

Mentions retenues : 2/2.

## V5 (182 lignes)

### Titres

- L5: ## Sommaire
- L14: ## Périmètre et dépendances
- L21: ## Boutique de Nation
- L36: ## Recherche collective
- L42: ## Artefacts collectifs
- L48: ## Contradictions de conception à résoudre
- L57: ## Conditions de passage au développement
- L66: ## Exigences reclassées depuis V1 — provenance conservée
- L68: ### Extrait déplacé de V1 : ### Failles — Détail (V5+)
- L70: ### Failles — Détail (V5+)
- L72: #### Fonctionnement
- L88: #### Préparation avant l'entrée
- L92: #### Gestion de la mort en instance
- L105: #### Contenu des donjons (à définir en V5)
- L112: ### Extrait déplacé de V1 : #### Seuils de déblocage Recherche/Boutique selon Puissance obtenue
- L114: #### Seuils de déblocage Recherche/Boutique selon Puissance obtenue
- L128: ### Extrait déplacé de V1 : ### Recherche, Boutique & Artefacts — Réservé Nations
- L130: ### Recherche, Boutique & Artefacts — Réservé Nations
- L136: ### Extrait déplacé de V1 : | **Faille** |
- L140: ### Extrait déplacé de V1 : `portal.faille-duration-minutes`
- L144: ### Extrait déplacé de V1 : `portal.faille-no-exit`
- L148: ### Extrait déplacé de V1 : `portal.faille-craftable`
- L152: ### Extrait déplacé de V1 : /portal faille create
- L156: ### Extrait déplacé de V1 : V5.md (section Recherche
- L160: ### Extrait déplacé de V1 : Paliers de Recherche débloqués
- L164: ### Extrait déplacé de V1 : Paliers de Recherche débloqués
- L168: ### Extrait déplacé de V1 : nombre_recherches
- L172: ### Extrait déplacé de V1 : | Recherches |
- L176: ### Extrait déplacé de V1 : recherche débloquée
- L180: ### Extrait déplacé de V1 : Seuils de déblocage Recherche/Boutique

### Mentions nécessitant examen

- L3: > **Statut : cadrage Nations uniquement, développement différé (V5 ou ultérieur).** Le principe d'un arbre de recherche, d'une boutique de faction et d'artefacts collectifs est retenu comme piste de progression des Nations. **Les listes et 
- L8: - [Boutique de Nation](#boutique-de-nation)
- L10: - [Artefacts collectifs](#artefacts-collectifs)
- L16: - **Nations seulement :** les Groupes et Organisations n'accèdent pas automatiquement à ces systèmes ; les Nations ont une progression séparée et une **Puissance Nation** propre. Voir [Gameplay Layers](V1.Gameplay_Layers.md) et [NationModul
- L18: - **Dépendances :** économie et trésorerie collective, système de contribution et journalisation, permissions de Nation, PvP/KOTH, portails/failles, économie d'items, événements GM, interface utilisateur ; tester la faisabilité avant codage
- L23: **Principe proposé :** les membres gagnent des crédits collectifs de contribution (dons, entraide, participation à des activités d'équipe), qu'ils échangent contre des objets ou avantages de la Nation. Le modèle historique s'inspire des bou
- L29: | Passeports | Migration offerte vers un autre monde Nation | Proposition : conditions d'exil/résidence à vérifier |
- L30: | Points VIP/Tokens | Conversion de crédits de Nation en tokens personnels | Proposition : risque de conflit avec l'économie Tebex |
- L40: Les options historiques se répartissent en une branche commune Économie, puis Religion/Bienveillant, Mafia/Infâme et Guerre/Neutre. La [source conservée](../Archives/Snapshots/V5_avant_requalification.md) énumère pour chaque branche l'ensem
- L44: **Principe décrit :** objets à forte valeur narrative issus des failles/donjons, apportés à la Nation, déposés dans une salle dédiée puis améliorés grâce aux ressources communes ; bonus éventuel collectif, contrairement au Prestige qui deme
- L46: À spécifier : chances de butin, propriété, transfert, permissions, limite de bonus, conditions d'exposition, coût des upgrades, saisonnalité et interaction avec les reliques de fondation déjà prévues pour les Nations. Une relique automatiqu
- L51: 2. **Alignement des Nations :** les branches Religion/Mafia/Guerre sont présentées comme dépendant de l'Alignement du Groupe/Organisation. Les Nations sortent de ce système et disposent de leur Puissance Nation. Définir, si souhaité, un cri
- L52: 3. **Accès anticipé au Bas-Fonds :** le brouillon propose une recherche contournant le seuil de réputation ; la règle actuelle exige **joueur Infâme ET faction d'alignement Infâme**. Impossible d'accorder ce contournement par défaut.
- L54: 5. **Artefact de l'Organisation :** un exemple historique dépose un fragment dans la salle d'une Organisation, alors que le périmètre explicite de ce CDC est **Nation uniquement**. Corriger le statut d'objet et ses droits après arbitrage.
- L55: 6. **Puissance Nation et poids des recherches :** définir une éventuelle pondération spécifique ; aucune substitution automatique d'une Puissance ou Influence historique.
- L59: Un cahier d'implémentation ne peut être déclaré prêt que lorsque Ox a validé : la version d'activation, les catégories d'achats, les coûts de recherche, les effets de chaque palier, la grille d'accès, les loots/artefacts, les permissions, l
- L75: 1. Le joueur craft l'item Faille (recette à définir)
- L81:    -> Le portail de sortie est au début du donjon
- L83:    -> Le joueur reste coincé jusqu'à la fin du donjon
- L85: 6. Item Faille = consommable (détruit à la pose)
- L90: Aucun équipement n'est fourni par le donjon — les joueurs doivent se préparer avec **leur propre stuff** (armes, armure, potions) avant d'entrer.
- L94: **Règle spécifique au donjon, distincte du système de mort standard du serveur RP :**
- L97: Si un joueur meurt à l'intérieur d'une instance de donjon :
- L103: > Le donjon est un espace de jeu à part, avec ses propres enjeux (perdre son run, potentiellement de l'équipement selon les règles internes du donjon à définir), sans mélanger ça avec les conséquences RP lourdes du serveur principal (coma, 
- L107: - Récompenses à la fin (items rares, réputation, tokens)
- L108: - Difficulté variable selon le type de Faille
- L116: | Palier | Puissance Nation | Débloque |
- L124: > Calibré sur l'exemple d'une Nation type à 670 pts (Palier 3 — établie, quelques mois d'activité) et les mono-stratégies extrêmes (jusqu'à ~1000 pts en argent seul). Un vrai palier 5 nécessite un effort équilibré sur plusieurs facteurs, pa
- L132: Voir **V5.md (section Recherche de Faction)** pour le détail complet (arbre de recherche, boutique de faction, système d'artefacts). Positionnement roadmap : V5 ou plus tard.
- L138: | **Faille** | Créé par un joueur, durée limitée | Accès à un donjon (V5+) | Anomalie temporelle créée par la maîtrise du multivers |
- L142: | `portal.faille-duration-minutes` | 15 | Int | Durée d'une faille (portail ouvert pendant 15 min) |
- L146: | `portal.faille-no-exit` | true | Boolean | Impossible de sortir sauf via le portail de sortie initial |
- L150: | `portal.faille-craftable` | true | Boolean | Item Faille craftable par les joueurs (V5+) |
- L154: | `/portal faille create <joueur>` | Crée une faille pour un joueur sans item (GM event) | GM | `wayrift.portal.admin.faille` |
- L158: - **V5.md (section Recherche de Faction)** — Système de progression exclusif aux Nations, alimente le calcul de Puissance Nation
- L178: | `/nation info` | Affiche Puissance Nation, classement, guerres, recherche débloquée | membre | `wayrift.nation.info` |

Mentions retenues : 36/36.

## V6 (25 lignes)

### Titres

- L7: ## Ce qui est prévu (résumé Roadmap)
- L17: ## Dépendances & Liaisons — À confirmer lors de la conception détaillée

### Mentions nécessitant examen

- L11: - **Parcelles immobilières** — extension du système de Housing posé en V3 (voir V3.md, section Housing & Parcelles)
- L20: - **V3.md (section Housing & Parcelles)** — Base du système de logement à étendre en parcelles immobilières

Mentions retenues : 2/2.

## V7 (23 lignes)

### Titres

- L7: ## Ce qui est prévu (résumé Roadmap)
- L15: ## Dépendances & Liaisons — À confirmer lors de la conception détaillée

### Mentions nécessitant examen


Mentions retenues : 0/0.

