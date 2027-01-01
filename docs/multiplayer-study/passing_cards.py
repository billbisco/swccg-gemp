#!/usr/bin/env python3
"""Sorts what a player may do on other players' turns, card by card, for docs/passing.md: passing-cards.csv.

Usage: passing_cards.py <repo>      (writes <repo>/docs/multiplayer-study/passing-cards.csv)

A source reader, not a compiler: it takes every place where a card builds an optional action, with the "if" conditions
around it, and sorts it by the names of the GameConditions and TriggerConditions in them. Options for the player's own
turn only are left out. "decks" counts the test decks (library and Worlds 2026) that hold the card.
"""
import csv, glob, json, os, re, sys
from collections import Counter, defaultdict

REPO = sys.argv[1]
SRC, DOCS = os.path.join(REPO, 'src'), os.path.join(REPO, 'docs/multiplayer-study')

# The source reader of classify_opponent_cards.py
src=open(os.path.join(DOCS, 'classify_opponent_cards.py')).read()
ns = {}
_argv, sys.argv = sys.argv, ['x', SRC, DOCS]
exec(compile(src[:src.index('GETOPP')],'c','exec'),ns)
sys.argv = _argv
strip,_,methods=ns['strip'],None,ns['methods']; CARDS=ns['CARDS']
R={}
for f in sorted(glob.glob(CARDS+'/set*/**/Card*.java',recursive=True)):
    n=os.path.basename(f)[:-5]; raw=open(f,encoding='utf8').read(); c=strip(raw)
    par=re.search(r'class\s+\w+\s+extends\s+(\w+)',c); m=methods(c)
    R[n]=dict(file=f,parent=par and par[1],m={k:v[2] for k,v in m.items()},text=' '.join(re.findall(r'"((?:[^"\\]|\\.)*)"',' '.join(re.findall(r'set\w*GameText\((.*?)\);',raw,re.S)))),sup=(re.search(r'super\((.*)\);',raw) or [0,''])[1])

B=os.path.join(SRC, 'gemp-swccg-server/src/test/resources/bench/')
dk=Counter(); nd=0
for f in ('library-decks.json','worlds-2026-decks.json'):
    for s,ds in json.load(open(B+f)).items():
        for d in ds.values():
            nd+=1
            for c in set(d['cards']+d.get('outside',[])): dk[c]+=1
def cid(n): 
    m=re.match(r'Card(\d+)_0*(\d+)(.*)',n); return f'{m[1]}_{m[2]}{m[3]}'
def close(s,i):
    o=s[i]; e={'{':'}','(':')'}[o]; d=0
    for j in range(i,len(s)):
        if s[j]==o: d+=1
        elif s[j]==e:
            d-=1
            if d==0: return j
    return len(s)-1
def ifs(b):
    out=[]
    for m in re.finditer(r'\bif\s*\(',b):
        p=m.end()-1; q=close(b,p); k=q+1
        while k<len(b) and b[k].isspace(): k+=1
        if k<len(b) and b[k]=='{': out.append((k,close(b,k),b[p+1:q]))
        else: out.append((k,b.find(';',k),b[p+1:q]))
    return out
ACT=re.compile(r'\b(?:new\s+(?:TopLevelGameTextAction|PlayInterruptAction|OptionalGameTextTriggerAction|FireWeaponAction\w*|TopLevelEpicEvent\w*)\s*\(|getPlayCardAction\s*\(|CancelCardActionBuilder\.build\w+\s*\(|buildCancel\w*\s*\(|new\s+\w*(?:React)\w*Action\s*\()')
def par(n):
    p=R[n]['parent']; return p if p in R else None
def mets(n):
    m={}; p=par(n)
    if p: m.update(mets(p))
    m.update(R[n]['m']); return m
def attr(n,k):
    x=R[n][k]; p=par(n); return x or (attr(p,k) if p else '')
def base(n):
    p=par(n); return base(p) if p else R[n]['parent']
