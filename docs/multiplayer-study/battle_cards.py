#!/usr/bin/env python3
"""Lists what every GEMP card class does in a battle, for battles with several players on a side.

Usage: battle_cards.py <repo>/src  <out folder>      (only reads the repo)

Uses the source reader of classify_opponent_cards.py. A class gets a pattern when its code (with what it inherits from
another card) calls one of the names below; the text decides only where the engine does the work without such a call.
One row in battle-cards.csv for each class and pattern.
"""
import csv, glob, os, re, runpy, sys
from collections import Counter, defaultdict

SRC, OUT = sys.argv[1], sys.argv[2]
HERE = os.path.dirname(os.path.abspath(__file__))
lib = runpy.run_path(os.path.join(HERE, 'classify_opponent_cards.py'), run_name='lib')
strip, methods = lib['strip'], lib['methods']

# pattern: (names in the code, meaning, central/single, note)
P = {
 'DESTINY_ADD': (r'AddsBattleDestinyModifier|AddBattleDestinyEffect', 'side', 'Adds a draw for the owner\'s side'),
 'DESTINY_IF_UNABLE': (r'DrawsBattleDestinyIfUnable\w*', 'side', 'Best one of the side counts, not the sum; only when the side has no draw'),
 'DESTINY_LIMIT': (r'MayNotDrawMoreThanBattleDestinyModifier|DrawsNoMoreThanBattleDestinyEffect|MayNotDrawBattleDestinyModifier|DrawsNoBattleDestinyEffect|MayNotAddBattleDestinyDrawsModifier|NumberOfBattleDestinyDrawsMayNotBeLimited\w*|didDrawMoreThanBattleDestinies', 'side', 'Limits all draws of the side together'),
 'DESTINY_ABILITY': (r'Ability(MoreThan)?RequiredForBattleDestinyModifier|IncreaseAbilityRequiredForBattleDestinyModifier|(Total)?AbilityForBattleDestinyModifier|ApplyAbilityToDrawBattleDestinyEffect|MayNotApplyAbilityForBattleDestinyModifier|PermanentPilotsMayNotApplyAbility\w*|PassengerAppliesAbility\w*|MayNotUseAbilityTowardDrawingBattleDestiny\w*', 'side', 'Ability of the side is added up, then the strictest rule for the side'),
 'DESTINY_VALUE': (r'EachBattleDestinyModifier|(Cumulative|Reset)?TotalBattleDestiny(Multiplier)?Modifier|DestinyWhenDrawnForBattleDestinyModifier|ModifyTotalBattleDestinyEffect|ResetTotalBattleDestiny\w*|DoubleTotalBattleDestinyEffect|ModifyEachBattleDestinyDraw\w*|UseValueForTotalBattleDestiny\w*|hasGreaterBattleDestinyTotal|getTotalBattleDestiny\w*|MayNot(Modify|Reset|Increase)\w*BattleDestinyModifier|BattleDestinyMayNotBeReducedModifier', 'side', 'The side has one battle destiny total'),
 'DESTINY_DRAWN': (r'isBattleDestinyJustDrawn\w*|isAboutToDrawBattleDestiny|isBattleDestinyDraw\w*|isCheckingCostsToDrawBattleDestiny|justBeforePlayersDrawBattleDestiny|CancelPreviousBattleDestinyDrawsEffect|canCancelOpponentsPreviouslyDrawnBattleDestiny|MayNot(Cancel|Substitute)BattleDestiny\w*|FirstBattleDestinyBeingDrawnCondition', 'side', '"Your" and "opponent\'s" draw is the draw of that side; the card drawn stays with the player whose deck it came from'),
 'BOTH_DRAW': (r'didBothPlayersDrawOneBattleDestiny|SwitchBattleDestinyNumbersEffect|SwitchTotalPowerInBattleEffect', 'side', 'Compares or swaps the two sides'),
 'POWER': (r'TotalPowerModifier|ModifyTotalPowerUntilEndOfBattleEffect|TotalPowerDuringBattleModifier|SubtractFromOpponentsTotalPower\w*|DoublePowerPresentInBattleEffect|AddDestiny(Drawn)?ToTotalPower\w*|AddsDestinyToPowerModifier|MayNotAddDestinyDrawsToPowerModifier|canAddDestinyDrawsToPower|CanAddDestinyToPowerCondition|getBattlePower|hasLessPowerInBattleThanOpponent|isDestinyJustAddedToTotalPowerOrAttritionBy', 'side', 'One total for the side; a copy of the same line against each opponent counts once for the side'),
 'ATTRITION': (r'(Reset)?AttritionModifier|AddsDestinyToAttritionModifier|AddDestinyToAttritionEffect|AddToAttritionEffect|ReduceAttritionEffect|ResetAttritionEffect|SubtractFromOpponents(TotalPowerAnd)?AttritionEffect|isInitialAttritionJustCalculated|canModifyAttritionAgainst|canAddDestinyDrawsToAttrition|MayNotAdd\w*DestinyT?\w*Attrition\w*', 'side', 'One total against the side, changed before it is split'),
 'IMMUNE': (r'ImmuneToAttrition\w*|ImmunityToAttrition\w*|CancelImmunityToAttrition\w*|SetImmunityToAttrition\w*|hasAnyImmunityToAttrition|alreadyHasImmunityToAttrition', 'owner', 'Belongs to the card; compared with the whole attrition against the side, not with a share'),
 'DAMAGE': (r'SatisfyAll\w*Effect|ReduceBattleDamageEffect|NoBattleDamageModifier|BattleDamage(Limit|Multiplier)?Modifier|isResolvingBattleDamageAndAttrition|is(Battle|About)\w*DamageRemaining|isBattleDamageRemaining|isAttritionRemaining|getAttritionRemaining|isAboutToLoseForceFromBattleDamage|justLostForceFromBattleDamage|canForfeitToSatisfy\w*|HitCardAndMayNotBeUsedToSatisfy\w*|SatisfiesAll\w*WhenForfeitedModifier|M(ust|ayNot)Be(ForfeitedInBattle|UsedToSatisfy\w*)Modifier|MayNotBeUsedToSatisfy\w*', 'owner', 'A player\'s own share of damage and attrition only; "opponent" is the player who is paying'),
 'DEFENDING': (r'(Filters\.)?defendingBattle|DefendingBattle(At)?Condition', 'side', 'Everybody on the defending side defends, also a player who joined it'),
 'INITIATED': (r'battleInitiated(At)?|DuringBattleInitiatedByCondition|isDuringBattleInitiatedBy|InBattleInitiatedByOwnerCondition|participatingInBattleInitiatedByOwner|isSecondBattleInitiatedThisTurnBy|getNumBattlesInitiatedThisTurn|hasInitiatedBattleThisTurn', 'owner', '"You initiate" is the attacker alone, not who joined; "opponent initiates" is true for the defending side'),
 'INIT_RULE': (r'(Reset)?InitiateBattleCost\w*Modifier|InitiateBattlesForFreeModifier|MayInitiateBattlesForFreeModifier|MayNotInitiateBattle\w*Modifier|MayInitiateBattleAtLocationModifier|IgnoresObjectiveRestrictionsWhenInitiating\w*|MayInitiateBattleModifier', 'owner', 'Rule for the player who initiates'),
 'STARTS': (r'new (BattleEffect|InitiateBattleAction|InitiateUnusualBattleEffect)|appendLocalTroubleBattle|PayInitiateBattleCostEffect', 'chosen', 'Makes a battle by itself'),
 'CANCELS': (r'CancelBattleEffect|MayNotCancelBattleModifier|battleCanceled\w*', 'none', 'Ends the battle for everybody'),
 'WHO_FIGHTS': (r'Exclude\w*FromBattle\w*|HideFromBattleEffect|isAboutToHideFromBattle|MayNotHideFromBattleModifier|justExcludedFromBattle\w*|isAboutToBeExcludedFromBattle\w*|MayNotParticipateInBattle\w*|CaptiveMayParticipate\w*|May(Not)?BeBattledModifier|MayNot(MoveOr)?BattleUntil\w*|MayNotBeExcludedFromBattle\w*|movingAwayFromBattle|canParticipateInBattleAt', 'owner', 'About the card itself, whoever owns it'),
 'REACT': (r'\w*AsReact\w*|\w*[Rr]eact(To|From)\w*Modifier|CancelReactEffect|reactedTo\w*|isReact\w*|ReactActionOption|notPreventedFromParticipatingInReact', 'side', 'Only the defending side reacts to a battle'),
 'WEAPONS': (r'TakeFirst\w*WeaponsSegment\w*|May(Be)?Fire\w*PerBattleModifier|isWeaponSegmentOfBattle|DuringWeaponsSegment\w*|FiredWeaponsInBattleCondition|\w*[wW]eaponsFiredInBattle\w*|justAfterWeaponsSegmentOfBattle', 'owner', 'The player\'s own shots; going first puts the player and so the side first'),
 'RESULT': (r'(won|lost)Battle(At|Against)?|isDuringBattle(Won|Lost)By|battle(Ended|Ending)(At)?|battleTied|battleResultDetermined|getBattles\w*ThisTurn|BattleThisTurnRecord', 'each', 'Everybody on the side won or lost; what follows is done by each owner for themselves'),
 'WITH': (r'isInBattleWith|isInBattleAgainst|[iI]nBattleWith(Condition)?|isAllAbilityInBattleProvidedBy|AllAbilityInBattleProvidedByCondition|NoAbilityInBattleCondition|DifferentCardTitlesParticipating\w*|(Present)?InBattleEvaluator\w*|InBattleOrStackedInBattleEvaluator|PerTIEPresentInBattleEvaluator|(isDuring|During)BattleWithParticipant(Condition)?', 'none', '"With X": any card in the battle, whoever owns it'),
 'LIMIT_PER_BATTLE': (r'(isO|O)ncePerBattle(Effect)?|(isN|N)umTimesPerBattle(Effect)?|CheckBattleLimitEffect', 'owner', 'Counted for each copy and each player'),
}
PRE = {k: (re.compile(r'(?<!\w)(' + rx + r')(?!\w)'), m, n) for k, (rx, m, n) in P.items()}
PLAIN = re.compile(r'(?<!\w)(isDuringBattle(At)?|isInBattle(At)?|InBattle(At)?Condition|DuringBattle(At)?Condition|InBattleCondition|participatingInBattle|presentInBattle|battleLocation|isDamageSegmentOfBattle|In(LocalTrouble|Besieged|BombingRun)BattleCondition|\w+UntilEndOfBattle\w*)(?!\w)')
TEXT = re.compile(r'\b(battl(e|es|ing|ed)|attrition|reacts?)\b(?!\s+(droid|plan|order|formation))', re.I)
ALONE = re.compile(r'(?<!\w)(Filters\.alone|AloneCondition|isAlone|AbilityAloneCondition)(?!\w)')
BATTLE_ONLY = re.compile(r'(?<!\w)(isDuringBattle\w*|isInBattle\w*|isOncePerBattle|isNumTimesPerBattle|battleInitiated\w*|wonBattle\w*|lostBattle\w*|battleEnd\w*|isBattleDestiny\w*|isInitialAttrition\w*|isResolvingBattle\w*|justAfterWeaponsSegment\w*|justExcludedFromBattle\w*|battleCanceled\w*|DuringBattleInitiatedByCondition)(?!\w)')
# Where the engine or a shared builder does the work, the card's code names nothing; then the text decides
BY_TEXT = {'REACT': r'as an? .react', 'IMMUNE': r'immunity to attrition|immune to attrition', 'DAMAGE': r'battle damage|satisfy attrition',
           'WHO_FIGHTS': r'excluded? [^.]{0,40}from (the |that )?battle|excluded from battle', 'CANCELS': r'cancel (a|any|that|the) battle(?! d)',
           'DEFENDING': r'defending (a |the )?battle|battle[^.]{0,20} defending'}
