// Tatooine Farms. Chase camera behind the T-16, all-range. Y is up.
// Heading 0 faces (0, 0, -1). Right is (1, 0, 0).
// Turn left decreases heading, so the ship and the view both yaw left.
(function (global) {
    var SPEED = 18;
    var BOOST = 42;
    var MIN_Y = 2.6;
    var MAX_Y = 52;
    var RAT_COUNT = 56;
    var RAT_SCALE = 2.55;
    var FARMER_TALL = 2.15;
    var RAT_SPEED = 13.4;
    var FLEE_SPEED = 16.2;
    var FARMER_DEFENSE = 2;
    var FARM = 480;
    var SPAN = 960;
    var DIRS = ["back", "back-left", "left", "front-left", "front", "front-right", "right", "back-right"];

    function Farms(renderer) {
        this.renderer = renderer;
        this.scene = new THREE.Scene();
        this.scene.background = new THREE.Color(0x9ec4e0);
        this.scene.fog = new THREE.Fog(0xd7c09a, 70, 340);
        this.camera = new THREE.PerspectiveCamera(72, 1, 0.15, 1400);
        this.x = 0;
        this.y = 9.6;
        this.z = 150;
        this.grace = 4;
        this.boost = 1;
        this.boostLock = false;
        this.thrusting = false;
        this.props = [];
        this.lives = 4;
        this.heading = 0;
        this.pitch = -0.06;
        this.clock = 0;
        this.hits = 0;
        this.shots = 0;
        this.shipHits = 0;
        this.lost = 0;
        this.strikes = 0;
        this.people = [];
        this.rats = [];
        this.ships = [];
        this.homes = [];
        this.destiny = null;
        this.ratTemplate = null;
        this.raycaster = new THREE.Raycaster();
        this.bolts = [];
        this.barriers = [];
        this.hullCool = 0;
        this.exploding = 0;
        this.blown = false;
        this.boomBits = [];
        this.destinyDeck = [];
        this.destinyDiscard = [];
        // Measured on the live T-16 in playerShip space. Nose is local -Z, aft is +Z.
        this.engineL = new THREE.Vector3(-0.53, 2.66, 1.98);
        this.engineR = new THREE.Vector3(0.52, 2.67, 1.98);
        this.gunL = new THREE.Vector3(-0.32, 1.90, -0.78);
        this.gunR = new THREE.Vector3(0.32, 1.90, -0.78);
        this.heavyGun = new THREE.Vector3(0, 0.82, -2.42);
        this.build();
    }

    Farms.prototype.forward = function () {
        return { x: Math.sin(this.heading), z: -Math.cos(this.heading) };
    };

    Farms.prototype.wrap = function (v) {
        while (v > FARM)
            v -= SPAN;
        while (v < -FARM)
            v += SPAN;
        return v;
    };

    Farms.prototype.wrapDelta = function (d) {
        if (d > FARM)
            d -= SPAN;
        if (d < -FARM)
            d += SPAN;
        return d;
    };

    Farms.prototype.gap = function (ax, az, bx, bz) {
        return Math.hypot(this.wrapDelta(ax - bx), this.wrapDelta(az - bz));
    };

    Farms.prototype.mark = function (obj, x, z) {
        obj.userData.lx = x;
        obj.userData.lz = z;
        this.props.push(obj);
        this.scene.add(obj);
    };

    Farms.prototype.lockSand = function () {
        var map, normal, u, v;
        if (!this.ground || !this.ground.material)
            return;
        // The plane rides with the ship so the desert can wrap. Shift the sand
        // the other way so the ripples stay nailed to the buildings.
        u = this.x * 0.085;
        v = -this.z * 0.085;
        map = this.ground.material.map;
        normal = this.ground.material.normalMap;
        if (map)
            map.offset.set(u, v);
        if (normal)
            normal.offset.set(u, v);
    };

    Farms.prototype.wrapView = function () {
        var i, obj, rat, ship;
        if (this.ground) {
            this.ground.position.x = this.x;
            this.ground.position.z = this.z;
            this.lockSand();
        }
        for (i = 0; i < this.props.length; i++) {
            obj = this.props[i];
            obj.position.x = this.x + this.wrapDelta(obj.userData.lx - this.x);
            obj.position.z = this.z + this.wrapDelta(obj.userData.lz - this.z);
        }
        for (i = 0; i < this.rats.length; i++) {
            rat = this.rats[i];
            if (!rat.body)
                continue;
            rat.body.position.x = this.x + this.wrapDelta(rat.x - this.x);
            rat.body.position.z = this.z + this.wrapDelta(rat.z - this.z);
        }
        for (i = 0; i < this.ships.length; i++) {
            ship = this.ships[i];
            if (!ship.mesh)
                continue;
            ship.mesh.position.x = this.x + this.wrapDelta(ship.x - this.x);
            ship.mesh.position.z = this.z + this.wrapDelta(ship.z - this.z);
        }
    };

    Farms.prototype.mat = function (color, rough) {
        return new THREE.MeshStandardMaterial({ color: color, roughness: rough == null ? 0.82 : rough });
    };

    Farms.prototype.addDunes = function () {
        var i, dune, shade;
        for (i = 0; i < 28; i++) {
            shade = i % 2 ? 0xd2b07a : 0xc4a06a;
            dune = new THREE.Mesh(
                new THREE.SphereGeometry(10 + (i % 5) * 3, 10, 8),
                this.mat(shade, 0.96)
            );
            dune.scale.set(1.8, 0.18 + (i % 3) * 0.05, 1.2);
            dune.position.set(((i * 73) % 700) - 350, 0.2, ((i * 47) % 700) - 350);
            this.mark(dune, dune.position.x, dune.position.z);
        }
    };

    Farms.prototype.addVaporator = function (x, z) {
        var g = new THREE.Group();
        var tower = new THREE.Mesh(new THREE.CylinderGeometry(1.1, 2.3, 22, 10), this.mat(0xe8e2d4, 0.55));
        tower.position.y = 11;
        g.add(tower);
        var band, i;
        for (i = 0; i < 3; i++) {
            band = new THREE.Mesh(new THREE.CylinderGeometry(1.45 - i * 0.08, 1.55 - i * 0.08, 0.55, 10), this.mat(0xd4a017, 0.45));
            band.position.y = 6.4 + i * 4.2;
            g.add(band);
        }
        var dish = new THREE.Mesh(new THREE.CylinderGeometry(3.4, 3.4, 0.32, 14), this.mat(0xf2efe6, 0.4));
        dish.position.y = 20.8;
        g.add(dish);
        var mast = new THREE.Mesh(new THREE.CylinderGeometry(0.16, 0.16, 4.8, 6), this.mat(0xcfc8b8, 0.4));
        mast.position.y = 23.2;
        g.add(mast);
        var tank = new THREE.Mesh(new THREE.CylinderGeometry(1.1, 1.1, 3.2, 8), this.mat(0xd9d2c4, 0.6));
        tank.position.set(2.6, 1.6, 0.4);
        g.add(tank);
        var ladder = new THREE.Mesh(new THREE.BoxGeometry(0.24, 18.4, 0.16), this.mat(0xb7b1a4, 0.5));
        ladder.position.set(-1.7, 9.6, 0);
        g.add(ladder);
        g.position.set(x, 0, z);
        this.mark(g, x, z);
        this.barriers.push({ x: x, z: z, r: 2.7, h: 22, kind: "vapor", keep: 9.2 });
    };

    Farms.prototype.addHydroponics = function (x, z) {
        var g = new THREE.Group();
        var pad = new THREE.Mesh(new THREE.CylinderGeometry(16, 17.2, 1.2, 24), this.mat(0x6d675c, 0.9));
        pad.position.y = 0.6;
        g.add(pad);
        var rim = new THREE.Mesh(new THREE.TorusGeometry(14.6, 0.32, 8, 28), this.mat(0xf0c14a, 0.35));
        rim.rotation.x = Math.PI / 2;
        rim.position.y = 1.4;
        g.add(rim);
        var i, lamp, ang;
        for (i = 0; i < 16; i++) {
            ang = (i / 16) * Math.PI * 2;
            lamp = new THREE.Mesh(new THREE.SphereGeometry(0.42, 8, 8), new THREE.MeshBasicMaterial({ color: 0xffd27a }));
            lamp.position.set(Math.cos(ang) * 14.6, 1.55, Math.sin(ang) * 14.6);
            g.add(lamp);
        }
        var tower = new THREE.Mesh(new THREE.CylinderGeometry(1.3, 2.0, 11, 10), this.mat(0xcfc6b4, 0.6));
        tower.position.y = 6.2;
        g.add(tower);
        var cap = new THREE.Mesh(new THREE.CylinderGeometry(0.7, 1.05, 2.4, 8), this.mat(0xc45a28, 0.5));
        cap.position.y = 12.4;
        g.add(cap);
        g.position.set(x, 0, z);
        this.mark(g, x, z);
        this.barriers.push({ x: x, z: z, r: 17.2, h: 13, kind: "hydro", keep: 26.4, padH: 2.4, towerR: 2.3 });
    };

    Farms.prototype.addDome = function (x, z, radius) {
        var dome = new THREE.Mesh(
            new THREE.SphereGeometry(radius, 16, 12, 0, Math.PI * 2, 0, Math.PI / 2),
            this.mat(0xd8c4a4, 0.88)
        );
        dome.position.set(x, 0, z);
        this.mark(dome, x, z);
        this.barriers.push({ x: x, z: z, r: radius, h: radius, kind: "dome", keep: radius + 8 });
        var door = new THREE.Mesh(new THREE.CylinderGeometry(radius * 0.28, radius * 0.32, 0.4, 10), this.mat(0x8a7358, 0.9));
        door.position.set(x, 0.2, z + radius * 0.72);
        this.mark(door, x, z + radius * 0.72);
    };

    Farms.prototype.addHomestead = function (x, z, salt) {
        this.homes.push({ x: x, z: z });
        this.addDome(x, z, 12);
        this.addDome(x + 18, z - 6, 7.2);
        this.addDome(x - 16, z + 5, 6);
        this.addVaporator(x + 26, z + 12);
        this.addVaporator(x - 24, z - 10);
        this.addVaporator(x + 6, z + 26);
        this.addHydroponics(x + 36, z - 22);
        var pit = new THREE.Mesh(new THREE.CylinderGeometry(5.2, 5.8, 0.8, 12), this.mat(0xb08958, 0.95));
        pit.position.set(x - 3, 0.25, z + 18);
        this.mark(pit, x - 3, z + 18);
        var i, person;
        for (i = 0; i < 4; i++) {
            person = {
                x: x + ((i % 2) * 28 - 14),
                z: z + 18 + Math.floor(i / 2) * 8,
                down: false,
                safeUntil: 0,
                heading: 0,
                home: this.homes.length - 1,
                tx: x,
                tz: z,
                wait: 0,
                closeFor: 0,
                kind: "farmer"
            };
            this.pickTarget(person, salt + i);
            this.pushOut(person, 0.35);
            this.people.push(person);
        }
    };

    Farms.prototype.clearGround = function (x, z, pad) {
        var i, wall, need;
        for (i = 0; i < this.barriers.length; i++) {
            wall = this.barriers[i];
            need = (wall.keep || wall.r) + (pad || 0);
            if (this.gap(x, z, wall.x, wall.z) < need)
                return false;
        }
        return true;
    };

    Farms.prototype.openSpot = function (home, salt) {
        var n, ang, dist, x, z;
        for (n = 0; n < 16; n++) {
            ang = ((Math.abs(salt) * 1.37) + n * 0.73) % (Math.PI * 2);
            dist = 36 + ((Math.abs(salt) + n * 5) % 6) * 3.2;
            x = home.x + Math.cos(ang) * dist;
            z = home.z + Math.sin(ang) * dist;
            if (this.clearGround(x, z, 1.5))
                return { x: x, z: z };
        }
        return { x: home.x + 42, z: home.z + 38 };
    };

    Farms.prototype.pickTarget = function (person, salt) {
        var home = this.homes[person.home];
        var spot = this.openSpot(home, salt);
        person.tx = spot.x;
        person.tz = spot.z;
    };

    Farms.prototype.arriveFromCanyon = function (heading) {
        var home = this.homes[0];
        var f;
        this.heading = heading || 0;
        f = this.forward();
        // Leave the canyon already lined up on the first homestead.
        this.x = home.x - f.x * 140;
        this.z = home.z - f.z * 140;
        this.y = 9.6;
        this.grace = 5;
    };

    Farms.prototype.build = function () {
        var sand = new THREE.TextureLoader().load("img/womp-canyon/sand.jpg");
        sand.wrapS = THREE.RepeatWrapping;
        sand.wrapT = THREE.RepeatWrapping;
        sand.repeat.set(FARM * 2 * 0.085, FARM * 2 * 0.085);
        sand.colorSpace = THREE.SRGBColorSpace;
        sand.anisotropy = 8;
        var normal = new THREE.TextureLoader().load("img/womp-canyon/sand-n.jpg");
        normal.wrapS = THREE.RepeatWrapping;
        normal.wrapT = THREE.RepeatWrapping;
        normal.repeat.set(FARM * 2 * 0.085, FARM * 2 * 0.085);
        normal.anisotropy = 8;
        var ground = new THREE.Mesh(
            new THREE.PlaneGeometry(FARM * 2, FARM * 2, 48, 48),
            new THREE.MeshStandardMaterial({
                map: sand,
                normalMap: normal,
                normalScale: new THREE.Vector2(0.55, 0.55),
                color: 0xffffff,
                roughness: 0.94,
                metalness: 0.02
            })
        );
        ground.rotation.x = -Math.PI / 2;
        ground.receiveShadow = true;
        this.ground = ground;
        this.scene.add(ground);
        this.lockSand();
        this.addDunes();
        this.scene.add(new THREE.HemisphereLight(0xe7f3ff, 0xa06a3c, 1.05));
        var sun = new THREE.DirectionalLight(0xfff1d0, 1.2);
        sun.position.set(-40, 80, -20);
        this.scene.add(sun);
        // Five homesteads, far enough apart that one pass cannot cover them all.
        this.addHomestead(0, 20, 1);
        this.addHomestead(-210, -80, 2);
        this.addHomestead(230, -60, 3);
        this.addHomestead(-80, -280, 4);
        this.addHomestead(190, -300, 5);
        // Behind the start, so a turnaround still shows a homestead.
        this.addHomestead(20, 230, 6);
        var i;
        for (i = 0; i < 4; i++) {
            this.ships.push({
                x: -120 + i * 80,
                y: 10,
                z: -180,
                heading: 0.3 + i * 0.4,
                struck: false,
                mesh: null
            });
        }
    };

    Farms.prototype.setRatTemplate = function (template) {
        var i, rat, body, person;
        this.ratTemplate = template;
        if (!template)
            return;
        for (i = 0; i < RAT_COUNT; i++) {
            body = template.clone(true);
            body.scale.setScalar(RAT_SCALE);
            person = this.people[i % this.people.length];
            rat = {
                body: body,
                x: person.x + ((i * 17) % 36) - 18,
                z: person.z + 22 + (i % 6) * 4,
                heading: 0,
                down: false,
                downAt: 0,
                gag: 0,
                target: i % this.people.length
            };
            this.pushOut(rat, 0.4);
            rat.stride = i * 0.7;
            if (global.WompHuntRatGait)
                global.WompHuntRatGait.bind(body, i);
            body.position.set(rat.x, 0, rat.z);
            this.scene.add(body);
            this.rats.push(rat);
        }
    };

    Farms.prototype.resize = function (w, h) {
        this.camera.aspect = w / Math.max(1, h);
        this.camera.updateProjectionMatrix();
    };

    Farms.prototype.step = function (dt, aimX, aimY, w, h) {
        var f = this.forward();
        var turn = ((aimX / Math.max(1, w)) - 0.5) * 1.6;
        var climb = (0.5 - (aimY / Math.max(1, h))) * 1.15;
        // Mouse right raises heading, which faces toward +X, the screen-right of heading 0.
        this.heading += turn * dt;
        this.pitch += (climb - this.pitch) * Math.min(1, dt * 3);
        this.pitch = Math.max(-0.55, Math.min(0.48, this.pitch));
        this.stepBoost(dt);
        var boosting = this.thrusting && !this.boostLock;
        var speed = boosting ? BOOST : SPEED;
        this.x = this.wrap(this.x + f.x * speed * dt);
        this.z = this.wrap(this.z + f.z * speed * dt);
        this.y += this.pitch * 18 * dt;
        this.y = Math.max(MIN_Y, Math.min(MAX_Y, this.y));
        this.clock += dt;
        this.hullCool = Math.max(0, this.hullCool - dt);
        if (this.exploding > 0) {
            this.stepExplosion(dt);
            this.wrapView();
            this.placeCamera(f, false);
            this.stepBolts(dt);
            this.renderer.render(this.scene, this.camera);
            return;
        }
        this.stepPeople(dt);
        this.stepRats(dt);
        this.stepShips(dt);
        this.stepDestiny(dt);
        this.checkRam();
        this.checkBuildings();
        this.wrapView();
        this.placeCamera(f, boosting);
        this.stepBolts(dt);
        this.renderer.render(this.scene, this.camera);
        if (this.onThrust)
            this.onThrust(boosting);
    };

    Farms.prototype.placeCamera = function (f, boosting) {
        var back = 20;
        var up = 6.1;
        // Heading 0 faces (0, 0, -1). Camera sits behind the ship on -forward.
        this.camera.position.set(this.x - f.x * back, this.y + up, this.z - f.z * back);
        this.camera.lookAt(
            this.x + f.x * 22,
            this.y + this.pitch * 12,
            this.z + f.z * 22
        );
        this.camera.fov = boosting ? 82 : 72;
        this.camera.updateProjectionMatrix();
        this.clearCamera();
        if (this.playerShip) {
            this.playerShip.position.set(this.x, this.y - 1.1, this.z);
            this.playerShip.rotation.y = -this.heading;
            this.playerShip.rotation.x = this.pitch * 0.55;
            this.playerShip.visible = !(this.exploding > 0 || this.blown);
        }
        this.paintThrusters(boosting);
        this.syncPeople();
        this.stepHullFire();
        this.stepSmoke(0.016);
    };

    Farms.prototype.clearCamera = function () {
        var i, wall, dx, dz, dist, guard;
        for (guard = 0; guard < 8; guard++) {
            var moved = false;
            for (i = 0; i < this.barriers.length; i++) {
                wall = this.barriers[i];
                dx = this.wrapDelta(this.camera.position.x - (this.x + this.wrapDelta(wall.x - this.x)));
                dz = this.wrapDelta(this.camera.position.z - (this.z + this.wrapDelta(wall.z - this.z)));
                dist = Math.sqrt(dx * dx + dz * dz);
                var rad = this.solidRadius(wall, this.camera.position.y);
                if (rad > 0 && dist < rad + 2.2) {
                    if (dist < 0.001) {
                        dx = -Math.sin(this.heading);
                        dz = Math.cos(this.heading);
                        dist = 1;
                    }
                    this.camera.position.x = this.x + this.wrapDelta(wall.x - this.x) + (dx / dist) * (rad + 2.4);
                    this.camera.position.z = this.z + this.wrapDelta(wall.z - this.z) + (dz / dist) * (rad + 2.4);
                    this.camera.position.y = Math.max(this.camera.position.y, Math.min((wall.h || 8) + 1.6, this.y + 8));
                    moved = true;
                }
            }
            if (!moved)
                break;
        }
        this.camera.lookAt(this.x + Math.sin(this.heading) * 22, this.y + this.pitch * 12, this.z - Math.cos(this.heading) * 22);
    };

    Farms.prototype.stepBoost = function (dt) {
        if (this.thrusting && !this.boostLock) {
            this.boost -= dt / 2.4;
            if (this.boost <= 0) {
                this.boost = 0;
                this.boostLock = true;
                this.thrusting = false;
            }
        } else if (this.boostLock) {
            this.boost += dt / 3.2;
            if (this.boost >= 1) {
                this.boost = 1;
                this.boostLock = false;
            }
        } else if (this.boost < 1) {
            this.boost = Math.min(1, this.boost + dt / 4.5);
        }
    };

    Farms.prototype.nearestRat = function (person) {
        var i, rat, best = null, bestD = 1e9, d;
        for (i = 0; i < this.rats.length; i++) {
            rat = this.rats[i];
            if (rat.down)
                continue;
            d = this.gap(person.x, person.z, rat.x, rat.z);
            if (d < bestD) {
                bestD = d;
                best = rat;
            }
        }
        return bestD < 42 ? best : null;
    };

    Farms.prototype.stepPeople = function (dt) {
        var i, person, dx, dz, dist, threat, speed;
        for (i = 0; i < this.people.length; i++) {
            person = this.people[i];
            if (person.down)
                continue;
            threat = this.nearestRat(person);
            if (threat) {
                dx = this.wrapDelta(person.x - threat.x);
                dz = this.wrapDelta(person.z - threat.z);
                dist = Math.sqrt(dx * dx + dz * dz) || 1;
                person.heading = Math.atan2(dx, -dz);
                speed = FLEE_SPEED;
                this.stepAround(person, dx / dist, dz / dist, speed, dt, 0.35);
                continue;
            }
            dx = person.tx - person.x;
            dz = person.tz - person.z;
            dist = Math.sqrt(dx * dx + dz * dz);
            if (dist < 1.4) {
                person.wait -= dt;
                if (person.wait <= 0) {
                    this.pickTarget(person, i + Math.floor(this.clock * 3) + 7);
                    person.wait = 0.4 + (i % 3) * 0.2;
                }
                continue;
            }
            person.heading = Math.atan2(dx, -dz);
            this.stepAround(person, dx / dist, dz / dist, 6.2, dt, 0.35);
        }
    };

    Farms.prototype.ratsLeft = function () {
        var i, n = 0;
        for (i = 0; i < this.rats.length; i++)
            if (!this.rats[i].down)
                n++;
        return n;
    };

    Farms.prototype.nearestPerson = function (rat) {
        var i, person, best = null, bestD = 1e9, d;
        for (i = 0; i < this.people.length; i++) {
            person = this.people[i];
            if (person.down)
                continue;
            d = this.gap(person.x, person.z, rat.x, rat.z);
            if (d < bestD) {
                bestD = d;
                best = i;
            }
        }
        return best;
    };

    Farms.prototype.stepDownRat = function (rat) {
        var age = this.clock - (rat.downAt || 0);
        var tip = Math.min(1, age / 0.45);
        if (!rat.body)
            return;
        if (rat.gag === 1) {
            rat.body.rotation.y += 0.4;
            rat.body.position.y = Math.sin(Math.min(1, age / 0.4) * Math.PI) * 2.2;
        } else if (rat.gag === 2) {
            rat.body.rotation.x = tip * 1.7;
            rat.body.position.y = Math.max(0, 1.1 - age * 1.6);
        } else {
            rat.body.rotation.z = tip * 1.6;
        }
        if (age > 2.4)
            rat.body.visible = false;
    };

    Farms.prototype.stepRats = function (dt) {
        var i, rat, person, dx, dz, dist;
        for (i = 0; i < this.rats.length; i++) {
            rat = this.rats[i];
            if (rat.down) {
                this.stepDownRat(rat);
                continue;
            }
            person = this.people[rat.target];
            if (!person || person.down) {
                rat.target = this.nearestPerson(rat);
                person = this.people[rat.target];
            }
            if (!person)
                continue;
            dx = this.wrapDelta(person.x - rat.x);
            dz = this.wrapDelta(person.z - rat.z);
            dist = Math.sqrt(dx * dx + dz * dz) || 1;
            if (rat.scatterUntil && this.clock < rat.scatterUntil) {
                rat.heading = Math.atan2(-dx, dz);
                this.stepAround(rat, -dx / dist, -dz / dist, 18, dt, 0.4);
                this.placeRatGait(rat, dt, 18);
                continue;
            }
            rat.heading = Math.atan2(dx, -dz);
            this.stepAround(rat, dx / dist, dz / dist, this.clock < this.grace ? 7.2 : RAT_SPEED, dt, 0.4);
            this.placeRatGait(rat, dt, this.clock < this.grace ? 7.2 : RAT_SPEED);
            dist = this.gap(rat.x, rat.z, person.x, person.z);
            if (dist < 7.2)
                rat.closeFor = (rat.closeFor || 0) + dt;
            else
                rat.closeFor = 0;
            if (this.clock >= this.grace && rat.closeFor > 0.9 && dist < 6.4 && !this.destiny && this.clock >= (person.safeUntil || 0))
                this.beginDestiny(person, rat);
        }
    };

    Farms.prototype.placeRatGait = function (rat, dt, speed) {
        var stride, plant;
        if (!rat.body)
            return;
        rat.stride = (rat.stride || 0) + dt * (11 + speed * 0.42);
        stride = rat.stride;
        plant = 0.5 - 0.5 * Math.cos(stride * 2.0);
        rat.body.position.set(rat.x, plant * 0.08, rat.z);
        // rotation.y = -heading, because +heading faces (sin h, 0, -cos h) and +rotation.y turns the other way.
        rat.body.rotation.y = -rat.heading;
        rat.body.rotation.z = Math.sin(stride) * 0.09;
        rat.body.rotation.x = Math.sin(stride * 2.0) * 0.055;
        if (global.WompHuntRatGait)
            global.WompHuntRatGait.set(rat.body, 1, stride);
    };

    Farms.prototype.stepShips = function (dt) {
        var i, ship, f;
        for (i = 0; i < this.ships.length; i++) {
            ship = this.ships[i];
            if (ship.dead)
                continue;
            ship.heading += dt * 0.12;
            f = { x: Math.sin(ship.heading), z: -Math.cos(ship.heading) };
            ship.x = this.wrap(ship.x + f.x * 18 * dt);
            ship.z = this.wrap(ship.z + f.z * 18 * dt);
            this.pushOut(ship, 1.2);
            if (ship.mesh) {
                ship.mesh.position.set(ship.x, ship.y, ship.z);
                // Same yaw as the rats: +heading faces (sin h, 0, -cos h), so rotation.y = -heading.
                ship.mesh.rotation.y = -ship.heading;
            }
        }
    };

    Farms.prototype.attachShips = function (makeShip) {
        var i;
        for (i = 0; i < this.ships.length; i++) {
            this.ships[i].mesh = makeShip();
            this.scene.add(this.ships[i].mesh);
        }
        this.playerShip = makeShip();
        this.scene.add(this.playerShip);
        this.addThrusters(this.playerShip);
    };

    Farms.prototype.makeFlame = function () {
        var group = new THREE.Group();
        var outer = new THREE.Mesh(
            new THREE.ConeGeometry(0.12, 1.85, 12),
            new THREE.MeshBasicMaterial({
                color: 0xff3a12,
                transparent: true,
                opacity: 0.84,
                blending: THREE.AdditiveBlending,
                depthWrite: false
            })
        );
        var core = new THREE.Mesh(
            new THREE.ConeGeometry(0.055, 1.25, 10),
            new THREE.MeshBasicMaterial({
                color: 0xffc56a,
                transparent: true,
                opacity: 0.96,
                blending: THREE.AdditiveBlending,
                depthWrite: false
            })
        );
        // Cone tip is +Y. Pitch so the tip trails aft (+Z) and the base sits on the nozzle.
        outer.rotation.x = Math.PI / 2;
        core.rotation.x = Math.PI / 2;
        outer.position.z = 0.92;
        core.position.z = 0.62;
        group.add(outer);
        group.add(core);
        group.visible = false;
        return group;
    };

    Farms.prototype.addThrusters = function (ship) {
        var left, right, glowL, glowR;
        this.thrusters = [];
        left = this.makeFlame();
        right = this.makeFlame();
        left.position.copy(this.engineL);
        right.position.copy(this.engineR);
        ship.add(left);
        ship.add(right);
        this.thrusters.push(left);
        this.thrusters.push(right);
        glowL = new THREE.PointLight(0xff4a18, 0, 3.2);
        glowR = new THREE.PointLight(0xff4a18, 0, 3.2);
        glowL.position.copy(this.engineL);
        glowR.position.copy(this.engineR);
        ship.add(glowL);
        ship.add(glowR);
        this.thrustLights = [glowL, glowR];
    };

    Farms.prototype.paintThrusters = function (boosting) {
        var i, pulse;
        if (!this.thrusters)
            return;
        pulse = 0.82 + Math.sin(this.clock * 32) * 0.18;
        for (i = 0; i < this.thrusters.length; i++) {
            this.thrusters[i].visible = !!boosting;
            this.thrusters[i].scale.set(1, 1, boosting ? pulse * 1.25 : 1);
        }
        if (this.thrustLights) {
            for (i = 0; i < this.thrustLights.length; i++)
                this.thrustLights[i].intensity = boosting ? 0.55 : 0;
        }
    };

    Farms.prototype.muzzleWorld = function (local) {
        var point = local.clone();
        if (this.playerShip) {
            this.playerShip.updateMatrixWorld(true);
            this.playerShip.localToWorld(point);
        }
        return point;
    };

    Farms.prototype.aimPoint = function (nx, ny) {
        var ndc = new THREE.Vector2(nx * 2 - 1, -(ny * 2 - 1));
        var hits, i, hit;
        this.raycaster.setFromCamera(ndc, this.camera);
        hits = this.raycaster.intersectObjects(this.scene.children, true);
        hit = null;
        for (i = 0; i < hits.length; i++) {
            if (this.playerShip && (hits[i].object === this.playerShip || this.playerShip.getObjectById(hits[i].object.id)))
                continue;
            if (hits[i].object.userData && hits[i].object.userData.bolt)
                continue;
            hit = hits[i];
            break;
        }
        return hit ? hit.point.clone() : this.raycaster.ray.at(180, new THREE.Vector3());
    };

    Farms.prototype.spawnBolt = function (fromLocal, aim, heavy) {
        var from = this.muzzleWorld(fromLocal);
        var mesh = new THREE.Mesh(
            new THREE.CylinderGeometry(heavy ? 0.28 : 0.12, heavy ? 0.12 : 0.06, 1, 8),
            new THREE.MeshBasicMaterial({
                color: heavy ? 0xb8ffd0 : 0xff4a2a,
                transparent: true,
                opacity: 0.95,
                blending: THREE.AdditiveBlending,
                depthTest: true,
                depthWrite: false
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

    Farms.prototype.placeBolt = function (bolt, head, tail) {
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

    Farms.prototype.stepBolts = function (dt) {
        var i, bolt, head, tail;
        for (i = this.bolts.length - 1; i >= 0; i--) {
            bolt = this.bolts[i];
            bolt.age += dt;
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
    };

    Farms.prototype.projectPoint = function (point, w, h) {
        var v = point.clone().project(this.camera);
        return { x: (v.x * 0.5 + 0.5) * w, y: (-v.y * 0.5 + 0.5) * h, z: v.z };
    };

    Farms.prototype.drawBolts = function (g, w, h) {
        var i, bolt, a, b, head, tail, x0, y0, x1, y1, fade;
        if (!this.bolts.length)
            return;
        g.lineCap = "round";
        for (i = 0; i < this.bolts.length; i++) {
            bolt = this.bolts[i];
            a = this.projectPoint(bolt.from, w, h);
            b = this.projectPoint(bolt.to, w, h);
            if (a.z < -1 || a.z > 1)
                continue;
            head = Math.min(1, bolt.age / (bolt.life * 0.72));
            tail = Math.max(0, head - (bolt.heavy ? 0.55 : 0.42));
            x0 = a.x + (b.x - a.x) * tail;
            y0 = a.y + (b.y - a.y) * tail;
            x1 = a.x + (b.x - a.x) * head;
            y1 = a.y + (b.y - a.y) * head;
            fade = Math.max(0, 1 - bolt.age / bolt.life);
            // Bolts stay in the 3D scene. No muzzle balls on the overlay.
        }
    };

    Farms.prototype.fireGuns = function (nx, ny, heavy) {
        var aim = this.aimPoint(nx, ny);
        if (heavy)
            this.spawnBolt(this.heavyGun, aim, true);
        else {
            this.spawnBolt(this.gunL, aim, false);
            this.spawnBolt(this.gunR, aim, false);
        }
        return aim;
    };

    Farms.prototype.tatooineDeck = function () {
        var P = "https://res.starwarsccg.org/cards/Premiere-Dark/large/";
        var S = "https://res.starwarsccg.org/cards/SpecialEdition-Dark/large/";
        var T = "https://res.starwarsccg.org/cards/Tatooine-Dark/large/";
        var J = "https://res.starwarsccg.org/cards/JabbasPalace-Dark/large/";
        var A = "https://res.starwarsccg.org/cards/ANewHope-Dark/large/";
        return [
            { name: "Tatooine", destiny: 0, url: P + "tatooine.gif" },
            { name: "Tatooine: Cantina", destiny: 0, url: P + "tatooinecantina.gif" },
            { name: "Tatooine: Docking Bay 94", destiny: 0, url: P + "tatooinedockingbay94.gif" },
            { name: "Tatooine: Jawa Camp", destiny: 0, url: P + "tatooinejawacamp.gif" },
            { name: "Tatooine: Jundland Wastes", destiny: 0, url: P + "tatooinejundlandwastes.gif" },
            { name: "Tatooine: Lars' Moisture Farm", destiny: 0, url: P + "tatooinelarsmoisturefarm.gif" },
            { name: "Tatooine: Mos Eisley", destiny: 0, url: P + "tatooinemoseisley.gif" },
            { name: "Tatooine: Jawa Canyon", destiny: 0, url: S + "tatooinejawacanyon.gif" },
            { name: "Tatooine: Krayt Dragon Pass", destiny: 0, url: S + "tatooinekraytdragonpass.gif" },
            { name: "Desert", destiny: 0, url: S + "desert.gif" },
            { name: "Tatooine: Desert Landing Site", destiny: 0, url: T + "tatooinedesertlandingsite.gif" },
            { name: "Tatooine: Mos Espa", destiny: 0, url: T + "tatooinemosespa.gif" },
            { name: "Tatooine: Podrace Arena", destiny: 0, url: T + "tatooinepodracearena.gif" },
            { name: "Jabba's Palace: Audience Chamber", destiny: 0, url: J + "jabbaspalaceaudiencechamber.gif" },
            { name: "Tatooine: Desert", destiny: 0, url: J + "tatooinedesert.gif" },
            { name: "Tatooine: Great Pit Of Carkoon", destiny: 0, url: J + "tatooinegreatpitofcarkoon.gif" },
            { name: "Bib Fortuna", destiny: 1, url: J + "bibfortuna.gif" },
            { name: "Ephant Mon", destiny: 1, url: J + "ephantmon.gif" },
            { name: "Jabba The Hutt", destiny: 1, url: J + "jabbathehutt.gif" },
            { name: "EV-9D9", destiny: 1, url: J + "ev9d9.gif" },
            { name: "Bane Malar", destiny: 1, url: J + "banemalar.gif" },
            { name: "Krayt Dragon", destiny: 1, url: S + "kraytdragon.gif" },
            { name: "Dune Walker", destiny: 1, url: S + "dunewalker.gif" },
            { name: "Iasa, The Traitor Of Jawa Canyon", destiny: 1, url: S + "iasathetraitorofjawacanyon.gif" },
            { name: "Jabba", destiny: 1, url: S + "jabba.gif" },
            { name: "Boelo", destiny: 1, url: S + "boelo.gif" },
            { name: "Djas Puhr", destiny: 1, url: P + "djaspuhr.gif" },
            { name: "Stormtrooper", destiny: 1, url: P + "stormtrooper.gif" },
            { name: "Dathcha", destiny: 2, url: P + "dathcha.gif" },
            { name: "Tusken Raider", destiny: 2, url: P + "tuskenraider.gif" },
            { name: "Sandcrawler", destiny: 2, url: P + "sandcrawler.gif" },
            { name: "Sarlacc", destiny: 2, url: S + "sarlacc.gif" },
            { name: "Gamorrean Guard", destiny: 2, url: J + "gamorreanguard.gif" },
            { name: "Barada", destiny: 2, url: J + "barada.gif" },
            { name: "Skiff", destiny: 2, url: J + "skiff.gif" },
            { name: "Gragra", destiny: 2, url: T + "gragra.gif" },
            { name: "Umpass-stay", destiny: 2, url: S + "umpassstay.gif" },
            { name: "Wittin's Sandcrawler", destiny: 2, url: S + "wittinssandcrawler.gif" },
            { name: "Weequay Marksman", destiny: 2, url: J + "weequaymarksman.gif" },
            { name: "Kithaba", destiny: 2, url: J + "kithaba.gif" },
            { name: "Gailid", destiny: 2, url: J + "gailid.gif" },
            { name: "Giran", destiny: 2, url: J + "giran.gif" },
            { name: "Jawa", destiny: 3, url: P + "jawa.gif" },
            { name: "Bantha", destiny: 3, url: P + "bantha.gif" },
            { name: "Jawa Pack", destiny: 3, url: P + "jawapack.gif" },
            { name: "Gravel Storm", destiny: 3, url: P + "gravelstorm.gif" },
            { name: "Sandtrooper", destiny: 3, url: S + "sandtrooper.gif" },
            { name: "Nebit", destiny: 3, url: S + "nebit.gif" },
            { name: "Nikto", destiny: 3, url: J + "nikto.gif" },
            { name: "Malakili", destiny: 3, url: J + "malakili.gif" },
            { name: "Jabba's Sail Barge", destiny: 3, url: J + "jabbassailbarge.gif" },
            { name: "Krayt Dragon Bones", destiny: 3, url: A + "kraytdragonbones.gif" },
            { name: "Gaderffii Stick", destiny: 4, url: P + "gaderffiistick.gif" },
            { name: "Utinni!", destiny: 4, url: P + "utinni.gif" },
            { name: "Sandwhirl", destiny: 4, url: J + "sandwhirl.gif" },
            { name: "Tatooine Occupation", destiny: 4, url: S + "tatooineoccupation.gif" },
            { name: "Womp Rat", destiny: 5, url: S + "womprat.gif" },
            { name: "Womp Rat", destiny: 5, url: S + "womprat.gif" },
            { name: "Womp Rat", destiny: 5, url: S + "womprat.gif" },
            { name: "Caller", destiny: 6, url: P + "caller.gif" }
        ];
    };

    Farms.prototype.shuffleDeck = function (deck) {
        var i, j, swap;
        for (i = deck.length - 1; i > 0; i--) {
            j = Math.floor(Math.random() * (i + 1));
            swap = deck[i];
            deck[i] = deck[j];
            deck[j] = swap;
        }
        return deck;
    };

    Farms.prototype.drawDestinyCard = function () {
        var card;
        if (!this.destinyDeck.length) {
            this.destinyDeck = this.shuffleDeck(this.destinyDiscard.length ? this.destinyDiscard : this.tatooineDeck());
            this.destinyDiscard = [];
        }
        card = this.destinyDeck.pop();
        this.destinyDiscard.push(card);
        return card;
    };

    Farms.prototype.beginDestiny = function (person, rat) {
        var card = this.drawDestinyCard();
        this.destiny = {
            person: person,
            rat: rat,
            destiny: card.destiny,
            card: card,
            t: 0,
            phase: "back",
            ferocity: card.destiny,
            power: FARMER_DEFENSE
        };
    };

    Farms.prototype.stepDestiny = function (dt) {
        var d = this.destiny, i, rat, n = 0;
        if (!d)
            return;
        d.t += dt;
        if (!d.rat || d.rat.down) {
            this.destiny = null;
            return;
        }
        if (d.t > 0.7)
            d.phase = "flip";
        if (d.t > 1.2)
            d.phase = "show";
        if (d.t > 1.2 && !d.resolved) {
            d.resolved = true;
            for (i = 0; i < this.rats.length; i++) {
                rat = this.rats[i];
                if (rat.down)
                    continue;
                if (this.gap(rat.x, rat.z, d.person.x, d.person.z) < 8)
                    n++;
            }
            d.ferocity = d.destiny + Math.min(2, Math.max(0, n - 1));
            if (d.ferocity > d.power && !d.person.down) {
                d.person.down = true;
                this.lost++;
            } else if (!d.person.down) {
                d.person.safeUntil = this.clock + 4.2;
                this.scatterRats(d.person);
            }
        }
        if (d.t > 2.8)
            this.destiny = null;
    };

    Farms.prototype.knockBack = function (rat, person) {
        var dx, dz, dist;
        if (!rat || rat.down || !person)
            return;
        dx = this.wrapDelta(rat.x - person.x);
        dz = this.wrapDelta(rat.z - person.z);
        dist = Math.sqrt(dx * dx + dz * dz) || 1;
        rat.x = this.wrap(person.x + (dx / dist) * 28);
        rat.z = this.wrap(person.z + (dz / dist) * 28);
        this.pushOut(rat, 0.4);
        rat.scatterUntil = this.clock + 2.6;
        rat.closeFor = 0;
        rat.body.position.set(rat.x, 0, rat.z);
        if (global.WompHuntRatGait)
            global.WompHuntRatGait.set(rat.body, 1, rat.stride || 0);
    };

    Farms.prototype.scatterRats = function (person) {
        var i, rat;
        for (i = 0; i < this.rats.length; i++) {
            rat = this.rats[i];
            if (rat.down)
                continue;
            if (this.gap(rat.x, rat.z, person.x, person.z) < 22)
                this.knockBack(rat, person);
        }
    };

    Farms.prototype.checkRam = function () {
        var i, person, ship, gap;
        for (i = 0; i < this.people.length; i++) {
            person = this.people[i];
            if (person.down)
                continue;
            if (this.clock >= this.grace && this.gap(person.x, person.z, this.x, this.z) < 4.5 && this.y < 6.2) {
                person.down = true;
                this.lost++;
            }
        }
        for (i = 0; i < this.ships.length; i++) {
            ship = this.ships[i];
            if (ship.dead)
                continue;
            gap = this.gap(ship.x, ship.z, this.x, this.z);
            if (gap < 6 && Math.abs(ship.y - this.y) < 4) {
                if (!ship.struck) {
                    ship.struck = true;
                    this.hitHull();
                }
            } else if (gap > 12) {
                ship.struck = false;
            }
            var fx = Math.sin(ship.heading), fz = -Math.cos(ship.heading);
            var px = this.wrapDelta(this.x - ship.x), pz = this.wrapDelta(this.z - ship.z);
            if (gap < 42 && gap > 10 && (px * fx + pz * fz) > 0 && this.clock >= (ship.shotAt || 0) && this.clock >= this.grace) {
                ship.shotAt = this.clock + 3.6 + (i % 3) * 0.5;
                this.spawnEnemyBolt(ship);
                this.hitHull();
            }
        }
    };

    Farms.prototype.solidRadius = function (wall, y) {
        var yy;
        if (wall.kind === "dome") {
            if (y >= wall.r + 0.35)
                return 0;
            yy = Math.max(0, y);
            if (yy >= wall.r)
                return 0;
            return Math.sqrt(wall.r * wall.r - yy * yy);
        }
        if (wall.kind === "hydro") {
            if (y < (wall.padH || 2.4))
                return wall.r;
            if (y < wall.h)
                return wall.towerR || 2.3;
            return 0;
        }
        if (y > wall.h + 1.4)
            return 0;
        if (y >= 19.4)
            return 3.6;
        return wall.r;
    };

    Farms.prototype.blocked = function (x, z, pad) {
        return !this.clearGround(x, z, pad);
    };

    Farms.prototype.blockingWall = function (x, z, pad) {
        var i, wall, best = null, bestD = 1e9, d, need;
        for (i = 0; i < this.barriers.length; i++) {
            wall = this.barriers[i];
            need = (wall.keep || wall.r) + (pad || 0);
            d = this.gap(x, z, wall.x, wall.z);
            if (d < need && d < bestD) {
                bestD = d;
                best = wall;
            }
        }
        return best;
    };

    Farms.prototype.stepAround = function (body, dirX, dirZ, speed, dt, pad) {
        var step = speed * dt;
        var fromX = body.x, fromZ = body.z;
        var tx = this.wrap(body.x + dirX * step);
        var tz = this.wrap(body.z + dirZ * step);
        var wall, dx, dz, dist, rx, rz, t1x, t1z, side, nx, nz, len, moved, progress;
        if (!this.blocked(tx, tz, pad)) {
            body.x = tx;
            body.z = tz;
            body.heading = Math.atan2(dirX, -dirZ);
            body.stuckFor = 0;
            return;
        }
        wall = this.blockingWall(tx, tz, pad) || this.blockingWall(body.x, body.z, pad + 1.2);
        if (!wall) {
            this.pushOut(body, pad);
            return;
        }
        dx = this.wrapDelta(body.x - wall.x);
        dz = this.wrapDelta(body.z - wall.z);
        dist = Math.sqrt(dx * dx + dz * dz) || 1;
        rx = dx / dist;
        rz = dz / dist;
        t1x = -rz;
        t1z = rx;
        side = body.avoidSide || ((t1x * dirX + t1z * dirZ) >= 0 ? 1 : -1);
        nx = t1x * side + rx * 0.22;
        nz = t1z * side + rz * 0.22;
        len = Math.sqrt(nx * nx + nz * nz) || 1;
        nx /= len;
        nz /= len;
        body.x = this.wrap(body.x + nx * step);
        body.z = this.wrap(body.z + nz * step);
        this.pushOut(body, pad);
        body.heading = Math.atan2(nx, -nz);
        moved = Math.hypot(this.wrapDelta(body.x - fromX), this.wrapDelta(body.z - fromZ));
        progress = this.wrapDelta(body.x - fromX) * dirX + this.wrapDelta(body.z - fromZ) * dirZ;
        if (moved < step * 0.2 || progress < -step * 0.4) {
            body.stuckFor = (body.stuckFor || 0) + dt;
            if (body.stuckFor > 0.45) {
                body.avoidSide = -side;
                body.stuckFor = 0;
            }
        } else {
            body.stuckFor = 0;
            body.avoidSide = side;
        }
    };

    Farms.prototype.pushOut = function (body, pad) {
        var i, wall, dx, dz, dist, need, guard;
        for (guard = 0; guard < 4; guard++) {
            var moved = false;
            for (i = 0; i < this.barriers.length; i++) {
                wall = this.barriers[i];
                dx = this.wrapDelta(body.x - wall.x);
                dz = this.wrapDelta(body.z - wall.z);
                dist = Math.sqrt(dx * dx + dz * dz);
                need = (wall.keep || wall.r) + (pad || 0);
                if (dist < need) {
                    if (dist < 0.001) {
                        dx = 1;
                        dz = 0;
                        dist = 1;
                    }
                    body.x = this.wrap(wall.x + (dx / dist) * need);
                    body.z = this.wrap(wall.z + (dz / dist) * need);
                    moved = true;
                }
            }
            if (!moved)
                break;
        }
    };

    Farms.prototype.checkBuildings = function () {
        var i, wall, dx, dz, dist, rad, hull;
        if (this.exploding > 0)
            return;
        hull = 2.25;
        for (i = 0; i < this.barriers.length; i++) {
            wall = this.barriers[i];
            rad = this.solidRadius(wall, this.y);
            if (rad <= 0)
                continue;
            dx = this.wrapDelta(this.x - wall.x);
            dz = this.wrapDelta(this.z - wall.z);
            dist = Math.sqrt(dx * dx + dz * dz);
            if (dist < rad + hull) {
                if (dist < 0.001) {
                    dx = Math.sin(this.heading);
                    dz = -Math.cos(this.heading);
                    dist = 1;
                }
                this.x = this.wrap(wall.x + (dx / dist) * (rad + hull + 0.2));
                this.z = this.wrap(wall.z + (dz / dist) * (rad + hull + 0.2));
                this.hitHull();
                return;
            }
        }
    };

    Farms.prototype.hitHull = function () {
        if (this.hullCool > 0 || this.exploding > 0)
            return;
        this.hullCool = 1.1;
        this.strikes++;
        this.showHullFire();
        this.spawnSmoke(this.x, this.y, this.z);
        if (this.onHull)
            this.onHull(this.strikes);
        if (this.strikes >= 3)
            this.beginExplosion();
    };

    Farms.prototype.showHullFire = function () {
        var fire, flame, i, colors;
        if (this.hullFire || !this.playerShip)
            return;
        fire = new THREE.Group();
        colors = [0xff6a18, 0xffc14a, 0xff3a10];
        for (i = 0; i < 3; i++) {
            flame = new THREE.Mesh(
                new THREE.ConeGeometry(0.28 + i * 0.06, 0.9 + i * 0.15, 6),
                new THREE.MeshBasicMaterial({ color: colors[i], transparent: true, opacity: 0.88 })
            );
            flame.position.set((i - 1) * 0.22, 1.15 + i * 0.08, 1.55);
            flame.rotation.x = Math.PI;
            fire.add(flame);
        }
        this.playerShip.add(fire);
        this.hullFire = fire;
    };

    Farms.prototype.stepHullFire = function () {
        var i, flame, pulse;
        if (!this.hullFire)
            return;
        this.hullFire.visible = !(this.exploding > 0 || this.blown);
        pulse = 0.85 + Math.sin(this.clock * 18) * 0.15;
        for (i = 0; i < this.hullFire.children.length; i++) {
            flame = this.hullFire.children[i];
            flame.scale.set(pulse, 0.8 + ((i + this.clock * 9) % 1) * 0.45, pulse);
        }
    };

    Farms.prototype.spawnSmoke = function (x, y, z) {
        var i, puff;
        if (!this.smoke)
            this.smoke = [];
        for (i = 0; i < 5; i++) {
            puff = new THREE.Mesh(
                new THREE.SphereGeometry(0.7 + i * 0.15, 8, 8),
                new THREE.MeshBasicMaterial({ color: i % 2 ? 0x6a6258 : 0xff8a3a, transparent: true, opacity: 0.7 })
            );
            puff.position.set(x + (Math.random() - 0.5) * 2, y + 0.4, z + (Math.random() - 0.5) * 2);
            puff.userData.life = 0.7;
            this.scene.add(puff);
            this.smoke.push(puff);
        }
    };

    Farms.prototype.stepSmoke = function (dt) {
        var i, puff;
        if (!this.smoke)
            return;
        for (i = this.smoke.length - 1; i >= 0; i--) {
            puff = this.smoke[i];
            puff.userData.life -= dt;
            puff.position.y += dt * 2.4;
            puff.scale.multiplyScalar(1 + dt * 1.6);
            puff.material.opacity = Math.max(0, puff.userData.life);
            if (puff.userData.life <= 0) {
                this.scene.remove(puff);
                puff.geometry.dispose();
                puff.material.dispose();
                this.smoke.splice(i, 1);
            }
        }
    };

    Farms.prototype.spawnEnemyBolt = function (ship) {
        var from = new THREE.Vector3(
            this.x + this.wrapDelta(ship.x - this.x),
            ship.y,
            this.z + this.wrapDelta(ship.z - this.z)
        );
        var to = new THREE.Vector3(this.x, this.y, this.z);
        var mesh = new THREE.Mesh(
            new THREE.CylinderGeometry(0.1, 0.05, 1, 8),
            new THREE.MeshBasicMaterial({ color: 0xff5533, transparent: true, opacity: 0.95, depthTest: true, depthWrite: false })
        );
        mesh.userData.bolt = true;
        this.scene.add(mesh);
        this.bolts.push({ mesh: mesh, from: from, to: to, age: 0, life: 0.28, heavy: false });
        this.placeBolt(this.bolts[this.bolts.length - 1], 0.2, 0);
    };

    Farms.prototype.downShip = function (ship) {
        ship.dead = true;
        if (ship.mesh) {
            this.spawnSmoke(ship.mesh.position.x, ship.y, ship.mesh.position.z);
            ship.mesh.visible = false;
        }
    };

    Farms.prototype.beginExplosion = function () {
        var i, bit;
        if (this.exploding > 0)
            return;
        this.exploding = 0.01;
        if (this.playerShip)
            this.playerShip.visible = false;
        for (i = 0; i < 18; i++) {
            bit = new THREE.Mesh(
                new THREE.SphereGeometry(0.55 + (i % 4) * 0.25, 8, 8),
                new THREE.MeshBasicMaterial({
                    color: i % 2 ? 0xff6a22 : 0xffd27a,
                    transparent: true,
                    opacity: 0.95
                })
            );
            bit.position.set(this.x, this.y, this.z);
            bit.userData.vx = (Math.random() - 0.5) * 28;
            bit.userData.vy = 6 + Math.random() * 16;
            bit.userData.vz = (Math.random() - 0.5) * 28;
            this.scene.add(bit);
            this.boomBits.push(bit);
        }
        if (this.onBoom)
            this.onBoom();
    };

    Farms.prototype.stepExplosion = function (dt) {
        var i, bit;
        this.exploding += dt;
        for (i = 0; i < this.boomBits.length; i++) {
            bit = this.boomBits[i];
            bit.position.x += bit.userData.vx * dt;
            bit.position.y += bit.userData.vy * dt;
            bit.position.z += bit.userData.vz * dt;
            bit.userData.vy -= 18 * dt;
            bit.scale.multiplyScalar(1 + dt * 1.8);
            bit.material.opacity = Math.max(0, 1 - this.exploding / 1.35);
        }
        if (this.exploding > 1.35)
            this.blown = true;
    };

    Farms.prototype.shoot = function (nx, ny, heavy) {
        var ndc = new THREE.Vector2(nx * 2 - 1, -(ny * 2 - 1));
        var i, hit, person, ship, reach;
        this.shots += 1;
        this.fireGuns(nx, ny, !!heavy);
        this.raycaster.setFromCamera(ndc, this.camera);
        reach = heavy ? 0.07 : 0.045;
        for (i = 0; i < this.rats.length; i++) {
            if (this.rats[i].down)
                continue;
            hit = this.raycaster.intersectObject(this.rats[i].body, true);
            if (hit.length || this.screenHit(this.rats[i].x, 1.2, this.rats[i].z, nx, ny, reach)) {
                this.rats[i].down = true;
                this.rats[i].downAt = this.clock;
                this.rats[i].gag = Math.floor(Math.random() * 4);
                this.hits++;
                if (this.onKill)
                    this.onKill();
                if (this.destiny && this.destiny.rat === this.rats[i])
                    this.destiny = null;
                return "rat";
            }
        }
        for (i = 0; i < this.people.length; i++) {
            person = this.people[i];
            if (person.down)
                continue;
            if (this.screenHit(person.x, 1.4, person.z, nx, ny, reach)) {
                if (this.clock >= this.grace) {
                    person.down = true;
                    this.lost++;
                }
                return "person";
            }
        }
        for (i = 0; i < this.ships.length; i++) {
            ship = this.ships[i];
            if (ship.dead)
                continue;
            if (this.screenHit(ship.x, ship.y, ship.z, nx, ny, reach)) {
                ship.hits = (ship.hits || 0) + (heavy ? 2 : 1);
                this.spawnSmoke(
                    this.x + this.wrapDelta(ship.x - this.x),
                    ship.y,
                    this.z + this.wrapDelta(ship.z - this.z)
                );
                if (ship.hits >= 3)
                    this.downShip(ship);
                this.shipHits += 1;
                return "ship";
            }
        }
        return "miss";
    };

    Farms.prototype.shootHeavy = function (nx, ny) {
        return this.shoot(nx, ny, true);
    };

    Farms.prototype.screenHit = function (x, y, z, nx, ny, reach) {
        var v = new THREE.Vector3(this.x + this.wrapDelta(x - this.x), y, this.z + this.wrapDelta(z - this.z)).project(this.camera);
        if (v.z < -1 || v.z > 1)
            return false;
        var sx = v.x * 0.5 + 0.5;
        var sy = -v.y * 0.5 + 0.5;
        return Math.hypot(sx - nx, sy - ny) < (reach || 0.045);
    };

    Farms.prototype.farmerTexture = function (url, img) {
        var tex;
        if (!this.farmerMaps)
            this.farmerMaps = {};
        tex = this.farmerMaps[url];
        if (tex)
            return tex;
        tex = new THREE.Texture(img);
        tex.needsUpdate = true;
        tex.colorSpace = THREE.SRGBColorSpace;
        tex.generateMipmaps = false;
        tex.minFilter = THREE.LinearFilter;
        tex.magFilter = THREE.LinearFilter;
        tex.premultiplyAlpha = false;
        this.farmerMaps[url] = tex;
        return tex;
    };

    Farms.prototype.facingDir = function (person) {
        // Camera heading 0 looks toward -Z. A farmer walking the same way shows his back.
        var rel = person.heading - this.heading;
        while (rel > Math.PI)
            rel -= Math.PI * 2;
        while (rel < -Math.PI)
            rel += Math.PI * 2;
        var slot = Math.round(rel / (Math.PI / 4));
        if (slot < 0)
            slot += 8;
        return DIRS[slot % 8];
    };

    Farms.prototype.drawPeople = function (g, w, h, scene) {
        this.peopleScene = scene;
        this.syncPeople();
    };

    Farms.prototype.syncPeople = function () {
        var i, person, dir, frame, url, rec, tex;
        var scene = this.peopleScene || (window.wompHunt && window.wompHunt.scene);
        if (!scene)
            return;
        for (i = 0; i < this.people.length; i++) {
            person = this.people[i];
            dir = person.down ? "front" : this.facingDir(person);
            frame = person.down ? "hit-11" : ("walk-" + ("0" + (Math.floor(this.clock * 10 + i) % 12)).slice(-2));
            url = "img/womp-farmer/" + dir + "/" + frame + ".png?v=clean2";
            rec = scene.images[url];
            if (!rec) {
                scene.load(url);
                rec = scene.images[url];
            }
            if (!person.sprite) {
                person.sprite = new THREE.Sprite(new THREE.SpriteMaterial({ transparent: true, depthTest: true }));
                this.scene.add(person.sprite);
            }
            if (rec && rec.ready && person.sprite.userData.url !== url) {
                tex = this.farmerTexture(url, rec.img);
                person.sprite.material.map = tex;
                person.sprite.material.needsUpdate = true;
                person.sprite.userData.url = url;
            }
            person.sprite.position.set(
                this.x + this.wrapDelta(person.x - this.x),
                FARMER_TALL * 0.5,
                this.z + this.wrapDelta(person.z - this.z)
            );
            person.sprite.scale.set(FARMER_TALL * 0.56, FARMER_TALL, 1);
            person.sprite.material.opacity = person.down ? 0.55 : 1;
            person.sprite.visible = true;
        }
    };

    Farms.prototype.drawMap = function (g, w) {
        var narrow = w < 540;
        var r = narrow ? 42 : 52;
        var cx = w - r - 14, cy = narrow ? 102 : 108, i, px, py;
        g.fillStyle = "rgba(12, 8, 5, 0.62)";
        g.beginPath();
        g.arc(cx, cy, r, 0, Math.PI * 2);
        g.fill();
        g.strokeStyle = "#e6c27a";
        g.stroke();
        function plot(x, z, color, size) {
            px = cx + (x / FARM) * (r - 8);
            py = cy + (z / FARM) * (r - 8);
            g.fillStyle = color;
            g.fillRect(px - size, py - size, size * 2, size * 2);
        }
        for (i = 0; i < this.homes.length; i++)
            plot(this.homes[i].x, this.homes[i].z, "#e6c27a", 3);
        for (i = 0; i < this.people.length; i++)
            if (!this.people[i].down)
                plot(this.people[i].x, this.people[i].z, "#7ec8ff", 2);
        for (i = 0; i < this.rats.length; i++)
            if (!this.rats[i].down)
                plot(this.rats[i].x, this.rats[i].z, "#ff5a3c", 2);
        for (i = 0; i < this.ships.length; i++)
            plot(this.ships[i].x, this.ships[i].z, "#f6ead4", 2);
        plot(this.x, this.z, "#7CFF6B", 3);
        var ang = this.heading;
        g.save();
        g.translate(cx + (this.x / FARM) * (r - 8), cy + (this.z / FARM) * (r - 8));
        g.rotate(ang);
        g.fillStyle = "#7CFF6B";
        g.beginPath();
        g.moveTo(0, -9);
        g.lineTo(5, 6);
        g.lineTo(-5, 6);
        g.closePath();
        g.fill();
        g.restore();
    };

    global.WompHuntFarms = Farms;
})(window);
