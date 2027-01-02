/**
 * "Looks" at the Merchant (#2003, docs/credits.md): titles, card backs, table mats, paints for Podracers, rooms, keepsakes and victory scenes, for the eye only. On the left is how others see
 * the player; pointing at an item or tapping its picture tries it on there. The server says what there is, what it costs and what the
 * player has and wears (GET /looks); every answer is drawn anew, so the page never counts credits itself.
 */
class LooksUi {
    static USUAL = {"back-light": "images/cardback-light.jpg", "back-dark": "images/cardback-dark.jpg"};
    static SECTIONS = [
        {kind: "back-light", name: "Light card backs", none: "Usual back", noneLine: "The one on the real cards."},
        {kind: "back-dark", name: "Dark card backs", none: "Usual back", noneLine: "The one on the real cards."},
        {kind: "mat", name: "Table mats", none: "Bare table", noneLine: "Nothing to spill on.", note: "Your side of the 3D table and of the free table. On the Art table it lies quietly behind your numbers, and the Classic table has none."},
        {kind: "pod", name: "Podracer paint", none: "As built", noneLine: "Dents included.", note: "For whichever Podracer you race. Everybody in the race sees it. It does not make you faster."},
        {kind: "room", name: "Rooms", none: "Convention Hall", noneLine: "Where it all began.", note: "Where your 3D table stands, and the free table. Only you see it, so suit yourself. At the 3D table you can look around in each one before you buy it: Menu, Room."},
        {kind: "scene", name: "Victory scenes", none: "A quiet win", noneLine: "Just the result.", note: "Four seconds that everybody at the table sees when you win. A click ends them."},
        {kind: "shelf", name: "Keepsakes", none: "Nothing there", noneLine: "More room for elbows.", note: "One stands at your edge of the 3D table, and your opponents see it."},
        {kind: "title", name: "Titles", none: "No title", noneLine: "Just your name."}
    ];

    static BLANK = "data:image/gif;base64,R0lGODlhAQABAAAAACH5BAEKAAEALAAAAAABAAEAAAICTAEAOw==";
    static WORDS = {title: "title", mat: "table mat", pod: "paint", room: "room", scene: "victory scene", shelf: "keepsake", "back-light": "card back", "back-dark": "card back"};

    /** Kinds with a wide picture. */
    static WIDE = ["mat", "pod", "room", "scene", "shelf"];

    /** What can be said with a gift: Looks.GIFT_WORDS; feedback.js shows the same to who gets it. */
    static GIFTS = {force: "May the Force be with you.", game: "Good game!", thanks: "Thank you!", welcome: "Welcome to the table.", birthday: "Happy birthday!", suits: "This one suits you."};

    /** changed(credits) is called when something was bought. */
    constructor(root, changed) {
        this.root = root;
        this.changed = changed;
        this.shop = null;
        this.trying = null; // the item that is tried on now
        this.busy = false;
        this.note = "";
        this.paints = new Map(); // what the paints look like, made here from the race's own pictures
        root.addEventListener("click", (e) => this.clicked(e));
        root.addEventListener("change", (e) => { if (e.target.matches("[data-gifts]")) this.ask("POST", "/refuse", {on: !e.target.checked}); });
        root.addEventListener("mouseover", (e) => { if (!LooksUi.touch()) this.tryOn(LooksUi.itemAt(e.target)); });
        root.addEventListener("focusin", (e) => this.tryOn(LooksUi.itemAt(e.target)));
    }

