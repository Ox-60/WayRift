# Registre des points ouverts — 21 septembre 2026

> Les décisions déjà validées ne sont pas des questions ouvertes. Chaque élément ci-dessous attend un arbitrage d'Ox ou une vérification technique. **Ne pas transformer une hypothèse, une simulation ou une proposition de l'IA en décision.** Statuts mis en cohérence avec les conversations historiques et l'[audit de synchronisation](../Archives/Audit_Synchronisation_2026-09-21.md).

## Réputation et guerre

- **REP-OPEN-01 — Remise à zéro des compteurs :** définir les instants de réinitialisation jour/semaine, fuseau horaire et ordre d'application des différents plafonds/votes. Plafonds et seuils déjà décidés à conserver.
- **REP-OPEN-02 — Indicateur collectif :** la défaite entraîne −10 pour la faction perdante et déplace les joueurs vers 500 ; préciser le champ technique exact dans la Puissance Nation et son articulation éventuelle avec les autres indicateurs. **Ne pas confondre** la réputation individuelle, l'alignement Groupe/Organisation et la Puissance Nation. KOTH réservés aux Nations.
- **REP-OPEN-03 — Frontière exacte 500 :** appliquer la règle documentée de stabilité à 500, puis confirmer s'il existe d'autres effets de faction indépendants pour ce cas limite.

## Entités et territoire

- **CLAIM-OPEN-01 — Deux règles incompatibles :** un ancien texte limite les claims à un pour deux membres alors que les paliers actuels donnent 12 claims initiaux et trois achats possibles de 12 (24/36/48 au total). Préciser leur portée respective ou supprimer explicitement la règle obsolète. La baisse de Puissance ne retire pas les claims achetés.
- **CLAIM-OPEN-02 — Quarry et zone d'affluence :** certains textes interdisent les claims dans les zones d'affluence, tandis que QuarryModule impose une quarry dans un chunk de la faction **effectivement claimé et situé en zone d'affluence**. Choisir une solution explicite avant développement, sans inventer une exception automatique.
- **NATION-OPEN-01 — Relique de fondation :** item attribué à la création confirmé ; comportement, effets et droits de transfert restent à spécifier. L'ancien projet d'items uniques volables ne devient pas une règle par défaut.

## Joueur et économie

- **PLAYER-OPEN-01 — Coffre et racket :** les taux historiques de contenu révélé/prélevable (75 %/25 %) et le malus par pile demandent un test d'équilibrage. Le déclencheur réputation est, lui, validé : réputation **de la victime >300 seulement**, sans condition sur le voleur.
- **PLAYER-OPEN-02 — Mariage/prisonnier/succession :** les concepts et avantages sont confirmés ; définir les consentements, commandes, durées, valeurs de transfert de vie et conflits de succession avant toute implémentation.
- **ECO-OPEN-01 — Hypothèses :** tester en situation réelle les taux de génération des minerais, les profits horaires et la modélisation du marché ; fixer règles d'arrondi/bornage, sans modifier automatiquement les prix confirmés.
- **ECO-OPEN-02 — HDV :** arbitrer définitivement le périmètre du Steam Market custom versus AuctionHouse. L'ancien classement « abandonné » n'est pas considéré comme décision finale : statut actuel **en discussion / non tranché**.
- **ECO-OPEN-03 — Objet pierre de voyage :** préciser sa compatibilité exacte avec les quatre types de portails ; la téléportation directe de l'ancien objet a été abandonnée, sans exclure arbitrairement tout item futur lié aux portails.

## Versions et métiers

- **QUARRY-OPEN-01 :** niveau Mécanicien pour réparer, item et prix de scan, capture des quarries staff, seuils physiques et coûts sortie/combustible vs pureté ; contrôler les bornes des trois modules identiques et l'incohérence avec les claims ci-dessus. **Scan/pureté ET durabilité** coexistent, validés.
- **V3+-OPEN-01 :** qualifier précisément le calendrier de disponibilité des Entreprises et des recettes/machines selon les saisons et versions.
- **V5+-OPEN-01 :** préciser les paramètres de recherche/boutique/artefacts Nations ; fonctionnalités confirmées comme piste de version ultérieure, pas actives tant qu'elles ne sont pas livrées.

## Événements RP — concepts confirmés, paramètres ouverts

- **TRIBUNAL-OPEN-01 :** Tribunal RP **validé le 15 septembre 2026** ; définir support de plainte, représentant habilité, éventuelle automatisation d'amendes/restrictions et les montants/durées. Le GM reste le juge et la mécanique principalement RP.
- **PROPAGANDE-OPEN-01 :** Propagande **validée le 15 septembre 2026** : campagne Nation en oboles, affiches et slogans temporaires PNJ, effet visuel/RP uniquement ; coût, durée, quota et validation GM éventuelle à définir.

## Documentation et migration

- **DOC-OPEN-01 — Statuts désormais éclaircis :** un audit historique indiquait une absence de validation pour Tribunal/Propagande ; la déclaration ultérieure directe d'Ox du 15 septembre 2026 confirme **les deux concepts** ainsi que la coexistence des deux mécaniques Quarry. Ne plus présenter leur statut conceptuel comme incertain ; seuls leurs paramètres ci-dessus le restent.
- **DOC-OPEN-02 — Conservation intégrale :** CDC V1 distant = index et sources historiques conservées, pas les 133 075 octets exacts du V1 local. CDC V3 distant = consolidation rédigée et trois sources historiques conservées, pas une copie octet par octet du V3 local. Terminer une comparaison de contenu avant de supprimer les anciens fichiers.
- **DOC-OPEN-03 — Architecture et GameDesign :** effectuer une migration physique séparée avec contrôle des liens avant de retirer leurs sections existantes ; réserver le préfixe CDC aux sujets nécessitant effectivement du développement.
- **DOC-OPEN-04 — Synchronisation Git :** l'historique local et les commits du connecteur GitHub divergent. Les fichiers transférés disposent de nouveaux commits ; **aucun push forcé**. Les différences d'historique ne sont pas des décisions de game design.
