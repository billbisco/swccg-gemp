/*
 * The look check panel in the game page (Test server only): what to do, what should be seen, and two buttons to say
 * whether it does. Opened from lookchecks.html with game.html?gameId=...&lookcheck=1.
 */
function LookCheckPanel(ui) {
    this.ui = ui;
    this.url = GEMP_SERVER + "/lookChecks";
    this.gameId = getUrlParam("gameId");
    this.participantId = getUrlParam("participantId");
    this.playing = false;
}

LookCheckPanel.prototype.ask = function (type, path, data, done, failed) {
    data = data || {};
    data.gameId = this.gameId;
    if (this.participantId != null)
        data.participantId = this.participantId;
    $.ajax({
        type: type, url: this.url + path, cache: false, data: data, dataType: "json",
        success: done, error: failed || function () { }
    });
};

LookCheckPanel.prototype.start = function () {
    var that = this;
    this.ask("GET", "/game", null, function (check) {
        that.show(check);
        that.ui.startGameSession();
    }, function () { that.ui.startGameSession(); });
};

LookCheckPanel.prototype.show = function (check) {
    var that = this;
    this.check = check;

    var panel = $("<div id='lookCheck'></div>");
    var bar = $("<div class='lc-bar'></div>").append($("<b></b>").text((check.free ? "Try this card: " : "Look check: ") + check.title));
    var fold = $("<button type='button' class='lc-fold'></button>").text("Hide").click(function () {
        panel.toggleClass("lc-folded");
        fold.text(panel.hasClass("lc-folded") ? "Show" : "Hide");
    });
    bar.append(fold);

    var body = $("<div class='lc-body'></div>");
    body.append($("<h3></h3>").text(check.otherSide ? "Your opponent does this. Watch, and press Pass when you are asked." : "Do this"));
    this.steps = $("<ol></ol>");
    for (var i = 0; i < check.steps.length; i++)
        this.steps.append($("<li></li>").text(check.steps[i]));
    body.append(this.steps);
    this.doIt = $("<button type='button'></button>").text("Do this step for me").click(function () { that.playStep(); });
    this.message = $("<div class='lc-message'></div>");
    if (check.free) // no script: the person plays as they like
        this.doIt.hide();
    body.append(this.doIt, this.message);
    body.append($("<h3></h3>").text("You should see"));
    var see = $("<ul></ul>");
    for (var j = 0; j < check.shouldSee.length; j++)
        see.append($("<li></li>").text(check.shouldSee[j]));
    body.append(see);

    var right = $("<button type='button' class='lc-right'></button>").text("Looks right").click(function () { that.send(true, ""); });
    var wrong = $("<button type='button' class='lc-wrong'></button>").text("Something is wrong").click(function () {
        that.wrongBox.show();
        that.note.focus();
    });
    this.note = $("<textarea rows='3' placeholder='What looks wrong?'></textarea>");
    this.wrongBox = $("<div class='lc-note'></div>").hide().append(this.note,
        $("<button type='button'></button>").text("Send").click(function () { that.send(false, that.note.val()); }));
    this.sent = $("<div class='lc-message'></div>");
    body.append($("<div class='lc-verdict'></div>").append(right, wrong), this.wrongBox, this.sent,
        check.free ? $("<a></a>").attr("href", "try.html?card=" + encodeURIComponent(check.cards[0])).text("Back to this card")
            : $("<a href='lookchecks.html'></a>").text("Back to all look checks"));

    panel.append(bar, body);
    $("body").append(panel);
    panel.draggable({ handle: ".lc-bar", containment: "window" });

    this.waitInEveryPhase();
    this.listen();
    this.setStep(check.step);
};

