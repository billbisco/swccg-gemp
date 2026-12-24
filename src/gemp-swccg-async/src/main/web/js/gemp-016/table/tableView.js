/**
 * The new table (swccg-guild/work#1458): draws what TableModel says, and passes clicks to the original page.
 *
 * Questions, dialogs, chat, clocks and settings stay the original's own elements, moved into place by table.css, so
 * the new table can never answer a question differently.
 */
class TableView {
    static TYPE = {CHARACTER: "character", CREATURE: "character", STARSHIP: "vehicle", VEHICLE: "vehicle", PODRACER: "vehicle", WEAPON: "weapon",
        DEVICE: "weapon", EFFECT: "effect", INTERRUPT: "effect", ADMIRALS_ORDER: "effect", EPIC_EVENT: "effect", JEDI_TEST: "effect", MISSION: "effect",
        DEFENSIVE_SHIELD: "shield", OBJECTIVE: "objective"};
    static WIDEST = 96;
    static NARROWEST = 34;

    constructor(ui, facts, settings, actions) {
        this.ui = ui;
        this.facts = facts;
        this.settings = settings;
        this.actions = actions;
        this.html = null;
        this.menuOpen = false;
        this.handOpen = false;
        this.root = $("<div id='newTable'></div>");
        this.reader = $("<div id='newTableReader'></div>").appendTo(this.root);
        this.board = $("<div class='nt-board'></div>").appendTo(this.root);
        this.bind();
    }

