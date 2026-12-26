/*
 * card.html?card=1_168: one card with its text, its versions and the formats that allow it, for anybody. The details are those of the deck builder
 * (CardDetailsPanel); here they stand in the page and not in a window. Choosing another version changes the address, which "Copy link" copies.
 */
class CardPage extends CardDetailsPanel {
    constructor(root) {
        super({infoDialog: $("<div></div>"), detailsDiv: $("<div></div>")}, {canAdd: () => false});
        this.root = root;
        this.follow();
        window.addEventListener("popstate", () => this.follow());
    }

    follow() {
        const id = new URLSearchParams(location.search).get("card");
        if (id)
            this.load(id, false);
        else
            this.failed("No card was given", "The link is not complete.");
    }

    failed(title, text) {
        document.title = title + " - Gemp-Swccg";
        this.root.attr("aria-busy", "false").empty().append($("<h1>").text(title), $("<p role='alert'></p>").text(text));
    }

    load(id, keepPlace) {
        const request = ++this.request;
        $.ajax({type: "GET", url: GEMP_SERVER + "/deck/cardDetails", cache: false, dataType: "json", data: {blueprintId: id}, success: (details) => {
            if (request === this.request)
                this.showCard(details, keepPlace);
        }, error: (xhr) => {
            if (request !== this.request)
                return;
            if (xhr.status === 404)
                this.failed("This card is not here", "The link is not complete, or the card has another number now.");
            else
                this.failed("This card could not be loaded", "Please try again in a moment.");
        }});
    }

    /** Another version was chosen in the list. */
    display(card) {
        history.pushState(null, "", CardDetailsPanel.address(card.blueprintId));
        this.load(card.blueprintId, true);
    }

    showCard(details, keepPlace) {
        const card = CardDetailsPanel.cardOf(details.version), pictures = $("<div>", {"class": "card-page-pictures"});
        const back = fixedImages[card.bareBlueprint + "_BACK"] ? card.backSideImageUrl : null;
        [[card.imageUrl, details.title], [back, details.title + ", back side"]].forEach(([address, words]) => {
            if (address)
                $("<img>", {src: address, alt: words}).toggleClass("card-page-wide", card.blueprintHorizontal).appendTo(pictures);
        });
        const text = this.draw(card, details);
        // The page has the heading that the window has in its details
        text.children("h3").first().replaceWith($("<h1>").text(details.title));
        text.children("h4").each(function () { $(this).replaceWith($("<h2>").text($(this).text())); });
        if (card.hasWikiInfo())
            $("<p>").append($("<a>", {href: card.getWikiLink()}).text("This card on the wiki")).appendTo(text);
        document.title = details.title + " - Gemp-Swccg";
        this.root.attr("aria-busy", "false").empty().append(pictures, text);
        if (keepPlace)
            text.find("button[aria-pressed=true]").focus();
    }
}
