#!/usr/bin/env python3
"""Sorts every GEMP card class that talks about "the opponent" by HOW it uses the opponent.

Usage: classify_opponent_cards.py <repo>/src  <out folder>      (only reads the repo)

It is a light source reader, not a Java compiler: comments are dropped, the class is cut into methods, variables that hold
game.getOpponent(...) are followed inside the method, and every use is labelled by the method it is in and the calls that
enclose it. A card gets every label found ("all patterns") and one main label, the one that needs most care.
A class that extends another card inherits the parent's methods it does not replace.
"""
import csv, glob, os, re, sys
from collections import Counter, defaultdict

SRC, OUT = sys.argv[1], sys.argv[2]
CARDS = os.path.join(SRC, 'gemp-swccg-cards/src/main/java/com/gempukku/swccgo/cards')

# Main label = first of these that a card has.
ORDER = ['SIDES', 'GRABBER', 'MOD_BATTLE', 'MOD_PLAYER', 'MOD_COND', 'TRIG_EVENT', 'TURN', 'TRIG_EFFECT', 'BATTLE_NOW',
         'STATE', 'TOP_CHOOSE', 'DEPLOY', 'MESSAGE', 'OTHER', 'FILTER_ONLY', 'TEXT_ONLY']

TURNCALL = re.compile(r'(Opponents?(Turn|Phase)|OpponentsPhase|PhaseForPlayer|PlayersPhase|(Start|End)Of\w*(Turn|Phase)|PlayersTurnCondition|PhaseCondition|TurnCondition)')
BATTLEMOD = re.compile(r'(Battle|Attrition|TotalPower|WeaponDestiny|Destiny|FireWeapon|Defense)', re.I)
INBATTLE = re.compile(r'(isDuringBattle\w*|isInBattle\w*|isDuringAttack\w*|isDuringDuel\w*|isDuringLightsaberCombat|isInDuel\w*|isDuringWeaponFiring\w*|canAddBattleDestinyDraws\w*|canModifyAttrition\w*|isBattleDestinyJustDrawnBy|isWeaponDestinyJustDrawn\w*|isDuringPodrace|battleInitiated\w*|wonBattle\w*|lostBattle\w*|isResolvingBattle\w*|isInitialAttrition\w*|isOncePerBattle|getBattleState|isBattleDestinyDraw\w*|DuelState|LightsaberCombatState)\b')
OPPTURN = re.compile(r'Opponents(Turn|Phase)\s*\(')

def strip(src):
    """Drop comments; blank out string contents that hold brackets, keep text for the game text."""
    out, i, n = [], 0, len(src)
    while i < n:
        c = src[i]
        if src.startswith('//', i):
            i = src.find('\n', i); i = n if i < 0 else i
        elif src.startswith('/*', i):
            j = src.find('*/', i + 2); i = n if j < 0 else j + 2
        elif src.startswith('"""', i):
            j = src.find('"""', i + 3); out.append('"' + re.sub(r'[(){}";]', ' ', src[i+3:j]) + '"'); i = j + 3
        elif c in '"\'':
            j = i + 1
            while j < n and src[j] != c: j += 2 if src[j] == '\\' else 1
            s = src[i+1:j]; out.append('"' + re.sub(r'[(){}";]', ' ', s) + '"' if c == '"' else "' '"); i = j + 1
        else: out.append(c); i += 1
    return ''.join(out)

def close(s, i):
    o = s[i]; e = {'{': '}', '(': ')'}[o]; d = 0
    for j in range(i, len(s)):
        if s[j] == o: d += 1
        elif s[j] == e:
            d -= 1
            if d == 0: return j
    return len(s) - 1

def methods(code):
    m = re.search(r'\bclass\s+\w+[^{]*\{', code)
    if not m: return {}
    i, end, res, start = m.end(), close(code, m.end() - 1), {}, m.end()
    while i < end:
        c = code[i]
        if c == ';': start = i + 1; i += 1
        elif c == '(': i = close(code, i) + 1
        elif c == '{':
            j = close(code, i); sig = re.sub(r'@\w+(\([^)]*\))?', '', code[start:i]).strip()
            k = re.match(r'(?s)(.*?)(\w+)\s*\((.*)\)\s*(throws [\w, ]+)?$', sig)
            if k and '=' not in k.group(1):
                name = k.group(2); key = name
                while key in res: key += '+'
                res[key] = (k.group(1).strip(), k.group(3), code[i+1:j])
            start = i = j + 1
        else: i += 1
    return res

