# CDC — V1 — Construction

> Périmètre : fonctionnalités réellement nécessaires à V1 uniquement. **Aucune Nation officielle ni score de réputation actif en V1.** Source complète avant découpage : `../Archives/Snapshots/V1_avant_decoupage_versions.md`. Les exigences ultérieures sont transférées vers leur version ou conservées dans la planification lorsque la version reste indécise.

## Sommaire

- [Architecture Technique](#architecture-technique)
- [WorldModule](#worldmodule)
- [PortalModule](#portalmodule)
- [PlayerModule](#playermodule)
- [FactionModule](#factionmodule)
- [EcoModule](#ecomodule)
- [DisplayModule](#displaymodule)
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


---

## CDC — PortalModule

### Responsabilités

- Gérer les trois types de portails livrés en V1 : Instable, Stable, Temporel
- 4 états joueur par monde : Habitant, Visiteur, Exilé, Banni
- Vérifications avant TP : banni, fermé, archivé
- Arrivée à 3 blocs aléatoires si joueur en Down/Coma


---

### Types de portails livrés en V1

| Type | Comportement | Usage | Lore |
|---|---|---|---|
| **Instable** | Se referme après le passage d'un joueur | Usage unique — disparaît après traversée | Portails brisés du multivers |
| **Stable** | Reste ouvert tant qu'il est activé | Navigation standard entre mondes (Multiverse-Core Nether Portals) | Portails réparés par les nations |
| **Temporel** | Accès permanent, sens unique (passé) | Monde minier uniquement | Le monde joueur est vide car son passé a été pillé |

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

---

### Configuration

| Variable | Défaut | Type | Description |
|---|---|---|---|
| `portal.coma-arrival-radius` | 3 | Int | Rayon blocs arrivée si Down/Coma |
| `portal.adventure-mode-visitors` | true | Boolean | Mode Aventure pour les non-habitants |

---

### Dépendances & Liaisons

- **WorldModule** — dépend des mondes déclarés pour créer les liaisons de portails
- **PlayerModule** — gestion de l'arrivée en Down/Coma à travers un portail

---


---

## CDC — PlayerModule

### Responsabilités

- Identité RP : nom unique, algorithme Levenshtein (distance ≤ 2 bloquée), serment obligatoire
- Cycle de vie : Down → Hôpital / Wipe / Revive GM via ReviveMe
- Profil visible selon droits (public, inspection, soi-même, staff)
- Inspection : SPYGLASS, dos, 2 blocs max, 90% inventaire aléatoire
- Wipe : suppression sélective connexions plugins sauf XP compte et achats
- Préparer les événements consultables ultérieurement par le plugin Réputation : score actif à partir de V2, pas en V1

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

### Commandes

| Commande | Description | Permission | Nœud |
|---|---|---|---|
| `/profil [joueur]` | Affiche le profil selon les droits | joueur | `wayrift.player.profil` |
| `/wipe me` | Déclenche le wipe (double confirmation) | joueur | `wayrift.player.wipe` |
| `/player revive <uuid>` | Revive un joueur | GM | `wayrift.player.admin.revive` |
| `/player gm-block <uuid>` | Bloque le choix hôpital/wipe | GM | `wayrift.player.admin.gmblock` |
| `/player wipe <uuid> <raison>` | Force un wipe | admin | `wayrift.player.admin.wipe` |

---

### Configuration

| Variable | Défaut | Type | Description |
|---|---|---|---|
| `player.rp-name-levenshtein-threshold` | 2 | Int | Distance similarité nom RP max |
| `player.wipe-block-days-min` | 3 | Int | Jours blocage min après wipe |
| `player.wipe-block-days-max` | 5 | Int | Jours blocage max après wipe |
| `player.down-warning-hearts` | 2 | Int | Cœurs restants déclenchant l'avertissement visuel |

---

### Coffre "Objets Perdus" — Récupération centralisée


```
Fonctionnement (type Ender Chest, mais RETRAIT UNIQUEMENT) :
  -> Aucun dépôt manuel possible — le système y place les items automatiquement
  -> Le joueur peut uniquement RÉCUPÉRER ce qui s'y trouve
  -> Accessible depuis n'importe où (comme un Ender Chest classique)

Sources qui alimentent ce coffre :
  - Items d'un coffre de banque expiré
  - Autres pertes à définir au cas par cas
```

#### Commandes

| Commande | Description | Permission | Nœud |
|---|---|---|---|
| `/objetsperdu` | Ouvre le coffre Objets Perdus du joueur | joueur | — |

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


---

## CDC — FactionModule (Groupe & Organisation)

### Banque / coffre de faction — UN SEUL système V1

**Le coffre de faction EST la banque du Groupe ou de l’Organisation.** Il s’agit d’un coffre physique présent dans le monde qui ouvre une interface de stockage collectif comparable à un coffre Ender partagé. Seuls les membres autorisés accèdent à son contenu. Capacité de stockage de base limitée en V1 ; agrandissements ultérieurs en échange de ressources, **version, capacités, prix et paliers non fixés**. Ne pas créer un module bancaire distinct ni confondre ce stockage collectif avec les coffres personnels/VIP.

Le plugin V1 assure la création et la progression des Groupes/Organisations, les rôles et titres, l’attribution et le contrôle des permissions, la banque/coffre, le commerce général et les journaux. Une activité dite « entreprise » n’est pas une nouvelle catégorie d’entité : elle relève du RP de l’Organisation jusqu’à ce que des outils complémentaires soient spécifiés, fonction par fonction, pour V3 ou V4.

### Taxes et impôts — données V1, réputation ultérieure

Le fonctionnement fiscal de base et les paiements sont V1. Enregistrer les données nécessaires à une future prise en compte par la réputation (identifiants, transaction, montant, échéance et horodatage lorsque disponibles). Le schéma détaillé et les effets sur la réputation sont à concevoir ; **aucun vote ni changement de score de réputation à implémenter en V1**.

### Succession — héritier désigné (V1)

Un chef peut désigner un héritier officiel, joueur ou faction. Lors du wipe du chef, trésorerie et titres sont transmis à l’héritier désigné. Les conflits d’héritage et commandes restent à définir (voir points ouverts).

### Prisonnier — dispositif V1

Bottes de ralentissement retirables uniquement au moyen d’une clé ; sac limitant la vision du porteur au-delà de trois blocs ; cagoule masquant l’identité aux inspections tout en laissant une vision normale au porteur. Les durées et conditions d’usage restent à spécifier.



> Ce module couvre le **Groupe** et l'**Organisation** (simple/avancée) uniquement. La **Nation** n’est prise en charge par un plugin qu’en V6 : voir **[CDC V6](V6.md) — création officielle des Nations ; détails historiques non activés par défaut**. Justification de cette séparation : **CDC_Gameplay_Layers.md**.

---

### Architecture — 2 niveaux

| Niveau | Membres max | Déblocage | Droits spéciaux |
|---|---|---|---|
| **Organisation avancée** | 50 | Ticket staff + **18 membres différents connectés par semaine** + **tous les claims du palier précédent achetés** | Identique à Organisation simple — uniquement plus de capacité (50 vs 30) |

> Les coûts et leur méthode de calcul sont centralisés dans `Documentation/Specifications/Economie/Modele_Economique.md`.

> **Nouvelle condition de montée de palier** : une faction doit avoir acheté **tous les claims accessibles à son palier actuel** avant de pouvoir monter au palier suivant. Empêche une faction de progresser en négligeant complètement son territoire.

> La hiérarchie libre de sous-groupes (titres, permissions personnalisées) est disponible **dès le niveau Groupe** — ce n'est pas une exclusivité de l'Organisation avancée. La seule vraie différence entre Organisation simple et avancée est la capacité maximale de membres.

> ⚠️ Groupe et Organisation n'ont **pas accès aux guerres KOTH** (réservées aux Nations — voir V6.md (création officielle des Nations)). Les Organisations ont accès à des **événements organisés par les chefs et les GM** à la place.

---

### Conditions de création et de progression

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

> Ce système s'applique au **Groupe et à l'Organisation (simple/avancée) uniquement**. Les Nations en sortent complètement — elles ont leur propre système de classement Puissance Nation, totalement indépendant (voir V6.md (création officielle des Nations)).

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

> La Nation ne suit pas ce système de dissolution — voir V6.md (création officielle des Nations).

---

### Commandes

| Commande | Description | Permission | Nœud |
|---|---|---|---|
| `/f invite <joueur>` | Invite un joueur | chef/responsable | `wayrift.faction.invite` |
| `/f kick <joueur>` | Expulse un membre | chef/responsable | `wayrift.faction.kick` |
| `/f settax <montant> <jours>` | Définit les impôts | chef/responsable | `wayrift.faction.settax` |
| `/f pay <montant>` | Paie ses impôts ; journalise les données exploitables par les futurs modules | membre | `wayrift.faction.pay` |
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
- **[CDC V6](V6.md) — création officielle des Nations ; détails historiques non activés par défaut** — Palier suivant, système totalement séparé après transition. Le seuil "18 membres connectés/semaine" (Organisation avancée) est indépendant de l'économie.
- **[CDC V2](V2.md) et [V3](V3.md) — réputation différée** — Alignement calculé sur la moyenne de réputation des membres. Si les seuils de réputation (0-1200, paliers) changent, revérifier les tranches d'étoiles ici.
- **V1.Gameplay_Layers.md** — Justification de la séparation Groupe/Organisation vs Nation

---


---

## CDC — EcoModule

### Monnaies

| Monnaie | Usage | Obtention |
|---|---|---|
| Oboles (¢) | Monnaie globale unique | En jeu (minage, ventes, salaires) |

#### HDV — AuctionHouse configuré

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


---

### Progression du farm

Les ressources s'obtiennent selon 3 niveaux de progression :

| Niveau | Méthode | Version |
|---|---|---|
| 1 — Basique | Minage dans le monde minier (20h-23h) | V1 |
| 2 — Avancé | Zones d'affluence (gardées par les organisations) | V1+ |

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
| `eco.b2c-min-price-ratio` | 1.25 | Float | Prix min revente B2C (125% prix constructeur) |
| `eco.revenue-farmer-ratio` | 0.30 | Float | Part du farmeur (30%) |
| `eco.revenue-seller-ratio` | 0.25 | Float | Part du vendeur (25%) |
| `eco.revenue-org-ratio` | 0.45 | Float | Part de l'organisation (45%) |

---

### Dépendances & Liaisons — Équilibrage

⚠️ **Ce module est la SOURCE de tous les calculs économiques du serveur.** Toute modification des prix de blocs/minerais ou des taux de minage ici casse potentiellement l'équilibrage de plusieurs autres CDC calculés à partir de ces chiffres. À revérifier systématiquement :

- **V1.md (section FactionModule)** — Coût du Groupe (35 000¢) calculé sur farm modéré 3 jours. Si les prix de blocs changent, recalculer.
- **[CDC V6](V6.md) — création officielle des Nations ; détails historiques non activés par défaut** — Prix des mondes Nation (1.59M-3.71M¢) calculés sur farm modéré, référence 50 membres. Dépendance directe et lourde.
- **V1.md (section Tebex & Rangs VIP)** — Prix du token (500¢) calibré pour que 250 tokens = 8-10 semaines farm modéré. Si le ¢/h change, le prix token doit être recalculé pour garder la cible.
- **V1.md (section Tebex & Rangs VIP)** — Prix du kart (2 500¢) et cases du coffre banque calibrés sur des fractions d'heures de farm — même dépendance.
- **[CDC V2](V2.md) et [V3](V3.md) — réputation différée** — Seuil HDV (réputation < 200) indépendant des prix, pas de lien direct.

---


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
                  (voir V6.md (création officielle des Nations) — système désormais séparé)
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

#### Argent & Économie

| Permission | Niveau minimum | Attribuable | Notes |
|---|---|---|---|
| Payer avec l'argent de faction | Groupe | Oui | Avec plafond défini par le chef |
| Gérer les impôts (/settax) | Groupe | Oui | — |
| Voir les impôts (/whotaxe) | Groupe | Oui | — |
| Poster une annonce sur le panneau de la Capitale | Tous | Oui | Accessible à tous les joueurs |


| Permission | Niveau minimum | Attribuable | Notes |
|---|---|---|---|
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

### Sauvegardes

**Politique simple pour l'instant : une sauvegarde automatique chaque matin.** Pas de snapshot ponctuel avant les events GM — jugé non nécessaire à ce stade.

| Paramètre | Valeur |
|---|---|
| Fréquence | Quotidienne, chaque matin |
| Déclenchement | Automatique |
| Snapshots pré-event | Non implémenté (pas nécessaire pour l'instant) |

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

⚠️ **La branche Charisme (+5%/point sur les gains/pertes de réputation) dépend directement des valeurs de base de V2.md / V3.md (réputation différée).** Si les valeurs d'actions (vote +3, revive +4, etc.) changent, l'impact réel de Charisme change aussi — à revérifier ensemble.

⚠️ **La branche Prospérité (cashback au wipe) dépend indirectement de l'économie globale** (V1.md (section EcoModule)) — plus les joueurs accumulent d'argent, plus le cashback est significatif. Pas de calcul chiffré direct, mais à garder en tête si l'économie globale est rééquilibrée.

- **[CDC V2](V2.md) et [V3](V3.md) — réputation différée** — Le prestige (Charisme) et les sanctions affectent/dépendent de la réputation
- **V1.md (section PlayerModule)** — Coffre Objets Perdus, mécaniques de wipe partagées
- **V1.md (section Tebex & Rangs VIP)** — Tokens utilisés pour le wipe prestige (250 tokens fixe)
- **V1.md (section EcoModule)** — Dépendance indirecte via la branche Prospérité

---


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


---

## CDC — Tebex & Rangs VIP

> ⚠️ Document à vérifier et valider par Ox avant intégration définitive.

### Feuille de route — Ce qui est nécessaire quand

#### Saison 1 — Requis à l'ouverture
- Les 4 rangs (Joueur, VIP, VIP+, VIP Premium) avec tous leurs avantages listés dans ce document
- Système Tokens complet (achat, prix, usage prestige)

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
| Taxes | 100% | 80% | 70% | 50% |
| Kart utilisable | ❌ (aucun abonnement actif) | ✅ | ✅ | ✅ |
| Durabilité kart | 3 (joueur→joueur) | 5 | 10 | 20 |
| Vitesse kart | 5.3 blocs/s | 6 blocs/s | 7 blocs/s | 9 blocs/s |
| Montures dédiées | 1 | 1 | 2 | 3 |
| Armurie | ❌ | Outils | Outils | Outils + Armures |
| Animaux de ferme | ❌ | ❌ | ❌ | ✅ |
| Pets disponibles | Commun | Commun | Rare | Légendaire |
| Skin exclusif | ❌ | ❌ | Skin VIP+ | Skin VIP+ + Skin Premium |
| Coffre banque (lignes extra max) | +2 | +3 | +4 | +5 |
| Faim réduite | — | — | -25% | -50% |

---

### Joueur (sans rang VIP)

#### Économie & Salaire
- Salaire passif : **50¢ par quart d'heure** si pas dans un groupe
- Taux de salaire : x1
- Taxes : **100%** (taux normal)
- Surplus VIP : aucun

#### Déplacements
- **Kart** : **inutilisable** — le kart nécessite un abonnement VIP actif pour fonctionner, quel que soit son mode d'acquisition
- **Monture** : 1 cheval dédié (inaccessible par les autres joueurs)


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


#### Économie & Salaire
- Salaire passif : **100¢ par quart d'heure** (hors groupe)
- Surplus VIP : **+10% créé ex nihilo** (non prélevé sur la faction)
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


#### Économie & Salaire
- Salaire passif : **150¢ par quart d'heure** (hors groupe)
- Surplus VIP : **+25% créé ex nihilo**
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


#### Économie & Salaire
- Salaire passif : **250¢ par quart d'heure** (hors groupe)
- Surplus VIP : **+50% créé ex nihilo**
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

### Dépendances & Liaisons — Équilibrage

⚠️ **Le prix du token (500¢) est calibré pour que 250 tokens = 8-10 semaines de farm modéré (V1.md (section EcoModule)).** Si les prix de blocs/minerais changent dans EcoModule, ce prix doit être recalculé pour garder la cible temporelle.

⚠️ **Le prix du kart (2 500¢) et les paliers du coffre banque (250¢ → 10 000¢) sont aussi calibrés sur des fractions d'heures de farm modéré** — même dépendance.

- **V1.md (section EcoModule)** — Source du calcul du prix token, kart, coffre banque (dépendance directe et répétée)
- **V1.md (section Permissions & Grades)** — Tokens utilisés pour le wipe prestige (250 tokens fixe, indépendant du prix)

---


---

*WayRift — exigences V1 uniquement.*
