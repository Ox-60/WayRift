# NationModule historique — V6/V7, NON directement implémentable

> Extrait exact du CDC V1 avant correction, conservé pour spécifier V6/V7. Les décisions de version priment : création officielle + commerce Nation/Organisation V6 ; puissance et émissaires V7 ; les autres fonctionnalités historiques exigent validation individuelle.

## Calibration des mondes — hypothèses historiques

Ces calculs ne fixent aucune fonctionnalité supplémentaire du socle V6. Ils restent à examiner lors de la définition des achats et capacités Nation.

| Acquisition | Prix fixe | Référence de calibration |
|---|---:|---|
| Monde plat | 1 590 000 ¢ | 35 actifs sur 50 membres, 10 h de farm/sem chacun, 50 % des revenus, ~6 semaines |
| Monde généré | 1 990 000 ¢ | Même référence, ~7,5 semaines |
| Monde importé | 2 650 000 ¢ | Même référence, ~10 semaines |
| Monde custom | 3 710 000 ¢ | Même référence, ~14 semaines |



**Vérification mondes :** 35 × 10 × 1 513 × 50 % = 264 775 ¢/semaine. Six semaines donnent 1 588 650 ¢ ≈ 1 590 000 ¢. Les autres montants sont des arrondis des durées cibles. La mention « 50 membres actifs » dans certains renvois V1 doit se lire **50 membres dont 35 actifs**.

L'ancienne formule du prix d'une place supplémentaire correspond à 10 % du revenu hebdomadaire ; sa reprise reste à décider. Les rendements et formules générales se trouvent dans [EcoModule V1](../CDC/V1.md).

## CDC — NationModule

> Système **séparé** du FactionModule (Groupe/Organisation). Les Nations ont leurs propres mécaniques, leur propre classement (Tier), et sortent du système Puissance/Alignement classique. Voir CDC_Gameplay_Layers.md pour la justification structurelle complète (pourquoi les Nations ont un gameplay différent).

---

### Passage en Nation

- **Jamais obligatoire.** Une Organisation (simple ou avancée) peut rester à ce palier indéfiniment.
- Transition **via ticket staff, quand la faction le décide** — aucune promotion automatique.
- **Aucun minimum de membres requis** pour devenir Nation — seules les conditions standard s'appliquent (ressources + argent + ticket staff). Une faction de 30 joueurs peut devenir Nation si elle remplit ces conditions.
- Le ticket doit **avertir explicitement** le joueur/la faction du changement de gameplay (voir CDC_Gameplay_Layers.md — avertissement obligatoire).

---

### Relique de Fondation

> ✅ Validé par Ox : "Une Relique de fondation donnée à chaque nation à sa création. J'aime bien." — uniquement la relique par nation ; l'extension "objets uniques serveur avec vol/historique consultable" est une piste proposée par Claude, jamais validée, à exclure tant que non confirmée.

Chaque nation reçoit une **Relique de Fondation** à sa création. Détails d'implémentation (item, effet éventuel, affichage) à définir.

---

### Capacité de membres

