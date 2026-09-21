# Contenu sorti de V1 — version à arbitrer

Extraits historiques complets conservés dans `../Archives/Snapshots/V1_avant_decoupage_versions.md`. Aucun rattachement arbitraire d’une saison à une version. Ne pas traiter les hypothèses comme décisions.

## ### Item unique — Vente B2B

### Item unique — Vente B2B

- Demandé via ticket. Créé par l'équipe WayRift et intégré en jeu.
- **Vendable uniquement à d'autres organisations ou nations** (jamais aux joueurs individuels) si constructeur.
- Prix de vente B2B : 125% à 150% du prix constructeur.
- Les acheteurs non-constructeurs peuvent revendre aux joueurs à 125-150% minimum.

Voir V1.md (section Entreprises) pour le détail complet du flux de paiement (crafteur/vendeur/faction).

---

---

## ### Rôle Émissaire

### Rôle Émissaire — Contact avec le monde joueur

Le seul canal officiel entre Nation et petites factions (Groupe/Organisation) : des membres désignés **Émissaires**, qui traversent les mondes joueurs pour négocier les achats B2B. Voir CDC_Gameplay_Layers.md pour le détail complet du rôle.

---

---

## ### Propagande & Influence — Confirmé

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

---

## ### Commerce inter-entités — B2B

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

---

## ### Toxicité — Score caché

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

---

## ### Rubies — Détail

### Rubies — Détail

- **Achetables uniquement via internet (Tebex, argent réel)** — jamais avec des Oboles en jeu
- Servent à jouer aux **machines à sous** (casino Capitale) pour gagner :
  - Skins cosmétiques
  - **Pets** — utilisables uniquement si le joueur a un **rang VIP actif** au moment de l'utilisation (si l'abonnement expire, le pet gagné devient inutilisable jusqu'au renouvellement)
  - Autres récompenses à définir

---

---

## ## CDC — Système Entreprises & Coffre de Faction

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

---

## #### Saison 2+ — Non prioritaire, à développer plus tard

#### Saison 2+ — Non prioritaire, à développer plus tard
> Les 5 points ci-dessous sont volontairement repoussés — pas nécessaires à l'ouverture, à ne pas développer avant validation explicite.
- Glow effect
- Fly mode dans les parcelles
- Boosts XP hebdomadaires
- Gold XP
- Messages de connexion personnalisés

---

---

## ### Points ouverts restants

### Points ouverts restants

> Voir la Feuille de route en tête de document — ces 5 points sont pour Saison 2+, pas bloquants pour l'ouverture.

---

---

## V3.Simulations_Economiques

> ⚠️ Les ¢/heure exacts dépendent désormais du mix de ressources minées et de leur prix de marché fluctuant (voir modèle par rareté ci-dessus), plus du coefficient de marché en vigueur. Les simulations dans V3.Simulations_Economiques utilisent encore l'ancien modèle pondéré (1.8¢/bloc) en attendant l'intégration complète du nouveau système de prix par ressource.

---

## Saison 2+ : 35 000

Coût Saison 2+ : 35 000¢ (arrondi)

---

## Saison 2 (¢)

| `faction.creation-cost-group-s2` | 35000 | Int | Coût création groupe dès Saison 2 (¢) — valeur confirmée |

---

## `reputation.contract-bonus`

| `reputation.contract-bonus` | 5 | Int | Bonus contrat entreprise (1x/jour) |

---

## Item unique B2B

| **Organisation simple** | 30 | Ticket staff + 10 membres actifs + 7j activité + **tous les claims du palier précédent achetés** | + Item unique B2B, événements GM, caisses orga |

---

## vente B2B

- Prix de vente B2B : 125% à 150% du prix constructeur.

---

## vente B2B

- **V1.md (section Entreprises)** — Item unique et vente B2B gérés dans ce module dédié

---

## vente B2B

| `eco.b2b-min-price-ratio` | 0.75 | Float | Prix min vente B2B (75% prix constructeur) |

---

## vente B2B

| `eco.b2b-max-price-ratio` | 1.25 | Float | Prix max vente B2B (125% prix constructeur) |

---

## contrat entreprise

