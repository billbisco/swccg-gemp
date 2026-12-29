// A real Premiere (and a few later) card for each destiny the server can draw.
// The number on the card is that card's printed destiny. Checked against the Java constructors.
var WOMB_DECK = {
    0: [
        { name: "MSE-6 'Mouse' Droid", url: "https://res.starwarsccg.org/cards/Premiere-Dark/large/mse6mousedroid.gif" }
    ],
    1: [
        { name: "Han Solo", url: "https://res.starwarsccg.org/cards/Premiere-Light/large/hansolo.gif" },
        { name: "Luke Skywalker", url: "https://res.starwarsccg.org/cards/Premiere-Light/large/lukeskywalker.gif" },
        { name: "Leia Organa", url: "https://res.starwarsccg.org/cards/Premiere-Light/large/leiaorgana.gif" },
        { name: "Darth Vader", url: "https://res.starwarsccg.org/cards/Premiere-Dark/large/darthvader.gif" },
        { name: "Stormtrooper", url: "https://res.starwarsccg.org/cards/Premiere-Dark/large/stormtrooper.gif" }
    ],
    2: [
        { name: "Beru Lars", url: "https://res.starwarsccg.org/cards/Premiere-Light/large/berulars.gif" },
        { name: "Biggs Darklighter", url: "https://res.starwarsccg.org/cards/Premiere-Light/large/biggsdarklighter.gif" },
        { name: "Owen Lars", url: "https://res.starwarsccg.org/cards/Premiere-Light/large/owenlars.gif" }
    ],
    3: [
        { name: "C-3PO", url: "https://res.starwarsccg.org/cards/Premiere-Light/large/c3po.gif" },
        { name: "Jawa", url: "https://res.starwarsccg.org/cards/Premiere-Light/large/jawa.gif" }
    ],
    4: [
        { name: "It Could Be Worse", url: "https://res.starwarsccg.org/cards/Premiere-Light/large/itcouldbeworse.gif" },
        { name: "Leesub Sirln", url: "https://res.starwarsccg.org/cards/Premiere-Light/large/leesubsirln.gif" },
        { name: "Garindan", url: "https://res.starwarsccg.org/cards/Premiere-Dark/large/garindan.gif" }
    ],
    5: [
        { name: "Womp Rat", url: "https://res.starwarsccg.org/cards/SpecialEdition-Dark/large/womprat.gif" },
        { name: "The Force Is Strong With This One", url: "https://res.starwarsccg.org/cards/Premiere-Light/large/theforceisstrongwiththisone.gif" },
        { name: "Wioslea", url: "https://res.starwarsccg.org/cards/Premiere-Light/large/wioslea.gif" },
        { name: "Hyperwave Scan", url: "https://res.starwarsccg.org/cards/ANewHope-Dark/large/hyperwavescan.gif" }
    ],
    6: [
        { name: "Caller", url: "https://res.starwarsccg.org/cards/Premiere-Light/large/caller.gif" },
        { name: "Restraining Bolt", url: "https://res.starwarsccg.org/cards/Premiere-Dark/large/restrainingbolt.gif" }
    ],
    7: [
        { name: "I Thought They Smelled Bad On The Outside", url: "https://res.starwarsccg.org/cards/Hoth-Light/large/ithoughttheysmelledbadontheoutside.gif" },
        { name: "Mournful Roar", url: "https://res.starwarsccg.org/cards/Hoth-Dark/large/mournfulroar.gif" }
    ]
};

function WompHuntPage() {
    this.matchId = (location.search.match(/matchId=([^&]+)/) || [])[1];
    if (this.matchId)
        this.matchId = decodeURIComponent(this.matchId);
    this.shot = false;
    this.view = null;
    this.busy = false;
    this.timer = null;
    this.lobbyKey = "";
    this.overKey = "";
    this.touched = 0;
    this.seenClips = {};
    this.sound = typeof WompHuntSound === "function" ? new WompHuntSound() : null;
    this.scene = null;
}

