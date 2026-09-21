# Audit de synchronisation — 21 septembre 2026

**Objet :** comparaison du dépôt GitHub public avec la copie Git locale WayRift, les documents de passation, l'audit des concepts perdus et l'export des conversations Claude transmis par Ox. Ce document est une photographie datée, **pas une déclaration que la migration est achevée**. Ne jamais publier les exports personnels (historique de connexion, identifiants, adresses, clés et transcripts bruts) dans ce dépôt public.

## Sources et méthode

- GitHub `Ox-60/WayRift`, branche `main`, lu via son API ; référence de départ auditée : commit `45f291447966dfcced3a9d32e3ed8bc60f56d860`. La branche a ensuite reçu les ajouts listés ci-dessous.
- Copie Git locale : commit `2f07ea6b85476ec0d1460d2b9ce142c9f406ddde`, 31 fichiers suivis, incluant `Documentation/CDC/V1.md` (2 854 lignes, 133 075 octets), `V3.md` (460 lignes, 22 276 octets), Devlog (982 lignes, 64 920 octets). La copie locale et la branche distante ont divergé après un commit de test sur GitHub ; **ne pas forcer le push**.
- Sources historiques fournies : `HANDOFF_Passation_IA.md`, `RAPPORT_COMPLET_GITHUB_VS_CONVERSATION.md`, `AUDIT_Concepts_Perdus.md`, les trois brouillons Tribunal/Propagande/Quarry, `RECAP_COMPLET_PROJET_Wayrift.md`, document de passation de session 30 et export Claude. Les anciens documents Word V1.5 décrivent des états dépassés et ne sont pas réintroduits comme spécifications actives.

## Décisions revalidées par une déclaration directe d'Ox

- 15 septembre 2026 : **oui** au Tribunal RP et à la Propagande ; scan/pureté des Quarries et durabilité/dégradation doivent **coexister**. L'audit antérieur disant qu'il n'y avait « pas de décision » est périmé sur ces deux thèmes. Les montants, interfaces et procédures non spécifiés restent ouverts.
- 11 septembre 2026 : un **seul plugin modulaire**, base MySQL et code sur GitHub. Bus d'événements, framework GUI et dimensionnement restent des propositions/questions techniques.
- Règle de travail répétée : aucune proposition de l'IA ne devient une décision sans validation ; conserver tous les détails et documenter ce qui est abandonné.
- Correction récente : réputation joueur 0–1200, neutre 500, Infâme <100, HDV ≥200 ; ban 200 points vers 500 sans franchissement ; vol/racket seulement si la **victime** a >300 ; défaite de guerre −10 pour la faction perdante et rapprochement des joueurs concernés vers 500 ; création Groupe S2+ 35 000¢ ; housing V3 achat **et** location à 15 % hebdomadaire.

## Fichiers ajoutés ou rectifiés via le connecteur GitHub

- `Documentation/Specifications/ReputationModule.md`, `Documentation/Specifications/Economie/Modele_Economique.md`, `Documentation/Specifications/Parametres.md`, `Documentation/Drafts/Points_Ouverts.md`.
- CDC `V2.md`, `V4.md`, `V5.md`, `V6.md`, `V7.md` et roadmaps V1/complète.
- Cette reprise : `V1.md` comme navigation conservatoire des 13 sources historiques, `V3.md` avec les exigences détaillées et les sources historiques maintenues, `Specifications/V1_Complements_Validés.md`, `Idees_Events_GM.md`, `README.md`, et ce rapport.

**Avertissement essentiel :** `V1.md` créé via le connecteur est un document de navigation et de correction, **pas une copie intégrale octet pour octet du V1.md local de 133 Ko** ; `V3.md` publié reformule le CDC local de 22 Ko, dont les détails d'origine restent accessibles dans les trois modules historiques. Tous les anciens CDC doivent rester en place jusqu'à rapprochement exhaustif et vérification des tailles/SHA/textes. Le transfert de contenu dans des fichiers distincts ne reproduit pas non plus l'historique original des commits Git locaux.

## Différences à traiter avant de déclarer « dépôt complet à l'identique »

1. **CDC V1 :** publier ou reconstituer intégralement et comparer les 2 854 lignes de la copie locale aux 13 modules sources + corrections. Les garder accessibles tant qu'une équivalence de contenu n'est pas démontrée.
2. **CDC V3 :** contrôle ligne par ligne de la consolidation et de la nouvelle version distante, notamment tous les paramètres scan/pureté ; ne pas supprimer Housing, QuarryModule, BasFonds historiques avant validation.
3. **Devlog :** reporter l'entrée du 21 septembre et l'actualisation de cette reprise **en fin de journal historique**, sans réécrire les sessions précédentes. L'actuel Devlog distant est plus court que la copie locale.
4. **Recap_Projet.md, Perspectives_Joueur.md et Archives_Techniques.md :** effectuer les corrections de cohérence documentées dans le commit local ou ajouter des avertissements de priorité avant de présenter ces documents comme à jour.
5. **Claims :** contradiction encore présente dans certains textes : « plafond = un claim pour deux membres » versus « 12 gratuits + trois paliers de 12, total 24/36/48 » ; autre contradiction entre « zone d'affluence impossible à claimer » et « quarry uniquement sur claim en zone d'affluence ». Ne pas arbitrer au nom d'Ox. La Puissance ne retire pas les claims achetés.
6. **ReputationModule :** vérifier la correspondance exacte entre malus collectif de guerre, score propre à une Nation et éventuelle Puissance de Groupe/Organisation ; ne pas confondre réputation visible, alignement collectif et Puissance Nation.
7. **Liens :** corriger les références inter-CDC vers les anciennes pages uniquement après la migration intégrale ; pendant cette phase les liens vers les anciens fichiers sont intentionnels et fonctionnels.
8. **Sources privées :** ne pas copier dans un dépôt public les données personnelles et les jetons rencontrés dans l'export des conversations. L'historique de connexion et le fichier d'utilisateurs n'ont aucun rôle documentaire WayRift publiable.
9. **Classeur Excel :** conserver `Documentation/V3.Metiers_Reputation_VIP.xlsx` tel quel ; pas de modification sans validation spécifique.

## Conclusion d'audit

La documentation disponible sur GitHub a été enrichie sans suppression des originaux ; **le critère « identique au bundle local et entièrement synchronisé » reste non atteint** tant que les écarts précédents subsistent. Les critères de clôture sont : diff contrôlé, aucun lien cassé, décisions validées distinguées des hypothèses et dernier commit `main` vérifié par l'API. Aucun `push --force` ni suppression massive ne doit servir à masquer une différence d'historique.
