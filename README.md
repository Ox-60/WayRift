# ⚑ WayRift — Documentation

> Serveur Minecraft **RP Multivers** · Paper 1.21 · Java · Any-Way Studio

**Projet distinct de Waystone**, le hub Minecraft d'événements. GitHub est la source de vérité documentaire ; les décisions du porteur de projet prévalent sur les anciennes propositions non approuvées. Documents en Markdown ; unique exception historique : le classeur Excel `V3.Metiers_Reputation_VIP.xlsx`, géré par Ox et non modifié lors de cet audit.

## Commencer ici

| Document | Utilité |
|---|---|
| [Récapitulatif du projet](Documentation/Recap_Projet.md) | Vue d'ensemble corrigée, sans supprimer l'ancien récapitulatif |
| [Présentation](Documentation/Presentation.md) · [Présentation joueur](Documentation/Presentation_Joueur.md) | Concept et communication |
| [Roadmap V1–V7](Documentation/Roadmaps/Roadmap_Complete.md) · [Roadmap V1](Documentation/Roadmaps/Roadmap_V1.md) | Versions et livraison |
| [Journal historique](Documentation/Archives/Devlog.md) · [Continuation du 21 septembre](Documentation/Archives/Devlog_2026-09-21.md) | Historique daté et entrée de reprise ; ancienne version intacte |
| [Registre des points ouverts](Documentation/Drafts/Points_Ouverts.md) | Hypothèses et arbitrages non décidés |
| [Audit de synchronisation 2026-09-21](Documentation/Archives/Audit_Synchronisation_2026-09-21.md) | Traçabilité des fichiers présents et des limites de reprise |

## CDC par version

La réorganisation cible **un CDC par version**, avec une section par module. **Migration conservatoire :** les fichiers de modules historiques restent accessibles tant que leur intégralité n'a pas été reproduite et vérifiée dans le document consolidé. Ne pas effacer les anciens modules au seul motif que `V1.md` ou `V3.md` existe. Ne pas interpréter une page d'index comme une fusion intégrale.

| Version | CDC et état |
|---|---|
| **V1 — Construction** | [V1.md](Documentation/CDC/V1.md) : entrée de version, liens vers les **13 modules historiques intégraux**, précisions validées et ordre de lecture. La reproduction du CDC local complet reste à vérifier. |
| **V2 — Rébellion** | [V2.md](Documentation/CDC/V2.md) : métiers, avec propositions identifiées comme telles ; [source historique](Documentation/CDC/V2.CDC_MetiersModule.md) préservée. |
| **V3 — Suprématie** | [V3.md](Documentation/CDC/V3.md) : Housing, Quarries avec scan/pureté **et** durabilité, Bas-Fonds ; sources historiques préservées. |
| **V4 — Conquête** | [V4.md](Documentation/CDC/V4.md) : périmètre provisoire, à détailler. |
| **V5 — Corruption & Faille** | [V5.md](Documentation/CDC/V5.md) : recherche/boutique/artefacts de Nation ; [source historique](Documentation/CDC/V5.CDC_Recherche_Faction.md) conservée. |
| **V6 — Spécialité & Exploitation** | [V6.md](Documentation/CDC/V6.md) : périmètre provisoire. |
| **V7 — Génération & Génétique** | [V7.md](Documentation/CDC/V7.md) : périmètre provisoire. |

### Sources de vérité thématiques

| Référence | Contenu |
|---|---|
| [Réputation](Documentation/Specifications/ReputationModule.md) | Échelle 0–1200, neutre 500, HDV 200, sanctions et tests ; distincte de la Puissance de faction et de la Puissance Nation. |
| [Économie](Documentation/Specifications/Economie/Modele_Economique.md) | Farm, hypothèses, tarifs, achat et location des parcelles. |
| [Paramètres partagés](Documentation/Specifications/Parametres.md) | Index canonique des valeurs croisées. |
| [Compléments V1 validés](Documentation/Specifications/V1_Complements_Validés.md) | Mariage, prisonnier, racket/vol, héritage, relique, propagande, toxicité, succès. |
| [Idées et événements GM](Documentation/Idees_Events_GM.md) | Monde instable, événements et Tribunal RP. |
| [Gameplay Layers](Documentation/CDC/V1.Gameplay_Layers.md) | Séparation Groupe/Organisation et Nation (document conceptuel, pas CDC). |
| [Règle générale d'annulation](Documentation/CDC/V1.Regle_Annulation_Generale.md) | Action interrompue = annulée dans le cas général. |

**Règle de lecture :** lorsque des documents historiques présentent une autre valeur, suivre la décision validée la plus récente et la spécification thématique correspondante, puis consigner l'écart dans l'audit. Une hypothèse économique, une proposition de l'IA ou une fonctionnalité future ne doit pas devenir automatiquement une règle active.

## Autres ressources

- [Lore et arc narratif](Documentation/Lore/Lore.md) ; [Groupes, Organisations et Nations](Documentation/Groupes_Organisations_Nations.md) ; [Parcours joueur](Documentation/Perspectives_Joueur.md).
- [Équipe](Documentation/Equipe/Equipe.md) ; [Archives techniques](Documentation/Archives/Archives_Techniques.md).
- [Photographies intégrales avant l'audit](Documentation/Archives/Snapshots/) : ancien récapitulatif, ancien Devlog et anciennes archives techniques ; conservés sans changement de contenu.
- [Tableau métiers, réputation et VIP](Documentation/V3.Metiers_Reputation_VIP.xlsx) — conservé inchangé.

## Conventions et confidentialité

**CDC** désigne exclusivement une exigence nécessitant du développement. L'architecture technique et les éléments conceptuels ont des statuts explicites ; le journal conserve l'historique au lieu d'être réécrit. La documentation publique du dépôt ne doit pas recevoir les exports bruts de conversations, adresses personnelles, historiques de connexion, mots de passe ni jetons d'accès.

*WayRift — Any-Way Studio · navigation et migration conservatoire du 21 septembre 2026.*
