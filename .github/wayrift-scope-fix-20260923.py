#!/usr/bin/env python3
"""Remove executable V1 dependencies on unlaunched reputation/Nation systems."""
from pathlib import Path
import re
c=Path('Documentation/CDC');d=Path('Documentation/Drafts');a=Path('Documentation/Archives/Snapshots')
v1=c/'V1.md';v2=c/'V2.md';v3=c/'V3.md'
s=v1.read_text();assert '## CDC — NationModule' not in s and '## CDC — ReputationModule' not in s
snap=a/'V1_apres_premiere_repartition_2026-09-23.md';assert not snap.exists();snap.write_bytes(v1.read_bytes())
snap2=a/'V2_apres_premiere_repartition_2026-09-23.md';assert not snap2.exists();snap2.write_bytes(v2.read_bytes())

def cut(start,end):
    global s
    assert s.count(start)==1,(start,s.count(start))
    i=s.index(start);j=s.index(end,i+len(start))
    block=s[i:j]
    s=s[:i]+s[j:]
    return block

# Remove reputation rules from V1 crime mechanics, retaining gameplay + event logging.
reputation_block=cut('#### Conditions de malus réputation','#### Vol de coffre — Mécanique item-based')
assert 'Malus de réputation :' in s
s,n=re.subn(r'\nMalus de réputation :\n.*?(?=\n```)', '', s,count=1,flags=re.S)
assert n==1
s,n=re.subn(r'(?m)^> Voler plusieurs piles.*\n','',s,count=1)
assert n==1
s=s.replace('- Détecté via CoreProtect → logs et malus automatiques','- Détecté et journalisé via CoreProtect en V1 ; les malus de réputation ne seront appliqués qu’à partir du module Réputation V2/V3.')
for bad in ('- **-3 pts** pour le racketteur si réputation victime > 300, quelle que soit la réputation du racketteur\n','- Si victime <= 300 : aucun malus de réputation\n','   -> -3 pts pour le racketteur si victime > 300 uniquement\n'):
    assert bad in s,bad
    s=s.replace(bad,'')
s=s.replace('> Source de vérité pour les seuils et tests : `Documentation/Specifications/ReputationModule.md`. Décision Ox du 21 septembre 2026 : seule la réputation de la victime détermine le malus.','> La mécanique de vol/racket est V1 ; les scores, seuils et sanctions associés à la réputation sont différés. Conserver les événements horodatés pour l’intégration V2/V3. Les valeurs historiques sont dans la [spécification Réputation](../Specifications/ReputationModule.md).')
s=s.replace('- **ReputationModule** — vol/racket influencent la réputation, seuils liés','- **Réputation V2/V3** — intégration future des événements de vol/racket journalisés dès V1 ; aucun changement de score en V1.')

# Alignment cannot be computed in V1 if personal reputation is not active; keep exact historic formula.
alignment=cut('#### Alignement — Calcul (Étoiles)','### Dissolution')
draft=d/'Alignement_Groupe_historique_a_ventiler.md';assert not draft.exists()
draft.write_text('# Alignement Groupe/Organisation — calcul historique à répartir\n\n> Extrait exact du CDC V1 ; dépend du score individuel de Réputation, dont le noyau démarre en V2 et l’extension en V3. Version d’activation du calcul collectif non explicitement fixée : ne pas imposer en V1.\n\n'+alignment)
s=s.replace('### Puissance & Alignement — Scores collectifs distincts de la réputation individuelle','### Puissance du Groupe et de l’Organisation — V1')
s=s.replace('Une faction (Groupe ou Organisation) possède deux jauges **indépendantes**, qui ne se comparent jamais entre elles :','En V1, une faction possède une jauge **Puissance**. L’ancien Alignement, calculé à partir de la réputation individuelle, est [conservé pour V2/V3 à arbitrer](../Drafts/Alignement_Groupe_historique_a_ventiler.md), sans calcul V1 :')
s=s.replace('- **Alignement** : quel camp la faction incarne (bienveillant ou malveillant). Purement narratif/cosmétique — n’affecte jamais l’accès aux claims.\n','')
s=s.replace('> Cette séparation garantit l’équité : une mafia peut être très puissante et très malveillante sans contradiction. Une faction vertueuse peut être puissante et bienveillante. Les deux jauges progressent indépendamment.','> L’Alignement est une évolution future liée à la réputation ; la Puissance V1 ne dépend pas de la réputation et ne fixe jamais les claims.')
s=s.replace('Affiche Puissance, Alignement (étoiles), claims autorisés/posés','Affiche Puissance et claims autorisés/posés (Alignement différé)')
s=s.replace('— Alignement calculé sur la moyenne de réputation des membres. Si les seuils de réputation (0-1200, paliers) changent, revérifier les tranches d’étoiles ici.','— Alignement futur à arbitrer, dépendant de l’activation de la réputation ; [formule historique](../Drafts/Alignement_Groupe_historique_a_ventiler.md).')

