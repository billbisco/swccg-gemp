/**
 * The game page on a phone. The Art and the 3D table have a layout of their own for phones, which needs the page to be as wide as the
 * phone. The Classic table has none: there a phone shows it as before, a wide page made small. So the page's width goes
 * with the table (BigGames.savedTable, GameViews.show). Tablets and computers are left alone.
 */
var PhoneScreen = {
    /** The same line as in the deckbuilder (deckBuild.html); it is about the device, not about a narrow window. */
    is: function () {
        return typeof screen !== "undefined" && Math.min(screen.width, screen.height) < 600;
    },

    /** Called before the page is drawn, and again when the player changes the table. */
    fit: function (table) {
        if (!PhoneScreen.is())
            return;
        var tag = document.querySelector("meta[name=viewport]");
        if (tag == null) {
            tag = document.createElement("meta");
            tag.name = "viewport";
            document.head.appendChild(tag);
        }
        var content = table !== "original" ? "width=device-width, initial-scale=1" : "width=980";
        if (tag.content !== content)
            tag.content = content;
    }
};
