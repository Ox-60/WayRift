# Registre des points ouverts — mis à jour le 25 septembre 2026

> **Document unique des questions et idées en attente. Les CDC sont la référence finale ; ce registre ne les remplace pas. Les décisions tranchées sont retirées, pas archivées ici.**

> Les décisions déjà validées ne sont pas des questions ouvertes. Chaque élément ci-dessous attend encore un arbitrage d'Ox ou une vérification technique. **Aucune hypothèse de simulation, proposition d'IA ou absence de correction ne constitue à elle seule une validation.**

## Réputation et guerre

- **REP-OPEN-01 — Compteurs :** préciser instants de réinitialisation jour/semaine, fuseau horaire et ordre de cumul des plafonds et votes. Ne pas changer les seuils déjà validés.
- **REP-OPEN-02 — Score collectif de défaite :** la faction perdante reçoit −10 sur l'indicateur collectif pertinent et ses joueurs sont déplacés de 10 vers 500 ; préciser le champ technique exact dans le système de Puissance Nation et ses événements. **Ne pas confondre** réputation individuelle, alignement Groupe/Organisation et Puissance Nation ; KOTH seulement Nations.
- **REP-OPEN-03 — Sanctions et Réputation :** « toxicité » désigne ici le traitement des sanctions via la lecture des logs de modération par Réputation ; schéma, effets, seuils et version exacte du raccordement V2/V3 restent à décider. Aucun second score de toxicité n'est validé ; l'ancien concept de « toxicité cachée » ne devient pas une exigence.

## Territoire et Quarries

- **QUARRY-OPEN-01 — Paramètres techniques :** niveau Mécanicien, prix/type d'item de scan, capture des machines staff, articulation pureté/coût entrant et combustible/sortant, limites de modules ×3. **Scan/pureté ET durabilité/dégradation coexistent**, confirmé par Ox.

## Joueur et économie

- **PLAYER-OPEN-01 — Vol de coffre :** 75 % du contenu révélé, puis au plus 25 % de cette part prélevable, et malus par pile sont des valeurs documentées à calibrer. Le seuil réputation est en revanche confirmé : malus seulement si la **victime >300**, indépendamment de l'auteur.
- **PLAYER-OPEN-02 — Mariage / Prisonnier / Succession :** commandes, consentement et quantité de vie transférable restent à spécifier. Sans héritier, la succession du chef est décidée : plus haut rang puis plus ancien à égalité. Restent le devenir de la trésorerie sans héritier et le critère technique d'ancienneté. Pour les bottes/cagoule : rayon garde de 15 blocs décidé ; durée X, reprise ou remise à zéro du délai après retour du garde, déconnexion et changement de monde à préciser.
- **PLAYER-OPEN-04 — Wipe et prestige :** 50 % de l'expérience métier conservée lors du wipe ordinaire, avec avancement réinitialisé ; préciser arrondi et réapplication. Définir les sélections du wipe staff et leur effet sur l'expérience. Le bouton informatif apparaît à 1 h, l'action à 4 h ; réunir toutes les conditions dans son descriptif. Préciser la levée du blocage de réanimation GM.
- **WORLD-OPEN-01 — Préserver le monde joueur :** comment éviter la destruction excessive de la map et conserver un aspect naturel, sans grief ? Définir les limites de minage, déboisement et terrassement, la distinction construction/dégradation, les zones concernées et les modalités éventuelles de restauration. Aucune restriction ni régénération automatique décidée à ce stade.
- **WORLD-IDEA-01 — Bannis recherchés morts :** idée mise de côté : autoriser l'entrée d'un joueur banni d'un monde en le plaçant « recherché mort », afin que les joueurs puissent le chasser sans désavantage ni sanction liés à cette chasse. Version, déclenchement, durée, identification et limites à concevoir. **Non validé pour développement ; ne remplace pas l'interdiction d'accès actuelle.**
- **PLAYER-OPEN-03 — Achievements :** le principe d'achievements comme source possible de progression du compte est évoqué directement ; les catégories « Communs/Légendaires/Secrets » et `/success` n'ont pas d'approbation explicite retrouvée et restent à confirmer.
- **ECO-OPEN-01 — Calibration réelle :** mesurer en jeu les taux de spawn, revenus horaires et effets du marché ; préciser arrondis/bornes. Les prix déjà validés ne doivent pas être modifiés automatiquement par une simulation.
- **ECO-OPEN-02 — HDV :** trancher Steam Market custom versus AuctionHouse. Le remplacement intégral du système reste **en discussion / non tranché**.
- **ECO-OPEN-03 — Pierre de voyage :** préciser sa relation exacte avec les quatre types de portails. La téléportation directe historique est abandonnée, mais les autres usages ne sont pas finalisés.

## Versions futures et Recherche Nation

- **V5+-OPEN-01 :** artefacts personnels V5 et objectifs collectifs Nation V7 sont décidés. Restent à concevoir crédits, catégories, coûts, effets, probabilités et droits ; préciser le périmètre Recherche/Boutique associé à ces systèmes dans le [CDC V7](../CDC/V7.md).

## Événements RP — concepts confirmés, paramètres ouverts

- **TRIBUNAL-OPEN-01 :** Tribunal RP **validé le 15 septembre 2026** ; définir dépôt de plainte, représentation, éventuelle automatisation, montants et durées. Le GM reste juge/arbitre du dispositif décrit.
- **PROPAGANDE-OPEN-01 :** Propagande **validée le 15 septembre 2026** ; campagne Nation payée en oboles, affiches et slogans PNJ, effet visuel/RP seulement. Coût, durée, quota et validation GM éventuelle restent à préciser.

