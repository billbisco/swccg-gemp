/**
 * Keyboard shortcuts for the lobby, the Deckbuilder and games: one list of named actions, the player's keys for them, the
 * reading of key presses, and the window in which keys are shown and changed. What the actions do is in hotkeyActions.js.
 *
 * An action:
 *   id       never changes: the saved keys are kept under it
 *   scope    "hall", "deck", "game", or "all" for every screen
 *   key      the key it has until the player chooses one; "" for none
 *   run      what it does; it presses the control on the page, so the mouse and the keyboard go the same way
 *   enabled  whether it can be done now
 *   answers  true for what answers a question of the game: one press is one answer
 *   also     a second key, as long as the player has not changed the first
 *   beside   the id of an action that may have the same key, because the two are never wanted at the same moment; this one goes first
 *   inField  whether the key works in this field of the page, for a field that is itself the question (optional)
 *   repeats  true when a held key does it again and again
 *   control  the control on the page that does the same, for the hint shown on it (optional)
 */
class Hotkeys {
    static VERSION = 1;
    static STORE = "gempHotkeys:";
    static SCREENS = {hall: "Lobby", deck: "Deckbuilder", game: "In Game", all: "Every screen"};
    // A question must have been on the screen this long before a key answers it: so a double press never answers the next one
    static SETTLE_MS = 400;

    constructor(actions, scope, storage) {
        this.actions = actions;
        this.scope = scope;
        this.storage = storage;
        this.player = null;         // whose keys these are; until that is known no shortcut works
        this.saved = {on: true, keys: {}};
        this.down = new Set();      // the keys held now
        this.used = new Set();      // of those, the ones that did something: what they repeat is not typed anywhere
        this.changed = () => {};
        this.whenOff = () => {};    // told which key was pressed while the hotkeys are switched off
    }

    // ---- keys and their names ----

    static MODIFIERS = ["Control", "Shift", "Alt", "Meta", "AltGraph", "CapsLock", "NumLock", "ScrollLock", "Fn", "FnLock", "Dead", "Process", "Unidentified", "Compose"];

    /**
     * The name of the pressed key, such as "D", "?", "Shift+N", "Alt+Shift+Q", "Space"; null when it is only a modifier.
     * It is the character on the player's own keyboard, not the place of the key: so "?" is "?" wherever it is.
     */
    static nameOf(event) {
        let key = event.key;
        if (!key || Hotkeys.MODIFIERS.indexOf(key) >= 0)
            return null;
        const altGr = !!(event.getModifierState && event.getModifierState("AltGraph"));
        const letter = /^Key([A-Z])$/.exec(event.code || ""), digit = /^Digit([0-9])$/.exec(event.code || "");
        let ctrl = event.ctrlKey && !altGr, alt = event.altKey && !altGr, shift = event.shiftKey;
        if (key === " ")
            key = "Space";
        else if (key.length === 1) {
            // Alphabets without A to Z, and the signs a Mac writes with Option: the letter printed on most keyboards
            if (letter && (/[^\u0000-\u024f]/.test(key) || (alt && !/^[a-z0-9]$/i.test(key))))
                key = letter[1];
            else if (digit && alt && !/^[a-z0-9]$/i.test(key))
                key = digit[1];
            const upper = key.toUpperCase();
            if (upper.length === 1)
                key = upper;
            // Shift is part of how a sign is written ("?"), but not of a letter
            if (key.toLowerCase() === key.toUpperCase() && !alt && !ctrl)
                shift = false;
        }
        return (ctrl ? "Ctrl+" : "") + (alt ? "Alt+" : "") + (shift ? "Shift+" : "") + (event.metaKey ? "Meta+" : "") + key;
    }

    /** Why this key cannot be a shortcut, or null when it can. */
    static refused(name) {
        const parts = /^((?:(?:Ctrl|Alt|Shift|Meta)\+)*)(.+)$/.exec(name), with_ = parts[1], key = parts[2];
        if (/^(Tab|Enter|Escape|Backspace|ContextMenu|PrintScreen|Pause|BrowserBack|BrowserForward|Audio.*|Media.*|Launch.*)$/.test(key))
            return key + " keeps its usual meaning. Choose another key.";
        if (/^(Arrow.*|Home|End|PageUp|PageDown)$/.test(key))
            return "Arrow and page keys move around in the page. Choose another key.";
        if (/^F\d+$/.test(key) && (with_ || ["F2", "F4", "F8", "F9"].indexOf(key) < 0))
            return "This key belongs to the browser or the computer. Choose another key.";
        if (/Ctrl|Meta/.test(with_))
            return "Keys with Ctrl or Cmd belong to the browser. Choose a plain key, or one with Shift or Alt.";
        if (/Alt/.test(with_) && (/^[DEF0-9]$/.test(key) || key === "Space" || key.length > 1))
            return "This key belongs to the browser or the computer. Choose another key.";
        return null;
    }

