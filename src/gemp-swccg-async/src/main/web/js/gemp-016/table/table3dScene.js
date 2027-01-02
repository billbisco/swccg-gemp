/**
 * The 3D table's picture (ticket 1905): draws a plan of Table3dLayout with Three.js, moves the camera, and says
 * which card is under the mouse. It knows nothing of the game.
 *
 * Kept cheap on purpose (docs/table-3d.md): a frame is drawn only when something changed; one shape for all cards; their
 * edges, shadows and glows are one draw call each; no lights and no shadow maps; small pictures, and the whole scan only
 * for the few cards that are large on the screen; pictures nobody shows any more are given back.
 *
 * Directions: x to the right, y up, z towards my seat. A flat card is the shape in x and y turned by -90 degrees about x,
 * so its top points to -z, away from me. Yaw is counter-clockwise seen from above. test/js/table3dTests.js checks both.
 */
import * as THREE from "../../three/three-r188-table.min.js";

const W = 1, H = 1.4, CORNER = .055, FLAT = -Math.PI / 2;
const GLOW = {can: 0x5fd068, picked: 0xffffff, lit: 0xffe14d};
const ease = (t) => t < .5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;
const clamp = (v, low, high) => Math.max(low, Math.min(high, v));

/** Pictures of cards as textures, each once, with a count of who shows it. */
class Pictures {
    static IDLE = 30;

    constructor(scene) {
        this.scene = scene;
        this.all = new Map();
        this.sharpness = 1;
    }

    /** lying: the shape is wider than high. A picture of the other kind is turned, so that it is never squeezed. */
    use(url, fallback, words, lying, size) {
        const key = (lying ? "l " : "p ") + (size || "") + " " + (url || "words " + words);
        let one = this.all.get(key);
        if (!one) {
            one = {key: key, users: 0, texture: null, ready: false, failed: false, waiting: []};
            this.all.set(key, one);
            this.load(one, url, fallback, words, lying, size || 280);
        }
        one.users++;
        return one;
    }

    release(one) {
        if (!one || --one.users > 0)
            return;
        // Moved to the end: the one not used for longest goes first
        this.all.delete(one.key);
        this.all.set(one.key, one);
        const idle = Array.from(this.all.values()).filter((o) => o.users <= 0);
        idle.slice(0, Math.max(0, idle.length - Pictures.IDLE)).forEach((o) => this.drop(o));
    }

    drop(one) {
        this.all.delete(one.key);
        one.gone = true;
        if (one.texture) one.texture.dispose();
        one.texture = null;
    }

    /** WebGL takes a picture of another site only when that site allows it, and the browser may have kept an answer without the permission. */
    static address(url) {
        const full = new URL(url.replace("https://wiki.swccg.com/images/", "https://swccg.com/wiki/images/"), location.href);
        if (full.origin !== location.origin && /^http/.test(full.protocol))
            full.searchParams.set("table", "3d");
        return full.href;
    }

    load(one, url, fallback, words, lying, size) {
        const done = (source) => {
            if (one.gone)
                return;
            const texture = one.texture = source instanceof HTMLCanvasElement ? new THREE.CanvasTexture(source) : new THREE.Texture(source);
            texture.colorSpace = THREE.SRGBColorSpace;
            texture.minFilter = THREE.LinearMipmapLinearFilter;
            texture.anisotropy = this.sharpness;
            texture.needsUpdate = true;
            one.ready = true;
            one.waiting.splice(0).forEach((f) => f());
            this.scene.request();
        };
        const fail = () => { one.failed = true; done(Pictures.words(words, lying)); };
        const attempt = (address, next) => {
            const image = new Image();
            image.crossOrigin = "anonymous";
            image.decoding = "async";
            image.onload = () => {
                const w = image.naturalWidth || W * 200, h = image.naturalHeight || H * 200, turn = w > h !== lying;
                if (!turn && Math.max(w, h) <= size * 1.1)
                    return done(image);
                const scale = Math.min(1, size / Math.max(w, h)), canvas = document.createElement("canvas"), pen = canvas.getContext("2d");
                canvas.width = Math.round((turn ? h : w) * scale);
                canvas.height = Math.round((turn ? w : h) * scale);
                pen.imageSmoothingQuality = "high";
                if (turn) { pen.translate(canvas.width, 0); pen.rotate(Math.PI / 2); }
                pen.drawImage(image, 0, 0, w * scale, h * scale);
                done(canvas);
            };
            image.onerror = next;
            image.src = address;
        };
        if (!url)
            return fail();
        attempt(Pictures.address(url), fallback && fallback !== url ? () => attempt(Pictures.address(fallback), fail) : fail);
    }

    /** A card is never blank: without a picture it says what it is. */
    static words(text, lying) {
        const canvas = document.createElement("canvas"), pen = canvas.getContext("2d"), w = canvas.width = lying ? 280 : 200, h = canvas.height = lying ? 200 : 280;
        pen.fillStyle = "#26303a"; pen.fillRect(0, 0, w, h);
        pen.strokeStyle = "#8b98a5"; pen.lineWidth = 6; pen.strokeRect(5, 5, w - 10, h - 10);
        pen.fillStyle = "#eef1f4"; pen.font = "bold 24px Arial"; pen.textAlign = "center";
        const lines = [""];
        String(text || "Card").split(/\s+/).forEach((word) => {
            const line = (lines[lines.length - 1] + " " + word).trim();
            if (pen.measureText(line).width > w - 30 && lines[lines.length - 1]) lines.push(word); else lines[lines.length - 1] = line;
        });
        lines.slice(0, 7).forEach((line, i) => pen.fillText(line, w / 2, h / 2 + (i - (Math.min(7, lines.length) - 1) / 2) * 29 + 8, w - 20));
        return canvas;
    }

    dispose() {
        Array.from(this.all.values()).forEach((one) => this.drop(one));
    }
}