# Effects on a person: Force, hand, deck. Their player argument is the opponent.
PERSON = re.compile(r'new (LoseForceEffect|LoseForceAndStackFaceDownEffect|\w*LoseForce\w*Effect|\w*(Lose|Discard|Place|Put|Stack|Take|Peek|Reveal|Look|Choose|Use|Activate|Retrieve|Draw|Return)\w*(Force|Hand|ReserveDeck|LostPile|UsedPile|ForcePile|CardPile)\w*Effect)$')

# Read by hand: central changes do not repair these. (title, pattern) -> why; the pattern only picks the row that is marked
SINGLE = {
 ('Local Trouble', 'STARTS'): 'Two Stormtroopers (Imperials) against one character: the owner of that character is the only defender, nobody may join',
 ('Besieged', 'STARTS'): 'Only the players with characters aboard the captured ship are defenders; nobody may join',
 ('Captive Fury', 'STARTS'): 'The captives\' owner attacks, the player who holds them defends; captives of an ally at the site are not in it',
 ('Here We Go Again', 'STARTS'): 'The same players again with roles swapped, nobody new; it clears "has battled" for every card at the location, also of players who stayed out',
 ('Counterattack', 'STARTS'): 'The same players again with roles swapped, nobody new; it clears "has battled" for every card at the location, also of players who stayed out',
 ('E Chu Ta', 'STARTS'): 'Needs droids of the attacker and of each player chosen; "both sides add one battle destiny" is one for each side',
 ('Draw Their Fire', 'INITIATED'): '"Defender loses 1 Force": takes the one player getOpponent names; one defender, chosen by the attacker',
 ('First Strike', 'INITIATED'): '"Defender loses 1 Force": takes the one player getOpponent names; one defender, chosen by the attacker',
 ('Outflank', 'INITIATED'): 'Compares power with getTotalPowerAtLocation for two players; use the total power of the two sides',
 ('Meditation', 'DESTINY_ADD'): 'Counts all characters of the other side against the owner\'s only; count the owner\'s side',
 ('Desperate Times', None): 'Counts all characters of the other side against the owner\'s only; count the owner\'s side',
 ('Boba', 'DESTINY_ADD'): 'Counts all characters of the opponents there against the owner\'s only; in a battle count the two sides',
 ('Brief Loss Of Control', None): '"Each player targets one": asks the owner and one opponent; must ask everybody in the battle',
 ('Imperial Supply', None): '"Each player targets one": asks the owner and one opponent; must ask everybody in the battle',
 ('No Disintegrations!', 'PERSON'): 'The owner of the bounty hunter loses the Force, not a player of choice',
 ('CB-23', None): '"Each player": the owner and opponents are offered it, a partner is not',
 ('Intensify The Forward Batteries', None): '"Each player": the owner and opponents are offered it, a partner is not',
 ('Taking Them With Us', None): '"One from each player": one of the player\'s own and one of the other side; a partner is not offered it',
 ('U-3PO (Yoo-Threepio)', None): 'Adds power for "the Light player": with several on the side it must be the side, counted once',
 ('Credits Will Do Fine', 'DAMAGE'): '"All your cards that participated" must read the owner\'s own cards, not the side\'s',
}
OTHER_CARD = {'7_71'}                                     # same title, other text
def single(cid, title, got):
    """The pattern to mark and why, for a class in the list above (also its later versions and combo cards with the same code)."""
    if cid in OTHER_CARD: return None, None
    if cid == '9_5': title = 'Intensify The Forward Batteries'          # its Light Side twin
    clean = re.sub(r'^\W+|\s*\(V\)$', '', title.lstrip('•'))
    for (name, pattern), why in SINGLE.items():
        if clean == name and (pattern is None or pattern in got): return (pattern or got[0]), why
    return None, None