# HDV should not gate players on a score that does not exist at V1.
s=s.replace('- Accès interdit aux joueurs réputation < 200 (exclut Infâme et Suspect)','- Accès par réputation ≥ 200 : **règle historique à activer seulement avec le module Réputation V2/V3** ; aucun filtrage par un score inexistant en V1.')
s=s.replace('joueur (réputation ≥ 200)','joueur (contrôle de réputation différé à V2/V3)')
config='| `market.hdv-min-reputation` | 200 | Int | Réputation minimale pour accéder à l’HDV ; source canonique : Specifications/ReputationModule.md |\n'
assert config in s
s=s.replace(config,'')
# Remove future-only Nation dependencies; full original line content retained in snapshots.
s=''.join(line for line in s.splitlines(keepends=True) if not (line.lstrip().startswith('- **NationModule**') or '— Prix des mondes Nation' in line))
s=s.replace('un événement Organisation (chef+GM) ou une guerre KOTH Nation','un événement Organisation (chef+GM) en V1 ; les guerres KOTH sont exclusives aux Nations officielles à partir de V6')
s=s.replace('validé (événement ou guerre KOTH)','validé (événement d’Organisation V1 ; KOTH Nation seulement à partir de V6)')
s=s.replace('> La Nation ne suit pas ce système de dissolution — voir V6.md (création officielle des Nations).','')
# V1 moderation must be only logs and consultation, no hidden score.
s=s.replace('### Sanctions — Procédure de médiation','### Sanctions — Procédure de médiation V1, avec logs consultables par la modération')
s=s.replace('### Coffre "Objets Perdus" — Récupération centralisée','### Coffre "Objets Perdus" — Récupération centralisée (distinct de la banque collective)')
v1.write_text(s)

# V2 cannot promise Nation research V5 (Nations official only in V6).
t=v2.read_text()
heading='### Lien avec la Recherche de Nation (V5+)'
assert heading in t
start=t.index(heading);end=t.index('### Points ouverts',start)
research=t[start:end]
future=d/'Metiers_Lien_Recherche_Nation_historique.md';assert not future.exists()
future.write_text('# Métiers et recherche de Nation — idée historique hors V2\n\n> Nation officielle au plus tôt V6 ; version de la Recherche/Boutique à déterminer. Extrait exact avant requalification.\n\n'+research)
t=t[:start]+t[end:]
t=t.replace('Voir V5.md (section Recherche de Faction)','Voir le brouillon de recherche Nation, version non fixée')
v2.write_text(t)

# Fix direct incorrect scoped references within V3 without modifying historical excerpts.
t=v3.read_text()
t=t.replace('Housing & Parcelles (V3)','Housing & Parcelles (V4)')
v3.write_text(t)

# Open questions specifically arising from the verified second pass.
p=d/'Points_Ouverts.md';t=p.read_text()
t+='\n- **SCOPE-OPEN-06 — Alignement :** le calcul Groupe/Organisation utilise la réputation individuelle, absente en V1. Version exacte d’activation V2 ou V3 et conditions d’affichage à préciser ; [calcul source](Alignement_Groupe_historique_a_ventiler.md).\n- **SCOPE-OPEN-07 — HDV :** seuil de réputation 200 historique et restrictions associés ne peuvent devenir actifs qu’avec le module Réputation V2/V3 ; décider de la version d’activation et de la politique V1.\n'
p.write_text(t)
assert '#### Alignement — Calcul (Étoiles)' not in s
assert '#### Conditions de malus réputation' not in s
assert 'Malus de réputation :' not in s
assert '## CDC — NationModule' not in s
assert '## CDC — ReputationModule' not in s
print('SECOND_PASS_READY: reputation-dependent V1 behaviors removed; history retained.')
