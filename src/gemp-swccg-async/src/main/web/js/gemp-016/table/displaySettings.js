/**
 * What the new table shows (swccg-guild/work#1458). One list describes every choice, its default and its label; the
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
        {key: "asking", label: "Always/never ask signs", on: true},
        // On by itself when the browser asks for less movement (simpleGraphics.js)
        {key: "simple", label: "Simple graphics", on: () => typeof SimpleGraphics !== "undefined" && SimpleGraphics.wanted()},
        {key: "log", label: "Chat and actions", on: true, phone: false, tall: false}
    ];
    static STORE = "gempTableDisplay";

    constructor(store, phone) {
        this.store = store;
        this.phone = phone;
        this.tall = false; // a tablet held upright (GameViews)
        this.saved = {};
        try {
            const saved = JSON.parse(store.getItem(DisplaySettings.STORE));
            if (saved && typeof saved === "object")
                this.saved = saved;
        } catch (e) { /* nothing saved, or storage is blocked: the defaults apply */ }
    }

    // A phone keeps its own values: what fits a desktop does not fit a phone. On a tablet held upright only the chat is another matter.
    storedKey(key) {
        const tall = !this.phone && this.tall && DisplaySettings.CHOICES.some((c) => c.key === key && c.tall !== undefined);
        return (this.phone ? "phone." : tall ? "tall." : "") + key;
    }

    get(key) {
        const value = this.saved[this.storedKey(key)];
        if (typeof value === "boolean")
            return value;
        const choice = DisplaySettings.CHOICES.find((c) => c.key === key);
        const usual = this.phone && choice.phone !== undefined ? choice.phone : !this.phone && this.tall && choice.tall !== undefined ? choice.tall : choice.on;
        return typeof usual === "function" ? usual() : usual;
    }

    toggle(key) {
        this.saved[this.storedKey(key)] = !this.get(key);
        try {
            this.store.setItem(DisplaySettings.STORE, JSON.stringify(this.saved));
        } catch (e) { /* kept for this page only */ }
    }
}