def read():
    titles = {}
    for f in glob.glob(SRC + '/**/Title.java', recursive=True):
        titles.update(re.findall(r'String\s+(\w+)\s*=\s*"((?:[^"\\]|\\.)*)"', open(f, encoding='utf8').read()))
    cls = {}
    for f in sorted(glob.glob(lib['CARDS'] + '/set*/**/Card*.java', recursive=True)) if 'CARDS' in lib else []:
        raw = open(f, encoding='utf8').read(); name = os.path.basename(f)[:-5]
        ext = re.search(r'\bclass\s+\w+\s+extends\s+(\w+)', raw)
        t = re.search(r'super\s*\(\s*Side\.\w+[^;]*?(Title\.(\w+)|"((?:[^"\\]|\\.)*)")', raw, re.S) or re.search(r'super\s*\([^;]*?(Title\.(\w+)|"((?:[^"\\]|\\.)*)")', raw, re.S)
        jd = re.search(r'\* (?:Title|Name): *(.+)', raw)
        gts = re.findall(r'set(?:\w*GameText)\(\s*((?:"(?:[^"\\]|\\.)*"\s*\+?\s*)+)', raw)
        text = ' / '.join(''.join(re.findall(r'"((?:[^"\\]|\\.)*)"', g)) for g in gts)
        cls[name] = dict(code=strip(raw), ext=ext.group(1) if ext else '', text=text, ms=methods(strip(raw)),
                         title=(titles.get(t.group(2), t.group(2)) if t and t.group(2) else (t.group(3) if t else jd.group(1).strip() if jd else '')))
    def full(n, seen=()):
        c = cls[n]; p = c['ext']
        if p not in cls or p in seen: return dict(c['ms']), c['title'], c['text']
        ms, ti, te = full(p, seen + (n,)); ms.pop(p, None); merged = dict(ms)
        for k, v in c['ms'].items():
            if k in merged and re.search(r'\bsuper\.' + k.rstrip('+') + r'\s*\(', v[2]): merged['parent_' + k] = merged[k]
            merged[k] = v
        return merged, c['title'] or ti, c['text'] or te
    helpers = {os.path.basename(f)[:-5]: strip(open(f, encoding='utf8').read()) for f in glob.glob(lib['CARDS'] + '/set*/**/*.java', recursive=True)}
    return {n: full(n) + (borrowed(n, cls, helpers),) for n in cls}

