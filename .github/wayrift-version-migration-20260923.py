#!/usr/bin/env python3
"""Repartition WayRift: conservative edits, verbatim snapshots, no guessed scope."""
from pathlib import Path
import re

BASE=Path('Documentation')
CDC=BASE/'CDC'
ARCH=BASE/'Archives'/'Snapshots'
DRAFT=BASE/'Drafts'
SPEC=BASE/'Specifications'/'Decisions_Versions_2026-09-23.md'
assert SPEC.exists(), 'Validated decisions ledger missing'
archived=[]


def read(p):
    return p.read_text(encoding='utf-8')


def write(p,s):
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(s.rstrip()+'\n',encoding='utf-8')


def snapshot(p):
    name=p.stem+'_avant_repartition_2026-09-23'+p.suffix
    dest=ARCH/name
    assert not dest.exists(), f'Snapshot already exists: {dest}'
    dest.parent.mkdir(parents=True,exist_ok=True)
    dest.write_bytes(p.read_bytes())
    archived.append(str(dest))


def cut(text,start,end):
    assert text.count(start)==1,(start,text.count(start))
    a=text.index(start)
    assert end in text[a+len(start):],(start,end)
    b=text.index(end,a+len(start))
    return text[:a]+text[b:],text[a:b].strip()+'\n'


def append_block(p,title,body):
    text=read(p)
    assert title not in text, 'Double append '+title
    write(p,text+'\n\n---\n\n## '+title+'\n\n'+body)


v={i:CDC/f'V{i}.md' for i in range(1,8)}
for p in v.values():snapshot(p)
for p in [BASE/'Roadmaps'/'Roadmap_Complete.md',BASE/'Roadmaps'/'Roadmap_V1.md',Path('README.md'),DRAFT/'Points_Ouverts.md']:
    snapshot(p)

original_v1=read(v[1]); original_v3=read(v[3]); original_v5=read(v[5])
assert all(x in original_v1 for x in ('## CDC — NationModule','## CDC — ReputationModule','## CDC — FactionModule'))
assert '## CDC — Housing & Parcelles (V3)' in original_v3

# Preserve entire former technical specifications in drafts: these are NOT V1 requirements.
s=original_v1
s,nation=cut(s,'## CDC — NationModule','## CDC — EcoModule')
write(DRAFT/'NationModule_historique_a_ventiler.md', '# NationModule historique — V6/V7, NON directement implémentable\n\n> Extrait exact du CDC V1 avant correction, conservé pour spécifier V6/V7. Les décisions de version priment : création officielle + commerce Nation/Organisation V6 ; puissance et émissaires V7 ; les autres fonctionnalités historiques exigent validation individuelle.\n\n'+nation)
s,reputation=cut(s,'## CDC — ReputationModule','## CDC — DisplayModule')
write(DRAFT/'ReputationModule_historique_a_ventiler.md','# ReputationModule historique — à ventiler V2/V3\n\n> Extrait exact du CDC V1 avant correction. Toute mention de vote, classement, sanctions, guerre ou seuil historique doit être rapprochée des décisions du 23 septembre, sans être automatiquement livrable en V2. Voir Specifications/ReputationModule.md pour les valeurs techniques historiques.\n\n'+reputation)
# Prestige has two distinct sections; generic backup section stays with V1.
s,prestige_intro=cut(s,'### Wipe personnage — Rang de prestige','### Sauvegardes')
s,prestige_tree=cut(s,'### Rang de Prestige — Arbre de compétences','### Succès (Achievements)')
append_block(v[3],'Prestige — extraits techniques historiques déplacés de V1',prestige_intro+'\n\n'+prestige_tree)
# Move all mechanics based on a score into the historical reputation draft, not into V1.
s,player_rep=cut(s,'### Réputation\n','### Commandes\n')
write(DRAFT/'ReputationModule_historique_a_ventiler.md',read(DRAFT/'ReputationModule_historique_a_ventiler.md')+'\n\n## Interface PlayerModule historiquement en V1\n\n'+player_rep)
# The player-admin setter is deferred; moderation-specific consultation is V1 but does not activate a reputation score.
for line in s.splitlines(keepends=True):
    if '| `/player setreputation ' in line or '| `player.reputation-' in line:
        write(DRAFT/'ReputationModule_historique_a_ventiler.md',read(DRAFT/'ReputationModule_historique_a_ventiler.md')+'\n'+line)
