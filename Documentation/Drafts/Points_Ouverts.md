# Registre des points ouverts — 21 septembre 2026

> Les décisions déjà validées ne sont pas des questions ouvertes. Chaque élément ci-dessous attend encore un arbitrage d'Ox ou une vérification technique. **Aucune hypothèse de simulation, proposition d'IA ou absence de correction ne constitue à elle seule une validation.**

## Réputation et guerre

- **REP-OPEN-01 — Compteurs :** préciser instants de réinitialisation jour/semaine, fuseau horaire et ordre de cumul des plafonds et votes. Ne pas changer les seuils déjà validés.
- **REP-OPEN-02 — Score collectif de défaite :** la faction perdante reçoit −10 sur l'indicateur collectif pertinent et ses joueurs sont déplacés de 10 vers 500 ; préciser le champ technique exact dans le système de Puissance Nation et ses événements. **Ne pas confondre** réputation individuelle, alignement Groupe/Organisation et Puissance Nation ; KOTH seulement Nations.
- **REP-OPEN-03 — Sanctions et Réputation :** « toxicité » désigne ici le traitement des sanctions via la lecture des logs de modération par Réputation ; schéma, effets, seuils et version exacte du raccordement V2/V3 restent à décider. Aucun second score de toxicité n'est validé ; l'ancien concept de « toxicité cachée » ne devient pas une exigence.

## Territoire et Quarries

- **CLAIM-OPEN-01 — Zone d'affluence / Quarry :** certaines descriptions déclarent la zone d'affluence non claimable alors que la pose d'une Quarry exige un claim valide à l'intérieur de cette zone. Arbitrage requis ; aucune exception automatique ne doit être inventée.
- **QUARRY-OPEN-01 — Paramètres techniques :** niveau Mécanicien, prix/type d'item de scan, capture des machines staff, articulation pureté/coût entrant et combustible/sortant, limites de modules ×3 et interaction avec le point de claim ci-dessus. **Scan/pureté ET durabilité/dégradation coexistent**, confirmé par Ox.

## Joueur et économie

- **PLAYER-OPEN-01 — Vol de coffre :** 75 % du contenu révélé, puis au plus 25 % de cette part prélevable, et malus par pile sont des valeurs documentées à calibrer. Le seuil réputation est en revanche confirmé : malus seulement si la **victime >300**, indépendamment de l'auteur.
- **PLAYER-OPEN-02 — Mariage / Prisonnier / Succession :** commandes, consentement, durées, quantité de vie transférable et conflits d'héritage restent à spécifier.
- **PLAYER-OPEN-03 — Achievements :** le principe d'achievements comme source possible de progression du compte est évoqué directement ; les catégories « Communs/Légendaires/Secrets » et `/success` n'ont pas d'approbation explicite retrouvée et restent à confirmer.
- **ECO-OPEN-01 — Calibration réelle :** mesurer en jeu les taux de spawn, revenus horaires et effets du marché ; préciser arrondis/bornes. Les prix déjà validés ne doivent pas être modifiés automatiquement par une simulation.
- **ECO-OPEN-02 — HDV :** trancher Steam Market custom versus AuctionHouse. Le remplacement intégral du système reste **en discussion / non tranché**.
- **ECO-OPEN-03 — Pierre de voyage :** préciser sa relation exacte avec les quatre types de portails. La téléportation directe historique est abandonnée, mais les autres usages ne sont pas finalisés.

## Versions futures et Recherche Nation

- **V3+-OPEN-01 :** déterminer le calendrier d'activité des Entreprises et de leur production selon saisons/versions.
- **V5+-OPEN-01 :** Recherche/Boutique/Artefacts de Nation : version d'activation, crédits, catégories, coûts, effets, probabilités d'artefacts et droits restent à finaliser. Le [CDC V5](../CDC/V5.md) les conserve comme conception différée et le [brouillon exploratoire](../Archives/Snapshots/V5_avant_requalification.md) reste archivé.
- **V5+-OPEN-02 — Conflits historiques :** ancien bonus « +5 % claims au-delà de la Puissance » incompatible avec les claims achetés ; branches d'identité basées sur l'Alignement alors que les Nations en sortent ; contournement du Bas-Fonds et téléportation instantanée incompatibles sans nouvel arbitrage ; artefact anciennement destiné à Organisation dans une fonctionnalité Nations-only. Aucune réécriture implicite.

