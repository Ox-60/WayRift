# Paramètres centraux — index de référence

**Règle :** un paramètre possède une seule valeur canonique ici ; les CDC par version décrivent les comportements et référencent cette page. Les tables historiques des CDC restent consultables mais ne doivent pas être interprétées comme une seconde source de vérité. Toute modification de valeur exige mise à jour de cet index, des tests et du Devlog.

| Clé / notion | Valeur canonique | Référence |
|---|---:|---|
| `reputation.max` | 1200 | [REP](ReputationModule.md) |
| `reputation.neutral` | 500 | [REP](ReputationModule.md) |
| `player.reputation-infame-threshold` / `reputation.infame-threshold` | 100 (strictement inférieur) | [REP](ReputationModule.md) |
| `player.reputation-hdv-threshold` / `market.hdv-min-reputation` | 200 (inclus) | [REP](ReputationModule.md) |
| `player.reputation-weekly-gain-limit` | 150 ; plafond général ±150 | [REP](ReputationModule.md) |
| `reputation.steal-threshold` | 300 ; victime strictement supérieure | [REP](ReputationModule.md) |
| `reputation.steal-penalty` | 3 par pile, détail PlayerModule | [REP](ReputationModule.md) |
| `reputation.racket-penalty` | 3 par racket | [REP](ReputationModule.md) |
| `reputation.ban-malus` | 200 vers 500 | [REP](ReputationModule.md) |
| `reputation.war-defeat-malus` | 10 vers 500, faction perdante −10 collectif | [REP](ReputationModule.md) |
| `market.tax-capitale` | 0,15 | [ECO](Economie/Modele_Economique.md) |
| `market.tax-faction` | 0,10 | [ECO](Economie/Modele_Economique.md) |
| `nation.world-dedication-percent` | 50 % | [ECO](Economie/Modele_Economique.md) |
| `nation.slot-price-percent` | 10 % | [ECO](Economie/Modele_Economique.md) |
| Housing location | 15 % du prix d'achat/semaine | [ECO](Economie/Modele_Economique.md) |

**Note d'implémentation :** les noms de clés existants restent conservés pour compatibilité ; ne pas renommer silencieusement une clé ni ajouter une configuration inexistante. La liste complète des paramètres de chaque module reste dans le CDC correspondant ; ce fichier centralise les paramètres partagés ou sources d'incohérence.