def kind_of(name, ret, params):
    n = name.rstrip('+')
    if 'Modifier' in ret: return 'MODS'
    if 'EffectResult' in params or re.search(r'\bEffect effect\b', params) or 'TriggerAction' in ret or 'Trigger' in n: return 'TRIG'
    if re.search(r'TopLevel|InHandActions|StartingAction|FireWeapon|PlayInterruptAction|EpicEvent', n + ret): return 'TOP'
    if re.search(r'ValidDeployTarget|DeployRequirements|ValidToUse|ValidUtinni|RemainAttached|PlayCardOptions|WhenDeployed|AfterDeployment|canPlayCard', n): return 'DEPLOY'
    return None

GETOPP = re.compile(r'\b(?:\w+(?:\(\))?\.)*getOpponent\s*\(')
def mark(body, params):
    """Replace getOpponent(...) and the variables holding it with OPP. Returns body, and whether it is captured in a variable."""
    out, i = '', 0
    for m in iter(lambda: GETOPP.search(body, i), None):
        e = close(body, m.end() - 1); out += body[i:m.start()] + '\x01OPP\x01'; i = e + 1
    body = out + body[i:]
    names = set(re.findall(r'(?:final\s+)?String\s+(\w+)\s*=\s*\x01OPP\x01\s*;', body))
    names |= set(re.findall(r'\bString\s+(opponent\w*)\b', params))
    # String x = cond ? OPP : y   counts as well
    names |= set(re.findall(r'String\s+(\w+)\s*=[^;]*\x01OPP\x01[^;]*;', body))
    body = re.sub(r'(?:final\s+)?String\s+\w+\s*=\s*\x01OPP\x01\s*;', ';', body)
    for v in names: body = re.sub(r'(?<![\w."])' + v + r'\b(?!\s*\()', '\x01OPP\x01', body)
    return body, bool(names)

def uses(body):
    """For each OPP: the enclosing calls (innermost first), whether it is inside an if(...) test, its place, and the text of
    the if(...) tests around it."""
    stack, lastif = [], ''

    for m in re.finditer(r'\x01OPP\x01|[(){}]', body):
        t = m.group()
        if t == '(':
            k = re.search(r'(new\s+)?([\w.]+)(?:<[^<>]*>)?\s*$', body[max(0, m.start()-120):m.start()])
            stack.append(((('new ' if k.group(1) else '') + k.group(2)) if k else '', '(', m.end()))
        elif t == '{': stack.append((lastif, '{', 0)); lastif = ''
        elif t in ')}':
            if stack:
                top = stack.pop()
                if top[0] == 'if': lastif = body[top[2]:m.start()]
                elif t == '}': lastif = ''
        else:
            calls = []
            for nme, b, _ in reversed(stack):
                if b == '{': break
                if nme: calls.append(nme)
            tests = ' '.join(n for n, b, _ in stack if b == '{')
            own = next((body[p:p+600] for n, b, p in stack if n == 'if' and b == '('), '')
            yield calls, 'if' in calls, m.start(), tests + own

def duel(code): return bool(re.search(r'\b(DuelState|DuelEffect|LightsaberCombatState|increaseTotalDuelDestiny|DUEL_DESTINY|EPIC_DUEL|LIGHTSABER_COMBAT)', code))

