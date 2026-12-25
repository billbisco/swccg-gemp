// swccg-guild/work#1485: the classic client sends at most one answer per decision, and never an answer for a decision
// that is no longer on screen. Runs the real gameUi.js decisionFunction and gameAnimations.js processDecision.
const assert = require('assert'), fs = require('fs'), vm = require('vm');
const timers = [];
const ctx = {
    Class: {extend: x => x},
    $: () => ({queue(fn) { fn(() => {}); return this; }}),
    setTimeout(fn) { timers.push(fn); return timers.length; }
};
vm.runInNewContext(fs.readFileSync(process.argv[2], 'utf8') + '\nthis.GempSwccgGameUI = GempSwccgGameUI;', ctx);
vm.runInNewContext(fs.readFileSync(process.argv[3], 'utf8') + '\nthis.GameAnimations = GameAnimations;', ctx);

function setup() {
    const sent = [];
    const ui = Object.assign({}, ctx.GempSwccgGameUI, {
        replayMode: false, channelNumber: 1,
        stopAnimatingTitle() {}, stopTimerTick() {}, startTimerTick() {}, tellQuestion() {}, layoutUI() {}, gameErrorMap() { return {}; },
        processXml() {},
        communication: {gameDecisionMade(id, value) { sent.push(id + ':' + value); }},
        getDecisionParameter() { return null; },
        // Only the dispatch is under test here; the empty decision is the one that answers itself on a timer.
        integerDecision() {}, multipleChoiceDecision() {}, arbitraryCardsDecision() {}, actionChoiceDecision() {},
        cardActionChoiceDecision() {}, cardSelectionDecision() {}
    });
    const anim = Object.assign({}, ctx.GameAnimations, {game: ui, getAnimationLength() { return 0; }});
    return {ui, anim, sent};
}
function decision(id, type) {
    return {getAttribute: k => k === 'id' ? String(id) : k === 'decisionType' ? type : null, getElementsByTagName: () => []};
}

// 1. One answer per decision: a double click sends once.
{
    const {ui, anim, sent} = setup();
    anim.processDecision(decision(5, 'INTEGER'), false);
    ui.decisionFunction('5', '1');
    ui.decisionFunction('5', '1');
    assert.deepStrictEqual(sent, ['5:1']);
}
// 2. A timer for an earlier decision that fires after the next decision arrived sends nothing.
{
    timers.length = 0;
    const {ui, anim, sent} = setup();
    anim.processDecision(decision(7, 'EMPTY'), false);      // empty decision: answers itself after a delay
    assert.equal(timers.length, 1);
    anim.processDecision(decision(8, 'INTEGER'), false);    // the next decision arrives first (re-send, reconnect)
    timers[0]();                                            // the old timer fires late
    assert.deepStrictEqual(sent, []);
    ui.decisionFunction('8', '3');                          // the player's real answer still goes through
    assert.deepStrictEqual(sent, ['8:3']);
}
// 3. The same decision shown again (server warning, reconnect) can be answered again.
{
    const {ui, anim, sent} = setup();
    anim.processDecision(decision(9, 'INTEGER'), false);
    ui.decisionFunction('9', 'bad');
    anim.processDecision(decision(9, 'INTEGER'), false);
    ui.decisionFunction('9', 'good');
    assert.deepStrictEqual(sent, ['9:bad', '9:good']);
}
// 4. Nothing is sent when no decision is on screen.
{
    const {ui, sent} = setup();
    ui.decisionFunction('1', '');
    assert.deepStrictEqual(sent, []);
}
// 5. A question that ended without its answer leaves the page, and the page asks for events again; one that is open stays.
{
    const {ui, anim, sent} = setup();
    let polls = 0, asked = 0, answer = null;
    const status = (question, still) => ({documentElement: {tagName: 'status', getAttribute: k => ({question, in: still, again: 'true'})[k]}});
    Object.assign(ui, {allPlayerIds: ['a', 'b', 'c'], cleanupDecision() {}, stopDecisionCountdown() {}, updateGameState() { polls++; }});
    ui.communication.getQuestionStatus = done => { asked++; done(answer); };
    ctx.$ = () => ({queue(fn) { fn(() => {}); return this; }, html() {}, remove() {}, hide() {}});
    anim.processDecision(decision(12, 'INTEGER'), false);
    ui.ownDecisionPending = true;
    answer = status('12', 'true');
    ui.checkQuestion();
    assert.deepStrictEqual([asked, polls, ui.pendingDecisionId], [1, 0, '12']);
    answer = status('', 'false');
    ui.checkQuestion();
    assert.deepStrictEqual([asked, polls, ui.pendingDecisionId, ui.outOfGame], [2, 1, null, true]);
    ui.checkQuestion();                                     // nothing is open: nothing is asked, no second poll
    ui.leaveQuestion(false);
    assert.deepStrictEqual([asked, polls], [2, 1]);
    ui.decisionFunction('12', '1');                         // a late answer goes nowhere
    assert.deepStrictEqual(sent, []);
    // two players: the same, until the server says nothing can end it; a busy game and no answer change nothing
    ui.allPlayerIds = ['a', 'b'];
    ui.outOfGame = false;
    anim.processDecision(decision(13, 'INTEGER'), false);
    ui.ownDecisionPending = true;
    for (const nothing of [null, {documentElement: {tagName: 'status', getAttribute: k => k === 'busy' ? 'true' : null}}, {documentElement: {tagName: 'html', getAttribute: () => ''}}]) {
        answer = nothing;
        ui.checkQuestion();
        assert.deepStrictEqual([polls, ui.pendingDecisionId], [1, '13']);
    }
    answer = status('', 'false');
    ui.checkQuestion();
    assert.deepStrictEqual([asked, polls, ui.outOfGame], [6, 2, false]);
    anim.processDecision(decision(14, 'INTEGER'), false);
    ui.ownDecisionPending = true;
    answer = {documentElement: {tagName: 'status', getAttribute: k => ({question: '14', in: 'true', again: 'false'})[k]}};
    ui.checkQuestion();
    ui.checkQuestion();
    assert.deepStrictEqual([asked, polls, ui.pendingDecisionId], [7, 2, '14'], 'against a bot it asks once');
}
console.log('decision guard passed');
