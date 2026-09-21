# Récapitulatif du projet WayRift — état documentaire au 21 septembre 2026

> **WayRift est le serveur Minecraft RP Multivers d'Any-Way Studio, distinct du hub d'animations Waystone.** Cette synthèse décrit les décisions établies, indique les contenus des futures versions et renvoie aux CDC complets. Elle ne remplace pas leurs prescriptions techniques. L'[ancienne version intégrale du récapitulatif](Archives/Snapshots/Recap_Projet_avant_audit.md) a été conservée à l'identique dans les archives : les chiffres et fonctions obsolètes y demeurent comme historique, **pas comme règles en vigueur**.

## 1 — Périmètre, vision et architecture

WayRift est un serveur **RP**, et non « Semi-RP », multivers de fantasy sombre. Les joueurs créent leur histoire et les Game Masters accompagnent les intrigues plutôt que d'imposer un scénario unique. Gameplay en deux couches non interchangeables : **Groupe/Organisation** pour le RP de proximité et les événements GM ; **Nation** pour le monde dédié, la politique, la diplomatie, les guerres KOTH et sa Puissance Nation distincte. Documentation et code sur GitHub ; architecture confirmée : **un plugin `.jar` modulaire et une base MySQL**, serveur Paper 1.21. Le bus d'événements interne, l'outil GUI et le dimensionnement sont des questions de réalisation, pas des décisions validées. Voir [Architecture détaillée](CDC/V1.CDC_Architecture_Technique.md) et [Gameplay Layers](CDC/V1.Gameplay_Layers.md).

## 2 — Mondes et portails

Capitale commune ouverte 24 h/24 (hub, services, portails, hôpital, HDV, logements et Bas-Fonds selon version). Mondes des Nations pour habiter et bâtir, sans minerai naturel ; monde minier, présenté dans le lore comme leur passé, accessible chaque soir de **20 h à 23 h**. Les mondes propres aux entités suivent des règles d'acquisition distinctes. Le monde farm cyclique jour/nuit a été **abandonné**. Quatre types narratifs : portails **instable**, **stable**, **temporel** et **faille** ; déplacements physiques, liaisons et accès détaillés par [PortalModule](CDC/V1.CDC_PortalModule.md). Les interactions exactes de la pierre de voyage avec les quatre types demeurent un point à préciser ; ne pas la déclarer définitivement abandonnée sur la seule foi du tableau historique.

## 3 — Entités et droits territoriaux

| Entité | Capacité confirmée | Gameplay |
|---|---:|---|
| Groupe | 15 | RP de proximité, hiérarchie libre, territoire acheté |
| Organisation simple | 30 | Commerce, item unique, événements avec GM |
| Organisation avancée | 50 | Capacité élargie, même couche de gameplay |
| Nation | 75 gratuits, extensions payantes jusqu'à 100 | Monde dédié, politique, diplomatie et KOTH Nation |

Création de Groupe gratuite en saison 1, **35 000¢ à compter de la saison 2**. Les Nations ont leurs propres coûts par type de monde, calculés selon le modèle économique collectif puis fixés. Claims : 12 gratuits pour le palier initial, puis trois paliers achetables de 12, avec totaux 24/36/48 suivant progression ; prix et prérequis détaillés par [FactionModule](CDC/V1.CDC_FactionModule.md) et [paramètres](Specifications/Parametres.md). La Puissance du Groupe ou de l'Organisation **ne retire pas automatiquement les claims achetés**. Un ancien plafond proportionnel aux membres et la règle « zone d'affluence non claimable » contredisent certains textes plus récents : statut **à arbitrer**, jamais à fusionner artificiellement. Les organisations ont des événements GM, **pas des guerres KOTH formelles**. [NationModule](CDC/V1.CDC_NationModule.md) contient les droits, la fiscalité et la Puissance Nation ; ne pas confondre ce classement avec la Puissance/Alignement des groupes.

## 4 — Joueur : identité, blessure, mort, relations et criminalité

