// Titles, card backs and table mats (#2003): which picture a card back has on the table, whose title is shown, and the shop at the Merchant.
const assert = require('assert'), fs = require('fs'), vm = require('vm');
const dir = process.argv[2] + '/';
const load = (files, globals) => {
    const context = vm.createContext(Object.assign({console}, globals));
    files.forEach((file) => vm.runInContext(fs.readFileSync(dir + file, 'utf8'), context, {filename: file}));
    return (expression) => vm.runInContext(expression, context);
};
// jQuery only as far as this needs it
const text = (value) => ({text(v) { value = v; return this; }, attr() { return this; }, get 0() { return {outerHTML: value}; }});
const $ = Object.assign(() => text(''), {each: (list, each) => list.forEach((one, i) => each(i, one))});

// ---- the card backs
{
    const window = {}, run = load(['cards/CardImages.js', 'cards/Card.js', 'gameUi.js'], {window, $, Class: {extend: (members) => members}}), Card = run('Card');
    const usual = {light: 'https://swccg.com/gemp/lightcardback.png', dark: 'https://swccg.com/gemp/darkcardback.png'};
    const card = (blueprint, owner, zone) => run('(b, z, o) => new Card(b, null, null, false, z, 1, o)')(blueprint, zone || 'FORCE_PILE', owner);
    assert.strictEqual(card('-1_1', 'Rey').imageUrl, usual.light, 'nobody wears anything');
    const ui = Object.assign({}, run('GempSwccgGameUI'), {allPlayerIds: ['Rey', 'Vader', 'Han'], bottomPlayerId: 'Rey', spectatorMode: false, replayMode: false,
        sentTitles: ['Smuggler', 'Moff', ''], sentBacks: ['light-hoth', 'dark-trench', ''], sentMats: ['mat-endor', 'mat-../x', '']});
    ui.useLooks();
    const hoth = 'images/backs/lightcardback-hoth.webp', trench = 'images/backs/darkcardback-trench.webp';
    assert.strictEqual(card('-1_1', 'Rey').imageUrl, hoth);
    assert.strictEqual(card('-1_2', 'Vader').imageUrl, trench);
    assert.strictEqual(card('-1_1', 'Han').imageUrl, usual.light);
    // A back says which side the card is of, always: a Dark card among the Light player's keeps the Dark back
    assert.strictEqual(card('-1_2', 'Rey').imageUrl, usual.dark);
    // Fronts stay; face down, a card that I may look at has my back. The next owner's card is not taken from the first one's
    const luke = card('1_19', 'Rey', 'STACKED_FACE_DOWN');
    assert.ok(/lukeskywalker/.test(luke.imageUrl));
    assert.strictEqual(luke.getTableImageUrl(), hoth);
    assert.strictEqual(card('1_19', 'Han', 'STACKED_FACE_DOWN').getTableImageUrl(), usual.light);
    assert.ok(/lukeskywalker/.test(card('1_19', 'Rey', 'AT_LOCATION').getTableImageUrl()));
    // The pages that look for a back by its name still find it
    assert.ok(hoth.includes('lightcardback') && trench.includes('darkcardback'));
    assert.strictEqual(Card.thumbnailUrl(hoth), hoth, 'it has no smaller picture');
    // Nothing but a name goes into an address
    Card.backs = {Rey: 'light-../../x', Vader: 'light-hoth'};
    assert.strictEqual(card('-1_1', 'Rey').imageUrl, usual.light);
    assert.strictEqual(card('-1_2', 'Vader').imageUrl, usual.dark);

    // A table mat is a picture of ours or nothing
    ui.useLooks();
    assert.deepStrictEqual(Object.assign({}, ui.playerMats), {Rey: 'images/mats/endor.webp', Vader: '', Han: ''});
    ui.sentMats[1] = 'mat-hoth';

    // The switch: off, only mine; in a replay or for who watches, nobody's. A card on the table follows at once
    ui.useLooks();
    const mine = card('-1_1', 'Rey'), theirs = card('-1_2', 'Vader');
    let on = false;
    window.gameViews = {settings: {get: (key) => key === 'looks' && on}};
    ui.useLooks();
    assert.deepStrictEqual([mine.wearBack(), theirs.wearBack(), mine.imageUrl, theirs.imageUrl], [false, true, hoth, usual.dark]);
    assert.deepStrictEqual(Object.assign({}, ui.playerTitles), {Rey: 'Smuggler'});
    assert.deepStrictEqual(Object.assign({}, ui.playerMats), {Rey: 'images/mats/endor.webp'});
    on = true;
    ui.useLooks();
    assert.ok(theirs.wearBack() && theirs.imageUrl === trench);
    assert.deepStrictEqual(Object.assign({}, ui.playerTitles), {Rey: 'Smuggler', Vader: 'Moff', Han: ''});
    on = false;
    ui.replayMode = true;
    ui.useLooks();
    assert.deepStrictEqual(Object.assign({}, ui.playerTitles), {});
    // A game recorded before there were looks
    Object.assign(ui, {sentTitles: [''], sentBacks: ['']});
    on = true;
    ui.useLooks();
    assert.strictEqual(card('-1_1', 'Rey').imageUrl, usual.light);
    // Another owner, another back
    Object.assign(ui, {sentBacks: ['light-hoth', '', 'light-endor']});
    ui.useLooks();
    const moved = card('-1_1', 'Rey');
    moved.owner = 'Han';
    assert.ok(moved.wearBack() && moved.imageUrl === 'images/backs/lightcardback-endor.webp');
}