def borrowed(name, cls, helpers):
    """Code a class uses from another card without extending it, or from a shared class of its set."""
    names = set(re.findall(r'(?<!\w)(Card\d+_\w+?)(?=\W)', cls[name]['code'])) - {name, cls[name]['ext']}
    base = name
    while base in cls: base = cls[base]['ext']
    names.add(base)                                             # e.g. SoloDefenseInterrupt
    return '\n'.join(helpers[n] for n in sorted(names) if n in helpers)

def person_effects(ms):
    """Effects that take Force or cards from the opponent as a person, in a method that is about a battle."""
    found = set()
    for name, (ret, params, body) in ms.items():
        if not BATTLE_ONLY.search(body): continue
        marked = lib['mark'](body, params)
        marked = marked[0] if isinstance(marked, tuple) else marked
        for m in re.finditer(r'new (\w+Effect)\s*\(', marked):
            if not PERSON.search('new ' + m.group(1)): continue
            args = marked[m.end():lib['close'](marked, m.end() - 1)]
            if re.search(r'\x01OPP\x01', args.split('{')[0]): found.add(m.group(1))
    return found

# Whose cards the text means, where it says "in battle together", "with", "present", "defending": Bill's rule for all games
CLAUSE = re.compile(r"\b(?:[Ii]f|[Ww]hile|[Ww]hen|[Dd]uring|[Ww]here|[Uu]nless)\b([^.,;]*\b(?:together|with|present|in (?:a |the same |any )?battle|involved|defending)\b[^.,;]*)")
NAMED = re.compile(r"\b[A-Z][\w'-]+|\b(?:alien|smuggler|bounty hunter|droid|spy|gangster|scout|leader|trooper|character|pilot|warrior|starfighter|starship|vehicle)s?\b")
OWNER = re.compile(r"\b(?:your|you|opponents?'?s?|their)\b", re.I)
OWNER_FIXED = {
 '1_242': 'Stormtroopers', '1263_29': 'Leia', '1283_23': 'Luke or a Jedi', '1292_3': 'Vader, Anakin, Luke', '203_18': 'Luke', '207_15': 'Hera piloting Ghost',
 '212_6': 'a Resistance character', '216_36': 'a Rebel, Luke', '222_26': 'an Imperial', '223_44': 'a [Hoth] cannon', '227_25': 'Jedi Anakin', '5_64': 'Han',
 '5_64o': 'Han', '15_75': 'Han', '8_56': 'Han who is attacked', '15_150': 'Han who is attacked'}