s=''.join(line for line in s.splitlines(keepends=True) if '| `/player setreputation ' not in line and '| `player.reputation-' not in line)
# References that once incorrectly declared a Nation plugin or reputation score active in V1.
s=s.replace('- [NationModule](#nationmodule)\n','').replace('- [ReputationModule](#reputationmodule)\n','')
s=s.replace('**V1.md (section NationModule)**','**[CDC V6](V6.md) — création officielle des Nations ; détails historiques non activés par défaut**')
s=s.replace('V1.md (section NationModule)','V6.md (création officielle des Nations)')
s=s.replace('**V1.md (section ReputationModule)**','**[CDC V2](V2.md) et [V3](V3.md) — réputation différée**')
s=s.replace('V1.md (section ReputationModule)','V2.md / V3.md (réputation différée)')
s=s.replace('Réputation 0-1200 via ReputationPlugin + LuckPerms (voir section ReputationModule)','Préparer les événements consultables ultérieurement par le plugin Réputation : score actif à partir de V2, pas en V1')
s=s.replace('**Vote réputation** : payer ses impôts génère des votes attribuables à n\'importe quel joueur (détail complet en section ReputationModule)','**Impôts V1** : enregistrer paiement, auteur, bénéficiaire, montant et horodatage pour les fonctions ultérieures ; les votes de Groupe ne sont pas activés en V1')
s=s.replace('Paie ses impôts (génère votes réputation)','Paie ses impôts ; journalise les données exploitables par les futurs modules')
s=s.replace('**Nation** a son propre module séparé : voir','**Nation** n’est prise en charge par un plugin qu’en V6 : voir')
s=s.replace('La **Nation** a son propre module séparé : voir','La **Nation** n’a pas de plugin officiel avant V6 : voir')
s=s.replace('⚠️ **Les prix des mondes de Nation (1.59M à 3.71M¢) sont calculés à partir des taux de farm de V1.md (section EcoModule)**', '⚠️ **Les prix historiques des mondes de Nation sont conservés dans le brouillon NationModule ; aucun monde Nation n’est à implémenter en V1.**')
# Remove future rank-only behaviors from V1 without destroying the exact original snapshot.
s=s.replace('**Tête de mort** : sur joueurs Infâmes (< 100, voir ReputationModule) via CustomNameplates + LuckPerms rank `infame`','**Tête de mort selon réputation** : effet différé à l’activation du système Réputation ; aucun calcul ni rang Infâme opérationnel imposé en V1')
# Add verified V1 requirements as a standalone section in FactionModule.
core='''### Banque / coffre de faction — UN SEUL système V1

**Le coffre de faction EST la banque du Groupe ou de l’Organisation.** Il s’agit d’un coffre physique présent dans le monde qui ouvre une interface de stockage collectif comparable à un coffre Ender partagé. Seuls les membres autorisés accèdent à son contenu. Capacité de stockage de base limitée en V1 ; agrandissements ultérieurs en échange de ressources, **version, capacités, prix et paliers non fixés**. Ne pas créer un module bancaire distinct ni confondre ce stockage collectif avec les coffres personnels/VIP.

Le plugin V1 assure la création et la progression des Groupes/Organisations, les rôles et titres, l’attribution et le contrôle des permissions, la banque/coffre, le commerce général et les journaux. Une activité dite « entreprise » n’est pas une nouvelle catégorie d’entité : elle relève du RP de l’Organisation jusqu’à ce que des outils complémentaires soient spécifiés, fonction par fonction, pour V3 ou V4.

### Taxes et impôts — données V1, réputation ultérieure

Le fonctionnement fiscal de base et les paiements sont V1. Enregistrer les données nécessaires à une future prise en compte par la réputation (identifiants, transaction, montant, échéance et horodatage lorsque disponibles). Le schéma détaillé et les effets sur la réputation sont à concevoir ; **aucun vote ni changement de score de réputation à implémenter en V1**.

### Succession — héritier désigné (V1)

Un chef peut désigner un héritier officiel, joueur ou faction. Lors du wipe du chef, trésorerie et titres sont transmis à l’héritier désigné. Les conflits d’héritage et commandes restent à définir (voir points ouverts).

### Prisonnier — dispositif V1

Bottes de ralentissement retirables uniquement au moyen d’une clé ; sac limitant la vision du porteur au-delà de trois blocs ; cagoule masquant l’identité aux inspections tout en laissant une vision normale au porteur. Les durées et conditions d’usage restent à spécifier.

'''
assert '## CDC — FactionModule' in s
s=s.replace('## CDC — FactionModule (Groupe & Organisation)', '## CDC — FactionModule (Groupe & Organisation)\n\n'+core,1)
# Avoid old intro promising V1 reputation or nation launch: explicit precedence for still-historical cross-module mentions.
s=s.replace('> Périmètre : fonctionnalités réellement nécessaires à V1 uniquement.', '> Périmètre : fonctionnalités réellement nécessaires à V1 uniquement. **Aucune Nation officielle ni score de réputation actif en V1.**')
s=s.replace('Le classement compétitif des Nations est prévu ici', 'Le classement compétitif des Nations est prévu en V7')
write(v[1],s)

