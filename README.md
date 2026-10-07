# ⚑ WayRift — Projet et documentation

> Serveur Minecraft RP multivers · Any-Way Studio

**Ce dépôt est dédié au projet WayRift.** Les CDC décrivent les fonctions à réaliser pour leur version. Les arbitrages en attente sont dans Drafts ; les anciennes révisions se consultent dans Git.

## Commencer ici

[Idée globale V1–V7](Documentation/CDC/V1.Gameplay_Layers.md) · [Derniers changements](Documentation/Archives/Devlog.md) · [Roadmap V1–V7](Documentation/Roadmaps/Roadmap_Complete.md) · [Points ouverts](Documentation/Drafts/Points_Ouverts.md).

[Sélection des plugins existants](Documentation/Choix_Plugins.md) : choix retenus, candidats et exclusions explicites. **AxMines et TAB ne seront pas utilisés.** La compatibilité de l'ensemble reste à tester.

## Prototype disponible

[Sources, installation et commandes du plugin Groupes](Plugin/README.md), version **0.1.3** : rôles multiples, permissions, succession, groupe de test et consultations détaillées (`/f list`, `/f factions`, `/f joueur`, `/f info`). **64 tests automatisés réussis** ; ce n'est pas une validation en charge ni le V1 complet. Banque, claims et panneaux Ultimate UI ne sont pas encore implémentés. Le dépôt contient les sources et les tests, pas les JAR ni les données d'un serveur local.

## Où trouver l'information

| Dossier | Usage pour le développeur |
|---|---|
| [Plugin](Plugin/README.md) | Sources du prototype modulaire, configuration, commandes, compilation, tests et limites réelles. |
| `CDC` | Exigences détaillées de chaque version. Gameplay Layers donne l'intention globale. |
| Archives | [Devlog court](Documentation/Archives/Devlog.md) : changements récents et liens vers les CDC, sans copies anciennes. |
| [Points ouverts](Documentation/Drafts/Points_Ouverts.md) | Document unique des arbitrages et idées non décidés ; aucune règle alternative aux CDC. |
| [Roadmaps](Documentation/Roadmaps/Roadmap_Complete.md) | Répartition V1–V7 et frontières de développement. Les calculs sont intégrés aux modules des CDC. |

## Un CDC par version — périmètre actuel

| Version | Document et périmètre |
|---|---|
| **V1 — Construction** | [CDC V1](Documentation/CDC/V1.md) : fondations des Groupes/Organisations, leurs rôles, permissions, commerce, journaux, **banque = coffre de faction unique**, taxes/impôts avec données, succession et prisonnier. Consultation de modération V1 ; **pas de score de réputation actif, pas de Nation officielle**. |
| **V2 — Rébellion** | [CDC V2](Documentation/CDC/V2.md) : métiers, progression naturelle, coffre personnel Objets Perdus, noyau Réputation à spécifier, consultation ordinaire et commandes administratives. |
| **V3 — Suprématie** | [CDC V3](Documentation/CDC/V3.md) : Quarries, Bas-Fonds, extension et classement de Réputation, votes des Groupes, mariage, prestige, Rubies/casino et avantages VIP provisoires. Outillage d'activités RP à classer individuellement entre V3/V4. |
| **V4 — Conquête** | [CDC V4](Documentation/CDC/V4.md) : **Housing intégral**, y compris les droits VIP associés. Outils supplémentaires de commerce/production : répartition V3/V4 non finalisée, fonction par fonction. |
| **V5 — Corruption & Faille** | [CDC V5](Documentation/CDC/V5.md) : portails de donjons, failles et donjons ; artefacts obtenus et détenus personnellement par tous les joueurs. |
| **V6 — Spécialité & Exploitation** | [CDC V6](Documentation/CDC/V6.md) : première création **officielle** des Nations et commerce Nation ↔ Organisation ; plantations et spécialités selon leur statut historique. Socle Nation détaillé à définir. |
| **V7 — Génération & Génétique** | [CDC V7](Documentation/CDC/V7.md) : Puissance Nation, propagande, émissaires, objectifs collectifs d'artefacts ; génétique et autres fonctions historiques selon leur statut. |

**Les saisons économiques ne sont pas automatiquement les versions logicielles.** Groupe gratuit en saison 1, 35 000¢ dès la saison 2 ; claims 24/36/48, décisions indépendantes du calendrier de code.

## Précisions de périmètre

**Aucun HDV en V1.** Il arrivera au plus tôt en V2, sans version exacte encore confirmée ; ses règles sont regroupées dans le [CDC V2](Documentation/CDC/V2.md).

La **banque de Groupe/Organisation et le coffre de faction désignent exactement le même système** : coffre physique, interface collective protégée, capacité de base limitée en V1 ; agrandissements en ressources après V1, version/coûts/paliers non fixés. Ne pas confondre avec le stockage privé et les bénéfices VIP.

Les « **entreprises** » ne forment ni un type d'entité ni une catégorie imposée : elles sont des activités RP conduites par les Organisations. Les systèmes fondamentaux des Organisations sont V1. Les facilités et automatisations additionnelles sont à répartir entre V3 et V4 **fonction par fonction**, sans leur attribuer arbitrairement une date.

La **réputation** commence par un noyau V2 et s'étend en V3. Consultation des logs de modération V1 ; consultation ordinaire et administration V2 ; classement de réputation V3 ; votes rattachés aux Groupes V3. Les sanctions et leurs logs restent liés au compte, **sans lien avec la réputation** et sans score caché de « toxicité ».

Les **Nations** n'existent officiellement dans les plugins qu'à partir de V6, avec le commerce Nation–Organisation. Leur Puissance, propagande, émissaires et objectifs collectifs utilisant les artefacts personnels obtenus en V5 relèvent de V7. Les exceptions RP antérieures ne créent pas de modules Nations à développer.

## Sources, intégrité et décisions ouvertes

- [Registre exact des décisions de versions](Documentation/Roadmaps/Roadmap_Complete.md) et [points encore ouverts](Documentation/Drafts/Points_Ouverts.md).
- [Économie et calibration V1](Documentation/CDC/V1.md) ; [noyau Réputation V2](Documentation/CDC/V2.md) ; [actions et extensions V3](Documentation/CDC/V3.md) ; [Housing V4](Documentation/CDC/V4.md).
- Les questions non tranchées sont centralisées dans [Points ouverts](Documentation/Drafts/Points_Ouverts.md), sans snapshots ni catalogues historiques parallèles.
- [Devlog des changements](Documentation/Archives/Devlog.md) et [historique Git](https://github.com/Ox-60/WayRift/commits/main/) pour comparer les anciennes révisions.
- [Lore](Documentation/Lore/Lore.md) et [classeur historique des métiers](Documentation/V3.Metiers_Reputation_VIP.xlsx) conservés ; ne pas publier d'exports de conversations, secrets ou données personnelles.

**Règle éditoriale :** les CDC sont la référence finale. Une règle décidée figure dans son CDC ; une question non décidée dans Points ouverts ; le Devlog signale seulement ce qui change. Supprimer les doublons et règles périmées plutôt que les recopier. L'historique Git conserve les anciennes versions.

*WayRift — guide de lecture mis à jour le 7 octobre 2026.*
