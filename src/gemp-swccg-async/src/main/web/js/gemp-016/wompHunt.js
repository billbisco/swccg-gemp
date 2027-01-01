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
    this.missionState = { selected: 0, active: 0, phase: "intro", runId: 0 };
    this.pendingTimers = [];
}

WompHuntPage.prototype.is3DMissionMode = function () {
    return !!(this.scene && this.scene.canyon && this.scene.canyon.ok);
};

WompHuntPage.prototype.isTouchDevice = function () {
    if (typeof window !== "undefined" && window.matchMedia && window.matchMedia("(pointer: coarse)").matches)
        return true;
    if (typeof window !== "undefined" && "ontouchstart" in window)
        return true;
    if (typeof navigator !== "undefined" && navigator.maxTouchPoints > 0)
        return true;
    return false;
};

WompHuntPage.prototype.setMissionState = function (patch) {
    if (patch.runId !== undefined)
        this.missionState.runId = patch.runId;
    if (patch.selected !== undefined)
        this.missionState.selected = patch.selected;
    if (patch.active !== undefined)
        this.missionState.active = patch.active;
    if (patch.phase !== undefined)
        this.missionState.phase = patch.phase;
    this.pendingMission = this.missionState.selected;
    this.startMission = this.missionState.selected;
    this.playingMission = this.missionState.active;
};

WompHuntPage.prototype.clearPendingTimers = function () {
    for (var i = 0; i < this.pendingTimers.length; i++)
        clearTimeout(this.pendingTimers[i]);
    this.pendingTimers = [];
};

WompHuntPage.prototype.scheduleRunTimer = function (runId, fn, ms) {
    var that = this;
    var id = setTimeout(function () {
        if (that.missionState.runId !== runId)
            return;
        fn();
    }, ms);
    this.pendingTimers.push(id);
    return id;
};

