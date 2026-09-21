# CDC — V1 — Construction

> Document consolidé — un seul fichier par version du serveur. Regroupe tous les CDC de modules ciblant cette version. Fusion réalisée le 16 septembre 2026 (voir Devlog).

## Sommaire

- [Architecture Technique](#architecture-technique)
- [WorldModule](#worldmodule)
- [PortalModule](#portalmodule)
- [PlayerModule](#playermodule)
- [FactionModule](#factionmodule)
- [NationModule](#nationmodule)
- [EcoModule](#ecomodule)
- [ReputationModule](#reputationmodule)
- [DisplayModule](#displaymodule)
- [Entreprises](#entreprises)
- [Permissions & Grades](#permissions--grades)
- [Events GM](#events-gm)
- [Tebex & Rangs VIP](#tebex--rangs-vip)

---

## CDC — Architecture Technique

> Décisions structurantes confirmées pour le développement. Document central référencé par tous les autres CDC.

---

### Décisions confirmées

| Décision | Choix |
|---|---|
| Structure du plugin | **Un seul plugin, modulaire** (modules internes Java, pas de plugins séparés) |
| Base de données | **MySQL** |
| Versionning du code | **GitHub** |
| Versionning de la documentation | GitHub (déjà en place — repo Ox-60/WayRift) |

> Le reste des décisions techniques (équipe de dev assignée, framework GUI, dimensionnement serveur cible, resource pack) sera précisé au fil du temps, pas encore tranché.

---

### Interconnexion des modules — Bus d'événements interne

Puisque c'est **un seul plugin modulaire**, les modules ne communiquent pas via une API externe mais en interne. Approche recommandée : **bus d'événements interne**, sur le modèle des events Bukkit natifs.

```
Exemple :
  EcoModule déclenche un événement interne "PurchaseCompletedEvent"
  ReputationModule écoute cet événement et ajuste la réputation
  -> EcoModule n'a pas besoin de connaître ReputationModule directement

Avantages :
  - Modules faiblement couplés — plus faciles à maintenir/tester séparément
  - Ajouter un nouveau module qui réagit à un événement existant
    ne nécessite pas de modifier le module émetteur
```

> À confirmer avec l'équipe de dev une fois assignée — alternative possible : appels directs entre modules si le bus d'événements est jugé trop complexe pour la taille de l'équipe.

---

### Convention MySQL — Principes de base

- Une table par module principal (`wayrift_factions`, `wayrift_reputation`, `wayrift_claims`, etc.)
- UUID joueur comme clé de référence standard (pas pseudo, qui peut changer)
- Horodatage (`created_at`, `updated_at`) sur les tables à historique (logs, transactions, variations de réputation)

> Schéma détaillé table par table — à faire une fois le développement lancé, pas nécessaire au stade actuel de conception.

---

### Dépendances & Liaisons

- **Tous les CDC** — ce document sert de référence transversale pour l'architecture générale
- **V1.Regle_Annulation_Generale.md** — la règle d'annulation s'applique dans ce cadre technique
- Chaque CDC individuel garde ses propres nœuds de permission (`wayrift.<module>.<action>`) déjà définis

---

### Points ouverts

| # | Point | Priorité |
|---|---|---|
| 1 | Bus d'événements vs appels directs — à valider avec l'équipe de dev | Moyenne |
| 2 | Schéma MySQL détaillé (tables, champs, index) | Basse — au moment du dev |
| 3 | Framework GUI (Bukkit natif vs librairie type Triumph-GUI) | Basse |
| 4 | Dimensionnement cible (nombre de joueurs simultanés visé) | Moyenne |

---

*WayRift — V1 — Confidentiel*

---

## CDC — WorldModule

### Responsabilités

- Import mondes via formulaire staff (TaxCapital, type, propriétaire, avantages, inconvénients, commentaire GM)
- Régénération automatique terrain hors claim — chaque mardi à 10h
- Gestion horaires monde minier (20h-23h, Jour 0 : 24h/24 pendant 48h)
- Intégration AxMines pour zones de farm régénérables
- Archivage des mondes inactifs
- API interne : `getTaxRate`, `isWorldOpen`, `getType`, `getOwner`, `getSpawn`

---

### Commandes

| Commande | Description | Permission | Nœud |
|---|---|---|---|
| `/wm import <dossier>` | Formulaire : TaxCapital, type, propriétaire, avantage, inconvénient, commentaireGM | staff | `wayrift.world.admin.import` |
| `/wm regenerate <monde>` | Force la régénération du terrain hors claim | staff | `wayrift.world.admin.regenerate` |
| `/wm archive <monde>` | Archive un monde (double confirmation) | staff | `wayrift.world.admin.archive` |
| `/wm info <monde>` | Paramètres + commentaire GM | GM | `wayrift.world.info` |
| `/wm list` | Liste tous les mondes avec statut | staff | `wayrift.world.list` |
| `/wm setmining <preset>` | Configure les minerais du monde minier pour la session | GM | `wayrift.world.admin.setmining` |
| `/wm day0 activate` | Mode Jour 0 (48h ouverture complète) | GM | `wayrift.world.admin.day0` |

---

### Configuration — worlds.yml

| Variable | Défaut | Type | Description |
|---|---|---|---|
| `worlds.regen-day` | TUESDAY | String | Jour de régénération terrain hors claim |
| `worlds.regen-time` | 10:00 | String | Heure de régénération |
| `worlds.mining-open-start` | 20:00 | String | Heure ouverture monde minier |
| `worlds.mining-open-end` | 23:00 | String | Heure fermeture monde minier |
| `worlds.mining-day0-hours` | 48 | Int | Durée Jour 0 (heures) |

---

### Dépendances & Liaisons

- **PortalModule** — les portails sont liés aux mondes gérés ici
- **NationModule** — les mondes de Nation sont créés via ce système

---

*WayRift — V3 — Confidentiel*

---

## CDC — PortalModule

### Responsabilités

- Gérer les 4 types de portails : Instable, Stable, Temporel, Faille
- 4 états joueur par monde : Habitant, Visiteur, Exilé, Banni
- Vérifications avant TP : banni, fermé, archivé
- Arrivée à 3 blocs aléatoires si joueur en Down/Coma


---

### Les 4 types de portails

| Type | Comportement | Usage | Lore |
|---|---|---|---|
| **Instable** | Se referme après le passage d'un joueur | Usage unique — disparaît après traversée | Portails brisés du multivers |
| **Stable** | Reste ouvert tant qu'il est activé | Navigation standard entre mondes (Multiverse-Core Nether Portals) | Portails réparés par les nations |
| **Temporel** | Accès permanent, sens unique (passé) | Monde minier uniquement | Le monde joueur est vide car son passé a été pillé |
| **Faille** | Créé par un joueur, durée limitée | Accès à un donjon (V5+) | Anomalie temporelle créée par la maîtrise du multivers |

---

### Portails en V1 sur la map

| Portail | Type | Statut | Destination |
|---|---|---|---|
| Portail monde minier | Temporel | Actif dès le début | Passé du monde joueur |
| Portail lore (x1-2) | Instable | Actif — se referme après passage | Map secrète (retour auto 5s) |
| Monolithe | Stable | Inactif → actif fin V1 par event GM | Capitale |

---

### Vérifications avant TP

```
Monde banni      -> REFUSÉ
Monde fermé      -> REFUSÉ
Monde archivé    -> REFUSÉ
Joueur Down/Coma -> AUTORISÉ, arrivée 3 blocs aléatoires autour du portail dest
```

---

### Commandes

| Commande | Description | Permission | Nœud |
|---|---|---|---|
| `/wtp <monde>` | TP direct vers le spawn d'un monde | GM/staff | `wayrift.portal.admin.tp` |
| `/capital` | TP direct vers la Capitale | GM/staff | `wayrift.portal.tp.capital` |
| `/portal link <a> <b>` | Crée le lien entre deux portails stables | admin | `wayrift.portal.admin.link` |
| `/portal ban <uuid> <monde>` | Bannit un joueur d'un monde | admin | `wayrift.portal.admin.ban` |
| `/portal faille create <joueur>` | Crée une faille pour un joueur sans item (GM event) | GM | `wayrift.portal.admin.faille` |

---

### Configuration

| Variable | Défaut | Type | Description |
|---|---|---|---|
| `portal.coma-arrival-radius` | 3 | Int | Rayon blocs arrivée si Down/Coma |
| `portal.adventure-mode-visitors` | true | Boolean | Mode Aventure pour les non-habitants |
| `portal.faille-duration-minutes` | 15 | Int | Durée d'une faille (portail ouvert pendant 15 min) |
| `portal.faille-no-exit` | true | Boolean | Impossible de sortir sauf via le portail de sortie initial |
| `portal.faille-craftable` | true | Boolean | Item Faille craftable par les joueurs (V5+) |

---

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

### Dépendances & Liaisons

- **WorldModule** — dépend des mondes déclarés pour créer les liaisons de portails
- **PlayerModule** — gestion de l'arrivée en Down/Coma à travers un portail

---

*WayRift — V3 — Confidentiel*

---

## CDC — PlayerModule

### Responsabilités

- Identité RP : nom unique, algorithme Levenshtein (distance ≤ 2 bloquée), serment obligatoire
- Cycle de vie : Down → Hôpital / Wipe / Revive GM via ReviveMe
- Profil visible selon droits (public, inspection, soi-même, staff)
- Inspection : SPYGLASS, dos, 2 blocs max, 90% inventaire aléatoire
- Wipe : suppression sélective connexions plugins sauf XP compte et achats
- Réputation 0-1200 via ReputationPlugin + LuckPerms (voir section ReputationModule)

---

### Mort & Coma

#### Avertissement
- Vie < 2 cœurs (4 HP) → effet visuel troublé (Blindness partiel)

#### Down / Coma
- Vie = 0 (toute cause — PvP ET mobs)
- Joueur **immobile** — ne peut pas se déplacer
- Inventaire **fouillable et volable** par tous

#### Notification faction
```
V1 : alerte envoyée à toute la faction
     -> Position approximative à ~150 blocs de la vraie position

V2+ : alerte envoyée uniquement aux Médecins de la faction
      -> Médecin le plus proche notifié en priorité
```

#### Revive par un collègue
```
1. Le collègue s'accroupit sur le joueur Down pendant 15 secondes
2. Le joueur en coma voit s'afficher :
   -> Coût : 250¢ débité sur son compte
   -> Lieu de respawn : position de sa mort (sur place)
   -> Bouton "Accepter le revive"
3. S'il accepte -> revive déclenché, respawn sur place

RÉPARTITION DES 250¢ :
  Joueur a >= 250¢  : 150¢ médecin + 100¢ Capitale
  Joueur a 150-249¢ : 150¢ médecin + reste à la Capitale
  Joueur a < 150¢   : tout au médecin + 0¢ Capitale
  -> Médecin payé en priorité, Capitale reçoit ce qui reste
```

> V1 : tous les joueurs peuvent reviver.
> V2+ : uniquement les Médecins (LuckPerms rang medecin).

#### Revive automatique — Hôpital
Un bouton s'affiche automatiquement après le délai. Il indique le coût actuel (dégressif) et la destination "Hôpital — Capitale".

| Horaire | Délai avant bouton | Coût immédiat | Coût après 2h (-50%) |
|---|---|---|---|
| 5h - 20h | 15 minutes | 450¢ | 225¢ |
| 20h - 5h | 1 heure | 750¢ | 375¢ |

- Dégressivité linéaire sur 2h
- Le joueur clique quand il veut après le délai
- Respawn à l'hôpital de la Capitale

#### Wipe
- Bouton disponible après **4 heures de coma** uniquement
- Double confirmation + message warning
- Pas de remboursement
- Supprime toutes les connexions plugins sauf XP compte et achats Tebex

#### Wipe — Ce que le joueur perd réellement

Le wipe (qu'il soit via coma, via 250 tokens + palier de niveau, ou via mort RP) fait perdre au joueur :
- **Son groupe/faction actuelle** — plus aucune appartenance
- **Son logement** (plot housing) — perdu, items transférés au coffre Objets Perdus du nouveau personnage
- **Toutes ses relations RP construites** — son ancienne identité "appartient" désormais à quelqu'un d'autre narrativement

```
Mécanique de reconnaissance partielle :
  Le joueur PEUT recroiser les mêmes joueurs qu'avant son wipe.
  Mais son ancienne vie ne lui appartient plus complètement :
  -> Un joueur peut dire "un de mes cousins m'a parlé de qui vous étiez"
  -> Mais ne peut PAS donner de détails précis sur certains sujets
  -> L'ancienne identité devient une rumeur floue, pas un accès direct
```

> **Intention de design** : le wipe est pensé pour pousser les joueurs à accepter la mort de leur personnage et à recommencer une nouvelle vie — plutôt que de s'accrocher indéfiniment au même personnage. Ça allonge la durée de vie du serveur en encourageant le renouvellement narratif plutôt que la stagnation.

#### Revive GM
- `/revive @joueur here` — revive direct sur place
- `/gm coma <uuid> <minutes>` — coma prolongé (event Traque)

#### Wipe staff
- `/wipe @joueur <raison>` — force un wipe

---

### Réputation

> ⚠️ **Correction de cohérence (16 septembre 2026)** : cette section contenait une ancienne échelle 0-100, remplacée depuis par l'échelle 0-1200 (voir Devlog Session 5 et suivantes). Le détail complet (seuils, actions, limites hebdomadaires, votes) vit désormais uniquement dans la section **ReputationModule** ci-dessous, pour éviter toute divergence entre deux copies. Ne pas dupliquer les seuils ici.

- **Tête de mort** : sur joueurs Infâmes (< 100, voir ReputationModule) via CustomNameplates + LuckPerms rank `infame`
- **Vote réputation** : payer ses impôts génère des votes attribuables à n'importe quel joueur (détail complet en section ReputationModule)

---

### Commandes

| Commande | Description | Permission | Nœud |
|---|---|---|---|
| `/profil [joueur]` | Affiche le profil selon les droits | joueur | `wayrift.player.profil` |
| `/wipe me` | Déclenche le wipe (double confirmation) | joueur | `wayrift.player.wipe` |
| `/player revive <uuid>` | Revive un joueur | GM | `wayrift.player.admin.revive` |
| `/player gm-block <uuid>` | Bloque le choix hôpital/wipe | GM | `wayrift.player.admin.gmblock` |
| `/player wipe <uuid> <raison>` | Force un wipe | admin | `wayrift.player.admin.wipe` |
| `/player setreputation <uuid> <val>` | Définit la réputation directement | admin | `wayrift.player.admin.setreputation` |

---

### Configuration

| Variable | Défaut | Type | Description |
|---|---|---|---|
| `player.rp-name-levenshtein-threshold` | 2 | Int | Distance similarité nom RP max |
| `player.wipe-block-days-min` | 3 | Int | Jours blocage min après wipe |
| `player.wipe-block-days-max` | 5 | Int | Jours blocage max après wipe |
| `player.down-warning-hearts` | 2 | Int | Cœurs restants déclenchant l'avertissement visuel |
| `player.reputation-weekly-gain-limit` | 150 | Int | Limite générale de variation hebdomadaire ; source canonique : Specifications/ReputationModule.md |
| `player.reputation-infame-threshold` | 100 | Int | Seuil Infâme (< 100) ; source canonique : Specifications/ReputationModule.md |
| `player.reputation-hdv-threshold` | 200 | Int | Seuil interdiction HDV (< 200) ; source canonique : Specifications/ReputationModule.md |

---

### Coffre "Objets Perdus" — Récupération centralisée

Tout item perdu (perte de plot housing, expiration de coffre de banque, autre contexte de perte) est automatiquement stocké **par joueur individuel** dans un coffre "Objets Perdus" dédié.

```
Fonctionnement (type Ender Chest, mais RETRAIT UNIQUEMENT) :
  -> Aucun dépôt manuel possible — le système y place les items automatiquement
  -> Le joueur peut uniquement RÉCUPÉRER ce qui s'y trouve
  -> Accessible depuis n'importe où (comme un Ender Chest classique)

Sources qui alimentent ce coffre :
  - Items d'un plot housing perdu (inactivité 1 mois)
  - Items d'un coffre de banque expiré
  - Autres pertes à définir au cas par cas
```

#### Commandes

| Commande | Description | Permission | Nœud |
|---|---|---|---|
| `/objetsperdu` | Ouvre le coffre Objets Perdus du joueur | joueur | — |

---

### Mariage

> ✅ Validé par Ox (reprise et confirmation directe après une suggestion initiale).

```
- Téléportation gratuite vers son conjoint : 1×/jour, sans restriction horaire
- Buff de proximité léger quand les deux sont dans le même monde
- Possibilité de donner un peu de vie à son conjoint
- Titre affiché : "Marié à [Nom RP]"
- Héritage automatique si l'un des deux wipe
```

---

### Prisonnier

> ✅ Validé par Ox (idée propre, formulée directement).

```
- Bottes de ralentissement, amovibles uniquement via une clé
- Sac : supprime la vision du porteur au-delà de 3 blocs
- Cagoule (inverse) : cache l'identité du porteur (pas d'inspection), lui voit normalement
```

---

### Vol & Racket — Mécaniques criminelles

> Source de vérité pour les seuils et tests : `Documentation/Specifications/ReputationModule.md`. Décision Ox du 21 septembre 2026 : seule la réputation de la victime détermine le malus.

#### Conditions de malus réputation

Le malus s'applique **uniquement si la victime a une réputation > 300**. À 300 ou moins, aucun malus de réputation n'est appliqué à l'auteur.

```
Victime > 300 pts -> malus de réputation appliqué à l’auteur
Victime <= 300 pts -> aucun malus de réputation pour l’auteur
```

---

#### Vol de coffre — Mécanique item-based

Le vol de coffre fonctionne via un **item consommable dédié**, sur le même principe que l'inspection joueur (fouille) mais appliqué aux coffres dans les claims.

```
1. Le voleur utilise l'item consommable sur un coffre non autorisé
2. Le coffre révèle 75% de son contenu (aléatoire, non exhaustif)
3. Le voleur peut prendre jusqu'à 25% du contenu révélé
4. L'item est consommé après usage

Malus de réputation :
  -> -3 pts PAR PILE (stack) d'item prise (pas un malus fixe unique)
  -> Uniquement si la victime (propriétaire du coffre) a réputation > 300
  -> Aucun seuil imposé à la réputation du voleur
```

> Voler plusieurs piles dans le même coffre coûte proportionnellement plus cher en réputation — un vol massif est plus risqué qu'un vol ciblé. Pourcentages (75%/25%) et malus par pile à valider/calibrer précisément (point ouvert).

- Détecté via CoreProtect → logs et malus automatiques

---

#### Racket — 2 mécaniques

**1. Racket sur joueur Down**

- Le racketteur peut prendre **1 slot** sur le joueur Down
- **-3 pts** pour le racketteur si réputation victime > 300, quelle que soit la réputation du racketteur
- Si victime <= 300 : aucun malus de réputation

**2. Racket via inspection (joueur debout)**

Conditions physiques requises pour inspecter :
- Inspecteur : **SPYGLASS en main**
- Cible : **dos à l'inspecteur**, à **2 blocs max**, **mains vides** (aucun item en main)
- L'inspection est toujours possible si ces conditions sont remplies — la cible ne peut pas techniquement refuser l'inspection

**Déroulement :**
```
1. Inspecteur se place dans les conditions physiques
2. 75% de l'inventaire de la cible est révélé aléatoirement
   -> Les quantités d'items ne sont PAS affichées
   -> La cible voit qu'elle est inspectée (affichage RP)
3. La cible peut :
   a) Accepter -> l'inspecteur peut prendre 1 slot parmi les items révélés
   b) Refuser  -> l'inspecteur peut tenter de la mettre en Down
                  (si Down réussi -> retour à la mécanique Racket Down)
4. Si racket effectué :
   -> -3 pts pour le racketteur si victime > 300 uniquement
```

---

### Dépendances & Liaisons

- **ReputationModule** — vol/racket influencent la réputation, seuils liés
- **Permissions** — coffre Objets Perdus alimenté par les pertes de logement/banque
- **EcoModule** — coûts de revive (hôpital, collègue) liés à l'économie globale

---

*WayRift — V3 — Confidentiel*

---

## CDC — FactionModule (Groupe & Organisation)

> Ce module couvre le **Groupe** et l'**Organisation** (simple/avancée) uniquement. La **Nation** a son propre module séparé : voir **V1.md (section NationModule)**. Justification de cette séparation : **CDC_Gameplay_Layers.md**.

---

### Architecture — 2 niveaux

| Niveau | Membres max | Déblocage | Droits spéciaux |
|---|---|---|---|
| **Groupe** | 15 (+ adhérents illimités) | Création en jeu (gratuit S1, 35 000¢ dès S2 — collectif) | Claims, minage, hiérarchie libre de sous-groupes/titres |
| **Organisation simple** | 30 | Ticket staff + 10 membres actifs + 7j activité + **tous les claims du palier précédent achetés** | + Item unique B2B, événements GM, caisses orga |
| **Organisation avancée** | 50 | Ticket staff + **18 membres différents connectés par semaine** + **tous les claims du palier précédent achetés** | Identique à Organisation simple — uniquement plus de capacité (50 vs 30) |

> Les coûts et leur méthode de calcul sont centralisés dans `Documentation/Specifications/Economie/Modele_Economique.md`.

> **Nouvelle condition de montée de palier** : une faction doit avoir acheté **tous les claims accessibles à son palier actuel** avant de pouvoir monter au palier suivant. Empêche une faction de progresser en négligeant complètement son territoire.

> La hiérarchie libre de sous-groupes (titres, permissions personnalisées) est disponible **dès le niveau Groupe** — ce n'est pas une exclusivité de l'Organisation avancée. La seule vraie différence entre Organisation simple et avancée est la capacité maximale de membres.

> ⚠️ Groupe et Organisation n'ont **pas accès aux guerres KOTH** (réservées aux Nations — voir V1.md (section NationModule)). Les Organisations ont accès à des **événements organisés par les chefs et les GM** à la place.

---

### Coûts économiques

#### Groupe — 3 jours de farm collectif

```
Hypothèse : 5 membres actifs contribuant
Rythme : farm modéré, 10h/semaine par membre (1.43h/jour)
Sur 3 jours : 5 actifs x 1.43h/jour x 3 jours x ¢/h (farm modéré)

Coût Saison 2+ : 35 000¢ (arrondi)
```

#### Organisation — délai d'activité ajusté

```
Organisation simple requiert 10 membres actifs.
Avec -30% d'inactifs statistiques, il faut environ 14 membres bruts
pour garantir 10 actifs de façon fiable.

Délai d'activité ajusté : 1.5 semaine (10-11 jours) au lieu de 7 jours
-> Laisse le temps aux 30% d'inactifs de se manifester ou d'être remplacés
```

---

### Événements — Organisations

Les organisations accèdent à des événements organisés conjointement par les chefs d'organisation et les GM. Ces événements remplacent les guerres formelles à ce niveau (les guerres KOTH restent exclusives aux Nations). Leur forme est libre (tournoi, course, défi RP, chasse au trésor...) et définie au cas par cas.

---

### Claims — OxyTowns

**1 seul type de claim.** Pas de distinction Territoire/Farm.

| Profil | Claim protégé | Claim ineffectif |
|---|---|---|
| Membre de la faction | Pose/casse selon permissions de faction | Pose/casse selon permissions de faction |
| Non-membre | Uniquement ce qu'accorde la permission de faction | Uniquement ce qu'accorde la permission de faction |
| Ennemi (contexte GM) | Échelles et échafaudages uniquement. Redstone autorisée (pas pose/destruction). Pas de coffres. Pas de casse. | Idem |

#### Claims — Achat, limité par la taille du groupe

> ⚠️ **Remplace le système précédent lié à la Puissance.** Les claims sont désormais **achetés** avec de l'argent, et leur nombre maximum est déterminé par la **taille du groupe** (nombre de membres) plutôt que par la Puissance. Une fois acheté, **un claim ne peut jamais être retiré par la Puissance ou une pénalité** — il reste acquis tant que la faction existe (sauf capture en conflit, voir ci-dessous).

```
Plafonds de claims validés par palier (décision ultérieure, remplace l'ancien ratio « 1 claim pour 2 membres ») :

- Groupe : **24 claims maximum** (12 gratuits + 12 payants)
- Organisation simple : **36 claims maximum** (24 hérités + 12 payants)
- Organisation avancée : **48 claims maximum** (36 hérités + 12 payants)

L'ancien modèle proportionnel au nombre de membres est archivé et ne doit plus être utilisé pour calculer le plafond.
```

**Règle de contiguïté** : un nouveau claim doit être posé **adjacent à un claim déjà possédé** par la faction — pas de claims dispersés n'importe où sur la carte. Le territoire s'étend organiquement depuis un point de départ.

**Zones interdites au claim** : impossible de claim une **zone d'affluence** — ces zones restent des territoires partagés/contestables, jamais la propriété exclusive d'une faction.

**Prix d'un claim — 12 premiers gratuits, puis prix fixes en ¢ absolus par palier, croissance exponentielle continue.**

#### Système final validé — 12 claims gratuits + 3 paliers payants de 12 claims chacun

```
12 premiers claims : GRATUITS (tout groupe démarre avec ce territoire de base)

Puis 3 paliers payants, 12 claims chacun, prix croissant en continu :
  Groupe               : 2 500¢  -> 10 000¢  (12 claims, ~12.25%/claim)
  Organisation simple   : 10 000¢ -> 25 000¢  (12 claims, ~7.93%/claim)
  Organisation avancée  : 25 000¢ -> 35 000¢  (12 claims, ~2.84%/claim)
```

#### Totaux cumulés par palier

| Palier | Claims gratuits | Claims payants | **Total cumulé** |
|---|---|---|---|
| Groupe | 12 | 12 | **24** |
| Organisation simple | 12 (hérités) | 12 | **36** |
| Organisation avancée | 24 (hérités) | 12 | **48** |

#### Prix détaillé des 12 claims payants par palier

| # | Groupe | Organisation simple | Organisation avancée |
|---|---|---|---|
| 1 | 2 500¢ | 10 000¢ | 25 000¢ |
| 3 | 3 150¢ | 11 650¢ | 26 442¢ |
| 6 | 4 454¢ | 14 649¢ | 28 763¢ |
| 9 | 6 300¢ | 18 420¢ | 31 287¢ |
| 12 | 8 909¢ | 23 162¢ | 34 032¢ |

> Une seule courbe continue de prix traverse les 3 paliers — chaque palier reprend exactement là où le précédent s'arrête (10 000¢ et 25 000¢ sont les points de jonction).

#### Capture de territoire — "Claim sur claim" (en contexte de conflit uniquement)

Un claim ennemi peut être **capturé** (remplacé par le sien) — mais uniquement pendant un **conflit validé** : un événement Organisation (chef+GM) ou une guerre KOTH Nation. Pas de capture libre en dehors de ces contextes, pour protéger les petites factions d'un vol de territoire imprévisible.

```
Mécanique de capture proposée :
  1. Le conflit doit être actif et validé (événement ou guerre KOTH)
  2. L'attaquant se positionne sur le claim ennemi ciblé
  3. Il doit rester présent sur la zone pendant X temps
     (mécanique de capture façon point KOTH)
  4. Si la capture aboutit -> le claim change de propriétaire
  5. Le défenseur peut interrompre la capture en éliminant
     l'attaquant ou en le repoussant de la zone avant la fin du délai
```

**Durée de capture : 10 minutes** de présence continue sur la zone.

**Coût pour tenter une capture** : l'attaquant doit **payer pour lancer la tentative** (montant à définir). **Si la capture échoue (interrompue par le défenseur), le coût est définitivement perdu** — pas de remboursement. Capturer un territoire est un vrai pari, pas un essai gratuit.

### Puissance & Alignement — Scores collectifs distincts de la réputation individuelle

> Ce système s'applique au **Groupe et à l'Organisation (simple/avancée) uniquement**. Les Nations en sortent complètement — elles ont leur propre système de classement Puissance Nation, totalement indépendant (voir V1.md (section NationModule)).

Une faction (Groupe ou Organisation) possède deux jauges **indépendantes**, qui ne se comparent jamais entre elles :

- **Puissance** : combien la faction pèse militairement (via événements/guerres). Affichée dans le classement `/f top`. **Débloque l'accès à des events GM spécifiques aux extrêmes** : Puissance < 200 (contenu "faction en difficulté/underdog") et Puissance > 1000 (contenu "faction dominante/puissance majeure"). Ne détermine plus les claims (remplacé par le système d'achat lié à la taille du groupe).
- **Alignement** : quel camp la faction incarne (bienveillant ou malveillant). Purement narratif/cosmétique — n'affecte jamais l'accès aux claims.

> Cette séparation garantit l'équité : une mafia peut être très puissante et très malveillante sans contradiction. Une faction vertueuse peut être puissante et bienveillante. Les deux jauges progressent indépendamment.

#### Puissance — Calcul

```
Puissance = 100 (base de départ)
          + (Victoires d'événement GM × 50, permanent)
          - (Défaites d'événement GM × 30, permanent)
          - (Morts de membres × 10, temporaire — décroît sur 7 jours)
```

> Une mort de membre est un malus **temporaire** : il s'efface progressivement sur 7 jours si la faction ne subit pas d'autres pertes.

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

L'alignement est **purement cosmétique et narratif** — il n'accorde ni ne retire d'accès aux claims. En revanche il peut débloquer du contenu narratif propre (accès Bas-Fonds collectif si très rouge, diplomatie prestige si très jaune — détails en V3).

#### Marché noir — Double condition d'accès

L'accès au marché noir (Bas-Fonds, V3) nécessite **deux conditions cumulées** :
```
1. Réputation INDIVIDUELLE du joueur = Infâme (< 100)
   ET
2. Le joueur appartient à une faction dont l'ALIGNEMENT est Infâme (★★★★★ rouge ou proche)
```
Un joueur Infâme dans une faction neutre/vertueuse n'a pas accès. Un joueur neutre dans une faction Infâme n'a pas accès non plus. Il faut que les deux soient alignés sur l'identité criminelle.

---

### Item unique — Organisations

- Demandé via ticket. Créé par l'équipe WayRift et intégré en jeu.
- **Vendable uniquement à d'autres organisations ou nations** (jamais aux joueurs individuels) si constructeur.
- Prix de vente B2B : 125% à 150% du prix constructeur.
- Les acheteurs non-constructeurs peuvent revendre aux joueurs à 125-150% minimum.

Voir V1.md (section Entreprises) pour le détail complet du flux de paiement (crafteur/vendeur/faction).

---

### Succession — Héritier désigné

> ✅ Validé par Ox — "Oui on fait ça pour sûr." (validation forte, sans ambiguïté)

Un chef peut désigner un héritier officiel (joueur ou faction). Si le chef wipe, l'héritage se déclenche : trésorerie et titres sont transmis à l'héritier désigné.

---

### Dissolution

```
CONDITIONS :
  Chef inactif +14j sans responsable actif
  Inactivité générale -50% pendant 1 mois
  Chef dissout volontairement (/f dissolve)

CALENDRIER :
  Jeudi 20h  -> MODE PILLAGE (4h)
  Samedi 18h -> suppression définitive + régénération zone
```

> La Nation ne suit pas ce système de dissolution — voir V1.md (section NationModule).

---

### Commandes

| Commande | Description | Permission | Nœud |
|---|---|---|---|
| `/f invite <joueur>` | Invite un joueur | chef/responsable | `wayrift.faction.invite` |
| `/f kick <joueur>` | Expulse un membre | chef/responsable | `wayrift.faction.kick` |
| `/f settax <montant> <jours>` | Définit les impôts | chef/responsable | `wayrift.faction.settax` |
| `/f pay <montant>` | Paie ses impôts (génère votes réputation) | membre | `wayrift.faction.pay` |
| `/f dissolve` | Dissout la faction (double confirmation) | chef | `wayrift.faction.dissolve` |
| `/f claim` | Achète et claime le chunk actuel (doit être adjacent à un claim existant) | chef/responsable | `wayrift.faction.claim` |
| `/f unclaim` | Retire la protection du chunk (pas de remboursement) | chef | `wayrift.faction.unclaim` |
| `/f capture` | Lance une capture de claim ennemi (contexte de conflit validé uniquement) | membre en conflit actif | `wayrift.faction.claim.capture` |
| `/f resetclaim` | Reset le chunk farm (1x/semaine) | chef | `wayrift.faction.resetclaim` |
| `/f top` | Classement factions par Puissance | joueur | `wayrift.faction.top` |
| `/f info <nom>` | Affiche Puissance, Alignement (étoiles), claims autorisés/posés | joueur | `wayrift.faction.info` |
| `/f claims` | Affiche claims posés vs autorisés pour sa faction | membre | `wayrift.faction.claims.view` |
| `/faction admin validate <nom>` | Valide une faction/organisation | admin | `wayrift.faction.admin.validate` |
| `/gm event create <orga>` | Crée un événement pour une organisation | GM | `wayrift.faction.admin.event` |

---

### Configuration

| Variable | Défaut | Type | Description |
|---|---|---|---|
| `faction.creation-cost-group-s1` | 0 | Int | Coût création groupe en Saison 1 (gratuit) |
| `faction.creation-cost-group-s2` | 35000 | Int | Coût création groupe dès Saison 2 (¢) — valeur confirmée |
| `faction.lead-transfer-inactivity-days` | 14 | Int | Jours inactivité chef avant transfert |
| `faction.pillage-day` | THURSDAY | String | Jour mode pillage |
| `faction.delete-day` | SATURDAY | String | Jour suppression |
| `claims.initial-free` | 12 | Int | Claims gratuits de départ |
| `claims.group-max` | 24 | Int | Plafond Groupe |
| `claims.organization-simple-max` | 36 | Int | Plafond Organisation simple |
| `claims.organization-advanced-max` | 48 | Int | Plafond Organisation avancée |
| `claims.require-adjacency` | true | Boolean | Nouveau claim doit être adjacent à un claim existant |
| `claims.capture-duration-seconds` | — | Int | Durée de présence requise pour capturer un claim ennemi (à définir) |
| `faction.power-base` | 100 | Int | Puissance de départ pour toute nouvelle faction |
| `faction.power-event-win` | 50 | Int | Puissance gagnée par victoire d'événement |
| `faction.power-event-loss` | -30 | Int | Puissance perdue par défaite d'événement |
| `faction.power-member-death` | -10 | Int | Puissance perdue par mort de membre (temporaire) |
| `faction.power-death-decay-days` | 7 | Int | Jours avant que le malus de mort s'efface |

---

### Dépendances & Liaisons — Équilibrage

⚠️ **Le coût du Groupe (35 000¢) est calculé à partir des taux de farm de V1.md (section EcoModule)** (farm modéré, 3 jours collectifs, 5 membres actifs). Si les prix de blocs/minerais changent dans EcoModule, ce montant doit être recalculé pour rester cohérent avec la cible (3 jours d'effort collectif).

- **V1.md (section EcoModule)** — Source du calcul du coût de création de Groupe (dépendance directe)
- **V1.md (section NationModule)** — Palier suivant, système totalement séparé après transition. Le seuil "18 membres connectés/semaine" (Organisation avancée) est indépendant de l'économie.
- **V1.md (section ReputationModule)** — Alignement calculé sur la moyenne de réputation des membres. Si les seuils de réputation (0-1200, paliers) changent, revérifier les tranches d'étoiles ici.
- **V1.md (section Entreprises)** — Item unique et vente B2B gérés dans ce module dédié
- **V1.Gameplay_Layers.md** — Justification de la séparation Groupe/Organisation vs Nation

---

*WayRift — V3 — Confidentiel*

---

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

> ⚠️ **Ces durées sont un calcul COLLECTIF, pas solo.** Elles supposent des dizaines de membres actifs contribuant ensemble à la trésorerie de la nation. Une fois les quarries disponibles (V3 — voir V3.md (section QuarryModule)), la production collective augmentera fortement — ces durées cibles resteront réalistes voire optimistes à ce stade du jeu.

---

### Guerres KOTH — Réservées aux Nations

- Nations uniquement — validées et suivies par un GM
- GM lance chaque manche avec une commande
- **1 manche gagnée = 1 point. Premier à 3 points gagne.**
- Si défaite écrasante : GM peut déclencher une attaque directe de la ville perdante
- 1 position par monde : monde de l'attaquant, monde du défenseur, monde neutre

---

### Puissance Nation — Score compétitif illimité

**Évolution du système Puissance existant (Groupe/Organisation), mais sur une échelle NON LIMITÉE.** Alors que la Puissance de faction plafonne implicitement (paliers jusqu'à 900+), la Puissance Nation n'a **aucun plafond** — elle continue de grimper indéfiniment, exactement comme un score de compétition entre Nations.

#### Calcul

```
Puissance Nation = bilan cumulé de plusieurs facteurs :
  - Nombre de membres actifs
  - Réputation cumulée de tous les membres (somme, pas moyenne)
  - Argent en trésorerie de la Nation
  - Argent cumulé possédé par l'ensemble des membres
  - Guerres KOTH gagnées/perdues
  - Paliers de Recherche débloqués
  - Artefacts possédés et leur niveau d'amélioration

Pas de maximum — les Nations sont en compétition directe entre elles,
il y a toujours plus haut à atteindre.
```

#### Formule de pondération — Version normalisée (équilibrée)

```
Puissance = (argent_total / 10 000)
          + (victoires_guerre × 10)
          + (égalités_guerre × 5)
          + (défaites_guerre × 3)
          + (membres_totaux × 5)
          + (distance_réputation_normalisée × 2)
          + (nombre_artefacts × 10)
          + (nombre_recherches × 5)

Où distance_réputation_normalisée (0 à 100), pour corriger l'asymétrie
de l'échelle 0-1200 (neutre à 500, donc distances max différentes
de chaque côté) :
  Si réputation < 500 : ((500 - réputation) / 500) × 100
  Si réputation > 500 : ((réputation - 500) / 700) × 100
  Si réputation = 500 : 0

BONUS EXTRÊME : si réputation = 0 (Infâme total) OU réputation = 1200
(Légendaire total) exactement, la distance normalisée est multipliée
par ×2 (donc 200 au lieu de 100) — récompense un engagement identitaire
total plutôt qu'un alignement partiel.

Note : les décimales sont acceptées. Pour un affichage plus lisible
sans virgule, le résultat final peut être multiplié par 100.
```

#### Vérification d'équilibrage — Nation type (50 membres, 3 mois)

| Facteur | Contribution | % du total |
|---|---|---|
| Membres | 250 pts | 37% |
| Argent | 200 pts | 30% |
| Guerres | 107 pts | 16% |
| Recherches | 40 pts | 6% |
| Réputation (normalisée) | 43 pts | 6% |
| Artefacts | 30 pts | 5% |
| **TOTAL** | **670 pts** | 100% |

#### Test de sensibilité — un seul facteur poussé à l'extrême

| Stratégie mono-facteur | Score obtenu |
|---|---|
| Full Argent (10M¢) | 1005 pts |
| Full Guerres (30 victoires) | 305 pts |
| Full Réputation (extrême) | 205 pts |
| Full Artefacts (15 artefacts) | 155 pts |

> ✅ **Équilibrage validé** : plus aucun facteur n'écrase disproportionnellement les autres (l'ancien facteur réputation atteignait 1350-1950 pts, contre 205 pts maintenant). L'argent reste le levier le plus puissant en mono-stratégie, ce qui est cohérent puisque c'est la ressource la plus abondante — mais sans excès.

#### Reset saisonnier — Saison Nation (tous les 3 mois)

**Reset complet confirmé.** À chaque reset de Saison Nation, tout redevient à zéro — y compris les **bonus mécaniques déjà débloqués** (pas seulement le score de classement).

```
RESET COMPLET (tous les 3 mois) :
  -> Argent en trésorerie de la Nation : remis à zéro
  -> Paliers de Recherche débloqués : remis à zéro
     -> Les BONUS liés (ex: +5% vitesse minage) disparaissent aussi
  -> Artefacts possédés : remis à zéro (y compris leurs effets actifs)
  -> Points de guerre (victoires/égalités/défaites) : remis à zéro

NE SONT PAS RESET (car liés aux joueurs individuels, pas à la Nation) :
  -> Nombre de membres (composition de la Nation)
  -> Réputation des membres (appartient au joueur, pas à la Nation)
```

> Chaque Saison Nation (3 mois) est donc un vrai nouveau départ compétitif — comme une saison classée dans un jeu compétitif. Aucune Nation ne conserve d'avantage mécanique acquis d'une saison à l'autre, seule sa composition (membres) et la réputation individuelle de ses membres persistent. Ça garantit que chaque saison reste ouverte à toutes les Nations, sans effet boule de neige permanent.

#### Pourquoi une échelle illimitée plutôt que des paliers fixes

Un système à paliers (Tier 1 à 5) finit par plafonner — une fois au sommet, plus rien à viser. Une échelle illimitée façon **classement** garde toujours un objectif : dépasser la Nation devant soi. C'est cohérent avec l'esprit compétitif qu'on veut donner aux Nations (guerre, politique, tournois).

#### Classement

Les Nations sont classées entre elles par Puissance Nation — un vrai leaderboard, mis à jour en continu. Ce classement détermine l'accès progressif aux paliers de Recherche et aux objets de la Boutique de faction (plus la Puissance est élevée, plus de contenu est débloqué).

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

### Item unique — Vente B2B

- Demandé via ticket. Créé par l'équipe WayRift et intégré en jeu.
- **Vendable uniquement à d'autres organisations ou nations** (jamais aux joueurs individuels) si constructeur.
- Prix de vente B2B : 125% à 150% du prix constructeur.
- Les acheteurs non-constructeurs peuvent revendre aux joueurs à 125-150% minimum.

Voir V1.md (section Entreprises) pour le détail complet du flux de paiement (crafteur/vendeur/faction).

---

### Rôle Émissaire — Contact avec le monde joueur

Le seul canal officiel entre Nation et petites factions (Groupe/Organisation) : des membres désignés **Émissaires**, qui traversent les mondes joueurs pour négocier les achats B2B. Voir CDC_Gameplay_Layers.md pour le détail complet du rôle.

---

### Propagande & Influence — Confirmé

> ✅ Validé par Ox. Dev léger requis (affichage in-game, PNJ configurables) — CDC à part entière plutôt que le hub narratif Idees_Events_GM.md.

Une nation peut dépenser de l'argent pour "influencer" l'opinion publique dans le monde joueur.

```
- Des affiches apparaissent dans la Capitale avec le message de la nation
- Des PNJ citoyens répètent des slogans configurés par la nation
- Purement visuel/RP — aucun effet mécanique de gameplay direct
- Donne l'impression que les nations ont une présence dans le monde
  même quand leurs joueurs ne sont pas connectés
```

#### Ce qu'il faut développer

- Système d'achat (nation paie X¢ pour une campagne de propagande, durée limitée)
- Interface pour la nation : configurer le message/slogan affiché
- Affichage physique : panneaux/affiches en Capitale (ItemsAdder ou texte sur bloc)
- PNJ (Citizens 2) avec dialogue configurable répétant le slogan

#### Points ouverts

| # | Point | Priorité |
|---|---|---|
| 1 | Coût d'une campagne de propagande | Moyenne |
| 2 | Durée d'affichage avant expiration | Moyenne |
| 3 | Nombre de campagnes actives simultanées (toutes nations confondues) — limite d'espace en Capitale | Faible |
| 4 | Modération : un GM doit-il valider le contenu du slogan avant affichage ? | Haute |

---

### Recherche, Boutique & Artefacts — Réservé Nations

Voir **V5.md (section Recherche de Faction)** pour le détail complet (arbre de recherche, boutique de faction, système d'artefacts). Positionnement roadmap : V5 ou plus tard.

---

### Commandes

| Commande | Description | Permission | Nœud |
|---|---|---|---|
| `/nation info` | Affiche Puissance Nation, classement, guerres, recherche débloquée | membre | `wayrift.nation.info` |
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
| 2 | ~~Seuils de déblocage Recherche/Boutique~~ — **Résolu, 5 paliers définis** | ✅ |
| 2 | ~~Fréquence de la Saison Nation~~ — **Résolu : 3 mois** | ✅ |
| 3 | ~~Mécaniques de diplomatie inter-nations~~ — **Résolu : par leurs propres moyens (déplacement) + sommets GM**, pas de système dédié | ✅ |

---

### Dépendances & Liaisons — Équilibrage

⚠️ **Les prix des mondes de Nation (1.59M à 3.71M¢) sont calculés à partir des taux de farm de V1.md (section EcoModule)** (référence 50 membres actifs, farm modéré, 50% du revenu dédié). C'est la dépendance la plus lourde du document — toute modification des prix de blocs/minerais dans EcoModule invalide ces montants.

⚠️ **Le prix des places supplémentaires (10% du revenu hebdo) dépend aussi de EcoModule** — même chaîne de calcul.

- **V1.md (section EcoModule)** — Source du calcul des prix des mondes ET des places supplémentaires (dépendance directe et lourde)
- **V1.md (section FactionModule)** — Palier précédent (Organisation), condition de transition
- **V1.Gameplay_Layers.md** — Pilier de design justifiant le fonctionnement séparé des Nations
- **V5.md (section Recherche de Faction)** — Système de progression exclusif aux Nations, alimente le calcul de Puissance Nation
- **V1.md (section Entreprises)** — Item unique et flux B2B partagés avec le FactionModule
- **V1.md (section ReputationModule)** — Puissance Nation intègre la réputation cumulée des membres — si l'échelle de réputation change, revérifier le poids de ce facteur

---

*WayRift — V3 — Confidentiel*

---

## CDC — EcoModule

### Monnaies

| Monnaie | Usage | Obtention |
|---|---|---|
| Oboles (¢) | Monnaie globale unique | En jeu (minage, ventes, salaires) |
| Tokens | Wipe prestige (250 tokens) + achat de parcelles housing | Argent réel (5€/100 tokens) OU farm en jeu |
| Rubies | Machines à sous (casino) — récompenses skins, pets | **Non achetables en jeu.** Obtenues uniquement via le casino/événements — voir détail ci-dessous |

#### Rubies — Détail

- **Achetables uniquement via internet (Tebex, argent réel)** — jamais avec des Oboles en jeu
- Servent à jouer aux **machines à sous** (casino Capitale) pour gagner :
  - Skins cosmétiques
  - **Pets** — utilisables uniquement si le joueur a un **rang VIP actif** au moment de l'utilisation (si l'abonnement expire, le pet gagné devient inutilisable jusqu'au renouvellement)
  - Autres récompenses à définir

---

### HDV — AuctionHouse configuré

- Offres de vente uniquement (pas d'ordres d'achat)
- **Liste blanche des items autorisés à la vente**
- Taxes : 15% Capitale + 10% faction = 25%. Étalages loués : 15%
- Durée listing : 7 jours + 7 jours récupération Ender Chest
- Accès interdit aux joueurs réputation < 200 (exclut Infâme et Suspect)
- **Utilisable uniquement dans le lieu dédié** (zone HDV de la Capitale) — aucune commande à distance

#### Commandes joueur — HDV

> ⚠️ Toutes ces commandes ne fonctionnent que si le joueur se trouve physiquement dans la zone HDV de la Capitale.

| Commande | Description | Permission | Nœud |
|---|---|---|---|
| `/ah sell <prix>` | Met en vente l'item tenu en main | joueur (réputation ≥ 200) | `wayrift.eco.ah.sell` |
| `/ah list` | Ouvre l'interface des offres disponibles à l'achat | joueur (réputation ≥ 200) | `wayrift.eco.ah.list` |
| `/ah buy <id>` | Achète directement une offre listée | joueur (réputation ≥ 200) | `wayrift.eco.ah.buy` |
| `/ah my` | Affiche mes propres annonces en cours | joueur | `wayrift.eco.ah.my` |
| `/ah cancel <id>` | Retire une de mes annonces avant expiration | joueur | `wayrift.eco.ah.cancel` |
| `/ah collect` | Récupère l'argent des ventes conclues / items expirés (Ender Chest) | joueur | `wayrift.eco.ah.collect` |
| `/ah history` | Historique de mes transactions (achats/ventes) | joueur | `wayrift.eco.ah.history` |
| `/ah stats <item>` | Affiche le prix moyen sur 30 jours pour un item | joueur | `wayrift.eco.ah.stats` |

---

### Commerce inter-entités — B2B

```
ENTREPRISE DE PRODUCTION / ORGANISATION :
  -> Vend item unique UNIQUEMENT à organisations et nations
  -> Prix : 75% à 125% du prix constructeur
  -> INTERDIT de vendre directement aux joueurs individuels

ORGANISATION / NATION ACHETEUR :
  -> Peut revendre à joueurs individuels
  -> Prix minimum : 125% du prix constructeur
```

#### Répartition des revenus B2B

```
Sur chaque vente par l'organisation :
  30% -> Farmeur (producteur de la ressource)
  25% -> Vendeur (qui a passé le contrat)
  45% -> Organisation (trésorerie, redistribuable)
```

---

> **Source de vérité économique et paramètres :** `Documentation/Specifications/Economie/Modele_Economique.md` et `Documentation/Specifications/Parametres.md`. Les tableaux détaillés ci-dessous conservent le contexte historique et technique ; toute révision doit être synchronisée avec ces références.

### Prix des ressources — Modèle par rareté et marché dynamique

#### Principe

Les prix ne sont pas fixes — ils sont **définis par les joueurs eux-mêmes à l'Autel des Ventes** (interface de vente), dans une fourchette calibrée par un prix de base.

#### Deux catégories de prix distinctes

- **Minerais** : prix de base fixe + fluctuation marché (voir ci-dessous) — la Capitale les achète
- **Blocs classiques** (bois, pierre, terre, blocs de structures...) : prix **entièrement défini par les joueurs** à l'Hôtel des Ventes, dans une fourchette **0.01¢ à 20¢** calibrée sur leur rareté réelle dans l'overworld. Pas de fluctuation marché sur ces blocs.

> Plafond relevé de 10¢ à 20¢ : certains blocs (Améthyste bourgeonnante, Bloc suspect) sont plus rares que le Sculk (biome Deep Dark) qui touchait déjà le plafond à 10¢. 20¢ permet de bien les différencier.

#### Minerais — Prix calibrés sur le revenu horaire cible

Prix recalibrés (×9.5 sur la version précédente) pour que le **minage sauvage réaliste** (mix de minerais selon leur vrai taux de spawn, mélangé à du remplissage pierre/deepslate) atteigne les revenus horaires cibles définis pour les 3 profils de farm :

| Profil | Blocs/h | Revenu cible | Revenu obtenu |
|---|---|---|---|
| Actif | 1920 | 3656¢/h | ~3482¢/h |
| Modéré | 768 | 1582¢/h | ~1513¢/h |
| Casual | 256 | 661¢/h | ~638¢/h |

Certains minerais donnent plusieurs items par bloc miné (Redstone : 4-5 items, Lapis : 4-9 items, moyenne 6.5). Le prix à l'unité est ajusté pour que **Fer/Or/Diamant restent les plus rentables par bloc miné** malgré leur rendement de 1 item/bloc.

| Ressource | Prix/item | Items/bloc miné | ¢/bloc miné |
|---|---|---|---|
| Charbon | 10¢ | 1 | 10¢ |
| Redstone | 10¢ | 4-5 (moy. 4.5) | 45¢ |
| Lapis-lazuli | 10¢ | 4-9 (moy. 6.5) | 65¢ |
| Cuivre | 19¢ | 1 | 19¢ |
| **Fer** | **76¢** | 1 | 76¢ |
| **Or** | **95¢** | 1 | 95¢ |
| **Diamant** | **95¢** | 1 | 95¢ |
| Émeraude | 380¢ | 1 | 380¢ |
| Débris antique (Netherite) | 1 140¢ | 1 | 1 140¢ |

> Fer, Or et Diamant restent resserrés (76-95¢) : ce sont les ressources les plus utiles en jeu, leur valeur doit être significative et proche entre elles. Débris antique très fortement augmenté (1 140¢) pour refléter sa rareté extrême.

#### Minage sauvage — Répartition réaliste (calcul de référence)

```
Hypothèse : 5% des blocs minés sont des minerais, 95% du remplissage (pierre/deepslate)
Répartition des minerais proportionnelle au taux de spawn réel Minecraft
  (Charbon 45.8%, Fer 22.3%, Cuivre 19.8%, Redstone 7.4%,
   Lapis 2.0%, Or 1.2%, Diamant 1.0%, Émeraude 0.5%)
```

> Cette méthode remplace le modèle pondéré flat 1.8¢/bloc — elle reflète la vraie expérience de minage (on creuse surtout de la pierre, les minerais utiles restent rares).

#### Blocs classiques — Prix ajustés selon rareté ET farmabilité

**Principe additionnel : la farmabilité (ressource renouvelable) fait BAISSER le prix.** Un bloc/ressource que les joueurs peuvent farmer en boucle (repousse, propagation) doit coûter moins cher qu'une ressource équivalente en rareté mais finie — sinon les joueurs abusent du farm infini au détriment de l'équilibre économique.

> ⚠️ **Règle serveur : les fermes ne sont autorisées que si elles restent réalistes.** Les fermes à mobs automatisées (tours à mobs, fermes à Gardiens optimisées, etc.) ne sont **pas autorisées** — non réalistes pour un serveur RP. La ferme à Gardiens listée initialement comme exemple de farming industriel est donc **retirée** : sans automatisation, farmer des Gardiens manuellement n'est pas un moyen de revenu fiable à grande échelle.

| Bloc / Ressource | Rareté overworld | Farmable ? | Prix |
|---|---|---|---|
| Pierre, Terre, Gravier, Sable | Extrêmement commun | Non | 0.01¢ |
| Andésite, Diorite, Granite, Cobblestone naturel | Très commun | Non | 0.02¢ |
| Bois de Chêne | Biome le plus répandu | **Oui** (repousse) | 0.05¢ |
| Bois de Bouleau, Sapin | Biomes fréquents | **Oui** (repousse) | 0.08¢ |
| Bois de Jungle, Acacia | Biomes moins fréquents | **Oui** (repousse) | 0.3¢ |
| Argile | Rivières/plages — localisé | Non | 0.4¢ |
| Bois de Mangrove | Biome récent, zone limitée | **Oui** (repousse) | 0.5¢ |
| Mycélium | Îles champignons — biome quasi inexistant | **Oui** (se propage sur dirt/grass) | 0.6¢ |
| Terracotta colorée | Badlands uniquement | Non | 0.8¢ |
| Podzol | Bordures taïga — génération limitée | Non (ne se propage pas) | 1¢ |
| Prismarine | Monuments océaniques, structure rare | Non (ferme à Gardiens automatisée interdite) | 3¢ |
| Mousse, Azalea (Lush Caves) | Biome souterrain rare | Non (sans os à moelle) | 2¢ |
| Éclat d'Améthyste (item, pas le bloc) | Drop des grappes matures | **Oui** (repousse tant que le bloc source existe) | 3¢ |
| Corail (récifs chauds) | Biome en déclin, zone limitée | Non | 4¢ |
| Calcite, Dripstone | Grottes goutte-à-goutte — biome rare | Non | 4¢ |
| Sculk (Deep Dark) | Biome le plus rare du jeu | Non | 12¢ |
| Basalte lisse, Deepslate renforcé | Génération ultra limitée | Non | 12¢ |
| **Améthyste bourgeonnante (bloc)** | Géodes rares, 1-2 par région | Non (génère des grappes mais se détruit si minée) | **28¢** |

> Améthyste bourgeonnante fortement augmentée : c'est la "machine" génératrice — elle produit des Éclats en continu tant qu'elle n'est pas détruite. Sa valeur élevée reflète son rôle de source passive rare, distincte de l'Éclat lui-même (renouvelable, donc moins cher).

#### Cas particulier — Bloc suspect (archéologie)

Le Bloc suspect (Sable/Gravier suspect) **n'est pas un bloc qu'on mine et revend**. C'est trouvé dans des structures rares (ruines, puits du désert, ruines océaniques) et **brossé** avec une Brosse pour révéler un loot aléatoire (tessons de poterie, items variés selon le site — parfois rien de spécial).

→ **Sorti du tableau de prix classique.** À traiter comme un mécanisme d'exploration/récompense séparé (bonus ponctuel, pas un prix de vente fixe). Point ouvert : définir la table de loot et ses valeurs individuelles.

#### Marché dynamique — Achat par la Capitale

La Capitale achète les minerais à un **prix fluctuant** selon l'offre/demande récente :

```
Beaucoup de ventes récentes -> le prix BAISSE (surabondance)
Peu de ventes récentes      -> le prix REMONTE (rareté relative)
```

Le prix fluctue autour du prix de base, sans jamais totalement s'en écarter (le prix de base reste l'ancre de référence).

#### Coefficient de marché — Impact sur l'économie globale

La **moyenne des prix actuels de tous les minerais** génère un **coefficient de marché**. Ce coefficient ajuste proportionnellement d'autres prix indexés sur la santé économique globale du serveur :

```
Coefficient marché = moyenne(prix actuels minerais) / moyenne(prix de base minerais)

Exemples de prix indexés sur ce coefficient :
  - Prix des tokens
  - Prix des parcelles housing
  - Autres biens liés à l'économie globale (à définir)
```

> Si l'économie est en pleine forme (minerais chers, peu vendus), le coefficient monte et les autres prix suivent légèrement à la hausse. Si le marché est saturé (minerais bradés), le coefficient baisse et les autres prix deviennent plus accessibles.

#### Vitesse de minage — référence

Basée sur la mécanique vanilla : pioche en fer sur pierre = 15 ticks/bloc = 0.75s/bloc. Un inventaire plein (30 slots utiles × 64 = 1920 blocs) sert de référence pour le farm actif.

| Profil | Blocs/heure |
|---|---|
| Farm actif | 1920 |
| Farm modéré | 768 |
| Casual | 256 |

> ⚠️ Les ¢/heure exacts dépendent désormais du mix de ressources minées et de leur prix de marché fluctuant (voir modèle par rareté ci-dessus), plus du coefficient de marché en vigueur. Les simulations dans V3.Simulations_Economiques utilisent encore l'ancien modèle pondéré (1.8¢/bloc) en attendant l'intégration complète du nouveau système de prix par ressource.

---

### Progression du farm

Les ressources s'obtiennent selon 3 niveaux de progression :

| Niveau | Méthode | Version |
|---|---|---|
| 1 — Basique | Minage dans le monde minier (20h-23h) | V1 |
| 2 — Avancé | Zones d'affluence (gardées par les organisations) | V1+ |
| 3 — Industriel | Machines / Quarries dans les zones d'affluence | V3 (voir V3.md (section QuarryModule)) |

---

### Skins — Système Tokens

#### Catégories

| Catégorie | Condition d'accès | Version dédiée possible |
|---|---|---|
| Skin classique | Tous les joueurs | Oui (plus cher) |
| Skin groupe | Membre d'un groupe **actuellement** | Oui — dédié, **plus cher** |
| Skin organisation | Membre d'une organisation **actuellement** | Oui — dédié, **plus cher** |
| Skin nation | Membre d'une nation **actuellement** | Oui — dédié, **plus cher** |

> Le skin de groupe/organisation/nation ne peut être utilisé que si le joueur appartient encore à l'entité correspondante au moment de l'équiper.

#### Skins dédiés de faction — Particularité

Un skin dédié de groupe/organisation/nation, une fois acheté (par le chef ou la faction), **débloque le skin pour TOUS les membres actuels et futurs de la faction** — pas seulement pour l'acheteur. Seuls les membres de la faction concernée peuvent l'équiper. Le prix est donc **plus élevé** qu'un skin individuel classique, puisqu'il profite à l'ensemble du groupe.

#### Achat des Tokens

| Méthode | Détail |
|---|---|
| Argent réel | Via Tebex — conversion en tokens |
| Argent en jeu | Conversion Oboles → tokens à prix élevé |
| Skins dédiés | **Argent réel uniquement** — non achetable en jeu |

---

### Configuration

| Variable | Défaut | Type | Description |
|---|---|---|---|
| `market.listing-duration-days` | 7 | Int | Durée listing avant expiration |
| `market.tax-capitale` | 0.15 | Float | Taxe Capitale (15%) |
| `market.tax-faction` | 0.10 | Float | Taxe faction (10%) |
| `market.price-avg-days` | 30 | Int | Jours référence prix moyen |
| `market.hdv-min-reputation` | 200 | Int | Réputation minimale pour accéder à l'HDV ; source canonique : Specifications/ReputationModule.md |
| `eco.b2b-min-price-ratio` | 0.75 | Float | Prix min vente B2B (75% prix constructeur) |
| `eco.b2b-max-price-ratio` | 1.25 | Float | Prix max vente B2B (125% prix constructeur) |
| `eco.b2c-min-price-ratio` | 1.25 | Float | Prix min revente B2C (125% prix constructeur) |
| `eco.revenue-farmer-ratio` | 0.30 | Float | Part du farmeur (30%) |
| `eco.revenue-seller-ratio` | 0.25 | Float | Part du vendeur (25%) |
| `eco.revenue-org-ratio` | 0.45 | Float | Part de l'organisation (45%) |

---

### Dépendances & Liaisons — Équilibrage

⚠️ **Ce module est la SOURCE de tous les calculs économiques du serveur.** Toute modification des prix de blocs/minerais ou des taux de minage ici casse potentiellement l'équilibrage de plusieurs autres CDC calculés à partir de ces chiffres. À revérifier systématiquement :

- **V1.md (section FactionModule)** — Coût du Groupe (35 000¢) calculé sur farm modéré 3 jours. Si les prix de blocs changent, recalculer.
- **V1.md (section NationModule)** — Prix des mondes Nation (1.59M-3.71M¢) calculés sur farm modéré, référence 50 membres. Dépendance directe et lourde.
- **V3.md (section Housing & Parcelles)** — Prix des plots (30k-60k¢) calculés sur X semaines de farm modéré. Dépendance directe.
- **V1.md (section Tebex & Rangs VIP)** — Prix du token (500¢) calibré pour que 250 tokens = 8-10 semaines farm modéré. Si le ¢/h change, le prix token doit être recalculé pour garder la cible.
- **V1.md (section Tebex & Rangs VIP)** — Prix du kart (2 500¢) et cases du coffre banque calibrés sur des fractions d'heures de farm — même dépendance.
- **V1.md (section ReputationModule)** — Seuil HDV (réputation < 200) indépendant des prix, pas de lien direct.

---

*WayRift — V3 — Confidentiel*

---

## CDC — ReputationModule

### Principes fondamentaux

- La réputation bouge **lentement** — conçue pour évoluer sur des semaines, pas des jours
- Les deux extrêmes (Légendaire et Infâme) sont des **choix de gameplay conscients**
- Les factions Infâmes **veulent rester en bas** — c'est une identité choisie, pas une punition
- La réputation reflète le comportement global du joueur, pas uniquement le PvP

---

### Échelle — 0 à 1200

| Score | Label | Nameplate | Accès | Restriction |
|---|---|---|---|---|
| 1000-1200 | Légendaire | Couronne | Zones VIP Capitale, chasseur éligible (event Traque) | — |
| 750-999 | Honorable | Vert clair | — | — |
| 500-749 | Neutre | Gris | — | — |
| 200-499 | Neutre bas | Gris foncé | — | — |
| 100-199 | Suspect | Orange | — | Interdit HDV officiel (seuil HDV = 200, exclut Infâme ET Suspect) |
| 0-99 | **Infâme** | Rouge + tête de mort | Bas-Fonds (V3) | Interdit HDV officiel |

> Départ à **500** pour tous les nouveaux joueurs. Valeur neutre : 500.

---

### Limites hebdomadaires — Règle centrale

| Limite | Valeur | Portée |
|---|---|---|
| Points cumulés par semaine (±) | **±150** | Toutes sources sauf modération |
| Malus PvP max/semaine | **-50** | Via Downs uniquement |
| Inactivité max total | **-200** | Retour vers 500 progressif |
| Micro-actions quotidiennes | **+10/jour max** | Potions, animaux, cultures, pêche combinés |

> Les malus de modération (warn/mute/ban) sont **hors limite hebdomadaire**.

---

### Actions et effets

#### Actions positives

| Action | Effet | Limite |
|---|---|---|
| Vote positif reçu | +3 pts | Max 2 votes consécutifs par même votant |
| Payer ses impôts à temps | +3 pts | Par paiement effectué |
| Revive d'un joueur Down | +4 pts | — |
| Don public à la Capitale | +6 pts | Max 1 fois/semaine — montant minimum : 1 000¢ |
| Créer des potions positives | +1 pt | Max +5 pts/jour |
| Nourrir des animaux | +1 pt | Max 3 fois/jour (1 fois/2h) |
| Planter et récolter des cultures | +1 pt | Max 3 fois/jour |
| Pêcher | +1 pt | Max 3 fois/jour — métier Pêcheur requis (V3+) |
| Participer à un contrat entreprise | +5 pts | Max 1 fois/jour |
| Acheter une parcelle en Capitale | +5 pts | Par achat (V3+) |
| Voter pour le serveur (top-serveurs) | +1 vote à distribuer (+/-) | 2 fois/jour — dure 1h |
| Event bienveillant GM | +1 à +15 pts directs aux participants | GM configure la valeur |
| Participation event GM (choix joueur) | 1 à 15 pts à distribuer soi-même | GM attribue les votes |
| Victoire de guerre (Nations) | +15 pts permanent + 15 pts temporaire | Tend vers l'extrémité actuelle |

#### Actions négatives

| Action | Effet | Limite |
|---|---|---|
| Vote négatif reçu | -2 pts | Max 2 votes consécutifs par même votant |
| Down infligé hors guerre | -2 pts | Max -50 pts/semaine via cette source |
| Attaquer hors guerre/nation ennemie sans Down | -1 pt | Max 3 fois/jour |
| Voler dans un claim | -3 pts | Uniquement si la victime a réputation > 300. Détecté via CoreProtect. |
| Racket sur joueur Down (1 slot) | -3 pts | Uniquement si victime > 300 ; réputation du racketteur indifférente |
| Racket via inspection (1 slot) | -3 pts | Uniquement si victime > 300 ; réputation du racketteur indifférente |
| Défaite de guerre (Nations) | 10 pts vers 500 | >500 : -10 ; <500 : +10 ; à 500 : inchangé ; faction perdante : -10 sur son score collectif (voir spécification) |
| Event malveillant GM | -2 à -6 pts directs | Infâmes et mafias uniquement |
| Warn de modération | -50 pts | Tend vers 500 — hors limite hebdo |
| Mute de modération | -100 pts | Tend vers 500 — hors limite hebdo |
| Ban temporaire | -200 pts | Tend vers 500 — hors limite hebdo |

#### Sans effet sur la réputation

| Action | Raison |
|---|---|
| Wipe d'un joueur | Neutre volontaire |
| Inactivité | Retour progressif vers 500 (pas un malus, une neutralisation) |

---

### Comportement passif — Inactivité

**Déclenchement : 7 jours sans connexion.** (Règle individuelle — distincte de l'inactivité de faction, voir V1.md (section FactionModule) pour le seuil à 40% de membres uniques connectés/semaine.)

Un joueur inactif voit sa réputation revenir **progressivement vers 500** :
- Si réputation > 500 : descend vers 500 (max -200 pts total)
- Si réputation < 500 : monte vers 500 (max +200 pts total)
- S'arrête exactement à 500

> L'inactivité neutralise les extrêmes. Elle ne punit pas.

---

### Comportement modération — Tend vers 500

> Sanction à déplacement fixe plafonné par la distance à 500 : `nouveau = ancien + signe(500 - ancien) × min(montant, abs(500 - ancien))`. Le ban temporaire vaut 200 points. Voir `Documentation/Specifications/ReputationModule.md`.

Les sanctions tendent **toujours vers 500**, quel que soit le camp :

```
Joueur à 200 pts (Neutre bas) reçoit un ban (-200 pts vers 500)
  -> Il gagne +200 pts et arrive à 400 pts (Neutre bas)

Joueur à 1000 pts (Légendaire) reçoit un ban (-200 pts vers 500)
  -> Il perd 200 pts et arrive à 800 pts (Honorable)
```

> La modération neutralise les extrêmes dans les deux sens.

---

### Comportement guerre — victoire vers l’extrémité, défaite vers 500

```
Héros (1000 pts) gagne une guerre : +15 permanent +15 temporaire -> monte vers 1200
Infâme (50 pts) gagne une guerre : -15 permanent -15 temporaire -> descend vers 0
```

> La victoire renforce l’identité du camp. En cas de défaite, seuls les joueurs de la nation perdante se rapprochent de 500 de 10 points (900 → 890 ; 200 → 210) ; le score collectif de la faction perdante perd 10 points. Les scores individuels et collectifs sont distincts. Voir `Documentation/Specifications/ReputationModule.md`.

---

### Vol & Racket — Mécaniques criminelles

> Source de vérité pour les seuils et tests : `Documentation/Specifications/ReputationModule.md`. Décision Ox du 21 septembre 2026 : seule la réputation de la victime détermine le malus.

Le malus s'applique **uniquement si la victime a une réputation > 300**. À 300 ou moins pour la victime : aucun malus de réputation pour l'auteur. La réputation de l'auteur n'entre pas dans cette condition.

```
Victime > 300 pts -> malus de réputation appliqué à l’auteur
Victime <= 300 pts -> aucun malus de réputation pour l’auteur
```

#### Vol dans un claim
- -3 pts pour le voleur si la réputation de la victime est > 300
- Aucun seuil de réputation imposé au voleur

#### Racket — 2 mécaniques

**1. Racket sur joueur Down** — le racketteur prend 1 slot. -3 pts si la victime > 300, indépendamment de la réputation du racketteur.

**2. Racket via inspection (joueur debout)** — Conditions physiques : SPYGLASS en main, cible dos à l'inspecteur, 2 blocs max, mains vides. 75% de l'inventaire révélé aléatoirement (quantités non affichées). La cible peut accepter (1 slot pris) ou refuser (risque de se faire mettre en Down).

---

### Factions Infâmes — Logique de gameplay

Les factions Infâmes choisissent délibérément de rester en dessous de 100. Ce n'est pas un état subi. Leurs avantages croissent à mesure qu'elles descendent :

- Accès au Bas-Fonds et marché noir (V3) — nécessite réputation individuelle Infâme ET appartenance à une faction d'alignement Infâme (voir V1.md (section FactionModule))
- Events malveillants GM réservés (-2 à -6 pts → descendent encore plus)
- Vol et racket sans malus si la victime a 300 pts ou moins
- Avantages économiques exclusifs en échange de l'absence d'accès à l'HDV officiel

> Les micro-actions positives (potions, cultures, animaux) ont un plafond journalier de +10 pts combinés — même en les faisant toutes, une faction infâme active ne remonte pas malgré elle.

---

### Toxicité — Score caché — À confirmer

> ⚠️ **Concept conservé, non validé pour développement.** La revue de l'export WayRift n'a pas retrouvé d'approbation explicite d'Ox. L'ancienne formule « validé par absence de correction » était une inférence insuffisante. Voir `Documentation/Specifications/V1_Complements_Validés.md` et `Documentation/Drafts/Points_Ouverts.md`.

Un score **caché**, séparé de la réputation visible (0-1200), a été décrit dans un ancien récapitulatif. Son existence définitive, son calcul, ses malus, restrictions et seuils doivent être confirmés avant développement.

---

### Votes de réputation — Détail

- Un même joueur peut voter pour la même personne **maximum 2 fois de suite**
- Vote via impôts : payer ses impôts génère 1 vote à distribuer
- Vote via top-serveur : 2 fois/jour, dure 1h avant expiration. **Compte dans la limite hebdomadaire de ±150 pts.**
- **Bonus dédié votes : +10 pts supplémentaires par semaine**, réservés exclusivement aux votes top-serveur — au-delà de la limite générale de 150. Total max théorique via votes seuls : 160 pts/semaine.
- Vote positif ou négatif : au choix du votant

---

### Trajectoires types

| Profil | Points/semaine | Départ → Légendaire | Départ → Infâme |
|---|---|---|---|
| Actif bienveillant | +150 (limite) | ~4 semaines | — |
| Modéré bienveillant | +80 | ~6-7 semaines (S6-S7) | — |
| Modéré mafia | -80 | — | ~5 semaines (S5) |
| Actif mafia | -150 (limite) | — | ~3 semaines |

---

### Urgence event GM — Remontée rapide

Un joueur Infâme (< 100 pts) peut gagner jusqu'à +100 pts en 1 semaine en faisant des actions positives intensives (limite hebdo = 150, marge disponible). Cela lui permet de repasser au-dessus du seuil Infâme (100) pour éviter une mort RP potentielle lors d'un event de Traque. Voir V1.md (section Events GM).

---

### Tokens & Prestige

| Paramètre | Valeur |
|---|---|
| Prix token en jeu | 500¢ |
| Prix token Tebex | 5€ pour 100 tokens |
| Prix lootbox | 100 tokens (5€) |
| Tokens pour 1 wipe prestige | 250 tokens |
| Coût prestige en Tebex | ~12.50€ |
| Coût prestige en farm actif | ~3.4 semaines |
| Coût prestige en farm modéré | ~8 semaines |
| Tokens gardés à la mort | Oui |
| Usage tokens | Wipe prestige (250 tokens) **+ achat de parcelles housing** |
| Points de prestige gardés à la mort | Oui |

#### Conditions de wipe prestige

```
OPTION 1 — Wipe volontaire :
  -> 250 tokens accumulés
  -> Niveau de compte : 10 / 20 / 30 / 40 / 50 puis tous les 5
  -> Wipe complet du personnage (XP compte et achats Tebex conservés)

OPTION 2 — Mort RP :
  -> Le joueur en fait la demande
  -> Le GM valide et orchestre la scène
  -> Wipe complet du personnage (XP compte et achats Tebex conservés)

Récompense : +1 point de prestige permanent
```

---

### Intégration technique

- **ReputationPlugin** + **LuckPerms** + **CustomNameplates**
- Seuils → rangs LuckPerms automatiques → CustomNameplates adapte le nameplate
- Détection vol → hook CoreProtect → malus automatique
- Logs de toutes les variations avec source, valeur, date

---

### Commandes

| Commande | Description | Permission | Nœud |
|---|---|---|---|
| `/reputation info [joueur]` | Affiche réputation, label, historique récent | joueur | `wayrift.reputation.info` |
| `/reputation top` | Classement des joueurs | joueur | `wayrift.reputation.top` |
| `/reputation vote <joueur> up/down` | Utilise un vote disponible | joueur (si votes disponibles) | `wayrift.reputation.vote` |
| `/reputation set <uuid> <valeur>` | Définit la réputation directement | admin | `wayrift.reputation.admin.set` |
| `/reputation add <uuid> <valeur> <raison>` | Ajoute/retire des points avec log | admin/GM | `wayrift.reputation.admin.add` |
| `/reputation history <uuid>` | Historique complet des variations | admin/GM | `wayrift.reputation.admin.history` |
| `/reputation reload` | Recharge la configuration | admin | `wayrift.reputation.admin.reload` |

---

### Configuration

| Variable | Valeur | Type | Description |
|---|---|---|---|
| `reputation.scale-max` | 1200 | Int | Maximum de l'échelle |
| `reputation.neutral-value` | 500 | Int | Valeur neutre / départ (modération et inactivité tendent vers ici) |
| `reputation.infame-threshold` | 100 | Int | Seuil Infâme (< 100) |
| `reputation.suspect-threshold` | 200 | Int | Seuil Suspect (< 200) |
| `reputation.honorable-threshold` | 750 | Int | Seuil Honorable (>= 750) |
| `reputation.legendary-threshold` | 1000 | Int | Seuil Légendaire (>= 1000) |
| `reputation.weekly-change-limit` | 150 | Int | Points max modifiés/semaine cumulés |
| `reputation.weekly-pvp-malus-limit` | 50 | Int | Malus max/semaine via Downs |
| `reputation.inactivity-max-total` | 200 | Int | Points max perdus/gagnés via inactivité |
| `reputation.daily-micro-actions-limit` | 10 | Int | Points max/jour via micro-actions combinées |
| `reputation.vote-max-consecutive` | 2 | Int | Votes consécutifs max par même votant |
| `reputation.server-vote-duration-minutes` | 60 | Int | Durée vote top-serveur avant expiration |
| `reputation.server-vote-per-day` | 2 | Int | Votes top-serveur max par jour |
| `reputation.server-vote-weekly-bonus` | 10 | Int | Bonus hebdo dédié aux votes, au-delà de la limite générale de 150 |
| `reputation.down-penalty` | 2 | Int | Malus par Down infligé hors guerre |
| `reputation.attack-penalty` | 1 | Int | Malus par attaque sans Down hors guerre |
| `reputation.attack-daily-limit` | 3 | Int | Limite journalière attaques sans Down |
| `reputation.steal-penalty` | 3 | Int | Malus par vol dans un claim (si victime > 300) |
| `reputation.steal-threshold` | 300 | Int | Seuil strict de réputation de la victime pour vol/racket |
| `reputation.racket-penalty` | 3 | Int | Malus par racket (si victime > 300 uniquement) |
| `reputation.revive-bonus` | 4 | Int | Bonus par revive effectué |
| `reputation.donation-bonus` | 6 | Int | Bonus don public Capitale (1x/semaine) |
| `reputation.donation-min-amount` | 1000 | Int | Montant minimum du don public (¢) |
| `reputation.tax-payment-bonus` | 3 | Int | Bonus paiement impôts |
| `reputation.contract-bonus` | 5 | Int | Bonus contrat entreprise (1x/jour) |
| `reputation.plot-purchase-bonus` | 5 | Int | Bonus achat parcelle Capitale |
| `reputation.war-victory-permanent` | 15 | Int | Bonus permanent victoire guerre |
| `reputation.war-victory-temporary` | 15 | Int | Bonus temporaire victoire guerre |
| `reputation.war-defeat-malus` | 10 | Int | Déplacement individuel de 10 points vers 500 lors d’une défaite ; -10 au score collectif de la faction perdante |
| `reputation.warn-malus` | 50 | Int | Malus warn (vers 500) |
| `reputation.mute-malus` | 100 | Int | Malus mute (vers 500) |
| `reputation.ban-malus` | 200 | Int | Malus ban temporaire (vers 500) |

---

### Points ouverts

| # | Point | Priorité |
|---|---|---|
| 1 | ~~Avantages Infâmes détaillés~~ — **Voir V3.md (section Bas-Fonds & Marché Noir) (document dédié créé)** | ✅ |
| 2 | Toxicité — **existence et fonctionnement à confirmer explicitement** avant tout développement | Moyenne |

---

### Dépendances & Liaisons

- **FactionModule** — Alignement de faction calculé sur la réputation moyenne des membres
- **PlayerModule** — vol/racket influencent la réputation selon des seuils précis
- **Permissions** — sanctions de modération (warn/mute/ban) affectent la réputation
- **Events_GM** — l'event Traque cible les joueurs selon leur réputation

---

*WayRift — V3 — Confidentiel*

---

## CDC — DisplayModule

### Responsabilités

- Nametags invisibles par défaut (ProAntiTab)
- Nametags visibles si présentation mutuelle (CustomNameplates + LuckPerms)
- Nametags visibles si joueur à **3 blocs ou moins** autour de soi (distance de proximité)
- **Citrouille sur la tête** : masque le pseudo — le joueur est anonyme tant qu'il la porte
- **Dans l'ombre / derrière un mur** : non viable techniquement — abandonné
- Tête de mort sur joueurs Infâmes (réputation < 100) via LuckPerms rank `infame`
- **Couronne** sur joueurs Légendaires (réputation ≥ 1000) via LuckPerms rank `legendaire` + CustomNameplates → symbole inversé de la tête de mort Infâme, signale les chasseurs éligibles à la Traque
- Prénoms RP accessibles dans le Tab (complétion automatique)
- Affichages RP automatiques avec portée configurable

---

### Affichages RP automatiques

| Événement | Message affiché | Portée |
|---|---|---|
| Joueur tombe en Down | [Nom] est tombé(e)... | 30 blocs |
| Joueur fouillé | [A] fouille [B] | 20 blocs |
| Joueur revivé | [Nom] a été relevé(e) par [Joueur] | 30 blocs |
| Joueur inspecté | [A] observe attentivement [B] | 10 blocs |
| Guerre déclarée | La guerre entre [A] et [B] est déclarée | Serveur entier |
| Nation fondée | La nation [X] a été fondée | Serveur entier |
| Nouveau personnage | Un voyageur sans passé arrive... | Serveur entier |

---

### Configuration

| Variable | Défaut | Type | Description |
|---|---|---|---|
| `display.down-range` | 30 | Int | Portée affichage Down (blocs) |
| `display.fouille-range` | 20 | Int | Portée affichage fouille (blocs) |
| `display.revive-range` | 30 | Int | Portée affichage revive (blocs) |
| `display.inspect-range` | 10 | Int | Portée affichage inspection (blocs) |
| `display.war-range` | -1 | Int | Portée guerre (-1 = serveur entier) |
| `display.infame-rank-name` | infame | String | Nom du rank LuckPerms pour les Infâmes |
| `display.legendaire-rank-name` | legendaire | String | Nom du rank LuckPerms pour les Légendaires |
| `display.legendaire-icon` | couronne | String | Icône affichée sur les Légendaires (couronne) |
| `display.nametag-proximity-blocks` | 3 | Int | Distance en blocs pour affichage automatique du nameplate |
| `display.pumpkin-hides-nametag` | true | Boolean | Citrouille sur la tête = pseudo masqué |

---

### Dépendances & Liaisons

- **ReputationModule** — couronne/tête de mort affichées selon les seuils de réputation
- **PlayerModule** — affichages RP liés aux événements de mort/revive

---

*WayRift — V3 — Confidentiel*

---

## CDC — Système Entreprises & Coffre de Faction

### Feuille de route — Ce qui est nécessaire quand

#### Saison 1 à 3 — NON ACTIF
> ⚠️ **Le système Entreprises (items customs, contrats, coffre de production) n'est PAS développé pour les Saisons 1 à 3.** Seuls les types d'entreprises basiques sans item custom (Construction, Ingénieurs, Terraform, Journalisme, Vente classique) peuvent exister — gérés en RP simple, sans mécanique de coffre/contrat.

#### Saison 4+ (à confirmer) — Activation du système complet
- Entreprise de Production avec item unique
- Coffre de faction (dépôt/retrait, permissions)
- Contrats B2B (organisation ↔ organisation/nation)
- Flux de paiement crafteur/vendeur/faction

> Ne pas développer les mécaniques ci-dessous avant validation explicite du passage en saison concernée — le but est de ne pas surcharger le développement initial avec un système qui ne sert à rien avant plusieurs mois de jeu.

---

### Types d'entreprises

| Type | Icône | Clients cibles |
|---|---|---|
| Construction | ⚒️ | Joueurs et factions — bâtiments sur commande |
| Ingénieurs | 💡 | Joueurs et factions — systèmes redstone complexes (Mécanicien requis) |
| Terraform | ⛏️ | Joueurs et factions — gros travaux de terrain |
| Journalisme | 📰 | Staff et factions — comptes rendus, interviews, cinématiques |
| **Production** | 🏭 | **Constructeurs : B2B uniquement. Autres orgas/nations : joueurs autorisés.** |
| Vente | 🛒 | Joueurs et factions — boissons, consommables |

---

### Activation des items

Les items craftés par les producteurs sont **non activés** à leur sortie.
Ils deviennent **actifs** dans deux cas :
- Lorsqu'ils sont **achetés via un contrat** (livraison validée par l'acheteur)
- Lorsqu'ils sont **retirés du coffre par un Responsable** pour distribution interne au groupe

> L'activation est nécessaire pour les items à utilisation : consommables, items avec effets, etc.

---

### Permissions du coffre de faction

| Permission | Rôle | Ce qu'elle autorise |
|---|---|---|
| `acceder-coffre-faction` | Tous les rôles concernés | Ouvrir le coffre de faction |
| `crafter-items-custom` | Crafteur | Déposer uniquement les items custom dans le coffre. Aucun autre bloc autorisé. |
| `vendre-items-crafts` | Vendeur | Retirer uniquement les items custom du coffre pour répondre aux contrats |
| `responsable` (si autorisé par le chef) | Responsable | Accès coffre selon autorisation du chef. Peut retirer des items pour les activer et les distribuer en interne. |
| `magasinier` | Magasinier | Déposer ET retirer n'importe quel bloc du coffre |

> Le chef définit quels responsables ont accès au coffre.

---

### Flux de production — Craft & Dépôt

```
1. Crafteur farm des ressources + applique la recette
   -> Obtient un item custom NON ACTIVÉ

2. Crafteur dépose l'item dans le coffre de faction
   (permission : crafter-items-custom — dépôt uniquement, pas de retrait)
   (aucun autre bloc autorisé dans le coffre par le crafteur)

3. Paiement automatique au crafteur :
   -> 30% du prix constructeur par item déposé
   -> Pourcentage paramétrable par le chef (entre min et max défini par les admins)

LOG généré :
  "[date&heure] [pseudo] a crafté X items [item] et a reçu X¢"
```

---

### Flux de vente — Contrat B2B

#### Prix de vente B2B

**Fourchette : 125% à 150% du prix constructeur.** Le vendeur négocie le prix exact dans cette fourchette selon le contrat.

```
CONTRAT FACTION -> FACTION (constructeur) :
  1. Vendeur contacte une faction ou nation (pas un joueur individuel)
     (permission requise : vendre-items-crafts)
  2. Contrat établi : quantité + prix (entre 125% et 150% du prix constructeur)
     + faction destinataire définie
  3. Vendeur récupère les items du coffre selon la quantité du contrat
  4. Vendeur livre physiquement à l'acheteur
  5. Acheteur valide la livraison -> paiement déclenché automatiquement
     (permission requise acheteur : acheter-passer-commande-compte-groupe)
     (l'argent est débité du compte de GROUPE, pas du joueur individuel)

CONTRAT FACTION -> INDIVIDUEL (orgas/nations NON-constructrices) :
  Les organisations et nations qui ne sont pas constructrices peuvent
  revendre les items achetés aux joueurs individuels.
  Prix minimum : prix constructeur + 25% (identique à la fourchette B2B)
  Le contrat peut être passé avec une faction OU un individuel.
```

#### Répartition de l'argent — Qui reçoit quoi, et quand

```
AU DÉPÔT (instantané, avant toute vente) :
  -> Le crafteur reçoit 30% du PRIX CONSTRUCTEUR (référence fixe)
     par item, immédiatement à chaque dépôt en coffre
  -> Ce paiement ne dépend pas du prix de vente final — il est garanti
  -> ⚠️ Cet argent est CRÉÉ PAR LE SERVEUR (ex nihilo) — il n'est PAS
     déduit de la banque/trésorerie de la faction. Le crafteur est
     payé sans que la faction perde un centime.

À LA VENTE (au moment de la transaction validée) :
  -> Le vendeur reçoit 25% du PRIX CONSTRUCTEUR (référence fixe),
     directement à la validation de la vente
  -> La faction reçoit TOUT LE RESTE du prix de vente réel
     (prix de vente réel [125-150% constructeur] moins les 30% + 25%
     déjà versés au crafteur et au vendeur)
     -> Cet argent sert plus tard à financer la fabrication future

EXEMPLE (prix constructeur = 20¢, vendu à 150% = 30¢) :
  Crafteur  : 30% x 20¢ = 6¢ (versé au dépôt)
  Vendeur   : 25% x 20¢ = 5¢ (versé à la vente)
  Faction   : 30¢ - 6¢ - 5¢ = 19¢ (le reste du prix de vente réel)

  -> Vendre au prix maximum (150%) profite directement à la faction,
     puisque crafteur et vendeur touchent un montant fixe peu importe
     le prix de vente final.
```

---

### Logs du coffre de faction

> **Aucune limite de contrats actifs simultanés** — une faction peut avoir autant de contrats en cours qu'elle le souhaite.

**Interface** : les logs (coffre, craft, contrats) s'affichent dans une **interface scrollable** (GUI), pas une commande texte défilante — permet de parcourir l'historique complet confortablement.

Chaque action sur le coffre génère un log horodaté :

#### Logs coffre (items)

```
[date&heure] [pseudo] a déposé X [item] dans le coffre
[date&heure] [pseudo] a retiré X [item] du coffre
```

#### Logs craft & paiement crafteur

```
[date&heure] [pseudo] a crafté X [item] et a reçu X¢
```

#### Logs contrats & transactions

```
[date&heure] Contrat passé par [acheteur pseudo] :
             achat de X [item] pour X¢ de la faction [vendeur]

[date&heure] [vendeur pseudo] a retiré X [item] du coffre
             (contrat #ID avec [faction acheteur])

[date&heure] [acheteur pseudo] a ajouté X [item] dans le coffre
             (livraison validée — contrat #ID)

[date&heure] [vendeur pseudo] a reçu X¢ (25% de la vente — contrat #ID)
```

---

### Paramétrage — Prix initial GM + fourchette d'ajustement chef

Le prix constructeur **conserve une fourchette**, mais elle n'est plus universelle et fixe pour tous les items — elle est calibrée **autour d'un prix initial défini par un GM**, au cas par cas, lors de la création de l'item (adapté à son utilité réelle et au coût de sa recette). Tous les autres prix (vendeur, B2B, majoration) continuent d'être **calculés automatiquement en pourcentage** de ce prix constructeur, exactement comme prévu.



| Paramètre | Gestion |
|---|---|
| Prix constructeur initial | Fixé manuellement par un GM à la création de l'item |
| Fourchette d'ajustement chef | **±10% autour du prix initial fixé par le GM** |
| Recette de craft | Créée manuellement par un GM — ressources et quantités définies au cas par cas |
| Pourcentage crafteur min/max | Fourchette dans laquelle le chef peut fixer la part du crafteur (défaut 30%) |
| Fourchette prix B2B | 125% à 150% du prix constructeur ACTUEL |
| Majoration non-constructeur | +25% minimum au-dessus du prix constructeur ACTUEL |

#### Commandes GM — Gestion des items uniques

| Commande | Description | Permission | Nœud |
|---|---|---|---|
| `/e admin create <organisation> <nom>` | Crée un nouvel item unique, ouvre l'éditeur de recette et de prix initial | GM | `wayrift.entreprise.admin.create` |
| `/e admin setprice <item> <prix>` | Définit le prix constructeur initial de l'item | GM | `wayrift.entreprise.admin.setprice` |
| `/e admin setrecipe <item>` | Ouvre l'éditeur de recette (ressources + quantités) | GM | `wayrift.entreprise.admin.setrecipe` |
| `/e admin editprice <item> <prix>` | Modifie le prix initial d'un item existant (rééquilibrage) | GM | `wayrift.entreprise.admin.editprice` |

#### Commande chef — Ajustement du prix

| Commande | Description | Permission | Nœud |
|---|---|---|---|
| `/e setprice <item> <prix>` | Ajuste le prix constructeur dans la fourchette autorisée | chef | `wayrift.entreprise.setprice` |

### Paramétrage chef d'organisation

| Paramètre | Description |
|---|---|
| Pourcentage crafteur | Entre le min et max global (défaut 30%) |
| Prix constructeur | Dans la fourchette admin |
| Attribution des permissions | Chef définit qui a accès au coffre parmi les responsables |

---

### Commandes

| Commande | Description | Permission | Nœud |
|---|---|---|---|
| `/e` | Affiche le menu d'entreprise | joueur | `wayrift.entreprise.menu` |
| `/e list` | Liste toutes les entreprises | joueur | `wayrift.entreprise.list` |
| `/e <nom>` | Ouvre l'interface d'une entreprise | joueur | `wayrift.entreprise.view` |
| `/e create` | Crée une entreprise | joueur | `wayrift.entreprise.create` |
| `/e invite <joueur> <nom>` | Invite un joueur | chef | `wayrift.entreprise.invite` |
| `/e join <nom>` | Rejoint une entreprise | joueur | `wayrift.entreprise.join` |
| `/e leave <nom>` | Quitte une entreprise | membre | `wayrift.entreprise.leave` |
| `/e disband <nom>` | Supprime définitivement (double confirmation) | chef | `wayrift.entreprise.disband` |
| `/e setqg` | Définit la position du QG | chef | `wayrift.entreprise.setqg` |
| `/e kick <joueur>` | Exclure un joueur | chef | `wayrift.entreprise.kick` |
| `/e setrole <joueur> <rôle>` | Définit le rôle | chef | `wayrift.entreprise.setrole` |
| `/e stock` | Ouvre le coffre de faction (selon permissions) | selon permission | `wayrift.entreprise.stock` |
| `/e logs` | Affiche les logs du coffre et des contrats | chef/responsable | `wayrift.entreprise.logs` |
| `/e contrat create <entité> <quantité> <prix>` | Crée un contrat | vendeur | `wayrift.entreprise.contrat.create` |
| `/e contrat list` | Liste les contrats actifs | chef/vendeur | `wayrift.entreprise.contrat.list` |
| `/e contrat validate <id>` | Valide la livraison et déclenche le paiement | acheteur | `wayrift.entreprise.contrat.validate` |
| `/e contrat cancel <id>` | Annule un contrat | chef/vendeur | `wayrift.entreprise.contrat.cancel` |

---

### Coffre de faction — interactions physiques

Le coffre de faction est un **bloc physique** qui donne accès à une interface virtuelle.

| Interaction | Action | Permission requise |
|---|---|---|
| **Clic gauche** | Dépose les items custom directement (sans ouvrir l'interface) | `crafter-items-custom` uniquement — pas besoin de `acceder-coffre-faction` |
| **Clic droit** | Ouvre l'interface complète du coffre | `acceder-coffre-faction` |

> Le clic gauche facilite le dépôt pour les crafteurs : ils n'ont pas besoin de voir le contenu du coffre, juste de déposer. Ils n'ont pas besoin de la permission d'ouverture du coffre.

---

### Items non activés — règles

- Les items non activés **ne peuvent pas être échangés entre joueurs**
- Le crafteur **ne peut pas les dropper**
- Ils sont **obligatoirement amenés dans le coffre de faction** pour être déposés

---

### Contrats — Annulation libre à tout moment

**Pas de délai d'expiration fixe.** N'importe quelle partie (vendeur OU acheteur) peut annuler le contrat à tout moment via commande, si l'accord ne convient plus.

```
/e contrat cancel <id>
  -> Utilisable par le vendeur OU l'acheteur, à tout moment
  -> Chacun choisit si l'accord lui convient toujours ou non
  -> Aucune pénalité pour annulation — le contrat est simplement annulé
```

---

### Points ouverts

Aucun point ouvert restant sur ces sujets — voir décisions ci-dessus (pas de limite de contrats, logs via interface scrollable, fourchette d'ajustement 10%).

---

### Dépendances & Liaisons

- **FactionModule** — les entreprises appartiennent à une Organisation
- **NationModule** — les Nations participent aussi au commerce B2B
- **EcoModule** — prix des ressources utilisés dans les recettes de craft

---

*WayRift — V3 — Confidentiel*

---

### Note — Progression des métiers (V2+)

La progression dans un métier se fait **naturellement par la pratique** :
- Miner → monte le niveau Mineur
- Pêcher → monte le niveau Pêcheur
- Forger → monte le niveau Forgeron
- Soigner → monte le niveau Médecin
- etc.

Pas de système de points ou d'XP à dépenser — le niveau reflète l'activité réelle du joueur. Plugin : AdvancedJobs + AdvancedSkills (V2).

---

### Dépendances & Liaisons

- **FactionModule** — les entreprises appartiennent à une Organisation
- **NationModule** — les Nations participent aussi au commerce B2B
- **EcoModule** — prix des ressources utilisés dans les recettes de craft

---

*WayRift — V3 — Confidentiel*

---

## CDC — Permissions & Grades

### Infrastructure technique

| Paramètre | Valeur |
|---|---|
| Serveur | Java Paper/Purpur — OVH VPS 12 Go RAM / 8 cœurs |
| Import mondes WorldPainter | Accès FTP obligatoire (FileZilla) |
| Sauvegardes | Quotidienne à 00h00 |
| Restauration | Admin et Développeur uniquement |
| Optimisation | Pré-génération des chunks, view-distance réduite, minerais à 0 dans les mondes importés, déchargement des mondes inactifs |
| PvP | Toujours actif — pas de zone sans PvP sauf hôpital et zones protégées définies |

> Point ouvert : snapshots ponctuels avant events GM — à définir.

---

### Grades staff — 8 niveaux

| Grade | Rôle principal | Accès jeu | Accès Discord |
|---|---|---|---|
| **Admin** | Gestion globale du serveur, décisions finales | Complet | Complet |
| **Développeur** | Accès technique uniquement (code, plugins, config) | Technique uniquement — aucun pouvoir de sanction | Technique |
| **Modérateur** | Surveillance silencieuse — texte/chat, spectateur | Spectateur + commandes staff non intrusives | Oui |
| **Modérateur RP** | Correction comportements déplacés ou non RP | Peut interagir et déranger les joueurs si nécessaire | Oui |
| **Builder** | Construction et aménagement des mondes | Build + WorldEdit | Non (usage interne) |
| **GameMaster (GM RP)** | Orchestration des events, guerres, scènes RP | Toutes commandes GM | Annonces |
| **CM** | Relation joueurs hors jeu | Aucune commande en jeu | Complet |
| **Joueur** | Joueur standard | Selon rang VIP | Selon accès |

#### Précisions par grade

**Modérateur**
- Surveillance texte/chat et Discord
- Mode spectateur pour observer sans être vu
- Commandes staff passives (logs, historique)
- Ne peut pas intervenir directement sur les joueurs en jeu

**Modérateur RP**
- Peut intervenir directement en jeu pour corriger un comportement déplacé ou non RP
- Peut déranger un joueur si nécessaire (tp, avertissement en jeu, gel temporaire)
- Pas de pouvoir de sanction définitive (warn/mute/ban = Modérateur ou Admin)

**CM (Community Manager)**
- Interaction joueurs sur Discord et hors jeu uniquement
- Aucune commande en jeu — jamais connecté en tant que staff
- Gestion de la communauté, annonces, relations publiques

**Développeur**
- Accès technique complet (plugins, config, FTP, base de données)
- Aucun pouvoir de sanction ou d'intervention sur les joueurs
- Ne peut pas warn, mute, ban ou interagir avec les joueurs en jeu

---

### Hiérarchie des entités joueur

```
Groupe (max 15 membres + adhérents illimités)
  └-> Organisation simple (30 membres) — déblocage Admin/GM après ticket
        └-> Organisation avancée (50 membres) — déblocage Admin/GM après ticket
              └-> Nation (75 gratuit + achat jusqu'à 100 membres) — déblocage Admin/GM après ticket
                  (voir V1.md (section NationModule) — système désormais séparé)
```

#### Commandes de création et déblocage

| Action | Commande | Qui | Coût |
|---|---|---|---|
| Créer un groupe | `/creategroupe` | Joueur | Payant en jeu (S1 : gratuit, S2+ : **35 000¢**) |
| Passer Groupe → Organisation | Commande Admin/GM après ticket | Admin/GM | Conditions remplies |
| Passer Organisation → Nation | Commande Admin/GM après ticket | Admin/GM | Conditions remplies |
| Créer un sous-groupe (titre) | `/createtitle` ou équivalent | Chef de groupe | Gratuit |
| Attribuer un titre à un membre | Chef de groupe | Chef | — |

> Pas de `/createfaction` — la création directe d'une organisation ou d'une nation n'est pas accessible aux joueurs.

---

### Sous-groupes (Titres) — Système de permissions

#### Principe

Un **groupe** est le regroupement de joueurs. Un **sous-groupe** (ou titre) est un rôle interne créé par le chef, avec ses propres permissions. Un joueur peut appartenir à **plusieurs titres** dans son groupe.

- Un joueur peut appartenir à **maximum 2 groupes simultanément**
- Dans chaque groupe, il peut cumuler **plusieurs titres**
- Le serveur n'impose aucune permission par défaut — le chef configure librement
- Permission spéciale **"Gérer les permissions acquises"** : permet d'attribuer/retirer à d'autres uniquement les permissions qu'on possède soi-même, jamais au-delà

---

### Catalogue des permissions attribuables aux titres

#### Administration du groupe & titres

| Permission | Niveau minimum | Attribuable | Notes |
|---|---|---|---|
| Gérer les permissions acquises | Groupe | Oui | Ne peut donner que ce qu'on possède soi-même |
| Créer un sous-groupe (titre) | Groupe | Non — chef uniquement | — |
| Supprimer un sous-groupe | Groupe | Non — chef uniquement | — |
| Inviter un joueur dans le groupe | Groupe | Oui | — |
| Exclure un membre | Groupe | Oui | — |
| Attribuer un titre à un membre | Groupe | Oui | Si permission accordée |
| Modifier les permissions d'un titre | Groupe | Oui | Dans la limite de ses propres permissions |

#### Claim — Construction

| Permission | Niveau minimum | Attribuable | Notes |
|---|---|---|---|
| Poser des blocs | Groupe | Oui | Dans le claim du groupe |
| Casser des blocs | Groupe | Oui | Dans le claim du groupe |
| Poser du feu | Groupe | Oui | — |
| Utiliser des explosifs | Groupe | Oui | — |
| Créer une sous-zone protégée | Groupe | Oui | Zone dans le claim |

#### Claim — Interactions

| Permission | Niveau minimum | Attribuable | Notes |
|---|---|---|---|
| Ouvrir les portes | Groupe | Oui | — |
| Ouvrir les trappes | Groupe | Oui | — |
| Utiliser les boutons | Groupe | Oui | — |
| Utiliser les leviers | Groupe | Oui | — |
| Utiliser les plaques de pression | Groupe | Oui | — |
| Interagir avec la redstone | Groupe | Oui | — |
| Utiliser les fourneaux | Groupe | Oui | — |
| Utiliser les tables de craft | Groupe | Oui | — |
| Interagir avec les PNJ (Citizens) | Groupe | Oui | — |
| Interagir avec les animaux | Groupe | Oui | — |
| Utiliser les montures | Groupe | Oui | — |
| Récolter les cultures | Groupe | Oui | — |

#### Stockage

| Permission | Niveau minimum | Attribuable | Notes |
|---|---|---|---|
| Accéder au coffre de faction | Groupe | Oui | Ouvrir l'interface (clic droit) |
| Déposer des items custom (crafteur) | Groupe | Oui | Clic gauche uniquement — pas besoin d'ouvrir le coffre |
| Retirer des items custom (vendeur) | Groupe | Oui | Pour répondre aux contrats uniquement |
| Retirer tout bloc (magasinier) | Groupe | Oui | Dépôt et retrait de n'importe quel bloc |
| Accéder aux logs du coffre | Groupe | Oui | Lecture uniquement |

#### Argent & Économie

| Permission | Niveau minimum | Attribuable | Notes |
|---|---|---|---|
| Payer avec l'argent de faction | Groupe | Oui | Avec plafond défini par le chef |
| Gérer les impôts (/settax) | Groupe | Oui | — |
| Voir les impôts (/whotaxe) | Groupe | Oui | — |
| Passer un contrat de vente | Groupe | Oui | Rôle Vendeur |
| Signer un contrat d'achat | Groupe | Oui | Rôle Acheteur — débite le compte du groupe |
| Acheter un terrain/parcelle (/WorldBuy) | Nation | Non — chef uniquement | — |
| Poster une annonce sur le panneau de la Capitale | Tous | Oui | Accessible à tous les joueurs |

#### Diplomatie & Contrats

| Permission | Niveau minimum | Attribuable | Notes |
|---|---|---|---|
| Passer un contrat B2B | Organisation | Oui | — |
| Rompre un contrat | Organisation | Non — chef uniquement | — |
| Modifier le statut diplomatique | Organisation | Non — chef uniquement | — |
| Déclarer la guerre | Nation | Non — chef uniquement | — |
| Voter pour une décision interne | Groupe | Oui | — |

#### Territoire

| Permission | Niveau minimum | Attribuable | Notes |
|---|---|---|---|
| Revendiquer un chunk (claim) | Groupe | Oui | — |
| Abandonner un chunk | Groupe | Oui | — |
| Créer une sous-zone | Groupe | Oui | — |
| Définir le spawn du groupe | Groupe | Non — chef uniquement | — |
| Inviter un joueur temporaire dans le claim | Groupe | Oui | Durée limitée |

---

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

### Sauvegardes

**Politique simple pour l'instant : une sauvegarde automatique chaque matin.** Pas de snapshot ponctuel avant les events GM — jugé non nécessaire à ce stade.

| Paramètre | Valeur |
|---|---|
| Fréquence | Quotidienne, chaque matin |
| Déclenchement | Automatique |
| Snapshots pré-event | Non implémenté (pas nécessaire pour l'instant) |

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
| **Intelligence** | +5% sur l'XP de personnage gagné (métiers/skills) | +15% (3 pts) | Spécialisation métier rapide |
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
  -> Le titre raconte "qui il est maintenant", pas un contrat figé sur les stats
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
  3 points en Intelligence -> monte ses métiers 15% plus vite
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
  -> Le titre est une étiquette narrative, pas un contrat figé sur les stats
```

> Objectif si implémenté : déplacer la décision du joueur de "j'optimise mon build" vers "je choisis qui je redeviens" — sans toucher au système de points déjà calibré.

---

### Succès (Achievements) — principe partiel, détails à confirmer

Ox a directement évoqué les **achievements** comme l'une des sources possibles de progression du niveau de compte. En revanche, la revue de l'export n'a pas retrouvé d'approbation explicite pour les trois catégories ci-dessous ni pour la commande `/success`. Elles restent donc une **spécification proposée**, pas une exigence validée :

```
- 3 types proposés : Communs, Légendaires (annoncés serveur), Secrets (condition cachée)
- Interface proposée : /success
```

> **Points ouverts** : confirmer les catégories, l'interface et les critères ; ne pas reprendre les anciennes valeurs de contribution à un score « Influence », le système Influence/Puissance historique ayant été remplacé.

---

### Sanctions — Procédure de médiation

#### Qui peut sanctionner

| Grade | Peut sanctionner |
|---|---|
| Admin | Oui — toutes sanctions |
| Modérateur | Oui — warn, mute, ban |
| Modérateur RP | Oui — warn, mute, ban |
| Développeur | Non |
| Builder | Non |
| GM | Non |
| CM | Non |

#### Procédure de médiation

```
1. Le Modérateur demande au joueur de s'éloigner du groupe
   ou de se mettre à l'écart discrètement

2. Mise à l'écart du joueur :
   -> En jeu : TP dans une zone isolée (si la situation le permet)
   -> Discord : si nécessite une preuve vidéo ou une contestation

3. Pendant la mise à l'écart :
   -> Le joueur n'a aucune interaction RP avec les autres
   -> Le Modérateur discute avec le joueur
   -> Vérification des antécédents et notes du joueur
   -> Débat sur la situation

4. Décision de sanction adéquate :
   -> Avertissement (warn) : -50 pts réputation (vers 500)
   -> Mute : -100 pts réputation (vers 500)
   -> Ban temporaire : -200 pts réputation (vers 500)
   -> Ban définitif : Admin uniquement
```

---

### Points ouverts

Aucun point ouvert restant — mort RP demandée via ticket (confirmé), coût de redistribution fixé à 25 tokens (voir ci-dessus).

---

### Dépendances & Liaisons — Équilibrage

⚠️ **La branche Charisme (+5%/point sur les gains/pertes de réputation) dépend directement des valeurs de base de V1.md (section ReputationModule).** Si les valeurs d'actions (vote +3, revive +4, etc.) changent, l'impact réel de Charisme change aussi — à revérifier ensemble.

⚠️ **La branche Prospérité (cashback au wipe) dépend indirectement de l'économie globale** (V1.md (section EcoModule)) — plus les joueurs accumulent d'argent, plus le cashback est significatif. Pas de calcul chiffré direct, mais à garder en tête si l'économie globale est rééquilibrée.

- **V1.md (section ReputationModule)** — Le prestige (Charisme) et les sanctions affectent/dépendent de la réputation
- **V1.md (section PlayerModule)** — Coffre Objets Perdus, mécaniques de wipe partagées
- **V1.md (section Tebex & Rangs VIP)** — Tokens utilisés pour le wipe prestige (250 tokens fixe)
- **V1.md (section EcoModule)** — Dépendance indirecte via la branche Prospérité

---

*WayRift — V3 — Confidentiel*

---

## CDC — Events Game Master

> Ce document recense les events orchestrés par les GM. Chaque event a ses propres règles, conditions et conséquences. Les GM ont la liberté d'adapter les paramètres selon le contexte narratif.

---

### Event 01 — La Traque

#### Concept

Le GM déclare un état de traque contre les joueurs Infâmes (< 100 pts de réputation) et les factions de basse réputation. Les joueurs traqués ont deux options : **remonter au-dessus de 100 pts** avant la fin de l'event, ou **survivre** en se cachant ou en se défendant.

#### Déclenchement

- Déclenché par un GM via commande
- Annonce serveur au lancement (nom des factions/joueurs ciblés si pertinent narrativement)
- Durée : **définie par le GM selon le contexte** (une soirée, une nuit RP, plusieurs jours)

#### Camps

| Camp | Qui | Condition d'accès |
|---|---|---|
| **Chasseurs** | Joueurs à réputation ≥ 1000 (Légendaire) | Automatique — identifiables via leur icône Légendaire (colombe/étoile) sur le nameplate |
| **Traqués** | Joueurs réputation < 100 (Infâmes) | Automatique — tous les Infâmes sont ciblés |
| **Neutres** | Joueurs entre 100 et 750 | Pas impliqués directement |

#### Règles — Traqués

```
Option 1 — Remonter au-dessus de 100 pts avant la fin de l'event
  -> Faire des actions positives intensives (jusqu'à +100 pts en 1 semaine possible)
  -> Si réputation ≥ 100 avant la fin : le joueur sort du statut de traqué

Option 2 — Survivre
  -> Se cacher, fuir, ou s'organiser pour contre-attaquer
  -> Les Infâmes peuvent s'allier et contre-attaquer les chasseurs
```

#### Conséquences si tué pendant la traque

| Profil | Conséquence |
|---|---|
| **Chef de faction Infâme / Représentant** | **Mort RP** — wipe du personnage déclenché |
| **Joueur Infâme solo ou membre** | **Coma prolongé** — durée : 1 soirée complète |
| **Chasseur tué par un Infâme** | **Coma prolongé** — durée : 1 soirée complète |

> Le coma prolongé empêche le joueur de jouer pendant toute la soirée — pas de revive possible avant la fin du délai.

#### Récompenses — Chasseurs

- **Récompense en ¢ par tête Infâme tuée** — montant défini par le GM avant le lancement
- Le montant peut varier selon la réputation de la cible (chef de faction = prime plus élevée)
- Récompense versée automatiquement à la fin de l'event ou au kill selon configuration GM

#### Récompenses — Traqués survivants

- Survie jusqu'à la fin de l'event = **bonus de réputation** (montant défini par le GM)
- Remontée au-dessus de 100 pts pendant l'event = **bonus supplémentaire** (montant défini par le GM)

#### Commandes GM

| Commande | Description | Nœud |
|---|---|---|
| `/gm traque start <durée>` | Lance l'event de traque avec durée en minutes | `wayrift.events.gm.traque.start` |
| `/gm traque setprime <montant>` | Définit la prime par tête Infâme | `wayrift.events.gm.traque.setprime` |
| `/gm traque setprime <uuid> <montant>` | Prime spéciale pour un joueur ciblé | `wayrift.events.gm.traque.setprime.target` |
| `/gm traque end` | Termine l'event manuellement | `wayrift.events.gm.traque.end` |
| `/gm traque status` | Affiche les stats en cours (kills, survivants) | `wayrift.events.gm.traque.status` |
| `/gm coma <uuid> <minutes>` | Place un joueur en coma prolongé | `wayrift.events.gm.coma` |

#### Narrative

> *L'ordre est rétabli ce soir. Les forces de la lumière chassent les ombres. Mais les ombres ne fuient pas toujours...*

Cet event est conçu pour créer une tension narrative entre les factions bienveillantes et les mafias. Il pousse les Infâmes à faire un choix — se racheter ou se défendre. Il récompense les joueurs honorables sans rendre les Infâmes impuissants.

---

### Event 02 — À venir

> D'autres events seront documentés ici au fil de la conception.

---

### Notes générales sur les events GM

- Les GM ont la liberté d'adapter tous les paramètres selon le contexte narratif
- Un event peut être déclenché à tout moment sans préavis ou avec une mise en scène préalable
- Les events malveillants (comme La Traque) sont réservés aux contextes narratifs validés
- Les snapshots doivent être créés avant tout event majeur (`/snapshot create <nom>`)

---

### Dépendances & Liaisons

- **ReputationModule** — l'event Traque cible les joueurs selon leur réputation
- **PlayerModule** — coma prolongé, mécaniques de mort liées à l'event

---

*WayRift — V3 — Confidentiel*

---

## CDC — Tebex & Rangs VIP

> ⚠️ Document à vérifier et valider par Ox avant intégration définitive.

### Feuille de route — Ce qui est nécessaire quand

#### Saison 1 — Requis à l'ouverture
- Les 4 rangs (Joueur, VIP, VIP+, VIP Premium) avec tous leurs avantages listés dans ce document
- Système Tokens complet (achat, prix, usage prestige)
- Kart, Pets, Coffre banque, Housing par catégorie

#### Saison 2+ — Non prioritaire, à développer plus tard
> Les 5 points ci-dessous sont volontairement repoussés — pas nécessaires à l'ouverture, à ne pas développer avant validation explicite.
- Glow effect
- Fly mode dans les parcelles
- Boosts XP hebdomadaires
- Gold XP
- Messages de connexion personnalisés

---

### Tokens — Système & Prix

| Paramètre | Valeur |
|---|---|
| Prix token en jeu | 500¢ |
| Prix token Tebex | **5€ pour 100 tokens** |
| Lootbox | 100 tokens (5€) |
| Wipe prestige | 250 tokens (~12.50€ ou ~10 sem de farm modéré) |
| Tokens gardés à la mort | Oui |

> Les lootboxes à 100 tokens contiennent des cosmétiques (skins, pets, effets). Le contenu exact est à définir pour éviter tout avantage gameplay.

---

### Prix des abonnements

| Rang | Prix mensuel |
|---|---|
| Joueur | Gratuit |
| VIP | 12$ / mois |
| VIP+ | 25$ / mois |
| VIP Premium | 45$ / mois |

---

### Vue d'ensemble — 4 rangs

| Avantage | Joueur | VIP | VIP+ | VIP Premium |
|---|---|---|---|---|
| Salaire passif (hors groupe) | 50¢/15min | 100¢/15min | 150¢/15min | 250¢/15min |
| Surplus salaire (créé ex nihilo) | — | +10% | +25% | +50% |
| Réduction prix groupes | 100% | 90% | 85% | 75% |
| Taxes | 100% | 80% | 70% | 50% |
| Kart utilisable | ❌ (aucun abonnement actif) | ✅ | ✅ | ✅ |
| Durabilité kart | 3 (joueur→joueur) | 5 | 10 | 20 |
| Vitesse kart | 5.3 blocs/s | 6 blocs/s | 7 blocs/s | 9 blocs/s |
| Montures dédiées | 1 | 1 | 2 | 3 |
| Zone housing | Cat. 1 | Cat. 2 | Cat. 3 | Cat. 4 |
| Armurie | ❌ | Outils | Outils | Outils + Armures |
| Animaux de ferme | ❌ | ❌ | ❌ | ✅ |
| Pets disponibles | Commun | Commun | Rare | Légendaire |
| Skin exclusif | ❌ | ❌ | Skin VIP+ | Skin VIP+ + Skin Premium |
| Coffre banque (lignes extra max) | +2 | +3 | +4 | +5 |
| Faim réduite | — | — | -25% | -50% |
| Expiration contrats B2B | 2 jours | 2 jours | 2 jours | 2 jours |

---

### Joueur (sans rang VIP)

#### Économie & Salaire
- Salaire passif : **50¢ par quart d'heure** si pas dans un groupe
- Taux de salaire : x1
- Prix création/évolution de groupes : **100%** (prix normal)
- Taxes : **100%** (taux normal)
- Surplus VIP : aucun

#### Déplacements
- **Kart** : **inutilisable** — le kart nécessite un abonnement VIP actif pour fonctionner, quel que soit son mode d'acquisition
- **Monture** : 1 cheval dédié (inaccessible par les autres joueurs)

#### Housing (Capitale)
- Accès parcelles : **Zone de catégorie 1** — plots définis par le responsable (~2 semaines de farm)

#### Équipement & Divers
- Armurie : ❌
- Animaux de ferme : ❌
- Pets : **Commun** (chat, chien, cochon, poule, mouton, lapin, perroquet)
- Skin exclusif : ❌

#### Coffre de banque
- 6 slots de base + jusqu'à **2 lignes supplémentaires** achetables en jeu ou tokens

#### Revive automatique (si demandé)
- Immédiatement : **1000¢**
- Après 1h : **500¢**
- Après 2h : **0¢**

---

### VIP — 12$/mois

#### Housing (Capitale)
- Accès parcelles : **Zone de catégorie 2** — plots définis par le responsable (~3 semaines de farm)

#### Économie & Salaire
- Salaire passif : **100¢ par quart d'heure** (hors groupe)
- Surplus VIP : **+10% créé ex nihilo** (non prélevé sur la faction)
- Prix création/évolution de groupes : **90%**
- Taxes : **80%**

#### Déplacements
- **Kart** : achetable en boutique (2 500¢). Durabilité **24 utilisations**. Vitesse : **6 blocs/s**. Utilisable uniquement tant que l'abonnement VIP est actif
- **Monture** : 1 cheval dédié

#### Équipement & Divers
- Armurie : ✅ Outils uniquement
- Animaux de ferme : ❌
- Pets : **Commun** (chat, chien, cochon, poule, mouton, lapin, perroquet)
- Skin exclusif : ❌

#### Coffre de banque
- 6 slots de base + jusqu'à **3 lignes supplémentaires** achetables en jeu
- Si le VIP expire : items des lignes supplémentaires récupérés à l'ouverture du coffre

---

### VIP+ — 25$/mois

#### Housing (Capitale)
- Accès parcelles : **Zone de catégorie 3** — plots définis par le responsable (~3.5 semaines de farm)

#### Économie & Salaire
- Salaire passif : **150¢ par quart d'heure** (hors groupe)
- Surplus VIP : **+25% créé ex nihilo**
- Prix création/évolution de groupes : **85%**
- Taxes : **70%**
- **Faim réduite de 25%**

#### Déplacements
- **Kart** : achetable en boutique (2 500¢). Durabilité **24 utilisations**. Vitesse : **7 blocs/s**. Utilisable uniquement tant que l'abonnement VIP+ est actif
- **Montures** : **2 montures dédiées**

#### Équipement & Divers
- Armurie : ✅ Outils uniquement
- Animaux de ferme : ❌
- Pets : **Rare** (chèvre, poisson globe, abeille, tatou, chauve-souris)
- Skin exclusif : **1 skin VIP+** (distinct du skin Premium)

#### Coffre de banque
- 6 slots de base + jusqu'à **4 lignes supplémentaires** achetables en jeu

---

### VIP Premium — 45$/mois

#### Housing (Capitale)
- Accès parcelles : **Zone de catégorie 4** — plots définis par le responsable (~4 semaines de farm)

#### Économie & Salaire
- Salaire passif : **250¢ par quart d'heure** (hors groupe)
- Surplus VIP : **+50% créé ex nihilo**
- Prix création/évolution de groupes : **75%**
- Taxes : **50%**
- **Faim réduite de 50%**

#### Déplacements
- **Kart** : achetable en boutique (2 500¢). Durabilité **24 utilisations**. Vitesse : **9 blocs/s**. Utilisable uniquement tant que l'abonnement VIP Premium est actif
- **Montures** : **3 montures dédiées**

#### Équipement & Divers
- Armurie : ✅ Outils + Armures
- Animaux de ferme : ✅ (oeufs d'apparition achetables)
- Pets : **Légendaire** (lama, sniffer, axolotl, ghast gentil, poule chevauchée)
- Skin exclusif : **Skin VIP+ + Skin Premium** (2 skins distincts)

#### Coffre de banque
- 6 slots de base + jusqu'à **5 lignes supplémentaires** achetables en jeu

---

### Pets — Liste complète par niveau

| Niveau | Disponible dès | Animaux |
|---|---|---|
| **Commun** | Joueur | Chat, Chien, Cochon, Poule, Mouton, Lapin, Perroquet |
| **Rare** | VIP+ | Chèvre, Poisson globe, Abeille, Tatou, Chauve-souris |
| **Légendaire** | VIP Premium | Lama, Sniffer, Axolotl, Ghast gentil, Poule chevauchée |

> Les pets sont des bébés qui suivent le joueur partout comme un chien. Chaque rang a accès à son niveau ET aux niveaux inférieurs.

---

### Surplus salaire VIP — Principe économique

Le bonus de salaire VIP est **créé ex nihilo** — non prélevé sur la trésorerie de la faction ou du serveur. C'est de la monnaie injectée directement dans l'économie en récompense de l'abonnement.

| Rang | Salaire de base (hors groupe) | Surplus créé ex nihilo | Total reçu |
|---|---|---|---|
| Joueur | 50¢/15min | — | 50¢/15min |
| VIP | 50¢ + bonus | +10% | 55¢/15min |
| VIP+ | 50¢ + bonus | +25% | 62.5¢/15min |
| VIP Premium | 50¢ + bonus | +50% | 75¢/15min |

> Note : les montants affichés dans "Salaire passif" incluent déjà le surplus. Le surplus s'applique sur le salaire de base (50¢).

---

### Avantages supplémentaires — En réflexion

> Ces éléments sont en cours de réflexion, pas encore validés.

| Avantage | Description |
|---|---|
| Glow effect | Halo lumineux autour du joueur — couleur selon rang (à définir) |
| Fly mode parcelles | Vol activable uniquement dans sa parcelle housing |
| Messages custom de connexion | Message personnalisé au join du serveur |
| Badges | Affichés dans le nameplate ou le chat |
| XP boost (compte) | x1.5 ou x2 selon rang — 1h par semaine |
| XP boost (en jeu) | x1.5 ou x2 selon rang — 1h par semaine |
| Gold XP | +1.2x sur les ventes et crafts — durée et fréquence à définir |

---

### Kart — Prix boutique

**2 500¢** — prix unique pour tous les rangs VIP (VIP, VIP+, VIP Premium). Item exclusif VIP, la différenciation se fait sur la durabilité et la vitesse (voir tableau comparatif), pas sur le prix d'achat.

> Prix ajusté depuis 125¢ (jugé trop bas — moins de 15 minutes de farm casual). 2 500¢ représente ~1.6h de farm modéré, un achat réfléchi mais accessible en une session.

---

### Coffre de banque — Prix des cases supplémentaires

Chaque case supplémentaire suit une progression : **case suivante = (prix précédent × 2) − 10%**, avec un **plafond de 10 000¢** par case.

| Case # | Prix |
|---|---|
| 1 | 250¢ |
| 2 | 450¢ |
| 3 | 810¢ |
| 4 | 1 458¢ |
| 5 | 2 624¢ |
| 6 | 4 724¢ |
| 7 | 8 503¢ |
| 8+ | 10 000¢ (plafond) |

> Le coût grimpe rapidement — les premières cases restent accessibles, les suivantes deviennent un vrai investissement. Le plafond à 10 000¢ évite une inflation infinie tout en gardant un coût dissuasif pour le stockage massif.

---

### Points ouverts restants

> Voir la Feuille de route en tête de document — ces 5 points sont pour Saison 2+, pas bloquants pour l'ouverture.

---

### Dépendances & Liaisons — Équilibrage

⚠️ **Le prix du token (500¢) est calibré pour que 250 tokens = 8-10 semaines de farm modéré (V1.md (section EcoModule)).** Si les prix de blocs/minerais changent dans EcoModule, ce prix doit être recalculé pour garder la cible temporelle.

⚠️ **Le prix du kart (2 500¢) et les paliers du coffre banque (250¢ → 10 000¢) sont aussi calibrés sur des fractions d'heures de farm modéré** — même dépendance.

- **V1.md (section EcoModule)** — Source du calcul du prix token, kart, coffre banque (dépendance directe et répétée)
- **V3.md (section Housing & Parcelles)** — Paiement des plots en tokens
- **V1.md (section Permissions & Grades)** — Tokens utilisés pour le wipe prestige (250 tokens fixe, indépendant du prix)

---

*WayRift — V3 — Confidentiel*

---
