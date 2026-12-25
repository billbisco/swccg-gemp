#!/usr/bin/env python3
"""Writes src/gemp-swccg-cards/src/main/resources/errata.txt, the cards the deck builder's Errata filter finds.

Run from the repo root after cards or errata were added. A card is listed when any of these says it has errata:
  1. wiki-errata.tsv: the wiki's errata tables (Template:Card errata/...); fetch_wiki_errata.py rewrites it;
  2. card_labels.json: the errata mark (E, E1, E2 ...) printed on the Players Committee's card image;
  3. the classes of older texts: setTextState (2_45o, 2_45d) and setLegacyVersion (2261_33).
Issuer: D = Decipher, P = Players Committee, DP = both.
"""
import collections, json, pathlib, re

ROOT = pathlib.Path(__file__).resolve().parents[2]
RES = ROOT / 'src/gemp-swccg-cards/src/main/resources'
CARDS = ROOT / 'src/gemp-swccg-cards/src/main/java/com/gempukku/swccgo/cards'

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

for path in CARDS.glob('set*/*/Card*.java'):
    if '_BACK' in path.name:
        continue  # the front has the same record
    text = path.read_text(encoding='utf-8')
    if 'new LegacyVersion(' in text:
        current = re.search(r'new LegacyVersion\(\s*"([^"]+)"', text)
        add(current[1], 'P')
    if 'new TextState(' in text:
        state = text[text.index('new TextState('):]
        dates = re.findall(r'LocalDate\.of\((\d{4})', state[:state.index(';')])
        current = re.search(r'new TextState\(\s*"([^"]+)"', state)[1]
        # Decipher's own changes ended with its last rules documents; the Players Committee's came years later
        if current.startswith('15_'):
            continue  # Reflections Gold: the 2001 playtest text and its remaster are two editions, not errata
        if len(dates) > 1:
            add(current, 'D' if int(dates[1]) <= 2004 else 'P')
        if re.search(r'"D-E\d', state[:state.index(';')]):
            add(current, 'D')
        if not issuers.get(aliases.get(current, current)):
            raise SystemExit(f'{path.name}: no issuer: the text state has no date when it was replaced. '
                             f'Add the date, or a line for {current} in wiki-errata.tsv.')


def order(card_id):
    return [int(n) for n in re.findall(r'\d+', card_id)], card_id


with open(RES / 'errata.txt', 'w', encoding='utf-8', newline='\n') as out:
    out.write('# Cards with errata, for the deck builder\'s Errata filter. Written by tools/errata-list/build_errata_list.py.\n'
              '# <current card id>,<issuer>: D = Decipher, P = Players Committee, DP = both\n')
    for card_id in sorted(issuers, key=order):
        out.write(f"{card_id},{''.join(sorted(issuers[card_id]))}\n")
print(len(issuers), 'cards', collections.Counter(''.join(sorted(v)) for v in issuers.values()))
print('on the wiki without a GEMP id (found through 2 and 3 when GEMP has the card):', missing)
