/*
 * One-tab stash of the deck on screen, written just before the silent sign-in
 * navigates deckBuild.html away (work #1713). sessionStorage stays with this tab,
 * so a second deck-builder window does not see it. No jQuery, so node can test it.
 */
var SwccgDeckSessionRestore = {
    KEY: "swccg.deckBuild.sessionRestore",
    /** Long enough for a Play restart and the silent sign-in round trip. */
    MAX_AGE_MS: 45 * 60 * 1000,
    MAX_CARDS: 5000,

    deckName: function (name) {
        if (name == null || name === "")
            return null;
        if (typeof name !== "string" || name.length > 80)
            return undefined;
        return name;
    },

    text: function (value) {
        if (value == null)
            return null;
        if (typeof value !== "string" || value.length > 8000)
            return undefined;
        return value;
    },

    /** A list of cards, or null when the list is not usable. */
    cards: function (list) {
        if (!Array.isArray(list))
            return null;
        var out = [];
        for (var i = 0; i < list.length; i++) {
            var card = list[i];
            if (card == null || typeof card.blueprintId !== "string" || card.blueprintId.length < 1 || card.blueprintId.length > 80)
                return null;
            var testingText = this.text(card.testingText);
            var backSideTestingText = this.text(card.backSideTestingText);
            if (testingText === undefined || backSideTestingText === undefined)
                return null;
            var horizontal = card.horizontal;
            if (horizontal != null && typeof horizontal !== "string" && typeof horizontal !== "boolean")
                return null;
            out.push({
                blueprintId: card.blueprintId,
                testingText: testingText,
                backSideTestingText: backSideTestingText,
                horizontal: horizontal == null ? null : horizontal
            });
        }
        return out;
    },

    /**
     * @param snapshot {deck, outside, maybe} from the on-screen deck; maybe: the Maybe pile, if the page has one
     * @param meta {deckName, sampleDeck, path, notes}
     * @return the object to store, or null when there is nothing worth putting back
     */
    payload: function (snapshot, meta, now) {
        if (snapshot == null || meta == null || typeof now !== "number" || typeof meta.path !== "string")
            return null;
        if (meta.path.length < 1 || meta.path.length > 300)
            return null;
        var deck = this.cards(snapshot.deck);
        var outside = this.cards(snapshot.outside);
        var maybe = this.cards(snapshot.maybe || []), notes = this.text(meta.notes);
        if (deck == null || outside == null || maybe == null || notes === undefined || deck.length + outside.length + maybe.length > this.MAX_CARDS)
            return null;
        var name = this.deckName(meta.deckName);
        if (name === undefined)
            return null;
        if (deck.length + outside.length + maybe.length === 0 && !notes && name == null)
            return null;
        return {
            v: 1,
            at: now,
            path: meta.path,
            deckName: name,
            sampleDeck: meta.sampleDeck === true,
            deck: deck,
            outside: outside,
            maybe: maybe,
            notes: notes || ""
        };
    },

    /** The stored deck for this exact URL, or null when it must not be applied. */
    read: function (raw, now, path) {
        if (typeof raw !== "string" || typeof now !== "number" || typeof path !== "string")
            return null;
        var stored;
        try {
            stored = JSON.parse(raw);
        } catch (e) {
            return null;
        }
        if (stored == null || stored.v !== 1 || typeof stored.at !== "number")
            return null;
        if (stored.at > now + 60000 || now - stored.at > this.MAX_AGE_MS)
            return null;
        if (stored.path !== path)
            return null;
        return this.payload(stored, stored, stored.at);
    }
};

if (typeof module !== "undefined")
    module.exports = SwccgDeckSessionRestore;