    /** Enter, and the arrows for a number, are no keys to choose, but an action that has one from the start can get it back. */
    static refusedFor(action, name) {
        return action && action.key === name ? null : Hotkeys.refused(name);
    }

    // ---- the player's keys ----

    static overlap(a, b) {
        return a === b || a === "all" || b === "all";
    }

    /** Whether two actions would be in each other's way with the same key. */
    static meet(a, b) {
        return a !== b && Hotkeys.overlap(a.scope, b.scope) && a.beside !== b.id && b.beside !== a.id;
    }

    action(id) {
        return this.actions.find((a) => a.id === id) || null;
    }

    /** What is saved: only what the player changed, so that new actions, and new keys for old ones, still arrive. */
    static read(text) {
        const result = {on: true, keys: {}};
        try {
            const saved = JSON.parse(text);
            if (saved && typeof saved === "object" && saved.version === Hotkeys.VERSION) {
                result.on = saved.on !== false;
                Object.keys(saved.keys || {}).forEach((id) => {
                    const key = saved.keys[id];
                    if (typeof key === "string" && key.length <= 40 && (key === "" || !Hotkeys.refused(key)))
                        result.keys[id] = key;
                });
            }
        } catch (e) { /* nothing saved, or damaged: the first keys */ }
        return result;
    }

    /** name: the player's, or "" for a guest. */
    usePlayer(name) {
        this.name = String(name || "");
        this.player = this.name.toLowerCase();
        this.reload();
    }

    reload() {
        let text = null;
        try { text = this.storage.getItem(Hotkeys.STORE + this.player); } catch (e) { /* storage is blocked */ }
        this.saved = Hotkeys.read(text);
        this.changed();
    }

    save() {
        this.kept = true;
        try {
            this.storage.setItem(Hotkeys.STORE + this.player, JSON.stringify({version: Hotkeys.VERSION, on: this.saved.on, keys: this.saved.keys}));
        } catch (e) { this.kept = false; /* for this page only */ }
        this.changed();
    }

    isOwn(id) {
        return Object.prototype.hasOwnProperty.call(this.saved.keys, id);
    }

    /** The key of an action now, "" without one. A key the player gave to one action is not also the first key of another. */
    keyOf(action) {
        if (this.isOwn(action.id))
            return this.saved.keys[action.id];
        const taken = this.actions.some((a) => Hotkeys.meet(a, action) && this.isOwn(a.id) && this.saved.keys[a.id] === action.key);
        return taken ? "" : action.key;
    }

    /** Its second key, "" without one. */
    alsoOf(action) {
        return action.also && this.keyOf(action) === action.key && !this.conflicts(action, action.also).length ? action.also : "";
    }

    /** The other actions that have this key where this action works too. */
    conflicts(action, key) {
        return key ? this.actions.filter((a) => Hotkeys.meet(a, action) && this.keyOf(a) === key) : [];
    }

    /** Gives the key to the action; with replace it is taken from the others. Returns the conflicts that stopped it. */
    setKey(action, key, replace) {
        const others = this.conflicts(action, key);
        if (others.length && !replace)
            return others;
        others.forEach((a) => { this.saved.keys[a.id] = ""; });
        if (key === action.key)
            delete this.saved.keys[action.id];
        else
            this.saved.keys[action.id] = key;
        // An own key is also saved where the first key would not arrive
        if (this.keyOf(action) !== key)
            this.saved.keys[action.id] = key;
        this.save();
        return [];
    }

    setOn(on) {
        this.saved.on = on;
        this.save();
    }

    restore() {
        this.saved = {on: true, keys: {}};
        this.save();
    }

    /** The actions of this screen, the general ones last. */
    here() {
        return this.actions.filter((a) => a.scope === this.scope).concat(this.actions.filter((a) => a.scope === "all"));
    }

    // ---- key presses ----