/** What the table stands on and looks like. Everything is painted here, no picture is loaded. More of them: table3dRooms.js. */
export const Rooms = {
    paint: function (w, h, draw) {
        const canvas = document.createElement("canvas");
        canvas.width = w; canvas.height = h;
        draw(canvas.getContext("2d"), w, h);
        const texture = new THREE.CanvasTexture(canvas);
        texture.colorSpace = THREE.SRGBColorSpace;
        texture.anisotropy = 4;
        return texture;
    },

    /** The same "random" numbers each time. */
    dice: (seed) => () => { seed = (seed * 16807) % 2147483647; return seed / 2147483647; },

    /** Light from a lamp above the middle, darker to the edges. */
    light: function (pen, w, h, middle, edge) {
        const glow = pen.createRadialGradient(w / 2, h * .45, 0, w / 2, h / 2, Math.hypot(w, h) * .55);
        glow.addColorStop(0, middle); glow.addColorStop(1, edge);
        pen.fillStyle = glow; pen.fillRect(0, 0, w, h);
    },

    convention: {
        back: 0x0b0e13, side: 0x0a1420, top: 0x10233a, skirt: 3.2,
        cloth: (width, depth) => Rooms.paint(1024, Math.round(clamp(1024 * depth / width, 256, 2048)), (pen, w, h) => {
            const roll = Rooms.dice(7);
            pen.fillStyle = "#16324f"; pen.fillRect(0, 0, w, h);
            pen.globalAlpha = .05;
            for (let i = 0; i < 9000; i++) { pen.fillStyle = roll() < .5 ? "#fff" : "#000"; pen.fillRect(roll() * w, roll() * h, 1 + roll() * 3, 1); }
            pen.globalAlpha = 1;
            Rooms.light(pen, w, h, "rgba(140,185,230,.20)", "rgba(2,6,12,.62)");
        }),
        floor: () => Rooms.paint(256, 256, (pen, w, h) => {
            const roll = Rooms.dice(3);
            pen.fillStyle = "#1a1d24"; pen.fillRect(0, 0, w, h);
            for (let i = 0; i < 1400; i++) { pen.fillStyle = ["#20242d", "#15181e", "#262232"][Math.floor(roll() * 3)]; pen.fillRect(roll() * w, roll() * h, 4, 4); }
        }),
        others: true
    },

    kitchen: {
        back: 0x1c1510, side: 0x4a2c17, top: 0x8a5a33, skirt: .45,
        cloth: (width, depth) => Rooms.paint(1024, Math.round(clamp(1024 * depth / width, 256, 2048)), (pen, w, h) => {
            const roll = Rooms.dice(11), planks = Math.max(3, Math.round(depth / 2.1));
            for (let p = 0; p < planks; p++) {
                const y = p * h / planks, tone = 72 + roll() * 20;
                pen.fillStyle = "hsl(25, 42%, " + (tone * .36).toFixed(1) + "%)"; pen.fillRect(0, y, w, h / planks + 1);
                for (let i = 0; i < 60; i++) {
                    const at = y + roll() * h / planks, wave = roll() * 5;
                    pen.strokeStyle = roll() < .6 ? "rgba(40,20,6,.16)" : "rgba(255,214,160,.07)"; pen.lineWidth = .6 + roll() * 1.6;
                    pen.beginPath(); pen.moveTo(0, at); pen.bezierCurveTo(w * .3, at + wave, w * .6, at - wave, w, at + wave / 2); pen.stroke();
                }
                pen.fillStyle = "rgba(20,10,4,.55)"; pen.fillRect(0, y, w, 1.5);
            }
            Rooms.light(pen, w, h, "rgba(255,226,170,.22)", "rgba(20,8,0,.5)");
        }),
        floor: () => Rooms.paint(256, 256, (pen, w, h) => {
            pen.fillStyle = "#2f2822"; pen.fillRect(0, 0, w, h);
            pen.fillStyle = "#2a241f"; pen.fillRect(0, 0, w / 2, h / 2); pen.fillRect(w / 2, h / 2, w / 2, h / 2);
            pen.strokeStyle = "#211c18"; pen.lineWidth = 3; pen.strokeRect(0, 0, w / 2, h / 2); pen.strokeRect(w / 2, h / 2, w / 2, h / 2);
        }),
        others: false
    }
};

export class Table3dScene {
    static FOV = 34;
    // From straight above (0) to low over the table; my seat looks at this angle
    static TILT = {least: .02, most: 1.22, seat: .62};
    static MOVE = 380;
    static SHARP = {desktop: 24, phone: 8};

    /** options: {canvas, phone, url(card) -> {small, full}, words(card), framed(scene), lost()} */
    constructor(options) {
        this.o = options;
        this.canvas = options.canvas;
        this.renderer = new THREE.WebGLRenderer({canvas: this.canvas, antialias: true, alpha: false, powerPreference: "low-power"});
        this.scene = new THREE.Scene();
        this.camera = new THREE.PerspectiveCamera(Table3dScene.FOV, 1, .5, 400);
        this.pictures = new Pictures(this);
        this.pictures.sharpness = Math.min(options.phone ? 4 : 8, this.renderer.capabilities.getMaxAnisotropy());
        this.cards = new Map();
        this.plan = null;
        this.room = null;
        this.simple = false;
        this.insets = {left: 0, right: 0, top: 0, bottom: 0};
        // Where the camera looks: a point on the table, how far away, how tilted, how far walked around the table
        this.view = {x: 0, z: 0, far: 20, tilt: Table3dScene.TILT.seat, turn: 0};
        this.seat = null;
        this.own = false;      // the player moved the camera: it stays there
        this.visiting = null;  // where it was before it went to look at a battle
        this.flight = null;
        this.frames = 0;
        this.asked = 0;
        this.hovered = null;
        this.width = this.height = 1;
        this.rugs = {meshes: [], pictures: new Map(), look: "[]"};
        this.shapes();
        this.onLost = (e) => { e.preventDefault(); this.away = true; clearTimeout(this.waitLost); this.waitLost = setTimeout(() => { if (this.away && !document.hidden) this.o.lost(); }, 4000); };
        this.onBack = () => { this.away = false; clearTimeout(this.waitLost); this.request(); };
        this.onSeen = () => { if (!document.hidden && this.away) this.onLost({preventDefault() {}}); else this.request(); };
        this.canvas.addEventListener("webglcontextlost", this.onLost);
        this.canvas.addEventListener("webglcontextrestored", this.onBack);
        document.addEventListener("visibilitychange", this.onSeen);
    }

    // ---- shapes shared by all cards