WompHuntPage.prototype.start = function () {
    var that = this;
    this.canvas = document.getElementById("sky");
    this.scene = new WompHuntScene(this.canvas);
    this.scene.resize();
    this.scene.start();
    var box = $(this.canvas);
    box.bind("mousemove", function (event) { that.place(event); });
    if (this.scene.canyon) {
        this.bindCanyonGuns(box);
    } else {
        box.bind("click", function (event) {
            if (that.touched && Date.now() - that.touched < 700)
                return;
            that.place(event);
            that.fire();
        });
        box.bind("touchstart touchmove", function (event) {
            var touch = event.originalEvent.touches[0];
            if (!touch)
                return;
            that.touched = Date.now();
            var rect = that.canvas.getBoundingClientRect();
            that.scene.pointer(touch.clientX - rect.left, touch.clientY - rect.top);
            if (event.type === "touchstart")
                that.fire();
            event.preventDefault();
        });
    }
    $("#mission-1").bind("click", function () { that.openPilots(1); });
    $("#mission-2").bind("click", function () { that.openPilots(2); });
    $("#pick-rebel").bind("click", function () { that.pickPilot("rebel"); });
    $("#pick-luke-pilot").bind("click", function () { that.pickPilot("luke"); });
    $("#pick-biggs").bind("click", function () { that.pickPilot("biggs"); });
    $("#pilot-next").bind("click", function () { that.openGarage(that.pendingMission || 1); });
    $("#pick-incom").bind("click", function () { that.pickShip("incom"); });
    $("#pick-luke").bind("click", function () { that.pickShip("luke"); });
    $("#ship-prev").bind("click", function () { that.showEngineer("Left of the lot is sand. We already parked the left T-16."); });
    $("#ship-next").bind("click", function () { that.showEngineer("Keep going right and you hit the Dune Sea. The catalogue still ends at two."); });
    $("#pick-blank-ship").bind("click", function () { that.showEngineer("That bay is empty because Incom ran out of Skyhoppers, not because we hid a deluxe model."); });
    $("#gun-prev").bind("click", function () { that.showEngineer("Left of standard is a rumor. There is no rumor kit."); });
    $("#pick-standard").bind("click", function () { that.showEngineer("Clicking the factory kit again does not install a second cannon."); });
    $("#pick-empty").bind("click", function () { that.showEngineer("This slot is reserved for weapons that do not exist. Please stop reserving it."); });
    $("#gun-next").bind("click", function () { that.showEngineer("Right of standard is the same empty desert as left of standard. Launch when you are ready."); });
    $("#garage-next").bind("click", function () { if (that.shipKind) that.openWeapons(); });
    $("#weapons-go").bind("click", function () { that.launch(that.pendingMission || 1); });
    $("#engineer-ok").bind("click", function () { $("#engineer").hide(); });
    var thrustButton = document.getElementById("thrust-gun");
    if (thrustButton) {
        thrustButton.addEventListener("pointerdown", function (event) {
            event.preventDefault();
            if (that.scene.farms && !that.scene.farms.boostLock)
                that.scene.farms.thrusting = true;
        });
        thrustButton.addEventListener("pointerup", function () {
            if (that.scene.farms)
                that.scene.farms.thrusting = false;
        });
        thrustButton.addEventListener("pointerleave", function () {
            if (that.scene.farms)
                that.scene.farms.thrusting = false;
        });
    }
    this.paintMissions();
    $("#skip-open").bind("click", function () { that.finishOpening(); });
    if ((location.search.match(/preview=canyon/))) {
        $("#intro").hide();
        $("#lobby").hide();
        this.scene.setMode("fly");
        if (this.scene.canyon)
            this.scene.canyon.releaseRats();
        return this;
    }
    if ((location.search.match(/preview=mission/)) || !this.matchId) {
        $("#lobby").hide();
        $("#intro").show();
        this.scene.setMode("brief");
        $("#heavy-gun, #heavy-meter, #gun-hint").hide();
        this.localMission = true;
        this.watchMission();
        return this;
    }
    $.ajax({
        type: "POST",
        url: GEMP_SERVER + "/wompHunt/join",
        data: {matchId: this.matchId},
        success: function () { that.arm(); },
        error: function (xhr) {
            if (xhr && xhr.status === 401) {
                location.href = GEMP_SERVER + "/oidc/start?prompt=none&return=" + encodeURIComponent(that.returnPath());
                return;
            }
            $("#intro").hide();
            $("#lobby").show().html("<div class='card'><p>That hunt is full or already over.</p></div>");
        }
    });
    return this;
};

