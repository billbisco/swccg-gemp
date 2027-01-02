// The asteroid field of a dogfight: rocks that drift behind the ships, and over them the shots, the rocks that come close
// and the explosions. With "still" (the player wants less motion) nothing drifts or flies; what was to follow a flight happens at once.
var AsteroidSpace = (function () {
    var ROCK = "images/asteroids/rock.webp";

    function AsteroidSpace(back, front, still) {
        var that = this;
        this.back = back;
        this.front = front;
        this.still = still;
        this.rocks = [];
        this.flying = [];
        this.sparks = [];
        this.image = new Image();
        this.image.onload = function () { that.ready = true; that.draw(0); };
        this.image.src = ROCK;
        this.size();
        window.addEventListener("resize", function () { that.size(); that.draw(0); });
        if (!still) requestAnimationFrame(function (t) { that.last = t; that.tick(t); });
    }
    var S = AsteroidSpace.prototype;

    S.size = function () {
        var dpr = Math.min(2, window.devicePixelRatio || 1), that = this;
        this.wide = window.innerWidth;
        this.high = window.innerHeight;
        [this.back, this.front].forEach(function (c) {
            c.width = that.wide * dpr;
            c.height = that.high * dpr;
            c.getContext("2d").setTransform(dpr, 0, 0, dpr, 0, 0);
        });
    };
    /** As many rocks as this drift by from now on; new ones come in from the side. */
    S.crowd = function (n) {
        var first = !this.rocks.length, depth;
        while (this.rocks.length < n) {
            depth = Math.pow(Math.random(), 2.2);
            this.rocks.push({ depth: depth, x: first ? Math.random() * 1.2 - 0.1 : 1.05 + Math.random() * 0.5, y: Math.random(), size: 9 + depth * 88, turn: Math.random() * 6.3, spin: (Math.random() - 0.5) * 0.5, speed: 0.008 + depth * 0.045, shape: 0.72 + Math.random() * 0.4 });
        }
        this.rocks.length = n;
        this.rocks.sort(function (a, b) { return a.depth - b.depth; });
        if (this.still) this.draw(0);
    };
    S.tick = function (t) {
        var that = this, d = Math.min(0.05, (t - this.last) / 1000);
        this.last = t;
        if (!document.hidden) this.draw(d);
        requestAnimationFrame(function (n) { that.tick(n); });
    };
    S.rockAt = function (g, x, y, size, turn, shape, alpha) {
        g.save();
        g.globalAlpha = alpha;
        g.translate(x, y);
        g.rotate(turn);
        g.scale(1, shape);
        g.drawImage(this.image, -size / 2, -size / 2, size, size * this.image.height / this.image.width);
        g.restore();
    };
    S.draw = function (d) {
        var g = this.back.getContext("2d"), that = this;
        g.clearRect(0, 0, this.wide, this.high);
        if (this.ready) this.rocks.forEach(function (r) {
            r.x -= r.speed * d;
            r.turn += r.spin * d;
            if (r.x < -0.12) { r.x = 1.1; r.y = Math.random(); }
            that.rockAt(g, r.x * that.wide, r.y * that.high, r.size, r.turn, r.shape, 0.35 + 0.5 * r.depth);
        });
        g = this.front.getContext("2d");
        g.clearRect(0, 0, this.wide, this.high);
        this.flying = this.flying.filter(function (f) {
            f.at += d / f.time;
            if (f.at >= 1) { if (f.done) f.done(); return false; }
            f.draw(g, f.at);
            return true;
        });
        g.globalCompositeOperation = "lighter";
        this.sparks = this.sparks.filter(function (s) {
            s.life -= d;
            if (s.life <= 0) return false;
            s.x += s.vx * d;
            s.y += s.vy * d;
            s.vx *= 1 - 1.5 * d;
            s.vy *= 1 - 1.5 * d;
            g.globalAlpha = Math.min(1, s.life / s.full * 1.4);
            var r = s.size * (s.grows ? 1.6 - s.life / s.full : s.life / s.full), glow = g.createRadialGradient(s.x, s.y, 0, s.x, s.y, Math.max(1, r));
            glow.addColorStop(0, s.hot);
            glow.addColorStop(0.4, s.color);
            glow.addColorStop(1, "rgba(0,0,0,0)");
            g.fillStyle = glow;
            g.beginPath();
            g.arc(s.x, s.y, Math.max(1, r), 0, 6.3);
            g.fill();
            return true;
        });
        g.globalAlpha = 1;
        g.globalCompositeOperation = "source-over";
    };
    function middle(node) { var r = node.getBoundingClientRect(); return { x: r.left + r.width / 2, y: r.top + r.height / 2, wide: r.width, high: r.height }; }

    /** A rock comes from the far side of the field: into the ship, or close by it. */
    S.rock = function (ship, hits, then, large) {
        var that = this, to = middle(ship), size = Math.max(60, to.wide * (large ? 0.85 : 0.42)), way = to.x < this.wide / 2 ? 1 : -1;
        var from = { x: to.x + way * this.wide * 0.55, y: -size }, end = hits ? to : { x: to.x - way * this.wide * 0.3, y: to.y + to.high * 1.7 }, over = hits ? 0 : to.high * 0.75;
        if (this.still || !this.ready) { if (then) then(); return; }
        this.flying.push({ at: 0, time: hits ? 0.55 : 0.95, draw: function (g, k) {
            that.rockAt(g, from.x + (end.x - from.x) * k, from.y + (end.y - from.y) * k - over * Math.sin(k * Math.PI), size * (0.6 + 0.4 * k), k * 4 * way, 0.9, 1);
        }, done: hits ? function () { that.burst(ship, false); if (then) then(); } : null });
    };
    /** The mouth of the Space Slug closes: on the ship, or a moment too late. */
    S.jaws = function (ship, hits, then) {
        var that = this, at = middle(ship), wide = Math.max(170, at.wide * 1.05), deep = wide * 0.5, closed = false;
        if (this.still) { if (then) then(); return; }
        function jaw(g, way, gap) {
            var k, teeth = 7, step = wide / teeth;
            g.save();
            g.translate(at.x, at.y + way * gap);
            g.scale(1, way);
            g.beginPath();
            g.moveTo(-wide / 2, 0);
            for (k = 0; k < teeth; k++) {
                g.lineTo(-wide / 2 + step * (k + 0.5), -deep * (k % 2 ? 0.2 : 0.3));
                g.lineTo(-wide / 2 + step * (k + 1), 0);
            }
            g.fillStyle = "#efe4c8";
            g.fill();
            g.beginPath();
            g.moveTo(-wide * 0.56, -deep * 0.04);
            g.quadraticCurveTo(0, deep * 0.14, wide * 0.56, -deep * 0.04);
            g.bezierCurveTo(wide * 0.66, deep * 0.8, wide * 0.3, deep, 0, deep);
            g.bezierCurveTo(-wide * 0.3, deep, -wide * 0.66, deep * 0.8, -wide * 0.56, -deep * 0.04);
            var skin = g.createLinearGradient(0, 0, 0, deep);
            skin.addColorStop(0, "#8d5a52");
            skin.addColorStop(0.25, "#6f625a");
            skin.addColorStop(1, "#37322f");
            g.fillStyle = skin;
            g.fill();
            g.restore();
        }
        this.flying.push({ at: 0, time: 1, draw: function (g, k) {
            // opens wide, waits, snaps shut, and sinks back
            var gap = k < 0.55 ? 0.62 : k < 0.68 ? 0.62 * (1 - (k - 0.55) / 0.13) : 0;
            g.globalAlpha = k < 0.15 ? k / 0.15 : k > 0.85 ? (1 - k) / 0.15 : 1;
            jaw(g, 1, gap * wide * 0.75);
            jaw(g, -1, gap * wide * 0.75);
            g.globalAlpha = 1;
            if (k >= 0.68 && !closed) { closed = true; if (hits) { that.burst(ship, false); if (then) then(); } }
        } });
    };
    /** A shot from ship to ship. @param kind "missile", or the colour of a laser */
    S.bolt = function (shooter, target, hits, kind, then) {
        var that = this, from = middle(shooter), to = middle(target), way = to.x > from.x ? 1 : -1, missile = kind === "missile";
        if (this.still) { if (then) then(); return; }
        from.x += way * from.wide * 0.4;
        var end = hits ? to : { x: to.x + way * this.wide * 0.3, y: to.y - to.high * 1.1 }, far = Math.hypot(end.x - from.x, end.y - from.y) || 1, ux = (end.x - from.x) / far, uy = (end.y - from.y) / far;
        (missile ? [0] : [0, 0.09, 0.18]).forEach(function (late, n, all) {
            that.flying.push({ at: -late, time: missile ? 0.6 : 0.42, draw: function (g, k) {
                if (k < 0) return;
                var x = from.x + (end.x - from.x) * k, y = from.y + (end.y - from.y) * k + (missile ? -Math.sin(k * Math.PI) * 40 : (n - 1) * 9), long = missile ? 26 : 70;
                g.save();
                g.lineCap = "round";
                g.shadowColor = missile ? "#ff9a3c" : kind;
                g.shadowBlur = 16;
                g.strokeStyle = missile ? "#ffb367" : kind;
                g.lineWidth = missile ? 7 : 5;
                g.beginPath();
                g.moveTo(x - ux * long, y - uy * long);
                g.lineTo(x, y);
                g.stroke();
                g.strokeStyle = "#fff";
                g.lineWidth = 2;
                g.stroke();
                g.restore();
                if (missile) that.spark(x - ux * long, y - uy * long, 14, 0.35, "#8c8c94", "#ffd9a0", 20);
            }, done: n === all.length - 1 && hits ? function () { that.burst(target, false); if (then) then(); } : null });
        });
    };
    S.spark = function (x, y, size, life, color, hot, speed, grows) {
        var a = Math.random() * 6.3, v = speed * (0.3 + Math.random());
        this.sparks.push({ x: x, y: y, vx: Math.cos(a) * v, vy: Math.sin(a) * v, size: size, life: life, full: life, color: color, hot: hot, grows: grows });
    };
    /** An explosion on a ship; a large one is its end. */
    S.burst = function (ship, large) {
        var at = middle(ship), n = large ? 90 : 26, k, size = Math.max(40, at.wide * (large ? 0.3 : 0.12));
        if (this.still) return;
        this.spark(at.x, at.y, at.wide * (large ? 0.9 : 0.35), large ? 0.9 : 0.4, "#ff8a2a", "#fff6d8", 0, true);
        for (k = 0; k < n; k++)
            this.spark(at.x + (Math.random() - 0.5) * at.wide * 0.4, at.y + (Math.random() - 0.5) * at.high * 0.4, size * (0.15 + Math.random() * 0.6), (large ? 0.9 : 0.45) * (0.5 + Math.random()), k % 3 ? "#ff6a1a" : "#ffc14a", "#fff1c4", large ? 330 : 210);
    };
    return AsteroidSpace;
})();