    shapes() {
        const round = (w, h, r) => {
            const s = new THREE.Shape(), x = w / 2, y = h / 2;
            s.moveTo(-x + r, -y); s.lineTo(x - r, -y); s.quadraticCurveTo(x, -y, x, -y + r); s.lineTo(x, y - r); s.quadraticCurveTo(x, y, x - r, y);
            s.lineTo(-x + r, y); s.quadraticCurveTo(-x, y, -x, y - r); s.lineTo(-x, -y + r); s.quadraticCurveTo(-x, -y, -x + r, -y);
            return s;
        };
        this.round = round;
        const face = (w, h) => {
            const g = new THREE.ShapeGeometry(round(w, h, CORNER), 4), at = g.attributes.position, uv = g.attributes.uv;
            for (let i = 0; i < at.count; i++) uv.setXY(i, at.getX(i) / w + .5, at.getY(i) / h + .5);
            return g;
        };
        this.upright = face(W, H);
        this.lying = face(H, W);
        this.bodyShape = new THREE.ExtrudeGeometry(round(W, H, CORNER), {depth: 1, bevelEnabled: false, curveSegments: 3});
        this.bodyShape.rotateX(FLAT); // stands on the table: 0 to 1 high
        this.sheet = new THREE.PlaneGeometry(1, 1);
        this.sheet.rotateX(FLAT);
        const soft = Rooms.paint(64, 64, (pen) => { pen.filter = "blur(6px)"; pen.fillStyle = "#000"; pen.fillRect(12, 12, 40, 40); });
        const glow = Rooms.paint(128, 176, (pen, w, h) => { // a frame with a soft outside
            [[16, .25], [10, .55], [5, 1]].forEach(([wide, alpha]) => { pen.globalAlpha = alpha; pen.strokeStyle = "#fff"; pen.lineWidth = wide; pen.lineJoin = "round"; pen.strokeRect(10, 10, w - 20, h - 20); });
        });
        const sheet = (map, color) => new THREE.MeshBasicMaterial({map: map, color: color, transparent: true, depthWrite: false});
        this.materials = {body: new THREE.MeshBasicMaterial({color: 0xb9b2a3}), shadow: sheet(soft, 0xffffff), glow: sheet(glow, 0xffffff), mat: sheet(null, 0x8fb8e6), slot: sheet(glow, 0x9fb4c8)};
        this.materials.shadow.opacity = .6;
        this.materials.mat.opacity = .09;
        this.materials.slot.opacity = .22;
        this.painted = [soft, glow];
        this.many = {};
        this.fixed = [];
    }

    /** One draw call for all edges, all shadows, all glows; grows when there are more cards. */
    crowd(name, shape, count) {
        let mesh = this.many[name];
        if (!mesh || mesh.instanceMatrix.count < count) {
            if (mesh) { this.scene.remove(mesh); mesh.dispose(); }
            mesh = this.many[name] = new THREE.InstancedMesh(shape, this.materials[name], Math.max(64, Math.ceil(count * 1.5)));
            mesh.instanceMatrix.setUsage(THREE.DynamicDrawUsage);
            mesh.frustumCulled = false;
            mesh.renderOrder = {shadow: 2, glow: 3}[name] || 0;
            this.scene.add(mesh);
        }
        return mesh;
    }

    // ---- what is on the table

    /** settings: {simple, room, insets, width, height} */
    show(plan, settings) {
        const first = this.plan === null;
        this.plan = plan;
        this.simple = settings.simple;
        this.size(settings.width, settings.height, settings.insets);
        this.furnish(settings.room, plan);
        const now = performance.now(), left = new Set(this.cards.keys());
        plan.items.forEach((item, index) => {
            const key = String(item.id);
            left.delete(key);
            let card = this.cards.get(key);
            const to = {x: item.x, y: item.y, z: item.z, yaw: item.yaw + this.nudge(item)};
            if (!card) {
                card = {mesh: new THREE.Mesh(item.lying ? this.lying : this.upright, new THREE.MeshBasicMaterial({color: 0x2b333c})), at: Object.assign({}, to), flip: 0};
                card.mesh.renderOrder = 1;
                this.scene.add(card.mesh);
                this.cards.set(key, card);
                // A new card comes from the hand of its player; the top of a pile is just there
                const hand = plan.hands.find((h) => h.player === item.player);
                if (!first && !this.simple && item.from)
                    this.glide(card, item.from, to, now, true);
                else if (!first && !this.simple && !item.pile)
                    this.glide(card, item.near === false ? {x: hand ? hand.x : 0, y: 1, z: -plan.depth / 2, yaw: 0} : {x: 0, y: 2.5, z: plan.depth / 2 + 1, yaw: 0}, to, now, true);
            } else if (Math.abs(card.to.x - to.x) + Math.abs(card.to.y - to.y) + Math.abs(card.to.z - to.z) + Math.abs(card.to.yaw - to.yaw) > .001) {
                if (this.simple || first) { card.at = Object.assign({}, to); card.move = null; }
                else this.glide(card, card.at, to, now, Math.hypot(card.at.x - to.x, card.at.z - to.z) > 1.2);
            }
            card.to = to;
            this.dress(card, item, first);
            card.item = item;
        });
        left.forEach((key) => this.remove(key));
        this.fans(plan);
        this.ground(plan);
        this.layRugs((plan.rugs || []).filter((r) => r.picture));
        this.layKeepsakes((plan.rugs || []).filter((r) => r.shelf));
        this.home(first);
        this.moved = true;
        this.request();
        this.rest();
    }

    /** Cards laid down by hand are never quite straight. Piles and cards under others are neat. */
    nudge(item) {
        if (this.simple || item.pile || item.thick !== item.y + item.thick)
            return 0;
        let n = 0;
        String(item.id).split("").forEach((c) => n = (n * 31 + c.charCodeAt(0)) % 997);
        return (n / 997 - .5) * .028;
    }

    glide(card, from, to, now, high) {
        card.move = {from: Object.assign({}, from), to: to, start: now, high: high ? .9 : .15};
        card.at = Object.assign({}, from);
    }

    /** The picture; another one (a card turned over) comes with a turn. */
    dress(card, item, first) {
        const url = this.o.url(item.card), words = this.o.words(item.card), look = [url.small, url.full, item.lying, url.small ? "" : words].join(" ");
        card.mesh.geometry = item.lying ? this.lying : this.upright;
        if (card.look === look)
            return;
        const before = card.picture, turning = card.look !== undefined && !first && !this.simple && !item.pile;
        card.look = look;
        card.full = url.full;
        this.sharpen(card, null);
        card.picture = this.pictures.use(url.small, url.full, words, item.lying);
        const put = () => {
            if (card.gone || card.look !== look) return;
            const change = () => { card.changing = null; this.wear(card); if (before) this.pictures.release(before); };
            if (turning) { card.turn = {start: performance.now(), change: change}; this.request(); } else change();
        };
        if (card.picture.ready) put(); else card.picture.waiting.push(put);
    }

