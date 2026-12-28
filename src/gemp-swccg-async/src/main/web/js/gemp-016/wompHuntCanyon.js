// Three.js canyon flight. Y is up. Flight forward is world -Z.
// Camera starts at z = 0 and z decreases as we fly. A chunk is ahead when its z is smaller
// than the camera z. Recycle a chunk once it sits behind the camera (larger z).
// Ground quads wind so the +Y normal is up: (x0,z0) -> (x1,z0) -> (x1,z1) with z1 < z0.
(function (global) {
    var CHUNK = 36;
    var COUNT = 18;
    var SPEED = 52;
    var CAM_Y = 4.6;

    function hash(n) {
        var x = Math.imul(n | 0, 1597334677);
        x = Math.imul(x ^ (x >>> 16), 2246822507);
        x = Math.imul(x ^ (x >>> 13), 3266489909);
        return ((x ^ (x >>> 16)) >>> 0) / 4294967296;
    }

    function Canyon(canvas) {
        this.canvas = canvas;
        this.ok = typeof THREE !== "undefined";
        this.camZ = 0;
        this.clock = 0;
        this.chunks = [];
        this.speed = SPEED;
        if (!this.ok)
            return;
        this.scene = new THREE.Scene();
        this.scene.background = new THREE.Color(0xd2a36a);
        this.scene.fog = new THREE.Fog(0xd8b07c, 28, 175);
        this.camera = new THREE.PerspectiveCamera(72, 1, 0.15, 380);
        this.renderer = new THREE.WebGLRenderer({ canvas: canvas, antialias: true, alpha: false });
        this.renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 1.5));
        this.renderer.outputColorSpace = THREE.SRGBColorSpace;
        this.scene.add(new THREE.HemisphereLight(0xffe6c0, 0x5a381c, 0.95));
        var sun = new THREE.DirectionalLight(0xfff3d4, 1.25);
        sun.position.set(-22, 28, 8);
        this.scene.add(sun);
        this.sand = makeNoiseTexture(0xc4, 0x8a, 0x48, 7);
        this.rockTex = makeNoiseTexture(0x9a, 0x62, 0x34, 19);
        this.rockMat = new THREE.MeshLambertMaterial({ color: 0x8d5a32, flatShading: true });
        this.wallMat = new THREE.MeshLambertMaterial({ map: this.rockTex, vertexColors: true, side: THREE.DoubleSide });
        this.groundMat = new THREE.MeshLambertMaterial({ map: this.sand, vertexColors: true });
        this.addSky();
        var i;
        for (i = 0; i < COUNT; i++)
            this.chunks.push(this.makeChunk(i, -i * CHUNK));
        this.placeCamera();
        global.__wompCanyon = this;
    }

    function makeNoiseTexture(r, g0, b, salt) {
        var c = document.createElement("canvas");
        c.width = 256;
        c.height = 256;
        var g = c.getContext("2d");
        var img = g.createImageData(256, 256);
        var i, x, y, n, n2, v;
        for (y = 0; y < 256; y++) {
            for (x = 0; x < 256; x++) {
                i = (y * 256 + x) * 4;
                n = hash(x * 19 + y * 47 + salt * 91);
                n2 = hash(x * 7 + y * 13 + salt * 17);
                v = 0.78 + n * 0.22 + n2 * 0.08;
                img.data[i] = Math.min(255, Math.floor(r * v + 18));
                img.data[i + 1] = Math.min(255, Math.floor(g0 * v));
                img.data[i + 2] = Math.min(255, Math.floor(b * v));
                img.data[i + 3] = 255;
            }
        }
        g.putImageData(img, 0, 0);
        var tex = new THREE.CanvasTexture(c);
        tex.wrapS = THREE.RepeatWrapping;
        tex.wrapT = THREE.RepeatWrapping;
        tex.repeat.set(4, 4);
        tex.anisotropy = 8;
        tex.colorSpace = THREE.SRGBColorSpace;
        return tex;
    }

    Canyon.prototype.addSky = function () {
        var geo = new THREE.SphereGeometry(300, 20, 12);
        var mat = new THREE.MeshBasicMaterial({ color: 0xe0b57a, side: THREE.BackSide, fog: false });
        this.sky = new THREE.Mesh(geo, mat);
        this.scene.add(this.sky);
        var sun = new THREE.Mesh(
            new THREE.SphereGeometry(8, 12, 8),
            new THREE.MeshBasicMaterial({ color: 0xfff1c2, fog: false })
        );
        sun.position.set(-40, 48, -80);
        this.sun = sun;
        this.scene.add(sun);
    };

    Canyon.prototype.makeChunk = function (index, zFront) {
        var group = new THREE.Group();
        this.scene.add(group);
        this.fillChunk(group, index, zFront);
        return group;
    };

    Canyon.prototype.fillChunk = function (group, index, zFront) {
        while (group.children.length) {
            var child = group.children[0];
            group.remove(child);
            if (child.geometry)
                child.geometry.dispose();
        }
        var seed = index * 17 + Math.floor(-zFront * 3);
        var half = 11.5 + hash(seed + 1) * 5.5;
        var nextHalf = 11.5 + hash(seed + 9) * 5.5;
        var wallH = 16 + hash(seed + 2) * 12;
        var nextH = 16 + hash(seed + 8) * 12;
        var zBack = zFront - CHUNK;
        group.userData.half = half;
        group.userData.wallH = wallH;
        group.userData.zFront = zFront;
        group.userData.index = index;
        group.add(this.groundMesh(half, nextHalf, zFront, zBack, seed));
        group.add(this.wallMesh(-1, half, nextHalf, wallH, nextH, zFront, zBack, seed));
        group.add(this.wallMesh(1, half, nextHalf, wallH, nextH, zFront, zBack, seed + 3));
        this.addRocks(group, half, nextHalf, zFront, zBack, seed);
    };

    Canyon.prototype.groundMesh = function (halfA, halfB, zFront, zBack, seed) {
        var geo = new THREE.BufferGeometry();
        var pos = [];
        var col = [];
        var uv = [];
        var idx = [];
        var zSteps = 10;
        var xSteps = 8;
        var i, j, t, u, z, half, x, y, shade, base;
        for (i = 0; i <= zSteps; i++) {
            t = i / zSteps;
            z = zFront + (zBack - zFront) * t;
            half = halfA + (halfB - halfA) * t;
            for (j = 0; j <= xSteps; j++) {
                u = j / xSteps;
                x = -half + 2 * half * u;
                y = 0;
                shade = 0.8 + hash(seed + i * 5 + j) * 0.25;
                pos.push(x, y, z);
                col.push(0.9 * shade, 0.68 * shade, 0.38 * shade);
                uv.push(u * 2, z * 0.07);
            }
        }
        for (i = 0; i < zSteps; i++) {
            for (j = 0; j < xSteps; j++) {
                base = i * (xSteps + 1) + j;
                idx.push(base, base + 1, base + xSteps + 2, base, base + xSteps + 2, base + xSteps + 1);
            }
        }
        geo.setAttribute("position", new THREE.Float32BufferAttribute(pos, 3));
        geo.setAttribute("color", new THREE.Float32BufferAttribute(col, 3));
        geo.setAttribute("uv", new THREE.Float32BufferAttribute(uv, 2));
        geo.setIndex(idx);
        geo.computeVertexNormals();
        return new THREE.Mesh(geo, this.groundMat);
    };

    function cliffProfile(side, half, height, seed, step) {
        var jag = (hash(seed + step * 17) - 0.5) * 1.8;
        var ledge = 1.1 + hash(seed + step * 9) * 1.4;
        return [
            { x: side * half, y: 0 },
            { x: side * (half + 1.3), y: 1.1 + hash(seed + step) * 0.6 },
            { x: side * (half + 2.1 + jag * 0.3), y: height * 0.38 },
            { x: side * (half + 1.4), y: height * 0.46 },
            { x: side * (half + 2.8 + ledge), y: height * 0.52 },
            { x: side * (half + 3.4 + jag), y: height * 0.78 },
            { x: side * (half + 4.6 + jag * 0.5), y: height },
            { x: side * (half + 11), y: height + 1.6 },
            { x: side * (half + 12), y: 0 }
        ];
    }

    Canyon.prototype.wallMesh = function (side, halfA, halfB, hA, hB, zFront, zBack, seed) {
        var geo = new THREE.BufferGeometry();
        var pos = [];
        var col = [];
        var uv = [];
        var idx = [];
        var zSteps = 10;
        var i, p, t, z, half, h, profile, pt, shade, ring, prev, a, b, c, d;
        var rings = [];
        for (i = 0; i <= zSteps; i++) {
            t = i / zSteps;
            z = zFront + (zBack - zFront) * t;
            half = halfA + (halfB - halfA) * t;
            h = hA + (hB - hA) * t;
            profile = cliffProfile(side, half, h, seed, i);
            ring = [];
            for (p = 0; p < profile.length; p++) {
                pt = profile[p];
                shade = 0.62 + (pt.y / Math.max(1, h)) * 0.38 + hash(seed + i * 11 + p) * 0.12;
                pos.push(pt.x, pt.y, z);
                col.push(0.78 * shade, 0.52 * shade, 0.28 * shade);
                uv.push(p / (profile.length - 1), z * 0.06);
                ring.push(pos.length / 3 - 1);
            }
            rings.push(ring);
        }
        for (i = 0; i < zSteps; i++) {
            prev = rings[i];
            ring = rings[i + 1];
            for (p = 0; p < prev.length - 1; p++) {
                a = prev[p];
                b = prev[p + 1];
                c = ring[p + 1];
                d = ring[p];
                if (side < 0)
                    idx.push(a, d, c, a, c, b);
                else
                    idx.push(a, b, c, a, c, d);
            }
        }
        geo.setAttribute("position", new THREE.Float32BufferAttribute(pos, 3));
        geo.setAttribute("color", new THREE.Float32BufferAttribute(col, 3));
        geo.setAttribute("uv", new THREE.Float32BufferAttribute(uv, 2));
        geo.setIndex(idx);
        geo.computeVertexNormals();
        return new THREE.Mesh(geo, this.wallMat);
    };

    Canyon.prototype.addRocks = function (group, halfA, halfB, zFront, zBack, seed) {
        var n = 4 + Math.floor(hash(seed + 21) * 5);
        var i, t, half, rock, s;
        for (i = 0; i < n; i++) {
            t = hash(seed + 30 + i);
            half = halfA + (halfB - halfA) * t;
            s = 0.55 + hash(seed + 40 + i) * 1.6;
            rock = new THREE.Mesh(new THREE.DodecahedronGeometry(s, 0), this.rockMat);
            rock.position.set(
                (hash(seed + 50 + i) < 0.5 ? -1 : 1) * (half - 1.2 - hash(seed + 60 + i) * 1.8),
                s * 0.42,
                zFront + (zBack - zFront) * t
            );
            rock.rotation.set(hash(seed + 70 + i) * 2, hash(seed + 80 + i) * 3, hash(seed + 90 + i));
            group.add(rock);
        }
    };

    Canyon.prototype.placeCamera = function () {
        var sway = Math.sin(this.camZ * 0.03) * 1.3;
        var bob = Math.sin(this.clock * 3.1) * 0.16;
        this.camera.position.set(sway, CAM_Y + bob, this.camZ);
        this.camera.lookAt(Math.sin((this.camZ - 30) * 0.03) * 1.3, 2.1, this.camZ - 30);
        if (this.sky)
            this.sky.position.set(sway, 0, this.camZ);
        if (this.sun)
            this.sun.position.set(sway - 36, 42, this.camZ - 90);
    };

    Canyon.prototype.resize = function (w, h) {
        if (!this.ok)
            return;
        var ratio = Math.min(window.devicePixelRatio || 1, 1.5);
        this.renderer.setPixelRatio(ratio);
        this.renderer.setSize(w, h, false);
        this.camera.aspect = w / Math.max(1, h);
        this.camera.updateProjectionMatrix();
    };

    Canyon.prototype.step = function (dt, flying) {
        if (!this.ok)
            return;
        this.clock += dt;
        if (flying)
            this.camZ -= this.speed * dt;
        this.placeCamera();
        this.recycle();
        this.renderer.render(this.scene, this.camera);
    };

    Canyon.prototype.recycle = function () {
        var i, chunk, frontMost, z, moved;
        do {
            frontMost = 0;
            for (i = 0; i < this.chunks.length; i++) {
                z = this.chunks[i].userData.zFront;
                if (z < frontMost)
                    frontMost = z;
            }
            moved = false;
            for (i = 0; i < this.chunks.length; i++) {
                chunk = this.chunks[i];
                if (chunk.userData.zFront > this.camZ + CHUNK) {
                    this.fillChunk(chunk, chunk.userData.index + COUNT, frontMost - CHUNK);
                    moved = true;
                    break;
                }
            }
        } while (moved);
    };

    Canyon.prototype.snapshot = function () {
        var ahead = this.chunks[0];
        var i;
        for (i = 1; i < this.chunks.length; i++)
            if (this.chunks[i].userData.zFront < ahead.userData.zFront)
                ahead = this.chunks[i];
        return {
            camZ: this.camZ,
            half: ahead.userData.half,
            wallH: ahead.userData.wallH,
            flying: true
        };
    };

    global.WompHuntCanyon = Canyon;
})(window);