## Arbitrages de périmètre du 23 septembre — encore ouverts

- **SCOPE-OPEN-01 — Commercial V3/V4 :** définir chacune des facilités pour les activités RP d’Organisations, puis les automatisations de contrats, production, items, prix, commandes et journaux spécifiques. Ne pas confondre « entreprise » et entité/organisation.
- **SCOPE-OPEN-02 — Banque V1 :** coffre = banque collective unique, espace de base limité ; version post-V1 des agrandissements, capacités, paliers, ressources, tarifs et permissions détaillées à décider.
- **SCOPE-OPEN-03 — Réputation :** détail du noyau V2, extension V3 et tri des commandes : consultation de modération V1, consultation ordinaire/admin V2, classement Réputation V3, votes Groupes V3 ; spécifier lecture des logs de modération, effets de sanctions et activation des indicateurs visuels Infâme/Légendaire sans créer de score de toxicité.
- **SCOPE-OPEN-04 — Nations :** création officielle et commerce Nation ↔ Organisation V6, mais socle (droits, permissions, mondes, capacité, relique, guerres) non attribué par défaut ; Puissance, propagande, émissaires et objectifs collectifs d’artefacts V7.
- **SCOPE-OPEN-05 — VIP :** avantages hors Housing laissés à leur répartition provisoire ; **Housing intégral V4**.

> Référence : [décisions directement exprimées](../Roadmaps/Roadmap_Complete.md). Seuls les points non résolus figurent dans ce registre.

- **SCOPE-OPEN-06 — Alignement :** le calcul Groupe/Organisation utilise la réputation individuelle, absente en V1. Version exacte d’activation V2 ou V3, calcul collectif et conditions d’affichage à préciser.
- **SCOPE-OPEN-07 — HDV :** seuil de réputation 200 historique et restrictions associés ne peuvent devenir actifs qu’avec le module Réputation V2/V3 ; décider de la version d’activation et de la politique V1.

## Contradictions entre CDC — réponses attendues

- **PLAYER-OPEN-05 — Héritage :** mariage V3 avec héritage automatique versus héritier désigné V1 ; définir la priorité si les bénéficiaires diffèrent.

## Détails encore à concevoir — sans recopier les CDC

- **ECO-OPEN-04 — Outillage commercial V3/V4 :** attribuer séparément items uniques/recettes GM, activation des items, contrats et livraison, paiements automatiques, réglages de prix et journaux spécifiques. Ne pas recréer une entité Entreprise ni reporter le coffre V1. Définir le financement du paiement crafteur au dépôt et sa déduction éventuelle à la vente ; les anciennes formules ne constituent pas une décision. Prix B2B et durée/annulation des contrats à préciser dans ce cadre.
- **QUARRY-OPEN-02 — Accès :** exclusivité éventuelle par activité d'Organisation, plafond de machines et spécialisation de production non tranchés ; ne pas imposer la limite de cinq de l'ancien brouillon.
- **REP-OPEN-04 — Actions :** répartir et préciser les effets des impôts, soins, dons, potions, animaux, cultures, contrats, Downs et attaques ; distinguer les votes Groupe et top-serveur des variations de réputation. Définir l'inactivité (cadence du retour vers 500), les commandes et permissions sans réintroduire un score caché de toxicité.
- **NATION-OPEN-01 — Socle V6 :** détailler passage volontaire sur ticket, conditions d'accès, avertissement du changement de gameplay, capacité et extensions, appartenance unique Nation, acquisitions de mondes et skins. Aucun tarif ou plafond tiré d'une simulation n'est une validation.
- **NATION-OPEN-02 — Relique de Fondation :** principe d'une relique donnée à chaque Nation à sa création retenu ; item, affichage et effet éventuel à définir. Ne pas ajouter automatiquement un système d'objets uniques serveur volables.
- **NATION-OPEN-03 — Guerres :** version des KOTH Nations, déroulement des manches, commandes GM, conséquences et raccordement des scores à préciser. Les formules de réputation sont conservées dans V7 sans décider de la version des KOTH.
- **NATION-OPEN-04 — Puissance V7 :** arrêter les coefficients argent/membres/réputation/guerres/artefacts, le calcul collectif de réputation et la règle de défaite. Définir le reset saisonnier et les droits sur les artefacts personnels utilisés collectivement ; ne pas confondre retrait d'un bonus collectif et suppression de la propriété individuelle.
- **NATION-OPEN-05 — Recherche/Boutique :** définir crédits de contribution, catégories autorisées, coûts/paliers, permissions et lien éventuel avec les métiers. Les anciens bonus contredisant claims achetés, accès au Bas-Fonds ou portails physiques ne sont pas des exceptions en attente d'activation.
- **DUNGEON-OPEN-01 — Failles V5 :** recette, fermeture avec joueurs à l'intérieur, délai éventuel de retour, équipement perdu ou conservé, butin et probabilités à définir.
- **METIER-OPEN-01 — Expertise :** métiers simultanés, spécialisation active et délai de changement restent explicitement en discussion dans le CDC V2 ; ne pas traiter la faisabilité technique comme une décision de gameplay.

- **OPS-OPEN-02 — Mise en œuvre des sauvegardes :** horaire matinal précis, déclenchement et contrôle des sauvegardes pré-event, rétention et procédure de restauration à spécifier ; les deux obligations de sauvegarde sont décidées dans V1.

Les hypothèses chiffrées et versions abandonnées ne sont pas reproduites ici. Leur consultation exceptionnelle passe par l'historique Git ; elles ne constituent pas une seconde spécification.