WompHuntPage.prototype.place = function (event) {
    var rect = this.canvas.getBoundingClientRect();
    this.scene.pointer(event.clientX - rect.left, event.clientY - rect.top);
};

WompHuntPage.prototype.fire = function () {
    if (this.scene.mode !== "fly" && this.scene.mode !== "farms")
        return;
    this.shot = true;
    this.scene.boom();
    if (this.sound) {
        this.sound.wake();
        this.sound.shot();
    }
};

WompHuntPage.prototype.bindCanyonGuns = function (box) {
    var that = this;
    var autoHeld = false;
    var spaceHeld = false;
    var heavyButton = document.getElementById("heavy-gun");
    this.scene.onWeapon = function (event, amount) {
        if (!that.sound)
            return;
        if (event === "shot") {
            that.sound.wake();
            that.sound.shot();
            that.shot = true;
        } else if (event === "heavy") {
            that.sound.wake();
            that.sound.heavy();
            that.shot = true;
        } else if (event === "heavyHit" && amount)
            that.sound.hit();
        else if (event === "wallHit")
            that.sound.impact();
    };
    function aimFrom(clientX, clientY) {
        var rect = that.canvas.getBoundingClientRect();
        that.scene.pointer(clientX - rect.left, clientY - rect.top);
    }
    function syncAuto() {
        that.scene.setAutoFire(autoHeld || spaceHeld);
    }
    function fireHeavyNow() {
        if (that.sound)
            that.sound.wake();
        that.scene.fireHeavy();
        paintGuns();
    }
    function paintGuns() {
        var heavy = that.scene.gunMode === "heavy";
        var cool = !that.scene.heavyReady();
        if (!heavyButton)
            return;
        heavyButton.classList.toggle("heavy-mode", heavy);
        heavyButton.classList.toggle("cooling", cool);
        heavyButton.classList.toggle("cue", !!that.scene.heavyCue);
        if (cool && heavy)
            heavyButton.textContent = "RECHARGE";
        else
            heavyButton.textContent = heavy ? "HEAVY" : "GUNS";
        var meter = document.getElementById("heavy-meter");
        if (meter) {
            var left = Math.max(0, that.scene.heavyReadyAt - that.scene.clock);
            var fill = cool ? Math.max(0, 1 - left / 2) : 1;
            meter.style.setProperty("--ready", String(fill));
            meter.classList.toggle("ready", !cool);
            meter.querySelector("b").textContent = cool ? "HEAVY" : "HEAVY READY";
        }
    }
    this.scene.onGunsPaint = paintGuns;
    if (heavyButton)
        heavyButton.style.display = "block";
    var meter = document.getElementById("heavy-meter");
    if (meter)
        meter.style.display = "block";
    var hint = document.getElementById("gun-hint");
    if (hint) {
        hint.style.display = "block";
        hint.textContent = "Hold to fire · right mouse is heavy · middle mouse or THRUST for speed";
    }
    box.bind("pointerdown", function (event) {
        var e = event.originalEvent;
        if (e.button === 2) {
            aimFrom(e.clientX, e.clientY);
            fireHeavyNow();
            event.preventDefault();
            return;
        }
        if (e.button === 1) {
            if (that.scene.farms)
                that.scene.farms.thrusting = true;
            event.preventDefault();
            return;
        }
        if (e.button && e.button !== 0)
            return;
        aimFrom(e.clientX, e.clientY);
        autoHeld = true;
        syncAuto();
        if (that.sound)
            that.sound.wake();
        if (that.canvas.setPointerCapture && e.pointerId != null)
            that.canvas.setPointerCapture(e.pointerId);
        event.preventDefault();
    });
    box.bind("pointermove", function (event) {
        var e = event.originalEvent;
        aimFrom(e.clientX, e.clientY);
    });
    $(window).bind("pointerup pointercancel", function (event) {
        var e = event.originalEvent;
        if (e.pointerType === "mouse" && (!e.button || e.button === 0))
            autoHeld = false;
        if (e.button === 1 && that.scene.farms)
            that.scene.farms.thrusting = false;
        if (e.pointerType !== "mouse" && (e.target === that.canvas || event.target === that.canvas))
            autoHeld = false;
        syncAuto();
    });
    $(document).bind("contextmenu", function (event) { event.preventDefault(); });
    if (heavyButton) {
        heavyButton.addEventListener("pointerdown", function (event) {
            event.preventDefault();
            event.stopPropagation();
            that.scene.setGunMode(that.scene.gunMode === "heavy" ? "pneumatic" : "heavy");
            paintGuns();
        });
    }
    $(window).bind("keydown", function (event) {
        if (event.key === " " || event.code === "Space") {
            if (event.repeat)
                return;
            spaceHeld = true;
            syncAuto();
            if (that.sound)
                that.sound.wake();
            event.preventDefault();
        } else if ((event.key === "c" || event.key === "C") && !event.repeat) {
            fireHeavyNow();
            event.preventDefault();
        }
    });
    $(window).bind("keyup", function (event) {
        if (event.key === " " || event.code === "Space") {
            spaceHeld = false;
            syncAuto();
        }
    });
    setInterval(paintGuns, 80);
};

