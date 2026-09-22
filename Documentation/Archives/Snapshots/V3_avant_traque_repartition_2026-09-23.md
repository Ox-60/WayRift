# CDC — V3 — Suprématie

> Document consolidé — un seul fichier par version du serveur. Regroupe tous les CDC de modules ciblant cette version. Fusion réalisée le 16 septembre 2026 (voir Devlog).

## Sommaire

- [QuarryModule](#quarrymodule)
- [Bas-Fonds & Marché Noir](#bas-fonds--march-noir)

---

## CDC — QuarryModule (V3)

> ⚠️ **Document reconstitué** — ce système avait été entièrement conçu dans des sessions antérieures (juin-août 2026) mais n'avait jamais été reporté dans le repo GitHub. Repris ici dans son intégralité à partir des transcripts de conception.
>
> **Correction de version** : le Roadmap général indiquait "Quarries" en V6 — c'est une erreur. Les Quarries sont prévues pour la **V3**, avec AxMines servant de système temporaire en V1-V2 en attendant leur développement custom.

---

### Feuille de route — Ce qui est nécessaire quand

#### Saison 1-2 — Système temporaire
- **AxMines** gère les zones du monde minier (mines régénérables) comme solution transitoire
- Aucune Quarry custom encore disponible

#### Saison 3 — Activation complète
- Système de Quarry custom complet (ce document)
- Zones d'affluence avec flag WorldGuard `quarry-allowed`
- Extracteur de Biogaz

---

### 1. Contexte — Zones d'affluence

> Ce sont des zones définies par les Game Masters qui permettent d'y poser des quarries. Visibles sur la carte, chacune a un taux de transformation spécifique.

#### Définition technique
- Région WorldGuard avec le flag custom : `quarry-allowed = true`
- Taille définie par le GM à la création (WorldEdit + WorldGuard)
- Le GM configure dans le flag de la région : ressource(s) en entrée, ressource produite, taux de transformation, combustible requis
- Visible sur Dynmap avec marqueur dédié (couleur/icône configurable par type de zone)
- Visible aussi en jeu via commande `/map` ou GUI

#### Types de zones selon le monde

| Monde | Type de zone | Quarry | Taux de transformation | Produit sortant |
|---|---|---|---|---|
| Nation | Zones d'affluence joueur | Craftée par joueur | Défini par GM par zone | Défini par GM (liste ou fixe) |
| Monde Minier | Zones de guerre | Staff (incassable) | Plus élevé qu'en nation | Défini par GM |
| Monde Faction | Zones privées | Joueur (dans son monde) | Taux fixe défini à l'achat | Défini à l'achat |

#### Règles de pose de quarry
- La quarry doit être posée sur un chunk **claimé par la faction du joueur**
- Le chunk claimé doit être **à l'intérieur** de la zone d'affluence (flag `quarry-allowed`)
- **Limite anti-monopole** : une faction ne peut pas détenir plus de 1 chunk exploitable dans une même zone d'affluence. La Puissance ne détermine plus le nombre de claims.
- La quarry hérite automatiquement des paramètres de la zone (taux, ressource produite) à la pose
- Si le claim est **réellement perdu ou supprimé par une mécanique valide** (unclaim, capture, dissolution, etc.) → la quarry est **démontée automatiquement** et retournée dans la boîte aux lettres du chef. Une baisse de Puissance seule ne retire plus les claims.

---

### 2. Types de quarries

| Type | Obtention | Cassable ? | Durabilité | Configuré par |
|---|---|---|---|---|
| Quarry joueur | Blueprint + craft | Oui (par mécanicien) | Oui — démarre à 100% | GM (zone) + modules joueur |
| Quarry staff (zone minière) | Posée par GM | Non (incassable) | Non | GM uniquement |
| Extracteur de biogaz | Blueprint + craft | Oui (par mécanicien) | Oui | GM (zone) + modules joueur |

---

### 3. Cycle de production

```
Entrées :
  -> Ressource brute  : farmée à la main par les membres (pierre, andésite, gravier...)
  -> Combustible       : Charbon | Magma | Biocarburant

Transformation :
  -> La quarry consomme X ressources brutes + Y combustible
  -> Produit Z ressources de sortie (défini par la zone d'affluence ou le GM)
  -> Chaque transformation diminue la durabilité

Sortie :
  -> Les ressources produites sont stockées dans le coffre de la quarry
  -> Capacité max définie par les modules installés
  -> Si plein : la quarry s'arrête jusqu'à ce que le coffre soit vidé

Combustibles :
  Charbon      : 1 unité = 4 items produits
  Magma        : 1 bloc  = 8 items produits
  Biocarburant : 1 unité = 16 items produits

Biocarburant (fabrication) :
  Herboriste : 3 plantes -> 1 bloc de plante -> cuisson -> 1 biocarburant
  Fermier    : 9 blés    -> 1 bloc de blé    -> cuisson -> 1 biocarburant
```

---

#### 3.5 Scan de zone — Mécanicien (pré-pose)

> ✅ Ox a tranché : ce système de scan/pureté **coexiste** avec le système de durabilité/dégradation ci-dessus — ce ne sont pas deux versions concurrentes. Le scan intervient **avant** la pose (choix du meilleur emplacement) ; la durabilité s'applique **après** la pose, sans changement à son fonctionnement.

Avant de poser une quarry, le Mécanicien peut scanner une zone d'affluence avec un item consommable pour révéler exactement les ressources disponibles et leurs pourcentages.

```
Jusqu'à 5 ressources possibles par filon, probabilités CONDITIONNELLES
(une ressource n'est testée que si la précédente est présente) :
  R1 : 80%  |  R2 : 35%  |  R3 : 15%  |  R4 : 6%  |  R5 : 2%

Chaque ressource présente a une PURETÉ indépendante, qui réduit le coût
de transformation (moins de blocs bruts nécessaires pour le même résultat) :
  Pauvre   (×1) : 45% de chance → 10 blocs requis pour la transformation
  Standard (×2) : 35% de chance → 8 blocs requis
  Riche    (×3) : 15% de chance → 6 blocs requis
  Pur      (×4) : 5%  de chance → 4 blocs requis

Règle spéciale : les ressources rares (R3/R4/R5) ne peuvent JAMAIS être "Pur"
→ si le tirage sort "Pur" sur une ressource rare, re-roll automatique

Hors zone d'affluence : 0% pour toutes les ressources (scan inutile, quarry inutilisable)
```

> ⚠️ **Point à surveiller** : la pureté agit sur le coût en **blocs bruts en entrée** (moins de blocs pour transformer), tandis que le système de combustible (section 3) agit sur la **production en items sortants**. Ce sont deux leviers distincts (coût d'entrée vs production de sortie) — à croiser lors du calibrage économique final pour confirmer qu'ils restent cohérents ensemble.

---

### 4. Durabilité & Dégradation

| Seuil durabilité | État | Effets sur la production |
|---|---|---|
| 100% → 26% | Normale | Production normale |
| 25% et moins | Dégradée | −50% vitesse de production, +35% consommation de combustible |
| 0% | Cassée | La machine se brise. Ne peut plus fonctionner. Doit être réparée ou remplacée. |

> ⚠️ Si une quarry est laissée en marche trop longtemps sans être éteinte (48h en continu), elle atteint automatiquement 0% de durabilité et se brise. Une quarry cassée est inutilisable jusqu'à réparation complète.

La durabilité descend naturellement de 1 point tous les 50 items produits (configurable).

---

### 5. Réparation — Métier Mécanicien

- **Prérequis** : être Mécanicien de niveau X minimum
- **Étape 1** : Fabriquer une Clé de Réparation (capacité : 2000 réparations)
- **Étape 2** : Fabriquer des Rouages selon le niveau de réparation souhaité
- **Étape 3** : Mettre les rouages dans l'inventaire, utiliser la clé en frappant la machine

#### Types de rouages

| Type de rouage | Craft | Points de réparation | Usage |
|---|---|---|---|
| Rouage en Fer | 4 Fer → 1 rouage | 5 points | Réparations légères |
| Rouage en Cuivre | 4 Cuivre → 1 rouage | 10 points | Réparations moyennes |
| Rouage en Obsidienne | 4 Obsidienne → 1 rouage | 15 points | Réparations lourdes |

Une quarry démontée par un mécanicien conserve sa durabilité actuelle jusqu'à la prochaine réparation.

---

### 6. Modules d'amélioration — 3 slots par quarry

Chaque quarry dispose de 3 slots d'amélioration. Un même module peut être installé jusqu'à 3 fois (cumul).

| Module | Effet positif | Effet négatif | Cumul ×3 |
|---|---|---|---|
| Vitesse | Production +1/3 | Consommation combustible +1/6 | +100% / +50% |
| Rendement | Quantité produite +1/3 | Capacité de stockage −1/6 | +100% / −50% |
| Solidité | Maintenance réduite (durabilité −1 tous les +X items) | — | Très robuste |
| Stockage | Capacité coffre +1/3 | Quantité produite −1/6 | +100% / −50% |
| Réservoir | Capacité combustible +1/3 | — | +100% réservoir |
| Économie | Consommation −1/3 | Capacité combustible −1/4 | −100% / −75% |

---

### 7. L'Extracteur de Biogaz

- Fonctionne comme une quarry mais **produit du Biocarburant sans en consommer**
- Alimenté par des plantes ou du blé (pas de combustible classique)
- Même système de durabilité et de modules que les quarries normales
- Crée une **chaîne de production autonome** : Herboriste/Fermier → Extracteur → Biocarburant → Quarries

---

### 8. Lien avec les Entreprises

- Les Quarries sont **utiles uniquement aux Entreprises** (pas aux joueurs individuels ni aux Groupes basiques)
- Chaque Entreprise ne peut farmer qu'**un seul style de consommable** via ses quarries (food, boisson, outil, armure, potion, etc.) — cohérent avec la spécialisation par type de production déjà établie
- **Maximum 5 quarries par entreprise** (configurable par GM)
- Le Mécanicien (métier) est responsable de la construction et de la maintenance des quarries de son entreprise

---

### 9. Guerre de ressources

En zone de guerre (Monde Minier), les quarries staff sont **capturables** — mécanique de conflit territorial autour des ressources, alternative à la guerre KOTH classique pour les Nations qui préfèrent éviter le conflit ouvert.

---

### 10. Commandes

| Commande | Description | Permission | Nœud |
|---|---|---|---|
| `/quarry scan` | Scanne la zone d'affluence sous les pieds, révèle ressources + pourcentages + pureté | mécanicien | `wayrift.quarry.scan` |
| `/quarry info` | Affiche durabilité, modules, contenu du coffre | joueur (propriétaire/membre) | `wayrift.quarry.info` |
| `/quarry repair` | Lance la réparation (nécessite clé + rouages) | mécanicien | `wayrift.quarry.repair` |
| `/quarry module <slot> <module>` | Installe un module dans un slot | mécanicien/chef | `wayrift.quarry.module` |
| `/map` | Affiche les zones d'affluence sur la carte en jeu | joueur | `wayrift.quarry.map` |
| `/gm zone create <nom>` | Crée une zone d'affluence (flag quarry-allowed) | GM | `wayrift.quarry.admin.zonecreate` |
| `/gm zone setrate <nom> <valeurs>` | Configure taux de transformation d'une zone | GM | `wayrift.quarry.admin.setrate` |

---

### 11. Configuration complète

| Variable | Défaut | Type | Description |
|---|---|---|---|
| `zone.worldguard-flag` | quarry-allowed | String | Flag WorldGuard identifiant une zone d'affluence |
| `zone.max-claims-per-faction-per-zone` | 1 | Int | Claims max par faction dans une même zone |
| `zone.dynmap-marker-color` | YELLOW | String | Couleur du marqueur Dynmap pour les zones |
| `zone.quarry-dismount-on-claim-loss` | true | Boolean | La quarry est démontée si le claim sous elle est perdu |
| `quarry.durability-loss-per-items` | 50 | Int | Items produits avant perte de 1 point de durabilité |
| `quarry.degraded-threshold` | 25 | Int | Seuil % de durabilité déclenchant les malus |
| `quarry.degraded-speed-malus` | 0.50 | Float | Malus de vitesse à durabilité dégradée (50%) |
| `quarry.degraded-fuel-malus` | 0.35 | Float | Surplus de consommation à durabilité dégradée (35%) |
| `quarry.auto-break-on-overheat` | true | Boolean | Quarry brisée si laissée trop longtemps sans arrêt |
| `quarry.overheat-hours` | 48 | Int | Heures de marche continue avant brisure automatique |
| `quarry.repair-key-uses` | 2000 | Int | Nombre de réparations par Clé de Réparation |
| `quarry.fuel.charbon` | 4 | Int | Items produits par 1 charbon |
| `quarry.fuel.magma` | 8 | Int | Items produits par 1 bloc de magma |
| `quarry.fuel.biocarburant` | 16 | Int | Items produits par 1 biocarburant |
| `quarry.module-slots` | 3 | Int | Slots de modules par quarry |
| `quarry.max-same-module` | 3 | Int | Nombre max du même module dans une quarry |
| `quarry.enterprise-max-quarries` | 5 | Int | Quarries max par entreprise (configurable par GM) |
| `quarry.scan.item` | (à définir) | String | Item consommable utilisé pour scanner |
| `quarry.scan.r1-chance` | 0.80 | Float | Probabilité ressource 1 |
| `quarry.scan.r2-chance` | 0.35 | Float | Probabilité ressource 2 (conditionnelle à R1) |
| `quarry.scan.r3-chance` | 0.15 | Float | Probabilité ressource 3 (conditionnelle à R2) |
| `quarry.scan.r4-chance` | 0.06 | Float | Probabilité ressource 4 (conditionnelle à R3) |
| `quarry.scan.r5-chance` | 0.02 | Float | Probabilité ressource 5 (conditionnelle à R4) |
| `quarry.purity.poor-chance` | 0.45 | Float | Chance pureté Pauvre |
| `quarry.purity.standard-chance` | 0.35 | Float | Chance pureté Standard |
| `quarry.purity.rich-chance` | 0.15 | Float | Chance pureté Riche |
| `quarry.purity.pure-chance` | 0.05 | Float | Chance pureté Pur |
| `quarry.purity.poor-cost` | 10 | Int | Blocs requis par transformation (Pauvre) |
| `quarry.purity.standard-cost` | 8 | Int | Blocs requis (Standard) |
| `quarry.purity.rich-cost` | 6 | Int | Blocs requis (Riche) |
| `quarry.purity.pure-cost` | 4 | Int | Blocs requis (Pur) |
| `quarry.purity.rare-no-pure` | true | Boolean | R3/R4/R5 ne peuvent jamais être "Pur" |

---

### Dépendances & Liaisons

- **V1.md (section Entreprises)** — Les quarries sont exclusives aux Entreprises, liées à leur spécialisation de production
- **V2.md (section MetiersModule)** — Le Mécanicien construit et répare les quarries ; Herboriste/Fermier alimentent l'Extracteur de Biogaz
- **V1.md (section FactionModule)** — Pose de quarry liée aux claims de faction, démontage automatique si claim perdu
- **V1.md (section WorldModule)** — AxMines sert de système temporaire en V1-V2 en attendant ce module
- **V1.md (section EcoModule)** — Ressources produites entrent dans l'économie générale (vente, transformation)

---

### Points ouverts

| # | Point | Priorité |
|---|---|---|
| 1 | Niveau exact de Mécanicien requis pour réparer | Moyenne |
| 2 | Mécanique précise de capture de quarry en guerre de ressources | Moyenne |
| 3 | Liste complète des ressources brutes éligibles en entrée | Faible |
| 4 | Cohérence chiffrée entre le coût en blocs réduit par la pureté (scan) et la production en items définie par le combustible (section 3) | Moyenne |
| 5 | Item consommable utilisé pour le scan (`quarry.scan.item`) | Faible |

---

*WayRift — V3 — Confidentiel*

---

## CDC — Bas-Fonds & Marché Noir (V3)

> Système réservé aux joueurs Infâmes appartenant à une faction d'Alignement Infâme (double condition — voir V1.md (section FactionModule)). Contient le marché noir et le casino (machines à sous, voir V1.md (section EcoModule) pour les Rubies).

---

### Accès — Rappel de la double condition

```
Accès Bas-Fonds nécessite les DEUX conditions simultanément :
  1. Réputation INDIVIDUELLE du joueur = Infâme (< 100)
  2. Faction du joueur = Alignement Infâme (★★★★★ rouge ou proche)
```

---

### Localisation

Zone **cachée/discrète** de la Capitale — pas d'accès direct visible depuis les zones publiques. Accès via un passage dissimulé ou une mécanique d'entrée spécifique (à définir avec le lore/level design).

---

### Marché Noir — Contenu

Le marché noir vend des **items non disponibles à l'HDV officiel** :

| Catégorie | Exemples |
|---|---|
| Réactifs rares/illégaux | Ingrédients de potions non vendus ailleurs |
| Armes marché noir | Variantes exclusives, non trouvables en HDV classique |
| Cosmétiques criminels | Skins/apparences réservés aux joueurs Infâmes |
| Informations | Achat d'intel (localisation, mouvements de factions rivales — à définir) |

> Prix et liste exacte à définir — cohérent avec le système de prix par rareté déjà établi (V1.md (section EcoModule)).

---

### Le Receleur — Recyclage des biens volés

Un **NPC Receleur** rachète les items obtenus par vol (coffre volé, racket) à un **pourcentage réduit de leur valeur normale** — c'est le seul moyen de "blanchir" un bien volé en argent propre sans passer par l'HDV officiel (qui interdit l'accès aux joueurs Infâmes de toute façon).

```
Le Receleur achète les items volés à ~50% de leur valeur marché
(pourcentage exact à définir)
```

---

### Casino — Deux niveaux selon la richesse

**Confirmé : le Casino existe à deux endroits distincts, pour deux publics différents.**

| Emplacement | Public visé | Accès |
|---|---|---|
| **Casino du Bas-Fonds** | Joueurs Infâmes, mises modestes | Double condition Infâme (réputation + faction) |
| **Casino de la Ville Haute** | Joueurs fortunés/légitimes, mises plus importantes | Ouvert à tous, sans condition de réputation |

> Résout le point ouvert précédent : le Casino n'est **pas** uniformément soumis à la double condition Infâme — seul celui du Bas-Fonds l'est. La Ville Haute offre une version "haute société" du même système Rubies/machines à sous, accessible à tous.

Voir V1.md (section EcoModule) pour le détail complet du système Rubies (achat internet uniquement, machines à sous, récompenses skins/pets).

---

### Points ouverts

| # | Point | Priorité |
|---|---|---|
| 1 | ~~Accès Casino~~ — **Résolu : deux casinos distincts** (Bas-Fonds condition Infâme, Ville Haute ouvert à tous) | ✅ |
| 2 | Liste complète et prix des items du marché noir | Moyenne |
| 3 | Pourcentage exact de rachat du Receleur | Moyenne |
| 4 | Mécanique d'accès physique à la zone (passage caché, condition RP) | Moyenne |
| 5 | Système d'achat d'intel — faisabilité et mécanique | Faible |

---

### Dépendances & Liaisons

- **V1.md (section ReputationModule)** — Condition d'accès basée sur la réputation individuelle Infâme
- **V1.md (section FactionModule)** — Condition d'accès basée sur l'Alignement de faction Infâme
- **V1.md (section EcoModule)** — Système Rubies/Casino, prix par rareté pour calibrer le marché noir
- **V1.md (section PlayerModule)** — Items volés (vol de coffre) revendables au Receleur

---

*WayRift — V3 — Confidentiel*

---


## Exigences reclassées depuis V1 — provenance conservée

### Extrait déplacé de V1 : #### Marché noir — Double condition d'accès

#### Marché noir — Double condition d'accès

L'accès au marché noir (Bas-Fonds, V3) nécessite **deux conditions cumulées** :
```
1. Réputation INDIVIDUELLE du joueur = Infâme (< 100)
   ET
2. Le joueur appartient à une faction dont l'ALIGNEMENT est Infâme (★★★★★ rouge ou proche)
```
Un joueur Infâme dans une faction neutre/vertueuse n'a pas accès. Un joueur neutre dans une faction Infâme n'a pas accès non plus. Il faut que les deux soient alignés sur l'identité criminelle.

---

### Extrait déplacé de V1 : détails en V3

L'alignement est **purement cosmétique et narratif** — il n'accorde ni ne retire d'accès aux claims. En revanche il peut débloquer du contenu narratif propre (accès Bas-Fonds collectif si très rouge, diplomatie prestige si très jaune — détails en V3).

### Extrait déplacé de V1 : quarries disponibles (V3

> ⚠️ **Ces durées sont un calcul COLLECTIF, pas solo.** Elles supposent des dizaines de membres actifs contribuant ensemble à la trésorerie de la nation. Une fois les quarries disponibles (V3 — voir V3.md (section QuarryModule)), la production collective augmentera fortement — ces durées cibles resteront réalistes voire optimistes à ce stade du jeu.

### Extrait déplacé de V1 : Machines / Quarries

| 3 — Industriel | Machines / Quarries dans les zones d'affluence | V3 (voir V3.md (section QuarryModule)) |

### Extrait déplacé de V1 : V3.md (section Housing

- **V3.md (section Housing & Parcelles)** — Prix des plots (30k-60k¢) calculés sur X semaines de farm modéré. Dépendance directe.

### Extrait déplacé de V1 : V3.md (section Housing

- **V3.md (section Housing & Parcelles)** — Paiement des plots en tokens

### Extrait déplacé de V1 : métier Pêcheur requis (V3+)

| Pêcher | +1 pt | Max 3 fois/jour — métier Pêcheur requis (V3+) |

### Extrait déplacé de V1 : Acheter une parcelle en Capitale

| Acheter une parcelle en Capitale | +5 pts | Par achat (V3+) |

### Extrait déplacé de V1 : Bas-Fonds (V3)

| 0-99 | **Infâme** | Rouge + tête de mort | Bas-Fonds (V3) | Interdit HDV officiel |

### Extrait déplacé de V1 : V3.md (section Bas-Fonds

| 1 | ~~Avantages Infâmes détaillés~~ — **Voir V3.md (section Bas-Fonds & Marché Noir) (document dédié créé)** | ✅ |

### Extrait déplacé de V1 : `reputation.plot-purchase-bonus`

| `reputation.plot-purchase-bonus` | 5 | Int | Bonus achat parcelle Capitale |

### Extrait déplacé de V1 : Accès au Bas-Fonds et marché noir (V3)

- Accès au Bas-Fonds et marché noir (V3) — nécessite réputation individuelle Infâme ET appartenance à une faction d'alignement Infâme (voir V1.md (section FactionModule))

### Extrait déplacé de V1 : Accès parcelles

- Accès parcelles : **Zone de catégorie 1** — plots définis par le responsable (~2 semaines de farm)

### Extrait déplacé de V1 : Accès parcelles

- Accès parcelles : **Zone de catégorie 2** — plots définis par le responsable (~3 semaines de farm)

### Extrait déplacé de V1 : Accès parcelles

- Accès parcelles : **Zone de catégorie 3** — plots définis par le responsable (~3.5 semaines de farm)

### Extrait déplacé de V1 : Accès parcelles

- Accès parcelles : **Zone de catégorie 4** — plots définis par le responsable (~4 semaines de farm)

### Extrait déplacé de V1 : parcelles housing

| Tokens | Wipe prestige (250 tokens) + achat de parcelles housing | Argent réel (5€/100 tokens) OU farm en jeu |

### Extrait déplacé de V1 : parcelles housing

- Prix des parcelles housing


## Contenu V3 auparavant mélangé à V1

### Source V1 : Ligne : housing

- **Son logement** (plot housing) — perdu, items transférés au coffre Objets Perdus du nouveau personnage

### Source V1 : Ligne : housing

Tout item perdu (perte de plot housing, expiration de coffre de banque, autre contexte de perte) est automatiquement stocké **par joueur individuel** dans un coffre "Objets Perdus" dédié.

### Source V1 : Ligne : housing

- Items d'un plot housing perdu (inactivité 1 mois)

### Source V1 : Ligne : housing

- Kart, Pets, Coffre banque, Housing par catégorie

### Source V1 : Ligne : housing

| Zone housing | Cat. 1 | Cat. 2 | Cat. 3 | Cat. 4 |

### Source V1 : Ligne : housing

#### Housing (Capitale)

### Source V1 : Ligne : housing

#### Housing (Capitale)

### Source V1 : Ligne : housing

#### Housing (Capitale)

### Source V1 : Ligne : housing

#### Housing (Capitale)


---

## Prestige — extraits techniques historiques déplacés de V1

### Wipe personnage — Rang de prestige

Le wipe personnage peut être utilisé par le joueur **sur lui-même uniquement** pour passer un rang de prestige.

```
Le joueur garde :
  -> XP de compte (niveau de compte, achievements)
  -> Achats Tebex (skins, rangs VIP)

Le joueur repart à zéro sur :
  -> Tout le reste (argent, factions, connexions plugins)
```

---


### Rang de Prestige — Arbre de compétences

#### Conditions pour wiper et obtenir un point de prestige

Deux chemins possibles — au choix du joueur :

```
OPTION 1 — Wipe volontaire :
  -> 250 tokens accumulés
  -> Niveau de compte : 10 / 20 / 30 / 40 / 50, puis tous les 5 niveaux au-delà
  -> Wipe complet du personnage (XP compte et achats Tebex conservés)

OPTION 2 — Mort RP :
  -> Le joueur en fait la demande VIA TICKET (confirmé, pas de contact direct GM)
  -> Le GM valide et orchestre la scène de mort RP
  -> Wipe complet du personnage (XP compte et achats Tebex conservés)

Récompense (dans les deux cas) :
  -> +1 point de prestige à attribuer dans l'arbre
```

> Chaque palier de niveau (10, 20, 30, 40, 50, puis 55, 60, 65...) est une **nouvelle occasion** de wiper — à chaque fois : 250 tokens + avoir atteint le niveau requis. Un joueur qui wipe à chaque palier possible accumule donc régulièrement des points de prestige au fil de sa progression.

#### Fonctionnement de l'arbre

- Chaque point de prestige s'attribue à **UNE seule branche** parmi 7 disponibles
- Le choix est **définitif** — sauf si le joueur paie **25 tokens** pour redistribuer un point
- Les points s'accumulent à chaque wipe (cumulatifs, jamais perdus)
- **Choix cornélien voulu** : avec seulement 5 points aux premiers paliers (10 à 50), impossible de tout maximiser — chaque joueur doit définir une identité de build

#### Les 8 branches — Détail complet

**Règle générale : +5% par point investi**, sauf Robustesse (cœurs) et Prospérité (mécanique propre). **Toutes les branches sont plafonnées à 3 points**, sauf Prospérité qui est illimitée.

| Branche | Effet par point | Maximum | Profil de joueur visé |
|---|---|---|---|
| **Richesse** | +5% sur revenus passifs + ventes | +15% (3 pts) | Économiste, marchand |
| **Savoir** | +5% sur l'XP de compte gagné | +15% (3 pts) | Progression de compte rapide |
| **Endurance** | -5% de consommation de faim | -15% (3 pts) | Explorateur, joueur solo longue session |
| **Robustesse** | +1 cœur par point | +3 cœurs max (3 pts) | Combattant, tank |
| **Combat (PvP)** | +5% dégâts infligés en PvP | **+5% max — 1 point seulement** | Guerrier, chasseur (event Traque) — gardé volontairement limité pour l'équilibre PvP |
| **Chasse (PvE)** | +5% dégâts infligés sur mobs/PvE | +15% (3 pts) | Chasseur, farmeur de mobs |
| **Charisme** | +5% sur tous les gains/pertes de réputation | +15% (3 pts) | Accélère l'alignement (Légendaire OU Infâme) |
| **Prospérité** | +10% de l'argent du joueur reversé après chaque wipe | **Illimité — pas de plafond** | Cashback sur le wipe lui-même |

> **Combat (PvP) plafonné à 1 seul point** (contrairement aux autres branches à 3) — un bonus de dégâts PvP trop élevé via la progression prestige casserait l'équilibre des combats entre joueurs. Chasse (PvE) reste sur la règle commune à 3 points, sans ce risque d'équilibre.

#### Archétypes de Réincarnation — Idée en suspens (peut-être abandonnée)

> ⚠️ **Non décidé.** Cette idée n'est pas confirmée pour développement — elle pourrait ne jamais être implémentée. Documentée ici uniquement pour mémoire si le sujet est repris plus tard.

**Concept envisagé** : plutôt que de présenter le prestige comme une pure allocation de %, habiller chaque combinaison de branches en **archétype narratif** (ex: "Le Marchand", "Le Vétéran", "L'Érudit") — un titre affiché sur le profil du joueur, choisi à chaque wipe.

```
Principe envisagé :
  -> Le joueur choisit un NOUVEL archétype à chaque wipe
  -> L'archétype affiché (profil, RP) est REMPLACÉ à chaque nouvelle vie
  -> Les points de prestige (bonus chiffrés) restent CUMULATIFS,
     jamais perdus, peu importe l'archétype choisi
```

**Pourquoi c'est en suspens** : ajoute une couche de présentation RP intéressante mais non essentielle au fonctionnement du système — les 9 branches actuelles fonctionnent très bien sans cet habillage. À reprendre seulement si le temps/besoin le justifie.

```
Au moment du wipe (peu importe l'option choisie — volontaire ou mort RP) :
  -> Le joueur reçoit 10% x (nombre de points en Prospérité)
     de l'argent qu'il possédait juste avant le wipe
  -> Cet argent est reversé APRÈS le wipe (sur le nouveau personnage)

Exemple :
  3 points en Prospérité, le joueur avait 500 000¢ avant de wiper
  -> Reçoit 30% x 500 000¢ = 150 000¢ après le wipe
```

> Prospérité n'a pas de plafond de points car elle ne devient utile qu'au moment du wipe suivant — investir massivement dedans est un pari sur l'avenir, pas un bonus immédiat comme les autres branches. Un joueur peut choisir de sacrifier toute utilité immédiate pour maximiser cette branche.

#### Exemples de builds — Illustration des choix cornéliens

```
Build "Magnat" (économique pur) :
  3 points en Richesse -> +15% sur tous les revenus

Build "Vétéran" (combat + survie) :
  3 points Robustesse (+3 cœurs) + 3 points Combat (+15% dégâts)
  (nécessite d'avoir accumulé 6 points au total)

Build "Cashback" (pari sur le prochain wipe) :
  Tous les points en Prospérité -> gros retour d'argent à chaque wipe futur
  Aucun bonus immédiat, mais rentable sur la durée si le joueur wipe souvent

Build "Ambitieux" (réputation) :
  3 points en Charisme -> atteint Légendaire ou Infâme
  bien plus vite que la normale

Build "Spécialiste Métier" (progression métier) :
```

> Avec un plafond de 3 points par branche (sauf Prospérité), un joueur doit répartir ses points sur plusieurs branches dès qu'il dépasse 3 points au total — ça force la diversification naturellement, sans règle spéciale nécessaire comme avant pour Robustesse.

#### Archétypes de réincarnation — EN SUSPENS, pas confirmé

> ⚠️ **Idée non validée pour développement — sera peut-être abandonnée.** Documentée ici pour mémoire si le sujet est repris plus tard.

Concept envisagé : plutôt que d'afficher les branches/% bruts au joueur, habiller chaque choix de prestige d'un **titre narratif de réincarnation** (ex : "Le Marchand", "Le Vétéran", "L'Érudit"), visible sur le profil (`/profil`) pour renforcer l'immersion RP.

```
Fonctionnement envisagé :
  -> À chaque wipe, le joueur choisit un NOUVEL archétype/titre
  -> Le titre affiché REMPLACE l'ancien (représente l'identité de la vie actuelle)
  -> Les points de prestige investis restent CUMULATIFS et ne sont
     jamais perdus, peu importe l'archétype choisi à chaque vie
```

> Objectif si implémenté : déplacer la décision du joueur de "j'optimise mon build" vers "je choisis qui je redeviens" — sans toucher au système de points déjà calibré.

---


---

## Réputation — extensions V3

- **Classement de réputation** (distinct du classement des Groupes par Puissance et du futur classement des Nations V7).
- **Votes associés aux Groupes** : leur effet éventuel sur la réputation, les plafonds, commandes et déclencheurs doivent être détaillés ; ne pas les ranger sous le classement de réputation.
- Étendre le noyau V2 selon une répartition des commandes et des actions validée. Le catalogue historique exact est dans [le brouillon ReputationModule](../Drafts/ReputationModule_historique_a_ventiler.md) ; ne pas transformer toutes les fonctions historiques en exigences V3 sans arbitrage.
- Mariage, tokens/prestige et Rubies/casino : périmètre fonctionnel confirmé V3, détails historiques conservés dans les [extraits hors V1](../Drafts/Fonctionnalites_hors_V1_a_planifier.md) ; le prestige détaillé est reproduit ci-dessus.
- VIP hors Housing : conserver les répartitions historiques provisoirement, sans activer le Housing avant V4.

## Activités commerciales RP des Organisations — facilités V3 à trier

Une « entreprise » n’est pas un type d’entité ni une classe d’activité imposée. Les Organisations peuvent pratiquer ces activités en RP dès qu’elles existent. Des facilités sont envisagées en V3, mais **aucune liste d’outils V3/V4 n’a été décidée fonction par fonction** ; voir [registre des décisions](../Specifications/Decisions_Versions_2026-09-23.md). Les rôles, permissions, banque/coffre et journaux fondamentaux sont V1 et ne sont pas réimplémentés ici.
