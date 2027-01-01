#!/usr/bin/env python3
"""Rewrites tools/errata-list/wiki-errata.tsv from the wiki's errata tables (Template:Card errata/...).

One line per card with real errata: wiki title, GEMP ids, issuer (D = Decipher, P = Players Committee, DP = both).
About 110 read-only API requests, one at a time. Set WIKI_PAUSE to the seconds between them (default 1).
Then run build_errata_list.py.
"""
import json, os, pathlib, re, subprocess, time

API = 'https://swccg.com/wiki/api.php'
OUT = pathlib.Path(__file__).with_name('wiki-errata.tsv')
# Articles whose infobox has no GEMP id
BY_TITLE = {"D'Qar": '211_19', 'Red 5 (V)': '209_31', "Tatooine: Lars' Moisture Farm": '1_132'}


def api(**params):
    params.update(format='json', formatversion='2')
    args = [a for k, v in params.items() for a in ('--data-urlencode', f'{k}={v}')]
    for _ in range(3):
        time.sleep(float(os.environ.get('WIKI_PAUSE', '1')))
        reply = subprocess.run(['curl', '-s', '-m', '60', '--compressed', '-G', API, *args], capture_output=True, text=True)
        try:
            return json.loads(reply.stdout)
        except ValueError:
            time.sleep(5)
    raise SystemExit('the wiki does not answer')


def contents(titles):
    result = {}
    for i in range(0, len(titles), 50):
        query = api(action='query', prop='revisions', rvprop='content', rvslots='main', titles='|'.join(titles[i:i + 50]))['query']
        asked = {n['to']: n['from'] for n in query.get('normalized', [])}
        for page in query['pages']:
            text = page['revisions'][0]['slots']['main']['content'] if 'revisions' in page else ''
            result[asked.get(page['title'], page['title'])] = text
    return result


def field(text, name):
    match = re.search(r'\|?\s*\b' + name + r'\s*=\s*([^\n|}]*)', text)
    return match[1].strip() if match else ''


templates, more = [], {}
while True:
    reply = api(action='query', list='allpages', apnamespace='10', apprefix='Card errata/', aplimit='500', **more)
    templates += [page['title'] for page in reply['query']['allpages']]
    if 'continue' not in reply:
        break
    more = {'apcontinue': reply['continue']['apcontinue']}

tables = {}
for title, text in contents(templates).items():
    columns = re.findall(r'\{\{Errata col\|(.*?)(?=\|ref=|\}\})', text, re.S)
    if columns:
        tables[title.split('/', 1)[1]] = [(field(c, 'page'), field(c, 'label')) for c in columns]

ends = {page for columns in tables.values() for page in (columns[0][0], columns[-1][0]) if page}
uids = {title: field(text, 'card_uid') for title, text in contents(sorted(ends)).items()}

rows = []
for title, columns in tables.items():
    labels = [label for _, label in columns]
    decipher = any(re.search(r'Decipher Errata|D-E\d', label) for label in labels)
    pc = any(re.search(r'PC Errata|PC-E\d|PC.*\bE\d+ card', label) for label in labels)
    marked = any(re.search(r'\bE card|disc card|^Errata', label) for label in labels)
    if not (decipher or pc or marked):
        continue  # only remasters, reprints or foils: not errata
    ids = {re.sub(r'(o\d?|d)?(_BACK)?$', '', re.sub(r'[*^].*', '', uids.get(page, ''))) for page in (columns[0][0], columns[-1][0])}
    ids = {i for i in ids if re.match(r'^\d+_\d+(ai)?$', i)} or set(filter(None, [BY_TITLE.get(title)]))
    rows.append((title, ','.join(sorted(ids)), ('D' if decipher else '') + ('P' if pc or not decipher else '')))
OUT.write_text(''.join('\t'.join(row) + '\n' for row in sorted(rows)), encoding='utf-8')
print(len(rows), 'cards with errata,', sum(not row[1] for row in rows), 'without a GEMP id')
