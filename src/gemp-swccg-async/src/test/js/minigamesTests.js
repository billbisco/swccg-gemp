// The minigames page and what visitors are told: run with node. argv: js/gemp-016/minigames.js
const assert = require('assert');
const fs = require('fs');
const path = require('path');
const Minigames = require(path.resolve(process.argv[2]));
const web = path.join(path.dirname(path.resolve(process.argv[2])), '../..');

// Sabacc stands first, and every game has its words, its picture and its page
assert.strictEqual(Minigames.LIST[0].id, 'sabacc');
for (const game of Minigames.LIST) {
    for (const key of ['name', 'line', 'teaches', 'url', 'start'])
        assert.ok(game[key], game.id + ' ' + key);
    assert.ok(fs.existsSync(path.join(web, game.image)), game.image);
    const html = fs.readFileSync(path.join(web, game.page), 'utf8');
    assert.ok(html.indexOf('visitor.js') > html.indexOf('playPaths.js'), game.page + ' has visitor.js after playPaths.js');
    assert.ok(game.id === 'womphunt' || game.start.stakes === 'fun', game.id + ' starts for fun');
}
assert.strictEqual(Minigames.byId('nothing'), null);

// Where a started game is played
assert.strictEqual(Minigames.gamePage(Minigames.byId('podrace'), {gameId: 'a b'}), 'podrace.html?gameId=a%20b');
assert.strictEqual(Minigames.gamePage(Minigames.byId('womphunt'), {matchId: 'ABCD'}), 'wompHunt.html?matchId=ABCD');
assert.strictEqual(Minigames.gamePage(Minigames.byId('podrace'), {error: 'no'}), null);
console.log('ok');

// What waits for a visitor's account, and where a new account comes back to
const store = {};
global.window = {localStorage: {getItem: (k) => k in store ? store[k] : null, setItem: (k, v) => { store[k] = v; }, removeItem: (k) => { delete store[k]; }}};
const Visitor = require(path.join(path.dirname(path.resolve(process.argv[2])), 'visitor.js'));
assert.strictEqual(Visitor.waiting([]), null);
assert.strictEqual(Visitor.waiting(['Lucky']), 'You earned Lucky. A free account keeps it, and your Sabacc story.');
assert.strictEqual(Visitor.waiting(['Lucky', 'Wild Card', 'Fleeced']), 'You earned Fleeced and 2 other achievements. A free account keeps them, and your Sabacc story.');
Visitor.comeBackTo('friend.html?code=ABC234');
assert.strictEqual(Visitor.comingBack(), 'friend.html?code=ABC234');
assert.strictEqual(Visitor.comingBack(), null);
Visitor.comeBackTo('https://elsewhere.example/');
assert.strictEqual(Visitor.comingBack(), null);

const Friend = require(path.join(path.dirname(path.resolve(process.argv[2])), 'friend.js'));
assert.strictEqual(Friend.link({origin: 'https://swccg.com', pathname: '/play/friend.html'}, 'ABC234'), 'https://swccg.com/play/friend.html?code=ABC234');
for (const game of Object.values(Friend.GAMES))
    for (const choice of game.choices)
        assert.ok(fs.existsSync(path.join(web, choice.image)), choice.image);
Visitor.comeBackTo('friend.html?game=podrace');
assert.strictEqual(Visitor.comingBack(), 'friend.html?game=podrace');
const RES = path.resolve(web, '../../../../gemp-swccg-server/src/main/resources');
const ids = (file, list) => JSON.parse(fs.readFileSync(path.join(RES, file), 'utf8'))[list].map((x) => [x.id, x.side]).sort();
for (const [game, file, list] of [['podrace', 'podrace/racers.json', 'racers'], ['lightsaber', 'lightsaber/duelists.json', 'duelists'], ['senate', 'senatebattle/leaders.json', 'leaders'], ['asteroids', 'asteroids/ships.json', 'ships']])
    assert.deepStrictEqual(Friend.GAMES[game].choices.map((c) => [c.id, game === 'podrace' ? undefined : c.side]).sort(),
        ids(file, list).map(([id, side]) => [id, game === 'podrace' ? undefined : side]), game);
