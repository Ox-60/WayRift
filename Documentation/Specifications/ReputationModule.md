# Spécification canonique REP — Réputation individuelle et effets de guerre

> **Statut : décisions d'Ox vérifiées et paramètres historiques qualifiés, audit du 21 septembre 2026.** Les corrections explicites les plus récentes prévalent sur les anciennes variantes de documents et de messages développeur ; les champs restant réellement inconnus sont indiqués séparément. Les anciens modules complets restent conservés dans [CDC V1](../CDC/V1.md). À ne pas confondre avec le score de toxicité, concept non confirmé explicitement.

## REP-001 — Identité, échelle, seuils

La **réputation individuelle du joueur** est bornée de **0 à 1 200** ; point de départ/neutre **500**. Échelle documentée :

| Intervalle inclusif | Statut | Condition |
|---:|---|---|
| 0–99 | **Infâme** | Score strictement inférieur à 100 |
| 100–199 | Suspect | Pas d'accès à l'HDV officiel |
| 200–499 | Neutre bas | HDV autorisé du point de vue du seuil réputation |
| 500–749 | Neutre | Valeur neutre 500 |
| 750–999 | Honorable | Réputation positive |
| 1 000–1 200 | Légendaire | À partir de 1 000 inclus |

L'**HDV officiel exige une réputation ≥200**, en plus de ses autres prérequis éventuels. La **tête de mort** est affichée **uniquement pour les joueurs Infâmes** ; ne pas la généraliser aux auteurs de kills. Pour le **Bas-Fonds V3**, joueur Infâme ET faction d'alignement Infâme, deux conditions distinctes ; le casino Ville Haute n'hérite pas de cette restriction. Tests : seuils 0, 99/100, 199/200, 499/500, 749/750, 999/1 000, 1 200 ; clamp de tout dépassement au bord 0 ou 1 200.

## REP-002 — Sanctions de modération vers 500

Les sanctions de modération déplacent la réputation de la personne **vers 500 sans jamais franchir 500** ; une valeur supérieure baisse, une valeur inférieure monte vers le point neutre. Montants historiques répertoriés : **warn 50, mute 100, ban temporaire 200 points fixes**. Ox a directement corrigé la règle et l'exemple du ban : **1 000→800**, et non 1 000→500.

```text
distance = 500 - score_actuel
variation = signe(distance) × min(montant_sanction, abs(distance))
nouveau_score = score_actuel + variation
```

Exemples de test pour **ban 200** : 1 000→800 ; 600→500 ; 500→500 ; 450→500 ; 200→400 ; 0→200. Ne pas interpréter « 200 points » comme « ramener directement à 500 ». Ces sanctions sont hors plafond hebdomadaire normal. Les anciens documents qui placent le ban de 1 000 directement à 500 sont périmés.

## REP-003 — Vol et racket : condition sur la victime uniquement

Le vol et le racket sont autorisés. Ox a explicitement corrigé le seuil : la réputation de **la victime doit être strictement >300** pour que l'auteur reçoive un malus de réputation. Le score du voleur ou racketteur ne constitue **jamais** une condition de déclenchement. Une victime à **300 exactement** ne déclenche aucun malus.

- **Vol de coffre :** modèle documenté −3 points par pile prise si propriétaire victime >300. L'objet consommable, la sélection de contenu et la traçabilité relèvent du [complément PlayerModule](V1_Complements_Validés.md) ; les taux 75 %/25 % et l'équilibrage du malus par pile restent à calibrer, sans modifier le seuil déjà validé.
- **Racket Down ou inspection :** −3 points pour l'auteur par racket lorsque la victime >300, sinon zéro. Le chemin d'inspection (spyglass, derrière, au plus deux blocs, notification, acceptation/refus) est détaillé dans [les compléments V1](V1_Complements_Validés.md).

Matrice de tests : victime 299/300/301 et auteur 0/200/500/1 200. Pour 299 et 300, malus zéro **quel que soit l'auteur**. Pour 301, malus selon l'action **quel que soit l'auteur**. Ne pas réintroduire les anciennes conditions auteur >300 ou « auteur ET victime >300 ».

