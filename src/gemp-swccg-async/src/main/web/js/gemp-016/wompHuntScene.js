// The cockpit view. Drawn every frame on this machine. The server says where the rats and people are.
// The crosshair is the mouse, not a position that waits for the server.
var WOMB_ART = {
    "Womp Rat": "https://res.starwarsccg.org/cards/SpecialEdition-Dark/large/womprat.gif",
    "Scurrier": "https://res.starwarsccg.org/cards/SpecialEdition-Light/large/scurrier.gif",
    "Luke": "https://res.starwarsccg.org/cards/PremiereIntroductoryTwoPlayerGame-Light/large/luke.gif",
    "Luke Skywalker": "https://res.starwarsccg.org/cards/Premiere-Light/large/lukeskywalker.gif",
    "Camie": "https://res.starwarsccg.org/cards/SpecialEdition-Light/large/camie.gif",
    "Biggs Darklighter": "https://res.starwarsccg.org/cards/Premiere-Light/large/biggsdarklighter.gif",
    "Owen Lars": "https://res.starwarsccg.org/cards/Premiere-Light/large/owenlars.gif",
    "Beru Lars": "https://res.starwarsccg.org/cards/Premiere-Light/large/berulars.gif",
    "Owen Lars & Beru Lars": "https://res.starwarsccg.org/cards/ReflectionsII-Light/large/owenlars&berulars.gif",
    "Jawa": "https://res.starwarsccg.org/cards/Premiere-Light/large/jawa.gif",
    "Moisture Farmer": "https://res.starwarsccg.org/cards/SpecialEdition-Light/large/moisturefarmer.gif",
    "Tusken Raider": "https://res.starwarsccg.org/cards/Premiere-Dark/large/tuskenraider.gif",
    "Corellian": "https://res.starwarsccg.org/cards/ANewHope-Light/large/corellian.gif",
    "Stormtrooper": "https://res.starwarsccg.org/cards/Premiere-Dark/large/stormtrooper.gif",
    "Sandtrooper": "https://res.starwarsccg.org/cards/SpecialEdition-Dark/large/sandtrooper.gif",
    "Greedo": "https://res.starwarsccg.org/cards/ANewHope-Dark/large/greedo.gif",
    "Wuher": "https://res.starwarsccg.org/cards/Premiere-Dark/large/wuher.gif",
    "Djas Puhr": "https://res.starwarsccg.org/cards/Premiere-Dark/large/djaspuhr.gif",
    "Obi-Wan Kenobi": "https://res.starwarsccg.org/cards/Premiere-Light/large/obiwankenobi.gif"
};
var WOMB_SITES = {
    "Tatooine: Beggar's Canyon": "https://res.starwarsccg.org/cards/SpecialEdition-Light/large/tatooinebeggarscanyon.gif",
    "Farm": "https://res.starwarsccg.org/cards/SpecialEdition-Light/large/moisturefarmer.gif",
    "Tatooine: Lars' Moisture Farm": "https://res.starwarsccg.org/cards/Premiere-Light/large/tatooinelarsmoisturefarm.gif",
    "Tatooine: Dune Sea": "https://res.starwarsccg.org/cards/Premiere-Light/large/tatooinedunesea.gif",
    "Tatooine: Jawa Camp": "https://res.starwarsccg.org/cards/Premiere-Light/large/tatooinejawacamp.gif",
    "Tatooine: Tusken Canyon": "https://res.starwarsccg.org/cards/OfficialTournamentSealedDeck-Dark/large/tatooinetuskencanyon.gif",
    "Spaceport Street": "https://res.starwarsccg.org/cards/Tatooine-Light/large/tatooinemosespa.gif",
    "Spaceport City": "https://res.starwarsccg.org/cards/Tatooine-Light/large/tatooinemosespa.gif",
    "Spaceport Docking Bay": "https://res.starwarsccg.org/cards/Coruscant-Light/large/tatooinemosespadockingbay.gif",
    "Spaceport Prefect's Office": "https://res.starwarsccg.org/cards/Tatooine-Dark/large/tatooinemosespa.gif",
    "Tatooine: Mos Eisley": "https://res.starwarsccg.org/cards/Premiere-Light/large/tatooinemoseisley.gif"
};
var WOMB_SHIP = "https://res.starwarsccg.org/cards/JediPack-Light/large/lukest16skyhopper.gif";
var WOMB_WING = "https://res.starwarsccg.org/cards/ANewHope-Light/large/incomt16skyhopper.gif";

