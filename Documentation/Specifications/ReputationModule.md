# Spécification REP — Réputation individuelle et interactions collectives

**Statut :** décisions Ox du 21 septembre 2026 intégrées. **Version :** V1 ; liens V3 Bas-Fonds. **Source fonctionnelle détaillée :** `../CDC/V1.md` (ReputationModule, PlayerModule, FactionModule, NationModule). Ce document centralise les exigences et tests, sans remplacer les descriptions complètes des mécaniques dans le CDC V1.

## REP-001 — Identité et bornes

La réputation **individuelle** est comprise entre 0 et 1 200 ; valeur initiale/neutre 500. Statuts : 0–99 Infâme, 100–199 Suspect, 200–499 Neutre bas, 500–749 Neutre, 750–999 Honorable, 1 000–1 200 Légendaire. Le seuil d'accès HDV du point de vue de la réputation est **200 inclus**. Tests : 0, 99, 100, 199, 200, 499, 500, 749, 750, 999, 1 000 et 1 200 ; clamp à 0 et 1 200.

## REP-002 — Modération : déplacement vers 500

Warn : 50 ; mute : 100 ; ban temporaire : **200 points fixes vers 500**, sans traverser 500. `nouveau = ancien + signe(500 - ancien) × min(montant, abs(500 - ancien))`. Hors plafond hebdomadaire. Tests : ban 1 000→800, 200→400, 600→500, 450→500, 500→500. L'ancien exemple 1 000→500 est **obsolète**.

## REP-003 — Vol et racket

Ces actions sont autorisées. Le malus de réputation de l'auteur dépend **uniquement de la réputation de la victime** : victime > 300 → malus ; victime ≤ 300 → aucun malus. Le score de l'auteur n'est jamais une condition de seuil. Vol : −3 par pile prise selon le détail PlayerModule, sous réserve de la calibration encore ouverte de la mécanique de coffre ; racket Down ou inspection : −3 par racket. Tests victimes 299/300/301 avec auteurs 0/500/1 200. La mécanique physique (spyglass, 2 blocs, 75 % inventaire, slot, Down) demeure définie dans PlayerModule.

## REP-004 — Défaite de guerre

**Faction perdante uniquement : −10 sur son indicateur collectif concerné.** Pour les joueurs de cette faction : >500 → −10 vers 500 ; <500 → +10 vers 500 ; à 500 → inchangé ; ne jamais franchir 500. Tests 900→890, 200→210, 505→500, 495→500, 500→500. Les règles de victoire (+15 permanent et +15 temporaire vers l'extrémité) restent inchangées. La distinction entre groupe/organisation, Nation et leur indicateur précis doit être respectée : ne pas confondre la Puissance de faction, la Puissance Nation et l'alignement.

## REP-005 — Plafonds

Plafond général ±150 points/semaine hors sanctions de modération ; Downs hors guerre −50/semaine ; micro-actions positives +10/jour combinées ; bonus top-serveur +10/semaine au-delà du plafond général selon ReputationModule. Les plafonds empêchent une progression trop rapide ; ils ne modifient pas les orientations de gameplay. Tests : dépassements par une source, cumul de sources, passage de jour/semaine, modération lorsque plafond atteint. Les modalités exactes de réinitialisation temporelle restent à expliciter si absentes du CDC.

## REP-006 — Trois notions distinctes

1. **Réputation individuelle** : score 0–1 200 propre au joueur. 2. **Puissance Groupe/Organisation** : score collectif de performance, base 100, décrit dans FactionModule ; l'**alignement** est calculé à partir de la moyenne des réputations individuelles. 3. **Puissance Nation** : classement collectif distinct, calculé dans NationModule. Ne pas utiliser « réputation de faction » comme nom interchangeable de ces trois indicateurs. L'application exacte du −10 collectif de défaite à la Puissance Nation et/ou à la Puissance de Groupe dépend du type de guerre et des règles d'éligibilité (KOTH réservé aux Nations) ; le CDC de Nation est la référence pour ce contexte.

## REP-007 — Traçabilité

Chaque variation est journalisée (source, valeur, date). Les permissions, seuils, votes, événements et détails d'inactivité restent décrits dans le CDC V1. Une exigence est conforme uniquement si ses cas limites passent et si la journalisation est présente.
