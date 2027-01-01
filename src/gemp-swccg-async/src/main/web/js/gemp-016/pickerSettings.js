/**
 * PickerSettings: what the pickers remember on the account (favorite formats and so on), in the store of the saved game
 * settings, under the form "picker" (SavedPickerSettings.java). Every picker has one object of texts.
 */
class PickerSettings {
    constructor(comm) {
        this.comm = comm;
        this.values = {};
        this.listeners = [];
        this.waiting = Promise.resolve();
    }

    /** One for the page, so that all its pickers agree. */
    static of(comm) {
        if (!PickerSettings.shared)
            PickerSettings.shared = new PickerSettings(comm);
        return PickerSettings.shared;
    }

    get(picker) {
        return this.values[picker] || {};
    }

    /** Runs fn now if the saved values are here, and every time they change. */
    listen(fn) {
        this.listeners.push(fn);
        if (this.loaded)
            fn();
    }

    /** Takes over saved settings that the page has already fetched: {"picker|formats": {...}, "play|open": {...}}. */
    take(saved) {
        const values = {};
        for (const key in saved)
            if (key.indexOf("picker|") === 0)
                values[key.substring(7)] = saved[key];
        this.values = values;
        this.loaded = true;
        this.listeners.forEach((fn) => fn());
    }

    refresh() {
        return this.waiting = this.waiting.then(() => this.fetch()).then((saved) => {
            if (saved)
                this.take(saved);
        });
    }

    fetch() {
        return new Promise((resolve) => this.comm.getGameSettings(resolve, PickerSettings.errors(resolve)));
    }

    /**
     * Shows the change at once, then makes it again on what the account has by now (another window may have changed it)
     * and saves that. Without an account it lasts as long as the page.
     */
    change(picker, fn) {
        const apply = () => {
            this.values[picker] = fn(Object.assign({}, this.get(picker)));
            this.listeners.forEach((listener) => listener());
        };
        apply();
        return this.waiting = this.waiting.then(() => this.fetch()).then((saved) => {
            if (!saved)
                return null;
            this.take(saved);
            apply();
            return new Promise((resolve) => this.comm.saveGameSettings("picker", picker, this.get(picker), resolve, PickerSettings.errors(resolve)));
        });
    }

    static errors(resolve) {
        const none = () => resolve(null), errors = {};
        ["0", "400", "401", "403", "404", "500", "502", "503"].forEach((status) => errors[status] = none);
        return errors;
    }
}
window.PickerSettings = PickerSettings;
