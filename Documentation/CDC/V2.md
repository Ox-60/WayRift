# CDC — V2 — Rébellion

> Document consolidé — un seul fichier par version du serveur. Regroupe tous les CDC de modules ciblant cette version. Fusion réalisée le 16 septembre 2026 (voir Devlog).

## Réputation — noyau minimal V2 (périmètre confirmé, détail à concevoir)

- Lancement d’un noyau du plugin Réputation, alimentable notamment par les données fiscales enregistrées en V1.
- Consultation **ordinaire** et commandes administratives V2, distinctes de la consultation des logs pour la modération déjà V1. La liste et les permissions de chaque commande exigent validation technique.
- Les votes **relèvent des Groupes** et le classement relève de la **réputation** : extension V3, ne pas confondre ces deux mécanismes.
- Le plugin Réputation devra pouvoir **lire les logs de modération** pour le traitement des sanctions. « Toxicité » signifie ici ce rattachement aux sanctions, **pas un second score caché confirmé**. Schéma, effets, seuils et moment d’activation détaillé encore ouverts.
- Les spécifications historiques complètes de score, actions, barèmes et commandes ont été sauvegardées dans [ReputationModule_historique_a_ventiler.md](../Drafts/ReputationModule_historique_a_ventiler.md) et [la spécification transversale](../Specifications/ReputationModule.md). Ne pas implémenter leurs extensions V3/Nation par défaut dans le noyau V2.

---

## Sommaire

