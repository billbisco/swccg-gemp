// The race itself, on one canvas: the course's site art panning by, the ground rushing under it, the Podracers with
// their dust, smoke, sparks and flames, the dust wall between two sites and the finish line. It knows nothing about
// the rules: podraceTable.js tells it who leads, who surges, who is hit and which site the race has reached. In a field
// of more than two (podraceEight.js, setField) the first Podracer is the near, large one, the others race in lanes behind
// it, smaller, and each flies a pennant with its color and number.
var PodraceScene = (function () {
    var TAU = Math.PI * 2;
    // Width of each cut-out against the others, so five very different pictures race at one scale
    var SIZE = { ben: 1, dud: 1.05, sebulba: 0.95, anakin: 0.64, teemto: 0.48 };

    // Where the engines fly ahead of the cockpits that were cut out without them, in the paint of each Podracer
    var ENGINES = {
        anakin: { x: 0.62, y: -0.12, long: 0.72, thick: 0.2, from: [0.42, -0.2], paint: "#aaa8a2", band: "#c29a3a", metal: "#85827d" },
        sebulba: { x: 0.6, y: 0, long: 0.44, thick: 0.26, from: [0.46, 0], paint: "#b0a99c", band: "#c56c25", metal: "#6c645c" },
        teemto: { x: 0.62, y: -0.05, long: 0.95, thick: 0.25, from: [0.3, 0.05], paint: "#a3a59f", band: "#ad5130", metal: "#66706a" }
    };
    // The paints that players buy (#2003, looks.json): the main color, and a second one where "marks" draws, in shares of the
    // picture. The pilot keeps their own colors (PILOT: middle and radius), and so do the plate, the pennant and the number.
    var PILOT = { anakin: [0.36, 0.17, 0.17, 0.25], sebulba: [0.315, 0.13, 0.05, 0.24], teemto: [0.302, 0.515, 0.19, 0.225] };
    // Some were painted darker than others: this makes them equally bright before the new paint comes on
    var DULL = { ben: 0.42, dud: 0.42, sebulba: 0.22, anakin: 0, teemto: 0.06 };
    var PAINTS = {
        "pod-boonta-flames": { main: "#4a4650", mark: "#ff9a1f", marks: function (g) {
            // the nose burns, and its tongues lick backwards
            g.moveTo(1.1, -0.1);
            g.lineTo(0.8, -0.1);
            [0.34, 0.6, 0.2, 0.52, 0.3, 0.66].forEach(function (tip, i) {
                var y = i * 0.2;
                g.bezierCurveTo(0.7, y - 0.07, tip + 0.2, y - 0.05, tip, y + 0.03);
                g.bezierCurveTo(tip + 0.2, y + 0.08, 0.66, y + 0.07, 0.72, y + 0.12);
            });
            g.lineTo(1.1, 1.2);
        } },
        "pod-red-five": { main: "#eceae4", mark: "#d8362a", marks: function (g) {
            g.rect(0, 0.3, 1, 0.13);
            g.rect(0, 0.48, 1, 0.045);
            [0.12, 0.5, 0.86].forEach(function (x) { g.rect(x, 0, 0.05, 1); });
        } },
        "pod-royal-yellow": { main: "#ffc81e", mark: "#dfe6ee", marks: function (g) {
            g.moveTo(0, 0.62); g.lineTo(1, 0.4); g.lineTo(1, 1); g.lineTo(0, 1);
        } },
        "pod-hutt-slime": { main: "#9db53a", mark: "#7a5a2c", marks: function (g) {
            for (var i = 0; i < 26; i++) {
                var x = (i * 0.7549 + 0.05) % 1, y = (i * 0.5698 + 0.11) % 1, r = 0.018 + ((i * 0.27) % 1) * 0.034;
                g.moveTo(x + r, y);
                g.ellipse(x, y, r, r * 1.5, i, 0, TAU);
            }
        } },
        "pod-hyperspace": { main: "#2f52c8", mark: "#d3ecff", marks: function (g) {
            for (var i = 0; i < 24; i++) g.rect((i * 0.618) % 1 - 0.1, (i * 0.0417 + 0.02) % 1, 0.12 + ((i * 0.37) % 1) * 0.3, 0.014);
        } }
    };

    /** The picture of a Podracer in a paint; the picture itself without one. Its light, dirt and lines stay. */
    function painted(img, id, paint) {
        var P = PAINTS[paint], w = img.naturalWidth, h = img.naturalHeight; // not as large as the page shows it
        if (!P) return img;
        function coat(colour) {
            var c = canvas(w, h), g = c.getContext("2d"), dull = Math.round((DULL[id] || 0) * 255);
            g.drawImage(img, 0, 0);
            [["saturation", "#808080"], ["color-dodge", "rgb(" + dull + "," + dull + "," + dull + ")"], ["multiply", colour]].forEach(function (layer) {
                g.globalCompositeOperation = layer[0];
                g.fillStyle = layer[1];
                g.fillRect(0, 0, w, h);
            });
            return c;
        }
        var all = coat(P.main), g = all.getContext("2d"), marks = coat(P.mark), m = marks.getContext("2d");
        m.globalCompositeOperation = "destination-in";
        m.save();
        m.scale(w, h);
        m.beginPath();
        P.marks(m);
        m.restore();
        m.fillStyle = "#000";
        m.fill();
        g.globalCompositeOperation = "source-over";
        g.drawImage(marks, 0, 0);
        g.globalAlpha = 0.16; // dust and the old paint show through
        g.drawImage(img, 0, 0);
        g.globalAlpha = 1;
        var at = PILOT[id];
        if (at) {
            var own = canvas(w, h), o = own.getContext("2d");
            o.drawImage(img, 0, 0);
            o.globalCompositeOperation = "destination-in";
            o.translate(at[0] * w, at[1] * h);
            o.scale(at[2] * w, at[3] * h);
            var soft = o.createRadialGradient(0, 0, 0.86, 0, 0, 1);
            soft.addColorStop(0, "#000");
            soft.addColorStop(1, "rgba(0,0,0,0)");
            o.fillStyle = soft;
            o.fillRect(-20, -20, 40, 40);
            g.drawImage(own, 0, 0);
        }
        g.globalCompositeOperation = "destination-in"; // what was see-through stays so
        g.drawImage(img, 0, 0);
        return all;
    }

    function shade(hex, by) {
        return "rgb(" + [1, 3, 5].map(function (i) { return Math.min(255, Math.round(parseInt(hex.substr(i, 2), 16) * by)); }).join(",") + ")";
    }

    function canvas(w, h) {
        var c = document.createElement("canvas");
        c.width = Math.max(1, Math.round(w));
        c.height = Math.max(1, Math.round(h));
        return c;
    }
    function ease(now, to, rate, dt) { return now + (to - now) * (1 - Math.exp(-rate * dt)); }
    function rand(a, b) { return a + Math.random() * (b - a); }

    function PodraceScene(node, opts) {
        this.node = node;
        this.g = node.getContext("2d", { alpha: false });
        this.reduced = !!(opts && opts.reduced);
        this.onSpeed = opts && opts.onSpeed;
        this.view = { x: 0.5, y: 0.6, lane: 0.075, size: 0.27, spread: 0.17, ground: 0.58 };
        this.sites = [];
        this.pods = [];
        this.bits = [];
        this.site = 0;
        this.from = null;
        this.wipe = 1;
        this.speed = 0;
        this.push = 0;          // extra speed of a surge, dying away
        this.cruise = 0;        // speed between draws
        this.far = 0;           // how far the art has moved, and the art of the site just left
        this.farOld = 0;
        this.road = 0;
        this.sun = 0;
        this.sunTo = 0;
        this.shake = 0;
        this.slow = 1;
        this.gate = null;
        this.quality = 1;
        this.cost = 16;
        this.t = 0;
        this.makePuffs();
        this.resize();
        this.tick = this.tick.bind(this);
    }

    var P = PodraceScene.prototype;

    // Soft round puffs in a few tints. Drawing pictures is far cheaper than drawing gradients.
    P.makePuffs = function () {
        function puff(rgb) {
            var c = canvas(96, 96), g = c.getContext("2d"), r = g.createRadialGradient(48, 48, 4, 48, 48, 48);
            r.addColorStop(0, "rgba(" + rgb + ",0.55)");
            r.addColorStop(0.5, "rgba(" + rgb + ",0.24)");
            r.addColorStop(1, "rgba(" + rgb + ",0)");
            g.fillStyle = r;
            g.fillRect(0, 0, 96, 96);
            return c;
        }
        this.puffs = { dust: puff("236,205,155"), smoke: puff("44,34,30"), fire: puff("255,146,40"), glow: puff("255,224,170") };
    };

    P.resize = function () {
        this.w = this.node.clientWidth || window.innerWidth;
        this.h = this.node.clientHeight || window.innerHeight;
        this.ratio = Math.min(window.devicePixelRatio || 1, 1.5) * this.quality;
        this.node.width = Math.round(this.w * this.ratio);
        this.node.height = Math.round(this.h * this.ratio);
    };

    /** Where the race is drawn, as shares of the window: the page leaves the rest to its panels. */
    P.setView = function (view, slow) {
        this.viewTo = slow && !this.reduced ? view : null;
        if (!this.viewTo) this.view = view;
    };

    P.setCourse = function (urls) {
        this.sites = urls.map(function (url) { return { url: url, img: null, ready: false }; });
        this.load(0);
        this.load(1);
        this.load(urls.length - 1);
    };

    P.load = function (i) {
        var that = this, site = this.sites[i];
        if (!site || site.img) return;
        site.img = new Image();
        site.img.onload = function () {
            try { that.prepare(site); } catch (e) { }
            site.ready = true;
        };
        site.img.src = site.url;
    };

    // Two helpers per site: the picture smeared sideways (laid over it at speed) and a strip of its own ground
    P.prepare = function (site) {
        var img = site.img, small = canvas(40, 200);
        small.getContext("2d").drawImage(img, 0, 0, 40, 200);
        site.smear = canvas(400, 200);
        var m = site.smear.getContext("2d");
        m.drawImage(small, 0, 0, 400, 200);
        m.globalCompositeOperation = "destination-in";
        var fade = m.createLinearGradient(0, 0, 0, 200);
        fade.addColorStop(0, "rgba(0,0,0,0.25)");
        fade.addColorStop(0.5, "rgba(0,0,0,0.9)");
        fade.addColorStop(1, "rgba(0,0,0,1)");
        m.fillStyle = fade;
        m.fillRect(0, 0, 400, 200);

        var one = canvas(1, 1).getContext("2d");
        one.drawImage(img, img.width * 0.1, img.height * 0.7, img.width * 0.8, img.height * 0.28, 0, 0, 1, 1);
        var c = one.getImageData(0, 0, 1, 1).data;
        // keep the ground sandy where the art's foreground is almost black
        var lift = Math.max(1, 105 / Math.max(1, (c[0] + c[1] + c[2]) / 3));
        var rgb = [0, 1, 2].map(function (k) { return Math.min(235, Math.round(c[k] * lift)); });
        site.ground = canvas(1024, 160);
        var q = site.ground.getContext("2d");
        q.fillStyle = "rgb(" + rgb.join(",") + ")";
        q.fillRect(0, 0, 1024, 160);
        for (var i = 0; i < 900; i++) {
            var y = Math.pow(Math.random(), 0.8) * 160, long = rand(30, 260) * (0.4 + y / 160), x = Math.random() * 1024;
            var thick = rand(0.6, 2.4) * (0.5 + y / 120);
            q.fillStyle = Math.random() < 0.55 ? "rgba(58,30,12," + rand(0.04, 0.16) + ")" : "rgba(255,240,205," + rand(0.04, 0.16) + ")";
            q.fillRect(x, y, long, thick);
            if (x + long > 1024) q.fillRect(x - 1024, y, long, thick); // so the strip joins up with itself
        }
    };

    P.setRacers = function (racers) {
        this.pods = racers.map((r, i) => {
            var pod = { id: r.racerId, lane: i, x: 0, lurch: 0, tilt: 0, bob: Math.random() * 6, damaged: false, hot: 0, burn: 0, size: r.sprite ? SIZE[r.racerId] || 1 : 0.72,
                colour: r.colour, ink: r.ink, number: r.number, framed: !r.sprite, img: new Image() };
            pod.paint = r.paint;
            pod.img.onload = () => {
                pod.bare = pod.img;
                pod.ready = true;
                this.repaint(i, pod.paint);
            };
            pod.img.onerror = function () {
                if (!pod.framed && r.pod) { pod.framed = true; pod.size = 0.72; pod.img.src = r.pod; }
            };
            pod.img.src = r.sprite || r.pod;
            return pod;
        });
    };

    /** The paint of a Podracer; none is its usual look. */
    P.repaint = function (i, paint) {
        var pod = this.pods[i];
        if (!pod) return;
        pod.paint = pod.framed ? null : paint;
        if (pod.ready) pod.img = painted(pod.bare, pod.id, pod.paint);
    };

    /** How far the first racer is ahead of the second, in race total. */
    P.setGap = function (gap) {
        var share = Math.max(-1, Math.min(1, gap / 14));
        this.gap = share === 0 ? 0 : (share < 0 ? -1 : 1) * Math.pow(Math.abs(share), 0.7);
    };

    /**
     * How far each Podracer is ahead of the first one, in race total, in a race of more than two. The camera stays with
     * the first one; however far the others are ahead or behind, they stay in the picture.
     */
    P.setField = function (gaps, now) {
        this.pods.forEach(function (pod, i) {
            var far = Math.max(-1, Math.min(1, (gaps[i] || 0) / 16));
            // (side by side at the start they would hide each other, so every lane has its own place)
            pod.share = i === 0 ? 0 : (far < 0 ? -1 : 1) * Math.pow(Math.abs(far), 0.75) + (((i * 0.618 + 0.2) % 1) - 0.5) * (this.view.grid ? 1.7 : 0.62) * (1 - Math.abs(far) * 0.6);
            if (now) pod.x = pod.share * this.view.spread;
        }, this);
    };

    P.isField = function () { return this.pods.length > 2; };

    /** Returns whether the scenery changes. */
    P.setSite = function (i, now) {
        this.load(i);
        this.load(i + 1);
        if (i === this.site) return false;
        if (now || this.reduced) {
            this.from = null;
            this.wipe = 1;
        } else if (this.from == null || this.wipe >= 0.35) { // inside a wall of dust that is still hiding the old site, only the next one changes
            this.from = this.site;
            this.farOld = this.far;
            this.wipe = this.wipe < 1 ? 0.25 : 0;
        }
        this.site = i;
        this.far = 0;
        if (this.from != null) this.push = Math.max(this.push, 0.7);
        return true;
    };

    /** Lap 1 is noon, lap 2 late afternoon, lap 3 sunset. */
    P.setSun = function (lap, now) { this.sunTo = lap - 1; if (now) this.sun = this.sunTo; };
    P.go = function (cruise) { this.cruise = cruise; };
    P.surge = function (i, power) {
        this.push = Math.max(this.push, this.reduced ? 0.2 : Math.min(1, 0.55 + power * 0.05));
        if (this.pods[i]) {
            this.pods[i].lurch = Math.min(1, 0.35 + power * 0.07);
            this.pods[i].hot = 1;
        }
    };
    P.rev = function () { this.push = Math.max(this.push, 0.25); if (this.pods[0]) this.pods[0].hot = 0.8; };
    P.hit = function (i) {
        var pod = this.pods[i];
        if (!pod) return;
        pod.burn = 1.6;
        if (!this.reduced) this.shake = 1;
        this.sparks(pod, 34);
    };
    P.setDamaged = function (i, on) { if (this.pods[i]) this.pods[i].damaged = on; };

    /** The finish line comes at the winner; the moment it is crossed the race all but stops, and onLine is called. */
    P.finish = function (winner, onLine) {
        this.push = 1;
        this.gate = { x: 1.35, winner: winner, onLine: onLine, crossed: false };
    };
    /** After the photo: the race runs out slowly. */
    P.release = function () { this.slow = 0.7; this.cruise = 0.1; };

    P.sparks = function (pod, n) {
        for (var i = 0; i < n && !this.reduced && pod.px != null; i++)
            this.bits.push({ kind: "spark", x: pod.px + rand(-0.1, 0.3) * pod.w, y: pod.py + rand(-0.1, 0.2) * pod.hh, vx: rand(-520, 160), vy: rand(-340, 60), life: rand(0.3, 0.8), age: 0, size: rand(1, 2.4) });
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
        this.step(Math.min(0.05, gone / 1000) * this.slow);
        this.draw();
    };

    P.step = function (dt) {
        var that = this, v = this.view, to = this.viewTo, key;
        if (to) { // the race moves to its new place
            v = this.view = Object.assign({}, to, v);
            for (key in to) v[key] = typeof to[key] === "number" ? ease(v[key], to[key], 5, dt) : to[key];
            if (Math.abs(v.y - to.y) < 0.001) { this.view = v = to; this.viewTo = null; }
        }
        this.t += dt;
        this.push = Math.max(0, this.push - dt * (0.35 + this.push * 0.55));
        this.speed = ease(this.speed, Math.min(1.1, this.cruise + this.push), 3.4, dt);
        this.far += dt * (this.reduced ? 5 : 10 + this.speed * this.speed * 620);
        this.farOld += dt * (this.reduced ? 5 : 10 + this.speed * this.speed * 620);
        this.road += dt * this.speed * (this.reduced ? 250 : 2600);
        this.sun = ease(this.sun, this.sunTo, 0.8, dt);
        this.shake = Math.max(0, this.shake - dt * 1.8);
        if (this.wipe < 1) this.wipe = Math.min(1, this.wipe + dt / 0.9);
        if (this.onSpeed) this.onSpeed(this.speed);

        var base = this.base = Math.min(this.w * v.size, this.h * 0.55), field = this.isField(), many = this.pods.length - 1;
        this.pods.forEach(function (pod, i) {
            var side = i === 0 ? 1 : -1, near = i === 0;
            pod.lurch = Math.max(0, pod.lurch - dt * 0.75);
            pod.hot = Math.max(0, pod.hot - dt * 0.8);
            pod.burn = Math.max(0, pod.burn - dt);
            var want = (field ? (pod.share || 0) * v.spread : (that.gap || 0) * side * v.spread - side * 0.015) + pod.lurch * (field && !near ? 0.05 : 0.09), before = pod.x;
            pod.x = ease(pod.x, want, 2.6, dt);
            if (dt > 0)
                pod.tilt = ease(pod.tilt, Math.max(-0.1, Math.min(0.1, -(pod.x - before) / dt * 0.35)) - that.speed * 0.012, 6, dt);
            // lanes of a field, from the far one to the one right behind the first Podracer
            var depth = many > 1 ? (i - 1) / (many - 1) : 1;
            pod.w = base * pod.size * (near ? 1 : field ? v.small * (0.84 + 0.32 * depth) : 0.82);
            pod.hh = pod.ready ? pod.w * pod.img.height / pod.img.width : pod.w * 0.5;
            var rock = that.reduced ? 0 : Math.sin(that.t * (2.1 + i * 0.4) + pod.bob) * that.h * 0.006 + Math.sin(that.t * 23 + i) * that.speed * 1.6;
            if (pod.damaged && !that.reduced) rock += Math.sin(that.t * 31) * 2.2 + (Math.sin(that.t * 5.3) > 0.93 ? 7 : 0);
            var lane = that.h * (field && !near ? v.top + (v.bottom - v.top) * depth : v.y + (near ? v.lane : -v.lane));
            pod.px = that.w * (v.x + pod.x);
            if (field) { // whole, with the engines that fly ahead of it
                var e = ENGINES[pod.id], nose = pod.w * (e && !pod.framed ? e.x + e.long / 2 : 0.5);
                pod.px = Math.max(pod.w * 0.5 + 6, Math.min(that.w * (v.right || 1) - nose - 6, pod.px));
            }
            pod.py = lane - pod.hh * 0.18 + rock;
            pod.floor = lane + pod.hh * 0.32 + (field && !near ? pod.w * 0.07 : base * 0.055);
            if (that.reduced || dt <= 0) return;
            var per = dt * 60 * (field && !near ? 2.2 / many : 1), dust = field && !near ? base * v.small * 1.2 : base; // eight of them raise no more dust than three
            if (Math.random() < (0.10 + that.speed * 0.9) * per)
                that.bits.push({ kind: "dust", lane: i, x: pod.px - pod.w * rand(0.1, 0.5), y: pod.floor + rand(-8, 6), vx: -120 - that.speed * rand(500, 900), vy: rand(-46, -8), life: rand(0.6, 1.3), age: 0, size: rand(0.10, 0.24) * dust * (0.6 + that.speed) });
            if (pod.damaged && Math.random() < 0.6 * per)
                that.bits.push({ kind: "smoke", lane: i, x: pod.px + pod.w * rand(-0.15, 0.1), y: pod.py - pod.hh * rand(0, 0.25), vx: -90 - that.speed * 620, vy: rand(-70, -30), life: rand(0.9, 1.9), age: 0, size: rand(0.2, 0.4) * dust });
            if (pod.damaged && Math.random() < 0.05 * per) that.sparks(pod, 3);
            if (pod.burn > 0 && Math.random() < 0.95 * per)
                that.bits.push({ kind: "fire", lane: i, x: pod.px + pod.w * rand(-0.3, 0.2), y: pod.py + pod.hh * rand(-0.2, 0.2), vx: -160 - that.speed * 500, vy: rand(-90, -10), life: rand(0.25, 0.6), age: 0, size: rand(0.12, 0.3) * dust });
        });

        this.bits = this.bits.filter(function (b) {
            b.age += dt;
            b.x += b.vx * dt;
            b.y += b.vy * dt;
            if (b.kind === "spark") b.vy += 900 * dt;
            return b.age < b.life;
        }).slice(-260);

        if (this.gate && this.pods.length) {
            var gate = this.gate, pod = this.pods[gate.winner] || this.pods[0];
            gate.x -= dt * 1.15;
            if (!gate.crossed && gate.x * this.w <= pod.px + pod.w * 0.44) {
                gate.crossed = true;
                this.slow = 0.03;
                if (gate.onLine) gate.onLine();
            }
        }
    };

    // ---- drawing
    P.drawSite = function (g, site, alpha, far) {
        if (!site || !site.ready || alpha <= 0) return;
        var img = site.img, h = this.h * 0.9, w = h * img.width / img.height;
        if (w < this.w * 1.45) { w = this.w * 1.45; h = w * img.height / img.width; }
        var up = (this.h * 0.9 - h) * 0.35;
        // The art is laid end to end with its mirror image, so it never runs out
        var x = -(far % (w * 2)), k = 0, blur = Math.max(0, Math.min(0.92, (this.speed - 0.22) * 1.25));
        g.globalAlpha = alpha;
        for (; x < this.w; x += w, k++) {
            if (x + w < 0) continue;
            g.save();
            if (k % 2) { g.translate(x + w, up); g.scale(-1, 1); } else g.translate(x, up);
            g.drawImage(img, 0, 0, w + 0.5, h);
            if (blur > 0 && site.smear) {
                g.globalAlpha = alpha * blur;
                g.drawImage(site.smear, 0, 0, w + 0.5, h);
            }
            g.restore();
        }
        if (site.ground) this.drawGround(g, site, alpha);
        g.globalAlpha = 1;
    };

    // The ground: bands that run faster and coarser the nearer they are
    P.drawGround = function (g, site, alpha) {
        var top = this.h * this.view.ground, depth = this.h - top, n = 12, y = top;
        for (var i = 0; i < n; i++) {
            var near = (i + 1) / n, next = top + depth * Math.pow(near, 1.5);
            var w = 700 + 1500 * near, x = -((this.road * (0.18 + near * near * 1.1) + i * 137) % w);
            g.globalAlpha = alpha * Math.min(1, near * 0.7 + near * near * 5);
            for (; x < this.w; x += w)
                g.drawImage(site.ground, 0, i * 160 / n, 1024, 160 / n, x, y, w + 1, next - y + 0.6);
            y = next;
        }
        g.globalAlpha = alpha;
    };

    P.draw = function () {
        var g = this.g, r = this.ratio, w = this.w, h = this.h;
        var sx = Math.sin(this.t * 71) * this.shake * 9, sy = Math.cos(this.t * 57) * this.shake * 7;
        g.setTransform(r, 0, 0, r, sx * r, sy * r);
        g.fillStyle = "#c79a62";
        g.fillRect(-20, -20, w + 40, h + 40);
        var now = this.sites[this.site], old = this.from != null ? this.sites[this.from] : null;
        if (now && !now.ready && (!old || !old.ready)) old = this.sites.filter(function (s) { return s.ready; })[0];
        var mix = !now || !now.ready ? 0 : this.from == null ? 1 : Math.max(0, Math.min(1, (this.wipe - 0.35) / 0.3));
        if (old && mix < 1) this.drawSite(g, old, 1, this.from != null ? this.farOld : this.far);
        this.drawSite(g, now, mix, this.far);
        this.haze(g);
        this.light(g);
        if (this.gate) this.drawGate(g, false);
        for (var i = 1; i <= this.pods.length; i++) { // the near one last
            var lane = i % this.pods.length;
            this.drawBits(g, lane);
            this.drawPod(g, this.pods[lane]);
        }
        this.drawSparks(g);
        if (this.gate) this.drawGate(g, true);
        if (!this.reduced) {
            this.lines(g);
            if (this.wipe < 1) this.wall(g);
        }
    };

    // Heat haze: a few thin rows at the horizon drawn again a little to the side
    P.haze = function (g) {
        if (this.reduced || this.quality < 1 || this.speed > 0.5 || this.shake) return;
        var top = this.h * 0.44, rows = 14, rh = this.h * 0.012, r = this.ratio;
        for (var i = 0; i < rows; i++) {
            var y = top + i * rh, dx = Math.sin(this.t * 3.1 + i * 0.9) * 1.6 * Math.sin((i + 1) / (rows + 1) * Math.PI);
            g.drawImage(this.node, 0, y * r, this.w * r, rh * r, dx, y, this.w, rh);
        }
    };

    P.light = function (g) {
        if (this.sun < 0.02) return;
        var w = this.w, h = this.h, late = Math.max(0, this.sun - 1), gold = Math.min(1, this.sun);
        var sky = g.createLinearGradient(0, 0, 0, h);
        sky.addColorStop(0, "rgba(" + (late > 0.5 ? "110,40,50" : "255,170,70") + "," + (0.10 * gold + 0.28 * late) + ")");
        sky.addColorStop(0.45, "rgba(255,138,48," + (0.12 * gold + 0.18 * late) + ")");
        sky.addColorStop(1, "rgba(92,34,30," + (0.05 * gold + 0.28 * late) + ")");
        g.fillStyle = sky;
        g.fillRect(-20, -20, w + 40, h + 40);
    };

    P.drawPod = function (g, pod) {
        if (!pod.ready || pod.px == null) return;
        var w = pod.w, h = pod.hh;
        g.save(); // its shadow on the sand
        g.globalAlpha = 0.42;
        g.fillStyle = "#2a1408";
        g.beginPath();
        g.ellipse(pod.px - w * 0.02, pod.floor, w * 0.46, Math.max(4, w * 0.035), 0, 0, TAU);
        g.fill();
        g.restore();
        var heat = 0.2 + this.speed * 0.5 + pod.hot * 0.4;
        if (!pod.framed) {
            g.save();
            g.globalCompositeOperation = "lighter";
            var flick = this.reduced ? 1 : rand(0.88, 1.1), len = w * (0.2 + 0.4 * heat) * flick;
            g.globalAlpha = Math.min(0.9, heat);
            g.drawImage(this.puffs.fire, pod.px - w * 0.36 - len, pod.py - h * 0.2, len * 1.5, h * 0.5);
            g.globalAlpha = Math.min(1, heat * 0.9);
            g.drawImage(this.puffs.glow, pod.px - w * 0.4 - len * 0.45, pod.py - h * 0.1, len * 0.8, h * 0.28);
            g.restore();
        }
        g.save();
        g.translate(pod.px, pod.py);
        g.rotate(pod.tilt);
        if (pod.framed) {
            g.transform(1, 0, -0.14, 1, 0, 0);
            g.fillStyle = pod.colour || "#d9621a";
            g.fillRect(-w / 2 - 5, -h / 2 - 5, w + 10, h + 10);
            g.beginPath();
            g.rect(-w / 2, -h / 2, w, h);
            g.clip();
            g.drawImage(pod.img, -w * 0.6, -h * 0.6, w * 1.2, h * 1.2);
        } else {
            if (this.speed > 0.45 && !this.reduced) { // a ghost behind it at speed
                g.globalAlpha = 0.22;
                g.drawImage(pod.img, -w / 2 - w * 0.05 * this.speed, -h / 2, w, h);
                g.globalAlpha = 1;
            }
            g.drawImage(pod.img, -w / 2, -h / 2, w, h);
            if (ENGINES[pod.id]) this.drawEngines(g, pod, ENGINES[pod.id]);
        }
        g.restore();
        if (pod.number != null) this.drawPennant(g, pod);
    };

    // Two of them may be the same Podracer: a pennant in the color of the plate, with its number, and a stripe on the sand
    P.drawPennant = function (g, pod) {
        var high = Math.max(17, Math.min(30, this.base * 0.13)), wide = high * 1.5, mast = high * 0.9, wave = this.reduced ? 0 : Math.sin(this.t * 9 + pod.bob) * high * 0.1;
        var x = pod.px - pod.w * 0.2, y = pod.py - pod.hh * 0.34 - mast;
        g.save();
        g.fillStyle = pod.colour;
        g.globalAlpha = 0.85;
        g.beginPath();
        g.ellipse(pod.px - pod.w * 0.02, pod.floor, pod.w * 0.3, Math.max(2, pod.w * 0.014), 0, 0, TAU);
        g.fill();
        g.globalAlpha = 1;
        g.strokeStyle = "#1d120b";
        g.lineWidth = Math.max(2, high * 0.11);
        g.beginPath();
        g.moveTo(x, y - high * 0.1);
        g.lineTo(x, pod.py - pod.hh * 0.1);
        g.stroke();
        g.beginPath();
        g.moveTo(x, y);
        g.lineTo(x - wide, y + wave);
        g.lineTo(x - wide * 0.82, y + high / 2 + wave);
        g.lineTo(x - wide, y + high + wave);
        g.lineTo(x, y + high);
        g.closePath();
        g.fillStyle = pod.colour;
        g.fill();
        g.lineWidth = 1.5;
        g.stroke();
        g.fillStyle = pod.ink || "#fff";
        g.font = "italic 700 " + Math.round(high * 0.86) + "px Inter, sans-serif";
        g.textAlign = "center";
        g.textBaseline = "middle";
        g.fillText(pod.number, x - wide * 0.42, y + high * 0.54 + wave * 0.5);
        g.restore();
    };

    // The art shows only the cockpit of these Podracers: their engines run ahead on cables, joined by the energy binder
    P.drawEngines = function (g, pod, e) {
        var w = pod.w, h = pod.hh, long = w * e.long, thick = long * e.thick, that = this, t = this.t, shape = this.engine(pod.id, e, pod.paint);
        var ends = [[-1, 0.02], [1, -0.02]].map(function (side, k) {
            var sway = that.reduced ? 0 : Math.sin(t * 3 + k * 2) * h * 0.02;
            return { x: w * e.x + long * 0.5 + side[1] * long * 4, y: h * e.y + side[0] * thick * 0.78 + sway };
        });
        g.lineCap = "round";
        ends.forEach(function (p) {
            g.strokeStyle = "#2c1d14";
            g.lineWidth = Math.max(1.5, w * 0.012);
            g.beginPath();
            g.moveTo(w * e.from[0], h * e.from[1]);
            g.quadraticCurveTo(w * (e.from[0] + 0.16), p.y + h * 0.1, p.x - long * 0.46, p.y);
            g.stroke();
        });
        ends.forEach(function (p, k) {
            if (k === 1) that.binder(g, ends, thick);
            g.save();
            g.globalCompositeOperation = "lighter";
            var glow = thick * (1.3 + that.speed * 1.1 + pod.hot * 0.5);
            g.globalAlpha = 0.75;
            g.drawImage(that.puffs.fire, p.x - long * 0.5 - glow * 0.85, p.y - glow * 0.4, glow * 1.4, glow * 0.8);
            g.restore();
            g.drawImage(shape, p.x - long * shape.sx / 2, p.y - thick * shape.sy / 2, long * shape.sx, thick * shape.sy);
        });
    };

    P.binder = function (g, ends, thick) {
        var a = ends[0], b = ends[1], n = 7;
        g.save();
        g.globalCompositeOperation = "lighter";
        [["rgba(190,90,255,0.45)", 7], ["rgba(255,215,255,0.95)", 1.6]].forEach(function (pen) {
            g.strokeStyle = pen[0];
            g.lineWidth = pen[1];
            g.beginPath();
            for (var i = 0; i <= n; i++) {
                var k = i / n, off = i % n === 0 ? 0 : (this.reduced ? 0.1 : Math.random() - 0.5) * thick * 0.35;
                g.lineTo(a.x + (b.x - a.x) * k + off, a.y + thick * 0.35 + (b.y - a.y - thick * 0.7) * k);
            }
            g.stroke();
        }, this);
        g.restore();
    };

    // One engine from the side, painted once: a banded barrel, ribs, the dark exhaust and a cone in the intake
    P.engine = function (id, e, paint) {
        this.shapes = this.shapes || {};
        var key = id + (paint || ""), coat = PAINTS[paint];
        if (this.shapes[key]) return this.shapes[key];
        if (coat) e = { thick: e.thick, paint: coat.main, band: coat.mark, metal: e.metal };
        var W = 420, H = Math.round(W * e.thick), PAD = 24, c = canvas(W, H), g = c.getContext("2d"), m = H / 2, i;
        function barrel(x0, x1, r0, r1, colour) {
            var s = g.createLinearGradient(0, m - Math.max(r0, r1), 0, m + Math.max(r0, r1));
            s.addColorStop(0, shade(colour, 0.6));
            s.addColorStop(0.24, shade(colour, 1.36));
            s.addColorStop(0.5, shade(colour, 0.88));
            s.addColorStop(1, shade(colour, 0.36));
            g.fillStyle = s;
            g.beginPath();
            g.moveTo(x0, m - r0);
            g.lineTo(x1, m - r1);
            g.lineTo(x1, m + r1);
            g.lineTo(x0, m + r0);
            g.fill();
        }
        barrel(0, W * 0.12, H * 0.2, H * 0.27, "#5a4a40");
        barrel(W * 0.12, W * 0.3, H * 0.3, H * 0.36, e.metal);
        barrel(W * 0.3, W * 0.38, H * 0.4, H * 0.4, e.band);
        barrel(W * 0.38, W * 0.74, H * 0.38, H * 0.42, e.paint);
        barrel(W * 0.74, W * 0.79, H * 0.45, H * 0.45, e.band);
        barrel(W * 0.79, W * 0.93, H * 0.42, H * 0.47, e.metal);
        g.fillStyle = "rgba(30,16,8,0.26)";
        for (i = 0; i < 9; i++) g.fillRect(W * (0.405 + i * 0.036), H * 0.1, 3, H * 0.8);
        g.fillStyle = "rgba(255,235,200,0.13)";
        for (i = 0; i < 9; i++) g.fillRect(W * (0.405 + i * 0.036) + 4, H * 0.12, 2, H * 0.4);
        g.fillStyle = "#1a100a";
        g.beginPath();
        g.ellipse(W * 0.93, m, W * 0.035, H * 0.47, 0, 0, TAU);
        g.fill();
        barrel(W * 0.92, W * 0.995, H * 0.2, H * 0.03, e.metal);
        // Into the picture: soot and scratches, the desert's warm light, then small and smeared along the way it flies
        g.globalCompositeOperation = "source-atop";
        for (i = 0; i < 420; i++) {
            g.fillStyle = Math.random() < 0.65 ? "rgba(38,20,8," + rand(0.04, 0.17) + ")" : "rgba(255,236,205," + rand(0.03, 0.14) + ")";
            g.fillRect(Math.random() * W, Math.random() * H, rand(2, 9), rand(1, 2.4));
        }
        var sun = g.createLinearGradient(0, 0, 0, H);
        sun.addColorStop(0, "rgba(255,214,160,0.20)");
        sun.addColorStop(0.5, "rgba(214,160,100,0.05)");
        sun.addColorStop(1, "rgba(120,74,40,0.26)");
        g.fillStyle = sun;
        g.fillRect(0, 0, W, H);
        var small = canvas((W + PAD * 2) / 2.1, (H + PAD) / 2.1), d = small.getContext("2d"), done = canvas(W + PAD * 2, H + PAD), f = done.getContext("2d");
        d.scale(1 / 2.1, 1 / 2.1);
        d.drawImage(c, PAD, PAD / 2);
        for (i = 6; i >= 0; i--) { // the trail behind it, fading; the engine itself last
            f.globalAlpha = i ? 0.16 : 0.86;
            f.drawImage(small, -i * 4, 0, W + PAD * 2, H + PAD);
        }
        done.sx = (W + PAD * 2) / W;
        done.sy = (H + PAD) / H;
        return this.shapes[key] = done;
    };

    P.drawBits = function (g, lane) {
        for (var i = 0; i < this.bits.length; i++) {
            var b = this.bits[i];
            if (b.lane !== lane) continue;
            var k = b.age / b.life, s = b.size * (0.6 + k * 1.6);
            g.globalAlpha = (b.kind === "fire" ? 0.95 : b.kind === "smoke" ? 0.8 : 0.75) * (1 - k);
            if (b.kind === "fire") g.globalCompositeOperation = "lighter";
            g.drawImage(this.puffs[b.kind], b.x - s / 2, b.y - s / 2, s, s * 0.8);
            g.globalCompositeOperation = "source-over";
        }
        g.globalAlpha = 1;
    };

    P.drawSparks = function (g) {
        g.strokeStyle = "#ffe08a";
        this.bits.forEach(function (b) {
            if (b.kind !== "spark") return;
            g.globalAlpha = 1 - b.age / b.life;
            g.lineWidth = b.size;
            g.beginPath();
            g.moveTo(b.x, b.y);
            g.lineTo(b.x - b.vx * 0.03, b.y - b.vy * 0.03);
            g.stroke();
        });
        g.globalAlpha = 1;
    };

    P.lines = function (g) {
        var v = this.speed - 0.4;
        if (v <= 0) return;
        g.fillStyle = "#fff4dc";
        for (var i = 0; i < 16; i++) {
            var y = this.h * (0.16 + 0.78 * ((i * 0.381966) % 1)), long = this.w * (0.12 + 0.3 * ((i * 0.7237) % 1));
            var x = this.w + long - ((this.road * (1.1 + (i % 5) * 0.22) + i * 997) % ((this.w + long) * 2.2));
            g.globalAlpha = v * 0.22;
            g.fillRect(x, y, long, 1 + (i % 3) * 0.7);
        }
        g.globalAlpha = 1;
    };

    // Between two sites a wall of dust blows across, and the picture changes behind it
    P.wall = function (g) {
        var k = this.wipe, size = Math.max(this.w, this.h), x = this.w * (1.7 - 2.4 * k);
        g.globalAlpha = Math.sin(Math.min(1, k * 1.05) * Math.PI) * 0.9;
        for (var i = 0; i < 16; i++) {
            var a = (i * 0.618) % 1, b = (i * 0.381) % 1, s = size * (0.5 + a * 0.45);
            g.drawImage(this.puffs.dust, x + (a - 0.5) * this.w * 0.9 - s / 2, this.h * b - s / 2, s, s);
        }
        g.globalAlpha = 1;
    };

    // The finish: a chequered strip on the sand between two pylons with a red banner over the course
    P.drawGate = function (g, front) {
        var v = this.view, x = this.gate.x * this.w, y0 = this.h * (this.isField() ? v.top : v.y - v.lane) - this.h * 0.01, y1 = this.h * (v.y + v.lane) + this.h * 0.16, lean = this.h * 0.07;
        var pole = this.h * 0.42, wide = this.h * 0.022, n = 12;
        if (!front)
            for (var i = 0; i < n * 2; i++) {
                var row = Math.floor(i / 2), a = y0 + (y1 - y0) * row / n, b = y0 + (y1 - y0) * (row + 1) / n, w = wide * 1.3;
                var xa = x + lean * (1 - 2 * row / n) + (i % 2) * w, xb = x + lean * (1 - 2 * (row + 1) / n) + (i % 2) * w;
                g.fillStyle = (row + i) % 2 ? "#1d120b" : "#fff6e2";
                g.beginPath();
                g.moveTo(xa, a);
                g.lineTo(xa + w, a);
                g.lineTo(xb + w, b);
                g.lineTo(xb, b);
                g.fill();
            }
        var px = front ? x - lean : x + lean, py = front ? y1 : y0, tall = front ? pole * 1.3 : pole, t = front ? wide * 1.4 : wide;
        var steel = g.createLinearGradient(px, 0, px + t, 0);
        steel.addColorStop(0, "#efe0bf");
        steel.addColorStop(1, "#7a5a38");
        g.fillStyle = steel;
        g.fillRect(px, py - tall, t, tall);
        if (front) {
            var fx = x + lean, fy = y0 - pole;
            g.fillStyle = "#b3261e";
            g.beginPath();
            g.moveTo(fx, fy);
            g.lineTo(fx, fy + pole * 0.16);
            g.lineTo(px + t, py - tall + pole * 0.2);
            g.lineTo(px + t, py - tall);
            g.fill();
        }
    };

    /** A Podracer with its engines in a paint, as one picture, for the Merchant and the podium. ready(canvas) */
    PodraceScene.portrait = function (id, paint, ready) {
        var img = new Image();
        img.onload = function () {
            var e = ENGINES[id], w = 300, h = w * img.height / img.width, wide = e ? w * (0.5 + e.x + e.long + 0.06) : w, c = canvas(wide, h), g = c.getContext("2d");
            g.drawImage(painted(img, id, paint), 0, 0, w, h);
            if (e) {
                g.translate(w / 2, h / 2);
                var still = Object.create(P);
                still.reduced = true;
                still.t = still.speed = 0;
                still.makePuffs();
                still.drawEngines(g, { id: id, w: w, hh: h, hot: 0, paint: paint }, e);
            }
            ready(c);
        };
        img.src = "images/podrace/sprite-" + id + ".webp";
    };
    PodraceScene.PAINTS = PAINTS;
    /** The same paint for a picture of the page. */
    PodraceScene.coat = function (img, id, paint) {
        if (PAINTS[paint])
            img.addEventListener("load", function () { img.src = painted(img, id, paint).toDataURL(); }, { once: true });
    };

    /** Whether the looks that others bought are shown: one switch for the card tables (displaySettings.js) and the races. */
    PodraceScene.othersLooks = function (set) {
        var saved = {};
        try { saved = JSON.parse(localStorage.getItem("gempTableDisplay")) || {}; } catch (e) { /* nothing saved */ }
        if (set !== undefined) {
            saved.looks = saved["phone.looks"] = set;
            try { localStorage.setItem("gempTableDisplay", JSON.stringify(saved)); } catch (e) { /* storage is blocked: for this page only */ }
        }
        return saved[Math.min(screen.width, screen.height) <= 600 && "phone.looks" in saved ? "phone.looks" : "looks"] !== false;
    };

    return PodraceScene;
})();
