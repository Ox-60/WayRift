# Devlog — Changements utiles aux développeurs

> Les CDC font foi. Ce journal indique les changements récents et leur emplacement, sans conserver d'anciennes règles concurrentes. Les questions non résolues sont réunies dans [Points ouverts](../Drafts/Points_Ouverts.md). Les versions antérieures restent dans [l'historique Git](https://github.com/Ox-60/WayRift/commits/main/).

## 7 octobre 2026 — Sélection et prototype Groupes

- [Choix des plugins](../Choix_Plugins.md) : AxMines et TAB exclus ; outils retenus distingués des candidats. MythicDungeons retenu, AdvancedRegionMarket encore à évaluer ; aucun remplacement imposé.
- [Sources Groupes 0.1.3](../../Plugin/README.md) publiées avec configuration et tests : rôles, permissions, succession, groupe Test dirigé par Ox60 et consultations détaillées. 64 tests automatisés réussis, sans validation de charge ni de la pile complète.
- [V1](../CDC/V1.md) : commandes informatives ajoutées au CDC ; mentions obligatoires d'AxMines/OxyTowns/ReviveMe corrigées sans changer les règles de jeu. Banque, claims et UI du prototype restent non implémentés.
- Documentation Ultimate UI fournie : intégration toujours à tester avec le JAR et sa version ; [points ouverts](../Drafts/Points_Ouverts.md) maintenus, sans snapshots ni copies des CDC.

## 1er octobre 2026 — Territoires, soins et sélection technique

- [V1](../CDC/V1.md) : prix des claims recalculés en exponentielles par palier, arrondi à l'obole ; retour minier vers positions Admin aléatoires ; activité moyenne de 3 h/semaine/membre sur deux semaines. Pillage destructible sauf coffre de faction jeudi 20 h, déclaim dimanche 8 h, reset mardi 10 h et exceptions GM.
- [V1](../CDC/V1.md) : sanctions Modérateur RP confirmées, salaires fixes hors groupe et bonus VIP sur salaire de faction uniquement ; `/msg` en coma, seconde réanimation refusée, pas de restart planifié pendant un événement.
- [V2](../CDC/V2.md) : médecins du même monde et alertes de groupe ; transport du corps à concevoir. Récupération intégrale par faction conservée comme proposition, pas comme droit acquis.
- [Choix des plugins](../Choix_Plugins.md) : comparaison sourcée, licences et limites d'intégration ; ancien inventaire remplacé par une roadmap courte, sans installer ni déclarer compatible une combinaison non testée.

## 1er octobre 2026 — Fiabilisation V1/V2 et audit transversal

- [PlayerModule V1](../CDC/V1.md) : réanimation automatique limitée au solde, entièrement versée à la Capitale ; Faiblesse I conservée hors ligne ; restrictions de plusieurs événements cumulées.
- [V2](../CDC/V2.md) : jokers calculés avec chaque tronc une fois et toutes les branches ; choix explicite du wipe staff ; retraits partiels du coffre personnel, jamais de dépôt manuel.
- Audit des 21 Markdown, du classeur historique et des révisions de consolidation : karts 24 utilisations réconciliés avec `9a7d225`, détail Rubies rétabli en V3 selon la correction ultérieure `b97a9ef`, sans restaurer les anciennes snapshots.
- Frontières V1–V7 corrigées jusque dans les présentations/lore ; anciens extraits et bonus Intelligence retirés, sommaires et renvois harmonisés. Configuration capture fixée à 600 secondes, tableau des claims cumulés corrigé.
- Conflits repérés pendant l'audit traités dans les arbitrages suivants ; seuls les paramètres encore manquants restent dans [Points ouverts](../Drafts/Points_Ouverts.md).

## 30 septembre 2026 — Coffre V2 et reprise événement

- Coffre personnel Objets Perdus attribué à V2, doublon V1 supprimé et liens V3/V4 corrigés ; banque collective V1 inchangée.
- Redémarrage : événement conservé et inscriptions GM maintenues 5 minutes après reprise ; retrait des GM non revenus à échéance, levée des restrictions si aucun GM ne reste.

## 30 septembre 2026 — HDV, événements GM et branches

- Événements conservés après redémarrage ; déconnexion GM = retrait de la liste, vanish sans effet. Points du tronc et de chaque branche conservés séparément, sans transfert ni réattribution lors d'un changement.
- Coffre personnel Objets Perdus rétabli depuis l'historique : `/objetsperdu`, accès partout, retrait uniquement et dépôts automatiques ; contenu supprimé au wipe selon la règle actuelle.
- HDV retiré de V1 : V2 au plus tôt, version exacte ouverte ; règles déplacées dans V2. Inventaire plein : refus avant débit ; objets non récupérés vers le coffre des objets perdus après les délais.
- Restrictions GM rattachées à un événement avec plusieurs GM inscrits ; levée individuelle/collective, levée des restrictions de l'événement quand aucun GM ne reste.
- Métiers : tronc commun conservé, nouvelle branche au niveau 40 théorique, ancienne branche retrouvée à son niveau ; points liés au domaine hors jokers. Recettes métier mémorisées mais suspendues lorsque le métier est inactif.

## 30 septembre 2026 — Limite du tronc commun

- Ultimate UI : sélection du domaine avant son arbre, métiers concurrents du même domaine grisés, confirmation explicitant exclusivité et délais de 7 jours puis 2 jours. Quotas mis de côté ; répartition des recettes base/tronc/métier à concevoir.
- Quatre domaines retenus : Guerre, Récolte et Culture, Artisanat et Techniques, Soins et Mysticisme ; Mineur côté Récolte, Horloger et Divers retirés.
- Arbre Ultimate UI : tronc commun avec choix d'atouts, métiers, chemins d'évolution puis branches d'Expertise qui continuent. Quotas de récolte/fabrication proposés, non décidés.
- Sans métier choisi, arrêt au seuil de choix du métier (40 théorique), sans réserve d'XP supplémentaire ni rattrapage ; les autres domaines restent progressables jusqu'à leur seuil.

## 29 septembre 2026 — Expertise et accès métiers

- Par emplacement : engagement de 7 jours à l'entrée, puis attente de 2 jours après départ avant tout nouveau choix, même pour reprendre le métier quitté.
- Progression continue : tous les troncs communs de domaines accessibles, métier au niveau 40 théorique puis Expertise facultative au niveau 70 théorique, sans retour au niveau 1. Deux métiers actifs de domaines différents, une seule Expertise ; classement à finaliser. Verrouillage jusqu'au wipe non décidé.
- XP → niveaux → points → cases, sans consommation de l'XP à la dépense ; ancienne mention « pas de points » retirée.
- Actions communes ouvertes à tous, revenus/bonus réservés au métier actif, capacités et recettes spécifiques réservées ; récoltes après croissance éligibles malgré la plantation par un joueur.
- Réanimation par les joueurs réservée à la branche affiliée une fois sortie et intégrée : déblocage automatique à un premier palier bas, sans Expertise ; accès universel maintenu en V1 avant cette transition.

## 28 septembre 2026 — Métiers et accès

- Sanctions de compte séparées de la réputation ; anciennes formules retirées et renvois harmonisés.
- Métiers : extensibilité aux nouveaux métiers/spécialisations exigée ; délai de 7 jours avant nouveau départ, progression inactive conservée sans bonus ; blocs posés sans revenu ni XP à la casse.
- Réanimation après redémarrage sous conditions habituelles. Données non chargeables ou pack refusé/en échec : connexion refusée et invitation à ouvrir un ticket.
- Multiserveur : architecture préparée pour une extension ultérieure.

## 28 septembre 2026 — Fondations publiques V1/V2

- V1 : plugin modulaire confirmé, toutes les interfaces Ultimate UI, cible 60 joueurs multimonde et cas multiserveur à prévoir ; actions sensibles bloquées en cas d'indisponibilité MySQL.
- V1 : aucun corps Down recréé après redémarrage ; proposition de réanimation au retour, modalités encore ouvertes.
- V2 : deux métiers simultanés, progression conservée lors d'un changement sans wipe ; plugins de métiers candidats à évaluer, non imposés.
- V2 : réputation initialisée à 500 et réinitialisée à 500 au wipe ; sanctions conservées au niveau du compte, sans influence sur le score.

## 28 septembre 2026 — Wipe et récupération

- Réanimation hors ligne : disparition du corps une fois réanimé, retour à 10 PV fixes et 15 minutes de faiblesse démarrant à la reconnexion.
- Pas d'annulation du wipe, y compris pour fraude : personnage effacé, biens détournés supprimés puis sanction ; pas de retrait automatique de Prestige ajouté.
- Prestige : paliers uniques et points achetés à 250 tokens ; attribution et redistribution **uniquement après un wipe**. Redistribution à 25 tokens par point ; tokens conservés, aucun point gratuit du seul fait d'un wipe/mort RP.

- Wipe : stockage personnel, objets en attente et annonces/recettes HDV supprimés ; XP de compte, grades/skins Tebex, tokens, Prestige et points conservés. Héritage/Prospérité calculés sur les oboles personnelles disponibles uniquement.
- Jokers : **1/3 exact**, arrondi à la centaine inférieure ; XP investie et réserve non dépensée comptées une fois. Exemple : 7 000 + 2 000 → **3 000 nouveaux jokers**.

## 28 septembre 2026 — Protection du monde et groupes

- Hors claim : pose interdite sauf échelles, échafaudages, lianes, torches et feux de camp, également destructibles ; protections contre les effets indirects même déclenchés depuis un claim.
- Constructions déclaimées conservées jusqu'au reset ; nouveau claim obligatoire pour les récupérer, les conserver et les protéger avant reset.
- Succession : ancienneté dans le rang entre responsables ; sans responsable, ancienneté dans le groupe. Transmission volontaire et dissolution automatique du dernier membre inchangées.
- Confirmation avant casse du coffre et dissolution ; pas d'ajout de droit de casse implicite.

## 27 septembre 2026 — Surveillance et Prestige

- Prisonnier : restrictions liées aux entraves jusqu'à leur retrait, même sans surveillance ; seuls manger et boire des potions restent autorisés parmi les usages d'objets.
- Richesse/Savoir/Endurance : 5 points, soit 25 % ; Robustesse : 3 points, soit +6 points de vie ; Chasse : 10 % maximum ; Prospérité : 50 % maximum.
- Combat : 2 points maximum ; effet et portée du bonus de vitesse d'attaque à confirmer. Charisme : +10 % par point, plafond existant de 3 points conservé.
- Artisan retenu : réduction de l'usure de tous les outils, barème à définir. Secouriste et Apnéiste non retenus ; aucune autre branche ajoutée.
- Houe attirant une cible et pelle la projetant derrière soi : idée métier mise de côté, sans activation ni version attribuée.
- Jokers métier : mécanique distincte des points de Prestige ; calcul remplacé par la règle du tiers exact du 28 septembre.

## 26 septembre 2026 — Personnage, racket et coffre

- Un personnage actif par compte, remplacé au wipe ; corps Down présent et rackétable hors ligne.
- Réanimation : 10 points de vie de base et faiblesse 15 minutes ; précisions restantes dans Points ouverts.
- Racket : première prise déclenche les délais distincts auteur/victime ; inversion des rôles possible. Limites exprimées en prélèvements, pas en cases ni en objets unitaires.
- Un seul coffre physique par groupe ; casse autorisée par permission de rôle, avec tous les droits pour le chef.
- Prestige : liste de 8 branches harmonisée ; nouveaux plafonds précisés dans l'entrée du 27 septembre.

## 25 septembre 2026 — Documentation centralisée

- Suppression des copies historiques, brouillons redondants et archives de mécaniques abandonnées ; aucun dossier de snapshots documentaires.
- Un seul registre pour les questions et idées non décidées ; références aux anciens snapshots retirées des CDC.
- Conséquences de guerre Nation réunies dans V7, mariage dans V3 ; aucune activation de version supplémentaire.
- Arbitrages intégrés : Quarry dans la zone GM sans claim ; Prospérité comme avantage volontaire ; sauvegarde supplémentaire avant événement majeur.
- **Héritages distincts :** rôle de chef au membre du groupe désigné (V1), argent personnel uniquement au conjoint (mariage V3). Trésorerie conservée par le groupe ; aucune priorité entre les deux héritages. Question correspondante retirée des points ouverts.

## 25 septembre 2026 — Corrections joueur et faction

- **Coma et GM :** temps réel hors ligne/redémarrage ; blocage réanimation et wipe avec expiration configurable, levée staff ou fin d'intervention GM.
- **Racket :** délai de 15 minutes pour la victime et pour le racketteur, commun aux deux mécaniques.
- **Banque collective :** 36 cases au lancement ; casse avec items au sol ; dissolution transformant le bloc en coffre normal, surplus au sol. Permission de casse précisée le 26 septembre.
- **Monde joueur :** destruction du terrain interdite hors claim, sauf exceptions précisées le 28 septembre ; dans les claims, permissions des rôles existants.
- **Métiers V2 :** l'XP récupérée devient des jokers librement attribuables. **Héritage V3 :** part Prospérité déduite avant transmission au conjoint (100 000¢ → 30 000¢ au nouveau personnage et 70 000¢ au conjoint à 30 %).
- **HDV :** connexion du vendeur ignorée ; annulation si l'acheteur ne finalise pas. Voir [annulation générale](../CDC/V1.Regle_Annulation_Generale.md).
- **Coma :** réanimation automatique sur place sans hôpital ; blocage GM empêche la réanimation. Médecin prioritaire en V2.
- **Wipe :** bouton informatif à 1 h, utilisable à 4 h ; pertes, nouvelle identité, récupération d'XP métier (taux actualisé le 28 septembre) et wipe staff ciblé précisés dans [V1](../CDC/V1.md) et [V2](../CDC/V2.md).
- **Prestige :** pertes du wipe et progression de branche dans [V3](../CDC/V3.md) ; remboursement Prospérité uniquement avec points investis.
- **Racket :** 3 prélèvements sur Down ; 4 par inspection avec cible en sneak 2 secondes (unité précisée le 26 septembre).
- **Succession :** précisée le 28 septembre (permission de responsabilité et ancienneté dans le rang). **Prisonnier :** 60 secondes au-delà de 15 blocs ; retour du garde remet le délai à zéro ; garde déconnecté ou dans un autre monde considéré comme éloigné.
- Préservation du monde joueur et idée des bannis « recherchés morts » enregistrées comme question/idée, pas comme mécanique active.
- Dépôt réservé à WayRift : Scripts et Équipe retirés ; Specifications intégrées aux documents concernés ; [Gameplay Layers](../CDC/V1.Gameplay_Layers.md) actualisé.

## 23 septembre 2026 — Répartition des versions

- Réaffectations et frontières de développement centralisées dans la [roadmap V1–V7](../Roadmaps/Roadmap_Complete.md), sans dupliquer les CDC.
- Nations officielles V6, Housing V4, artefacts personnels V5 et objectifs collectifs V7 ; noyau Réputation V2, classement et votes Groupe V3.
- Coffre collectif V1 ; agrandissements ultérieurs. Outils commerciaux V3/V4 et VIP hors Housing restent à préciser.
