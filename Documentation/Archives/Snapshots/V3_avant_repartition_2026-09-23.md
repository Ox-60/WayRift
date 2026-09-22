# CDC — V3 — Suprématie

> Document consolidé — un seul fichier par version du serveur. Regroupe tous les CDC de modules ciblant cette version. Fusion réalisée le 16 septembre 2026 (voir Devlog).

## Sommaire

- [Housing & Parcelles](#housing--parcelles)
- [QuarryModule](#quarrymodule)
- [Bas-Fonds & Marché Noir](#bas-fonds--march-noir)

---

## CDC — Housing & Parcelles (V3)

> Le système de housing arrive en V3. Les parcelles sont situées dans la Capitale.

---

### Concept

Les joueurs peuvent acheter ou louer des **plots** (parcelles de terrain) dans la Capitale pour y construire librement. Les plots sont délimités physiquement par le responsable builder selon les catégories.

---

### Catégories de plots — 4 niveaux

| Catégorie | Accessible dès | Taille | Prix |
|---|---|---|---|
| Catégorie 1 | Joueur | Définie par le builder | 30 000¢ |
| Catégorie 2 | VIP | Définie par le builder (plus grand) | 45 000¢ |
| Catégorie 3 | VIP+ | Définie par le builder (plus grand encore) | 55 000¢ |
| Catégorie 4 | VIP Premium | Définie par le builder (la plus grande) | 60 000¢ |

> Chaque rang VIP a désormais sa propre catégorie de housing dédiée (mapping 1:1). Prix calibrés sur ~2 à 4 semaines de farm modéré (10h/semaine).

---

### Paiement

Les plots (achat ou location) sont payables en **¢ (Oboles)** ou en **Tokens**.

---

> Modèle économique et paramètres canoniques : [Specifications/Economie/Modele_Economique.md](../Specifications/Economie/Modele_Economique.md). Les deux modes, achat **et** location, sont confirmés.

### Achat vs Location

Location : **15% du prix d'achat, par semaine**.

| Catégorie | Prix d'achat | Location/semaine | % revenu hebdo (farm modéré) | Rentable après |
|---|---|---|---|---|
| Catégorie 1 | 30 000¢ | 4 500¢/sem | 28% | ~6.7 semaines |
| Catégorie 2 | 45 000¢ | 6 750¢/sem | 43% | ~6.7 semaines |
| Catégorie 3 | 55 000¢ | 8 250¢/sem | 52% | ~6.7 semaines |
| Catégorie 4 | 60 000¢ | 9 000¢/sem | 57% | ~6.7 semaines |

> Taux choisi après comparaison avec 20% (jugé trop élevé — jusqu'à 76% du revenu hebdo en Cat.4). À 15%, la location reste un choix viable sur plusieurs semaines avant que l'achat devienne clairement avantageux.

---

### Gestion technique des plots

- Plots gérés par un **plugin de gestion de plots existant** (pas de dev custom pour la protection de zone) — empêche toute dégradation du terrain autour du plot
- **Taille maximum : 16×16 blocs** (un plot par chunk) — définie à la création de chaque plot par le responsable builder
- Durée de location : **par semaine** (renouvelable)

### Inactivité

- Inactivité de **1 mois** → perte du plot automatique
- Le joueur est notifié avant la perte
- Items restants dans le plot : automatiquement transférés dans le **coffre "Objets Perdus"** du joueur (voir V1.md (section PlayerModule)) — récupérables à tout moment, sans limite de temps

---

### Achat d'une parcelle — Réputation

Acheter une parcelle en Capitale rapporte **+5 pts de réputation** (action positive unique par achat).

---

### Règles confirmées

- **Revente de plot entre joueurs : IMPOSSIBLE.** Un plot ne peut pas être transféré/vendu à un autre joueur — uniquement acheté ou loué directement auprès du système.
- **Construction interdite en dehors des plots.** Les joueurs ne peuvent bâtir que dans les limites de leur plot (16×16 max).

### Points ouverts

Aucun point ouvert restant.

---

### Dépendances & Liaisons — Équilibrage

⚠️ **Les prix des plots (30k-60k¢) et de la location (15%/semaine) sont calculés à partir des taux de farm de V1.md (section EcoModule)** (farm modéré, X semaines cibles par catégorie). Si les prix de blocs/minerais changent, ces montants doivent être recalculés.

- **V1.md (section EcoModule)** — Source du calcul des prix de plots et location (dépendance directe)
- **V1.md (section Tebex & Rangs VIP)** — Catégories de plots liées aux rangs VIP (mapping 1:1), paiement en tokens
- **V1.md (section PlayerModule)** — Coffre Objets Perdus en cas de perte de plot
- **V1.md (section ReputationModule)** — Achat de parcelle donne +5 points de réputation

---

*WayRift — V3 — Confidentiel*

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