    wear(card) {
        const one = card.sharp && card.sharp.ready ? card.sharp : card.picture;
        if (!one || !one.texture || card.gone)
            return;
        const fresh = card.mesh.material.map === null;
        card.mesh.material.map = one.texture;
        card.mesh.material.color.set(0xffffff);
        if (fresh) card.mesh.material.needsUpdate = true;
        this.request();
    }

    remove(key) {
        const card = this.cards.get(key);
        this.cards.delete(key);
        card.gone = true;
        this.scene.remove(card.mesh);
        card.mesh.material.dispose();
        this.pictures.release(card.picture);
        if (card.sharp) this.pictures.release(card.sharp);
        if (this.hovered === key) this.hovered = null;
    }

    /** The hands of the others: backs, standing at the edge of the table as somebody holds them. */
    fans(plan) {
        const look = JSON.stringify(plan.hands.map((h) => [h.player, h.count, h.x, h.z, h.back]));
        if (this.fansFor === look)
            return;
        this.fansFor = look;
        (this.fanCards || []).forEach((m) => { this.scene.remove(m.mesh); m.mesh.material.dispose(); this.pictures.release(m.picture); });
        this.fanCards = [];
        plan.hands.forEach((hand) => {
            if (!hand.back) return;
            const n = hand.count, step = Math.min(.42, 4.2 / Math.max(1, n - 1)), lean = Math.min(.085, .8 / Math.max(1, n - 1));
            for (let i = 0; i < n; i++) {
                const f = i - (n - 1) / 2, mesh = new THREE.Mesh(this.upright, new THREE.MeshBasicMaterial({color: 0x2b333c, side: THREE.DoubleSide}));
                mesh.scale.setScalar(.8);
                mesh.position.set(hand.x + f * step, .62 - Math.abs(f) * Math.abs(f) * .012, hand.z + i * .012);
                mesh.rotation.set(-.5, 0, -f * lean);
                this.scene.add(mesh);
                const one = {mesh: mesh, picture: this.pictures.use(hand.back.small, hand.back.full, "Card", false)};
                const put = () => { if (one.picture.texture && mesh.parent) { mesh.material.map = one.picture.texture; mesh.material.color.set(0xffffff); mesh.material.needsUpdate = true; this.request(); } };
                if (one.picture.ready) put(); else one.picture.waiting.push(put);
                this.fanCards.push(one);
            }
        });
    }

    /** The places of the systems with their names, and where piles lie: only built again when they changed. */
    ground(plan) {
        const look = JSON.stringify([plan.mats, plan.slots]);
        if (this.groundFor === look)
            return;
        this.groundFor = look;
        this.fixed.forEach((m) => { this.scene.remove(m); if (m.own) { m.material.map.dispose(); m.material.dispose(); } });
        this.fixed = [];
        const lay = (material, x, z, w, h, y, order) => {
            const mesh = new THREE.Mesh(this.sheet, material);
            mesh.position.set(x, y, z); mesh.scale.set(w, 1, h); mesh.renderOrder = order;
            this.scene.add(mesh); this.fixed.push(mesh);
            return mesh;
        };
        plan.slots.forEach((s) => lay(this.materials.slot, s.x, s.z, W * 1.06, H * 1.06, .003, 0));
        plan.mats.forEach((m) => {
            const pad = .17, w = m.x1 - m.x0 + 2 * pad, h = m.z1 - m.z0 + 2 * pad;
            lay(m.fight ? this.fire() : this.materials.mat, (m.x0 + m.x1) / 2, (m.z0 + m.z1) / 2, w, h, m.fight ? .0035 : .002, 0);
            if (!m.name) return;
            // The name is printed on the table, along the left edge of its place
            const texture = Rooms.paint(512, 64, (pen) => { pen.fillStyle = "#dfeaf6"; pen.font = "bold 40px Arial"; pen.textBaseline = "middle"; pen.textAlign = "left"; pen.letterSpacing = "3px"; pen.fillText(m.name.toUpperCase(), 4, 34, 504); });
            const name = lay(new THREE.MeshBasicMaterial({map: texture, transparent: true, opacity: .55, depthWrite: false}), m.x0 - pad - .17, m.z1 + pad - 1.7, .425, 3.4, .004, 0);
            name.own = true;
            // Read from bottom to top: the sheet itself is turned, so its length is its x
            name.scale.set(3.4, 1, .425); name.rotation.y = Math.PI / 2;
        });
    }

    /** The mats that players bought (#2003), each on its player's side. Nothing is loaded without one; each picture once. */
    layRugs(rugs) {
        const look = JSON.stringify(rugs), all = this.rugs;
        if (all.look === look)
            return;
        all.look = look;
        this.clearRugs();
        all.pictures.forEach((one, url) => { if (!rugs.some((r) => r.picture === url)) { one.texture.dispose(); one.image.onload = null; all.pictures.delete(url); } });
        rugs.forEach((rug) => {
            let one = all.pictures.get(rug.picture);
            if (!one) {
                const image = new Image(), texture = new THREE.Texture(image);
                texture.colorSpace = THREE.SRGBColorSpace;
                texture.anisotropy = this.pictures.sharpness;
                one = {image: image, texture: texture, ready: false};
                all.pictures.set(rug.picture, one);
                image.onload = () => { one.ready = texture.needsUpdate = true; all.meshes.forEach((m) => m.visible = m.visible || m.of === one); this.request(); };
                image.src = rug.picture; // it lies there once it has come; without it the table is as usual
            }
            const w = rug.x1 - rug.x0, h = rug.z1 - rug.z0, aspect = 7 / 3, across = Math.min(1, w / h / aspect), down = Math.min(1, h * aspect / w);
            [[.05, null], [0, one.texture]].forEach(([hem, map]) => {
                const shape = new THREE.ShapeGeometry(this.round(w + 2 * hem, h + 2 * hem, .2 + hem), 5), at = shape.attributes.position, uv = shape.attributes.uv;
                for (let i = 0; i < at.count; i++) uv.setXY(i, .5 + at.getX(i) / w * across, .5 + at.getY(i) / h * down); // the middle of the picture, never squeezed
                const mesh = new THREE.Mesh(shape, new THREE.MeshBasicMaterial({map: map, color: map ? 0xffffff : 0x05080c, transparent: true, depthWrite: false}));
                mesh.rotation.x = FLAT;
                mesh.position.set((rug.x0 + rug.x1) / 2, map ? .0017 : .0015, (rug.z0 + rug.z1) / 2);
                mesh.renderOrder = map ? -1 : -2; // under everything else that lies flat
                mesh.visible = one.ready;
                mesh.of = one;
                this.scene.add(mesh);
                all.meshes.push(mesh);
            });
        });
    }

