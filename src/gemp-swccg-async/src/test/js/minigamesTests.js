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