SEL=re.compile(r'TopLevel|Optional|InHand|Stacked')
opts=[]
for n in R:
    if n.endswith('_BACK') is None: continue
    for k,b in mets(n).items():
        if not SEL.search(k) or 'Required' in k: continue
        I=ifs(b); last=0
        for m in ACT.finditer(b):
            conds=' && '.join(c for a,e,c in I if a<=m.start()<=e)
            for v in set(re.findall(r'\b([a-z]\w+)\b(?!\s*\()',conds)):
                d=re.search(r'\b'+v+r'\s*=\s*([^;]{5,400});',b[:m.start()])
                if d: conds+=' ## '+v+'='+d[1]
            tail=b[m.start():m.start()+1800]; nx=ACT.search(tail,5); tail=tail[:nx.start()] if nx else tail
            t=re.search(r'setText\(("(?:[^"\\]|\\.)*"|[^;]*)\)',tail)
            opts.append(dict(n=n,id=cid(n),meth=k.rstrip('+'),conds=re.sub(r'\s+',' ',conds),text=t[1].strip('"') if t else '',tail=re.sub(r'\s+',' ',tail)))

con=dict(re.findall(r'String\s+(\w+)\s*=\s*"((?:[^"\\]|\\.)*)"',open(glob.glob(SRC+'/**/Title.java',recursive=True)[0]).read()))
CT={}
for r in csv.DictReader(open(os.path.join(DOCS, 'cards.csv'))): CT[r['id']]=r
def title(n):
    s=attr(n,'sup'); m=re.search(r'Title\.(\w+)|"((?:[^"\\]|\\.)*)"',s)
    t=(con.get(m[1],m[1].replace('_',' ')) if m[1] else m[2]) if m else CT.get(cid(n),{}).get('title','')
    return t
OWN=re.compile(r'\bis\w*(?:Your|DuringYour)\w*(?:Turn|Phase)\w*|isYourTurn')
WIN=re.compile(r'\bis\w*(Opponents|Each|EitherPlayers|Any)\w*(Turn|Phase)\w*|Opponents(Turn|Phase)')
STEND=re.compile(r'TriggerConditions\.is(Start|End)Of(\w+)')
TRG=re.compile(r'TriggerConditions\.(\w+)\(([^&|]*)')
MINE=re.compile(r'your\(self\)|your\(playerId|playerId|\bself\s*\)|sameCardId\(self|hasAttached\(self|self,\s*self|\(self\)')
MYBATTLE=re.compile(r'isInBattle|WithParticipant\w*\(game, (?:self, )?(?:Filters\.)?(?:and\()?(?:Filters\.)?your|canAddBattleDestiny|BattleLostBy\(game, playerId|BattleWonBy\(game, playerId|AttritionRemaining\(game, playerId|DamageRemaining\(game, playerId')
GAIN=re.compile(r'ActivateForceEffect|RetrieveForceEffect|RetrieveCard|DrawCard|TakeCards?IntoHand|TakeOneCard|StealCard|PlaceCardInHand|TakeDestinyCard')
def AUTO(o):
    b=' '.join(v for k,v in mets(o['n']).items() if 'Required' in k)
    return bool(re.search(r'isEndOf\w*Phase',b)) and ('Make' in o['text'] or 'ose' in o['text'])
