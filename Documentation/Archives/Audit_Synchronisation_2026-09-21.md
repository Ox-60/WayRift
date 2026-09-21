# Audit de synchronisation WayRift — 21 septembre 2026

**Périmètre :** comparaison des documents WayRift/AnyWay fournis, de l'historique de conversation Claude, du bundle Git local préparé et de la branche GitHub `Ox-60/WayRift/main`.

**Conclusion finale : la synchronisation documentaire du référentiel cible est terminée.** Les CDC consolidés V1 à V7 sont présents sur `main`, les trois gros fichiers qui restaient incomplets (`V1.md`, `V3.md`, `Devlog.md`) ont été transférés intégralement et vérifiés par leur blob Git, les anciens CDC éclatés par module ont été retirés du dossier canonique après intégration, et les documents de navigation ont été réconciliés. L'historique de commits du bundle local n'a volontairement pas été réécrit sur GitHub : le contenu a été transféré par nouveaux commits sans `push --force`.

## 1. Méthode et règle de validation

- Référentiel local de travail : bundle `wayrift_updated.bundle`, branche cible issue du commit `2f07ea6b85476ec0d1460d2b9ce142c9f406ddde`, enrichie avant synchronisation par les corrections de cohérence relevées pendant l'audit final.
- Sources de sens : conversations réelles WayRift, documents du projet AnyWay, passations, audits de concepts, brouillons historiques et dépôt Git. Une proposition de Claude, un récapitulatif généré ou une absence de correction ne sont **pas** assimilés à une validation d'Ox.
- Les anciennes fiches Word V1.5 sont des sources historiques ; elles ne remplacent pas les décisions plus récentes.
- Confidentialité : exports de conversations, données d'identité, historiques de connexion, adresses personnelles et secrets ne sont pas publiés.

## 2. Vérification d'intégrité du contenu consolidé

Après reconstruction sur GitHub et commit de consolidation `b614b40f2de5f6a31f3dbef6aa580f87d7e453eb`, les trois fichiers volumineux ont été comparés au référentiel local par hash de blob Git :

| Fichier | Taille finale | Blob Git vérifié | Résultat |
|---|---:|---|---|
| `Documentation/CDC/V1.md` | **133 838 octets** | `85cb904ccfd19dce1129771df39a4aa0d870b467` | Identique au fichier local final |
| `Documentation/CDC/V3.md` | **22 414 octets** | `997b2418d328997e246a8083d66419526d14835c` | Identique au fichier local final |
| `Documentation/Archives/Devlog.md` | **64 920 octets** | `10c09d3eb5e1e34488f19e6de13546ad935238b9` | Identique au fichier local final |

Le contrôle du tree GitHub après consolidation confirme également la présence de `Documentation/CDC/V1.md` à `V7.md`, `V1.Gameplay_Layers.md`, `V1.Regle_Annulation_Generale.md`, des spécifications centrales, roadmaps, archives, scripts et du classeur historique. Les fichiers temporaires utilisés pour la reconstruction et le workflow ponctuel se sont auto-supprimés.

## 3. Structure canonique finale

- **Un CDC par version :** `V1.md`, `V2.md`, `V3.md`, `V4.md`, `V5.md`, `V6.md`, `V7.md`.
- Les anciens `V1.CDC_*`, `V2.CDC_*`, `V3.CDC_*` et `V5.CDC_*` ont été intégrés puis retirés du dossier canonique. Leur contenu reste traçable via l'historique Git, les snapshots et le bundle local ; ils ne constituent plus des sources concurrentes.
- `V1.Gameplay_Layers.md` et `V1.Regle_Annulation_Generale.md` restent comme documents transversaux distincts.
- Les spécifications thématiques centrales restent sous `Documentation/Specifications/`, notamment Réputation, Économie, Paramètres et compléments V1.
- Le Devlog historique complet est désormais présent directement dans `Archives/Devlog.md`, complété par `Devlog_2026-09-21.md` pour tracer l'opération de reprise.

## 4. Corrections confirmées intégrées

### Entités et claims

