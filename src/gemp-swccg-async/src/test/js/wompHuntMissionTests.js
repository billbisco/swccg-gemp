// Womp Hunt mission state machine & 3D/2D separation tests (swccg-guild/work#1959).
const assert = require('assert');
const fs = require('fs');
const vm = require('vm');

const dir = process.argv[2];

function makeHarness(opts) {
    opts = opts || {};
    const store = Object.assign({}, opts.localStorage || {});
    const elements = {};
    const timeouts = [];
    let nextTimerId = 1;
    const ajaxCalls = [];

    function makeEl(id) {
        if (!elements[id]) {
            const classes = new Set();
            const children = [];
            const listeners = {};
            const attrs = {};
            const props = {};
            const style = {
                display: '',
                setProperty(k, v) { this[k] = v; }
            };
            const el = {
                id,
                style,
                _text: '',
                _html: '',
                _visible: id === 'intro',
                children,
                parentNode: null,
                className: '',
                classList: {
                    add(c) { classes.add(c); },
                    remove(c) { classes.delete(c); },
                    toggle(c, on) {
                        if (on === undefined) {
                            if (classes.has(c)) classes.delete(c); else classes.add(c);
                        } else if (on) classes.add(c); else classes.delete(c);
                    },
                    contains(c) { return classes.has(c); }
                },
                addEventListener(ev, fn) { (listeners[ev] = listeners[ev] || []).push(fn); },
                trigger(ev, e) { (listeners[ev] || []).forEach(fn => fn(e || { preventDefault() {}, stopPropagation() {} })); },
                setAttribute(k, v) { attrs[k] = String(v); },
                getAttribute(k) { return attrs[k]; },
                getBoundingClientRect() { return { left: 0, top: 0, width: 384, height: 832 }; },
                querySelector(sel) {
                    if (sel === 'b') return { textContent: '' };
                    return null;
                },
                querySelectorAll(sel) {
                    if (sel === '.draw') return children.slice();
                    return [];
                },
                appendChild(child) {
                    child.parentNode = el;
                    children.push(child);
                    return child;
                },
                removeChild(child) {
                    const idx = children.indexOf(child);
                    if (idx >= 0) children.splice(idx, 1);
                    child.parentNode = null;
                },
                get textContent() { return this._text; },
                set textContent(v) { this._text = String(v); },
                get innerHTML() { return this._html; },
                set innerHTML(v) { this._html = String(v); },
                _classes: classes,
                _attrs: attrs,
                _props: props
            };
            elements[id] = el;
        }
        return elements[id];
    }

    ['hunt', 'world', 'sky', 'hud', 'site', 'heavy-gun', 'heavy-meter', 'thrust-gun', 'thrust-meter',
     'gun-hint', 'hunt-options', 'hunt-audio', 'hunt-music', 'hunt-sfx', 'music-btn', 'sfx-btn',
     'music-volume', 'sfx-volume', 'clips', 'scene-fade', 'intro', 'mission-1', 'mission-2',
     'pilots', 'pick-rebel', 'pick-luke-pilot', 'pick-biggs', 'pilot-quote', 'pilot-next', 'pilot-back',
     'garage', 'pick-incom', 'pick-luke', 'ship-prev', 'ship-next', 'pick-blank-ship', 'garage-next', 'garage-back',
     'weapons', 'gun-prev', 'pick-standard', 'pick-empty', 'gun-next', 'weapons-go', 'weapons-back',
     'engineer', 'engineer-line', 'engineer-ok', 'tally', 'skip-open', 'lobby', 'over'].forEach(makeEl);

    function wrap(list) {
        const api = {
            bind(ev, fn) {
                ev.split(/\s+/).forEach(name => list.forEach(el => el.addEventListener(name, fn)));
                return api;
            },
            show() { list.forEach(el => { el._visible = true; el.style.display = 'block'; }); return api; },
            hide() { list.forEach(el => { el._visible = false; el.style.display = 'none'; }); return api; },
            addClass(cls) { cls.split(/\s+/).forEach(c => list.forEach(el => el.classList.add(c))); return api; },
            removeClass(cls) { cls.split(/\s+/).forEach(c => list.forEach(el => el.classList.remove(c))); return api; },
            toggleClass(cls, on) { list.forEach(el => el.classList.toggle(cls, on)); return api; },
            hasClass(cls) { return list.some(el => el.classList.contains(cls)); },
            text(v) {
                if (v === undefined) return list[0] ? list[0]._text : '';
                list.forEach(el => { el._text = String(v); });
                return api;
            },
            html(v) {
                if (v === undefined) return list[0] ? list[0]._html : '';
                list.forEach(el => { el._html = String(v); });
                return api;
            },
            empty() {
                list.forEach(el => { el.children.length = 0; el._html = ''; });
                return api;
            },
            prop(k, v) {
                if (v === undefined) return list[0] ? list[0]._props[k] : undefined;
                list.forEach(el => { el._props[k] = v; });
                return api;
            },
            attr(k, v) {
                if (v === undefined) return list[0] ? list[0].getAttribute(k) : undefined;
                list.forEach(el => el.setAttribute(k, v));
                return api;
            },
            val() { return api; }
        };
        return api;
    }

    const $ = function (sel) {
        if (sel === '<div>') {
            let t = '';
            return { text(v) { t = String(v); return { html() { return t; } }; } };
        }
        if (typeof sel === 'string') {
            const ids = sel.split(',').map(s => s.trim()).filter(s => s.startsWith('#')).map(s => s.slice(1));
            return wrap(ids.map(makeEl));
        }
        if (sel && sel.addEventListener) return wrap([sel]);
        return wrap([]);
    };
    $.ajax = function (req) {
        ajaxCalls.push(req);
        if (req.url && req.url.endsWith('/wompHunt/join') && req.success) req.success({});
        if (req.url && req.url.endsWith('/wompHunt/start') && req.success) req.success({});
    };

    const document = {
        getElementById(id) { return makeEl(id); },
        createElement(tag) { return makeEl('dyn-' + (nextTimerId++)); },
        addEventListener() {}
    };

    function FakeCanyon() {
        this.ok = opts.webgl !== false;
        this.openingOn = false;
        this.ratTemplate = opts.ratTemplateReady !== false ? { mock: true } : null;
        this.hits = 12;
        this.shots = 20;
        this.renderer = {};
        this.handoffCount = 0;
        this.released = false;
    }
    FakeCanyon.prototype.beginOpening = function () { this.openingOn = true; };
    FakeCanyon.prototype.endOpening = function () { this.openingOn = false; };
    FakeCanyon.prototype.resetForMission = function () { this.hits = 0; this.shots = 0; };
    FakeCanyon.prototype.releaseRats = function () { this.released = true; };
    FakeCanyon.prototype.beginHandoff = function () { this.handoffCount++; };
    FakeCanyon.prototype.snapshot = function () { return { heading: 0 }; };
    FakeCanyon.prototype.makeShip = function () { return {}; };

    function FakeFarms() {
        this.boost = 1;
        this.boostLock = false;
        this.thrusting = false;
        this.blown = false;
        this.hits = 0;
        this.shipHits = 0;
        this.shots = 0;
        this.lost = 0;
        this.people = new Array(20).fill({});
        this.rats = [{ down: false }];
    }
    FakeFarms.prototype.setRatTemplate = function () {};
    FakeFarms.prototype.attachShips = function () {};
    FakeFarms.prototype.arriveFromCanyon = function () {};
    FakeFarms.prototype.resize = function () {};
    FakeFarms.prototype.ratsLeft = function () { return this.rats.length; };

    function FakeScene(canvas) {
        this.canvas = canvas;
        this.canyon = opts.webgl !== false ? new FakeCanyon() : null;
        this.farms = null;
        this.mode = 'intro';
        this.w = 384;
        this.h = 832;
        this.clock = 0;
        this.heavyReadyAt = 0;
        this.gunMode = 'pneumatic';
        this.farmScore = false;
        this.modeHistory = ['intro'];
    }
    FakeScene.prototype.resize = function () {};
    FakeScene.prototype.start = function () {};
    FakeScene.prototype.setView = function (v) { this.view = v; };
    FakeScene.prototype.setMode = function (m) { this.mode = m; this.modeHistory.push(m); };
    FakeScene.prototype.worldAim = function () { return { x: 500, y: 250 }; };
    FakeScene.prototype.heavyReady = function () { return true; };
    FakeScene.prototype.setAutoFire = function () {};
    FakeScene.prototype.setGunMode = function (m) { this.gunMode = m; };
    FakeScene.prototype.fireHeavy = function () {};
    FakeScene.prototype.pointer = function () {};
    FakeScene.prototype.boom = function () {};

    const win = {
        addEventListener() {},
        matchMedia(q) { return { matches: !!opts.touch && q.includes('coarse') }; },
        innerWidth: opts.touch ? 384 : 1366,
        innerHeight: opts.touch ? 832 : 768
    };
    if (opts.touch) win.ontouchstart = null;

    const context = vm.createContext({
        console,
        $,
        document,
        window: win,
        navigator: { maxTouchPoints: opts.touch ? 5 : 0 },
        location: { search: opts.search !== undefined ? opts.search : '?matchId=ABCD', pathname: '/gemp-swccg/wompHunt.html', href: '' },
        localStorage: {
            getItem(k) { return Object.prototype.hasOwnProperty.call(store, k) ? store[k] : null; },
            setItem(k, v) { store[k] = String(v); }
        },
        GEMP_SERVER: '/gemp-swccg-server',
        GEMP_UI_ROOT: '/gemp-swccg/',
        WompHuntScene: FakeScene,
        WompHuntFarms: FakeFarms,
        setTimeout(fn, ms) {
            const id = nextTimerId++;
            timeouts.push({ id, fn, ms, cleared: false });
            return id;
        },
        clearTimeout(id) {
            timeouts.forEach(t => { if (t.id === id) t.cleared = true; });
        },
        setInterval() { return nextTimerId++; },
        clearInterval() {},
        Date
    });

    vm.runInContext(fs.readFileSync(dir + '/wompHunt.js', 'utf8'), context, { filename: 'wompHunt.js' });
    const page = vm.runInContext('new WompHuntPage().start()', context);

    function deliverPoll(body) {
        page.busy = false;
        page.poll();
        const req = ajaxCalls[ajaxCalls.length - 1];
        assert.strictEqual(req.url, '/gemp-swccg-server/wompHunt/state');
        req.success(body);
    }

    function flushTimeouts() {
        const batch = timeouts.splice(0, timeouts.length);
        batch.forEach(t => { if (!t.cleared) t.fn(); });
    }

    return { page, elements, store, deliverPoll, flushTimeouts, ajaxCalls };
}

