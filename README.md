# ⚑ WayRift — Documentation

> Serveur Minecraft RP Multivers | Paper 1.21 | Java | Any-Way Studio

**Format unique : Markdown (.md)** — tous les documents sont lisibles directement dans GitHub, un seul fichier par sujet, toujours à jour.

---

## 📋 Document de référence principal

| Document | Description |
|---|---|
| [📖 Récapitulatif Complet](Documentation/Recap_Projet.md) | **Point d'entrée** — Tout le projet en un seul document |
| [📊 Métiers, Réputation & VIP (Excel)](Documentation/V3.Metiers_Reputation_VIP.xlsx) | Tableau de référence — maintenu par Ox, synchronisé avec les CDC |

---

## 🎮 Présentation

| Document | Description |
|---|---|
| [Présentation du Serveur](Documentation/Presentation.md) | Concept, mécaniques clés, arc narratif, style Arcane |
| [Message Joueur](Documentation/Presentation_Joueur.md) | Textes de communication — version longue, courte, accroche |

---

## 🗺️ Roadmaps

| Document | Description |
|---|---|
| [Roadmap Complète V1→V7](Documentation/Roadmaps/Roadmap_Complete.md) | Vue d'ensemble de toutes les versions |
| [Roadmap V1](Documentation/Roadmaps/Roadmap_V1.md) | Détail complet des fonctionnalités à livrer pour l'ouverture |

---

## 📐 Cahiers des Charges — Modules à développer

Chaque CDC est préfixé par sa **version cible** (V1, V3, V5) — la version à partir de laquelle le module doit être fonctionnel.

### V1 — Fondations (ouverture du serveur)

| Module | Description |
|---|---|
| [CDC — Architecture Technique](Documentation/CDC/V1.CDC_Architecture_Technique.md) | Décisions structurantes : plugin unique modulaire, MySQL, GitHub |
| [CDC — WorldModule](Documentation/CDC/V1.CDC_WorldModule.md) | Gestion des mondes, import, horaires, régénération |
| [CDC — PortalModule](Documentation/CDC/V1.CDC_PortalModule.md) | Portails (Instable/Stable/Temporel/Faille), états joueur |
| [CDC — PlayerModule](Documentation/CDC/V1.CDC_PlayerModule.md) | Identité RP, mort, coma, revive, wipe, profil |
| [CDC — FactionModule](Documentation/CDC/V1.CDC_FactionModule.md) | Groupe & Organisation — claims, Puissance & Alignement, hiérarchie |
| [CDC — NationModule](Documentation/CDC/V1.CDC_NationModule.md) | Nation — système séparé : Puissance Nation, mondes, guerres KOTH, capacité |
| [CDC — EcoModule](Documentation/CDC/V1.CDC_EcoModule.md) | Monnaie, HDV, taxes, commerce inter-entités |
| [CDC — ReputationModule](Documentation/CDC/V1.CDC_ReputationModule.md) | Réputation joueur (0-1200), seuils, LuckPerms |
| [CDC — DisplayModule](Documentation/CDC/V1.CDC_DisplayModule.md) | Nametags, affichages RP, couronne/tête de mort |
| [CDC — Entreprises](Documentation/CDC/V1.CDC_Entreprises.md) | Types d'entreprises, contrats, production, vente B2B |
| [CDC — Permissions & Grades](Documentation/CDC/V1.CDC_Permissions.md) | Grades staff, permissions sous-groupes, prestige, sanctions |
| [CDC — Events GM](Documentation/CDC/V1.CDC_Events_GM.md) | Events Game Master — La Traque et autres events narratifs |
| [Idées & Events GM](Documentation/Idees_Events_GM.md) | Document central — toutes les idées GM/events (Mondes instables, Destruction Capitale, Sommets, Chroniques, Trophées) |
| [CDC — Tebex & Rangs VIP](Documentation/CDC/V1.CDC_Tebex.md) | Rangs joueur/VIP/VIP+/VIP Premium — avantages, tokens |
| [Gameplay Layers](Documentation/CDC/V1.Gameplay_Layers.md) | Pilier de design (pas de dev) : Groupe/Organisation (RP intime) vs Nation (stratégie/puissance) |

### V2 — Rébellion

| Module | Description |
|---|---|
| [CDC — MetiersModule](Documentation/CDC/V2.CDC_MetiersModule.md) | Arbre des métiers, 5 branches, progression par la pratique |


### V3 — Suprématie

| Module | Description |
|---|---|
| [CDC — Housing & Parcelles](Documentation/CDC/V3.CDC_Housing.md) | Plots, achat/location, catégories VIP, inactivité |
| [CDC — QuarryModule](Documentation/CDC/V3.CDC_QuarryModule.md) | Système complet de quarries — production, durabilité, réparation, modules |
| [CDC — Bas-Fonds & Marché Noir](Documentation/CDC/V3.CDC_BasFonds.md) | Marché noir, Receleur, Casino — accès Infâmes uniquement |

### V5 — Corruption & Faille

| Module | Description |
|---|---|
| [CDC — Recherche de Faction](Documentation/CDC/V5.CDC_Recherche_Faction.md) | Recherche, boutique, artefacts — réservé Nations |

---

## 🌍 Lore & Univers

| Document | Description |
|---|---|
| [Lore & Arc Narratif](Documentation/Lore/Lore.md) | Histoire du multivers, arc V1→V7, types de portails |
| [Groupes, Organisations & Nations](Documentation/Groupes_Organisations_Nations.md) | Hiérarchie des entités, commerce inter-entités, caisses |
| [Perspectives du Joueur](Documentation/Perspectives_Joueur.md) | Progression solo → groupe → organisation → nation |

---

## 👥 Équipe

| Document | Description |
|---|---|
| [Structure de l'Équipe](Documentation/Equipe/Equipe.md) | Rôles, responsabilités, devs, builders, staff |

---

## 🗄️ Archives & Historique

| Document | Description |
|---|---|
| [Archives Techniques](Documentation/Archives/Archives_Techniques.md) | Mécaniques abandonnées et raisons |
| [Devlog](Documentation/Archives/Devlog.md) | Journal chronologique des décisions de conception |

---

## 📁 Convention

Tous les documents sont en **Markdown (.md)** — convention de nommage `V3.Sujet` ou `Sujet.md` selon le dossier. Un seul fichier par sujet = une seule source de vérité, toujours à jour.

L'unique exception est `V3.Metiers_Reputation_VIP.xlsx`, maintenu activement par Ox en parallèle des CDC.

---

*WayRift — filiale de Any-Way Studio — Public*