    static isTextField(element) {
        if (!element || element.nodeType !== 1)
            return false;
        if (element.isContentEditable || /^(TEXTAREA|SELECT|IFRAME)$/.test(element.nodeName))
            return true;
        return element.nodeName === "INPUT" && !/^(button|submit|reset|image|checkbox|radio)$/i.test(element.type);
    }

    /** Space presses what has the focus. */
    static isControl(element) {
        return !!(element && element.closest && element.closest("a[href], button, input, summary, [role=button], [role=tab], [role=separator]"));
    }

    keyDown(event) {
        const code = event.code || event.key, held = event.repeat || this.down.has(code);
        if (event.key && !event.metaKey && Hotkeys.MODIFIERS.indexOf(event.key) < 0)
            this.down.add(code);
        // A held key does its thing once, and does not start to type in the field it has just opened
        if (held) {
            const again = this.used.has(code) ? this.repeating : null;
            if (this.used.has(code))
                event.preventDefault();
            if (again && event.repeat && again.enabled())
                again.run();
            return false;
        }
        if (event.defaultPrevented || event.isComposing || event.keyCode === 229 || this.player === null)
            return false;
        const target = event.composedPath ? event.composedPath()[0] : event.target;
        const typing = Hotkeys.isTextField(target) || Hotkeys.isTextField(document.activeElement);
        const name = Hotkeys.nameOf(event);
        // Space and Enter press what has the focus
        if (!name || (!typing && (name === "Space" || name === "Enter") && Hotkeys.isControl(target)))
            return false;
        if (!this.saved.on) {
            if (!typing)
                this.whenOff(name);
            return false;
        }
        const action = this.here().find((a) => (this.keyOf(a) === name || this.alsoOf(a) === name) && (!typing || (!!a.inField && a.inField(target, name))) && a.enabled());
        if (!action)
            return false;
        event.preventDefault();
        this.used.add(code);
        this.repeating = action.repeats ? action : null;
        const started = Date.now();
        action.run();
        // The browser's own question ("Enter the name of the deck") swallows the letting go of the key
        if (Date.now() - started > 300)
            this.release();
        return true;
    }

    keyUp(event) {
        const code = event.code || event.key;
        this.down.delete(code);
        this.used.delete(code);
    }

    release() {
        this.down.clear();
        this.used.clear();
    }

    listen() {
        document.addEventListener("keydown", (e) => this.keyDown(e));
        document.addEventListener("keyup", (e) => this.keyUp(e), true);
        window.addEventListener("blur", () => this.release());
        window.addEventListener("storage", (e) => { if (this.player !== null && (e.key === null || e.key === Hotkeys.STORE + this.player)) this.reload(); });
    }
}

/** The window with the keys of this screen, and the one in which they are changed. */
class HotkeysWindow {
    constructor(hotkeys) {
        this.hotkeys = hotkeys;
        this.root = null;
        this.asking = null;     // the action whose new key is awaited
        this.note = null;       // what is said under one action: {id, text, key, others}
        this.search = "";
    }

    static make(tag, attributes, ...children) {
        const element = document.createElement(tag);
        Object.keys(attributes || {}).forEach((name) => {
            if (name === "click") element.addEventListener("click", attributes[name]);
            else if (attributes[name] !== null) element.setAttribute(name, attributes[name]);
        });
        children.forEach((child) => { if (child !== null && child !== undefined) element.append(child); });
        return element;
    }

    static key(name) {
        const make = HotkeysWindow.make, box = make("span", {class: "hk-key"});
        // "Shift+N" is two caps; "+" itself is one
        const parts = name.length > 1 && /\+$/.test(name) ? name.slice(0, -1).split("+").filter(Boolean).concat("+") : name === "+" ? ["+"] : name.split("+");
        parts.forEach((part) => box.append(make("kbd", {}, HotkeysWindow.sign(part))));
        return box;
    }

    /** What is printed on the key. */
    static sign(key) {
        return {ArrowUp: "\u2191", ArrowDown: "\u2193"}[key] || key;
    }

    get isOpen() {
        return this.root !== null;
    }

    open(view) {
        if (this.isOpen)
            this.close();
        this.view = view;
        this.asking = this.note = null;
        this.search = "";
        this.before = document.activeElement;
        const make = HotkeysWindow.make;
        this.panel = make("div", {class: "hk-panel", role: "dialog", "aria-modal": "true", "aria-labelledby": "hk-title", tabindex: "-1"});
        this.root = make("div", {class: "hk-overlay"}, this.panel);
        this.root.addEventListener("keydown", (e) => this.keyDown(e));
        // What is under the window hears nothing of it
        ["click", "mousedown", "mouseup", "mouseover", "mouseout", "contextmenu"].forEach((name) => this.root.addEventListener(name, (e) => e.stopPropagation()));
        this.root.addEventListener("mousedown", (e) => { if (e.target === this.root) this.close(); });
        document.body.append(this.root);
        this.draw();
        this.panel.focus();
    }