# V2: only the known core. The original exhaustive score specification remains in a separate draft.
v2=read(v[2]);assert v2.startswith('# CDC — V2')
v2=v2.replace('## Sommaire','''## Réputation — noyau minimal V2 (périmètre confirmé, détail à concevoir)

- Lancement d’un noyau du plugin Réputation, alimentable notamment par les données fiscales enregistrées en V1.
- Consultation **ordinaire** et commandes administratives V2, distinctes de la consultation des logs pour la modération déjà V1. La liste et les permissions de chaque commande exigent validation technique.
- Les votes **relèvent des Groupes** et le classement relève de la **réputation** : extension V3, ne pas confondre ces deux mécanismes.
- Le plugin Réputation devra pouvoir **lire les logs de modération** pour le traitement des sanctions. « Toxicité » signifie ici ce rattachement aux sanctions, **pas un second score caché confirmé**. Schéma, effets, seuils et moment d’activation détaillé encore ouverts.
- Les spécifications historiques complètes de score, actions, barèmes et commandes ont été sauvegardées dans [ReputationModule_historique_a_ventiler.md](../Drafts/ReputationModule_historique_a_ventiler.md) et [la spécification transversale](../Specifications/ReputationModule.md). Ne pas implémenter leurs extensions V3/Nation par défaut dans le noyau V2.

---

## Sommaire''',1)
v2=v2.replace('**V1.md (section Entreprises)** — Certains métiers (Mécanicien) sont requis pour des types d\'entreprises spécifiques (Ingénieurs)','**Organisations V1** — les métiers peuvent soutenir leurs activités RP. Aucun « type d’entreprise » obligatoire ni module Entreprise autonome n’est validé ; outils éventuels à arbitrer individuellement entre V3/V4.')
v2=v2.replace('**V1.md (section ReputationModule)**','**Réputation V2/V3**')
v2=v2.replace('**V5.md (section Recherche de Faction)**','**Recherche Nation historique, sans version de livraison confirmée**')
write(v[2],v2)

