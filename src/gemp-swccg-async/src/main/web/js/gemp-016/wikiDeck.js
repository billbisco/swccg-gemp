/*
 * Opening a deck from the wiki: deckBuild.html?wikideck=<file name of the page's GEMP importable deck>.
 * The words shown to the player and the checks on the address live here. The file itself is read by the server
 * (GET /deck/wiki), which passes on only cards it knows. No jQuery or DOM use, so tests run it under node.
 * Everything returned is plain text: show it with .text(), never as HTML.
 */
var SwccgWikiDeck = {
    /** A saved deck's name has at most 40 characters. */
    MAX_DECK_NAME: 40,
    MAX_LISTED: 12,

    /** The server checks the name again, with the same rules. */
    isValidName: function (name) {
        return typeof name === "string" && name.length <= 160 && name.indexOf("..") < 0 &&
            /^[^\s!-\/:-@\[-`{-~][^\x00-\x1f\x7f\/\\%?#:*"<>|\[\]{}]*\.txt$/.test(name);
    },

    /** The file's name as shown: no ".txt", spaces for underscores. */
    title: function (fileName) {
        return fileName.replace(/\.txt$/, "").replace(/[ _]+/g, " ").replace(/^ | $/g, "");
    },

    /** The name offered when the player saves the deck. */
    deckName: function (fileName) {
        return this.title(fileName).substring(0, this.MAX_DECK_NAME).replace(/ $/, "");
    },

    /** The sign-in page's address that comes back to this deck. uiRoot is "/play/" or the Test server's "/gemp-swccg/". */
    signInHref: function (uiRoot, search) {
        return "index.html?return=" + encodeURIComponent(uiRoot + "deckBuild.html" + search);
    },

    list: function (items) {
        var shown = items.slice(0, this.MAX_LISTED);
        if (items.length > shown.length)
            shown.push((items.length - shown.length) + " more");
        return shown.join(", ");
    },

    /**
     * What the player has to know about the opened deck, one sentence or two per line.
     * @param deck {title, missing: [{title, count}], standIns: [{title, played}], outside: number}
     */
    lines: function (deck) {
        var lines = ["\"" + deck.title + "\" is open. It isn't saved yet: change what you like, then press Save deck (the disk) to keep it."];
        var i, items;
        if (deck.missing.length > 0) {
            var copies = 0;
            items = [];
            for (i = 0; i < deck.missing.length; i++) {
                copies += deck.missing[i].count;
                items.push((deck.missing[i].count > 1 ? deck.missing[i].count + "x " : "") + deck.missing[i].title);
            }
            lines.push("Left out, because GEMP doesn't have " + (copies === 1 ? "this card" : "these cards") + " yet: " + this.list(items) + ".");
        }
        if (deck.standIns.length > 0) {
            items = [];
            for (i = 0; i < deck.standIns.length; i++) {
                var standIn = deck.standIns[i];
                items.push(standIn.played === standIn.title ? standIn.title + " (another version)" : standIn.title + " for " + standIn.played);
            }
            lines.push("GEMP doesn't have the version the player used, so the closest one is in its place: " + this.list(items) + ".");
        }
        if (deck.outside > 0)
            lines.push(deck.outside + (deck.outside === 1 ? " card is" : " cards are") + " outside the deck (Defensive Shields and the like), in the lower row.");
        return lines;
    },

    /** Why the deck did not open, by the server's status. */
    problem: function (status) {
        switch (String(status)) {
            case "400": return "This link doesn't name a deck file from the wiki.";
            case "404": return "The wiki has no such deck file. It may have been renamed: open the deck's wiki page and use its link again.";
            case "422": return "GEMP can't open this wiki file: it is a plain card list or it is damaged.";
            case "0": return "No connection to the server. Reload the page to try again.";
            default: return "The wiki didn't answer. Wait a moment, then reload the page.";
        }
    }
};

if (typeof module !== "undefined")
    module.exports = SwccgWikiDeck;
