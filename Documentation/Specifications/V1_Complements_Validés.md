# Compléments V1 — décisions confirmées et concepts historiques à confirmer

**Audit documentaire du 21 septembre 2026.** Le nom historique de ce fichier est conservé pour préserver les liens, mais **tout ce qu'il contient n'a pas le même niveau de validation**. Un élément confirmé directement par Ox est marqué *confirmé* ; un élément présent seulement dans un récapitulatif de l'IA ou déduit de l'absence de correction est marqué *à confirmer*. Les anciens documents par module ont désormais été intégrés dans le [CDC V1 consolidé](../CDC/V1.md) ; leurs révisions antérieures restent récupérables via l'historique Git et les archives du dépôt. Les conversations brutes transmises ne sont pas publiées pour raisons de confidentialité.

## PlayerModule — Mariage — confirmé dans la reprise historique

Téléportation gratuite vers le conjoint une fois par jour, sans restriction horaire ; léger buff de proximité lorsque les deux sont dans le même monde ; possibilité de donner un peu de vie à son conjoint ; titre « Marié à [Nom RP] » ; héritage automatique si l'un des deux personnages wipe. **À spécifier avant développement :** commande, permissions, quantité de vie transférable, consentement, modalités de dissolution. Ces détails ne sont pas fournis comme décisions dans la source.

## PlayerModule — Prisonnier — confirmé dans la reprise historique

Bottes de ralentissement retirables uniquement avec une clé ; sac qui supprime la vision au-delà de trois blocs ; cagoule qui empêche l'inspection de l'identité du porteur mais lui laisse la vision normale. **À définir :** durées, permissions, méthodes d'obtention et objets de craft. Aucune valeur n'est ajoutée arbitrairement.

## PlayerModule — Vol de coffre — mécanisme documenté, équilibrage ouvert

Un item consommable ouvre un coffre normalement inaccessible dans un claim ; la variante décrite révèle aléatoirement 75 % du contenu et autorise la prise d'au plus 25 % de la part révélée. **Ces taux et le malus par pile restent à calibrer :** ce sont des valeurs de la conception, pas un équilibrage définitif. Item consommé après usage, journalisation CoreProtect à prévoir. Le seuil de malus réputation est, lui, **validé** : propriétaire victime strictement >300 ; réputation du voleur indifférente. Malus de référence indiqué : −3 par pile, sous réserve de calibration.

## PlayerModule — Racket — mécanisme documenté et correction de seuil validée

Sur victime Down, prélèvement possible d'un emplacement d'inventaire, malus −3 si victime >300. Inspection d'une victime debout : spyglass tenue par l'inspecteur, derrière la cible à deux blocs maximum, mains de la cible vides, révélation de 75 % des emplacements aléatoires sans quantités, notification à la cible. Celle-ci peut autoriser la prise d'un emplacement ou refuser ; l'inspecteur peut ensuite tenter de la mettre Down. **Le seuil réputation dépend seulement de la victime**, jamais de l'auteur. Les pourcentages de révélation sont documentés ; tout recalibrage doit être validé.

## FactionModule — Succession — confirmé explicitement

Le chef désigne un héritier officiel, joueur ou faction. Lors du wipe du chef, trésorerie et titres lui sont transmis. Ordre des transferts, conflits entre héritiers et droits de co-responsables : paramètres encore absents, ne pas les inventer.

## NationModule — Relique de fondation — confirmé explicitement

Chaque Nation reçoit une **relique de fondation à sa création**. Ox a approuvé directement cette idée ; cela **ne valide pas** le système étendu d'objets uniques volables avec historique de possession, qui reste une suggestion. Forme, effets et affichage précis de la relique restent à concevoir.

## NationModule — Propagande et Influence — confirmé explicitement le 15 septembre 2026

Une Nation paie en oboles pour une campagne temporaire d'affiches en Capitale et de slogans répétés par des PNJ, sans bonus mécanique direct : effet **visuel et RP**. À développer : paiement, interface de saisie, affichage physique et dialogues configurables. **Ouverts :** coût, durée, nombre de campagnes simultanées, validation préalable des slogans. Ne pas leur attribuer de valeurs sans décision.

## ReputationModule — Toxicité — statut conceptuel à confirmer

Un score **caché** et distinct de la réputation individuelle visible apparaît dans un récapitulatif historique et dans le CDC consolidé local. **La revue ciblée des messages directs d'Ox dans l'export WayRift n'a pas retrouvé d'approbation explicite de ce score.** L'ancienne mention « validé par absence de correction » est une inférence et ne suffit pas à en faire une exigence approuvée. Le concept est **conservé, non supprimé**, avec statut *à confirmer* ; calcul, sanctions, restrictions et seuils sont entièrement ouverts. Ne pas coder un ban automatique ou modifier la réputation à partir de ce brouillon.

## PlayerModule / Permissions — Succès (Achievements) — principe évoqué, détails non validés

Ox évoque explicitement les **achievements** le 12 juin 2026 comme l'une des sources pouvant faire monter le niveau de compte, à côté des quêtes et des donjons. Le récapitulatif technique décrit trois catégories **Communs, Légendaires (annoncés au serveur) et Secrets (condition cachée)**, ainsi qu'une interface `/success`. **L'approbation directe de ces trois catégories et de la commande n'a pas été retrouvée dans les messages d'Ox** : les conserver comme spécification proposée, *pas comme paramètres déjà validés*. Les anciens chiffres de contribution à un score « Influence » ne sont pas réutilisables après refonte des scores de faction.

## Liens vers les systèmes propriétaires

- [CDC V1 consolidé](../CDC/V1.md) : source canonique des comportements PlayerModule, FactionModule, NationModule, Permissions, Tebex et autres modules V1. Les anciens fichiers séparés ont été intégrés puis retirés du dossier canonique le 21 septembre 2026.
- [Réputation canonique](ReputationModule.md) : échelle, conditions et sanctions ; un score caché non confirmé ne modifie jamais ces règles.
- [Métiers V2](../CDC/V2.md) : Herboriste et item additionnel de lame empoisonnée mentionnés ; craft non confirmé.
- [Idées GM](../Idees_Events_GM.md) : Tribunal RP directement validé, principalement dirigé par le GM ; automatisation seulement si une spécification de développement le prévoit.
- [Quarries V3](../CDC/V3.md#quarrymodule) : scan/pureté et durabilité coexistent, confirmé directement.

**Règle de clôture :** les concepts historiques sont préservés, mais la disponibilité d'un texte, son absence de correction et la mention « confirmé » écrite par une IA ne remplacent pas une décision explicite du porteur de projet. Voir le [registre des points ouverts](../Drafts/Points_Ouverts.md).