- Groupe : 15 membres ; Organisation simple : 30 ; Organisation avancée : 50 ; Nation : 75 gratuits avec extensions payantes jusqu'à 100.
- **Claims max : 24 / 36 / 48** pour Groupe / Organisation simple / Organisation avancée. Cette décision directe d'Ox remplace l'ancien ratio « 1 claim pour 2 membres ».
- Claims achetés : ils ne sont pas retirés parce que la Puissance baisse.
- Groupe : saison 1 gratuite ; **35 000¢ à partir de la saison 2**. Les reliquats techniques à 10 000 ont été corrigés dans le CDC V1.

### Réputation

- Joueur : 0–1 200, neutre 500, Infâme <100, HDV à partir de 200.
- Ban temporaire : déplacement fixe de 200 points vers 500 sans le franchir, par exemple 1 000→800 et 200→400.
- Vol/racket : malus seulement si **victime >300**, indépendamment de la réputation de l'auteur.
- Défaite de guerre : −10 sur l'indicateur collectif pertinent de la faction perdante ; membres déplacés de 10 points vers 500 ; 500 reste inchangé.
- Réputation joueur, Puissance/Alignement Groupe-Organisation et Puissance Nation restent trois notions distinctes.

### Quarry / V3

- Quarry custom en **V3**, pas V6.
- Les deux conceptions **scan/pureté** et **durabilité/dégradation** coexistent, confirmé par Ox.
- La perte d'un claim valide peut invalider l'implantation de la machine ; la baisse de Puissance seule ne retire plus les claims.

### Économie

- Farm modéré de référence autour de 1 513¢/h ; actif autour de 3 482¢/h ; casual autour de 638¢/h, avec hypothèses explicites à vérifier en jeu.
- Housing V3 : achat 30k/45k/55k/60k¢ et location hebdomadaire à 15 %.
- Mondes Nation : 1,59 / 1,99 / 2,65 / 3,71 M¢ selon type.
- Tokens : 500¢ de référence ; Prestige : 250 tokens.

### Concepts et niveau de preuve

- Tribunal RP et Propagande Nation : **confirmés le 15 septembre 2026** ; paramètres détaillés encore ouverts.
- Toxicité cachée : concept conservé mais **pas confirmé explicitement**.
- Achievements : principe évoqué comme source de progression ; catégories précises et commande `/success` **non confirmées explicitement**.
- Recherche/Boutique/Artefacts des Nations : conception V5+ conservée comme future/non finalisée, avec brouillon exploratoire archivé.

## 5. Points réellement encore ouverts

La synchronisation est terminée ; ce qui reste ouvert relève du **design du projet**, pas d'un transfert incomplet :

1. contradiction zone d'affluence non claimable / Quarry nécessitant un claim ;
2. convention de reset et cumul des plafonds de réputation ;
3. champ technique exact du −10 collectif de défaite dans Puissance Nation ;
4. calibration réelle des taux de minerai, revenus horaires et Quarry ;
5. choix Steam Market custom versus AuctionHouse ;
6. relation exacte entre pierre de voyage et quatre types de portails ;
7. paramètres précis Tribunal/Propagande, mariage/prisonnier/succession ;
8. décision finale sur Toxicité et détails des Achievements ;
9. paramètres Recherche/Boutique/Artefacts V5+ et autres fonctions futures.

Le registre de référence est [Points_Ouverts.md](../Drafts/Points_Ouverts.md).

## 6. Historique Git et portée de l'expression « complet »

Le **contenu documentaire cible est complet sur GitHub** selon le référentiel local final et les corrections issues de l'audit. En revanche, les SHA de commits et la topologie historique du bundle local ne sont pas reproduits à l'identique : le dépôt distant possédait déjà des commits propres, dont un commit de test, et la reprise a été effectuée par nouveaux commits afin de ne rien écraser. Aucun `push --force` n'a été utilisé.

Cette différence d'historique n'entraîne plus de perte documentaire : les fichiers canoniques finaux sont présents, les anciennes versions significatives sont archivées ou récupérables via Git, et les éléments sensibles des exports Claude restent volontairement hors dépôt.

*Audit finalisé le 21 septembre 2026 — synchronisation documentaire complète ; seules les décisions de conception explicitement ouvertes restent à arbitrer.*