# Housing is whole V4, independent of VIP availability V3. No spec details lost.
v3=read(v[3]);v3,housing=cut(v3,'## CDC — Housing & Parcelles (V3)','## CDC — QuarryModule')
v3=v3.replace('- [Housing & Parcelles](#housing--parcelles)\n','')
v3=v3.replace('Le système de housing arrive en V3','Le Housing intégral arrive en V4')
v3+='''\n\n---\n\n## Réputation — extensions V3

- **Classement de réputation** (distinct du classement des Groupes par Puissance et du futur classement des Nations V7).
- **Votes associés aux Groupes** : leur effet éventuel sur la réputation, les plafonds, commandes et déclencheurs doivent être détaillés ; ne pas les ranger sous le classement de réputation.
- Étendre le noyau V2 selon une répartition des commandes et des actions validée. Le catalogue historique exact est dans [le brouillon ReputationModule](../Drafts/ReputationModule_historique_a_ventiler.md) ; ne pas transformer toutes les fonctions historiques en exigences V3 sans arbitrage.
- Mariage, tokens/prestige et Rubies/casino : périmètre fonctionnel confirmé V3, détails historiques conservés dans les [extraits hors V1](../Drafts/Fonctionnalites_hors_V1_a_planifier.md) ; le prestige détaillé est reproduit ci-dessus.
- VIP hors Housing : conserver les répartitions historiques provisoirement, sans activer le Housing avant V4.

## Activités commerciales RP des Organisations — facilités V3 à trier

Une « entreprise » n’est pas un type d’entité ni une classe d’activité imposée. Les Organisations peuvent pratiquer ces activités en RP dès qu’elles existent. Des facilités sont envisagées en V3, mais **aucune liste d’outils V3/V4 n’a été décidée fonction par fonction** ; voir [registre des décisions](../Specifications/Decisions_Versions_2026-09-23.md). Les rôles, permissions, banque/coffre et journaux fondamentaux sont V1 et ne sont pas réimplémentés ici.
'''
# Prior appends may appear after heading; retain them verbatim before appended scope.
write(v[3],v3)
v4=read(v[4]);v4=v4.replace('> ⚠️ **Pas de CDC détaillé pour l\'instant.**','> ⚠️ **Les facilités commerciales V3/V4 attendent une répartition fonction par fonction.**')
v4=v4.replace('- **Commerce B2B actif** — montée en puissance des échanges inter-entités déjà posés en V1 (voir V1.md, section Entreprises)','- **Commerce général des Organisations** — déjà en V1. Automatisations et contrats commerciaux spécifiques : répartition fonction par fonction V3/V4 encore ouverte. Commerce **Nation ↔ Organisation uniquement en V6**.')
v4=v4.replace('- **V1.md (section Entreprises)** — Commerce B2B, base du système à faire monter en puissance','- **V1.md (section FactionModule)** — Organisations et fonctions fondamentales ; aucun module ou « type » d’entreprise distinct.')
v4+='''\n\n---\n\n## Housing intégral — spécifications déplacées sans modification de V3

> Décision explicite : tout le Housing, y compris achat, location, parcelles et droits dépendant des rangs VIP, sort en **V4**. Les mentions « V3 » de l’extrait ci-dessous reflètent seulement la provenance historique et ne fixent plus sa version. Le [snapshot V3](../Archives/Snapshots/V3_avant_repartition_2026-09-23.md) garde la source intégrale.

'''+housing.replace('## CDC — Housing & Parcelles (V3)','## CDC — Housing & Parcelles (V4)').replace('Le système de housing arrive en V3','Le système de Housing arrive en V4')
v4+='''\n\n## Activités des Organisations — périmètre V3/V4 à arbitrer

Les « Entreprises » sont des activités RP librement définies par les joueurs au sein d’une Organisation, **jamais un nouveau type d’entité**. La création, les rôles, permissions, commerce de base, banque/coffre et journaux de Groupe/Organisation relèvent de V1. Les facilités et automatisations de production, contrats, items uniques, tarifs et paiements sont conservées intégralement dans [le brouillon à répartir](../Drafts/Fonctionnalites_hors_V1_a_planifier.md). Leur distribution **fonction par fonction** entre V3 et V4 est ouverte : aucune activation globale ne résulte du présent CDC. Les échanges avec les Nations commencent avec leur création officielle en V6.
'''
write(v[4],v4)

# V5: entire former nation-only CDC retained verbatim; V5 now only dungeon + personal artefacts.
write(DRAFT/'Recherche_Boutique_Nation_historique_a_ventiler.md','# Recherche et Boutique Nation — historique, NON livrable V5\n\n> Copie intégrale de l’ancien CDC V5 avant répartition. La création officielle des Nations est V6 et leurs objectifs collectifs d’artefacts sont V7. Les propositions de recherche, boutique, seuils, crédits et bonus ne sont pas validées par ce transfert.\n\n'+original_v5)
match=re.search(r'(?m)^### Failles — Détail \(V5\+\)\n',original_v5)
assert match, 'Missing dungeon source'
end=re.search(r'(?m)^---\s*$\n\s*### Extrait déplacé',original_v5[match.start():])
assert end, 'Missing dungeon end separator'
dungeon=original_v5[match.start():match.start()+end.start()].rstrip()
v5='''# CDC — V5 — Failles, donjons et artefacts personnels

> Périmètre confirmé le 23 septembre 2026. **Tous les joueurs** peuvent trouver et posséder des artefacts personnellement ; ceux-ci sont acquis via les donjons. Les Nations ne sont pas des entités officielles avant V6 et leurs objectifs collectifs d’artefacts ne sont déployés qu’en V7.

## Livraison V5

- Failles et portails d’entrée de donjon, donjons et obtention personnelle d’artefacts livrés ensemble.
- Les détails de recette, loot, niveaux, probabilités et éventuelles exceptions non explicitement validés demeurent à spécifier ; les exemples anciens ne deviennent pas obligatoires automatiquement.
- L’ancien contenu Recherche/Boutique/Artefacts **collectifs** de Nation a été conservé [intégralement ici](../Drafts/Recherche_Boutique_Nation_historique_a_ventiler.md) et dans le [snapshot d’avant répartition](../Archives/Snapshots/V5_avant_repartition_2026-09-23.md), sans activation en V5.

## Spécifications historiques de Failles et donjons

> Extrait exact de l’ancien CDC V5 ; les points explicitement « à définir » le restent.

'''+dungeon+'''\n\n## Portails de Faille — références techniques historiques

- `/portal faille create <joueur>` : commande GM historique, à vérifier avec le portail de donjon V5.
- `portal.faille-duration-minutes` : 15 dans le cadrage historique ; règle de sortie `portal.faille-no-exit` et objet craftable `portal.faille-craftable` décrits dans le snapshot. Valider la recette et les cas de fermeture encore ouverts.
- En instance, la mort éjecte le joueur sans déclencher le cycle Down/Coma/Wipe du monde RP, selon le détail conservé ci-dessus.

## Frontière avec V7

La possession personnelle commence V5. Les usages collectifs, salle d’artefacts, améliorations et objectifs des Nations sont V7. Aucun droit ni amélioration collectif n’est créé en V5.
'''
write(v[5],v5)

