# Spécification ECO — Modèle économique et calibration par temps de farm

**Usage :** méthode de calibration complémentaire aux CDC. V1 porte la base économique, V3 les Quarries et le prestige, V4 le Housing. Les exemples Nation sont historiques : leur reprise dans le socle V6 ou les systèmes V7 reste à définir. Les prix opérationnels se lisent dans le CDC concerné ; les revenus simulés ne sont pas des mesures en jeu.

## ECO-001 — Objectif

Le prix d'un déblocage représente un **temps de farm cible**, individuel ou collectif. Ne pas inventer un prix sans expliciter le profil de farm, le nombre de participants, le temps disponible, la part des revenus épargnée et le délai visé. Le temps de jeu total n'est pas automatiquement du temps de farm.

## ECO-002 — Production et rendement de référence

Le modèle V1 utilise un minage manuel réaliste : 5 % de minerais et 95 % de pierre/deepslate ; répartition hypothétique des minerais : charbon 45,8 %, fer 22,3 %, cuivre 19,8 %, redstone 7,4 %, lapis 2 %, or 1,2 %, diamant 1 %, émeraude 0,5 %. Les taux sont des **hypothèses de design**, pas une mesure certifiée du serveur. Le Nether et les Quarries demandent des simulations séparées. Les fermes à mobs automatisées non réalistes sont interdites.

| Profil | Blocs/h | Revenu simulé à prix de référence |
|---|---:|---:|
| Actif | 1 920 | ~3 482 ¢/h |
| Modéré | 768 | ~1 513 ¢/h |
| Casual | 256 | ~638 ¢/h |

Les prix des minerais sont maintenus dans [EcoModule V1](../../CDC/V1.md). Attention aux drops multiples par bloc. Les revenus horaires changent avec le mélange réellement extrait et les prix du marché. L'ancienne moyenne **1,8 ¢/bloc** est un modèle historique, **non interchangeable** avec les revenus ci-dessus ; les simulations anciennes doivent être étiquetées.

## ECO-003 — Formules de dimensionnement

```text
revenu_horaire = somme_sur_ressources(blocs_extraits_par_heure × part_ressource × drops_par_bloc × prix_par_item)
revenu_hebdo_individuel = heures_de_farm_par_semaine × revenu_horaire
revenu_hebdo_collectif = joueurs_actifs × revenu_hebdo_individuel
budget_hebdo = revenu_hebdo_collectif × part_du_revenu_epargnee
prix_cible = budget_hebdo × semaines_cibles
temps_necessaire = prix_fixe / budget_hebdo (si budget_hebdo > 0)
```

Le coefficient de marché V1 est `moyenne(prix actuels minerais) / moyenne(prix de base minerais)` ; il indexe notamment les tokens et les plots, selon les modalités du CDC. Le coefficient, les bornes de fluctuation et l'arrondi final doivent être testés : ne pas les inventer ici.

## ECO-004 — Exemples de calibration historiques

Ces valeurs expliquent les calculs d'origine. Elles ne fixent ni l'activation des achats Nation ni de nouveaux prix ; les [CDC V1](../../CDC/V1.md), [V3](../../CDC/V3.md) et [V6](../../CDC/V6.md) déterminent leur périmètre.

| Acquisition | Prix fixe | Référence de calibration |
|---|---:|---|
| Groupe, saison 1 | Gratuit | Dérogation de lancement |
| Groupe, saison 2+ | 35 000 ¢ | 5 joueurs, environ 3 jours de farm collectif modéré ; prix arrondi et confirmé |
| Monde plat | 1 590 000 ¢ | 35 actifs sur 50 membres, 10 h de farm/sem chacun, 50 % des revenus, ~6 semaines |
| Monde généré | 1 990 000 ¢ | Même référence, ~7,5 semaines |
| Monde importé | 2 650 000 ¢ | Même référence, ~10 semaines |
| Monde custom | 3 710 000 ¢ | Même référence, ~14 semaines |
| Prestige | 125 000 ¢ | 250 tokens × 500 ¢/token, au taux de référence historique |

**Vérification du groupe :** 5 × (10 h/7 jours) × 3 jours × 1 513 ¢/h ≈ 32 421 ¢, arrondis à **35 000 ¢**. Si chaque joueur farme exactement 2 h/jour pendant 3 jours, le résultat est 45 390 ¢ : cette variante évoquée de mémoire n'est donc **pas** la même hypothèse. Le prix de 35 000 ¢ reste confirmé, sans recalcul automatique.

**Vérification mondes :** 35 × 10 × 1 513 × 50 % = 264 775 ¢/semaine. Six semaines donnent 1 588 650 ¢ ≈ 1 590 000 ¢. Les autres montants sont des arrondis des durées cibles. La mention « 50 membres actifs » dans certains renvois V1 doit se lire **50 membres dont 35 actifs**.

## ECO-005 — Housing : achat et location (V4)

Les prix par catégorie, paiements et règles d'inactivité sont maintenus dans le [CDC V4](../../CDC/V4.md). Pour comparer achat et location, le taux hebdomadaire de 15 % donne un seuil de rentabilité hors autres frais de `1/0,15 ≈ 6,67 semaines`. Ce calcul complète le CDC sans recopier sa grille de tarifs.

## ECO-006 — Autres dépendances et garde-fous

L'ancienne formule de place supplémentaire Nation (10 % du revenu hebdomadaire) reste à examiner avec le socle V6. Les prix des tokens, du kart et du coffre personnel sont calibrés sur le farm (voir Tebex V1) ; ils ne fixent pas les agrandissements du coffre collectif, encore ouverts. Les Quarries V3 ajoutent production, combustible et pureté : ne pas additionner directement le coût en blocs entrants et les items produits sans modèle de conversion. Le marché des minerais fluctue avec l'offre/demande ; la valeur des blocs classiques dépend de la rareté et de la farmabilité.

## ECO-007 — Critères d'acceptation

- Les hypothèses, le taux horaire, la participation et l'épargne sont indiqués pour chaque prix recalculé.
- Les trois profils restent distingués ; les anciennes simulations 1,8 ¢/bloc portent la mention « historique ».
- La calibration respecte le tarif Groupe du CDC V1 ; les exemples de mondes ne deviennent pas des achats actifs sans définition du socle Nation.
- Les quatre catégories Housing proposent achat et location à 15 % par semaine.
- Tout changement de prix des minerais déclenche une révision documentée des simulations et dépendances, **sans modifier automatiquement les prix confirmés**.

## Points ouverts de mesure (pas des changements de design)

Mesurer les taux réels de minerais sur la version/seed Minecraft déployée, les temps d'inventaire/déplacement, la part du temps réellement farmée et les effets des Quarries et du marché. Les formules exactes de bornage du coefficient de marché ne sont pas explicitées ici.