Identité RP unique, procédures de coma/Down, soins ou hôpital, wipe et contrôles GM : voir [PlayerModule](CDC/V1.CDC_PlayerModule.md). L'ancien schéma séquentiel « Agonie → Coma → Hôpital/Wipe » n'est pas une représentation fiable des dernières décisions ; utiliser le CDC correspondant et signaler les situations nécessitant clarification. Les concepts retrouvés et confirmés, avec leurs limites exactes, figurent dans [Compléments V1](Specifications/V1_Complements_Validés.md) : mariage (téléportation quotidienne, buff, vie, héritage), prisonnier (bottes, sac, cagoule), vol de coffre, racket (Down/inspection), succession, relique de fondation, propagande visuelle, toxicité cachée et succès. Les taux de vol de coffre sont documentés comme **à calibrer** ; le malus de vol/racket dépend de la réputation **de la victime seule**, strictement >300. Ne jamais inventer les durées, crafts ou modalités d'héritage manquants.

## 5 — Réputation : une échelle unique et trois notions distinctes

**Réputation individuelle : 0–1 200, 500 neutre.** Infâme 0–99, Suspect 100–199, Neutre bas 200–499, Neutre 500–749, Honorable 750–999, Légendaire 1 000–1 200. **HDV officiel accessible à partir de 200**, sous réserve des autres règles. Tête de mort uniquement pour les Infâmes. Modération : warn de 50, mute de 100, ban temporaire de **200 points vers 500 sans franchissement** ; exemple 1 000→800. Vol/racket : malus −3 selon action et calibrage, seulement si réputation de la victime >300 ; ne dépend jamais de la réputation du voleur. Défaite de guerre : faction perdante −10 sur son indicateur collectif pertinent ; ses joueurs au-dessus de 500 se rapprochent de 500 de 10 vers le bas et ceux au-dessous se rapprochent de 10 vers le haut ; 500 reste 500. Les systèmes **réputation joueur**, **Puissance et Alignement Groupe/Organisation** et **Puissance Nation** restent séparés. Détails et tests dans [Spécification Réputation](Specifications/ReputationModule.md).

## 6 — Économie, HDV, factions et immobilier

Monnaie de jeu : oboles (¢) ; seuls les tarifs et conversions explicitement validés sont canoniques. Les **Rubies s'achètent uniquement en argent réel via Tebex**, pas en oboles. Les Tokens et le prestige ont leurs règles propres. Le système HDV Steam-like figure dans les CDC historiques ; son **statut final de remplacement par AuctionHouse demeure en discussion/non tranché**, ne pas l'annoncer abandonné. Les taux historiques, seuils de marché et revenus horaires doivent être lus avec les réserves méthodologiques du [modèle économique](Specifications/Economie/Modele_Economique.md) : farm modéré d'environ 1 513¢/h, actif 3 482¢/h, occasionnel 638¢/h, **estimations de simulation, pas mesures garanties**. Le coût Groupe 35 000¢ reste la décision. Housing en V3, achat ou location : quatre prix d'achat **30 000 / 45 000 / 55 000 / 60 000¢**, loyers hebdomadaires **15 %**, soit **4 500 / 6 750 / 8 250 / 9 000¢** ; accès selon catégories VIP, +5 réputation à l'achat. Se référer au [CDC V3](CDC/V3.md#housing--parcelles) pour modalités, inactivité et objets perdus. Les revenus des entreprises, marges B2B et prix de mondes reposent sur des contextes distincts : ne pas les amalgamer.

## 7 — Guerre, représentation et événements GM

Guerres **KOTH Nations uniquement**, pilotées par les GM et documentées par NationModule ; les Organisations vivent des événements GM propres. Sommets de dirigeants, trophées RP de guerre, chroniques de journalistes, destruction de la Capitale en événement V2, et Tribunal RP validé : [Idées et Events GM](Idees_Events_GM.md). Tribunal : plainte d'une Nation contre une autre, GM juge, argumentation RP, verdict et conséquences potentielles décidées au cas par cas. Ne pas codifier automatiquement les amendes ou restrictions commerciales sans cahier technique et validation des paramètres. **Propagande Nation validée le 15 septembre 2026 :** campagne payée en oboles, affiches et slogans PNJ temporaires en Capitale, effet seulement visuel/RP ; prix, durée, quota et validation préalable restent ouverts.

