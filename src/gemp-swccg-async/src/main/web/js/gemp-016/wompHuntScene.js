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
var WOMB_SHIP = "img/t16-chase.jpg";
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
    this.bolts = [];
    this.images = {};
    this.smooth = {};
    this.bits = [];
    this.running = false;
    this.clock = 0;
    this.load(WOMB_SHIP);
    this.shipCanvas = null;
    this.load(WOMB_ART["Womp Rat"]);
    this.load(WOMB_ART["Scurrier"]);
}

WompHuntScene.prototype.load = function (url) {
    if (!url || this.images[url])
        return;
    var img = new Image();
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
    var scale = 0.45 + depth * 1.4;
    return {
        x: this.w * (0.5 + (x - 500) / 1000 * scale),
        y: this.h * (0.4 + depth * 0.26),
        depth: depth,
        scale: scale,
        size: this.h * (0.028 + depth * 0.07)
    };
};

WompHuntScene.prototype.worldAim = function () {
    var box = this.canvas.getBoundingClientRect();
    var nx = box.width ? this.mouseX / box.width : 0.5;
    var ny = box.height ? this.mouseY / box.height : 0.5;
    var depth = (ny - 0.4) / 0.26;
    depth = Math.max(0.04, Math.min(1, depth));
    var scale = 0.45 + depth * 1.4;
    return {
        x: 500 + (nx - 0.5) * 1000 / scale,
        y: 80 + depth * 420
    };
};