## REP-004 — Guerre : faction perdante et membres concernés

Décision explicitement corrigée : **seule la faction perdante** reçoit **−10 sur son indicateur collectif de guerre pertinent**. Les joueurs de cette faction se déplacent personnellement de **10 points vers 500**, sans dépasser 500 :

```text
si rep > 500 : max(500, rep - 10)
si rep < 500 : min(500, rep + 10)
si rep = 500 : 500
```

Tests : 900→890 ; 505→500 ; 500→500 ; 495→500 ; 200→210. Ne pas appliquer le malus collectif à la faction gagnante. Les bonus documentés de victoire (notamment +15 permanents et +15 temporaires dirigés vers l'extrémité) relèvent de leurs règles de victoire existantes, qui ne sont **pas supprimées** par la correction du perdant. Les guerres **KOTH sont réservées aux Nations** : la correspondance exacte du champ −10 avec l'indicateur spécifique de Puissance Nation est à confirmer techniquement ; ne pas le détourner vers l'Alignement des Groupes.

## REP-005 — Plafonds de variation et traçabilité

Le système documente un plafond général de **±150 points par semaine**, hors sanctions de modération ; Downs hors guerre **−50/semaine** pour cette source ; micro-actions positives **+10/jour combinées** ; bonus top-serveur **+10/semaine au-delà du plafond général** selon l'ancien ReputationModule. Les limites sont à implémenter avec journalisation de chaque variation (joueur, cause, avant/après, valeur et date), prévention des doubles déclenchements et clamp 0–1 200. Les instants de reset quotidien/hebdomadaire, la priorité entre plafonds et certains cumuls des votes demeurent **ouverts** et ne doivent pas être improvisés.

## REP-006 — Notions collectives distinctes

1. **Réputation individuelle** : score propre au joueur, 0–1 200, présent document.
2. **Puissance Groupe/Organisation** : performance collective de cette couche RP ; **Alignement** calculé depuis la réputation des membres, mais indicateur différent de la Puissance ; les claims achetés ne sont plus retirés par baisse de Puissance.
3. **Puissance Nation** : classement et progression des Nations, indépendants du dispositif de Puissance/Alignement des Groupes et Organisations.

Les termes « réputation de faction », « puissance » ou « influence » utilisés de façon interchangeable dans les anciens textes sont trop ambigus ; ne pas fusionner ces données dans la base ni leur appliquer automatiquement les mêmes calculs. Le score de **toxicité cachée**, présent dans une proposition récapitulative mais **sans approbation directe d'Ox retrouvée**, est un concept distinct **à confirmer**, sans effet sur cette échelle tant qu'aucune règle n'est validée.

## REP-007 — Critères de vérification avant développement

- Tests des douze bornes de statut et de l'accès HDV à 199/200 ; tête de mort seulement 0–99.
- Sanctions avec déplacement plafonné à 500, tests 1 000→800 pour ban ; exclusion des sanctions du plafond usuel.
- Matrice vol/racket auteur × victime (299/300/301), indépendance du score de l'auteur ; tests de journalisation.
- Guerre perdante : collectif −10 seulement perdant, cas joueurs au-dessous, égaux et au-dessus de 500 ; pas de confusion avec Puissance Nation.
- Limites journalières, hebdomadaires et cumuls appliqués selon une convention explicitée avant codage, sans supposer les règles manquantes.

**Sources croisées :** [module historique Reputation](../CDC/V1.CDC_ReputationModule.md), [Player](../CDC/V1.CDC_PlayerModule.md), [Nation](../CDC/V1.CDC_NationModule.md), [paramètres centraux](Parametres.md), [journal](../Archives/Devlog_2026-09-21.md), [points réellement ouverts](../Drafts/Points_Ouverts.md). Cette fiche corrige les variantes anciennes au lieu de les supprimer de l'histoire du projet.
