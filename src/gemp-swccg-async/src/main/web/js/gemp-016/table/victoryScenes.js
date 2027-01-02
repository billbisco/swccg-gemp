/**
 * What everybody at the table sees when somebody who wears a victory scene wins (#2018, docs/credits.md, "Looks"): about four
 * seconds, drawn here, pictures of our own. Loaded only when a game ends with one.
 *
 * It lies over the table and under every window, and lets every press through: a press or a key ends it at once and does what
 * it always does. still: one quiet picture without movement ("Simple graphics", or the browser asks for less movement).
 */
const LONG = 4200, TURN = Math.PI * 2;
const clamp = (v) => Math.max(0, Math.min(1, v)), ease = (t) => t * t * (3 - 2 * t), part = (t, from, to) => clamp((t - from) / (to - from));
const dice = (seed) => () => { seed = (seed * 16807) % 2147483647; return seed / 2147483647; };
const fill = (pen, w, h, stops, flat) => { const g = flat ? pen.createLinearGradient(0, 0, 0, h) : pen.createRadialGradient(w / 2, h / 2, 0, w / 2, h / 2, Math.hypot(w, h) / 2); stops.forEach(([at, c]) => g.addColorStop(at, c)); pen.fillStyle = g; pen.fillRect(0, 0, w, h); };
const glow = (pen, x, y, r, color, alpha) => { if (r <= 0 || alpha <= 0) return; const g = pen.createRadialGradient(x, y, 0, x, y, r); g.addColorStop(0, "rgba(" + color + "," + alpha + ")"); g.addColorStop(.35, "rgba(" + color + "," + alpha * .36 + ")"); g.addColorStop(1, "rgba(" + color + ",0)"); pen.fillStyle = g; pen.fillRect(x - r, y - r, 2 * r, 2 * r); };
/** Something painted once and then only laid down. */
const once = (w, h, draw) => { const c = document.createElement("canvas"); c.width = Math.max(1, Math.ceil(w)); c.height = Math.max(1, Math.ceil(h)); draw(c.getContext("2d"), c.width, c.height); return c; };
const stars = (w, h, seed, n) => once(w, h, (pen) => { const roll = dice(seed); for (let i = 0; i < n; i++) { pen.globalAlpha = .25 + roll() * .7; pen.fillStyle = ["#fff", "#cfe0ff", "#ffe8c8"][i % 3]; pen.beginPath(); pen.arc(roll() * w, roll() * h, .4 + Math.pow(roll(), 6) * 1.8, 0, 7); pen.fill(); } });