// ---- the shop
{
    const asked = [], dialogs = [];
    const button = () => ({disabled: false, listeners: {}, addEventListener(type, f) { this.listeners[type] = f; }});
    const document = {activeElement: null, body: {appendChild: (d) => dialogs.push(d)}, createElement: () => {
        const d = Object.assign(button(), {buttons: [button(), button()], open: false, setAttribute() {}, querySelectorAll() { return this.buttons; }, showModal() { this.open = true; }, close() { this.open = false; }, remove() {}});
        return d;
    }};
    const ajax = (request) => { asked.push(request); const r = {done(f) { request.ok = f; return r; }, fail(f) { request.bad = f; return r; }}; return r; };
    const run = load(['looksUi.js'], {$: {ajax}, GEMP_SERVER: '', document, window: {}, formatPrice: (n) => n + 'c', creditsText: (n) => n + ' credits'});
    const list = {scrollTop: 0}, root = {innerHTML: '', scrollTop: 0, listeners: {}, addEventListener(type, f) { this.listeners[type] = f; }, contains: () => false, querySelector(what) { return this.innerHTML.includes(what.slice(1)) ? list : null; }, querySelectorAll: () => []};
    const moff = {id: 'title-moff', kind: 'title', name: 'Moff', line: 'Words.', price: 250, owned: false, worn: false}, hoth = {id: 'light-hoth', kind: 'back-light', name: 'Hoth', line: 'Cold.', picture: 'images/backs/lightcardback-hoth.webp', price: 500, owned: false, worn: false};
    const hope = {id: 'title-a-new-hope', kind: 'title', name: 'A New Hope', line: 'Words.', achievement: 'Return Of The Jedi', how: 'You win.', owned: false, worn: false};
    const shop = (credits, more) => Object.assign({player: '<b>Rey', credits, items: [hoth, moff, hope]}, more);
    let paid = 0;
    const looks = new (run('LooksUi'))(root, () => paid++);
    looks.open();
    looks.open();
    assert.deepStrictEqual(asked.map((a) => a.type + a.url), ['GET/looks'], 'asked once');
    asked[0].ok(shop(310));
    assert.ok(root.innerHTML.includes('&lt;b&gt;Rey') && !root.innerHTML.includes('<b>Rey'), 'names are text');
    // Too dear: no way to buy it, and how many are missing. What is earned has no price, and says how
    assert.ok(!root.innerHTML.includes("data-buy='light-hoth'") && root.innerHTML.includes('190 credits missing'));
    assert.ok(root.innerHTML.includes("data-buy='title-moff'") && !root.innerHTML.includes("data-buy='title-a-new-hope'"));
    assert.ok(root.innerHTML.includes('To be earned') && root.innerHTML.includes('You win.') && !root.innerHTML.includes('undefined') && !root.innerHTML.includes('NaN'));
    // The usual backs, table, paint, room, and no scene, keepsake or title are there, and worn at first
    assert.strictEqual(root.innerHTML.split("aria-pressed='true'").length - 1, 8);
    // Buying asks once, pays once, then wears it
    const press = (name, value) => ({target: {closest: (what) => what === 'button' ? {disabled: false, hasAttribute: (a) => a === name, getAttribute: () => value} : null}});
    root.listeners.click(press('data-buy', 'title-moff'));
    assert.strictEqual(asked.length, 1, 'nothing is bought before the answer');
    assert.ok(dialogs[0].open && dialogs[0].innerHTML.includes('250 credits') && dialogs[0].innerHTML.includes('keep 60 credits'));
    dialogs[0].buttons[0].listeners.click();
    assert.ok(dialogs[0].buttons[0].disabled && !dialogs[0].open);
    root.listeners.click(press('data-buy', 'title-moff'));
    assert.strictEqual(dialogs.length, 1, 'no second question while the first purchase is on its way');
    assert.deepStrictEqual(Object.assign({}, asked[1].data), {item: 'title-moff', price: 250});
    moff.owned = true;
    asked[1].ok(shop(60));
    assert.strictEqual(paid, 1);
    assert.deepStrictEqual([asked[2].url, Object.assign({}, asked[2].data)], ['/looks/wear', {kind: 'title', item: 'title-moff'}]);
    moff.worn = true;
    asked[2].ok(shop(60));
    assert.ok(/lk-strip[^]*Moff/.test(root.innerHTML));
    // Not bought after all: said, and not worn
    root.listeners.click(press('data-buy', 'light-hoth'));
    dialogs[1].buttons[0].listeners.click();
    asked[3].ok(shop(60, {said: 'not enough'}));
    assert.ok(asked.length === 4 && paid === 1 && root.innerHTML.includes('You do not have enough credits'));
    dialogs.length = 0;
    root.listeners.click(press('data-buy', 'light-hoth'));
    dialogs[0].buttons[1].listeners.click();
    assert.strictEqual(asked.length, 4, 'Not now buys nothing');
    // No answer
    const other = new (run('LooksUi'))(root, () => {});
    other.open();
    asked[4].bad({status: 500});
    assert.ok(root.innerHTML.includes('Try again'));
}