def patterns(ms, text):
    pats, notes = set(), set()
    kinds = {n: kind_of(n, r, p) for n, (r, p, b) in ms.items()}
    for _ in range(3):                       # a helper takes the kind of the method that calls it
        for n in ms:
            if kinds[n] is None:
                for q in ms:
                    if kinds[q] and re.search(r'\b' + n.rstrip('+') + r'\s*\(', ms[q][2]): kinds[n] = kinds[q]; break
    for n, (ret, params, raw) in ms.items():
        kind = kinds[n]
        if re.search(r'get(Dark|Light)Player\s*\(', raw): pats.add('SIDES')
        body, captured = mark(raw, params)
        for tm in re.finditer(r'\b(\w*(?:Opponents(?:Turn|Phase))\w*)\s*\(', raw): pats.add('TURN')
        if 'getOpponentsCard' in n or 'Opponents' in n and 'Action' in n: notes.add('opponent acts on this card')
        if '\x01OPP' not in body: continue
        o = '\x01OPP\x01'
        no = r'!\s*\(?\s*GameConditions\.(controls|occupies|hasDeployed)\w*\(\s*game,\s*(self,\s*)?' + o
        cond = r'(Not|Unless)Condition\(\s*new (Occupies|Controls)\w*Condition\(\s*(self,\s*)?' + o
        own = r'(Not|Unless)Condition\(\s*new (Here|OnTable|HasPlayedThisGame)Condition\(self,[^;]{0,60}?(owner\(|your\(|Filters\.battleground,\s*)' + o
        if re.search(no + '|' + cond + '|' + own, body): notes.add('needs NO opponent to do it')
        if re.search(o + r'[^;{&|]{0,140}\)\s*(>=?|<=?|==)\s*[A-Za-z(]', body) and re.search(r'(?<!\w)(playerId|getOwner\(\))', body) and re.search(r'(>=?|<=?|==)[^;{&|]{0,140}' + o + '|' + o + r'[^;{&|]{0,140}(>=?|<=?|==)[^;{&|]{0,140}(playerId|getOwner\(\))', body) or re.search(r'(MoreThan|FewerThan|LessThan)OpponentCondition|\b(\w*(yours?|players?)\w*)\s*(>=?|<=?|==)\s*\w*(opp)\w*|\b\w*opp\w*\s*(>=?|<=?|==)\s*\w*(your|player)\w*', body, re.I): notes.add('compares you with the opponent')
        us = list(uses(body)); alltests = ' '.join(re.findall(r'if\s*\(([^{]*)\{', raw))
        if captured and kind == 'TOP': notes.add('opponent fixed before the choice')
        for calls, test, _, around in us:
            around = around or alltests
            in_battle = bool(INBATTLE.search(around))
            event = bool(re.search(r'TriggerConditions\.\w+\([^)]*\x01OPP', around)) or bool(re.search(r'TriggerConditions\.(isPlayingCard|just\w+|isAbout\w+|\w*Initiated\w*)\(.*Filters\.opponents', around, re.S))
            inner = calls[0] if calls else ''
            joined = ' '.join(calls)
            if kind == 'MODS':
                if re.match(r'new \w*Modifier$', inner): pats.add('MOD_BATTLE' if BATTLEMOD.search(inner) and 'Drain' not in inner else 'MOD_PLAYER')
                elif re.search(r'Condition|Evaluator|Filters\.|Modifier', joined): pats.add('MOD_COND')
                else: pats.add('MOD_COND')
            elif 'sendMessage' in inner or 'setText' in inner or 'setActionMsg' in inner or re.search(r'getCardLink|formatAsString|sendMessage|MultipleChoice', joined) and not re.search(r'new \w+Effect|TriggerConditions', joined): pats.add('MESSAGE')
            elif TURNCALL.search(re.sub(r'\w*AddUntil\w*|NextTurn\w*', '', joined)): pats.add('TURN')
            elif OPPTURN.search(around) and not re.search(r'Your(Turn|Phase)|Either|Each', around) and not (test and not TURNCALL.search(joined)): pats.add('TURN')   # the payer is the turn player
            elif kind == 'TRIG':
                if any(c.startswith('TriggerConditions.') for c in calls):
                    pats.add('TRIG_EVENT')
                elif event: pats.add('TRIG_EVENT')
                elif in_battle: pats.add('BATTLE_NOW')
                elif re.search(r'GameConditions\.(controls|occupies)|Filters\.(controls|occupies)|numCards|getHand', joined): pats.add('STATE')
                else: pats.add('TRIG_EFFECT')
            elif kind == 'DEPLOY': pats.add('DEPLOY')
            else:
                if in_battle: pats.add('BATTLE_NOW')
                elif re.search(r'GameConditions\.(controls|occupies|hasDeployed)\w*|Filters\.(controls|occupies|hasDeployed)\w*|LifeForce|ForceGeneration|TotalPower|TotalAbility|RaceTotal|numCardsInHand', joined): pats.add('STATE')
                elif kind == 'TOP': pats.add('TOP_CHOOSE')
                else: pats.add('OTHER')
    if any(kinds[n] == 'TRIG' and re.search(r'TriggerConditions\.isPlayingCard\w*\s*\([^;{]*(opponent|getOpponent)', b, re.S) and re.search(r'new (Stack\w*(Effect|Card\w*)|\w*StackCard\w*Effect|PutCardBeingPlayed\w*)', b) and not re.search('StackDestiny', b) for n, (r, p, b) in ms.items()): pats.add('GRABBER')
    allcode = '\n'.join(b for _, _, b in ms.values())
    if re.search(r'Filters\.(opponents|not\(Filters\.your)\s*\(', allcode): notes.add('opponents filter')
    if duel(allcode): notes.add('duel or lightsaber combat')
    if re.search(r'\b(each|both|either) players?\b', text, re.I): notes.add('text names all players')
    if not pats:
        if 'opponents filter' in notes: pats.add('FILTER_ONLY')
        elif re.search(r'\bopponent', text, re.I): pats.add('TEXT_ONLY')
    return pats, notes

