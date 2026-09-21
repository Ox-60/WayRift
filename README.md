# ⚑ WayRift — Documentation

> Serveur Minecraft **RP Multivers** · Paper 1.21 · Java · Any-Way Studio

**WayRift est distinct de Waystone**, le hub d'événements Minecraft. Le dépôt documente les décisions d'Ox, leurs sources et les questions non tranchées : une proposition de l'IA, même reprise dans un ancien récapitulatif, n'est pas validée sans décision vérifiable. Format Markdown pour la documentation ; unique classeur Excel historique `V3.Metiers_Reputation_VIP.xlsx`, géré par Ox, conservé inchangé.

## Point d'entrée

| Document | Utilité |
|---|---|
| [Récapitulatif corrigé du projet](Documentation/Recap_Projet.md) | Vision globale, économie, RP, entités et versions |
| [Présentation générale](Documentation/Presentation.md) · [Texte joueur](Documentation/Presentation_Joueur.md) | Concept et communication |
| [Roadmap complète V1–V7](Documentation/Roadmaps/Roadmap_Complete.md) · [Roadmap V1](Documentation/Roadmaps/Roadmap_V1.md) | Versions, dépendances et périmètres non finalisés |
| [Journal historique](Documentation/Archives/Devlog.md) · [Continuation du 21 septembre](Documentation/Archives/Devlog_2026-09-21.md) | Décisions passées, corrections, transferts GitHub |
| [Points ouverts](Documentation/Drafts/Points_Ouverts.md) | Arbitrages réellement non décidés, y compris contradictions techniques |
| [Audit de synchronisation du 21 septembre](Documentation/Archives/Audit_Synchronisation_2026-09-21.md) | État vérifié du dépôt et limites d'équivalence avec le bundle local |

## CDC de version et état réel de migration

**Cible : un CDC par version.** La migration reste **conservatoire** : les sources détaillées originales demeurent sur GitHub jusqu'à reprise complète et vérification d'équivalence. Un index donnant accès à tous les détails ne constitue pas une transcription identique. Aucune suppression massive destinée à faire paraître la migration terminée.

| Version | CDC et disponibilité |
|---|---|
| **V1 — Construction** | [Index V1](Documentation/CDC/V1.md), liens vers **13 modules historiques intégraux**, corrections validées ; le V1 local de 133 075 octets n'est pas encore répliqué à l'identique. |
| **V2 — Rébellion** | [CDC V2](Documentation/CDC/V2.md), métiers et options d'expertise clairement indiquées « en discussion » ; [source initiale](Documentation/CDC/V2.CDC_MetiersModule.md) conservée. |
| **V3 — Suprématie** | [CDC V3](Documentation/CDC/V3.md), Housing, Quarry scan/pureté **et** durabilité, Bas-Fonds ; trois [modules historiques](Documentation/CDC/V3.CDC_QuarryModule.md) toujours présents. La consolidation n'est pas un duplicata octet pour octet du V3 local. |
| **V4 — Conquête** | [CDC V4](Documentation/CDC/V4.md) : périmètre provisoire, pas prêt au développement intégral. |
| **V5 — Corruption & Faille** | [CDC V5 requalifié](Documentation/CDC/V5.md), Recherche/Boutique/Artefacts des Nations en conception différée ; [brouillon exploratoire intégral](Documentation/Archives/Snapshots/V5_avant_requalification.md) conservé. |
| **V6 — Spécialité & Exploitation** | [CDC V6](Documentation/CDC/V6.md) : plantations et métiers, périmètre provisoire ; Quarries en V3. |
| **V7 — Génération & Génétique** | [CDC V7](Documentation/CDC/V7.md) : génétique et races possibles, périmètre provisoire. |

## Références fonctionnelles et transversales

| Source | Sujet et statut |
|---|---|
| [Spécification Réputation](Documentation/Specifications/ReputationModule.md) | 0–1 200, neutre 500, HDV dès 200, sanctions, règles de guerre et tests ; scores collectifs distincts. |
| [Modèle économique](Documentation/Specifications/Economie/Modele_Economique.md) | Prix validés, tarifs Housing, farm et formules avec hypothèses de simulation identifiées. |
| [Index des paramètres](Documentation/Specifications/Parametres.md) | Valeurs partagées, tailles d'entités, claims non réconciliés et version des Quarries. |
| [Compléments historiques V1 et niveau de validation](Documentation/Specifications/V1_Complements_Validés.md) | Mariage, prisonnier, vol/racket, succession, relique, propagande ; **toxicité et détails des succès non confirmés explicitement**. |
| [Idées et événements GM](Documentation/Idees_Events_GM.md) | Tribunal RP et Propagande confirmés ; paramètres ouverts. |
| [Gameplay Layers](Documentation/CDC/V1.Gameplay_Layers.md) | Groupe/Organisation ≠ Nation, document conceptuel et non CDC technique. |
| [Règle générale d'annulation](Documentation/CDC/V1.Regle_Annulation_Generale.md) | Principe transverse d'annulation d'action interrompue. |

**Ordre de lecture :** README → récapitulatif → CDC de version → sources historiques et spécifications thématiques → paramètres → Devlog → points ouverts. En cas de conflit entre une ancienne valeur et une décision récente vérifiée, documenter la nouvelle valeur sans supprimer l'ancienne preuve. La présence d'une valeur dans un tableau exploratoire ne suffit pas à la rendre canonique.

## Univers, équipe, histoire et archives

- [Lore V1–V7](Documentation/Lore/Lore.md) · [Groupes/Organisations/Nations](Documentation/Groupes_Organisations_Nations.md) · [Parcours joueur](Documentation/Perspectives_Joueur.md).
- [Organigramme historique de l'équipe](Documentation/Equipe/Equipe.md), **effectifs actuels à reconfirmer** ; [Archives techniques annotées](Documentation/Archives/Archives_Techniques.md).
- [Versions originales sauvegardées](Documentation/Archives/Snapshots/) : ancien récapitulatif, Devlog, archives techniques, document d'entités, présentation et brouillon V5 — contenu initial préservé par objets Git exacts.
- [Classeur Métiers/Réputation/VIP](Documentation/V3.Metiers_Reputation_VIP.xlsx) : conservé sans modification.

## Conventions et confidentialité

Le préfixe **CDC** est réservé aux besoins de développement. Les documents purement narratifs restent des documents conceptuels. Les anciens fichiers par module ne seront supprimés qu'après contrôle de reprise des fonctionnalités, paramètres, commandes, permissions et liens. Les exports bruts de conversations, adresses personnelles, historiques de connexion et jetons ne doivent pas être ajoutés à ce dépôt public.

*WayRift — Any-Way Studio · index audité le 21 septembre 2026.*
