/**
 * Who can join a table and who can watch its game: the two questions of the Create Table form, how the hall's lists show
 * the answers, and "Invite", with which a host names more players while the table waits. The server checks all of it
 * (HallServer, TableAccess); here it is only asked and shown. Names of players are only ever set as text.
 */
class PlayerNames {
    /** A box to choose players in, each added to a list under it. hall: the hall page; what: "invite" or "let watch". */
    constructor(hall, id, label) {
        this.names = [];
        this.input = $("<input class='play-form-input' type='text' maxlength='50' placeholder='Player name'>").attr("id", id);
        this.list = $("<ul class='invitee-list'></ul>").attr("aria-label", label).hide();
        this.row = $("<div class='play-form-row table-access-names'></div>").append($("<label class='play-form-label'></label>").attr("for", id).text(label), this.input,
            $("<button type='button' class='invitee-add'>Add</button>").button().click(() => this.add()), this.list);
        const errors = (failed) => ({"0": failed, "401": failed, "403": failed, "500": failed});
        this.picker = new PlayerPicker(this.input, {
            search: (prefix, limit, done, failed) => hall.comm.searchHallPlayers(prefix, limit, (json) => done((json && json.players) || []), errors(() => failed())),
            players: () => hall.hallPlayerNames || [],
            self: () => (hall.userInfo && hall.userInfo.name) || "",
            onPick: () => this.add(),
            chosen: () => this.names
        });
        // Enter adds the typed name, also twice in a row; with a name marked in the open list it chooses that one
        this.input.bind("keydown", (event) => {
            if (event.which === 13 && !event.isDefaultPrevented()) {
                event.preventDefault();
                this.add();
            }
        });
    }

    /** Puts the name in the box on the list; one that is there already is not added twice. */
    add() {
        const name = $.trim(this.picker.val());
        if (name !== "" && !PlayerPicker.contains(this.names, name))
            this.names.push(name);
        this.picker.val("");
        this.draw();
        this.input.focus();
    }

    set(names) {
        this.names = names.slice();
        this.picker.val("");
        this.draw();
    }

    /** Those on the list, and a name still in the box. */
    all() {
        const typed = $.trim(this.picker.val());
        return typed === "" || PlayerPicker.contains(this.names, typed) ? this.names.slice() : this.names.concat(typed);
    }

    draw() {
        this.list.empty().toggle(this.names.length > 0);
        this.names.forEach((name, index) => {
            const remove = $("<button type='button'>×</button>").attr("aria-label", "Remove " + playerNameText(name)).click(() => {
                this.names.splice(index, 1);
                this.draw();
                this.input.focus();
            });
            this.list.append($("<li></li>").append($("<span></span>").text(playerNameText(name)), remove));
        });
    }
}

class TableAccessForm {
    constructor(hall) {
        const choice = (id, label, choices) => {
            const select = $("<select class='play-form-select'></select>").attr("id", id);
            choices.forEach(([value, text]) => select.append($("<option></option>").attr("value", value).text(text)));
            select.change(() => this.sync());
            return {select: select, row: $("<div class='play-form-row'></div>").append($("<label class='play-form-label'></label>").attr("for", id).text(label), select)};
        };
        this.join = choice("whoCanJoin", "Who can join", [["anyone", "Anyone"], ["named", "Only players I name"]]);
        this.invited = new PlayerNames(hall, "inviteeInput", "Players who can join");
        this.watch = choice("whoCanWatch", "Who can watch", [["anyone", "Anyone"], ["named", "Only players I name"], ["nobody", "Nobody"]]);
        this.watchers = new PlayerNames(hall, "watcherInput", "Players who can watch");
        this.note = $("<div class='play-subtitle table-access-note'>Administrators can still watch, for example to look into a reported game.</div>");
        this.root = $("<div class='table-access'></div>").append(this.join.row, this.invited.row, this.watch.row, this.watchers.row, this.note);
        this.sync();
    }