def main():
    titles = {}
    for f in glob.glob(SRC + '/**/Title.java', recursive=True):
        titles.update(re.findall(r'String\s+(\w+)\s*=\s*"((?:[^"\\]|\\.)*)"', open(f, encoding='utf8').read()))
    cls = {}
    for f in sorted(glob.glob(CARDS + '/set*/**/Card*.java', recursive=True)):
        raw = open(f, encoding='utf8').read(); name = os.path.basename(f)[:-5]
        ext = re.search(r'\bclass\s+\w+\s+extends\s+(\w+)', raw)
        jd = re.search(r'\* (?:Title|Name): *(.+)', raw)
        t = re.search(r'super\s*\(\s*Side\.\w+[^;]*?(Title\.(\w+)|"((?:[^"\\]|\\.)*)")', raw, re.S)
        d = re.search(r'setBasePrintingDisplayTitle\("([^"]*)"', raw)
        t = t or re.search(r'super\s*\([^;]*?(Title\.(\w+)|"((?:[^"\\]|\\.)*)")', raw, re.S)
        gts = re.findall(r'set(?:\w*GameText)\(\s*((?:"(?:[^"\\]|\\.)*"\s*\+?\s*)+)', raw)
        text = ' / '.join(''.join(re.findall(r'"((?:[^"\\]|\\.)*)"', g)) for g in gts)
        cls[name] = dict(file=f, ext=ext.group(1) if ext else '', title=(titles.get(t.group(2), t.group(2)) if t and t.group(2) else (t.group(3) if t else jd.group(1).strip() if jd else '')),
                         text=text, ms=methods(strip(raw)), own='getOpponent(' in raw, raw=raw)
    def full(name, seen=()):
        c = cls[name]; p = c['ext']
        if p not in cls or p in seen: return dict(c['ms']), c['title'], c['text'], ''
        ms, ti, te, _ = full(p, seen + (name,)); ms.pop(p, None)
        merged = dict(ms)
        for n, v in c['ms'].items():
            if n in merged and re.search(r'\bsuper\.' + n.rstrip('+') + r'\s*\(', v[2]): merged['parent_' + n] = merged[n]
            merged[n] = v
        return merged, c['title'] or ti, c['text'] or te, p
    rows = []
    for name, c in cls.items():
        ms, title, text, parent = full(name)
        pats, notes = patterns(ms, text)
        if 'Icon.GRABBER' in c['raw'] or parent and 'Icon.GRABBER' in cls[parent]['raw']: pats = (pats - {'TEXT_ONLY', 'FILTER_ONLY'}) | {'GRABBER'}
        if not pats: continue
        s = int(re.match(r'Card(\d+)_', name).group(1))
        group = 'Decipher' if s <= 14 or 101 <= s <= 112 else 'Virtual' if 200 <= s <= 299 else 'Legacy' if s in (301, 601) or s >= 1000 else 'Other'
        main_ = next(p for p in ORDER if p in pats)
        rows.append(dict(id=re.sub(r'^Card(\d+)_0*(\d+)', r'\1_\2', name), title=title.replace('\\"', '"').lstrip('•'), class_name=name, sets=group, type=root(cls, name), pattern=main_,
                         all_patterns=' '.join(p for p in ORDER if p in pats), notes='; '.join(sorted(notes)),
                         direct='yes' if c['own'] else 'no', inherited_from=parent, text=text, file=os.path.relpath(c['file'], SRC)))
    for r in rows: verdict(r)
    return rows