    close() {
        if (!this.isOpen)
            return;
        this.root.remove();
        this.root = this.asking = null;
        if (this.before && this.before.isConnected && this.before.focus)
            this.before.focus();
    }

    keyDown(event) {
        event.stopPropagation();
        if (this.asking) {
            if (event.key === "Tab") {
                this.asking = null;
                this.draw();
                return;
            }
            event.preventDefault();
            if (event.repeat || event.isComposing)
                return;
            if (event.key === "Escape") {
                const id = this.asking.id;
                this.asking = null;
                this.draw("key " + id);
                return;
            }
            const name = Hotkeys.nameOf(event);
            if (name)
                this.chosen(this.asking, name);
            return;
        }
        if (event.key === "Escape") {
            event.preventDefault();
            if (this.note) {
                this.note = null;
                this.draw();
            } else
                this.close();
        } else if (event.key === "Tab") {
            // The focus stays in the window
            const all = Array.from(this.panel.querySelectorAll("button, input")).filter((e) => !e.disabled && e.offsetWidth);
            const first = all[0], last = all[all.length - 1], at = document.activeElement;
            if (event.shiftKey ? at === first || at === this.panel : at === last) {
                event.preventDefault();
                (event.shiftKey ? last : first).focus();
            }
        }
    }

    chosen(action, name) {
        const refused = Hotkeys.refusedFor(action, name);
        if (refused) {
            this.note = {id: action.id, text: refused};
            this.draw("key " + action.id);
            return;
        }
        this.asking = this.note = null;
        const others = this.hotkeys.setKey(action, name, false);
        if (others.length) {
            this.note = {id: action.id, key: name, text: "This key is already used for: " + others.map((a) => a.label + " (" + Hotkeys.SCREENS[a.scope] + ")").join(", ") + "."};
            this.draw("replace " + action.id);
        } else
            this.draw("key " + action.id);
    }

    /** focus: the data-focus of the element that has the keyboard afterwards; without one the same as before. */
    draw(focus) {
        if (!this.isOpen)
            return;
        const at = document.activeElement, scroll = this.body ? this.body.scrollTop : 0;
        const before = focus || (at && this.panel.contains(at) ? at.getAttribute("data-focus") : null);
        const make = HotkeysWindow.make, editing = this.view === "edit";
        this.body = make("div", {class: "hk-body"});
        const foot = make("div", {class: "hk-foot"});
        this.panel.replaceChildren(
            make("div", {class: "hk-head"}, make("h2", {id: "hk-title"}, editing ? "Settings: Hotkeys" : "Hotkeys: " + Hotkeys.SCREENS[this.hotkeys.scope]),
                make("button", {type: "button", "aria-label": "Close", "data-focus": "close", click: () => this.close()}, "\u00d7")), this.body, foot);
        if (editing)
            this.drawSettings(foot);
        else
            this.drawReference(foot);
        this.body.scrollTop = scroll;
        const next = before ? Array.from(this.panel.querySelectorAll("[data-focus]")).find((e) => e.getAttribute("data-focus") === before && !e.disabled) : null;
        if (next) next.focus();
        else if (before) this.panel.focus();
    }

    drawReference(foot) {
        const make = HotkeysWindow.make, hotkeys = this.hotkeys;
        if (!hotkeys.saved.on)
            this.body.append(make("p", {class: "hk-note"}, "Hotkeys are switched off."));
        const table = make("dl", {class: "hk-reference"});
        hotkeys.here().forEach((action) => {
            const key = hotkeys.keyOf(action), also = hotkeys.alsoOf(action);
            table.append(make("div", {class: key ? null : "hk-unset"}, make("dt", {}, action.label), make("dd", {}, key ? HotkeysWindow.key(key) : "No key", also ? " or " : null, also ? HotkeysWindow.key(also) : null)));
        });
        this.body.append(table);
        foot.append(make("button", {type: "button", "data-focus": "edit", click: () => { this.view = "edit"; this.draw("search"); }}, "Change hotkeys"));
    }

