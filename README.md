# ⚑ WayRift — Documentation

> Serveur Minecraft RP multivers · Any-Way Studio

**WayRift et Waystone sont deux projets distincts.** Les CDC décrivent les fonctions à réaliser pour leur version. Les arbitrages en attente sont dans Drafts ; les anciennes révisions se consultent dans Git.

## Commencer ici

[Idée globale V1–V7](Documentation/CDC/V1.Gameplay_Layers.md) · [Derniers changements](Documentation/Archives/Devlog.md) · [Roadmap V1–V7](Documentation/Roadmaps/Roadmap_Complete.md) · [Points ouverts](Documentation/Drafts/Points_Ouverts.md).

## Où trouver l'information

| Dossier | Usage pour le développeur |
|---|---|
| `CDC` | Exigences détaillées de chaque version. Gameplay Layers donne l'intention globale. |
| [Archives](Documentation/Archives/Devlog.md) | Un Devlog court : ancien comportement, changement et CDC concerné. |
| [Drafts](Documentation/Drafts/README.md) | Conception et arbitrages en attente ; aucune activation implicite. |
| [Specifications](Documentation/Specifications/README.md) | Calculs partagés et index des références ; les CDC fixent la version de livraison. |
| [Scripts](Scripts/README.md) | Anciens générateurs Word, sans rôle dans le plugin ; exports périmés. |

## Un CDC par version — périmètre actuel

| Version | Document et périmètre |
|---|---|
| **V1 — Construction** | [CDC V1](Documentation/CDC/V1.md) : fondations des Groupes/Organisations, leurs rôles, permissions, commerce, journaux, **banque = coffre de faction unique**, taxes/impôts avec données, succession et prisonnier. Consultation de modération V1 ; **pas de score de réputation actif, pas de Nation officielle**. |
| **V2 — Rébellion** | [CDC V2](Documentation/CDC/V2.md) : métiers, progression naturelle, noyau Réputation à spécifier, consultation ordinaire et commandes administratives. |
| **V3 — Suprématie** | [CDC V3](Documentation/CDC/V3.md) : Quarries, Bas-Fonds, extension et classement de Réputation, votes des Groupes, mariage, prestige, Rubies/casino et avantages VIP provisoires. Outillage d'activités RP à classer individuellement entre V3/V4. |
| **V4 — Conquête** | [CDC V4](Documentation/CDC/V4.md) : **Housing intégral**, y compris les droits VIP associés. Outils supplémentaires de commerce/production : répartition V3/V4 non finalisée, fonction par fonction. |
| **V5 — Corruption & Faille** | [CDC V5](Documentation/CDC/V5.md) : portails de donjons, failles et donjons ; artefacts obtenus et détenus personnellement par tous les joueurs. |
| **V6 — Spécialité & Exploitation** | [CDC V6](Documentation/CDC/V6.md) : première création **officielle** des Nations et commerce Nation ↔ Organisation ; plantations et spécialités selon leur statut historique. Socle Nation détaillé à définir. |
| **V7 — Génération & Génétique** | [CDC V7](Documentation/CDC/V7.md) : Puissance Nation, propagande, émissaires, objectifs collectifs d'artefacts ; génétique et autres fonctions historiques selon leur statut. |

**Les saisons économiques ne sont pas automatiquement les versions logicielles.** Groupe gratuit en saison 1, 35 000¢ dès la saison 2 ; claims 24/36/48, décisions indépendantes du calendrier de code.

## Précisions de périmètre

La **banque de Groupe/Organisation et le coffre de faction désignent exactement le même système** : coffre physique, interface collective protégée, capacité de base limitée en V1 ; agrandissements en ressources après V1, version/coûts/paliers non fixés. Ne pas confondre avec le stockage privé et les bénéfices VIP.

Les « **entreprises** » ne forment ni un type d'entité ni une catégorie imposée : elles sont des activités RP conduites par les Organisations. Les systèmes fondamentaux des Organisations sont V1. Les facilités et automatisations additionnelles sont à répartir entre V3 et V4 **fonction par fonction**, sans leur attribuer arbitrairement une date.

La **réputation** commence par un noyau V2 et s'étend en V3. Consultation des logs de modération V1 ; consultation ordinaire et administration V2 ; classement de réputation V3 ; votes rattachés aux Groupes V3. L'ancien terme « toxicité » renvoie aux sanctions et à la lecture des logs de modération par Réputation : il ne confirme **aucun nouveau score caché**.

Les **Nations** n'existent officiellement dans les plugins qu'à partir de V6, avec le commerce Nation–Organisation. Leur Puissance, propagande, émissaires et objectifs collectifs utilisant les artefacts personnels obtenus en V5 relèvent de V7. Les exceptions RP antérieures ne créent pas de modules Nations à développer.

## Sources, intégrité et décisions ouvertes

- [Registre exact des décisions de versions](Documentation/Specifications/Decisions_Versions_2026-09-23.md) et [points encore ouverts](Documentation/Drafts/Points_Ouverts.md).
- [Réputation : spécifications et seuils historiques](Documentation/Specifications/ReputationModule.md) ; [économie](Documentation/Specifications/Economie/Modele_Economique.md) ; [paramètres partagés](Documentation/Specifications/Parametres.md).
- [Spécifications commerciales extraites de V1, à répartir](Documentation/Drafts/Fonctionnalites_hors_V1_a_planifier.md) ; [NationModule historique](Documentation/Drafts/NationModule_historique_a_ventiler.md) ; [Réputation historique](Documentation/Drafts/ReputationModule_historique_a_ventiler.md) ; [Recherche/Boutique Nation historique](Documentation/Drafts/Recherche_Boutique_Nation_historique_a_ventiler.md).
- [Devlog des changements](Documentation/Archives/Devlog.md) et [historique Git](https://github.com/Ox-60/WayRift/commits/main/) pour comparer les anciennes révisions.
- [Lore](Documentation/Lore/Lore.md) et [classeur historique des métiers](Documentation/V3.Metiers_Reputation_VIP.xlsx) conservés ; ne pas publier d'exports de conversations, secrets ou données personnelles.

**Règle éditoriale :** une fonction livrée dans une version figure comme exigence uniquement dans son CDC ; une référence historique, un concept ou une fonction non classée n'est pas une autorisation de développer. Toute fonctionnalité réattribuée doit conserver sa source et son niveau de validation.

*WayRift — guide de lecture mis à jour le 25 septembre 2026.*
