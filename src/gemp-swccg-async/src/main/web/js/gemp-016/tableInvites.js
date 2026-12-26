/**
 * "Somebody invites you to a table": a line above the hall's buttons, on every page of the hall, for as long as the
 * invitation can be answered (swccg-guild/work#357). Before this, the invited player saw only a green row in the list of
 * tables, and nothing at all on another page of the hall or in another browser tab. A new invitation also plays the
 * hall's sound and is named in the title of a tab that is not in front. Nothing is said for a host the player muted.
 */
class TableInvites {
    /** hall: {muted(name), playing(), sound(), title(text or null), draw(invites)}, see onPage below. now: for tests. */
    constructor(hall, now) {
        this.hall = hall;
        this.now = now || Date.now;
        this.open = [];         // {id, host, format, words} in the order they came
        this.declined = {};     // table ids answered with "Not now"
        this.sounded = {};      // host -> when their last invitation was heard
        this.loaded = false;
    }

    /** One table of the hall. invite: {host, format, words}, or null when this player cannot take a seat by invitation. */
    update(id, invite) {
        const at = this.open.findIndex((other) => other.id === id);
        if (invite == null || this.declined[id] || this.hall.muted(invite.host)) {
            if (at >= 0) {
                this.open.splice(at, 1);
                this.show();
            }
            return;
        }
        const line = {id: id, host: invite.host, format: invite.format, words: invite.words};
        if (at >= 0) {
            this.open[at] = line;
        } else {
            this.open.push(line);
            this.ring(invite.host);
        }
        this.show();
    }

    /** The first list of tables is drawn: an invitation from now on is new, and heard. */
    ready() {
        this.loaded = true;
    }

    /** Not for what was there before the page opened, not in the middle of a game, and once a minute for each host. */
    ring(host) {
        const last = this.sounded[host];
        if (!this.loaded || this.hall.playing() || (last != null && this.now() - last < TableInvites.QUIET))
            return;
        this.sounded[host] = this.now();
        this.hall.sound();
    }

    notNow(id) {
        this.declined[id] = true;
        this.update(id, null);
    }

    show() {
        this.hall.title(this.open.length ? "Invitation from " + (this.open[this.open.length - 1].host || "a player") : null);
        this.hall.draw(this.open);
    }

    /** The line itself, and the title of the browser tab. Names and descriptions are only ever set as text. */
    static onPage(hallUi) {
        const box = $("<div id='table-invites' role='status' aria-live='polite'></div>").hide().insertBefore($("#main > .buttons-gutter").first());
        const plainTitle = document.title;
        let news = null;
        const setTitle = () => { document.title = news != null && document.hidden ? news + " - " + plainTitle : plainTitle; };
        document.addEventListener("visibilitychange", setTitle);
        const invites = new TableInvites({
            muted: (name) => typeof isUserMuted === "function" && !!isUserMuted(name),
            playing: () => $("table.playingTables tr.played").length > 0,
            sound: () => hallUi.playSound("gamestart"),
            title: (text) => { news = text; setTitle(); },
            draw: (open) => {
                box.empty().toggle(open.length > 0);
                open.forEach((invite) => box.append(TableInvites.line(hallUi, invites, invite)));
            }
        });
        return invites;
    }

    static line(hallUi, invites, invite) {
        const text = $("<span class='table-invite-text'></span>").append($("<b></b>").text(invite.host ? playerNameText(invite.host) : "A player"),
            document.createTextNode(" invites you to a table: " + invite.format + (invite.words ? " \u00b7 " + invite.words : "")));
        const join = $("<button type='button' class='table-invite-join'>Join table</button>").button().click(() => {
            // the table's own button knows the deck, the sides and the seats
            $("table.waitingTables .table" + invite.id + " .table-join", hallUi.tablesDiv).first().click();
        });
        const later = $("<button type='button' class='table-invite-later'>Not now</button>").button().click(() => invites.notNow(invite.id));
        return $("<div class='table-invite-line'></div>").append(text, join, later);
    }
}
/** For this long after one invitation, others of the same host come without a sound. */
TableInvites.QUIET = 60000;
window.TableInvites = TableInvites;
if (typeof module !== "undefined")
    module.exports = TableInvites;
