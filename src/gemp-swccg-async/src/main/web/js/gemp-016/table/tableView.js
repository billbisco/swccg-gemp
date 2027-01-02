/**
 * The new table (ticket 1458, more seats #25): draws what TableModel says, and passes clicks to the original
 * page. TableLayout decides sizes and rows.
 *
 * Questions, dialogs, chat, clocks and settings stay the original's own elements, moved into place by newTable.css, so
 * the new table can never answer a question differently.
 */
class TableView {
    static TYPE = {CHARACTER: "character", CREATURE: "character", STARSHIP: "vehicle", VEHICLE: "vehicle", PODRACER: "vehicle", WEAPON: "weapon",
        DEVICE: "weapon", EFFECT: "effect", INTERRUPT: "effect", ADMIRALS_ORDER: "effect", EPIC_EVENT: "effect", JEDI_TEST: "effect", MISSION: "effect",
        DEFENSIVE_SHIELD: "shield", OBJECTIVE: "objective"};
    static BARE = .8;
    static CROWDED = 3;
    static STACK = 3; // from so many on, cards on a card are counted, and stacked ones become one line
    // Below this picture width the systems where nothing concerns me fold into tiles
    static LOW = 420;
    static COMFORT = {desktop: 44, phone: 36};

    constructor(ui, facts, settings, actions) {
        this.ui = ui;
        this.facts = facts;
        this.settings = settings;
        this.actions = actions;
        this.html = null;
        this.blocksHtml = null;
        this.plan = null;
        this.planFor = null;
        this.menuOpen = false;
        this.helpOpen = false; // in the menu's place
        this.sizes = {}; // set last, by name
        this.growing = {};
        this.fightShape = null;
        this.bigOpen = false; // in the help's place
        this.askingOpen = false; // when the game asks me
        this.hinted = null; // the first-time hint about it was read
        this.handOpen = false;
        this.stackOpen = null; // the card whose stack is spread out
        this.seatOpen = null;
        this.seatPointed = null; // the short strip the mouse is over
        this.reading = null; // the card enlarged now
        this.pressed = null;
        this.turned = false; // the enlarged card shows its other side
        this.result = null; // how the game ended
        this.watchesOn = false; // I am out, and chose to watch on
        this.widths = {}; // the size a plan ended at
        this.lifted = null; // the card under a finger
        this.moved = false; // a card was dragged: letting go is no click
        this.crowd = 0; // 0: everything is open, 1 to 3: see folds() and foldsPlace()
        this.systemOpen = {}; // what the player opened or closed by hand
        this.root = $("<div id='newTable'></div>");
        this.reader = $("<div id='newTableReader'></div>").appendTo(this.root);
        this.board = $("<div class='nt-board'></div>").appendTo(this.root);
        this.destiny = typeof DestinyReveal === "undefined" ? null : new DestinyReveal(this);
        this.scans = {}; // the cards shown with the whole scan: {address: true}
        // A card without a small picture shows its scan. Errors of pictures do not rise, so this listens on their way down
        this.board[0].addEventListener("error", (e) => { if (e.target.getAttribute("data-full")) this.useScan(e.target.getAttribute("data-full")); }, true);
        this.bind();
    }

    /** Which table this is, as in GameViews.LIST. */
    get id() {
        return "new";
    }

