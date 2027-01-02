// Shared GEMP Mobile / Desktop view-switch helper (ticket 1962; first adopter: Sabacc #1961).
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

    // ---- pages laid out by CSS (#1962, docs/view-switch.md). The narrow-screen rules of these pages look at the width of
    // the window, so Desktop view asks the phone for a window as wide as a computer's (the viewport line in the head).
    // The browser then draws all of it small, and two fingers enlarge it. Nothing is loaded again.
    var WIDE = 1180,    // as wide as a small laptop
        HIGH = 620,     // what a page needs in height: a phone lying on its side gets a wider window instead
        STRIP = 56;     // the strip below the page for the way back, in real pixels

    /** Whether this browser draws a page in a window of its own size: phones and tablets do, a computer with a touch
     *  screen does not. */
    function isHandheld(win) {
        var n = win.navigator || {}, ua = n.userAgent || "", coarse = false;
        if (/Windows|CrOS/.test(ua))
            return false;
        // an iPad says that it is a Mac; no Mac has a touch screen
        if (/Android|iPhone|iPad|iPod|Mobile|Silk/.test(ua) || (/Macintosh/.test(ua) && n.maxTouchPoints > 1))
            return true;
        try { coarse = win.matchMedia("(pointer: coarse)").matches; } catch (e) { }
        return coarse;
    }

    /** How wide the window of Desktop view is on a screen of w x h. */
    function desktopWidth(w, h) {
        return Math.round(Math.max(WIDE, w, w * HIGH / Math.max(120, h - STRIP)));
    }

    /** The viewport line for a view on a screen of w x h; own is the page's, for a phone. It never forbids enlarging. */
    function viewportFor(active, w, h, own) {
        return active !== "desktop" ? own : "width=" + desktopWidth(w, h) + (/viewport-fit=cover/.test(own) ? ", viewport-fit=cover" : "");
    }

    /** Whether the browser itself was asked for the desktop site: a phone with a window as wide as a computer's. */
    function asksDesktopSite(win) {
        var s = win.screen || {}, narrow = Math.min(s.width || 0, s.height || 0);
        var wide = win.document.documentElement.clientWidth, long = Math.max(s.width || 0, s.height || 0);
        // a large phone on its side has 900 points and more of its own
        return narrow > 0 && narrow < 700 && wide >= 900 && !(win.innerWidth > win.innerHeight && wide <= long + 10);
    }

    var SCREEN = "<svg viewBox='0 0 24 24' aria-hidden='true'><path d='M3 4.5h18v11.5H3zM12 16v4M8 20h8'/></svg>";

    function Page(game, win) {
        this.game = game;
        this.win = win;
        this.doc = win.document;
        this.root = this.doc.documentElement;
        try { this.store = win.localStorage; } catch (e) { this.store = null; }
        this.meta = this.doc.querySelector("meta[name=viewport]");
        this.own = this.line = this.meta ? this.meta.getAttribute("content") : "";
        // in a frame the page around it has the window; this page then just fits its frame
        this.works = !!this.meta && win.parent === win && isHandheld(win);
        this.paused = false;
        this.site = this.works && asksDesktopSite(win);
    }

    /** The screen in real pixels, whatever the window is set to now. */
    Page.prototype.screen = function () {
        var w = this.root.clientWidth, h = this.win.innerHeight, v = this.win.visualViewport, s = this.win.screen || {}, real = w;
        if (v && v.scale)
            real = v.width * v.scale;
        else if (s.width && this.root.classList.contains("gv-desktop"))
            real = w > h ? Math.max(s.width, s.height) : Math.min(s.width, s.height);
        return { w: real, h: real * h / Math.max(1, w) };
    };

    Page.prototype.choice = function () { return this.picked || wanted(this.game, this.win.location.search, this.store); };

    Page.prototype.active = function () {
        var choice = this.choice();
        return !this.works || this.paused ? "native" : choice === "auto" ? (this.site ? "desktop" : "mobile") : choice;
    };

    /** Whether the two views differ on this screen: a large tablet on its side is as wide as a computer. */
    Page.prototype.differs = function () {
        var s = this.screen();
        return s.w < WIDE * 0.95 || s.h < HIGH - STRIP;
    };

    Page.prototype.apply = function () {
        if (!this.works)
            return;
        var s = this.screen(), active = this.active(), desktop = active === "desktop", was = this.root.classList.contains("gv-desktop");
        var line = viewportFor(active, s.w, s.h, this.own), wide = desktopWidth(s.w, s.h);
        // the browser's own bars come and go: a slightly different height is no reason to lay everything out again
        if (line !== this.line && !(desktop && was && this.wide && Math.abs(wide / this.wide - 1) < 0.15)) {
            this.line = line;
            this.wide = desktop ? wide : 0;
            this.meta.setAttribute("content", line);
        }
        this.root.classList.toggle("gv-desktop", desktop);
        this.root.classList.toggle("gv-hand", !desktop);
        this.density(desktop ? s.w / this.wide : 0);
        if (desktop)
            this.root.style.setProperty("--gv-strip", Math.ceil(STRIP * this.wide / s.w) + "px");
        this.controls();
    };

    /** A page drawn small needs no more points than the screen has: the scenes of the minigames would draw nine times as many. */
    Page.prototype.density = function (scale) {
        var win = this.win;
        if (this.dense === undefined)
            this.dense = win.devicePixelRatio || 1;
        try {
            if (scale)
                Object.defineProperty(win, "devicePixelRatio", { configurable: true, writable: true, value: Math.max(1, this.dense * scale) });
            else if (this.thinned)
                Object.defineProperty(win, "devicePixelRatio", { configurable: true, writable: true, value: this.dense });
            this.thinned = !!scale;
        } catch (e) { }
    };

    Page.prototype.pick = function (mode) {
        this.picked = set(this.game, mode, this.store);  // from now on this counts, also against ?viewMode= in the address
        this.apply();
        var that = this;
        if (this.active() === "mobile" && this.site)
            this.win.setTimeout(function () {
                // the browser keeps its wide window whatever the page asks for
                if (asksDesktopSite(that.win))
                    that.say("Your browser asks for the desktop site. Turn that off in the browser's menu to see the Mobile view.");
            }, 400);
    };

    Page.prototype.say = function (words) {
        var note = this.doc.createElement("div"), that = this;
        note.className = "gv-note";
        note.setAttribute("role", "status");
        note.textContent = words;
        this.root.appendChild(note);
        this.win.setTimeout(function () { that.root.removeChild(note); }, 9000);
    };

    /** The buttons of the page: .gv-to-desktop in its top bar, .gv-menu with an empty .gv-choice in its menu. */
    Page.prototype.controls = function () {
        var that = this, differs = this.differs(), choice = this.choice(), desktop = this.active() === "desktop";
        if (!this.ready)
            return;
        each(this.doc.querySelectorAll(".gv-to-desktop"), function (b) { b.hidden = desktop || !differs || that.paused; });
        each(this.doc.querySelectorAll(".gv-menu"), function (m) { m.hidden = false; });
        each(this.doc.querySelectorAll(".gv-choice button"), function (b) { b.setAttribute("aria-pressed", String(b.getAttribute("data-view") === choice)); });
        this.back.hidden = !desktop || !differs;
        this.place();
    };

    /** The way back: at its real size in the lower right corner of what is seen, however much the page is enlarged. */
    Page.prototype.place = function () {
        var v = this.win.visualViewport, b = this.back, wide = this.root.clientWidth, high = this.win.innerHeight;
        if (b.hidden)
            return;
        var real = this.screen().w, scale = v && v.scale ? v.scale : real / wide, k = 1 / scale;
        var right = v ? v.offsetLeft + v.width : wide, low = v ? v.offsetTop + v.height : high;
        b.style.transform = "translate(" + (right - (b.offsetWidth + 8) * k) + "px," + (low - (b.offsetHeight + 6) * k) + "px) scale(" + k + ")";
    };

    Page.prototype.wire = function () {
        var that = this, doc = this.doc, win = this.win, asked = 0;
        this.ready = true;
        each(doc.querySelectorAll(".gv-to-desktop"), function (b) {
            if (!b.innerHTML.trim())
                b.innerHTML = SCREEN;
            b.title = "Desktop view";
            b.setAttribute("aria-label", "Desktop view");
            b.addEventListener("click", function () { that.pick("desktop"); });
        });
        each(doc.querySelectorAll(".gv-choice"), function (box) {
            box.setAttribute("role", "group");
            box.setAttribute("aria-label", "View, kept for this page on this device");
            each([["auto", "Automatic"], ["mobile", "Mobile"], ["desktop", "Desktop"]], function (one) {
                var b = doc.createElement("button");
                b.type = "button";
                b.textContent = one[1];
                b.setAttribute("data-view", one[0]);
                b.addEventListener("click", function () { that.pick(one[0]); });
                box.appendChild(b);
            });
        });
        // outside the body: nothing on the page can move it, scale it or lie on it
        this.back = doc.createElement("button");
        this.back.type = "button";
        this.back.className = "gv-back";
        this.back.textContent = "Mobile view";
        this.back.hidden = true;
        this.back.addEventListener("click", function () { that.pick("mobile"); });
        this.root.appendChild(this.back);

        function soon() {
            if (!asked)
                asked = win.requestAnimationFrame(function () { asked = 0; that.place(); });
        }
        win.addEventListener("resize", function () {
            var typing = doc.activeElement && /^(INPUT|TEXTAREA)$/.test(doc.activeElement.tagName) && !/^(range|checkbox|radio|button)$/.test(doc.activeElement.type);
            // the keyboard takes half of the height: that is no other screen
            if (typing) soon(); else that.apply();
        });
        if (win.visualViewport) {
            win.visualViewport.addEventListener("resize", soon);
            win.visualViewport.addEventListener("scroll", soon);
        }
        this.apply();
    };

    function each(list, f) {
        for (var i = 0; i < list.length; i++)
            f(list[i], i);
    }

    var page = null;

    /** For a page's head, after the viewport line: this page is this game's, and has the switch. On a computer it does nothing. */
    function adopt(game, win) {
        var w = win || window, p = page = new Page(game, w);
        if (!p.works)
            return p;
        p.apply();
        if (w.document.readyState === "loading")
            w.document.addEventListener("DOMContentLoaded", function () { p.wire(); });
        else
            p.wire();
        return p;
    }

    /** While a page shows a game in a frame, which has a switch of its own, the window is the phone's. */
    function pause(on) {
        if (page && page.paused !== !!on) {
            page.paused = !!on;
            page.apply();
        }
    }

    var api = {
        adopt: adopt,
        pause: pause,
        isHandheld: isHandheld,
        desktopWidth: desktopWidth,
        viewportFor: viewportFor,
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
