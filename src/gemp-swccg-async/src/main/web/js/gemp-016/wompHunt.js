function WompHuntPage() {
    this.matchId = (location.search.match(/matchId=([^&]+)/) || [])[1];
    if (this.matchId)
        this.matchId = decodeURIComponent(this.matchId);
    this.aimX = 500;
    this.aimY = 280;
    this.shot = false;
    this.view = null;
    this.timer = null;
    this.lobbyKey = "";
    this.overKey = "";
    this.touched = 0;
}

WompHuntPage.prototype.start = function () {
    var that = this;
    this.canvas = document.getElementById("sky");
    this.ctx = this.canvas.getContext("2d");
    this.fit();
    $(window).bind("resize", function () { that.fit(); });
    var sky = $(this.canvas);
    sky.bind("mousemove", function (event) { that.point(event.pageX, event.pageY); });
    sky.bind("click", function (event) {
        if (that.touched && Date.now() - that.touched < 700)
            return;
        that.point(event.pageX, event.pageY);
        that.shot = true;
    });
    sky.bind("touchstart touchmove", function (event) {
        var touch = event.originalEvent.touches[0];
        if (!touch)
            return;
        that.touched = Date.now();
        that.point(touch.pageX, touch.pageY);
        if (event.type === "touchstart")
            that.shot = true;
        event.preventDefault();
    });
    if (!this.matchId) {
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
            $("#lobby").show().html("<div class='card'><p>That hunt is full or already over.</p></div>");
        }
    });
    return this;
};

WompHuntPage.prototype.arm = function () {
    var that = this;
    if (this.timer)
        return;
    this.poll();
    this.timer = setInterval(function () { that.poll(); }, 100);
};

WompHuntPage.prototype.fit = function () {
    this.canvas.width = window.innerWidth;
    this.canvas.height = window.innerHeight;
};

WompHuntPage.prototype.point = function (pageX, pageY) {
    var box = this.canvas.getBoundingClientRect();
    var x = pageX - (window.pageXOffset || 0) - box.left;
    var y = pageY - (window.pageYOffset || 0) - box.top;
    this.aimX = box.width ? x / box.width * 1000 : 500;
    this.aimY = box.height ? y / box.height * 560 : 280;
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
    var shot = this.shot;
    this.shot = false;
    $.ajax({
        type: "POST",
        url: GEMP_SERVER + "/wompHunt/state",
        data: {matchId: this.matchId, x: this.aimX, y: this.aimY, shot: shot ? "true" : "false"},
        dataType: "json",
        timeout: 8000,
        success: function (body) {
            that.busy = false;
            that.view = body;
            that.draw();
        },
        error: function (xhr) {
            that.busy = false;
            if (xhr && xhr.status === 401) {
                location.href = GEMP_SERVER + "/oidc/start?prompt=none&return=" + encodeURIComponent(that.returnPath());
            }
        }
    });
};

WompHuntPage.prototype.sx = function (x) { return x / 1000 * this.canvas.width; };
WompHuntPage.prototype.sy = function (y) { return y / 560 * this.canvas.height; };

WompHuntPage.prototype.draw = function () {
    var view = this.view;
    var ctx = this.ctx;
    var w = this.canvas.width, h = this.canvas.height;
    var sky = ctx.createLinearGradient(0, 0, 0, h);
    sky.addColorStop(0, view.boss ? "#3a1020" : "#c47a3a");
    sky.addColorStop(1, "#6a4a28");
    ctx.fillStyle = sky;
    ctx.fillRect(0, 0, w, h);
    ctx.fillStyle = "#c2a15a";
    ctx.beginPath();
    ctx.moveTo(0, h * 0.72);
    ctx.quadraticCurveTo(w * 0.3, h * 0.6, w * 0.55, h * 0.74);
    ctx.quadraticCurveTo(w * 0.8, h * 0.86, w, h * 0.68);
    ctx.lineTo(w, h);
    ctx.lineTo(0, h);
    ctx.fill();

    var npcs = view.npcs || [];
    for (var i = 0; i < npcs.length; i++)
        this.person(npcs[i]);
    var pests = view.pests || [];
    for (i = 0; i < pests.length; i++)
        if (pests[i].alive)
            this.pest(pests[i]);
    var players = view.players || [];
    for (i = 0; i < players.length; i++)
        if (!players[i].fired)
            this.reticle(players[i], players[i].name === view.you);

    var banner = (view.site || "") + (view.boss ? "  ·  boss" : "") + (view.enraged ? "  ·  enraged" : "")
        + "   wave " + (view.wave || "") + "   left " + (view.remaining || 0);
    if (view.traveling)
        banner = "Clear. Next site is coming.   wave " + (view.wave || "");
    $("#site").text(banner);
    $("#note").text(view.note || "");
    this.hud(players, view.you);
    this.clips(view.clips || []);
    this.lobby(view);
    this.over(view);
};

WompHuntPage.prototype.person = function (npc) {
    var ctx = this.ctx;
    var x = this.sx(npc.x), y = this.sy(npc.y);
    ctx.fillStyle = npc.alive ? "#f2e2c4" : "#5c5148";
    ctx.fillRect(x - 16, y - 36, 32, 48);
    ctx.fillStyle = "#1a120c";
    ctx.font = "12px Georgia";
    ctx.textAlign = "center";
    ctx.fillText(npc.name, x, y - 42);
    ctx.fillText("power " + npc.power + "  ability " + npc.ability, x, y + 24);
};

