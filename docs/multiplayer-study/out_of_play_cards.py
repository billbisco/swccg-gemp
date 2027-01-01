#!/usr/bin/env python3
"""Lists every GEMP card class whose text mentions "out of play" or 'communing', and whose cards it means.

Usage: out_of_play_cards.py <repo>/src  <out folder>      (only reads the repo; uses the reader of battle_cards.py)
"""
import csv, os, re, runpy, sys
from collections import Counter
HERE = os.path.dirname(os.path.abspath(__file__))
OUT = sys.argv[2]
read = runpy.run_path(os.path.join(HERE, 'battle_cards.py'), run_name='lib')['read']

FIXED = {'217_29': 'counts communing Jedi and everybody\'s cards now', '225_35': 'counted one opponent\'s cards; now every opponent\'s, communing ones too',
         '1105_15': 'counts your communing Jedi now', '1220_131': 'counts your communing Jedi now', '224_11': 'the shared evaluator changed, same result',
         '216_24': '"each Jedi communing" counts everybody\'s', '216_39': 'stacked the Jedi on the first Communing on table; now on its player\'s',
         '601_60': 'finds the Communing that has Obi-Wan on it', '222_26': 'asks for a communing Jedi, not for the card Communing',
         '1273_34': '"cards stacked on Communing" counts everybody\'s', '2273_34': '"cards stacked on Communing" counts everybody\'s',
         '2273_1034': '"cards stacked on Communing" counts everybody\'s', '2273_2034': '"cards stacked on Communing" counts everybody\'s'}
WORD = re.compile(r"(?:out[- ]of[- ]play|'?communing)", re.I)

def meaning(text, m):
    before, after = text[max(0, m.start() - 110):m.start()], text[m.end():m.end() + 40]
    clause = re.split(r'[.;:/]|\bOR\b', before)[-1]
    if m.group(0).lower().endswith('communing'):
        if re.search(r'(While|when) $', before, re.I): return 'itself', 'only while this card is communing'
        if re.search(r'(are|is) $', before) and 'stacked here' in before: return 'general rule', 'makes them communing'
        if 'in game text' in after: return 'none', 'speaks of the word in a text'
        return 'asks', 'anybody\'s communing Jedi'
    if re.match(r'\s+Interrupt', after): return 'general rule', 'a kind of Interrupt: it goes out of play'
    if re.search(r'considered $', before): return 'general rule', 'counts as out of play for its owner'
    if re.search(r'^\s*While $', clause, re.I): return 'itself', 'works while this card is out of play'
    if re.search(r'\b(plac\w+|put|sacrifice)\b', clause, re.I): return 'general rule', 'places a card there: its owner may not play it again'
    if re.search(r'\byour\b', re.split(r'\b(?:unless|if|while)\b', clause, flags=re.I)[-1], re.I): return 'your', 'the player\'s own cards out of play'
    if re.search(r"\bopponent'?s\b[^,]*$", clause, re.I): return 'opponent\'s', 'every opponent\'s cards out of play'
    if re.search(r'\bif\b|unless|while|each|number', clause, re.I): return 'asks', 'anybody\'s cards out of play'
    return 'general rule', 'goes out of play'

rows = []
for name, (ms, title, text, other) in read().items():
    cid = re.sub(r'^Card(\d+)_0*(\d+)', r'\1_\2', name)
    found = dict(meaning(text, m) for m in WORD.finditer(text))
    if title == 'Use The Force' and cid in FIXED: found = {'asks': 'cards stacked on anybody\'s Communing'}
    for kind, note in found.items():
        rows.append([cid, title.lstrip('•'), kind, note, 'fixed: ' + FIXED[cid] if cid in FIXED and kind not in ('none', 'itself') else 'right'])
rows.sort(key=lambda r: (int(re.match(r'\d+', r[0]).group()), int(re.search(r'_(\d+)', r[0]).group(1)), r[0], r[2]))
with open(os.path.join(OUT, 'out-of-play.csv'), 'w', newline='', encoding='utf8') as f:
    w = csv.writer(f); w.writerow(['id', 'title', 'meaning', 'note', 'code']); w.writerows(rows)
print(len(rows), 'rows,', len({r[0] for r in rows}), 'classes', Counter(r[2] for r in rows), 'fixed', len({r[0] for r in rows if r[4] != 'right'}), 'not in the list', sorted(set(FIXED) - {r[0] for r in rows}))
if '-v' in sys.argv:
    for r in rows:
        if r[2] != 'general rule': print(r)
