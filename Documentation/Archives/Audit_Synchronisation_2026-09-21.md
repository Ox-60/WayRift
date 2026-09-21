# Audit de synchronisation WayRift — 21 septembre 2026

**Périmètre :** comparaison des documents WayRift/AnyWay fournis, de l'historique de conversation Claude, du bundle Git local préparé et de la branche publique GitHub `Ox-60/WayRift/main`. **Résultat : documentation principale enrichie et harmonisée, sources originales conservées ; copie littérale et historique Git du bundle non entièrement transférés.** Ce constat distingue une récupération documentaire du contenu d'un miroir exact du dépôt local.

## 1. Méthode et source des décisions

- Référentiel local de travail : `2f07ea6b85476ec0d1460d2b9ce142c9f406ddde`, avec 31 fichiers suivis. Les contenus volumineux de la copie : `Documentation/CDC/V1.md` = 133 075 octets / 2 854 lignes ; `CDC/V3.md` = 22 276 octets / 460 lignes ; `Archives/Devlog.md` = 64 920 octets / 982 lignes.
- Historique distant de départ : `main` au commit `45f291447966dfcced3a9d32e3ed8bc60f56d860`, qui contient un commit de test non présent dans la copie locale. Tous les transferts de cette session ont été réalisés par API GitHub, en nouveaux commits, **sans push forcé et sans réécriture d'historique**.
- Sources de sens : conversations réelles, cahiers de charges historiques, passations et audits fournis, données du dépôt. Les anciennes fiches Word V1.5 ne remplacent pas les décisions plus récentes. Une proposition de Claude ou un texte récapitulatif généré par une IA ne constitue pas, sans approbation directe, une décision d'Ox.
- Confidentialité : les JSON d'identité, de connexion et les exports de conversation, susceptibles de contenir des secrets, **ne sont pas publiés** dans le dépôt public. Aucun token, e-mail personnel ou historique de connexion n'est documenté ici.

## 2. État des contenus publiés et vérifiés

| Périmètre | État distant après reprise | Conservation et contrôle |
|---|---|---|
| README et navigation | Mis à jour : entrée claire CDC V1–V7, références économiques, réputation, arbitrages, journal et audit | Liens structurés vers les fichiers GitHub existants ; sources par module intentionnellement gardées |
| CDC V1 | **Index conservatoire** présentant les 13 modules historiques complets et corrections transversales | 13 fichiers `V1.CDC_*.md` présents dans le dépôt, non supprimés ; pas encore copie littérale du V1 local de 133 Ko |
| CDC V2/V4/V6/V7 | Pages de version présentes ; V2 métiers détaillé, V4/V6/V7 explicitement provisoires | Les fonctionnalités futures non spécifiées ne sont pas inventées |
| CDC V3 | Housing, Bas-Fonds et Quarry avec *scan/pureté ET durabilité*, commandes, configuration et points ouverts | Trois anciens modules V3 toujours présents ; consolidation distante non identique octet par octet au fichier local |
| CDC V5 | Statut Recherche/Boutique/Artefacts : **Nations uniquement, conception V5 ou ultérieur, non prête au développement** | Texte exploratoire initial conservé exactement dans `Archives/Snapshots/V5_avant_requalification.md` et ancien module `V5.CDC_Recherche_Faction.md` intact |
| Réputation et Économie | Spécifications canoniques publiées ; index partagé des paramètres étendu | 0–1 200, neutre 500, HDV ≥200, ban 200 vers 500 ; 35 000¢ Groupe S2+, logements 15 %/semaine, prix Nation calibrés explicitement |
| Pages générales | `Recap_Projet`, `Perspectives_Joueur`, `Groupes_Organisations_Nations`, `Presentation`, `Presentation_Joueur`, `Lore` et `Archives_Techniques` harmonisés | Les versions originales des réécritures majeures sont sauvegardées ; les anciens tarifs/capacités/versions ne sont plus présentés comme actuels dans les synthèses |
| Équipe | Page qualifiée de **photographie historique** ; effectifs et promesses d'infrastructure non annoncés comme actuels | Pas d'affirmation de recrutement ou d'acquisition VPS non vérifiée |
| GM et concepts | Tribunal et Propagande approuvés intégrés, compléments V1 publiés | Les paramètres encore inconnus restent ouverts ; toxicité et catégories de succès rétrogradées en concepts à confirmer |
| Historique rédactionnel | Devlog d'origine préservé, entrée datée dans `Archives/Devlog_2026-09-21.md` | Journal local de 64 920 octets **pas transféré à l'identique** ; continuité de l'audit publiée séparément |
| Code et classeur | **Quatre fichiers `Scripts/*.js` et classeur `V3.Metiers_Reputation_VIP.xlsx` présents avec les mêmes SHA Git que la copie locale** | Aucun script ni le fichier Excel modifié ; contrôle des objets Git et de leurs tailles ; pas de test d'exécution JavaScript affirmé |

### Sauvegardes de contenu exactes

`Archives/Snapshots/` contient les originaux de `Recap_Projet.md`, `Devlog.md`, `Archives_Techniques.md`, `Groupes_Organisations_Nations.md`, `Presentation.md` et du premier `V5.md`. Les six fichiers de sauvegarde ont été créés en réutilisant **leurs SHA de blob GitHub d'origine**, sans reconstruction ou réécriture du contenu. Les 13 modules V1, trois modules V3, module V2 et module V5 historiques subsistent à leur chemin antérieur. Aucun de ces documents n'a été supprimé.