OWNER_ADDED = {'5_41': 'your Skywalker', '5_6': 'your Lando', '5_73': 'only your own Han or Leia can be forfeited'}
OWNER_KEPT = {
 '1_257o': 'printed text "any pilot"', '1_258o': 'printed text "any warrior"', '1_260o': 'printed text "any alien"', '1_111o': 'printed text "any alien"',
 '1_119o': 'printed text "any warrior"', '1_98o': 'printed text "any Rebel"', '2_151o': 'printed text "a TIE"', '9_165o': 'printed text "a TIE"',
 '4_107': 'takes only an opponent\'s alien as target', '4_107o': 'takes only an opponent\'s alien as target', '1_270': 'takes only an opponent\'s starfighter as target',
 '10_35': 'takes only an opponent\'s starfighter as target', '12_153': 'the duel takes only an opponent\'s Jedi', '6_66': 'takes only an opponent\'s creature as target',
 '213_31': 'flips only for an opponent\'s Jedi, Padawan or Luke', '213_31_BACK': 'flips only for an opponent\'s Jedi, Padawan or Luke'}
def owner_words(cid, text):
    if cid in OWNER_FIXED: return 'free, fixed: ' + OWNER_FIXED[cid] + ' may be anybody\'s'
    if cid in OWNER_ADDED: return 'your, fixed: ' + OWNER_ADDED[cid]
    if cid in OWNER_KEPT: return 'free, but the code restricts it: ' + OWNER_KEPT[cid]
    kinds = {'named owner' if OWNER.search(c) else 'free' for c in CLAUSE.findall(text) if NAMED.search(c)}
    return ' and '.join(sorted(kinds))