## 8 — Métiers, quarries et Bas-Fonds

Métiers basiques à partir de V2 avec AdvancedJobs et AdvancedSkills ; l'arbre et les spécialités sont introduits par étapes et ne doivent pas être présentés intégralement livrés dès V2. [CDC V2](CDC/V2.md). **QuarryModule V3, non V6** ; intérim AxMines saison 1–2, quarries et biogaz saison 3. Scan préalable des zones avec probabilités et puretés des ressources **en complément de** la durabilité, usure, réparation, carburant, modules et limitation par Entreprise ; toutes les valeurs et paramètres documentés dans [CDC V3](CDC/V3.md#quarrymodule). Réserve : contradiction entre claims requis pour poser une quarry et statut claimable de certaines zones d'affluence ; arbitrage nécessaire. **Bas-Fonds V3** : accès réservé si joueur Infâme **et** faction d'alignement Infâme. Casino Bas-Fonds et casino Ville Haute sont **deux lieux distincts** ; Ville Haute sans le filtre d'accès du Bas-Fonds. Items/prix du marché noir et taux définitif du receleur à définir.

## 9 — Versions V1 à V7

| Version | Périmètre documentaire |
|---|---|
| [V1 Construction](CDC/V1.md) | Fondations, mondes, portails, joueur, entités, économie, réputation, GUI, GM, Tebex ; index conservatoire renvoyant aux 13 CDC historiques intégraux. |
| [V2 Rébellion](CDC/V2.md) | Métiers basiques, instabilité des mondes, événements et transition de Capitale. |
| [V3 Suprématie](CDC/V3.md) | Housing, Quarries, Bas-Fonds, nouvelle Capitale. |
| [V4 Conquête](CDC/V4.md) | Zones d'affluence corrompues et failles temporelles ; détails non finalisés. |
| [V5 Corruption & Faille](CDC/V5.md) | Monde minier stable, portails temporaires, recherche/objets Nations isolés en développement différé. |
| [V6 Spécialité & Exploitation](CDC/V6.md) | Plantations et branches métiers, sans réattribuer les quarries à V6. |
| [V7 Génération & Génétique](CDC/V7.md) | Génétique et éventuelles races, propositions pas encore toutes décidées. |

Architecture narrative : [Lore](Lore/Lore.md) ; parcours joueur [Perspectives](Perspectives_Joueur.md) ; équipe [Equipe](Equipe/Equipe.md) ; plugins effectivement confirmés dans les CDC, autres identifiés comme candidats. Le classeur [V3 Métiers/Réputation/VIP](V3.Metiers_Reputation_VIP.xlsx) est conservé tel quel, géré personnellement par Ox.

## 10 — Registre, limites de synchronisation et historique

Lire [Points ouverts](Drafts/Points_Ouverts.md) et [Audit du 21 septembre](Archives/Audit_Synchronisation_2026-09-21.md). À cette date, le CDC V1 en ligne est **un index donnant accès aux sources historiques complètes**, et non une transcription exacte des 133 075 octets du CDC local ; V3 est une consolidation rédigée avec les trois sources historiques conservées. Cette distinction interdit de supprimer les anciennes pages comme si une équivalence de texte avait déjà été prouvée. L'[ancien récapitulatif intégral](Archives/Snapshots/Recap_Projet_avant_audit.md), l'[ancien Devlog](Archives/Snapshots/Devlog_avant_audit.md) et les [anciennes archives techniques](Archives/Snapshots/Archives_Techniques_avant_audit.md) sont archivés sans altération.

**Règle rédactionnelle :** le porteur de projet valide les règles ; les hypothèses, simulations, propositions IA et choix non tranchés restent étiquetés. La conservation historique ne leur confère aucun statut de règle active.

*WayRift — Any-Way Studio — synthèse cohérente et documentée, 21 septembre 2026.*