    drawSettings(foot) {
        const make = HotkeysWindow.make, hotkeys = this.hotkeys;
        const on = make("input", {type: "checkbox", id: "hk-on", "data-focus": "on"});
        on.checked = hotkeys.saved.on;
        on.addEventListener("change", () => hotkeys.setOn(on.checked));
        const search = make("input", {type: "search", id: "hk-search", placeholder: "Find an action or a key", "aria-label": "Find an action or a key", maxlength: "40", "data-focus": "search"});
        search.value = this.search;
        const list = make("div", {class: "hk-list" + (hotkeys.saved.on ? "" : " hk-off")});
        search.addEventListener("input", () => { this.search = search.value; this.drawList(list); });
        this.body.append(make("div", {class: "hk-top"}, make("label", {for: "hk-on"}, on, " Use hotkeys"), search),
            make("p", {class: "hk-note"}, "Hotkeys never work while you type in a text field. " + (hotkeys.name ? "Saved for " + hotkeys.name + " in this browser." : "Saved in this browser.")
                + (hotkeys.kept === false ? " This browser does not let the page save them: they are lost when you leave the page." : "")), list);
        this.drawList(list);
        foot.append(make("button", {type: "button", "data-focus": "restore", click: () => { this.asking = this.note = null; hotkeys.restore(); }}, "Restore defaults"),
            make("button", {type: "button", "data-focus": "done", click: () => this.close()}, "Close"));
    }

    drawList(list) {
        const make = HotkeysWindow.make, hotkeys = this.hotkeys, words = this.search.trim().toLowerCase();
        list.replaceChildren();
        // The screen the player is on comes first
        [hotkeys.scope].concat(["hall", "deck", "game"].filter((s) => s !== hotkeys.scope), "all").forEach((scope) => {
            const rows = hotkeys.actions.filter((a) => a.scope === scope && (!words || (a.label + " " + Hotkeys.SCREENS[scope]).toLowerCase().indexOf(words) >= 0 || hotkeys.keyOf(a).toLowerCase() === words));
            if (rows.length)
                list.append(make("section", {}, make("h3", {}, Hotkeys.SCREENS[scope]), ...rows.map((a) => this.row(a))));
        });
        if (!list.firstChild)
            list.append(make("p", {class: "hk-note"}, "No action found."));
    }

    row(action) {
        const make = HotkeysWindow.make, hotkeys = this.hotkeys, key = hotkeys.keyOf(action), asking = this.asking === action;
        const redraw = (focus) => this.draw(focus);
        const button = make("button", {type: "button", class: "hk-set" + (asking ? " hk-asking" : ""), "data-focus": "key " + action.id, "aria-label": action.label + ": " + (key || "no key") + ". Change",
            click: () => { this.note = null; this.asking = asking ? null : action; redraw("key " + action.id); }}, asking ? "Press a key" : key ? HotkeysWindow.key(key) : "No key");
        const clear = make("button", {type: "button", "data-focus": "clear " + action.id, "aria-label": "Clear the key of: " + action.label, click: () => { this.asking = this.note = null; hotkeys.setKey(action, "", false); redraw("key " + action.id); }}, "Clear");
        const first = make("button", {type: "button", "data-focus": "first " + action.id, "aria-label": "Back to the default key of: " + action.label, click: () => { this.asking = null; this.note = null; this.chosen(action, action.key); }}, "Default");
        clear.disabled = !key;
        first.disabled = key === action.key || !action.key;
        const row = make("div", {class: "hk-row", "data-action": action.id},
            make("div", {class: "hk-what"}, action.label, make("small", {}, (action.key ? "Default: " + HotkeysWindow.sign(action.key) + (action.also ? " or " + action.also : "") : "Default: no key") + (action.help ? ". " + action.help : ""))),
            make("div", {class: "hk-buttons"}, button, clear, first));
        if (this.note && this.note.id === action.id) {
            const says = make("div", {class: "hk-says", role: "alert"}, this.note.text);
            if (this.note.key) {
                const wanted = this.note.key;
                says.append(make("div", {}, make("button", {type: "button", "data-focus": "replace " + action.id, click: () => { this.note = null; hotkeys.setKey(action, wanted, true); redraw("key " + action.id); }}, "Use " + wanted + " here instead"),
                    make("button", {type: "button", "data-focus": "keep " + action.id, click: () => { this.note = null; redraw("key " + action.id); }}, "Leave it as it was")));
            }
            row.append(says);
        }
        return row;
    }
}
