# ⚑ WayRift — Documentation

> Serveur Minecraft RP multivers · Any-Way Studio

**WayRift et Waystone sont deux projets distincts.** Les CDC documentent les décisions vérifiées d'Ox pour la version concernée. Les idées, variantes historiques et arbitrages non validés ne deviennent pas des exigences par simple présence dans une conversation ou une ancienne synthèse.

## Commencer ici

[Récapitulatif](Documentation/Recap_Projet.md) · [Présentation](Documentation/Presentation.md) · [Roadmap V1–V7](Documentation/Roadmaps/Roadmap_Complete.md) · [Journal historique](Documentation/Archives/Devlog.md) · [Points ouverts](Documentation/Drafts/Points_Ouverts.md) · [Audit de synchronisation](Documentation/Archives/Audit_Synchronisation_2026-09-21.md).

## Un cahier des charges par version — périmètre strict

**Un CDC ne contient que les fonctionnalités requises pour sa propre version.** Les dépendances futures et fonctionnalités sans version confirmée vont dans la planification, sans être glissées dans V1. La saison économique et la version logicielle ne sont pas présumées équivalentes.

| Version | Document et statut |
|---|---|
| **V1 — Construction** | [CDC V1, périmètre d'ouverture uniquement](Documentation/CDC/V1.md). Architecture, monde et portails initiaux, joueur, groupes/organisations, Nations, économie et réputation nécessaires à V1, permissions, events et rangs présents au lancement. Les Failles/donjons, Housing, contenu d'entreprises différé et recherche/artefacts ont été sortis. La pondération de Puissance Nation dépendait de systèmes futurs : sa formule V1 doit être revalidée avant codage. |
| **V2 — Rébellion** | [CDC V2](Documentation/CDC/V2.md) : métiers de base et fonctionnalités propres à cette étape ; choix non finalisés qualifiés. |
| **V3 — Suprématie** | [CDC V3](Documentation/CDC/V3.md) : Housing, Bas-Fonds, Quarries scan/pureté ET durabilité ; éléments anciennement rangés dans V1 reclassés et sourcés. |
| **V4 — Conquête** | [CDC V4](Documentation/CDC/V4.md) : périmètre provisoire. |
| **V5 — Corruption & Faille** | [CDC V5](Documentation/CDC/V5.md) : Failles/donjons reclassés, Recherche/Boutique/Artefacts des Nations toujours à arbitrer avant développement. [Archive de la proposition V5](Documentation/Archives/Snapshots/V5_avant_requalification.md). |
| **V6 — Spécialité & Exploitation** | [CDC V6](Documentation/CDC/V6.md) : périmètre provisoire. |
| **V7 — Génération & Génétique** | [CDC V7](Documentation/CDC/V7.md) : périmètre provisoire. |

### Règles transversales et décisions communes

[Économie et tarifs, y compris Groupe 35 000¢ à partir de S2](Documentation/Specifications/Economie/Modele_Economique.md) · [Réputation et seuils 0–1 200](Documentation/Specifications/ReputationModule.md) · [Paramètres partagés](Documentation/Specifications/Parametres.md) · [Compléments historiques et degré de validation](Documentation/Specifications/V1_Complements_Validés.md) · [Idées GM](Documentation/Idees_Events_GM.md).

Les [mécaniques sans version confirmée ou à requalifier](Documentation/Drafts/Fonctionnalites_hors_V1_a_planifier.md) sont préservées hors du CDC V1. Cela concerne notamment certains systèmes de production des Entreprises, les notions futures du score de Puissance Nation et les concepts validés dans leur principe mais non affectés formellement à V1. Aucun contenu n'a été détruit : [V1 intégral avant séparation](Documentation/Archives/Snapshots/V1_avant_decoupage_versions.md) et [étape intermédiaire de séparation](Documentation/Archives/Snapshots/V1_apres_premier_tri.md) sont conservés. Les autres snapshots historiques restent disponibles dans [Archives/Snapshots](Documentation/Archives/Snapshots/).

**Ordre de lecture :** README → CDC de la version visée → spécifications transversales nécessaires à cette version → points ouverts. Une fonctionnalité citée dans la roadmap n'est pas nécessairement livrée, codée ou approuvée dans tous ses détails.

## État de la séparation documentaire du 21 septembre 2026

Le fichier `Documentation/CDC/V1.md` actuel a été ramené à **95 962 octets**, SHA Git `29c811dbe726221a804af752a00818c6547455a8`. `V2.md` est à `2ee0b03b5da300fbcdbe5ceb49295b8620a54a16`, `V3.md` à `825a2a6757054c3d76a4431f0ce83bce84663b54` et `V5.md` à `04ea3e46a636fa013b98bcbd8484eec6ccbe4c9f`. Les sauvegardes exactes permettent de retrouver toute exigence déplacée. Ces hashes attestent l'état des fichiers après séparation, pas la validation des mécaniques restant en discussion ni l'identité de l'historique Git local.

Le préfixe **CDC** est réservé aux éléments à développer. Les exports bruts de conversations, secrets et données privées ne sont pas publiés. Le classeur historique `Documentation/V3.Metiers_Reputation_VIP.xlsx` est conservé sans modification. Les informations sur l'équipe sont des archives à reconfirmer.

*WayRift — index mis à jour après séparation des périmètres le 21 septembre 2026.*
