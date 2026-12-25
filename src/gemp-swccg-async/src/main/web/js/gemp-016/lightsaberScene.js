// The duel itself, on one canvas: the site's art with its smoke and embers, both duelists, and between them the two
// blades whose crossing is pushed toward whoever is behind. It knows nothing about the rules: lightsaberTable.js tells
// it who leads and by how much, who attacks, who is hit and which site the round is fought at. Seat 0 stands at the
// left and faces right, seat 1 at the right and faces left.
var LightsaberScene = (function () {
    var TAU = Math.PI * 2;
    // The cut-outs, in the pixels of their files (all 800 high): how tall one stands against the others, where the head is
    // across, where the hilt is and where its blade points. "own" is the blade in the picture itself, from-to and how
    // wide: it is taken out, so that the only blade is the one that is lit, swung and crossed here. "top": his blade is
    // before his face and stays, but fades out at the top of the picture. "whole": has feet.
    var CUTOUT = {
        luke: { tall: 0.98, head: 0.42, hilt: [497, 128], tip: [446, 0], own: [499, 134, 451, -40, 88] },
        ben: { tall: 0.95, head: 0.46, hilt: [545, 316], tip: [601, 0], top: 150 },
        quigon: { tall: 1.14, head: 0.33, hilt: [556, 428], tip: [743, 0], own: [553, 452, 738, -40, 100] },
        mace: { tall: 0.78, head: 0.6, hilt: [900, 760], tip: [960, 420], bare: true },
        vader: { tall: 0.9, head: 0.6, hilt: [236, 640], tip: [120, 230], own: [500, 766, -40, 730, 120], bare: true },
        maul: { tall: 0.98, head: 0.4, hilt: [348, 450], tip: [0, 450], own: [352, 444, -40, 444, 82] },
        emperor: { tall: 1.04, head: 0.5, hilt: [580, 725], tip: [640, 400], turn: true },
        yoda: { tall: 0.74, head: 0.48, hilt: [850, 480], tip: [930, 240], bare: true },
        sidious: { tall: 1.14, head: 0.5, hilt: [60, 680], tip: [10, 400], bare: true },
        mara: { tall: 1.3, head: 0.42, hilt: [119, 350], tip: [37, 22], own: [120, 364, 28, -14, 62], whole: true }
    };

    function canvas(w, h) {
        var c = document.createElement("canvas");
        c.width = Math.max(1, Math.round(w));
        c.height = Math.max(1, Math.round(h));
        return c;
    }
    function ease(now, to, rate, dt) { return now + (to - now) * (1 - Math.exp(-rate * dt)); }
    function rand(a, b) { return a + Math.random() * (b - a); }
    function mix(a, b, t) { return a + (b - a) * t; }
    function rgb(hex) { return [1, 3, 5].map(function (i) { return parseInt(hex.substr(i, 2), 16) || 0; }); }
    function rgba(c, a) { return "rgba(" + c[0] + "," + c[1] + "," + c[2] + "," + a + ")"; }

    function LightsaberScene(node, opts) {
        this.node = node;
        this.g = node.getContext("2d", { alpha: false });
        this.reduced = !!(opts && opts.reduced);
        this.onFrame = opts && opts.onFrame;    // told where the blades cross
        this.onStrain = opts && opts.onStrain;  // told how many blades are lit and how hard they press
        this.view = { x: 0.5, y: 0.36, blade: 0.5, body: 0.66, feet: 0.74, side: 0.19 };
        this.sites = [];
        this.site = 0;
        this.from = null;
        this.wipe = 1;
        this.wipeColour = [255, 255, 255];
        this.duelists = [];
        this.bits = [];
        this.air = "dust";
        this.pushSpeed = 0;
        this.heat = 0;          // how far the bidding of an exchange has gone, 0 to 1
        this.push = 0;          // where the crossing is, -1 to 1, and where it is going
        this.pushTo = 0;
        this.lock = 0;          // 0: both blades held in guard, 1: crossed
        this.lockTo = 0;
        this.shake = 0;
        this.flash = 0;
        this.zoom = 1;
        this.zoomTo = 1;
        this.zoomAt = 0.5;
        this.slow = 1;
        this.slowFor = 0;
        this.quality = 1;
        this.cost = 16;
        this.t = 0;
        this.puffs = {};
        this.resize();
        this.tick = this.tick.bind(this);
    }
    var P = LightsaberScene.prototype;

    // Soft round lights and puffs in one tint. Drawing pictures is far cheaper than drawing gradients.
    P.puff = function (c) {
        var key = c.join(), made = this.puffs[key];
        if (made) return made;
        made = this.puffs[key] = canvas(128, 128);
        var g = made.getContext("2d"), r = g.createRadialGradient(64, 64, 0, 64, 64, 64);
        r.addColorStop(0, rgba(c, 0.6));
        r.addColorStop(0.35, rgba(c, 0.28));
        r.addColorStop(0.7, rgba(c, 0.07));
        r.addColorStop(1, rgba(c, 0));
        g.fillStyle = r;
        g.fillRect(0, 0, 128, 128);
        return made;
    };
    P.glow = function (c, x, y, r, a) {
        if (a <= 0) return;
        this.g.globalAlpha = Math.min(1, a);
        this.g.drawImage(this.puff(c), x - r, y - r, r * 2, r * 2);
        this.g.globalAlpha = 1;
    };

    P.resize = function () {
        this.w = this.node.clientWidth || window.innerWidth;
        this.h = this.node.clientHeight || window.innerHeight;
        this.ratio = Math.min(window.devicePixelRatio || 1, 1.5) * this.quality;
        this.node.width = Math.round(this.w * this.ratio);
        this.node.height = Math.round(this.h * this.ratio);
    };
    /** Where things stand, as shares of the window: the page leaves the rest to its panels. */
    P.setView = function (view) { this.view = view; };

    P.setSites = function (sites) {
        this.sites = sites.map(function (s) { return { url: s.url, air: s.air, img: null, ready: false }; });
        this.load(0);
    };
    P.load = function (i) {
        var site = this.sites[i % Math.max(1, this.sites.length)];
        if (!site || site.img) return;
        site.img = new Image();
        site.img.onload = function () {
            site.ready = true;
            try { // the colour of its light, for the smoke
                var one = canvas(1, 1).getContext("2d");
                one.drawImage(site.img, 0, 0, 1, 1);
                var c = one.getImageData(0, 0, 1, 1).data, top = Math.max(c[0], c[1], c[2], 1);
                site.dark = 0.34 + 0.4 * Math.max(0, Math.min(1, ((c[0] + c[1] + c[2]) / 765 - 0.2) / 0.4)); // bright sites are dimmed more
                site.tint = [0, 1, 2].map(function (k) { return Math.round(mix(c[k] * 200 / top, 190, 0.35)); });
            } catch (e) { }
        };
        site.img.src = site.url;
    };
    /** Goes to a site, cut open by a blade of the given colour. Returns whether the site changes. */
    P.setSite = function (i, now, colour) {
        if (!this.sites.length) return false;
        i = i % this.sites.length;
        this.load(i);
        this.load(i + 1);
        if (i === this.site && this.arrived) return false;
        if (this.arrived && !now) {
            this.from = this.site;
            this.wipe = 0;
            this.wipeColour = colour ? rgb(colour) : [240, 240, 255];
        }
        this.arrived = true;
        this.site = i;
        this.air = this.sites[i].air || "dust";
        return true;
    };

    /**
     * duelists: [{id, sprite, portrait, mirror, blade (colour) or null, power: "lightning"|"force" for one without a
     * lightsaber, double: a blade at both ends}]
     */
    P.setDuelists = function (list) {
        var that = this;
        this.duelists = list.map(function (d, i) {
            var turn = !!(CUTOUT[d.id] || {}).turn;
            var p = { i: i, s: i ? 1 : -1, framed: !d.sprite, mirror: !!d.mirror !== turn, power: d.power, double: d.double, lit: 0, litTo: 0,
                colour: rgb(d.blade || d.tint || "#cfd8e6"), saber: !!d.blade, cut: CUTOUT[d.id] || { tall: 1, head: 0.5 },
                dx: 0, vx: 0, tilt: 0, daze: 0, fall: 0, fallTo: 0, swing: null, trail: [], breath: Math.random() * 6, img: new Image() };
            p.img.onload = function () { try { that.prepare(p); p.ready = true; } catch (e) { if (window.console) console.warn(e); } };
            p.img.onerror = function () {
                if (p.framed || !d.portrait) return;
                p.framed = true;
                p.mirror = false;
                p.img.src = d.portrait;
            };
            p.img.src = d.sprite || d.portrait || "";
            return p;
        });
    };
    // The cut-out without its own blade and fading out at the bottom, and its shape in the light of each blade
    P.prepare = function (p) {
        if (p.framed) return;
        var cut = p.cut, w = p.img.width, h = p.img.height, k = Math.min(1, 700 / h), g;
        var pic = p.pic = canvas(w * k, h * k);
        g = pic.getContext("2d");
        g.scale(k, k);
        g.drawImage(p.img, 0, 0);
        g.globalCompositeOperation = "destination-out";
        if (cut.own && p.saber) {
            g.lineCap = "butt";
            [1, 1.12, 1.24, 1.36].forEach(function (wide, k) { // soft edges
                g.globalAlpha = [1, 0.75, 0.5, 0.25][k];
                g.lineWidth = cut.own[4] * wide;
                g.beginPath();
                g.moveTo(cut.own[0], cut.own[1]);
                g.lineTo(cut.own[2], cut.own[3]);
                g.stroke();
            });
            g.globalAlpha = 1;
        }
        if (cut.top) {
            var up = g.createLinearGradient(0, 0, 0, cut.top);
            up.addColorStop(0, "rgba(0,0,0,1)");
            up.addColorStop(1, "rgba(0,0,0,0)");
            g.fillStyle = up;
            g.fillRect(cut.hilt[0] - 20, 0, 180, cut.top);
        }
        if (!cut.whole) {
            var fade = g.createLinearGradient(0, h * 0.78, 0, h);
            fade.addColorStop(0, "rgba(0,0,0,0)");
            fade.addColorStop(1, "rgba(0,0,0,1)");
            g.fillStyle = fade;
            g.fillRect(0, h * 0.78, w, h * 0.22);
        }
        p.lights = this.duelists.map(function (from) {
            var c = canvas(w * 0.4, h * 0.4), l = c.getContext("2d"), inner = (p.i === 0) !== !!p.mirror ? c.width : 0;
            l.drawImage(pic, 0, 0, c.width, c.height);
            l.globalCompositeOperation = "source-in";
            var ramp = l.createLinearGradient(inner, 0, c.width - inner, 0), tint = from.colour;
            ramp.addColorStop(0, rgba(tint, 0.8));
            ramp.addColorStop(0.45, rgba(tint, 0.22));
            ramp.addColorStop(1, rgba(tint, 0.04));
            l.fillStyle = ramp;
            l.fillRect(0, 0, c.width, c.height);
            return c;
        });
    };

    // ---- what the page tells the scene
    P.ignite = function (on, now) { this.duelists.forEach(function (p) { p.litTo = on ? 1 : 0; if (now) p.lit = p.litTo; }); };
    /** A lightsaber lost in the middle of a duel: it spins across at the other one, and its owner goes on without. */
    P.disarm = function (i, power, thrown) {
        var p = this.duelists[i];
        if (!p || !p.saber) return;
        p.saber = false;
        p.power = power;
        if (thrown && !this.reduced) this.flying = { s: p.s, colour: p.colour, t: 0 };
    };
    /** Crosses the blades, or takes them apart. */
    P.cross = function (on) { this.lockTo = on ? 1 : 0; };
    P.setPush = function (push, now) { this.pushTo = push; if (now) { this.push = push; this.pushSpeed = 0; } };
    P.impulse = function (i, v) { var p = this.duelists[i]; if (p) p.vx += v * (this.reduced ? 0.25 : 1); };
    /** Seat i attacks: a lunge and a swing. */
    P.attack = function (i) {
        var p = this.duelists[i];
        if (!p) return;
        this.impulse(i, 900);
        this.impulse(1 - i, -260);
        p.swing = { t: 0, long: 0.42, wide: 1.5 };
        this.zoomTo = 1.05;
        this.zoomAt = 0.5;
    };
    /** Blades meet hard: a new number, a card that bites. */
    P.clang = function (power) {
        this.flash = Math.max(this.flash, 0.35 + 0.3 * power);
        if (!this.reduced) this.shake = Math.max(this.shake, 0.35 * power);
        this.sparks(this.cx || this.w / 2, this.cy || this.h / 2, Math.round(16 + 26 * power), 420);
    };
    /** The one at i is hit. */
    P.hit = function (i, final) {
        var p = this.duelists[i], q = this.duelists[1 - i];
        if (!p || !q) return;
        q.swing = { t: 0, long: 0.36, wide: 2.3 };
        this.impulse(1 - i, 1500);
        this.impulse(i, -1700);
        p.daze = final ? 3 : 1.5;
        if (final) p.fallTo = 1;
        this.cut = { i: i, t: 0, colour: q.colour, long: final ? 1.1 : 0.7 };
        this.flash = 1;
        this.lockTo = 0;
        this.zoomTo = final ? 1.16 : 1.09;
        this.zoomAt = i ? 0.72 : 0.28;
        if (!this.reduced) { this.shake = final ? 1.4 : 1; this.slow = final ? 0.14 : 0.2; this.slowFor = final ? 0.95 : 0.5; }
        this.sparks(this.bodyX(p), this.h * (this.view.feet - this.view.body * 0.55), final ? 90 : 55, 720);
        if (final) p.litTo = 0;
    };
    P.miss = function (i) {
        var p = this.duelists[i];
        if (!p) return;
        p.swing = { t: 0, long: 0.5, wide: 2.9 };
        this.impulse(i, 1300);
        this.impulse(1 - i, -900);
        this.lockTo = 0;
    };
    /** Seat i presses: Force runs from (x, y) into the blade, which swells and pushes; the lock shudders. */
    P.charge = function (i, x, y, force) {
        var p = this.duelists[i];
        if (!p) return;
        p.charge = 1.25;
        this.impulse(i, 520);
        this.zoomTo = 1.1;
        this.zoomAt = 0.5;
        if (this.reduced) return;
        this.shake = Math.max(this.shake, 0.4 + 0.12 * force);
        for (var k = 0; k < 26 + 10 * force; k++)
            this.bits.push({ kind: "flow", i: i, x0: x + rand(-26, 26), y0: y + rand(-8, 8), x: x, y: y, vx: 0, vy: 0, bend: rand(-1, 1), wait: rand(0, 0.3), life: rand(0.45, 0.72), age: 0, size: rand(1.6, 3.4) });
    };
    P.setHeat = function (h) { this.heat = h; };
    /** Seat i answers a miss: the other one is still leaning in when the blade comes back. */
    P.riposte = function (i) {
        var p = this.duelists[i], q = this.duelists[1 - i];
        if (!p || !q) return;
        q.dx = this.w * 0.09;
        q.vx = 0;
        q.daze = Math.max(q.daze, 0.6);
        p.swing = { t: 0, long: 0.44, wide: 2.4 };
        this.impulse(i, 1500);
        this.zoomTo = 1.08;
        this.zoomAt = i ? 0.4 : 0.6;
        if (!this.reduced) { this.slow = 0.35; this.slowFor = 0.28; }
    };
    P.partBoth = function () {
        this.clang(1);
        this.impulse(0, -900);
        this.impulse(1, -900);
        this.lockTo = 0;
    };
    P.rest = function () { this.zoomTo = 1; };
    /** The duel is over: the loser stays down, without a blade. */
    P.fell = function (i) { var p = this.duelists[i]; if (p) { p.fallTo = 1; p.litTo = 0; } };

    P.sparks = function (x, y, n, force) {
        for (var i = 0; i < n && !this.reduced; i++) {
            var a = rand(0, TAU), v = rand(0.15, 1) * force;
            this.bits.push({ kind: "spark", x: x, y: y, vx: Math.cos(a) * v, vy: Math.sin(a) * v - force * 0.25, life: rand(0.25, 0.8), age: 0, size: rand(1, 2.6) });
        }
    };

    P.start = function () {
        if (this.running) return;
        this.running = true;
        this.last = null;
        requestAnimationFrame(this.tick);
    };
    P.stop = function () { this.running = false; };
    P.tick = function (now) {
        if (!this.running) return;
        requestAnimationFrame(this.tick);
        var gone = this.last == null ? 16 : now - this.last;
        this.last = now;
        // A slow computer gets a coarser picture rather than a jerky one
        this.cost = this.cost * 0.95 + Math.min(100, gone) * 0.05;
        this.frames = (this.frames || 0) + 1;
        if (this.frames > 90 && this.cost > 27 && this.quality > 0.5 && !this.fixedQuality) {
            this.quality = Math.max(0.5, this.quality - 0.2);
            this.frames = 0;
            this.resize();
        }
        this.step(Math.min(0.05, gone / 1000));
        this.draw();
    };

    P.bodyX = function (p) { var v = this.view; return this.w * (p.i ? 1 - v.side : v.side) - p.s * p.dx; };

    P.step = function (real) {
        var that = this;
        if (this.slowFor > 0) { this.slowFor -= real; if (this.slowFor <= 0) { this.slow = 1; } }
        var dt = real * this.slow;
        this.t += dt;
        // the crossing gives like a spring, so a hard answer swings it past its place and back
        this.pushSpeed += ((this.pushTo - this.push) * 130 - this.pushSpeed * (this.reduced ? 24 : 11)) * dt;
        this.push = Math.max(-1.15, Math.min(1.15, this.push + this.pushSpeed * dt));
        this.heatNow = ease(this.heatNow || 0, this.heat * this.lock, 3, dt);
        this.lock = ease(this.lock, this.lockTo, this.lockTo ? 9 : 6, dt);
        this.zoom = ease(this.zoom, this.reduced ? 1 : this.zoomTo, 5, real);
        this.shake = Math.max(0, this.shake - real * 2.4);
        this.flash = Math.max(0, this.flash - real * 2.6);
        if (this.wipe < 1) this.wipe = Math.min(1, this.wipe + real / (this.reduced ? 0.3 : 0.95));
        if (this.cut) { this.cut.t += real; if (this.cut.t > this.cut.long) this.cut = null; }
        if (this.flying) { this.flying.t += dt; if (this.flying.t > 1.1) this.flying = null; }

        var lit = 0;
        this.duelists.forEach(function (p) {
            p.vx += (-p.dx * 95 - p.vx * 11) * dt;
            p.dx = Math.max(-that.w * 0.14, Math.min(that.w * 0.16, p.dx + p.vx * dt));
            p.daze = Math.max(0, p.daze - real);
            p.charge = Math.max(0, (p.charge || 0) - real * 0.75);
            p.fall = ease(p.fall, p.fallTo, 2.2, dt);
            p.lit = Math.abs(p.litTo - p.lit) < 0.01 ? p.litTo : p.lit + (p.litTo > p.lit ? 1 : -1) * Math.min(Math.abs(p.litTo - p.lit), dt * 3.6);
            if (p.swing) { p.swing.t += dt / p.swing.long; if (p.swing.t >= 1) p.swing = null; }
            if (p.lit > 0.5) lit++;
        });
        var tension = this.lock * Math.min(1, 0.35 + 0.45 * Math.abs(this.push) + 0.4 * (this.heatNow || 0));
        if (this.onStrain && (lit !== this.saidLit || Math.abs(tension - (this.saidTension || 0)) > 0.04)) {
            this.saidLit = lit;
            this.saidTension = tension;
            this.onStrain(lit, tension);
        }
        if (!this.reduced && dt > 0) {
            var per = dt * 60;
            if (this.lock > 0.75 && lit && this.cx && Math.random() < (0.35 + tension * 0.5 + (this.heatNow || 0)) * per) this.sparks(this.cx, this.cy, 2 + Math.round(4 * (this.heatNow || 0)), 300 + 260 * (this.heatNow || 0));
            this.breathe(per);
        }
        this.bits = this.bits.filter(function (b) {
            b.age += dt;
            if (b.kind === "flow") { // from the Force to the hand, faster and faster
                var to = that.duelists[b.i] && that.duelists[b.i].at, k = Math.max(0, (b.age - b.wait) / (b.life - b.wait));
                if (!to) return false;
                b.px = b.x; b.py = b.y;
                k = k * k;
                b.x = mix(b.x0, to.x, k) + Math.sin(k * Math.PI) * b.bend * that.w * 0.05;
                b.y = mix(b.y0, to.y, k);
                return b.age < b.life;
            }
            b.x += b.vx * dt;
            b.y += b.vy * dt;
            if (b.kind === "spark") b.vy += 1100 * dt;
            else if (b.kind === "ember") b.vx += Math.sin(that.t * 2 + b.x * 0.02) * 30 * dt;
            return b.age < b.life;
        }).slice(-240);
    };

    // Smoke, mist, snow or embers of the site
    P.breathe = function (per) {
        var w = this.w, h = this.h, air = this.air;
        if (air === "steam" && Math.random() < 0.1 * per) this.bits.push({ kind: "puff", x: rand(0, w), y: h * rand(0.75, 1.02), vx: rand(-14, 14), vy: rand(-75, -35), life: rand(4, 7), age: 0, size: rand(0.1, 0.24) * h, a: 0.22 });
        else if ((air === "mist" || air === "dust") && Math.random() < 0.05 * per) this.bits.push({ kind: "puff", x: rand(-0.2, 0.9) * w, y: h * rand(air === "mist" ? 0.45 : 0.6, 0.95), vx: rand(16, 46), vy: rand(-4, 4), life: rand(6, 9), age: 0, size: rand(0.18, 0.34) * h, a: air === "mist" ? 0.2 : 0.13 });
        else if (air === "snow" && Math.random() < 0.6 * per) this.bits.push({ kind: "flake", x: rand(-0.1, 1) * w, y: -10, vx: rand(20, 70), vy: rand(60, 140), life: rand(4, 8), age: 0, size: rand(1, 3) });
        if ((air === "embers" || air === "steam") && Math.random() < 0.12 * per) this.bits.push({ kind: "ember", x: rand(0, w), y: h * rand(0.6, 1), vx: rand(-20, 20), vy: rand(-70, -25), life: rand(2.5, 5), age: 0, size: rand(1, 2.4) });
    };

    // ---- drawing
    P.drawSite = function (i) {
        var g = this.g, site = this.sites[i];
        if (!site || !site.ready) { g.fillStyle = "#10131a"; g.fillRect(-this.w * 0.2, -this.h * 0.2, this.w * 1.4, this.h * 1.4); return; }
        var img = site.img, grow = 1.1, k = Math.max(this.w / img.width, this.h / img.height) * grow, w = img.width * k, h = img.height * k;
        var roomX = w - this.w, roomY = h - this.h, slow = this.reduced ? 0 : this.t;
        var x = -roomX * (0.5 + 0.18 * Math.sin(slow * 0.05) + 0.1 * this.push), y = -roomY * (0.42 + 0.1 * Math.cos(slow * 0.041));
        g.drawImage(img, x, y, w, h);
    };

    P.drawBody = function (p) {
        if (!p.ready) return;
        var g = this.g, v = this.view, img = p.img, x = this.bodyX(p), feet = this.h * v.feet, tall = this.h * v.body, wide;
        var sway = this.reduced ? 0 : Math.sin(this.t * 1.5 + p.breath), lean = p.dx / this.w * 0.9;
        g.save();
        g.translate(x, feet);
        p.reel = ease(p.reel || 0, p.daze > 0.4 ? 1 : 0, 9, 0.016 * Math.max(0.4, this.slow)); // knocked back
        g.rotate(-p.s * lean + p.s * (p.fall * 0.34 + (this.reduced ? 0 : p.reel * 0.13)));
        if (p.daze > 0 && !this.reduced) g.translate(Math.sin(this.t * 38) * 5 * Math.min(1, p.daze), 0);
        g.translate(0, p.fall * tall * 0.16);
        g.scale(1, 1 + sway * 0.006);
        if (p.framed) {
            // A picture without a cut-out: a slab of it, leaning into the fight, its inner edge lit by the blade
            tall *= 0.92;
            wide = Math.min(tall * 0.72, this.w * 0.33);
            var slant = wide * 0.2 * -p.s, k = Math.max((wide + Math.abs(slant)) * 1.04 / img.width, tall * 1.02 / img.height), iw = img.width * k, ih = img.height * k;
            g.beginPath();
            g.moveTo(-wide / 2 + slant / 2, -tall);
            g.lineTo(wide / 2 + slant / 2, -tall);
            g.lineTo(wide / 2 - slant / 2, 0);
            g.lineTo(-wide / 2 - slant / 2, 0);
            g.closePath();
            g.save();
            g.clip();
            g.globalAlpha = 1 - p.fall * 0.45;
            g.fillStyle = "#0c0e13";
            g.fillRect(-wide, -tall, wide * 2, tall);
            g.drawImage(img, -iw / 2, -tall + (tall - ih) * 0.3, iw, ih);
            g.globalAlpha = 1;
            g.restore();
            g.globalCompositeOperation = "lighter";
            var e = -p.s * wide / 2, light = 0.55 + 0.45 * p.lit;
            [[10, 0.12], [4, 0.4], [1.5, 0.95]].forEach(function (l) {
                g.strokeStyle = rgba(p.colour, l[1] * light);
                g.lineWidth = l[0];
                g.beginPath();
                g.moveTo(e + slant / 2, -tall);
                g.lineTo(e - slant / 2, 0);
                g.stroke();
            });
            g.globalCompositeOperation = "source-over";
        } else {
            tall *= p.cut.tall;
            wide = tall * img.width / img.height;
            var left = -wide * (p.mirror ? 1 - p.cut.head : p.cut.head), light;
            if (p.mirror) { g.scale(-1, 1); left = -wide * p.cut.head; }
            g.globalAlpha = 1 - p.fall * 0.35;
            g.drawImage(p.pic, left, -tall, wide, tall);
            g.globalCompositeOperation = "lighter";
            for (var n = 0; n < p.lights.length; n++) {
                var from = this.duelists[n], flick = this.reduced ? 1 : 0.9 + 0.1 * Math.sin(this.t * 41 + n);
                light = from.lit * flick * (n === p.i ? (p.saber ? 0.42 : 0.62) : 0.12 + 0.36 * this.lock) + (n !== p.i ? this.flash * 0.35 : 0);
                g.globalAlpha = Math.max(0, Math.min(1, light));
                g.drawImage(p.lights[n], left, -tall, wide, tall);
            }
            g.globalAlpha = 1;
            g.globalCompositeOperation = "source-over";
        }
        g.restore();
    };

    /** Where the blade of a duelist starts and which way it points (from straight up, toward the middle). */
    P.hold = function (p, contact, long) {
        var sway = this.reduced ? 0 : Math.sin(this.t * 1.5 + p.breath) * 0.03;
        var guard = { x: this.w * this.view.x + p.s * long * 0.62 - p.s * p.dx * 0.8, y: contact.y + long * 0.4, a: 0.2 + sway, held: false };
        if (!p.framed && p.ready && p.cut.hilt) { // in the hand of the cut-out, pointing where its own blade pointed
            var tall = this.h * this.view.body * p.cut.tall, k0 = tall / p.img.height, m = p.mirror ? -1 : 1, lean = -p.s * p.dx / this.w * 0.9;
            var hx = m * (p.cut.hilt[0] - p.cut.head * p.img.width) * k0, hy = (p.cut.hilt[1] - p.img.height) * k0;
            guard.x = this.bodyX(p) + hx * Math.cos(lean) - hy * Math.sin(lean);
            guard.y = this.h * this.view.feet + hx * Math.sin(lean) + hy * Math.cos(lean);
            guard.a = Math.atan2(-p.s * m * (p.cut.tip[0] - p.cut.hilt[0]), p.cut.hilt[1] - p.cut.tip[1]) - p.s * lean;
            guard.held = !p.cut.bare;
        }
        // Leading, a blade leans over the other one
        var a = 0.8 + (p.s < 0 ? this.push : -this.push) * 0.17 + (this.reduced ? 0 : Math.sin(this.t * 33 + p.i * 2) * 0.006 * this.lock);
        var reach = 0.56, crossed = { x: contact.x + p.s * Math.sin(a) * long * reach, y: contact.y + Math.cos(a) * long * reach, a: a };
        var k = this.lock, out = { x: mix(guard.x, crossed.x, k), y: mix(guard.y, crossed.y, k), a: mix(guard.a, crossed.a, k), hilt: guard.held ? Math.min(1, k * 3) : 1, long: mix(guard.held ? 0.8 : 1, 1, k) };
        if (p.swing) { // back, then through
            var t = p.swing.t, turn = t < 0.3 ? -0.75 * Math.sin(t / 0.3 * Math.PI / 2) : -0.75 + (0.75 + p.swing.wide) * (1 - Math.pow(1 - (t - 0.3) / 0.7, 3));
            var settle = t > 0.75 ? (t - 0.75) / 0.25 : 0;
            out.a += turn * (1 - settle);
            out.x -= p.s * long * 0.16 * Math.sin(t * Math.PI);
        }
        if (p.fall) { out.a = mix(out.a, -1.5, p.fall); out.y += p.fall * long * 0.35; }
        return out;
    };

    P.line = function (x0, y0, x1, y1, width, style) {
        var g = this.g;
        g.strokeStyle = style;
        g.lineWidth = width;
        g.beginPath();
        g.moveTo(x0, y0);
        g.lineTo(x1, y1);
        g.stroke();
    };
    // A blade's light from its middle outward, as a round picture: its middle line is stretched along the blade, its two
    // halves are the ends
    P.beam = function (c) {
        var key = "beam" + c.join(), made = this.puffs[key];
        if (made) return made;
        made = this.puffs[key] = canvas(128, 128);
        var g = made.getContext("2d"), l = g.createRadialGradient(64, 64, 0, 64, 64, 64), i, r, a;
        for (i = 0; i <= 16; i++) {
            r = i / 16;
            a = r < 0.17 ? 0.95 : 0.8 * Math.pow(1 - (r - 0.17) / 0.83, 2.6);
            l.addColorStop(r, rgba(c, a));
        }
        g.fillStyle = l;
        g.fillRect(0, 0, 128, 128);
        return made;
    };
    P.drawBeam = function (x0, y0, x1, y1, c, thick, alpha) {
        var g = this.g, n = this.reduced ? 1 : 0.93 + Math.random() * 0.14, img = this.beam(c), wide = thick * 4.4 * n, long = Math.hypot(x1 - x0, y1 - y0);
        g.save();
        g.translate(x0, y0);
        g.rotate(Math.atan2(y1 - y0, x1 - x0));
        g.globalCompositeOperation = "lighter";
        g.globalAlpha = alpha == null ? 1 : alpha;
        g.drawImage(img, 0, 0, 64, 128, -wide, -wide, wide, wide * 2);
        g.drawImage(img, 64, 0, 1, 128, 0, -wide, long, wide * 2);
        g.drawImage(img, 64, 0, 64, 128, long, -wide, wide, wide * 2);
        g.globalCompositeOperation = "source-over";
        g.lineCap = "round";
        this.line(0, 0, long, 0, thick * 0.95, "rgba(255,255,255,0.97)");
        g.restore();
    };
    P.drawHilt = function (at, long, double) {
        var g = this.g, l = long * (double ? 0.24 : 0.15), w = Math.max(6, long * 0.032), k;
        g.save();
        g.translate(at.x, at.y);
        g.rotate(at.turn);
        var metal = g.createLinearGradient(-w / 2, 0, w / 2, 0);
        metal.addColorStop(0, "#3a4048"); metal.addColorStop(0.3, "#e6ebf0"); metal.addColorStop(0.55, "#8c959e"); metal.addColorStop(1, "#1d2126");
        g.fillStyle = metal;
        g.fillRect(-w / 2, 0, w, l);
        g.fillRect(-w * 0.64, 0, w * 1.28, l * 0.1);
        g.fillStyle = "#12151a";
        for (k = 0; k < 5; k++) g.fillRect(-w / 2, l * (0.42 + k * 0.1), w, l * 0.05);
        g.fillStyle = "#c33";
        g.fillRect(-w * 0.12, l * 0.2, w * 0.3, l * 0.07);
        g.restore();
    };
    P.drawBlade = function (p, long) {
        var at = this.hold(p, { x: this.bx, y: this.by }, long), dx = -p.s * Math.sin(at.a), dy = -Math.cos(at.a), size = long * p.lit * at.long, thick = Math.max(4, long * 0.021) * (1 + 0.75 * (p.charge || 0) + 0.3 * (this.heatNow || 0)), g = this.g;
        at.turn = Math.atan2(dx, -dy);
        at.tx = at.x + dx * size;
        at.ty = at.y + dy * size;
        p.at = at;
        if (!p.saber) return;
        if (p.lit > 0.02) {
            // the sweep of a fast blade
            p.trail.push([at.x, at.y, at.tx, at.ty, this.t]);
            while (p.trail.length > 12 || p.trail[0][4] < this.t - 0.11) p.trail.shift();
            if (p.swing && !this.reduced) {
                g.save();
                g.globalCompositeOperation = "lighter";
                for (var k = 1; k < p.trail.length; k++) {
                    var a = p.trail[k - 1], b = p.trail[k];
                    g.fillStyle = rgba(p.colour, 0.045 * k);
                    g.beginPath();
                    g.moveTo(a[0], a[1]); g.lineTo(a[2], a[3]); g.lineTo(b[2], b[3]); g.lineTo(b[0], b[1]);
                    g.fill();
                }
                g.restore();
            }
            this.drawBeam(at.x, at.y, at.tx, at.ty, p.colour, thick);
            if (p.double && this.lock > 0.3) this.drawBeam(at.x - dx * long * 0.24, at.y - dy * long * 0.24, at.x - dx * (long * 0.24 + size * 0.55), at.y - dy * (long * 0.24 + size * 0.55), p.colour, thick);
        }
        if (at.hilt > 0.05) { g.globalAlpha = at.hilt; this.drawHilt(at, long, p.double); g.globalAlpha = 1; }
    };

    // Force lightning: jagged threads from the hands to where the blades would cross, and on along the other's blade
    P.bolt = function (x0, y0, x1, y1, rough, c, width) {
        var g = this.g, n = 9, pts = [[x0, y0]], i, len = Math.hypot(x1 - x0, y1 - y0) || 1, nx = -(y1 - y0) / len, ny = (x1 - x0) / len;
        for (i = 1; i < n; i++) { var off = rand(-1, 1) * rough * Math.sin(i / n * Math.PI); pts.push([mix(x0, x1, i / n) + nx * off, mix(y0, y1, i / n) + ny * off]); }
        pts.push([x1, y1]);
        g.lineJoin = "round";
        [[width * 5, 0.12], [width * 2.2, 0.4]].forEach(function (l) { path(l[0], rgba(c, l[1])); });
        path(width, "rgba(255,255,255,0.95)");
        function path(w, style) {
            g.strokeStyle = style;
            g.lineWidth = w;
            g.beginPath();
            pts.forEach(function (p, k) { g[k ? "lineTo" : "moveTo"](p[0], p[1]); });
            g.stroke();
        }
    };
    P.drawPower = function (p, long) {
        if (p.lit < 0.05 || !p.at) return;
        var g = this.g, that = this, reach = p.swing ? 1 : this.lock, other = this.duelists[1 - p.i], x = p.at.x, y = p.at.y;
        g.save();
        g.globalCompositeOperation = "lighter";
        if (p.power === "lightning") {
            if (!this.reduced || !p.bolts || reach !== p.boltReach) { p.boltSeed = this.t; p.boltReach = reach; }
            this.glow(p.colour, x, y, long * 0.3, 0.8 * p.lit);
            var ends = [];
            if (reach > 0.4) {
                [1, 0.9, 0.7, 0.6, 0.5].forEach(function (k) { ends.push([that.bx, that.by, k]); });
                if (other && other.at && other.saber) [0.2, 0.45, 0.8].forEach(function (k) { ends.push([mix(other.at.x, other.at.tx, k), mix(other.at.y, other.at.ty, k), 0.5]); });
                if (p.swing && other) ends.push([this.bodyX(other), this.h * (this.view.feet - this.view.body * 0.6), 0.9]);
            } else for (var n = 0; n < 3; n++) ends.push([x + rand(-0.24, 0.24) * long - p.s * long * 0.12, y + rand(-0.26, 0.2) * long, 0.6]);
            ends.forEach(function (e, k) { that.bolt(x + (k % 2 ? 14 : -10), y + (k % 3 - 1) * 16, e[0], e[1], long * 0.07, p.colour, Math.max(1.5, long * 0.0085) * (1 + (p.charge || 0)) * e[2]); });
        } else {
            // the Force, bare-handed: rings of bent air running at the crossing
            for (var r = 0; r < 4; r++) {
                var k = this.reduced ? r / 4 : (this.t * 0.9 + r / 4) % 1, far = long * (0.12 + 0.5 * k * Math.max(0.35, reach));
                g.strokeStyle = rgba(p.colour, 0.34 * (1 - k) * p.lit);
                g.lineWidth = 3 + 9 * k;
                var toward = Math.atan2(this.by - y, this.bx - x);
                g.beginPath();
                g.arc(x, y, far, toward - 0.75, toward + 0.75);
                g.stroke();
            }
            this.glow(p.colour, x, y, long * 0.16, 0.5 * p.lit);
            if (reach > 0.4) { // and a wall of it at the crossing, bent around its owner
                var wall = long * 0.42, mx = this.bx + p.s * wall, my = this.by, mid = p.s > 0 ? Math.PI : 0;
                [[26, 0.1], [13, 0.2], [4, 0.75]].forEach(function (l) {
                    g.strokeStyle = rgba(p.colour, l[1] * reach);
                    g.lineWidth = l[0];
                    g.beginPath();
                    g.arc(mx, my, wall + (that.reduced ? 0 : Math.sin(that.t * 23) * 2), mid - 0.85, mid + 0.85);
                    g.stroke();
                });
            }
        }
        g.restore();
    };

    P.drawBits = function (front) {
        var g = this.g, that = this, site = this.sites[this.site], tint = (site && site.tint) || [190, 190, 200];
        if (front) g.globalCompositeOperation = "lighter";
        this.bits.forEach(function (b) {
            var left = 1 - b.age / b.life;
            if (!front) {
                if (b.kind === "puff") that.glow(tint, b.x, b.y, b.size * (1 + 0.7 * (1 - left)), b.a * Math.min(1, left * 2, b.age));
                return;
            }
            if (b.kind === "flow") { if (b.age > b.wait) that.line(b.px, b.py, b.x, b.y, b.size, "rgba(190,232,255,0.95)"); }
            else if (b.kind === "spark") that.line(b.x, b.y, b.x - b.vx * 0.03, b.y - b.vy * 0.03, b.size, "rgba(255," + Math.round(170 + 85 * left) + "," + Math.round(90 + 140 * left) + "," + left + ")");
            else if (b.kind === "ember") { g.fillStyle = "rgba(255,150,60," + 0.8 * Math.min(left * 2, b.age, 1) + ")"; g.fillRect(b.x, b.y, b.size, b.size); }
            else if (b.kind === "flake") { g.fillStyle = "rgba(235,242,255,0.75)"; g.fillRect(b.x, b.y, b.size, b.size); }
        });
        g.globalCompositeOperation = "source-over";
    };

    P.draw = function () {
        var g = this.g, w = this.w, h = this.h, v = this.view, that = this, long = Math.min(h * v.blade, w * (v.wide || 0.42));
        g.setTransform(this.ratio, 0, 0, this.ratio, 0, 0);
        g.globalAlpha = 1;
        g.globalCompositeOperation = "source-over";
        g.save();
        var zx = w * mix(0.5, this.zoomAt, Math.min(1, (this.zoom - 1) * 8)), zy = h * 0.45, sh = this.shake * this.shake * 13 + (this.reduced ? 0 : (this.heatNow || 0) * 1.6);
        g.translate(zx + rand(-sh, sh), zy + rand(-sh, sh));
        g.scale(this.zoom, this.zoom);
        g.translate(-zx, -zy);

        this.bx = w * v.x + this.push * this.lock * w * (v.swing || 0.13);
        this.by = h * v.y - (this.reduced ? 0 : Math.abs(this.push) * this.lock * 6);
        if (this.wipe < 1 && this.from != null) {
            // The new site is cut open along a blade that sweeps across
            this.drawSite(this.from);
            var lean = h * 0.45, edge = mix(-lean - 60, w + lean + 60, 1 - Math.pow(1 - this.wipe, 2)), x0 = edge + lean / 2, x1 = edge - lean / 2;
            g.save();
            g.beginPath();
            g.moveTo(-60, -60); g.lineTo(x0, -60); g.lineTo(x1, h + 60); g.lineTo(-60, h + 60);
            g.clip();
            this.drawSite(this.site);
            g.restore();
            this.sweep = [x0, x1];
        } else {
            this.drawSite(this.site);
            this.sweep = null;
        }
        // Dark enough for the blades to be the light
        var here = this.sites[this.site] || {};
        this.dark = ease(this.dark == null ? here.dark || 0.38 : this.dark, here.dark || 0.38, 4, 0.016);
        g.fillStyle = "rgba(6,8,14," + this.dark.toFixed(3) + ")";
        g.fillRect(-w * 0.1, -h * 0.1, w * 1.2, h * 1.2);
        g.globalCompositeOperation = "lighter";
        this.duelists.forEach(function (p) {
            var flick = that.reduced ? 1 : 0.92 + 0.08 * Math.sin(that.t * 37 + p.i * 3), side = mix(w * v.x + p.s * w * 0.22, that.bx + p.s * w * 0.05, that.lock);
            that.glow(p.colour, side, that.by, h * 0.75, p.lit * flick * (0.3 + 0.12 * that.lock));
        });
        g.globalCompositeOperation = "source-over";
        this.drawBits(false);

        // Whoever is ahead stands in front
        var order = this.duelists.slice().sort(function (a, b) { return (a.i ? -1 : 1) * that.push - (b.i ? -1 : 1) * that.push; });
        order.forEach(function (p) { that.drawBody(p); });
        order.forEach(function (p) { that.drawBlade(p, long); });
        this.duelists.forEach(function (p) { if (!p.saber) that.drawPower(p, long); });
        this.cx = this.bx;
        this.cy = this.by;
        var lit = this.duelists.reduce(function (n, p) { return n + p.lit; }, 0) / 2;
        if (this.lock > 0.5 && lit > 0.2) {
            g.globalCompositeOperation = "lighter";
            var burst = (this.reduced ? 1 : 0.8 + 0.3 * Math.random()) * (this.lock - 0.5) * 2 * lit;
            this.glow([255, 244, 220], this.bx, this.by, long * (0.17 + 0.05 * Math.abs(this.push) + 0.12 * (this.heatNow || 0)) + this.flash * long * 0.25, 1.4 * burst);
            this.duelists.forEach(function (p) { that.glow(p.colour, that.bx + p.s * 10, that.by, long * 0.42, 0.55 * burst); });
            g.globalCompositeOperation = "source-over";
        }
        if (this.flying) this.drawFlying(long);
        if (this.cut) this.drawCut();
        this.drawBits(true);
        if (this.sweep) this.drawBeam(this.sweep[0], -60, this.sweep[1], h + 60, this.wipeColour, Math.max(9, h * 0.016));
        g.restore();
        if (this.flash > 0.02 && !this.reduced) {
            g.globalCompositeOperation = "lighter";
            g.fillStyle = "rgba(255,250,240," + 0.55 * this.flash * this.flash + ")";
            g.fillRect(0, 0, w, h);
            g.globalCompositeOperation = "source-over";
        }
        if (this.onFrame) this.onFrame(zx + (this.bx - zx) * this.zoom, zy + (this.by - zy) * this.zoom, long);
    };

    P.drawFlying = function (long) {
        var f = this.flying, t = f.t / 1.1, x = this.w * (0.5 + f.s * mix(0.3, -0.75, t)), y = this.h * (this.view.y - 0.12 * Math.sin(t * Math.PI)), a = f.t * 17, l = long * 0.42;
        this.drawBeam(x, y, x + Math.cos(a) * l, y + Math.sin(a) * l, f.colour, long * 0.018);
        this.drawHilt({ x: x, y: y, turn: a + Math.PI / 2 }, long);
    };
    // The line of the blow across the one who is hit
    P.drawCut = function () {
        var c = this.cut, p = this.duelists[c.i], k = Math.min(1, c.t / 0.12), fade = 1 - Math.max(0, (c.t - 0.2) / (c.long - 0.2));
        var x = this.bodyX(p), y = this.h * (this.view.feet - this.view.body * 0.52), l = this.h * this.view.body * 0.42, s = p.s;
        this.drawBeam(x - s * l * 0.7, y - l, x - s * l * 0.7 + s * l * 1.4 * k, y - l + l * 2 * k, c.colour, this.h * 0.012 * fade + 1, fade);
    };

    return LightsaberScene;
})();