// ---- the paints for Podracers
{
    const kept = {}, run = load(['podraceScene.js'], {window: {}, localStorage: {getItem: (k) => kept[k] || null, setItem: (k, v) => { kept[k] = v; }}, screen: {width: 1366, height: 768}});
    const sold = JSON.parse(fs.readFileSync(dir + '../../../../../../gemp-swccg-server/src/main/resources/looks.json', 'utf8')).filter((i) => i.kind === 'pod').map((i) => i.id);
    assert.deepStrictEqual(Array.from(run('Object.keys(PodraceScene.PAINTS)')).sort(), sold.sort(), 'what is sold can be painted');
    // One switch for the card tables and the races; whatever else the table keeps there stays
    const others = run('PodraceScene.othersLooks');
    assert.strictEqual(others(), true);
    kept.gempTableDisplay = JSON.stringify({kitchen: true, looks: false});
    assert.strictEqual(others(), false);
    assert.strictEqual(others(true), true);
    assert.deepStrictEqual(JSON.parse(kept.gempTableDisplay), {kitchen: true, looks: true, 'phone.looks': true});
}

// ---- rooms (#2018)
{
    const kept = {gempTableDisplay: JSON.stringify({kitchen: true})}, asked = [];
    const ajax = (request) => { asked.push(request); const r = {done(f) { request.ok = f; return r; }, fail(f) { request.bad = f; return r; }}; return r; };
    const Picker = load(['table/roomPicker.js'], {$: {ajax}, localStorage: {getItem: (k) => k in kept ? kept[k] : null, setItem: (k, v) => { kept[k] = v; }}})('RoomPicker');
    let drawn = 0;
    const p = new Picker('', () => drawn++);
    assert.strictEqual(p.room, 'kitchen', 'the old switch is remembered');
    asked[0].ok({room: ''});
    assert.strictEqual(p.room, 'kitchen', 'the account knows nothing yet: what the browser has stays');
    p.open(); p.open();
    assert.deepStrictEqual(asked.map((a) => a.type + a.url), ['GET/looks/room', 'GET/looks'], 'asked once');
    const room = (id, more) => Object.assign({id, kind: 'room', name: id, owned: false}, more);
    asked[1].ok({items: [room('room-kitchen', {free: true, owned: true}), room('room-tavern', {price: 1000}), {id: 'mat-hoth', kind: 'mat'}]});
    assert.ok(/1,000/.test(p.html()) && !/mat-hoth/.test(p.html()));
    // One with a price: a look around, which is neither kept nor told, and ends with the menu
    p.press('room-tavern');
    assert.deepStrictEqual([p.room, p.chosen, asked.length], ['room-tavern', 'room-kitchen', 2]);
    assert.ok(/Just looking[^]*merchant\.html#looks/.test(p.html()));
    p.close();
    assert.strictEqual(p.room, 'kitchen');
    p.press('');
    assert.deepStrictEqual([p.room, kept.gempRoom, asked[2].url, asked[2].data.item], ['convention', '', '/looks/wear', '']);
    // Written into the browser by hand: gone when the server says what there is
    kept.gempRoom = 'room-tavern';
    const q = new Picker('', () => {});
    q.open();
    asked[4].ok({items: [room('room-tavern', {price: 1000})]});
    assert.strictEqual(q.room, 'convention');
    // Every room that is sold can be drawn, and every scene and keepsake
    const at = dir + 'table/', rooms = fs.readFileSync(at + 'table3dRooms.js', 'utf8'), scenes = fs.readFileSync(at + 'victoryScenes.js', 'utf8');
    JSON.parse(fs.readFileSync(dir + '../../../../../../gemp-swccg-server/src/main/resources/looks.json', 'utf8')).forEach((i) => {
        if (i.kind === 'room' && i.id !== 'room-kitchen') assert.ok(rooms.includes('"' + i.id + '": {'), i.id);
        if (i.kind === 'scene') assert.ok(scenes.includes('"' + i.id + '": {'), i.id);
        if (i.kind === 'shelf') assert.ok(rooms.includes('    ' + i.id.slice(6) + ': (kit'), i.id);
    });
}

// ---- gifts
{
    const words = /GIFT_WORDS = List\.of\((.*?)\)/.exec(fs.readFileSync(dir + '../../../../../../gemp-swccg-server/src/main/java/com/gempukku/swccgo/looks/Looks.java', 'utf8'))[1].match(/\w+/g);
    const mine = load(['looksUi.js'], {window: {}})('LooksUi.GIFTS'), form = load(['feedback.js'], {playerNameText: (n) => n})('FeedbackForm');
    assert.deepStrictEqual(Object.keys(mine), words, 'the words of the shop are the server\'s');
    assert.deepStrictEqual(Object.assign({}, form.GIFTS), Object.assign({}, mine), 'who gets the gift reads what the other one chose');
    const say = (notice) => form.noticeText(Object.assign({kind: 'gift', from: 'Rey', words: 'suits'}, notice));
    assert.strictEqual(say({gift: {kind: 'mat', name: 'Hoth'}}), 'Rey gave you the table mat Hoth. "This one suits you."');
    assert.strictEqual(say({from: null, words: 'x'}), 'Somebody gave you a look. "Enjoy it!"');
    Object.values(JSON.parse(fs.readFileSync(dir + '../../../../../../gemp-swccg-server/src/main/resources/looks.json', 'utf8'))).forEach((i) => assert.ok(form.KINDS[i.kind], i.kind));

    // Whom I mute can't send me gifts: the server hears of each change once, also of those from before, and again when it did not answer
    const kept = {mutedUsers: JSON.stringify([{name: 'Jabba', reason: ''}])}, asked = [];
    const window = {localStorage: {getItem: (k) => k in kept ? kept[k] : null, setItem: (k, v) => { kept[k] = v; }}, location: {href: ''}};
    const run = load(['hall-muted-users/muted-user.functions.js'], {window, GEMP_SERVER: '', $: {ajax: (r) => asked.push(r)}});
    const told = () => asked.splice(0).map((r) => { assert.strictEqual(r.url, '/looks/refuse'); if (r.data.from !== 'lost') r.success(); return r.data.from + ' ' + r.data.on; });
    run('tellMutes')();
    assert.deepStrictEqual(told(), ['jabba true']);
    run('addMutedUser')({name: 'Greedo'});
    assert.deepStrictEqual(told(), ['greedo true']);
    run('addMutedUser')({name: 'lost'});
    assert.deepStrictEqual(told(), ['lost true']);
    run('removeMutedUser')('JABBA');
    assert.deepStrictEqual(told(), ['lost true', 'jabba false']);
}
console.log('looks passed');