WompHuntPage.prototype.updateGunHint = function (isFarms) {
    var hint = document.getElementById("gun-hint");
    if (!hint)
        return;
    if (this.isTouchDevice())
        hint.textContent = isFarms
            ? "Hold to fire · tap GUNS or THRUST"
            : "Hold to fire · tap GUNS for heavy";
    else
        hint.textContent = isFarms
            ? "Hold to fire · right mouse is heavy · middle mouse or THRUST for speed"
            : "Hold to fire · right mouse is heavy · Space also fires";
};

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
    $("#pilot-back").bind("click", function () { that.openIntro(); });
    $("#garage-back").bind("click", function () { that.openPilots(that.pendingMission || 1); });
    $("#weapons-back").bind("click", function () { that.openGarage(that.pendingMission || 1); });
    $("#pick-incom").bind("click", function () { that.pickShip("incom"); });
    $("#pick-luke").bind("click", function () { that.pickShip("luke"); });
    $("#ship-prev").bind("click", function () { that.showEngineer("Left of the lot is sand. We already parked the left T-16."); });
    $("#ship-next").bind("click", function () { that.showEngineer("Keep going right and you hit the Dune Sea. The catalogue still ends at two."); });
    $("#pick-blank-ship").bind("click", function () { that.showEngineer("We do not stock a blue stripe T-16."); });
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
    this.bindMusic();
    $("#skip-open").bind("click", function () { that.finishOpening(); });
    if ((location.search.match(/preview=canyon/))) {
        $("#intro").hide();
        $("#lobby").hide();
        this.scene.setMode("fly");
        if (this.scene.canyon)
            this.scene.canyon.releaseRats();
        return this;
    }
    if (this.is3DMissionMode()) {
        $("#hud, #site, #heavy-gun, #heavy-meter, #gun-hint, #thrust-gun, #thrust-meter").hide();
        this.scene.setMode("brief");
    }
    if ((location.search.match(/preview=mission/)) || !this.matchId) {
        $("#lobby").hide();
        $("#intro").show();
        this.scene.setMode("brief");
        $("#hud, #site, #heavy-gun, #heavy-meter, #gun-hint, #thrust-gun, #thrust-meter").hide();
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
        heavyButton.style.display = "none";
    var meter = document.getElementById("heavy-meter");
    if (meter)
        meter.style.display = "none";
    var hint = document.getElementById("gun-hint");
    if (hint)
        hint.style.display = "none";
    this.updateGunHint(false);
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

WompHuntPage.prototype.bindMusic = function () {
    var that = this;
    var onSvg = "<svg width='18' height='18' viewBox='0 0 24 24' aria-hidden='true'><path fill='currentColor' d='M4 9h4l5-4v14l-5-4H4z'/><path fill='none' stroke='currentColor' stroke-width='2' stroke-linecap='round' d='M16 9a4 4 0 0 1 0 6M18.5 6.5a7.5 7.5 0 0 1 0 11'/></svg>";
    var offSvg = "<svg width='18' height='18' viewBox='0 0 24 24' aria-hidden='true'><path fill='currentColor' d='M4 9h4l5-4v14l-5-4H4z'/><path fill='none' stroke='currentColor' stroke-width='2' stroke-linecap='round' d='M16.5 9.5l5 5M21.5 9.5l-5 5'/></svg>";
    function paint() {
        var musicOn = that.sound && that.sound.musicOn();
        var sfxOn = that.sound && that.sound.on();
        var musicVol = that.sound ? that.sound.musicLevel() : 0;
        var sfxVol = that.sound ? that.sound.sfxLevel() : 0;
        $("#hunt-music").toggleClass("off", !musicOn);
        $("#hunt-sfx").toggleClass("off", !sfxOn);
        $("#music-btn").html(musicOn ? onSvg : offSvg)
            .attr("aria-label", musicOn ? "Mute the music" : "Play the music")
            .attr("title", musicOn ? "Music: " + musicVol + "%" : "Music: off");
        $("#sfx-btn").html(sfxOn ? onSvg : offSvg)
            .attr("aria-label", sfxOn ? "Mute sound effects" : "Play sound effects")
            .attr("title", sfxOn ? "Sound effects: " + sfxVol + "%" : "Sound effects: off");
        $("#music-volume").val(musicVol);
        $("#sfx-volume").val(sfxVol);
    }
    paint();
    $("#music-btn").bind("click", function (event) {
        event.preventDefault();
        event.stopPropagation();
        if (!that.sound)
            return;
        that.sound.wake();
        that.sound.toggleMusic();
        paint();
    });
    $("#sfx-btn").bind("click", function (event) {
        event.preventDefault();
        event.stopPropagation();
        if (!that.sound)
            return;
        that.sound.wake();
        that.sound.toggleSfx();
        paint();
    });
    $("#music-volume").bind("input change", function (event) {
        event.stopPropagation();
        if (!that.sound)
            return;
        that.sound.wake();
        that.sound.setMusicVolume(parseInt(this.value, 10) || 0);
        paint();
    });
    $("#sfx-volume").bind("input change", function (event) {
        event.stopPropagation();
        if (!that.sound)
            return;
        that.sound.wake();
        that.sound.setSfxVolume(parseInt(this.value, 10) || 0);
        paint();
    });
    $("#music-volume, #sfx-volume").bind("click", function (event) { event.stopPropagation(); });
    $("#hunt-options").bind("click", function (event) {
        event.preventDefault();
        event.stopPropagation();
        var open = !$("#hunt-audio").hasClass("open");
        $("#hunt-audio").toggleClass("open", open).prop("hidden", !open);
        $("#hunt-options").attr("aria-expanded", open ? "true" : "false");
        if (that.sound)
            that.sound.wake();
    });
    $("#hunt-audio").bind("click", function (event) { event.stopPropagation(); });
    $(document).bind("click", function () {
        $("#hunt-audio").removeClass("open").prop("hidden", true);
        $("#hunt-options").attr("aria-expanded", "false");
    });
    if (this.sound) {
        this.sound.wake();
        this.sound.music("brief");
    }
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

WompHuntPage.prototype.showSetup = function (id) {
    $("#intro, #pilots, #garage, #weapons, #lobby, #tally, #over").addClass("gone").hide();
    $("#hud, #site, #skip-open, #heavy-gun, #heavy-meter, #gun-hint, #thrust-gun, #thrust-meter").hide();
    $("#scene-fade").removeClass("on");
    if (id)
        $(id).removeClass("gone").show();
};

WompHuntPage.prototype.openIntro = function () {
    this.clearPendingTimers();
    if (this.missionTimer) {
        clearInterval(this.missionTimer);
        this.missionTimer = null;
    }
    this.setupOpen = false;
    this.setMissionState({ selected: 0, active: 0, phase: "intro", runId: this.missionState.runId + 1 });
    this.pilotKind = null;
    this.shipKind = null;
    this.paintMissions();
    this.showSetup("#intro");
    if (this.scene) {
        if (this.scene.canyon && this.scene.canyon.openingOn)
            this.scene.canyon.endOpening();
        this.scene.farms = null;
        this.scene.farmScore = false;
        this.scene.setMode("brief");
    }
    if (this.sound) {
        this.sound.wake();
        this.sound.music("brief");
    }
};

WompHuntPage.prototype.openPilots = function (mission) {
    this.setupOpen = true;
    this.setMissionState({ selected: mission === 2 ? 2 : 1, active: 0, phase: "pilots" });
    this.pilotKind = null;
    this.shipKind = null;
    $("#pick-rebel, #pick-luke-pilot, #pick-biggs, #pick-incom, #pick-luke").removeClass("chosen");
    $("#pilot-quote").text("Select a pilot to hear the briefing.");
    $("#pilot-next, #garage-next").prop("disabled", true);
    if (this.sound) {
        this.sound.wake();
        this.sound.music("brief");
    }
    this.showSetup("#pilots");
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
    this.setMissionState({ selected: mission === 2 ? 2 : 1, active: 0, phase: "garage" });
    $("#pilot-next").prop("disabled", !this.pilotKind);
    $("#garage-next").prop("disabled", !this.shipKind);
    this.showSetup("#garage");
};

WompHuntPage.prototype.openWeapons = function () {
    this.setMissionState({ phase: "weapons" });
    this.showSetup("#weapons");
};

WompHuntPage.prototype.launch = function (mission) {
    var that = this;
    var chosen = mission === 2 ? 2 : 1;
    var runId = this.missionState.runId + 1;
    this.clearPendingTimers();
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
    this.setupOpen = false;
    $("#intro, #pilots, #garage, #weapons, #engineer, #lobby, #over, #tally").addClass("gone").hide();
    $("#clips").empty();
    this.levelScore = 0;
    this.runClock = 0;
    this.fightClock = 0;
    this.ratsOut = false;
    this.handoffClock = 0;
    this.farmClock = 0;
    this.setMissionState({
        selected: chosen,
        active: chosen,
        phase: chosen === 2 ? "farms" : "opening",
        runId: runId
    });
    if (!this.localMission && !this.is3DMissionMode())
        $.ajax({type: "POST", url: GEMP_SERVER + "/wompHunt/start", data: {matchId: this.matchId}});
    this.watchMission();
    if (chosen === 2) {
        $("#skip-open, #hud, #heavy-gun, #heavy-meter, #gun-hint, #thrust-gun, #thrust-meter").hide();
        this.scene.farmScore = false;
        if (this.scene.canyon && this.scene.canyon.openingOn)
            this.scene.canyon.endOpening();
        this.beginFarmsWhenReady(runId);
        return;
    }
    $("#skip-open").show();
    $("#hud, #site, #heavy-gun, #heavy-meter, #gun-hint, #thrust-gun, #thrust-meter").hide();
    this.scene.farmScore = false;
    this.scene.farms = null;
    this.scene.setMode("opening");
    if (this.scene.canyon) {
        if (this.scene.canyon.resetForMission)
            this.scene.canyon.resetForMission();
        this.scene.canyon.beginOpening();
    }
};

WompHuntPage.prototype.beginFarmsWhenReady = function (runId) {
    var that = this;
    var tries = 0;
    function go() {
        if (that.missionState.runId !== runId || that.missionState.selected !== 2)
            return;
        tries++;
        if (that.scene.canyon && that.scene.canyon.ratTemplate) {
            if (that.scene.canyon.openingOn)
                that.scene.canyon.endOpening();
            that.startFarms(runId);
            return;
        }
        if (tries < 80)
            that.scheduleRunTimer(runId, go, 100);
    }
    go();
};

WompHuntPage.prototype.finishOpening = function () {
    if (this.missionState.selected === 2)
        return;
    if (this.scene.canyon)
        this.scene.canyon.endOpening();
    $("#skip-open").hide();
    this.setMissionState({ active: 1, phase: "canyon" });
    this.scene.setMode("fly");
    this.updateGunHint(false);
    $("#heavy-gun, #heavy-meter, #gun-hint, #site").show();
    $("#hud, #thrust-gun, #thrust-meter").hide();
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
    if (this.startMission === 2 && this.scene.mode !== "farms")
        return;
    if (this.scene.mode === "opening" && !canyon.openingOn)
        this.finishOpening();
    if (this.scene.mode !== "fly" && this.scene.mode !== "farms" && this.scene.mode !== "handoff")
        return;
    this.runClock = (this.runClock || 0) + 0.2;
    if (this.scene.mode === "handoff") {
        this.handoffClock = (this.handoffClock || 0) + 0.2;
        if (this.handoffClock >= 3.6)
            $("#scene-fade").addClass("on");
        if (this.handoffClock >= 4.4)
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
        $("#site").text("Tatooine Farms  ·  " + Math.max(0, Math.ceil(180 - this.farmClock)));
        if (farms.blown)
            this.endFarms("over");
        else if (farms.rats.length && farms.ratsLeft() === 0)
            this.endFarms("clear");
        else if (this.farmClock >= 180)
            this.endFarms("time");
    }
};

WompHuntPage.prototype.beginHandoff = function () {
    var hits = this.scene.canyon ? this.scene.canyon.hits : 0;
    this.levelScore = hits;
    try { localStorage.setItem("wompHuntMission1", "1"); } catch (e) {}
    this.paintMissions();
    this.handoffClock = 0;
    this.setMissionState({ active: 1, phase: "handoff" });
    this.scene.setMode("handoff");
    if (this.scene.canyon)
        this.scene.canyon.beginHandoff();
    $("#site").show().text("Leaving Beggar's Canyon  ·  " + hits + " womp rats");
    $("#scene-fade").removeClass("on");
};

WompHuntPage.prototype.endCanyon = function () {
    this.beginHandoff();
};

WompHuntPage.prototype.startFarms = function (runId) {
    if (runId !== undefined && this.missionState.runId !== runId)
        return;
    var activeRunId = this.missionState.runId;
    var canyon = this.scene.canyon;
    var fromCanyon = this.scene.mode === "handoff" || (this.handoffClock || 0) > 0;
    $("#tally").hide();
    if (!canyon || typeof WompHuntFarms !== "function")
        return;
    this.scene.farms = new WompHuntFarms(canyon.renderer);
    this.scene.farms.setRatTemplate(canyon.ratTemplate);
    this.scene.farms.attachShips(function () { return canyon.makeShip(); });
    if (fromCanyon && canyon.snapshot)
        this.scene.farms.arriveFromCanyon(canyon.snapshot().heading);
    var page = this;
    this.scene.farms.onKill = function () {
        if (page.sound)
            page.sound.squeak();
    };
    this.scene.farms.onThrust = function (on) {
        if (page.sound) {
            page.sound.wake();
            page.sound.thrust(on);
        }
    };
    this.scene.farms.onHull = function () {
        if (page.sound) {
            page.sound.wake();
            page.sound.impact();
        }
    };
    this.scene.farms.onBoom = function () {
        if (page.sound) {
            page.sound.wake();
            page.sound.heavy();
        }
    };
    this.scene.farms.resize(this.scene.w, this.scene.h);
    this.farmClock = 0;
    this.setMissionState({ active: 2, phase: "farms" });
    this.scene.farmScore = false;
    this.scene.setMode("farms");
    this.updateGunHint(true);
    $("#hud").hide();
    $("#heavy-gun, #heavy-meter, #gun-hint, #thrust-gun, #thrust-meter, #site").show();
    $("#site").text("Tatooine Farms");
    $("#scene-fade").addClass("on");
    this.scheduleRunTimer(activeRunId, function () { $("#scene-fade").removeClass("on"); }, 420);
};

WompHuntPage.prototype.formatTime = function (seconds) {
    var s = Math.max(0, Math.round(seconds || 0));
    var m = Math.floor(s / 60);
    var r = s % 60;
    return m + ":" + (r < 10 ? "0" : "") + r;
};

WompHuntPage.prototype.medalStore = function () {
    try {
        return JSON.parse(localStorage.getItem("wompHuntMedals") || "{\"gold\":0,\"silver\":0,\"bronze\":0}");
    } catch (e) {
        return { gold: 0, silver: 0, bronze: 0 };
    }
};

WompHuntPage.prototype.saveMedal = function (medal) {
    var store = this.medalStore();
    if (medal === "gold" || medal === "silver" || medal === "bronze")
        store[medal] = (store[medal] || 0) + 1;
    try { localStorage.setItem("wompHuntMedals", JSON.stringify(store)); } catch (e) {}
    return store;
};

WompHuntPage.prototype.rankName = function (store) {
    if ((store.gold || 0) >= 3)
        return "SUPREME ALLIED MOISTURE COMMANDER";
    if ((store.gold || 0) >= 1)
        return "RAT WRANGLER";
    if ((store.silver || 0) >= 1)
        return "CANYON REGULAR";
    if ((store.bronze || 0) >= 1)
        return "VAPORATOR CADET";
    return "MOISTURE TRAINEE";
};

WompHuntPage.prototype.huntStats = function () {
    var farms = this.scene.farms;
    var canyon = this.scene.canyon;
    var shots = (canyon ? canyon.shots : 0) + (farms ? farms.shots : 0);
    var hits = (this.levelScore || 0) + (farms ? farms.hits + (farms.shipHits || 0) : 0);
    var saved = farms ? Math.max(0, farms.people.length - farms.lost) : 0;
    return {
        time: this.runClock || 0,
        rats: (this.levelScore || 0) + (farms ? farms.hits : 0),
        accuracy: shots ? Math.round(hits / shots * 100) : 0,
        saves: saved,
        shots: shots
    };
};

WompHuntPage.prototype.medalBars = function () {
    var combined = this.startMission !== 2;
    return {
        gold: { time: combined ? 220 : 160, rats: combined ? 180 : 40, accuracy: 35, saves: 20 },
        silver: { time: combined ? 240 : 180, rats: combined ? 140 : 30, accuracy: 25, saves: 16 },
        bronze: { time: combined ? 265 : 200, rats: combined ? 90 : 18, accuracy: 15, saves: 12 }
    };
};

WompHuntPage.prototype.meetsBar = function (stats, bar) {
    return stats.time <= bar.time && stats.rats >= bar.rats && stats.accuracy >= bar.accuracy
        && stats.saves >= bar.saves;
};

WompHuntPage.prototype.medalFor = function (stats) {
    var bars = this.medalBars();
    if (this.meetsBar(stats, bars.gold))
        return "gold";
    if (this.meetsBar(stats, bars.silver))
        return "silver";
    if (this.meetsBar(stats, bars.bronze))
        return "bronze";
    return "";
};

WompHuntPage.prototype.medalPalette = function (medal) {
    if (medal === "gold")
        return { rim: "#c99212", face: "#f0c14a", edge: "#ffe08a", ink: "#8a5a12", star: "#ffe7a0", sun: "#ffe9a8", sun2: "#fff4cc" };
    if (medal === "silver")
        return { rim: "#8e969e", face: "#d5dbe0", edge: "#f4f7f8", ink: "#4e565c", star: "#eef2f4", sun: "#f7fafb", sun2: "#ffffff" };
    if (medal === "bronze")
        return { rim: "#8a4e28", face: "#c4783a", edge: "#e0a36a", ink: "#5a3018", star: "#e8b888", sun: "#f0c090", sun2: "#f6d2a8" };
    return { rim: "#6a5a48", face: "#8a7864", edge: "#c4b49a", ink: "#3a3028", star: "#d8c8b0", sun: "#e6d8c4", sun2: "#f0e6d6" };
};

WompHuntPage.prototype.nextMedalName = function (medal) {
    if (medal === "gold" || medal === "silver")
        return "gold";
    if (medal === "bronze")
        return "silver";
    return "bronze";
};

WompHuntPage.prototype.medalSvg = function (fail, medal) {
    var p;
    if (fail) {
        return "<svg viewBox='0 0 200 200' aria-hidden='true'><circle cx='100' cy='100' r='92' fill='#2a2420' stroke='#8a8074' stroke-width='8'/>"
            + "<path d='M100 42 L112 88 L158 108 L112 112 L100 158 L88 112 L42 108 L88 88 Z' fill='#6a6058'/>"
            + "<path d='M78 96 L122 128' stroke='#c45a28' stroke-width='4'/></svg>";
    }
    p = this.medalPalette(medal);
    return "<svg viewBox='0 0 200 200' aria-hidden='true'><circle cx='100' cy='100' r='94' fill='" + p.rim + "' stroke='" + p.edge + "' stroke-width='7'/>"
        + "<circle cx='100' cy='100' r='76' fill='" + p.face + "' stroke='" + p.ink + "' stroke-width='3'/>"
        + "<g fill='" + p.star + "'><circle cx='100' cy='28' r='5'/><circle cx='148' cy='48' r='5'/><circle cx='168' cy='100' r='5'/><circle cx='148' cy='152' r='5'/><circle cx='100' cy='172' r='5'/><circle cx='52' cy='152' r='5'/><circle cx='32' cy='100' r='5'/><circle cx='52' cy='48' r='5'/></g>"
        + "<circle cx='78' cy='72' r='14' fill='" + p.sun + "'/><circle cx='116' cy='64' r='9' fill='" + p.sun2 + "'/>"
        + "<path d='M70 118 L100 96 L130 118 L118 128 L100 112 L82 128 Z' fill='" + p.ink + "'/>"
        + "<ellipse cx='100' cy='138' rx='18' ry='9' fill='" + p.ink + "'/><circle cx='92' cy='136' r='2' fill='" + p.face + "'/><circle cx='108' cy='136' r='2' fill='" + p.face + "'/></svg>";
};

WompHuntPage.prototype.failCopy = function (reason, farms) {
    if (farms && farms.blown)
        return { reason: "The T-16 has become a very expensive paperweight.", tip: "Climb over the domes, and do not trade paint with the other skyhoppers." };
    if (farms && farms.lost >= 4)
        return { reason: "Too many farmers have been eaten.", tip: "Shoot the rat before the destiny card finishes flipping." };
    if (reason === "time")
        return { reason: "Time ran out with rats still loose.", tip: "The heavy cannon is for a line of rats, not one rat." };
    return { reason: "The hunt did not hold.", tip: "Keep the T-16 in the air and the farmers on their feet." };
};

WompHuntPage.prototype.bindDebriefButtons = function () {
    var that = this;
    $("#debrief-replay").bind("click", function () { that.replayMission(); });
    $("#debrief-brief").bind("click", function () { that.openIntro(); });
    if (window.Visitor)
        Visitor.ending("#debrief-board", "womphunt");
};

WompHuntPage.prototype.replayMission = function () {
    var mission = this.playingMission || this.startMission || 1;
    $("#tally").removeClass("debrief fail").hide();
    if (this.pilotKind && this.shipKind)
        this.launch(mission);
    else
        this.openPilots(mission);
};

WompHuntPage.prototype.showVictory = function (stats, medal, store) {
    var that = this;
    var need = this.nextMedalName(medal);
    var bar = this.medalBars()[need];
    var rows = [
        { label: "Completion time:", value: this.formatTime(stats.time), goal: this.formatTime(bar.time), met: stats.time <= bar.time },
        { label: "Womp rats down:", value: String(stats.rats), goal: String(bar.rats), met: stats.rats >= bar.rats },
        { label: "Accuracy:", value: stats.accuracy + "%", goal: bar.accuracy + "%", met: stats.accuracy >= bar.accuracy },
        { label: "Farmers saved:", value: String(stats.saves), goal: String(bar.saves), met: stats.saves >= bar.saves }
    ];
    var html = "<div class='debrief-stage'><div class='debrief-medal' id='debrief-medal'>" + this.medalSvg(false, medal) + "</div>"
        + "<div class='debrief-stamp' id='debrief-stamp'><h1>MISSION<br>COMPLETE</h1></div>"
        + "<div class='debrief-board' id='debrief-board'><h2>TATOOINE FARMS</h2><p class='sub'>MISSION COMPLETE</p>"
        + "<p class='debrief-need'>NEEDED FOR " + need.toUpperCase() + "</p>";
    var i;
    for (i = 0; i < rows.length; i++)
        html += "<div class='debrief-row' data-i='" + i + "'><span>" + rows[i].label + "</span><b class='" + (rows[i].met ? "met" : "") + "'>"
            + rows[i].value + "</b><span class='goal'>" + rows[i].goal + "</span></div>";
    html += "<p class='debrief-medal-line' id='debrief-medal-line'></p><p>YOUR RANK IS</p><p class='debrief-rank' id='debrief-rank'></p>"
        + "<div class='debrief-actions' id='debrief-actions' style='display:none'>"
        + "<button class='go' id='debrief-replay' type='button'>FLY AGAIN</button>"
        + "<button class='back' id='debrief-brief' type='button'>BACK TO BRIEFING</button></div></div></div>";
    $("#tally").removeClass("gone fail").addClass("debrief").show().html(html);
    if (this.sound) {
        this.sound.wake();
        this.sound.music("win");
    }
    setTimeout(function () { $("#debrief-medal").addClass("in hero"); }, 40);
    setTimeout(function () {
        $("#debrief-stamp").addClass("in");
        if (that.sound)
            that.sound.stamp();
    }, 1200);
    setTimeout(function () {
        $("#debrief-stamp").removeClass("in");
        $("#debrief-medal").removeClass("hero").addClass("back");
        $("#debrief-board").addClass("in");
        that.revealVictoryRows(rows, medal, store);
    }, 4200);
};

WompHuntPage.prototype.revealVictoryRows = function (rows, medal, store) {
    var that = this;
    var i = 0;
    function next() {
        if (i >= rows.length) {
            var line = medal
                ? "YOU HAVE BEEN AWARDED A " + medal.toUpperCase() + " MEDAL. INCOM WILL NOW CALL THIS A FACTORY FEATURE."
                : "NO NEW MEDAL AWARDED. THE RATS HAVE ASKED FOR A REMATCH.";
            $("#debrief-medal-line").text(line);
            $("#debrief-rank").text("- " + that.rankName(store) + " -");
            $("#debrief-actions").show();
            that.bindDebriefButtons();
            if (medal && that.sound)
                that.sound.medalChime();
            return;
        }
        $("#tally .debrief-row[data-i='" + i + "']").addClass("in");
        if (that.sound)
            that.sound.tallyTick();
        i += 1;
        setTimeout(next, 280);
    }
    next();
};

WompHuntPage.prototype.showDefeat = function (reason) {
    var that = this;
    var copy = this.failCopy(reason, this.scene.farms);
    var html = "<div class='debrief-stage'><div class='debrief-medal' id='debrief-medal'>" + this.medalSvg(true) + "</div>"
        + "<div class='debrief-stamp fail' id='debrief-stamp'><h1>MISSION<br>FAILED</h1></div>"
        + "<div class='debrief-board fail' id='debrief-board'><h2>TATOOINE FARMS</h2><p class='sub'>MISSION FAILED</p>"
        + "<p class='debrief-reason'>" + copy.reason + "</p><p class='debrief-tip'>" + copy.tip + "</p>"
        + "<div class='debrief-fail-menu' id='debrief-actions' style='display:none'>"
        + "<button class='chosen' id='debrief-replay' type='button'>REPLAY MISSION</button>"
        + "<button id='debrief-brief' type='button'>BACK TO BRIEFING</button></div></div></div>";
    $("#tally").removeClass("gone").addClass("debrief fail").show().html(html);
    if (this.sound) {
        this.sound.wake();
        this.sound.music("lose");
    }
    setTimeout(function () { $("#debrief-medal").addClass("in hero"); }, 200);
    setTimeout(function () {
        $("#debrief-stamp").addClass("in");
        if (that.sound)
            that.sound.stamp();
    }, 900);
    setTimeout(function () {
        $("#debrief-stamp").removeClass("in");
        $("#debrief-medal").removeClass("hero").addClass("back");
        $("#debrief-board").addClass("in");
        $("#debrief-actions").show();
        that.bindDebriefButtons();
    }, 2800);
};

WompHuntPage.prototype.endFarms = function (reason) {
    var farms = this.scene.farms;
    var failed = reason === "over" || (reason === "time" && farms && farms.ratsLeft() > 0);
    var stats, medal, store;
    this.setMissionState({ phase: "tally" });
    this.scene.farmScore = true;
    this.scene.setMode("tally");
    $("#hud, #heavy-gun, #heavy-meter, #gun-hint, #thrust-gun, #thrust-meter, #site").hide();
    if (this.missionTimer) {
        clearInterval(this.missionTimer);
        this.missionTimer = null;
    }
    if (failed) {
        this.showDefeat(reason);
        return;
    }
    stats = this.huntStats();
    medal = this.medalFor(stats);
    store = this.saveMedal(medal);
    this.showVictory(stats, medal, store);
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
            if (that.is3DMissionMode()) {
                var active3D = that.scene.mode === "fly" || that.scene.mode === "farms" || that.scene.mode === "handoff";
                if (that.sound)
                    that.sound.engine(active3D ? 0.75 : 0.2);
                if (!body.started && body.you !== body.host && that.missionState.phase === "intro")
                    that.lobby(body);
                else
                    $("#lobby").hide();
                return;
            }
            that.scene.setView(body);
            if (body.started && that.missionState.selected !== 2
                    && that.scene.mode !== "farms" && that.scene.mode !== "opening"
                    && that.scene.mode !== "handoff" && that.scene.mode !== "tally"
                    && that.scene.mode !== "brief")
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
    el.setAttribute("role", "button");
    el.setAttribute("title", "Tap to dismiss");
    el.addEventListener("click", function (event) {
        if (event && event.stopPropagation)
            event.stopPropagation();
        if (el.parentNode)
            el.parentNode.removeChild(el);
    });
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
        if (!view.started && view.you === view.host && !this.setupOpen && !this.startMission)
            $("#intro").removeClass("gone").show();
        if (view.started || this.setupOpen)
            $("#intro").addClass("gone").hide();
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