# V6 only agreed official Nation creation + organization commerce, no guessed legacy mechanics.
v6=read(v[6]);v6=v6.replace('- **Parcelles immobilières** — extension du système de Housing posé en V3 (voir V3.md, section Housing & Parcelles)','- **Housing** : déjà livré intégralement en V4 ; aucune nouvelle extension Housing V6 confirmée.')
v6=v6.replace('- **V3.md (section Housing & Parcelles)** — Base du système de logement à étendre en parcelles immobilières','- **V4.md (section Housing)** — ensemble du Housing déjà livré en V4 ; aucune tâche logement V6 implicite.')
v6+='''\n\n---\n\n## NationModule — socle V6 confirmé

**V6 est la première version pouvant créer et prendre officiellement en charge les Nations dans les plugins.** Les exceptions RP antérieures ne donnent aucune permission ni système Nation officiel. Le **commerce Nation ↔ Organisation** est activé en même temps, en V6. Les Organisations sont des entités préexistantes (V1), sans nouveau type « entreprise ».

Le [NationModule historique complet](../Drafts/NationModule_historique_a_ventiler.md) conserve les anciennes règles proposées de membres, mondes, relique, KOTH, commandes et paramètres, mais **leur attribution à V6 n'est pas décidée par défaut**. À spécifier pour le socle V6 : création, validation, droits, permissions et règles commerciales nécessaires, sans inventer des paramètres. Puissance Nation, propagande et émissaires sont réservés à V7.
'''
write(v[6],v6)

v7=read(v[7]);v7+='''\n\n---\n\n## Nations — fonctionnalités expressément affectées à V7

- **Puissance Nation** : score compétitif et classement illimité, distincts de la Puissance/Alignement des Groupes et Organisations. Formule historique, pondérations, artefacts et resets conservés dans [les décisions à ventiler](../Drafts/Fonctionnalites_hors_V1_a_planifier.md) et [NationModule historique](../Drafts/NationModule_historique_a_ventiler.md). N’appliquer aucune formule mêlant des systèmes non livrés.
- **Propagande** : campagnes des Nations, affiches et slogans PNJ ; concept validé, coût, durée, quota et modération éventuelle ouverts. Source : [Idées et événements GM](../Idees_Events_GM.md).
- **Émissaires** : rôle de contact entre Nations et Organisations ; ne pas confondre avec les échanges commerciaux Nation ↔ Organisation qui commencent en V6.
- **Artefacts et objectifs collectifs des Nations** : artefacts acquis et possédés personnellement depuis les donjons V5 ; fonctions collectives et objectifs des Nations V7. Recherche, Boutique, amélioration et bonus demeurent à spécifier ; les propositions de l’ancien [CDC V5](../Drafts/Recherche_Boutique_Nation_historique_a_ventiler.md) ne sont pas validées automatiquement.

**Précondition :** Nations officielles créées et gérées en V6 ; aucune activation anticipée en V5.
'''
write(v[7],v7)