/** Each: (w, h) -> (pen, t) that draws the moment t from 0 to 1; best: the moment for a picture that stands still. */
export const SCENES = {
    /** The stars wait, then all of them run. */
    "scene-star-jump": {best: .5, make: (w, h) => {
        const roll = dice(77), long = Math.hypot(w, h) / 2, all = [];
        for (let i = 0; i < 420; i++) all.push({a: roll() * TURN, r: .03 + Math.pow(roll(), .7) * .97, c: ["214,234,255", "150,196,255", "255,236,206", "190,170,255"][i % 4], s: .5 + roll() * 1.3});
        return (pen, t) => {
            const run = Math.pow(part(t, .16, .46), 2.4), out = part(t, .74, .92), cx = w / 2, cy = h / 2;
            fill(pen, w, h, [[0, "rgb(" + Math.round(10 + 40 * run) + "," + Math.round(16 + 62 * run) + "," + Math.round(36 + 110 * run) + ")"], [1, "#03050d"]]);
            pen.lineCap = "round";
            all.forEach((s) => {
                const drift = s.r + t * .03, from = (drift + run * (t - .2) * 1.7 * (.5 + s.s)) % 1.15, tail = Math.min(from, run * (.10 + .5 * from) * (1 - out * .9)), x = Math.cos(s.a), y = Math.sin(s.a), a = from * long, b = (from - tail) * long;
                pen.strokeStyle = "rgba(" + s.c + "," + (.35 + .6 * from) + ")"; pen.lineWidth = s.s * (.8 + from * 1.8);
                pen.beginPath(); pen.moveTo(cx + x * a, cy + y * a); pen.lineTo(cx + x * b - .5, cy + y * b); pen.stroke();
            });
            glow(pen, cx, cy, long * (.10 + .5 * run), "190,220,255", .5 * run * (1 - out));
            if (out) { pen.fillStyle = "rgba(232,243,255," + .85 * Math.sin(out * Math.PI) + ")"; pen.fillRect(0, 0, w, h); }
        };
    }},

    /** A fortress like a crown of spires around a lit core: cracks of light, and then it is many small pieces. */
    "scene-fortress": {best: .62, make: (w, h) => {
        const roll = dice(31), sky = stars(w, h, 12, 340), k = Math.min(w, h) * .25, cx = w / 2, cy = h * .47, spires = [], bits = [];
        for (let i = 0; i < 11; i++) spires.push({a: i * TURN / 11 + .15, long: .72 + roll() * .42, wide: .085 + roll() * .05});
        for (let i = 0; i < 210; i++) bits.push({a: roll() * TURN, v: .3 + Math.pow(roll(), 1.6) * 2.6, s: 1.5 + Math.pow(roll(), 3) * k * .13, turn: roll() * 7, spin: (roll() - .5) * 9, hot: roll(), n: 3 + i % 3});
        const hull = once(k * 4, k * 4, (pen, W) => {
            pen.translate(W / 2, W / 2);
            spires.forEach((s) => { pen.save(); pen.rotate(s.a); const g = pen.createLinearGradient(0, -s.wide * k, 0, s.wide * k); g.addColorStop(0, "#8c93ad"); g.addColorStop(.5, "#4d5470"); g.addColorStop(1, "#20253a"); pen.fillStyle = g; pen.beginPath(); pen.moveTo(k * .5, -s.wide * k * 1.5); pen.lineTo(k * (.9 + s.long * .5), -s.wide * k); pen.lineTo(k * (.95 + s.long), 0); pen.lineTo(k * (.9 + s.long * .5), s.wide * k); pen.lineTo(k * .5, s.wide * k * 1.5); pen.fill(); pen.fillStyle = "#ffd28a"; for (let i = 0; i < 6; i++) pen.fillRect(k * (.75 + i * .12), (i % 2 - .5) * s.wide * k * .8, Math.max(1, k * .018), Math.max(1, k * .018)); pen.restore(); });
            [[.82, .13, "#333a54"], [.8, .05, "#98a0bc"], [.56, .09, "#3f4764"]].forEach(([r, wide, c]) => { pen.strokeStyle = c; pen.lineWidth = wide * k; pen.beginPath(); pen.arc(0, 0, r * k, 0, TURN); pen.stroke(); });
            for (let i = 0; i < 6; i++) { pen.save(); pen.rotate(i * TURN / 6); pen.fillStyle = "#59617f"; pen.fillRect(k * .2, -k * .035, k * .6, k * .07); pen.restore(); }
            for (let i = 0; i < 44; i++) { const a = i * TURN / 44; pen.fillStyle = i % 5 ? "#ffe0a4" : "#ff9a5c"; pen.fillRect(Math.cos(a) * k * .84, Math.sin(a) * k * .84, Math.max(1, k * .016), Math.max(1, k * .016)); }
        });
        return (pen, t) => {
            const crack = part(t, .1, .36), go = part(t, .36, 1), shake = crack * (1 - part(t, .36, .4)) * k * .02;
            pen.fillStyle = "#060713"; pen.fillRect(0, 0, w, h);
            glow(pen, w * .2, h * .2, Math.max(w, h) * .6, "70,60,130", .34);
            pen.drawImage(sky, 0, 0, w, h);
            if (go < .06) {
                const x = cx + Math.sin(t * 410) * shake, y = cy + Math.cos(t * 330) * shake;
                pen.save(); pen.translate(x, y); pen.rotate(t * .12); pen.drawImage(hull, -2 * k, -2 * k, 4 * k, 4 * k);
                pen.strokeStyle = "rgba(255,214,140," + crack + ")"; pen.lineWidth = Math.max(1, k * .02); pen.lineCap = "round";
                for (let i = 0; i < 9; i++) { const a = i * TURN / 9 + .4, far = crack * (.5 + (i * 37 % 50) / 70); pen.beginPath(); pen.moveTo(0, 0); for (let j = 1; j < 6; j++) { const r = far * k * j / 5, q = a + ((i * 7 + j * 5) % 5 - 2) * .09; pen.lineTo(Math.cos(q) * r, Math.sin(q) * r); } pen.stroke(); }
                pen.restore();
                glow(pen, x, y, k * (.34 + crack * .7), "255,206,130", .75 + crack * .25);
            }
            if (!go) return;
            const wave = 1 - Math.pow(1 - go, 2.4), fade = 1 - part(go, .45, 1);
            glow(pen, cx, cy, k * (1 + wave * 3.4), "255,160,90", .95 * fade); glow(pen, cx, cy, k * (.5 + wave * 1.5), "255,244,214", fade);
            [[1, .09, "255,222,170"], [.72, .04, "190,205,255"]].forEach(([r, wide, c], i) => { pen.strokeStyle = "rgba(" + c + "," + .8 * (1 - part(go, .1, .85)) + ")"; pen.lineWidth = Math.max(.5, k * wide * (1 - go)); pen.beginPath(); pen.ellipse(cx, cy, k * r * wave * 4.2, k * r * wave * (1.3 + i * .7), -.28, 0, TURN); pen.stroke(); });
            bits.forEach((b) => { const r = (.15 + b.v * wave) * k, x = cx + Math.cos(b.a) * r, y = cy + Math.sin(b.a) * r, heat = clamp(1.25 - go * 1.6 + b.hot * .35); pen.save(); pen.translate(x, y); pen.rotate(b.turn + b.spin * go); pen.globalAlpha = 1 - part(go, .7, 1) * .8; pen.fillStyle = "rgb(" + Math.round(70 + 185 * heat) + "," + Math.round(76 + 112 * heat) + "," + Math.round(104 - 14 * heat) + ")"; pen.beginPath(); for (let i = 0; i < b.n; i++) { const a = i * TURN / b.n; pen.lineTo(Math.cos(a) * b.s, Math.sin(a) * b.s * .6); } pen.fill(); pen.restore(); });
            const flash = 1 - part(go, 0, .14); if (flash > 0) { pen.fillStyle = "rgba(255,246,226," + flash * .8 + ")"; pen.fillRect(0, 0, w, h); }
        };
    }},

    /** Evening on a wide plain of salt pools: the light goes, and a moon with a ring stands there. */
    "scene-long-sunset": {best: .42, make: (w, h) => {
        const sky = stars(w, h * .62, 8, 240), line = h * .63, s = Math.min(w, h), pools = [], roll = dice(19);
        for (let i = 0; i < 34; i++) { const d = Math.pow(roll(), 1.5); pools.push({x: (roll() * 1.3 - .15) * w, y: line + (h - line) * (.03 + d * .97), r: s * (.03 + d * .22)}); }
        pools.sort((a, b) => a.y - b.y);
        const hills = [[.045, "#7c4560", 3], [.026, "#50304e", 7]].map(([high, c, seed]) => once(w, s * .12, (pen, W, H) => { const q = dice(seed * 11); pen.fillStyle = c; pen.beginPath(); pen.moveTo(0, H); let y = H - s * high * q(); for (let x = 0; x <= W; x += W / 26) { pen.lineTo(x, y); pen.lineTo(x + W / 60, y); y = H - s * high * (.25 + q() * 1.5); } pen.lineTo(W, H); pen.fill(); }));
        return (pen, t) => {
            const down = ease(part(t, 0, .9)), mix = (a, b) => "rgb(" + a.map((v, i) => Math.round(v + (b[i] - v) * down)).join() + ")", sunY = line - s * .2 + s * .31 * down, sunX = w * .36, moonX = w * .74, moonY = h * .25, r = s * .085;
            pen.save(); pen.beginPath(); pen.rect(0, 0, w, line); pen.clip();
            fill(pen, w, line, [[0, mix([58, 62, 112], [12, 16, 44])], [.55, mix([196, 110, 116], [78, 44, 96])], [1, mix([255, 196, 122], [206, 92, 84])]], true);
            pen.globalAlpha = part(t, .25, .95); pen.drawImage(sky, 0, 0); pen.globalAlpha = 1;
            glow(pen, sunX, sunY, s * .75, "255,190,110", .8 - .3 * down);
            pen.fillStyle = mix([255, 240, 200], [255, 150, 92]); pen.beginPath(); pen.arc(sunX, sunY, s * .088, 0, 7); pen.fill();
            // The moon and its ring
            const shown = .35 + .65 * part(t, .1, .8), ring = (from) => { pen.strokeStyle = "rgba(255,226,196,.75)"; pen.lineWidth = r * .13; pen.beginPath(); pen.ellipse(moonX, moonY, r * 1.85, r * .46, -.35, from, from + Math.PI); pen.stroke(); };
            pen.globalAlpha = shown; ring(Math.PI);
            const g = pen.createLinearGradient(moonX - r, moonY + r, moonX + r, moonY - r); g.addColorStop(0, "#ffd9b8"); g.addColorStop(.6, "#b98aa8"); g.addColorStop(1, "#5b4a86"); pen.fillStyle = g; pen.beginPath(); pen.arc(moonX, moonY, r, 0, 7); pen.fill(); ring(0);
            pen.globalAlpha = 1;
            hills.forEach((hill, i) => pen.drawImage(hill, 0, line - hill.height + i * 1.5));
            pen.restore();
            const ground = pen.createLinearGradient(0, line, 0, h); ground.addColorStop(0, mix([150, 84, 92], [64, 36, 70])); ground.addColorStop(1, mix([64, 38, 62], [18, 14, 34])); pen.fillStyle = ground; pen.fillRect(0, line, w, h - line);
            pools.forEach((p) => { const near = 1 - clamp(Math.abs(p.x - sunX) / (w * .38)), q = pen.createLinearGradient(0, p.y - p.r * .2, 0, p.y + p.r * .2); q.addColorStop(0, mix([255, 190, 130], [176, 86, 100])); q.addColorStop(1, mix([150, 92, 120], [44, 34, 78])); pen.globalAlpha = .5 + .5 * near; pen.fillStyle = q; pen.beginPath(); pen.ellipse(p.x, p.y, p.r, p.r * .15, 0, 0, TURN); pen.fill(); pen.globalAlpha = 1; });
            for (let i = 0; i < 16; i++) { const y = line + (h - line) * Math.pow(i / 16, 1.3), wide = s * (.05 + .012 * i) * (1 + .25 * Math.sin(t * 22 + i * 1.9)); pen.fillStyle = "rgba(255,206,140," + (.44 * (1 - down * .7) * (1 - i / 18)).toFixed(3) + ")"; pen.fillRect(sunX - wide, y, 2 * wide, Math.max(1, (h - line) * .012)); }
        };
    }},

    /** Fireworks over a lake in the forest. */
    "scene-fireworks": {best: .55, make: (w, h) => {
        const sky = stars(w, h * .7, 44, 260), line = h * .7, s = Math.min(w, h), roll = dice(63), shots = [], colors = ["255,206,110", "255,122,104", "126,214,255", "176,236,140", "226,158,255", "255,240,214"];
        for (let i = 0; i < 10; i++) shots.push({x: (.12 + .76 * ((i * 37 % 10) + roll() * .6) / 10) * w, y: (.13 + roll() * .3) * h, at: .05 + i * .068 + roll() * .02, r: s * (.22 + roll() * .16), c: colors[i % 6], d: colors[(i + 3) % 6], n: 30 + i % 3 * 8, kind: i % 3, bits: Array.from({length: 46}, () => .55 + roll() * .45)});
        const trees = once(w, s * .24, (pen, W, H) => { const q = dice(5); [[.62, "#16323a"], [.9, "#0a1a20"]].forEach(([low, c], row) => { pen.fillStyle = c; for (let x = -20; x < W + 20; x += s * (.014 + .011 * row)) { const high = s * (.05 + q() * .075) * (1 - row * .16), wide = high * .26, y = H * low + row * H * .1; for (let k = 0; k < 4; k++) { const top = y - high + k * high * .21; pen.beginPath(); pen.moveTo(x, top); pen.lineTo(x + wide * (.4 + k * .22), top + high * .36); pen.lineTo(x - wide * (.4 + k * .22), top + high * .36); pen.fill(); } pen.fillRect(x - 1, y - high * .2, 3, high * .4); } pen.fillRect(0, H * low + row * H * .08, W, H); }); });
        const burst = (pen, shot, t, flip) => {
            const rise = part(t, shot.at - .07, shot.at), go = part(t, shot.at, shot.at + .34), y = (v) => flip ? 2 * line - v : v;
            if (rise > 0 && rise < 1) { const now = line + (shot.y - line) * (1 - Math.pow(1 - rise, 2)); pen.strokeStyle = "rgba(255,220,160,.8)"; pen.lineWidth = 2; pen.beginPath(); pen.moveTo(shot.x, y(now)); pen.lineTo(shot.x, y(now + s * .05)); pen.stroke(); }
            if (go <= 0 || go >= 1) return;
            const open = 1 - Math.pow(1 - go, 3), fade = 1 - part(go, .45, 1), fall = s * .11 * go * go;
            glow(pen, shot.x, y(shot.y), shot.r * 1.7, shot.c, .8 * (1 - go) * (1 - go));
            pen.lineCap = "round";
            for (let i = 0; i < shot.n; i++) {
                const a = i * TURN / shot.n + shot.at * 9, far = shot.r * (shot.kind === 1 ? (i % 2 ? 1 : .6) : shot.bits[i]), r1 = far * open, r0 = far * Math.max(0, open - (shot.kind === 2 ? .5 : .2)), x1 = shot.x + Math.cos(a) * r1, y1 = shot.y + Math.sin(a) * r1 + fall, x0 = shot.x + Math.cos(a) * r0, y0 = shot.y + Math.sin(a) * r0 + fall * .55;
                pen.strokeStyle = "rgba(" + (i % 2 ? shot.c : shot.d) + "," + (fade * (shot.kind === 2 ? .8 : .95)).toFixed(3) + ")"; pen.lineWidth = Math.max(1.4, s * .0042); pen.beginPath(); pen.moveTo(x0, y(y0)); pen.lineTo(x1, y(y1)); pen.stroke();
                pen.fillStyle = "rgba(255,252,240," + fade * (go > .5 && (i + Math.floor(t * 60)) % 3 ? .25 : 1) + ")"; pen.beginPath(); pen.arc(x1, y(y1), Math.max(1.4, s * .005), 0, 7); pen.fill();
            }
        };
        return (pen, t) => {
            pen.save(); pen.beginPath(); pen.rect(0, 0, w, line); pen.clip();
            fill(pen, w, line, [[0, "#070d22"], [.7, "#14284a"], [1, "#2b4a63"]], true);
            pen.drawImage(sky, 0, 0);
            shots.forEach((shot) => burst(pen, shot, t, false));
            pen.restore();
            // The lake has all of it again, darker and broken into lines
            pen.save(); pen.beginPath(); pen.rect(0, line, w, h - line); pen.clip();
            fill(pen, w, h, [[0, "#16324a"], [.74, "#1c3a50"], [1, "#060d1c"]], true);
            pen.globalAlpha = .7; shots.forEach((shot) => burst(pen, shot, t, true)); pen.globalAlpha = 1;
            for (let i = 0; i < 22; i++) { const y = line + (h - line) * Math.pow(i / 22, 1.25); pen.fillStyle = "rgba(6,14,28,.5)"; pen.fillRect(0, y + Math.sin(t * 16 + i) * 1.5, w, 1 + i * .32); }
            pen.restore();
            pen.drawImage(trees, 0, line - trees.height * .9);
            pen.save(); pen.globalAlpha = .5; pen.translate(0, 2 * line); pen.scale(1, -1); pen.beginPath(); pen.rect(0, line - s * .07, w, s * .07); pen.clip(); pen.drawImage(trees, 0, line - trees.height * .9); pen.restore();
        };
    }}
};