    static touch() { return typeof window !== "undefined" && window.merchantTouch === true; }
    static esc(text) { return String(text == null ? "" : text).replace(/[&<>"']/g, (c) => ({"&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"}[c])); }
    static itemAt(node) {
        const tile = node.closest("[data-item], [data-none]");
        return tile ? {id: tile.getAttribute("data-item") || null, kind: tile.getAttribute("data-kind")} : null;
    }

    /** An item's picture; a paint is shown on two Podracers once those are painted. */
    picture(kind, id, picture) {
        return kind === "pod" ? "<img alt='' class='lk-pod' data-paint='" + LooksUi.esc(id) + "' src='" + (this.paints.get(id) || LooksUi.BLANK) + "'>" : picture ? "<img alt='' loading='lazy' class='lk-" + kind + "' src='" + LooksUi.esc(picture) + "'>" : "";
    }

    paintPods() {
        if (typeof PodraceScene === "undefined" || this.paints.size) return;
        [""].concat(this.shop.items.filter((i) => i.kind === "pod").map((i) => i.id)).forEach((id) => {
            this.paints.set(id, LooksUi.BLANK);
            PodraceScene.portrait("sebulba", id, (far) => PodraceScene.portrait("anakin", id, (near) => {
                const canvas = document.createElement("canvas"), pen = canvas.getContext("2d");
                canvas.width = 630; canvas.height = 270;
                const put = (pod, x, y, wide) => pen.drawImage(pod, x, y, wide, wide * pod.height / pod.width);
                put(far, 190, 14, 420);
                put(near, 16, 104, 500);
                this.paints.set(id, canvas.toDataURL());
                document.querySelectorAll("[data-paint='" + id + "']").forEach((image) => image.src = this.paints.get(id));
            }));
        });
    }

    open() {
        if (!this.shop && !this.busy)
            this.ask("GET", "", {});
    }

    ask(method, path, data, done) {
        this.busy = true;
        $.ajax({type: method, url: GEMP_SERVER + "/looks" + path, data: data, cache: false, dataType: "json", timeout: 20000})
            .done((shop) => {
                this.busy = false;
                this.shop = shop;
                this.note = LooksUi.said(shop.said);
                if (path === "/wear" && data.kind === "room") try { localStorage.setItem("gempRoom", data.item); } catch (e) { /* the account knows it */ }
                this.draw();
                if (done && (!shop.said || done.length)) done(shop);
            })
            .fail((xhr) => {
                this.busy = false;
                this.note = xhr.status === 401 ? "Sign in to see what you have." : "That did not work. Try again in a moment.";
                this.draw();
                if (done && done.length) done(null);
            });
    }

    /** Why nothing was bought, in words. */
    static said(why) {
        return !why ? "" : why === "not enough" ? "You do not have enough credits for that." : why === "has it" ? "You have that already. Nothing was paid."
            : why === "price changed" ? "The price has changed. This is the new one." : why === "they have it" ? "They have that already. Nothing was paid."
            : why === "no such player" ? "There is no player with that name." : why === "yourself" ? "That is you. Buy it with the other button." : why === "refused" ? "This player takes no gifts from you."
            : why === "enough today" ? "That was your last gift for today. Generous!" : why === "no gifts" ? "Gifts can't be sent at the moment." : "That is not for sale.";
    }

    item(id) { return this.shop.items.find((i) => i.id === id) || null; }
    worn(kind) { return this.shop.items.find((i) => i.kind === kind && i.worn) || null; }

    /** What the preview shows of this kind: what is tried on, or else what is worn. */
    shown(kind) {
        return this.trying && this.trying.kind === kind ? this.item(this.trying.id) : this.worn(kind);
    }

    tryOn(what) {
        if (!this.shop || JSON.stringify(what) === JSON.stringify(this.trying))
            return;
        this.trying = what;
        const preview = this.root.querySelector(".lk-me");
        if (preview) preview.innerHTML = this.preview();
    }

    clicked(event) {
        const button = event.target.closest("button");
        if (!button) {
            if (LooksUi.touch()) this.tryOn(LooksUi.itemAt(event.target));
            return;
        }
        if (this.busy || button.disabled)
            return;
        if (button.hasAttribute("data-again"))
            this.ask("GET", "", {});
        else if (button.hasAttribute("data-wear"))
            this.ask("POST", "/wear", {kind: button.getAttribute("data-kind"), item: button.getAttribute("data-wear")});
        else if (button.hasAttribute("data-watch"))
            this.watch(button.getAttribute("data-watch"));
        else if (button.hasAttribute("data-buy"))
            this.confirm(this.item(button.getAttribute("data-buy")));
        else if (button.hasAttribute("data-give"))
            this.give(this.item(button.getAttribute("data-give")));
    }

    /** A victory scene as it will be at the table, before one buys it. */
    watch(id) {
        import(new URL("js/gemp-016/table/victoryScenes.js", document.baseURI).href).then((m) => m.play(id, {still: matchMedia("(prefers-reduced-motion: reduce)").matches, title: this.shop.player + " wins"}))
            .catch(() => { this.note = "The scene did not come. Try again in a moment."; this.draw(); });
    }

    /** Asks once. The answer can be pressed once: the window is gone with it. */
    confirm(item) {
        const box = document.createElement("dialog");
        box.className = "lk-ask";
        box.setAttribute("aria-label", "Buy " + item.name);
        box.innerHTML = this.picture(item.kind, item.id, item.picture) + "<div><h2>" + LooksUi.esc(item.name) + "</h2><p>Buy this " + LooksUi.WORDS[item.kind] + " for " + creditsText(item.price)
            + "? It is yours for good.</p><p>You have " + creditsText(this.shop.credits) + " and keep " + creditsText(this.shop.credits - item.price) + ".</p><p class='lk-answers'><button type='button' class='lk-gold'>Buy and wear</button><button type='button'>Not now</button></p></div>";
        const answers = box.querySelectorAll("button"), close = () => { box.close(); };
        box.addEventListener("close", () => box.remove());
        answers[0].addEventListener("click", () => {
            answers[0].disabled = true;
            close();
            this.ask("POST", "/buy", {item: item.id, price: item.price}, () => {
                this.changed(this.shop.credits);
                this.ask("POST", "/wear", {kind: item.kind, item: item.id});
            });
        });
        answers[1].addEventListener("click", close);
        document.body.appendChild(box);
        box.showModal();
    }

    /** For somebody else, by name. The window stays until it is sent or given up, so a wrong name can be put right. */
    give(item) {
        const box = document.createElement("dialog"), esc = LooksUi.esc;
        box.className = "lk-ask lk-give";
        box.setAttribute("aria-label", "Give " + item.name);
        box.innerHTML = this.picture(item.kind, item.id, item.picture) + "<form><h2>Give " + esc(item.name) + "</h2><p>A " + LooksUi.WORDS[item.kind] + " for " + creditsText(item.price) + ". You keep " + creditsText(this.shop.credits - item.price) + ".</p>"
            + "<label>Who gets it?<input type='text' name='to' maxlength='40' autocomplete='off' autocapitalize='off' spellcheck='false' required placeholder='Player name'></label>"
            + "<fieldset><legend>And you say</legend>" + Object.keys(LooksUi.GIFTS).map((code, i) => "<label><input type='radio' name='words' value='" + code + "'" + (i ? "" : " checked") + "> " + esc(LooksUi.GIFTS[code]) + "</label>").join("") + "</fieldset>"
            + "<p class='lk-wrong' role='alert'></p><p class='lk-answers'><button type='submit' class='lk-gold'>Send the gift</button><button type='button'>Not now</button></p></form>";
        const form = box.querySelector("form"), send = box.querySelector("[type=submit]"), wrong = box.querySelector(".lk-wrong");
        box.addEventListener("close", () => box.remove());
        box.querySelector("[type=button]").addEventListener("click", () => box.close());
        form.addEventListener("submit", (e) => {
            e.preventDefault();
            const to = form.elements.to.value.trim();
            if (this.busy || !to) return;
            send.disabled = true;
            wrong.textContent = "";
            this.ask("POST", "/gift", {item: item.id, price: item.price, to: to, words: form.elements.words.value}, (shop) => {
                send.disabled = false;
                wrong.textContent = this.note;
                this.note = "";
                this.draw();
                if (!shop || !shop.sent)
                    return;
                form.innerHTML = "<h2>Sent!</h2><p>" + esc(to) + " finds " + esc(item.name) + " under Looks, and reads your words in the Game Hall.</p><p>You have " + creditsText(shop.credits) + ".</p><p class='lk-answers'><button type='button'>Close</button></p>";
                form.querySelector("button").addEventListener("click", () => box.close());
                form.querySelector("button").focus();
                this.changed(shop.credits);
            });
        });
        document.body.appendChild(box);
        box.showModal();
        form.elements.to.focus();
    }

    // ---- drawing

    draw() {
        if (!this.shop) {
            this.root.innerHTML = "<p class='lk-note' role='status'>" + LooksUi.esc(this.note) + " <button type='button' data-again='1'>Try again</button></p>";
            return;
        }
        const focus = document.activeElement && this.root.contains(document.activeElement) ? LooksUi.itemAt(document.activeElement) : null, list = this.root.querySelector(".lk-shop"), at = [this.root.scrollTop, list ? list.scrollTop : 0];
        this.root.innerHTML = "<aside class='lk-me'>" + this.preview() + "</aside><div class='lk-shop'>"
            + (this.note ? "<p class='lk-note' role='status'>" + LooksUi.esc(this.note) + "</p>" : "") + LooksUi.SECTIONS.map((s) => this.section(s)).join("") + this.gifts() + "</div>";
        this.root.scrollTop = at[0];
        this.root.querySelector(".lk-shop").scrollTop = at[1];
        this.paintPods();
        const again = focus && Array.from(this.root.querySelectorAll(focus.id ? "[data-item='" + focus.id + "']" : "[data-none][data-kind='" + focus.kind + "']")).map((e) => e.querySelector("button:not(:disabled)"))[0];
        if (again) again.focus({preventScroll: true});
    }

    preview() {
        const title = this.shown("title"), mat = this.shown("mat"), pod = this.shown("pod"), name = LooksUi.esc(this.shop.player);
        const fan = (kind) => {
            const item = this.shown(kind), picture = LooksUi.esc(item ? item.picture : LooksUi.USUAL[kind]);
            return "<div class='lk-fan' role='img' aria-label='" + LooksUi.esc((kind === "back-light" ? "Light cards: " : "Dark cards: ") + (item ? item.name : "the usual back")) + "'>" + [-2, -1, 0, 1, 2].map((i) => "<img alt='' src='" + picture + "' style='--i:" + i + "'>").join("") + "</div>";
        };
        return "<h2>How others see you</h2><div class='lk-strip'><b>" + name + "</b>" + (title ? "<span>" + LooksUi.esc(title.name) + "</span>" : "") + "</div><div class='lk-fans" + (mat ? " lk-onmat' style='background-image:url(" + LooksUi.esc(mat.picture) + ")" : "") + "'>" + fan("back-light") + fan("back-dark") + "</div>" + (pod ? this.picture("pod", pod.id) : "")
            + "<p class='lk-have'>You have <b>" + formatPrice(this.shop.credits) + "</b></p><p class='lk-small'>Looks change nothing in a game. Others see them from your next game on, and can switch them off under Display.</p>";
    }

    gifts() {
        const g = this.shop.gifts;
        return !g ? "" : "<section><h2>Gifts</h2><p class='lk-small'>Press Give to buy something for another player. They read who it is from in the Game Hall. " + (g.left ? "You can give " + g.left + " more today." : "You have given " + g.perDay + " today. Tomorrow you can give again.") + "</p>"
            + "<label class='lk-gifts'><input type='checkbox' data-gifts='1'" + (g.taken ? " checked" : "") + "> Other players may give me looks</label></section>";
    }

    section(section) {
        const items = this.shop.items.filter((i) => i.kind === section.kind), back = section.kind !== "title", usual = LooksUi.USUAL[section.kind], worn = this.worn(section.kind);
        const bought = items.filter((i) => i.price != null || i.free), earned = items.filter((i) => i.price == null && !i.free);
        const none = "<div class='lk-item' data-none='1' data-kind='" + section.kind + "'>" + (usual ? "<img alt='' src='" + usual + "'>" : section.kind === "pod" ? this.picture("pod", "") : section.kind === "room" ? this.picture("room", "", "images/rooms/convention.webp") : back ? "<i class='lk-bare" + (section.kind === "mat" ? "" : " lk-empty") + "'></i>" : "") + "<div><h3>" + section.none + "</h3><p>" + section.noneLine + "</p></div>" + this.wearButton(section.kind, "", worn === null, section.none) + "</div>";
        const grid = (list, first) => "<div class='" + (LooksUi.WIDE.includes(section.kind) ? "lk-backs lk-mats" : back ? "lk-backs" : "lk-titles") + "'>" + first + list.map((i) => this.tile(i)).join("") + "</div>";
        return "<section><h2>" + section.name + "</h2>" + (section.note ? "<p class='lk-small'>" + section.note + "</p>" : "") + (bought.length ? grid(bought, none) + "</section>" : "<p class='lk-small'>These are not sold. Each comes with an achievement.</p>" + grid(earned, none) + "</section>") + (bought.length && earned.length ? "<section><h2>Earned " + section.name.toLowerCase() + "</h2><p class='lk-small'>These are not sold. Each comes with an achievement.</p>" + grid(earned, "") + "</section>" : "");
    }

    tile(item) {
        const esc = LooksUi.esc, missing = item.owned || item.price == null ? 0 : item.price - this.shop.credits;
        const foot = item.owned ? this.wearButton(item.kind, item.id, item.worn, item.name)
            : item.price == null ? "<p class='lk-how'><b>" + esc(item.achievement) + ":</b> " + esc(item.how) + "</p>"
            : missing > 0 ? "<button type='button' disabled>" + formatPrice(item.price) + "</button><p class='lk-missing'>" + creditsText(missing) + " missing</p>"
            : "<button type='button' class='lk-gold' data-buy='" + esc(item.id) + "' aria-label='" + esc("Buy " + item.name + " for " + creditsText(item.price)) + "'>" + formatPrice(item.price) + "</button>", give = item.price != null && this.shop.gifts && this.shop.gifts.left > 0 && item.price <= this.shop.credits;
        return "<div class='lk-item" + (item.owned ? " lk-own" : "") + (item.price == null && !item.free ? " lk-earned" : "") + "' data-item='" + esc(item.id) + "' data-kind='" + item.kind + "'>" + this.picture(item.kind, item.id, item.picture)
            + "<div><h3>" + esc(item.name) + (item.free ? "<em>Free</em>" : item.price == null ? (item.owned ? "<em>Earned</em>" : "<em>To be earned</em>") : "") + "</h3><p>" + esc(item.line) + "</p></div>" + (item.kind === "scene" ? "<button type='button' data-watch='" + esc(item.id) + "' aria-label='" + esc("Watch " + item.name) + "'>Watch it</button>" : "") + (give ? "<div class='lk-foot'>" + foot + "<button type='button' data-give='" + esc(item.id) + "' aria-label='" + esc("Give " + item.name + " to somebody") + "'>Give</button></div>" : foot) + "</div>";
    }

    wearButton(kind, id, worn, name) {
        return "<button type='button' data-kind='" + kind + "' data-wear='" + LooksUi.esc(id) + "' aria-pressed='" + worn + "' aria-label='" + LooksUi.esc((worn ? "Wearing " : "Wear ") + name) + "'" + (worn ? " disabled" : "") + ">" + (worn ? "Wearing" : "Wear") + "</button>";
    }
}

/** The two tabs of the page: the Merchant's cards, and looks. "merchant.html#looks" opens the second one. */
class MerchantTabs {
    /** The place they take; none while a phone shows the filters. */
    static height() {
        return $("body").hasClass("filtersShown") ? 0 : 44;
    }

    constructor(cards) {
        this.paid = false;
        this.looks = new LooksUi(document.getElementById("looks"), () => { this.paid = true; });
        this.buttons = Array.from(document.querySelectorAll("#merchantTabs button"));
        this.cards = cards;
        this.buttons.forEach((b) => b.addEventListener("click", () => this.show(b.getAttribute("data-tab"))));
        this.show(location.hash === "#looks" ? "looks" : "cards");
    }

    show(tab) {
        this.buttons.forEach((b) => b.setAttribute("aria-selected", String(b.getAttribute("data-tab") === tab)));
        document.getElementById("main").hidden = tab !== "cards";
        document.getElementById("looks").hidden = tab !== "looks";
        history.replaceState(null, "", location.pathname + location.search + (tab === "looks" ? "#looks" : ""));
        if (tab === "looks")
            this.looks.open();
        else if (this.paid) { // the credits on the other tab are old
            this.paid = false;
            this.cards.cardFilter.getCollection();
        }
    }
}
