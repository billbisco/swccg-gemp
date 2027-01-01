#!/usr/bin/env python3
"""Writes src/gemp-swccg-cards/src/main/resources/errata.txt for the deck builder's Errata filter.

GEMP finds errata by itself for a card whose older text is a card too (2_45o, 2261_33; ErrataCards.java). This list
adds the errata it can't know that way, from:
  1. wiki-errata.tsv: the wiki's errata tables (Template:Card errata/...); fetch_wiki_errata.py rewrites it;
  2. card_labels.json: the errata mark (E, E1, E2 ...) printed on the Players Committee's card image.
Run from the repo root after either changed. Issuer: D = Decipher, P = Players Committee, DP = both.
"""
import collections, json, pathlib, re

ROOT = pathlib.Path(__file__).resolve().parents[2]
RES = ROOT / 'src/gemp-swccg-cards/src/main/resources'

aliases = dict(line.strip().split(',')[:2] for line in open(RES / 'blueprintMapping.txt', encoding='utf-8')
               if line.strip() and not line.startswith('#'))
issuers = collections.defaultdict(set)


def add(card_id, issuer):
    m = re.match(r'^(\d+)_(\d+)(ai)?', card_id)
    card_set, number, ai = int(m[1]), int(m[2]), m[3] or ''
    if 2200 <= card_set <= 2292:  # an older Legacy text: its current card (LegacyVersion)
        card_set, number = card_set - 1000, number % 1000
    current = f'{card_set}_{number}{ai}'
    issuers[aliases.get(current, current)].update(issuer)


missing = []
for line in open(ROOT / 'tools/errata-list/wiki-errata.tsv', encoding='utf-8'):
    title, ids, issuer = line.rstrip('\n').split('\t')
    if not ids:
        missing.append(title)
    for card_id in filter(None, ids.split(',')):
        add(card_id, issuer)

for card_id, label in json.load(open(RES / 'card_labels.json', encoding='utf-8'))['cards'].items():
    mark = label.get('errata_mark')
    if mark and re.match(r'^\d+_\d+', card_id):
        add(card_id, 'D' if mark.startswith('D-') else 'P')


def order(card_id):
    return [int(n) for n in re.findall(r'\d+', card_id)], card_id


with open(RES / 'errata.txt', 'w', encoding='utf-8', newline='\n') as out:
    out.write('# Cards with errata, for the deck builder\'s Errata filter. Written by tools/errata-list/build_errata_list.py.\n'
              '# <current card id>,<issuer>: D = Decipher, P = Players Committee, DP = both\n')
    for card_id in sorted(issuers, key=order):
        out.write(f"{card_id},{''.join(sorted(issuers[card_id]))}\n")
print(len(issuers), 'cards', collections.Counter(''.join(sorted(v)) for v in issuers.values()))
print('on the wiki without a GEMP id (found through the mark when GEMP has the card):', missing)
