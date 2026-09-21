# Spécification ECO — Modèle économique et calibration par temps de farm

**Statut :** principes et prix confirmés par Ox le 21 septembre 2026 ; hypothèses de simulation à tester en jeu. **Versions :** V1 (base), V3 (Housing et Quarries). **Sources historiques :** `../../CDC/V1.md` sections EcoModule, FactionModule, NationModule, Tebex ; `../../CDC/V3.md` section Housing ; `../../Archives/Devlog.md`. Les chiffres historiques ne sont pas effacés.

## ECO-001 — Objectif

Le prix d'un déblocage représente un **temps de farm cible**, individuel ou collectif. Ne pas inventer un prix sans expliciter le profil de farm, le nombre de participants, le temps disponible, la part des revenus épargnée et le délai visé. Le temps de jeu total n'est pas automatiquement du temps de farm.

## ECO-002 — Production et rendement de référence

Le modèle V1 utilise un minage manuel réaliste : 5 % de minerais et 95 % de pierre/deepslate ; répartition hypothétique des minerais : charbon 45,8 %, fer 22,3 %, cuivre 19,8 %, redstone 7,4 %, lapis 2 %, or 1,2 %, diamant 1 %, émeraude 0,5 %. Les taux sont des **hypothèses de design**, pas une mesure certifiée du serveur. Le Nether et les Quarries demandent des simulations séparées. Les fermes à mobs automatisées non réalistes sont interdites.

| Profil | Blocs/h | Revenu simulé à prix de référence |
|---|---:|---:|
| Actif | 1 920 | ~3 482 ¢/h |
| Modéré | 768 | ~1 513 ¢/h |
| Casual | 256 | ~638 ¢/h |

Les prix des minerais sont définis dans EcoModule V1 : charbon 10, redstone 10/item, lapis 10/item, cuivre 19, fer 76, or 95, diamant 95, émeraude 380, débris antique 1 140 ¢. Attention aux drops multiples par bloc. Les revenus horaires changent avec le mélange réellement extrait et les prix du marché. L'ancienne moyenne **1,8 ¢/bloc** est un modèle historique, **non interchangeable** avec les revenus ci-dessus ; les simulations anciennes doivent être étiquetées.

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

## ECO-004 — Prix confirmés et justification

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

## ECO-005 — Housing : achat ET location (V3)

| Catégorie | Achat | Location hebdomadaire (15 %) |
|---|---:|---:|
| Joueur | 30 000 ¢ | 4 500 ¢ |
| VIP | 45 000 ¢ | 6 750 ¢ |
| VIP+ | 55 000 ¢ | 8 250 ¢ |
| VIP Premium | 60 000 ¢ | 9 000 ¢ |

Paiement en Oboles ou Tokens selon le CDC V3 ; location renouvelable chaque semaine. Le seuil de rentabilité achat/location hors autres frais est `1/0,15 ≈ 6,67 semaines`. Les modalités de perte du plot et de récupération des items restent celles de V3.

## ECO-006 — Autres dépendances et garde-fous

Le coût d'une place supplémentaire de Nation dépend de 10 % du revenu hebdomadaire ; les prix des tokens, du kart et du coffre banque sont également calibrés sur le farm (voir Tebex V1). Les Quarries V3 ajoutent production, combustible et pureté : ne pas additionner directement le coût en blocs entrants et les items produits sans modèle de conversion. Le marché des minerais fluctue avec l'offre/demande ; la valeur des blocs classiques dépend de la rareté et de la farmabilité.

## ECO-007 — Critères d'acceptation

- Les hypothèses, le taux horaire, la participation et l'épargne sont indiqués pour chaque prix recalculé.
- Les trois profils restent distingués ; les anciennes simulations 1,8 ¢/bloc portent la mention « historique ».
- Le groupe coûte 35 000 ¢ à partir de la saison 2 ; les quatre prix des mondes restent inchangés.
- Les quatre catégories Housing proposent achat et location à 15 % par semaine.
- Tout changement de prix des minerais déclenche une révision documentée des simulations et dépendances, **sans modifier automatiquement les prix confirmés**.

## Points ouverts de mesure (pas des changements de design)

Mesurer les taux réels de minerais sur la version/seed Minecraft déployée, les temps d'inventaire/déplacement, la part du temps réellement farmée et les effets des Quarries et du marché. Les formules exactes de bornage du coefficient de marché ne sont pas explicitées ici.