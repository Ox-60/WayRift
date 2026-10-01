# Roadmap V1 — Juillet 2025

> Inventaire historique de préparation, non liste d'installation validée. Les noms et versions ci-dessous nécessitent un contrôle de compatibilité ; les décisions actuelles (un plugin modulaire, toutes les interfaces Ultimate UI) priment. Voir [répartition actuelle](Roadmap_Complete.md) et [CDC V1](../CDC/V1.md).

## Dépendances historiques — compatibilité à revalider

| Plugin | Rôle | Priorité |
|---|---|---|
| Vulcan 2.9.7.23 | AntiCheat secondaire | 🔴 Critique |
| CustomNameplates 3.0.39 | Nameplates RP ; indicateur Infâme différé avec Réputation. | 🔴 Critique |
| OxyTowns 1.1.0 | Claims — 1 seul type | 🔴 Critique |
| ProAntiTab 2.3.4 | Masque joueurs dans le Tab | 🟠 Haute |
| LibsDisguises 11.0.18 | Déguisements GM | 🟠 Haute |
| AdvancedBanX 3.1.0 | Warns, mutes, bans | 🔴 Critique |
| AntiXray 3.0 | Masquage blocs côté client | 🔴 Critique |
| AxInventoryRestore 3.13.0 | Restauration inventaire staff (urgences) | 🟡 Moyenne |
| Axiom 5.4.2 | Éditeur monde Architectes | 🟠 Haute |
| AxMines 1.7.0 | Zones farm régénérables monde minier | 🟠 Haute |
| BetonQuest | Scripts événements, dialogues PNJ | 🟠 Haute |
| Citizens 2.0.42 | PNJ interactifs | 🟠 Haute |
| CoreProtect-CE 23.2 | Anti-grief, logs, rollback | 🔴 Critique |
| EssentialsX 2.22.1 + Chat/Discord/Link | Commandes staff + chat + Discord | 🔴 Critique |
| FastAsyncWorldEdit 2.15.3 | Terraforming admin | 🟠 Haute |
| Grimac 2.3.74 | AntiCheat principal | 🔴 Critique |
| ItemsAdder 4.0.17 | Items custom | 🟠 Haute |
| LuckPerms 5.5.55 | Rangs et permissions — central à tout | 🔴 Critique |
| Multiverse-Core 5.7.0 | Mondes + portails Nether | 🔴 Critique |
| PlaceholderAPI 2.12.2 | Variables dynamiques | 🔴 Critique |
| PlasmoVoice | Proximity voice | 🔴 Critique |
| ProtocolLib | Packets réseau / GUI | 🔴 Critique |
| SkinsRestorer | Skins custom | 🟠 Haute |
| TAB 6.0.3 | Nametags, tablist, prénoms RP | 🟠 Haute |
| Tebex 2.4.2 | Boutique en ligne | 🟠 Haute |
| Vault | API économique | 🔴 Critique |
| WorldGuard 7.0.17 | Zones protégées | 🔴 Critique |

---

## Plugins à valider pour V1

| Plugin | Besoin | Statut |
|---|---|---|
| ReviveMe | Down state, revive collègue, hôpital, effet visuel | ⏳ À confirmer |
| SaberFactions ou ImprovedFactions | Base groupes/factions, hiérarchie, diplomatie | ⏳ À confirmer |
| ReputationPlugin | **Différé : noyau V2 / extensions V3**, non requis pour V1 ; consultation des logs de modération V1 à assurer séparément | ↗ V2/V3 |
| AuctionHouse | **Hors V1 : HDV V2 au plus tôt**, version exacte et choix final versus Steam-like custom ouverts | ↗ V2 minimum |
| ChestProtect | Protection coffres individuelle (max 2/joueur) | ⏳ À confirmer |

---

## Ce qui est custom obligatoire

| Élément | Pourquoi | Complexité |
|---|---|---|
| Identité RP (nom unique) | Levenshtein, serment, combinaison prénom+nom unique | Moyenne |
| Wipe joueur | Orchestration des pertes, exceptions de compte, journaux et connecteurs selon PlayerModule | À chiffrer avec tests de reprise |
| Regen monde joueur hors claim | FAWE + API OxyTowns pour chunks libres vs claimés | Légère |
| Hooks FactionModule | Groupes/Organisations, banque/coffre unique, fiscalité et journaux ; aucun KOTH Nation avant V6 | Légère |
| Données fiscales pour réputation ultérieure | Impôts/taxes V1 avec journaux exploitables par noyau V2 ; votes Groupe V3 | À préciser |

## Décisions V1 réconciliées

- Groupe : gratuit en S1, **35 000¢ à partir de S2**.
- Claims : **24 / 36 / 48** maximum pour Groupe / Organisation simple / Organisation avancée ; ancien ratio « 1 claim pour 2 membres » obsolète.
- Réputation : aucune activation du score en V1 ; valeurs historiques **0–1 200**, neutre 500, réutilisables à partir du noyau V2 si validées. Consultation des logs de modération V1.
- KOTH : **Nations uniquement**, donc aucune prise en charge officielle avant V6 ; attribution fonctionnelle précise dans V6 à confirmer.

---

*WayRift — V1 — document historique réconcilié le 21 septembre 2026.*

## Socle V1 ajouté par décision directe

Banque et coffre de faction = **un système unique**, accessible aux seuls autorisés par un coffre physique et une interface collective limitée ; extensions de capacité ultérieures sans version ni prix décidés. Rôles, permissions, commerce général et journaux Groupe/Organisation V1. Taxes/impôts V1 et données pour réputation V2. Succession et prisonnier V1. Aucune Nation officielle par plugin avant V6 et aucun Housing avant V4.