    static esc(text) {
        return String(text == null ? "" : text).replace(/[&<>"']/g, (c) => ({"&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"}[c]));
    }

    phone() {
        return this.settings.phone;
    }

    /** A phone held sideways: the question stands beside the table. It needs its width. */
    flat() {
        return this.phone() && window.innerWidth >= 440 && window.innerWidth > 1.2 * window.innerHeight;
    }

    /** Hardly any height, as a page made four times as large on a computer: the table keeps its least height, and the page scrolls. */
    low() {
        return this.phone() && !this.flat() && window.innerHeight < TableView.LOW;
    }

    /** More than two seats: every player has a number and a color of their own, the same on everybody's screen. */
    many() {
        return this.model.players.length > 2;
    }

    // ---- one card

    /**
     * Where the picture is on a card's image: left, top, right, bottom, as parts of the whole. What decides the size of
     * the picture is known from the card itself (a location that is not on its side is a system), so nothing changes
     * size when the facts arrive; they only choose which part of the card is shown.
     */
    static frame(card, facts) {
        if (card.horizontal) return [.115, .275, .885, .73];
        if (TableView.isSystem(card)) return [.09, .20, .91, .785];
        if (facts && facts.category === "OBJECTIVE") return [.142, .158, .858, .492];
        if (facts && / & /.test(facts.title)) return [.142, .165, .858, .499];
        return [.142, .298, .858, .632];
    }

    static isSystem(card) {
        return card.zone === "LOCATIONS" && !card.horizontal && !card.faceDown;
    }

    static ratio(card) {
        if (card.faceDown) return .714;
        if (!card.image) return 1.5;
        const f = TableView.frame(card, null);
        return (card.horizontal ? 490 / 350 : 350 / 490) * (f[2] - f[0]) / (f[3] - f[1]);
    }

    /**
     * The attributes of a card's picture. It is the small one (200 pixels) and loads when it is on the screen; where that is
     * too small, sharpen() brings the scan, which is then used everywhere.
     */
    source(url) {
        const small = typeof Card === "undefined" || this.scans[url] ? url : Card.thumbnailUrl(url);
        return small === url ? "loading='lazy' src='" + TableView.esc(url) + "'" : "loading='lazy' data-full='" + TableView.esc(url) + "' src='" + TableView.esc(small) + "'";
    }

    /** Once the table stands still: the scan for every picture on the screen that is shown larger than the small one allows. */
    sharpen() {
        this.board[0].querySelectorAll("img[data-full]").forEach((img) => {
            const url = img.getAttribute("data-full"), side = this.scans[url] ? 0 : Math.min(img.offsetWidth, img.offsetHeight);
            if (!side || !Card.isTooSmall(side))
                return;
            const box = img.getBoundingClientRect();
            if (box.bottom > 0 && box.right > 0 && box.top < window.innerHeight && box.left < window.innerWidth)
                Card.loadScan(url, () => this.useScan(url));
        });
    }

    useScan(url) {
        if (this.scans[url])
            return;
        this.scans[url] = true;
        this.actions.redraw();
    }

    picture(card, facts) {
        const source = this.source(card.image);
        if (!card.image)
            return "<div class='nt-pic nt-words'>" + TableView.esc(card.text || (facts && facts.title) || "Card") + "</div>";
        if (card.faceDown)
            return "<div class='nt-pic nt-back'><img " + source + " alt='Face-down card'></div>";
        const f = TableView.frame(card, facts), w = f[2] - f[0], h = f[3] - f[1];
        const unsure = !facts && !card.horizontal && !TableView.isSystem(card) && this.facts.pending(card.blueprintId);
        return "<div class='nt-pic' style='aspect-ratio:" + TableView.ratio(card).toFixed(3) + "'>" + (unsure ? "" : "<img alt='' " + source + " style='width:" + (100 / w).toFixed(2) + "%;height:"
            + (100 / h).toFixed(2) + "%;left:" + (-100 * f[0] / w).toFixed(2) + "%;top:" + (-100 * f[1] / h).toFixed(2) + "%'>") + "</div>";
    }

    attrs(card, facts, classes) {
        const name = facts ? facts.title + (facts.virtual ? " (V)" : "") : card.faceDown ? "Face-down card" : "Card";
        return " data-card='" + TableView.esc(card.id) + "' tabindex='0' role='button' aria-label='" + TableView.esc(name) + "' class='" + classes
            + (card.state ? " nt-" + card.state : "") + (card.lit ? " nt-lit" : "") + (card.foil && !card.faceDown ? " nt-foil" : "") + "'";
    }

    mark(facts) {
        return facts && facts.virtual ? "<span class='nt-v'>V</span>" : "";
    }

    /**
     * An attached card: a line with its name, which the top of the real card would be too small to show; while nothing is
     * known of the card, that top. What happened to it ("Captive") stands on a line of its own.
     */
    top(card) {
        const facts = this.facts.get(card.blueprintId), type = facts ? TableView.TYPE[facts.category] || "" : "";
        const known = !card.faceDown && (facts || this.facts.pending(card.blueprintId));
        return "<div" + this.attrs(card, facts, "nt-top" + (card.faceDown ? " nt-topback" : known ? " nt-named" + (type ? " nt-t-" + type : "") : "") + (card.horizontal ? " nt-tophoriz" : "")) + ">"
            + (known ? "<span class='nt-topname'>" + TableView.esc(facts ? facts.title : "") + "</span>" : "<img alt='' " + this.source(card.image) + ">") + this.notes(card) + this.mark(facts) + "</div>";
    }

    /** What lies on or in a card: the cards shown above it, and the ones that stay together as a stack until it is opened. */
    static parts(card) {
        const attached = card.attached || [], stacked = attached.filter((a) => /^STACKED/.test(a.zone));
        const open = stacked.length < TableView.STACK || stacked.some((a) => a.state === "can" || a.state === "picked");
        return {shown: open ? attached : attached.filter((a) => stacked.indexOf(a) < 0), stacked: open ? [] : stacked};
    }

    /** The stack as one line with its number. Opened, its cards lie side by side in a window (stackView). */
    stackLine(card, stacked) {
        const open = this.stackOpen === card.id;
        return "<button type='button' class='nt-stackline' data-stack='" + TableView.esc(card.id) + "' aria-expanded='" + open + "'><b>" + stacked.length + "</b><span> cards</span></button>"
            + (open ? "" : "<div class='nt-kept'>" + stacked.map((a) => this.top(a)).join("") + "</div>");
    }

    stackView(model) {
        if (this.stackOpen === null)
            return "";
        const card = TableModel.everyCard(model).find((c) => c.id === this.stackOpen), stacked = card ? TableView.parts(card).stacked : [];
        if (!stacked.length) {
            this.stackOpen = null;
            return "";
        }
        const facts = card.faceDown ? null : this.facts.get(card.blueprintId);
        return "<div class='nt-menu nt-stackview' role='dialog' aria-label='Stacked cards'><div class='nt-menuhead'><h2>" + stacked.length + " cards stacked" + (facts ? " on " + TableView.esc(facts.title) : "") + "</h2><button type='button' data-stack='" + TableView.esc(card.id) + "'>Close</button></div><div class='nt-spread'>"
            + stacked.map((a) => this.full(a)).join("") + "</div></div>";
    }

    /** My card that I marked: always ask me about it, or never. */
    asking(card) {
        const passing = this.model.passing, me = this.model.players.find((p) => p.mine), value = passing && !card.faceDown && me && card.owner === me.id ? passing.marks[String(card.blueprintId).replace(/ai$/, "")] : null;
        return value ? "<i class='nt-ask nt-ask-" + value.toLowerCase() + "' title='" + (value === "ALWAYS" ? "Always asks you about this card" : "Never asks you about this card") + "'>" + (value === "ALWAYS" ? "!" : "&ndash;") + "</i>" : "";
    }

    /** What happened to this card: "Hit", "Missing", ... Long words are set smaller, so that they fit the card. */
    notes(card) {
        return this.asking(card) + (card.notes || []).map((n) => "<span class='nt-note' style='--n:" + n.length + "'>" + TableView.esc(n) + "</span>").join("");
    }

    /**
     * Face-down stacks of several players on one card (bluff cards of a team): each player's together, with their number
     * and how many they are.
     */
    stacks(attached) {
        const down = attached.filter((a) => a.faceDown), owners = this.many() ? this.model.players.filter((p) => down.some((a) => a.owner === p.id)) : [];
        if (owners.length < 2)
            return attached.map((a) => this.top(a)).join("");
        return attached.filter((a) => !a.faceDown).map((a) => this.top(a)).join("") + "<div class='nt-stacks'>" + owners.map((p) => {
            const own = down.filter((a) => a.owner === p.id);
            return "<div class='nt-stack nt-s" + this.color(p) + "' title='" + TableView.esc(p.name) + ": " + own.length + "'><div class='nt-stackof'>" + this.badge(p) + "<b>" + own.length + "</b></div>" + own.map((a) => this.top(a)).join("") + "</div>";
        }).join("") + "</div>";
    }

    unit(card, extra) {
        const facts = this.facts.get(card.blueprintId);
        const type = facts ? TableView.TYPE[facts.category] || "" : "";
        const color = this.colorOf(card.owner), on = TableView.parts(card), count = on.shown.length;
        return "<div class='nt-unit" + (extra || "") + (card.faceDown ? " nt-unitback" : card.large ? " nt-oversized" : "") + "'>" + (on.stacked.length ? this.stackLine(card, on.stacked) : "") + this.stacks(on.shown)
            + "<div" + this.attrs(card, facts, "nt-card" + (type ? " nt-t-" + type : "") + (color == null ? "" : " nt-o" + color)
                + (card.sideways ? " nt-sideways" : "") + (card.inverted && card.zone !== "LOCATIONS" ? " nt-inverted" : "")) + ">"
            + this.picture(card, facts) + this.mark(facts)
            + (count >= TableView.STACK ? "<i class='nt-count' title='" + count + " cards on it'>" + count + "</i>" : "")
            + this.notes(card) + "</div></div>";
    }

    /** A whole card, as in the hand. */
    full(card, extra) {
        const facts = this.facts.get(card.blueprintId);
        return "<div" + this.attrs(card, facts, "nt-handcard" + (extra || "") + (card.large && !card.faceDown ? " nt-oversized" : "")) + "><img alt='' " + this.source(card.image) + ">" + this.asking(card) + this.mark(facts) + "</div>";
    }

    // ---- my hand

    /** A large card has a place of its own in the hand, which a fan has not. */
    fanned() {
        const choice = this.id === "3d" ? "fan3d" : "fan";
        return this.settings.get(choice) && !this.model.hand.concat(this.model.extra).some((c) => c.large);
    }

    /** In a fan the card's place stays still and only its face is turned and raised, so that it cannot flicker under the mouse. */
    hand(model) {
        if (!this.fanned())
            return model.hand.map((c) => this.full(c)).join("");
        const n = model.hand.length;
        if (!model.hand.some((c) => String(c.id) === this.raised))
            this.raised = null;
        return model.hand.map((card, i) => {
            const facts = this.facts.get(card.blueprintId), at = TableLayout.fanPlace(i, n, this.fanRows || 1);
            return "<div" + this.attrs(card, facts, "nt-handcard" + (String(card.id) === this.raised ? " nt-raised" : "")) + " style='--f:" + at.f + "'><div class='nt-face'><img alt='' " + this.source(card.image) + ">" + this.asking(card) + this.mark(facts) + "</div></div>"
                + (at.ends ? "<i class='nt-fanend'></i>" : "");
        }).join("");
    }

    /** With a finger the cards of a fan are narrow: the first tap lifts one out, the second one uses it. True: this was the first. */
    lifts(id) {
        const before = this.raised;
        this.raised = this.touching && this.fanned() && this.model.hand.some((c) => String(c.id) === String(id)) ? String(id) : null;
        return this.raised !== null && this.raised !== before;
    }

    // Two players: mine is the first color. More: a seat has the same color and number for everybody.
    color(player) {
        return this.many() ? player.index % 8 : player.mine ? 0 : 1;
    }

    colorOf(id) {
        const player = this.model.players.find((p) => p.id === id);
        return player ? this.color(player) : null;
    }

    /** While the game asks which player: what makes the strip or group of one of them the answer. */
    choice(player, place) {
        const battle = this.model.battleChoice;
        if (battle && battle.kind === "battle" && (!place || place.index === battle.locationIndex) && battle.options.some((o) => o.players.indexOf(player.id) >= 0))
            return " data-enemy='" + player.index + "' aria-pressed='" + this.isEnemy(player.id) + "'";
        return this.model.choice && this.model.choice.indexOf(player.id) >= 0 ? " data-pick='" + player.index + "'" : "";
    }

    badge(player) {
        return this.many() ? "<i class='nt-num nt-s" + this.color(player) + "'>" + player.number + "</i>" : "";
    }

    /** The title a player chose (#2003), beside the name in their strip. */
    titleTag(player) {
        return player.title ? "<small class='nt-title'>" + TableView.esc(player.title) + "</small>" : "";
    }

    /** The player's table mat (#2003), quiet behind their strip. */
    mat(player) {
        return player.mat ? " style='background-image:linear-gradient(90deg,rgba(18,22,27,.72),rgba(18,22,27,.3)),url(" + TableView.esc(player.mat) + ")'" : "";
    }

    /** A Podrace of a big game in one line: everybody's total, and what the server says about the next destiny and the end. */
    race(race) {
        if (!race)
            return "";
        const who = (p) => this.badge(p) + "<b>" + TableView.esc(p.name) + "</b>";
        const words = (players, one, more) => players.length ? "<span class='nt-racenote'>" + (players.length > 1 ? more : one) + " " + players.map(who).join(" ") + "</span>" : "";
        return "<div class='nt-race' data-key='race' role='status'><strong>Podrace</strong>" + (race.racers.length ? race.racers.map((p) => "<span class='nt-racer nt-s" + this.color(p) + (race.winners.indexOf(p) >= 0 ? " nt-racewon" : "") + "'>" + who(p) + "<b class='nt-racetotal'>" + TableView.esc(p.race) + "</b></span>").join("") : "<span>Nobody has a total yet</span>")
            + (race.winners.length ? words(race.winners, "Winner:", "Winners:") + words(race.losers, "Loser:", "Losers:") : words(race.next, "Next destiny: control phase of", "Next destiny: control phase of")) + "</div>";
    }

    /** Which team this player is in, where the strips are not in sight; empty without teams. */
    teamTag(player) {
        return player.teamName ? "<em class='nt-teamtag'>" + player.teamName + "</em>" : "";
    }

    /** The tag among these players: only when they are of several teams does it tell something. */
    tagFor(players) {
        return players.some((p) => p.team !== players[0].team) ? (p) => this.teamTag(p) : () => "";
    }

    // ---- a player's strip

    /** Life Force as the rules count it: also frozen Force, destiny being drawn and a sabacc hand. */
    life(player) {
        const number = (key) => parseInt((player.piles[key] || {}).count, 10) || 0;
        return number("reserve") + number("force") + number("used") + (parseInt(player.frozen, 10) || 0) + (player.piles.destiny ? 1 : 0) + (parseInt(player.sabaccHand, 10) || 0);
    }

    /** The back of this player's cards, once one is seen, for the hand. */
    back(player) {
        const card = Object.keys(player.piles).map((key) => player.piles[key]).find((c) => c.faceDown);
        return card && Number(player.handSize) > 0 ? "<img alt='' " + this.source(card.image) + ">" : "";
    }

    pile(player, key, label, count) {
        const card = player.piles[key];
        const number = card ? card.count || count || "" : count || "0";
        const face = card
            ? "<div" + this.attrs(card, card.faceDown ? null : this.facts.get(card.blueprintId), "nt-pilecard") + "><img alt='' " + this.source(card.image) + "></div>"
            : "<div class='nt-pilecard nt-empty'></div>";
        // Where the pile's top card is not drawn (a phone), its number shows it
        return "<div class='nt-pile nt-p-" + key + "'" + (card && !card.faceDown ? " data-look='" + TableView.esc(card.id) + "'" : "") + ">" + face + "<b>" + TableView.esc(number) + "</b><span>" + label + "</span></div>";
    }

    /**
     * level: "full" is the whole strip; "medium" and "small" are for many players and show less until they are pointed
     * at or tapped. Every card is in the strip at every level, so one that can be chosen is never out of reach.
     */
    seat(player, level) {
        const life = this.life(player);
        const stat = (value, label, more) => "<div class='nt-stat" + (more || "") + "'><b>" + TableView.esc(value) + "</b><span>" + label + "</span></div>";
        const out = player.outOfPlay && player.outOfPlay !== "0"
            ? "<button type='button' class='nt-out' data-out='" + player.index + "'><b>" + TableView.esc(player.outOfPlay) + "</b><span>Out</span></button>" : "";
        const inFight = this.model.fight && this.model.fight.sides.some((s) => s.player === player || (s.parties || []).some((p) => p.player === player));
        const cards = player.side.concat(Object.keys(player.piles).map((k) => player.piles[k]));
        const small = level !== "full", open = small && (this.seatOpen === player.id || this.seatPointed === player.id) && !this.model.choice && !this.model.battleChoice; // an open strip would cover its neighbors
        const chosen = (c) => c.state === "can" || c.state === "picked";
        const pick = cards.some((c) => chosen(c) || (c.attached || []).some(chosen));
        // On a phone only the time has room beside the name, or three dots in a game without clocks
        const choosing = player.choosing ? "<em class='nt-choosing-now'" + (this.phone() ? " aria-label='Choosing'" : "") + ">" + (this.phone() ? player.choosing.clock || "..." : ("Choosing " + player.choosing.clock).trim()) + "</em>" : "";
        const name = this.badge(player) + "<b>" + TableView.esc(player.name) + "</b>" + this.titleTag(player) + (this.phone() && choosing ? choosing : small && player.gone ? "<em>Out</em>" : small && player.turn ? "<em class='nt-turnword'>Turn</em>" : "")
            + (small && player.side.length ? "<i class='nt-sidecount' title='On their side of the table'>" + player.side.length + (player.side.length === 1 ? " card" : " cards") + "</i>" : "");
        let words = [player.gone ? "Out of the game" : "", player.turn ? "Taking a turn" : "", this.many() && player.near && !player.mine ? "Your team" : "", player.deck].filter(Boolean).join(", ");
        // Somebody who only watches looks from the place they tap
        const watch = this.model.spectator && !player.mine ? " data-watch='" + player.index + "'" : "";
        if (this.model.spectator && player.mine) words = ["You look from here", words].filter(Boolean).join(", ");
        const button = small || watch !== "";
        const html = "<div" + this.choice(player) + watch + (watch ? " title='Look at the table from this place'" : "") + " class='nt-seat nt-lv-" + level + " nt-s" + this.color(player) + (player.turn ? " nt-turn" : "") + (open ? " nt-open" : "") + (pick ? " nt-pick" : "") + (player.gone ? " nt-gone" : "") + (choosing ? " nt-asks" : "") + "'" + this.mat(player) + ">"
            + (watch ? "<button type='button' class='nt-who' aria-label='Look at the table from the place of " + TableView.esc(player.name) + "'>" : small ? "<button type='button' class='nt-who' data-seat='" + player.index + "' aria-expanded='" + (this.seatOpen === player.id) + "'>" : "<div class='nt-who'>") + "<div class='nt-name'>" + name + "</div>" + (this.phone() ? "" : choosing) + "<span>" + TableView.esc(words) + "</span>" + (player.clock.text ? "<i class='nt-clock nt-" + (player.clock.level || "calm") + "'>" + TableView.esc(player.clock.text) + "</i>" : "") + (button ? "</button>" : "</div>")
            + "<div class='nt-numbers'>" + stat(player.generation || "0", "Per turn", " nt-more") + stat(life, "Life")
            + (player.race !== "" && !this.model.race ? stat(player.race, "Race") : "") + (player.politics !== "" ? stat(player.politics, "Politics") : "") + "</div>"
            + "<div class='nt-piles'><div class='nt-pile nt-p-hand'><div class='nt-pilecard nt-handback'>" + this.back(player) + "</div><b>" + TableView.esc(player.handSize || "0") + "</b><span>Hand</span></div>"
            + this.pile(player, "reserve", "Reserve") + (player.piles.frozen ? this.pile(player, "frozen", "Frozen") : "") + this.pile(player, "force", "Force") + this.pile(player, "used", "Used") + this.pile(player, "lost", "Lost")
            + (player.piles.destiny && !inFight ? this.pile(player, "destiny", "Destiny", "1") : "") + out + "</div>"
            + "<div class='nt-side'>" + player.side.map((c) => this.unit(c)).join("") + "</div></div>";
        return small ? "<div data-key='slot " + player.index + "' class='nt-slot nt-slot-" + level + "'>" + html + "</div>" : html;
    }

    /** All hands: each other player's hand, face up, under that player's strip. */
    otherHands(model) {
        if (!model.otherHand || !model.otherHand.length)
            return "";
        const owners = [];
        model.otherHand.forEach((card) => { if (owners.indexOf(card.owner) < 0) owners.push(card.owner); });
        return owners.map((owner) => {
            const player = model.players.find((p) => p.id === owner);
            const name = player ? player.name : owner;
            return "<div class='nt-otherhand'><span>" + TableView.esc(name) + "</span>" + model.otherHand.filter((card) => card.owner === owner).map((card) => this.full(card)).join("") + "</div>";
        }).join("");
    }

    /** Fewer players get more room each; mine is always whole, and always at the bottom. */
    seats(model) {
        const me = model.players.filter((p) => p.mine), team = model.players.filter((p) => p.near && !p.mine), others = TableModel.seated(model.players).filter((p) => !p.near);
        const level = (n) => n <= 1 ? "full" : n <= 3 ? "medium" : "small";
        const strips = (players, size) => players.map((p) => this.seat(p, size)).join("");
        const label = (player) => player && player.teamName ? "<div class='nt-teamname'><span>" + player.teamName + "</span></div>" : "";
        // A team of opponents: its strips side by side in one frame with its name
        const framed = (players, size) => players.filter((p, i) => i === 0 || p.team !== players[i - 1].team).map((first) => {
            const own = players.filter((p) => p.team === first.team);
            return "<div class='nt-teambox nt-m" + own.length + "' data-key='team " + first.team + "' role='group' aria-label='" + first.teamName + "'>" + label(first) + "<div class='nt-teamrow'>" + strips(own, size) + "</div></div>";
        }).join("");
        const row = (players, size, extra) => !players.length ? "" : "<div class='nt-seats nt-n" + players.length + (extra || "") + (players[0].teamName && !players[0].near ? " nt-teams" : "") + "'>"
            + (players[0].teamName && !players[0].near ? framed(players, size) : strips(players, size)) + "</div>";
        const near = this.phone() ? (team.length ? "<div class='nt-teambox nt-yours' data-key='team mine'>" + label(team[0]) + "<div class='nt-yourrows'>" + row(team, "small", " nt-team") + row(me, "full") + "</div></div>" : row(me, "full"))
            : "<div class='nt-seats nt-mine'>" + label(team[0]) + team.map((p) => this.seat(p, "small")).join("") + me.map((p) => this.seat(p, "full")).join("") + "</div>";
        return {far: row(others, level(others.length)), near: near};
    }

    // ---- locations

    icons(facts) {
        if (!facts || facts.category !== "LOCATION")
            return "";
        const bars = (n, side) => n > 0 ? "<span class='nt-icons nt-" + side + "' title='" + n + " " + side + " side Force icons'>" + "<i></i>".repeat(Math.min(n, 6)) + "</span>" : "";
        return bars(facts.darkIcons, "dark") + bars(facts.lightIcons, "light");
    }

    group(group, side, key, place) {
        const n = group.cards.length, power = group.power === "" || group.power == null ? "" : TableView.esc(group.power);
        const seat = " nt-s" + this.color(group.player);
        const across = [2, 3, 4, 5, 6].map((most) => "--c" + most + ":" + TableLayout.across(n, most)).join(";");
        const cards = "<div class='nt-group' style='" + across + "'>" + group.cards.map((c) => this.unit(c)).join("") + "</div>";
        if (this.many())
            return n === 0 ? "" : "<div" + this.choice(group.player, place) + " data-key='" + TableView.esc("group " + key + " " + group.player.index) + "' class='nt-player" + seat + "' title='" + TableView.esc(group.player.name) + "'><div class='nt-chip'>" + this.badge(group.player) + (power ? "<b class='nt-total'>" + power + "</b>" : "") + "</div>" + cards + "</div>";
        const total = power === "" ? "" : "<div class='nt-total" + seat + "'>" + power + "</div>";
        return side === "near" ? cards + total : total + cards;
    }

    half(place, side) {
        return "<div class='nt-half nt-half-" + side + "'>" + place.groups.filter((g) => g.near === (side === "near")).map((g) => this.group(g, side, TableView.placeKey(place), place)).join("") + "</div>";
    }

    static isBare(place) {
        return place.groups.every((g) => g.cards.length === 0) && !place.fight;
    }

    site(place) {
        const shown = place.cards.length ? place.cards[place.cards.length - 1] : null;
        // A location converted by another stays under it, so it is drawn as a card top.
        const covered = place.cards.slice(0, -1).map((c) => this.top(c)).join("");
        return covered + (shown ? this.unit(shown) : "") + this.icons(shown ? this.facts.get(shown.blueprintId) : null);
    }

    location(place) {
        const shown = place.cards.length ? place.cards[place.cards.length - 1] : null;
        // The fight has its own large display, with this location in it; its place in the system stays marked.
        if (this.fought(place))
            return "<div" + TableView.placeAttr(place) + " class='nt-place nt-away'><div class='nt-half'></div><div class='nt-site'>" + TableView.esc(place.fight) + "</div><div class='nt-half'></div></div>";
        const folded = this.foldsPlace(place, this.crowd), cards = this.half(place, "far") + this.half(place, "near");
        if (folded)
            return "<div" + TableView.placeAttr(place) + " class='nt-place nt-bare nt-place-folded" + (/ nt-(can|picked)['"]/.test(cards) ? " nt-pick" : "") + "'><div class='nt-half'><button type='button' class='nt-tilechips' data-system='" + TableView.esc(TableView.placeKey(place)) + "' aria-expanded='false'>"
                + this.chips([place]) + "</button><div class='nt-kept'>" + cards + "</div></div><div class='nt-site'>" + this.site(place) + "</div><div class='nt-half'></div></div>";
        const again = this.canFoldAgain(place, this.crowd) ? "<button type='button' class='nt-fold-again' data-system='" + TableView.esc(TableView.placeKey(place)) + "' aria-expanded='true'>Fold</button>" : "";
        return "<div" + TableView.placeAttr(place) + " class='nt-place" + (TableView.isBare(place) ? " nt-bare" : "") + (shown && TableView.isSystem(shown) ? " nt-system" : "") + "'>"
            + this.half(place, "far") + "<div class='nt-site'>" + again + this.site(place) + "</div>" + this.half(place, "near") + "</div>";
    }

    /** A battle here is asked about, or somebody here may be chosen: the cards have to be seen, and tapped. With many such places they stay folded and marked. */
    askedAbout(place) {
        if (this.model.battleChoice != null && this.model.battleChoice.locationIndex === place.index)
            return true;
        const can = (c) => c.state === "can" || c.state === "picked" || (c.attached || []).some(can);
        const here = (p) => p.groups.some((g) => g.cards.some(can));
        return here(place) && this.model.locations.filter(here).length <= TableView.UNFOLD;
    }

    fought(place) {
        return this.model.fight != null && this.model.fight.index === place.index;
    }

    /** Locations of one system together, in the order the server keeps them. */
    static systems(locations) {
        const groups = [];
        locations.forEach((place) => {
            const group = groups.find((g) => g.name === place.system);
            if (group) group.places.push(place);
            else groups.push({name: place.system, places: [place]});
        });
        return groups;
    }

    /** The server names ships and vehicles by code (HOME_ONE); their sites carry the real name before the colon. */
    systemName(group) {
        if (!group.name)
            return "Other locations";
        const top = group.places[0].cards[group.places[0].cards.length - 1];
        const title = top && this.facts.get(top.blueprintId) ? this.facts.get(top.blueprintId).title : "";
        if (!/^[A-Z0-9_]+$/.test(group.name))
            return group.name;
        return title.indexOf(":") > 0 ? title.split(":")[0] : group.name.toLowerCase().replace(/_/g, " ").replace(/\b[a-z]/g, (c) => c.toUpperCase());
    }

    /**
     * With too much on the table for readable pictures some systems fold into tiles: first those without a card of mine
     * or my team and without two opponents facing each other, then all without ours. A tap opens or folds any of them.
     */
    folds(group, crowd) {
        if (crowd === 0 || group.places.some((p) => this.fought(p) || this.askedAbout(p)))
            return false;
        if (this.systemOpen[group.name] !== undefined)
            return !this.systemOpen[group.name];
        const there = (place, near) => place.groups.filter((g) => g.near === near && g.cards.length > 0);
        if (group.places.some((p) => there(p, true).length > 0))
            return false;
        return crowd > 1 || !group.places.some((p) => there(p, false).some((g) => g.player.team !== there(p, false)[0].player.team));
    }

    /** The last step: in the open systems, a location without a card of mine or my team shows who is there, not their cards. */
    foldsPlace(place, crowd) {
        if (crowd < TableView.CROWDED || this.fought(place) || this.askedAbout(place) || TableView.isBare(place) || !place.cards.length)
            return false;
        const open = this.systemOpen[TableView.placeKey(place)];
        return open === undefined ? !place.groups.some((g) => g.near && g.cards.length) : !open;
    }

    /** A single location the player opened by hand says how to fold it again. */
    canFoldAgain(place, crowd) {
        return crowd >= TableView.CROWDED && place.cards.length > 0 && !this.fought(place) && this.systemOpen[TableView.placeKey(place)] === true;
    }

    static placeAttr(place) {
        return " data-key='" + TableView.esc(TableView.placeKey(place)) + "'";
    }

    static placeKey(place) {
        return "location " + (place.cards.length ? place.cards[place.cards.length - 1].id : "at " + place.index);
    }

    chips(places) {
        return this.presence({places: places}).map((a) => "<span class='nt-tilechip nt-s" + this.color(a.player) + "'>" + this.badge(a.player) + "<b>" + a.power + "</b></span>").join("");
    }

    /** The systems as they stand on the table: the ones where nobody is, and the folded ones, share the first item. */
    items(crowd) {
        const groups = TableView.systems(this.model.locations);
        const folded = groups.filter((g) => this.folds(g, crowd));
        const bare = this.opening || crowd > 0 ? [] : groups.filter((g) => g.places.length <= 2 && g.places.every((p) => TableView.isBare(p)));
        const stack = folded.length ? folded : bare.length > 1 ? bare : [];
        return (stack.length ? [{quiet: true, groups: stack}] : []).concat(groups.filter((g) => stack.indexOf(g) < 0).map((g) => ({quiet: false, groups: [g]})));
    }

    /** Who is in this system, and the power they have in it. */
    presence(group) {
        const all = [];
        group.places.forEach((p) => p.groups.filter((g) => g.cards.length).forEach((g) => {
            let own = all.find((a) => a.player === g.player);
            if (!own) all.push(own = {player: g.player, power: 0});
            own.power += Number(g.power) || 0;
        }));
        return all;
    }

    block(group, crowd) {
        const folded = this.folds(group, crowd), name = TableView.esc(this.systemName(group));
        const places = "<div class='nt-places'>" + group.places.map((p) => this.location(p)).join("") + "</div>";
        if (crowd === 0)
            return "<div data-key='" + TableView.esc("system " + group.name) + "' class='nt-block'><h3>" + name + "</h3>" + places + "</div>";
        const pick = folded && / nt-(can|picked)['"]/.test(places);
        const chips = folded ? this.chips(group.places) : "";
        return "<div data-key='" + TableView.esc("system " + group.name) + "' class='nt-block" + (folded ? " nt-folded" : "") + (pick ? " nt-pick" : "") + "'" + (folded ? " data-system='" + TableView.esc(group.name) + "' aria-expanded='false'" : "") + "><h3><button type='button' class='nt-fold' data-system='" + TableView.esc(group.name) + "' aria-expanded='" + !folded + "'>"
            + name + "</button></h3>" + (chips ? "<div class='nt-tilechips'>" + chips + "</div>" : "") + places + "</div>";
    }

    /** How many lines stand above a card: the cards on it, their words, and the stack. */
    lines(card) {
        const on = TableView.parts(card);
        return on.shown.reduce((sum, a) => sum + 1 + (a.notes || []).length, on.stacked.length ? 1 : 0);
    }

    /** The same systems as numbers, for TableLayout. */
    measure(group, crowd) {
        if (this.folds(group, crowd))
            return {name: this.systemName(group), folded: true, chips: this.presence(group).length, places: []};
        const unit = (card, scale) => ({ratio: TableView.ratio(card) * (card.faceDown ? 2 : 1), tops: this.lines(card), notes: (card.notes || []).length, scale: (scale || 1) * (card.large && !card.faceDown ? 2 : 1)});
        return {name: this.systemName(group), places: group.places.map((p) => {
            if (this.fought(p))
                return {far: [], near: [], site: {ratio: 2, tops: 0, scale: .1}, least: 74};
            if (this.foldsPlace(p, crowd)) {
                const chips = this.presence({places: [p]}).length;
                return {far: [], near: [], site: unit(p.cards[p.cards.length - 1], TableView.BARE), above: (p.cards.length - 1) * 14 + Math.ceil(chips / 2) * 19 + 6, least: chips > 1 ? 88 : 46};
            }
            const shown = p.cards[p.cards.length - 1], bare = TableView.isBare(p);
            const side = (near) => p.groups.filter((g) => g.near === near && g.cards.length).map((g) => g.cards.map((c) => unit(c)));
            return {far: side(false), near: side(true), above: p.cards.slice(0, -1).length * 14 + (this.canFoldAgain(p, crowd) ? (this.phone() ? 34 : 24) : 0),
                site: shown ? Object.assign(unit(shown, (bare || TableView.isSystem(shown)) && !this.opening ? TableView.BARE : 1)) : {ratio: 2, tops: 0, scale: 1}};
        })};
    }

    // ---- a fight

    fightSide(side, fight, last) {
        const player = side.player, aside = side.aside || [];
        const number = (value, label, more) => value === "" || value == null ? "" : "<div class='nt-fnumber" + (more || "") + "'><b>" + TableView.esc(value) + "</b><span>" + label + "</span></div>";
        const main = {Battle: "Power", Attack: "Power", Sabacc: "Total"}[fight.kind] || "Total";
        const plural = (n, one, more) => Number(n) === 1 ? one : more;
        const numbers = number(side.total, main, " nt-fmain") + number(side.damage, "Damage left", " nt-fbad")
            + number(side.attrition, side.immune ? "Attrition left (immune)" : "Attrition left", side.immune ? "" : " nt-fbad")
            + number(side.draws, fight.kind === "Battle" ? plural(side.draws, "Battle destiny", "Battle destinies") : "Destiny to draw")
            + number(side.toPower, "Destiny to power") + number(side.toAttrition, "Destiny to attrition") + (player ? this.drawnNumbers([player]) : "")
            + (fight.kind === "Sabacc" && !side.cards.length && Number(side.held) > 0 ? number(side.held, plural(side.held, "Card in hand", "Cards in hand")) : "");
        const drawn = player && player.piles.destiny ? "<div class='nt-fdestiny'>" + this.full(player.piles.destiny) + "<span>Destiny</span></div>" : "";
        const head = "<div class='nt-fhead'><div class='nt-fname'>" + (player ? this.badge(player) + "<b>" + TableView.esc(player.name) + "</b>" + this.teamTag(player) : "<b>" + TableView.esc(side.role) + "</b>")
            + (player && side.role ? "<span>" + side.role + "</span>" : "") + "</div>" + numbers + "</div>";
        const cards = "<div class='nt-fcards'>" + (fight.kind === "Sabacc" ? side.cards.map((c) => this.full(c)).join("") : "<div class='nt-fgroup'>" + side.cards.map((c) => this.unit(c)).join("") + "</div>") + drawn + this.asideCards(aside) + "</div>";
        return "<div class='nt-fside " + (last ? "nt-fnear" : "nt-ffar") + (player ? " nt-s" + this.color(player) : "") + "'>" + (last ? cards + head : head + cards) + "</div>";
    }

    /** What was drawn in this fight: it stays when the cards are gone. Of several players each has their own, in their color. */
    drawnNumbers(players) {
        const drawn = this.destiny ? [].concat(...players.map((p) => this.destiny.of(p.id).map((d) => Object.assign({player: p}, d)))) : [];
        return drawn.map((d) => "<div class='nt-fnumber nt-fdrawn'><b>" + (players.length > 1 ? this.badge(d.player) : "") + TableView.esc(d.text) + "</b><span>" + TableView.esc(d.type.replace(/^(.)/, (c) => c.toUpperCase())) + " drawn</span></div>").join("");
    }

    asideCards(cards) {
        return cards.length ? "<div class='nt-fasides'><span>Not taking part</span><div class='nt-group'>" + cards.map((c) => this.unit(c)).join("") + "</div></div>" : "";
    }

    /** How much of the table a fight takes, 1 to 4: by its larger side, most with several players on one, and never less than before in the same fight. */
    fightShare(fight) {
        const most = Math.max.apply(null, fight.sides.map((s) => s.cards.length + (s.player && s.player.piles.destiny ? 1 : 0)));
        const share = fight.several && fight.sides.some((s) => s.parties.length > 1) ? 4 : fight.kind === "Sabacc" || most > 4 ? 3 : most > 2 ? 2 : 1, key = fight.kind + fight.index;
        this.share = {key: key, share: this.share && this.share.key === key ? Math.max(share, this.share.share) : share};
        return this.share.share;
    }

    fight(fight) {
        if (!fight) {
            this.share = null;
            return "";
        }
        const place = fight.index == null ? null : this.model.locations[fight.index];
        const shown = place && place.cards.length ? this.facts.get(place.cards[place.cards.length - 1].blueprintId) : null;
        const rest = (fight.rest || []).map((s) => "<div class='nt-player nt-s" + this.color(s.player) + "'>" + (this.many() ? "<div class='nt-chip'>" + this.badge(s.player) + "</div>" : "") + "<div class='nt-group'>" + s.aside.map((c) => this.unit(c)).join("") + "</div></div>").join("");
        return "<section class='nt-fight-panel nt-fight-" + fight.kind.split(" ")[0].toLowerCase() + " nt-share" + this.fightShare(fight) + "'><h3>" + fight.kind + (shown ? " at " + TableView.esc(shown.title) : "") + (fight.several ? this.whoseGo(fight) : "") + "</h3><div class='nt-fbody" + (fight.several ? " nt-several" : "") + "'>"
            + fight.sides.map((s, i) => (fight.several ? this.severalSide(s, i === fight.sides.length - 1) : this.fightSide(s, fight, i === fight.sides.length - 1)) + (i === 0 && place ? "<div class='nt-fsite'><div class='nt-site'>" + this.site(place) + "</div>"
                + (rest ? "<div class='nt-frest'><span>Not taking part</span>" + rest + "</div>" : "") + "</div>" : "")).join("") + "</div></section>";
    }

    /** A side of several players: its totals, then everybody with their cards, their part of the power and the battle destinies their cards add. */
    severalSide(side, last) {
        const number = (value, label, more) => value === "" || value == null ? "" : "<div class='nt-fnumber" + (more || "") + "'><b>" + TableView.esc(value) + "</b><span>" + label + "</span></div>";
        const names = side.parties.map((p) => "<span class='nt-fwho nt-s" + this.color(p.player) + "'>" + this.badge(p.player) + "</span>").join("");
        const paying = side.damage !== "" || side.attrition !== "";
        // One team on the side: its name in front; of several, each player's own
        const one = side.parties.every((p) => p.player.team === side.parties[0].player.team);
        const head = "<div class='nt-fhead" + (side.go ? " nt-go" : "") + (paying ? " nt-paying" : "") + "'><div class='nt-fname'><b>" + side.role + "</b>" + names + (one ? this.teamTag(side.parties[0].player) : "") + "</div>" + number(side.total, "Power", " nt-fmain")
            + number(side.damage, "Damage left", " nt-fbad") + number(side.attrition, side.immune ? "Attrition left (immune)" : "Attrition left", side.immune ? "" : " nt-fbad")
            + number(side.draws, Number(side.draws) === 1 ? "Battle destiny" : "Battle destinies", " nt-fdraws") + number(side.toPower, "Destiny to power") + number(side.toAttrition, "Destiny to attrition") + this.drawnNumbers(side.parties.map((p) => p.player)) + "</div>";
        const state = {turn: "Now", acted: "Acted", passed: "Passed"};
        const parties = side.parties.map((p) => {
            const drawn = p.player.piles.destiny ? "<div class='nt-fdestiny'>" + this.full(p.player.piles.destiny) + "<span>Destiny</span></div>" : "";
            return "<div class='nt-party nt-s" + this.color(p.player) + (p.turn === "turn" ? " nt-now" : "") + "' data-key='party " + p.player.index + "'><div class='nt-chip'>" + this.badge(p.player) + "<strong>" + TableView.esc(p.player.name) + "</strong>"
                + (p.power === "" ? "" : "<b class='nt-part'>" + TableView.esc(p.power) + "</b>") + (one ? "" : this.teamTag(p.player)) + (p.joined ? "<em>Helps</em>" : "") + (state[p.turn] ? "<em class='nt-did-" + p.turn + "'>" + state[p.turn] + "</em>" : "") + "</div>"
                + "<div class='nt-fgroup'>" + p.cards.map((c) => this.unit(c)).join("") + drawn + "</div>" + (p.added === "" ? "" : "<div class='nt-added'><b>+" + TableView.esc(p.added) + "</b> battle " + (Number(p.added) === 1 ? "destiny" : "destinies") + "</div>") + this.asideCards(p.aside) + "</div>";
        }).join("");
        const cards = "<div class='nt-fcards nt-parties'>" + parties + "</div>";
        return "<div class='nt-fside " + (last ? "nt-fnear" : "nt-ffar") + "'>" + (last ? cards + head : head + cards) + "</div>";
    }

    /** Whose move it is in the weapons segment. */
    whoseGo(fight) {
        const now = [].concat(...fight.sides.map((s) => s.parties || [])).find((p) => p.turn === "turn");
        return now ? "<em class='nt-whosego'>" + (now.player.mine && !this.model.spectator ? "Your move" : TableView.esc(now.player.name) + "'s move") + "</em>" : "";
    }

    // ---- whom to battle, and whether to help

    /** Chosen so far. A new question starts with nobody. */
    isEnemy(id) {
        const key = this.model.battleChoice.key;
        if (!this.enemies || this.enemies.key !== key)
            this.enemies = {key: key, ids: []};
        return this.enemies.ids.indexOf(id) >= 0;
    }

    /** Players who are in every choice together, a team, are switched together. */
    toggleEnemy(id) {
        const options = this.model.battleChoice.options, on = !this.isEnemy(id);
        const same = (other) => options.every((o) => (o.players.indexOf(id) >= 0) === (o.players.indexOf(other) >= 0));
        const together = this.model.players.map((p) => p.id).filter(same);
        this.enemies.ids = this.enemies.ids.filter((e) => together.indexOf(e) < 0).concat(on ? together : []);
    }

    powerThere(ids) {
        const place = this.model.locations[this.model.battleChoice.locationIndex];
        return ids.reduce((sum, id) => sum + (Number(((place ? place.groups : []).find((g) => g.player.id === id) || {}).power) || 0), 0);
    }

    battleQuestion(model) {
        const ask = model.battleChoice;
        if (!ask)
            return "";
        const me = (model.players.find((p) => p.mine) || {}).id;
        const badges = (ids) => ids.map((id) => model.players.find((p) => p.id === id)).filter(Boolean).map((p) => this.badge(p)).join("");
        const sides = (ours, theirs) => "<span class='nt-sums'><span>" + badges(ours) + "<b>" + this.powerThere(ours) + "</b></span> against <span>" + badges(theirs) + "<b>" + (theirs.length ? this.powerThere(theirs) : "?") + "</b></span></span>";
        const frame = (inside) => "<div class='nt-whom' role='group' aria-label='A battle' data-key='whom'><div class='nt-what'>" + model.choiceText + "</div>" + inside + "</div>";
        if (ask.kind === "join")
            return frame("<div class='nt-answers'>" + ask.options.map((o, i) => "<button type='button' class='nt-answer nt-help-" + (o.side || "none") + "' data-battle='" + i + "'><strong>" + TableView.esc(o.label) + "</strong>"
                + sides(ask.attackers.concat(o.side === "attackers" ? [me] : []), ask.defenders.concat(o.side === "defenders" ? [me] : [])) + "</button>").join("") + "</div>");
        const place = model.locations[ask.locationIndex];
        const who = TableModel.seated(model.players).filter((p) => ask.options.some((o) => o.players.indexOf(p.id) >= 0));
        const tag = this.tagFor(who);
        const chosen = who.map((p) => p.id).filter((id) => this.isEnemy(id));
        const matches = (o) => o.players.length === chosen.length && o.players.every((id) => chosen.indexOf(id) >= 0);
        const go = chosen.length ? ask.options.findIndex(matches) : -1, cancel = ask.options.findIndex((o) => !o.players.length);
        return frame("<div class='nt-answers" + (who.length > 3 ? " nt-many" : "") + "'>" + who.map((p) => {
            const cards = (((place || {}).groups || []).find((g) => g.player === p) || {cards: []}).cards.length;
            return "<button type='button' class='nt-answer nt-toggle nt-s" + this.color(p) + "' data-enemy='" + p.index + "' aria-pressed='" + this.isEnemy(p.id) + "'><strong>" + this.badge(p) + TableView.esc(p.name) + tag(p) + "</strong><span class='nt-facts'><span><b>" + this.powerThere([p.id])
                + "</b> Power</span><span><b>" + cards + "</b> " + (cards === 1 ? "Card" : "Cards") + "</span></span></button>";
        }).join("") + "</div><div class='nt-sumline'>Power " + sides([me], chosen) + "</div><div class='nt-decide'><button type='button' data-battle='" + go + "'" + (go < 0 ? " disabled" : "") + ">Battle</button>"
            + (cancel >= 0 ? "<button type='button' data-battle='" + cancel + "'>Cancel</button>" : "") + "</div>");
    }

    // ---- "whom?"

    /**
     * The game asks which player. Their strips and cards glow and are answers; here they stand once more in one place, with
     * the numbers the choice depends on.
     */
    whom(model) {
        if (!model.choice)
            return "";
        const count = (player, key) => (player.piles[key] || {}).count || "0";
        const place = this.placeNamed(model);
        const tag = this.tagFor(model.players.filter((p) => model.choice.indexOf(p.id) >= 0));
        const answers = TableModel.seated(model.players).filter((p) => model.choice.indexOf(p.id) >= 0).map((p) => {
            const there = place ? (place.groups.find((g) => g.player === p) || {}).power : "";
            const fact = (value, label) => "<span><b>" + TableView.esc(value) + "</b> " + label + "</span>";
            return "<button type='button' class='nt-answer nt-s" + this.color(p) + "' data-pick='" + p.index + "'><strong>" + this.badge(p) + TableView.esc(p.name) + tag(p) + "</strong><span class='nt-facts'>"
                + fact(this.life(p), "Life") + fact(p.handSize || "0", "Hand") + fact(count(p, "reserve"), "Reserve") + (there === "" || there == null ? "" : fact(there, "Power there")) + "</span></button>";
        }).join("");
        return "<div class='nt-whom' role='group' aria-label='Choose a player' data-key='whom'><div class='nt-what'>" + model.choiceText + "</div><div class='nt-answers" + (model.choice.length > 3 ? " nt-many" : "") + "'>" + answers + "</div></div>";
    }

    /** The location the question names, when it is on the table. */
    placeNamed(model) {
        const named = /value=["']([^"']+)["']/.exec(model.choiceText);
        return named ? model.locations.find((place) => place.cards.length && place.cards[place.cards.length - 1].blueprintId === named[1]) : null;
    }

    // ---- the whole table

    /** What the marks mean, in one screen. Only shown when asked for. */
    help() {
        const touch = this.touching || this.phone(), bar = (n) => "<i class='nt-hbar nt-s" + n + "'></i>";
        const rows = [
            [this.many() ? this.model.players.slice(0, 3).map((p) => this.badge(p)).join("") : bar(0) + bar(1), this.many() ? "Every player has a number and a color, the same for everybody." : this.model.spectator ? "The player below is gold, the other one violet." : "You are gold, your opponent is violet."],
            [bar(0), "The bar under a card: its owner's color."],
            ["<b class='nt-htotal nt-s0'>12</b>", "Total power of a player's cards at that place."],
            ["<i class='nt-hicon nt-hdark'></i><i class='nt-hicon nt-hlight'></i>", "Force icons of a location: red is Dark, blue is Light."],
            ["<b class='nt-hv'>V</b>", "A virtual card: its text is not the first printed one."],
            ["<b class='nt-hnote'>Hit</b>", "What happened to a card."],
            ["<i class='nt-hframe nt-hcan'></i>", "Green frame: you can choose this. White: chosen. Yellow: in use now."],
            ["<i class='nt-htops'></i>", "Names above a card: what is on it, or aboard. From three on, a number counts them."],
            ["<b class='nt-htile'>7 cards</b>", "Cards stacked on a card. " + (touch ? "Tap" : "Click") + " it to see them."],
            ["<b class='nt-htile'>Hoth +</b>", "A small tile: a folded system, so that the rest is larger. " + (touch ? "Tap" : "Click") + " it to open."],
            ["<i class='nt-hstripe'></i>", "Card color (off at first): gray people, blue ships and vehicles, green weapons and devices, red effects, light blue shields, violet objectives."],
            [touch ? "Tap" : "Mouse", touch ? "Tap a card to enlarge it; hold it for its details; hold and move it to put it elsewhere." : "Point at a card to enlarge it, Shift for its other side; right-click for its details; drag to put it elsewhere."]
        ].concat(touch ? [] : [["Keys", "Tab to go from card to card, Enter to choose, Shift+Enter for details, Shift+arrows to move a card, Esc to close."]]);
        return "<div class='nt-menu nt-help' role='dialog' aria-label='What the marks mean'><div class='nt-menuhead'><h2>What the marks mean</h2><button type='button' data-tool='help'>Back</button></div>" + (this.many() ? "<button type='button' class='nt-biglink' data-tool='big'>How big games work</button>" : "") + "<dl>"
            + rows.map((row) => "<div><dt>" + row[0] + "</dt><dd>" + row[1] + "</dd></div>").join("") + "</dl></div>";
    }

    /** "How big games work", the same words as in the hall, after the rules this table has chosen. */
    bigGames() {
        const list = (title, lines) => lines.length ? (title ? "<h3>" + title + "</h3>" : "") + "<ul>" + lines.map((line) => "<li>" + TableView.esc(line) + "</li>").join("") + "</ul>" : "";
        return "<div class='nt-menu nt-help' role='dialog' aria-label='How big games work'><div class='nt-menuhead'><h2>How big games work</h2><button type='button' data-tool='big'>Back</button></div>"
            + (this.model.tableRules ? "<h3>Rules of this table</h3>" + BigGames.rulesHtml(this.model.tableRules) : "") + list(this.model.tableRules ? "In general, unless the table has other rules" : "In general", BigGames.HOW) + "</div>";
    }

    // ---- when the game asks me

    /**
     * The control: what the game does now, in words, and how often it passed for me. A press opens the choices, or stops
     * a pass in advance. On a phone it is a line of its own; there a game for two that asks every time has none, the menu
     * under Display leads to the choices.
     */
    askingControl(model) {
        const passing = model.passing;
        if (!passing || (this.phone() && !this.many() && !passing.on))
            return "";
        const stops = passing.next || passing.until !== "NONE";
        return "<div class='nt-asks-me'><button type='button' class='nt-askstate" + (stops ? " nt-passing" : "") + "' data-tool='" + (passing.next ? "asknext" : stops ? "passstop" : "asking") + "'" + (stops ? "" : " aria-expanded='" + this.askingOpen + "'") + " title='" + (stops ? "Press to stop" : "When the game asks you") + "'><span>" + passing.words + "</span>"
            + (stops ? "<em>Stop</em>" : "") + "</button>" + (stops && this.phone() ? "<button type='button' class='nt-askmore' data-tool='asking' aria-label='When the game asks you'>...</button>" : "")
            + (passing.count ? "<button type='button' class='nt-passed' data-tool='asking'>" + (this.phone() ? "Passed: " : "Passed for you: ") + passing.count + "</button>" : "") + "</div>";
    }

    /** The choices, the marked cards, and what was passed. */
    askingPanel(model) {
        const passing = model.passing, esc = TableView.esc;
        if (!this.askingOpen || !passing)
            return "";
        const title = (card) => esc(card.title || (this.facts.get(card.card) || {}).title || card.card);
        const quick = (tool, on, label) => "<button type='button' data-tool='" + tool + "' aria-pressed='" + on + "'>" + label + "</button>";
        const could = (card) => "<span class='nt-could'>" + title(card) + (passing.marks[card.card] === "ALWAYS" ? "<em>Always asks</em>" : "<button type='button' data-mark='ALWAYS " + esc(card.card) + "'>Always ask</button>") + "</span>";
        return "<div class='nt-menu nt-help nt-askpanel' role='dialog' aria-label='When the game asks you'><div class='nt-menuhead'><h2>When the game asks you</h2><button type='button' data-tool='asking'>Close</button></div>"
            + "<div class='nt-quick'>" + quick("passturn", passing.until === "TURN", "Pass until my next turn") + quick("passphase", passing.until === "PHASE", "Pass this phase") + quick("asknext", passing.next, "Ask me next") + "</div>"
            + "<h3>On other players' turns</h3><div class='nt-presets'>" + passing.presets.map((p) => "<button type='button' data-preset='" + p.value + "' aria-pressed='" + (p.value === passing.preset) + "'><b>" + p.label + "</b><span>" + p.about + "</span></button>").join("") + "</div>"
            + "<p>You are always asked when you must choose something.</p>"
            + (passing.cards.length ? "<h3>Cards you marked</h3><ul class='nt-marked'>" + passing.cards.map((c) => "<li><span>" + title(c) + ": <b>" + (c.value === "ALWAYS" ? "always ask" : "never ask") + "</b></span><button type='button' data-mark='" + (c.kept ? "FORGET " : "KEEP ") + esc(c.card) + "' aria-pressed='" + (c.kept === true) + "'>Later games too</button><button type='button' data-mark='NONE " + esc(c.card) + "'>Remove</button></li>").join("") + "</ul>" : "")
            + (passing.count ? "<h3>Passed for you: " + passing.count + "</h3><ul class='nt-passlist'>" + passing.passed.map((p) => "<li><div>" + esc(p.what) + (p.times > 1 ? " <i>" + p.times + " times</i>" : "") + "</div>" + (p.could || []).map(could).join("") + "</li>").join("") + "</ul>" : "") + "</div>";
    }

    /** Said once, in the first big game: that the game passes for me, and where to change it. */
    askingHint(model) {
        const passing = model.passing;
        if (!passing || !this.many() || passing.preset === "EVERY_TIME" || this.askingOpen || this.hinted === true)
            return "";
        if (this.hinted === null) {
            try { this.hinted = window.localStorage.getItem("gempPassingHint") !== null; } catch (e) { this.hinted = true; }
            if (this.hinted) return "";
        }
        return "<div class='nt-news nt-passhint' data-key='passhint' role='note'><div><b>The game passes for you</b><span>With this many players it asks you only when a move concerns you: you are attacked, drained or targeted, or it is your battle. You can change that at any time.</span></div><button type='button' data-tool='hintchange'>Change</button><button type='button' data-tool='hintread'>OK</button></div>";
    }

    readHint() {
        this.hinted = true;
        try { window.localStorage.setItem("gempPassingHint", "1"); } catch (e) { /* once for this page */ }
    }

    menu() {
        const choices = DisplaySettings.offered(this.id).map((c) => "<button type='button' data-choice='" + c.key + "' aria-pressed='" + this.settings.get(c.key) + "'>" + c.label + "</button>").join("");
        const views = this.actions.views();
        if (this.helpOpen)
            return this.bigOpen && this.many() ? this.bigGames() : this.help();
        return "<div class='nt-menu'><div class='nt-menuhead'><h2>Table and display</h2></div>" + (views.length > 1 ? "<div class='nt-views'>" + views.map((v) => "<button type='button' data-view='" + v.id + "' aria-pressed='" + (v.id === this.id) + "'>" + v.label + "</button>").join("") + "</div>" : "")
            + "<button type='button' class='nt-biglink' data-tool='help'>What the marks mean</button>"
            + (this.model.passing ? "<button type='button' class='nt-biglink' data-tool='asking'>When the game asks you</button>" : "") + "<div class='nt-choices'>" + choices + (window.GempHotkeys ? "<button type='button' data-tool='hotkeys'>Hotkeys</button>" : "") + (this.ui.rulesKnown ? "<button type='button' data-tool='rules'>Game rules</button>" : "") + "</div></div>";
    }

    /** The end of the game, or that I am out of it while the others play on: what happened, and the way to the hall. */
    news(model) {
        this.result = model.result || this.result; // the log grows on; the result stays
        const me = model.spectator ? null : model.players.find((p) => p.mine), many = model.players.length > 2;
        const name = (id) => TableView.esc((model.players.find((p) => p.id === id) || {name: id}).name);
        // A guest has no hall: it would only say that they are not signed in
        const hall = this.ui.replayMode ? "" : "<button type='button' data-tool='hall'>" + (this.ui.guestMode ? "New game" : "Back to the hall") + "</button>";
        let title, more, order = "", buttons = hall;
        if (this.result) {
            const winners = this.result.winners, won = me != null && winners.indexOf(me.id) >= 0;
            const who = winners.map(name).join(" and ");
            title = won && !this.ui.replayMode ? (winners.length > 1 ? "Your team won" : "You won") : who + (winners.length > 1 ? " win" : " wins") + " the game";
            order = (this.result.order || []).length < 2 ? "" : "<ol class='nt-order' aria-label='Order of finish'>" + this.result.order.map((place) => "<li>" + place.map((p) =>
                "<b>" + name(p.id) + "</b>" + (p.out ? " <i>" + TableView.esc(p.out) + "</i>" : "")).join(" and ") + "</li>").join("") + "</ol>";
            if (many && me && !this.ui.replayMode)
                buttons = "<button type='button' data-tool='again'>Play again</button>" + hall;
            more = (won && !this.ui.replayMode && winners.length > 1 ? who + ": " : "") + TableView.esc(me && !many && !this.ui.replayMode ? TableModel.why(this.result.reason, won) : this.result.reason.charAt(0).toLowerCase() + this.result.reason.slice(1));
        } else if (many && me && me.gone && !this.watchesOn && !this.ui.replayMode) {
            title = "You are out of the game";
            more = model.players.some((p) => p.near && !p.mine && !p.gone) ? "Your team plays on; if it wins, you win too." : "The others play on.";
            buttons = "<button type='button' data-tool='watch'>Watch on</button>" + hall;
        } else
            return "";
        return "<div class='nt-news' data-key='news' role='status'><div><b>" + title + "</b><span>" + more + "</span>" + order + "</div>" + buttons + "</div>";
    }

    /** "Waiting for p4 and p5": one line where my own question would stand. */
    waiting(model) {
        if (!model.waits || model.asked || model.boxed || model.choice || model.battleChoice)
            return "";
        const names = model.waits.map((w) => TableView.esc(w.id)), shown = names.slice(0, 3), more = names.length - 3;
        const list = more > 0 ? shown.join(", ") + " and " + more + " more" : shown.length > 1 ? shown.slice(0, -1).join(", ") + " and " + shown[shown.length - 1] : shown[0];
        return "<strong class='nt-waiting'>Waiting for " + list + "</strong>";
    }

    /** The phase, and with several others whose it is: "p3's turn: Deploy". */
    whoseTurn(model) {
        const said = /^(.*) \(turn #\d+\)$/.exec(model.phase), player = model.players.find((p) => p.turn);
        if (!said || !player || !this.many())
            return TableView.esc(model.phase);
        return (player.mine && !model.spectator ? "Your turn" : TableView.esc(player.name) + "'s turn") + ": " + TableView.esc(said[1]);
    }

    /** Pressed while a question waits: that one is passed as well, where it may be. On my own turn a pass would end my phase. */
    passNow() {
        const me = this.model.players.find((p) => p.mine), pass = $("#Pass", this.ui.alertButtons || document.createElement("div"));
        if (me && !me.turn && pass.length)
            pass.click();
    }

    /** An open strip lies over its neighbors: not while one of them is an answer, or has a card that is. A click still opens it. */
    coversChoice() {
        const chosen = (c) => c.state === "can" || c.state === "picked" || (c.attached || []).some(chosen);
        return this.model.choice != null || this.model.battleChoice != null
            || this.model.players.some((p) => !p.mine && p.side.concat(Object.keys(p.piles).map((k) => p.piles[k])).some(chosen));
    }

    /**
     * On a phone the open hand covers the table. A new question closes it when only other cards can be chosen, and opens it
     * when nothing but cards of the hand can be the answer. After that it stays as the player wants it.
     */
    handForQuestion(model) {
        const can = (c) => c.state === "can" || c.state === "picked" || (c.attached || []).some(can);
        const inHand = model.hand.concat(model.extra).filter(can), all = TableModel.everyCard(model).filter(can);
        const fighting = model.fight != null;
        if (fighting && !this.wasFighting && this.phone())
            this.handOpen = false; // a battle begins: that is what there is to see
        this.wasFighting = fighting;
        const key = this.ui.pendingDecisionId == null ? null : this.ui.pendingDecisionId + " " + (all.length > 0);
        if (!this.phone() || key === null || key === this.handAsked)
            return;
        this.handAsked = key;
        if (!inHand.length) // other cards, or answers to press: with the phone on its side the hand would cover them
            this.handOpen = false;
        else if (inHand.length === all.length && !$("button", this.ui.alertButtons || document.createElement("div")).length) {
            this.handOpen = true;
            if (this.settings.get("log")) this.settings.toggle("log");
        }
    }

    draw(model) {
        this.model = model;
        if (this.destiny) this.destiny.see(model);
        this.handForQuestion(model);
        if (this.coversChoice()) this.seatPointed = null; // also when the mouse has been there since before the question
        this.facts.want(TableModel.everyCard(model).filter((c) => !c.faceDown).map((c) => c.blueprintId));
        this.opening = model.locations.every((p) => TableView.isBare(p)); // nobody anywhere yet: the locations are the table
        const stack = this.stackView(model); // first: it knows whether that stack is still there
        const other = model.other.concat(model.sabacc);
        const loose = other.length ? "<div class='nt-loose'><h3>Other cards</h3><div class='nt-group'>" + other.map((c) => this.unit(c)).join("") + "</div></div>" : "";
        const extra = model.extra.length ? "<div class='nt-extra'><span>Also possible</span>" + model.extra.map((c) => this.full(c)).join("") + "</div>" : "";
        const hand = model.spectator ? "" : this.hand(model);
        const otherHand = this.otherHands(model);
        const seats = this.seats(model);
        const far = otherHand ? "<div class='nt-far'>" + seats.far + otherHand + "</div>" : seats.far;
        const html = far + (this.news(model) || this.askingHint(model)) + this.race(model.race) + "<div class='nt-middle'>" + this.fight(model.fight) + "<div class='nt-table'><div class='nt-blocks' data-keep='1'></div>" + loose + "</div></div>" + seats.near
            + "<div class='nt-foot" + (model.hand.concat(model.extra).some((c) => c.large) ? " nt-bighand" : "") + "'><div class='nt-tools'><button type='button' data-tool='menu' aria-expanded='" + this.menuOpen + "'>Display</button>"
            + "<button type='button' data-tool='log' aria-pressed='" + this.settings.get("log") + "'>Chat</button><button type='button' data-tool='hand'" + (model.hand.concat(model.extra).some((c) => c.state === "can" || c.state === "picked") ? " class='nt-handpick'" : "") + " aria-pressed='" + this.handOpen + "'>Hand " + model.hand.length + "</button>"
            + (window.Feedback && !model.spectator && !this.ui.replayMode && !this.ui.lookCheckMode && !model.result ? "<button type='button' class='nt-flag' data-tool='flag' title='Flag this moment: something looks wrong' aria-label='Flag this moment'>&#9873;</button>" : "")
            + "<button type='button' class='nt-last' data-tool='log' aria-label='" + TableView.esc(("Chat and log. " + (model.last || "")).trim()) + "' title='" + TableView.esc(model.last) + "'><b title='" + TableView.esc(model.phase) + "'>" + this.whoseTurn(model) + (model.question.text ? " <i class='nt-clock nt-" + (model.question.level || "calm") + "' title='Time for this question'>" + TableView.esc(model.question.text) + "</i>" : "") + "</b><span>" + this.waiting(model) + TableView.esc(model.last) + "</span></button>" + this.askingControl(model) + "</div><div class='nt-hand'>" + extra + hand + "</div><div class='nt-asking'>" + this.waiting(model) + "</div></div>" + this.whom(model) + this.battleQuestion(model) + (this.menuOpen ? this.menu() : "") + this.askingPanel(model) + stack;
        const body = $("body");
        this.large = this.isLarge(model);
        body.toggleClass("nt-fan", this.fanned());
        const line = this.askingControl(model) !== "";
        body.toggleClass("nt-large", this.large).toggleClass("nt-askline", line).toggleClass("nt-watching", model.spectator);
        DisplaySettings.CHOICES.forEach((c) => body.toggleClass("nt-show-" + c.key, this.settings.get(c.key)));
        body.toggleClass("nt-flat", this.flat()).toggleClass("nt-low", this.low()).toggleClass("nt-phone", this.phone()).toggleClass("nt-handopen", this.handOpen).toggleClass("nt-asked", model.asked).toggleClass("nt-boxed", model.boxed).toggleClass("nt-waits", this.waiting(model) !== "")
            .toggleClass("nt-choosing", model.choice != null || model.battleChoice != null).toggleClass("nt-seats-many", model.players.length > 2).toggleClass("nt-fighting", model.fight != null).toggleClass("nt-opening", this.opening).toggleClass("nt-replaying", this.ui.replayMode === true);
        // A window with cards that is open while a phone is turned gets its cards placed again
        const shape = [this.phone(), window.innerWidth, window.innerHeight].join();
        if (this.phone() && shape !== this.shape && this.ui.cardActionDialog && this.ui.cardActionDialog.dialog("isOpen"))
            this.ui.arbitraryDialogResize(false);
        this.shape = shape;
        this.root.attr("data-ground", model.background).toggleClass("nt-foils", model.foil !== "");
        this.root[0].style.setProperty("--nt-foil", model.foil ? "url('" + model.foil + "')" : "none");
        const focus = this.focused();
        if (html !== this.html) {
            this.html = html;
            TablePatch.patch(this.board[0], html);
        }
        this.fitQuestion();
        this.followLog();
        this.fitHand();
        this.fitOtherHands();
        const table = (planNow) => {
            if (!this.fit(planNow)) {
                this.tableLater = setTimeout(() => table(true), 0);
                return;
            }
            this.showLifted();
            this.showChoices();
            this.keepFocus(focus);
            this.keepReader();
            clearTimeout(this.sharpening);
            this.sharpening = setTimeout(() => this.sharpen(), 500);
        };
        // A fight and a new plan of the table are laid out one after the other, so that the page is free in between
        const fight = this.fightShape;
        this.fitFight();
        clearTimeout(this.tableLater);
        if (fight === this.fightShape) table(this.blocksHtml == null);
        else this.tableLater = setTimeout(() => table(true), 0);
    }

    /**
     * A new question: when something that can be chosen is outside of what its part of the table shows, that part is
     * scrolled to it, once for each question. What the closed hand of a phone has is told by its button.
     */
    showChoices() {
        const choices = Array.from(this.board[0].querySelectorAll(".nt-can")).filter((e) => e.offsetParent !== null);
        const key = choices.map((e) => e.getAttribute("data-card") || e.getAttribute("data-pick") || e.getAttribute("data-enemy")).join() + this.model.asked;
        if (key === this.choicesShown)
            return;
        this.choicesShown = key;
        const scrolled = (e) => {
            let moved = false;
            for (let box = e.parentElement; box && box !== this.root[0]; box = box.parentElement) {
                if (!/auto|scroll/.test(getComputedStyle(box).overflowY))
                    continue;
                const seen = box.getBoundingClientRect(), card = e.getBoundingClientRect();
                const by = card.bottom > seen.bottom ? Math.min(card.bottom - seen.bottom + 4, card.top - seen.top) : card.top < seen.top ? card.top - seen.top - 4 : 0;
                if (Math.abs(by) > 1) { box.scrollTop += by; moved = true; }
            }
            return moved;
        };
        choices.some(scrolled);
    }

    /** What has the keyboard, so that it still has it after the drawing. */
    focused() {
        const element = document.activeElement;
        return element && this.board[0].contains(element) ? {element: element, target: this.target(element)} : null;
    }

    keepFocus(focus) {
        if (!focus || document.activeElement === focus.element)
            return;
        const element = this.board[0].contains(focus.element) ? focus.element
            : focus.target ? this.find(focus.target.name, focus.target.value) : null;
        if (element)
            element.focus({preventScroll: true});
    }

    /** The enlarged card goes when its card has left the table, and follows when that card is turned over. */
    keepReader() {
        if (this.reading === null)
            return;
        if (this.find("data-card", this.reading.id))
            this.read(this.reading.id, this.reading.x);
        else
            this.closeReader();
    }

    find(name, value) {
        return Array.from(this.board[0].querySelectorAll("[" + name + "]")).find((e) => e.getAttribute(name) === value) || null;
    }

    /**
     * The question needs as much height as its words and buttons take; the table gives it. On a phone it is a bar at the
     * bottom; on a computer it stands in the middle of its line above the hand, and takes the line's place from here.
     */
    fitQuestion() {
        const box = this.ui.alertBox, foot = $(".nt-foot", this.board)[0];
        if (!foot)
            return;
        const small = this.model.boxed ? this.ui.smallDialog.closest(".ui-dialog")[0] : null;
        if (!this.phone())
            this.placeQuestion(small || (this.model.asked && box ? box[0] : null));
        const height = !this.phone() ? 0 : small ? small.offsetHeight : box && box[0] ? box[0].offsetHeight : 0;
        // The line about passing stands on top of the question: everything above them leaves room for both
        const pass = this.phone() && this.askingControl(this.model) !== "" ? 38 : 0;
        if (this.askHeight !== height + pass || this.boxHeight !== height) {
            document.body.style.setProperty("--nt-ask", (this.askHeight = height + pass) + "px");
            document.body.style.setProperty("--nt-box", (this.boxHeight = height) + "px");
        }
    }

    /** The log opens at its latest line: what was written while it was not on the screen could not move it there. */
    followLog() {
        const log = $("#chatBox > .chatMessages")[0], high = log ? log.clientHeight : 0;
        if (high !== this.logHigh && high > 0 && this.ui.chatBox && !this.ui.chatBox.lockChat)
            log.scrollTop = log.scrollHeight;
        this.logHigh = high;
    }

    /** More than two lines of words lie over my strip rather than make the table smaller. */
    static ASK_LINE = {least: 44, most: 64};

    placeQuestion(question) {
        const line = $(".nt-asking", this.board)[0];
        if (!line || !line.getClientRects().length)
            return;
        const set = (name, pixels) => {
            this.askAt = this.askAt || {};
            if (this.askAt[name] !== pixels)
                document.body.style.setProperty(name, (this.askAt[name] = pixels) + "px");
        };
        const high = this.root[0].offsetHeight;
        const at = () => {
            const r = line.getBoundingClientRect();
            set("--nt-ask-x", Math.round(r.left + r.width / 2));
            set("--nt-ask-w", Math.floor(r.width));
            set("--nt-ask-b", Math.round(high - r.bottom));
            set("--nt-ask-top", Math.round(high - r.top));
        };
        if (!this.model.spectator && !this.ui.replayMode) {
            at();
            set("--nt-askrow", question ? Math.max(TableView.ASK_LINE.least, Math.min(TableView.ASK_LINE.most, question.offsetHeight)) : TableView.ASK_LINE.least);
        } else
            set("--nt-askrow", 30);
        at();
    }

    /** Measured sizes stand on the table's own element, which is never redrawn. */
    measureTo(name, pixels) {
        if (this.sizes[name] !== pixels) // a style set again costs a new layout, also with the same value
            this.root[0].style.setProperty(name, (this.sizes[name] = pixels) + "px");
    }

    /** The hand never scrolls: see TableLayout.hand. */
    fitHand() {
        const hand = $(".nt-hand", this.board)[0], cards = hand ? hand.querySelectorAll(".nt-handcard").length : 0;
        if (!cards || !hand.getClientRects().length)
            return;
        const extra = hand.querySelector(".nt-extra"), lines = this.phone(), edge = lines ? 20 : 8;
        const label = extra ? (lines ? 0 : 84) : 0; // "Also possible" and its line
        // My own strip stays in sight below the open hand: Force can be lost from the piles as well as from the hand
        const strip = lines ? Array.from(this.board[0].querySelectorAll(".nt-seats, .nt-yours")).pop() : null, mine = strip && strip.offsetHeight < 110 ? strip.offsetHeight + 3 : 0;
        this.measureTo("--nt-mine", mine);
        const height = lines ? Math.floor(this.flat() ? window.innerHeight * .98 : (this.low() ? this.root[0].offsetHeight : window.innerHeight) * .66) - mine - 18 - edge - (extra ? 40 : 0) : hand.clientHeight - edge;
        if (hand.parentNode.classList.contains("nt-bighand")) {
            const big = Array.from(hand.querySelectorAll(".nt-handcard")).map((e) => e.classList.contains("nt-oversized"));
            const grid = TableLayout.handGrid(big, hand.clientWidth - edge, height - (extra && !lines ? 20 : 0), lines);
            this.measureTo("--nt-hand-w", grid.w);
            this.measureTo("--nt-hand-gap", grid.gap);
            this.root[0].style.setProperty("--nt-hand-n", grid.columns);
            return;
        }
        if (this.fanned()) {
            const fan = TableLayout.fan(Math.max(1, this.model.hand.length), hand.clientWidth - edge - label - (extra ? extra.querySelectorAll(".nt-handcard").length * 82 : 0), height, lines);
            this.measureTo("--nt-hand-w", fan.w);
            this.measureTo("--nt-hand-gap", fan.gap);
            this.measureTo("--nt-fan-drop", fan.drop);
            if (this.fanDeg !== fan.deg) this.root[0].style.setProperty("--nt-fan-deg", (this.fanDeg = fan.deg) + "deg");
            if ((this.fanRows || 1) !== fan.rows) { this.fanRows = fan.rows; this.actions.redraw(); }
            return;
        }
        const plan = TableLayout.hand(cards, hand.clientWidth - edge - label, height, lines);
        this.measureTo("--nt-hand-w", plan.w);
        this.measureTo("--nt-hand-gap", plan.gap);
    }

    /** The other hands in all-hands view use the same plan, in the row under each strip. */
    fitOtherHands() {
        const rows = this.board[0].querySelectorAll(".nt-otherhand");
        if (!rows.length)
            return;
        let row = rows[0], cards = 0;
        rows.forEach((each) => {
            const n = each.querySelectorAll(".nt-handcard").length;
            if (n > cards) { row = each; cards = n; }
        });
        if (!cards || !row.getClientRects().length)
            return;
        const label = row.querySelector("span"), edge = 8;
        const plan = TableLayout.hand(cards, row.clientWidth - edge - (label ? label.offsetWidth + 8 : 0), row.clientHeight - edge, false);
        this.measureTo("--nt-other-w", plan.w);
        this.measureTo("--nt-other-gap", plan.gap);
    }

    /**
     * The largest width for which the test holds, looked for near a first guess: few steps when the guess is good. Every
     * try makes the browser lay out the whole table, so this is a generator: it gives each width to try and takes back
     * whether it fits, and the caller may stop in between. The guess is mostly right or one off, so first steps are small.
     */
    static *search(guess, least, most) {
        let low = least, high = most + 1, step = 1;
        const start = Math.max(least, Math.min(most, guess));
        if (yield start) {
            low = start;
            for (let w = start + step; low < most && w < high; w = Math.min(most, w + (step *= 2))) {
                if (!(yield w)) { high = w; break; }
                low = w;
                if (w === most) break;
            }
        } else {
            high = start;
            for (let w = start - step; w > least; w -= (step *= 2)) {
                if (yield w) { low = w; break; }
                high = w;
            }
        }
        while (high - low > 1) {
            const mid = (low + high) >> 1;
            if (yield mid) low = mid; else high = mid;
        }
        return low;
    }

    /**
     * Finds a width that fits at once, by how much too large the content is (over: 1 or less fits), and lets it grow to
     * the largest one afterwards, one try at a time: with many cards on a phone all tries together would hold the page for
     * a third of a second. A new drawing that needs another size (key) ends the growing.
     */
    settle(key, guess, least, most, set, over, done) {
        clearTimeout(this.growing[key]);
        let best = Math.max(least, Math.min(most, guess)), tooMuch = most + 1;
        for (let less = 1; ; less *= 2) {
            set(best);
            const by = over();
            if (by <= 1 || best <= least)
                break;
            tooMuch = best;
            best = Math.max(least, Math.min(best - less, Math.ceil(best / by)));
        }
        done(best);
        const search = TableView.search(best, least, tooMuch - 1);
        let step = search.next();
        if (!step.done) step = search.next(true); // the first try is the width just set
        const grow = () => {
            if (step.done || !this.root.is(":visible"))
                return;
            const w = step.value;
            set(w);
            if (over() <= 1) done(best = w);
            else set(best);
            step = search.next(best === w);
            this.growing[key] = setTimeout(grow, 30);
        };
        this.growing[key] = setTimeout(grow, 120);
    }

    /** The width below which the pictures of those who fight should not go while others at the location are shown large. */
    static UNFOLD = 3;
    static FIGHTER = {phone: 72, desktop: 110};

    fitFight() {
        const panel = $(".nt-fight-panel", this.board)[0];
        if (!panel) {
            this.fightFor = this.fightShape = null;
            return;
        }
        const body = $(".nt-fbody", panel)[0], middle = panel.parentNode;
        // A destiny card that is just being shown takes room too
        const drawn = this.model.fight.sides.map((s) => [s.player].concat((s.parties || []).map((p) => p.player)).map((p) => p && p.piles.destiny ? 1 : 0));
        const numbers = this.destiny ? JSON.stringify(this.destiny.draws) : "";
        const fightFor = JSON.stringify(drawn) + numbers + JSON.stringify(this.model.fight, (name, value) => name === "player" ? value && value.id : value) + middle.clientWidth + "x" + middle.clientHeight;
        if (fightFor === this.fightFor)
            return;
        const over = () => Math.max(body.scrollHeight / Math.max(1, body.clientHeight), body.scrollWidth / Math.max(1, body.clientWidth));
        // Only a number or a word is another one: mostly the size stays, one look tells
        const shape = JSON.stringify([this.model.fight.kind, drawn, this.model.fight.sides.map((s) => [s.cards.length, (s.aside || []).length, (s.parties || []).map((p) => p.cards.length)]), middle.clientWidth, middle.clientHeight]);
        if (shape === this.fightShape && this.fightFor !== null && over() <= 1) {
            this.fightFor = fightFor;
            return;
        }
        this.fightShape = shape;
        this.root.removeClass("nt-grown nt-asidesmall");
        // Whoever fights comes first: with many others at the location, these get small (#1806)
        if ($(".nt-fasides, .nt-frest", panel).length) {
            this.measureTo("--nt-fight-w", this.phone() ? TableView.FIGHTER.phone : TableView.FIGHTER.desktop);
            this.root.toggleClass("nt-asidesmall", over() > 1);
        }
        // A first guess near the end saves tries: the more players on a side, the smaller
        const most = Math.max(1, ...this.model.fight.sides.map((s) => (s.parties || []).length)), guess = most > 2 ? (this.phone() ? 38 : 62) : most > 1 ? (this.phone() ? 58 : 100) : this.fightWidth || 90;
        this.settle("fight", this.widths[shape] || guess, 34, this.phone() ? 110 : 150, (w) => this.measureTo("--nt-fight-w", w), over, (w) => this.fightWidth = this.widths[shape] = w);
        // On a small phone the fight gets the height it needs, so that only the board scrolls
        const site = $(".nt-fsite", panel)[0];
        const more = !this.phone() ? 0 : Math.max(body.scrollHeight - body.clientHeight, site ? site.scrollHeight - site.clientHeight : 0);
        if (more > 0) {
            this.measureTo("--nt-fight-h", panel.offsetHeight + more);
            this.root.addClass("nt-grown");
        }
        this.fightFor = fightFor;
    }

    /** On a large window my strip and my hand stand side by side. */
    isLarge(model) {
        return !this.phone() && !model.spectator && window.innerWidth >= 1700 && window.innerHeight >= 950 && model.players.every((p) => p.mine || !p.near);
    }

    options() {
        return {power: this.settings.get("power"), seats: this.many(), narrow: this.phone()};
    }

    measured(items, crowd) {
        return items.map((item) => ({quiet: item.quiet, blocks: item.groups.map((g) => this.measure(g, crowd))}));
    }

    /** As much open as gives readable pictures; to open more again takes some room to spare, so it does not flip. */
    choosePlan(space, options) {
        const comfort = this.phone() ? TableView.COMFORT.phone : TableView.COMFORT.desktop, now = this.crowd;
        for (let crowd = 0; ; crowd++) {
            const plan = TableLayout.plan(this.measured(this.items(crowd), crowd), space, options, crowd === now ? this.plan : null);
            if (this.opening || crowd === TableView.CROWDED || (plan.fits && plan.w >= comfort * (crowd < now ? 1.15 : 1))) {
                this.crowd = crowd;
                return plan;
            }
        }
    }

    /** Rows and sizes from TableLayout; then the real page has the last word on the size. */
    /** @return false when the table needs a new plan, and planNow does not allow it */
    fit(planNow) {
        const middle = $(".nt-table", this.board)[0], blocks = $(".nt-blocks", this.board)[0];
        if (!middle || !blocks)
            return true;
        // During a fight on a phone the fight and the table scroll as one, so the table's room is what the fight leaves
        const panel = this.phone() ? $(".nt-fight-panel", this.board)[0] : null;
        const room = panel ? Math.max(110, middle.parentNode.clientHeight - panel.offsetHeight - 3) : middle.clientHeight;
        const space = {width: middle.clientWidth, height: room - (middle.children[1] ? middle.children[1].offsetHeight + 5 : 0)};
        const options = this.options();
        const planFor = JSON.stringify([this.measured(this.items(0), 0), this.measured(this.items(this.crowd), this.crowd), this.systemOpen, this.opening, space, options]);
        const again = planFor === this.planFor;
        if (!again && !planNow)
            return false;
        if (!again)
            this.plan = this.choosePlan(space, options);

        const items = this.items(this.crowd), plan = this.plan;
        const systems = items.map((item) => item.quiet ? "<div class='nt-quiet-systems'>" + item.groups.map((g) => this.block(g, this.crowd)).join("") + "</div>" : this.block(item.groups[0], this.crowd)).join("");
        const html = systems + JSON.stringify(plan);
        if (html !== this.blocksHtml) {
            this.blocksHtml = html;
            const next = TablePatch.parse(systems);
            this.arrange(next, plan, items, this.measured(items, this.crowd));
            TablePatch.patch(blocks, next);
        }
        if (again)
            return true;
        // The page allows a little more or less than the plan; the same plan mostly ends at the same size
        const known = JSON.stringify([space, plan.w, plan.most, plan.per, plan.quiet]);
        this.settle("table", this.widths[known] || plan.w, TableLayout.NARROWEST, TableLayout.WIDEST, (w) => this.measureTo("--nt-w", w),
            () => Math.max(blocks.scrollHeight / Math.max(1, space.height), blocks.scrollWidth / Math.max(1, space.width)), (w) => this.width = this.widths[known] = w);
        this.planFor = JSON.stringify([this.measured(this.items(0), 0), this.measured(items, this.crowd), this.systemOpen, this.opening, space, options]);
        return true;
    }

    /** Moves the drawn systems, locations and players' groups into the lines the plan gives them. */
    arrange(blocks, plan, items, measured) {
        const parts = Array.from($(".nt-block, .nt-quiet-systems", blocks)).filter((e) => e.parentNode.className !== "nt-quiet-systems");
        this.root[0].setAttribute("data-most", Math.max(2, plan.most));
        // More than two players: a side with several players gets lines of its own
        const seatLines = (place, sizes) => ["far", "near"].forEach((side) => {
            const half = place.classList.contains("nt-place-folded") ? null : place.querySelector(".nt-half-" + side), groups = half ? Array.from(half.children) : [];
            if (groups.length < 2)
                return;
            TableLayout.half(sizes[side], plan.most, plan.w, true).lines.forEach((count) => {
                const line = blocks.ownerDocument.createElement("div");
                line.className = "nt-line";
                groups.splice(0, count).forEach((g) => line.appendChild(g));
                half.appendChild(line);
            });
        });
        const lines = (block, count, sizes) => {
            if (sizes.folded)
                return;
            if (this.many())
                Array.from(block.querySelectorAll(".nt-place")).forEach((place, i) => seatLines(place, sizes.places[i]));
            const places = Array.from(block.querySelectorAll(".nt-place")), across = TableLayout.across(count, plan.per);
            Array.from(block.querySelectorAll(".nt-places")).forEach((e) => e.remove());
            for (let i = 0; i < places.length; i += across) {
                const line = blocks.ownerDocument.createElement("div");
                line.className = "nt-places";
                places.slice(i, i + across).forEach((p) => line.appendChild(p));
                block.appendChild(line);
            }
        };
        parts.forEach((part, i) => items[i].quiet
            ? (part.style.setProperty("--nt-quiet", plan.quiet), Array.from(part.children).forEach((b, k) => lines(b, items[i].groups[k].places.length, measured[i].blocks[k])))
            : lines(part, items[i].groups[0].places.length, measured[i].blocks[0]));
        blocks.textContent = "";
        plan.rows.forEach((row) => {
            const line = blocks.ownerDocument.createElement("div");
            line.className = "nt-row";
            line.style.flexGrow = Math.round(row.h);
            parts.slice(row.from, row.to).forEach((part, i) => { part.style.flexGrow = Math.round(row.sizes[i].w); line.appendChild(part); });
            blocks.appendChild(line);
        });
    }

    // ---- reading and clicking

    cardOf(id) {
        const element = $(".card").filter(function () { const c = $(this).data("card"); return c && String(c.cardId) === String(id); }).first();
        return element.length ? {card: element.data("card"), element: element} : null;
    }

    read(id, x) {
        const found = this.cardOf(id);
        if (!found || !found.card.imageUrl)
            return this.closeReader();
        const hidden = found.card.zone === "STACKED_FACE_DOWN" && !found.card.canExamineFaceDown();
        const wide = found.card.previewAsHorizontal();
        const other = hidden ? null : TableView.otherSide(found.card), turned = this.turned && other !== null;
        const url = hidden ? found.card.getTableImageUrl() : turned ? other : found.card.imageUrl, image = TableView.esc(url);
        // The small picture, mostly loaded already, stands there until the scan has come
        const under = TableView.esc("background:url(\"" + Card.thumbnailUrl(url) + "\") 0 0/100% 100%");
        const stack = this.stackOf(id);
        if (this.reading === null || this.reading.image !== image || this.reading.id !== id)
            this.reader.html("<div class='nt-readcard" + (found.card.foil === true && !hidden ? " nt-foil" : "") + "'><img alt='' style='" + under + "' src='" + image + "'></div>" + (other === null ? "" : this.touching ? "<button type='button' data-turn='1'>Other side</button>" : "<p>Tap <b>Shift</b> for the other side</p>")
                + (this.touching && stack.length > 1 ? "<button type='button' data-next='1'>Next in this stack (" + (stack.indexOf(String(id)) + 1) + " of " + stack.length + ")</button>" : ""));
        this.reading = {id: id, x: x, image: image};
        this.reader.toggleClass("nt-wide", wide).toggleClass("nt-oversized", found.card.large === true && !hidden).toggleClass("nt-left", x > window.innerWidth / 2).addClass("nt-open");
    }

    /** The picture of a double-sided card's other side, or null. A card back is no side. */
    static otherSide(card) {
        let image = card.backSideImageUrl;
        if (!image || /(dark|light)cardback/.test(image)) {
            const back = typeof Card === "undefined" ? null : Card.getBackSideBlueprintId(card.bareBlueprint);
            image = back && back.charAt(0) !== "-" ? Card.getImageUrl(back) : null;
        }
        return image || null;
    }

    /** The face-down cards lying under the same card as this one: thin edges, too thin for a finger to choose from. */
    stackOf(id) {
        const card = this.find("data-card", String(id));
        return card && card.classList.contains("nt-topback") ? Array.from(card.parentNode.querySelectorAll(".nt-topback")).map((e) => e.getAttribute("data-card")) : [];
    }

    turn() {
        if (this.reading === null)
            return;
        this.turned = !this.turned;
        this.read(this.reading.id, this.reading.x);
    }

    closeReader() {
        this.turned = false;
        this.reading = null;
        this.reader.removeClass("nt-open");
    }

    choose(id, event) {
        const found = this.cardOf(id);
        if (!found)
            return;
        const e = found.element;
        const can = e.hasClass("selectableCard") || e.hasClass("selectedCard") || e.hasClass("actionableCard") || e.hasClass("actionableCardSilent");
        this.ui.suspendDecisionCountdown();
        if (can && !this.ui.replayMode && this.ui.selectionFunction) {
            this.closeReader();
            this.ui.selectionFunction(found.card.cardId, event);
            this.keepMenuInside();
        } else
            this.read(id, event.pageX || 0);
    }

    /** The original opens a card's menu of actions below the mouse; my hand is at the bottom here, and a phone is narrow. */
    keepMenuInside() {
        const menu = $("#main > .contextMenu").last();
        if (!menu.length)
            return;
        const place = menu.position(), inside = (at, size, room) => Math.max(5, Math.min(at, room - size - 5));
        menu.css({left: inside(place.left, menu.outerWidth(), window.innerWidth), top: inside(place.top, menu.outerHeight(), window.innerHeight)});
    }

    bind() {
        const that = this;
        let held = null, wasHeld = false;
        // "Auto-zoom" in the chat box's header switches the picture under the mouse on and off, as on the original
        const zoom = () => !that.touching && that.ui.autoZoom.showPreviewImage !== false;
        this.root.delegate("[data-card]", "mouseenter", function (e) { if (zoom()) that.read($(this).attr("data-card"), e.pageX); });
        this.root.delegate("[data-card]", "mouseleave", function () { if (!that.touching) that.closeReader(); });
        document.addEventListener("keydown", (e) => {
            if (e.key === "Shift" && !e.repeat)
                this.turn();
        });
        this.bindMoving();
        // Pointing at a short strip opens it; a click (or a tap) keeps it open
        let pointed = null;
        const point = (id) => { if (that.seatPointed !== id) { that.seatPointed = id; that.actions.redraw(); } };
        this.root.delegate(".nt-slot", "mouseenter", function () {
            const id = that.ui.allPlayerIds[Number($("[data-seat]", this).attr("data-seat"))];
            clearTimeout(pointed);
            if (!that.touching && !that.coversChoice()) pointed = setTimeout(() => point(id), 250);
        });
        this.root.delegate(".nt-slot", "mouseleave", function () { clearTimeout(pointed); point(null); });
        // The keyboard: what has it is enlarged; Enter is the click, Shift+Enter the details, Shift+arrows move a card in its list
        this.root[0].addEventListener("focusin", (e) => {
            if (!this.touching && e.target.matches("[data-card]:focus-visible")) {
                const box = e.target.getBoundingClientRect();
                this.turned = false;
                this.read(e.target.getAttribute("data-card"), box.left + box.width / 2);
            }
        });
        this.root[0].addEventListener("focusout", (e) => {
            if (!this.touching && this.reading !== null && e.target.isConnected && e.target.getAttribute("data-card") === String(this.reading.id) && !e.target.matches(":hover"))
                this.closeReader();
        });
        document.addEventListener("keydown", (e) => {
            if (e.key !== "Escape")
                return;
            if ($(".contextMenu").length) $(document).triggerHandler("click");
            else if (this.stackOpen !== null) { this.stackOpen = null; this.actions.redraw(); }
            else if (this.askingOpen) { this.askingOpen = false; this.actions.redraw(); }
            else if (this.menuOpen) { this.menuOpen = this.helpOpen = false; this.actions.redraw(); $("[data-tool=menu]", this.board).focus(); }
            else this.closeReader();
        });
        this.root.delegate("[data-card]", "keydown", function (e) {
            const id = $(this).attr("data-card");
            if (e.shiftKey && e.which === 13) {
                that.details(id);
                return false;
            }
            if (e.shiftKey && (e.which === 37 || e.which === 39)) {
                const list = this.closest(TableView.LISTS), cards = list ? Array.from(list.querySelectorAll("[data-card]:not(.nt-top)")) : [];
                const beside = cards[cards.indexOf(this) + (e.which === 39 ? 1 : -1)];
                if (cards.indexOf(this) >= 0 && beside) that.actions.moveCard(id, beside.getAttribute("data-card"), e.which === 39);
                return false;
            }
            if (e.which === 13 || e.which === 32) {
                const box = this.getBoundingClientRect();
                e.pageX = box.left + box.width / 2; e.pageY = box.top + box.height / 2;
                that.choose(id, e);
                $("#main > .contextMenu a").first().focus();
                return false;
            }
        });
        this.root[0].addEventListener("touchstart", (e) => {
            that.touching = true; wasHeld = false;
            const target = e.target.closest("[data-card]");
            clearTimeout(held);
            if (target && target.closest(TableView.LISTS) && e.touches.length === 1)
                this.hold(target, e.touches[0], () => { wasHeld = true; });
            else if (target) held = setTimeout(() => { wasHeld = true; that.details(target.getAttribute("data-card")); }, 500);
        }, {passive: true});
        ["touchend", "touchmove", "touchcancel"].forEach((name) => this.root[0].addEventListener(name, () => clearTimeout(held), {passive: true}));
        // A drawing between pressing and letting go can take the element away, and then the browser sends no click. So what
        // was pressed is remembered by what it is (this card, this button), and if it is still what the mouse is let go on
        // and no click comes, it is done anyway. While a click comes it is the click, once.
        this.root[0].addEventListener("mousedown", (e) => {
            const target = e.button === 0 ? this.target(e.target, e.shiftKey) : null;
            this.pressed = target ? {target: target, question: this.ui.pendingDecisionId} : null;
        }, true);
        document.addEventListener("mouseup", (e) => {
            const pressed = this.pressed;
            if (!pressed || e.button !== 0)
                return;
            const target = e.target.nodeType === 1 && this.root[0].contains(e.target) ? this.target(e.target, e.shiftKey) : null;
            if (!target || target.name !== pressed.target.name || target.value !== pressed.target.value)
                this.pressed = null;
            else
                pressed.later = setTimeout(() => { this.pressed = null; this.act(target, $.event.fix(e), pressed.question); }, 0);
        }, true);
        this.root.click(function (e) {
            const pressed = that.pressed;
            that.pressed = null;
            if (pressed)
                clearTimeout(pressed.later);
            if (wasHeld) { wasHeld = false; return false; }
            $(document).triggerHandler("click"); // an open menu of actions closes, as with a click anywhere on the original
            if (that.moved) { that.moved = false; return false; }
            const target = pressed && pressed.later ? pressed.target : that.target(e.target, e.shiftKey);
            if (target)
                that.act(target, e, pressed ? pressed.question : that.ui.pendingDecisionId);
            else if (that.stackOpen !== null && !$(e.target).closest(".nt-stackview").length) {
                that.stackOpen = null; that.actions.redraw();
            } else if ((that.menuOpen || that.askingOpen) && !$(e.target).closest(".nt-menu").length) {
                that.menuOpen = that.askingOpen = false; that.actions.redraw();
            } else if (that.seatOpen && !$(e.target).closest(".nt-open").length) {
                that.seatOpen = null; that.actions.redraw();
            } else {
                that.closeReader();
                return true;
            }
            return false;
        });
        this.root[0].addEventListener("contextmenu", (e) => {
            const target = e.target.closest("[data-card]");
            e.preventDefault(); e.stopPropagation();
            if (target && !that.touching) that.details(target.getAttribute("data-card"));
        });
    }

    static LISTS = ".nt-hand, .nt-group, .nt-side";

    /**
     * A finger on a card of my hand or of a group: after a moment the card lifts, and then moving it puts it elsewhere in
     * its list. Let go where it was, it shows its details, as holding does on every other card.
     */
    hold(card, finger, took) {
        const id = card.getAttribute("data-card"), start = {x: finger.clientX, y: finger.clientY};
        let lifted = false, moved = false;
        const lift = setTimeout(() => { lifted = true; took(); this.closeReader(); this.lifted = id; this.showLifted(); }, 350);
        const move = (e) => {
            const at = e.touches[0], far = Math.hypot(at.clientX - start.x, at.clientY - start.y) > 12;
            if (!lifted) {
                if (far) end(); // a finger that moves at once scrolls or does nothing, as before
                return;
            }
            e.preventDefault();
            moved = moved || far;
            if (moved)
                this.moveTo(id, document.elementFromPoint(at.clientX, at.clientY), at.clientX, at.clientY);
        };
        const end = (e) => {
            clearTimeout(lift);
            card.removeEventListener("touchmove", move);
            card.removeEventListener("touchend", end);
            card.removeEventListener("touchcancel", end);
            this.lifted = null;
            this.showLifted();
            if (lifted && e && e.cancelable)
                e.preventDefault(); // no click after it
            if (lifted && !moved && e && e.type === "touchend")
                this.details(id);
        };
        card.addEventListener("touchmove", move, {passive: false});
        card.addEventListener("touchend", end);
        card.addEventListener("touchcancel", end);
    }

    showLifted() {
        $(".nt-lifted", this.board).removeClass("nt-lifted");
        const card = this.lifted ? this.find("data-card", this.lifted) : null;
        if (card) card.classList.add("nt-lifted");
    }

    /** Puts a card before or after the one it is held over, once it is over that one's far half: so the two don't flicker. */
    moveTo(id, node, x, y) {
        const mine = this.find("data-card", id), over = node ? node.closest("#newTable [data-card]") : null;
        const list = (card) => card ? card.closest(TableView.LISTS) : null;
        if (!mine || !over || over === mine || list(over) !== list(mine) || over.classList.contains("nt-top"))
            return false;
        const box = over.getBoundingClientRect(), own = mine.getBoundingClientRect(), beside = own.bottom > box.top && own.top < box.bottom;
        const cards = Array.from(list(mine).querySelectorAll("[data-card]")), later = cards.indexOf(over) > cards.indexOf(mine);
        const past = beside ? x > box.left + box.width / 2 : y > box.top + box.height / 2;
        if (later !== past)
            return false;
        this.closeReader();
        this.actions.moveCard(id, over.getAttribute("data-card"), later);
        return true;
    }

    /** Dragging a card puts it elsewhere in the same hand or group. Pictures are not dragged out of the page. */
    bindMoving() {
        let from = null;
        this.root[0].addEventListener("dragstart", (e) => e.preventDefault());
        this.root[0].addEventListener("mousedown", (e) => {
            const card = e.button === 0 && !this.touching ? e.target.closest("[data-card]") : null;
            this.moved = false;
            from = card && card.closest(TableView.LISTS) ? {id: card.getAttribute("data-card"), x: e.clientX} : null;
        }, true);
        document.addEventListener("mousemove", (e) => {
            if (from === null || !(e.buttons & 1) || (!this.moved && Math.abs(e.clientX - from.x) < 20))
                return;
            this.moved = this.moveTo(from.id, e.target.nodeType === 1 ? e.target : null, e.clientX, e.clientY) || this.moved;
        }, true);
        document.addEventListener("mouseup", () => { from = null; if (this.moved) this.pressed = null; }, true);
    }

    /** What a click here is about, as a name and a value that survive a drawing. */
    target(node, plain) {
        for (const name of ["data-pick", "data-enemy", "data-card", "data-stack", "data-out", "data-system", "data-seat", "data-choice", "data-view", "data-tool", "data-look", "data-turn", "data-next", "data-watch", "data-battle", "data-preset", "data-mark"]) {
            const element = plain && (name === "data-pick" || name === "data-enemy") ? null : node.closest("[" + name + "]");
            if (element)
                return {name: name, value: element.getAttribute(name)};
        }
        return null;
    }

    /** question: the one that was asked when the mouse was pressed. A press never answers a question that came after it. */
    act(target, e, question) {
        const value = target.value, player = this.ui.allPlayerIds[Number(value)];
        if (/^data-(pick|card|enemy|battle)$/.test(target.name) && question !== this.ui.pendingDecisionId)
            return;
        switch (target.name) {
            case "data-pick": return this.actions.pickPlayer(player);
            case "data-battle": return Number(value) < 0 ? undefined : this.actions.answerAt(Number(value));
            case "data-enemy": this.toggleEnemy(player); break;
            case "data-card":
                if (e.shiftKey) return this.details(value);
                if (this.lifts(value)) { this.closeReader(); break; }
                return this.choose(value, e);
            case "data-watch": this.seatOpen = this.seatPointed = null; return this.actions.watchFrom(player);
            case "data-turn": return this.turn();
            case "data-next": {
                const stack = this.stackOf(this.reading.id);
                this.turned = false;
                return this.read(stack[(stack.indexOf(String(this.reading.id)) + 1) % stack.length], this.reading.x);
            }
            case "data-look": return this.read(value, e.pageX || 0);
            case "data-out": return openSizeDialog(this.ui.outOfPlayPileDialogs[player]);
            case "data-system": {
                const element = this.find("data-system", value);
                this.systemOpen[value] = !element || element.getAttribute("aria-expanded") !== "true";
                break;
            }
            case "data-stack": this.stackOpen = String(this.stackOpen) === value ? null : this.cardOf(value).card.cardId; this.menuOpen = this.askingOpen = this.handOpen = false; break;
            case "data-seat": this.seatOpen = this.seatOpen === player ? null : player; this.seatPointed = null; break;
            case "data-choice": this.settings.toggle(value); if (value === "simple" || value === "looks") this.actions.look(); break;
            case "data-preset": this.ui.passing.preset(value); break;
            case "data-mark": this.ui.passing.wants(value); break;
            case "data-view": this.menuOpen = false; return this.actions.use(value);
            default:
                if (value === "menu") {
                    this.menuOpen = !this.menuOpen;
                    this.helpOpen = this.askingOpen = false;
                } else if (value === "asking" || value === "hintchange") {
                    this.askingOpen = !this.askingOpen; this.menuOpen = this.handOpen = false;
                    this.readHint();
                    if (this.askingOpen) this.ui.passing.load();
                } else if (value === "hintread")
                    this.readHint();
                else if (value === "passstop")
                    this.ui.passing.until("NONE");
                else if (value === "asknext")
                    this.ui.passing.askNext(!this.model.passing.next);
                else if (value === "passturn" || value === "passphase") {
                    const until = value === "passturn" ? "TURN" : "PHASE", on = this.model.passing.until !== until;
                    this.askingOpen = false;
                    // The question on the screen is passed once the server knows, or it could ask once more in between
                    const question = this.ui.pendingDecisionId;
                    this.ui.passing.until(on ? until : "NONE", () => { if (on && question === this.ui.pendingDecisionId) this.passNow(); });
                } else if (value === "help") {
                    this.helpOpen = !this.helpOpen; this.bigOpen = false;
                } else if (value === "big")
                    this.bigOpen = !this.bigOpen;
                else if (value === "hall")
                    return this.actions.hall();
                else if (value === "again")
                    return this.actions.again();
                else if (value === "flag")
                    return window.Feedback.flag();
                else if (value === "hotkeys")
                    return window.GempHotkeys.open("edit");
                else if (value === "rules")
                    return this.ui.showGameRules();
                else if (value === "watch")
                    this.watchesOn = true;
                else if (value === "log") {
                    this.settings.toggle("log"); this.handOpen = false;
                } else {
                    this.handOpen = !this.handOpen;
                    if (this.phone() && this.settings.get("log")) this.settings.toggle("log");
                }
        }
        this.actions.redraw();
    }

    details(id) {
        const found = this.cardOf(id);
        this.closeReader();
        if (!found)
            return;
        this.ui.displayCardInfo(found.card);
        this.askAbout(found.card);
    }

    /** Under the details of one of my cards: whether the game asks me about it. */
    askAbout(card) {
        const dialog = this.ui.cardInfoDialog, me = this.model.players.find((p) => p.mine);
        dialog.outerDiv.children(".nt-askcard").remove();
        if (!this.model.passing || !me || card.owner !== me.id || /^TOP_OF_|^EXTRA/.test(card.zone) || (card.blueprintHorizontal && card.zone === "LOCATIONS"))
            return;
        const blueprintId = this.ui.passing.blueprintOf(card), box = $("<div class='nt-askcard'></div>").appendTo(dialog.outerDiv);
        // The dialog closes with any press on it; these two are for pressing
        box.bind("mousedown mouseup touchstart touchend", (e) => e.stopPropagation());
        const draw = () => {
            const value = (this.ui.passing.markOf(blueprintId) || {}).value;
            box.html([["ALWAYS", "Always ask me about this"], ["NEVER", "Never ask me about this"]].map(([v, label]) => "<button type='button' data-ask='" + v + "' aria-pressed='" + (value === v) + "'>" + label + "</button>").join(""));
        };
        draw();
        box.delegate("button", "click", (e) => {
            const wanted = $(e.currentTarget).attr("data-ask"), on = (this.ui.passing.markOf(blueprintId) || {}).value !== wanted;
            this.ui.passing.mark(blueprintId, on ? wanted : "NONE");
            box.find("button").each((i, b) => $(b).attr("aria-pressed", String(on && $(b).attr("data-ask") === wanted)));
            return false;
        });
        if (!this.phone())
            dialog.infoDialog.dialog({height: dialog.infoDialog.dialog("option", "height") + 46});
    }
}
