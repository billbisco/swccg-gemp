/**
 * What the new table shows (ticket 1458). One list describes every choice, its default and its label; the
 * menu, the saved values and the drawing all read it, so a new choice is one new line here.
 */
class DisplaySettings {
    static CHOICES = [
        {key: "virtual", label: "V on virtual cards", on: true},
        // Off: next to the picture and the owner's bar a second stripe on every card says little (people, ships). It is
        // useful only for the cards beside the table, and there the details are one hover away.
        {key: "type", label: "Card color", on: false},
        {key: "owner", label: "Whose card", on: true},
        {key: "icons", label: "Force icons", on: true},
        {key: "power", label: "Total power", on: true},
        // One plain line below the usual questions (QuestionTips, below); a guest is here for the first time
        {key: "tips", label: "Tips for beginners", on: () => typeof location !== "undefined" && /[?&]guest=1(&|$)/.test(location.search)},
        {key: "asking", label: "Always/never ask signs", on: true},
        // What they chose at the Merchant (#2003). Switched off, my own stay; the Classic table has the switch in its Settings tab
        {key: "looks", label: "Other players' card backs and titles", on: true},
        // On by itself when the browser asks for less movement (simpleGraphics.js)
        {key: "simple", label: "Simple graphics", on: () => typeof SimpleGraphics !== "undefined" && SimpleGraphics.wanted()},
        {key: "log", label: "Chat and actions", on: true, phone: false},
        // The hand held as a fan (ticket 1954): each table has its own; the one of the Classic table is in the Settings tab
        {key: "fan", label: "Hand as a fan", on: true, views: ["new"]},
        {key: "fanClassic", label: "Hand as a fan on the Classic table", on: false, views: ["original"]},
        {key: "fan3d", label: "Hand as a fan", on: true, views: ["3d"]},
        {key: "kitchen", label: "Kitchen table", on: false, views: ["3d"]}
    ];
    static STORE = "gempTableDisplay";

    constructor(store, phone) {
        this.store = store;
        this.phone = phone;
        this.saved = {};
        try {
            const saved = JSON.parse(store.getItem(DisplaySettings.STORE));
            if (saved && typeof saved === "object")
                this.saved = saved;
        } catch (e) { /* nothing saved, or storage is blocked: the defaults apply */ }
    }

    // A phone keeps its own values: what fits a desktop does not fit a phone.
    storedKey(key) {
        return (this.phone ? "phone." : "") + key;
    }

    get(key) {
        const value = this.saved[this.storedKey(key)];
        if (typeof value === "boolean")
            return value;
        const choice = DisplaySettings.CHOICES.find((c) => c.key === key);
        const usual = this.phone && choice.phone !== undefined ? choice.phone : choice.on;
        return typeof usual === "function" ? usual() : usual;
    }

    /** What the menu of this table offers. */
    static offered(view) {
        return DisplaySettings.CHOICES.filter((c) => !c.views || c.views.indexOf(view) >= 0);
    }

    toggle(key) {
        this.saved[this.storedKey(key)] = !this.get(key);
        try {
            this.store.setItem(DisplaySettings.STORE, JSON.stringify(this.saved));
        } catch (e) { /* kept for this page only */ }
    }
}

/**
 * One line in plain words below the questions that every turn brings (ticket 1885). The questions name phases and
 * piles; who plays for the first time knows neither. Shown in the new table while "Tips for beginners" is on
 * (above): from the start for a guest, for others when they press it.
 */
var QuestionTips = {
    LIST: [
        [/^Choose starting location/, "This place is on the table from the start. The more icons on your side of it, the more Force you get each turn."],
        [/^Choose Activate action or Pass/, "Force pays for your cards. Press your Reserve Deck, in green, to get some. Pass when you have enough."],
        [/^Choose amount of Force to activate/, "Force pays for the cards you play this turn. If you are not sure, take all of it."],
        [/^Choose amount of Force to allow opponent to activate/, "Your opponent is getting Force. Press OK, unless you want to act before they have it all."],
        [/^Choose Control action or Pass/, "Where you have characters or ships and your opponent has none, you can often Force drain: they lose cards. Otherwise pass."],
        [/^Choose Deploy action or Pass/, "Bring cards from your hand to the table; Force pays for them. Green cards can be played now. Pass when you are done."],
        [/^Choose Battle action or Pass/, "Where you and your opponent both have characters or ships, you can start a battle for 1 Force. If you do not want to, pass."],
        [/^Choose Move action or Pass/, "Press a green card to move it to another place, or pass."],
        [/^Choose Draw action or Pass/, "Press your Force Pile, in green, to take cards from it into your hand. Pass ends your turn."],
        [/^Choose Force to lose/, "One card has to go for each Force you lose. Press a green pile, or a card in your hand that you can do without. When your piles are empty, you have lost."]
    ],

    OTHERS_TURN: "It is not your turn. Green cards could answer now; most of the time you just pass.",

    /** The tip for a question, or "". myTurn: the phases of a turn ask both players, and most of what they offer is for the one whose turn it is. */
    of: function (question, myTurn) {
        if (!myTurn && / action or Pass/.test(question || ""))
            return this.OTHERS_TURN;
        for (var i = 0; i < this.LIST.length; i++) {
            if (this.LIST[i][0].test(question || ""))
                return this.LIST[i][1];
        }
        return "";
    },

    html: function (question, myTurn) {
        var tip = this.of(question, myTurn);
        return tip ? "<span class='nt-tip'>" + tip + "</span>" : "";
    }
};