WompHuntPage.prototype.pest = function (pest) {
    var ctx = this.ctx;
    var x = this.sx(pest.x), y = this.sy(pest.y);
    var color = pest.boss ? "#ffd24a" : pest.scurrier ? "#7dce4a" : "#8a4b22";
    if (pest.hitsNeeded === 2)
        color = "#c45bff";
    if (pest.hitsNeeded >= 3 && !pest.boss)
        color = "#ff5b3a";
    ctx.fillStyle = color;
    ctx.beginPath();
    ctx.ellipse(x, y, pest.boss ? 34 : 18, pest.boss ? 22 : 12, 0, 0, Math.PI * 2);
    ctx.fill();
    if (pest.lunging) {
        ctx.strokeStyle = "#fff6d8";
        ctx.lineWidth = 3;
        ctx.stroke();
    }
    if (pest.hitsNeeded > 1) {
        ctx.fillStyle = "#fff";
        ctx.font = "12px Georgia";
        ctx.textAlign = "center";
        ctx.fillText((pest.hitsNeeded - pest.hits) + "", x, y + 4);
    }
};

WompHuntPage.prototype.reticle = function (player, mine) {
    var ctx = this.ctx;
    var x = this.sx(mine ? this.aimX : player.x);
    var y = this.sy(mine ? this.aimY : player.y);
    ctx.strokeStyle = mine ? "#fff" : "#8fd8ff";
    ctx.lineWidth = 2;
    ctx.beginPath();
    ctx.arc(x, y, 14, 0, Math.PI * 2);
    ctx.moveTo(x - 20, y);
    ctx.lineTo(x + 20, y);
    ctx.moveTo(x, y - 20);
    ctx.lineTo(x, y + 20);
    ctx.stroke();
};

WompHuntPage.prototype.hud = function (players, you) {
    var html = "";
    for (var i = 0; i < players.length; i++) {
        var p = players[i];
        html += "<div class='seat" + (p.fired ? " fired" : "") + "'><b>" + this.esc(p.name) + (p.name === you ? " (you)" : "")
            + "</b>" + p.score + " pts · Strikes " + p.strikes + "/3" + (p.fired ? " · Fired" : "") + "</div>";
    }
    $("#hud").html(html);
};

WompHuntPage.prototype.clips = function (clips) {
    var html = "";
    for (var i = 0; i < clips.length; i++) {
        var c = clips[i];
        var title = "Destiny";
        var num = c.destiny;
        var eq;
        if (c.fight === "hit") {
            title = "Fight back";
            num = c.fightTotal;
            eq = "Beats defense " + c.defense + ". The rat is lost.";
        } else if (c.scurrier) {
            title = "Ferocity";
            num = c.ferocity;
            eq = (c.siteBonus ? "2 + " + c.siteBonus + " here" : "A fixed ferocity, no destiny draw");
        } else if (c.boss) {
            eq = "Destiny " + c.destiny + " + " + c.bossPip + " boss";
        } else {
            eq = "Destiny " + c.destiny + " + " + c.others + " other rats" + (c.superPip ? " + 1 super" : "");
        }
        if (c.fight !== "hit") {
            eq += " = " + c.ferocity + " vs power " + c.power;
            if (c.addedDestiny != null)
                eq += " + destiny " + c.addedDestiny;
        }
        var fight = c.fight === "miss"
            ? "<div>Fights back " + c.fightTotal + " vs defense " + c.defense + ". The rat still bites.</div>" : "";
        var result = c.fight === "hit" ? "" : (c.eaten ? "<div class='chomped'>Eaten</div>" : "<div class='safe'>Stays standing</div>");
        html += "<div class='clip' style='left:" + this.sx(c.x) + "px;top:" + (this.sy(c.y) - 120) + "px'>"
            + "<div class='destiny'><div>" + title + "</div><div class='num'>" + num + "</div>"
            + "<div class='eq'>" + eq + "</div>" + fight + result + "<div>" + this.esc(c.npc) + "</div></div></div>";
    }
    $("#clips").html(html);
};

WompHuntPage.prototype.lobby = function (view) {
    if (view.started) {
        $("#lobby").hide();
        this.lobbyKey = "";
        return;
    }
    var count = (view.players || []).length;
    var key = view.matchId + ":" + count + ":" + (view.you === view.host);
    if (key === this.lobbyKey)
        return;
    this.lobbyKey = key;
    var mine = view.you === view.host;
    var html = "<div class='card'><p>Hunt code</p><div class='code'>" + this.esc(view.matchId) + "</div>"
        + "<p>" + count + " / " + view.seats + " shooters</p>";
    if (mine)
        html += "<button class='go' id='start-hunt' type='button'>Start</button>";
    else
        html += "<p>Waiting for the host to start.</p>";
    html += "</div>";
    $("#lobby").show().html(html);
    var that = this;
    $("#start-hunt").bind("click", function (event) {
        event.stopPropagation();
        $.ajax({type: "POST", url: GEMP_SERVER + "/wompHunt/start", data: {matchId: that.matchId}});
    });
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
    html += "</ol><button class='go' id='rematch' type='button'>Rematch</button></div>";
    $("#over").show().html(html);
    var seats = view.seats || 1;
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