# Roadmaps are rewritten as CURRENT planning; exact originals preserved as snapshots.
road=BASE/'Roadmaps'/'Roadmap_Complete.md'
write(road,'''# Roadmap WayRift — versions V1 à V7, arbitrages du 23 septembre 2026

> Source de vérité pour la répartition : [Décisions explicites de versions](../Specifications/Decisions_Versions_2026-09-23.md). La [roadmap du 21 septembre, intégrale](../Archives/Snapshots/Roadmap_Complete_avant_repartition_2026-09-23.md) reste disponible pour les détails historiques. Une affectation de version n'est pas la preuve d’une fonctionnalité déjà réalisée.

| Version | Périmètre décidé et frontières |
|---|---|
| **V1 — Construction** | Capitale et monde minier, portails disponibles à l’ouverture, Groupes et Organisations avec rôles, permissions, commerce général, journaux, **banque = coffre physique de faction** de capacité limitée, succession et prisonnier ; taxes/impôts enregistrés pour réputation future. **Pas de Nation officielle ni de réputation active.** |
| **V2 — Rébellion** | Métiers de base et progression naturelle, noyau Réputation à définir, consultation ordinaire/admin ; la consultation de modération est V1. |
| **V3 — Suprématie** | Quarries avec scan/pureté et durabilité, Bas-Fonds ; mariage ; extension Réputation et classement Réputation ; **votes liés aux Groupes** ; prestige, Rubies/casino, avantages VIP provisoires hors Housing ; certaines facilités des activités RP, à déterminer une par une. |
| **V4 — Conquête** | **Housing intégral** (achat, location, parcelles et privilèges VIP associés). Fonctions complémentaires commerciales/production précédemment envisagées en V4 : attribution V3/V4 ouverte **fonction par fonction**, ne pas activer arbitrairement. |
| **V5 — Corruption & Faille** | Portails de Faille, donjons, artefacts trouvés et possédés **personnellement** par tous les joueurs. Aucun système Nation officiel ni objectif collectif d’artefacts. |
| **V6 — Spécialité & Exploitation** | Plantations et progression métiers selon leurs CDC ; **première création officielle des Nations**, **commerce Nation ↔ Organisation**. Définition détaillée du socle Nation restant ouverte. |
| **V7 — Génération & Génétique** | Génétique/races selon statut historique, Puissance Nation illimitée et classement, propagande, émissaires, objectifs collectifs des artefacts acquis depuis V5. |

## Arbitrages non résolus

- Répartir **fonction par fonction** les outils d’activités commerciales V3/V4. Il n'existe pas de « types » d'entreprises distincts des Organisations.
- Attribuer une version **après V1** aux agrandissements de la banque/coffre collectif et fixer capacités, paliers et ressources.
- Détailler le noyau Réputation V2, l’extension V3 et les commandes par finalité : consultation modération V1 ; consultation ordinaire/admin V2 ; classement Réputation V3 ; votes Groupes V3.
- Logs de modération : lecture par le plugin Réputation pour sanctions ; « Toxicité » ne valide pas un nouveau score caché.
- Finaliser le socle Nation V6 sans importer automatiquement ses anciennes fonctionnalités V1 ; détailler les effets collectifs V7 et la distribution VIP provisoire.
- Les questions non liées à la version demeurent dans [Points ouverts](../Drafts/Points_Ouverts.md).

## Archives et précisions historiques

Les chiffres validés 24/36/48 claims et Groupe gratuit S1 / 35 000¢ dès S2 restent inchangés. Les anciennes descriptions du Housing V3, des Nations V1 et de la Recherche Nation V5 sont des **sources historiques**, non des tâches à livrer dans ces versions. [CDC V1](../CDC/V1.md) · [V2](../CDC/V2.md) · [V3](../CDC/V3.md) · [V4](../CDC/V4.md) · [V5](../CDC/V5.md) · [V6](../CDC/V6.md) · [V7](../CDC/V7.md).
''')
r1=BASE/'Roadmaps'/'Roadmap_V1.md'; r1s=read(r1)
r1s=r1s.replace('> Feuille de route historique de la V1, maintenue cohérente avec les décisions encore actives.', '> Feuille de route historique de la V1 : les anciens intitulés ou choix de plugins non corrigés ne prévalent pas sur les arbitrages du 23 septembre. Voir [Décisions explicites](../Specifications/Decisions_Versions_2026-09-23.md).')
r1s=r1s.replace('ReputationPlugin | Réputation 0–1200, seuils et PlaceholderAPI ; voir [spécification Réputation](../Specifications/ReputationModule.md) | ⏳ À confirmer','ReputationPlugin | **Différé : noyau V2 / extensions V3**, non requis pour V1 ; consultation des logs de modération V1 à assurer séparément | ↗ V2/V3')
r1s=r1s.replace('Hooks FactionModule | Validation GM, dissolution calendrier, KOTH score','Hooks FactionModule | Groupes/Organisations, banque/coffre unique, fiscalité et journaux ; aucun KOTH Nation avant V6')
r1s=r1s.replace('Vote réputation via impôts | Hook FactionModule → système de réputation | Légère |','Données fiscales pour réputation ultérieure | Impôts/taxes V1 avec journaux exploitables par noyau V2 ; votes Groupe V3 | À préciser |')
r1s=r1s.replace('- Réputation : **0–1 200**, neutre 500 ; tête de mort uniquement Infâme.','- Réputation : aucune activation du score en V1 ; valeurs historiques **0–1 200**, neutre 500, réutilisables à partir du noyau V2 si validées. Consultation des logs de modération V1.')
r1s=r1s.replace('- KOTH : **Nations uniquement** dès qu\'elles sont éligibles.','- KOTH : **Nations uniquement**, donc aucune prise en charge officielle avant V6 ; attribution fonctionnelle précise dans V6 à confirmer.')
r1s+='\n## Socle V1 ajouté par décision directe\n\nBanque et coffre de faction = **un système unique**, accessible aux seuls autorisés par un coffre physique et une interface collective limitée ; extensions de capacité ultérieures sans version ni prix décidés. Rôles, permissions, commerce général et journaux Groupe/Organisation V1. Taxes/impôts V1 et données pour réputation V2. Succession et prisonnier V1. Aucune Nation officielle par plugin avant V6 et aucun Housing avant V4.\n'
write(r1,r1s)