WompHuntPage.prototype.missionOpen = function (n) {
    if (n === 1)
        return true;
    if (location.search.match(/preview=mission/))
        return true;
    try {
        return localStorage.getItem("wompHuntMission1") === "1";
    } catch (e) {
        return false;
    }
};

WompHuntPage.prototype.paintMissions = function () {
    $("#mission-2").prop("disabled", !this.missionOpen(2));
};

WompHuntPage.prototype.pickPilot = function (kind) {
    var quotes = {
        rebel: "I'm cheap and I'm free.",
        luke: "Hey, where's my power converter?",
        biggs: "Don't worry, Luke. I'll be right behind you. Way behind."
    };
    this.pilotKind = kind;
    $("#pick-rebel").toggleClass("chosen", kind === "rebel");
    $("#pick-luke-pilot").toggleClass("chosen", kind === "luke");
    $("#pick-biggs").toggleClass("chosen", kind === "biggs");
    $("#pilot-quote").text(quotes[kind] || "");
    $("#pilot-next").prop("disabled", false);
};

WompHuntPage.prototype.openPilots = function (mission) {
    this.pendingMission = mission === 2 ? 2 : 1;
    this.pilotKind = null;
    this.shipKind = null;
    $("#pick-rebel, #pick-luke-pilot, #pick-biggs, #pick-incom, #pick-luke").removeClass("chosen");
    $("#pilot-quote").text("Select a pilot to hear the briefing.");
    $("#pilot-next, #garage-next").prop("disabled", true);
    if (this.sound) {
        this.sound.wake();
        this.sound.music("brief");
    }
    $("#intro, #garage, #weapons").hide();
    $("#pilots").show();
};

WompHuntPage.prototype.pickShip = function (kind) {
    this.shipKind = kind === "luke" ? "luke" : "incom";
    $("#pick-incom").toggleClass("chosen", this.shipKind === "incom");
    $("#pick-luke").toggleClass("chosen", this.shipKind === "luke");
    $("#garage-next").prop("disabled", false);
    if (this.scene && this.scene.canyon) {
        this.scene.canyon.shipKind = this.shipKind;
        if (this.scene.canyon.ship)
            this.scene.canyon.paintShip(this.scene.canyon.ship, this.shipKind);
    }
};

WompHuntPage.prototype.showEngineer = function (line) {
    if (this.sound) {
        this.sound.wake();
        this.sound.squeak();
    }
    $("#engineer-line").text(line || "Two Vehicles: That's the Whole Catalogue: What else were you hoping to see?");
    $("#engineer").show();
};