def finer(pattern, code, text):
    """Patterns whose meaning depends on the player named in the call: (meaning, note) or None."""
    if pattern == 'WITH' and re.search(r'Filters\.your(Cards)?\(', code) or pattern == 'WITH' and re.search(r'your [^.]{0,30}(defending|in (a )?battle)', text):
        return 'owner', '"Your X" must be the player\'s own card, not an ally\'s'
    if pattern == 'RESULT' and not re.search(r'(won|lost)Battle|(Won|Lost)By|isWinner|isLoser|LostThisTurn', code):
        return 'none', 'Only waits for the end of the battle, whoever won'
    if pattern == 'INITIATED':
        marked = lib['mark'](code, '')
        marked = marked[0] if isinstance(marked, tuple) else marked
        calls = [marked[m.end():lib['close'](marked, m.end() - 1)] for m in re.finditer(r'(?:battleInitiated(?:At)?|\w*InitiatedBy(?:Condition)?|hasInitiatedBattleThisTurn|get\w*InitiatedThisTurn)\s*\(', marked)]
        if re.search(r'ByOwner', code) or any(re.search(r'(?<![\w.])(playerId|player|_playerId|you)(?!\w)|getOwner\(\)', c) for c in calls): return None
        if any('\x01OPP' in c for c in calls): return 'side', '"Opponent initiates" is true for every player of the defending side; what follows is against the attacker'
        return 'none', 'Any battle, whoever starts it'
    return None