/** No answer is ever given for the person: the game waits in every phase, so nothing is over before it was seen. */
LookCheckPanel.prototype.waitInEveryPhase = function () {
    var ui = this.ui;
    ui.settingsAutoPassYourTurnEnabled = false;
    ui.settingsAutoPassOpponentsTurnEnabled = false;
    var usual = ui.cardActionChoiceDecision;
    ui.cardActionChoiceDecision = function (decision) {
        var id = decision.getAttribute("id");
        var text = decision.getAttribute("text");
        if (ui.getDecisionParameters(decision, "cardId").length > 0 || !/ or Pass$/.test(text) || ui.alertButtons == null)
            return usual.call(ui, decision);
        ui.alertText.html(text);
        ui.alertBox.css({ "border-radius": "0px", "border-color": "#7f7fff", "border-width": "1px" });
        ui.alertButtons.html("<button id='Pass' style='font-size: 1.4em'>Pass</button>");
        $("#Pass").button().click(function () {
            ui.cleanupDecision();
            ui.decisionFunction(id, "");
        });
    };
};

/** Notes the answers given by hand, and looks up which step is next whenever the game asks something new. */
LookCheckPanel.prototype.listen = function () {
    var that = this;
    this.usualAnswer = this.ui.decisionFunction;
    this.ui.decisionFunction = function (decisionId, result) {
        if (that.ui.pendingDecisionId == null || String(decisionId) !== String(that.ui.pendingDecisionId))
            return;
        var go = function () { that.usualAnswer.call(that.ui, decisionId, result); };
        that.ask("POST", "/answering", { answer: String(result) }, go, go);
    };
    var usualTitle = this.ui.startAnimatingTitle;
    this.ui.startAnimatingTitle = function () {
        usualTitle.call(that.ui);
        if (!that.playing)
            that.ask("GET", "/game", null, function (check) { that.setStep(check.step); });
    };
};

LookCheckPanel.prototype.setStep = function (step) {
    if (this.check.free)
        return;
    this.step = step;
    var other = this.check.otherSide;
    this.steps.children().each(function (i) {
        $(this).toggleClass("lc-done", i < step && !other).toggleClass("lc-now", i == step);
    });
    var finished = step >= this.check.steps.length;
    this.doIt.toggle(!finished && !this.check.otherSide);
    if (finished && !this.check.otherSide)
        this.message.text("All steps are done. Does it look right?");
};

/** Plays the current step through the page, answer by answer, as a click would. */
LookCheckPanel.prototype.playStep = function () {
    if (this.playing)
        return;
    this.playing = true;
    this.doIt.attr("disabled", "disabled");
    this.message.text("Playing...");
    this.playOn(this.step, 0);
};

LookCheckPanel.prototype.playOn = function (step, waited) {
    var that = this;
    if (this.ui.pendingDecisionId == null || $("#main").queue().length > 0) {
        if (waited > 60000)
            return this.stopPlaying("The game is not asking you anything.");
        setTimeout(function () { that.playOn(step, waited + 200); }, 200);
        return;
    }
    this.ask("POST", "/next", { step: step }, function (next) {
        if (next.decisionId == null)
            return that.stopPlaying(next.step > step ? "" : "This step has to be done by hand from here.", next.step);
        that.ui.cleanupDecision();
        that.usualAnswer.call(that.ui, next.decisionId, next.answer);
        setTimeout(function () { that.playOn(step, 0); }, 300);
    }, function () { that.stopPlaying("The step could not be played."); });
};

LookCheckPanel.prototype.stopPlaying = function (message, step) {
    this.playing = false;
    this.doIt.removeAttr("disabled");
    this.message.text(message);
    if (step != null)
        this.setStep(step);
};

LookCheckPanel.prototype.send = function (looksRight, note) {
    var that = this;
    if (!looksRight && !$.trim(note)) {
        this.sent.text("Please write a few words about what is wrong.");
        return;
    }
    this.ask("POST", "/result", { looksRight: looksRight, note: note }, function () {
        that.wrongBox.hide();
        that.sent.text("Saved. Thank you!");
    }, function () { that.sent.text("Not saved. Is this game still open?"); });
};
