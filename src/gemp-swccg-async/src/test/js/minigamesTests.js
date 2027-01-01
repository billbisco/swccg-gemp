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
const Full = require(path.join(path.dirname(path.resolve(process.argv[2])), 'sabaccFull.js'));
const seat = (n, name, more) => Object.assign({seat: n, name: name, points: 100, in: true}, more);
const view = {me: 2, turn: 5, phase: 'draw', seats: [seat(0, 'Rey'), seat(2, 'Finn'), seat(5, 'Poe'), seat(7, 'Jyn')]};
assert.deepStrictEqual(Full.others(view).map((s) => s.name), ['Poe', 'Jyn', 'Rey']);
assert.strictEqual(Full.status(view), 'Poe is thinking\u2026');
assert.strictEqual(Full.status(Object.assign({}, view, {me: 5})), 'Another card?');
assert.strictEqual(Full.status(Object.assign({}, view, {phase: 'bet', me: 5, result: 'Rey wins the hand with 11.'})), 'Rey wins the hand with 11. You name the next bet.');
assert.strictEqual(Full.note(seat(0, 'Rey', {shown: {total: 11, change: 15}}), view), '11: +15');
assert.strictEqual(Full.note(seat(0, 'Rey', {shown: {total: 14, change: -5}}), view), '14: \u22125');
assert.strictEqual(Full.note(seat(0, 'Rey', {in: false, points: 0}), view), 'Out of points');
for (let most = 1; most <= 400; most++)
    assert.ok(Full.bets(most).every((b) => b > 0 && b <= most) && Full.bets(most).includes(most), 'bets up to ' + most);
assert.strictEqual(Full.short({house: true, name: 'Sergeant Doallyn'}), 'Doallyn');
assert.strictEqual(Full.short({house: false, name: 'Trooper Dan'}), 'Trooper Dan');
console.log('ok 3');
