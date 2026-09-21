# Spécification REP — état des décisions

**Statut : document de travail.** Les décisions validées sont distinguées des exemples et contradictions. Ce document ne remplace pas le CDC V1.

## Décisions explicites

La réputation individuelle du joueur va de 0 à 1 200, avec un point neutre à 500. Les groupes, organisations et factions disposent d'un système collectif distinct (Puissance ou autre terme à vérifier). Les deux systèmes sont liés mais ne fonctionnent pas de la même façon.

Les sanctions ramènent la réputation vers 500, que le joueur ait choisi la voie Infâme ou Légendaire. Vol et racket sont autorisés et entraînent une baisse de réputation selon des conditions à préciser. Les guerres affectent le score collectif de faction de −10 et les joueurs de ±10 en direction de l'extrémité inverse ; le calcul exact et le périmètre de ces effets restent à expliciter. Les plafonds limitent une progression trop rapide.

## Points non arbitrés

- **Ban temporaire :** un déplacement de 200 points est documenté, mais l'exemple 1 000→500 le contredit. Aucun des deux calculs n'est ici présenté comme définitivement validé.
- **Vol et racket :** l'audit historique place le seuil >300 sur la victime ; l'exemple développeur le place sur l'auteur pour le vol et sur les deux participants pour le racket. Le seuil applicable reste ouvert.
- **Guerre :** vérifier si 900→890 correspond bien à « vers l'extrémité inverse », quels joueurs sont concernés et quel indicateur collectif reçoit −10.
- **Paramètres issus de l'exemple développeur, à vérifier :** warn 50, mute 100, malus de vol/racket −3, plafond général ±150/semaine, Down −50/semaine, micro-actions +10/jour, bonus de vote et seuil HDV 200.

## Vérification future

Après arbitrage, définir des tests aux bornes 0/1 200, autour de 500, aux seuils 299/300/301, sur les plafonds et la journalisation. Voir `../Drafts/Points_Ouverts.md`.
