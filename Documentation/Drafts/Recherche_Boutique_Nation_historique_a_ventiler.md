# Recherche et Boutique Nation — historique, NON livrable V5

> Copie intégrale de l’ancien CDC V5 avant répartition. La création officielle des Nations est V6 et leurs objectifs collectifs d’artefacts sont V7. Les propositions de recherche, boutique, seuils, crédits et bonus ne sont pas validées par ce transfert.

# CDC — V5 — Corruption & Faille

> **Statut : pistes de conception pour les systèmes collectifs des Nations.** Les artefacts personnels arrivent en V5, les Nations officielles en V6 et les objectifs collectifs en V7. Le détail et l'activation de Recherche/Boutique restent à préciser. **Les listes et bonus décrits dans le brouillon ne sont pas un équilibrage approuvé ni des fonctionnalités actives.** Le [CDC exploratoire original](https://github.com/Ox-60/WayRift/blob/e11faaf81ac8a1655aa775194f5f33cf497cdb52/Documentation/Archives/Snapshots/V5_avant_requalification.md) reste consultable dans Git pour les exemples historiques.

## Sommaire

- [Périmètre et dépendances](#périmètre-et-dépendances)
- [Boutique de Nation](#boutique-de-nation)
- [Recherche collective](#recherche-collective)
- [Artefacts collectifs](#artefacts-collectifs)
- [Contradictions de conception à résoudre](#contradictions-de-conception-à-résoudre)
- [Conditions de passage au développement](#conditions-de-passage-au-développement)

## Périmètre et dépendances

- **Nations seulement :** les Groupes et Organisations n'accèdent pas automatiquement à ces systèmes ; les Nations ont une progression séparée et une **Puissance Nation** propre. Voir [Gameplay Layers](../CDC/V1.Gameplay_Layers.md) et [NationModule](../CDC/V6.md).
- **Version : V5 ou plus tard**, à préciser ; existence conceptuelle n'est pas activation ni livraison en V5.
- **Dépendances :** économie et trésorerie collective, système de contribution et journalisation, permissions de Nation, PvP/KOTH, portails/failles, économie d'items, événements GM, interface utilisateur ; tester la faisabilité avant codage.
- Les paramètres détaillés, barèmes et effets exacts ne sont pas encore validés : ils figurent en tant que **propositions historiques** dans le [brouillon conservé](https://github.com/Ox-60/WayRift/blob/e11faaf81ac8a1655aa775194f5f33cf497cdb52/Documentation/Archives/Snapshots/V5_avant_requalification.md).

## Boutique de Nation

**Principe proposé :** les membres gagnent des crédits collectifs de contribution (dons, entraide, participation à des activités d'équipe), qu'ils échangent contre des objets ou avantages de la Nation. Le modèle historique s'inspire des boutiques d'alliance de jeux mobiles. Les objets et leur faisabilité mentionnés historiquement :

| Catégorie envisagée | Idée de fonctionnement | État de décision |
|---|---|---|
| Speedups | Réduire un timer de craft, coma ou portail | Proposition : attention aux impacts RP et dépendances |
| Téléportation de ville/monde | Déplacement intermondes immédiat | Proposition en conflit possible avec les **portails physiques** validés : à arbitrer |
| Passeports | Migration offerte vers un autre monde Nation | Proposition : conditions d'exil/résidence à vérifier |
| Points VIP/Tokens | Conversion de crédits de Nation en tokens personnels | Proposition : risque de conflit avec l'économie Tebex |
| Ressources | Lots de minerais et matériaux | Proposition : contrôler les injections et prix |
| Boosts XP/Prestige | Modificateur temporaire de progression/farm | Proposition : contrôler la progression et l'équilibrage |

**À définir avant réalisation :** production et plafond des crédits, liste autorisée, conditions d'achat/permissions, traçabilité et coûts. La faisabilité technique notée « verte » dans le brouillon n'est **pas une validation de design**.

## Recherche collective

**Principe exploré :** financement collectif par trésorerie et ressources, coûts croissants avec les paliers et catégories de recherche. Formule historique : `coût palier N = coût de base de la catégorie × croissance^(N−1)` ; ni coûts de base ni coefficient de croissance ne sont fixés. Un éventuel Centre de Recherche sur un claim est une proposition d'habillage, pas une nouvelle règle territoriale validée.

Les options historiques se répartissent en une branche commune Économie, puis Religion/Bienveillant, Mafia/Infâme et Guerre/Neutre. La [source conservée](https://github.com/Ox-60/WayRift/blob/e11faaf81ac8a1655aa775194f5f33cf497cdb52/Documentation/Archives/Snapshots/V5_avant_requalification.md) énumère pour chaque branche l'ensemble de ses cinq/six paliers et exemples, notamment vitesse de minage, taxes, recettes, stockage, accès aux événements GM, réputation, racket, KOTH, bonus d'attaque et récompenses. **Aucun de ces bonus chiffrés ne doit être considéré comme autorisé à coder par ce résumé.** Les termes « faction », « alignement » et « puissance » ont été utilisés de manière trop large dans le brouillon et nécessitent la réconciliation ci-dessous.

## Artefacts collectifs

**Principe décrit :** objets à forte valeur narrative issus des failles/donjons, apportés à la Nation, déposés dans une salle dédiée puis améliorés grâce aux ressources communes ; bonus éventuel collectif, contrairement au Prestige qui demeure individuel. Le document original expose les catégories suivantes avec exemples complets : bijoux/colliers, armes décoratives, armures décoratives, gemmes, sets d'artefacts. Les armes et armures décoratives **ne sont pas destinées au combat**. Les noms (« Collier du Sage », « Lame du Roi Déchu », etc.), le fragment « Écaille de Dragon », ses coûts illustratifs 500 000/1 000 000¢ et ses bonus +3/+5 % sont **des exemples de conception**, pas une liste de prix ni un loot table confirmé.

À spécifier : chances de butin, propriété, transfert, permissions, limite de bonus, conditions d'exposition, coût des upgrades, saisonnalité et interaction avec les reliques de fondation déjà prévues pour les Nations. Une relique automatique à la création ne doit pas être confondue avec un artefact obtenu en donjon.

## Contradictions de conception à résoudre

1. **Puissance et claims :** le brouillon donne « +5 % de claims autorisés au-delà de la Puissance ». La règle la plus récente précise que les claims sont achetés et ne sont plus attribués ni retirés en fonction de la Puissance Groupe/Organisation. Ce bonus ne peut donc pas être repris tel quel ; ne pas inventer une alternative.
2. **Alignement des Nations :** les branches Religion/Mafia/Guerre sont présentées comme dépendant de l'Alignement du Groupe/Organisation. Les Nations sortent de ce système et disposent de leur Puissance Nation. Définir, si souhaité, un critère d'identité spécifique aux Nations ; ne pas réutiliser l'alignement sans validation.
3. **Accès anticipé au Bas-Fonds :** le brouillon propose une recherche contournant le seuil de réputation ; la règle actuelle exige **joueur Infâme ET faction d'alignement Infâme**. Impossible d'accorder ce contournement par défaut.
4. **Téléportation intermondes :** les portails physiques sont le déplacement retenu. Toute dérogation via « City/World Teleport » ou « Passport » doit être approuvée et articulée aux permissions d'exil.
5. **Artefact de l'Organisation :** un exemple historique dépose un fragment dans la salle d'une Organisation, alors que le périmètre explicite de ce CDC est **Nation uniquement**. Corriger le statut d'objet et ses droits après arbitrage.
6. **Puissance Nation et poids des recherches :** définir une éventuelle pondération spécifique ; aucune substitution automatique d'une Puissance ou Influence historique.

## Conditions de passage au développement

Un cahier d'implémentation ne peut être déclaré prêt que lorsque Ox a validé : la version d'activation, les catégories d'achats, les coûts de recherche, les effets de chaque palier, la grille d'accès, les loots/artefacts, les permissions, les formules avec limites et les contradictions ci-dessus. Les tests doivent couvrir les limites de progression, l'équilibre économique et l'étanchéité entre systèmes Groupe/Organisation et Nation. Le [registre des décisions ouvertes](../Drafts/Points_Ouverts.md) reste la référence des arbitrages.

**Historique :** les anciennes propositions détaillées se consultent dans le [document original dans Git](https://github.com/Ox-60/WayRift/blob/e11faaf81ac8a1655aa775194f5f33cf497cdb52/Documentation/Archives/Snapshots/V5_avant_requalification.md). Ce brouillon doit évoluer avec les arbitrages et ne conserver que la conception encore en attente.

*WayRift — V5 — cadrage différé, requalification documentaire le 21 septembre 2026.*


## Exigences reclassées depuis V1 — provenance conservée

### Extrait déplacé de V1 : ### Failles — Détail (V5+)

### Failles — Détail (V5+)

#### Fonctionnement

```
1. Le joueur craft l'item Faille (recette à définir)
2. Il pose l'item au sol à l'endroit voulu
3. Un portail s'ouvre et reste actif 15 minutes
   -> Tout joueur peut entrer pendant ces 15 minutes
4. Une fois à l'intérieur :
   -> Impossible de sortir sauf en retournant au portail d'entrée
   -> Le portail de sortie est au début du donjon
5. Si le portail se ferme (15 min écoulées) pendant qu'un joueur est dedans :
   -> Le joueur reste coincé jusqu'à la fin du donjon
   -> Ou retour forcé au spawn après X temps (à définir)
6. Item Faille = consommable (détruit à la pose)
```

#### Préparation avant l'entrée

Aucun équipement n'est fourni par le donjon — les joueurs doivent se préparer avec **leur propre stuff** (armes, armure, potions) avant d'entrer.

#### Gestion de la mort en instance

**Règle spécifique au donjon, distincte du système de mort standard du serveur RP :**

```
Si un joueur meurt à l'intérieur d'une instance de donjon :
  -> Il est simplement ÉJECTÉ de l'instance
  -> PAS de Down, PAS de Coma, PAS de wipe
  -> Retour au point d'entrée du portail (extérieur)
```

> Le donjon est un espace de jeu à part, avec ses propres enjeux (perdre son run, potentiellement de l'équipement selon les règles internes du donjon à définir), sans mélanger ça avec les conséquences RP lourdes du serveur principal (coma, wipe). Justification narrative à rédiger — pourquoi une mort en Faille "éjecte" plutôt que de déclencher le cycle de mort classique.

#### Contenu des donjons (à définir en V5)
- Mobs custom, puzzles, salles à explorer
- Récompenses à la fin (items rares, réputation, tokens)
- Difficulté variable selon le type de Faille

---

### Extrait déplacé de V1 : #### Seuils de déblocage Recherche/Boutique selon Puissance obtenue

#### Seuils de déblocage Recherche/Boutique selon Puissance obtenue

| Palier | Puissance Nation | Débloque |
|---|---|---|
| Palier 1 | 0-199 | Branche Économie (recherche de base) uniquement |
| Palier 2 | 200-499 | + 1 branche d'identité (Religion/Mafia/Guerre) débloquée |
| Palier 3 | 500-999 | + Boutique de faction accessible (Speedups, ressources) |
| Palier 4 | 1000-1999 | + City/World Teleport, Passport Pages débloqués |
| Palier 5 | 2000+ | Accès complet — toutes les branches, tous les objets boutique |

> Calibré sur l'exemple d'une Nation type à 670 pts (Palier 3 — établie, quelques mois d'activité) et les mono-stratégies extrêmes (jusqu'à ~1000 pts en argent seul). Un vrai palier 5 nécessite un effort équilibré sur plusieurs facteurs, pas juste un seul poussé à l'extrême.

---

### Extrait déplacé de V1 : ### Recherche, Boutique & Artefacts — Réservé Nations

### Recherche, Boutique & Artefacts — Réservé Nations

Voir **V5.md (section Recherche de Faction)** pour le détail complet (arbre de recherche, boutique de faction, système d'artefacts). Positionnement roadmap : V5 ou plus tard.

---

### Extrait déplacé de V1 : | **Faille** |

| **Faille** | Créé par un joueur, durée limitée | Accès à un donjon (V5+) | Anomalie temporelle créée par la maîtrise du multivers |

### Extrait déplacé de V1 : `portal.faille-duration-minutes`

| `portal.faille-duration-minutes` | 15 | Int | Durée d'une faille (portail ouvert pendant 15 min) |

### Extrait déplacé de V1 : `portal.faille-no-exit`

| `portal.faille-no-exit` | true | Boolean | Impossible de sortir sauf via le portail de sortie initial |

### Extrait déplacé de V1 : `portal.faille-craftable`

| `portal.faille-craftable` | true | Boolean | Item Faille craftable par les joueurs (V5+) |

### Extrait déplacé de V1 : /portal faille create

| `/portal faille create <joueur>` | Crée une faille pour un joueur sans item (GM event) | GM | `wayrift.portal.admin.faille` |

### Extrait déplacé de V1 : V5.md (section Recherche

- **V5.md (section Recherche de Faction)** — Système de progression exclusif aux Nations, alimente le calcul de Puissance Nation

### Extrait déplacé de V1 : Paliers de Recherche débloqués

- Paliers de Recherche débloqués

### Extrait déplacé de V1 : Paliers de Recherche débloqués

-> Paliers de Recherche débloqués : remis à zéro

### Extrait déplacé de V1 : nombre_recherches

+ (nombre_recherches × 5)

### Extrait déplacé de V1 : | Recherches |

| Recherches | 40 pts | 6% |

### Extrait déplacé de V1 : recherche débloquée

| `/nation info` | Affiche Puissance Nation, classement, guerres, recherche débloquée | membre | `wayrift.nation.info` |

### Extrait déplacé de V1 : Seuils de déblocage Recherche/Boutique

| 2 | ~~Seuils de déblocage Recherche/Boutique~~ — **Résolu, 5 paliers définis** | ✅ |