function WompHuntScene(canvas) {
    this.canvas = canvas;
    this.g = canvas.getContext("2d", { alpha: false });
    this.view = null;
    this.mode = "intro";
    this.mouseX = 0;
    this.mouseY = 0;
    this.flash = 0;
    this.road = 0;
    this.images = {};
    this.smooth = {};
    this.bits = [];
    this.running = false;
    this.clock = 0;
    this.load(WOMB_SHIP);
    this.load(WOMB_WING);
    this.load(WOMB_ART["Womp Rat"]);
    this.load(WOMB_ART["Scurrier"]);
}

WompHuntScene.prototype.load = function (url) {
    if (!url || this.images[url])
        return;
    var img = new Image();
    img.crossOrigin = "anonymous";
    var rec = { img: img, ready: false };
    img.onload = function () { rec.ready = true; };
    img.src = url;
    this.images[url] = rec;
};

WompHuntScene.prototype.art = function (name, kind) {
    var url = WOMB_ART[name] || (kind === "scurrier" ? WOMB_ART["Scurrier"] : kind === "rat" ? WOMB_ART["Womp Rat"] : "");
    if (url)
        this.load(url);
    return url;
};

WompHuntScene.prototype.setView = function (view) {
    this.view = view;
    if (view && view.site && WOMB_SITES[view.site])
        this.load(WOMB_SITES[view.site]);
};

WompHuntScene.prototype.setMode = function (mode) { this.mode = mode; };

WompHuntScene.prototype.pointer = function (x, y) {
    this.mouseX = x;
    this.mouseY = y;
};

WompHuntScene.prototype.project = function (x, y) {
    var depth = Math.max(0, Math.min(1, (y - 80) / 420));
    var scale = 0.28 + depth * 1.25;
    return {
        x: this.w * (0.5 + (x - 500) / 1000 * scale),
        y: this.h * (0.34 + depth * 0.5),
        depth: depth,
        size: this.h * (0.07 + depth * 0.2)
    };
};

WompHuntScene.prototype.worldAim = function () {
    var box = this.canvas.getBoundingClientRect();
    var nx = box.width ? this.mouseX / box.width : 0.5;
    var ny = box.height ? this.mouseY / box.height : 0.5;
    var depth = (ny - 0.34) / 0.5;
    depth = Math.max(0.04, Math.min(1, depth));
    var scale = 0.28 + depth * 1.25;
    return {
        x: 500 + (nx - 0.5) * 1000 / scale,
        y: 80 + depth * 420
    };
};

WompHuntScene.prototype.boom = function () {
    this.flash = 1;
    this.bits.push({ x: this.mouseX, y: this.mouseY, life: 0.18, age: 0 });
};

WompHuntScene.prototype.start = function () {
    if (this.running)
        return;
    this.running = true;
    this.last = null;
    var that = this;
    this.tick = function (now) { that.frame(now); };
    requestAnimationFrame(this.tick);
};

WompHuntScene.prototype.frame = function (now) {
    if (!this.running)
        return;
    requestAnimationFrame(this.tick);
    var dt = this.last == null ? 0.016 : Math.min(0.05, (now - this.last) / 1000);
    this.last = now;
    this.clock += dt;
    var flying = this.mode === "fly";
    this.road += (flying ? 420 : 40) * dt;
    this.flash = Math.max(0, this.flash - dt * 4);
    this.resize();
    this.draw(dt);
};

