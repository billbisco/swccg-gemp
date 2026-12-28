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
    $("#launch").bind("click", function () { that.launch(); });
    $("#skip-intro").bind("click", function () { that.launch(); });
    if ((location.search.match(/preview=canyon/))) {
        $("#intro").hide();
        $("#lobby").hide();
        this.scene.setMode("fly");
        return this;
    }
    if (!this.matchId) {
        $("#intro").hide();
        $("#lobby").show().html("<div class='card'><p>Open a hunt from the hall.</p></div>");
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
    if (this.scene.mode !== "fly")
        return;
    this.shot = true;
    this.scene.boom();
    if (this.sound) {
        this.sound.wake();
        this.sound.shot();
    }
};

WompHuntPage.prototype.launch = function () {
    var that = this;
    if (this.sound) {
        this.sound.wake();
        this.sound.roar();
    }
    $("#intro").hide();
    this.scene.setMode("fly");
    $.ajax({type: "POST", url: GEMP_SERVER + "/wompHunt/start", data: {matchId: this.matchId}});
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