- **Capacité de base : 75 membres, gratuite**
- **Extension payante : jusqu'à 100 membres maximum** — chaque place au-delà de 75 s'achète avec de l'argent
- **100 = plafond absolu**, jamais un seuil obligatoire à atteindre
- **Prix par place supplémentaire : 10% du revenu hebdomadaire de la faction** (au moment de l'achat — le prix suit donc la richesse actuelle de la Nation)

---

### Un joueur = une seule Nation maximum

Un joueur peut appartenir à 2 factions maximum (règle générale). Mais si **les deux** factions d'un joueur deviennent Nation (simultanément ou l'une après l'autre), le joueur est **automatiquement éjecté de la dernière faction à avoir franchi le palier Nation**.

```
Exemple :
  Joueur membre du Groupe A et de l'Organisation B
  -> Organisation B devient Nation en premier : le joueur reste dans les deux
  -> Groupe A devient Nation ensuite : le joueur est éjecté du Groupe A/Nation
     (la dernière transition perd le joueur)
  -> Le joueur ne peut jamais cumuler l'appartenance à 2 Nations
     (empêche l'accumulation de bonus Nation)
```

---

### Mondes de Nation — Prix fixe selon 50% de la trésorerie collective

**Prix FIXE, calculé sur une référence de 50 membres actifs** (peu importe la taille réelle de la nation — un plus grand nombre de membres atteint le prix plus vite, un plus petit nombre met plus de temps).

```
Référence : 50 membres (35 actifs après -30% inactifs)
Revenu collectif hebdomadaire : 529 550¢/semaine (farm modéré, 10h/sem/membre)
Part dédiée au fonds monde : 50% du revenu = 264 775¢/semaine

Coût monde = 50% x (35 actifs x 10h/sem x ¢/h farm modéré) x semaines cibles
```

| Type de monde | Semaines cibles (@ 50 membres) | Prix fixe |
|---|---|---|
| Monde plat | 6 semaines | **1 590 000¢** |
| Monde généré (Seed) | 7.5 semaines | **1 990 000¢** |
| Monde importé | 10 semaines | **2 650 000¢** |
| Monde custom (WorldPainter) | 14 semaines | **3 710 000¢** |

#### Temps réel selon la taille de la nation (prix fixe, ne change pas)

| Taille de nation | Monde plat | Monde généré | Monde importé | Monde custom |
|---|---|---|---|---|
| 30 membres (21 actifs) | 10.0 sem | 12.5 sem | 16.7 sem | 23.4 sem |
| 50 membres (35 actifs) — référence | 6.0 sem | 7.5 sem | 10.0 sem | 14.0 sem |
| 75 membres (52 actifs) | 4.0 sem | 5.1 sem | 6.7 sem | 9.4 sem |


---

### Guerres KOTH — Réservées aux Nations

- Nations uniquement — validées et suivies par un GM
- GM lance chaque manche avec une commande
- **1 manche gagnée = 1 point. Premier à 3 points gagne.**
- Si défaite écrasante : GM peut déclencher une attaque directe de la ville perdante
- 1 position par monde : monde de l'attaquant, monde du défenseur, monde neutre

---

### Puissance Nation — principe V1, pondération à requalifier

Le classement compétitif des Nations est prévu ici, distinct de la Puissance et de l’Alignement des Groupes/Organisations. La formule historique dépend de ressources de versions futures et ne doit pas être implémentée telle quelle en V1. Sa source intégrale figure dans `../Drafts/Fonctionnalites_hors_V1_a_planifier.md`. Une formule limitée aux systèmes V1 doit être validée avant développement. Aucun coefficient nouveau n’est inventé.

### Commandes

| Commande | Description | Permission | Nœud |
|---|---|---|---|
| `/nation buyslot` | Achète une place membre supplémentaire (10% revenu hebdo) | chef/responsable | `wayrift.nation.buyslot` |
| `/nation top` | Classement des Nations par Puissance Nation | joueur | `wayrift.nation.top` |
| `/gm war activate <n1> <n2>` | Active physiquement la guerre KOTH | GM | `wayrift.nation.admin.war` |
| `/gm nation validate <nom>` | Valide le passage en Nation après ticket | admin | `wayrift.nation.admin.validate` |

---

### Configuration

| Variable | Défaut | Type | Description |
|---|---|---|---|
| `nation.base-capacity-free` | 75 | Int | Membres gratuits inclus |
| `nation.max-capacity` | 100 | Int | Plafond absolu (avec places payantes) |
| `nation.slot-price-percent` | 10 | Int | % du revenu hebdo pour 1 place supplémentaire |
| `nation.world-reference-members` | 50 | Int | Référence pour le calcul du prix des mondes |
| `nation.world-dedication-percent` | 50 | Int | % du revenu collectif dédié au fonds monde |
| `nation.power-uncapped` | true | Boolean | Confirme l'absence de plafond sur la Puissance Nation |

---

### Points ouverts

| # | Point | Priorité |
|---|---|---|
| 1 | ~~Pondération Puissance Nation~~ — **Résolu, formule normalisée validée par simulation** | ✅ |
| 2 | ~~Fréquence de la Saison Nation~~ — **Résolu : 3 mois** | ✅ |
| 3 | ~~Mécaniques de diplomatie inter-nations~~ — **Résolu : par leurs propres moyens (déplacement) + sommets GM**, pas de système dédié | ✅ |

---

### Dépendances & Liaisons — Équilibrage

⚠️ **Les prix des mondes de Nation (1.59M à 3.71M¢) sont calculés à partir des taux de farm de V1.md (section EcoModule)** (référence 50 membres actifs, farm modéré, 50% du revenu dédié). C'est la dépendance la plus lourde du document — toute modification des prix de blocs/minerais dans EcoModule invalide ces montants.

⚠️ **Le prix des places supplémentaires (10% du revenu hebdo) dépend aussi de EcoModule** — même chaîne de calcul.

- **V1.md (section EcoModule)** — Source du calcul des prix des mondes ET des places supplémentaires (dépendance directe et lourde)
- **V1.md (section FactionModule)** — Palier précédent (Organisation), condition de transition
- **V1.Gameplay_Layers.md** — Pilier de design justifiant le fonctionnement séparé des Nations
- **V1.md (section ReputationModule)** — Puissance Nation intègre la réputation cumulée des membres — si l'échelle de réputation change, revérifier le poids de ce facteur

---


---
