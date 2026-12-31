/**
 * What both draft pages (draftUi.js, soloDraftUi.js) share: where the cards lie, how a card is reached without a mouse, and
 * that a finger looks at a card before it is picked, as a pick can't be taken back and the cards are small on a phone.
 */
var DraftCards = {
    touch: window.matchMedia("(pointer: coarse)").matches,

    /** Asks for the page's two parts: a phone gives the cards to choose from more of it. */
    panes: function (ui) {
        return {
            applyDefaultStyles: true,
            onresize: function () { ui.layoutUI(true); },
            north__minSize: "30%",
            north__size: DraftCards.touch ? Math.round($(window).height() * 0.58) : "auto"
        };
    },

    /** The words on top, the cards to choose from under them, the drafted ones below. */
    layout: function (ui) {
        // The window after turning the phone
        if (ui.infoDialog != null)
            DraftCards.fit(ui);
        var messageHeight = 40, padding = 5;
        var topWidth = ui.topDiv.width(), topHeight = ui.topDiv.height();
        var bottomWidth = ui.bottomDiv.width(), bottomHeight = ui.bottomDiv.height();
        ui.picksDiv.css({position:"absolute", left:padding, top:messageHeight + padding, width:topWidth - padding * 2, height:topHeight - messageHeight - padding * 2});
        ui.picksCardGroup.setBounds(0, 0, topWidth - padding * 2, topHeight - messageHeight - padding * 2);
        ui.draftedDiv.css({position:"absolute", left:padding, top:padding, width:bottomWidth - padding * 2, height:bottomHeight - padding * 2});
        ui.draftedCardGroup.setBounds(0, 0, bottomWidth - padding * 2, bottomHeight - padding * 2);
    },

    /** Tab goes along the cards; Enter picks, I shows the card. */
    install: function (showDetails) {
        CardAccess.install($("body"), function (cardElem) { showDetails(cardElem); });
    },

    /** The card, large, with a button that picks it. pick is null for a card that was drafted. */
    ask: function (ui, pick) {
        if (!pick) {
            DraftCards.fit(ui);
            return;
        }
        var button = $("<button type='button' class='draftPick'>Pick this card</button>").button().click(function (event) {
            event.stopPropagation();
            ui.infoDialog.dialog("close");
            pick();
        });
        ui.infoDialog.prepend(button);
        DraftCards.fit(ui);
    },

    /** With a finger: the whole window is in sight, the button and the link under the card, or beside it on a phone on its side. */
    fit: function (ui) {
        if (!DraftCards.touch || !ui.infoDialog.dialog("isOpen"))
            return;
        var width = $(window).width(), height = $(window).height(), beside = height < 500 && width > height;
        var picture = ui.infoDialog.children(":has(.fullcard)").css({zoom: 1, float: "none"}).addClass("draftPicture");
        ui.infoDialog.toggleClass("draftBeside", beside).dialog("option", {width: Math.min(width - 8, beside ? 640 : 420), height: "auto"});
        var card = picture.find(".fullcard").parent();
        // Beside: the button has 200px; under it: the button and the link have their height
        var room = {width: ui.infoDialog.width() - (beside ? 200 : 0), height: height - 8 - 60 - (beside ? 0 : 110)};
        var size = {width: card[0].style.width, height: card[0].style.height};
        picture.css({zoom: Math.min(1, room.width / parseInt(size.width, 10), room.height / parseInt(size.height, 10)), width: size.width, height: size.height});
        ui.infoDialog.dialog("option", "position", {my: "center", at: "center", of: window, collision: "fit"});
    }
};
