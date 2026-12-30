// Shared GEMP Mobile / Desktop view-switch helper (swccg-guild/work#1962; first adopter: Sabacc #1961).
// Each game stores its own choice per device in localStorage under gempViewMode.<game>:
// "auto" (default: phones and tablets open in Mobile, computers in Desktop), "mobile", or "desktop".
// Kept separate from main-table Classic/Art (?view=) and Deck Builder layouts (?layout=).
var ViewMode = (function () {
    var PREFIX = "gempViewMode.";
    var VALID = { auto: true, mobile: true, desktop: true };

    function key(game) {
        return PREFIX + String(game || "default");
    }

    function storage(store) {
        if (store)
            return store;
        try { return window.localStorage; } catch (e) { return null; }
    }

    function normalize(value) {
        return VALID[value] ? value : "auto";
    }

    /** Saved choice for this game on this device: "auto", "mobile", or "desktop". */
    function get(game, store) {
        var s = storage(store);
        if (!s)
            return "auto";
        try { return normalize(s.getItem(key(game))); } catch (e) { return "auto"; }
    }

    /** Save the choice for this game on this device only. */
    function set(game, mode, store) {
        var clean = normalize(mode);
        var s = storage(store);
        if (s) {
            try { s.setItem(key(game), clean); } catch (e) { }
        }
        return clean;
    }

    /** URL override (?viewMode=auto|mobile|desktop), else the saved per-game choice. */
    function wanted(game, search, store) {
        var q = search != null ? search : (typeof window !== "undefined" && window.location ? window.location.search : "");
        var m = /[?&]viewMode=(auto|mobile|desktop)(&|$)/i.exec(q || "");
        if (m)
            return normalize(m[1].toLowerCase());
        return get(game, store);
    }

    /** Whether this device uses touch as its primary pointer (phones and tablets). */
    function isTouch(win) {
        var w = win || (typeof window !== "undefined" ? window : null);
        if (!w)
            return false;
        try {
            if (w.matchMedia && w.matchMedia("(pointer: coarse)").matches)
                return true;
        } catch (e) { }
        try {
            if (w.navigator && typeof w.navigator.maxTouchPoints === "number" && w.navigator.maxTouchPoints > 0)
                return true;
        } catch (e) { }
        return false;
    }

    /** Automatic default for a window of size w x h: phones and tablets -> "mobile", computers -> "desktop". */
    function autoDefault(w, h, opts) {
        opts = opts || {};
        if (opts.desktopSite)
            return "desktop";
        var touch = typeof opts.touch === "boolean" ? opts.touch : isTouch(opts.win);
        if (w <= 640)
            return "mobile";
        if (w > h && h <= 520 && w <= 960)
            return "mobile";
        if (touch && Math.min(w, h) <= 1024)
            return "mobile";
        return "desktop";
    }

    /** Orientation inside Mobile view: "side" (landscape) or "upright" (portrait).
     *  An open keyboard can make an upright phone wider than tall, so require w >= 500 for "side". */
    function mobileOrientation(w, h) {
        return (w > h && w >= 500) ? "side" : "upright";
    }

    /** Resolve the effective layout for a game at viewport w x h. */
    function resolve(game, w, h, opts) {
        opts = opts || {};
        var choice = wanted(game, opts.search, opts.store);
        var autoDef = autoDefault(w, h, opts);
        var active = choice === "auto" ? autoDef : choice;
        return {
            choice: choice,
            active: active,
            orientation: active === "mobile" ? mobileOrientation(w, h) : null,
            autoDefault: autoDef
        };
    }

    var api = {
        key: key,
        get: get,
        set: set,
        wanted: wanted,
        isTouch: isTouch,
        autoDefault: autoDefault,
        mobileOrientation: mobileOrientation,
        resolve: resolve
    };
    if (typeof module !== "undefined" && module.exports)
        module.exports = api;
    return api;
})();
