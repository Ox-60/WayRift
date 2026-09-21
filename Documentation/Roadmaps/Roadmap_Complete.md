# Roadmap WayRift — V1 à V7

> Vue d'ensemble de conception au 21 septembre 2026. **Une version cible n'est pas la preuve qu'un module est livré.** Les plugins envisagés ne sont pas automatiquement installés ou définitivement choisis. Les CDC fournissent les détails ; le [registre des points ouverts](../Drafts/Points_Ouverts.md) indique ce qui manque encore.

## Vue d'ensemble

| Phase | Nom | Périmètre prévu et statut |
|---|---|---|
| **V1** | Construction | Capitale, mondes Nation sans minerai, monde minier temporel 20 h–23 h, portails physiques, Groupes/Organisations/Nations, claims, blessure/Down, économie et réputation individuelle |
| **V2** | Rébellion | Métiers de base (AdvancedJobs/AdvancedSkills), mondes instables, boutique cosmétique et événements GM ; destruction scénarisée de la Capitale en clôture |
| **V3** | Suprématie | Nouvelle Capitale, **Housing achat/location**, Bas-Fonds, **QuarryModule custom + scan/pureté et durabilité + biogaz**, métiers encore incomplets |
| **V4** | Conquête | Zones d'affluence corrompues, portails miniers instables/failles temporelles, extension économique à spécifier |
| **V5** | Corruption & Faille | Monde minier stable et défendable, portails temporaires craftables vers donjons ; recherche/boutique/artefacts des Nations **V5 ou après, cadrage différé, non prêts au développement** |
| **V6** | Spécialité & Exploitation | Plantations et spécialités métier complètes ; ne pas réintroduire les Quarries ou l'acquisition initiale des logements comme nouveautés de V6 |
| **V7** | Génération & Génétique | Génétique des machines et plantations, éventuelles races et finalisation selon arbitrages ultérieurs |
| **Long terme** | Vision | Catastrophes et événements GM plus larges, héritage et institutions selon décisions ; ne pas déplacer automatiquement Tribunal RP ou Propagande, concepts déjà validés |

## V1 — fondations

- **Mondes :** Capitale ouverte 24 h/24, mondes de Nations sans minerai naturel, monde minier temporel 20 h–23 h, éventuels mondes propres aux entités selon acquisition validée.
- **Portails :** physiques et interconnectés ; Instable, Stable, Temporel, Faille, avec activation différée selon version. Monolithe inactif au départ puis réparé lors de l'événement de clôture.
- **Entités :** Groupe jusqu'à 15 membres (gratuit saison 1, 35 000¢ à partir de saison 2) ; Organisation simple 30, avancée 50 ; Nation 75 gratuits, extensions payantes jusqu'à 100. Les Nations ont une couche de gameplay distincte.
- **Claims :** 12 claims initiaux gratuits pour le Groupe, extensions par paliers de 12 ; plafonds validés **24 / 36 / 48** pour Groupe / Organisation simple / Organisation avancée. L'ancien ratio « 1 claim pour 2 membres » est obsolète. Les claims achetés ne sont pas retirés automatiquement par baisse de Puissance.
- **PlayerModule :** blessure, Down/coma, secours, hôpital, wipe et procédures staff suivant le CDC. Les variantes historiques de seuil d'alerte à deux/trois cœurs nécessitent vérification, pas une nouvelle règle ici.
- **HDV :** statut de la personnalisation Steam-like versus AuctionHouse **en discussion / non tranché** ; seuil de réputation 200, taxes et catalogue suivant EcoModule.
- **Réputation :** joueur 0–1 200, neutre 500, Infâme <100, Suspect 100–199, Légendaire ≥1 000 ; [spécification canonique](../Specifications/ReputationModule.md).
- **KOTH : réservés aux Nations dès qu'elles sont éligibles**, sans attendre mécaniquement la version V2 ; les Organisations disposent d'autres événements organisés avec les GM.

## V2 — rébellion

AdvancedJobs et AdvancedSkills ont des rôles complémentaires : métiers et progression par la pratique, compétences en arrière-plan. Le nombre simultané de métiers/expertises est encore **en discussion**. Mondes instables avec contenu et fréquence à définir. Boutique cosmétique via Tebex ; Rubies achetées en argent réel uniquement. La destruction de la Capitale est un événement RP orchestré par les GM, sans développement spécifique validé pour cet événement.

## V3 — suprématie

- Housing : achat 30k/45k/55k/60k¢ selon quatre catégories ; location hebdomadaire à 15 % du prix, règles d'inactivité et d'objets perdus. [CDC V3](../CDC/V3.md#housing--parcelles).
- Quarries : AxMines seulement temporaire S1–S2, quarries custom dès S3/V3 selon la roadmap. Le scan/pureté avant pose **et** la durabilité après pose coexistent ; aspects d'équilibrage en suspens. [CDC V3](../CDC/V3.md#quarrymodule).
- Bas-Fonds : double condition Infâme individuel + faction d'alignement Infâme ; **casino Ville Haute distinct et ouvert sans le filtre Bas-Fonds**. [CDC V3](../CDC/V3.md#bas-fonds--marché-noir).

## V4 à V7 — développements différés

Ces versions possèdent des pages CDC comme périmètres et placeholders, **pas des cahiers exhaustifs prêts à coder**. V5 Recherche/Boutique/Artefacts est réservé aux Nations et comporte de nombreuses propositions historiques non encore validées, dont plusieurs incompatibilités avec les claims achetés, les portails physiques et la séparation des scores de Nation. La version finale, les coûts et les bonus restent à décider. V6 porte les spécialités/plantations ; V7 la génétique et les éventuelles races.

## Lecture et gouvernance

[CDC V1](../CDC/V1.md) · [V2](../CDC/V2.md) · [V3](../CDC/V3.md) · [V4](../CDC/V4.md) · [V5](../CDC/V5.md) · [V6](../CDC/V6.md) · [V7](../CDC/V7.md) · [modèle économique](../Specifications/Economie/Modele_Economique.md) · [journal](../Archives/Devlog_2026-09-21.md). L'historique de conception demeure dans le Git et les snapshots ; les anciennes dates de feuille de route ne sont pas des dates de lancement garanties.

*WayRift — roadmap générale harmonisée le 21 septembre 2026.*