WompHuntScene.prototype.boom = function () {
    this.flash = 1;
    this.bolts.push({ x: this.mouseX, y: this.mouseY, age: 0, life: 0.14 });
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
    var siteName = (this.view && this.view.site) || "Tatooine: Beggar's Canyon";
    this.paintLocation(g, w, h, WOMB_SITES[siteName] || WOMB_SITES["Tatooine: Beggar's Canyon"]);
    g.fillStyle = "rgba(20,10,4,0.18)";
    g.fillRect(0, h * 0.62, w, h * 0.38);
    g.strokeStyle = "rgba(255, 236, 190, 0.28)";
    g.lineWidth = 2;
    var shift = this.road % 70;
    for (var i = 0; i < 16; i++) {
        var t = (i * 70 - shift) / 70;
        if (t < 0)
            continue;
        var y = h * 0.5 + Math.pow(t / 12, 1.35) * h * 0.55;
        var half = w * (0.01 + t * 0.05);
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

WompHuntScene.prototype.paintLocation = function (g, w, h, url) {
    this.load(url);
    var rec = this.images[url];
    g.fillStyle = "#c9844a";
    g.fillRect(0, 0, w, h);
    if (!rec || !rec.ready)
        return;
    var img = rec.img;
    var wide = img.width > img.height;
    var sx = img.width * (wide ? 0.073 : 0.09);
    var sy = img.height * (wide ? 0.25 : 0.31);
    var sw = img.width * (wide ? 0.85 : 0.82);
    var sh = img.height * (wide ? 0.36 : 0.24);
    var scale = Math.max(w / sw, h / sh);
    var dw = sw * scale, dh = sh * scale;
    g.drawImage(img, sx, sy, sw, sh, (w - dw) / 2, (h - dh) / 2, dw, dh);
};

WompHuntScene.prototype.drawParked = function (g, w, h) {
    this.wingman(g, w, h);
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
        var bob = Math.sin(this.clock * 6 + item.e.id) * p.size * 0.03;
        if (item.e.lunging)
            bob -= p.size * 0.08;
        this.picture(this.g, url, p.x, p.y + bob, p.size * (item.kind === "person" ? 1.15 : item.e.boss ? 1.45 : item.e.hitsNeeded > 1 ? 1.2 : 1));
        if (item.e.hitsNeeded > 1 && item.kind !== "person") {
            this.g.fillStyle = "#fff6d0";
            this.g.font = "bold " + Math.max(12, p.size * 0.22) + "px Georgia";
            this.g.textAlign = "center";
            this.g.fillText(String(item.e.hitsNeeded - item.e.hits), p.x, p.y - p.size * 0.85);
        }
    }
};

WompHuntScene.prototype.picture = function (g, url, x, y, size) {
    this.load(url);
    var rec = url && this.images[url];
    g.fillStyle = "rgba(40,20,8,0.28)";
    g.beginPath();
    g.ellipse(x, y, size * 0.42, size * 0.08, 0, 0, Math.PI * 2);
    g.fill();
    if (!rec || !rec.ready)
        return;
    var img = rec.img;
    var wide = img.width > img.height;
    var sx = img.width * (wide ? 0.08 : 0.1);
    var sy = img.height * (wide ? 0.22 : 0.305);
    var sw = img.width * (wide ? 0.84 : 0.8);
    var sh = img.height * (wide ? 0.4 : 0.25);
    var ih = size;
    var iw = ih * (sw / sh);
    g.drawImage(img, sx, sy, sw, sh, x - iw / 2, y - ih, iw, ih);
};

WompHuntScene.prototype.shipSprite = function () {
    if (this.shipCanvas)
        return this.shipCanvas;
    var rec = this.images[WOMB_SHIP];
    if (!rec || !rec.ready)
        return null;
    var img = rec.img;
    var c = document.createElement("canvas");
    c.width = img.width;
    c.height = img.height;
    var gx = c.getContext("2d");
    gx.drawImage(img, 0, 0);
    try {
        var frame = gx.getImageData(0, 0, c.width, c.height);
        var d = frame.data;
        for (var i = 0; i < d.length; i += 4) {
            if (d[i + 1] > 140 && d[i + 1] > d[i] * 1.35 && d[i + 1] > d[i + 2] * 1.35)
                d[i + 3] = 0;
        }
        gx.putImageData(frame, 0, 0);
    } catch (e) { }
    this.shipCanvas = c;
    return c;
};

WompHuntScene.prototype.wingman = function (g, w, h) {
    var ship = this.shipSprite();
    if (!ship)
        return;
    var ww = w * 0.11;
    g.drawImage(ship, w * 0.04, h * 0.06, ww, ww * ship.height / ship.width);
};

WompHuntScene.prototype.drawCockpit = function (g, w, h) {
    if (this.mode === "fly")
        this.wingman(g, w, h);
    var ship = this.shipSprite();
    var sw = w * 1.05;
    var sh = sw * (ship ? ship.height / ship.width : 0.56);
    var sx = (w - sw) / 2;
    var sy = h - sh * 0.62;
    if (ship)
        g.drawImage(ship, sx, sy, sw, sh);
    this.wingLeft = { x: sx + sw * 0.06, y: sy + sh * 0.72 };
    this.wingRight = { x: sx + sw * 0.94, y: sy + sh * 0.72 };
    var left = this.wingLeft.x, right = this.wingRight.x;
    for (var b = this.bolts.length - 1; b >= 0; b--) {
        var bolt = this.bolts[b];
        bolt.age += 0.016;
        if (bolt.age > bolt.life) {
            this.bolts.splice(b, 1);
            continue;
        }
        g.strokeStyle = "rgba(255, 70, 40, 0.95)";
        g.lineWidth = 4;
        g.beginPath();
        g.moveTo(left, this.wingLeft.y);
        g.lineTo(bolt.x, bolt.y);
        g.moveTo(right, this.wingRight.y);
        g.lineTo(bolt.x, bolt.y);
        g.stroke();
        g.strokeStyle = "rgba(255, 220, 160, 0.9)";
        g.lineWidth = 1.5;
        g.stroke();
    }
};

WompHuntScene.prototype.drawReticle = function (g) {
    var x = this.mouseX, y = this.mouseY;
    g.strokeStyle = "#7CFF6B";
    g.lineWidth = 2;
    g.beginPath();
    g.arc(x, y, 18, 0, Math.PI * 2);
    g.arc(x, y, 8, 0, Math.PI * 2);
    g.stroke();
    this.radar(g);
};

WompHuntScene.prototype.radar = function (g) {
    var view = this.view;
    var cx = this.w - 78, cy = 78, r = 54;
    g.fillStyle = "rgba(16, 14, 12, 0.82)";
    g.beginPath();
    g.arc(cx, cy, r, 0, Math.PI * 2);
    g.fill();
    g.strokeStyle = "#d24532";
    g.lineWidth = 5;
    g.stroke();
    g.strokeStyle = "rgba(255,255,255,0.25)";
    g.lineWidth = 1;
    g.beginPath();
    g.arc(cx, cy, r * 0.55, 0, Math.PI * 2);
    g.stroke();
    if (!view)
        return;
    var drawDot = function (wx, wy, color) {
        var depth = Math.max(0, Math.min(1, (wy - 80) / 420));
        var px = cx + ((wx - 500) / 500) * r * 0.85;
        var py = cy + (0.15 - depth) * r * 1.3;
        g.fillStyle = color;
        g.beginPath();
        g.arc(px, py, 3, 0, Math.PI * 2);
        g.fill();
    };
    var i, list = view.npcs || [];
    for (i = 0; i < list.length; i++)
        if (list[i].alive)
            drawDot(list[i].x, list[i].y, "#7ec8ff");
    list = view.pests || [];
    for (i = 0; i < list.length; i++)
        if (list[i].alive)
            drawDot(list[i].x, list[i].y, list[i].scurrier ? "#b6f27a" : "#ff5a3c");
    g.fillStyle = "#fff";
    g.beginPath();
    g.arc(cx, cy + r * 0.72, 3, 0, Math.PI * 2);
    g.fill();
};