WompHuntScene.prototype.resize = function () {
    var box = this.canvas.getBoundingClientRect();
    this.w = box.width || window.innerWidth;
    this.h = box.height || window.innerHeight;
    var ratio = Math.min(window.devicePixelRatio || 1, 1.5);
    var bw = Math.round(this.w * ratio), bh = Math.round(this.h * ratio);
    if (this.canvas.width !== bw || this.canvas.height !== bh) {
        this.canvas.width = bw;
        this.canvas.height = bh;
    }
    this.g.setTransform(ratio, 0, 0, ratio, 0, 0);
};

WompHuntScene.prototype.draw = function (dt) {
    var g = this.g, w = this.w, h = this.h;
    var sky = g.createLinearGradient(0, 0, 0, h);
    sky.addColorStop(0, "#1c3f73");
    sky.addColorStop(0.42, "#e7a15a");
    sky.addColorStop(0.58, "#f0c48a");
    sky.addColorStop(1, "#c9844a");
    g.fillStyle = sky;
    g.fillRect(0, 0, w, h);
    g.fillStyle = "#fff4c8";
    g.beginPath();
    g.arc(w * 0.78, h * 0.16, h * 0.045, 0, Math.PI * 2);
    g.fill();
    g.fillStyle = "rgba(255,220,140,0.35)";
    g.beginPath();
    g.arc(w * 0.74, h * 0.18, h * 0.028, 0, Math.PI * 2);
    g.fill();

    var siteUrl = this.view && WOMB_SITES[this.view.site];
    var site = siteUrl && this.images[siteUrl];
    if (site && site.ready) {
        var sw = w * 0.72, sh = h * 0.28;
        g.globalAlpha = 0.9;
        g.drawImage(site.img, (w - sw) / 2, h * 0.08, sw, sh);
        g.globalAlpha = 1;
    }

    g.fillStyle = "#d7a15a";
    g.beginPath();
    g.moveTo(0, h);
    g.lineTo(w * 0.18, h * 0.58);
    g.lineTo(w * 0.82, h * 0.58);
    g.lineTo(w, h);
    g.fill();
    g.strokeStyle = "rgba(90,50,20,0.35)";
    g.lineWidth = 2;
    var shift = this.road % 80;
    for (var i = 0; i < 18; i++) {
        var t = ((i * 80 - shift) / 80);
        if (t < 0)
            continue;
        var y = h * 0.58 + Math.pow(t / 14, 1.4) * h * 0.5;
        var half = w * (0.02 + t * 0.045);
        g.beginPath();
        g.moveTo(w / 2 - half, y);
        g.lineTo(w / 2 + half, y);
        g.stroke();
    }

    if (this.mode === "intro")
        this.drawParked(g, w, h);
    else
        this.drawActors();

    this.drawCockpit(g, w, h);
    this.drawReticle(g);
};

WompHuntScene.prototype.drawParked = function (g, w, h) {
    this.card(g, WOMB_WING, w * 0.22, h * 0.62, h * 0.28);
    this.card(g, WOMB_SHIP, w * 0.62, h * 0.6, h * 0.34);
};