    clearRugs() {
        this.rugs.meshes.splice(0).forEach((m) => { this.scene.remove(m); m.geometry.dispose(); m.material.dispose(); });
    }

    /** The file with the other rooms and the keepsakes (#2018), fetched once; then the table is set again. */
    more() {
        if (!this.fetching) {
            this.fetching = import("./table3dRooms.js").then((module) => { this.extra = module; }, () => { this.extra = {MoreRooms: {}, keepsake: () => null}; }); // without it the usual room stays
            this.fetching.then(() => {
                if (this.ended || !this.plan) return;
                this.furnish(this.wanted, this.plan);
                this.layKeepsakes((this.plan.rugs || []).filter((r) => r.shelf));
                this.moved = true;
                this.request();
            });
        }
        return null;
    }

    /** What players have earned stands at the left end of their edge (#2016). */
    layKeepsakes(rugs) {
        const narrow = this.o.phone && this.width < this.height, size = narrow || rugs.length && this.plan.rugs.length > 2 && rugs[0].x1 - rugs[0].x0 < 12 ? .5 : .8, look = JSON.stringify(rugs.map((r) => [r.shelf, r.x0, r.z0, r.z1, size]));
        if (this.keepsakesFor === look || rugs.length && !(this.extra || this.more()))
            return;
        this.keepsakesFor = look;
        this.clear(this.keepsakes);
        this.keepsakes = {things: [], maps: []};
        rugs.forEach((r) => {
            const near = r.z0 + r.z1 > 0, made = this.extra.keepsake(r.shelf, r.x0 + (narrow ? .22 : size < .8 ? -.05 : .08), near ? r.z1 - .75 : r.z0 + .75, size);
            if (!made) return;
            made.things.forEach((m) => { m.renderOrder = m.renderOrder < 0 ? 0 : m.renderOrder; this.scene.add(m); });
            this.keepsakes.things.push(...made.things);
            this.keepsakes.maps.push(...made.maps);
        });
    }

    fire() {
        return this.materials.fight || (this.materials.fight = new THREE.MeshBasicMaterial({color: 0xff7a4d, transparent: true, opacity: .2, depthWrite: false}));
    }

    /** The table itself and what is around it. Its size goes in steps, so that it is not built again with every card. */
    furnish(name, plan) {
        this.wanted = name;
        let room = Rooms[name] || (this.extra || this.more() || {MoreRooms: {}}).MoreRooms[name];
        if (!room) { name = "convention"; room = Rooms.convention; }
        const step = (v) => Math.ceil(v / 2) * 2, width = step(plan.width + .6), depth = step(plan.depth + .4), look = [name, width, depth].join();
        if (this.roomFor === look)
            return;
        this.roomFor = look;
        this.clearRoom();
        const cloth = room.cloth(width, depth), things = [], maps = [cloth], add = (shape, material, x, y, z) => {
            const mesh = new THREE.Mesh(shape, material);
            mesh.position.set(x, y, z);
            this.scene.add(mesh); things.push(mesh);
            return mesh;
        };
        const plain = (color) => new THREE.MeshBasicMaterial({color: color}), side = plain(room.side), top = new THREE.MeshBasicMaterial({map: cloth});
        add(new THREE.BoxGeometry(width, room.skirt, depth), [side, side, top, side, side, side], 0, -room.skirt / 2, 0);
        let tall = [];
        if (room.build) {
            const made = room.build(width, depth);
            made.things.forEach((m) => this.scene.add(m));
            things.push(...made.things); maps.push(...made.maps);
            tall = made.tall;
        } else {
            const floor = room.floor();
            maps.push(floor);
            floor.wrapS = floor.wrapT = THREE.RepeatWrapping;
            floor.repeat.set(30, 30);
            const ground = add(new THREE.PlaneGeometry(240, 240), new THREE.MeshBasicMaterial({map: floor}), 0, -7, 0);
            ground.rotation.x = FLAT;
            if (room.others) // other tables of the hall, far off in the dark
                for (let row = -2; row <= 1; row++) for (let n = -1; n <= 1; n++) {
                    if (row === 0 && n === 0) continue;
                    add(new THREE.BoxGeometry(width, 3.2, Math.min(depth, 9)), plain(0x14283f), n * (width + 7), -2, row * (depth + 11));
                }
            else { // four legs
                const leg = new THREE.BoxGeometry(.8, 7, .8);
                [[-1, -1], [1, -1], [-1, 1], [1, 1]].forEach(([x, z]) => add(leg, side, x * (width / 2 - .7), -3.9, z * (depth / 2 - .7)));
            }
        }
        this.scene.background = new THREE.Color(room.back);
        const fog = room.fog ? room.fog.map((far) => far + width + depth) : [30 + width, 90 + width * 2];
        this.scene.fog = new THREE.Fog(room.back, fog[0], fog[1]);
        this.room = {things: things, maps: maps, tall: tall};
    }

    /** A wall between the camera and the table is left out, as in a doll's house. */
    lookIn() {
        const at = this.camera.position;
        if (this.room) this.room.tall.forEach((t) => t.mesh.visible = at.x * t.x + at.z * t.z < t.at - 1.5);
    }

    clear(made) {
        if (!made) return;
        made.things.forEach((m) => { this.scene.remove(m); m.geometry.dispose(); [].concat(m.material).forEach((x) => x.dispose()); });
        made.maps.forEach((t) => t.dispose());
    }

    clearRoom() {
        this.clear(this.room);
        this.room = null;
    }

    // ---- the camera

