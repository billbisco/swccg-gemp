/**
 * Which room the 3D table stands in (#2018), on this player's own screen only: the choice under Display and at the free table.
 * Loaded with the 3D table. The account remembers the choice (GET /looks/room), the browser too, so that it is there at once and
 * for visitors. A room that is not bought can be looked at from one's own seat; it is gone when the menu closes.
 */
class RoomPicker {
    static KEPT = "gempRoom";
    static USUAL = {id: "", name: "Convention Hall", line: "Where it all began.", free: true, owned: true};
    /** Until the server has said what there is, and for visitors. */
    static FREE = [{id: "room-kitchen", name: "Kitchen Table", free: true, owned: true}, {id: "room-lookout", name: "Star Lookout", free: true, owned: true}];

    /** changed() is called when another room, or other words, are to be shown. */
    constructor(server, changed) {
        this.server = server;
        this.changed = changed;
        this.list = null;
        this.trying = null;
        this.note = "";
        this.chosen = RoomPicker.kept();
        this.touched = false;
        this.ask("GET", "/room", {}, (answer) => { if (!this.touched && typeof answer.room === "string" && (answer.room || !RoomPicker.isFree(this.chosen))) this.keep(answer.room); });
    }

    static isFree(id) { return id === "" || RoomPicker.FREE.some((r) => r.id === id); }

    static kept() {
        try {
            const id = localStorage.getItem(RoomPicker.KEPT);
            if (id !== null) return /^room-[a-z-]+$/.test(id) ? id : "";
            // Before there were rooms the kitchen table was a switch, at each table its own
            return ["gempTableDisplay", "gempFreeTable"].some((key) => { const s = JSON.parse(localStorage.getItem(key)) || {}; return s.kitchen === true || s["phone.kitchen"] === true; }) ? "room-kitchen" : "";
        } catch (e) { return ""; }
    }

    keep(id) {
        this.chosen = id;
        try { localStorage.setItem(RoomPicker.KEPT, id); } catch (e) { /* for this page only */ }
        this.changed();
    }

    /** The room to draw now: a name for Table3dScene. */
    get room() {
        const id = this.trying === null ? this.chosen : this.trying;
        return id === "" ? "convention" : id === "room-kitchen" ? "kitchen" : id;
    }

    ask(method, path, data, done, failed) {
        $.ajax({type: method, url: this.server + "/looks" + path, data: data, cache: false, dataType: "json", timeout: 20000}).done(done).fail(failed || (() => {}));
    }

    /** The menu was opened: what there is, and what is mine. */
    open() {
        if (this.list || this.asking) return;
        this.asking = true;
        this.ask("GET", "", {}, (shop) => {
            this.asking = false;
            this.list = (shop.items || []).filter((i) => i.kind === "room");
            // Somebody who no longer has it, or wrote it into the browser
            const mine = this.list.find((r) => r.id === this.chosen);
            if (this.chosen && !(mine && mine.owned)) this.keep("");
            else this.changed();
        }, () => { this.asking = false; this.list = null; });
    }

    /** The menu was closed: the look around is over. */
    close() {
        this.note = "";
        if (this.trying === null) return;
        this.trying = null;
        this.changed();
    }

    press(id) {
        const room = this.rooms().find((r) => r.id === id);
        if (!room) return;
        this.touched = true;
        this.note = "";
        if (!room.owned) {
            this.trying = this.trying === id ? null : id;
            return this.changed();
        }
        this.trying = null;
        this.keep(id);
        if (this.list) this.ask("POST", "/wear", {kind: "room", item: id}, () => {}, () => { this.note = "Kept in this browser only. Try again later."; this.changed(); });
    }

    rooms() { return [RoomPicker.USUAL].concat(this.list || RoomPicker.FREE); }

    html() {
        const esc = (text) => String(text == null ? "" : text).replace(/[&<>"']/g, (c) => "&#" + c.charCodeAt(0) + ";"), now = this.trying === null ? this.chosen : this.trying, tried = this.trying === null ? null : this.rooms().find((r) => r.id === this.trying);
        const shop = "<a href='merchant.html#looks' target='_blank' rel='noopener'>";
        return "<div class='rp-rooms' role='group' aria-label='Room'><h3>Room <small>only you see it</small></h3><div class='rp-list'>" + this.rooms().map((r) => "<button type='button' data-room='" + esc(r.id || "usual") + "' aria-pressed='" + (r.id === now) + "'" + (r.owned ? "" : " class='rp-locked'") + "><span>" + esc(r.name) + "</span>" + (r.owned ? "" : "<small>" + Number(r.price).toLocaleString("en-US") + "</small>") + "</button>").join("") + "</div>"
            + "<p class='rp-note' role='status'>" + (this.note ? esc(this.note) : tried ? "Just looking. " + esc(tried.name) + " is " + Number(tried.price).toLocaleString("en-US") + " credits " + shop + "at the Merchant</a>." : this.list && this.list.some((r) => !r.owned) ? "Press one with a price to look around. They are " + shop + "at the Merchant</a>." : "") + "</p></div>";
    }

    /** A press on something in html(). True when it was one of its buttons. */
    pressed(element) {
        const button = element.closest("[data-room]");
        if (button) this.press(button.getAttribute("data-room").replace(/^usual$/, ""));
        return !!button;
    }
}