WompHuntScene.prototype.drawActors = function () {
    var view = this.view;
    if (!view)
        return;
    var list = [];
    var npcs = view.npcs || [];
    var pests = view.pests || [];
    var i;
    for (i = 0; i < npcs.length; i++)
        if (npcs[i].alive)
            list.push({ kind: "person", e: npcs[i], y: npcs[i].y });
    for (i = 0; i < pests.length; i++)
        if (pests[i].alive)
            list.push({ kind: pests[i].scurrier ? "scurrier" : "rat", e: pests[i], y: pests[i].y });
    list.sort(function (a, b) { return a.y - b.y; });
    for (i = 0; i < list.length; i++) {
        var item = list[i];
        var key = (item.kind === "person" ? "n" : "p") + item.e.id;
        var sm = this.smooth[key];
        if (!sm)
            sm = this.smooth[key] = { x: item.e.x, y: item.e.y };
        sm.x += (item.e.x - sm.x) * 0.35;
        sm.y += (item.e.y - sm.y) * 0.35;
        var p = this.project(sm.x, sm.y);
        var url = item.kind === "person" ? this.art(item.e.name) : this.art(null, item.kind);
        var bob = Math.sin(this.clock * 6 + item.e.id) * p.size * 0.04;
        if (item.e.lunging)
            bob -= p.size * 0.12;
        this.card(this.g, url, p.x, p.y + bob, p.size * (item.e.boss ? 1.7 : item.e.hitsNeeded > 1 ? 1.25 : 1));
        if (item.e.hitsNeeded > 1 && item.kind !== "person") {
            this.g.fillStyle = "#fff6d0";
            this.g.font = "bold " + Math.max(12, p.size * 0.22) + "px Georgia";
            this.g.textAlign = "center";
            this.g.fillText(String(item.e.hitsNeeded - item.e.hits), p.x, p.y - p.size * 0.85);
        }
    }
};

WompHuntScene.prototype.card = function (g, url, x, y, size) {
    var rec = url && this.images[url];
    g.fillStyle = "rgba(40,20,8,0.35)";
    g.beginPath();
    g.ellipse(x, y + size * 0.05, size * 0.55, size * 0.12, 0, 0, Math.PI * 2);
    g.fill();
    if (rec && rec.ready) {
        var iw = size * 0.72, ih = size * 1.05;
        g.save();
        g.translate(x, y - ih * 0.45);
        g.drawImage(rec.img, -iw / 2, -ih / 2, iw, ih);
        g.restore();
    } else {
        g.fillStyle = "#6b3a1f";
        g.fillRect(x - size * 0.2, y - size * 0.7, size * 0.4, size * 0.7);
    }
};

WompHuntScene.prototype.drawCockpit = function (g, w, h) {
    g.fillStyle = "#140e0a";
    g.beginPath();
    g.moveTo(0, h);
    g.lineTo(0, h * 0.72);
    g.quadraticCurveTo(w * 0.5, h * 0.58, w, h * 0.72);
    g.lineTo(w, h);
    g.fill();
    var ship = this.images[WOMB_SHIP];
    if (ship && ship.ready)
        g.drawImage(ship.img, w * 0.38, h * 0.78, w * 0.24, h * 0.2);
    g.strokeStyle = "rgba(230,200,150,0.45)";
    g.lineWidth = Math.max(8, w * 0.012);
    g.beginPath();
    g.moveTo(w * 0.5, h * 0.62);
    g.lineTo(w * 0.08, h);
    g.moveTo(w * 0.5, h * 0.62);
    g.lineTo(w * 0.92, h);
    g.stroke();
    if (this.flash > 0) {
        g.fillStyle = "rgba(255,240,180," + this.flash + ")";
        g.beginPath();
        g.arc(this.mouseX, this.mouseY, 18 + (1 - this.flash) * 26, 0, Math.PI * 2);
        g.fill();
    }
};

WompHuntScene.prototype.drawReticle = function (g) {
    var x = this.mouseX, y = this.mouseY;
    g.strokeStyle = "#fff8e0";
    g.lineWidth = 2;
    g.beginPath();
    g.arc(x, y, 16, 0, Math.PI * 2);
    g.moveTo(x - 26, y);
    g.lineTo(x - 8, y);
    g.moveTo(x + 8, y);
    g.lineTo(x + 26, y);
    g.moveTo(x, y - 26);
    g.lineTo(x, y + -8);
    g.moveTo(x, y + 8);
    g.lineTo(x, y + 26);
    g.stroke();
    g.fillStyle = "#ffb45a";
    g.beginPath();
    g.arc(x, y, 2.5, 0, Math.PI * 2);
    g.fill();
};