def classify(o):
    c=o['conds']; t=o['tail']; m=o['meth']; top='TopLevel' in m or 'InHand' in m or 'Stacked' in m and 'Trigger' not in m
    if o['meth'].startswith('getOpponentsCard'): 
        pass
    if OWN.search(c.split(' ## ')[0]) and not WIN.search(c) and 'Opponents' not in c and '||' not in c: return ('own turn','','')
    head=c.split(' ## ')[0]
    if top:
        if WIN.search(head):
            if 'ActivateForceEffect' in t: return ('standing','ONCE_A_ROUND','Force in an opponent\'s turn, nearly always wanted; asked once a round, not in each turn')
            if AUTO(o): return ('standing','','passing loses nothing: it happens by itself when the phase ends')
            if re.search('EitherPlayers|EachTurn',head) and 'Opponents' not in head: return ('standing','','can be done in your own turn as well')
            return ('standing','MOMENT','only in this turn or phase of an opponent; a pass loses it')
        if 'isDuringBattle' in head or 'isInBattle' in head or 'BattleDestiny' in head or 'isDuringWeapon' in head or 'isDuringDuel' in head or 'isDuringAttack' in head: return ('about me' if MYBATTLE.search(c) else 'depends','','battle')
        if 'canTargetToCancel' in head: return ('standing','NEW','offered only while the card it cancels is on table')
        return ('standing','','')
    s=STEND.search(head)
    if s:
        if s[2].startswith('Your'): return ('own turn','','')
        if 'ActivateForceEffect' in t: return ('standing','ONCE_A_ROUND','Force in an opponent\'s turn')
        if 'uspend a Political' in o['text']: return ('standing','','the same thing can be done at any other time of the turn')
        return ('standing','MOMENT',f'only at the {s[1].lower()} of a turn or phase; a pass loses it')
    if 'justRetrievedForceUsingCard' in head: return ('about others','PROFIT','weakens every later retrieval of that opponent; seldom offered')
    if 'canBeGrabbed' in head: return ('depends','GRABBER','offered for every Interrupt anybody plays until it is used; ask only when that Interrupt is about you')
    if re.search(r'isAboutToPlaceRandomCardsFromOpponentsHand|isAboutToLookAtOpponentsHand',head): return ('about me','ABOUT_ME','it is about your hand; the chosen opponent shows that, a target does not')
    if 'LeavesTable' in m or 'DrawnAsDestiny' in m or 'LostFromLifeForce' in m: return ('about me','','own card')
    tr=TRG.findall(head)
    if not tr: return ('depends','','no event found in the source')
    if MYBATTLE.search(c): return ('about me','','')
    names=[x[0] for x in tr]; a=' '.join(x[1] for x in tr)
    if 'Destiny' in names[0] and 'playerId' in a: return ('about me','','')
    if 'isPlayingCardTargeting' in names[0] and MINE.search(a): return ('about me','','')
    prof=GAIN.search(t)
    if names[0] in('isPlayingCard','isReact','isMovingAsReact','isPlayingCardTargeting'): 
        return ('depends','PROFIT' if prof and 'ancel' not in o['text'] else '','')
    if 'opponent' in a and not re.search(r'your\(',a):
        if names[0].startswith('justDeployed') or names[0].startswith('moved') : return ('depends','PROFIT' if prof else 'NEAR_ME','an opponent deploys or moves; it matters where you have cards, and no target shows that')
        if prof: return ('about others','PROFIT','you gain something from what an opponent does, whoever it is against')
        return ('depends','','')
    if MINE.search(a): return ('about me','','')
    if prof: return ('depends','PROFIT','you gain something from this event, whoever it is about')
    return ('depends','','')

OUT=os.path.join(DOCS, 'passing-cards.csv')
HN={'PROFIT':'GAIN'}
# Looked through by eye: the event is the player's own, though the names in the code do not show it
OWN_EVENT={'200_22','200_146','1112_16','1109_4','1230_100','1115_5','1210_87','1115_17','1210_118','1283_22','1262_20','216_11o_BACK','7_141','7_142','7_143','12_19'}
OFTEN={'208_47','1230_52','1116_68'}
WR={'ONCE_A_ROUND','MOMENT','GAIN','NEAR_ME','NEW','EVERYBODY'}
rows=[]; seen=set(); own=Counter()
WHERE=lambda m:'top level' if 'TopLevel' in m or 'InHand' in m or 'Primary' in m or 'Stacked' in m and 'Trigger' not in m else 'before' if 'Before' in m else 'after'
def typ(n):
    b=(base(n) or '').replace('Abstract',''); return re.sub(r'(?<=[a-z])(?=[A-Z])',' ',b)
