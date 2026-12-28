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
    this.speak("Beggar's Canyon. Womp rats are running them down. Light them up before they close.");
    $("#intro").hide();
    this.scene.setMode("fly");
    $.ajax({type: "POST", url: GEMP_SERVER + "/wompHunt/start", data: {matchId: this.matchId}});
};

WompHuntPage.prototype.speak = function (line) {
    if (!window.speechSynthesis)
        return;
    var voice = new SpeechSynthesisUtterance(line);
    voice.rate = 0.92;
    voice.pitch = 0.7;
    window.speechSynthesis.cancel();
    window.speechSynthesis.speak(voice);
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
        if (clips[i].eaten)
            this.sound.chomp();
        else if (clips[i].fight === "hit")
            this.sound.hit();
    }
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

WompHuntPage.prototype.clips = function (clips) {
    var html = "";
    for (var i = 0; i < clips.length; i++) {
        var c = clips[i];
        var title, num, eq;
        if (c.fight === "hit") {
            title = "Fight back";
            num = c.fightTotal;
            eq = "The rat is lost.";
        } else if (c.scurrier) {
            title = "Ferocity";
            num = c.ferocity;
            eq = c.eaten ? "Eaten" : "Safe";
        } else {
            title = "Destiny";
            num = c.destiny;
            eq = (c.destiny == null ? "" : c.destiny + " + " + c.others + " rats") + (c.eaten ? "  ·  eaten" : "  ·  safe");
        }
        var spot = this.scene.project(c.x || 500, c.y || 300);
        html += "<div class='clip' style='left:" + spot.x + "px;top:" + (spot.y - 110) + "px'><div class='destiny'><div>"
            + title + "</div><div class='num'>" + num + "</div><div class='eq'>" + eq + "</div><div>"
            + this.esc(c.npc) + "</div></div></div>";
    }
    $("#clips").html(html);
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