### Comparaison structurée du CDC V1 local avec les treize modules

Une comparaison section par section de la copie locale avec les documents modules historiques indique **identité des corps de section** pour Architecture Technique, WorldModule, PortalModule, DisplayModule, Entreprises et Events GM. Des différences sont constatées pour PlayerModule (compléments mariage/prisonnier), FactionModule (succession, claims), NationModule (relique, propagande, dates Quarry), EcoModule (sources centrales et tarifs), ReputationModule (règles corrigées), Permissions (succès/refs) et Tebex (liens). Les ajouts substantiels font l'objet des spécifications transversales et des compléments documentés, avec correction du statut de preuve de certains concepts. **Ce rapprochement thématique ne prouve pas l'équivalence de chaque ligne ni l'identité du fichier final.** Conserver les deux formes jusqu'à vérification littérale exhaustive.

## 3. Corrections de décisions et preuves

- Tribunal RP et Propagande Nation : déclaration directe positive d'Ox du **15 septembre 2026**, donc concepts approuvés. Tribunal principalement joué par un GM ; Propagande payée en oboles, visuelle/RP uniquement ; montants, durées, interfaces et automatisation restent à préciser.
- Quarry : Ox confirme le **15 septembre** que scan/pureté **et** durabilité/dégradation coexistent ; la machine custom est en **V3**, pas V6. Les probabilités et configurations documentées ne résolvent pas les conflits de claims ou la calibration de production.
- Architecture : plugin Java unique modulaire, MySQL, GitHub ; proposition de bus d'événements/framework GUI non assimilée à une décision.
- Réputation : joueur 0–1 200 ; neutre 500 ; Infâme <100 ; HDV ≥200 ; ban 200 vers 500 sans dépasser ; malus de vol/racket si **victime >300 seulement** ; défaite de guerre −10 pour l'entité perdante, joueurs déplacés de 10 vers 500. Ne pas confondre réputation joueur, Puissance/Alignement des Groupes et Puissance Nation.
- Économie : Groupe gratuit S1 puis **35 000¢ S2+** ; Housing V3 achat 30k/45k/55k/60k¢ et location 15 % par semaine ; prix de mondes Nation 1,59/1,99/2,65/3,71 M¢, tous calculés à partir d'hypothèses de farm explicites et non garantis comme résultats observés.
- **Preuve insuffisante pour une validation complète** du score caché de toxicité et des catégories exactes des succès ainsi que `/success` : le journal direct d'Ox ne contient pas d'approbation explicite retrouvée pour ces détails ; les achievements ne sont évoqués directement que comme une piste de progression du compte. Conservés **à confirmer**, pas supprimés ni codables d'office.
- Recherche V5 : plusieurs bonus historiques sont incompatibles avec claims achetés, séparation Nation/Alignement, portails physiques ou règle d'entrée Bas-Fonds. Le brouillon complet reste accessible sans conversion tacite de ses exemples en exigences.

## 4. Écarts réels empêchant la mention « miroir intégral terminé »

1. `Documentation/CDC/V1.md` du bundle : 133 075 octets contre un **index** GitHub de 5 290 octets, plus 13 sources historiques et spécifications complémentaires. Reproduction exacte, validation de toutes les commandes/permissions/sections et suppression des doubles sources **non effectuées**.
2. `Documentation/CDC/V3.md` du bundle : 22 276 octets contre une consolidation GitHub de 16 946 octets, plus ses trois sources intégrales. Validation littérale des 460 lignes **non achevée**.
3. `Documentation/Archives/Devlog.md` du bundle : 64 920 octets, contre 55 819 octets pour le journal GitHub historique, plus continuation datée. Pas d'identité du fichier ni de son historique de commits.
4. Historique Git local (commits jusqu'à `2f07ea6`) et GitHub (commits via API) non fusionnés ; les fichiers ont été transférés par nouveaux commits. Aucun `push --force` effectué.
5. Deux **contradictions de règles demandant une décision humaine** : plafond « 1 claim pour 2 membres » versus paliers 12/24/36/48 ; interdiction de claim dans certaines zones d'affluence versus exigence Quarry sur claim. L'audit ne décide pas arbitrairement à la place d'Ox.
6. Autres détails ouverts : correspondance exacte du malus collectif de guerre aux données Nation, paramètres de score de toxicité/succès si conservés, coûts/limites de Propagande/Tribunal, équilibre économique/quarry, métriques de farm, pierre de voyage, capacité technique et version finale V5+.
7. L'équipe présente et les ressources d'hébergement n'ont pas été vérifiées à une date courante ; la page équipe est qualifiée d'historique. Aucun test d'exécution du projet ni CI n'est réputé passé sur la seule base d'un contrôle documentaire.

## 5. Critères de validation ultérieure

Un miroir strict exige comparaison des listes de chemins + SHA Git de chaque fichier contre un référentiel final déterminé, puis rapprochement V1/V3/Devlog et intégration de l'historique sans écrasement. Une documentation exploitable sans perte immédiate repose actuellement sur les anciens textes complets conservés, les nouvelles synthèses et le registre explicite des arbitrages. **Ces deux critères sont distincts et le premier reste non atteint.**

*Audit factuel du dépôt public et des éléments fournis, clôture documentaire de cette session du 21 septembre 2026 ; le contenu non décidé par Ox reste ouvert.*