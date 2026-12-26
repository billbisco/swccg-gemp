/**
 * Brings the game page back by itself after a restart of the server (swccg-guild/work#1806). Games for more than two
 * players and Play now games are saved and go on after a restart, but the page used to stop with "press F5", and
 * everybody at the table waited for whoever had not read it. A page is told here about every failed request; while the
 * server is away it asks every few seconds and loads itself again as soon as the game answers.
 */
class ServerBack {
    static EVERY = 5000;
    static GAME_MISSING = 150000; // saved games are put back about a minute after the start
    static SERVER_AWAY = 900000;
    static STORE = "gempServerBack";

    /** page: gameId, saved() - does this game go on after a restart?, say(text), ask(callback(status)), reload(), giveUp(status) */
    constructor(page, clock, timer, store) {
        this.page = page;
        this.clock = clock || (() => Date.now());
        this.timer = timer || ((run, wait) => setTimeout(run, wait));
        this.store = store;
        this.waiting = false;
    }

    static isAway(status) {
        return status === 0 || status === 502 || status === 503 || status === 504;
    }

    /** A request of the page failed. True: this takes care of it, and the page says nothing more. */
    failed(status) {
        if (this.waiting)
            return true;
        const missing = status === 404 && (this.page.saved() || this.reloadedLately());
        if (!missing && !ServerBack.isAway(status))
            return false;
        this.waiting = true;
        this.since = this.clock();
        this.missingSince = null;
        this.page.say(missing ? "The server has just started. Your game is being put back on the table; this page goes on by itself."
            : this.page.saved() ? "The server is not answering; it may be getting an update. Your game is saved, and this page goes on by itself."
                : "The server is not answering. This page tries again by itself.");
        this.next();
        return true;
    }

    next() {
        const turn = this.turn = (this.turn || 0) + 1;
        this.timer(() => { if (turn === this.turn) this.ask(); }, ServerBack.EVERY);
    }

    ask() {
        const turn = this.turn;
        this.page.ask((status) => { if (turn === this.turn) this.answered(status); });
    }

    /** The player is back from another app, or the connection is: no need to wait for the next turn. */
    wake() {
        if (!this.waiting)
            return;
        this.turn++;
        this.ask();
    }

    answered(status) {
        const now = this.clock();
        if (status === 404) {
            if (this.missingSince == null)
                this.missingSince = now;
            // A game that is not saved does not come back
            if (!this.page.saved() && !this.reloadedLately() || now - this.missingSince > ServerBack.GAME_MISSING)
                return this.stop(status);
        } else if (!ServerBack.isAway(status)) {
            this.remember(now);
            return this.page.reload(); // 401 as well: the new page signs in again
        } else if (now - this.since > ServerBack.SERVER_AWAY)
            return this.stop(status);
        this.next();
    }

    stop(status) {
        this.waiting = false;
        this.forget();
        this.page.giveUp(status);
    }

    // The page that was just loaded again does not know yet how many players there are.
    remember(now) {
        try { this.store.setItem(ServerBack.STORE, this.page.gameId + " " + now + " " + this.page.saved()); } catch (e) { /* no storage */ }
    }

    forget() {
        try { this.store.removeItem(ServerBack.STORE); } catch (e) { /* no storage */ }
    }

    reloadedLately() {
        try {
            const [game, when, saved] = (this.store.getItem(ServerBack.STORE) || "").split(" ");
            return game === String(this.page.gameId) && saved === "true" && this.clock() - Number(when) < 2 * ServerBack.GAME_MISSING;
        } catch (e) {
            return false;
        }
    }
}
