/**
 * More rooms for the 3D table (#2018), and the keepsakes at its edge (#2016). Places of our own, all made here: no picture is
 * loaded. Loaded by table3dScene.js when somebody chooses one of them, or wears a keepsake.
 *
 * What a room costs: its things are put together into a few shapes, and the light is worked out once and kept in the corners'
 * colors, so there are no lamps to reckon with while it is shown. Nothing in it moves. The floor is at FLOOR, the table's top at 0.
 * What is higher than the table stands in one of four walls ("tall"); the scene leaves out the one that the camera is behind.
 */
import * as THREE from "../../three/three-r188-table.min.js";
import {Rooms} from "./table3dScene.js";

const FLOOR = -7, FLAT = -Math.PI / 2, TURN = Math.PI * 2;
const Geometry = Object.getPrototypeOf(THREE.PlaneGeometry), Numbers = new THREE.PlaneGeometry(1, 1).attributes.position.constructor;
const rgb = (hex) => { const c = new THREE.Color(hex); return [c.r, c.g, c.b]; };

/** Puts shapes together, in the light of this room. light: {sky, ground, lamps: [{x, y, z, color, power, reach}]} */
class Kit {
    constructor(light, seed) {
        this.sky = rgb(light.sky); this.low = rgb(light.ground);
        this.lamps = (light.lamps || []).map((l) => Object.assign({}, l, {rgb: rgb(l.color)}));
        this.roll = Rooms.dice(seed || 5);
        this.parts = new Map();
        this.things = []; this.maps = []; this.tall = [];
        this.matrix = new THREE.Matrix4(); this.turn = new THREE.Quaternion(); this.angles = new THREE.Euler();
    }

    lamp(x, y, z, color, power, reach) { this.lamps.push({x: x, y: y, z: z, rgb: rgb(color), power: power, reach: reach}); }

    /** How bright a point is that looks this way. */
    lit(x, y, z, nx, ny, nz, out) {
        const up = ny * .5 + .5;
        for (let i = 0; i < 3; i++) out[i] = this.low[i] + (this.sky[i] - this.low[i]) * up;
        for (const l of this.lamps) {
            const dx = l.x - x, dy = l.y - y, dz = l.z - z, far = Math.hypot(dx, dy, dz) || 1, falls = l.power / (1 + far * far / (l.reach * l.reach)) * (.22 + .78 * Math.max(0, (dx * nx + dy * ny + dz * nz) / far));
            for (let i = 0; i < 3; i++) out[i] += l.rgb[i] * falls;
        }
        return out;
    }

    part(name) {
        if (!this.parts.has(name)) this.parts.set(name, {at: [], colors: [], uv: [], index: []});
        return this.parts.get(name);
    }

    /** o: {rx, ry, rz, glow: shines by itself, wall: "n", "s", "e" or "w" when it is tall, plain: no small differences in color} */
    put(shape, color, x, y, z, o) {
        o = o || {};
        const part = this.part(o.wall || "low"), first = part.at.length / 3, at = shape.attributes.position, nor = shape.attributes.normal, p = new THREE.Vector3(), n = new THREE.Vector3(), out = [0, 0, 0];
        const own = rgb(color), shade = o.glow || o.plain ? 1 : .92 + this.roll() * .16;
        this.turn.setFromEuler(this.angles.set(o.rx || 0, o.ry || 0, o.rz || 0, "YXZ"));
        for (let i = 0; i < at.count; i++) {
            p.set(at.getX(i), at.getY(i), at.getZ(i)).applyQuaternion(this.turn);
            n.set(nor.getX(i), nor.getY(i), nor.getZ(i)).applyQuaternion(this.turn);
            p.x += x; p.y += y; p.z += z;
            part.at.push(p.x, p.y, p.z);
            if (o.glow) part.colors.push(own[0], own[1], own[2]);
            else { this.lit(p.x, p.y, p.z, n.x, n.y, n.z, out); part.colors.push(Math.min(1, own[0] * out[0] * shade), Math.min(1, own[1] * out[1] * shade), Math.min(1, own[2] * out[2] * shade)); }
        }
        const index = shape.index;
        for (let i = 0; i < index.count; i++) part.index.push(first + index.getX(i));
        shape.dispose();
    }

    box(w, h, d, color, x, y, z, o) {
        const cut = (v) => Math.max(1, Math.min(14, Math.round(v / 3)));
        this.put(new THREE.BoxGeometry(w, h, d, cut(w), cut(h), cut(d)), color, x, y, z, o);
    }

    /** A round thing from its outline, from the bottom up: [[radius, height], ...]. */
    round(outline, color, x, y, z, o, sides) {
        const n = outline.length, shape = new THREE.CylinderGeometry(1, 1, 1, sides || 14, n - 1, true), at = shape.attributes.position, nor = shape.attributes.normal, uv = shape.attributes.uv;
        for (let i = 0; i < at.count; i++) {
            const k = Math.round(uv.getY(i) * (n - 1)), [r, high] = outline[k], a = outline[Math.max(0, k - 1)], b = outline[Math.min(n - 1, k + 1)], px = nor.getX(i), pz = nor.getZ(i);
            const rise = b[1] - a[1], out = a[0] - b[0], long = Math.hypot(rise, out) || 1;
            at.setXYZ(i, px * r, high, pz * r);
            nor.setXYZ(i, px * rise / long, out / long, pz * rise / long);
        }
        this.put(shape, color, x, y, z, o);
    }

    ball(r, color, x, y, z, o, sides) {
        this.round([0, .2, .38, .5, .62, .8, 1].map((t) => [Math.sin(t * Math.PI) * r, -Math.cos(t * Math.PI) * r]), color, x, y, z, o, sides || 10);
    }

    /** A stick from one point to another. */
    stick(a, b, r, color, o, sides) {
        const dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2], long = Math.hypot(dx, dy, dz), shape = new THREE.CylinderGeometry(r, r, long, sides || 6, 1, true);
        const flat = Math.hypot(dx, dz);
        this.put(shape, color, (a[0] + b[0]) / 2, (a[1] + b[1]) / 2, (a[2] + b[2]) / 2, Object.assign({}, o, {rx: Math.atan2(flat, dy), ry: Math.atan2(dx, dz)}));
    }

    /** A rope that hangs between two points. */
    rope(a, b, sag, r, color, o) {
        let last = a;
        for (let i = 1; i <= 8; i++) {
            const t = i / 8, next = [a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t - Math.sin(t * Math.PI) * sag, a[2] + (b[2] - a[2]) * t];
            this.stick(last, next, r, color, o, 4);
            last = next;
        }
    }

    sheet(name, x, y, z, w, d, strength, turn) {
        const part = this.part(name), first = part.at.length / 3, c = Math.cos(turn || 0), s = Math.sin(turn || 0);
        [[-1, -1], [1, -1], [1, 1], [-1, 1]].forEach(([u, v]) => { part.at.push(x + (u * w * c + v * d * s) / 2, y, z + (v * d * c - u * w * s) / 2); part.uv.push((u + 1) / 2, (1 - v) / 2); part.colors.push(...strength); });
        part.index.push(first, first + 2, first + 1, first, first + 3, first + 2);
    }

    /** The soft shadow under a thing, and the light around a lamp: flat on the floor. */
    shadow(x, z, w, d, y, turn) { this.sheet("shadows", x, (y === undefined ? FLOOR : y) + .03, z, w, d, [1, 1, 1], turn); }
    shine(x, y, z, size, color, strength) { this.sheet("shines", x, y, z, size, size, rgb(color).map((v) => v * strength)); }

    /** A flat piece with a picture of its own. o: {tile: how large the picture is laid, turn, up: it stands, lit, light: 1} */
    picture(w, d, canvas, x, y, z, o) {
        o = o || {};
        const map = canvas, cut = o.lit ? 44 : 1, shape = new THREE.PlaneGeometry(w, d, cut, cut), at = shape.attributes.position, uv = shape.attributes.uv, out = [0, 0, 0], colors = [];
        this.maps.push(map);
        if (o.tile) {
            map.wrapS = map.wrapT = THREE.RepeatWrapping;
            for (let i = 0; i < at.count; i++) uv.setXY(i, at.getX(i) / o.tile, at.getY(i) / o.tile);
        }
        if (o.lit) {
            for (let i = 0; i < at.count; i++) colors.push(...this.lit(x + at.getX(i), y, z - at.getY(i), 0, 1, 0, out).map((v) => Math.min(1, v)));
            shape.setAttribute("color", new Numbers(colors, 3));
        }
        const mesh = new THREE.Mesh(shape, new THREE.MeshBasicMaterial({map: map, vertexColors: !!o.lit, transparent: !!o.clear, depthWrite: !o.clear, fog: !o.far}));
        mesh.position.set(x, y, z);
        mesh.rotation.set(o.up ? 0 : FLAT, o.up ? o.turn || 0 : 0, o.up ? 0 : o.turn || 0);
        if (o.wall) this.hides(o.wall, mesh);
        if (o.clear) mesh.renderOrder = -3;
        this.things.push(mesh);
        return mesh;
    }

    /** What is far away all around: a picture on the inside of a wide ring, from the height low to high. */
    ring(far, low, high, map) {
        const mesh = new THREE.Mesh(new THREE.CylinderGeometry(far, far, high - low, 40, 1, true), new THREE.MeshBasicMaterial({map: map, side: 1, fog: false, depthWrite: false}));
        mesh.position.set(0, (low + high) / 2, 0);
        mesh.renderOrder = -7;
        this.maps.push(map);
        this.things.push(mesh);
    }

    /** A niche with a round top, flat against a wall that looks to -out. */
    arch(wide, high, color, x, y, z, turn, o) {
        const s = new THREE.Shape(), r = wide / 2;
        s.moveTo(-r, 0); s.lineTo(r, 0); s.lineTo(r, high - r);
        for (let i = 1; i <= 12; i++) s.lineTo(Math.cos(i * Math.PI / 12) * r, high - r + Math.sin(i * Math.PI / 12) * r);
        s.lineTo(-r, 0);
        this.put(new THREE.ShapeGeometry(s, 1), color, x, y, z, Object.assign({ry: turn}, o));
    }

    hides(wall, mesh) { this.tall.push({mesh: mesh, x: {e: 1, w: -1}[wall] || 0, z: {s: 1, n: -1}[wall] || 0}); }

    /** Everything as meshes. reach: {x, z}: how far out the walls begin. */
    done(reach) {
        const soft = (draw) => { const t = Rooms.paint(64, 64, draw); this.maps.push(t); return t; };
        this.parts.forEach((part, name) => {
            const shape = new Geometry(), flat = name === "shadows" || name === "shines";
            shape.setAttribute("position", new Numbers(part.at, 3));
            shape.setAttribute("color", new Numbers(part.colors, 3));
            if (flat) shape.setAttribute("uv", new Numbers(part.uv, 2));
            shape.setIndex(part.index);
            const look = {vertexColors: true};
            if (name === "shadows") Object.assign(look, {transparent: true, depthWrite: false, opacity: .62, map: soft((pen) => { pen.filter = "blur(7px)"; pen.fillStyle = "#000"; pen.fillRect(14, 14, 36, 36); })});
            if (name === "shines") Object.assign(look, {transparent: true, depthWrite: false, fog: false, blending: 2, map: soft((pen) => { const g = pen.createRadialGradient(32, 32, 0, 32, 32, 32); g.addColorStop(0, "rgba(255,255,255,.95)"); g.addColorStop(.25, "rgba(255,255,255,.35)"); g.addColorStop(1, "rgba(255,255,255,0)"); pen.fillStyle = g; pen.fillRect(0, 0, 64, 64); })});
            const mesh = new THREE.Mesh(shape, new THREE.MeshBasicMaterial(look));
            if (flat) mesh.renderOrder = name === "shadows" ? -3 : 4;
            if (/^[nsew]$/.test(name)) this.hides(name, mesh);
            this.things.push(mesh);
        });
        this.tall.forEach((t) => t.at = t.x ? (reach || {}).x || 0 : (reach || {}).z || 0);
        return {things: this.things, maps: this.maps, tall: this.tall};
    }
}

