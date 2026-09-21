# Archives techniques — mécanismes remplacés, abandonnés ou dont le statut a changé

> **Document historique annoté le 21 septembre 2026.** Il retrace les anciennes options et les raisons alors invoquées, **sans les réactiver**. La [version originale intégrale](Snapshots/Archives_Techniques_avant_audit.md) est archivée à l'identique. Les règles en vigueur sont dans les [CDC](../CDC/V1.md), [spécifications de réputation](../Specifications/ReputationModule.md), [économie](../Specifications/Economie/Modele_Economique.md) et [audit](Audit_Synchronisation_2026-09-21.md).

## Agonie trois minutes — remplacée dans la conception suivante

Version d'origine : PvP uniquement (mobs exclus), +10 HP, Slowness III, Blindness I, sprint désactivé ; durée trois minutes ; 1/3 de chance de se relever, sinon faim et froid trente secondes, puis coma ; nouvelle attaque pendant l'agonie → coma immédiat. La proposition de simplification retient un effet visuel de blessure et un état Down à zéro HP via ReviveMe. Le seuil visuel de deux ou trois cœurs varie dans les documents historiques ; confirmer dans PlayerModule avant implémentation. **Ne pas décrire l'ancien système à trois phases obligatoires comme encore validé.**

## Matrice de droits des claims à quatre profils — simplifiée

Ancienne matrice : habitant allié, habitant ennemi en guerre, visiteur neutre, visiteur ennemi ; droits différents en claim protégé et claim devenu inefficace. Simplification initiale : membre/non-membre, événements de guerre administrés par GM et gestion native OxyTowns. La refonte ultérieure supprime aussi la notion de claim rendu inefficace **automatiquement par baisse de Puissance**, puisque les claims sont achetés. Les règles de territoire actuelles doivent être vérifiées dans FactionModule, pas rétablies depuis cette archive.

## KOTH multi-semaines automatisé — simplifié

Ancien accord des chefs dans quinze minutes, préparation de quinze minutes, limite d'heure, manches sur plusieurs semaines et manche spéciale automatique en 3-0/3-1. Le GM lance chaque manche au moyen d'une commande ; guerres KOTH **Nations uniquement**. Les Organisations ont leurs propres événements GM, sans guerre formelle.

## HDV Steam Market custom — statut réévalué

La première archive annonçait « remplacé par AuctionHouse configuré », surtout pour simplifier V1, et notait le report du graphe médian en V2. Fonctions du projet initial : prix médians semaine/mois/historique, achat du moins cher, coût total frais inclus, mécanisme d'ordres d'achat évoqué puis non retenu. **Au dernier audit, le statut du remplacement intégral du HDV Steam-like est « en discussion / non tranché »**, et non « abandonné définitivement ». Cette section conserve la motivation historique, mais ne vaut **pas arbitrage actuel**. Voir EcoModule.

## Pot de taxe physique — reporté

Ancien bloc placé par le chef via `/f settaxpot`, protection cylindrique, paiement par clic, logs ; la solution simplifiée utilise `/f pay` pour V1 et reporte l'objet RP physique. Statut d'une réintroduction en version ultérieure non fixé.

## Pierre de voyage consommable — ancienne téléportation directe remplacée

Ancien item consommable par destination, acheté en Capitale, téléportant directement sans portail physique. Le réseau de portails physiques interconnectés a été retenu pour les déplacements. **Précision ultérieure :** le rapport exact d'un éventuel item nommé « pierre de voyage » avec les quatre types de portails reste ouvert ; ne pas déduire de l'abandon de la *téléportation directe* l'interdiction de toute future pierre liée aux portails.

## Système politique à bonus/malus rigides — abandonné

Ancien ensemble Monarchie/Empire/République/Théocratie attribuant des bonus, malus et règles de vote selon le régime choisi. Trop rigide ; les joueurs définissent librement leurs institutions politiques. Les sommets RP de dirigeants et le Tribunal RP ne réintroduisent pas cette ancienne mécanique de bonus de régime.

## Coma spectateur ancré à neuf chunks — remplacé

Ancien mode spectateur avec point de mort et rayon de neuf chunks ; la proposition retenue ensuite est l'état Down mobile pris en charge par ReviveMe. La mécanique précise doit être lue dans le PlayerModule actuel.

---

## Ajustements postérieurs à l'archive originale

### Ancienne échelle de réputation 0–100

Les tableaux 0–9 Infâme, 10–19 Suspect, 20 pour l'accès HDV et 80–100 Légendaire sont **obsolètes**. Décision actuelle : 0–1 200, neutre 500, Infâme sous 100, accès HDV à partir de 200 et Légendaire à partir de 1 000. Les anciennes règles de ban « 1 000→500 » et de vol dépendant de l'auteur sont obsolètes : ban de 200 vers 500 sans franchir (1 000→800) ; malus de vol/racket en fonction de la victime strictement >300. [Spécification canonique](../Specifications/ReputationModule.md).

### Précédentes capacités et coûts d'entité

Les anciennes valeurs « Groupe 10 000¢ à partir de la saison 2 », « Organisation simple 25 membres » et « Nation 100 membres gratuits » sont remplacées par **35 000¢**, **30 membres** et **75 gratuits avec extension achetable jusqu'à 100**, respectivement. Les autres capacités : Groupe 15, Organisation avancée 50. L'ancienne Puissance ne doit plus gouverner le retrait des claims acquis. Des contradictions subsistent entre plafond de claims proportionnel aux membres et paliers de 12 claims ; elles restent à arbitrer, non à effacer rétrospectivement.

### Ancienne affectation des Quarries à V6

**Corrigée : les Quarries arrivent en V3**, saison 3 pour le système custom, après intérim AxMines des deux premières saisons. Le scan de ressources et les paliers de pureté **coexistent** avec la durabilité et la dégradation de machine, selon validation directe d'Ox. Les variantes de Quarry dites « scan uniquement » et « durabilité uniquement » ne sont pas des choix exclusifs. [CDC V3](../CDC/V3.md#quarrymodule).

### Anciennes simulations économiques

Des variantes anciennes emploient un revenu forfaitaire de **1,8¢ par bloc** et des valeurs incompatibles avec les barèmes détaillés de minerai ; elles restent des hypothèses de simulation historiques et ne constituent pas un tarif actuel. Les taux de génération Minecraft et les revenus par heure utilisés dans les recalibrages ne sont pas des mesures de production garanties. [Modèle économique](../Specifications/Economie/Modele_Economique.md).

### Monde farm jour/nuit

L'ancienne proposition de cycle farm jour/nuit est abandonnée ; le monde minier 20 h–23 h est conservé. La distinction entre le monde minier temporel et les zones d'affluence des versions ultérieures doit être respectée.

*WayRift — archive technique annotée le 21 septembre 2026 ; original intégral préservé.*