def rows():
    for name, (ms, title, text, other) in read().items():
        cid = re.sub(r'^Card(\d+)_0*(\d+)', r'\1_\2', name)
        code = '\n'.join(b for k, (r, p, b) in ms.items())
        pats = {k: v[0].search(code) for k, v in PRE.items()}
        got = [k for k in PRE if pats[k] or k in BY_TEXT and re.search(BY_TEXT[k], text, re.I)]
        plain = PLAIN.search(code)
        says = TEXT.search(text)
        # Total power at a location and "alone" count here only where the card has to do with battles
        if ALONE.search(code) and (got or plain or says): got.append('ALONE')
        person = person_effects(ms) or (person_effects(methods(other)) if not pats['RESULT'] and says and other else set())
        if person: got.append('PERSON')
        if not got and says: got = [k for k in PRE if PRE[k][0].search(other)]
        if not got and (plain or says and PLAIN.search(other)): got = ['ONLY_WHEN']
        if not got and says: got = ['ENGINE']
        if not got and cid in {**OWNER_FIXED, **OWNER_ADDED, **OWNER_KEPT}: got = ['OWNER_WORDS']
        marked, reason = single(cid, title, got) if got else (None, None)
        for g in got:
            borrowed_code = other if g in PRE and not PRE[g][0].search(code) else ''
            meaning, note = finer(g, code + borrowed_code, text) or ((PRE[g][1], PRE[g][2]) if g in PRE else {
                'ALONE': ('side', 'During a battle not alone when an ally on the side has a character in it; elsewhere as today'),
                'PERSON': ('chosen', 'One player of the other side loses or shows cards: ' + ', '.join(sorted(person))),
                'ONLY_WHEN': ('none', 'Only a condition: a battle is going on, or this card is in it'),
                'OWNER_WORDS': ('none', 'Not about battles; listed for the column owner_words'),
                'ENGINE': ('none', 'The text speaks of battles, the code leaves it to the engine or changes nothing in a battle')}[g])
            why = reason if g == marked else None
            yield dict(id=cid, title=title.replace('\\"', '"').lstrip('•'), pattern=g, meaning=meaning, where='single' if why else 'central' if g not in ('ONLY_WHEN', 'ENGINE', 'OWNER_WORDS') else 'none needed',
                       note=why or note, owner_words=owner_words(cid, text))

if __name__ == '__main__':
    out = list(rows())
    natural = lambda r: (int(re.match(r'\d+', r['id']).group()), int(re.match(r'\d+_(\d+)', r['id']).group(1)), r['id'], r['pattern'])
    with open(os.path.join(OUT, 'battle-cards.csv'), 'w', newline='', encoding='utf8') as f:
        w = csv.writer(f); w.writerow(['id', 'title', 'pattern', 'meaning', 'central_or_single', 'note', 'owner_words'])
        for r in sorted(out, key=natural): w.writerow([r['id'], r['title'], r['pattern'], r['meaning'], r['where'], r['note'], r['owner_words']])
    n, s = Counter(r['pattern'] for r in out), Counter(r['pattern'] for r in out if r['where'] == 'single')
    print(len(out), 'rows,', len({r['id'] for r in out}), 'classes,', len({r['id'] for r in out if r['where'] == 'single'}), 'single')
    for p, k in n.most_common(): print(f'{p:20}{k:6}{s[p]:5}')
    words = {r['id']: r['owner_words'] for r in out}
    print('owner words:', dict(Counter(re.sub(':.*', '', w) or 'nobody named' for w in words.values())))
    print('listed but not in the table:', sorted((set(OWNER_FIXED) | set(OWNER_ADDED) | set(OWNER_KEPT)) - set(words)))
    print('single:', '; '.join(f"{r['title']} ({r['id']})" for r in out if r['where'] == 'single'))
