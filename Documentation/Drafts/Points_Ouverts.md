# Registre des points ouverts — 21 septembre 2026

> Les décisions déjà validées ne sont pas des questions ouvertes. Chaque élément attend un arbitrage d'Ox ou une vérification technique. **Aucune hypothèse de simulation, proposition d'IA ou absence de correction ne constitue à elle seule une validation.** Consulter l'[audit de synchronisation](../Archives/Audit_Synchronisation_2026-09-21.md).

## Réputation et guerre

- **REP-OPEN-01 — Compteurs :** préciser instants de réinitialisation jour/semaine, fuseau horaire et ordre de cumul des plafonds et votes. Ne pas changer les seuils déjà validés.
- **REP-OPEN-02 — Score de guerre collectif :** défaite : −10 sur l'indicateur pertinent de la faction perdante, joueurs concernés déplacés de 10 vers 500 ; préciser le champ exact dans Puissance Nation et ses événements. **Ne pas confondre** réputation individuelle, alignement Groupe/Organisation et Puissance Nation ; KOTH seulement Nations.
- **REP-OPEN-03 — Frontière 500 :** la règle documentée maintient 500 inchangé ; tout autre effet collectif indépendant requiert une définition explicite.
- **REP-OPEN-04 — Toxicité cachée :** mentionnée dans un récapitulatif et dans un ancien CDC, mais aucune approbation directe retrouvée dans les messages d'Ox analysés. **Statut : concept conservé, pas exigence validée.** Il faut une décision sur son existence, calcul, visibilité et éventuelles conséquences avant développement.

## Entités et territoire

- **CLAIM-OPEN-01 :** ancien plafond d'un claim pour deux membres incompatible avec 12 gratuits + trois paliers de 12, soit 24/36/48 selon palier ; arbitrage requis. Claims achetés non retirés du seul fait de la Puissance.
- **CLAIM-OPEN-02 :** zones d'affluence dites impossibles à claimer, mais pose de Quarry requérant claim effectivement détenu à l'intérieur d'une zone ; arbitrage requis, aucune exception automatique inventée.
- **NATION-OPEN-01 :** relique de fondation donnée à chaque Nation confirmée ; effets, transfert et affichage à définir. Ancien concept d'objets uniques volables non approuvé.

## Joueur et économie

- **PLAYER-OPEN-01 :** taux documentés de vol de coffre 75 % révélé/25 % prélevable et malus par pile à calibrer ; malus selon **victime >300 uniquement** confirmé.
- **PLAYER-OPEN-02 :** commandes, consentement, durées, don de vie et conflits d'héritage à préciser pour mariage/prisonnier/succession déjà documentés.
- **PLAYER-OPEN-03 — Achievements :** Ox évoque directement les achievements comme source possible de niveau de compte le 12 juin 2026. Les trois catégories « Communs/Légendaires/Secrets » et la commande `/success` proviennent d'un récapitulatif de conception sans approbation explicite retrouvée. **Ne pas les implémenter comme détails validés avant confirmation.**
- **ECO-OPEN-01 :** mesurer spawn réel de minerais, revenu horaire et effet marché en jeu ; préciser arrondi/bornes ; ne pas modifier automatiquement les prix confirmés.
- **ECO-OPEN-02 :** statuer Steam Market custom versus AuctionHouse ; remplacement intégral du HDV **en discussion / non tranché**.
- **ECO-OPEN-03 :** relation exacte entre pierre de voyage et quatre types de portails ; téléportation directe historique abandonnée mais autres usages non décidés.

## Versions, Quarries et recherche de Nation

- **QUARRY-OPEN-01 :** niveau Mécanicien, prix/type d'item de scan, capture des machines staff, relation pureté/coût entrant et combustible/sortant, limites de modules ×3, conflit de claim ci-dessus. **Scan/pureté ET durabilité coexistent**, confirmé par Ox.
- **V3+-OPEN-01 :** déterminer calendrier d'activité des Entreprises et de leur production selon saisons/versions.
- **V5+-OPEN-01 :** Recherche/Boutique/Artefacts de Nation : version d'activation, crédits, catégories, coûts, effets, probabilités d'artefacts et droits pas encore finalisés. Le [CDC V5 requalifié](../CDC/V5.md) préserve toutes les propositions dans une [archive intégrale](../Archives/Snapshots/V5_avant_requalification.md).
- **V5+-OPEN-02 — Conflits :** ancien bonus « +5 % claims au-delà de la Puissance » incompatible avec claims achetés ; branches d'identité calculées sur l'Alignement alors que Nations en sortent ; contournement du Bas-Fonds et téléportation instantanée incompatibles sans nouvel arbitrage ; artefact anciennement destiné à Organisation dans une fonctionnalité Nations-only. Aucune réécriture implicite.

## Événements RP — concepts confirmés, paramètres ouverts

- **TRIBUNAL-OPEN-01 :** Tribunal RP **validé le 15 septembre 2026** : définir dépôt de plainte, représentation au procès, éventuelle automatisation, montants/durées. GM juge et arbitre les suites possibles.
- **PROPAGANDE-OPEN-01 :** Propagande **validée le 15 septembre 2026** : campagne Nation payée en oboles, affiches, slogans PNJ, effet visuel/RP seulement ; coût, durée, quota et validation GM éventuelle à préciser.

## Documentation et migration

- **DOC-OPEN-01 — Décisions vérifiées :** les conversations confirment Tribunal/Propagande et la coexistence des mécaniques Quarry. À l'inverse, toxicité et détails des succès ne sont **pas confirmés explicitement** et figurent ci-dessus comme arbitrages réels. La présence de leur description dans un texte ancien n'en change pas le statut.
- **DOC-OPEN-02 — Intégralité :** `CDC/V1.md` GitHub = index + 13 sources historiques conservées, pas la transcription exacte du V1 local (133 075 octets). `CDC/V3.md` GitHub = consolidation + trois anciennes sources maintenues, pas la copie octet pour octet du V3 local (22 276 octets). Comparer les contenus avant toute suppression.
- **DOC-OPEN-03 — Architecture/GameDesign :** séparation physique des sections ultérieure, sans liens cassés ni suppression de prescriptions avant migration vérifiée ; préfixe CDC réservé aux travaux nécessitant développement.
- **DOC-OPEN-04 — Historique Git :** le dépôt local et `main` divergent ; fichiers transmis par nouveaux commits du connecteur, **pas par `push --force`**. Les archives exactes sur GitHub sécurisent les anciennes versions mais ne reproduisent pas l'historique du bundle.
- **DOC-OPEN-05 — Journal :** le [Devlog historique](../Archives/Devlog.md) et sa photographie intégrale restent disponibles ; une [continuation datée](../Archives/Devlog_2026-09-21.md) conserve les modifications de cet audit. La correspondance octet pour octet avec le Devlog local reste à établir.