// (the sides of Never Tell Me The Odds are in OddsDecks.java)
assert.deepStrictEqual(Friend.GAMES.odds.choices.map((c) => c.id), ['light', 'dark']);
// Every friend link leads to a game for two; one that may be closed is asked for first, and its page plays for two
for (const game of Minigames.LIST.filter((g) => g.friend)) {
    const two = Friend.GAMES[game.id];
    assert.strictEqual(game.friend, game.id === 'sabacc' ? 'friend.html' : 'friend.html?game=' + game.id);
    assert.strictEqual(two.page, game.page);
    assert.strictEqual(two.open, game.open);
    assert.ok(fs.readFileSync(path.join(web, game.page), 'utf8').includes('js/gemp-016/forTwo.js'), game.page);
}
assert.deepStrictEqual(Minigames.LIST.filter((g) => g.friend).map((g) => g.id).sort(), Object.keys(Friend.GAMES).sort());
const light = {choice: 'light', table: 'light'};
assert.ok(Friend.GAMES.odds.invite(light).startsWith('You take the Dark Side.'));
assert.strictEqual(Friend.GAMES.odds.house(light).data.side, 'light');
assert.strictEqual(Friend.GAMES.asteroids.house({choice: 'fel'}).data.ship, 'fel');

const ForTwo = require(path.join(path.dirname(path.resolve(process.argv[2])), 'forTwo.js'));
assert.strictEqual(ForTwo.countdown(61, 'Rey'), null);
assert.strictEqual(ForTwo.countdown(60, 'Rey'), 'Your turn. In 60 seconds Rey wins.');
assert.strictEqual(ForTwo.countdown(1, 'Rey'), 'Your turn. In 1 second Rey wins.');
assert.strictEqual(ForTwo.countdown(0, 'Rey'), 'Time is up.');
assert.strictEqual(ForTwo.said(' Rey:  Hello there ', 'Rey'), 'Rey: Hello there');
assert.strictEqual(ForTwo.said('System: Rey joined the room', 'Rey'), null);
assert.strictEqual(ForTwo.who({seat: '~Sebulba', ai: true}, 'Sebulba'), 'Sebulba');
assert.strictEqual(ForTwo.who({seat: 'Rey', ai: false}, 'Sebulba'), 'Rey');
console.log('ok 2');

// A table for up to eight
Visitor.comeBackTo('sabacc-full.html?code=ABC234');
assert.strictEqual(Visitor.comingBack(), 'sabacc-full.html?code=ABC234');
for (const page of ['podrace-eight.html?code=ABC234', 'friend.html?game=podrace&many=8']) {
    Visitor.comeBackTo(page);
    assert.strictEqual(Visitor.comingBack(), page);
}
const Full = require(path.join(path.dirname(path.resolve(process.argv[2])), 'sabaccFull.js'));
const seat = (n, name, more) => Object.assign({seat: n, name: name, points: 100, in: true}, more);
const view = {me: 2, turn: 5, phase: 'draw', seats: [seat(0, 'Rey'), seat(2, 'Finn'), seat(5, 'Poe'), seat(7, 'Jyn')]};
assert.deepStrictEqual(Full.others(view).map((s) => s.name), ['Poe', 'Jyn', 'Rey']);
assert.strictEqual(Full.status(view), 'Poe is thinking\u2026');
{
    // The computers think together, up to the next person
    const seat = (n, house, passed) => ({seat: n, name: 'S' + n, house, in: true, passed: !!passed, points: 5});
    const table = {phase: 'draw', turn: 6, me: 2, seats: [seat(0, true), seat(1, true, true), seat(2, false), seat(3, true), seat(6, true), seat(7, true)]};
    assert.deepStrictEqual([...Full.thinking(table)], [6, 7, 0]);
    assert.strictEqual(Full.status(table), 'The computers are thinking\u2026');
    table.turn = 3;
    assert.deepStrictEqual([...Full.thinking(table)], [3, 6, 7, 0]);
    table.seats[2].passed = true;
    assert.deepStrictEqual([...Full.thinking(table)], [3, 6, 7, 0]);
    table.turn = 2; table.seats[2].passed = false;
    assert.deepStrictEqual([...Full.thinking(table)], [2]);
}
assert.strictEqual(Full.status(Object.assign({}, view, {me: 5})), 'Another card?');
assert.strictEqual(Full.status(Object.assign({}, view, {phase: 'bet', me: 5, result: 'Rey wins the hand with 11.'})), 'Rey wins the hand with 11. You name the next bet.');
assert.strictEqual(Full.note(seat(0, 'Rey', {shown: {total: 11, change: 15}}), view), '11: +15');
assert.strictEqual(Full.note(seat(0, 'Rey', {shown: {total: 14, change: -5}}), view), '14: \u22125');
assert.strictEqual(Full.note(seat(0, 'Rey', {in: false, points: 0}), view), 'Out of points');
assert.strictEqual(Full.note(seat(0, 'Rey', {in: false}), view), 'Next hand');
assert.strictEqual(Full.note(seat(0, 'Rey', {in: false}), Object.assign({}, view, {phase: 'bet'})), '');
for (let most = 1; most <= 400; most++)
    assert.ok(Full.bets(most).every((b) => b > 0 && b <= most) && Full.bets(most).includes(most), 'bets up to ' + most);