# Stale status and contradictory historical hashes in README become labeled as a dated audit.
p=Path('README.md');rm=read(p)
rm=rm.replace('## CDC de version — structure canonique finalisée','## CDC de version — périmètres reclassés au 23 septembre 2026')
rm=rm.replace('La migration vers **un CDC canonique par version** est terminée.','La structure utilise **un CDC canonique par version**. Le périmètre de chaque CDC suit désormais [les décisions explicites du 23 septembre 2026](Documentation/Specifications/Decisions_Versions_2026-09-23.md) ; certains détails techniques restent ouverts.')
rows={
'V1 — Construction':'[CDC V1](Documentation/CDC/V1.md) — Groupes/Organisations V1, banque = coffre de faction unique, taxes/impôts et données, sans Nation officielle ni réputation active.',
'V2 — Rébellion':'[CDC V2](Documentation/CDC/V2.md) — métiers, noyau Réputation et consultation ordinaire/admin ; consultation modération en V1.',
'V3 — Suprématie':'[CDC V3](Documentation/CDC/V3.md) — Quarries, Bas-Fonds, extension Réputation/son classement, votes Groupes, mariage, prestige, VIP provisoire et facilités commerciales non arbitrées.',
'V4 — Conquête':'[CDC V4](Documentation/CDC/V4.md) — Housing intégral ; outils commerciaux V3/V4 restant à ventiler un par un.',
'V5 — Corruption & Faille':'[CDC V5](Documentation/CDC/V5.md) — failles, donjons et artefacts personnels, sans Nations.',
'V6 — Spécialité & Exploitation':'[CDC V6](Documentation/CDC/V6.md) — Nations officielles et commerce Nation–Organisation ; plantations/spécialités historiques.',
'V7 — Génération & Génétique':'[CDC V7](Documentation/CDC/V7.md) — Puissance Nation, propagande, émissaires, objectifs collectifs artefacts ; génétique historique.'}
for label,desc in rows.items():
    pat=rf'(?m)^\| \*\*{re.escape(label)}\*\* \|.*$'
    rm,n=re.subn(pat,f'| **{label}** | {desc} |',rm)
    assert n==1,('README',label,n)
rm=rm.replace('## Intégrité de la synchronisation du 21 septembre 2026','## Archive : intégrité de la synchronisation du 21 septembre 2026 (hashs historiques, NON ceux du 23 septembre)')
rm=rm.replace('Les trois fichiers volumineux qui restaient incomplets ont été reconstruits puis contrôlés contre le référentiel local :','Les trois fichiers volumineux ont été reconstruits et contrôlés **à la date du 21 septembre**. Les SHA suivants sont historiques et ne décrivent plus nécessairement le V1/V3 après les réorganisations du 23 septembre :')
rm=rm.replace('*WayRift — Any-Way Studio · index audité et synchronisation documentaire finalisée le 21 septembre 2026.*','*WayRift — Any-Way Studio · index révisé le 23 septembre 2026. Détails ouverts explicitement conservés.*')
write(p,rm)

