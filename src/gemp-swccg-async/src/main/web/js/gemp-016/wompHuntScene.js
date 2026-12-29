// Canyon flight. The WebGL canyon is the world. The 2D canvas is the reticle overlay.
// This slice flies the canyon only. Rats and people come after the flight feels right.
var WOMB = {
    desert: "img/womp-desert.jpg",
    ratA: "img/womp-rat-a.png",
    ratB: "img/womp-rat-b.png",
    ratDown: "img/womp-rat-down.png",
    scurrierA: "img/womp-scurrier-a.png",
    scurrierB: "img/womp-scurrier-b.png",
    farmerA: "img/womp-farmer-a.png",
    farmerB: "img/womp-farmer-b.png",
    farmerDown: "img/womp-farmer-down.png"
};

function WompHuntScene(canvas) {
    this.canvas = canvas;
    this.g = canvas.getContext("2d", { alpha: true });
    this.world = document.getElementById("world");
    this.canyon = this.world && typeof WompHuntCanyon === "function" ? new WompHuntCanyon(this.world) : null;
    this.view = null;
    this.mode = "intro";
    this.mouseX = 0;
    this.mouseY = 0;
    this.flash = 0;
    this.hurt = 0;
    this.shake = 0;
    this.bolts = [];
    this.canyonShots = [];
    this.heavyReadyAt = 0;
    this.heavyFlash = 0;
    this.autoFire = false;
    this.autoCool = 0;
    this.gunMode = "pneumatic";
    this.heavyCue = false;
    this.sparks = [];
    this.floats = [];
    this.motes = [];
    this.corpses = [];
    this.dramas = [];
    this.seenDrama = {};
    this.deathNoted = {};
    this.fell = {};
    this.smooth = {};
    this.images = {};
    this.running = false;
    this.clock = 0;
    this.scoreSeen = null;
    var key;
    for (key in WOMB)
        this.load(WOMB[key]);
    this.farmerRun = [];
    this.ratRun = [];
    this.cycles = {};
    var i, n, prefix, bodies;
    for (i = 0; i < 12; i++) {
        n = (i < 10 ? "0" : "") + i;
        this.farmerRun.push("img/womp-run/farmer-" + n + ".png");
        this.ratRun.push("img/womp-run/rat-" + n + ".png");
        this.load(this.farmerRun[i]);
        this.load(this.ratRun[i]);
    }
    bodies = ["farmer-walk", "farmer-hit", "rat-attack", "rat-death", "scurrier",
        "luke", "owen", "jawa", "tusken", "djas", "obiwan", "camie", "biggs", "beru",
        "corellian", "stormtrooper", "sandtrooper", "greedo", "wuher"];
    for (i = 0; i < bodies.length; i++) {
        prefix = bodies[i];
        this.cycles[prefix] = [];
        for (n = 0; n < 12; n++) {
            var file = "img/womp-run/" + prefix + "-" + (n < 10 ? "0" : "") + n + ".png";
            this.cycles[prefix].push(file);
            this.load(file);
        }
    }
    for (i = 0; i < 48; i++)
        this.motes.push({ x: Math.random(), y: Math.random(), z: 0.3 + Math.random() * 0.7, s: 0.6 + Math.random() * 1.6 });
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

WompHuntScene.prototype.setView = function (view) {
    this.view = view;
    this.absorb(view);
};

WompHuntScene.prototype.setMode = function (mode) { this.mode = mode; };

WompHuntScene.prototype.pointer = function (x, y) {
    this.mouseX = x;
    this.mouseY = y;
};

// Valley floor. Depth 0 sits on the far trail. Depth 1 is the near sand.
// half-width stays inside the painted path, not up on the cliffs.
WompHuntScene.prototype.project = function (x, y) {
    var depth = Math.max(0, Math.min(1, (y - 80) / 420));
    var half = this.w * (0.07 + depth * 0.34);
    return {
        x: this.w * 0.5 + (x - 500) / 500 * half,
        y: this.h * (0.50 + depth * 0.46),
        depth: depth,
        scale: 0.45 + depth * 1.4,
        size: this.h * (0.048 + depth * depth * 0.18)
    };
};

WompHuntScene.prototype.worldAim = function () {
    var box = this.canvas.getBoundingClientRect();
    var nx = box.width ? this.mouseX / box.width : 0.5;
    var ny = box.height ? this.mouseY / box.height : 0.5;
    var depth = (ny - 0.50) / 0.46;
    depth = Math.max(0.04, Math.min(1, depth));
    var half = (box.width || this.w) * (0.07 + depth * 0.34);
    var sx = nx * (box.width || this.w);
    return {
        x: 500 + (sx - (box.width || this.w) * 0.5) / half * 500,
        y: 80 + depth * 420
    };
};

WompHuntScene.prototype.stepFrame = function (id) {
    return (Math.floor(this.clock * 5.5 + id) % 2) === 0;
};

WompHuntScene.prototype.runFrame = function (frames, id) {
    return this.cycleFrame(frames, id, 12);
};

WompHuntScene.prototype.cycleFrame = function (frames, id, fps) {
    var i = Math.floor(this.clock * fps + id * 2) % frames.length;
    return frames[i];
};

WompHuntScene.prototype.shotFrame = function (frames, age, span) {
    var i = Math.max(0, Math.min(frames.length - 1, Math.floor(age / span * frames.length)));
    return frames[i];
};

WompHuntScene.prototype.bodyOf = function (name) {
    if (!name)
        return "farmer";
    if (name.indexOf("Luke") === 0)
        return "luke";
    if (name === "Camie")
        return "camie";
    if (name === "Biggs Darklighter")
        return "biggs";
    if (name === "Owen Lars" || name === "Owen Lars & Beru Lars")
        return "owen";
    if (name === "Beru Lars")
        return "beru";
    if (name === "Jawa")
        return "jawa";
    if (name === "Tusken Raider")
        return "tusken";
    if (name === "Corellian")
        return "corellian";
    if (name === "Stormtrooper")
        return "stormtrooper";
    if (name === "Sandtrooper")
        return "sandtrooper";
    if (name === "Greedo")
        return "greedo";
    if (name === "Wuher")
        return "wuher";
    if (name === "Djas Puhr")
        return "djas";
    if (name.indexOf("Obi-Wan") === 0)
        return "obiwan";
    return "farmer";
};

WompHuntScene.prototype.personUrl = function (npc, running) {
    var body = this.bodyOf(npc && npc.name);
    var fps = running ? 12 : 8;
    if (body === "farmer")
        return this.cycleFrame(running ? this.farmerRun : this.cycles["farmer-walk"], npc.id, fps);
    return this.cycleFrame(this.cycles[body], npc.id, fps);
};

WompHuntScene.prototype.drawPerson = function (g, npc, x, y, tall, running, opt) {
    if (npc && npc.name === "Owen Lars & Beru Lars") {
        this.sprite(g, this.cycleFrame(this.cycles.owen, npc.id, running ? 12 : 8), x - tall * 0.28, y, tall * 0.92, opt);
        this.sprite(g, this.cycleFrame(this.cycles.beru, npc.id + 3, running ? 12 : 8), x + tall * 0.28, y, tall * 0.92, opt);
        return;
    }
    this.sprite(g, this.personUrl(npc, running), x, y, tall, opt);
};

WompHuntScene.prototype.boom = function () {
    this.flash = 1;
    if (this.farms && this.mode === "farms") {
        var fx = (this.mouseX || this.w * 0.5) / Math.max(1, this.w);
        var fy = (this.mouseY || this.h * 0.45) / Math.max(1, this.h);
        this.farms.shoot(fx, fy);
        return;
    }
    if (this.canyon && this.canyon.ok) {
        var ax = this.mouseX || this.w * 0.5;
        var ay = this.mouseY || this.h * 0.45;
        // Each volley keeps its own aim and flight, so a second click does not reset the first.
        this.canyonShots.push({ x: ax, y: ay, age: 0, life: 0.13, heavy: false });
        this.canyon.shoot(ax, ay, this.w, this.h);
        return;
    }
    this.bolts.push({ x: this.mouseX, y: this.mouseY, age: 0, life: 0.12 });
};

WompHuntScene.prototype.heavyReady = function () {
    return this.clock >= this.heavyReadyAt;
};

WompHuntScene.prototype.setAutoFire = function (on) {
    on = !!on;
    // A held key repeats. Restarting the cooldown on each repeat would fire faster than a held click.
    if (on && !this.autoFire)
        this.autoCool = 0;
    this.autoFire = on;
};

WompHuntScene.prototype.setGunMode = function (mode) {
    this.gunMode = mode === "heavy" ? "heavy" : "pneumatic";
};

WompHuntScene.prototype.stepCharge = function (dt) {
    var line;
    if (this.canyon && this.canyon.ok && this.heavyReady()) {
        var cueEnd = this.heavyBeamEnd(this.mouseX || this.w * 0.5, this.mouseY || this.h * 0.45, this.w, this.h);
        line = this.canyon.ratsOnHeavyRay(this.mouseX || this.w * 0.5, this.mouseY || this.h * 0.45, this.w, this.h, cueEnd.x, cueEnd.y);
        this.heavyCue = line.rats.length >= 3;
    } else
        this.heavyCue = false;
    if (!this.autoFire || (this.mode !== "fly" && this.mode !== "farms") || !(this.canyon && this.canyon.ok))
        return;
    this.autoCool -= dt;
    if (this.autoCool > 0)
        return;
    if (this.gunMode === "heavy") {
        if (this.fireHeavy())
            this.autoCool = 0.2;
        else
            this.autoCool = 0.05;
        return;
    }
    this.boom();
    // About five shots a second, close to a fast manual click.
    this.autoCool = 0.2;
    if (this.onWeapon)
        this.onWeapon("shot");
};

WompHuntScene.prototype.heavyBeamEnd = function (ax, ay, w, h) {
    var mx = w * 0.5, my = h * 1.04;
    var dx = ax - mx, dy = ay - my;
    var hit, spot, tMax;
    // Ground, a wall, or a rock stops the beam where the shot actually lands.
    hit = this.canyon.traceHeavyHit(ax, ay, w, h);
    if (hit.barrier) {
        spot = this.projectWorld(hit.point, w, h);
        spot.barrier = true;
        spot.kind = hit.kind;
        spot.point = hit.point;
        spot.normal = hit.normal;
        spot.object = hit.object;
        return spot;
    }
    // A miss flies away along the aim. In perspective that far point is the reticle, not the top of the sky.
    return { x: ax, y: ay, barrier: false, kind: "sky" };
};

WompHuntScene.prototype.fireHeavy = function () {
    if (this.mode !== "fly" || !(this.canyon && this.canyon.ok) || !this.heavyReady())
        return false;
    this.heavyBoom();
    if (this.onWeapon)
        this.onWeapon("heavy");
    return true;
};

WompHuntScene.prototype.heavyBoom = function () {
    var ax = this.mouseX || this.w * 0.5;
    var ay = this.mouseY || this.h * 0.45;
    var end = this.heavyBeamEnd(ax, ay, this.w, this.h);
    this.flash = 1;
    this.heavyFlash = 1;
    this.shake = Math.max(this.shake, 12);
    this.heavyReadyAt = this.clock + 2;
    this.canyon.shootHeavy(ax, ay, this.w, this.h, end.x, end.y);
    if (this.onWeapon)
        this.onWeapon("heavyHit", this.canyon.lastShot && this.canyon.lastShot.hits);
    // The beam runs past the reticle to the wall, rock, or sky. The crack lands when the beam arrives.
    this.canyonShots.push({
        x: end.x,
        y: end.y,
        age: 0,
        life: 0.72,
        heavy: true,
        travel: 0.18,
        barrier: !!end.barrier,
        kind: end.kind || "sky",
        point: end.point || null,
        normal: end.normal || null,
        object: end.object || null,
        impacted: false
    });
};

WompHuntScene.prototype.stepHeavyImpacts = function () {
    var i, shot;
    if (!this.canyonShots || !(this.canyon && this.canyon.ok))
        return;
    for (i = 0; i < this.canyonShots.length; i++) {
        shot = this.canyonShots[i];
        if (!shot.heavy || shot.impacted || shot.age < shot.travel)
            continue;
        shot.impacted = true;
        if (!shot.barrier || !shot.point)
            continue;
        this.canyon.spawnCrack(shot.point, shot.normal, true, shot.object);
        this.shake = Math.max(this.shake, 10);
        if (this.onWeapon)
            this.onWeapon("wallHit");
    }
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
    this.stepCharge(dt);
    this.flash = Math.max(0, this.flash - dt * (this.canyon && this.canyon.ok ? 4.5 : 6));
    this.heavyFlash = Math.max(0, this.heavyFlash - dt * 3.2);
    if (this.canyonShots && this.canyonShots.length) {
        var si;
        for (si = this.canyonShots.length - 1; si >= 0; si--) {
            this.canyonShots[si].age += dt;
            if (this.canyonShots[si].age >= this.canyonShots[si].life)
                this.canyonShots.splice(si, 1);
        }
    }
    this.stepHeavyImpacts();
    this.hurt = Math.max(0, this.hurt - dt * 0.7);
    this.shake = Math.max(0, this.shake - dt * 26);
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
    if (this.canyon)
        this.canyon.resize(this.w, this.h);
};

WompHuntScene.prototype.absorb = function (view) {
    if (!view)
        return;
    var now = performance.now();
    var pests = view.pests || [];
    var i, p, id, old;
    for (i = 0; i < pests.length; i++) {
        p = pests[i];
        id = p.id;
        if (!p.alive && !this.deathNoted[id]) {
            this.deathNoted[id] = true;
            old = this.smooth["p" + id] || { x: p.x, y: p.y };
            this.corpses.push({ x: old.x, y: old.y, scurrier: p.scurrier, boss: p.boss, age: 0, life: p.boss ? 1.45 : 1.15 });
            this.burst(old.x, old.y, p.boss ? 22 : 12);
            this.shake = Math.max(this.shake, p.boss ? 18 : 9);
        }
    }
    var clips = view.clips || [];
    for (i = 0; i < clips.length; i++) {
        var c = clips[i];
        id = (c.npc || "") + ":" + c.until;
        if (this.seenDrama[id])
            continue;
        this.seenDrama[id] = true;
        if (c.fight === "hit")
            continue;
        this.dramas.push({
            id: id, npc: c.npc, x: c.x, y: c.y, eaten: !!c.eaten, scurrier: !!c.scurrier, t0: now
        });
        if (c.eaten)
            this.hurt = 1;
    }
    var sum = 0;
    var players = view.players || [];
    for (i = 0; i < players.length; i++)
        sum += players[i].score || 0;
    if (this.scoreSeen != null && sum > this.scoreSeen)
        this.floats.push({ text: "+" + (sum - this.scoreSeen), x: this.mouseX || this.w * 0.5, y: (this.mouseY || this.h * 0.5) - 16, age: 0, life: 0.85 });
    this.scoreSeen = sum;
};

WompHuntScene.prototype.burst = function (x, y) {
    var spot = this.project(x, y);
    var n = arguments[2] || 12;
    var i;
    for (i = 0; i < n; i++)
        this.sparks.push({
            x: spot.x, y: spot.y - spot.size * 0.3,
            vx: (Math.random() - 0.5) * 280,
            vy: -40 - Math.random() * 180,
            age: 0,
            life: 0.28 + Math.random() * 0.28,
            hot: Math.random() < 0.55
        });
};

WompHuntScene.prototype.follow = function (key, x, y, dt) {
    var s = this.smooth[key];
    if (!s)
        return (this.smooth[key] = { x: x, y: y });
    var k = Math.min(1, dt * 9);
    s.x += (x - s.x) * k;
    s.y += (y - s.y) * k;
    return s;
};

WompHuntScene.prototype.draw = function (dt) {
    var g = this.g, w = this.w, h = this.h;
    if (this.canyon && this.canyon.ok) {
        if (this.farms && (this.mode === "farms" || (this.mode === "tally" && this.farmScore))) {
            this.farms.resize(w, h);
            if (this.mode === "farms")
                this.farms.step(dt, this.mouseX || w * 0.5, this.mouseY || h * 0.45, w, h);
            else
                this.farms.renderer.render(this.farms.scene, this.farms.camera);
            g.setTransform(1, 0, 0, 1, 0, 0);
            g.clearRect(0, 0, this.canvas.width, this.canvas.height);
            var farmRatio = Math.min(window.devicePixelRatio || 1, 1.5);
            g.setTransform(farmRatio, 0, 0, farmRatio, 0, 0);
            this.farms.drawPeople(g, w, h, this);
            this.drawFarmDestiny(g, w, h);
            this.farms.drawMap(g, w);
            this.drawFarmHud(g, w, h);
            if (this.mode === "farms")
                this.drawReticle(g, w, h);
            return;
        }
        var canyonFlying = (this.mode === "fly" || this.mode === "handoff") && !(this.canyon.openingOn);
        this.canyon.step(dt, canyonFlying);
        g.setTransform(1, 0, 0, 1, 0, 0);
        g.clearRect(0, 0, this.canvas.width, this.canvas.height);
        var ratio = Math.min(window.devicePixelRatio || 1, 1.5);
        g.setTransform(ratio, 0, 0, ratio, 0, 0);
        if (this.shake > 0.3)
            g.translate((Math.random() - 0.5) * this.shake, (Math.random() - 0.5) * this.shake);
        this.drawVignette(g, w, h);
        this.drawChargeBeam(g, w, h);
        this.drawCanyonBolts(g, w, h);
        this.drawCanyonFolk(g, w, h);
        this.drawDestiny(g, w, h);
        if (this.mode === "fly" || this.mode === "handoff")
            this.drawCanyonScore(g, w, h);
        if (this.mode === "fly" && this.canyonHandoffSoon())
            this.drawCanyonMap(g, w);
        if (this.mode === "handoff")
            this.drawCanyonMap(g, w);
        if (this.mode === "fly")
            this.drawReticle(g, w, h);
        return;
    }
    g.save();
    if (this.shake > 0.3)
        g.translate((Math.random() - 0.5) * this.shake, (Math.random() - 0.5) * this.shake);
    this.drawDesert(g, w, h);
    this.drawSand(g, w, h, dt);
    this.drawMotes(g, w, h, dt);
    this.drawActors(g, dt);
    this.drawCorpses(g, dt);
    this.drawDramas(g, dt);
    this.drawBolts(g, w, h, dt);
    this.drawSparks(g, dt);
    this.drawFloats(g, dt);
    g.restore();
    this.drawVignette(g, w, h);
    this.drawReticle(g, w, h);
};

WompHuntScene.prototype.drawDesert = function (g, w, h) {
    g.fillStyle = "#c9844a";
    g.fillRect(0, 0, w, h);
    var rec = this.images[WOMB.desert];
    if (rec && rec.ready) {
        var img = rec.img;
        var cover = Math.max(w / img.width, h / img.height);
        var dw = img.width * cover, dh = img.height * cover;
        g.drawImage(img, (w - dw) / 2, (h - dh) / 2, dw, dh);
    }
    var site = (this.view && this.view.site) || "";
    var wash = null;
    if (this.view && this.view.boss)
        wash = "rgba(92, 18, 0, 0.28)";
    else if (site.indexOf("Farm") >= 0 || site.indexOf("Lars") >= 0)
        wash = "rgba(255, 214, 130, 0.13)";
    else if (site.indexOf("Dune") >= 0)
        wash = "rgba(255, 236, 200, 0.14)";
    else if (site.indexOf("Jawa") >= 0)
        wash = "rgba(170, 78, 28, 0.16)";
    else if (site.indexOf("Mos") >= 0 || site.indexOf("Spaceport") >= 0 || site.indexOf("City") >= 0 || site.indexOf("Dock") >= 0 || site.indexOf("Prefect") >= 0)
        wash = "rgba(28, 14, 6, 0.34)";
    else if (site.indexOf("Tusken") >= 0)
        wash = "rgba(110, 42, 16, 0.12)";
    if (this.view && this.view.traveling)
        wash = "rgba(255, 220, 160, 0.22)";
    if (wash) {
        g.fillStyle = wash;
        g.fillRect(0, 0, w, h);
    }
};

WompHuntScene.prototype.drawSand = function (g, w, h, dt) {
    if (this.mode !== "fly")
        return;
    var rushing = false;
    var npcs = (this.view && this.view.npcs) || [];
    var n;
    for (n = 0; n < npcs.length; n++)
        if (npcs[n].alive && npcs[n].running)
            rushing = true;
    this.sandShift = (this.sandShift || 0) + dt * (rushing ? 64 : 28);
    var i, depth, y, x, s;
    for (i = 0; i < 56; i++) {
        depth = (i * 0.173 + this.sandShift * 0.012) % 1;
        y = h * (0.52 + depth * 0.46);
        x = w * (0.18 + ((i * 0.41 + this.sandShift * 0.002) % 0.64));
        s = 1.2 + depth * 3.4;
        g.fillStyle = "rgba(86, 52, 24, " + (0.16 + depth * 0.22) + ")";
        g.fillRect(x, y, s * 2.4, s);
    }
};

WompHuntScene.prototype.drawMotes = function (g, w, h, dt) {
    if (this.mode !== "fly")
        return;
    g.fillStyle = "rgba(255, 228, 180, 0.45)";
    var i, m;
    for (i = 0; i < this.motes.length; i++) {
        m = this.motes[i];
        m.y += dt * (0.18 + m.z * 0.55);
        m.x += dt * (m.x - 0.5) * m.z * 0.35;
        if (m.y > 1.05) {
            m.y = Math.random() * 0.2;
            m.x = 0.35 + Math.random() * 0.3;
        }
        var px = m.x * w, py = h * (0.34 + m.y * 0.7);
        g.globalAlpha = 0.15 + m.z * 0.35;
        g.fillRect(px, py, m.s * m.z * 2.2, m.s);
    }
    g.globalAlpha = 1;
};

WompHuntScene.prototype.sprite = function (g, url, x, y, height, opt) {
    opt = opt || {};
    var rec = this.images[url];
    var dw = height, dh = height;
    var lift = opt.flat || 1;
    dh = height * lift;
    if (rec && rec.ready && rec.img.height)
        dw = dh * (rec.img.width / rec.img.height);
    g.save();
    g.translate(x, y);
    g.globalAlpha = opt.alpha == null ? 1 : opt.alpha;
    if (opt.shadow !== false) {
        g.fillStyle = "rgba(40, 22, 8, 0.42)";
        g.beginPath();
        g.ellipse(0, 1, Math.max(6, dw * 0.32), Math.max(2, height * 0.055), 0, 0, Math.PI * 2);
        g.fill();
    }
    if (rec && rec.ready)
        g.drawImage(rec.img, -dw / 2, -dh, dw, dh);
    else {
        g.fillStyle = opt.fallback || "#6a3b22";
        g.beginPath();
        g.ellipse(0, -height * 0.35, height * 0.38, height * 0.22, 0, 0, Math.PI * 2);
        g.fill();
    }
    g.restore();
    return dw;
};

WompHuntScene.prototype.drawActors = function (g, dt) {
    var view = this.view;
    if (!view || this.mode !== "fly")
        return;
    var coverNpc = {}, coverPest = {};
    var now = performance.now();
    var i, d, age;
    for (i = 0; i < this.dramas.length; i++) {
        d = this.dramas[i];
        age = (now - d.t0) / 1000;
        if (age < 2.4) {
            var npc = this.closestNpc(d.npc, d.x, d.y);
            var pest = this.closestPest(d.x, d.y);
            if (npc)
                coverNpc[npc.id] = true;
            if (pest)
                coverPest[pest.id] = true;
        }
    }
    var list = [];
    var npcs = view.npcs || [];
    var pests = view.pests || [];
    for (i = 0; i < npcs.length; i++)
        list.push({ kind: "person", e: npcs[i] });
    for (i = 0; i < pests.length; i++)
        if (pests[i].alive)
            list.push({ kind: "pest", e: pests[i] });
    var that = this;
    list.sort(function (a, b) { return a.e.y - b.e.y; });
    for (i = 0; i < list.length; i++) {
        var item = list[i];
        var e = item.e;
        if (item.kind === "person" && !e.alive) {
            if (coverNpc[e.id])
                continue;
            if (!this.fell[e.id])
                this.fell[e.id] = this.clock;
            age = this.clock - this.fell[e.id];
            if (age > 1.6)
                continue;
            var spot = this.project(e.x, e.y);
            if (this.bodyOf(e.name) === "farmer")
                this.sprite(g, this.cycles["farmer-hit"][11], spot.x, spot.y, spot.size * 1.15, { alpha: 1 - age / 1.6 });
            else
                this.drawPerson(g, e, spot.x, spot.y, spot.size * 1.05, false, { flat: 0.62, alpha: 1 - age / 1.6 });
            continue;
        }
        if (item.kind === "person" && coverNpc[e.id])
            continue;
        if (item.kind === "pest" && coverPest[e.id])
            continue;
        var s = this.follow((item.kind === "person" ? "n" : "p") + e.id, e.x, e.y, dt);
        spot = this.project(s.x, s.y);
        var planted = this.stepFrame(e.id);
        var bob = planted ? 0 : -Math.max(2, spot.size * 0.08);
        if (item.kind === "person") {
            this.drawPerson(g, e, spot.x, spot.y, spot.size * 1.05, !!e.running);
            continue;
        }
        var url = e.scurrier
            ? this.cycleFrame(this.cycles.scurrier, e.id, e.lunging ? 14 : 12)
            : this.runFrame(this.ratRun, e.id);
        var tall = spot.size * (e.scurrier ? 0.82 : 1) * (e.boss ? 1.45 : e.hitsNeeded > 1 ? 1.12 : 1) * (e.lunging ? 1.12 : 1);
        if (e.lunging) {
            var pulse = (Math.sin(this.clock * 16) + 1) / 2;
            g.strokeStyle = "rgba(255, 54, 36, " + (0.4 + pulse * 0.5) + ")";
            g.lineWidth = e.boss ? 4 : 2.5;
            g.beginPath();
            g.ellipse(spot.x, spot.y, tall * 0.55, Math.max(4, tall * 0.1), 0, 0, Math.PI * 2);
            g.stroke();
        }
        this.sprite(g, url, spot.x, spot.y + (e.scurrier ? bob : 0), tall);
        if (e.hits > 0 && e.alive) {
            g.fillStyle = "rgba(255,236,200,0.9)";
            g.fillRect(spot.x - tall * 0.22, spot.y - tall - 8, tall * 0.44 * (e.hits / e.hitsNeeded), 3);
        }
    }
};

WompHuntScene.prototype.closestNpc = function (name, x, y) {
    var npcs = (this.view && this.view.npcs) || [];
    var best = null, bestD = 1e9, i, e, d;
    for (i = 0; i < npcs.length; i++) {
        e = npcs[i];
        if (name && e.name !== name)
            continue;
        d = Math.hypot(e.x - x, e.y - y);
        if (d < bestD) {
            bestD = d;
            best = e;
        }
    }
    return best;
};

WompHuntScene.prototype.closestPest = function (x, y) {
    var pests = (this.view && this.view.pests) || [];
    var best = null, bestD = 1e9, i, e, d;
    for (i = 0; i < pests.length; i++) {
        e = pests[i];
        if (!e.alive)
            continue;
        d = Math.hypot(e.x - x, e.y - y);
        if (d < bestD) {
            bestD = d;
            best = e;
        }
    }
    return best;
};

WompHuntScene.prototype.drawCorpses = function (g, dt) {
    var i, c, k, spot, spin;
    for (i = this.corpses.length - 1; i >= 0; i--) {
        c = this.corpses[i];
        c.age += dt;
        k = c.age / c.life;
        if (k >= 1) {
            this.corpses.splice(i, 1);
            continue;
        }
        spot = this.project(c.x, c.y);
        var url = c.scurrier
            ? this.cycles.scurrier[11]
            : this.shotFrame(this.cycles["rat-death"], Math.min(c.age, 0.95), 0.95);
        var tall = spot.size * (c.boss ? 1.35 : 1) * (c.scurrier ? 0.9 : 1);
        this.sprite(g, url, spot.x, spot.y + k * 4, tall, {
            flat: c.scurrier ? 0.72 : 1,
            alpha: 1 - k,
            shadow: k < 0.55
        });
    }
};

WompHuntScene.prototype.drawDramas = function (g, dt) {
    var now = performance.now();
    var i, d, age, spot, tall;
    for (i = this.dramas.length - 1; i >= 0; i--) {
        d = this.dramas[i];
        age = (now - d.t0) / 1000;
        if (age > 2.3) {
            this.dramas.splice(i, 1);
            continue;
        }
        spot = this.project(d.x || 500, d.y || 300);
        tall = spot.size;
        var npc = this.closestNpc(d.npc, d.x, d.y) || { id: 2, name: d.npc, running: true };
        var farmer = this.bodyOf(npc.name) === "farmer";
        var beast = d.scurrier
            ? this.cycleFrame(this.cycles.scurrier, 2, 14)
            : this.shotFrame(this.cycles["rat-attack"], Math.min(age, 0.85), 0.85);
        if (age < 0.85) {
            if (farmer)
                this.sprite(g, this.shotFrame(this.cycles["farmer-hit"], age, 1.7), spot.x, spot.y, tall * 1.08);
            else
                this.drawPerson(g, npc, spot.x - tall * 0.04, spot.y, tall * 1.05, true);
            this.sprite(g, beast, spot.x + tall * 0.08, spot.y + tall * 0.1, tall * (d.scurrier ? 0.9 : 1.14));
        } else if (d.eaten) {
            var fade = age < 2 ? 1 : 1 - (age - 2) / 0.3;
            if (farmer)
                this.sprite(g, this.shotFrame(this.cycles["farmer-hit"], Math.min(age, 1.7), 1.7), spot.x, spot.y, tall * 1.15, { alpha: Math.max(0, fade) });
            else
                this.drawPerson(g, npc, spot.x, spot.y, tall * 1.05, false, { flat: 0.62, alpha: Math.max(0, fade) });
            this.sprite(g, beast, spot.x + tall * 0.08, spot.y + tall * 0.1, tall * (d.scurrier ? 0.9 : 1.05), { alpha: Math.max(0, fade) });
        } else {
            var away = (age - 0.85) * tall * 0.9;
            this.drawPerson(g, npc, spot.x, spot.y, tall * 1.05, true);
            this.sprite(g, d.scurrier ? beast : this.runFrame(this.ratRun, 2), spot.x, spot.y + away, tall * 0.9, { alpha: Math.max(0, 1 - (age - 0.85) / 0.9) });
        }
    }
};

WompHuntScene.prototype.drawBolts = function (g, w, h, dt) {
    var i, b, k, x, y;
    var left = { x: w * 0.08, y: h * 0.98 };
    var right = { x: w * 0.92, y: h * 0.98 };
    for (i = this.bolts.length - 1; i >= 0; i--) {
        b = this.bolts[i];
        b.age += dt;
        k = b.age / b.life;
        if (k >= 1) {
            this.bolts.splice(i, 1);
            continue;
        }
        x = b.x;
        y = b.y;
        g.lineCap = "round";
        g.strokeStyle = "rgba(255, 70, 48, 0.45)";
        g.lineWidth = 8;
        g.beginPath();
        g.moveTo(left.x, left.y);
        g.lineTo(x, y);
        g.moveTo(right.x, right.y);
        g.lineTo(x, y);
        g.stroke();
        g.strokeStyle = "rgba(255, 246, 230, 0.95)";
        g.lineWidth = 2;
        g.stroke();
        if (k < 0.35) {
            g.fillStyle = "rgba(255, 220, 180, " + (1 - k / 0.35) + ")";
            g.beginPath();
            g.arc(left.x, left.y, 10, 0, Math.PI * 2);
            g.arc(right.x, right.y, 10, 0, Math.PI * 2);
            g.fill();
        }
        g.fillStyle = "rgba(255, 244, 220, " + (1 - k) + ")";
        g.beginPath();
        g.arc(x, y, 8 + k * 16, 0, Math.PI * 2);
        g.fill();
    }
};

WompHuntScene.prototype.drawSparks = function (g, dt) {
    var i, s, k;
    for (i = this.sparks.length - 1; i >= 0; i--) {
        s = this.sparks[i];
        s.age += dt;
        if (s.age > s.life) {
            this.sparks.splice(i, 1);
            continue;
        }
        s.x += s.vx * dt;
        s.y += s.vy * dt;
        s.vy += 420 * dt;
        k = 1 - s.age / s.life;
        g.globalAlpha = k;
        g.fillStyle = s.hot ? "#ffe1b0" : "#ff4d32";
        g.fillRect(s.x, s.y, 3, 3);
    }
    g.globalAlpha = 1;
};

WompHuntScene.prototype.drawFloats = function (g, dt) {
    g.font = "bold 22px Georgia, serif";
    g.textAlign = "center";
    var i, f;
    for (i = this.floats.length - 1; i >= 0; i--) {
        f = this.floats[i];
        f.age += dt;
        if (f.age > f.life) {
            this.floats.splice(i, 1);
            continue;
        }
        g.globalAlpha = 1 - f.age / f.life;
        g.fillStyle = "#ffe7bf";
        g.fillText(f.text, f.x, f.y - f.age * 36);
    }
    g.globalAlpha = 1;
};

WompHuntScene.prototype.drawVignette = function (g, w, h) {
    var v = g.createRadialGradient(w * 0.5, h * 0.46, h * 0.2, w * 0.5, h * 0.5, h * 0.78);
    v.addColorStop(0, "rgba(0,0,0,0)");
    v.addColorStop(1, "rgba(0,0,0,0.42)");
    g.fillStyle = v;
    g.fillRect(0, 0, w, h);
    if (this.hurt > 0) {
        g.fillStyle = "rgba(120, 0, 0, " + (this.hurt * 0.28) + ")";
        g.fillRect(0, 0, w, h);
    }
};

WompHuntScene.prototype.projectWorld = function (point, w, h) {
    var v = point.clone().project(this.canyon.camera);
    return { x: (v.x * 0.5 + 0.5) * w, y: (-v.y * 0.5 + 0.5) * h };
};

WompHuntScene.prototype.drawChargeBeam = function (g, w, h) {
    var x = this.mouseX || w * 0.5;
    var y = this.mouseY || h * 0.45;
    var cool;
    if (this.heavyCue) {
        g.strokeStyle = "rgba(140, 255, 170, 0.9)";
        g.lineWidth = 2;
        g.beginPath();
        g.arc(x, y, 28, 0, Math.PI * 2);
        g.stroke();
    }
    if (!this.heavyReady()) {
        cool = Math.max(0, this.heavyReadyAt - this.clock) / 2;
        g.strokeStyle = "rgba(180, 220, 190, " + (0.25 + cool * 0.35) + ")";
        g.lineWidth = 2;
        g.beginPath();
        g.arc(x, y, 26, -Math.PI / 2, -Math.PI / 2 + (1 - cool) * Math.PI * 2);
        g.stroke();
    }
};

WompHuntScene.prototype.drawHeavyBeam = function (g, x0, y0, x1, y1, head, fade, sky) {
    var hx = x0 + (x1 - x0) * head;
    var hy = y0 + (y1 - y0) * head;
    var dx = hx - x0, dy = hy - y0;
    var len = Math.hypot(dx, dy) || 1;
    var nx = -dy / len, ny = dx / len;
    var nearW = 18, farW = sky ? 1.2 : 4;
    var tipFade = sky ? fade * 0.15 : fade;
    g.beginPath();
    g.moveTo(x0 + nx * nearW, y0 + ny * nearW);
    g.lineTo(hx + nx * farW, hy + ny * farW);
    g.lineTo(hx - nx * farW, hy - ny * farW);
    g.lineTo(x0 - nx * nearW, y0 - ny * nearW);
    g.closePath();
    g.fillStyle = "rgba(70, 255, 140, " + (0.55 * fade) + ")";
    g.fill();
    g.beginPath();
    g.moveTo(x0 + nx * 5, y0 + ny * 5);
    g.lineTo(hx + nx * Math.max(0.6, farW * 0.25), hy + ny * Math.max(0.6, farW * 0.25));
    g.lineTo(hx - nx * Math.max(0.6, farW * 0.25), hy - ny * Math.max(0.6, farW * 0.25));
    g.lineTo(x0 - nx * 5, y0 - ny * 5);
    g.closePath();
    g.fillStyle = "rgba(230, 255, 236, " + (0.9 * tipFade) + ")";
    g.fill();
};

WompHuntScene.prototype.drawCanyonBolts = function (g, w, h) {
    var shots = this.canyonShots || [];
    var s, shot, aim, travel, tail, head, origins, i, ox, oy, x0, y0, x1, y1, fade, width;
    if (!shots.length)
        return;
    origins = [
        { x: w * 0.38, y: h * 1.06 },
        { x: w * 0.62, y: h * 1.06 }
    ];
    g.lineCap = "round";
    for (s = 0; s < shots.length; s++) {
        shot = shots[s];
        aim = { x: shot.x, y: shot.y };
        // Keep the beam tip on the world hit while the ship is still moving.
        if (shot.heavy && shot.point)
            aim = this.projectWorld(shot.point, w, h);
        travel = Math.min(1, shot.age / shot.life);
        if (shot.heavy) {
            // One center cannon. The beam is wide at the gun and thins as it flies away.
            fade = travel < 0.78 ? 1 : Math.max(0, 1 - (travel - 0.78) / 0.22);
            head = Math.min(1, shot.age / (shot.travel || 0.18));
            this.drawHeavyBeam(g, w * 0.5, h * 1.04, aim.x, aim.y, head, fade, shot.kind === "sky");
            continue;
        }
        // Guns sit behind the camera. Each volley flies on its own clock.
        head = Math.max(0.1, travel);
        tail = Math.max(0, head - 0.28);
        for (i = 0; i < origins.length; i++) {
            ox = origins[i].x;
            oy = origins[i].y;
            x0 = ox + (aim.x - ox) * tail;
            y0 = oy + (aim.y - oy) * tail;
            x1 = ox + (aim.x - ox) * head;
            y1 = oy + (aim.y - oy) * head;
            g.strokeStyle = "rgba(255, 64, 42, 0.9)";
            g.lineWidth = 6;
            g.beginPath();
            g.moveTo(x0, y0);
            g.lineTo(x1, y1);
            g.stroke();
            g.strokeStyle = "rgba(255, 244, 220, 0.95)";
            g.lineWidth = 2;
            g.stroke();
        }
    }
};

WompHuntScene.prototype.folkFrame = function (person) {
    var cycle = this.cycles[person.kind === "farmer" ? "farmer-walk" : person.kind] || this.farmerRun;
    if (person.down || person.hitAt)
        cycle = person.kind === "farmer" ? this.cycles["farmer-hit"] : cycle;
    if (!cycle || !cycle.length)
        return null;
    var age = person.hitAt ? Math.min(1.6, this.canyon.clock - person.hitAt) : person.frame;
    var i = Math.floor(age * 8) % cycle.length;
    if (person.hitAt && person.kind === "farmer")
        i = Math.min(cycle.length - 1, Math.floor(age / 1.6 * cycle.length));
    return cycle[i];
};

WompHuntScene.prototype.drawCanyonFolk = function (g, w, h) {
    var folk = (this.canyon && this.canyon.folk) || [];
    var i, person, pos, v, tall, url;
    for (i = 0; i < folk.length; i++) {
        person = folk[i];
        pos = this.canyon.folkPos(person);
        v = new THREE.Vector3(pos.x, 0, pos.z).project(this.canyon.camera);
        if (v.z < -1 || v.z > 1)
            continue;
        tall = Math.max(42, Math.min(280, 1700 / Math.max(8, this.canyon.camera.position.distanceTo(new THREE.Vector3(pos.x, 1.2, pos.z)))));
        url = this.folkFrame(person);
        if (url)
            this.sprite(g, url, (v.x * 0.5 + 0.5) * w, (-v.y * 0.5 + 0.5) * h, tall, { alpha: person.down ? 0.85 : 1 });
    }
};

WompHuntScene.prototype.drawDestiny = function (g, w, h) {
    var d = this.canyon && this.canyon.destiny;
    var rat, v, dist, cardW, cardH, x, y, grow, flip, rec;
    if (!d || !d.rat || d.phase === "wait")
        return;
    rat = d.rat;
    v = rat.body.position.clone();
    v.y += 2.4;
    v.project(this.canyon.camera);
    if (v.z < -1 || v.z > 1)
        return;
    dist = this.canyon.camera.position.distanceTo(rat.body.position);
    cardH = Math.max(48, Math.min(260, 1800 / Math.max(10, dist)));
    cardW = cardH * 0.72;
    x = (v.x * 0.5 + 0.5) * w;
    y = (-v.y * 0.5 + 0.5) * h - cardH * 0.55;
    grow = d.phase === "grow" ? Math.min(1, (d.t - 0.45) / 1.0) : 1;
    cardW *= 0.35 + 0.65 * grow;
    cardH *= 0.35 + 0.65 * grow;
    flip = d.phase === "flip" ? Math.min(1, (d.t - 1.45) / 0.5) : (d.phase === "show" ? 1 : 0);
    g.save();
    g.translate(x, y);
    g.scale(Math.max(0.08, Math.abs(Math.cos(flip * Math.PI))), 1);
    if (flip < 0.5) {
        rec = this.images["img/womp-canyon/darkcardback.png"];
        if (!rec) {
            this.load("img/womp-canyon/darkcardback.png");
            rec = this.images["img/womp-canyon/darkcardback.png"];
        }
        if (rec && rec.ready)
            g.drawImage(rec.img, -cardW / 2, -cardH / 2, cardW, cardH);
        else {
            g.fillStyle = "#111";
            g.fillRect(-cardW / 2, -cardH / 2, cardW, cardH);
        }
    } else {
        rec = this.images[d.card.url];
        if (!rec) {
            this.load(d.card.url);
            rec = this.images[d.card.url];
        }
        if (rec && rec.ready)
            g.drawImage(rec.img, -cardW / 2, -cardH / 2, cardW, cardH);
        else {
            g.fillStyle = "#2a1210";
            g.fillRect(-cardW / 2, -cardH / 2, cardW, cardH);
        }
        g.fillStyle = "rgba(20, 8, 6, 0.72)";
        g.fillRect(-cardW / 2, cardH * 0.28, cardW, cardH * 0.22);
        g.fillStyle = "#ffe7bf";
        g.font = "bold " + Math.max(16, cardH * 0.22) + "px Georgia";
        g.textAlign = "center";
        g.fillText(String(d.card.destiny), 0, cardH * 0.40);
        if (d.phase === "show") {
            g.font = Math.max(10, cardH * 0.09) + "px Georgia";
            g.fillText("ferocity " + d.ferocity + " vs " + d.power, 0, cardH * 0.48);
        }
    }
    g.restore();
};

WompHuntScene.prototype.drawFarmDestiny = function (g, w, h) {
    var farms = this.farms;
    var d = farms && farms.destiny;
    var v, dist, cardW, cardH, x, y, flip, rec;
    if (!d || !d.rat)
        return;
    v = new THREE.Vector3(d.rat.x, 2.6, d.rat.z).project(farms.camera);
    if (v.z < -1 || v.z > 1)
        return;
    dist = farms.camera.position.distanceTo(new THREE.Vector3(d.rat.x, 1, d.rat.z));
    cardH = Math.max(56, Math.min(240, 1700 / Math.max(10, dist)));
    cardW = cardH * 0.72;
    x = (v.x * 0.5 + 0.5) * w;
    y = (-v.y * 0.5 + 0.5) * h - cardH * 0.55;
    flip = d.phase === "flip" ? Math.min(1, (d.t - 0.7) / 0.5) : (d.phase === "show" ? 1 : 0);
    g.save();
    g.translate(x, y);
    g.scale(Math.max(0.08, Math.abs(Math.cos(flip * Math.PI))), 1);
    if (flip < 0.5) {
        rec = this.images["img/womp-canyon/darkcardback.png"];
        if (!rec) {
            this.load("img/womp-canyon/darkcardback.png");
            rec = this.images["img/womp-canyon/darkcardback.png"];
        }
        if (rec && rec.ready)
            g.drawImage(rec.img, -cardW / 2, -cardH / 2, cardW, cardH);
    } else if (d.card) {
        rec = this.images[d.card.url];
        if (!rec) {
            this.load(d.card.url);
            rec = this.images[d.card.url];
        }
        if (rec && rec.ready)
            g.drawImage(rec.img, -cardW / 2, -cardH / 2, cardW, cardH);
        if (d.phase === "show") {
            g.fillStyle = "#ffe7bf";
            g.font = "bold 16px Georgia";
            g.textAlign = "center";
            g.fillText("ferocity " + d.ferocity + " vs " + d.power, 0, cardH * 0.62);
        }
    }
    g.restore();
};

WompHuntScene.prototype.drawFarmHud = function (g, w, h) {
    var farms = this.farms;
    if (!farms)
        return;
    g.fillStyle = "#7CFF6B";
    g.font = "bold 42px Georgia";
    g.textAlign = "left";
    g.fillText(String((this.canyon ? this.canyon.hits : 0) + farms.hits), 22, 52);
    g.font = "14px Georgia";
    g.fillText("WOMP RATS", 22, 72);
    g.fillStyle = "#f6ead4";
    var left = Math.max(0, (farms.lives || 4) - farms.lost);
    g.fillText("Farmers left to lose " + left + "   Rats left " + farms.ratsLeft() + "   Strikes " + farms.strikes + "/3", 22, 94);
    var i, x;
    for (i = 0; i < (farms.lives || 4); i++) {
        x = 22 + i * 28;
        g.fillStyle = i < left ? "#7CFF6B" : "#5a4030";
        g.fillRect(x, 104, 22, 10);
    }
};

WompHuntScene.prototype.canyonHandoffSoon = function () {
    var hunt = window.wompHunt;
    return !!(hunt && hunt.ratsOut && hunt.fightClock >= 37);
};

WompHuntScene.prototype.drawCanyonMap = function (g, w) {
    var cx = w - 78, cy = 86, r = 56;
    var hunt = window.wompHunt;
    var left = hunt ? Math.max(0, 45 - (hunt.fightClock || 0)) : 0;
    g.fillStyle = "rgba(12, 8, 5, 0.62)";
    g.beginPath();
    g.arc(cx, cy, r, 0, Math.PI * 2);
    g.fill();
    g.strokeStyle = "#e6c27a";
    g.stroke();
    g.strokeStyle = "#c4894a";
    g.beginPath();
    g.moveTo(cx, cy + 28);
    g.quadraticCurveTo(cx - 10, cy, cx + 8, cy - 18);
    g.stroke();
    g.fillStyle = "#7CFF6B";
    g.fillRect(cx - 3, cy + 24, 6, 6);
    g.fillStyle = "#e6c27a";
    g.font = "11px Georgia";
    g.textAlign = "center";
    g.fillText(this.mode === "handoff" ? "Farms" : Math.ceil(left) + "s", cx, cy - 34);
};

WompHuntScene.prototype.drawCanyonScore = function (g, w, h) {
    var hits = this.canyon ? this.canyon.hits : 0;
    g.fillStyle = "#7CFF6B";
    g.font = "bold 42px Georgia";
    g.textAlign = "left";
    g.fillText(String(hits), 22, 52);
    g.font = "14px Georgia";
    g.fillText("WOMP RATS", 22, 72);
};

WompHuntScene.prototype.drawReticle = function (g, w, h) {
    var x = this.mouseX || w * 0.5;
    var y = this.mouseY || h * 0.45;
    var locked = this.nearPest(x, y);
    var r = locked ? 14 : 18;
    if (this.gunMode === "heavy" || this.heavyCue)
        r += 4;
    g.strokeStyle = this.heavyCue ? "#d8ffe4" : (this.gunMode === "heavy" ? "#9dffb0" : (locked ? "#f4fff0" : "#7CFF6B"));
    g.lineWidth = this.heavyCue ? 3 : 2;
    g.beginPath();
    g.arc(x, y, r, 0, Math.PI * 2);
    g.stroke();
    g.beginPath();
    g.arc(x, y, 3, 0, Math.PI * 2);
    g.stroke();
    if (this.flash > 0) {
        g.strokeStyle = this.heavyFlash > 0 ? "rgba(180, 255, 200, " + this.flash + ")" : "rgba(255, 244, 220, " + this.flash + ")";
        g.beginPath();
        g.arc(x, y, r + (1 - this.flash) * 16, 0, Math.PI * 2);
        g.stroke();
    }
    if (!(this.canyon && this.canyon.ok))
        this.drawRadar(g, w);
};

WompHuntScene.prototype.nearPest = function (x, y) {
    var pests = (this.view && this.view.pests) || [];
    var i, e, spot;
    for (i = 0; i < pests.length; i++) {
        e = pests[i];
        if (!e.alive)
            continue;
        spot = this.project(e.x, e.y);
        if (Math.hypot(spot.x - x, spot.y - y) < 42)
            return true;
    }
    return false;
};

WompHuntScene.prototype.drawRadar = function (g, w) {
    var cx = w - 70, cy = 78, r = 48;
    g.fillStyle = "rgba(8, 6, 4, 0.55)";
    g.beginPath();
    g.arc(cx, cy, r, 0, Math.PI * 2);
    g.fill();
    g.strokeStyle = "#d24532";
    g.lineWidth = 2;
    g.stroke();
    var view = this.view;
    if (!view)
        return;
    var i, e, px, py;
    var npcs = view.npcs || [];
    var pests = view.pests || [];
    for (i = 0; i < npcs.length; i++) {
        e = npcs[i];
        if (!e.alive)
            continue;
        px = cx + (e.x - 500) / 500 * (r - 8);
        py = cy + (e.y - 280) / 280 * (r - 8);
        g.fillStyle = "#7ec8ff";
        g.fillRect(px - 2, py - 2, 4, 4);
    }
    for (i = 0; i < pests.length; i++) {
        e = pests[i];
        if (!e.alive)
            continue;
        px = cx + (e.x - 500) / 500 * (r - 8);
        py = cy + (e.y - 280) / 280 * (r - 8);
        g.fillStyle = e.scurrier ? "#b6f27a" : (e.boss ? "#ffd15a" : "#ff5a3c");
        g.beginPath();
        g.arc(px, py, e.boss ? 4 : 2.5, 0, Math.PI * 2);
        g.fill();
    }
};
