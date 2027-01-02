// The overworld of a story campaign (docs/story-campaign.md): a canvas with the camera on the walking token. The map, its
// tiles, speeds and places come from the server (GET /story/map). Tiles load as the camera comes near and are let go
// when it leaves; a tile that is missing shows as sand. The page (storyCampaign.js) gets to know what happens:
//   new StoryMap(box, map, {places, at, x, y, safe}, {onEnter(placeId), onStop(x, y), onPatrol(near, x, y, enemy)})
// It knows nothing about the story itself.
var StoryMap = (function () {
    var SAND = "#d9b36c";
    var KEYS = { ArrowLeft: "left", ArrowRight: "right", ArrowUp: "up", ArrowDown: "down", a: "left", d: "right", w: "up", s: "down" };
    var ROWS = { down: 0, up: 1, left: 2, right: 3 };

    function clamp(v, low, high) { return Math.max(low, Math.min(high, v)); }

    function isInside(x, y, area) {
        if (!area)
            return false;
        if (area.type === "rect")
            return x >= area.x && x <= area.x + area.w && y >= area.y && y <= area.y + area.h;
        var inside = false;
        for (var i = 0, j = area.points.length - 1; i < area.points.length; j = i++) {
            var a = area.points[i], b = area.points[j];
            if ((a[1] > y) !== (b[1] > y) && x < (b[0] - a[0]) * (y - a[1]) / (b[1] - a[1]) + a[0])
                inside = !inside;
        }
        return inside;
    }

    function toLine(x, y, a, b) {
        var vx = b.x - a.x, vy = b.y - a.y, t = clamp(((x - a.x) * vx + (y - a.y) * vy) / (vx * vx + vy * vy || 1), 0, 1);
        return Math.hypot(x - a.x - vx * t, y - a.y - vy * t);
    }

    /**
     * The quickest way over roads and trails, or straight across the sand: a list of points. A road is as much shorter as
     * one walks faster on it.
     */
    function route(map, isShown, from, to) {
        var dist = {}, before = {}, left = {}, id;
        for (id in map.places) {
            if (!isShown(id))
                continue;
            dist[id] = Math.hypot(map.places[id].x - from.x, map.places[id].y - from.y);
            left[id] = true;
        }
        var ways = {};
        function add(list, faster) {
            list.forEach(function (way) {
                var a = map.places[way[0]], b = map.places[way[1]];
                if (!isShown(way[0]) || !isShown(way[1]))
                    return;
                var cost = Math.hypot(a.x - b.x, a.y - b.y) / faster;
                (ways[way[0]] = ways[way[0]] || []).push([way[1], cost]);
                (ways[way[1]] = ways[way[1]] || []).push([way[0], cost]);
            });
        }
        add(map.roads, map.speed.road);
        add(map.trails, 1);
        for (;;) {
            var near = null;
            for (id in left)
                if (near === null || dist[id] < dist[near])
                    near = id;
            if (near === null)
                break;
            delete left[near];
            (ways[near] || []).forEach(function (way) {
                if (left[way[0]] && dist[near] + way[1] < dist[way[0]]) {
                    dist[way[0]] = dist[near] + way[1];
                    before[way[0]] = near;
                }
            });
        }
        var best = Math.hypot(to.x - from.x, to.y - from.y), last = null;
        for (id in dist) {
            var whole = dist[id] + Math.hypot(map.places[id].x - to.x, map.places[id].y - to.y);
            if (whole < best - 1) {
                best = whole;
                last = id;
            }
        }
        var points = [{ x: to.x, y: to.y }];
        for (; last; last = before[last])
            points.unshift({ x: map.places[last].x, y: map.places[last].y });
        return points;
    }

    function StoryMap(box, map, state, events) {
        var that = this;
        this.map = map;
        this.events = events;
        this.width = map.grid.cols * map.grid.tileWidth;
        this.height = map.grid.rows * map.grid.tileHeight;
        this.canvas = document.createElement("canvas");
        this.canvas.className = "st-canvas";
        this.canvas.tabIndex = 0;
        this.canvas.setAttribute("aria-label", "Map of Tatooine. Walk with the arrow keys, or choose a place from the list.");
        box.appendChild(this.canvas);
        this.pen = this.canvas.getContext("2d");
        this.tiles = {};
        this.token = new Image();
        this.token.src = StoryArt.url("token");
        this.keys = {};
        this.path = [];
        this.goal = null;
        this.asleep = false;
        this.gone = false;
        this.steps = 0;
        this.facing = "down";
        this.still = !!(window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches);
        this.lines = map.roads.map(function (way) { return [map.places[way[0]], map.places[way[1]]]; });
        this.rough = map.regions.filter(function (r) { return map.speed.rough_regions.indexOf(r.name) >= 0; });
        this.troopers = map.patrols.home.map(function (home) {
            return { x: home[0], y: home[1], tx: home[0], ty: home[1], wait: Math.random() * 2, home: home, enemy: home[2] };
        });
        this.update(state);
        var at = state.at && map.places[state.at];
        var start = state.x != null ? state : at && at.exitPoint || map.places.mos_eisley.exitPoint;
        this.x = start.x;
        this.y = start.y;
        this.latch = this.placeAt(this.x, this.y);
        this.resize = function () { that.measure(); };
        this.down = function (e) { that.key(e, true); };
        this.up = function (e) { that.key(e, false); };
        window.addEventListener("resize", this.resize);
        window.addEventListener("keydown", this.down);
        window.addEventListener("keyup", this.up);
        window.addEventListener("blur", this.blur = function () { that.keys = {}; });
        this.canvas.addEventListener("pointerdown", function (e) { that.point(e); });
        this.measure();
        this.camera(1);
        var last = null;
        (function frame(now) {
            if (that.gone)
                return;
            if (last !== null && now)
                that.move(Math.min(0.1, (now - last) / 1000));
            last = now || null;
            that.draw();
            window.requestAnimationFrame(frame);
        })();
    }

    StoryMap.route = route;
    StoryMap.isInside = isInside;

    /** What the campaign says now: which places are part of it, and whether patrols leave the player alone. */
    StoryMap.prototype.update = function (state) {
        this.places = state.places;
        this.safe = state.safe;
        this.mode = state.mode || "foot";
        this.grace = this.map.patrols.grace;
    };

    /** Hidden places are not on the map until the story reveals them. */
    StoryMap.prototype.isShown = function (id) {
        var place = this.map.places[id];
        return !!place && (!place.hidden || !!this.places[id]);
    };

    StoryMap.prototype.placeAt = function (x, y) {
        for (var id in this.map.places)
            if (this.map.places[id].enterable && this.isShown(id) && isInside(x, y, this.map.places[id].footprint))
                return id;
        return null;
    };

    StoryMap.prototype.measure = function () {
        var w = this.canvas.clientWidth || window.innerWidth, h = this.canvas.clientHeight || window.innerHeight;
        var sharp = Math.min(2, window.devicePixelRatio || 1);
        // As much map on any screen as 1280 x 720 shows, whatever its shape
        this.zoom = clamp(Math.sqrt(w * h / (1280 * 720)), 0.6, 1.8);
        this.canvas.width = Math.round(w * sharp);
        this.canvas.height = Math.round(h * sharp);
        this.scale = sharp * this.zoom;
        this.viewW = w / this.zoom;
        this.viewH = h / this.zoom;
    };

    StoryMap.prototype.camera = function (share) {
        var x = clamp(this.x - this.viewW / 2, 0, Math.max(0, this.width - this.viewW));
        var y = clamp(this.y - this.viewH / 2, 0, Math.max(0, this.height - this.viewH));
        this.camX = share >= 1 ? x : this.camX + (x - this.camX) * share;
        this.camY = share >= 1 ? y : this.camY + (y - this.camY) * share;
    };

    StoryMap.prototype.key = function (e, down) {
        var way = KEYS[e.key] || KEYS[String(e.key).toLowerCase()];
        if (!way || this.asleep || e.ctrlKey || e.altKey || e.metaKey || /^(INPUT|TEXTAREA|SELECT)$/.test((e.target || {}).tagName || "")) {
            if (way && !down)
                delete this.keys[way];
            return;
        }
        e.preventDefault();
        if (down) {
            this.keys[way] = true;
            this.path = [];
            this.goal = null;
        } else {
            delete this.keys[way];
            if (!Object.keys(this.keys).length)
                this.events.onStop(Math.round(this.x), Math.round(this.y));
        }
    };

    StoryMap.prototype.point = function (e) {
        // Clicks while it is walking to a place change nothing, so that a double click is one walk
        if (this.asleep || this.goal)
            return;
        var box = this.canvas.getBoundingClientRect();
        var x = (e.clientX - box.left) / this.zoom + this.camX, y = (e.clientY - box.top) / this.zoom + this.camY, id = this.placeAt(x, y);
        for (var other in this.map.places) {
            var label = this.map.places[other].labelAnchor;
            if (!id && label && this.map.places[other].enterable && this.isShown(other) && Math.abs(x - label.x) < 90 && Math.abs(y - label.y - 8) < 18)
                id = other;
        }
        if (id)
            this.walkTo(id);
        else
            this.go({ x: clamp(x, 0, this.width), y: clamp(y, 0, this.height) }, null);
    };

    StoryMap.prototype.walkTo = function (id) {
        if (this.asleep || this.goal)
            return;
        this.latch = null;
        this.go(this.map.places[id], id);
    };

    StoryMap.prototype.go = function (to, goal) {
        var that = this;
        this.goal = goal;
        this.path = route(this.map, function (id) { return that.isShown(id); }, this, to);
        if (!this.still)
            return;
        // Reduced motion: there at once. A patrol may still have been on the way.
        this.x = to.x;
        this.y = to.y;
        this.path = [];
        this.camera(1);
        if (!this.safe && Math.random() < 0.25)
            this.caught(this.troopers[Math.floor(Math.random() * this.troopers.length)]);
        else if (goal)
            this.enter(goal);
    };

    StoryMap.prototype.speed = function () {
        var map = this.map, x = this.x, y = this.y, on = 1;
        if (this.lines.some(function (way) { return toLine(x, y, way[0], way[1]) < map.speed.roadWidth; }))
            on = map.speed.road;
        else if (this.rough.some(function (r) { return isInside(x, y, { points: r.poly }); }))
            on = map.speed.rough;
        return map.speed.walk * on * (map.speed.modes[this.mode] || 1);
    };

    StoryMap.prototype.enter = function (id) {
        this.path = [];
        this.goal = null;
        this.keys = {};
        this.asleep = true;
        this.latch = id;
        var out = this.map.places[id].exitPoint;
        if (out) {
            this.x = out.x;
            this.y = out.y;
        }
        this.events.onEnter(id);
    };

    /** The nearest place of the story: a patrol is fought at its site. */
    StoryMap.prototype.near = function () {
        var best = null, from = 0;
        for (var id in this.places) {
            var place = this.map.places[id], d = place ? Math.hypot(place.x - this.x, place.y - this.y) : Infinity;
            if (best === null || d < from) {
                best = id;
                from = d;
            }
        }
        return best;
    };

    StoryMap.prototype.caught = function (by) {
        this.path = [];
        this.goal = null;
        this.keys = {};
        this.asleep = true;
        this.events.onPatrol(this.near(), Math.round(this.x), Math.round(this.y), by.enemy);
    };

    StoryMap.prototype.wake = function () {
        this.asleep = false;
        this.canvas.focus({ preventScroll: true });
    };

    StoryMap.prototype.move = function (dt) {
        this.camera(1 - Math.exp(-6 * dt));
        if (this.asleep)
            return;
        var step = this.speed() * dt, dx = (this.keys.right ? 1 : 0) - (this.keys.left ? 1 : 0), dy = (this.keys.down ? 1 : 0) - (this.keys.up ? 1 : 0);
        this.walking = false;
        if (this.path.length) {
            var to = this.path[0], far = Math.hypot(to.x - this.x, to.y - this.y);
            dx = (to.x - this.x) / (far || 1);
            dy = (to.y - this.y) / (far || 1);
            if (far <= step) {
                this.path.shift();
                step = far;
                if (!this.path.length && !this.goal)
                    this.events.onStop(Math.round(to.x), Math.round(to.y));
            }
        } else if (dx && dy) {
            dx *= Math.SQRT1_2;
            dy *= Math.SQRT1_2;
        }
        if (dx || dy) {
            this.walking = true;
            this.steps += dt;
            this.facing = Math.abs(dx) > Math.abs(dy) ? dx < 0 ? "left" : "right" : dy < 0 ? "up" : "down";
            this.x = clamp(this.x + dx * step, 0, this.width);
            this.y = clamp(this.y + dy * step, 0, this.height);
        }
        // Walking somewhere by a click passes other places by; on foot with the keys every place opens as it is touched
        var at = this.placeAt(this.x, this.y);
        if (this.latch && at !== this.latch)
            this.latch = null;
        if (at && at !== this.latch && (this.goal ? at === this.goal : !this.path.length && Object.keys(this.keys).length || !this.goal && !this.path.length)) {
            this.enter(at);
            return;
        }
        this.patrol(dt);
    };

    StoryMap.prototype.inPlace = function (x, y, margin) {
        for (var id in this.map.places) {
            var area = this.map.places[id].footprint;
            if (!area || !this.isShown(id))
                continue;
            if (area.type === "rect" ? x > area.x - margin && x < area.x + area.w + margin && y > area.y - margin && y < area.y + area.h + margin
                    : isInside(x, y, area) || Math.hypot(x - this.map.places[id].x, y - this.map.places[id].y) < 380)
                return true;
        }
        return false;
    };

    StoryMap.prototype.patrol = function (dt) {
        var that = this, p = this.map.patrols, hidden = this.safe || this.inPlace(this.x, this.y, p.margin / 2);
        if (!this.safe)
            this.grace = Math.max(0, this.grace - dt);
        for (var i = 0; i < this.troopers.length; i++) {
            var t = this.troopers[i], far = Math.hypot(this.x - t.x, this.y - t.y);
            t.chasing = !hidden && this.grace <= 0 && far < p.sight;
            if (t.chasing && far < p.touch) {
                this.caught(t);
                return;
            }
            var tx = t.chasing ? this.x : t.tx, ty = t.chasing ? this.y : t.ty, d = Math.hypot(tx - t.x, ty - t.y);
            if (d < 8) {
                t.wait -= dt;
                if (t.wait <= 0) {
                    t.wait = 1 + Math.random() * 2;
                    t.tx = t.home[0] + (Math.random() - 0.5) * 1100;
                    t.ty = t.home[1] + (Math.random() - 0.5) * 800;
                }
                continue;
            }
            var step = Math.min(d, (t.chasing ? p.chase : p.wander) * dt), nx = t.x + (tx - t.x) / d * step, ny = t.y + (ty - t.y) / d * step;
            if (that.inPlace(nx, ny, p.margin)) {
                t.tx = t.home[0];
                t.ty = t.home[1];
                if (that.inPlace(t.x, t.y, p.margin)) {
                    t.x = t.tx;
                    t.y = t.ty;
                }
            } else {
                t.left = nx < t.x;
                t.x = nx;
                t.y = ny;
            }
        }
    };

    // ---- drawing

    StoryMap.prototype.tile = function (row, col) {
        var art = this.map.art, key = "r" + row + "c" + col, tile = this.tiles[key];
        if (!tile) {
            tile = this.tiles[key] = { image: new Image(), here: false };
            tile.image.onload = function () { tile.here = true; };
            tile.image.src = art.overrides[key] || art.tiles + art.name.replace("{row}", row).replace("{col}", col);
        }
        tile.used = this.now;
        return tile;
    };

    StoryMap.prototype.draw = function () {
        var pen = this.pen, tw = this.map.grid.tileWidth, th = this.map.grid.tileHeight, scale = this.scale, that = this;
        this.now = (this.now || 0) + 1;
        pen.setTransform(1, 0, 0, 1, 0, 0);
        pen.fillStyle = SAND;
        pen.fillRect(0, 0, this.canvas.width, this.canvas.height);
        // Whole pixels for the camera and for each tile's edges: neighbours share an edge, so no seam can show
        var cx = Math.round(this.camX * scale), cy = Math.round(this.camY * scale);
        var col0 = Math.floor(this.camX / tw), col1 = Math.floor((this.camX + this.viewW) / tw);
        var row0 = Math.floor(this.camY / th), row1 = Math.floor((this.camY + this.viewH) / th);
        for (var row = row0 - 1; row <= row1 + 1; row++) {
            for (var col = col0 - 1; col <= col1 + 1; col++) {
                if (row < 0 || col < 0 || row >= this.map.grid.rows || col >= this.map.grid.cols)
                    continue;
                var tile = this.tile(row, col); // the ones around the screen load ahead
                if (!tile.here || row < row0 || row > row1 || col < col0 || col > col1)
                    continue;
                var x = Math.round(col * tw * scale), y = Math.round(row * th * scale);
                pen.drawImage(tile.image, x - cx, y - cy, Math.round((col + 1) * tw * scale) - x, Math.round((row + 1) * th * scale) - y);
            }
        }
        for (var key in this.tiles)
            if (this.now - this.tiles[key].used > 600)
                delete this.tiles[key];

        pen.setTransform(scale, 0, 0, scale, -cx, -cy);
        this.troopers.forEach(function (t) { that.drawTrooper(t); });
        this.drawToken();
        this.drawLabels();
    };

    StoryMap.prototype.drawLabels = function () {
        var pen = this.pen, size = 15 / Math.min(1, this.zoom);
        pen.textAlign = "center";
        pen.lineJoin = "round";
        for (var id in this.map.places) {
            var place = this.map.places[id], at = place.labelAnchor;
            if (!place.enterable || !at || !this.isShown(id) || at.x < this.camX - 150 || at.x > this.camX + this.viewW + 150 || at.y < this.camY - 40 || at.y > this.camY + this.viewH + 40)
                continue;
            var mine = !!this.places[id];
            pen.font = (mine ? "700 " : "500 ") + size + "px Inter, 'Segoe UI', Arial, sans-serif";
            pen.strokeStyle = "rgba(20, 12, 4, 0.85)";
            pen.lineWidth = 4;
            var name = mine ? this.places[id].name : place.name;
            pen.strokeText(name, at.x, at.y + 14);
            pen.fillStyle = id === this.target ? "#ffd75e" : mine ? "#fff6de" : "#d9ccb0";
            pen.fillText(name, at.x, at.y + 14);
            if (id === this.target) {
                // where the story goes on
                pen.beginPath();
                pen.moveTo(at.x, at.y + 24);
                pen.lineTo(at.x - 9, at.y + 38);
                pen.lineTo(at.x + 9, at.y + 38);
                pen.closePath();
                pen.stroke();
                pen.fill();
            }
        }
    };

    StoryMap.prototype.shadow = function (x, y, w) {
        this.pen.fillStyle = "rgba(0, 0, 0, 0.3)";
        this.pen.beginPath();
        this.pen.ellipse(x, y, w, w / 3, 0, 0, Math.PI * 2);
        this.pen.fill();
    };

    StoryMap.prototype.drawToken = function () {
        var tall = this.map.token.height * 68 / 64, wide = tall * 48 / 68;
        this.shadow(this.x, this.y, 11);
        if (!this.token.naturalWidth)
            return;
        var w = this.token.naturalWidth / 4, h = this.token.naturalHeight / 4, frame = this.walking ? Math.floor(this.steps * 8) % 4 : 1;
        this.pen.drawImage(this.token, frame * w, ROWS[this.facing] * h, w, h, this.x - wide / 2, this.y - tall * 0.955, wide, tall);
    };

    /** Body, head, and what they ride, if anything. */
    var LOOKS = {
        troopers: { name: "Stormtroopers", body: "#f1efe6", head: "#f1efe6" },
        patrol: { name: "Sandtroopers", body: "#f1efe6", head: "#f1efe6", mount: "#6f6a4c" },
        raiders: { name: "Tusken Raiders", body: "#a9875a", head: "#c9b48c" },
        thugs: { name: "Thugs", body: "#4a4f63", head: "#4f8a5b" },
        hunters: { name: "Bounty hunters", body: "#5a3a2c", head: "#8a8f4a" }
    };

    /** An enemy, drawn: a stand-in until there are pictures of them this small. */
    StoryMap.prototype.drawTrooper = function (t) {
        var pen = this.pen, look = LOOKS[t.enemy] || LOOKS.troopers;
        this.shadow(t.x, t.y, look.mount ? 26 : 17);
        pen.save();
        pen.translate(t.x, t.y);
        pen.scale(t.left ? -1.7 : 1.7, 1.7);
        if (look.mount) {
            pen.fillStyle = look.mount;
            pen.beginPath();
            pen.ellipse(0, -9, 16, 7, 0, 0, Math.PI * 2);
            pen.ellipse(17, -14, 6, 4, -0.4, 0, Math.PI * 2);
            pen.fill();
            pen.fillRect(-10, -6, 4, 6);
            pen.fillRect(7, -6, 4, 6);
        } else {
            pen.translate(0, 6);
            pen.fillStyle = "#2b2118";
            pen.fillRect(-4, -13, 3, 7);
            pen.fillRect(1, -13, 3, 7);
        }
        pen.fillStyle = look.body;
        pen.fillRect(-5, -26, 10, 14);
        pen.fillStyle = look.head;
        pen.beginPath();
        pen.arc(0, -28, 5, 0, Math.PI * 2);
        pen.fill();
        pen.fillStyle = "#1c1c1c";
        pen.fillRect(0, -29, 5, 2);
        pen.restore();
        if (t.chasing) {
            pen.fillStyle = "#ff5a3c";
            pen.font = "700 20px Inter, Arial, sans-serif";
            pen.textAlign = "center";
            pen.fillText("!", t.x, t.y - 64);
        }
        pen.font = "600 15px Inter, Arial, sans-serif";
        pen.textAlign = "center";
        pen.lineWidth = 4;
        pen.strokeStyle = "rgba(20, 12, 6, 0.85)";
        pen.strokeText(look.name, t.x, t.y + 24);
        pen.fillStyle = "#ffe9c4";
        pen.fillText(look.name, t.x, t.y + 24);
    };

    StoryMap.prototype.remove = function () {
        this.gone = true;
        window.removeEventListener("resize", this.resize);
        window.removeEventListener("keydown", this.down);
        window.removeEventListener("keyup", this.up);
        window.removeEventListener("blur", this.blur);
        if (this.canvas.parentNode)
            this.canvas.parentNode.removeChild(this.canvas);
    };

    return StoryMap;
})();