    static esc(text) {
        return String(text == null ? "" : text).replace(/[&<>"']/g, (c) => ({"&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"}[c]));
    }

    phone() {
        return this.settings.phone;
    }

    // ---- drawing

    /** Where the picture is on a card's image: left, top, right, bottom, as parts of the whole. */
    static frame(card, facts) {
        if (facts && facts.category === "LOCATION" && facts.subtype === "SYSTEM") return [.09, .20, .91, .785];
        if (card.horizontal) return [.115, .275, .885, .73];
        if (facts && facts.category === "OBJECTIVE") return [.145, .155, .855, .545];
        if (facts && / & /.test(facts.title)) return [.145, .165, .855, .50];
        return [.142, .298, .858, .632];
    }

    picture(card, facts) {
        const url = TableView.esc(card.image);
        if (!card.image)
            return "<div class='nt-pic nt-words'>" + TableView.esc(card.text || (facts && facts.title) || "Card") + "</div>";
        if (card.faceDown)
            return "<div class='nt-pic nt-back'><img src='" + url + "' alt='Face-down card'></div>";
        const f = TableView.frame(card, facts), w = f[2] - f[0], h = f[3] - f[1];
        const ratio = (card.horizontal ? 490 / 350 : 350 / 490) * w / h;
        return "<div class='nt-pic' style='aspect-ratio:" + ratio.toFixed(3) + "'><img alt='' src='" + url + "' style='width:" + (100 / w).toFixed(2) + "%;height:"
            + (100 / h).toFixed(2) + "%;left:" + (-100 * f[0] / w).toFixed(2) + "%;top:" + (-100 * f[1] / h).toFixed(2) + "%'></div>";
    }

    attrs(card, facts, classes) {
        const name = facts ? facts.title + (facts.virtual ? " (V)" : "") : card.faceDown ? "Face-down card" : "Card";
        return " data-card='" + TableView.esc(card.id) + "' tabindex='0' role='button' aria-label='" + TableView.esc(name) + "' class='" + classes
            + (card.state ? " nt-" + card.state : "") + "'";
    }

    mark(facts) {
        return facts && facts.virtual ? "<span class='nt-v'>V</span>" : "";
    }

    /** An attached card: the top of the real card. */
    top(card) {
        const facts = this.facts.get(card.blueprintId);
        const url = TableView.esc(card.image);
        return "<div" + this.attrs(card, facts, "nt-top" + (card.faceDown ? " nt-topback" : "") + (card.horizontal ? " nt-tophoriz" : "")) + "><img alt='' src='" + url + "'>" + this.mark(facts) + "</div>";
    }

    unit(card, extra) {
        const facts = this.facts.get(card.blueprintId);
        const type = facts ? TableView.TYPE[facts.category] || "" : "";
        const owner = this.playerIndex(card.owner);
        return "<div class='nt-unit" + (extra || "") + (card.faceDown ? " nt-unitback" : "") + "'>" + (card.attached || []).map((a) => this.top(a)).join("")
            + "<div" + this.attrs(card, facts, "nt-card" + (type ? " nt-t-" + type : "") + (owner == null ? "" : " nt-o" + owner)
                + (card.sideways ? " nt-sideways" : "") + (card.inverted && card.zone !== "LOCATIONS" ? " nt-inverted" : "")) + ">"
            + this.picture(card, facts) + this.mark(facts)
            + (card.notes || []).map((n) => "<span class='nt-note'>" + n + "</span>").join("") + "</div></div>";
    }

    // Colors follow the seat: yours, then the others in order.
    playerIndex(id) {
        const others = this.model.players.filter((p) => !p.mine);
        const mine = this.model.players.find((p) => p.mine);
        return mine && mine.id === id ? 0 : others.findIndex((p) => p.id === id) >= 0 ? 1 + others.findIndex((p) => p.id === id) : null;
    }

    pile(player, key, label, count) {
        const card = player.piles[key];
        const number = card ? card.count || count || "" : count || "0";
        const face = card
            ? "<div" + this.attrs(card, card.faceDown ? null : this.facts.get(card.blueprintId), "nt-pilecard") + "><img alt='' src='" + TableView.esc(card.image) + "'></div>"
            : "<div class='nt-pilecard nt-empty'></div>";
        return "<div class='nt-pile'>" + face + "<b>" + TableView.esc(number) + "</b><span>" + label + "</span></div>";
    }

    seat(player) {
        const seat = this.playerIndex(player.id);
        const number = (key) => parseInt((player.piles[key] || {}).count, 10) || 0;
        const life = number("reserve") + number("force") + number("used");
        const out = player.outOfPlay && player.outOfPlay !== "0"
            ? "<button type='button' class='nt-out' data-out='" + player.index + "'><b>" + TableView.esc(player.outOfPlay) + "</b><span>Out</span></button>" : "";
        return "<div class='nt-seat nt-s" + seat + (player.turn ? " nt-turn" : "") + "'>"
            + "<div class='nt-who'><b>" + TableView.esc(player.name) + "</b><span>" + (player.turn ? "Taking a turn" : "") + (player.clock ? (player.turn ? ", " : "") + TableView.esc(player.clock) : "") + "</span></div>"
            + "<div class='nt-stat'><b>" + TableView.esc(player.generation || "0") + "</b><span>Per turn</span></div>"
            + "<div class='nt-stat'><b>" + life + "</b><span>Life</span></div>"
            + "<div class='nt-piles'><div class='nt-pile'><div class='nt-pilecard nt-handback'></div><b>" + TableView.esc(player.handSize || "0") + "</b><span>Hand</span></div>"
            + this.pile(player, "reserve", "Reserve") + this.pile(player, "force", "Force") + this.pile(player, "used", "Used") + this.pile(player, "lost", "Lost")
            + (player.piles.destiny ? this.pile(player, "destiny", "Destiny", "1") : "") + out + "</div>"
            + "<div class='nt-side'>" + player.side.map((c) => this.unit(c)).join("") + "</div></div>";
    }

    icons(facts) {
        if (!facts || facts.category !== "LOCATION")
            return "";
        const bars = (n, side) => n > 0 ? "<span class='nt-icons nt-" + side + "' title='" + n + " " + side + " side Force icons'>" + "<i></i>".repeat(Math.min(n, 6)) + "</span>" : "";
        return bars(facts.darkIcons, "dark") + bars(facts.lightIcons, "light");
    }

    group(units, power, side, fight) {
        const total = power === "" || power == null ? "" : "<div class='nt-total nt-total-" + side + "'>" + TableView.esc(power) + "</div>";
        const cards = "<div class='nt-group" + (units.length > 4 ? " nt-many" : "") + "'>" + units.map((c) => this.unit(c, fight && !c.fighting ? " nt-aside" : "")).join("") + "</div>";
        return "<div class='nt-half nt-half-" + side + "'>" + (side === "mine" ? cards + total : total + cards) + "</div>";
    }

    location(place) {
        const empty = place.mine.length + place.theirs.length === 0;
        const shown = place.cards.length ? place.cards[place.cards.length - 1] : null;
        const facts = shown ? this.facts.get(shown.blueprintId) : null;
        // A location converted by another stays under it, so it is drawn as a card top.
        const covered = place.cards.slice(0, -1).map((c) => this.top(c)).join("");
        const owner = shown ? this.playerIndex(shown.owner) : null;
        return "<div class='nt-place" + (empty ? " nt-bare" : "") + (place.fight ? " nt-fight" : "") + (facts && facts.subtype === "SYSTEM" ? " nt-system" : "") + "'>"
            + this.group(place.theirs, place.theirPower, "theirs", place.fight)
            + "<div class='nt-site" + (owner == null ? "" : " nt-o" + owner) + "'>" + (place.fight ? "<em>" + place.fight + "</em>" : "") + covered + (shown ? this.unit(shown) : "") + this.icons(facts) + "</div>"
            + this.group(place.mine, place.myPower, "mine", place.fight) + "</div>";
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

    block(group) {
        const perRow = this.phone() ? 5 : 100, rows = [];
        for (let i = 0; i < group.places.length; i += perRow)
            rows.push("<div class='nt-places'>" + group.places.slice(i, i + perRow).map((p) => this.location(p)).join("") + "</div>");
        const grow = 1 + group.places.reduce((n, p) => n + Math.min(3, Math.max(p.mine.length, p.theirs.length)), 0);
        return "<div class='nt-block' style='flex-grow:" + grow + "'><h3>" + TableView.esc(this.systemName(group)) + "</h3>" + rows.join("") + "</div>";
    }

    battleLine(battle) {
        if (!battle)
            return "";
        const side = (label, s) => "<div><b>" + label + "</b> " + [s.power !== "" && "power " + s.power, s.destiny && s.destiny + " battle destiny", s.toPower && s.toPower + " to power",
            s.toAttrition && s.toAttrition + " to attrition", s.damage && "damage left " + s.damage, s.attrition && "attrition left " + s.attrition].filter(Boolean).join(", ") + "</div>";
        return "<div class='nt-battle'>" + side("Opponent", battle.theirs) + side("You", battle.mine) + "</div>";
    }

    menu() {
        const choices = DisplaySettings.CHOICES.map((c) => "<button type='button' data-choice='" + c.key + "' aria-pressed='" + this.settings.get(c.key) + "'>" + c.label + "</button>").join("");
        return "<div class='nt-menu'><h2>Table and display</h2><div class='nt-views'>" + this.actions.views().map((v) => "<button type='button' data-view='" + v.id + "' aria-pressed='" + (v.id === "new") + "'>" + v.label + "</button>").join("")
            + "</div><div class='nt-choices'>" + choices + "</div></div>";
    }

    draw(model) {
        this.model = model;
        const mine = model.players.filter((p) => p.mine), others = model.players.filter((p) => !p.mine);
        this.facts.want(TableView.everyCard(model).map((c) => c.blueprintId));
        // Systems where nobody is stand together in one narrow column, so the others get the room.
        const groups = TableView.systems(model.locations);
        const quiet = groups.filter((g) => g.places.length <= 2 && g.places.every((p) => p.mine.length + p.theirs.length === 0 && !p.fight));
        const stack = quiet.length > 1 ? quiet : [];
        const systems = (stack.length ? "<div class='nt-quiet-systems'>" + stack.map((g) => this.block(g)).join("") + "</div>" : "")
            + groups.filter((g) => stack.indexOf(g) < 0).map((g) => this.block(g)).join("");
        const loose = model.other.length ? "<div class='nt-block'><h3>Other cards</h3><div class='nt-group'>" + model.other.map((c) => this.unit(c)).join("") + "</div></div>" : "";
        const extra = model.extra.length ? "<div class='nt-extra'><span>Also possible</span>" + model.extra.map((c) => "<div" + this.attrs(c, this.facts.get(c.blueprintId), "nt-handcard") + "><img alt='' src='" + TableView.esc(c.image) + "'></div>").join("") + "</div>" : "";
        const hand = model.spectator ? "" : model.hand.map((c) => "<div" + this.attrs(c, this.facts.get(c.blueprintId), "nt-handcard") + "><img alt='' src='" + TableView.esc(c.image) + "'>" + this.mark(this.facts.get(c.blueprintId)) + "</div>").join("");
        const html = "<div class='nt-seats'>" + others.map((p) => this.seat(p)).join("") + "</div><div class='nt-middle'><div class='nt-blocks'>" + systems + loose + "</div></div>"
            + this.battleLine(model.battle) + "<div class='nt-seats'>" + mine.map((p) => this.seat(p)).join("") + "</div>"
            + "<div class='nt-foot'><div class='nt-tools'><button type='button' data-tool='menu' aria-expanded='" + this.menuOpen + "'>Display</button>"
            + "<button type='button' data-tool='log' aria-pressed='" + this.settings.get("log") + "'>Chat</button><button type='button' data-tool='hand' aria-pressed='" + this.handOpen + "'>Hand " + model.hand.length + "</button>"
            + "<span class='nt-phase'>" + TableView.esc(model.phase) + "</span></div><div class='nt-hand'>" + extra + hand + "</div><div class='nt-asking'></div></div>" + (this.menuOpen ? this.menu() : "");
        const body = $("body");
        DisplaySettings.CHOICES.forEach((c) => body.toggleClass("nt-show-" + c.key, this.settings.get(c.key)));
        body.toggleClass("nt-phone", this.phone()).toggleClass("nt-handopen", this.handOpen).toggleClass("nt-asked", model.asked);
        if (html !== this.html) {
            this.html = html;
            this.board.html(html);
        }
        this.fit();
    }

    static everyCard(model) {
        const all = [];
        const add = (c) => { all.push(c); (c.attached || []).forEach((a) => all.push(a)); };
        model.players.forEach((p) => { p.side.forEach(add); Object.keys(p.piles).forEach((k) => add(p.piles[k])); });
        model.locations.forEach((l) => { l.cards.forEach(add); l.mine.forEach(add); l.theirs.forEach(add); });
        [model.hand, model.extra, model.other].forEach((list) => list.forEach(add));
        return all.filter((c) => !c.faceDown);
    }

    /** The largest pictures with which the whole table fits; below the smallest size the table scrolls. */
    fit() {
        const root = this.root[0], middle = $(".nt-middle", this.board)[0], blocks = $(".nt-blocks", this.board)[0];
        if (!middle || !blocks)
            return;
        const fits = (w) => {
            root.style.setProperty("--nt-w", w + "px");
            return blocks.scrollHeight <= middle.clientHeight && blocks.scrollWidth <= middle.clientWidth;
        };
        let low = TableView.NARROWEST, high = TableView.WIDEST;
        if (!fits(high)) {
            while (high - low > 1) {
                const mid = (low + high) >> 1;
                if (fits(mid)) low = mid; else high = mid;
            }
            fits(low);
            this.width = low;
        } else
            this.width = high;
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
        this.reader.html("<img alt='' src='" + TableView.esc(hidden ? found.card.getTableImageUrl() : found.card.imageUrl) + "'>").toggleClass("nt-wide", wide)
            .toggleClass("nt-left", x > window.innerWidth / 2).addClass("nt-open");
    }

    closeReader() {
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
        } else
            this.read(id, event.pageX || 0);
    }

    bind() {
        const that = this;
        let held = null, wasHeld = false;
        this.root.delegate("[data-card]", "mouseenter", function (e) { if (!that.touching) that.read($(this).attr("data-card"), e.pageX); });
        this.root.delegate("[data-card]", "mouseleave", function () { if (!that.touching) that.closeReader(); });
        this.root.delegate("[data-card]", "keydown", function (e) {
            if (e.which === 13 || e.which === 32) {
                const box = this.getBoundingClientRect();
                e.pageX = box.left + box.width / 2; e.pageY = box.top + box.height / 2;
                that.choose($(this).attr("data-card"), e);
                return false;
            }
        });
        this.root[0].addEventListener("touchstart", (e) => {
            that.touching = true; wasHeld = false;
            const target = e.target.closest("[data-card]");
            clearTimeout(held);
            if (target) held = setTimeout(() => { wasHeld = true; that.details(target.getAttribute("data-card")); }, 500);
        }, {passive: true});
        ["touchend", "touchmove", "touchcancel"].forEach((name) => this.root[0].addEventListener(name, () => clearTimeout(held), {passive: true}));
        this.root.click(function (e) {
            const at = (name) => $(e.target).closest("[" + name + "]").attr(name);
            const card = at("data-card");
            if (wasHeld) { wasHeld = false; return false; }
            if (card !== undefined) {
                if (e.shiftKey) that.details(card); else that.choose(card, e);
            } else if (at("data-out") !== undefined)
                openSizeDialog(that.ui.outOfPlayPileDialogs[that.ui.allPlayerIds[Number(at("data-out"))]]);
            else if (at("data-choice") !== undefined) {
                that.settings.toggle(at("data-choice")); that.actions.redraw();
            } else if (at("data-view") !== undefined) {
                that.menuOpen = false; that.actions.use(at("data-view"));
            } else if (at("data-tool") === "menu") {
                that.menuOpen = !that.menuOpen; that.actions.redraw();
            } else if (at("data-tool") === "log") {
                that.settings.toggle("log"); that.handOpen = false; that.actions.redraw();
            } else if (at("data-tool") === "hand") {
                that.handOpen = !that.handOpen; if (that.phone() && that.settings.get("log")) that.settings.toggle("log"); that.actions.redraw();
            } else if (that.menuOpen && !$(e.target).closest(".nt-menu").length) {
                that.menuOpen = false; that.actions.redraw();
            } else {
                that.closeReader();
                return true;
            }
            return false;
        });
        this.root[0].addEventListener("contextmenu", (e) => {
            const target = e.target.closest("[data-card]");
            e.preventDefault(); e.stopPropagation();
            if (target) that.details(target.getAttribute("data-card"));
        });
    }

    details(id) {
        const found = this.cardOf(id);
        this.closeReader();
        if (found)
            this.ui.displayCardInfo(found.card);
    }
}
