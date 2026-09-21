# CDC — V5 — Corruption & Faille

> Document consolidé — un seul fichier par version du serveur. Regroupe tous les CDC de modules ciblant cette version. Fusion réalisée le 16 septembre 2026 (voir Devlog).

## Sommaire

- [Recherche de Faction](#recherche-de-faction)

---

## CDC — Recherche, Boutique & Artefacts de Nation

> **Réservé exclusivement aux Nations.** Groupes et Organisations n'ont pas accès à ce système — voir CDC_Gameplay_Layers.md pour la justification structurelle complète. Positionnement roadmap : **V5 ou plus tard**, coûts précis à chiffrer.

---

### Contexte

Suite à une comparaison des systèmes de guildes dans les jeux mobiles à forte composante alliance (Rise of Kingdoms, Lords Mobile, Clash of Clans), plusieurs mécaniques ont été adaptées pour donner aux Nations un gameplay de progression/puissance — cohérent avec le fait que l'attention GM bascule du RP intime vers la stratégie à ce niveau (voir CDC_Gameplay_Layers.md).

---

### 1. Boutique de Faction — Liste complète (inspirée RoK Alliance Shop)

Achetable avec des **crédits de faction** (gagnés via contribution — dons, participation aux Clan Games, aide aux autres membres) :

| Objet | Effet | Faisabilité WayRift |
|---|---|---|
| **Speedups** | Réduit un temps d'attente (craft, coma, cooldown portail) | 🟡 Possible mais peu de timers longs actuellement dans le jeu |
| **City/World Teleport** | Téléportation instantanée entre les mondes de la faction (Nation) | 🟢 Faisable — WayRift a déjà plusieurs mondes (Nation, Capitale, monde minier) |
| **Passport Pages** | Migration gratuite d'un joueur vers un autre monde de Nation | 🟢 Faisable — seulement si la faction/nation possède plusieurs mondes |
| **Points VIP / Tokens** | Convertir crédits de faction en tokens individuels | 🟡 Risque d'être redondant avec le système Tokens déjà existant |
| **Ressources brutes** | Pack de ressources (minerais, blocs) | 🟢 Simple à implémenter |
| **Boosts XP/Prestige temporaires** | +% XP compte ou +% farm pendant X temps | 🟢 Faisable |

---

### 2. Arbre de Recherche de Faction — Premier jet

#### Principe

Financé par la **trésorerie collective** de la faction (argent + ressources). Chaque branche débloque des bonus **permanents** pour tous les membres. Une branche **commune** existe pour tous, et **3 branches spécialisées** reflètent l'identité de la faction (Religion/Bienveillant, Mafia/Infâme, Guerre/Neutre) — cohérent avec les types de groupes déjà définis (Gang/Mafia, Religion, Entreprise, Guilde de combat).

#### Coût des recherches — Modèle évolutif par catégorie

**Confirmé : système de coût évolutif**, comme les jeux de stratégie/guildes mobiles (RoK, Lords Mobile) — chaque palier coûte plus cher que le précédent, et les catégories de recherche ont des coûts de base différents selon leur impact.

```
Coût palier N (catégorie X) = Coût de base de la catégorie × croissance^(N-1)

Catégories et coût de base relatif (exemple) :
  Économie (mineure)     : coût de base faible — bonus modérés (+5%)
  Identité (spécialisée) : coût de base moyen — bonus ciblés (réputation, combat, marché noir)
  Ultime (palier 5+)      : coût de base élevé — débloque Boutique avancée, teleport
```

> Valeurs exactes de coût de base et taux de croissance par catégorie — à chiffrer précisément une fois le reste de l'économie Nation calibré (point ouvert).

#### Branche commune — Économie (accessible à toutes les factions)

| Palier | Coût (¢ + ressources) | Effet |
|---|---|---|
| 1 | Faible | +5% vitesse de minage pour tous les membres |
| 2 | Modéré | +5% claims autorisés (au-delà de la Puissance) |
| 3 | Modéré | -5% taxes de faction |
| 4 | Élevé | Débloque 1 recette de craft exclusive supplémentaire |
| 5 | Élevé | +1 ligne de coffre de faction (capacité stockage) |
| 6 | Très élevé | Débloque l'accès à un **2ème type d'entreprise** dans la faction |

> Un **claim peut être dédié physiquement à la recherche** (ex: un « Centre de Recherche » construit sur un claim) — cohérent avec le système de claims existant, sans ajouter de nouvelle mécanique de territoire.

#### Branche Religion / Bienveillant

| Palier | Effet |
|---|---|
| 1 | +10% réputation gagnée par les votes positifs des membres |
| 2 | +1 don public gratuit supplémentaire par semaine (sans cooldown) |
| 3 | Bonus diplomatique : traités de paix plus rapides à négocier |
| 4 | Accès à des events GM bienveillants exclusifs |

#### Branche Mafia / Infâme

| Palier | Effet |
|---|---|
| 1 | -10% malus de réputation sur le vol (si applicable) |
| 2 | Accès anticipé au marché noir (Bas-Fonds, avant le seuil normal) |
| 3 | Bonus sur le racket (montant récupéré +X%) |
| 4 | Accès à des events GM malveillants exclusifs |

#### Branche Guerre / Neutre (Nations uniquement — guerres KOTH)

| Palier | Effet |
|---|---|
| 1 | +5% dégâts en guerre KOTH |
| 2 | Temps de préparation avant guerre réduit |
| 3 | Bonus de butin de guerre (+X% pillage) |
| 4 | Accès prioritaire aux events de guerre GM |

> Une faction peut investir dans plusieurs branches, mais celle qui correspond à son identité (déterminée par son Alignement — étoiles rouge/jaune) sera généralement la plus rentable narrativement.

---

#### Catégories d'artefacts

**Confirmé : une grande variété d'artefacts, avec noms uniques et forte valeur narrative** — pas juste des bonus stat génériques.

| Catégorie | Exemples de noms | Nature |
|---|---|---|
| Bijoux/Colliers | « Collier du Sage », « Pendentif des Abysses » | Bonus passif, très lié au lore |
| Armes décoratives | « Lame du Roi Déchu » | **Inutilisable en combat** — pièce d'exposition avec bonus passif |
| Armures décoratives | « Armure du Premier Gardien » | **Inutilisable en combat** — même principe, symbole plutôt qu'équipement |
| Gemmes | « Larme de Cristal », « Éclat Corrompu » | Petits objets, souvent en sets |
| Sets d'artefacts | « Regalia de l'Ancien Monde » (3 pièces) | Bonus supplémentaire si toutes les pièces de la famille sont réunies |

> Les armes/armures artefacts sont **volontairement inutilisables en combat** — ce sont des symboles de prestige et de lore, pas de l'équipement fonctionnel. Leur valeur est narrative et le bonus passif qu'ils accordent à la faction, pas leurs stats de combat.

#### Comment les gagner

**Proposition retenue : liés aux Failles/Donjons (pas au Prestige).**

```
1. Un donjon difficile (Faille) a une chance de faire dropper
   un Fragment d'Artefact en récompense finale
2. Le joueur ramène le fragment à sa faction
3. Le fragment est déposé dans une « Salle des Artefacts »
   (bâtiment ou zone dédiée de la faction)
4. La faction dépense ressources + argent pour améliorer l'artefact
5. Une fois amélioré, l'artefact donne un bonus PERMANENT
   à TOUS les membres de la faction (pas juste au découvreur)
```

#### Pourquoi ce choix plutôt que lier au Prestige

- Le Prestige est un système **individuel** — l'artefact doit rester une récompense **collective de faction**
- Ça donne une vraie raison de faire les donjons **en groupe organisé**, pas en solo
- Ça évite de complexifier encore le système de Prestige déjà bien calibré

#### Exemple concret

```
Fragment « Écaille de Dragon » (drop rare, donjon difficile V5+)
  -> Déposé dans la Salle des Artefacts de l'Organisation
  -> Amélioration niveau 1 : coûte 500 000¢ + 200 Fer
     Effet : +3% résistance aux dégâts pour tous les membres
  -> Amélioration niveau 2 : coûte 1 000 000¢ + 500 Fer
     Effet : +5% résistance aux dégâts (cumulatif avec niveau 1)
  -> Set bonus (si 3 artefacts de la même famille) :
     Effet supplémentaire débloqué automatiquement
```

---

### Points ouverts (tous, car document exploratoire)

| # | Point |
|---|---|
| 1 | Positionnement exact dans la roadmap — V5 confirmé comme plancher, palier exact (V5/V6/VLT) à préciser |
| 2 | Coûts précis de chaque palier de recherche — à chiffrer |
| 3 | Liste complète des artefacts et leurs effets |
| 4 | Comment les Clan Games (mentionnés en discussion) s'articulent avec ce système |
| 5 | Faisabilité technique du « 2ème type d'entreprise » débloqué par recherche |

---

### Dépendances & Liaisons

- **NationModule** — système réservé exclusivement aux Nations
- **Gameplay Layers** — justification de la restriction aux Nations

---

*WayRift — V3 — Réservé Nations — Confidentiel*

---