let playing = null;

/** Plays it once. options: {still, title, over: an element to play inside of (the shop), done()}. False when there is no such scene. */
export function play(id, options) {
    const scene = SCENES[id], o = options || {};
    if (!scene) return false;
    if (playing) playing();
    const box = document.createElement("div"), canvas = document.createElement("canvas"), words = document.createElement("div"), pen = canvas.getContext("2d");
    // 90: over both tables, under jQuery UI's windows (101 and up), so that "Game over" can be read and used from the first moment
    box.style.cssText = "position:" + (o.over ? "absolute" : "fixed") + ";inset:0;z-index:90;pointer-events:none;overflow:hidden;opacity:0;" + (o.still ? "" : "transition:opacity .22s");
    box.className = "victory-scene";
    box.setAttribute("role", "img");
    box.setAttribute("aria-label", o.title || "Victory scene");
    canvas.style.cssText = "position:absolute;inset:0;width:100%;height:100%";
    words.style.cssText = "position:absolute;left:0;right:0;top:7%;text-align:center;color:#fff;font:bold clamp(20px,4vw,40px)/1.2 Arial,sans-serif;text-shadow:0 2px 12px #000,0 0 3px #000;padding:0 12px";
    words.textContent = o.title || "";
    const small = document.createElement("div");
    small.style.cssText = "margin-top:6px;font:14px/18px Arial,sans-serif;opacity:.85";
    small.textContent = matchMedia("(pointer: coarse)").matches ? "Tap to go on" : "Click to go on";
    words.appendChild(small);
    box.append(canvas, words);
    (o.over || document.body).appendChild(box);
    const w = box.clientWidth, h = box.clientHeight, ratio = Math.min(window.devicePixelRatio || 1, 1.5, 1700 / Math.max(w, h, 1)), begun = performance.now();
    canvas.width = Math.round(w * ratio); canvas.height = Math.round(h * ratio);
    pen.scale(ratio, ratio);
    const draw = scene.make(w, h);
    let asked = 0, timer = 0, ended = false;
    const end = () => {
        if (ended) return;
        ended = true;
        playing = null;
        cancelAnimationFrame(asked); clearTimeout(timer);
        ["pointerdown", "keydown", "resize"].forEach((type) => window.removeEventListener(type, end, true));
        box.style.opacity = 0;
        setTimeout(() => box.remove(), o.still ? 0 : 230);
        if (o.done) o.done();
    };
    const frame = () => {
        const t = (performance.now() - begun) / LONG;
        if (t >= 1) return end();
        draw(pen, t);
        asked = requestAnimationFrame(frame);
    };
    playing = end;
    draw(pen, o.still ? scene.best : 0);
    box.getBoundingClientRect();
    box.style.opacity = 1;
    timer = setTimeout(end, LONG + 300); // also where no frames are drawn, as in a tab behind another
    if (!o.still) asked = requestAnimationFrame(frame);
    // Heard before everybody else, and not kept from them
    ["pointerdown", "keydown", "resize"].forEach((type) => window.addEventListener(type, end, true));
    return true;
}