def clean(t):
    t=re.sub(r'"\s*\+[^"]*(\+\s*"|$)','...',t); return re.sub(r'\s+',' ',t.replace('\\"','"')).strip()
def words(e, defs):
    """A filter of the code in plain words."""
    v = re.fullmatch(r'\w+', e.strip()); d = v and re.search(r' ## ' + v[0] + r'=(.*?)(?= ## |$)', defs)
    e = d[1] if d else e
    e = e.replace('Filters.', '').replace('Title.', '')
    e = re.sub(r'titleContains\("([^"]+)"\)', r"a card with '\1' in title", e); e = re.sub(r'title\("?([^")]+)"?\)', r'\1', e)
    e = re.sub(r'\b(and|or|opponents|your|game|self|playerId)\b', '', e); e = re.sub(r'[()"]', ' ', e).replace('_', ' ')
    return re.sub(r'\s+', ' ', ' / '.join(x.strip() for x in e.split(',') if x.strip()))
def text(o):
    t=clean(o['text'])
    if t: return t
    head,_,defs=o['conds'].partition(' ## '); defs=' ## '+defs
    m=re.search(r'canTargetToCancel\(game, self, (.*?)\)(?: &&| \|\||$)',head) or re.search(r'isPlayingCard\(game, effect, (.*?)\)(?: &&| \|\||$)',head)
    return 'Cancel '+words(m[1],defs) if m else 'Cancel a card' if 'ancel' in o['tail'][:200] else '(see the code)'
for o in opts:
    k=classify(o)
    if k[0]=='own turn': own[o['id']]+=1; continue
    if k[1]=='PROFIT' and cid(o['n']) in OWN_EVENT: k=('about me','','your own card or your own doing')
    if k[1]=='PROFIT' and cid(o['n']) in OFTEN: k=('about others','','comes too often to ask: every destiny or hit of others')
    kind,h,why=k; h=HN.get(h,h); head=o['conds'].split(' ## ')[0]
    if kind=='depends' and re.search(r'Retriev|LookedAt|RemoveJustLost|forceActivated|onvert',head) and not h: kind,why='about others','an opponent does something with their own cards'
    if not why and kind=='depends': why='seen from the chosen opponent, the target, the battle or the drain'
    row=(o['id'],title(o['n']),typ(o['n']),dk[o['id']],WHERE(o['meth']),text(o),kind,{'standing':'passed','about me':'asked','about others':'passed','depends':'asked if about you'}[kind],'yes' if h in WR else 'no',h,why)
    key=row[:3]+row[4:7]+row[9:10]
    if key in seen: continue
    seen.add(key); rows.append(row)
have={o['n'] for o in opts}
for n in R:
    if n in have: continue
    ks=[k for k in mets(n) if SEL.search(k) and 'Required' not in k and re.search('ction|rigger',k)]
    if not ks or base(n) and re.search('Site|System|Sector|Location',base(n)): continue
    rows.append((cid(n),title(n),typ(n),dk[cid(n)],WHERE(ks[0]),'(not read)','depends','asked if about you','no','','the option is built by a helper; not sorted by the script'))
for n in R:
    t=attr(n,'text'); b=base(n) or ''
    if 'Interrupt' in b and re.search(r'[Ee]ach player (?!may|draws|has)|[Ff]or remainder of turn, opponent (may not|must)',t):
        rows.append((cid(n),title(n),typ(n),dk[cid(n)],'being played','(an opponent plays it)','about me','passed','yes','EVERYBODY','works on every opponent or every player; no target and no chosen opponent shows that'))
key=lambda r:(-r[3],[int(x) for x in re.findall(r'\d+',r[0])],r[0])
rows.sort(key=lambda r:key(r))
with open(OUT,'w',newline='') as f:
    w=csv.writer(f,lineterminator='\n'); w.writerow(['id','title','type','decks','when','option','kind','simple_rule','goes_wrong','hint','why']); w.writerows(rows)
print(len(rows),len({r[0] for r in rows}),Counter(r[6] for r in rows),Counter(r[9] for r in rows), len(own))
