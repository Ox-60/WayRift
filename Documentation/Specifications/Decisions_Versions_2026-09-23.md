# Décisions de répartition des versions — 23 septembre 2026

> Registre de décisions exprimées directement par Ox au cours de la revue de périmètre. Il prévaut sur les intitulés et anciennes prévisions contradictoires, sans transformer les idées non précisées en exigences de développement. Une saison n'est pas assimilée automatiquement à une version. Les snapshots et le Devlog restent les sources historiques.

## Livraisons et périmètre confirmés

| Version | Exigences et frontière |
|---|---|
| **V1** | Fonctionnement fondamental des Groupes et Organisations : création/évolution, rôles, permissions, banque/coffre de faction, commerce général, journaux, succession et dispositif prisonnier. Taxes et impôts actifs, en conservant les données utilisables ultérieurement par la réputation. Les outils de **consultation destinés à la modération** sont V1. Pas de Nation officielle prise en charge par plugin. |
| **V2** | Métiers et progression par la pratique ; noyau minimal de réputation, à préciser. Consultation ordinaire et commandes administratives de réputation selon la décision initiale, **sauf la consultation destinée à la modération qui appartient à V1**. Le champ précis des commandes V2/V3 est à ventiler par fonction. |
| **V3** | Extension du système de réputation et classement de réputation ; votes attachés aux Groupes (pas au classement de réputation) ; mariage, tokens/prestige, Rubies/casino, simulations économiques et nouveautés VIP actuellement affectées à cette version à titre **provisoire**. Les activités RP exercées via les Organisations pourront recevoir des facilités techniques en V3, dont le contenu reste à répartir fonction par fonction entre V3 et V4. |
| **V4** | Housing **intégral**, y compris les fonctions réservées aux VIP. Outillage avancé de production/vente des Organisations, items uniques, contrats spécialisés, automatisation et prix commerciaux précédemment affectés à V4 : affectation détaillée V3/V4 **non tranchée fonction par fonction** ; ne pas décréter une activation globale. |
| **V5** | Failles, portails de donjons, donjons et artefacts que **tous les joueurs peuvent obtenir et posséder personnellement**. La production des artefacts est liée aux donjons. Aucun objectif collectif Nation actif en V5. |
| **V6** | Première création **officielle** et prise en charge plugin des Nations ; commerce Nation ↔ Organisation actif avec elles. Aucun système Nation officiel implémenté avant V6, y compris si des exceptions RP existent. Définir le socle technique V6 à partir des seules fonctions attestées. |
| **V7** | Puissance Nation compétitive et classement illimité, propagande des Nations, rôle Émissaire et objectifs collectifs Nations associés aux artefacts personnels découverts en V5. |

## Règles de conception transversales explicites

- **La banque et le coffre de faction sont une seule fonctionnalité**, pas deux modules : coffre physique ouvrant une interface de stockage collectif accessible aux seuls joueurs autorisés ; capacité limitée, extensions par apport de ressources **après V1**, sans version ni coûts décidés. Le coffre de base est V1.
- Les **Entreprises ne sont pas un type d'entité ni des « types » prédéfinis** : ce sont des activités que les joueurs qualifient eux-mêmes d'entreprises au sein d'une Organisation. Le fonctionnement des Groupes et Organisations (rôles, permissions, commerce, journaux, banque) est V1. Des activités peuvent exister purement en RP avant l'outillage qui les facilite en V3 ; chaque facilité et automatisation V3/V4 doit être décidée séparément.
- **Réputation** : V2 noyau minimal puis extension V3 ; les données des taxes/impôts sont enregistrées dès V1. Les consultations de modération sont V1 ; les consultations ordinaires et commandes admin ont été initialement placées en V2 ; le classement relève de la réputation et les votes des Groupes, à traiter comme fonctions distinctes. Ne pas supposer une liste de commandes définitive.
- **Toxicité** : désigne une problématique de sanctions et non un deuxième score validé. Le plugin Réputation doit pouvoir consulter les logs de modération. Aucun score caché, algorithme, barème, seuil ni sanction supplémentaire n'est autorisé par cette seule précision ; version exacte du raccordement à définir à l'intérieur du périmètre V2/V3, sans déplacer les outils de consultation de modération V1.
- Les **VIP** sont déployés progressivement : répartition actuelle conservée provisoirement, sauf Housing intégral V4.
- Les **artefacts** sont acquis individuellement via les donjons V5, puis prennent un rôle dans les objectifs collectifs des Nations V7. Les anciennes propositions de recherche/boutique Nation ne sont pas validées pour V5.

## Questions explicitement ouvertes — ne pas inventer

1. **V3 ou V4, fonctionnalité par fonctionnalité** : périmètre précis des facilités RP/commerciales, contrats, items, production, automatisation, commandes et journaux spécifiques, sans dupliquer les journaux d'Organisation V1.
2. **Banque** : version des agrandissements post-V1, capacité initiale, paliers, ressources/coûts exacts et matrice détaillée des droits.
3. **Réputation** : fonctions du noyau minimal V2 ; quelles commandes de consultation concernent le staff en V1, les joueurs en V2, ou l'extension V3 ; définition technique de l'accès aux logs de modération par Réputation. Les votes sont ceux des Groupes et le classement celui de la réputation.
4. **Nations V6** : détailler uniquement leur socle attesté (création officielle et commerce avec les Organisations) ; règles, permissions et fonctions supplémentaires à concevoir, sans les recopier d'un ancien CDC V1.
5. **VIP** : confirmer ultérieurement la distribution provisoire des avantages non-Housing.
6. **Conception** : paramètres des donjons et artefacts, des fonctionnalités Nations V7, et autres points historiques demeurant dans `Drafts/Points_Ouverts.md`.

Toute section de CDC dont la version, le statut ou le contenu contredit ce registre doit être requalifiée et conservée dans un brouillon ou une archive si nécessaire, **pas effacée sans traçabilité**.