- [MetiersModule](#metiersmodule)

---

## CDC — MetiersModule (V2)

> Plugins : **AdvancedJobs** + **AdvancedSkills**. Progression naturelle par la pratique — pas de points à dépenser, le niveau reflète l'activité réelle du joueur.

### ⚠️ EN DISCUSSION — Structure Expertise (non décidé)

> Ce qui suit est en cours de réflexion côté équipe Ox — **rien n'est validé**, à ne pas développer avant confirmation explicite.

#### Piste envisagée — Métiers multiples + 1 seule Expertise active

```
Nombre de métiers accessibles simultanément :
  Joueur standard : 2 métiers max
  VIP             : 3 métiers max
  VIP Premium     : 4 métiers max

MAIS : 1 seule EXPERTISE active à la fois, tous métiers confondus
  -> Changement d'expertise possible uniquement toutes les 2 semaines

Chaque métier serait divisé en 2 parties :
  - Partie COMMUNE : toujours accessible sans restriction
  - Partie EXPERTISE : vraie spécialisation (ex: Assassin/Éclaireur/Guerrier
    pour la branche Guerre) — verrouillée sur un seul métier à la fois
```

#### Compatibilité Expertise ↔ AdvancedSkills — Techniquement faisable

AdvancedJobs supporte les conditions via PlaceholderAPI (confirmé officiellement). Si AdvancedSkills expose des placeholders de niveau par compétence, l'accès à une Expertise pourrait être conditionné à un niveau minimum AdvancedSkills (ex: Expertise Guerrier débloquée seulement si Swords ≥ niveau 20).

#### Personnalisation du plugin — Confirmée possible

AdvancedSkills annonce officiellement "Create Your Own Skills" — création de compétences entièrement custom possible (noms, icônes, courbes de progression, Talents), au-delà des 14 compétences natives, via son moteur d'effets/déclencheurs/conditions.

#### Exemples de développement compétence ↔ métier

| Compétence (AdvancedSkills) | Métier lié | Talents envisageables |
|---|---|---|
| Herbalism | Herboriste (Culture) | Identification rapide plantes rares, récolte doublée, pousse accélérée |
| Alchemy | Médecin/Occultiste (Mysticisme) | Brassage plus rapide, potions plus puissantes, effet bonus aléatoire |
| Acrobatics | Assassin/Éclaireur (Guerre) | Réduction dégâts de chute, esquive rapide ("roll"), déplacement furtif |

---

### Rôle des deux plugins — Clarification technique

Ces deux plugins ont des rôles **différents et complémentaires**, pas redondants :

| Plugin | Rôle | Noms |
|---|---|---|
| **AdvancedJobs** | Système de métiers/jobs — gagner de l'argent en pratiquant une profession | **Entièrement personnalisable** — pas de noms fixes imposés par le plugin. Nos métiers (Médecin, Assassin, Mécanicien...) sont construits ici via des actions configurées |
| **AdvancedSkills** | Système de compétences RPG — 14 compétences natives qui montent en niveau passivement et débloquent des Talents | **Noms fixes imposés par le plugin** (voir tableau ci-dessous) |

#### Les 14 compétences natives d'AdvancedSkills

| Compétence | Catégorie | Lien avec nos métiers custom |
|---|---|---|
| Mining | Récolte | Mineur (Artisanat) |
| Excavation | Récolte | Mineur (Artisanat) |
| Fishing | Récolte | Pêcheur (Culture, V3+) |
| Herbalism | Récolte | Herboriste (Culture, V3+) |
| Woodcutting | Récolte | — (pas de métier bois dédié actuellement) |
| Swords | Combat | Guerrier (Guerre) |
| Axes | Combat | Guerrier (Guerre) |
| Archery | Combat | Éclaireur (Guerre) |
| Crossbow | Combat | Éclaireur (Guerre) |
| Trident | Combat | Guerrier (Guerre) — contexte aquatique |
| Defense | Combat | Guerrier, Robustesse (Guerre) |
| Acrobatics | Utilitaire | Assassin, Éclaireur (Guerre) — furtivité/agilité |
| Alchemy | Utilitaire | Médecin, Occultiste (Mysticisme) |
| Elytra | Utilitaire | — (pas de métier vol dédié actuellement) |

> **AdvancedSkills tourne en arrière-plan pour tous les joueurs**, indépendamment du métier choisi via AdvancedJobs — un Guerrier montera naturellement Swords/Axes/Defense en combattant, un Mineur montera Mining/Excavation en minant. Les deux systèmes se renforcent mutuellement sans être redondants : AdvancedJobs = identité de métier + revenus, AdvancedSkills = compétence physique/technique qui en découle naturellement.

---

### Feuille de route — Ce qui est nécessaire quand

#### Saison 2 — Requis
- Les 4 branches de métiers de base (Mysticisme, Guerre, Artisanat, Culture) + Divers
- Progression par la pratique, sans système de spécialisation complète

#### Saison 3+ — Spécialisations complètes
- Les branches deviennent incomplètes intentionnellement en V2/V3 — finalisation en V6 (voir Roadmap générale)

---

### Principe de progression

```
Pas de points à dépenser — le niveau de métier reflète l'activité réelle :
  Miner -> monte le niveau Mineur
  Pêcher -> monte le niveau Pêcheur
  Soigner -> monte le niveau Médecin
  etc.
```

---

### Arbre des métiers — 5 branches

| Branche | Métier de base | Spécialisation 1 | Spécialisation 2 | Spécialisation 3 |
|---|---|---|---|---|
| **Mysticisme** | — | Médecin/Clerc (soins, revive) | Occultiste/Nécromancien (poisons, malédictions) | — |
| **Guerre** | — | Assassin (furtivité, rapidité) | Éclaireur (vision, archerie, agilité) | Guerrier (force, robustesse) |
| **Artisanat** | Mineur (base minage) | Mécanicien (machines, quarries — V3, voir V3.md (section QuarryModule)) | Canalisateur (redstone avancée) | Forgeron (forge, armes, armures) |
| **Culture** | — | Herboriste (plantes, drogues — V3+) | Agriculteur (nourriture, céréales) | Pêcheur (pêche, poissons rares — V3+) |
| **Divers** | Horloger | Contrôle d'un Pantin NPC, vote nuit | — | — |

> Herboriste et Pêcheur nécessitent V3+ pour leurs mécaniques complètes (drogues, poissons rares) — accessibles dès V2 en version basique.

#### Herboriste — Items additionnels

> ✅ Validé par Ox (idée propre).

L'Herboriste fabrique aussi des items pour d'autres fonctions — ex. une lame empoisonnée pour l'Assassin.

---

### Lien avec la Recherche de Nation (V5+)

Voir V5.md (section Recherche de Faction) — la branche Économie de la Recherche de Nation peut débloquer un accès anticipé ou des bonus à certains métiers, mais ce lien reste à détailler une fois le système de Recherche calibré.

---

### Points ouverts

| # | Point | Priorité |
|---|---|---|
| 1 | Capacités exactes par métier et spécialisation (que fait concrètement un Assassin vs un Guerrier ?) | Haute |
| 2 | Prérequis de progression (niveau minimum pour accéder à une spécialisation ?) | Haute |
| 3 | Cap de niveau par métier | Moyenne |
| 4 | ~~Cumul de métiers~~ — **En discussion côté équipe** (piste : 2/3/4 métiers selon rang + 1 seule Expertise active, voir section dédiée ci-dessus) | En attente équipe |

---

### Dépendances & Liaisons

- **Organisations V1** — les métiers peuvent soutenir leurs activités RP. Aucun « type d’entreprise » obligatoire ni module Entreprise autonome n’est validé ; outils éventuels à arbitrer individuellement entre V3/V4.
- **Réputation V2/V3** — Pêcher donne un bonus de réputation, nécessite le métier Pêcheur (V3+)
- **Recherche Nation historique, sans version de livraison confirmée** — Lien potentiel entre Recherche de Nation et progression métier, à détailler

---

*WayRift — V2 — Confidentiel*

---

## Exigences reclassées depuis V1 — provenance conservée

### Extrait déplacé de V1 : V2+ : alerte

V2+ : alerte envoyée uniquement aux Médecins de la faction

### Extrait déplacé de V1 : V2+ : uniquement les Médecins

> V2+ : uniquement les Médecins (LuckPerms rang medecin).

### Extrait déplacé de V1 : métiers/skills

| **Intelligence** | +5% sur l'XP de personnage gagné (métiers/skills) | +15% (3 pts) | Spécialisation métier rapide |

### Extrait déplacé de V1 : métiers 15%

3 points en Intelligence -> monte ses métiers 15% plus vite
