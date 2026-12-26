/**
 * The game page on a phone. The New table has a layout of its own for phones, which needs the page to be as wide as the
 * phone. The Classic table has none: there a phone shows it as before, a wide page made small. So the page's width goes
 * with the table (BigGames.savedTable, GameViews.show). A tablet does the same: there the New table has a layout for a page
 * held upright (nt-tall in newTable.css). Computers are left alone.
 */
var PhoneScreen = {
    /** The same line as in the deckbuilder (deckBuild.html); it is about the device, not about a narrow window. */
    is: function () {
        return typeof screen !== "undefined" && Math.min(screen.width, screen.height) < 600;
    },

    /** A finger is what points here, as on phones and tablets; a laptop with a touch screen has its mouse. */
    finger: function () {
        return typeof window !== "undefined" && !!window.matchMedia && window.matchMedia("(pointer: coarse)").matches;
    },

    /** Called before the page is drawn, and again when the player changes the table. */
    fit: function (table) {
        var phone = PhoneScreen.is(), tag = document.querySelector("meta[name=viewport]");
        if (!phone && tag == null && (table !== "new" || !PhoneScreen.finger()))
            return;
        if (tag == null) {
            tag = document.createElement("meta");
            tag.name = "viewport";
            document.head.appendChild(tag);
        }
        var content = table === "new" ? "width=device-width, initial-scale=1" : "width=980";
        if (tag.content !== content)
            tag.content = content;
    }
};