WompHuntPage.prototype.openGarage = function (mission) {
    this.pendingMission = mission === 2 ? 2 : 1;
    $("#pilot-next").prop("disabled", !this.pilotKind);
    $("#garage-next").prop("disabled", !this.shipKind);
    $("#pilots").hide();
    $("#weapons").hide();
    $("#garage").show();
};

WompHuntPage.prototype.openWeapons = function () {
    $("#garage").hide();
    $("#weapons").show();
};

WompHuntPage.prototype.launch = function (mission) {
    var that = this;
    if (this.sound) {
        this.sound.wake();
        this.sound.roar();
        this.sound.music("canyon");
    }
    if (this.scene && this.scene.canyon) {
        this.scene.canyon.shipKind = this.shipKind || "incom";
        this.scene.canyon.onKill = function () {
            if (that.sound)
                that.sound.squeak();
        };
    }
    $("#intro, #pilots, #garage, #weapons, #engineer").hide();
    $("#skip-open").show();
    this.scene.setMode("opening");
    $("#heavy-gun, #heavy-meter, #gun-hint").hide();
    if (this.scene.canyon)
        this.scene.canyon.beginOpening();
    this.levelScore = 0;
    this.runClock = 0;
    this.ratsOut = false;
    this.startMission = mission === 2 ? 2 : 1;
    if (!this.localMission)
        $.ajax({type: "POST", url: GEMP_SERVER + "/wompHunt/start", data: {matchId: this.matchId}});
    this.watchMission();
    if (this.startMission === 2 && this.missionOpen(2))
        this.beginFarmsWhenReady();
};

WompHuntPage.prototype.beginFarmsWhenReady = function () {
    var that = this;
    var tries = 0;
    function go() {
        tries++;
        if (that.scene.canyon && that.scene.canyon.ratTemplate) {
            that.finishOpening();
            that.startFarms();
            return;
        }
        if (tries < 40)
            setTimeout(go, 100);
    }
    go();
};

WompHuntPage.prototype.finishOpening = function () {
    if (this.scene.canyon)
        this.scene.canyon.endOpening();
    $("#skip-open").hide();
    this.scene.setMode("fly");
    $("#heavy-gun, #heavy-meter, #gun-hint").show();
    $("#thrust-gun, #thrust-meter").hide();
    $("#site").text("Beggar's Canyon");
};

WompHuntPage.prototype.watchMission = function () {
    var that = this;
    if (this.missionTimer)
        return;
    this.missionTimer = setInterval(function () { that.tickMission(); }, 200);
};

WompHuntPage.prototype.tickMission = function () {
    var canyon = this.scene.canyon;
    if (!canyon)
        return;
    if (this.scene.mode === "opening" && !canyon.openingOn)
        this.finishOpening();
    if (this.scene.mode !== "fly" && this.scene.mode !== "farms" && this.scene.mode !== "handoff")
        return;
    this.runClock = (this.runClock || 0) + 0.2;
    if (this.scene.mode === "handoff") {
        this.handoffClock = (this.handoffClock || 0) + 0.2;
        if (this.handoffClock >= 3.4)
            this.startFarms();
        return;
    }
    if (this.scene.mode === "farms" && this.scene.farms) {
        var boost = document.getElementById("thrust-meter");
        if (boost) {
            boost.style.setProperty("--boost", String(this.scene.farms.boost));
            boost.classList.toggle("lock", !!this.scene.farms.boostLock);
            boost.querySelector("b").textContent = this.scene.farms.boostLock ? "RECHARGE" : "THRUST";
        }
    }
    if (this.scene.mode === "fly") {
        if (!this.ratsOut && this.runClock >= 4) {
            canyon.releaseRats();
            this.ratsOut = true;
            this.fightClock = 0;
        }
        if (this.ratsOut) {
            this.fightClock = (this.fightClock || 0) + 0.2;
            $("#site").text("Beggar's Canyon  ·  " + Math.max(0, Math.ceil(45 - this.fightClock)));
            if (this.fightClock >= 45)
                this.beginHandoff();
        } else {
            $("#site").text("Beggar's Canyon");
        }
    }
    if (this.scene.mode === "farms" && this.scene.farms) {
        var farms = this.scene.farms;
        this.farmClock = (this.farmClock || 0) + 0.2;
        $("#site").text("Tatooine Farms  ·  " + Math.max(0, Math.ceil(90 - this.farmClock)));
        if (farms.strikes >= 3)
            this.endFarms("over");
        else if (farms.rats.length && farms.ratsLeft() === 0)
            this.endFarms("clear");
        else if (this.farmClock >= 90)
            this.endFarms("time");
    }
};

