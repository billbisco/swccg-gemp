// Three.js canyon flight. Y is up. Flight forward is world -Z.
// Camera starts at z = 0 and z decreases as we fly. A chunk is ahead when its z is smaller
// than the camera z. Recycle a chunk once it sits behind the camera (larger z).
// Ground quads wind so the +Y normal is up: (x0,z0) -> (x1,z0) -> (x1,z1) with z1 < z0.
// The canyon centerline is pathX(z). Camera, ground, and walls all read that one path.
(function (global) {
    var CHUNK = 32;
    var COUNT = 20;
    var SPEED = 54;
    var CAM_Y = 4.8;

    function hash(n) {
        var x = Math.imul(n | 0, 1597334677);
        x = Math.imul(x ^ (x >>> 16), 2246822507);
        x = Math.imul(x ^ (x >>> 13), 3266489909);
        return ((x ^ (x >>> 16)) >>> 0) / 4294967296;
    }

    function pathX(z) {
        return Math.sin(z * 0.014) * 8.5 + Math.sin(z * 0.0048) * 4.2;
    }

    function canyonHalf(z) {
        return 13.4 + Math.sin(z * 0.037) * 2.3 + Math.sin(z * 0.011) * 1.5;
    }

    function canyonHeight(z) {
        return 21 + Math.sin(z * 0.029) * 5.2 + Math.sin(z * 0.013) * 3.1;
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
        this.scene.background = new THREE.Color(0x9ec4e0);
        this.scene.fog = new THREE.Fog(0xd7c09a, 42, 210);
        this.camera = new THREE.PerspectiveCamera(70, 1, 0.15, 420);
        this.renderer = new THREE.WebGLRenderer({ canvas: canvas, antialias: true, alpha: false });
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
        this.sunLight.shadow.camera.far = 120;
        this.sunLight.shadow.camera.left = -40;
        this.sunLight.shadow.camera.right = 40;
        this.sunLight.shadow.camera.top = 40;
        this.sunLight.shadow.camera.bottom = -40;
        this.sunLight.shadow.bias = -0.0007;
        this.sunLight.shadow.normalBias = 0.045;
        this.scene.add(this.sunLight);
        this.scene.add(this.sunLight.target);
        this.groundMat = new THREE.MeshStandardMaterial({ color: 0xffffff, roughness: 0.94, metalness: 0.02 });
        this.wallMat = new THREE.MeshStandardMaterial({ color: 0xffffff, roughness: 0.88, metalness: 0.03, side: THREE.DoubleSide });
        this.rockMat = new THREE.MeshStandardMaterial({ color: 0xffffff, roughness: 0.9, metalness: 0.02 });
        this.loadMaps();
        this.addSky();
        var i;
        for (i = 0; i < COUNT; i++)
            this.chunks.push(this.makeChunk(i, -i * CHUNK));
        this.placeCamera();
        global.__wompCanyon = this;
    }

    Canyon.prototype.loadMaps = function () {
        var that = this;
        var loader = new THREE.TextureLoader();
        function wrap(tex, repeat) {
            tex.wrapS = THREE.RepeatWrapping;
            tex.wrapT = THREE.RepeatWrapping;
            tex.anisotropy = 8;
            tex.colorSpace = THREE.SRGBColorSpace;
            if (repeat)
                tex.repeat.set(repeat, repeat);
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
        this.sun = new THREE.Mesh(
            new THREE.SphereGeometry(7.5, 16, 12),
            new THREE.MeshBasicMaterial({ color: 0xfff4cc, fog: false })
        );
        this.sun2 = new THREE.Mesh(
            new THREE.SphereGeometry(4.2, 12, 10),
            new THREE.MeshBasicMaterial({ color: 0xffe2a0, fog: false })
        );
        this.scene.add(this.sun);
        this.scene.add(this.sun2);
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
        var zBack = zFront - CHUNK;
        var half = canyonHalf(zFront);
        var nextHalf = canyonHalf(zBack);
        var wallH = canyonHeight(zFront);
        var nextH = canyonHeight(zBack);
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
        var uv = [];
        var idx = [];
        var zSteps = 16;
        var xSteps = 12;
        var i, j, t, u, z, half, x, y, base, cx;
        for (i = 0; i <= zSteps; i++) {
            t = i / zSteps;
            z = zFront + (zBack - zFront) * t;
            half = canyonHalf(z);
            cx = pathX(z);
            for (j = 0; j <= xSteps; j++) {
                u = j / xSteps;
                x = cx - half + 2 * half * u;
                y = 0;
                pos.push(x, y, z);
                uv.push(x * 0.085, z * 0.085);
            }
        }
        for (i = 0; i < zSteps; i++) {
            for (j = 0; j < xSteps; j++) {
                base = i * (xSteps + 1) + j;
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

    function cliffProfile(side, half, height, z) {
        var pts = [];
        var n = 16;
        var i, t, y, out, prevOut;
        pts.push({ x: side * half, y: 0 });
        prevOut = 0;
        for (i = 1; i <= n; i++) {
            t = i / n;
            y = height * t;
            out = 0.8 + t * 5.2 + Math.sin(t * 7 + z * 0.08) * 0.4 + Math.sin(z * 0.19 + i) * 0.22;
            out = Math.max(prevOut + 0.12, out);
            prevOut = out;
            pts.push({ x: side * (half + out), y: y });
        }
        pts.push({ x: side * (half + prevOut + 8), y: height + 2.4 });
        pts.push({ x: side * (half + prevOut + 9), y: 0 });
        return pts;
    }

    Canyon.prototype.wallMesh = function (side, halfA, halfB, hA, hB, zFront, zBack, seed) {
        var geo = new THREE.BufferGeometry();
        var pos = [];
        var uv = [];
        var idx = [];
        var zSteps = 16;
        var i, p, t, z, half, h, profile, pt, ring, prev, a, b, c, d, cx;
        var rings = [];
        for (i = 0; i <= zSteps; i++) {
            t = i / zSteps;
            z = zFront + (zBack - zFront) * t;
            half = canyonHalf(z);
            h = canyonHeight(z);
            cx = pathX(z);
            profile = cliffProfile(side, half, h, z);
            ring = [];
            for (p = 0; p < profile.length; p++) {
                pt = profile[p];
                pos.push(cx + pt.x, pt.y, z);
                uv.push(pt.y * 0.055, z * 0.055);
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
        geo.setAttribute("uv", new THREE.Float32BufferAttribute(uv, 2));
        geo.setIndex(idx);
        geo.computeVertexNormals();
        var mesh = new THREE.Mesh(geo, this.wallMat);
        mesh.castShadow = true;
        mesh.receiveShadow = true;
        return mesh;
    };

    Canyon.prototype.addRocks = function (group, halfA, halfB, zFront, zBack, seed) {
        var n = 5 + Math.floor(hash(seed + 21) * 5);
        var i, t, half, rock, s, z, cx;
        for (i = 0; i < n; i++) {
            t = hash(seed + 30 + i);
            z = zFront + (zBack - zFront) * t;
            half = canyonHalf(z);
            s = 0.7 + hash(seed + 40 + i) * 1.9;
            cx = pathX(z);
            rock = new THREE.Mesh(new THREE.IcosahedronGeometry(s, 2), this.rockMat);
            rock.position.set(
                cx + (hash(seed + 50 + i) < 0.5 ? -1 : 1) * (half - 1.3 - hash(seed + 60 + i) * 2.1),
                s * 0.38,
                z
            );
            rock.rotation.set(hash(seed + 70 + i) * 2, hash(seed + 80 + i) * 3, hash(seed + 90 + i));
            rock.scale.set(1.15 + hash(seed + 11 + i) * 0.5, 0.62 + hash(seed + 12 + i) * 0.28, 0.95 + hash(seed + 13 + i) * 0.4);
            rock.castShadow = true;
            rock.receiveShadow = true;
            group.add(rock);
        }
    };

    Canyon.prototype.placeCamera = function () {
        var x = pathX(this.camZ);
        var bob = Math.sin(this.clock * 3.1) * 0.12;
        var lookX = pathX(this.camZ - 32);
        this.camera.position.set(x, CAM_Y + bob, this.camZ);
        this.camera.lookAt(lookX, 2.6, this.camZ - 32);
        this.sunLight.position.set(x - 26, 34, this.camZ + 8);
        this.sunLight.target.position.set(x, 0, this.camZ - 24);
        this.sunLight.target.updateMatrixWorld();
        if (this.sky)
            this.sky.position.set(x, 0, this.camZ);
        if (this.sun)
            this.sun.position.set(x - 48, 52, this.camZ - 110);
        if (this.sun2)
            this.sun2.position.set(x - 28, 40, this.camZ - 118);
    };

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
            camX: this.camera.position.x,
            half: ahead.userData.half,
            wallH: ahead.userData.wallH,
            flying: true
        };
    };

    global.WompHuntCanyon = Canyon;
})(window);