// ---- painting

const cloth = (draw, wide) => (width, depth) => Rooms.paint(wide || 1024, Math.round(Math.max(256, Math.min(2048, (wide || 1024) * depth / width))), (pen, w, h) => draw(pen, w, h, w / width, Rooms.dice(17)));
const grain = (pen, w, h, roll, n, alpha) => { pen.globalAlpha = alpha; for (let i = 0; i < n; i++) { pen.fillStyle = roll() < .5 ? "#fff" : "#000"; pen.fillRect(roll() * w, roll() * h, 1 + roll() * 2, 1 + roll()); } pen.globalAlpha = 1; };
/** Boards along x, one below the other. */
const boards = (pen, w, h, roll, n, hue, full, light) => {
    for (let b = 0; b < n; b++) {
        const y = b * h / n, high = h / n;
        pen.fillStyle = "hsl(" + (hue + roll() * 6) + "," + full + "%," + (light * (.84 + roll() * .32)).toFixed(1) + "%)"; pen.fillRect(0, y, w, high + 1);
        for (let i = 0; i < high / 2.4; i++) {
            const at = y + roll() * high, wave = (roll() - .5) * 5;
            pen.strokeStyle = roll() < .62 ? "rgba(0,0,0,.13)" : "rgba(255,225,180,.06)"; pen.lineWidth = .5 + roll() * 1.4;
            pen.beginPath(); pen.moveTo(0, at); pen.bezierCurveTo(w * .3, at + wave, w * .7, at - wave, w, at); pen.stroke();
        }
        pen.fillStyle = "rgba(0,0,0,.5)"; pen.fillRect(0, y, w, Math.max(1.5, high * .03));
        pen.fillStyle = "rgba(255,230,190,.07)"; pen.fillRect(0, y + high * .04, w, 1.5);
    }
};
/** An inlaid line along the edge of the table. */
const inlay = (pen, w, h, unit, color, from, wide) => { pen.strokeStyle = color; pen.lineWidth = wide * unit; const a = from * unit; pen.strokeRect(a, a, w - 2 * a, h - 2 * a); };
/** A world with a ring, in evening colors. */
const ringed = (pen, px, py, r) => {
    const roll = Rooms.dice(3), ring = (from) => { pen.save(); pen.translate(px, py); pen.rotate(-.42); pen.scale(1, .3); [[2.05, .155, "rgba(226,190,150,.55)"], [1.8, .18, "rgba(200,160,130,.75)"], [1.52, .107, "rgba(240,214,180,.5)"]].forEach(([k, wide, c]) => { pen.strokeStyle = c; pen.lineWidth = wide * r; pen.beginPath(); pen.arc(0, 0, r * k, from, from + Math.PI); pen.stroke(); }); pen.restore(); };
    ring(Math.PI);
    pen.save(); pen.beginPath(); pen.arc(px, py, r, 0, 7); pen.clip();
    const g = pen.createLinearGradient(px - r, py - r, px + r, py + r); g.addColorStop(0, "#f0b98a"); g.addColorStop(.5, "#b0607a"); g.addColorStop(1, "#1c1438"); pen.fillStyle = g; pen.fillRect(px - r, py - r, 2 * r, 2 * r);
    pen.translate(px, py); pen.rotate(-.42); for (let i = -6; i < 7; i++) { pen.fillStyle = i % 2 ? "rgba(255,225,190,.10)" : "rgba(60,15,50,.12)"; pen.fillRect(-r, i * .155 * r, 2 * r, (.07 + roll() * .085) * r); }
    pen.restore();
    ring(0);
};
/** Places along a line, the same distance apart, the middle one at 0. */
const along = (length, step) => { const n = Math.max(1, Math.floor(length / step)), list = []; for (let i = 0; i < n; i++) list.push((i - (n - 1) / 2) * length / n); return list; };
const SIDES = [["n", 0, -1], ["s", 0, 1], ["e", 1, 0], ["w", -1, 0]];

/** The frame around the table's top, and what it stands on. */
function frame(kit, w, d, color, high, line) {
    const t = .34, y = .035 - high / 2;
    [[w + 2 * t, t, 0, -(d + t) / 2], [w + 2 * t, t, 0, (d + t) / 2], [t, d, -(w + t) / 2, 0], [t, d, (w + t) / 2, 0]].forEach(([a, b, x, z]) => {
        kit.box(a, high, b, color, x, y, z, {plain: true});
        if (line) kit.box(a === t ? .07 : a - .1, .02, b === t ? .07 : b - .1, line, x, .045, z, {glow: true});
    });
    kit.shadow(0, 0, (w + 5) * 1.5, (d + 5) * 1.5);
}

// ---- the rooms

/** A rail on posts around a platform, with openings where something begins. */
function rail(kit, x, z, high, step, post, line, open) {
    SIDES.forEach(([side, sx, sz]) => {
        const long = sx ? z * 2 : x * 2, list = along(long, step).concat([]), gap = long / Math.max(1, Math.floor(long / step)), at = (t) => sx ? [sx * x, t] : [t, sz * z];
        for (let i = 0; i <= list.length; i++) {
            const t = -long / 2 + i * gap, [px, pz] = at(t);
            if (i < list.length || sx) post(px, pz);
            if (i < list.length && !(open && open(side, t + gap / 2, gap))) { const [qx, qz] = at(t + gap); line([px, FLOOR + high, pz], [qx, FLOOR + high, qz]); }
        }
    });
}