## Événements RP — concepts confirmés, paramètres ouverts

- **TRIBUNAL-OPEN-01 :** Tribunal RP **validé le 15 septembre 2026** ; définir dépôt de plainte, représentation, éventuelle automatisation, montants et durées. Le GM reste juge/arbitre du dispositif décrit.
- **PROPAGANDE-OPEN-01 :** Propagande **validée le 15 septembre 2026** ; campagne Nation payée en oboles, affiches et slogans PNJ, effet visuel/RP seulement. Coût, durée, quota et validation GM éventuelle restent à préciser.

## Organisation documentaire encore améliorable

- **DOC-OPEN-01 — Architecture/GameDesign :** une séparation physique supplémentaire des sections Architecture et GameDesign peut encore être réalisée si elle apporte une vraie valeur, mais elle ne doit casser aucun lien ni dupliquer les règles. Le préfixe CDC reste réservé aux travaux nécessitant du développement.

## Résolu pendant la synchronisation du 21 septembre 2026

- **Claims :** Ox a tranché **24 / 36 / 48** pour Groupe / Organisation simple / Organisation avancée. L'ancien ratio « 1 claim pour 2 membres » est obsolète.
- **Coût Groupe :** S1 gratuit, **35 000¢ à partir de S2** ; les reliquats `10 000` ont été corrigés dans le CDC V1.
- **Migration CDC :** `V1.md` à `V7.md` constituent désormais les CDC canoniques ; les anciens CDC éclatés ont été intégrés et retirés du dossier canonique.
- **Intégrité V1/V3/Devlog :** les versions complètes ont été transférées et vérifiées par blob Git contre le référentiel local : V1 `85cb904c…`, V3 `997b2418…`, Devlog `10c09d3e…`.
- **Historique Git :** le contenu a été synchronisé par nouveaux commits sans `push --force`. L'historique du bundle et l'historique GitHub ne sont pas identiques, mais cela n'est plus un écart documentaire à résoudre.
- **Confidentialité :** les exports bruts Claude, informations d'identité/connexion et secrets n'ont pas été publiés.


## Arbitrages de périmètre du 23 septembre — encore ouverts

- **SCOPE-OPEN-01 — Commercial V3/V4 :** définir chacune des facilités pour les activités RP d’Organisations, puis les automatisations de contrats, production, items, prix, commandes et journaux spécifiques. Ne pas confondre « entreprise » et entité/organisation.
- **SCOPE-OPEN-02 — Banque V1 :** coffre = banque collective unique, espace de base limité ; version post-V1 des agrandissements, capacités, paliers, ressources, tarifs et permissions détaillées à décider.
- **SCOPE-OPEN-03 — Réputation :** détail du noyau V2, extension V3 et tri des commandes : consultation de modération V1, consultation ordinaire/admin V2, classement Réputation V3, votes Groupes V3 ; spécifier lecture des logs de modération, effets de sanctions et activation des indicateurs visuels Infâme/Légendaire sans créer de score de toxicité.
- **SCOPE-OPEN-04 — Nations :** création officielle et commerce Nation ↔ Organisation V6, mais socle (droits, permissions, mondes, capacité, relique, guerres) non attribué par défaut ; Puissance, propagande, émissaires et objectifs collectifs d’artefacts V7.
- **SCOPE-OPEN-05 — VIP :** avantages hors Housing laissés à leur répartition provisoire ; **Housing intégral V4**.

> Référence : [décisions directement exprimées](../Specifications/Decisions_Versions_2026-09-23.md). Les anciennes sections ci-dessus restent utiles uniquement pour les autres points non résolus et doivent être lues à cette lumière.

- **SCOPE-OPEN-06 — Alignement :** le calcul Groupe/Organisation utilise la réputation individuelle, absente en V1. Version exacte d’activation V2 ou V3 et conditions d’affichage à préciser ; [calcul source](Alignement_Groupe_historique_a_ventiler.md).
- **SCOPE-OPEN-07 — HDV :** seuil de réputation 200 historique et restrictions associés ne peuvent devenir actifs qu’avec le module Réputation V2/V3 ; décider de la version d’activation et de la politique V1.