| Participer à un contrat entreprise | +5 pts | Max 1 fois/jour |

---

## contrat B2B

| Passer un contrat B2B | Organisation | Oui | — |

---

## Expiration contrats B2B

| Expiration contrats B2B | 2 jours | 2 jours | 2 jours | 2 jours |

---

## Fly mode parcelles

| Fly mode parcelles | Vol activable uniquement dans sa parcelle housing |

---

## Rubies |

| Rubies | Machines à sous (casino) — récompenses skins, pets | **Non achetables en jeu.** Obtenues uniquement via le casino/événements — voir détail ci-dessous |

---

## Voir V1.md (section Entreprises)

Voir V1.md (section Entreprises) pour le détail complet du flux de paiement (crafteur/vendeur/faction).

---

## Acheter un terrain/parcelle (/WorldBuy)

| Acheter un terrain/parcelle (/WorldBuy) | Nation | Non — chef uniquement | — |

---



## Second tri — concepts sans version confirmée et dépendances futures

### ### Puissance Nation — Score compétitif illimité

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

Les Nations sont classées entre elles par Puissance Nation — un vrai leaderboard, mis à jour en continu. Le classement V1 ne débloque aucune recherche ni boutique future.

### ### Item unique — Organisations

### Item unique — Organisations

- Demandé via ticket. Créé par l'équipe WayRift et intégré en jeu.
- **Vendable uniquement à d'autres organisations ou nations** (jamais aux joueurs individuels) si constructeur.
- Les acheteurs non-constructeurs peuvent revendre aux joueurs à 125-150% minimum.


---

### ### Succession — Héritier désigné

### Succession — Héritier désigné

> ✅ Validé par Ox — "Oui on fait ça pour sûr." (validation forte, sans ambiguïté)

Un chef peut désigner un héritier officiel (joueur ou faction). Si le chef wipe, l'héritage se déclenche : trésorerie et titres sont transmis à l'héritier désigné.

---

### ### Mariage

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

### #### Stockage

#### Stockage

| Permission | Niveau minimum | Attribuable | Notes |
|---|---|---|---|
| Accéder au coffre de faction | Groupe | Oui | Ouvrir l'interface (clic droit) |
| Déposer des items custom (crafteur) | Groupe | Oui | Clic gauche uniquement — pas besoin d'ouvrir le coffre |
| Retirer des items custom (vendeur) | Groupe | Oui | Pour répondre aux contrats uniquement |
| Retirer tout bloc (magasinier) | Groupe | Oui | Dépôt et retrait de n'importe quel bloc |
| Accéder aux logs du coffre | Groupe | Oui | Lecture uniquement |

### Ligne : contrat

| Passer un contrat de vente | Groupe | Oui | Rôle Vendeur |

### Ligne : contrat

| Signer un contrat d'achat | Groupe | Oui | Rôle Acheteur — débite le compte du groupe |

### Ligne : contrat

#### Diplomatie & Contrats

### Ligne : contrat

| Rompre un contrat | Organisation | Non — chef uniquement | — |

### Ligne : contrat

-> Le titre raconte "qui il est maintenant", pas un contrat figé sur les stats

### Ligne : contrat

-> Le titre est une étiquette narrative, pas un contrat figé sur les stats

### Ligne : B2B

- **V1.md (section Entreprises)** — Item unique et flux B2B partagés avec le FactionModule

### Ligne : Réduction prix groupes

| Réduction prix groupes | 100% | 90% | 85% | 75% |

### Ligne : Prix création/évolution de groupes

- Prix création/évolution de groupes : **100%** (prix normal)

### Ligne : Prix création/évolution de groupes

- Prix création/évolution de groupes : **90%**

### Ligne : Prix création/évolution de groupes

- Prix création/évolution de groupes : **85%**

### Ligne : Prix création/évolution de groupes

- Prix création/évolution de groupes : **75%**

### Ligne : 35 000¢ dès S2

| **Groupe** | 15 (+ adhérents illimités) | Création en jeu (gratuit S1, 35 000¢ dès S2 — collectif) | Claims, minage, hiérarchie libre de sous-groupes/titres |