const More = {
    /** Free. A platform of glass among the stars, with a ringed world below. */
    "room-lookout": {
        back: 0x04060d, side: 0x1b2536, skirt: .5, fog: [200, 380],
        cloth: cloth((pen, w, h, unit, roll) => {
            pen.fillStyle = "#14202f"; pen.fillRect(0, 0, w, h);
            grain(pen, w, h, roll, 9000, .03);
            inlay(pen, w, h, unit, "rgba(140,190,235,.22)", .35, .05);
            Rooms.light(pen, w, h, "rgba(120,165,215,.22)", "rgba(2,4,12,.5)");
        }),
        build: (w, d) => {
            const kit = new Kit({sky: 0x6f7c94, ground: 0x343c52, lamps: [{x: 0, y: 9, z: 0, color: 0xa9c8f0, power: .9, reach: 16}]}), x = w / 2 + 8, z = d / 2 + 7.5;
            const deep = kit.picture(330, 330, Rooms.paint(1024, 1024, (pen, W, H) => {
                const roll = Rooms.dice(91);
                pen.fillStyle = "#04060d"; pen.fillRect(0, 0, W, H);
                for (let i = 0; i < 26; i++) { const cx = roll() * W, cy = (.25 + .5 * (cx / W) + (roll() - .5) * .22) * H, r = 90 + roll() * 150, g = pen.createRadialGradient(cx, cy, 0, cx, cy, r); g.addColorStop(0, ["rgba(70,60,140,.16)", "rgba(40,100,140,.14)", "rgba(120,60,110,.10)"][i % 3]); g.addColorStop(1, "rgba(0,0,0,0)"); pen.fillStyle = g; pen.fillRect(0, 0, W, H); }
                ringed(pen, W * .735, H * .33, 84);
            }), 0, -95, 0, {far: true});
            deep.renderOrder = -6;
            kit.ring(190, -110, 130, Rooms.paint(2048, 512, (pen, W, H) => {
                const roll = Rooms.dice(17);
                pen.fillStyle = "#04060d"; pen.fillRect(0, 0, W, H);
                for (let i = 0; i < 46; i++) { const cx = roll() * W, cy = H * (.42 + .2 * Math.sin(cx / W * TURN) + (roll() - .5) * .3), r = 60 + roll() * 110; [0, W, -W].forEach((off) => { const g = pen.createRadialGradient(cx + off, cy, 0, cx + off, cy, r); g.addColorStop(0, ["rgba(84,72,160,.17)", "rgba(44,110,150,.15)", "rgba(150,76,120,.11)"][i % 3]); g.addColorStop(1, "rgba(0,0,0,0)"); pen.fillStyle = g; pen.fillRect(0, 0, W, H); }); }
                ringed(pen, W * .47, H * .585, 40); ringed(pen, W * .95, H * .4, 20); // one on the other side too, for whoever walks around
            }));
            // The stars are small lights of their own, sharp from everywhere
            for (let i = 0; i < 900; i++) { const a = kit.roll() * TURN, up = kit.roll() * 1.5 - .75, size = .22 + Math.pow(kit.roll(), 6) * .8, far = 176, c = [0xffffff, 0xbcd2ff, 0xffdfb4, 0x8d9cc0, 0x66749a][i % 5]; kit.put(new THREE.BoxGeometry(size, size, size), c, Math.cos(a) * Math.cos(up) * far, Math.max(-93, Math.sin(up) * far), Math.sin(a) * Math.cos(up) * far, {glow: true}); }
            // The glass floor: clear panes between steel ribs
            kit.picture(2 * x, 2 * z, Rooms.paint(256, 256, (pen, W) => {
                pen.fillStyle = "rgba(96,140,190,.15)"; pen.fillRect(0, 0, W, W);
                pen.strokeStyle = "rgba(190,220,250,.10)"; pen.lineWidth = 10; pen.beginPath(); pen.moveTo(30, 226); pen.lineTo(226, 30); pen.stroke();
                pen.strokeStyle = "#2c3a50"; pen.lineWidth = 15; pen.strokeRect(0, 0, W, W);
                pen.strokeStyle = "#5d7697"; pen.lineWidth = 2; pen.strokeRect(9, 9, W - 18, W - 18);
            }), 0, FLOOR, 0, {tile: 4, clear: true});
            SIDES.forEach(([, sx, sz]) => { kit.box(sx ? .9 : 2 * x + .9, .7, sx ? 2 * z + .9 : .9, 0x8193b0, sx * x, FLOOR - .2, sz * z); kit.box(sx ? .1 : 2 * x - .6, .04, sx ? 2 * z - .6 : .1, 0x8fd0ff, sx * (x - .5), FLOOR + .17, sz * (z - .5), {glow: true}); });
            rail(kit, x, z, 2.6, 5, (px, pz) => kit.round([[.2, 0], [.13, .3], [.1, 2.5], [.17, 2.62], [.02, 2.75]], 0xb9c8de, px, FLOOR, pz, null, 8), (a, b) => { kit.stick(a, b, .09, 0xd0dcec); kit.stick([a[0], a[1] - 1.1, a[2]], [b[0], b[1] - 1.1, b[2]], .05, 0x8fa2bd); });
            // Benches to sit and look, and the foot of the table
            [-1, 1].forEach((s) => { kit.box(1.9, .35, d * .62, 0x49648c, s * (x - 2.6), FLOOR + 1.9, 0); kit.box(1.3, 1.6, .5, 0x6c7f9c, s * (x - 2.6), FLOOR + .9, -d * .22); kit.box(1.3, 1.6, .5, 0x6c7f9c, s * (x - 2.6), FLOOR + .9, d * .22); });
            kit.box(w * .5, 6.4, 1.4, 0x555d6c, 0, FLOOR + 3.3, 0); kit.box(w * .62, .3, 3.4, 0x6a7384, 0, FLOOR + .15, 0);
            frame(kit, w, d, 0x8b93a0, .5, 0x6aa9d6);
            return kit.done({x: x, z: z});
        }
    },

    /** Clay walls, warm lamps, low tables with cups. */
    "room-tavern": {
        back: 0x1d120b, side: 0x3b2213, skirt: .55, fog: [46, 120],
        cloth: cloth((pen, w, h, unit, roll) => {
            boards(pen, w, h, roll, Math.max(4, Math.round(h / unit / 1.5)), 22, 40, 20);
            inlay(pen, w, h, unit, "rgba(214,160,84,.34)", .34, .06);
            // Rings that many cups have left
            for (let i = 0; i < 7; i++) { pen.strokeStyle = "rgba(10,4,0," + (.10 + roll() * .12) + ")"; pen.lineWidth = unit * .05; pen.beginPath(); pen.arc(roll() * w, roll() * h, unit * .34, roll() * 6, roll() * 6 + 5); pen.stroke(); }
            Rooms.light(pen, w, h, "rgba(255,205,140,.16)", "rgba(14,5,0,.5)");
        }),
        build: (w, d) => {
            const x = w / 2 + 15, z = d / 2 + 15, kit = new Kit({sky: 0x6d5f58, ground: 0x3a302c, lamps: [{x: 0, y: 8, z: 0, color: 0xffe0bd, power: .6, reach: 15}]}, 23), clay = 0xcbb096;
            const tables = [], ring = (px, pz) => tables.push([px, pz]);
            along(w + 16, 13).forEach((t) => { ring(t + 1.5, -d / 2 - 8.5); ring(t - 1.5, d / 2 + 8.5); });
            along(Math.max(6, d - 2), 11).forEach((t) => { ring(-w / 2 - 8, t); ring(w / 2 + 8, t); });
            tables.forEach(([px, pz]) => kit.lamp(px, FLOOR + 5.4, pz, 0xffc384, .95, 4.4));
            kit.picture(2 * x, 2 * z, Rooms.paint(1024, 1024, (pen, W) => { // stones laid in rows, each row with its own joints
                const roll = Rooms.dice(8), rows = 7;
                pen.fillStyle = "#5d4532"; pen.fillRect(0, 0, W, W);
                for (let r = 0; r < rows; r++) {
                    const cuts = []; let at = roll() * 60; while (at < W - 70) { cuts.push(at); at += 110 + roll() * 110; }
                    cuts.forEach((from, i) => { const to = i + 1 < cuts.length ? cuts[i + 1] : W + cuts[0]; [0, -W].forEach((off) => { pen.fillStyle = "hsl(" + (28 + (i * 7 + r * 5) % 9) + "," + (17 + (i * 5) % 8) + "%," + (48 + (i * 13 + r * 7) % 12) + "%)"; pen.beginPath(); pen.roundRect(from + off + 4, r * W / rows + 4, to - from - 8, W / rows - 8, 16); pen.fill(); pen.strokeStyle = "rgba(255,230,190,.16)"; pen.lineWidth = 3; pen.stroke(); }); });
                }
                grain(pen, W, W, roll, 26000, .06);
            }), 0, FLOOR, 0, {tile: 17, lit: true});
            // The woven rug under the table: our own pattern of steps and diamonds
            kit.picture(w + 9, d + 9, Rooms.paint(1024, Math.round(1024 * (d + 9) / (w + 9)), (pen, W, H) => {
                const u = W / (w + 9), roll = Rooms.dice(3);
                pen.fillStyle = "#7a3d34"; pen.fillRect(0, 0, W, H);
                [[.35, "#c98d4a", .22], [.8, "#2d3f4c", .5], [1.35, "#d9b077", .12]].forEach(([a, c, wide]) => { pen.strokeStyle = c; pen.lineWidth = wide * u; pen.strokeRect(a * u, a * u, W - 2 * a * u, H - 2 * a * u); });
                const gem = (cx, cy, r, c) => { pen.fillStyle = c; pen.beginPath(); pen.moveTo(cx, cy - r); pen.lineTo(cx + r, cy); pen.lineTo(cx, cy + r); pen.lineTo(cx - r, cy); pen.fill(); };
                const line = (n, f) => { for (let i = 0; i < n; i++) f((i + .5) / n); };
                line(Math.round(W / u / 1.5), (t) => [2.25 * u, H - 2.25 * u].forEach((y) => { gem(t * W, y, .55 * u, "#c98d4a"); gem(t * W, y, .28 * u, "#2d3f4c"); }));
                line(Math.round(H / u / 1.5), (t) => [2.25 * u, W - 2.25 * u].forEach((a) => { gem(a, t * H, .55 * u, "#c98d4a"); gem(a, t * H, .28 * u, "#2d3f4c"); }));
                pen.globalAlpha = .08; for (let y = 0; y < H; y += 3) { pen.fillStyle = y % 2 ? "#000" : "#fff"; pen.fillRect(0, y, W, 1); } pen.globalAlpha = 1;
                grain(pen, W, H, roll, 12000, .06);
            }), 0, FLOOR + .02, 0, {lit: true});
            const stool = (px, pz, seat) => { kit.shadow(px, pz, 3.6, 3.6); kit.round([[.75, 0], [.5, .5], [.42, 1.5], [.8, 2.5], [1, 2.7], [1, 2.95]], 0x7c4a29, px, FLOOR, pz); kit.round([[1, 2.95], [1.08, 3.15], [.85, 3.38], [0, 3.42]], seat, px, FLOOR, pz); };
            along(w, 4.6).forEach((t, i) => { stool(t, -d / 2 - 1.9, [0xa8452f, 0x3e6670][i % 2]); stool(t, d / 2 + 1.9, [0x3e6670, 0xa8452f][i % 2]); });
            tables.forEach(([px, pz], n) => {
                kit.shadow(px, pz, 8, 8);
                kit.round([[1.3, 0], [.6, .5], [.4, 2.4], [1.2, 3.5], [2.4, 3.7], [2.5, 3.9], [2.35, 4], [0, 4]], 0x8a5730, px, FLOOR, pz, null, 20);
                kit.round([[.34, 4], [.44, 4.25], [.2, 4.5]], 0x9a6a36, px, FLOOR, pz, null, 10); kit.ball(.42, 0xffc877, px, FLOOR + 4.9, pz, {glow: true}); kit.round([[.26, 5.2], [.3, 5.32], [0, 5.5]], 0x9a6a36, px, FLOOR, pz, null, 10);
                kit.shine(px, FLOOR + 4.95, pz, 5, 0xffb060, .42);
                for (let i = 0; i < 3; i++) { const a = n * 1.3 + i * TURN / 3; stool(px + Math.cos(a) * 3.5, pz + Math.sin(a) * 3.5, [0xa8452f, 0x3e6670, 0xb98436][(n + i) % 3]); if (i) kit.round([[.2, 4], [.28, 4.3], [.25, 4.62], [.19, 4.6], [.17, 4.35], [0, 4.33]], [0xc9d0c0, 0x5d8a82][i % 2], px + Math.cos(a) * 1.5, FLOOR, pz + Math.sin(a) * 1.5, null, 10); }
            });
            // Jars in the corners
            [[-1, -1], [1, -1], [-1, 1], [1, 1]].forEach(([a, b]) => [[0, 0, 1], [2.3, .4, .7], [.5, 2.2, .8]].forEach(([u, v, k], i) => { const px = a * (x - 2.2 - u), pz = b * (z - 2.2 - v); kit.shadow(px, pz, 5 * k, 5 * k); kit.round([[.8, 0], [1.5, 1.2], [1.6, 2.2], [1, 3.4], [.6, 3.8], [.8, 4.2], [.55, 4.2], [.4, 3.7]].map(([r, h]) => [r * k, h * k]), [0xb86a3c, 0x8d5a3a, 0x5d7f7c][i], px, FLOOR, pz, null, 16); }));
            // Walls with round niches, each with a small light
            SIDES.forEach(([side, sx, sz]) => {
                const long = 2 * (sx ? z : x), o = {wall: side}, at = (t, out) => sx ? [sx * (x + out), t] : [t, sz * (z + out)];
                kit.box(sx ? 1 : long + 2, 1.5, sx ? long + 2 : 1, 0x8a5b3b, sx * (x + .3), FLOOR + .75, sz * (z + .3), o);
                kit.box(sx ? .6 : long + 2, 30, sx ? long + 2 : .6, clay, sx * (x + .6), FLOOR + 15, sz * (z + .6), o);
                along(long - 4, 8).forEach((t, i) => {
                    const [px, pz] = at(t, .25);
                    kit.lamp(px - sx * 1.2, FLOOR + 4.4, pz - sz * 1.2, 0xffc080, .75, 3.2);
                    const turn = sx ? -sx * Math.PI / 2 : sz > 0 ? Math.PI : 0, [ox, oz] = at(t, .2), [ix, iz] = at(t, .12);
                    kit.arch(4.5, 5.3, 0xe6cdb2, ox, FLOOR + 1.9, oz, turn, o); kit.arch(3.6, 4.6, 0x5a4034, ix, FLOOR + 2.2, iz, turn, o);
                    kit.box(sx ? 1 : 3.8, .3, sx ? 3.8 : 1, 0xe8bd8a, px - sx * .3, FLOOR + 2.1, pz - sz * .3, o);
                    kit.round([[.34, 0], [.5, .5], [.3, 1.2], [.36, 1.35]], [0x5d8a82, 0xb0532f, 0xd2a14e][i % 3], px - sx * .35, FLOOR + 2.25, pz - sz * .35, o, 10);
                });
            });
            kit.box(w * .7, .9, 1.2, 0x4f2f1a, 0, -1, 0); [-1, 1].forEach((s) => { kit.box(1.5, 6, d * .5, 0x5c371f, s * w * .3, FLOOR + 3.2, 0); kit.box(2, .5, d * .66, 0x4f2f1a, s * w * .3, FLOOR + .25, 0); });
            frame(kit, w, d, 0x9a5f31, .6);
            return kit.done({x: x, z: z});
        }
    },

    /** A wooden deck high up in old trees, at night. Houses like tents of cloth, paper lanterns. */
    "room-treetops": {
        back: 0x07110f, side: 0x2c1d12, skirt: .6, fog: [34, 105],
        cloth: cloth((pen, w, h, unit, roll) => {
            boards(pen, w, h, roll, Math.max(4, Math.round(h / unit / 1.25)), 30, 27, 17);
            inlay(pen, w, h, unit, "rgba(150,185,120,.25)", .36, .07);
            Rooms.light(pen, w, h, "rgba(255,214,150,.15)", "rgba(0,8,8,.5)");
        }),
        build: (w, d) => {
            const x = w / 2 + 7.5, z = d / 2 + 7, kit = new Kit({sky: 0x31484c, ground: 0x15211f, lamps: [{x: 0, y: 8, z: 0, color: 0xffe2c0, power: .42, reach: 13}]}, 41), bark = 0x5b4f42, wood = 0x8d7860;
            const posts = [], lantern = (px, py, pz, color, o) => { kit.round([[.14, -.52], [.4, -.36], [.5, 0], [.4, .36], [.14, .52]], color, px, py, pz, Object.assign({glow: true}, o), 10); kit.round([[.18, .5], [.18, .62], [0, .66]], 0x3a2a1c, px, py, pz, o, 8); kit.shine(px, py, pz, 5, color, .42); };
            SIDES.forEach(([, sx, sz]) => along(sx ? 2 * z : 2 * x, 7).forEach((t) => posts.push(sx ? [sx * x, t] : [t, sz * z])));
            posts.forEach(([px, pz], i) => kit.lamp(px * .96, FLOOR + 4.6, pz * .96, [0xffcf90, 0xffb88c, 0xffdca0][i % 3], .95, 4.6));
            kit.ring(125, -48, 62, Rooms.paint(2048, 640, (pen, W, H) => { // the wood all around: trunk behind trunk in blue mist
                const roll = Rooms.dice(52), g = pen.createLinearGradient(0, 0, 0, H);
                g.addColorStop(0, "#0b1d22"); g.addColorStop(.5, "#1b3b3f"); g.addColorStop(1, "#0a1715"); pen.fillStyle = g; pen.fillRect(0, 0, W, H);
                [["#214449", 60, 8], ["#16333a", 44, 13], ["#0d2227", 30, 20]].forEach(([c, n, wide]) => { pen.fillStyle = c; for (let i = 0; i < n; i++) { const px = (i + roll() * .8) * W / n, k = wide * (.7 + roll() * .7); pen.beginPath(); pen.moveTo(px - k * .4, 0); pen.lineTo(px + k * .4, 0); pen.lineTo(px + k * .62, H); pen.lineTo(px - k * .62, H); pen.fill(); for (let b = 0; b < 3; b++) { const y = roll() * H * .6, s = roll() < .5 ? -1 : 1; pen.beginPath(); pen.moveTo(px, y + 9); pen.quadraticCurveTo(px + s * 30, y, px + s * (46 + roll() * 40), y - 18); pen.quadraticCurveTo(px + s * 30, y + 6, px, y + 20); pen.fill(); } } });
                for (let i = 0; i < 420; i++) { pen.fillStyle = ["rgba(14,38,38,.55)", "rgba(28,62,54,.4)", "rgba(10,28,30,.6)"][i % 3]; pen.beginPath(); pen.ellipse(roll() * W, Math.pow(roll(), 2.2) * H * .42, 20 + roll() * 50, 8 + roll() * 17, 0, 0, 7); pen.fill(); }
                for (let i = 0; i < 46; i++) { const px = roll() * W, y = H * (.38 + roll() * .4), r = 3 + roll() * 9, q = pen.createRadialGradient(px, y, 0, px, y, r * 2.4); q.addColorStop(0, "rgba(255,214,140,.9)"); q.addColorStop(.25, "rgba(255,180,96,.4)"); q.addColorStop(1, "rgba(255,170,90,0)"); pen.fillStyle = q; pen.fillRect(px - 30, y - 30, 60, 60); }
            }));
            // Far below: the floor of the forest, and small lights on it
            kit.picture(300, 300, Rooms.paint(512, 512, (pen, W) => { const roll = Rooms.dice(66); pen.fillStyle = "#0b1a16"; pen.fillRect(0, 0, W, W); for (let i = 0; i < 1500; i++) { pen.fillStyle = ["rgba(24,54,40,.4)", "rgba(8,18,16,.5)", "rgba(36,70,46,.25)"][i % 3]; pen.beginPath(); pen.arc(roll() * W, roll() * W, 4 + roll() * 13, 0, 7); pen.fill(); } }), 0, -46, 0, {});
            kit.picture(2 * x, 2 * z, Rooms.paint(1024, 1024, (pen, W) => {
                const roll = Rooms.dice(12);
                boards(pen, W, W, roll, 9, 30, 17, 42);
                for (let b = 0; b < 9; b++) { const cut = ((b * 377) % 900) + 60; pen.fillStyle = "rgba(0,0,0,.55)"; pen.fillRect(cut, b * W / 9, 4, W / 9); pen.fillStyle = "rgba(10,6,2,.7)"; [-14, 18].forEach((off) => [.25, .75].forEach((v) => { pen.beginPath(); pen.arc(cut + off, (b + v) * W / 9, 3.4, 0, 7); pen.fill(); })); }
            }), 0, FLOOR, 0, {tile: 12.5, lit: true});
            SIDES.forEach(([, sx, sz]) => { kit.box(sx ? .8 : 2 * x + .8, 1, sx ? 2 * z + .8 : .8, 0x6b4a2e, sx * x, FLOOR - .46, sz * z); });
            // Bridges lead away from the middle of the long sides and the ends; decks with houses at their ends
            const bridge = (sx, sz, off) => {
                const from = sx ? x : z, to = from + 15, at = (out, side, y) => sx ? [sx * out, y, off + side] : [off + side, y, sz * out], sag = (t) => -Math.sin(t * Math.PI) * 1.6 - 1.2 * t;
                for (let i = 0; i < 19; i++) { const t = (i + .5) / 19, p = at(from + 15 * t, 0, FLOOR - .1 + sag(t)); kit.box(sx ? .58 : 3, .18, sx ? 3 : .58, wood, p[0], p[1], p[2]); }
                [-1.6, 1.6].forEach((side) => { let last = at(from, side, FLOOR + 2.6); for (let i = 1; i <= 8; i++) { const next = at(from + 15 * i / 8, side, FLOOR + 2.6 + sag(i / 8)); kit.stick(last, next, .07, 0xb59a6b, null, 4); kit.stick(next, [next[0], next[1] - 2.6, next[2]], .035, 0xb59a6b, null, 3); last = next; } });
                const c = at(to + 5, 0, FLOOR - 1.2), side = sx ? sx > 0 ? "e" : "w" : sz > 0 ? "s" : "n";
                kit.lamp(c[0], c[1] + 4.5, c[2], 0xffb35a, 1.3, 6);
                kit.round([[3, -2.2], [5.6, -.6], [6, -.5], [6, 0], [0, 0]], wood, c[0], c[1], c[2], null, 12);
                // The house: cloth over bent poles, with a light inside
                kit.round([[3.4, 0], [3.5, 1.2], [3, 2.8]], 0xffc873, c[0], c[1], c[2], {glow: true}, 9);
                for (let i = 0; i < 9; i++) { const a = i * TURN / 9; kit.stick([c[0] + Math.cos(a) * 3.55, c[1], c[2] + Math.sin(a) * 3.55], [c[0] + Math.cos(a) * 3.1, c[1] + 2.9, c[2] + Math.sin(a) * 3.1], .16, 0x4b3422, null, 5); if (i % 3) kit.box(2.1, 2.5, .12, 0x8c5f45, c[0] + Math.cos(a + .35) * 3.3, c[1] + 1.3, c[2] + Math.sin(a + .35) * 3.3, {ry: Math.PI / 2 - a - .35}); }
                kit.round([[4.3, 2.3], [3.2, 3.3], [1.9, 3.9], [1.2, 5], [.35, 6.1], [0, 6.2]], [0x3f6a66, 0x8a4a3d, 0x52633c, 0x6b5480][(sx ? 0 : 2) + (sx + sz > 0 ? 1 : 0)], c[0], c[1], c[2], {wall: side}, 9);
                kit.shine(c[0], c[1] + 2, c[2], 15, 0xffa64a, .3);
            };
            const near = w > 24 ? w * .28 : 0;
            bridge(1, 0, 0); bridge(-1, 0, 0); (near ? [-near, near] : [0]).forEach((off) => { bridge(0, -1, off); bridge(0, 1, off); });
            const open = (side, t) => side === "e" || side === "w" ? Math.abs(t) < 2.4 : (near ? [-near, near] : [0]).some((o) => Math.abs(t - o) < 2.4);
            rail(kit, x, z, 2.5, 3.5, (px, pz) => kit.round([[.24, -.6], [.2, 2.6], [.27, 2.75], [0, 2.95]], 0x7d5836, px, FLOOR, pz, null, 7), (a, b) => { kit.rope(a, b, .35, .07, 0xc4a874); kit.rope([a[0], a[1] - 1.2, a[2]], [b[0], b[1] - 1.2, b[2]], .3, .05, 0xa98f60); }, open);
            posts.forEach(([px, pz], i) => { const wide = Math.abs(px) === x; if (open(wide ? px > 0 ? "e" : "w" : "n", wide ? pz : px)) return; kit.stick([px, FLOOR, pz], [px, FLOOR + 5.2, pz], .13, 0x6b4a2e); const ix = px - Math.sign(px) * (wide ? .9 : 0), iz = pz - Math.sign(pz) * (wide ? 0 : .9); kit.stick([px, FLOOR + 5.1, pz], [ix, FLOOR + 5.1, iz], .07, 0x6b4a2e); lantern(ix, FLOOR + 4.4, iz, [0xffc066, 0xff9a62, 0xffdc8c][i % 3]); });
            // Old trunks all around, with moss, and crowns of leaves below
            SIDES.forEach(([side, sx, sz]) => along(2 * (sx ? z : x) + 46, 9.5).forEach((t, i) => {
                const out = (sx ? x : z) + 7 + (i * 37 % 11), px = sx ? sx * out : t + (i % 2 ? 2 : -2), pz = sx ? t : sz * out, r = 1.5 + (i * 13 % 5) * .3;
                if (Math.abs(sx ? pz : Math.min(Math.abs(px - near), Math.abs(px + near))) < 8.5 && out < (sx ? x : z) + 28) return;
                kit.round([[r * 1.7, -40], [r * 1.25, -24], [r * 1.05, -8], [r, 4], [r * .9, 20]], bark, px, 0, pz, {wall: side}, 9);
                kit.round([[r * 1.1, -14], [r * 1.9, -12.9], [r * 2.3, -12.6], [0, -12.2]], 0x49683f, px + .6, i % 3 * 2.5, pz, null, 8);
                for (let k = 0; k < 4; k++) kit.ball(2.2 + kit.roll() * 1.8, [0x2f5a3c, 0x3d6a40, 0x28503f][k % 3], px + (kit.roll() - .5) * 9, -17 - kit.roll() * 9, pz + (kit.roll() - .5) * 9, null, 8);
            }));
            for (let i = 0; i < 46; i++) { const a = kit.roll() * TURN, far = 8 + kit.roll() * 22, px = Math.cos(a) * (w / 2 + far), pz = Math.sin(a) * (d / 2 + far); if (Math.abs(px) > x + 1 || Math.abs(pz) > z + 1) kit.shine(px, -9 - kit.roll() * 12, pz, 1.1, 0xd8ff8a, .9); }
            // Seats of cut trunks
            along(w, 4.8).forEach((t) => [-1, 1].forEach((s) => { const pz = s * (d / 2 + 2); kit.shadow(t, pz, 3.8, 3.8); kit.round([[1.15, 0], [1, .5], [1, 3], [.92, 3.15]], bark, t, FLOOR, pz, null, 11); kit.round([[.94, 3.14], [.6, 3.16], [.55, 3.16], [0, 3.17]], 0xc79b64, t, FLOOR, pz, null, 11); }));
            [-1, 1].forEach((s) => kit.round([[1.9, 0], [1.3, .8], [1.1, 4], [1.6, 6.4]], bark, s * w * .28, FLOOR, 0, null, 11));
            frame(kit, w, d, 0x7a5533, .65);
            return kit.done({x: x + 6, z: z + 6});
        }
    },

    /** A garden of pale stone above the clouds, in the last light. */
    "room-terrace": {
        back: 0xefb694, side: 0xb59a8c, skirt: .5, fog: [70, 235],
        cloth: cloth((pen, w, h, unit, roll) => {
            pen.fillStyle = "#33424f"; pen.fillRect(0, 0, w, h);
            for (let i = 0; i < 60; i++) { pen.strokeStyle = roll() < .5 ? "rgba(255,225,205,.045)" : "rgba(0,10,25,.09)"; pen.lineWidth = 2 + roll() * 12; const y = roll() * h; pen.beginPath(); pen.moveTo(0, y); pen.bezierCurveTo(w * .3, y + (roll() - .5) * 190, w * .6, y + (roll() - .5) * 190, w, y + (roll() - .5) * 90); pen.stroke(); }
            inlay(pen, w, h, unit, "rgba(236,190,150,.45)", .36, .06);
            Rooms.light(pen, w, h, "rgba(255,200,165,.16)", "rgba(12,10,30,.38)");
        }),
        build: (w, d) => {
            const x = w / 2 + 9, z = d / 2 + 8, kit = new Kit({sky: 0xb3a3ad, ground: 0x7d6a7c, lamps: [{x: -8, y: 26, z: -95, color: 0xffb27a, power: .8, reach: 120}]}, 57), stone = 0xefe2d8;
            const sky = kit.picture(420, 420, Rooms.paint(1024, 1024, (pen, W) => { // the sea of clouds from above, brighter towards the sun
                const roll = Rooms.dice(29), g = pen.createLinearGradient(W * .4, 0, W * .6, W);
                g.addColorStop(0, "#f4b27e"); g.addColorStop(.45, "#c97c7c"); g.addColorStop(1, "#6d5580"); pen.fillStyle = g; pen.fillRect(0, 0, W, W);
                for (let i = 0; i < 520; i++) {
                    const cx = roll() * W, cy = roll() * W, r = 14 + roll() * 46, sun = Math.max(0, 1 - Math.hypot(cx - W * .42, cy) / W);
                    [[3, 5, "rgba(74,48,92,.20)"], [0, 0, "rgba(" + Math.round(196 + 59 * sun) + "," + Math.round(140 + 78 * sun) + "," + Math.round(150 + 20 * sun) + ",.34)"], [r * .16, -r * .2, "rgba(255,236,208," + (.10 + .34 * sun).toFixed(2) + ")"]].forEach(([dx, dy, c], k) => { const q = pen.createRadialGradient(cx + dx, cy + dy, 0, cx + dx, cy + dy, r * (k === 2 ? .6 : 1)); q.addColorStop(0, c); q.addColorStop(1, c.replace(/[\d.]+\)$/, "0)")); pen.fillStyle = q; pen.fillRect(cx - 2 * r, cy - 2 * r, 4 * r, 4 * r); });
                }
            }), 0, -44, 0, {far: true});
            sky.renderOrder = -6;
            kit.ring(205, -44, 96, Rooms.paint(2048, 512, (pen, W, H) => { // evening: the sun stands where its light comes from
                const roll = Rooms.dice(35), g = pen.createLinearGradient(0, 0, 0, H), sun = W * .511;
                g.addColorStop(0, "#5f5a86"); g.addColorStop(.3, "#a8788f"); g.addColorStop(.52, "#eba883"); g.addColorStop(.66, "#f8cd9a"); g.addColorStop(1, "#cf8a80"); pen.fillStyle = g; pen.fillRect(0, 0, W, H);
                const light = pen.createRadialGradient(sun, H * .61, 0, sun, H * .61, 420); light.addColorStop(0, "rgba(255,240,200,.95)"); light.addColorStop(.1, "rgba(255,226,170,.6)"); light.addColorStop(1, "rgba(255,210,150,0)"); pen.fillStyle = light; pen.fillRect(0, 0, W, H);
                pen.fillStyle = "#fff6dc"; pen.beginPath(); pen.ellipse(sun, H * .61, 22, 27, 0, 0, 7); pen.fill();
                for (let i = 0; i < 90; i++) { const y = H * (.08 + roll() * .46), wide = 60 + roll() * 190, x = roll() * W, lit = y > H * .3; [0, -W].forEach((off) => { pen.fillStyle = lit ? "rgba(255,226,190,.16)" : "rgba(238,170,168,.13)"; pen.beginPath(); pen.ellipse(x + off, y, wide, 2 + roll() * 6, 0, 0, 7); pen.fill(); }); }
                for (let layer = 0; layer < 3; layer++) for (let i = 0; i < 90; i++) { const x = roll() * W, r = 16 + roll() * 30, y = H * (.67 + layer * .09) + roll() * 16, c = ["#f6cfae", "#e8ae9c", "#c98a90"][layer]; [0, W, -W].forEach((off) => { pen.fillStyle = c; pen.beginPath(); pen.ellipse(x + off, y + r * .5, r * 1.9, r * .62, 0, 0, 7); pen.fill(); }); }
            }));
            kit.picture(2 * x, 2 * z, Rooms.paint(1024, 1024, (pen, W) => { // stars of eight points in pale stone
                const roll = Rooms.dice(4), n = 4, s = W / n;
                pen.fillStyle = "#e9d3c2"; pen.fillRect(0, 0, W, W);
                for (let i = 0; i <= n; i++) for (let k = 0; k <= n; k++) {
                    const star = (cx, cy, r, c, turn) => { pen.fillStyle = c; [0, Math.PI / 4].forEach((t) => { pen.save(); pen.translate(cx, cy); pen.rotate(t + turn); pen.fillRect(-r, -r, 2 * r, 2 * r); pen.restore(); }); };
                    star(i * s, k * s, s * .25, "#cdb5ad", 0); star(i * s, k * s, s * .225, "#f3e2d5", 0); star(i * s, k * s, s * .06, "#8fa5a5", 0);
                    pen.strokeStyle = "rgba(150,122,120,.38)"; pen.lineWidth = 3; pen.strokeRect(i * s + s * .5 - s * .13, k * s + s * .5 - s * .13, s * .26, s * .26);
                    pen.beginPath(); pen.moveTo(i * s + s * .38, k * s); pen.lineTo(i * s + s * .62, k * s); pen.moveTo(i * s, k * s + s * .38); pen.lineTo(i * s, k * s + s * .62); pen.stroke();
                }
                grain(pen, W, W, roll, 20000, .05);
            }), 0, FLOOR, 0, {tile: 15, lit: true});
            kit.round([[.1, -16], [5, -11], [Math.min(x, z) * .9, -4], [Math.min(x, z), -1]], 0xc3a49c, 0, FLOOR, 0, null, 24);
            SIDES.forEach(([, sx, sz]) => { kit.box(sx ? 1.1 : 2 * x + 1.1, 1.2, sx ? 2 * z + 1.1 : 1.1, stone, sx * x, FLOOR - .35, sz * z); kit.box(sx ? .5 : 2 * x, .3, sx ? 2 * z : .5, stone, sx * x, FLOOR + 2.75, sz * z); });
            rail(kit, x, z, 2.5, 1.5, (px, pz) => kit.round([[.3, .2], [.16, .5], [.27, 1.3], [.16, 2.2], [.3, 2.6]], stone, px, FLOOR, pz, null, 8), () => {});
            // Planters with round shrubs and flowers, and seats with cushions between them
            const bush = (px, pz, k) => { kit.shadow(px, pz, 6.5 * k, 6.5 * k); kit.round([[1, 0], [1.5, .7], [1.7, 1.8], [1.5, 1.8], [1.4, 1.5], [0, 1.5]].map(([r, h]) => [r * k, h * k]), 0xc98f74, px, FLOOR, pz, null, 16); for (let i = 0; i < 6; i++) { const a = i * 1.05 + px, r = i ? .8 : 0; kit.ball((.95 - (i ? .2 : 0)) * k, [0x5f8458, 0x4f7556, 0x759560][i % 3], px + Math.cos(a) * r * k, FLOOR + (2.35 + (i ? 0 : .5)) * k, pz + Math.sin(a) * r * k); } for (let i = 0; i < 12; i++) { const a = i * 2.4, r = .25 + (i % 4) * .3; kit.ball(.16 * k, [0xffc2b0, 0xfff0dc, 0xf08a86][i % 3], px + Math.cos(a) * r * k, FLOOR + (3.62 - r * .55) * k, pz + Math.sin(a) * r * k, {plain: true}, 6); } };
            [[-1, -1], [1, -1], [-1, 1], [1, 1]].forEach(([a, b]) => bush(a * (x - 2.4), b * (z - 2.4), 1.15));
            along(2 * x - 12, 9).forEach((t, i) => [-1, 1].forEach((s) => { const pz = s * (z - 2); if (i % 2) return bush(t, pz, .85); kit.shadow(t, pz, 8.5, 4); kit.box(5, .5, 2, stone, t, FLOOR + 1.7, pz); [-1.9, 1.9].forEach((q) => kit.box(.5, 1.5, 1.6, stone, t + q, FLOOR + .75, pz)); [-1.2, 1.2].forEach((q, k) => kit.box(2.2, .4, 1.7, [0x6a8d95, 0xd98d76][k], t + q, FLOOR + 2.12, pz)); }));
            along(d - 3, 8).forEach((t) => [-1, 1].forEach((s) => bush(s * (x - 2.2), t, .8)));
            // Chairs at the table
            along(w, 5).forEach((t) => [-1, 1].forEach((s) => { const pz = s * (d / 2 + 2.1); kit.shadow(t, pz, 4, 4); kit.round([[.9, 0], [.3, .3], [.24, 2.5], [1.1, 3], [1.15, 3.2]], 0xe6cbb8, t, FLOOR, pz, null, 12); kit.round([[1.12, 3.2], [1.1, 3.45], [0, 3.55]], 0x5b7f88, t, FLOOR, pz, null, 12); }));
            // Towers like slim sails rise out of the clouds, with gardens on their shoulders
            const tower = (px, pz, high, k, side) => { const o = {wall: side}, c = 0xe6cabd; kit.round([[3, -48], [2.1, -30], [1.3, -14], [1.55, high - 11], [.8, high - 4], [.3, high], [.06, high + 5]].map(([r, h]) => [r * k, h]), c, px, 0, pz, o, 14); kit.round([[1.9 * k, -17.5], [5.2 * k, -15.5], [5.4 * k, -15], [0, -14.8]], 0xf0cdb8, px, 0, pz, null, 16); for (let i = 0; i < 9; i++) { const a = i * TURN / 9; kit.ball(.85 * k, 0x6c8a62, px + Math.cos(a) * 4 * k, -14.4, pz + Math.sin(a) * 4 * k, null, 6); kit.box(.35, .8, .35, 0xfff0c0, px + Math.cos(a) * 1.75 * k, -19 - (i % 3) * 2.4, pz + Math.sin(a) * 1.75 * k, {glow: true}); } for (let i = 0; i < 12; i++) { const a = i * 2.1; kit.box(.3, .7, .3, 0xffe6b0, px + Math.cos(a) * 1.5 * k, -11 + i * 1.1, pz + Math.sin(a) * 1.5 * k, Object.assign({glow: true}, o)); } };
            SIDES.forEach(([side, sx, sz]) => along(2 * (sx ? z : x) + 80, 27).forEach((t, i) => { const out = (sx ? x : z) + 34 + (i * 29 % 31); tower(sx ? sx * out : t, sx ? t : sz * out, 3 + (i * 17 % 13), 1 + (i * 7 % 4) * .22, side); }));
            kit.round([[2.4, 0], [1, .8], [.7, 3.5], [1.6, 6.4]], stone, -w * .27, FLOOR, 0, null, 16); kit.round([[2.4, 0], [1, .8], [.7, 3.5], [1.6, 6.4]], stone, w * .27, FLOOR, 0, null, 16);
            frame(kit, w, d, 0xe9cdb9, .5);
            return kit.done({x: x + 10, z: z + 10});
        }
    },

    /** A command room of blue steel: desks with lit maps, six-sided plates, amber lines. */
    "room-war-room": {
        back: 0x070a12, side: 0x141b29, skirt: .7, fog: [50, 130],
        cloth: cloth((pen, w, h, unit, roll) => {
            pen.fillStyle = "#141c29"; pen.fillRect(0, 0, w, h);
            // A faint map: rings and a net, calm enough to lie under cards
            pen.strokeStyle = "rgba(110,190,210,.085)"; pen.lineWidth = 1.5;
            for (let a = 0; a < w; a += unit * 1.5) { pen.beginPath(); pen.moveTo(a, 0); pen.lineTo(a, h); pen.stroke(); } for (let a = (h / 2) % (unit * 1.5); a < h; a += unit * 1.5) { pen.beginPath(); pen.moveTo(0, a); pen.lineTo(w, a); pen.stroke(); }
            for (let r = 1; r < 7; r++) { pen.beginPath(); pen.arc(w / 2, h / 2, r * unit * 2.1, 0, 7); pen.stroke(); }
            for (let i = 0; i < 40; i++) { pen.fillStyle = "rgba(255,190,110,.16)"; pen.beginPath(); pen.arc(roll() * w, roll() * h, unit * .05, 0, 7); pen.fill(); }
            inlay(pen, w, h, unit, "rgba(255,176,84,.30)", .34, .045);
            Rooms.light(pen, w, h, "rgba(110,160,205,.16)", "rgba(0,2,8,.5)");
        }),
        build: (w, d) => {
            const x = w / 2 + 14, z = d / 2 + 13.5, kit = new Kit({sky: 0x46536b, ground: 0x1b2233, lamps: [{x: 0, y: 9, z: 0, color: 0xb6cdf0, power: .8, reach: 15}]}, 71), steel = 0x66758f, amber = 0xffb050, teal = 0x56d0d8, desks = [];
            SIDES.forEach(([side, sx, sz]) => along(2 * (sx ? z : x) - 9, 7.2).forEach((t, i) => { const out = (sx ? x : z) - 4.4; desks.push([sx ? sx * out : t, sx ? t : sz * out, sx ? -sx * Math.PI / 2 : sz > 0 ? Math.PI : 0, i]); }));
            desks.forEach(([px, pz, , i]) => kit.lamp(px, FLOOR + 5, pz, i % 3 === 1 ? amber : teal, .95, 4));
            kit.picture(2 * x, 2 * z, Rooms.paint(1024, 888, (pen, W, H) => { // six-sided plates
                const roll = Rooms.dice(15), r = W / 6 / 1.5 / 1.0, dy = H / 4;
                pen.fillStyle = "#3b465a"; pen.fillRect(0, 0, W, H);
                for (let c = -1; c <= 6; c++) for (let q = -1; q <= 4; q++) {
                    const cx = c * W / 6, cy = (q + (((c % 2) + 2) % 2) / 2) * dy, tone = 50 + ((((c + 6) % 6) * 5 + ((q + 4) % 4) * 3) % 7) * 2;
                    pen.beginPath(); for (let k = 0; k < 6; k++) pen[k ? "lineTo" : "moveTo"](cx + Math.cos(k * Math.PI / 3) * r * .955, cy + Math.sin(k * Math.PI / 3) * r * .955); pen.closePath();
                    pen.fillStyle = "hsl(217,17%," + tone + "%)"; pen.fill(); pen.strokeStyle = "rgba(230,240,255,.24)"; pen.lineWidth = 3; pen.stroke();
                    pen.fillStyle = "rgba(20,26,40,.5)"; for (let k = 0; k < 6; k++) { pen.beginPath(); pen.arc(cx + Math.cos(k * Math.PI / 3) * r * .8, cy + Math.sin(k * Math.PI / 3) * r * .8, 4, 0, 7); pen.fill(); }
                }
                grain(pen, W, H, roll, 15000, .05);
            }), 0, FLOOR, 0, {tile: 15, lit: true});
            // A lit line on the floor around the table
            [[w + 8, .14, 0, -d / 2 - 4], [w + 8, .14, 0, d / 2 + 4], [.14, d + 8, -w / 2 - 4, 0], [.14, d + 8, w / 2 + 4, 0]].forEach(([a, b, px, pz]) => { kit.box(a, .05, b, amber, px, FLOOR + .03, pz, {glow: true}); });
            const chair = (px, pz, turn) => { const c = Math.cos(turn), s = Math.sin(turn), at = (u, v) => [px + u * c + v * s, pz + v * c - u * s]; kit.shadow(px, pz, 4.4, 4.4); kit.round([[1, 0], [.9, .25], [.25, .4], [.22, 2.4]], steel, px, FLOOR, pz, null, 6); kit.box(2.2, .5, 2, 0x35425c, px, FLOOR + 2.7, pz, {ry: turn}); const [bx, bz] = at(0, -1.05); kit.box(2.1, 2.6, .36, 0x3f4e6c, bx, FLOOR + 4.3, bz, {ry: turn}); [-1.15, 1.15].forEach((u) => { const [ax, az] = at(u, 0); kit.box(.25, .25, 1.5, steel, ax, FLOOR + 3.6, az, {ry: turn}); }); };
            along(w, 4.9).forEach((t) => { chair(t, -d / 2 - 2, 0); chair(t, d / 2 + 2, Math.PI); });
            desks.forEach(([px, pz, turn, i]) => {
                const c = Math.cos(turn), s = Math.sin(turn), at = (u, v) => [px + u * c + v * s, pz + v * c - u * s], o = {ry: turn};
                kit.shadow(px, pz, 9.5, 6, undefined, turn);
                kit.box(6, 3, 2.2, steel, px, FLOOR + 1.5, pz, o);
                const [fx, fz] = at(0, .25); kit.box(6.3, .28, 3, 0x7f90ab, fx, FLOOR + 3.1, fz, o);
                // The map on it, tilted towards who sits there, and keys in front of it
                const color = i % 3 === 1 ? amber : teal, [mx, mz] = at(0, -.75); kit.box(5, 2, .25, 0x1a2436, mx, FLOOR + 4.1, mz, {ry: turn, rx: -.5});
                for (let k = 0; k < 7; k++) { const high = .35 + ((k * 5 + i * 3) % 7) * .2, [bx, bz] = at(-1.9 + k * .63, -.56); kit.box(.34, high, .08, color, bx, FLOOR + 3.45 + high * .44, bz + 0, {ry: turn, rx: -.5, glow: true}); }
                for (let k = 0; k < 14; k++) { const [kx, kz] = at(-2.4 + (k % 7) * .8, .75 + Math.floor(k / 7) * .5); kit.box(.5, .1, .3, (k * 7 + i) % 5 ? 0x9fb0c8 : color, kx, FLOOR + 3.3, kz, {ry: turn, glow: (k * 7 + i) % 5 === 0}); }
                kit.shine(px, FLOOR + 4.6, pz, 7, color, .2);
            });
            // Walls that lean in between ribs, with a long lit map on each
            SIDES.forEach(([side, sx, sz]) => {
                const long = 2 * (sx ? z : x), o = {wall: side};
                kit.box(sx ? .6 : long + 2, 30, sx ? long + 2 : .6, 0x414d66, sx * (x + .5), FLOOR + 15, sz * (z + .5), o);
                kit.box(sx ? 1.2 : long + 1, .8, sx ? long + 1 : 1.2, 0x2b354a, sx * x, FLOOR + .4, sz * z, o);
                kit.box(sx ? .1 : long - 2, .12, sx ? long - 2 : .1, teal, sx * (x - .62), FLOOR + .6, sz * (z - .62), {wall: side, glow: true});
                along(long - 2, 7.2).forEach((t, i) => { const p = (k, off) => sx ? [sx * (x - off), t + k] : [t + k, sz * (z - off)], [rx, rz] = p(-3.6, .1); kit.box(sx ? 1.3 : .8, 30, sx ? .8 : 1.3, 0x57657f, rx, FLOOR + 15, rz, o); const [qx, qz] = p(0, .1); kit.box(sx ? .2 : 4.6, 3, sx ? 4.6 : .2, 0x12202f, qx, FLOOR + 4.6, qz, o); for (let k = 0; k < 9; k++) { const [gx, gz] = p(-1.9 + (k * 17 % 40) / 10, .25); kit.box(.16, .16, .16, k % 4 ? teal : amber, gx, FLOOR + 3.5 + (k * 23 % 22) / 10, gz, {wall: side, glow: true}); } });
            });
            kit.box(w * .62, 6, d * .2, 0x35415a, 0, FLOOR + 3.2, 0); kit.box(w * .74, .5, d * .42, 0x48566f, 0, FLOOR + .25, 0);
            frame(kit, w, d, 0x55647f, .75, 0xc98a3e);
            return kit.done({x: x, z: z});
        }
    },

    /** A big day: rows of tables with games on them, banners, and what people bring along. */
    "room-tournament": {
        back: 0x10131c, side: 0x1c2f52, skirt: 3, fog: [60, 170],
        cloth: cloth((pen, w, h, unit, roll) => {
            pen.fillStyle = "#1a3a63"; pen.fillRect(0, 0, w, h);
            pen.globalAlpha = .05; for (let i = 0; i < 12000; i++) { pen.fillStyle = roll() < .5 ? "#fff" : "#000"; pen.fillRect(roll() * w, roll() * h, roll() * 4, 1); } pen.globalAlpha = 1;
            inlay(pen, w, h, unit, "rgba(240,205,130,.40)", .34, .05); inlay(pen, w, h, unit, "rgba(240,205,130,.20)", .46, .02);
            Rooms.light(pen, w, h, "rgba(170,205,245,.17)", "rgba(2,6,16,.5)");
        }),
        build: (w, d) => {
            const x = w / 2 + 24, z = d / 2 + 27, kit = new Kit({sky: 0x767b8c, ground: 0x343a4c, lamps: [{x: 0, y: 10, z: 0, color: 0xfff0d8, power: .6, reach: 20}]}, 83), cloths = [0x28508a, 0x8a2f3a, 0x2d6a55, 0x6a4a86], tables = [];
            [-1, 1].forEach((s) => [0, 1].forEach((row) => along(w + 36, 13.5).forEach((t, i) => tables.push([t, s * (d / 2 + 8 + row * 10), i + row * 2 + (s > 0 ? 1 : 0)]))));
            [-1, 1].forEach((s) => along(Math.max(5, d + 1), 9).forEach((t, i) => tables.push([s * (w / 2 + 14), t, i + 2])));
            tables.filter((t, i) => i % 2).forEach(([px, pz]) => kit.lamp(px, 3, pz, 0xffe9c8, .5, 7));
            kit.picture(2 * x, 2 * z, Rooms.paint(1024, 1024, (pen, W) => { // the carpet: rings and comets
                const roll = Rooms.dice(21), n = 4, s = W / n;
                pen.fillStyle = "#4b4f6d"; pen.fillRect(0, 0, W, W);
                for (let i = 0; i <= n; i++) for (let k = 0; k <= n; k++) { const cx = i * s, cy = k * s; pen.strokeStyle = "#8d7a58"; pen.lineWidth = 9; pen.beginPath(); pen.arc(cx, cy, s * .33, 0, 7); pen.stroke(); pen.strokeStyle = "#62678b"; pen.lineWidth = 16; pen.beginPath(); pen.arc(cx, cy, s * .2, 0, 7); pen.stroke(); pen.fillStyle = "#8d7a58"; pen.beginPath(); pen.arc(cx + s / 2, cy + s / 2, s * .06, 0, 7); pen.fill(); pen.strokeStyle = "#62678b"; pen.lineWidth = 7; [0, 1, 2, 3].forEach((q) => { const a = q * Math.PI / 2 + Math.PI / 4; pen.beginPath(); pen.moveTo(cx + s / 2 + Math.cos(a) * s * .1, cy + s / 2 + Math.sin(a) * s * .1); pen.lineTo(cx + s / 2 + Math.cos(a) * s * .2, cy + s / 2 + Math.sin(a) * s * .2); pen.stroke(); }); }
                pen.globalAlpha = .07; for (let y = 0; y < W; y += 4) { pen.fillStyle = "#000"; pen.fillRect(0, y, W, 2); } pen.globalAlpha = 1;
                grain(pen, W, W, roll, 24000, .06);
            }), 0, FLOOR, 0, {tile: 16, lit: true});
            const chair = (px, pz, s, c) => { kit.shadow(px, pz, 3.4, 3.4); [[-.75, -.7], [.75, -.7], [-.75, .7], [.75, .7]].forEach(([a, b]) => kit.stick([px + a, FLOOR, pz + b], [px + a, FLOOR + 2.8, pz + b], .08, 0xaab1bd, null, 4)); kit.box(1.8, .3, 1.7, c, px, FLOOR + 2.95, pz); kit.box(1.8, 1.5, .22, c, px, FLOOR + 4.9, pz + s * .8); kit.stick([px - .75, FLOOR + 2.9, pz + s * .8], [px - .75, FLOOR + 5, pz + s * .8], .08, 0xaab1bd, null, 4); kit.stick([px + .75, FLOOR + 2.9, pz + s * .8], [px + .75, FLOOR + 5, pz + s * .8], .08, 0xaab1bd, null, 4); };
            along(w, 5).forEach((t) => [-1, 1].forEach((s) => chair(t, s * (d / 2 + 1.9), s, 0x39435a)));
            tables.forEach(([px, pz, n]) => {
                const top = FLOOR + 4.8, c = cloths[n % 4];
                kit.shadow(px, pz, 15, 8.5);
                kit.box(9, 3.2, 4, c, px, top - 1.6, pz); kit.box(9.06, .05, 4.06, c, px, top, pz);
                [-2.2, 2.2].forEach((off) => { // two games side by side: mats, cards, decks, dice
                    [-1, 1].forEach((s) => { kit.box(3.6, .04, 1.6, [0x24324a, 0x4a2b33, 0x254238][(n + (s > 0 ? 1 : 0)) % 3], px + off, top + .05, pz + s * .95); for (let i = 0; i < 4; i++) kit.box(.44, .03, .62, [0xe9e3d3, 0xcfd8e2, 0xd9c49a][(i + n) % 3], px + off - 1.2 + i * .56, top + .09, pz + s * (.75 + (i % 2) * .2), {ry: (kit.roll() - .5) * .25}); kit.box(.46, .22, .64, 0x3a3f4f, px + off + 1.35, top + .16, pz + s * 1); });
                    chair(px + off, pz - 3.1, -1, 0x4a5063); chair(px + off, pz + 3.1, 1, 0x4a5063);
                });
                kit.box(.5, .55, .3, [0xd98d3a, 0x58a0b8, 0xb04a5a, 0xe2d7bd][n % 4], px, top + .3, pz - 1.2); kit.box(.9, .7, .05, 0xf3efe4, px, top + .4, pz + .2); // a deck box and the table's number
            });
            // At both ends of our table: small stands with what people bring along
            [-1, 1].forEach((s) => { const px = s * (w / 2 + 3.1), top = FLOOR + 6; kit.shadow(px, 0, 6.5, 9); kit.box(3.2, 5.8, 5.6, 0x23355a, px, FLOOR + 2.9, 0); kit.box(3.3, .2, 5.7, 0xd8b56c, px, top - .1, 0); Keepsakes.cup(kit, px, top, s * 1.5, 1.5); Keepsakes.dice(kit, px - .8, top, s * -.2, 1.1); kit.box(.9, 1, .62, 0xb04a5a, px + .5, top + .5, s * -.5, {ry: .3}); kit.box(.94, .3, .66, 0x8a3644, px + .5, top + 1.06, s * -.5, {ry: .3}); kit.box(.9, 1, .62, 0x2f7f86, px - .5, top + .5, s * -1.8, {ry: -.2}); kit.box(.94, .3, .66, 0x22636a, px - .5, top + 1.06, s * -1.8, {ry: -.2}); kit.round([[.3, 0], [.36, .8], [.3, .8], [.26, .1], [0, .1]], 0xe9e3d3, px + .9, top, s * .5, null, 12); });
            // Banners with signs of our own: a comet, a crown of rays, three rings
            SIDES.forEach(([side, sx, sz]) => {
                const long = 2 * (sx ? z : x), o = {wall: side};
                kit.box(sx ? .6 : long + 2, 32, sx ? long + 2 : .6, 0x8b8fa3, sx * (x + .5), FLOOR + 16, sz * (z + .5), o); kit.box(sx ? .8 : long, 2.6, sx ? long : .8, 0x4f4a5c, sx * (x + .1), FLOOR + 1.3, sz * (z + .1), o);
                along(long - 6, 11).forEach((t, i) => {
                    const c = ["#a63a40", "#2b5a97", "#c08a2c", "#2f7a5f"][(i + (sx ? 1 : 0)) % 4], sign = (i + (sz > 0 ? 1 : 0)) % 3;
                    kit.picture(4.6, 9, Rooms.paint(128, 250, (pen, W, H) => { pen.fillStyle = c; pen.beginPath(); pen.moveTo(0, 0); pen.lineTo(W, 0); pen.lineTo(W, H * .86); pen.lineTo(W / 2, H); pen.lineTo(0, H * .86); pen.fill(); pen.strokeStyle = pen.fillStyle = "#f2dfb4"; pen.lineWidth = 4; pen.strokeRect(9, -9, W - 18, H * .82); pen.lineWidth = 7; pen.lineCap = "round"; const cy = H * .42; if (sign === 0) { pen.beginPath(); pen.arc(82, cy - 18, 15, 0, 7); pen.fill(); [[-6, 0], [6, 9], [-18, -12]].forEach(([a, b]) => { pen.beginPath(); pen.moveTo(66 + a * .3, cy - 2 + b); pen.lineTo(28 + a * .4, cy + 38 + b); pen.stroke(); }); } else if (sign === 1) { for (let k = 0; k < 7; k++) { const a = -Math.PI * k / 6; pen.beginPath(); pen.moveTo(W / 2 + Math.cos(a) * 20, cy + 15 + Math.sin(a) * 20); pen.lineTo(W / 2 + Math.cos(a) * 42, cy + 15 + Math.sin(a) * 42); pen.stroke(); } pen.beginPath(); pen.arc(W / 2, cy + 15, 9, 0, 7); pen.fill(); } else [[-15, 10], [15, 10], [0, -14]].forEach(([a, b]) => { pen.beginPath(); pen.arc(W / 2 + a, cy + b, 20, 0, 7); pen.stroke(); }); }),
                        sx ? sx * (x - .1) : t, FLOOR + 7.4, sx ? t : sz * (z - .1), {up: true, clear: true, turn: sx ? -sx * Math.PI / 2 : sz > 0 ? Math.PI : 0, wall: side}).renderOrder = 0;
                });
            });
            frame(kit, w, d, 0x2a4470, 3);
            return kit.done({x: x, z: z});
        }
    }
};

