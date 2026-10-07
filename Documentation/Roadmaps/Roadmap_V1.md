# Roadmap de développement V1

Les règles sont dans le [CDC V1](../CDC/V1.md), les candidats et licences dans [Choix des plugins](../Choix_Plugins.md), la répartition générale dans la [roadmap V1–V7](Roadmap_Complete.md). L'ancien inventaire de versions se consulte dans Git ; ce document ne constitue plus une liste d'installation parallèle.

## Ordre de réalisation recommandé

**État au 7 octobre :** [prototype Groupes 0.1.3](../../Plugin/README.md) disponible avec 64 tests automatisés réussis. Il couvre une partie des rôles, permissions, succession et commandes ; banque, claims, économie, cycle du personnage et connecteur Ultimate UI restent à développer. Ce résultat ne valide ni le V1 complet ni la charge à 60 joueurs.

1. Figer une combinaison serveur/dépendances et prototyper Ultimate UI : sélection, confirmation et retrait partiel d'objets.
2. Fondations du plugin modulaire : identité compte/personnage, stockage, permissions, connecteurs et journaux.
3. Groupes, rôles, succession, banque physique et économie ; transferts cohérents et confirmations staff.
4. Monde joueur, claims, protection, retour minier et cycle d'inactivité. Finaliser la mesure d'activité et le périmètre de pillage avant activation automatique.
5. Coma, réanimation, racket, entraves, wipe et événements GM ; tester hors ligne et après crash.
6. Recette à 60 joueurs, sauvegarde/restauration, contrôle des commandes et validation des cas limites.

Cet ordre est une recommandation technique, pas une nouvelle décision de gameplay. Aucun HDV, métier actif, score Réputation, Housing ou système officiel de Nation n'entre en V1 par l'installation d'un plugin tiers.