WompHuntPage.prototype.beginHandoff = function () {
    var hits = this.scene.canyon ? this.scene.canyon.hits : 0;
    this.levelScore = hits;
    try { localStorage.setItem("wompHuntMission1", "1"); } catch (e) {}
    this.handoffClock = 0;
    this.scene.setMode("handoff");
    if (this.scene.canyon)
        this.scene.canyon.beginHandoff();
    $("#site").text("Tatooine Farms ahead  ·  " + hits + " womp rats");
};

WompHuntPage.prototype.endCanyon = function () {
    this.beginHandoff();
};

WompHuntPage.prototype.startFarms = function () {
    var canyon = this.scene.canyon;
    $("#tally").hide();
    if (!canyon || typeof WompHuntFarms !== "function")
        return;
    this.scene.farms = new WompHuntFarms(canyon.renderer);
    this.scene.farms.setRatTemplate(canyon.ratTemplate);
    this.scene.farms.attachShips(function () { return canyon.makeShip(); });
    var page = this;
    this.scene.farms.onKill = function () {
        if (page.sound)
            page.sound.squeak();
    };
    this.scene.farms.resize(this.scene.w, this.scene.h);
    this.farmClock = 0;
    this.scene.farmScore = false;
    this.scene.setMode("farms");
    $("#heavy-gun, #heavy-meter, #gun-hint, #thrust-gun, #thrust-meter").show();
    $("#site").text("Tatooine Farms");
};

WompHuntPage.prototype.endFarms = function (reason) {
    var farms = this.scene.farms;
    var total = (this.levelScore || 0) + (farms ? farms.hits : 0);
    var line = "Time is up.";
    if (reason === "clear")
        line = "Every womp rat is down.";
    if (reason === "over")
        line = farms && farms.lost >= 4 ? "Game over. Too many farmers died." : "Game over. Too many hits on the other T-16s.";
    this.scene.farmScore = true;
    this.scene.setMode("tally");
    $("#tally").show().html("<div class='card'><p>" + (reason === "over" ? "Game over" : "Tatooine Farms")
        + "</p><div class='big'>" + total + "</div><p>womp rats</p><p>" + line + "</p></div>");
    if (this.missionTimer) {
        clearInterval(this.missionTimer);
        this.missionTimer = null;
    }
};

WompHuntPage.prototype.arm = function () {
    var that = this;
    if (this.timer)
        return;
    this.poll();
    this.timer = setInterval(function () { that.poll(); }, 100);
};

WompHuntPage.prototype.returnPath = function () {
    var path = location.pathname + location.search;
    if (typeof GEMP_UI_ROOT === "string" && path.indexOf(GEMP_UI_ROOT) !== 0)
        path = GEMP_UI_ROOT + "wompHunt.html" + location.search;
    return path;
};

WompHuntPage.prototype.poll = function () {
    var that = this;
    if (this.busy)
        return;
    this.busy = true;
    var aim = this.scene.worldAim();
    var shot = this.shot;
    this.shot = false;
    $.ajax({
        type: "POST",
        url: GEMP_SERVER + "/wompHunt/state",
        data: {matchId: this.matchId, x: aim.x, y: aim.y, shot: shot ? "true" : "false"},
        dataType: "json",
        timeout: 8000,
        success: function (body) {
            that.busy = false;
            that.view = body;
            that.scene.setView(body);
            if (body.started)
                that.scene.setMode("fly");
            if (that.sound)
                that.sound.engine(body.started ? 0.75 : 0.2);
            that.react(body);
            that.hear(body);
            that.hud(body);
            that.clips(body.clips || []);
            that.lobby(body);
            that.over(body);
        },
        error: function (xhr) {
            that.busy = false;
            if (xhr && xhr.status === 401)
                location.href = GEMP_SERVER + "/oidc/start?prompt=none&return=" + encodeURIComponent(that.returnPath());
        }
    });
};

