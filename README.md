# ⚑ WayRift — Documentation

> Serveur Minecraft **RP Multivers** · Paper 1.21 · Java · Any-Way Studio

**WayRift est distinct de Waystone**, le hub d'événements Minecraft. Le dépôt documente les décisions d'Ox, leurs sources et les questions non tranchées : une proposition de l'IA, même reprise dans un ancien récapitulatif, n'est pas validée sans décision vérifiable. Format Markdown pour la documentation ; unique classeur Excel historique `V3.Metiers_Reputation_VIP.xlsx`, géré par Ox, conservé inchangé.

## Point d'entrée

| Document | Utilité |
|---|---|
| [Récapitulatif corrigé du projet](Documentation/Recap_Projet.md) | Vision globale, économie, RP, entités et versions |
| [Présentation générale](Documentation/Presentation.md) · [Texte joueur](Documentation/Presentation_Joueur.md) | Concept et communication |
| [Roadmap complète V1–V7](Documentation/Roadmaps/Roadmap_Complete.md) · [Roadmap V1](Documentation/Roadmaps/Roadmap_V1.md) | Versions, dépendances et périmètres non finalisés |
| [Journal complet](Documentation/Archives/Devlog.md) · [Continuation du 21 septembre](Documentation/Archives/Devlog_2026-09-21.md) | Décisions passées, corrections et synchronisation GitHub |
| [Points ouverts](Documentation/Drafts/Points_Ouverts.md) | Arbitrages réellement non décidés |
| [Audit de synchronisation du 21 septembre](Documentation/Archives/Audit_Synchronisation_2026-09-21.md) | Contrôle d'intégrité et état final de la reprise |

## CDC de version — structure canonique finalisée

La migration vers **un CDC canonique par version** est terminée. Les anciens CDC éclatés par module ont été intégrés puis retirés du dossier canonique ; leur historique reste récupérable dans Git et les snapshots documentaires conservent les versions de référence utiles.

| Version | CDC et statut |
|---|---|
| **V1 — Construction** | [CDC V1 complet](Documentation/CDC/V1.md) — consolidation intégrale des modules V1, avec corrections récentes : Groupe S2+ 35 000¢, claims 24/36/48, réputation 0–1 200, statuts Toxicité/Succès qualifiés. |
| **V2 — Rébellion** | [CDC V2](Documentation/CDC/V2.md) — métiers et options d'expertise ; les éléments non décidés restent explicitement « en discussion ». |
| **V3 — Suprématie** | [CDC V3 complet](Documentation/CDC/V3.md) — Housing, Bas-Fonds, Quarry avec scan/pureté **et** durabilité/dégradation. |
| **V4 — Conquête** | [CDC V4](Documentation/CDC/V4.md) — périmètre provisoire ; aucun détail futur inventé. |
| **V5 — Corruption & Faille** | [CDC V5 requalifié](Documentation/CDC/V5.md) — Recherche/Boutique/Artefacts des Nations en conception différée ; [brouillon exploratoire intégral](Documentation/Archives/Snapshots/V5_avant_requalification.md) conservé. |
| **V6 — Spécialité & Exploitation** | [CDC V6](Documentation/CDC/V6.md) — plantations et métiers ; Quarries confirmées en V3. |
| **V7 — Génération & Génétique** | [CDC V7](Documentation/CDC/V7.md) — génétique et races possibles, encore provisoires. |

Documents transversaux conservés dans le dossier CDC : [Gameplay Layers](Documentation/CDC/V1.Gameplay_Layers.md) et [Règle générale d'annulation](Documentation/CDC/V1.Regle_Annulation_Generale.md). Ils restent conceptuels/transversaux et ne recréent pas un CDC par module.

## Références fonctionnelles et transversales

| Source | Sujet et statut |
|---|---|
| [Spécification Réputation](Documentation/Specifications/ReputationModule.md) | 0–1 200, neutre 500, HDV dès 200, sanctions, règles de guerre et tests ; scores collectifs distincts. |
| [Modèle économique](Documentation/Specifications/Economie/Modele_Economique.md) | Prix validés, tarifs Housing, farm et formules avec hypothèses de simulation identifiées. |
| [Index des paramètres](Documentation/Specifications/Parametres.md) | Valeurs partagées : capacités, claims 24/36/48, économie et seuils. |
| [Compléments historiques V1 et niveau de validation](Documentation/Specifications/V1_Complements_Validés.md) | Mariage, prisonnier, vol/racket, succession, relique, propagande ; **toxicité et détails des succès non confirmés explicitement**. |
| [Idées et événements GM](Documentation/Idees_Events_GM.md) | Tribunal RP et Propagande confirmés ; paramètres ouverts. |

**Ordre de lecture :** README → récapitulatif → CDC de version → spécifications thématiques → paramètres → Devlog → points ouverts. En cas de conflit entre une ancienne valeur historique et une décision récente vérifiée, la décision récente prévaut sans effacer la preuve historique.

## Univers, équipe, histoire et archives

- [Lore V1–V7](Documentation/Lore/Lore.md) · [Groupes/Organisations/Nations](Documentation/Groupes_Organisations_Nations.md) · [Parcours joueur](Documentation/Perspectives_Joueur.md).
- [Organigramme historique de l'équipe](Documentation/Equipe/Equipe.md), **effectifs actuels à reconfirmer** ; [Archives techniques annotées](Documentation/Archives/Archives_Techniques.md).
- [Versions originales sauvegardées](Documentation/Archives/Snapshots/) : ancien récapitulatif, ancien Devlog, archives techniques, document d'entités, présentation et brouillon V5.
- [Classeur Métiers/Réputation/VIP](Documentation/V3.Metiers_Reputation_VIP.xlsx) : conservé sans modification.

## Intégrité de la synchronisation du 21 septembre 2026

Les trois fichiers volumineux qui restaient incomplets ont été reconstruits puis contrôlés contre le référentiel local :

- `Documentation/CDC/V1.md` — **133 838 octets**, blob Git `85cb904ccfd19dce1129771df39a4aa0d870b467` ;
- `Documentation/CDC/V3.md` — **22 414 octets**, blob Git `997b2418d328997e246a8083d66419526d14835c` ;
- `Documentation/Archives/Devlog.md` — **64 920 octets**, blob Git `10c09d3eb5e1e34488f19e6de13546ad935238b9`.

La consolidation principale a été enregistrée au commit `b614b40f2de5f6a31f3dbef6aa580f87d7e453eb`. L'historique de commits du bundle local n'a pas été réécrit sur GitHub — la synchronisation a conservé l'historique distant et transféré le contenu par nouveaux commits, sans `push --force`.

## Conventions et confidentialité

Le préfixe **CDC** est réservé aux besoins de développement. Les documents purement narratifs restent conceptuels. Les exports bruts de conversations, adresses personnelles, historiques de connexion, secrets et jetons ne doivent jamais être ajoutés au dépôt.

*WayRift — Any-Way Studio · index audité et synchronisation documentaire finalisée le 21 septembre 2026.*