// 1. Fresh account with matchId: Mission 1 -> handoff -> Mission 2 must NOT flip-flop back to 'fly'
{
    const h = makeHarness({ search: '?matchId=FRESH1', localStorage: {}, touch: true });
    assert.strictEqual(h.page.missionOpen(1), true);
    assert.strictEqual(h.page.missionOpen(2), false);
    assert.strictEqual(h.elements['heavy-meter'].style.display !== 'block', true, 'heavy-meter must be hidden during Mission Order');
    assert.strictEqual(h.elements['heavy-gun'].style.display !== 'block', true, 'heavy-gun must be hidden during Mission Order');
    assert.strictEqual(h.elements['gun-hint'].style.display !== 'block', true, 'gun-hint must be hidden during Mission Order');

    h.page.openPilots(1);
    h.page.pickPilot('luke');
    h.page.openGarage(1);
    h.page.pickShip('luke');
    h.page.openWeapons();
    h.page.launch(1);
    assert.strictEqual(h.page.scene.mode, 'opening');

    h.page.finishOpening();
    assert.strictEqual(h.page.scene.mode, 'fly');
    assert.strictEqual(h.elements['gun-hint']._text.toLowerCase().includes('right mouse'), false, 'touch device should not show mouse hint');

    // Simulate 4s until rats release, then 45s until handoff
    h.page.runClock = 4.0;
    h.page.tickMission();
    assert.strictEqual(h.page.ratsOut, true);
    h.page.fightClock = 44.9;
    h.page.tickMission();
    assert.strictEqual(h.page.scene.mode, 'handoff', 'Mission 1 should enter handoff at 45s');

    // Server poll arrives during handoff with started: true, server site 'Farm', and a legacy 2D clip!
    h.deliverPoll({
        matchId: 'FRESH1', host: 'BillBisco2', you: 'BillBisco2', seats: 1,
        started: true, over: false, traveling: false, site: 'Farm',
        players: [{ name: 'BillBisco2', score: 0, strikes: 1, fired: false }],
        npcs: [], pests: [],
        clips: [{ npc: 'Luke', destiny: 0, others: 3, ferocity: 3, defenderTotal: 2, eaten: true, until: Date.now() + 3000 }]
    });

    assert.strictEqual(h.page.scene.mode, 'handoff', 'poll() must NOT reset handoff back to fly (Mission 1/2 flip-flop bug)');
    assert.strictEqual(h.elements['clips'].children.length, 0, 'legacy 2D server clips must NOT render over 3D missions');
    assert.strictEqual(h.elements['site']._text.startsWith('Leaving Beggar'), true, 'poll() must NOT overwrite #site with server 2D wave');

    // Advance handoff to 4.4s -> enters Mission 2 (farms) cleanly
    h.page.handoffClock = 4.3;
    h.page.tickMission();
    assert.strictEqual(h.page.scene.mode, 'farms', 'handoff should transition cleanly to farms');
    assert.strictEqual(h.store['wompHuntMission1'], '1', 'completing Mission 1 unlocks Mission 2');

    // Another poll during farms must keep mode === 'farms'
    h.deliverPoll({
        matchId: 'FRESH1', host: 'BillBisco2', you: 'BillBisco2', seats: 1,
        started: true, over: false, traveling: false, site: 'Tatooine: Beggar\'s Canyon',
        players: [{ name: 'BillBisco2', score: 0, strikes: 2, fired: false }],
        npcs: [], pests: [], clips: []
    });
    assert.strictEqual(h.page.scene.mode, 'farms');

    // Back to Briefing after server started must stay in 'brief' and keep #intro visible
    h.page.openIntro();
    assert.strictEqual(h.page.scene.mode, 'brief');
    assert.strictEqual(h.elements['intro']._visible, true);
    h.deliverPoll({
        matchId: 'FRESH1', host: 'BillBisco2', you: 'BillBisco2', seats: 1,
        started: true, over: false, traveling: false, site: 'Farm',
        players: [{ name: 'BillBisco2', score: 0, strikes: 2, fired: false }],
        npcs: [], pests: [], clips: []
    });
    assert.strictEqual(h.page.scene.mode, 'brief', 'poll() must NOT hijack Back to Briefing');
    assert.strictEqual(h.elements['intro']._visible, true, 'poll() must NOT hide #intro after Back to Briefing');
}

