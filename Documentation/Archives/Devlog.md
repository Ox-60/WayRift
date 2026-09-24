# Devlog — Changements utiles aux développeurs

> Lire ce journal pour identifier ce qui a changé, puis ouvrir le CDC concerné pour la règle complète. Les dates désignent des changements documentaires, pas des fonctionnalités déjà codées.

## 25 septembre 2026 — Lecture et organisation

| Avant | Changement | Document à consulter |
|---|---|---|
| Gameplay Layers limité à deux couches, avec Nations anticipées et artefacts exclusifs. | Vue globale V1–V7 ; artefacts personnels V5, Nations V6, fonctions collectives V7 ; commerce V6 avant émissaires V7. | [Gameplay Layers](../CDC/V1.Gameplay_Layers.md) |
| Archives volumineuses, copies de CDC et comptes rendus d'audit. | Un Devlog concis ; les anciennes versions se consultent dans Git. | Ce journal |
| Tableaux de paramètres et compléments répétés dans plusieurs fichiers. | Index de renvois vers les documents propriétaires ; périmètres Réputation et Housing corrigés dans les compléments. | [Specifications](../Specifications/README.md) |
| Récapitulatif et parcours collectif répétant des règles anciennes. | Guides de lecture courts vers Gameplay Layers et les CDC, sans nouvelles grilles de paramètres. | [Récapitulatif](../Recap_Projet.md), [parcours collectif](../Groupes_Organisations_Nations.md) |
| Dossier Équipe dans la documentation. | Dossier retiré. | — |
| Rôle des brouillons et générateurs Word ambigu. | Pages d'explication ajoutées. | [Drafts](../Drafts/README.md), [Scripts](../../Scripts/README.md) |

## 23 septembre 2026 — Répartition et corrections des CDC

| Ancienne description | Changement à prendre en compte | CDC |
|---|---|---|
| Nations et réputation active encore décrites en V1. | V1 conserve Groupes/Organisations, permissions, commerce de base, journaux, fiscalité et consultation de modération. Nation officielle retirée ; aucun calcul de réputation actif. | [V1](../CDC/V1.md) |
| Banque et coffre susceptibles d'être lus comme deux modules. | Une seule banque/coffre collectif V1 ; agrandissements après V1, version à décider. | [V1](../CDC/V1.md) |
| Entreprises traitées comme une entité spécialisée. | Activités RP des Organisations ; outils complémentaires à répartir fonction par fonction entre V3/V4. | [V3](../CDC/V3.md), [V4](../CDC/V4.md) |
| Réputation, classement et votes regroupés sans frontière claire. | Noyau et consultation ordinaire/admin V2 ; extensions et classement Réputation V3 ; votes des Groupes V3. | [V2](../CDC/V2.md), [V3](../CDC/V3.md) |
| « Toxicité cachée » encore présentée comme un système à concevoir. | Rattachement aux sanctions via les logs de modération ; aucun second score validé. | [V2](../CDC/V2.md) |
| Alignement, icônes de réputation, filtre HDV et Traque mêlés à V1. | Dépendances au score sorties de V1 ; Traque V3 ; activation détaillée de l'Alignement, des icônes et du filtre HDV encore ouverte. | [V1](../CDC/V1.md), [V3](../CDC/V3.md) |
| Housing V3 et prolongements VIP répartis ailleurs. | Housing intégral V4, y compris les droits VIP ; derniers extraits Housing retirés de V3. | [V4](../CDC/V4.md) |
| Artefacts rattachés aux seuls systèmes de Nation. | Donjons et artefacts personnels accessibles à tous en V5 ; objectifs collectifs Nation V7. | [V5](../CDC/V5.md), [V7](../CDC/V7.md) |
| Création Nation et commerce mélangés aux systèmes antérieurs. | Première Nation officielle et commerce Nation ↔ Organisation V6 ; socle détaillé à définir. | [V6](../CDC/V6.md) |
| Puissance Nation, propagande et émissaires sans frontière cohérente. | Affectation V7 avec les objectifs collectifs d'artefacts. | [V7](../CDC/V7.md) |

Les avantages VIP hors Housing gardent leur répartition provisoire. Les paramètres non tranchés restent dans les [points ouverts](../Drafts/Points_Ouverts.md).

## 21 septembre 2026 — Corrections de référence

| Ancienne règle | Correction | Référence |
|---|---|---|
| Groupe à 10 000¢ dès S2. | 35 000¢ dès S2 ; gratuit en S1. | [V1](../CDC/V1.md) |
| Claims proportionnels aux membres ou perdus sur baisse de Puissance. | Plafonds 24/36/48 ; les claims achetés ne sont pas retirés par une baisse de Puissance. | [V1](../CDC/V1.md) |
| Réputation 0–100 ; ban ramenant directement 1 000 à 500. | Échelle 0–1 200 ; déplacement plafonné vers 500, exemple ban 1 000→800. Activation selon V2/V3. | [Réputation](../Specifications/ReputationModule.md) |
| Malus de vol conditionné par la réputation de l'auteur. | Condition sur la victime strictement >300 ; auteur indifférent. | [Réputation](../Specifications/ReputationModule.md) |
| Quarries V6, scan/pureté ou durabilité présentés comme alternatives. | Quarries V3 ; scan/pureté et durabilité coexistent. | [V3](../CDC/V3.md) |

## Consulter une ancienne version

Les copies complètes et les audits ont été retirés de ce dossier. Pour une comparaison détaillée, utiliser [l'historique Git](https://github.com/Ox-60/WayRift/commits/main/) ou [le dernier état avant allègement](https://github.com/Ox-60/WayRift/tree/e11faaf81ac8a1655aa775194f5f33cf497cdb52/Documentation/Archives).

Pour une nouvelle entrée : date, ancien comportement, changement et lien vers le CDC. Les descriptions complètes et les questions non tranchées restent dans leurs documents respectifs.