WompHuntPage.prototype.hear = function (body) {
    if (!this.sound)
        return;
    var clips = body.clips || [];
    for (var i = 0; i < clips.length; i++) {
        var id = (clips[i].npc || "") + ":" + (clips[i].until || i);
        if (this.seenClips[id])
            continue;
        this.seenClips[id] = true;
        if (clips[i].eaten) {
            this.sound.chomp();
            if (this.sound.doom)
                this.sound.doom();
        } else if (clips[i].fight === "hit")
            this.sound.hit();
        if (clips[i].destiny != null && this.sound.flip)
            this.sound.flip();
    }
};

WompHuntPage.prototype.react = function (body) {
    if (!this.sound)
        return;
    var prev = this.prevPests || {};
    var pests = body.pests || [];
    var next = {};
    var i, p, old;
    for (i = 0; i < pests.length; i++) {
        p = pests[i];
        old = prev[p.id];
        if (old && old.alive && !p.alive && this.sound.kill)
            this.sound.kill(!!p.boss);
        else if (old && p.hits > old.hits)
            this.sound.hit();
        next[p.id] = { alive: p.alive, hits: p.hits };
    }
    this.prevPests = next;
};

WompHuntPage.prototype.hud = function (view) {
    var players = view.players || [];
    var html = "";
    for (var i = 0; i < players.length; i++) {
        var p = players[i];
        html += "<div class='seat" + (p.fired ? " fired" : "") + "'><b>" + this.esc(p.name) + (p.name === view.you ? " · you" : "")
            + "</b>" + p.score + " · strikes " + p.strikes + "/3" + (p.fired ? " · fired" : "") + "</div>";
    }
    $("#hud").html(html);
    var banner = view.traveling ? "Clear. The next site is coming." : (view.site || "");
    if (view.boss)
        banner += "  ·  boss";
    $("#site").text(banner);
};

WompHuntPage.prototype.destinyCard = function (destiny, salt) {
    var list = WOMB_DECK[destiny] || WOMB_DECK[1];
    var n = 0;
    salt = String(salt || "");
    var i;
    for (i = 0; i < salt.length; i++)
        n = (n * 33 + salt.charCodeAt(i)) >>> 0;
    return list[n % list.length];
};

WompHuntPage.prototype.lesson = function (c) {
    var who = this.esc(c.npc);
    var tail = c.eaten ? who + " is eaten." : who + " stands.";
    if (c.fight === "hit")
        return "Fight back " + c.fightTotal + " beats defense " + c.defense + ". " + who + " shoots it down.";
    if (c.scurrier || c.destiny == null)
        return "Ferocity " + c.ferocity + ". No destiny card. " + tail;
    var salt = (c.npc || "") + ":" + c.until;
    var card = this.destinyCard(c.destiny, salt);
    var math;
    if (c.boss)
        math = c.destiny + " + " + (c.bossPip || 0) + " = ferocity " + c.ferocity;
    else {
        math = c.destiny + " + " + (c.others || 0) + " other rats";
        if (c.superPip)
            math += " + 1";
        math += " = ferocity " + c.ferocity;
    }
    var add = "";
    if (c.addedDestiny != null)
        add = who + " adds a destiny of " + c.addedDestiny + " and has " + c.defenderTotal + ". ";
    else if (c.defenderTotal != null)
        add = who + " has " + c.defenderTotal + ". ";
    var miss = c.fight === "miss" ? "The fight back missed. " : "";
    return miss + "Destiny " + c.destiny + ", " + this.esc(card.name) + ". " + math + ". " + add + tail;
};