# What each label means for the work (see the study). 'card' = the card's own code has to be looked at.
CHANGE = {'MOD_BATTLE': '1 lasting', 'MOD_PLAYER': '1 lasting', 'MOD_COND': '1 lasting', 'TRIG_EVENT': '1 trigger', 'STATE': '1 offer or check',
          'TOP_CHOOSE': '1 offer or check', 'TRIG_EFFECT': '2 who pays', 'SIDES': '4 two sides'}
SAYS_EACH = {'TOP_CHOOSE', 'TRIG_EFFECT', 'TRIG_EVENT', 'STATE', 'TURN'}
COMPARES = {'1103_42', '1103_15', '1104_39', '1200_4', '1210_68_BACK', '1210_175', '1220_39', '201_39_BACK', '219_48_BACK', '226_12_BACK',
            '301_4_BACK', '301_2_BACK'}                            # read by hand from the 'compares' notes
def verdict(r):
    pats, notes = r['all_patterns'].split(), r['notes']
    need = {CHANGE[p] for p in pats if p in CHANGE}
    # An offer that asks for the opponent only while it is carried out already works under design rule 2.
    if 'STATE' not in pats and 'opponent fixed before the choice' not in notes: need.discard('1 offer or check')
    card = []
    if 'SIDES' in pats and 'duel' not in notes: card.append('names the Dark or Light player')
    if 'needs NO' in notes: card.append('tests that NO opponent does something')
    if re.search(r'\beach players?\b', r['text'], re.I) and r['pattern'] in SAYS_EACH: card.append('text says each player')
    if r['id'] in COMPARES: card.append('compares you with the opponent')
    r['needs_work'] = 'yes' if need or card else 'no'
    r['central_change'] = ' + '.join(sorted(need))
    r['card_check'] = '; '.join(card)
    r['teams_filter'] = 'yes' if 'opponents filter' in notes or 'TURN' in pats or 'opponent acts' in notes else 'no'

def root(cls, n):
    while n in cls: n = cls[n]['ext']
    return re.sub('^Abstract', '', n)

if __name__ == '__main__':
    rows = main()
    cols = ['id', 'title', 'sets', 'pattern', 'needs_work', 'central_change', 'card_check', 'teams_filter', 'all_patterns', 'direct', 'inherited_from', 'type', 'notes', 'file']
    natural = lambda r: [int(x) if x.isdigit() else x for x in re.split(r'(\d+)', r['id'])]
    with open(os.path.join(OUT, 'cards.csv'), 'w', newline='', encoding='utf8') as f:
        w = csv.DictWriter(f, cols, extrasaction='ignore'); w.writeheader(); w.writerows(sorted(rows, key=lambda r: str(natural(r)[1]).zfill(5) + r['id'].split('_', 1)[1].zfill(12)))
    t = defaultdict(Counter)
    for r in rows: t[r['pattern']][r['sets']] += 1; t[r['pattern']]['direct'] += r['direct'] == 'yes'; t[r['pattern']]['work'] += r['needs_work'] == 'yes'
    print(len(rows), 'classes')
    for p in ORDER: print(p, dict(t[p]))