// 2. Returning player picking Mission 2 directly: starts Farms only, stale timers cancelled on switch
{
    const h = makeHarness({ search: '?matchId=RET2', localStorage: { wompHuntMission1: '1' }, ratTemplateReady: false, touch: false });
    assert.strictEqual(h.page.missionOpen(2), true);
    h.page.openPilots(2);
    h.page.pickPilot('biggs');
    h.page.openGarage(2);
    h.page.pickShip('incom');
    h.page.openWeapons();
    h.page.launch(2);
    // Cancel by going back to intro and launching Mission 1 before ratTemplate finishes loading
    h.page.openIntro();
    h.page.launch(1);
    h.page.scene.canyon.ratTemplate = { mock: true };
    h.flushTimeouts();
    assert.strictEqual(h.page.scene.mode, 'opening', 'stale Mission 2 beginFarmsWhenReady timer must not hijack Mission 1');

    // Now launch Mission 2 cleanly with ratTemplate ready
    h.page.launch(2);
    assert.strictEqual(h.page.scene.mode, 'farms', 'Mission 2 should start farms directly');
    assert.strictEqual(h.elements['gun-hint']._text.toLowerCase().includes('right mouse'), true, 'desktop should keep mouse hint');
}

// 3. 2D fallback mode (no WebGL): poll drives fly + clips, and clicking a clip dismisses it
{
    const h = makeHarness({ search: '?matchId=FALLBACK2D', webgl: false });
    h.deliverPoll({
        matchId: 'FALLBACK2D', host: 'BillBisco2', you: 'BillBisco2', seats: 1,
        started: true, over: false, traveling: false, site: 'Tatooine: Beggar\'s Canyon',
        players: [{ name: 'BillBisco2', score: 0, strikes: 1, fired: false }],
        npcs: [], pests: [],
        clips: [{ npc: 'Luke', destiny: 0, others: 3, ferocity: 3, defenderTotal: 2, eaten: true, until: Date.now() + 3000 }]
    });
    assert.strictEqual(h.page.scene.mode, 'fly');
    assert.strictEqual(h.elements['clips'].children.length, 1, '2D fallback should still render clips');
    h.elements['clips'].children[0].trigger('click');
    assert.strictEqual(h.elements['clips'].children.length, 0, 'tapping a 2D clip should dismiss it');
}

console.log('wompHuntMissionTests: all assertions passed');
