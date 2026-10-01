# Perspectives du joueur

## Vue d'ensemble — deux couches de gameplay

WayRift combine la progression individuelle d'un personnage et la progression collective de son entité. Deux couches collectives sont **distinctes** : Groupe/Organisation (RP de proximité, événements GM) et Nation (monde dédié, stratégie, politique, guerres KOTH). L'accès au statut Nation n'étend pas automatiquement le système de Puissance/Alignement propre aux Groupes et Organisations.

## Progression individuelle

| Étape | Activité | Déblocage ou contenu |
|---|---|---|
| Arrivée | Découvrir le monde, miner dans le monde minier (20 h–23 h) | Ressources et monde ouvert |
| Groupe | Rejoindre ou créer un groupe, bâtir un territoire | Claims collectifs selon les règles d'achat et de capacité en vigueur |
| Zones d'affluence | Explorer les zones de ressources | Ressources rares et exploitation selon la version ; Quarries **V3**, pas V6 |
| Métier V2+ | Choisir une branche et évoluer | Compétences et spécialisations au rythme de leurs versions propres |
| Organisation V1+ | Commerce RP et événements GM | Outils spécifiques et items commerciaux à répartir fonction par fonction V3/V4 |
| Nation V6+ | Rejoindre une Nation officielle | Commerce en V6 ; droits et guerres à préciser, Puissance et objectifs collectifs V7 |

## Progression collective

| Entité | Capacité maximale de base | Principe |
|---|---:|---|
| Groupe | 15 membres | Création en jeu et hiérarchie libre dès ce niveau |
| Organisation simple | 30 membres | Ticket staff, activité requise et acquisition préalable des claims du palier précédent |
| Organisation avancée | 50 membres | Capacité étendue, même famille de gameplay que l'Organisation simple |
| Nation V6 | À définir | Création officielle et commerce V6 ; ne pas importer une ancienne capacité |

Les détails des seuils d'activité, coûts et claims ne sont **pas recopiés** ici : voir [FactionModule V1](CDC/V1.md) et [NationModule V6](CDC/V6.md), [Compléments validés](CDC/V1.Gameplay_Layers.md) et [modèle économique](CDC/V1.md). L'ancien tableau « 25 membres pour Organisation simple », « guerres d'Organisation avancée » et « Nation 100 membres de base » est obsolète.

## Activités accessibles sans groupe

- Minage au monde minier ouvert entre 20 h et 23 h, sans claim minier dédié.
- Aucun HDV en V1 ; arrivée au plus tôt V2, version exacte et activation du filtre réputation à confirmer.
- À partir du noyau V2, progression en réputation personnelle sur l'échelle **0–1 200** ; état neutre à 500.
- Skins et caisses solo selon les règles cosmétiques de Tebex.
- Jeux et Rubies selon le système de casino et les conditions du casino concerné.

L'ancienne mention « quatre claims personnels gratuits, douze maximum dans sa Nation » correspond à un système historique dont la compatibilité avec la refonte des claims n'est pas établie. Elle n'est donc pas présentée comme une règle solo active ; se référer aux règles actuelles d'entité et au registre d'arbitrage.

## Réputation individuelle et parcours

Les statuts ne livrent pas automatiquement leurs accès : noyau V2, extensions V3 ; activation des indicateurs et filtre HDV dans les points ouverts.

| Statut | Score | Effet principal |
|---|---:|---|
| Légendaire | 1 000–1 200 | Droits et affichage selon ReputationModule |
| Honorable | 750–999 | Réputation positive |
| Neutre | 500–749 | Accès HDV si les autres critères sont remplis |
| Neutre bas | 200–499 | Accès HDV si les autres critères sont remplis |
| Suspect | 100–199 | Interdiction de l'HDV officiel |
| **Infâme** | 0–99 | Interdiction HDV ; tête de mort ; Bas-Fonds uniquement si **la faction** possède aussi l'alignement Infâme |

La réputation Infâme est une orientation de gameplay, pas un simple mécanisme punitif. **Ne pas confondre** cette échelle avec l'Alignement et la Puissance collective de Groupe/Organisation ni avec la Puissance Nation. Source de vérité : [Spécification Réputation](CDC/V2.md).

## Sources de revenus

| Source | Conditions | Détail |
|---|---|---|
| Vente HDV | Réputation ≥200 et autres règles HDV | Ressources farmées ou items craftés |
| B2B | Organisation et entités habilitées | Prix selon les règles du contrat et de l'item unique |
| B2C | Groupe/Organisation/Nation selon habilitation | Revente selon les règles du système économique |
| Étalages | Selon la disponibilité du système en Capitale | Taxe propre aux stands, détaillée dans EcoModule |
| Casino / Rubies | Selon casino et monnaie concernée | Casinos Bas-Fonds et Ville Haute **distincts** |

Prix exacts et hypothèses de revenus : [Modèle économique](CDC/V1.md). Ce document est une présentation des parcours, pas un CDC technique ni une source indépendante de tarifs.

*WayRift — parcours joueur mis en cohérence le 21 septembre 2026.*
