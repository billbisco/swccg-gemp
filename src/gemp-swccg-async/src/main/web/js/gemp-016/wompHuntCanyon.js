// Three.js canyon flight. Y is up.
// Start heading is 0: forward is (0, 0, -1), right is (1, 0, 0).
// Heading h faces (sin h, 0, -cos h). Right is (-forward.z, 0, forward.x).
// Distance camS increases as we fly. Chunks are built along that one path.
// Ground quads wind so the +Y normal is up.
// The twin suns keep a fixed world direction. They are placed far from the camera
// each frame so flying does not drag them, and a turn only changes where they sit in the view.
(function (global) {
    var CHUNK = 28;
    var COUNT = 22;
    var SPEED = 54;
    var CAM_Y = 5.4;
    var PATH_STEP = 2;

    function hash(n) {
        var x = Math.imul(n | 0, 1597334677);
        x = Math.imul(x ^ (x >>> 16), 2246822507);
        x = Math.imul(x ^ (x >>> 13), 3266489909);
        return ((x ^ (x >>> 16)) >>> 0) / 4294967296;
    }

    function smoothTurn(s, start, len, delta) {
        if (s <= start)
            return 0;
        if (s >= start + len)
            return delta;
        var t = (s - start) / len;
        t = t * t * (3 - 2 * t);
        return delta * t;
    }

    // Each 720-unit cycle nets back to the start heading.
    // Cycle 0: gentle weave, elongated right turn, weave, left turn.
    // Cycle 1: left shift, semi-hard right, elongated left, right shift.
    function headingAt(s) {
        var cycle = 720;
        var n = Math.floor(s / cycle);
        var u = s - n * cycle;
        var h = Math.sin(s * 0.017) * 0.16 + Math.sin(s * 0.0065) * 0.09;
        if ((n & 1) === 0) {
            h += smoothTurn(u, 150, 110, Math.PI * 0.48);
            h += smoothTurn(u, 430, 95, -Math.PI * 0.5);
        } else {
            h += smoothTurn(u, 90, 70, -Math.PI * 0.28);
            h += smoothTurn(u, 250, 80, Math.PI * 0.52);
            h += smoothTurn(u, 500, 120, -Math.PI * 0.46);
            h += smoothTurn(u, 640, 60, Math.PI * 0.22);
        }
        return h;
    }

    function canyonHalf(s) {
        return 30.5 + Math.sin(s * 0.021) * 4.2 + Math.sin(s * 0.007) * 2.6;
    }

    function canyonHeight(s, side) {
        return 20 + Math.sin(s * 0.024 + side) * 6.2 + Math.sin(s * 0.009 + side * 2) * 3.4;
    }

    var RAT_COUNT = 100;
    var RAT_SCALE = 3.3;
    var RAT_SPAWN_NEAR = 40;
    var RAT_SPAWN_FAR = 185;
    var RAT_AMBUSH_NEAR = 58;
    var RAT_AMBUSH_FAR = 175;
    var RAT_EMERGE_AHEAD = 72;
    var RAT_LARGE_ROCK = 2.2;
    var RAT_RECYCLE_BEHIND = 18;
    // Measured on b3-12000: camera on +Z sees the face, camera on -Z sees the tail.
    var RAT_FRONT = { x: 0, z: 1 };
    var SHIP_SCALE = 7.6;
    // Measured on t16.glb: camera on +Z sees the cockpit and the low cannon tip.
    // The high fin sits at -Z. Those two cues agree that +Z is the nose.
    var SHIP_FRONT = { x: 0, z: 1 };

    function wrapAngle(a) {
        while (a > Math.PI)
            a -= Math.PI * 2;
        while (a < -Math.PI)
            a += Math.PI * 2;
        return a;
    }

    function headingForward(h) {
        return { x: Math.sin(h), z: -Math.cos(h) };
    }

    function readGlb(buffer) {
        var view = new DataView(buffer);
        if (view.getUint32(0, true) !== 0x46546c67)
            throw new Error("not a glb");
        var jsonLen = view.getUint32(12, true);
        var json = JSON.parse(new TextDecoder().decode(new Uint8Array(buffer, 20, jsonLen)));
        var binOff = 20 + jsonLen;
        var binLen = view.getUint32(binOff, true);
        var bin = buffer.slice(binOff + 8, binOff + 8 + binLen);
        return { json: json, bin: bin };
    }

    function accessorArray(json, bin, index) {
        var acc = json.accessors[index];
        var view = json.bufferViews[acc.bufferView];
        var comps = { SCALAR: 1, VEC2: 2, VEC3: 3, VEC4: 4 }[acc.type];
        var bytes = { 5121: 1, 5123: 2, 5125: 4, 5126: 4 }[acc.componentType];
        var stride = view.byteStride || comps * bytes;
        var start = (view.byteOffset || 0) + (acc.byteOffset || 0);
        var out, i, c, src;
        if (acc.componentType === 5126)
            out = new Float32Array(acc.count * comps);
        else if (acc.componentType === 5123)
            out = new Uint16Array(acc.count * comps);
        else
            out = new Uint32Array(acc.count * comps);
        src = new DataView(bin);
        for (i = 0; i < acc.count; i++) {
            for (c = 0; c < comps; c++) {
                var at = start + i * stride + c * bytes;
                if (acc.componentType === 5126)
                    out[i * comps + c] = src.getFloat32(at, true);
                else if (acc.componentType === 5123)
                    out[i * comps + c] = src.getUint16(at, true);
                else
                    out[i * comps + c] = src.getUint32(at, true);
            }
        }
        return out;
    }

    function textureFromGlb(json, bin, textureIndex, colorSpace) {
        var tex = json.textures[textureIndex];
        var img = json.images[tex.source];
        var view = json.bufferViews[img.bufferView];
        var bytes = new Uint8Array(bin, view.byteOffset || 0, view.byteLength);
        var blob = new Blob([bytes], { type: img.mimeType || "image/jpeg" });
        var url = URL.createObjectURL(blob);
        var map = new THREE.TextureLoader().load(url);
        map.colorSpace = colorSpace || THREE.SRGBColorSpace;
        map.flipY = false;
        return map;
    }

    function meshFromGlb(json, bin) {
        var prim = json.meshes[0].primitives[0];
        var geo = new THREE.BufferGeometry();
        geo.setAttribute("position", new THREE.BufferAttribute(accessorArray(json, bin, prim.attributes.POSITION), 3));
        geo.setAttribute("normal", new THREE.BufferAttribute(accessorArray(json, bin, prim.attributes.NORMAL), 3));
        geo.setAttribute("uv", new THREE.BufferAttribute(accessorArray(json, bin, prim.attributes.TEXCOORD_0), 2));
        geo.setIndex(new THREE.BufferAttribute(accessorArray(json, bin, prim.indices), 1));
        var matInfo = json.materials[prim.material].pbrMetallicRoughness;
        var mat = new THREE.MeshStandardMaterial({
            map: textureFromGlb(json, bin, matInfo.baseColorTexture.index),
            roughness: 0.86,
            metalness: 0.02
        });
        var mesh = new THREE.Mesh(geo, mat);
        mesh.castShadow = true;
        mesh.receiveShadow = true;
        addRatGait(mat);
        return mesh;
    }

    function shipFromGlb(json, bin) {
        var prim = json.meshes[0].primitives[0];
        var geo = new THREE.BufferGeometry();
        var matInfo = json.materials[prim.material].pbrMetallicRoughness;
        var mat, mesh, box, nose, hold;
        geo.setAttribute("position", new THREE.BufferAttribute(accessorArray(json, bin, prim.attributes.POSITION), 3));
        geo.setAttribute("normal", new THREE.BufferAttribute(accessorArray(json, bin, prim.attributes.NORMAL), 3));
        geo.setAttribute("uv", new THREE.BufferAttribute(accessorArray(json, bin, prim.attributes.TEXCOORD_0), 2));
        geo.setIndex(new THREE.BufferAttribute(accessorArray(json, bin, prim.indices), 1));
        mat = new THREE.MeshStandardMaterial({
            map: textureFromGlb(json, bin, matInfo.baseColorTexture.index),
            roughness: 1,
            metalness: 1
        });
        if (matInfo.metallicRoughnessTexture) {
            mat.roughnessMap = textureFromGlb(json, bin, matInfo.metallicRoughnessTexture.index, THREE.NoColorSpace);
            mat.metalnessMap = mat.roughnessMap;
        }
        mesh = new THREE.Mesh(geo, mat);
        mesh.castShadow = true;
        mesh.receiveShadow = true;
        box = new THREE.Box3().setFromObject(mesh);
        mesh.position.y -= box.min.y;
        // Nose marker sits on the measured +Z cannon tip, before the mount turn.
        nose = new THREE.Object3D();
        nose.name = "nose";
        nose.position.set(0, 0.08, box.max.z);
        mesh.add(nose);
        // Mount: measured +Z front becomes the hold group's -Z.
        mesh.quaternion.setFromUnitVectors(
            new THREE.Vector3(SHIP_FRONT.x, 0, SHIP_FRONT.z),
            new THREE.Vector3(0, 0, -1)
        );
        hold = new THREE.Group();
        hold.add(mesh);
        hold.scale.setScalar(SHIP_SCALE);
        hold.userData.lookY = (box.max.y - box.min.y) * SHIP_SCALE * 0.48;
        return hold;
    }

    function addRatGait(mat) {
        mat.onBeforeCompile = function (shader) {
            shader.uniforms.uPhase = { value: 0 };
            shader.uniforms.uGait = { value: 0 };
            shader.vertexShader = shader.vertexShader
                .replace("#include <common>", "#include <common>\nuniform float uPhase;\nuniform float uGait;")
                .replace("#include <begin_vertex>", [
                    "#include <begin_vertex>",
                    // Mesh midline is offset: feet split near x=0.08 and z=0.05.
                    "float left = position.x < 0.082 ? 1.0 : 0.0;",
                    "float front = position.z > 0.046 ? 1.0 : 0.0;",
                    "float pair = abs(front - left) * 3.14159;",
                    "float swing = sin(uPhase + pair) * uGait;",
                    "vec3 hip = vec3(left > 0.5 ? (front > 0.5 ? -0.07 : -0.12) : 0.23, -0.03, front > 0.5 ? 0.19 : -0.11);",
                    "float leg = (1.0 - smoothstep(-0.28, -0.03, position.y)) * (1.0 - smoothstep(-0.26, -0.34, position.z));",
                    "float ang = swing * 0.58 * leg;",
                    "vec3 rel = transformed - hip;",
                    "float cs = cos(ang);",
                    "float sn = sin(ang);",
                    // Positive swing reaches the foot toward the head (+Z).
                    "transformed.y = hip.y + rel.y * cs + rel.z * sn;",
                    "transformed.z = hip.z - rel.y * sn + rel.z * cs;",
                    "float knee = (1.0 - smoothstep(-0.30, -0.16, position.y)) * leg;",
                    "float bend = max(0.0, swing) * 0.42 * knee;",
                    "vec3 kneeP = hip + vec3(0.0, -0.14, 0.0);",
                    "rel = transformed - kneeP;",
                    "cs = cos(-bend);",
                    "sn = sin(-bend);",
                    "transformed.y = kneeP.y + rel.y * cs + rel.z * sn;",
                    "transformed.z = kneeP.z - rel.y * sn + rel.z * cs;",
                    "float tail = smoothstep(-0.22, -0.40, position.z) * smoothstep(-0.10, 0.06, position.y);",
                    "transformed.x += sin(uPhase * 0.7) * 0.055 * tail * uGait;",
                    "float back = smoothstep(0.04, 0.26, position.y);",
                    "transformed.y += sin(uPhase * 2.0) * 0.014 * back * uGait;"
                ].join("\n"));
            mat.userData.shader = shader;
        };
    }

    var pathCache = [{ s: 0, x: 0, z: 0, h: 0 }];

    function ensurePath(sNeed) {
        var last = pathCache[pathCache.length - 1];
        var s, h, mid;
        while (last.s < sNeed) {
            s = last.s + PATH_STEP;
            mid = headingAt(last.s + PATH_STEP * 0.5);
            last = {
                s: s,
                x: last.x + Math.sin(mid) * PATH_STEP,
                z: last.z - Math.cos(mid) * PATH_STEP,
                h: headingAt(s)
            };
            pathCache.push(last);
        }
    }

    function samplePath(s) {
        if (s < 0)
            s = 0;
        ensurePath(s + PATH_STEP);
        var i = Math.min(pathCache.length - 2, Math.floor(s / PATH_STEP));
        var a = pathCache[i];
        var b = pathCache[i + 1];
        var t = (s - a.s) / PATH_STEP;
        var h = a.h + (b.h - a.h) * t;
        var fx = Math.sin(h);
        var fz = -Math.cos(h);
        return {
            s: s,
            x: a.x + (b.x - a.x) * t,
            z: a.z + (b.z - a.z) * t,
            h: h,
            fx: fx,
            fz: fz,
            rx: -fz,
            rz: fx
        };
    }

    function Canyon(canvas) {
        this.canvas = canvas;
        this.ok = typeof THREE !== "undefined";
        this.camS = 0;
        this.clock = 0;
        this.chunks = [];
        this.speed = SPEED;
        if (!this.ok)
            return;
        this.scene = new THREE.Scene();
        this.scene.background = new THREE.Color(0x9ec4e0);
        this.scene.fog = new THREE.Fog(0xd7c09a, 55, 260);
        this.camera = new THREE.PerspectiveCamera(72, 1, 0.15, 480);
        try {
            this.renderer = new THREE.WebGLRenderer({ canvas: canvas, antialias: true, alpha: false });
        } catch (e) {
            this.ok = false;    // a browser without 3D gets the flat canyon
            return;
        }
        this.renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 1.75));
        this.renderer.outputColorSpace = THREE.SRGBColorSpace;
        this.renderer.shadowMap.enabled = true;
        this.renderer.shadowMap.type = THREE.PCFSoftShadowMap;
        this.scene.add(new THREE.HemisphereLight(0xe7f3ff, 0xa06a3c, 1.05));
        this.sunLight = new THREE.DirectionalLight(0xfff1d0, 1.2);
        this.sunLight.position.set(-28, 36, 10);
        this.sunLight.castShadow = true;
        this.sunLight.shadow.mapSize.set(1024, 1024);
        this.sunLight.shadow.camera.near = 4;
        this.sunLight.shadow.camera.far = 140;
        this.sunLight.shadow.camera.left = -70;
        this.sunLight.shadow.camera.right = 70;
        this.sunLight.shadow.camera.top = 70;
        this.sunLight.shadow.camera.bottom = -70;
        this.sunLight.shadow.bias = -0.0007;
        this.sunLight.shadow.normalBias = 0.045;
        this.scene.add(this.sunLight);
        this.scene.add(this.sunLight.target);
        this.groundMat = new THREE.MeshStandardMaterial({ color: 0xffffff, roughness: 0.94, metalness: 0.02 });
        this.wallMat = new THREE.MeshStandardMaterial({ color: 0xffffff, roughness: 0.88, metalness: 0.03, side: THREE.DoubleSide });
        this.rockMat = new THREE.MeshStandardMaterial({ color: 0xffffff, roughness: 0.9, metalness: 0.02 });
        this.loadMaps();
        this.addSky();
        this.addDesertFloor();
        ensurePath(COUNT * CHUNK + 80);
        var i;
        for (i = 0; i < COUNT; i++)
            this.chunks.push(this.makeChunk(i, i * CHUNK));
        this.placeCamera();
        this.rats = [];
        this.ratTemplate = null;
        this.bolts = [];
        this.impacts = [];
        this.hits = 0;
        this.shots = 0;
        this.folk = [];
        this.folkOn = false;
        this.ratsHeld = true;
        this.openingOn = false;
        this.openingT = 0;
        this.handoffOn = false;
        this.handoffT = 0;
        this.ship = null;
        this.shipTemplate = null;
        this.pendingShips = [];
        // Same muzzle frame as the farms T-16. Nose is local -Z, aft is +Z.
        this.gunL = new THREE.Vector3(-0.32, 1.90, -0.78);
        this.gunR = new THREE.Vector3(0.32, 1.90, -0.78);
        this.heavyGun = new THREE.Vector3(0, 0.82, -2.42);
        this.lukeMap = new THREE.TextureLoader().load("img/womp-canyon/t16-luke.jpg");
        this.lukeMap.flipY = false;
        this.lukeMap.colorSpace = THREE.SRGBColorSpace;
        this.destiny = null;
        this.destinyDeck = [];
        this.raycaster = new THREE.Raycaster();
        this.loadRats();
        this.loadShip();
        global.__wompCanyon = this;
    }

    Canyon.prototype.loadRats = function () {
        var that = this;
        fetch("img/womp-canyon/womp-rat.glb").then(function (res) {
            if (!res.ok)
                throw new Error("rat glb " + res.status);
            return res.arrayBuffer();
        }).then(function (buffer) {
            var parsed = readGlb(buffer);
            var mesh = meshFromGlb(parsed.json, parsed.bin);
            var box = new THREE.Box3().setFromObject(mesh);
            mesh.position.y -= box.min.y;
            // Head marker sits on the measured +Z face, before the mount turn.
            var head = new THREE.Object3D();
            head.name = "head";
            head.position.set(0, 0.22, box.max.z * 0.82);
            mesh.add(head);
            // Mount: measured +Z front becomes the hold group's -Z.
            mesh.quaternion.setFromUnitVectors(
                new THREE.Vector3(RAT_FRONT.x, 0, RAT_FRONT.z),
                new THREE.Vector3(0, 0, -1)
            );
            var hold = new THREE.Group();
            hold.add(mesh);
            hold.scale.setScalar(RAT_SCALE);
            that.ratTemplate = hold;
            that.ratMaterial = mesh.material;
            that.spawnRats();
            if (that.folkOn)
                that.spawnFolk();
            that.setRatsVisible(!that.ratsHeld);
        }).catch(function (err) {
            that.ratError = String(err);
        });
    }

    Canyon.prototype.spawnRats = function () {
        var i, rat;
        if (!this.ratTemplate)
            return;
        for (i = 0; i < RAT_COUNT; i++) {
            rat = {
                body: this.ratTemplate.clone(true),
                s: this.camS + RAT_SPAWN_NEAR,
                lat: 0,
                heading: 0,
                turnTo: 0,
                speed: 9 + (i % 3),
                wait: 0.4 + i * 0.15,
                emerging: false,
                emergeUntil: 0,
                emergeLat: 0,
                mode: "roam",
                rockKey: null,
                rockS: 0,
                rockLat: 0,
                rockR: 0,
                down: false,
                downUntil: 0,
                stride: i * 0.7
            };
            rat.body.userData.rat = rat;
            rat.body.traverse(function (obj) { obj.userData.rat = rat; });
            this.bindRatMesh(rat, i);
            this.scene.add(rat.body);
            this.rats.push(rat);
            // Two of every three rats wait behind rocks. The rest scurry in the open ahead.
            this.spawnFarRat(rat, i + 1, i % 3 === 2 ? 0 : (i % 2 === 0 ? -1 : 1));
        }
        this.checkRatFacing();
    }

    Canyon.prototype.rockKeyOf = function (rock) {
        return rock.userData.rockS.toFixed(2) + ":" + rock.userData.rockLat.toFixed(2);
    }

    Canyon.prototype.rockTaken = function (key) {
        var i;
        for (i = 0; i < this.rats.length; i++)
            if (this.rats[i].rockKey === key)
                return true;
        return false;
    }

    Canyon.prototype.findRockInBand = function (salt, near, far, minR, side) {
        var rocks = [];
        var i, j, chunk, child, key;
        for (i = 0; i < this.chunks.length; i++) {
            chunk = this.chunks[i];
            for (j = 0; j < chunk.children.length; j++) {
                child = chunk.children[j];
                if (!child.userData.rockR || child.userData.rockR < minR)
                    continue;
                if (child.userData.rockS < this.camS + near || child.userData.rockS > this.camS + far)
                    continue;
                if (side && (child.userData.rockLat >= 0 ? 1 : -1) !== side)
                    continue;
                key = this.rockKeyOf(child);
                if (this.rockTaken(key))
                    continue;
                rocks.push(child);
            }
        }
        if (!rocks.length)
            return null;
        return rocks[Math.floor(hash(salt) * rocks.length) % rocks.length];
    }

    Canyon.prototype.armAmbush = function (rat, rock) {
        var p;
        rat.mode = "wait";
        rat.emerging = false;
        rat.rockKey = this.rockKeyOf(rock);
        rat.rockS = rock.userData.rockS;
        rat.rockLat = rock.userData.rockLat;
        rat.rockR = rock.userData.rockR;
        // Stand on the far side of the rock so the rock hides the wait.
        rat.s = rat.rockS + rat.rockR * 0.45 + 1.1;
        rat.lat = rat.rockLat;
        rat.speed = 0;
        rat.wait = 99;
        p = samplePath(rat.s);
        rat.heading = wrapAngle(p.h + (rat.lat >= 0 ? -1.2 : 1.2));
        rat.turnTo = rat.heading;
        this.placeRat(rat);
    }

    Canyon.prototype.beginEmerge = function (rat) {
        rat.mode = "emerge";
        rat.emerging = true;
        rat.emergeLat = rat.rockLat + (rat.rockLat >= 0 ? -1 : 1) * (rat.rockR + 5.2);
        rat.speed = 18;
        rat.emergeUntil = this.clock + 2.4;
        rat.wait = 2.4;
        this.steerRatToward(rat, rat.s, rat.emergeLat);
    }

    Canyon.prototype.steerRatToward = function (rat, s, lat) {
        var p = samplePath(s);
        var tx = p.x + p.rx * lat;
        var tz = p.z + p.rz * lat;
        var dx = tx - rat.body.position.x;
        var dz = tz - rat.body.position.z;
        // Canyon heading h faces (sin h, 0, -cos h), so h = atan2(dx, -dz).
        rat.turnTo = wrapAngle(Math.atan2(dx, -dz));
        rat.heading = rat.turnTo;
    }

    Canyon.prototype.spawnFarRat = function (rat, salt, side) {
        var pick = hash(salt * 13 + Math.floor(this.camS) + Math.floor(this.clock * 5));
        var rock;
        rat.emerging = false;
        rat.rockKey = null;
        rat.mode = "roam";
        rat.down = false;
        rat.body.visible = !this.ratsHeld;
        this.resetRatPose(rat);
        // Most rats wait behind a large rock and walk out as the camera gets close.
        if (side !== 0) {
            rock = this.findRockInBand(salt + 19, RAT_AMBUSH_NEAR, RAT_AMBUSH_FAR, RAT_LARGE_ROCK, side);
            if (!rock)
                rock = this.findRockInBand(salt + 23, RAT_AMBUSH_NEAR, RAT_AMBUSH_FAR, RAT_LARGE_ROCK, 0);
            if (rock) {
                this.armAmbush(rat, rock);
                return;
            }
        }
        // Stagger the open rats so many stay visible ahead instead of arriving as one bunch.
        rat.s = this.camS + RAT_SPAWN_NEAR + ((salt * 17) % 13) * 9 + pick * 14;
        if (rat.s > this.camS + RAT_SPAWN_FAR)
            rat.s = this.camS + RAT_SPAWN_NEAR + pick * (RAT_SPAWN_FAR - RAT_SPAWN_NEAR);
        // Spread open rats across the floor so the lane in front stays busy.
        rat.lat = (hash(salt * 7 + 3) - 0.5) * 2 * (canyonHalf(rat.s) - 6);
        this.retargetRat(rat, salt);
        rat.speed = 20 + pick * 12;
        this.placeRat(rat);
    }

    Canyon.prototype.retargetRat = function (rat, salt) {
        var p = samplePath(rat.s);
        var pick = hash(Math.floor(this.clock * 10) + salt * 17 + Math.floor(rat.s));
        // Bias the heading across the canyon so rats scurry left and right.
        var across = pick < 0.5 ? -1 : 1;
        rat.turnTo = wrapAngle(p.h + across * (1.05 + pick * 0.55));
        rat.wait = 0.22 + pick * 0.32;
        rat.speed = 20 + pick * 12;
    }

    Canyon.prototype.placeRat = function (rat) {
        var p = samplePath(rat.s);
        var half = canyonHalf(rat.s) - 2.4;
        if (rat.lat > half)
            rat.lat = half;
        if (rat.lat < -half)
            rat.lat = -half;
        var moving = rat.mode !== "wait";
        var stride = rat.stride || 0;
        var plant = moving ? (0.5 - 0.5 * Math.cos(stride * 2.0)) : 0;
        rat.body.position.set(
            p.x + p.rx * rat.lat,
            plant * 0.08,
            p.z + p.rz * rat.lat
        );
        // Canyon heading h faces (sin h, 0, -cos h).
        // Three.js rotation.y turns the opposite way, so the hold yaw is -h.
        // Check: h = 0.2, forward is (0.20, 0, -0.98); yaw -0.2 sends local -Z there.
        rat.body.rotation.y = -rat.heading;
        rat.body.rotation.z = moving ? Math.sin(stride) * 0.09 : 0;
        rat.body.rotation.x = moving ? Math.sin(stride * 2.0) * 0.055 : 0;
        this.setRatGait(rat, moving ? 1 : 0, stride);
    }

    Canyon.prototype.rockHit = function (x, z, pad) {
        var i, j, chunk, child, dx, dz, r;
        for (i = 0; i < this.chunks.length; i++) {
            chunk = this.chunks[i];
            for (j = 0; j < chunk.children.length; j++) {
                child = chunk.children[j];
                if (!child.userData.rockR)
                    continue;
                dx = x - child.position.x;
                dz = z - child.position.z;
                r = child.userData.rockR + pad;
                if (dx * dx + dz * dz < r * r)
                    return child;
            }
        }
        return null;
    }

    Canyon.prototype.checkRatFacing = function () {
        var rat = this.rats[0];
        var mesh, head, headPos, bodyPos, fwd, along;
        if (!rat)
            return;
        rat.heading = 0.7;
        rat.turnTo = 0.7;
        this.placeRat(rat);
        rat.body.updateMatrixWorld(true);
        mesh = rat.body.children[0];
        head = mesh.getObjectByName("head");
        headPos = new THREE.Vector3();
        bodyPos = new THREE.Vector3();
        head.getWorldPosition(headPos);
        rat.body.getWorldPosition(bodyPos);
        fwd = headingForward(0.7);
        along = ((headPos.x - bodyPos.x) * fwd.x + (headPos.z - bodyPos.z) * fwd.z);
        this.ratFacing = along > 0.2 ? "head-along-forward" : "head-away";
        this.ratFacingAlong = along;
    }

    Canyon.prototype.bindRatMesh = function (rat, index) {
        var mesh = rat.body.children[0];
        var phase = index * 0.73;
        mesh.material = this.ratMaterial.clone();
        mesh.material.transparent = true;
        mesh.material.opacity = 1;
        mesh.material.depthWrite = true;
        addRatGait(mesh.material);
        mesh.userData.phase = phase;
        mesh.userData.gait = 1;
        mesh.onBeforeRender = function () {
            var shader = mesh.material.userData.shader;
            if (!shader)
                return;
            shader.uniforms.uPhase.value = mesh.userData.phase;
            shader.uniforms.uGait.value = mesh.userData.gait;
        };
    }

    Canyon.prototype.setRatGait = function (rat, gait, phase) {
        var mesh = rat.body.children[0];
        if (!mesh)
            return;
        mesh.userData.gait = gait;
        mesh.userData.phase = phase;
    }

    Canyon.prototype.resetRatPose = function (rat) {
        var mesh = rat.body.children[0];
        rat.body.rotation.x = 0;
        rat.body.rotation.z = 0;
        rat.body.scale.setScalar(1);
        if (mesh && mesh.material) {
            mesh.material.opacity = 1;
            mesh.material.depthWrite = true;
        }
        this.setRatGait(rat, 1, this.clock * 16);
    }

    Canyon.prototype.stepDownRat = function (rat, index) {
        var age = this.clock - rat.downAt;
        var tip = Math.min(1, age / 0.5);
        var fade = age < 0.8 ? 1 : Math.max(0, 1 - (age - 0.8) / 3.8);
        var mesh = rat.body.children[0];
        var style = rat.gag || 0;
        if (style === 1) {
            rat.body.rotation.y += 0.35;
            rat.body.rotation.z = tip * 2.4;
            rat.body.position.y = Math.sin(Math.min(1, age / 0.45) * Math.PI) * 1.6;
        } else if (style === 2) {
            rat.body.rotation.x = tip * 1.8;
            rat.body.rotation.z = Math.sin(age * 14) * 0.4;
            rat.body.position.y = Math.max(0, 0.8 - age * 1.4);
        } else if (style === 3) {
            rat.body.rotation.z = tip * 3.1;
            rat.body.scale.setScalar(1 + Math.sin(Math.min(1, age / 0.3) * Math.PI) * 0.25);
        } else {
            rat.body.rotation.z = tip * 1.4;
            rat.body.rotation.x = tip * 0.2;
            rat.body.position.y = (1 - tip) * 0.04;
        }
        this.setRatGait(rat, 0, 0);
        if (mesh && mesh.material) {
            mesh.material.opacity = fade;
            mesh.material.depthWrite = fade > 0.95;
        }
        if (this.clock >= rat.downUntil)
            this.spawnFarRat(rat, index + 29 + Math.floor(this.clock * 3), index % 3 === 2 ? 0 : (index % 2 === 0 ? -1 : 1));
    }

    Canyon.prototype.stepRats = function (dt) {
        var i, rat, p, fx, fz, ahead, half;
        if (!this.rats.length || this.ratsHeld)
            return;
        for (i = 0; i < this.rats.length; i++) {
            rat = this.rats[i];
            if (rat.down) {
                this.stepDownRat(rat, i);
                continue;
            }
            rat.body.visible = this.clock >= (this.ratsRevealAt || 0) + i * 0.03 && rat.s > this.camS + 24;
            if (rat.mode === "wait") {
                if (rat.rockS - this.camS < RAT_EMERGE_AHEAD)
                    this.beginEmerge(rat);
                else {
                    rat.s = rat.rockS + rat.rockR * 0.45 + 1.1;
                    rat.lat = rat.rockLat;
                    this.placeRat(rat);
                    continue;
                }
            }
            if (rat.mode === "emerge") {
                if (Math.abs(rat.lat - rat.emergeLat) < 1.8 || this.clock >= rat.emergeUntil) {
                    rat.mode = "roam";
                    rat.emerging = false;
                    rat.rockKey = null;
                    this.retargetRat(rat, i + 5);
                } else {
                    this.steerRatToward(rat, rat.s, rat.emergeLat);
                    rat.wait = 0.4;
                }
            }
            rat.wait -= dt;
            if (rat.wait <= 0)
                this.retargetRat(rat, i + 3);
            var diff = rat.turnTo - rat.heading;
            while (diff > Math.PI)
                diff -= Math.PI * 2;
            while (diff < -Math.PI)
                diff += Math.PI * 2;
            rat.heading = wrapAngle(rat.heading + diff * Math.min(1, dt * 6.5));
            var step = headingForward(rat.heading);
            fx = step.x;
            fz = step.z;
            // Move in world XZ, then read the new spot back onto the path.
            var nx = rat.body.position.x + fx * rat.speed * dt;
            var nz = rat.body.position.z + fz * rat.speed * dt;
            var rock = this.rockHit(nx, nz, 1.3) || this.rockHit(rat.body.position.x, rat.body.position.z, 1.3);
            // The hide rock must not shove a waiting or emerging rat back out of sight.
            if (rock && rat.rockKey && this.rockKeyOf(rock) === rat.rockKey)
                rock = null;
            if (rock) {
                var awayX = rat.body.position.x - rock.position.x;
                var awayZ = rat.body.position.z - rock.position.z;
                var awayLen = Math.hypot(awayX, awayZ) || 1;
                awayX /= awayLen;
                awayZ /= awayLen;
                // Canyon heading h faces (sin h, 0, -cos h), so h = atan2(dx, -dz).
                rat.turnTo = wrapAngle(Math.atan2(awayX, -awayZ));
                rat.wait = 0.45;
                nx = rock.position.x + awayX * (rock.userData.rockR + 1.45);
                nz = rock.position.z + awayZ * (rock.userData.rockR + 1.45);
            }
            ahead = this.camS;
            p = samplePath(ahead);
            // Search a short window of path samples for the closest s.
            var bestS = rat.s, bestD = 1e9, s, q, dx, dz, d;
            for (s = rat.s - 4; s <= rat.s + 8; s += 1) {
                q = samplePath(Math.max(0, s));
                dx = nx - q.x;
                dz = nz - q.z;
                d = dx * dx + dz * dz;
                if (d < bestD) {
                    bestD = d;
                    bestS = Math.max(0, s);
                }
            }
            q = samplePath(bestS);
            rat.s = bestS;
            rat.lat = (nx - q.x) * q.rx + (nz - q.z) * q.rz;
            half = canyonHalf(rat.s) - 2.4;
            if (rat.lat > half || rat.lat < -half) {
                rat.lat = Math.max(-half, Math.min(half, rat.lat));
                rat.turnTo = rat.heading + Math.PI;
                rat.wait = 0.35;
            }
            // Recycle only after the rat has passed behind the camera.
            // A rat still ahead stays visible and comes closer as we fly.
            if (rat.s < this.camS - RAT_RECYCLE_BEHIND)
                this.spawnFarRat(rat, i + 11 + Math.floor(this.clock * 3), i % 3 === 2 ? 0 : (i % 2 === 0 ? -1 : 1));
            if (rat.mode !== "wait")
                rat.stride = (rat.stride || 0) + dt * (11 + rat.speed * 0.42);
            this.placeRat(rat);
        }
    }

    Canyon.prototype.ratFromHit = function (obj) {
        while (obj) {
            if (obj.userData && obj.userData.rat)
                return obj.userData.rat;
            obj = obj.parent;
        }
        return null;
    }

    Canyon.prototype.ratNearScreen = function (sx, sy, w, h, radius) {
        var i, rat, v, px, py, best = null, bestD = radius;
        for (i = 0; i < this.rats.length; i++) {
            rat = this.rats[i];
            if (rat.down || !rat.body.visible)
                continue;
            if (rat.s < this.camS + 2)
                continue;
            v = rat.body.position.clone();
            v.y += 1.0;
            v.project(this.camera);
            if (v.z < -1 || v.z > 1)
                continue;
            px = (v.x * 0.5 + 0.5) * w;
            py = (-v.y * 0.5 + 0.5) * h;
            var d = Math.hypot(px - sx, py - sy);
            if (d < bestD) {
                bestD = d;
                best = rat;
            }
        }
        return best;
    }

    Canyon.prototype.skipWorldHit = function (obj) {
        var node = obj;
        if (!obj)
            return true;
        if (obj === this.sky || obj.type === "Sprite")
            return true;
        if (obj.userData && obj.userData.bolt)
            return true;
        while (node) {
            if (node === this.ship)
                return true;
            node = node.parent;
        }
        return false;
    };

    Canyon.prototype.muzzleWorld = function (local) {
        var point = local.clone();
        if (this.ship) {
            this.ship.updateMatrixWorld(true);
            this.ship.localToWorld(point);
        }
        return point;
    };

    Canyon.prototype.shoot = function (sx, sy, w, h) {
        var ndc, hits, i, hit, rat, aim;
        if (!this.ok || !this.rats.length)
            return null;
        ndc = new THREE.Vector2((sx / Math.max(1, w)) * 2 - 1, -(sy / Math.max(1, h)) * 2 + 1);
        // Camera ray finds the aim point. The bolts then leave the T-16 guns and fly to that point.
        this.raycaster.setFromCamera(ndc, this.camera);
        hits = this.raycaster.intersectObjects(this.scene.children, true);
        hit = null;
        for (i = 0; i < hits.length; i++) {
            if (this.skipWorldHit(hits[i].object))
                continue;
            hit = hits[i];
            break;
        }
        aim = hit ? hit.point.clone() : this.raycaster.ray.at(160, new THREE.Vector3());
        rat = hit ? this.ratFromHit(hit.object) : null;
        if (!rat || rat.down)
            rat = this.ratNearScreen(sx, sy, w, h, 58);
        this.fireGuns(aim, false);
        this.shots += 1;
        if (rat && !rat.down)
            this.downRat(rat);
        this.lastShot = {
            hit: !!(rat && rat.down),
            hits: rat && rat.down ? 1 : 0,
            aim: aim.clone()
        };
        var surface = this.traceSurface(sx, sy, w, h);
        if (surface)
            this.spawnCrack(surface.point, surface.normal, false, surface.object);
        return this.lastShot;
    }

    Canyon.prototype.downRat = function (rat) {
        if (!rat || rat.down)
            return false;
        rat.down = true;
        rat.downAt = this.clock;
        rat.downUntil = this.clock + 7.2;
        rat.rockKey = null;
        rat.mode = "down";
        rat.gag = Math.floor(Math.random() * 4);
        rat.body.scale.setScalar(1);
        this.hits += 1;
        if (this.destiny && this.destiny.rat === rat && this.destiny.phase !== "show")
            this.cancelDestiny();
        if (this.onKill)
            this.onKill();
        return true;
    }

    Canyon.prototype.aimRay = function (sx, sy, w, h) {
        var ndc = new THREE.Vector2((sx / Math.max(1, w)) * 2 - 1, -(sy / Math.max(1, h)) * 2 + 1);
        // Camera ray is the one aim frame. The heavy beam follows this ray past the reticle.
        this.raycaster.setFromCamera(ndc, this.camera);
        return this.raycaster.ray;
    }

    // Sand does not stop the heavy beam. A wall, a rock, or the far haze does.
    Canyon.prototype.traceHeavy = function (sx, sy, w, h) {
        var ray = this.aimRay(sx, sy, w, h);
        var hits = this.raycaster.intersectObjects(this.scene.children, true);
        var i, obj, point = null;
        for (i = 0; i < hits.length; i++) {
            obj = hits[i].object;
            if (this.skipWorldHit(obj))
                continue;
            if (this.ratFromHit(obj))
                continue;
            if (obj.receiveShadow && !obj.castShadow)
                continue;
            point = hits[i].point.clone();
            break;
        }
        if (!point)
            point = ray.at(240, new THREE.Vector3());
        return point;
    }

    Canyon.prototype.traceHeavyHit = function (sx, sy, w, h) {
        var ray = this.aimRay(sx, sy, w, h);
        var hits = this.raycaster.intersectObjects(this.scene.children, true);
        var i, obj;
        for (i = 0; i < hits.length; i++) {
            obj = hits[i].object;
            if (this.skipWorldHit(obj))
                continue;
            if (this.ratFromHit(obj))
                continue;
            var normal = new THREE.Vector3(0, 1, 0);
            if (hits[i].face)
                normal = hits[i].face.normal.clone().transformDirection(obj.matrixWorld);
            var kind = "wall";
            if (obj.userData && obj.userData.rockR)
                kind = "rock";
            else if (obj.receiveShadow && !obj.castShadow)
                kind = "ground";
            return {
                point: hits[i].point.clone(),
                normal: normal,
                object: obj,
                barrier: true,
                kind: kind
            };
        }
        return { point: ray.at(240, new THREE.Vector3()), barrier: false, kind: "sky" };
    }

    Canyon.prototype.traceSurface = function (sx, sy, w, h) {
        var hits, i, obj, normal;
        this.aimRay(sx, sy, w, h);
        hits = this.raycaster.intersectObjects(this.scene.children, true);
        for (i = 0; i < hits.length; i++) {
            obj = hits[i].object;
            if (this.skipWorldHit(obj))
                continue;
            if (this.ratFromHit(obj))
                continue;
            normal = new THREE.Vector3(0, 1, 0);
            if (hits[i].face)
                normal = hits[i].face.normal.clone().transformDirection(obj.matrixWorld);
            return { point: hits[i].point.clone(), normal: normal, object: obj };
        }
        return null;
    }

    Canyon.prototype.addCrackSeg = function (group, x0, y0, x1, y1, width, mat) {
        var dx = x1 - x0, dy = y1 - y0;
        var len = Math.hypot(dx, dy) || 0.01;
        var mesh = new THREE.Mesh(new THREE.BoxGeometry(len, width, width * 0.45), mat);
        mesh.position.set((x0 + x1) * 0.5, (y0 + y1) * 0.5, 0);
        mesh.rotation.z = Math.atan2(dy, dx);
        group.add(mesh);
    }

    Canyon.prototype.crackOnSurface = function (obj, point, normal) {
        var origin, hits;
        if (!obj)
            return false;
        origin = point.clone().addScaledVector(normal, 1.4);
        this.raycaster.set(origin, normal.clone().negate());
        hits = this.raycaster.intersectObject(obj, false);
        return hits.length > 0 && hits[0].distance < 2.2;
    }

    Canyon.prototype.clipCrackLen = function (group, obj, normal, ang, want) {
        var len = want, local, world;
        group.updateMatrixWorld(true);
        while (len > 0.35) {
            local = new THREE.Vector3(Math.cos(ang) * len, Math.sin(ang) * len, 0);
            world = local.applyMatrix4(group.matrixWorld);
            if (this.crackOnSurface(obj, world, normal))
                return len;
            len *= 0.62;
        }
        return 0;
    }

    Canyon.prototype.spawnCrack = function (point, normal, heavy, obj) {
        var group = new THREE.Group();
        var i, ang, len, arms, reach, width, mat;
        var n = normal && normal.lengthSq() > 0.01 ? normal.clone().normalize() : new THREE.Vector3(0, 1, 0);
        if (n.dot(this.camera.position.clone().sub(point)) < 0)
            n.negate();
        if (obj && !this.crackOnSurface(obj, point, n))
            return;
        arms = heavy ? 12 : 5;
        reach = heavy ? 7.4 : 1.5;
        width = heavy ? 0.22 : 0.07;
        mat = new THREE.MeshBasicMaterial({ color: heavy ? 0x140e0a : 0x24180f });
        group.position.copy(point).addScaledVector(n, 0.08);
        // Object3D.lookAt points local +Z along the surface normal, so the crack lies on the face.
        group.lookAt(group.position.clone().add(n));
        for (i = 0; i < arms; i++) {
            ang = (i / arms) * Math.PI * 2 + (heavy ? 0.18 : 0.4);
            len = this.clipCrackLen(group, obj, n, ang, reach * (0.55 + (i % 3) * 0.22));
            if (len > 0.35)
                this.addCrackSeg(group, 0, 0, Math.cos(ang) * len, Math.sin(ang) * len, width, mat);
            if (heavy && i % 2 === 0 && len > 1.2) {
                var branch = this.clipCrackLen(group, obj, n, ang + 0.6, len * 0.92);
                if (branch > len * 0.55)
                    this.addCrackSeg(group, Math.cos(ang) * len * 0.5, Math.sin(ang) * len * 0.5, Math.cos(ang + 0.6) * branch, Math.sin(ang + 0.6) * branch, width * 0.7, mat);
            }
        }
        if (!group.children.length)
            return;
        this.scene.add(group);
        if (!this.impacts)
            this.impacts = [];
        this.impacts.push({ group: group });
        while (this.impacts.length > 90) {
            this.scene.remove(this.impacts[0].group);
            this.impacts.shift();
        }
    }

    Canyon.prototype.stepImpacts = function () {
        var i, impact, ahead;
        if (!this.impacts)
            return;
        for (i = this.impacts.length - 1; i >= 0; i--) {
            impact = this.impacts[i];
            ahead = impact.group.position.clone().sub(this.camera.position);
            // Keep the crack until the ship has flown past it and it has left the view.
            if (ahead.dot(this.camera.getWorldDirection(new THREE.Vector3())) < -8) {
                this.scene.remove(impact.group);
                this.impacts.splice(i, 1);
            }
        }
    }

    Canyon.prototype.heavyStopsOnBarrier = function (sx, sy, w, h) {
        this.aimRay(sx, sy, w, h);
        var hits = this.raycaster.intersectObjects(this.scene.children, true);
        var i, obj;
        for (i = 0; i < hits.length; i++) {
            obj = hits[i].object;
            if (this.skipWorldHit(obj))
                continue;
            if (this.ratFromHit(obj))
                continue;
            if (obj.receiveShadow && !obj.castShadow)
                continue;
            return true;
        }
        return false;
    }

    Canyon.prototype.projectMuzzle = function (local, w, h) {
        var v = this.muzzleWorld(local).project(this.camera);
        return { x: (v.x * 0.5 + 0.5) * w, y: (-v.y * 0.5 + 0.5) * h };
    };

    // Hits follow the drawn beam from the belly cannon out to the far end.
    Canyon.prototype.ratsOnHeavyRay = function (sx, sy, w, h, endX, endY) {
        var muzzle = this.ship ? this.projectMuzzle(this.heavyGun, w, h) : { x: w * 0.5, y: h * 0.72 };
        var muzzleX = muzzle.x, muzzleY = muzzle.y;
        var dx = (endX == null ? sx : endX) - muzzleX;
        var dy = (endY == null ? sy : endY) - muzzleY;
        var len2 = dx * dx + dy * dy || 1;
        var i, rat, v, px, py, t, qx, qy, found = [];
        for (i = 0; i < this.rats.length; i++) {
            rat = this.rats[i];
            if (rat.down || !rat.body.visible)
                continue;
            if (rat.s < this.camS + 2)
                continue;
            v = rat.body.position.clone();
            v.y += 1.0;
            v.project(this.camera);
            if (v.z < -1 || v.z > 1)
                continue;
            px = (v.x * 0.5 + 0.5) * w;
            py = (-v.y * 0.5 + 0.5) * h;
            t = ((px - muzzleX) * dx + (py - muzzleY) * dy) / len2;
            if (t < 0.04 || t > 1.04)
                continue;
            qx = muzzleX + dx * t;
            qy = muzzleY + dy * t;
            // Wider than the old beam so one slow heavy shot clears a thicker line of rats.
            if (Math.hypot(px - qx, py - qy) <= 54)
                found.push(rat);
        }
        return { rats: found };
    }

    Canyon.prototype.shootHeavy = function (sx, sy, w, h, endX, endY) {
        var trace, i, hits = 0, rat, v, px, py, tracePoint;
        if (!this.ok || !this.rats.length)
            return null;
        tracePoint = this.traceHeavy(sx, sy, w, h);
        trace = this.ratsOnHeavyRay(sx, sy, w, h, endX, endY);
        for (i = 0; i < trace.rats.length; i++) {
            if (this.downRat(trace.rats[i]))
                hits += 1;
        }
        // The blast at the landing point takes nearby rats too, so the slow heavy shot still pays off.
        if (endX != null && endY != null) {
            for (i = 0; i < this.rats.length; i++) {
                rat = this.rats[i];
                if (rat.down || !rat.body.visible || rat.s < this.camS + 2)
                    continue;
                v = rat.body.position.clone();
                v.y += 1.0;
                v.project(this.camera);
                if (v.z < -1 || v.z > 1)
                    continue;
                px = (v.x * 0.5 + 0.5) * w;
                py = (-v.y * 0.5 + 0.5) * h;
                if (Math.hypot(px - endX, py - endY) <= 96 && this.downRat(rat))
                    hits += 1;
            }
        }
        this.fireGuns(tracePoint, true);
        this.shots += 1;
        this.lastShot = { hit: hits > 0, hits: hits, heavy: true };
        return this.lastShot;
    }

    Canyon.prototype.fireGuns = function (aim, heavy) {
        if (!aim)
            return;
        if (heavy)
            this.spawnBolt(this.heavyGun, aim, true);
        else {
            this.spawnBolt(this.gunL, aim, false);
            this.spawnBolt(this.gunR, aim, false);
        }
    };

    Canyon.prototype.spawnBolt = function (fromLocal, aim, heavy) {
        var from = this.muzzleWorld(fromLocal);
        var mesh = new THREE.Mesh(
            new THREE.CylinderGeometry(heavy ? 0.62 : 0.3, heavy ? 0.28 : 0.16, 1, 8),
            new THREE.MeshBasicMaterial({
                color: heavy ? 0xb8ffd0 : 0xff4a2a,
                transparent: true,
                opacity: 0.95,
                blending: THREE.AdditiveBlending,
                depthTest: true,
                depthWrite: false,
                fog: false
            })
        );
        mesh.userData.bolt = true;
        this.scene.add(mesh);
        this.bolts.push({
            mesh: mesh,
            from: from,
            to: aim.clone(),
            age: 0,
            life: heavy ? 0.42 : 0.32,
            heavy: !!heavy
        });
        this.placeBolt(this.bolts[this.bolts.length - 1], 0.18, 0);
    };

    Canyon.prototype.placeBolt = function (bolt, head, tail) {
        var dir = bolt.to.clone().sub(bolt.from);
        var a = bolt.from.clone().addScaledVector(dir, tail);
        var b = bolt.from.clone().addScaledVector(dir, Math.max(tail + 0.04, head));
        var mid = a.clone().add(b).multiplyScalar(0.5);
        var len = Math.max(0.2, a.distanceTo(b));
        bolt.mesh.position.copy(mid);
        bolt.mesh.scale.set(1, len, 1);
        bolt.mesh.quaternion.setFromUnitVectors(new THREE.Vector3(0, 1, 0), b.clone().sub(a).normalize());
        bolt.mesh.material.opacity = Math.max(0, 1 - bolt.age / bolt.life);
    };

    Canyon.prototype.stepBolts = function (dt) {
        var i, bolt, head, tail;
        for (i = this.bolts.length - 1; i >= 0; i--) {
            bolt = this.bolts[i];
            bolt.age += dt;
            if (!bolt.mesh) {
                this.bolts.splice(i, 1);
                continue;
            }
            head = Math.min(1, bolt.age / (bolt.life * 0.72));
            tail = Math.max(0, head - (bolt.heavy ? 0.55 : 0.38));
            this.placeBolt(bolt, head, tail);
            if (bolt.age >= bolt.life) {
                this.scene.remove(bolt.mesh);
                bolt.mesh.geometry.dispose();
                bolt.mesh.material.dispose();
                this.bolts.splice(i, 1);
            }
        }
    }

    Canyon.prototype.loadMaps = function () {
        var that = this;
        var loader = new THREE.TextureLoader();
        function wrap(tex) {
            tex.wrapS = THREE.RepeatWrapping;
            tex.wrapT = THREE.RepeatWrapping;
            tex.anisotropy = 8;
            tex.colorSpace = THREE.SRGBColorSpace;
            return tex;
        }
        function wrapNormal(tex) {
            tex.wrapS = THREE.RepeatWrapping;
            tex.wrapT = THREE.RepeatWrapping;
            tex.anisotropy = 8;
            return tex;
        }
        loader.load("img/womp-canyon/sand.jpg", function (tex) {
            that.groundMat.map = wrap(tex);
            that.groundMat.needsUpdate = true;
        });
        loader.load("img/womp-canyon/sand-n.jpg", function (tex) {
            that.groundMat.normalMap = wrapNormal(tex);
            that.groundMat.normalScale = new THREE.Vector2(0.55, 0.55);
            that.groundMat.needsUpdate = true;
        });
        loader.load("img/womp-canyon/rock.jpg", function (tex) {
            that.wallMat.map = wrap(tex);
            that.wallMat.needsUpdate = true;
        });
        loader.load("img/womp-canyon/rock-n.jpg", function (tex) {
            that.wallMat.normalMap = wrapNormal(tex);
            that.wallMat.normalScale = new THREE.Vector2(1.15, 1.15);
            that.wallMat.needsUpdate = true;
        });
        loader.load("img/womp-canyon/boulder.jpg", function (tex) {
            that.rockMat.map = wrap(tex);
            that.rockMat.needsUpdate = true;
        });
        loader.load("img/womp-canyon/boulder-n.jpg", function (tex) {
            that.rockMat.normalMap = wrapNormal(tex);
            that.rockMat.normalScale = new THREE.Vector2(0.9, 0.9);
            that.rockMat.needsUpdate = true;
        });
    };

    Canyon.prototype.addSky = function () {
        var geo = new THREE.SphereGeometry(320, 24, 16);
        var pos = geo.attributes.position;
        var col = [];
        var i, y, t, r, g, b;
        for (i = 0; i < pos.count; i++) {
            y = pos.getY(i) / 320;
            t = Math.max(0, Math.min(1, (y + 0.15) / 1.05));
            r = 0.86 * (1 - t) + 0.55 * t;
            g = 0.74 * (1 - t) + 0.74 * t;
            b = 0.52 * (1 - t) + 0.92 * t;
            col.push(r, g, b);
        }
        geo.setAttribute("color", new THREE.Float32BufferAttribute(col, 3));
        var mat = new THREE.MeshBasicMaterial({ vertexColors: true, side: THREE.BackSide, fog: false });
        this.sky = new THREE.Mesh(geo, mat);
        this.scene.add(this.sky);
        this.sun = makeSunSprite(1024, 1, 0.92, 0.62);
        this.sun2 = makeSunSprite(1024, 0.72, 0.78, 0.38);
        this.sun.scale.set(34, 34, 1);
        this.sun2.scale.set(20, 20, 1);
        this.scene.add(this.sun);
        this.scene.add(this.sun2);
    };

    Canyon.prototype.addDesertFloor = function () {
        var geo = new THREE.PlaneGeometry(980, 980, 1, 1);
        this.desert = new THREE.Mesh(geo, this.groundMat);
        this.desert.rotation.x = -Math.PI / 2;
        this.desert.position.y = -0.06;
        this.desert.receiveShadow = true;
        this.scene.add(this.desert);
        this.placeDesert();
    };

    Canyon.prototype.placeDesert = function () {
        var geo, pos, uv, i, x, z;
        if (!this.desert)
            return;
        this.desert.position.x = this.camera.position.x;
        this.desert.position.z = this.camera.position.z;
        geo = this.desert.geometry;
        pos = geo.attributes.position;
        uv = geo.attributes.uv;
        for (i = 0; i < pos.count; i++) {
            x = this.desert.position.x + pos.getX(i);
            z = this.desert.position.z - pos.getY(i);
            uv.setXY(i, x * 0.085, z * 0.085);
        }
        uv.needsUpdate = true;
    };

    function makeSunSprite(size, core, halo, warmth) {
        var c = document.createElement("canvas");
        c.width = size;
        c.height = size;
        var g = c.getContext("2d");
        var cx = size / 2;
        var grd = g.createRadialGradient(cx, cx, size * 0.02, cx, cx, size * 0.48);
        grd.addColorStop(0, "rgba(255,255,248," + core + ")");
        grd.addColorStop(0.12, "rgba(255,244,210," + (core * 0.95) + ")");
        grd.addColorStop(0.28, "rgba(255,214,140," + (halo * 0.55) + ")");
        grd.addColorStop(0.55, "rgba(255,186,96," + (halo * 0.18) + ")");
        grd.addColorStop(1, "rgba(255,170,80,0)");
        g.fillStyle = grd;
        g.fillRect(0, 0, size, size);
        var tex = new THREE.CanvasTexture(c);
        tex.colorSpace = THREE.SRGBColorSpace;
        tex.needsUpdate = true;
        var mat = new THREE.SpriteMaterial({
            map: tex,
            color: new THREE.Color(1, 0.96 - warmth * 0.04, 0.82 + warmth * 0.1),
            transparent: true,
            depthWrite: false,
            fog: false,
            blending: THREE.AdditiveBlending
        });
        return new THREE.Sprite(mat);
    }

    Canyon.prototype.makeChunk = function (index, sFront) {
        var group = new THREE.Group();
        this.scene.add(group);
        this.fillChunk(group, index, sFront);
        return group;
    };

    Canyon.prototype.fillChunk = function (group, index, sFront) {
        while (group.children.length) {
            var child = group.children[0];
            group.remove(child);
            if (child.geometry)
                child.geometry.dispose();
        }
        var seed = index * 17 + Math.floor(sFront * 3);
        var sBack = sFront + CHUNK;
        group.userData.half = canyonHalf(sFront);
        group.userData.wallH = canyonHeight(sFront, 1);
        group.userData.sFront = sFront;
        group.userData.index = index;
        group.add(this.groundMesh(sFront, sBack));
        group.add(this.wallMesh(-1, sFront, sBack));
        group.add(this.wallMesh(1, sFront, sBack));
        this.addRocks(group, sFront, sBack, seed);
        if (this.handoffOn)
            this.sinkChunk(group, Math.min(1, this.handoffT / 3.4));
    };

    Canyon.prototype.groundMesh = function (sFront, sBack) {
        var geo = new THREE.BufferGeometry();
        var pos = [];
        var uv = [];
        var idx = [];
        var sSteps = 14;
        var xSteps = 18;
        var i, j, t, u, s, half, lat, base, p, x, z;
        for (i = 0; i <= sSteps; i++) {
            t = i / sSteps;
            s = sFront + (sBack - sFront) * t;
            half = canyonHalf(s);
            p = samplePath(s);
            for (j = 0; j <= xSteps; j++) {
                u = j / xSteps;
                lat = -half + 2 * half * u;
                x = p.x + p.rx * lat;
                z = p.z + p.rz * lat;
                pos.push(x, 0, z);
                uv.push(x * 0.085, z * 0.085);
            }
        }
        for (i = 0; i < sSteps; i++) {
            for (j = 0; j < xSteps; j++) {
                base = i * (xSteps + 1) + j;
                // s increases forward, which is -Z at heading 0. Across increases along +right.
                // Same winding as the earlier -Z canyon, so the ground normal points +Y.
                idx.push(base, base + 1, base + xSteps + 2, base, base + xSteps + 2, base + xSteps + 1);
            }
        }
        geo.setAttribute("position", new THREE.Float32BufferAttribute(pos, 3));
        geo.setAttribute("uv", new THREE.Float32BufferAttribute(uv, 2));
        geo.setIndex(idx);
        geo.computeVertexNormals();
        var mesh = new THREE.Mesh(geo, this.groundMat);
        mesh.receiveShadow = true;
        return mesh;
    };

    function cliffProfile(side, half, height, s) {
        var pts = [];
        var n = 16;
        var i, t, y, out, prevOut;
        pts.push({ lat: side * half, y: 0 });
        prevOut = 0;
        for (i = 1; i <= n; i++) {
            t = i / n;
            y = height * t;
            out = 0.8 + t * 5.2 + Math.sin(t * 7 + s * 0.08) * 0.55 + Math.sin(s * 0.15 + i + side) * 0.35;
            out = Math.max(prevOut + 0.12, out);
            prevOut = out;
            pts.push({ lat: side * (half + out), y: y });
        }
        pts.push({ lat: side * (half + prevOut + 8), y: height + 2.4 });
        pts.push({ lat: side * (half + prevOut + 9), y: 0 });
        return pts;
    }

    Canyon.prototype.wallMesh = function (side, sFront, sBack) {
        var geo = new THREE.BufferGeometry();
        var pos = [];
        var uv = [];
        var idx = [];
        var sSteps = 14;
        var i, pnt, t, s, half, h, profile, pt, ring, prev, a, b, c, d, p, x, z;
        var rings = [];
        for (i = 0; i <= sSteps; i++) {
            t = i / sSteps;
            s = sFront + (sBack - sFront) * t;
            half = canyonHalf(s);
            h = canyonHeight(s, side);
            p = samplePath(s);
            profile = cliffProfile(side, half, h, s);
            ring = [];
            for (pnt = 0; pnt < profile.length; pnt++) {
                pt = profile[pnt];
                x = p.x + p.rx * pt.lat;
                z = p.z + p.rz * pt.lat;
                pos.push(x, pt.y, z);
                uv.push(pt.y * 0.055, s * 0.055);
                ring.push(pos.length / 3 - 1);
            }
            rings.push(ring);
        }
        for (i = 0; i < sSteps; i++) {
            prev = rings[i];
            ring = rings[i + 1];
            for (pnt = 0; pnt < prev.length - 1; pnt++) {
                a = prev[pnt];
                b = prev[pnt + 1];
                c = ring[pnt + 1];
                d = ring[pnt];
                if (side < 0)
                    idx.push(a, d, c, a, c, b);
                else
                    idx.push(a, b, c, a, c, d);
            }
        }
        geo.setAttribute("position", new THREE.Float32BufferAttribute(pos, 3));
        geo.setAttribute("uv", new THREE.Float32BufferAttribute(uv, 2));
        geo.setIndex(idx);
        geo.computeVertexNormals();
        var mesh = new THREE.Mesh(geo, this.wallMat);
        mesh.castShadow = true;
        mesh.receiveShadow = true;
        return mesh;
    };

    function rockGeometry(kind, s) {
        if (kind < 0.34)
            return new THREE.IcosahedronGeometry(s, 0);
        if (kind < 0.67)
            return new THREE.DodecahedronGeometry(s, 0);
        return new THREE.IcosahedronGeometry(s, 1);
    }

    Canyon.prototype.addRocks = function (group, sFront, sBack, seed) {
        var clusters = 2 + Math.floor(hash(seed + 21) * 4);
        var c, n, i, s, half, p, side, lat, rock, size, kind;
        for (c = 0; c < clusters; c++) {
            s = sFront + (sBack - sFront) * hash(seed + 30 + c);
            half = canyonHalf(s);
            p = samplePath(s);
            side = hash(seed + 40 + c) < 0.5 ? -1 : 1;
            n = 1 + Math.floor(hash(seed + 50 + c) * 4);
            for (i = 0; i < n; i++) {
                size = 0.45 + hash(seed + 60 + c * 7 + i) * 3.4;
                if (hash(seed + 70 + c + i) > 0.82)
                    size *= 1.55;
                kind = hash(seed + 80 + c * 5 + i);
                lat = side * (half - 1.1 - hash(seed + 90 + c * 3 + i) * (4.5 + size));
                rock = new THREE.Mesh(rockGeometry(kind, size), this.rockMat);
                rock.position.set(
                    p.x + p.rx * lat + (hash(seed + 11 + i) - 0.5) * 1.6,
                    size * (0.28 + hash(seed + 12 + i) * 0.22),
                    p.z + p.rz * lat + (hash(seed + 13 + i) - 0.5) * 1.6
                );
                rock.rotation.set(hash(seed + 14 + i) * 2.4, hash(seed + 15 + i) * 4, hash(seed + 16 + i) * 1.6);
                rock.scale.set(
                    0.7 + hash(seed + 17 + i) * 1.1,
                    0.38 + hash(seed + 18 + i) * 0.7,
                    0.65 + hash(seed + 19 + i) * 1.05
                );
                rock.castShadow = true;
                rock.receiveShadow = true;
                rock.userData.rockR = size * Math.max(rock.scale.x, rock.scale.z);
                rock.userData.rockS = s;
                rock.userData.rockLat = lat;
                group.add(rock);
            }
        }
    };

    Canyon.prototype.loadShip = function () {
        var that = this;
        fetch("img/womp-canyon/t16.glb").then(function (res) {
            if (!res.ok)
                throw new Error("t16 glb " + res.status);
            return res.arrayBuffer();
        }).then(function (buffer) {
            var parsed = readGlb(buffer);
            var i, hold;
            that.shipTemplate = shipFromGlb(parsed.json, parsed.bin);
            for (i = 0; i < that.pendingShips.length; i++) {
                hold = that.pendingShips[i];
                hold.add(that.shipTemplate.clone(true));
                hold.userData.lookY = that.shipTemplate.userData.lookY;
                that.paintShip(hold, that.shipKind || "incom");
            }
            that.pendingShips = [];
            if (that.ship)
                that.paintShip(that.ship, that.shipKind || "incom");
        }).catch(function (err) {
            that.shipError = String(err);
        });
    };

    Canyon.prototype.paintShip = function (hold, kind) {
        var lukeMap = kind === "luke" ? this.lukeMap : null;
        hold.traverse(function (obj) {
            if (!obj.isMesh || !obj.material)
                return;
            obj.material = obj.material.clone();
            obj.material.color.set(0xffffff);
            // Same hull. Luke's card ship carries a red stripe where the factory ship is yellow.
            if (lukeMap)
                obj.material.map = lukeMap;
        });
        hold.userData.kind = kind || "incom";
    };

    Canyon.prototype.makeShip = function () {
        // Local -Z is the nose after the glTF mount, matching heading 0 facing (0, 0, -1).
        var ship = new THREE.Group();
        ship.name = "t16";
        if (this.shipTemplate) {
            ship.add(this.shipTemplate.clone(true));
            ship.userData.lookY = this.shipTemplate.userData.lookY;
            this.paintShip(ship, this.shipKind || "incom");
        } else {
            this.pendingShips.push(ship);
        }
        return ship;
    };

    Canyon.prototype.resetForMission = function () {
        var i, rat, rebuild = this.camS > 1 || this.handoffOn;
        this.camS = 0;
        this.clock = 0;
        this.handoffOn = false;
        this.handoffT = 0;
        this.openingOn = false;
        this.openingT = 0;
        this.hits = 0;
        this.shots = 0;
        this.ratsHeld = true;
        this.destiny = null;
        this.folkOn = false;
        if (rebuild) {
            for (i = 0; i < this.chunks.length; i++)
                this.fillChunk(this.chunks[i], i, i * CHUNK);
        }
        this.sinkCanyonWalls(0);
        for (i = 0; i < this.bolts.length; i++)
            this.scene.remove(this.bolts[i].mesh);
        this.bolts = [];
        for (i = 0; i < this.rats.length; i++) {
            rat = this.rats[i];
            rat.down = false;
            rat.emerging = false;
            this.spawnFarRat(rat, i + 1, i % 3 === 2 ? 0 : (i % 2 === 0 ? -1 : 1));
            rat.body.visible = false;
        }
        this.placeCamera();
    };

    Canyon.prototype.beginOpening = function () {
        var p = samplePath(this.camS);
        if (!this.ship) {
            this.ship = this.makeShip();
            this.scene.add(this.ship);
        }
        this.ship.visible = true;
        this.ship.position.set(p.x, 2.6, p.z);
        // Nose points along the canyon path. Heading 0 faces (0, 0, -1); path heading uses the same forward.
        this.ship.rotation.y = -p.h;
        if (this.openingRocks)
            this.openingRocks.visible = false;
        this.openingOn = true;
        this.openingT = 0;
        this.ratsHeld = true;
        this.setRatsVisible(false);
    };

    Canyon.prototype.endOpening = function () {
        this.openingOn = false;
        if (this.ship)
            this.ship.visible = true;
        if (this.openingRocks)
            this.openingRocks.visible = false;
    };

    Canyon.prototype.beginHandoff = function () {
        this.handoffOn = true;
        this.handoffT = 0;
        this.ratsHeld = true;
        this.setRatsVisible(false);
    };

    Canyon.prototype.sinkChunk = function (chunk, u) {
        var j, child, drop;
        drop = Math.max(0, Math.min(1, u)) * 34;
        for (j = 0; j < chunk.children.length; j++) {
            child = chunk.children[j];
            if (child.receiveShadow && !child.castShadow)
                continue;
            child.position.y = -drop;
        }
    };

    Canyon.prototype.sinkCanyonWalls = function (u) {
        var i;
        for (i = 0; i < this.chunks.length; i++)
            this.sinkChunk(this.chunks[i], u);
    };

    Canyon.prototype.setRatsVisible = function (on) {
        var i;
        for (i = 0; i < this.rats.length; i++)
            this.rats[i].body.visible = !!on && !this.rats[i].down;
    };

    Canyon.prototype.releaseRats = function () {
        var i, rat;
        this.ratsHeld = false;
        this.ratsRevealAt = this.clock;
        for (i = 0; i < this.rats.length; i++) {
            rat = this.rats[i];
            rat.down = false;
            this.spawnFarRat(rat, i + 3, i % 3 === 2 ? 0 : (i % 2 === 0 ? -1 : 1));
            rat.body.visible = false;
        }
    };

    Canyon.prototype.placeOpeningCamera = function () {
        var ship = this.ship;
        var t = this.openingT;
        var ang, radius, y, u, ease, p, back, ahead, chaseX, chaseY, chaseZ, lookX, lookY, lookZ;
        var fromX, fromY, fromZ, fromLookX, fromLookY, fromLookZ;
        if (!ship)
            return;
        p = samplePath(this.camS);
        ship.position.set(p.x, 2.6, p.z);
        ship.rotation.y = -p.h;
        if (t < 4.2) {
            ang = t * 0.85;
            radius = 11;
            y = 5.6 + Math.sin(t * 0.7) * 0.5;
            this.camera.position.set(
                ship.position.x + Math.sin(ang) * radius,
                y,
                ship.position.z + Math.cos(ang) * radius
            );
            this.camera.lookAt(ship.position.x, ship.position.y + (ship.userData.lookY || 0.4), ship.position.z);
        } else {
            u = Math.min(1, (t - 4.2) / 2.2);
            ease = u * u * (3 - 2 * u);
            ang = 4.2 * 0.85;
            fromX = ship.position.x + Math.sin(ang) * 11;
            fromY = 5.6 + Math.sin(4.2 * 0.7) * 0.5;
            fromZ = ship.position.z + Math.cos(ang) * 11;
            fromLookX = ship.position.x;
            fromLookY = ship.position.y + (ship.userData.lookY || 0.4);
            fromLookZ = ship.position.z;
            back = samplePath(Math.max(0, this.camS - 16));
            ahead = samplePath(this.camS + 46);
            chaseX = back.x;
            chaseY = CAM_Y + 3.4;
            chaseZ = back.z;
            lookX = ahead.x;
            lookY = 3.6;
            lookZ = ahead.z;
            this.camera.position.set(
                fromX + (chaseX - fromX) * ease,
                fromY + (chaseY - fromY) * ease,
                fromZ + (chaseZ - fromZ) * ease
            );
            this.camera.lookAt(
                fromLookX + (lookX - fromLookX) * ease,
                fromLookY + (lookY - fromLookY) * ease,
                fromLookZ + (lookZ - fromLookZ) * ease
            );
        }
        if (this.sky)
            this.sky.position.copy(this.camera.position);
        if (ship.userData.card)
            ship.userData.card.lookAt(this.camera.position);
        this.placeDesert();
    };

    Canyon.prototype.placeCamera = function (dt) {
        if (this.openingOn) {
            this.placeOpeningCamera();
            return;
        }
        var p = samplePath(this.camS);
        var back = samplePath(Math.max(0, this.camS - 16));
        var ahead = samplePath(this.camS + 46);
        var bob = Math.sin(this.clock * 3.1) * 0.12;
        var lift = 0;
        if (this.handoffOn) {
            this.handoffT += dt || 0.016;
            lift = Math.min(1, this.handoffT / 4.2) * 7;
            this.sinkCanyonWalls(Math.min(1, this.handoffT / 3.4));
        }
        if (!this.ship && this.pendingShips) {
            this.ship = this.makeShip();
            this.scene.add(this.ship);
        }
        if (this.ship) {
            this.ship.visible = true;
            this.ship.position.set(p.x, 2.6 + lift, p.z);
            this.ship.rotation.y = -p.h;
        }
        this.camera.position.set(back.x, CAM_Y + 3.4 + bob + lift, back.z);
        this.camera.lookAt(ahead.x, 3.6 + lift, ahead.z);
        this.sunLight.position.set(p.x - p.fx * 8 + p.rx * -26, 34, p.z - p.fz * 8 + p.rz * -26);
        this.sunLight.target.position.set(p.x + p.fx * 24, 0, p.z + p.fz * 24);
        this.sunLight.target.updateMatrixWorld();
        if (this.sky)
            this.sky.position.set(p.x, 0, p.z);
        // Fixed sky directions, independent of canyon heading.
        if (this.sun)
            this.sun.position.set(
                this.camera.position.x - 78,
                this.camera.position.y + 108,
                this.camera.position.z - 246
            );
        if (this.sun2)
            this.sun2.position.set(
                this.camera.position.x - 34,
                this.camera.position.y + 86,
                this.camera.position.z - 268
            );
        this.placeDesert();
    };

    Canyon.prototype.spawnFolk = function () {
        var i, kinds = ["farmer", "jawa", "djas", "tusken", "farmer", "jawa"];
        this.folk = [];
        for (i = 0; i < kinds.length; i++) {
            this.folk.push({
                kind: kinds[i],
                s: this.camS + 36 + i * 22,
                lat: (i % 2 === 0 ? -1 : 1) * (6 + (i % 3) * 3),
                heading: 0,
                stopped: false,
                slow: false,
                flee: (i % 2) === 1,
                down: false,
                hitAt: 0,
                frame: i
            });
        }
    }

    Canyon.prototype.folkPos = function (person) {
        var p = samplePath(person.s);
        return { x: p.x + p.rx * person.lat, z: p.z + p.rz * person.lat, h: p.h };
    }

    Canyon.prototype.drawDestinyCard = function () {
        if (!this.destinyDeck.length) {
            this.destinyDeck = [
                { name: "Tatooine: Jawa Canyon", destiny: 0, url: "https://res.starwarsccg.org/cards/SpecialEdition-Dark/large/tatooinejawacanyon.gif" },
                { name: "Tatooine: Jundland Wastes", destiny: 0, url: "https://res.starwarsccg.org/cards/Premiere-Dark/large/tatooinejundlandwastes.gif" },
                { name: "Iasa, The Traitor Of Jawa Canyon", destiny: 1, url: "https://res.starwarsccg.org/cards/SpecialEdition-Dark/large/iasathetraitorofjawacanyon.gif" },
                { name: "Krayt Dragon", destiny: 1, url: "https://res.starwarsccg.org/cards/SpecialEdition-Dark/large/kraytdragon.gif" },
                { name: "Dune Walker", destiny: 1, url: "https://res.starwarsccg.org/cards/SpecialEdition-Dark/large/dunewalker.gif" },
                { name: "Sarlacc", destiny: 2, url: "https://res.starwarsccg.org/cards/SecondAnthology-Dark/large/sarlacc.gif" },
                { name: "Jawa", destiny: 3, url: "https://res.starwarsccg.org/cards/Premiere-Dark/large/jawa.gif" },
                { name: "Tusken Raider", destiny: 3, url: "https://res.starwarsccg.org/cards/Premiere-Dark/large/tuskenraider.gif" },
                { name: "Bantha", destiny: 3, url: "https://res.starwarsccg.org/cards/Premiere-Dark/large/bantha.gif" },
                { name: "Local Trouble", destiny: 4, url: "https://res.starwarsccg.org/cards/Premiere-Dark/large/localtrouble.gif" },
                { name: "Womp Rat", destiny: 5, url: "https://res.starwarsccg.org/cards/SpecialEdition-Dark/large/womprat.gif" },
                { name: "Womp Rat", destiny: 5, url: "https://res.starwarsccg.org/cards/SpecialEdition-Dark/large/womprat.gif" },
                { name: "Caller", destiny: 6, url: "https://res.starwarsccg.org/cards/Premiere-Dark/large/caller.gif" },
                { name: "Fearless And Inventive", destiny: 7, url: "https://res.starwarsccg.org/cards/Jabba-Dark/large/fearlessandinventive.gif" }
            ];
        }
        return this.destinyDeck[Math.floor(Math.random() * this.destinyDeck.length)];
    }

    Canyon.prototype.cancelDestiny = function () {
        if (this.destiny && this.destiny.person)
            this.destiny.person.slow = false;
        this.destiny = null;
    }

    Canyon.prototype.folkPower = function (person) {
        // Printed power. A moisture farmer is 1 unless Arden Krell is at Audience Chamber, which this canyon does not track.
        if (person.kind === "tusken")
            return 1;
        return 1;
    }

    Canyon.prototype.ratsAttacking = function (person) {
        var pos = this.folkPos(person);
        var i, rat, dx, dz, found = [];
        for (i = 0; i < this.rats.length; i++) {
            rat = this.rats[i];
            if (rat.down || rat.mode === "wait")
                continue;
            dx = rat.body.position.x - pos.x;
            dz = rat.body.position.z - pos.z;
            // A rat counts as attacking when it is close enough to strike this character.
            if (dx * dx + dz * dz <= 7 * 7)
                found.push(rat);
        }
        return found;
    }

    Canyon.prototype.beginDestiny = function (person, rat) {
        person.slow = true;
        rat.mode = "hunt";
        this.destiny = {
            person: person,
            rat: rat,
            card: this.drawDestinyCard(),
            phase: "wait",
            t: 0,
            attackers: 1,
            ferocity: 0,
            power: this.folkPower(person)
        };
    }

    Canyon.prototype.stepFolk = function (dt) {
        var i, person, pos, rat, best, bestD, d, dx, dz, ahead;
        if (!this.folkOn)
            return;
        if (!this.folk.length)
            this.spawnFolk();
        for (i = 0; i < this.folk.length; i++) {
            person = this.folk[i];
            if (person.s < this.camS - 12) {
                person.s = this.camS + 48 + (i % 4) * 16;
                person.down = false;
                person.stopped = false;
                person.slow = false;
                person.hitAt = 0;
                person.flee = (i % 2) === 1;
            }
            if (!person.down && !person.stopped) {
                // Under attack, some people slow down and some run away.
                if (person.slow && person.flee)
                    person.s += dt * 6.4;
                else if (person.slow)
                    person.s += dt * 1.3;
                else
                    person.s += dt * 3.2;
            }
            person.frame += dt;
        }
        if (this.destiny) {
            this.destiny.t += dt;
            rat = this.destiny.rat;
            person = this.destiny.person;
            if (!rat || rat.down) {
                this.cancelDestiny();
                return;
            }
            pos = this.folkPos(person);
            dx = pos.x - rat.body.position.x;
            dz = pos.z - rat.body.position.z;
            rat.turnTo = Math.atan2(dx, -dz);
            if (this.destiny.phase === "wait" && this.destiny.t > 0.45)
                this.destiny.phase = "grow";
            else if (this.destiny.phase === "grow" && this.destiny.t > 1.45)
                this.destiny.phase = "flip";
            else if (this.destiny.phase === "flip" && this.destiny.t > 1.95) {
                var pack = this.ratsAttacking(person);
                this.destiny.attackers = Math.max(1, pack.length);
                // Ferocity = destiny +1 for each other womp rat attacking this character.
                this.destiny.ferocity = this.destiny.card.destiny + Math.max(0, this.destiny.attackers - 1);
                this.destiny.power = this.folkPower(person);
                this.destiny.phase = "show";
                person.hitAt = this.clock;
                if (this.destiny.ferocity > this.destiny.power)
                    person.down = true;
            } else if (this.destiny.phase === "show" && this.destiny.t > 3.3) {
                person.slow = person.down;
                this.destiny = null;
            }
            return;
        }
        best = null;
        bestD = 11;
        for (i = 0; i < this.folk.length; i++) {
            person = this.folk[i];
            if (person.down)
                continue;
            ahead = person.s - this.camS;
            if (ahead < 16 || ahead > 78)
                continue;
            pos = this.folkPos(person);
            for (d = 0; d < this.rats.length; d++) {
                rat = this.rats[d];
                if (rat.down || rat.mode === "wait")
                    continue;
                dx = rat.body.position.x - pos.x;
                dz = rat.body.position.z - pos.z;
                if (dx * dx + dz * dz < bestD * bestD) {
                    bestD = Math.sqrt(dx * dx + dz * dz);
                    best = { person: person, rat: rat };
                }
            }
        }
        if (best)
            this.beginDestiny(best.person, best.rat);
    }

    Canyon.prototype.resize = function (w, h) {
        if (!this.ok)
            return;
        var ratio = Math.min(window.devicePixelRatio || 1, 1.75);
        this.renderer.setPixelRatio(ratio);
        this.renderer.setSize(w, h, false);
        this.camera.aspect = w / Math.max(1, h);
        this.camera.updateProjectionMatrix();
    };

    Canyon.prototype.step = function (dt, flying) {
        if (!this.ok)
            return;
        this.clock += dt;
        if (this.openingOn) {
            this.openingT += dt;
            if (this.openingT > 4.2) {
                var roll = Math.min(1, (this.openingT - 4.2) / 2.2);
                this.camS += this.speed * dt * (roll * roll * (3 - 2 * roll));
            }
            if (this.openingT >= 6.4)
                this.endOpening();
        } else if (flying || this.handoffOn) {
            this.camS += this.speed * dt;
        }
        this.placeCamera(dt);
        this.recycle();
        if (this.handoffOn)
            this.sinkCanyonWalls(Math.min(1, this.handoffT / 3.4));
        this.stepRats(dt);
        this.stepFolk(dt);
        this.stepBolts(dt);
        this.stepImpacts();
        this.renderer.render(this.scene, this.camera);
    };

    Canyon.prototype.recycle = function () {
        var i, chunk, frontMost, s, moved;
        do {
            frontMost = 0;
            for (i = 0; i < this.chunks.length; i++) {
                s = this.chunks[i].userData.sFront;
                if (s > frontMost)
                    frontMost = s;
            }
            moved = false;
            for (i = 0; i < this.chunks.length; i++) {
                chunk = this.chunks[i];
                if (chunk.userData.sFront + CHUNK < this.camS - CHUNK) {
                    this.fillChunk(chunk, chunk.userData.index + COUNT, frontMost + CHUNK);
                    moved = true;
                    break;
                }
            }
        } while (moved);
    };

    Canyon.prototype.snapshot = function () {
        var ahead = this.chunks[0];
        var i, ground, nrm;
        for (i = 1; i < this.chunks.length; i++)
            if (this.chunks[i].userData.sFront < ahead.userData.sFront)
                ahead = this.chunks[i];
        ground = null;
        for (i = 0; i < ahead.children.length; i++)
            if (ahead.children[i].receiveShadow && !ahead.children[i].castShadow)
                ground = ahead.children[i];
        nrm = ground ? ground.geometry.attributes.normal.getY(0) : 0;
        var p = samplePath(this.camS);
        var look = samplePath(this.camS + 46);
        var fwd = new THREE.Vector3();
        this.camera.getWorldDirection(fwd);
        return {
            camS: this.camS,
            camX: this.camera.position.x,
            camZ: this.camera.position.z,
            heading: p.h,
            half: ahead.userData.half,
            wallH: ahead.userData.wallH,
            groundNy: nrm,
            fwdX: fwd.x,
            fwdZ: fwd.z,
            pathFx: p.fx,
            pathFz: p.fz,
            lookX: look.x,
            lookZ: look.z,
            flying: true,
            rats: this.rats.length,
            ratError: this.ratError || null,
            ratFacing: this.ratFacing || null,
            ratFacingAlong: this.ratFacingAlong || 0,
            rat0: this.rats[0] ? {
                s: this.rats[0].s,
                lat: this.rats[0].lat,
                heading: this.rats[0].heading,
                x: this.rats[0].body.position.x,
                z: this.rats[0].body.position.z
            } : null,
            ratAhead: this.rats.map(function (rat) { return rat.s - this.camS; }, this)
        };
    };

    global.WompHuntCanyon = Canyon;
    global.WompHuntRatGait = {
        bind: function (hold, index) {
            var mesh = hold && hold.children[0];
            if (!mesh || !mesh.material)
                return;
            mesh.material = mesh.material.clone();
            mesh.material.transparent = true;
            mesh.material.opacity = 1;
            mesh.material.depthWrite = true;
            addRatGait(mesh.material);
            mesh.userData.phase = (index || 0) * 0.73;
            mesh.userData.gait = 1;
            mesh.onBeforeRender = function () {
                var shader = mesh.material.userData.shader;
                if (!shader)
                    return;
                shader.uniforms.uPhase.value = mesh.userData.phase;
                shader.uniforms.uGait.value = mesh.userData.gait;
            };
        },
        set: function (hold, gait, phase) {
            var mesh = hold && hold.children[0];
            if (!mesh)
                return;
            mesh.userData.gait = gait;
            mesh.userData.phase = phase;
        }
    };
})(window);
