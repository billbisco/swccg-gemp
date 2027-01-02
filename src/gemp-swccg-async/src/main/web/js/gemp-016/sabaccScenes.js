// Scenes for the Sabacc campaign's playable prologue (ticket 1802; Bill, 25 Dec 2026). Data-driven: a scene
// is a list of beats from prologue.json, played one after another over the whole screen. A beat may have:
//   bg          a background (a path, or "card:<blueprintId>" for a card's picture)
//   transition  how the background arrives: "cut" (default), "fade", "transform" (a red flash and a shake: Lando
//               turning to the Dark side), "eyelid" (black, opening from the middle, like waking up), "flash"
//   means       what an alien's line (text) says, shown under it; also in a stage's `say`
//   speaker, portrait, text    a line of dialogue. The portrait is the speaker's picture (the art cut out of the card,
//               never the card itself: Bill, 25 Dec 2026), shown large in the middle with the dialogue box below it.
//               It stays on screen, dimmed, while the player answers, until someone else speaks or the place changes
//   cast        up to 3 people side by side: [{name, portrait}, …]; the one named as speaker is lit, the others
//               dimmed (the Dark Side Lobot and two troopers walking you to the landing platform)
//   stake       {image, label, credits}: something slides onto the table and a credits counter fills
//   travel      {from, to, label}: the first picture shrinks away, the second grows in
//   parked      a flight's name: its first moment as the place (the craft standing on its landing platform);
//               "<name>:end" is its last moment. After a flight its last moment stays anyway, until a beat has a bg
//               without naming it here (such a bg is what stays on the page when the scene is over)
//   flight      a flight's name (or the flight itself): flies it, then goes on by itself; see "Flights" below. With a bg
//               and a transition of its own the flight is already under way as, say, the eyelids open
//   cut         a picture that fills the whole screen for a moment (what you think of: a face, your ship), fading in over
//               the place and out again at the next beat without one; the people step back. caption: a line under it;
//               focus: the % of its width kept in view on a narrow screen
//   toss        {credits, images, to: [x, y], from: [x, y]}: a few credits thrown into the sand in front of you, bouncing,
//               with "+50 credits" under them (x, y: % of the screen). They lie there until the next bg or cut. Its sound
//               is timed to the first one landing
//   purse       {from, to}: a small credits counter at the top that runs up (or down); gone at the next beat without one
//   sound       a sound effect (path), played once as the beat starts (with a flight: as it takes off), at the volume and
//               mute of the music; it fades when the beat is over early
//   aside       true: the people stand small at the sides, so the place between them stays clear and sharp
//   effect      "shake" or "flash" on top of the rest
//   hand        blueprint ids of a face-up sabacc hand, shown beneath the people; total is the line under them
//   loss        true: the hand flashes red
//   dud         true: the losing-hand dud, at the music's volume
//   wash        "red": the background stays slightly red until a later beat leaves wash out
//   music       a track to switch to (path); the volume and mute are the table's (kept in this browser)
//   hold        milliseconds to wait, then go on without a click (a click still goes on at once)
// A beat with text waits for a click (or Enter/Space); one without text goes on by itself once its animation ends.
// "{ship}" (or any {name} in opts.vars) in a beat's text or caption is replaced (the ship's fixed name).
// Skip (always shown when the page allows it) leaves the whole prologue.
//
// Flights: a journey as one unbroken shot (ticket 1802, point 7), from layered pictures that the camera moves
// past while the craft stays in view. A scene keeps its flights by name in "flights"; any journey can be one (Bespin to
// Tatooine, into the Death Star on a tractor beam, down to Yavin 4). A click or Enter jumps to the flight's end; with
// prefers-reduced-motion it's a few still pictures that fade into each other. A flight has:
//   craft       {image, wing, gear, size, hinge, engine: [x, y], start: pose}: the craft cut out of its picture. Wing (the
//               near one, folding up about the line `hinge` % down) and gear (the landing skids) are optional pictures
//               on the same canvas; engine is where its exhaust glows, in % of the canvas, and flare how large (1).
//               shadow: [left, top, width, height], where its shadow lies when it stands on its gear, in % of the canvas.
//               A journey without a craft leaves craft out
//   bright      true: daylight, so the corners of the screen stay light
//   stages      [{ms, craft: pose, stars, warp, shake, still, sound, say: {speaker, text, delay, ms}, layers: […]}, …], one after
//               another. The craft's pose, stars (0-1), warp (0-1, stars drawn out into streaks) and shake (pixels) are
//               where they stand at the stage's end; anything left out stays as it was, and all of it glides through the
//               stages without stopping. still: the moment (ms into the stage) shown instead with reduced motion
//   pose        {x, y, scale, tilt, wing: 0 folded up - 1 down, gear: 0-1, glow: 0-1 (rear engines), lift: 0-1 (the glow
//               below), opacity}. x and y are % of the screen from its middle, tilt degrees (over 0 lifts a nose on the left)
//   layer       a picture (image) or a colour or gradient (fill), alive from the start of its stage plus `delay` to the
//               stage's end plus `stay` (ms); `in` and `out`: how long it fades. It covers the screen (`focus`: the % of its
//               width kept in view on a narrow one), or has a `size` in % of the screen's mean side (`ratio`: a fill's
//               height / width). path: [{at, x, y, scale, tilt, opacity, haze}, …], `at` in ms of its life; front: before
//               the craft. frames: {images, ms} instead of image: pictures shown in turn (someone walking). haze: 0-1, how
//               much hot air makes it waver
//   layer.puffs for clouds streaming past: {images, count, size: [far, near], ms: [slow, fast], angle (degrees the clouds
//               move to, 0 right, 90 down), opacity, seed}; the near ones are bigger, faster and in front of the craft
var SabaccScenes = (function () {
    var VOLUME_KEY = "sabaccVolume", MUTED_KEY = "sabaccMuted";

    function resolve(src) {
        if (!src)
            return null;
        src = String(src);
        if (src.indexOf("card:") === 0) {
            var id = src.substring(5);
            if (typeof Card !== "undefined" && Card.getImageUrl) {
                return Card.getImageUrl(id) || null;
            }
            return null;
        }
        return src;
    }

    // A track that isn't there yet (the prologue's CC0 music before it's added) or a blocked autoplay plays silence
    function quiet(p) {
        if (p && p.catch)
            p.catch(function () { /* silence */ });
    }

    // ---- music: one track at a time, at the volume the tables use
    var Music = {
        audio: null,
        src: null,
        level: function () {
            var volume = 100, muted = false;
            try {
                var saved = window.localStorage.getItem(VOLUME_KEY);
                if (saved !== null && !isNaN(parseInt(saved, 10)))
                    volume = Math.max(0, Math.min(100, parseInt(saved, 10)));
                muted = window.localStorage.getItem(MUTED_KEY) === "1";
            } catch (e) { /* storage off */ }
            return muted ? 0 : volume;
        },
        play: function (src) {
            if (!src)
                return;
            if (!this.audio) {
                this.audio = new Audio();
                this.audio.loop = true;
            }
            if (this.src !== src) {
                this.src = src;
                this.audio.src = src;
            }
            this.audio.volume = this.level() / 100;
            if (this.level() === 0) {
                this.audio.pause();
                return;
            }
            var audio = this.audio;
            var p = audio.play();
            if (p && p.then)
                p.then(null, function () {
                    // the browser waits for a click before it plays sound
                    $(document).one("click keydown", function () { if (Music.level() > 0) quiet(audio.play()); });
                });
        },
        toggle: function () {
            var on = this.level() > 0;
            try {
                window.localStorage.setItem(MUTED_KEY, on ? "1" : "0");
                if (!on && window.localStorage.getItem(VOLUME_KEY) === "0")
                    window.localStorage.setItem(VOLUME_KEY, "100");
            } catch (e) { /* storage off */ }
            if (this.audio) {
                this.audio.volume = this.level() / 100;
                if (this.level() === 0)
                    this.audio.pause();
                else if (this.src)
                    quiet(this.audio.play());
            }
            return this.level() > 0;
        },
        stop: function () {
            if (this.audio)
                this.audio.pause();
        }
    };

    // ---- sound effects: played once, at the music's volume (its slider and mute), loaded ahead
    var Sounds = {
        ready: {},
        playing: [],
        load: function (src) {
            if (src && !this.ready[src]) {
                var audio = this.ready[src] = new Audio();
                audio.preload = "auto";
                audio.src = src;
            }
            return this.ready[src];
        },
        play: function (src) {
            if (!src || Music.level() === 0)
                return;
            var audio = this.load(src);
            audio.volume = Music.level() / 100;
            try { audio.currentTime = 0; } catch (e) { /* not loaded yet: it starts at 0 anyway */ }
            if (this.playing.indexOf(audio) < 0)
                this.playing.push(audio);
            quiet(audio.play());
        },
        /** Follows the mute button. */
        level: function () {
            $.each(this.playing, function () { this.volume = Music.level() / 100; });
        },
        /** Whatever still sounds dies away. */
        fade: function () {
            $.each(this.playing.splice(0), function (i, audio) {
                (function down() {
                    if (audio.paused || audio.ended || Sounds.playing.indexOf(audio) >= 0)
                        return;
                    if (audio.volume <= 0.05) {
                        audio.pause();
                        return;
                    }
                    audio.volume = Math.max(0, audio.volume - 0.05 * Math.max(0.3, Music.level() / 100));
                    setTimeout(down, 35);
                })();
            });
        }
    };

    function fill(text, vars) {
        if (text == null)
            return text;
        return String(text).replace(/\{(\w+)\}/g, function (all, key) {
            return vars && vars[key] != null ? String(vars[key]) : all;
        });
    }

    function el(tag, cls) {
        return $("<" + tag + "></" + tag + ">").addClass(cls || "");
    }

    // ---- flights
    var REDUCED = "(prefers-reduced-motion: reduce)";
    var POSE = { x: 0, y: 0, scale: 1, tilt: 0, wing: 1, gear: 0, glow: 0, lift: 0, opacity: 1 };

    function reducedMotion() {
        return !!(window.matchMedia && window.matchMedia(REDUCED).matches);
    }

    function clamp(v) {
        return v < 0 ? 0 : v > 1 ? 1 : v;
    }

    /** A smooth line through [[time, value], …] that never overshoots (a monotone cubic), so nothing jerks or stops at a key. */
    function curve(keys) {
        var n = keys.length, slope = [], tangent = [], i;
        for (i = 0; i < n - 1; i++)
            slope.push((keys[i + 1][1] - keys[i][1]) / Math.max(1, keys[i + 1][0] - keys[i][0]));
        for (i = 0; i < n; i++) {
            if (i === 0 || i === n - 1 || slope[i - 1] * slope[i] <= 0)
                tangent.push(0);
            else
                tangent.push(2 * slope[i - 1] * slope[i] / (slope[i - 1] + slope[i]));
        }
        return function (t) {
            if (t <= keys[0][0])
                return keys[0][1];
            for (var k = 0; k < n - 1; k++) {
                var from = keys[k], to = keys[k + 1];
                if (t < to[0]) {
                    var h = to[0] - from[0], u = (t - from[0]) / h, u2 = u * u, u3 = u2 * u;
                    return (2 * u3 - 3 * u2 + 1) * from[1] + (u3 - 2 * u2 + u) * h * tangent[k]
                        + (3 * u2 - 2 * u3) * to[1] + (u3 - u2) * h * tangent[k + 1];
                }
            }
            return keys[n - 1][1];
        };
    }

    /** Curves for these names from key frames {at, name: value, …}; a name a key leaves out has no key there. */
    function curves(frames, defaults) {
        var out = {};
        $.each(defaults, function (name, start) {
            var keys = [];
            $.each(frames, function (i, f) {
                if (typeof f[name] === "number")
                    keys.push([f.at || 0, f[name]]);
            });
            out[name] = curve(keys.length ? keys : [[0, start]]);
        });
        return out;
    }

    /** Numbers that look random but are the same every time. */
    function dice(seed) {
        var s = (seed || 1) * 48271 % 2147483647;
        return function () {
            s = s * 48271 % 2147483647;
            return s / 2147483647;
        };
    }

    function flightPictures(flight) {
        var craft = flight.craft || {}, all = [craft.image, craft.wing, craft.gear];
        $.each(flight.stages || [], function (i, stage) {
            $.each(stage.layers || [], function (j, layer) {
                all.push(layer.image);
                if (layer.puffs)
                    all = all.concat(layer.puffs.images);
                if (layer.frames)
                    all = all.concat(layer.frames.images);
            });
        });
        return all.filter(function (src, i) { return src && all.indexOf(src) === i; });
    }

    var pictures = {};

    /** Has a picture ready before it is needed. */
    function preload(src) {
        var img = pictures[src];
        if (!img && src) {
            img = pictures[src] = new Image();
            img.src = resolve(src);
        }
        return img;
    }

    /** Loads a flight's pictures ahead of time; calls ready() once they are here (or after 6 seconds without them). */
    function loadFlight(flight, ready) {
        var list = flightPictures(flight), left = list.length, called = false;
        function finished() {
            if (!called && ready) {
                called = true;
                ready();
            }
        }
        function one() {
            if (--left <= 0)
                finished();
        }
        if (!left)
            finished();
        $.each(list, function (i, src) {
            var img = preload(src);
            if (img.decode)
                img.decode().then(one, one);
            else if (img.complete)
                one();
            else
                $(img).one("load error", one);
        });
        setTimeout(finished, 6000);
    }

    /**
     * Builds a flight in `box`. render(t) draws its moment t (ms): the picture depends on t alone, so it can be stepped
     * and tested. Each frame changes transforms and opacities (and one canvas of stars), never the layout.
     */
    function buildFlight(flight, box) {
        var W = 0, H = 0, mean = 0, items = [], starts = [], length = 0;
        var stages = flight.stages || [], craft = flight.craft || {};
        $.each(stages, function (i, stage) { starts.push(length); length += stage.ms; });
        var back = el("div", "ss-flight-layers"), front = el("div", "ss-flight-layers");
        var canvas = $("<canvas class='ss-flight-stars'></canvas>")[0], pen = canvas.getContext("2d");
        var world = el("div", "ss-flight-world").append(back);

        function picture(src, cls) {
            return $("<img alt='' draggable='false'>").addClass(cls || "").attr("src", resolve(src));
        }

        function add(layer, start, end, path) {
            var node = layer.image ? picture(layer.image) : el("div").css("background", layer.fill || "none"), frames = null;
            if (layer.frames)
                frames = $.map(layer.frames.images, function (src) { return picture(src, "ss-flight-frame").appendTo(node)[0]; });
            node.addClass("ss-flight-layer").css("visibility", "hidden");
            (layer.front ? front : back).append(node);
            items.push({ layer: layer, node: node[0], start: start, end: end, shown: false, frames: frames, frame: -1,
                at: curves(path || layer.path || [], { x: 0, y: 0, scale: 1, tilt: 0, opacity: 1, haze: 0 }) });
        }

        function addPuffs(layer, start, end) {
            var p = layer.puffs, roll = dice(p.seed), dir = (p.angle || 0) * Math.PI / 180;
            for (var i = 0; i < p.count; i++) {
                var near = (i + roll()) / p.count;   // 0 far, 1 near
                var ms = p.ms[0] + (p.ms[1] - p.ms[0]) * near;
                var size = p.size[0] + (p.size[1] - p.size[0]) * near;
                var from = start + Math.max(0, end - start - ms) * ((i * 0.618 + roll() * 0.2) % 1);
                var across = (roll() - 0.5) * 120, far = 75 + size * 0.7;
                var x = Math.cos(dir), y = Math.sin(dir);
                add({ image: p.images[i % p.images.length], size: size, front: near > 0.55, in: ms * 0.18, out: ms * 0.18 }, from, from + ms, [
                    { at: 0, x: -x * far - y * across, y: -y * far + x * across, scale: 0.9, tilt: (roll() - 0.5) * 30, opacity: p.opacity || 1 },
                    { at: ms, x: x * far - y * across, y: y * far + x * across, scale: 1.15 }]);
            }
        }

        $.each(stages, function (i, stage) {
            $.each(stage.layers || [], function (j, layer) {
                var start = starts[i] + (layer.delay || 0), end = starts[i] + stage.ms + (layer.stay || 0);
                if (layer.puffs)
                    addPuffs(layer, start, end);
                else
                    add(layer, start, end);
            });
        });

        // the craft: its far parts, the glow of its engines, the near wing
        var ship = el("div", "ss-craft"), lift = el("div", "ss-craft-lift"), shadow = el("div", "ss-craft-shadow"), glow = el("div", "ss-craft-glow"), wing = null, gear = null;
        var hinge = craft.hinge || 50, engine = craft.engine || [100, 50];
        if (craft.shadow)
            shadow.css({ left: craft.shadow[0] + "%", top: craft.shadow[1] + "%", width: craft.shadow[2] + "%", height: craft.shadow[3] + "%" });
        ship.append(shadow);
        ship.append(lift);
        if (craft.gear)
            ship.append(gear = picture(craft.gear).css("transform-origin", "50% 60%"));
        ship.append(glow.css({ left: engine[0] + "%", top: engine[1] + "%" }));
        if (craft.image)
            ship.append(picture(craft.image));
        if (craft.wing)
            ship.append(wing = picture(craft.wing).css("transform-origin", "50% " + hinge + "%"));
        if (craft.image)
            world.append(ship);
        world.append(front);
        box.append(canvas).append(world);

        var frames = [$.extend({ at: 0 }, POSE, craft.start)], sky = [{ at: 0, stars: 0, warp: 0, shake: 0 }];
        $.each(stages, function (i, stage) {
            var at = starts[i] + stage.ms;
            frames.push($.extend({}, frames[frames.length - 1], stage.craft, { at: at }));
            sky.push($.extend({}, sky[sky.length - 1], { at: at }, typeof stage.stars === "number" ? { stars: stage.stars } : {},
                typeof stage.warp === "number" ? { warp: stage.warp } : {}, { shake: stage.shake || 0 }));
        });
        var pose = curves(frames, POSE), air = curves(sky, { stars: 0, warp: 0, shake: 0 });

        // how far the stars have streamed by each moment (they race in hyperspace)
        var STEP = 20, flown = [0], roll = dice(11), stars = [], i;
        for (i = 1; i <= length / STEP + 1; i++)
            flown.push(flown[i - 1] + STEP / 1000 * (0.035 + 2.6 * Math.pow(air.warp(i * STEP), 2)));
        for (i = 0; i < 380; i++)
            stars.push({ angle: (roll() - 0.5) * 1.9, far: roll(), depth: 0.25 + 0.75 * roll(), size: 1 + 1.9 * Math.pow(roll(), 3), blue: roll() });

        function measure() {
            W = box[0].clientWidth || window.innerWidth;
            H = box[0].clientHeight || window.innerHeight;
            mean = Math.sqrt(W * H);
            var sharp = Math.min(window.devicePixelRatio || 1, 1.5);
            canvas.width = Math.round(W * sharp);
            canvas.height = Math.round(H * sharp);
            pen.setTransform(sharp, 0, 0, sharp, 0, 0);
            $.each(items, function () {
                var l = this.layer, w = W * 1.04, h = H * 1.04, x = 0;   // a little over, for the shake
                var ratio = l.ratio || 1, img = pictures[l.image || (l.frames && l.frames.images[0])];
                if (img && img.naturalWidth)
                    ratio = img.naturalHeight / img.naturalWidth;
                if (l.size) {
                    w = mean * l.size / 100;
                    h = w * ratio;
                } else if (l.image) {
                    w = Math.max(W, H / ratio) * 1.02;
                    h = w * ratio;
                    x = Math.max(-(w - W) / 2, Math.min((w - W) / 2, (0.5 - (typeof l.focus === "number" ? l.focus : 50) / 100) * w));
                }
                this.shift = x;
                $(this.node).css({ width: w, height: h, marginLeft: -w / 2, marginTop: -h / 2 });
            });
            var size = mean * (craft.size || 36) / 100;
            ship.css({ width: size, height: size * (craft.ratio || 1), marginLeft: -size / 2, marginTop: -size * (craft.ratio || 1) / 2 });
        }

        function drawStars(t) {
            var shine = air.stars(t), warp = air.warp(t);
            pen.clearRect(0, 0, W, H);
            if (shine <= 0.01)
                return;
            // they stream away from a point far ahead of the nose, on the left
            var ox = -0.35 * W, oy = 0.42 * H, reach = 1.5 * W + 0.4 * H;
            var gone = flown[Math.min(flown.length - 1, Math.max(0, Math.round(t / STEP)))];
            pen.lineCap = "round";
            for (var i = 0; i < stars.length; i++) {
                var s = stars[i], r = ((s.far + gone * s.depth) % 1) * reach, c = Math.cos(s.angle), n = Math.sin(s.angle);
                var len = 0.6 + warp * warp * s.depth * 0.55 * W;
                pen.globalAlpha = shine * (0.45 + 0.55 * s.depth) * Math.min(1, (1 - r / reach) * 6);
                pen.strokeStyle = s.blue < 0.25 + 0.5 * warp ? "#bcd4ff" : "#fff8ea";
                pen.lineWidth = s.size * (1 + warp * 0.9);
                pen.beginPath();
                pen.moveTo(ox + c * r, oy + n * r);
                pen.lineTo(ox + c * (r + len), oy + n * (r + len));
                pen.stroke();
            }
            pen.globalAlpha = 1;
        }

        function put(node, x, y, scale, tilt, more) {
            node.style.transform = "translate3d(" + x.toFixed(2) + "px," + y.toFixed(2) + "px,0) rotate(" + tilt.toFixed(3) + "deg) scale(" + scale.toFixed(5) + ")" + (more || "");
        }

        function render(t) {
            t = Math.max(0, Math.min(length, t));
            for (var i = 0; i < items.length; i++) {
                var it = items[i], l = it.layer, age = t - it.start, on = t >= it.start && t <= it.end;
                var seen = on ? Math.min(l.in ? clamp(age / l.in) : 1, l.out ? clamp((it.end - t) / l.out) : 1) * it.at.opacity(age) : 0;
                if (on !== it.shown) {
                    it.shown = on;
                    it.node.style.visibility = on ? "visible" : "hidden";
                }
                if (!on)
                    continue;
                it.node.style.opacity = seen.toFixed(3);
                if (it.frames) {
                    var frame = Math.floor(age / l.frames.ms) % it.frames.length;
                    if (frame !== it.frame) {
                        it.frame = frame;
                        for (var k = 0; k < it.frames.length; k++)
                            it.frames[k].style.visibility = k === frame ? "inherit" : "hidden";
                    }
                }
                var haze = it.at.haze(age), waver = "";
                if (haze > 0.01)
                    waver = " skewX(" + (haze * 7 * Math.sin(t / 140)).toFixed(2) + "deg) scale(" + (1 + haze * 0.16 * Math.sin(t / 210 + 1)).toFixed(3) + "," + (1 + haze * 0.05 * Math.sin(t / 95)).toFixed(3) + ")";
                put(it.node, it.at.x(age) / 100 * W + it.shift, it.at.y(age) / 100 * H, it.at.scale(age), it.at.tilt(age), waver);
            }
            var shake = air.shake(t), jx = shake * (Math.sin(t * 0.071) + Math.sin(t * 0.113)) / 2, jy = shake * (Math.sin(t * 0.083 + 1) + Math.sin(t * 0.137)) / 2;
            world[0].style.transform = "translate3d(" + jx.toFixed(2) + "px," + jy.toFixed(2) + "px,0)";
            // it drifts a little while it flies, never quite still
            var free = 1 - pose.gear(t), flicker = 0.88 + 0.12 * Math.sin(t * 0.05) * Math.sin(t * 0.031);
            put(ship[0], pose.x(t) / 100 * W + free * Math.sin(t / 900) * mean * 0.006, pose.y(t) / 100 * H + free * Math.sin(t / 640 + 1) * mean * 0.007,
                pose.scale(t), pose.tilt(t) + free * Math.sin(t / 760) * 1.3);
            ship[0].style.opacity = pose.opacity(t).toFixed(3);
            if (wing)
                wing[0].style.transform = "scaleY(" + (1.92 * pose.wing(t) - 0.92).toFixed(4) + ")";
            if (gear)
                gear[0].style.transform = "scaleY(" + Math.max(0.001, pose.gear(t)).toFixed(4) + ")";
            // on its skids it casts a shadow, gone as it leaves the ground
            shadow[0].style.opacity = Math.pow(clamp(pose.gear(t)), 4).toFixed(3);
            glow[0].style.opacity = (pose.glow(t) * flicker).toFixed(3);
            glow[0].style.transform = "scale(" + (craft.flare || 1) * (0.55 + 0.45 * pose.glow(t) * flicker) + ")";
            lift[0].style.opacity = (pose.lift(t) * flicker).toFixed(3);
            drawStars(t);
        }

        measure();
        return { length: length, starts: starts, stages: stages, render: render, measure: measure, box: box };
    }

    /**
     * Plays a scene. opts: onDone() when the last beat is over; onBeat(at, count) as each starts; onSkip() for the Skip
     * button (left out: no Skip); skipLabel; music (a track to start with). Returns {finish(skipped), pause(t)}: pause
     * holds the running flight at that moment (ms) and returns its length, for tests and for tuning.
     */
    function play(scene, opts) {
        opts = opts || {};
        var beats = (scene && scene.beats) || [];
        var root = el("div", "ss-overlay").attr("role", "dialog").attr("aria-modal", "true");
        var bgA = el("div", "ss-bg ss-bg-on"), bgB = el("div", "ss-bg");
        var flash = el("div", "ss-flash"), lids = el("div", "ss-lids").append(el("div", "ss-lid ss-lid-top")).append(el("div", "ss-lid ss-lid-bottom"));
        var stage = el("div", "ss-stage");
        var castRow = el("div", "ss-cast"), cuts = el("div", "ss-cuts"), sand = el("div", "ss-tossed");
        var handRow = el("div", "ss-hand").hide();
        var purse = el("div", "ss-purse").attr("aria-live", "off").append(el("span", "ss-purse-label").text("Your purse")).append(el("span", "ss-purse-sum"));
        var sky = el("div", "ss-flight"), subtitle = el("div", "ss-subtitle").attr("aria-live", "polite");
        var vars = opts.vars || {};
        var dialog = el("div", "ss-dialog").hide();
        var who = el("div", "ss-who"), text = el("div", "ss-text"), means = el("div", "ss-means");
        dialog.append(el("div", "ss-words").append(who).append(text).append(means)).append(el("div", "ss-next").text("Next \u203a"));
        var top = el("div", "ss-top");
        var sound = $("<button type='button' class='ss-sound'></button>");
        var paint = function () { sound.text(Music.level() > 0 ? "Sound on" : "Sound off"); };
        paint();
        sound.bind("click", function (e) { e.stopPropagation(); Music.toggle(); Sounds.level(); paint(); });
        top.append(sound);
        if (opts.onSkip) {
            var skip = $("<button type='button' class='ss-skip'></button>").text(opts.skipLabel || "Skip prologue");
            skip.bind("click", function (e) {
                e.stopPropagation();
                finish(true);
            });
            top.append(skip);
        }
        root.append(bgA).append(bgB).append(sky).append(sand).append(castRow).append(handRow).append(stage).append(cuts).append(purse).append(flash).append(lids).append(dialog).append(subtitle).append(top);
        $("body").append(root).addClass("ss-playing");
        // The keyboard is the scene's now: a button of the table beneath that was used last must not take Enter from it
        root.attr("tabindex", "-1").css("outline", "none")[0].focus({ preventScroll: true });
        if (opts.music || scene.music)
            Music.play(scene.music || opts.music);

        var at = -1, waiting = false, holding = 0, timer = null, done = false;
        var front = bgA, back = bgB;
        var flights = scene.flights || {}, air = null, airOf = null, flying = null;
        // the pictures of the scene's journeys load while the first lines are spoken
        $.each(flights, function (name, flight) {
            loadFlight(flight);
            $.each(flight.stages || [], function () { Sounds.load(this.sound); });
        });
        $.each(beats, function () {
            preload(this.bg);
            preload(this.cut);
            preload(this.portrait);
            $.each(this.hand || [], function (i, id) {
                if (typeof Card !== "undefined" && Card.getImageUrl)
                    preload(Card.getImageUrl(id));
            });
            Sounds.load(this.sound);
            $.each((this.toss && this.toss.images) || [], function (i, src) { preload(src); });
        });
        $(window).bind("resize.ss", function () {
            if (air) {
                air.measure();
                air.render(flying ? flying.t : 0);
            }
        });

        function finish(skipped) {
            if (done)
                return;
            done = true;
            clearTimeout(timer);
            $(document).unbind("keydown.ss");
            $(window).unbind("resize.ss");
            if (flying)
                flying.over = true;
            Sounds.fade();
            root.addClass("ss-out");
            setTimeout(function () {
                root.remove();
                $("body").removeClass("ss-playing");
            }, 450);
            if (skipped && opts.onSkip)
                opts.onSkip();
            else if (!skipped && opts.onDone)
                opts.onDone();
        }

        /** Shows a flight's first moment (or its last, "<name>:end"), once its pictures are here. */
        function park(ref, then) {
            var last = typeof ref === "string" && /:end$/.test(ref);
            var flight = typeof ref === "string" ? flights[ref.replace(/:end$/, "")] : ref;
            if (!flight) {
                leaveFlight();
                if (then)
                    then(null);
                return;
            }
            if (air && airOf === flight) {
                if (then)
                    then(air);
                return;
            }
            var mine = at;
            loadFlight(flight, function () {
                if (done || (then && mine !== at))
                    return;
                if (airOf !== flight) {
                    // the flight before stays underneath until this one is on the screen, so nothing blinks between them
                    var before = sky.children(), box = el("div", "ss-flight-box").appendTo(sky);
                    air = buildFlight(flight, box);
                    airOf = flight;
                    air.render(last ? air.length : 0);
                    root.toggleClass("ss-bright", !!flight.bright);
                    sky.removeClass("ss-flight-off").addClass("ss-flight-on");
                    setTimeout(function () { before.remove(); }, 120);
                }
                if (then)
                    then(air);
            });
        }

        /** Back to the background; softly: the flight's last picture dissolves into it. */
        function leaveFlight(softly) {
            if (!air)
                return;
            air = airOf = null;
            sky.removeClass("ss-flight-on");
            root.removeClass("ss-bright");
            if (softly) {
                var gone = sky.addClass("ss-flight-off").children();
                setTimeout(function () { gone.remove(); sky.removeClass("ss-flight-off"); }, 900);
            } else {
                sky.empty();
            }
        }

        function subtitleAt(t) {
            var now = null;
            $.each(air.stages, function (i, stage) {
                var from = air.starts[i] + ((stage.say || {}).delay || 0);
                if (stage.say && t >= from && t < from + (stage.say.ms || 2600))
                    now = stage.say;
            });
            if (now === flying.said)
                return;
            flying.said = now;
            subtitle.toggleClass("ss-in", !!now);
            if (now)
                subtitle.empty().append(now.speaker ? el("div", "ss-who").text(fill(now.speaker, vars)) : "")
                    .append(el("div", "ss-text").toggleClass("ss-alien", !!now.means).text(fill(now.text, vars)))
                    .append(now.means ? el("div", "ss-means").text(fill(now.means, vars)) : "");
        }

        /** Starts the sounds of the stages that begin by now. */
        function soundAt(run, t) {
            while (run.stage + 1 < air.stages.length && t >= air.starts[run.stage + 1])
                Sounds.play(air.stages[++run.stage].sound);
        }

        /** Flies: calls next() when it lands (or is cut short by a click). */
        function fly(ref, sound) {
            park(ref, function (ready) {
                if (!ready) {
                    next();
                    return;
                }
                var run = flying = { t: 0, begun: new Date().getTime(), over: false, held: false, said: null, stage: -1 };
                Sounds.play(sound);
                run.end = function () {
                    if (run.over)
                        return;
                    run.over = true;
                    subtitle.removeClass("ss-in");
                    ready.render(ready.length);
                    flying = null;
                    // the screen stays on the flight's last picture until the next beat sets the place
                    next();
                };
                root.addClass("ss-in-flight");
                if (reducedMotion()) {
                    var at = -1;
                    (function still() {
                        if (run.over || run.held)
                            return;
                        if (++at >= ready.stages.length) {
                            run.end();
                            return;
                        }
                        var stage = ready.stages[at];
                        if (stage.still === false) {
                            still();
                            return;
                        }
                        sky.addClass("ss-flight-fade");
                        setTimeout(function () {
                            if (run.over || run.held)
                                return;
                            run.t = ready.starts[at] + (typeof stage.still === "number" ? stage.still : stage.ms / 2);
                            ready.render(run.t);
                            soundAt(run, run.t);
                            subtitleAt(stage.say ? ready.starts[at] + (stage.say.delay || 0) : run.t);
                            sky.removeClass("ss-flight-fade");
                            setTimeout(still, 2000);
                        }, 450);
                    })();
                    return;
                }
                var before = null;
                (function frame(now) {
                    if (run.over || run.held)
                        return;
                    // a hidden tab or a slow moment pauses the flight instead of jumping ahead
                    if (before !== null && now)
                        run.t += Math.max(0, Math.min(100, now - before));
                    if (now)
                        before = now;
                    ready.render(run.t);
                    soundAt(run, run.t);
                    subtitleAt(run.t);
                    if (run.t >= ready.length)
                        run.end();
                    else
                        window.requestAnimationFrame(frame);
                })();
            });
        }

        function setBg(src, transition) {
            var url = resolve(src);
            if (!url)
                return 0;
            var css = "url('" + url + "')";
            if (transition === "fade" && air) {
                // out of a flight: the new place is there at once, the flight's picture dissolves over it
                front.css("background-image", css);
                return 900;
            }
            if (transition === "fade") {
                back.css("background-image", css).addClass("ss-bg-on");
                front.removeClass("ss-bg-on");
                var t = front; front = back; back = t;
                return 900;
            }
            if (transition === "transform") {
                root.addClass("ss-shake");
                flash.removeClass("ss-flash-red").addClass("ss-flash-red");
                setTimeout(function () { front.css("background-image", css); }, 260);
                setTimeout(function () { root.removeClass("ss-shake"); flash.removeClass("ss-flash-red"); }, 1100);
                return 1200;
            }
            if (transition === "eyelid") {
                front.css("background-image", css);
                lids.removeClass("ss-lids-open").addClass("ss-lids-shut");
                setTimeout(function () { lids.removeClass("ss-lids-shut").addClass("ss-lids-open"); }, 450);
                return 2200;
            }
            if (transition === "flash") {
                flash.removeClass("ss-flash-white").addClass("ss-flash-white");
                setTimeout(function () { front.css("background-image", css); }, 150);
                setTimeout(function () { flash.removeClass("ss-flash-white"); }, 700);
                return 700;
            }
            front.css("background-image", css);
            return 0;
        }

        // who stands on screen now: [{name, portrait}], and which of them is speaking
        var people = [];

        function showPeople(now, speaker) {
            var same = now.length === people.length && now.every(function (p, i) { return p.name === people[i].name; });
            if (!same) {
                castRow.empty();
                $.each(now, function () {
                    castRow.append(el("div", "ss-person").append(el("div", "ss-person-art")).append(el("div", "ss-person-name")));
                });
            }
            people = now;
            castRow.attr("data-people", now.length);
            root.toggleClass("ss-has-people", now.length > 0);
            castRow.children().each(function (i) {
                var url = resolve(now[i].portrait);
                $(this).toggleClass("ss-person-dim", now[i].name !== speaker && !(now.length > 1 && !speaker))
                    .find(".ss-person-art").css("background-image", url ? "url('" + url + "')" : "none");
                $(this).find(".ss-person-name").text(fill(now[i].name || "", vars));
            });
        }

        function peopleFor(beat) {
            if (beat.cast)
                return beat.cast.slice(0, 3);
            var here = beat.cast === null || beat.bg || beat.stake || beat.travel || beat.flight || beat.cut ? [] : people;
            if (!beat.speaker || !beat.portrait)
                return here;
            var known = false;
            here = here.map(function (p) {
                if (p.name !== beat.speaker)
                    return p;
                known = true;
                return { name: p.name, portrait: beat.portrait };
            });
            return known ? here : [{ name: beat.speaker, portrait: beat.portrait }];
        }

        function showHand(beat) {
            handRow.empty().show().removeClass("ss-hand-loss");
            $.each(beat.hand || [], function (i, id) {
                var url = (typeof Card !== "undefined" && Card.getImageUrl) ? Card.getImageUrl(id) : null;
                var card = el("div", "ss-hand-card");
                if (url)
                    card.css("background-image", "url('" + url + "')");
                handRow.append(card);
            });
            if (beat.total)
                handRow.append(el("div", "ss-hand-total").text(beat.total));
        }

        function playDud() {
            var level = Music.level();
            if (!level)
                return;
            var Ctx = window.AudioContext || window.webkitAudioContext;
            if (!Ctx)
                return;
            try {
                var ctx = playDud.ctx || new Ctx();
                playDud.ctx = ctx;
                var now = ctx.currentTime;
                var osc = ctx.createOscillator();
                var gain = ctx.createGain();
                osc.type = "sawtooth";
                osc.frequency.setValueAtTime(180, now);
                osc.frequency.exponentialRampToValueAtTime(70, now + 0.28);
                gain.gain.setValueAtTime(0.0001, now);
                gain.gain.exponentialRampToValueAtTime(0.18 * (level / 100), now + 0.02);
                gain.gain.exponentialRampToValueAtTime(0.0001, now + 0.32);
                osc.connect(gain);
                gain.connect(ctx.destination);
                osc.start(now);
                osc.stop(now + 0.34);
            } catch (e) { /* sound is optional */ }
        }

        function showStake(stake) {
            var box = el("div", "ss-stake");
            var url = resolve(stake.image);
            if (url)
                box.append(el("div", "ss-stake-art").append($("<img alt=''>").attr("src", url)));
            if (stake.label)
                box.append(el("div", "ss-caption").text(fill(stake.label, vars)));
            stage.append(box);
            var total = parseInt(stake.credits, 10) || 0, start = null, length = 1600;
            if (!total)
                return 2400;   // everything on the table: no sum to count up to
            var counter = el("div", "ss-credits").text("+0");
            box.append(counter);
            function tick(now) {
                if (done)
                    return;
                if (start === null)
                    start = now;
                var share = Math.min(1, (now - start) / length);
                counter.text("+" + Math.round(total * share).toLocaleString("en-US") + " credits");
                if (share < 1)
                    window.requestAnimationFrame(tick);
            }
            setTimeout(function () { window.requestAnimationFrame(tick); }, 700);
            return 2400;
        }

        function showTravel(travel) {
            var from = resolve(travel.from), to = resolve(travel.to);
            var a = el("div", "ss-travel ss-travel-from"), b = el("div", "ss-travel ss-travel-to");
            if (from)
                a.css("background-image", "url('" + from + "')");
            if (to)
                b.css("background-image", "url('" + to + "')");
            stage.append(a).append(b);
            if (travel.label)
                stage.append(el("div", "ss-travel-label").text(travel.label));
            setTimeout(function () { a.addClass("ss-travel-go"); }, 50);
            setTimeout(function () { b.addClass("ss-travel-go"); }, 1500);
            return 3200;
        }

        /** A picture over everything for a moment, or none any more. */
        function showCut(src, caption, focus) {
            var old = cuts.children();
            if (src) {
                var picture = el("div", "ss-cut").css({ backgroundImage: "url('" + resolve(src) + "')", backgroundPosition: (typeof focus === "number" ? focus : 50) + "% 30%" });
                if (caption)
                    picture = picture.add(el("div", "ss-cut-caption").text(fill(caption, vars)));
                cuts.append(picture);
                setTimeout(function () { picture.addClass("ss-in"); }, 20);
            }
            // the next picture fades in over the one before; the last one fades out
            if (!src)
                old.removeClass("ss-in");
            setTimeout(function () { old.remove(); }, 750);
            root.toggleClass("ss-in-cut", !!src);
        }

        // how thrown credits fall (ms): when each one lands after the first, how long the throw and each bounce take; the
        // sound (audio/sabacc/prologue/credits-drop.mp3) was made to the same times
        var TOSS = { lands: [0, 110, 190, 330, 470], throwMs: 620, bounces: [230, 130, 70] };

        function showToss(toss, sound) {
            var W = root[0].clientWidth, H = root[0].clientHeight, size = Math.max(54, Math.sqrt(W * H) * 0.075);
            var from = toss.from || [40, 40], to = toss.to || [56, 63], images = toss.images || [], roll = dice(toss.seed || 3), still = reducedMotion();
            var spots = [[0, 0], [-1.5, 0.42], [1.35, 0.30], [0.55, 0.95], [-0.5, -0.30]], credits = [], begun = null;
            sand.empty();
            var sum = el("div", "ss-toss-sum").text("+" + (parseInt(toss.credits, 10) || 0).toLocaleString("en-US") + " credits")
                .css({ left: to[0] + "%", top: "calc(" + to[1] + "% + " + Math.round(size * 1.35) + "px)" });
            $.each(TOSS.lands, function (i, late) {
                var x = to[0] / 100 * W + spots[i][0] * size, y = to[1] / 100 * H + spots[i][1] * size;
                var shade = el("div", "ss-toss-shade").css({ width: size, height: size * 0.3, left: x - size / 2, top: y - size * 0.02 });
                var credit = $("<img alt='' class='ss-toss-credit'>").attr("src", images.length ? resolve(images[i % images.length]) : "")
                    .css({ width: size, left: x - size / 2, top: y - size * 0.325, zIndex: Math.round(y) });
                sand.append(shade).append(credit);
                credits.push({ node: credit[0], shade: shade[0], late: late, x: from[0] / 100 * W - x, y: from[1] / 100 * H - y,
                    slide: (roll() - 0.3) * size * 0.8, turns: 2 + Math.round(roll() * 2), tilt: (roll() - 0.5) * 26 });
            });
            sand.append(sum);
            function draw(t) {
                $.each(credits, function (i, c) {
                    var u = t - c.late, x, y, scale = 1, flip = 1, turn = c.tilt, up = 0;
                    if (u < TOSS.throwMs) {
                        var s = clamp(u / TOSS.throwMs);
                        x = (c.x - c.slide) * (1 - s);
                        up = 4 * s * (1 - s) * size * 1.7;
                        y = c.y * (1 - s * s);
                        scale = 0.25 + 0.75 * s;
                        flip = Math.cos(s * c.turns * 2 * Math.PI);
                        turn += (1 - s) * 260;
                        x -= c.slide * s;
                    } else {
                        var b = 0, v = u - TOSS.throwMs, whole = 0, past = 0;
                        $.each(TOSS.bounces, function () { whole += this; });
                        x = -c.slide * (1 - clamp(v / whole));
                        while (b < TOSS.bounces.length && v >= TOSS.bounces[b])
                            v -= TOSS.bounces[b++];
                        y = 0;
                        if (b < TOSS.bounces.length) {
                            past = v / TOSS.bounces[b];
                            up = 4 * past * (1 - past) * size * [0.62, 0.22, 0.07][b];
                            if (b === 0)
                                flip = Math.cos(past * 2 * Math.PI);
                            turn += Math.sin(past * Math.PI) * 14;
                        }
                    }
                    if (Math.abs(flip) < 0.12)
                        flip = flip < 0 ? -0.12 : 0.12;
                    c.node.style.opacity = u < 0 ? 0 : Math.min(1, u / 90);
                    c.node.style.transform = "translate3d(" + x.toFixed(1) + "px," + (y - up).toFixed(1) + "px,0) rotate(" + turn.toFixed(1) + "deg) scale(" + scale.toFixed(3) + "," + (scale * flip).toFixed(3) + ")";
                    c.shade.style.opacity = u < TOSS.throwMs * 0.6 ? 0 : (0.75 - Math.min(0.5, up / size)).toFixed(2);
                    c.shade.style.transform = "translate3d(" + x.toFixed(1) + "px,0,0)";
                });
            }
            var length = TOSS.lands[TOSS.lands.length - 1] + TOSS.throwMs + 500, rung = false, mine = sum[0];
            function ring() {
                if (rung)
                    return;
                rung = true;
                Sounds.play(sound);
                sum.addClass("ss-in");
            }
            if (still) {
                draw(length);
                setTimeout(ring, 50);
                return 2000;
            }
            draw(0);
            (function frame(now) {
                if (done || !sand[0].contains(mine))
                    return;
                if (now) {
                    if (begun === null)
                        begun = now;
                    draw(now - begun);
                    if (now - begun >= TOSS.throwMs - 25)
                        ring();
                    if (now - begun > length)
                        return;
                }
                window.requestAnimationFrame(frame);
            })();
            return length + 900;
        }

        var purseRun = 0;

        /** The small counter at the top runs from one sum to the other. */
        function showPurse(sums) {
            var mine = ++purseRun, begun = null, from = parseInt(sums && sums.from, 10) || 0, to = parseInt(sums && sums.to, 10) || 0;
            purse.toggleClass("ss-in", !!sums);
            if (!sums)
                return 0;
            function write(value) { purse.find(".ss-purse-sum").text(Math.round(value).toLocaleString("en-US") + " credits"); }
            write(reducedMotion() ? to : from);
            if (from === to || reducedMotion())
                return 0;
            purse.removeClass("ss-purse-up");
            setTimeout(function () { if (mine === purseRun) purse.toggleClass("ss-purse-up", to > from); }, 20);
            (function tick(now) {
                if (done || mine !== purseRun)
                    return;
                if (now) {
                    if (begun === null)
                        begun = now;
                    var share = clamp((now - begun) / 900);
                    write(from + (to - from) * (1 - Math.pow(1 - share, 3)));
                    if (share >= 1)
                        return;
                }
                window.requestAnimationFrame(tick);
            })();
            return 1100;
        }

        function next() {
            if (done)
                return;
            clearTimeout(timer);
            waiting = false;
            holding = 0;
            at++;
            if (at >= beats.length) {
                finish(false);
                return;
            }
            var beat = beats[at] || {}, wait = 0;
            if (opts.onBeat)
                opts.onBeat(at, beats.length);
            stage.empty();
            if (at > 0)
                Sounds.fade();
            sand.find(".ss-toss-sum").removeClass("ss-in");
            if (beat.bg || beat.cut)
                sand.empty();
            wait = showPurse(beat.purse);
            showCut(beat.cut, beat.caption, beat.focus);
            root.removeClass("ss-in-flight").toggleClass("ss-aside", !!beat.aside);
            if (beat.music)
                Music.play(beat.music);
            if (beat.sound && !beat.flight && !beat.toss)
                Sounds.play(beat.sound);
            if (beat.bg) {
                wait = Math.max(wait, setBg(beat.bg, beat.transition || "cut"));
                // parked where the flight just ended: its picture stays, over the background
                if (!air || !beat.parked || airOf !== flights[String(beat.parked).replace(/:end$/, "")])
                    leaveFlight(beat.transition === "fade");
            }
            if (beat.parked)
                park(beat.parked);
            root.toggleClass("ss-wash-red", beat.wash === "red");
            if (beat.hand)
                showHand(beat);
            else
                handRow.empty().hide().removeClass("ss-hand-loss");
            root.toggleClass("ss-has-hand", !!beat.hand);
            root.toggleClass("ss-table", !!beat.table);
            if (beat.dud)
                playDud();
            if (beat.effect === "shake") {
                root.removeClass("ss-shake");
                setTimeout(function () { root.addClass("ss-shake"); }, 10);
                setTimeout(function () { root.removeClass("ss-shake"); }, 800);
            } else if (beat.effect === "flash") {
                flash.addClass("ss-flash-white");
                setTimeout(function () { flash.removeClass("ss-flash-white"); }, 600);
            }
            if (beat.loss) {
                handRow.removeClass("ss-hand-loss");
                if (handRow[0])
                    handRow[0].offsetWidth;
                handRow.addClass("ss-hand-loss");
                flash.removeClass("ss-flash-red");
                if (flash[0])
                    flash[0].offsetWidth;
                flash.addClass("ss-flash-red");
                setTimeout(function () { flash.removeClass("ss-flash-red"); }, 1100);
            }
            if (beat.stake)
                wait = Math.max(wait, showStake(beat.stake));
            if (beat.travel)
                wait = Math.max(wait, showTravel(beat.travel));
            if (beat.toss)
                wait = Math.max(wait, showToss(beat.toss, beat.sound));
            showPeople(peopleFor(beat), beat.speaker);
            if (beat.text) {
                who.toggle(!!beat.speaker).text(fill(beat.speaker || "", vars));
                dialog.toggleClass("ss-holding", !!beat.hold);
                text.text(fill(beat.text, vars)).toggleClass("ss-alien", !!beat.means);
                means.toggle(!!beat.means).text(fill(beat.means || "", vars));
                dialog.toggleClass("ss-narration", !beat.speaker).show()
                    .removeClass("ss-in");
                setTimeout(function () { dialog.addClass("ss-in"); }, 20);
            } else {
                dialog.hide();
            }
            if (beat.flight) {
                fly(beat.flight, beat.sound);
            } else if (beat.hold || !beat.text) {
                if (beat.hold || beat.cut || beat.toss)
                    holding = new Date().getTime();
                timer = setTimeout(next, beat.hold ? Math.max(beat.bg || beat.stake || beat.travel ? wait : 0, parseInt(beat.hold, 10)) : wait || (beat.cut ? 2600 : 1200));
            } else
                waiting = true;
        }

        // a click or key goes on: past a line, or to the end of a flight (not one meant for the line before it)
        function goOn() {
            if (waiting || (holding && new Date().getTime() - holding > 350))
                next();
            else if (flying && new Date().getTime() - flying.begun > 700)
                flying.end();
            else
                return false;
            return true;
        }

        root.bind("click", goOn);
        $(document).bind("keydown.ss", function (e) {
            if ((e.which === 13 || e.which === 32 || e.which === 39) && !$(e.target).is("button") && goOn())
                e.preventDefault();
        });
        next();
        return {
            finish: finish,
            pause: function (t) {
                if (!flying)
                    return -1;
                flying.held = true;
                flying.t = t;
                Sounds.fade();
                air.render(t);
                subtitleAt(t);
                return air.length;
            }
        };
    }

    return { play: play, music: Music, resolve: resolve, fill: fill };
})();