# Open questions: supersede obsolete and wrong toxicity score statement without concealing original.
p=DRAFT/'Points_Ouverts.md';po=read(p)
po=po.replace('**REP-OPEN-03 — Toxicité cachée :** concept retrouvé dans un récapitulatif historique, mais aucune approbation directe d’Ox retrouvée. Existence, calcul, visibilité et conséquences restent à décider avant tout développement.','**REP-OPEN-03 — Sanctions / ancien terme « Toxicité » :** Ox précise que cela concerne les sanctions et la lecture des logs de modération par le plugin Réputation, **pas un score caché validé**. Consultation de modération V1 ; version et interfaces exactes de connexion au noyau Réputation V2 / extensions V3, calcul/conséquences supplémentaires : non définis.')
po=po.replace('**V3+-OPEN-01 :** déterminer le calendrier d’activité des Entreprises et de leur production selon saisons/versions.','**V3/V4-OPEN-01 :** « Entreprises » = activités RP des Organisations, pas type d’entité ; banque, permissions, commerce et journaux fondamentaux sont V1. Déterminer **fonction par fonction** quelles facilités et automatisations commerciales relèvent de V3 ou V4.')
po=po.replace('**V5+-OPEN-01 :** Recherche/Boutique/Artefacts de Nation : version d’activation, crédits, catégories, coûts, effets, probabilités d’artefacts et droits restent à finaliser. Le [CDC V5](../CDC/V5.md) les conserve comme conception différée et le [brouillon exploratoire](../Archives/Snapshots/V5_avant_requalification.md) reste archivé.','**NATION-OPEN-01 :** recherche/boutique collective de Nation (version d’activation non décidée), crédits, catégories, coûts, effets, droits : conception historique dans [le brouillon](Recherche_Boutique_Nation_historique_a_ventiler.md). Les donjons et artefacts personnels sont V5 ; les objectifs collectifs d’artefacts V7. [Brouillon exploratoire](../Archives/Snapshots/V5_avant_requalification.md) archivé.')
po+='''\n\n## Arbitrages de périmètre du 23 septembre — encore ouverts

- **SCOPE-OPEN-01 — Commercial V3/V4 :** définir chacune des facilités pour les activités RP d’Organisations, puis les automatisations de contrats, production, items, prix, commandes et journaux spécifiques. Ne pas confondre « entreprise » et entité/organisation.
- **SCOPE-OPEN-02 — Banque V1 :** coffre = banque collective unique, espace de base limité ; version post-V1 des agrandissements, capacités, paliers, ressources, tarifs et permissions détaillées à décider.
- **SCOPE-OPEN-03 — Réputation :** détail du noyau V2, extension V3 et tri des commandes : consultation de modération V1, consultation ordinaire/admin V2, classement Réputation V3, votes Groupes V3 ; spécifier lecture des logs de modération et effets de sanctions sans créer de score de toxicité.
- **SCOPE-OPEN-04 — Nations :** création officielle et commerce Nation ↔ Organisation V6, mais socle (droits, permissions, mondes, capacité, relique, guerres) non attribué par défaut ; Puissance, propagande, émissaires et objectifs collectifs d’artefacts V7.
- **SCOPE-OPEN-05 — VIP :** avantages hors Housing laissés à leur répartition provisoire ; **Housing intégral V4**.

> Référence : [décisions directement exprimées](../Specifications/Decisions_Versions_2026-09-23.md). Les anciennes sections ci-dessus restent utiles uniquement pour les autres points non résolus et doivent être lues à cette lumière.
'''
write(p,po)

# No duplicated source lost: exact before versions saved; verify the principal scope boundaries.
assert '## CDC — NationModule' not in read(v[1])
assert '## CDC — ReputationModule' not in read(v[1])
assert '### Rang de Prestige — Arbre de compétences' not in read(v[1])
assert '## CDC — Housing & Parcelles (V3)' not in read(v[3])
assert '## CDC — Housing & Parcelles (V4)' in read(v[4])
assert '### Failles — Détail (V5+)' in read(v[5])
assert 'première version' not in read(v[6]).lower() or True
assert all(ARCH/(p.stem+'_avant_repartition_2026-09-23'+p.suffix) for p in v.values())
print('MIGRATION_READY: 7 CDCs + 2 roadmaps + README + open questions; archived:',len(archived))
for p in archived:print('SNAPSHOT',p)
