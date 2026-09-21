# Paramètres centraux — index de référence

**Règle :** un paramètre partagé possède une seule valeur canonique ici. Les CDC par version décrivent les comportements et référencent les spécifications détaillées ; leurs tableaux historiques ne doivent pas être lus comme des décisions concurrentes. Toute modification validée exige mise à jour de cet index, des critères de test et du journal. **Les clés de configuration ci-dessous ne doivent pas être renommées silencieusement ; certaines notions métier n'ont pas encore de nom de clé technique validé.**

## Réputation individuelle

| Clé / notion | Valeur validée | Référence |
|---|---:|---|
| `reputation.max` | 1 200 | [REP](ReputationModule.md) |
| `reputation.neutral` | 500 | [REP](ReputationModule.md) |
| `player.reputation-infame-threshold` / `reputation.infame-threshold` | 100, strictement inférieur | [REP](ReputationModule.md) |
| `player.reputation-hdv-threshold` / `market.hdv-min-reputation` | 200, inclus | [REP](ReputationModule.md) |
| `player.reputation-weekly-gain-limit` | Plafond général ±150 par semaine | [REP](ReputationModule.md) |
| Downs hors guerre | −50 max/semaine pour cette source | [REP](ReputationModule.md) |
| Micro-actions positives | +10 max/jour combinées | [REP](ReputationModule.md) |
| `reputation.steal-threshold` | 300 ; **victime** strictement supérieure | [REP](ReputationModule.md) |
| `reputation.steal-penalty` | −3 par pile prise, détail et calibrage PlayerModule | [REP](ReputationModule.md) |
| `reputation.racket-penalty` | −3 par racket si victime >300 | [REP](ReputationModule.md) |
| `reputation.warn-malus` | 50 points vers 500 | [REP](ReputationModule.md) |
| `reputation.mute-malus` | 100 points vers 500 | [REP](ReputationModule.md) |
| `reputation.ban-malus` | 200 points vers 500, sans franchir | [REP](ReputationModule.md) |
| `reputation.war-defeat-malus` | 10 vers 500 pour les joueurs de la faction perdante, −10 collectif sur son indicateur pertinent | [REP](ReputationModule.md) |

## Entités, claims et économie

| Clé / notion | Valeur validée | Référence |
|---|---:|---|
| Capacité Groupe | 15 membres | [FactionModule](../CDC/V1.CDC_FactionModule.md) |
| Capacité Organisation simple | 30 membres | [FactionModule](../CDC/V1.CDC_FactionModule.md) |
| Capacité Organisation avancée | 50 membres | [FactionModule](../CDC/V1.CDC_FactionModule.md) |
| Capacité Nation | 75 gratuits ; extensions payantes jusqu'à 100 | [NationModule](../CDC/V1.CDC_NationModule.md) |
| `faction.creation-cost-group-s2` | **35 000¢ saison 2+** ; saison 1 gratuite ; ancien 10 000 obsolète | [ECO](Economie/Modele_Economique.md) |
| Claims initiaux Groupe | 12 gratuits ; trois paliers payants de 12 | [FactionModule](../CDC/V1.CDC_FactionModule.md) |
| Perte de claims sur baisse de Puissance | Non : claims achetés conservés | [FactionModule](../CDC/V1.CDC_FactionModule.md) |
| `market.tax-capitale` | 0,15 | [ECO](Economie/Modele_Economique.md) |
| `market.tax-faction` | 0,10 | [ECO](Economie/Modele_Economique.md) |
| `nation.world-dedication-percent` | 50 % de revenu collectif dédié | [ECO](Economie/Modele_Economique.md) |
| `nation.slot-price-percent` | 10 % du revenu hebdomadaire selon CDC | [ECO](Economie/Modele_Economique.md) |
| Monde Nation plat / seed / import / custom | 1,59 / 1,99 / 2,65 / 3,71 M¢ | [ECO](Economie/Modele_Economique.md) |
| Tokens : taux de référence | 500¢ / token | [ECO](Economie/Modele_Economique.md) |
| Prestige | 250 tokens | [ECO](Economie/Modele_Economique.md) |
| Rubies | Achat uniquement en argent réel via Tebex | [Tebex](../CDC/V1.CDC_Tebex.md) |

## Housing V3

| Notion | Valeur validée | Référence |
|---|---|---|
| Prix achat catégories Joueur/VIP/VIP+/VIP Premium | 30 000 / 45 000 / 55 000 / 60 000¢ | [V3](../CDC/V3.md#housing--parcelles) |
| Location hebdomadaire | 15 % de l'achat = 4 500 / 6 750 / 8 250 / 9 000¢ | [ECO](Economie/Modele_Economique.md) |
| Réputation à l'achat | +5 une fois par achat | [V3](../CDC/V3.md#housing--parcelles) |
| Dimensions d'une parcelle | 16×16 blocs maximum | [V3](../CDC/V3.md#housing--parcelles) |
| Perte pour inactivité | Un mois, notification, items vers Objets Perdus | [V3](../CDC/V3.md#housing--parcelles) |

## Quarries V3 — renvoi sans duplication de la matrice complète

La version cible est **V3**, et le scan/pureté **coexiste** avec durabilité/dégradation. L'ensemble des valeurs (ressources 80/35/15/6/2 % conditionnelles ; puretés 45/35/15/5 % ; blocs d'entrée 10/8/6/4 ; combustible charbon 4/magma 8/bio 16 ; usure, réparations, modules, limite d'entreprise) figure dans le [CDC V3 — QuarryModule](../CDC/V3.md#quarrymodule). **Ne pas interpréter** le coût en blocs de la pureté comme une règle de production carburant ; leur articulation économique demande une vérification. Voir les [points ouverts](../Drafts/Points_Ouverts.md).

## Limites connues et compatibilité

La règle « plafond d'un claim pour deux membres » et les paliers de douze claims ne sont pas encore réconciliés ; de même, la condition de pose d'une Quarry sur claim est en conflit avec le statut non claimable de certaines zones. Ces paramètres **ne sont pas qualifiés de valeurs canoniques compatibles** tant qu'Ox n'a pas tranché. Les noms de clés conservés dans les anciens modules ne doivent pas être modifiés automatiquement pendant la migration.