WompHuntPage.prototype.drawCard = function (c, id) {
    var el = document.createElement("div");
    var slot = document.getElementById("clips").children.length;
    el.className = "draw" + (c.eaten ? " bad" : " ok") + (slot === 1 ? " side-b" : slot >= 2 ? " side-c" : "");
    el.setAttribute("data-id", id);
    var lesson = this.lesson(c);
    if (c.fight === "hit" || c.scurrier || c.destiny == null) {
        var num = c.fight === "hit" ? c.fightTotal : c.ferocity;
        var kicker = c.fight === "hit" ? "Fight back" : "Ferocity";
        el.innerHTML = "<div class='plaque'><div class='big'>" + num + "</div><div class='kicker'>" + kicker + "</div></div><p>" + lesson + "</p>";
        return el;
    }
    var card = this.destinyCard(c.destiny, (c.npc || "") + ":" + c.until);
    var extra = "";
    if (c.addedDestiny != null) {
        var side = this.destinyCard(c.addedDestiny, (c.npc || "") + ":add:" + c.until);
        extra = "<div class='side-card'><img alt='' src='" + side.url + "'><span>" + this.esc(c.npc) + " draws " + c.addedDestiny + "</span></div>";
    }
    el.innerHTML = "<div class='flip'><div class='back'></div><div class='face'><img alt='" + this.esc(card.name) + "' src='" + card.url + "'></div></div>"
        + (c.eaten ? "<div class='stamp'>EATEN</div>" : "<div class='stamp safe'>STANDS</div>")
        + extra
        + "<p>" + lesson + "</p>";
    return el;
};

WompHuntPage.prototype.clips = function (clips) {
    var box = document.getElementById("clips");
    var now = Date.now();
    this.shown = this.shown || {};
    var i, c, id, nodes, born;
    for (i = 0; i < clips.length; i++) {
        c = clips[i];
        id = (c.npc || "") + ":" + c.until;
        if (this.shown[id])
            continue;
        this.shown[id] = now;
        box.appendChild(this.drawCard(c, id));
        if (c.eaten) {
            var hunt = document.getElementById("hunt");
            hunt.classList.remove("hurt");
            void hunt.offsetWidth;
            hunt.classList.add("hurt");
        }
    }
    nodes = box.querySelectorAll(".draw");
    for (i = 0; i < nodes.length; i++) {
        born = this.shown[nodes[i].getAttribute("data-id")] || 0;
        if (now - born > 2800)
            nodes[i].parentNode.removeChild(nodes[i]);
    }
};

WompHuntPage.prototype.lobby = function (view) {
    if (view.started || view.you === view.host) {
        $("#lobby").hide();
        if (!view.started && view.you === view.host)
            $("#intro").show();
        if (view.started)
            $("#intro").hide();
        return;
    }
    $("#intro").hide();
    var count = (view.players || []).length;
    var key = view.matchId + ":" + count;
    if (key === this.lobbyKey)
        return;
    this.lobbyKey = key;
    $("#lobby").show().html("<div class='card'><p>Hunt code</p><div class='code'>" + this.esc(view.matchId)
        + "</div><p>" + count + " / " + view.seats + " in the canyon. Waiting for the lead ship.</p></div>");
};

WompHuntPage.prototype.over = function (view) {
    if (!view.over) {
        $("#over").hide();
        this.overKey = "";
        return;
    }
    var players = (view.players || []).slice().sort(function (a, b) { return b.score - a.score; });
    var key = players.map(function (p) { return p.name + p.score; }).join("|");
    if (key === this.overKey)
        return;
    this.overKey = key;
    var html = "<div class='card'><h2>Fired</h2><ol>";
    for (var i = 0; i < players.length; i++)
        html += "<li>" + this.esc(players[i].name) + " · " + players[i].score + "</li>";
    html += "</ol><button class='go' id='rematch' type='button'>Fly again</button></div>";
    $("#over").show().html(html);
    var seats = view.seats || 1;
    var that = this;
    $("#rematch").bind("click", function (event) {
        event.stopPropagation();
        $.ajax({
            type: "POST",
            url: GEMP_SERVER + "/wompHunt/open",
            data: {seats: seats},
            dataType: "json",
            success: function (body) {
                if (body.matchId)
                    location.href = GEMP_UI_ROOT + "wompHunt.html?matchId=" + encodeURIComponent(body.matchId);
            }
        });
    });
};

WompHuntPage.prototype.esc = function (text) {
    return $("<div>").text(text == null ? "" : text).html();
};
