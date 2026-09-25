# ReputationModule historique — à ventiler V2/V3

> Extrait exact du CDC V1 avant correction. Toute mention de vote, classement, sanctions, guerre ou seuil historique doit être rapprochée des décisions du 23 septembre, sans être automatiquement livrable en V2. Voir CDC/V2.md et CDC/V3.md pour les valeurs techniques historiques.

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
| Racket sur joueur Down (3 slots) | -3 pts | Uniquement si victime > 300 ; réputation du racketteur indifférente |
| Racket via inspection (4 slots) | -3 pts | Uniquement si victime > 300 ; réputation du racketteur indifférente |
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

### Sanctions de modération vers 500

Les sanctions de modération déplacent la réputation de la personne **vers 500 sans jamais franchir 500** ; une valeur supérieure baisse, une valeur inférieure monte vers le point neutre. Montants historiques répertoriés : **warn 50, mute 100, ban temporaire 200 points fixes**. Ox a directement corrigé la règle et l'exemple du ban : **1 000→800**, et non 1 000→500.

```text
distance = 500 - score_actuel
variation = signe(distance) × min(montant_sanction, abs(distance))
nouveau_score = score_actuel + variation
```

Exemples de test pour **ban 200** : 1 000→800 ; 600→500 ; 500→500 ; 450→500 ; 200→400 ; 0→200. Ne pas interpréter « 200 points » comme « ramener directement à 500 ». Ces sanctions sont hors plafond hebdomadaire normal. Les anciens documents qui placent le ban de 1 000 directement à 500 sont périmés.

> Raccordement des sanctions aux logs et activation précise V2/V3 encore ouverts ; aucun effet de score en V1.

---

### Guerre : faction perdante et membres concernés

Décision explicitement corrigée : **seule la faction perdante** reçoit **−10 sur son indicateur collectif de guerre pertinent**. Les joueurs de cette faction se déplacent personnellement de **10 points vers 500**, sans dépasser 500 :

```text
si rep > 500 : max(500, rep - 10)
si rep < 500 : min(500, rep + 10)
si rep = 500 : 500
```

Tests : 900→890 ; 505→500 ; 500→500 ; 495→500 ; 200→210. Ne pas appliquer le malus collectif à la faction gagnante. Les bonus documentés de victoire (notamment +15 permanents et +15 temporaires dirigés vers l'extrémité) relèvent de leurs règles de victoire existantes, qui ne sont **pas supprimées** par la correction du perdant. Les guerres **KOTH sont réservées aux Nations** : la correspondance exacte du champ −10 avec l'indicateur spécifique de Puissance Nation est à confirmer techniquement ; ne pas le détourner vers l'Alignement des Groupes.

> Les Nations commencent en V6 et leur Puissance en V7 ; cette règle historique de guerre ne fixe pas la version d'activation des KOTH.

---

### Vol & Racket — Mécaniques criminelles

> Source de vérité pour les seuils et tests : `Documentation/CDC/V2.md et Documentation/CDC/V3.md`. Décision Ox du 21 septembre 2026 : seule la réputation de la victime détermine le malus.

Le malus s'applique **uniquement si la victime a une réputation > 300**. À 300 ou moins pour la victime : aucun malus de réputation pour l'auteur. La réputation de l'auteur n'entre pas dans cette condition.

```
Victime > 300 pts -> malus de réputation appliqué à l’auteur
Victime <= 300 pts -> aucun malus de réputation pour l’auteur
```

#### Vol dans un claim
- -3 pts pour le voleur si la réputation de la victime est > 300
- Aucun seuil de réputation imposé au voleur

#### Racket — 2 mécaniques

**1. Racket sur joueur Down** — le racketteur prend 3 slots. -3 pts si la victime > 300, indépendamment de la réputation du racketteur. La modification du nombre de slots ne redéfinit pas le malus historique.

**2. Racket via inspection (joueur debout)** — Conditions physiques : SPYGLASS en main, cible dos à l'inspecteur, 2 blocs max, mains vides et en sneak pendant 2 secondes. 75% de l'inventaire révélé aléatoirement (quantités non affichées). La cible peut accepter (4 slots pris) ou refuser (risque de se faire mettre en Down). Référence : PlayerModule V1, correction du 25 septembre 2026.

---

### Factions Infâmes — Logique de gameplay

Les factions Infâmes choisissent délibérément de rester en dessous de 100. Ce n'est pas un état subi. Leurs avantages croissent à mesure qu'elles descendent :

- Events malveillants GM réservés (-2 à -6 pts → descendent encore plus)
- Vol et racket sans malus si la victime a 300 pts ou moins
- Avantages économiques exclusifs en échange de l'absence d'accès à l'HDV officiel

> Les micro-actions positives (potions, cultures, animaux) ont un plafond journalier de +10 pts combinés — même en les faisant toutes, une faction infâme active ne remonte pas malgré elle.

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
| 2 | Toxicité — **existence et fonctionnement à confirmer explicitement** avant tout développement | Moyenne |

---

### Dépendances & Liaisons

- **FactionModule** — Alignement de faction calculé sur la réputation moyenne des membres
- **PlayerModule** — vol/racket influencent la réputation selon des seuils précis
- **Permissions** — sanctions de modération (warn/mute/ban) affectent la réputation
- **Events_GM** — l'event Traque cible les joueurs selon leur réputation

---


---


## Interface PlayerModule historiquement en V1

### Réputation

> ⚠️ **Correction de cohérence (16 septembre 2026)** : cette section contenait une ancienne échelle 0-100, remplacée depuis par l'échelle 0-1200 (voir Devlog Session 5 et suivantes). Le détail complet (seuils, actions, limites hebdomadaires, votes) vit désormais uniquement dans la section **ReputationModule** ci-dessous, pour éviter toute divergence entre deux copies. Ne pas dupliquer les seuils ici.

- **Tête de mort** : sur joueurs Infâmes (< 100, voir ReputationModule) via CustomNameplates + LuckPerms rank `infame`
- **Vote réputation** : payer ses impôts génère des votes attribuables à n'importe quel joueur (détail complet en section ReputationModule)

---

| `/player setreputation <uuid> <val>` | Définit la réputation directement | admin | `wayrift.player.admin.setreputation` |

| `player.reputation-weekly-gain-limit` | 150 | Int | Limite générale de variation hebdomadaire ; source canonique : CDC/V2.md et CDC/V3.md |

| `player.reputation-infame-threshold` | 100 | Int | Seuil Infâme (< 100) ; source canonique : CDC/V2.md et CDC/V3.md |

| `player.reputation-hdv-threshold` | 200 | Int | Seuil interdiction HDV (< 200) ; source canonique : CDC/V2.md et CDC/V3.md |
