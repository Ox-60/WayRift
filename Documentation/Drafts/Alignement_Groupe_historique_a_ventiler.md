# Alignement Groupe/Organisation — calcul historique à répartir

> Extrait exact du CDC V1 ; dépend du score individuel de Réputation, dont le noyau démarre en V2 et l’extension en V3. Version d’activation du calcul collectif non explicitement fixée : ne pas imposer en V1.

#### Alignement — Calcul (Étoiles)

L'alignement se calcule sur la **moyenne de réputation individuelle des membres** (même échelle 0-1200 que la réputation joueur). Il détermine une notation par étoiles, symétrique entre malveillant (rouge) et bienveillant (jaune).

| Moyenne réputation membres | Notation |
|---|---|
| 0 - 99 | ★★★★★ rouge — Faction infâme notoire |
| 100 - 199 | ★★★★☆ rouge — Faction suspecte |
| 200 - 299 | ★★★☆☆ rouge |
| 300 - 399 | ★★☆☆☆ rouge |
| 400 - 499 | ★☆☆☆☆ rouge |
| 500 (exact) | Neutre — aucune étoile |
| 501 - 639 | ★☆☆☆☆ jaune |
| 640 - 779 | ★★☆☆☆ jaune |
| 780 - 919 | ★★★☆☆ jaune |
| 920 - 1059 | ★★★★☆ jaune |
| 1060 - 1200 | ★★★★★ jaune — Faction légendaire |

> Exemple : si tous les membres d'une faction ont une réputation de 0, la moyenne est 0 → la faction affiche ★★★★★ rouge.
