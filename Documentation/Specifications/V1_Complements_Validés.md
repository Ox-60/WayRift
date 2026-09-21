# Compléments V1 — concepts validés retrouvés dans les échanges

**Statut :** reprise documentaire, 21 septembre 2026. Le détail des modules historiques demeure dans `Documentation/CDC/V1.CDC_*.md`. La présente page restitue uniquement les concepts absents de ces anciennes sources, en s'appuyant sur les échanges WayRift, le dossier de passation et le CDC V1 consolidé local. Elle ne transforme pas les paramètres ouverts en décisions.

## PlayerModule — Mariage

Validé explicitement par Ox : téléportation gratuite vers le conjoint une fois par jour, sans restriction horaire ; léger buff de proximité lorsque les deux sont dans le même monde ; possibilité de donner un peu de vie à son conjoint ; titre « Marié à [Nom RP] » ; héritage automatique si l'un des deux personnages wipe. Définir avant développement la commande, les permissions, le montant de vie transférable, les conditions de consentement et les cas de dissolution, qui ne sont pas spécifiés dans la source.

## PlayerModule — Prisonnier

Concept validé : bottes de ralentissement retirables uniquement avec une clé ; sac supprimant la vision au-delà de trois blocs ; cagoule ayant l'effet inverse sur l'identité (empêche l'inspection du porteur tout en lui laissant la vision normale). Préciser les durées, les permissions et les méthodes d'obtention avant développement : aucune valeur définitive n'a été fournie sur ces points.

## PlayerModule — Vol de coffre

L'utilisation d'un item consommable dédié est retenue pour ouvrir un coffre normalement inaccessible dans un claim ; le mécanisme décrit révèle aléatoirement 75 % du contenu, puis permet de prendre jusqu'à 25 % du contenu révélé. **Ces pourcentages et le malus par pile restent à calibrer** et ne doivent pas être présentés comme un équilibrage définitif. L'item est consommé après usage ; CoreProtect doit journaliser l'opération. Le malus de réputation s'applique **uniquement lorsque la réputation du propriétaire victime est strictement supérieure à 300**, indépendamment de celle du voleur. La dernière spécification mentionne −3 par pile prise, valeur elle-même signalée comme devant être calibrée.

## PlayerModule — Racket

Sur joueur Down : possibilité de prendre un emplacement d'inventaire ; variation de réputation −3 si la réputation de la victime dépasse strictement 300, sinon zéro. Via inspection d'un joueur debout : l'inspecteur doit tenir une longue-vue (spyglass), se placer derrière la cible à deux blocs maximum ; la cible doit avoir les mains vides. L'inspection révèle aléatoirement 75 % des emplacements sans les quantités et affiche l'inspection à la cible. Celle-ci peut accepter le prélèvement d'un emplacement ou refuser ; après refus l'inspecteur peut tenter de la mettre Down et utiliser la mécanique correspondante. La validité du seuil dépend **exclusivement de la victime**. Les taux de révélation ne doivent pas être recalibrés sans validation.

## FactionModule — Succession

Le chef peut désigner un héritier officiel, personne ou faction. Lors du wipe du chef, trésorerie et titres vont à cet héritier. Principe explicitement validé ; ordre exact de transfert, conflits entre héritiers et droits des co-responsables : à spécifier avant codage.

## NationModule — Relique de fondation

À la création, chaque Nation reçoit une **relique de fondation**. C'est la seule fonction validée de cet objet pour l'instant ; ne pas ajouter automatiquement le système plus vaste d'objets uniques volables avec historique consultable, qui était une proposition non confirmée. Forme de l'item, effets et affichage restent à définir.

## NationModule — Propagande & Influence

Ox a validé le 15 septembre 2026 : une Nation paie en oboles pour une campagne temporaire d'affiches dans la Capitale et de slogans répétés par des PNJ. Effet **visuel/RP seulement**, sans bonus mécanique direct. À développer : paiement par la Nation, interface pour saisir son slogan, affichage sur panneaux/affiches et dialogue de PNJ configurables. **Restent ouverts :** coût de campagne, durée, quota de campagnes simultanées, validation préalable éventuelle des slogans par un GM. Aucune valeur ne doit être inventée pour ces paramètres.

## ReputationModule — Toxicité

Un score **caché** de toxicité, séparé de la réputation individuelle visible (0–1200), a été retenu dans le récapitulatif historique ; la nature exacte des restrictions, malus et modalités de calcul n'est pas encore spécifiée. Ne pas en déduire un seuil automatique de ban ou une sanction arbitraire.

## PlayerModule / Permissions — Succès (Achievements)

Trois catégories documentées : **Communs**, **Légendaires** (annoncés au serveur), **Secrets** (condition masquée). Interface `/success`. Les anciens chiffres de contribution à un score « Influence » n'ont pas été revalidés après la refonte des scores de faction : ne pas les réutiliser.

## Liens avec les autres systèmes

- [V1 — module Player](../CDC/V1.CDC_PlayerModule.md) et [Faction](../CDC/V1.CDC_FactionModule.md) : coder les comportements dans les modules dédiés, sans faire dépendre les nouveaux systèmes d'une ancienne version de la réputation ou des claims.
- [Spécification Réputation](ReputationModule.md) : seuils et sanctions canoniques ; éviter de dupliquer le calcul.
- [V2 — métiers](../CDC/V2.md) : l'Herboriste dispose d'items additionnels, dont la lame empoisonnée ; conserver cette section dans le CDC métiers et ne pas en inventer le craft.
- [Idées GM](../Idees_Events_GM.md) : Tribunal RP validé, principalement orchestré par le GM ; les effets automatiques éventuels nécessitent un cahier de développement une fois précisés.
- [V3 — Quarry](../CDC/V3.CDC_QuarryModule.md) : scan/pureté avant pose et durabilité après pose coexistent ; annexe à mettre en regard du module V3 consolidé.

## Validation

Ces ajouts représentent une récupération de décisions historiques, **pas une annonce que toutes les interfaces, commandes, paramètres et critères techniques sont achevés**. Les points sans valeur arrêtée restent ouverts dans le [registre des arbitrages](../Drafts/Points_Ouverts.md).
