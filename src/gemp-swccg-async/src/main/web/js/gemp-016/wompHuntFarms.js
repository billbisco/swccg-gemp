// Tatooine Farms. First person, all-range. Y is up.
// Heading 0 faces (0, 0, -1). Right is (1, 0, 0).
// Turn left decreases heading, so the ship and the view both yaw left.
(function (global) {
    var SPEED = 16;
    var BOOST = 28;
    var MIN_Y = 2.6;
    var MAX_Y = 52;
    var RAT_COUNT = 88;
    var RAT_SPEED = 13.4;
    var FLEE_SPEED = 8.4;
    var FARM = 480;
    var SPAN = 960;
    var DIRS = ["back", "back-left", "left", "front-left", "front", "front-right", "right", "back-right"];

    function Farms(renderer) {
        this.renderer = renderer;
        this.scene = new THREE.Scene();
        this.scene.background = new THREE.Color(0xe7c48a);
        this.scene.fog = null;
        this.camera = new THREE.PerspectiveCamera(72, 1, 0.15, 1400);
        this.x = 0;
        this.y = 12;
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
        this.lost = 0;
        this.strikes = 0;
        this.people = [];
        this.rats = [];
        this.ships = [];
        this.homes = [];
        this.destiny = null;
        this.ratTemplate = null;
        this.raycaster = new THREE.Raycaster();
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

    Farms.prototype.wrapView = function () {
        var i, obj, rat, ship;
        if (this.ground) {
            this.ground.position.x = this.x;
            this.ground.position.z = this.z;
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
            shade = i % 2 ? 0xc4924e : 0xb78345;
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
    };

    Farms.prototype.addDome = function (x, z, radius) {
        var dome = new THREE.Mesh(
            new THREE.SphereGeometry(radius, 16, 12, 0, Math.PI * 2, 0, Math.PI / 2),
            this.mat(0xd8c4a4, 0.88)
        );
        dome.position.set(x, 0, z);
        this.mark(dome, x, z);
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
                x: x + ((i % 2) * 10 - 5),
                z: z + (Math.floor(i / 2) * 10 - 4),
                down: false,
                safeUntil: 0,
                heading: 0,
                home: this.homes.length - 1,
                tx: x,
                tz: z,
                wait: 0,
                kind: "farmer"
            };
            this.pickTarget(person, salt + i);
            this.people.push(person);
        }
    };

    Farms.prototype.pickTarget = function (person, salt) {
        var home = this.homes[person.home];
        var spots = [
            { x: home.x + 26, z: home.z + 12 },
            { x: home.x - 24, z: home.z - 10 },
            { x: home.x + 6, z: home.z + 26 },
            { x: home.x + 36, z: home.z - 22 },
            { x: home.x, z: home.z },
            { x: home.x + 11, z: home.z - 4 }
        ];
        var spot = spots[Math.abs(salt) % spots.length];
        person.tx = spot.x + ((salt * 3) % 5) - 2;
        person.tz = spot.z + ((salt * 5) % 5) - 2;
    };

    Farms.prototype.build = function () {
        var sand = new THREE.TextureLoader().load("img/womp-canyon/sand.jpg");
        sand.wrapS = THREE.RepeatWrapping;
        sand.wrapT = THREE.RepeatWrapping;
        sand.repeat.set(36, 36);
        sand.encoding = THREE.sRGBEncoding;
        var bump = new THREE.TextureLoader().load("img/womp-canyon/sand-n.jpg");
        bump.wrapS = THREE.RepeatWrapping;
        bump.wrapT = THREE.RepeatWrapping;
        bump.repeat.set(36, 36);
        var ground = new THREE.Mesh(
            new THREE.PlaneGeometry(FARM * 2, FARM * 2, 48, 48),
            new THREE.MeshStandardMaterial({ map: sand, bumpMap: bump, bumpScale: 1.4, color: 0xe0b06a, roughness: 0.92 })
        );
        ground.rotation.x = -Math.PI / 2;
        this.ground = ground;
        this.scene.add(ground);
        this.addDunes();
        this.scene.add(new THREE.HemisphereLight(0xffe2b0, 0x8a5a32, 0.9));
        var sun = new THREE.DirectionalLight(0xfff1d2, 0.95);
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
            body.scale.setScalar(6.2);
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
        var speed = this.thrusting && !this.boostLock ? BOOST : SPEED;
        this.x = this.wrap(this.x + f.x * speed * dt);
        this.z = this.wrap(this.z + f.z * speed * dt);
        this.y += this.pitch * 18 * dt;
        this.y = Math.max(MIN_Y, Math.min(MAX_Y, this.y));
        this.clock += dt;
        this.stepPeople(dt);
        this.stepRats(dt);
        this.stepShips(dt);
        this.stepDestiny(dt);
        this.checkRam();
        this.wrapView();
        this.camera.position.set(this.x, this.y, this.z);
        this.camera.lookAt(
            this.x + f.x * 20,
            this.y + this.pitch * 16,
            this.z + f.z * 20
        );
        this.renderer.render(this.scene, this.camera);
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
                person.x = this.wrap(person.x + (dx / dist) * speed * dt);
                person.z = this.wrap(person.z + (dz / dist) * speed * dt);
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
            person.x = this.wrap(person.x + (dx / dist) * 6.2 * dt);
            person.z = this.wrap(person.z + (dz / dist) * 6.2 * dt);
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
            rat.heading = Math.atan2(dx, -dz);
            rat.x = this.wrap(rat.x + (dx / dist) * (this.clock < this.grace ? 7.2 : RAT_SPEED) * dt);
            rat.z = this.wrap(rat.z + (dz / dist) * (this.clock < this.grace ? 7.2 : RAT_SPEED) * dt);
            rat.body.position.set(rat.x, rat.body.position.y, rat.z);
            // rotation.y = -heading, because +heading faces (sin h, 0, -cos h) and +rotation.y turns the other way.
            rat.body.rotation.y = -rat.heading;
            if (this.clock >= this.grace && dist < 5.4 && !this.destiny && this.clock >= (person.safeUntil || 0))
                this.beginDestiny(person, rat);
        }
    };

    Farms.prototype.stepShips = function (dt) {
        var i, ship, f;
        for (i = 0; i < this.ships.length; i++) {
            ship = this.ships[i];
            ship.heading += dt * 0.12;
            f = { x: Math.sin(ship.heading), z: -Math.cos(ship.heading) };
            ship.x = this.wrap(ship.x + f.x * 18 * dt);
            ship.z = this.wrap(ship.z + f.z * 18 * dt);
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
    };

    Farms.prototype.drawDestinyCard = function (destiny) {
        var deck = [
            { name: "Tatooine: Jawa Canyon", destiny: 0, url: "https://res.starwarsccg.org/cards/SpecialEdition-Dark/large/tatooinejawacanyon.gif" },
            { name: "Krayt Dragon", destiny: 1, url: "https://res.starwarsccg.org/cards/SpecialEdition-Dark/large/kraytdragon.gif" },
            { name: "Sarlacc", destiny: 2, url: "https://res.starwarsccg.org/cards/SecondAnthology-Dark/large/sarlacc.gif" },
            { name: "Jawa", destiny: 3, url: "https://res.starwarsccg.org/cards/Premiere-Dark/large/jawa.gif" },
            { name: "Local Trouble", destiny: 4, url: "https://res.starwarsccg.org/cards/Premiere-Dark/large/localtrouble.gif" },
            { name: "Womp Rat", destiny: 5, url: "https://res.starwarsccg.org/cards/SpecialEdition-Dark/large/womprat.gif" },
            { name: "Caller", destiny: 6, url: "https://res.starwarsccg.org/cards/Premiere-Dark/large/caller.gif" },
            { name: "Fearless And Inventive", destiny: 7, url: "https://res.starwarsccg.org/cards/Jabba-Dark/large/fearlessandinventive.gif" }
        ];
        return deck[destiny] || deck[1];
    };

    Farms.prototype.beginDestiny = function (person, rat) {
        var destiny = Math.floor(Math.random() * 8);
        this.destiny = {
            person: person,
            rat: rat,
            destiny: destiny,
            card: this.drawDestinyCard(destiny),
            t: 0,
            phase: "back",
            ferocity: destiny,
            power: 7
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
                d.person.safeUntil = this.clock + 2.2;
                this.knockBack(d.rat, d.person);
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
        rat.x = this.wrap(person.x + (dx / dist) * 16);
        rat.z = this.wrap(person.z + (dz / dist) * 16);
        rat.body.position.set(rat.x, 0, rat.z);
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
            gap = this.gap(ship.x, ship.z, this.x, this.z);
            if (gap < 6 && Math.abs(ship.y - this.y) < 4) {
                if (!ship.struck) {
                    ship.struck = true;
                    this.strikes++;
                }
            } else if (gap > 12) {
                ship.struck = false;
            }
        }
    };

    Farms.prototype.shoot = function (nx, ny) {
        var ndc = new THREE.Vector2(nx * 2 - 1, -(ny * 2 - 1));
        var i, hit, person, ship;
        this.raycaster.setFromCamera(ndc, this.camera);
        for (i = 0; i < this.rats.length; i++) {
            if (this.rats[i].down)
                continue;
            hit = this.raycaster.intersectObject(this.rats[i].body, true);
            if (hit.length || this.screenHit(this.rats[i].x, 1.2, this.rats[i].z, nx, ny)) {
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
            if (this.screenHit(person.x, 1.4, person.z, nx, ny)) {
                if (this.clock >= this.grace) {
                    person.down = true;
                    this.lost++;
                }
                return "person";
            }
        }
        for (i = 0; i < this.ships.length; i++) {
            ship = this.ships[i];
            if (this.screenHit(ship.x, ship.y, ship.z, nx, ny)) {
                this.strikes++;
                return "ship";
            }
        }
        return "miss";
    };

    Farms.prototype.screenHit = function (x, y, z, nx, ny) {
        var v = new THREE.Vector3(this.x + this.wrapDelta(x - this.x), y, this.z + this.wrapDelta(z - this.z)).project(this.camera);
        if (v.z < -1 || v.z > 1)
            return false;
        var sx = v.x * 0.5 + 0.5;
        var sy = -v.y * 0.5 + 0.5;
        return Math.hypot(sx - nx, sy - ny) < 0.045;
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
        var i, person, v, x, y, tall, dir, frame, url, rec;
        for (i = 0; i < this.people.length; i++) {
            person = this.people[i];
            var vx = this.x + this.wrapDelta(person.x - this.x);
            var vz = this.z + this.wrapDelta(person.z - this.z);
            v = new THREE.Vector3(vx, 0, vz).project(this.camera);
            if (v.z < -1 || v.z > 1)
                continue;
            x = (v.x * 0.5 + 0.5) * w;
            y = (-v.y * 0.5 + 0.5) * h;
            tall = Math.max(48, 3600 / Math.max(8, this.camera.position.distanceTo(new THREE.Vector3(vx, 1, vz))));
            dir = person.down ? "front" : this.facingDir(person);
            frame = person.down ? "hit-11" : ("walk-" + ("0" + (Math.floor(this.clock * 10 + i) % 12)).slice(-2));
            url = "img/womp-farmer/" + dir + "/" + frame + ".png";
            rec = scene.images[url];
            if (!rec) {
                scene.load(url);
                rec = scene.images[url];
            }
            if (!rec || !rec.ready)
                continue;
            g.save();
            if (person.down)
                g.globalAlpha = 0.55;
            g.drawImage(rec.img, x - tall * 0.28, y - tall, tall * 0.56, tall);
            g.restore();
        }
    };

    Farms.prototype.drawMap = function (g, w) {
        var cx = w - 78, cy = 86, r = 56, i, px, py;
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