    size(width, height, insets) {
        this.insets = insets;
        if (width === this.width && height === this.height)
            return;
        this.width = Math.max(1, width); this.height = Math.max(1, height);
        this.renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, this.o.phone ? 1.5 : 2));
        this.renderer.setSize(this.width, this.height);
        this.camera.aspect = this.width / this.height;
        this.camera.updateProjectionMatrix();
        this.moved = true;
    }

    /** One place works out where the camera is; everything else asks the camera. turn 0: I sit at +z and look to -z. */
    aim(view, camera) {
        const c = camera || this.camera, out = Math.sin(view.tilt) * view.far;
        c.position.set(view.x + Math.sin(view.turn) * out, Math.cos(view.tilt) * view.far, view.z + Math.cos(view.turn) * out);
        // Straight above, "up" on the screen is still away from my seat
        c.up.set(-Math.sin(view.turn) * Math.cos(view.tilt), Math.sin(view.tilt), -Math.cos(view.turn) * Math.cos(view.tilt));
        c.lookAt(view.x, 0, view.z);
        c.updateMatrixWorld();
        return c;
    }

    /** The view from this angle in which a box on the table just fills the free part of the screen. */
    fitting(box, tilt, turn, closest) {
        const camera = this.camera.clone(), view = {x: (box.x0 + box.x1) / 2, z: (box.z0 + box.z1) / 2, far: Math.max(20, (box.x1 - box.x0) * 1.4), tilt: tilt, turn: turn};
        const i = this.insets, left = i.left / this.width * 2 - 1, right = 1 - i.right / this.width * 2, top = 1 - i.top / this.height * 2, bottom = i.bottom / this.height * 2 - 1;
        const corners = [[box.x0, box.z0], [box.x1, box.z0], [box.x0, box.z1], [box.x1, box.z1]], point = new THREE.Vector3();
        for (let n = 0; n < 14; n++) {
            this.aim(view, camera);
            const seen = {x0: 9, x1: -9, y0: 9, y1: -9};
            corners.forEach(([x, z]) => [0, box.high || 0].forEach((y) => {
                point.set(x, y, z).project(camera);
                seen.x0 = Math.min(seen.x0, point.x); seen.x1 = Math.max(seen.x1, point.x); seen.y0 = Math.min(seen.y0, point.y); seen.y1 = Math.max(seen.y1, point.y);
            }));
            const by = Math.max((seen.x1 - seen.x0) / Math.max(.2, right - left), (seen.y1 - seen.y0) / Math.max(.2, top - bottom));
            view.far = clamp(view.far * by, closest || 3, 150);
            // The middle of what is seen goes to the middle of the free part
            const half = Math.tan(camera.fov * Math.PI / 360) * view.far, dx = ((seen.x0 + seen.x1) / 2 - (left + right) / 2) * half * camera.aspect, dy = ((seen.y0 + seen.y1) / 2 - (top + bottom) / 2) * half / Math.max(.35, Math.cos(tilt));
            view.x += dx * Math.cos(turn) - dy * Math.sin(turn);
            view.z += -dx * Math.sin(turn) - dy * Math.cos(turn);
        }
        return view;
    }

    table() {
        const p = this.plan;
        return {x0: -p.width / 2 + .35, x1: p.width / 2 - .35, z0: -p.depth / 2 + .2, z1: p.depth / 2 - .4, high: .1};
    }

    /** From my seat, with everything on the screen, unless the player went elsewhere. */
    home(jump) {
        this.seat = this.fitting(this.table(), this.o.phone && this.width < this.height ? .38 : Table3dScene.TILT.seat, 0);
        this.most = this.seat.far * 1.5;
        if (!this.own && !this.visiting)
            this.fly(this.seat, jump);
    }

    preset(name) {
        this.looking = null;
        this.visiting = null;
        this.own = name !== "seat";
        this.fly(name === "above" ? this.fitting(this.table(), Table3dScene.TILT.least, 0) : name === "across" ? this.fitting(this.table(), Table3dScene.TILT.seat, Math.PI) : this.seat);
    }

    /** To the place of one player at the table; a second time back to my seat. */
    look(index) {
        const area = this.plan && this.plan.areas[index], seat = this.looking !== index && area;
        this.looking = seat ? index : null;
        if (!seat) return this.preset("seat");
        this.visiting = null;
        this.own = true;
        this.fly(this.fitting({x0: area.x0 - .3, x1: area.x1 + .3, z0: area.z0 - .3, z1: area.z1 + .3, high: .1}, .45, 0, 6));
    }

    /** Goes to look at a fight, and back when it is over (null). Who moves the camera in between keeps it. also: cards that must be seen too. */
    visit(index, also) {
        const place = index == null || !this.plan ? null : this.plan.places[index];
        if (!place) {
            this.visited = null;
            if (this.visiting) { const back = this.visiting; this.visiting = null; this.own = back.own; this.fly(back.own ? back.view : this.seat); }
            return;
        }
        if (this.visited !== index) {
            this.visited = index;
            this.visiting = {own: this.own, view: Object.assign({}, this.view)};
        }
        if (!this.visiting)
            return;
        const w = Math.max(place.w, 3) / 2 + .9, h = Math.max(place.h, 2.6) / 2 + .5, box = {x0: place.x - w, x1: place.x + w, z0: place.z - h, z1: place.z + h, high: .1};
        (also || []).forEach((i) => {
            box.x0 = Math.min(box.x0, i.x - i.w); box.x1 = Math.max(box.x1, i.x + i.w);
            box.z0 = Math.min(box.z0, i.z - i.h * .7); box.z1 = Math.max(box.z1, i.z + i.h * .7);
        });
        this.fly(this.fitting(box, .55, 0, 7));
    }

    fly(view, jump) {
        const v = this.view;
        if (["x", "z", "far", "tilt", "turn"].every((k) => Math.abs(v[k] - view[k]) < .004) && !this.flight)
            return;
        if (jump || this.simple) {
            this.view = Object.assign({}, view); this.flight = null;
        } else if (!this.flight || ["x", "z", "far", "tilt", "turn"].some((k) => this.flight.to[k] !== view[k]))
            this.flight = {from: Object.assign({}, v), to: Object.assign({}, view), start: performance.now()};
        this.moved = true;
        this.request();
        this.rest();
    }

    /** The player moves the camera; it never leaves the table and never goes below it. */
    steer(change) {
        const v = this.view, t = Table3dScene.TILT, p = this.plan;
        this.flight = null;
        this.own = true;
        this.visiting = null;
        Object.assign(v, change);
        v.far = clamp(v.far, 4, Math.max(8, this.most || 40));
        v.tilt = clamp(v.tilt, t.least, t.most);
        if (p) { v.x = clamp(v.x, -p.width / 2, p.width / 2); v.z = clamp(v.z, -p.depth / 2, p.depth / 2); }
        this.moved = true;
        this.request();
        this.rest();
    }

    /** The point of the table under this point of the canvas, or null above the horizon. */
    under(x, y, height) {
        const ray = this.ray(x, y), t = ((height || 0) - ray.from.y) / ray.along.y;
        return ray.along.y < -.01 && t > 0 ? {x: ray.from.x + ray.along.x * t, z: ray.from.z + ray.along.z * t} : null;
    }

    ray(x, y) {
        this.aim(this.view);
        const from = this.camera.position.clone(), along = new THREE.Vector3(x / this.width * 2 - 1, 1 - y / this.height * 2, .5).unproject(this.camera).sub(from).normalize();
        return {from: from, along: along};
    }

    /** The table goes with the finger: the point that was under (x0, y0) is then under (x1, y1). */
    drag(x0, y0, x1, y1) {
        const a = this.under(x0, y0), b = this.under(x1, y1);
        if (a && b) {
            const most = this.view.far * .5; // near the horizon a small step is a long way
            this.steer({x: this.view.x + clamp(a.x - b.x, -most, most), z: this.view.z + clamp(a.z - b.z, -most, most)});
        }
    }

    /** Nearer by this factor; what is under the mouse stays there. */
    zoom(by, x, y) {
        const before = this.under(x, y);
        this.steer({far: this.view.far * by});
        const after = this.under(x, y);
        if (before && after) this.steer({x: this.view.x + before.x - after.x, z: this.view.z + before.z - after.z});
    }

    around(turn, tilt) {
        this.steer({turn: this.view.turn + turn, tilt: this.view.tilt + tilt});
    }

    // ---- which card

    /** The card under this point of the canvas: the first one that the line of sight meets. */
    pick(x, y) {
        if (!this.plan) return null;
        const ray = this.ray(x, y);
        let best = null, nearest = Infinity;
        this.cards.forEach((card, key) => {
            const at = card.at, item = card.item, t = (at.y + item.thick - ray.from.y) / ray.along.y;
            if (!(t > 0) || t >= nearest) return;
            const dx = ray.from.x + ray.along.x * t - at.x, dz = ray.from.z + ray.along.z * t - at.z, c = Math.cos(at.yaw), s = Math.sin(at.yaw);
            if (Math.abs(dx * c - dz * s) <= item.w / 2 && Math.abs(dx * s + dz * c) <= item.h / 2) { best = key; nearest = t; }
        });
        return best;
    }

    /** Where a card is on the canvas: {left, top, width, height}. */
    box(item) {
        const c = Math.cos(item.yaw), s = Math.sin(item.yaw), p = new THREE.Vector3(), b = {x0: Infinity, x1: -Infinity, y0: Infinity, y1: -Infinity};
        [[-1, -1], [1, -1], [-1, 1], [1, 1]].forEach(([u, v]) => {
            const x = u * item.w / 2, z = v * item.h / 2;
            p.set(item.x + x * c + z * s, item.y + item.thick, item.z - x * s + z * c).project(this.camera);
            const px = (p.x + 1) / 2 * this.width, py = (1 - p.y) / 2 * this.height;
            b.x0 = Math.min(b.x0, px); b.x1 = Math.max(b.x1, px); b.y0 = Math.min(b.y0, py); b.y1 = Math.max(b.y1, py);
        });
        return {left: b.x0, top: b.y0, width: b.x1 - b.x0, height: b.y1 - b.y0};
    }

    /** Where a point of the table is on the canvas. */
    spot(x, y, z) {
        const p = new THREE.Vector3(x, y, z).project(this.camera);
        return {x: (p.x + 1) / 2 * this.width, y: (1 - p.y) / 2 * this.height, seen: p.z < 1};
    }

    hover(key) {
        if (key === this.hovered) return;
        [this.hovered, key].forEach((k) => { const card = k == null ? null : this.cards.get(k); if (card) card.lifting = {start: performance.now(), from: card.lift || 0, to: k === key && !card.item.pile ? .16 : 0}; });
        this.hovered = key;
        this.request();
    }

    // ---- drawing

    request() {
        if (this.asked || this.ended || this.away)
            return;
        this.asked = requestAnimationFrame((now) => { this.asked = 0; this.frame(performance.now()); });
    }

    frame(now) {
        if (!this.plan || this.ended || document.hidden)
            return;
        let busy = false;
        const part = (start, length) => this.simple ? 1 : clamp((now - start) / length, 0, 1);
        if (this.flight) {
            const t = part(this.flight.start, 520), e = ease(t), f = this.flight;
            ["x", "z", "far", "tilt"].forEach((k) => this.view[k] = f.from[k] + (f.to[k] - f.from[k]) * e);
            const turn = Math.atan2(Math.sin(f.to.turn - f.from.turn), Math.cos(f.to.turn - f.from.turn)); // the shorter way around
            this.view.turn = t === 1 ? f.to.turn : f.from.turn + turn * e;
            if (t === 1) this.flight = null; else busy = true;
            this.moved = true;
        }
        this.cards.forEach((card) => {
            if (card.move) {
                const m = card.move, t = part(m.start, m.time || Table3dScene.MOVE), e = m.time ? t : ease(t); // what somebody drags goes evenly
                ["x", "y", "z", "yaw"].forEach((k) => card.at[k] = m.from[k] + (m.to[k] - m.from[k]) * e);
                card.at.y += Math.sin(t * Math.PI) * m.high;
                if (t === 1) { card.move = null; card.at = Object.assign({}, m.to); } else busy = true;
            }
            if (card.turn) {
                const t = part(card.turn.start, 420);
                if (t >= .5 && card.turn.change) { card.turn.change(); card.turn.change = null; }
                card.flip = t < .5 ? t * Math.PI : (t - 1) * Math.PI; // a quarter away, then the new side comes up
                if (t === 1) { card.turn = null; card.flip = 0; } else busy = true;
            }
            if (card.lifting) {
                const t = part(card.lifting.start, 120);
                card.lift = card.lifting.from + (card.lifting.to - card.lifting.from) * t;
                if (t === 1) card.lifting = null; else busy = true;
            }
        });
        this.place();
        this.aim(this.view);
        this.lookIn();
        this.renderer.render(this.scene, this.camera);
        this.frames++;
        if (this.o.framed) this.o.framed(this);
        if (busy) this.request();
    }

    /** Puts cards, edges, shadows and glows where they are now. */
    place() {
        const n = this.cards.size, body = this.crowd("body", this.bodyShape, n), shadow = this.crowd("shadow", this.sheet, n), glow = this.crowd("glow", this.sheet, n);
        const matrix = new THREE.Matrix4(), turn = new THREE.Quaternion(), flat = new THREE.Quaternion().setFromEuler(new THREE.Euler(FLAT, 0, 0)), angles = new THREE.Euler(0, 0, 0, "YXZ"), at = new THREE.Vector3(), size = new THREE.Vector3(), color = new THREE.Color();
        let i = 0, lit = 0;
        this.cards.forEach((card) => {
            const item = card.item, lift = card.lift || 0, y = card.at.y + lift, tall = item.w / (item.lying ? H : W);
            turn.setFromEuler(angles.set(0, card.at.yaw, card.flip || 0));
            card.mesh.position.set(card.at.x, y + item.thick + .0015, card.at.z);
            if (card.flip) card.mesh.position.y += Math.abs(Math.sin(card.flip)) * item.w / 2;
            card.mesh.quaternion.copy(turn).multiply(flat);
            card.mesh.scale.setScalar(tall);
            // The body is upright; a lying card is that body turned
            const quarter = new THREE.Quaternion().setFromEuler(angles.set(0, item.lying ? Math.PI / 2 : 0, 0));
            matrix.compose(at.set(card.at.x, card.mesh.position.y - item.thick - .0015, card.at.z), turn.clone().multiply(quarter), size.set(tall, item.thick, tall));
            body.setMatrixAt(i, matrix);
            const high = y - item.y + item.thick * .6, spread = .2 + high * .5;
            turn.setFromEuler(angles.set(0, card.at.yaw, 0));
            matrix.compose(at.set(card.at.x + .03 + high * .12, item.y + .0012, card.at.z + .05 + high * .2), turn, size.set((item.w + spread) * 1.25, 1, (item.h + spread) * 1.25));
            shadow.setMatrixAt(i, matrix);
            const state = item.card.glow ? "own" : item.card.state === "can" || item.card.state === "picked" ? item.card.state : item.card.lit ? "lit" : "";
            if (state) {
                const wide = item.lying ? item.h : item.w, long = item.lying ? item.w : item.h, more = .1 + this.view.far * .004; // as wide on the screen from far away
                matrix.compose(at.set(card.at.x, y + item.thick + .0008, card.at.z), item.lying ? turn.clone().multiply(quarter) : turn, size.set((wide + more) * 1.1, 1, (long + more) * 1.08));
                glow.setMatrixAt(lit, matrix);
                glow.setColorAt(lit++, color.set(item.card.glow || GLOW[state]));
            }
            i++;
        });
        body.count = shadow.count = n;
        glow.count = lit;
        [body, shadow, glow].forEach((m) => { m.instanceMatrix.needsUpdate = true; if (m.instanceColor) m.instanceColor.needsUpdate = true; });
    }

    // ---- at rest

    /** Once nothing moves: whole scans for the cards that are large on the screen now, small pictures for the others. */
    rest() {
        clearTimeout(this.resting);
        this.resting = setTimeout(() => {
            if (this.ended || !this.plan) return;
            if (this.flight) return this.rest();
            this.aim(this.view);
            const ratio = this.renderer.getPixelRatio(), large = [];
            this.cards.forEach((card) => {
                const b = this.box(card.item), long = Math.max(b.width, b.height) * ratio;
                if (long > 330 && b.left < this.width && b.top < this.height && b.left + b.width > 0 && b.top + b.height > 0) large.push([long, card]);
            });
            large.sort((a, b) => b[0] - a[0]);
            const sharp = new Set(large.slice(0, this.o.phone ? Table3dScene.SHARP.phone : Table3dScene.SHARP.desktop).map((l) => l[1]));
            this.cards.forEach((card) => this.sharpen(card, sharp.has(card) ? card.full : null));
            if (this.o.rested) this.o.rested(this);
        }, 350);
    }

    sharpen(card, url) {
        if ((card.sharpOf || null) === url)
            return;
        const before = card.sharp;
        card.sharpOf = url;
        card.sharp = null;
        if (url) {
            const one = card.sharp = this.pictures.use(url, null, this.o.words(card.item.card), card.item.lying, 720);
            const put = () => { if (card.sharp === one && !one.failed) this.wear(card); if (one.failed && card.sharp === one) { card.sharp = null; this.pictures.release(one); } };
            if (one.ready) put(); else one.waiting.push(put);
        }
        if (before) { this.wear(card); this.pictures.release(before); }
    }

    /** For the checks (tools/table-3d-check.py). */
    stats() {
        const info = this.renderer.info;
        return {frames: this.frames, textures: info.memory.textures, geometries: info.memory.geometries, calls: info.render.calls, triangles: info.render.triangles, cards: this.cards.size, room: (this.roomFor || "").split(",")[0], keepsakes: this.keepsakes ? this.keepsakes.things.length : 0, rugs: this.rugs.meshes.filter((m) => m.visible).length / 2, pictures: this.pictures.all.size,
            failed: Array.from(this.pictures.all.values()).filter((p) => p.failed).length, loading: Array.from(this.pictures.all.values()).filter((p) => !p.ready).length, ratio: this.renderer.getPixelRatio(), moving: !!this.asked || !!this.flight};
    }

    dispose() {
        this.ended = true;
        cancelAnimationFrame(this.asked);
        clearTimeout(this.resting); clearTimeout(this.waitLost);
        this.canvas.removeEventListener("webglcontextlost", this.onLost);
        this.canvas.removeEventListener("webglcontextrestored", this.onBack);
        document.removeEventListener("visibilitychange", this.onSeen);
        Array.from(this.cards.keys()).forEach((key) => this.remove(key));
        (this.fanCards || []).forEach((m) => m.mesh.material.dispose());
        this.fixed.forEach((m) => { if (m.own) { m.material.map.dispose(); m.material.dispose(); } });
        this.clearRoom();
        this.clear(this.keepsakes);
        this.layRugs([]);
        this.pictures.dispose();
        Object.values(this.many).forEach((m) => m.dispose());
        Object.values(this.materials).forEach((m) => m.dispose());
        this.painted.forEach((t) => t.dispose());
        [this.upright, this.lying, this.bodyShape, this.sheet].forEach((g) => g.dispose());
        this.renderer.dispose();
        this.renderer.forceContextLoss(); // browsers allow only a few of them
    }
}
