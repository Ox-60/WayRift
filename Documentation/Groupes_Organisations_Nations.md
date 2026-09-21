# Groupes, Organisations et Nations — référence de parcours

> **Mise en cohérence du 21 septembre 2026.** Cette page donne une vue d'ensemble ; les conditions détaillées des entités restent dans [FactionModule](CDC/V1.CDC_FactionModule.md) et [NationModule](CDC/V1.CDC_NationModule.md), accessibles depuis le [CDC V1](CDC/V1.md). L'[ancien document intégral](Archives/Snapshots/Groupes_Organisations_Nations_avant_audit.md) est conservé à l'identique pour l'historique, mais ses prix de Groupe (100 000¢), capacités Organisation (25) et Nation (100 de base), et autorisation de guerre à tous les niveaux sont **dépassés**.

## Deux couches de gameplay, trois types d'entités

| Entité | Membres maximum | Création et progression | Particularités |
|---|---:|---|---|
| **Groupe** | 15, plus adhérents selon règles d'accès | Création en jeu, gratuite S1, **35 000¢ S2+** | RP de proximité, territoire et hiérarchie libre |
| **Organisation simple** | 30 | Ticket staff, 10 membres actifs, activité établie, tous les claims du précédent palier acquis | Item exclusif, commerce B2B, événements GM |
| **Organisation avancée** | 50 | Ticket staff, 18 membres différents connectés par semaine, claims du palier précédent acquis | Capacité élargie ; même couche de gameplay |
| **Nation** | 75 places gratuites, achat de places supplémentaires jusqu'à **100 maximum** | Choix volontaire, ressources/oboles/ticket staff et avertissement sur changement de gameplay | Monde propre, politique, diplomatie, Puissance Nation et guerres KOTH |

Le Groupe et l'Organisation forment une même couche RP ; la Nation est une **transition facultative** vers la stratégie et le gameplay géopolitique, qui ne conserve pas automatiquement les scores Puissance/Alignement de la couche inférieure. Un joueur peut rejoindre au maximum deux factions au total mais **une seule Nation** ; la règle détaillée de résolution des transitions est dans NationModule. La hiérarchie libre (titres et permissions) existe **dès le Groupe**, non exclusivement au niveau Organisation avancée.

## Groupe : création et progression

Coût de création en saison 1 : gratuit ; **saison 2 et suivantes : 35 000¢**. Ce prix est confirmé, fondé sur un effort collectif de référence, pas une garantie de gain en trois jours. L'ancienne valeur 100 000¢ de cette page et 10 000¢ d'autres documents est obsolète. Les droits d'invitation, le statut en attente de validation, les délais et les remboursements sont ceux de FactionModule et Permissions ; les anciens intitulés de commandes `/groupe invite` ne remplacent pas automatiquement les commandes actuellement spécifiées.

**Territoire :** un seul type de claim OxyTowns, aucun retrait automatique de claims achetés pour perte de Puissance. Le système documenté le plus récent prévoit 12 claims gratuits et trois paliers achetables de 12 claims, jusqu'aux totaux 24/36/48 selon palier. **Contradiction non résolue :** un autre passage de FactionModule impose un maximum d'un claim par deux membres (exemple : 7 claims pour 15 membres), incompatible avec les paliers. Ne pas appliquer simultanément ces plafonds, ni déclarer une règle effacée sans arbitrage d'Ox. Claims adjacents et mécanisme de capture pendant conflit GM relèvent du CDC. Une zone d'affluence historiquement interdite au claim est pourtant requise comme claim pour poser une Quarry V3 : second arbitrage explicite, voir [points ouverts](Drafts/Points_Ouverts.md).

## Organisation : activités et commerce

Organisation simple : plafond 30 ; Organisation avancée : 50. Les **événements d'Organisation** sont élaborés par leur chef et les GM : tournoi, course, défi RP, chasse au trésor, etc. Les **guerres KOTH formelles sont réservées aux Nations**, même si une prise de claim peut figurer dans certains événements d'Organisation validés et orchestrés par GM.

**Item unique :** obtenu selon le processus ticket/staff du CDC. Production par Entreprise habilitée, vente B2B uniquement aux groupes, organisations et nations, prix constructeur de référence 75–125 % selon contrat ; revente B2C suivant les règles de marge de l'EcoModule et d'Entreprises. Les revenus du crafteur, du vendeur et de l'entité ont leur propre répartition : ne pas la recalculer depuis cette présentation. L'héritage du chef désigné lors d'un wipe et la hiérarchie sont documentés dans les [compléments V1](Specifications/V1_Complements_Validés.md).

## Nation : monde, capacité et identité propres

Le passage en Nation n'est **jamais obligatoire ni automatique** et n'exige pas de minimum spécifique de membres en dehors des conditions standard. Il est soumis au ticket staff, au paiement et aux ressources, ainsi qu'à une information explicite sur le changement de gameplay. La capacité est de 75 membres sans achat de places supplémentaires, extensible à 100 maximum ; le prix d'une place supplémentaire dépend de 10 % du revenu hebdomadaire selon NationModule.

| Monde de Nation | Prix fixe confirmé | Calibration indicative |
|---|---:|---|
| Plat | 1 590 000¢ | ~6 semaines pour référence collective |
| Généré (seed) | 1 990 000¢ | ~7,5 semaines |
| Importé | 2 650 000¢ | ~10 semaines |
| Custom / WorldPainter | 3 710 000¢ | ~14 semaines |

Les **anciens tarifs 250 000/350 000/550 000/850 000¢ ne sont plus les tarifs actuels**. Les durées supposent 50 membres dont 35 actifs, 10 heures de farm hebdomadaire par actif et 50 % du revenu épargné ; voir [calcul détaillé](Specifications/Economie/Modele_Economique.md). Une Nation reçoit une relique de fondation à sa création ; ses effets précis ne sont pas définis. La Puissance Nation est distincte de l'Alignement et de la Puissance Groupe/Organisation ; seules les Nations accèdent aux guerres KOTH. Propagande visuelle et Tribunal RP inter-nations validés, mais paramètres de coût et de sanction encore ouverts.

## Commerce, caisses et skins

Les Entreprises de production habilitées vendent en B2B, les entités acheteuses peuvent revendre aux individus suivant le CDC ; aucun accès à la production d'Entreprise n'est attribué automatiquement à un joueur solitaire. Caisses et skins existent selon catégorie (solo, Groupe, Organisation, Nation) et prérequis d'appartenance. **Les Rubies sont achetés en argent réel uniquement via Tebex** ; les Tokens et les achats de skins ont des règles différentes dans le CDC Tebex. Ne pas présumer que toutes les monnaies sont mutuellement convertibles.

## Références de validation

[CDC V1](CDC/V1.md) et ses modules historiques intégraux ; [spécification économique](Specifications/Economie/Modele_Economique.md) ; [spécification Réputation](Specifications/ReputationModule.md) ; [Gameplay Layers](CDC/V1.Gameplay_Layers.md) ; [registre des arbitrages](Drafts/Points_Ouverts.md) ; [audit de synchronisation](Archives/Audit_Synchronisation_2026-09-21.md). Cette page est un parcours explicatif, pas une source nouvelle de paramètres.

*WayRift — Any-Way Studio — référence générale corrigée le 21 septembre 2026.*