assert.strictEqual(Full.short({house: true, name: 'Sergeant Doallyn'}), 'Doallyn');
assert.strictEqual(Full.short({house: false, name: 'Trooper Dan'}), 'Trooper Dan');
for (const [name, short] of [['Trooper Davin Felth', 'Felth'], ['Lt. Pol Treidum', 'Treidum'], ['Jabba the Hutt', 'Jabba'], ['Lando Calrissian', 'Lando'], ['Death Star Trooper', 'Trooper'], ['Corporal Grenwick', 'Grenwick'], ["R'kik D'nec", "R'kik D'nec"]])
    assert.strictEqual(Full.short({house: true, name: name}), short);
assert.strictEqual(Full.total(11), '11');
assert.strictEqual(Full.total(14), '14, over');
// everybody has a place of their own on the stage, from one's left around to one's right, clear of the dealer and of one's own hand
for (const [w, h] of [[1440, 900], [1600, 900], [1440, 1200], [2400, 900]])
    for (let n = 1; n <= 8; n++) {
        const places = Full.places(n, w, h), high = (p) => p.w * 9 / 16 + 7 + p.card * 1.4;
        assert.strictEqual(places.length, n);
        places.forEach((p, i) => {
            assert.ok(p.x >= 0 && p.x + p.w <= w && p.y >= 56 && p.y + high(p) <= h - 190, [n, w, h, i].join());
            assert.ok(p.x + p.w <= w / 2 - 144 || p.x >= w / 2 + 144, 'clear of the dealer: ' + [n, w, h, i].join());
            places.slice(0, i).forEach((q) => assert.ok(p.x >= q.x + q.w || q.x >= p.x + p.w || p.y >= q.y + high(q) - 4 || q.y >= p.y + high(p) - 4, 'overlap ' + [n, w, h, i].join()));
        });
    }
const broke = {me: 2, phase: 'waiting', result: 'Finn wins the hand with 11.', seats: [seat(2, 'Finn'), seat(5, 'Poe', {points: 0})]};
assert.strictEqual(Full.status(broke), 'Finn wins the hand with 11. Poe is out of points, and can come back in.');
assert.strictEqual(Full.status(Object.assign({}, broke, {me: 5})), 'Finn wins the hand with 11. You are out of points.');
// why the last two hands ended as they did
const two = (a, b) => [Object.assign({seat: 2, name: 'Finn'}, a), Object.assign({seat: 5, name: 'Poe'}, b)];
assert.strictEqual(Full.verdict(view, two({won: true, total: 11}, {total: 9})), 'You win');
assert.strictEqual(Full.verdict(view, two({total: 11}, {won: true, total: 11})), 'Poe wins: fewer cards');
assert.strictEqual(Full.verdict(view, two({won: true, total: 11, perfect: true}, {total: 9})), 'You win: perfect sabacc!');
assert.strictEqual(Full.verdict(view, two({won: true, total: 11}, {won: true, total: 11})), 'Shared!');
// a replay: each frame has only what is new, and the frames put together are what a table sends
const shown = Full.frames({frames: [
    {at: 0, set: {phase: 'bet', hand: 0, me: 2}, seats: {2: seat(2, 'Finn'), 5: seat(5, 'Poe')}},
    {at: 900, set: {phase: 'draw', hand: 1}, seats: {2: seat(2, 'Finn', {cards: []})}},
    {at: 2000, set: {me: null}, seats: {2: null}}]});
assert.deepStrictEqual(shown.map((v) => [v.phase, v.hand, v.me, v.at, v.seats.map((s) => s.name).join()]),
    [['bet', 0, 2, 0, 'Finn,Poe'], ['draw', 1, 2, 900, 'Finn,Poe'], ['draw', 1, null, 2000, 'Poe']]);
assert.ok(shown[1].seats[0].cards && !shown[0].seats[0].cards);
console.log('ok 3');

// While Play starts again the gateway answers 502 to 504 for it: a minigame's page must go on asking, not fall silent
['asteroidTable', 'oddsTable', 'podraceTable', 'lightsaberTable', 'senateTable', 'senateBattleTable'].forEach(name => {
    const page = require('fs').readFileSync(require('path').join(__dirname, '../../main/web/js/gemp-016', name + '.js'), 'utf8');
    const made = /T\.gameErrorMap = function \(retry\) \{([\s\S]*?)\n    \};/.exec(page);
    let asked = 0;
    const errors = new Function('retry', made[1]).call({}, () => asked++);
    ['0', '502', '503', '504'].forEach(status => errors[status]());
    assert.strictEqual(asked, 4, name);
});