/** Small things at the edge of the table, each about 1 wide at size 1. They are earned, never sold. */
const Keepsakes = {
    dice: (kit, x, y, z, k) => { // one of ivory, one of green glass
        const die = (px, py, pz, ry, c, ink) => { const s = .42 * k; kit.box(s, s, s, c, px, py + s / 2, pz, {ry: ry, plain: true}); const dot = (u, v, w) => { const cs = Math.cos(ry), sn = Math.sin(ry); kit.box(.075 * k, .075 * k, .075 * k, ink, px + (u * cs + w * sn) * s, py + s / 2 + v * s, pz + (w * cs - u * sn) * s, {ry: ry, glow: true}); }; [[-.25, -.25], [.25, .25], [0, 0], [-.25, .25], [.25, -.25]].forEach(([a, b]) => dot(a, .44, b)); [[-.2, -.2], [.2, .2]].forEach(([a, b]) => dot(a, b, .44)); [[-.24, .24], [0, 0], [.24, -.24]].forEach(([a, b]) => { dot(.44, a, b); dot(-.44, a, b); }); };
        die(x - .24 * k, y, z + .05 * k, .35, 0xf1e9d6, 0x7a2f3c); die(x + .28 * k, y, z - .1 * k, -.5, 0x2f8f88, 0xf3efe0);
    },
    chips: (kit, x, y, z, k) => { // three stacks
        [[-.26, .1, 6, 0xb4403a], [.2, .2, 4, 0x2f6f9a], [.06, -.26, 8, 0xd6b24e]].forEach(([a, b, n, c]) => { for (let i = 0; i < n; i++) { const r = .22 * k, h = .07 * k, px = x + a * k + (kit.roll() - .5) * .03 * k, pz = z + b * k + (kit.roll() - .5) * .03 * k; kit.round([[r, 0], [r, h * .9], [r * .72, h * .92], [0, h * .92]], i % 2 ? c : 0xf0e8d8, px, y + i * h, pz, {plain: true}, 14); } });
    },
    cup: (kit, x, y, z, k) => { // a racing cup with two wings for handles
        kit.box(.5 * k, .16 * k, .5 * k, 0x3a2418, x, y + .08 * k, z); kit.round([[.2, .16], [.07, .28], [.06, .42], [.2, .52], [.29, .74], [.31, .98], [.27, .98], [.22, .72], [0, .6]].map(([r, h]) => [r * k, h * k]), 0xffcf5a, x, y, z, {plain: true}, 18);
        [-1, 1].forEach((s) => [[.3, .9, .52, 1.06], [.3, .78, .48, .88], [.27, .66, .42, .71]].forEach(([a, b, c, d]) => kit.stick([x + s * a * k, y + b * k, z], [x + s * c * k, y + d * k, z], .028 * k, 0xffe08a, null, 5)));
    },
    lantern: (kit, x, y, z, k) => {
        kit.round([[.3, 0], [.32, .08], [.2, .16]].map(([r, h]) => [r * k, h * k]), 0x8f9fae, x, y, z, null, 12); kit.round([[.17, .16], [.24, .36], [.2, .6], [.12, .68]].map(([r, h]) => [r * k, h * k]), 0xffd98a, x, y, z, {glow: true}, 12); kit.round([[.24, .66], [.2, .76], [.07, .86], [0, .87]].map(([r, h]) => [r * k, h * k]), 0x8f9fae, x, y, z, null, 12);
        for (let i = 0; i < 4; i++) { const a = i * TURN / 4 + .4; kit.stick([x + Math.cos(a) * .28 * k, y + .1 * k, z + Math.sin(a) * .28 * k], [x + Math.cos(a) * .22 * k, y + .7 * k, z + Math.sin(a) * .22 * k], .02 * k, 0xa9b7c4, null, 4); }
        kit.shine(x, y + .42 * k, z, 1.9 * k, 0xffb45a, .45);
    }
};

/** The rooms of this file, as table3dScene.js has its own. */
export const MoreRooms = More;

/** One keepsake as meshes: id as worn ("shelf-dice"), or null when there is no such thing. */
export function keepsake(id, x, z, size) {
    const make = Keepsakes[String(id).replace(/^shelf-/, "")];
    if (!make || !/^shelf-/.test(id)) return null;
    const kit = new Kit({sky: 0xb9bfca, ground: 0x50545f, lamps: [{x: x - 2, y: 4, z: z + 3, color: 0xfff0d8, power: .9, reach: 6}]}, 9);
    kit.shadow(x + .05, z + .08, 1.5 * size, 1.4 * size, -.024);
    make(kit, x, .004, z, size);
    return kit.done();
}