    sync() {
        this.invited.row.toggle(this.join.select.val() === "named");
        this.watchers.row.toggle(this.watch.select.val() === "named");
        this.note.toggle(this.watch.select.val() !== "anyone");
    }

    /** "Invite to table" in a player's menu: a table for this player. */
    inviteOnly(name) {
        this.join.select.val("named");
        this.invited.set([name]);
        this.sync();
    }

    /** What the server is sent, or {error: what is missing}. */
    values() {
        const join = this.join.select.val(), watch = this.watch.select.val();
        const invited = join === "named" ? this.invited.all() : [], watchers = watch === "named" ? this.watchers.all() : [];
        if (join === "named" && !invited.length)
            return {error: "Name at least one player who can join, or let anyone join."};
        if (watch === "named" && !watchers.length)
            return {error: "Name at least one player who can watch, or choose Anyone or Nobody."};
        return {isInviteOnly: join === "named", invited: invited.join(", "), isPrivate: watch !== "anyone", watch: watch, watchers: watchers.join(", ")};
    }
}

const TableAccess = {
    /** Everybody may join and watch. */
    OPEN: {isInviteOnly: false, invited: "", isPrivate: false, watch: "anyone", watchers: ""},

    /** Whether this viewer may take a seat, from a row of the hall. */
    mayJoin: function (row) {
        return row.getAttribute("isInviteOnly") !== "true" || row.getAttribute("invitedYou") === "true";
    },

    /** The words for a waiting table that is not open to all: [{text, title}]. */
    words: function (row) {
        const words = [], invited = row.getAttribute("invited"), watch = row.getAttribute("watch");
        if (row.getAttribute("isInviteOnly") === "true")
            words.push("Invite only" + (invited ? ": " + invited.split(", ").map(playerNameText).join(", ") : ""));
        if (watch === "nobody")
            words.push("Nobody can watch");
        else if (watch === "named")
            words.push("Only named players can watch");
        return words;
    },

    /** The same as lines under the table's name. */
    show: function (cell, row) {
        TableAccess.words(row).forEach((text) => cell.append($("<div class='table-access-chip'></div>").append($("<span aria-hidden='true'>\u{1F512} </span>"), document.createTextNode(text))));
    },

    /** The host's button to invite more players, for a waiting table that only those invited can join. */
    inviteButton: function (hall, tableId, row) {
        if (row.getAttribute("youAreHost") !== "true" || row.getAttribute("isInviteOnly") !== "true")
            return null;
        return $("<button type='button' class='table-invite'>Invite</button>").button().click(() => TableAccess.openInvite(hall, tableId));
    },

    openInvite: function (hall, tableId) {
        const names = new PlayerNames(hall, "inviteMoreInput", "Players to invite"), error = $("<div class='join-result' role='alert'></div>").hide();
        const failed = (message) => error.text(message).show();
        const lost = () => failed("The server did not answer. Try again.");
        const content = $("<div class='table-invite-more'></div>").append($("<p>They can join until the game starts.</p>"), names.row, error);
        content.dialog({
            title: "Invite players", modal: true, resizable: false, width: Math.min(460, $(window).width() - 16),
            buttons: {
                "Invite": () => {
                    const all = names.all();
                    if (!all.length)
                        return failed("Name at least one player.");
                    hall.comm.invitePlayers(tableId, all.join(", "), (xml) => {
                        const root = xml && xml.documentElement;
                        if (root && root.tagName === "error")
                            failed(root.getAttribute("message"));
                        else
                            content.dialog("close");
                    }, {"0": lost, "400": lost, "401": lost, "403": lost, "500": lost, "502": lost, "503": lost});
                },
                "Cancel": () => content.dialog("close")
            },
            close: () => content.dialog("destroy").remove()
        });
        names.input.focus();
    }
};
window.PlayerNames = PlayerNames;
window.TableAccessForm = TableAccessForm;
window.TableAccess = TableAccess;
if (typeof module !== "undefined")
    module.exports = {PlayerNames, TableAccessForm, TableAccess};
