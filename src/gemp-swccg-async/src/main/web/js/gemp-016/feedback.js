/*
 * The Feedback form: something a player likes, an idea, something that is broken, and thanking or reporting a player; the
 * notices that a player gets; and the panel at the end of a game. feedbackButton.js opens it.
 * What others typed, and names, are only ever shown as text.
 */
var FeedbackForm = {
    LENGTH: 2000, // as BugReports.NOTE_LENGTH on the server
    ISSUES: "https://github.com/billbisco/swccg-gemp/issues",

    /** The codes that the server knows (PlayerNotices.WORDS), and their words. */
    THANKS: {
        sport: "Good sport",
        learn: "Helped me learn",
        game: "Great game",
        deck: "Fun deck"
    },

    /** What somebody says with a gift (Looks.GIFT_WORDS, looksUi.js), and what the gift is. */
    GIFTS: {
        force: "May the Force be with you.",
        game: "Good game!",
        thanks: "Thank you!",
        welcome: "Welcome to the table.",
        birthday: "Happy birthday!",
        suits: "This one suits you."
    },
    KINDS: {title: "the title", mat: "the table mat", pod: "the Podracer paint", room: "the room", scene: "the victory scene", shelf: "the keepsake", "back-light": "the Light card back", "back-dark": "the Dark card back"},

    /** What the player reads when it was not sent. */
    problem: function (status) {
        switch (Number(status)) {
            case 0: return "The server did not answer. Your words are still here. Please try again in a moment.";
            case 400: return "Please write a few words first.";
            case 401: return "You are not signed in any more. Sign in in another tab, then send this again.";
            case 403: return "You can't send this from here. The Feedback button in the Game Hall works too.";
            case 404: return "This game is closed already.";
            case 409: return "You have thanked this player for this game already.";
            case 423: return "Your account can't send feedback at the moment.";
            case 429: return "That was a lot in one hour, thank you. Please keep this one and send it later.";
            case 503: return "This server can't save this yet. Please try again another day.";
            default: return "It was not sent (error " + status + "). Please try again.";
        }
    },

    open: function (where, step) {
        if (step === "over")
            return this.gameOver(where);
        if ($("#feedback").length)
            $("#feedback").dialog("close");
        var that = this;
        this.where = where;
        this.box = $("<div id='feedback'></div>");
        // Letters typed here are words, not the table's shortcuts. Escape still closes the box.
        this.box.bind("keydown keyup keypress", function (event) {
            if (where.ui && event.which !== 27)
                event.stopPropagation();
        });
        this.box.dialog({
            title: "Feedback",
            dialogClass: "bug-report",
            resizable: false,
            width: Math.min(440, $(window).width() - 16),
            close: function () { $(this).dialog("destroy").remove(); }
        });
        that[step || "first"]();
    },

    /** Shows one step. buttons: label to what it does; the first is the one that sends. */
    step: function (title, parts, buttons) {
        var box = this.box.empty();
        $.each(parts, function (i, part) { box.append(part); });
        this.box.dialog("option", {title: title, buttons: buttons || {}});
        this.box.dialog("option", "maxHeight", $(window).height() - 16);
        this.box.dialog("option", "position", {my: "center", at: "center", of: window});
    },

    /** Large buttons to choose from: [words, what it means, what it does]. */
    choices: function (list) {
        return $("<div class='fb-choices'></div>").append($.map(list, function (one) {
            return $("<button type='button'></button>").append($("<b></b>").text(one[0]), one[1] ? $("<span></span>").text(one[1]) : null).click(one[2]).get();
        }));
    },

    hint: function (words) {
        return $("<p class='br-hint'></p>").text(words);
    },

    message: function () {
        this.said = $("<p class='br-message' role='status' aria-live='polite'></p>");
        return this.said;
    },

    trouble: function (words) {
        this.said.addClass("br-trouble").text(words);
    },

    isGuest: function () {
        return this.where.ui ? !!this.where.ui.guestMode : !this.where.hall && !this.where.signedIn;
    },

    first: function () {
        var that = this, list = [
            ["Something I like", "", function () { that.words("like"); }],
            ["An idea", "", function () { that.words("idea"); }],
            ["Something is broken", "", function () { that.words("broken"); }]];
        if (!this.isGuest())
            list.push(["About a player", "Thank or report somebody", function () { that.player(); }]);
        this.step("Feedback", [$("<p></p>").text("What would you like to tell us?"), this.choices(list)]);
        this.box.find("button").first().focus();
    },

    ASK: {
        like: ["Something I like", "What do you like?", "Thank you. That is good to hear."],
        idea: ["An idea", "What would make GEMP better?", "Thank you for the idea."],
        broken: ["Something is broken", "What went wrong, and what should have happened? If it was a card, name it.", "Thank you. That helps us fix it."]
    },

    /** card: {id, title}, when it is about a card; flagged: the moment, when it is about a flagged one. */
    words: function (kind, card, flagged) {
        var that = this, ask = this.ASK[kind], ui = this.where.ui, inGame = kind === "broken" && ui && !ui.replayMode;
        var note = $("<textarea id='feedbackNote' rows='6'></textarea>").attr("maxlength", this.LENGTH);
        var parts = [$("<label for='feedbackNote'></label>").text(card ? "What does it do, and what should it do?" : ask[1]), note], quote = null, when = null;
        if (card) {
            var known = $("<p class='fb-known' role='status'></p>");
            parts.unshift($("<p></p>").append($("<b></b>").text(card.title)), known);
            this.isKnown(card.id, known);
        }
        if (flagged)
            parts.unshift($("<p></p>").text("You flagged: " + Feedback.momentName(flagged)));
        else if (inGame && ui.gameIsOver && !card) {
            when = this.moments();
            parts.push(when.root);
        }
        if (kind === "like") {
            quote = $("<input type='checkbox' id='feedbackQuote'>");
            parts.push($("<label class='fb-check'></label>").append(quote, $("<span></span>").text("May we quote this? We leave out your name.")));
        }
        parts.push(this.hint((inGame ? "The game's log, the decks and the replays come with it" + (when || flagged || ui.gameIsOver ? "" : ", and so does this moment of the game") + ". " : "")
            + (this.isGuest() ? "Only the admins of this site read it. You have no account here, so we can't answer."
                : "Only the admins of this site read it. They see your name.")));
        if (kind === "broken" && !inGame && !card)
            parts.push($("<p class='br-hint'></p>").append(document.createTextNode("Was it in a game? Send it from there next time, with Feedback under Options: then the replay comes with it. You can also write it "),
                $("<a target='_blank' rel='noopener noreferrer'></a>").attr("href", this.ISSUES).text("on GitHub"), document.createTextNode(", where everybody can read it.")));
        parts.push(this.message());
        this.step(card ? "About a card" : ask[0], parts, $.extend({
            "Send": function () {
                var words = $.trim(note.val());
                if (words === "") {
                    that.trouble(that.problem(400));
                    note.focus();
                    return;
                }
                if (inGame)
                    that.sendGame(words, flagged || (when ? when.value() : ui.gameIsOver ? null : Feedback.momentOf(Feedback.lines.length - 1)), ask[2], card, flagged);
                else
                    that.send("/bugReports/feedback", $.extend({kind: kind, note: words, mayQuote: !!(quote && quote.prop("checked"))}, card ? {cardId: card.id} : {}), ask[2]);
            }
        }, card || flagged ? {"Cancel": function () { that.box.dialog("close"); }} : {"Back": function () { that.first(); }}));
        note.focus();
    },

    card: function () {
        this.words("broken", this.where.card);
    },

    flagged: function () {
        this.words("broken", null, this.where.flagged);
    },

    /** Somebody who sees that it is known already need not write it again. */
    isKnown: function (id, line) {
        $.ajax({
            type: "GET", url: Feedback.server() + "/bugReports/card", cache: false, dataType: "json", data: {id: id},
            success: function (answer) {
                if (answer.known)
                    line.text("Somebody has told us about this card already. Write only if yours is something else, or if you know more.");
            }
        });
    },

    /** Something broken in a game. A game that is closed already still leaves the words, and the player's own replay. */
    sendGame: function (words, moment, thanks, card, flagged) {
        var that = this, data = {gameId: getUrlParam("gameId"), note: words};
        if (getUrlParam("participantId") != null)
            data.participantId = decodeURIComponent(getUrlParam("participantId"));
        if (card)
            data.cardId = card.id;
        var sent = function () {
            if (flagged)
                that.unflag(that.where.ui, flagged);
        };
        this.send("/bugReports", $.extend(data, moment || {}), thanks, sent, function (status) {
            if (status !== 404)
                return false;
            if (that.replay)
                words = words.substring(0, that.LENGTH - 200) + "\n\nReplay: " + that.replay;
            that.send("/bugReports/feedback", $.extend({kind: "broken", note: words}, card ? {cardId: card.id} : {}), thanks, sent);
            return true;
        });
    },

    send: function (path, data, thanks, sent, instead) {
        var that = this, box = this.box, button = box.closest(".ui-dialog").find(".ui-dialog-buttonpane button").first().prop("disabled", true);
        this.said.removeClass("br-trouble").text("Sending...");
        $.ajax({
            type: "POST", url: Feedback.server() + path, cache: false, dataType: "json", data: data,
            success: function () {
                if (sent)
                    sent();
                that.step("Feedback", [$("<p class='br-done' role='status'></p>").text(thanks)], {"Close": function () { box.dialog("close"); }});
            },
            error: function (xhr) {
                if (instead && instead(xhr.status))
                    return;
                button.prop("disabled", false);
                that.trouble(that.problem(xhr.status));
            }
        });
    },

    // ---- when it was

    /** When was it? A turn, and then a line of its log. */
    moments: function () {
        var log = $.map(Feedback.lines, function (line, i) { return Feedback.line(i); }), turns = [];
        $.each(log, function (i, line) {
            var turn = Feedback.TURN.exec(line);
            if (turn)
                turns.push({at: i, name: "Turn " + turn[2] + ": " + playerNameText(turn[1])});
        });
        var select = function (id, first) { return $("<select></select>").attr("id", id).append($("<option value=''></option>").text(first)); };
        var turn = select("feedbackTurn", "I don't remember"), line = select("feedbackLine", "Somewhere in this turn").hide();
        $.each(turns, function (i, one) { turn.append($("<option></option>").attr("value", i).text(one.name)); });
        turn.change(function () {
            line.children().slice(1).remove();
            line.toggle(turn.val() !== "");
            if (turn.val() === "")
                return;
            var from = turns[turn.val()].at, to = turns[Number(turn.val()) + 1] ? turns[Number(turn.val()) + 1].at : log.length;
            for (var i = from + 1; i < to; i++)
                if (log[i])
                    line.append($("<option></option>").attr("value", i).text(log[i].length > 90 ? log[i].substring(0, 90) + "..." : log[i]));
        });
        return {
            root: turns.length === 0 ? $("<div></div>") : $("<div></div>").append($("<label for='feedbackTurn'></label>").text("When was it?"), turn, line.attr("aria-label", "Which line of the log?")),
            value: function () { return turn.val() ? Feedback.momentOf(line.val() ? Number(line.val()) : turns[turn.val()].at) : null; }
        };
    },

    // ---- a player

    player: function () {
        var that = this, ui = this.where.ui, others = ui ? Feedback.others(ui) : null;
        this.step("About a player", [
            $("<p></p>").text("What is it about?"),
            this.choices([
                ["Thank a player", "They get kind words, with your name", function () { that.thank(); }],
                ["Report a player", "Only the admins read it", function () {
                    var hall = that.where.hall || null;
                    that.box.dialog("close");
                    Feedback.openPlayer(hall, others);
                }]].slice(0, ui && others.length === 0 ? 1 : 2)),
            $("<p class='br-hint'></p>").append($("<a href='#'></a>").text("Thanks you have received").click(function (event) {
                event.preventDefault();
                that.notices();
            }))], {"Back": function () { that.first(); }});
    },

    /** Only somebody with whom the player finished a game: this one, or one of the last. */
    thank: function () {
        var that = this, ui = this.where.ui, data = ui && ui.gameIsOver ? {gameId: getUrlParam("gameId")} : {};
        this.step("Thank a player", [this.message().text("Looking for your last games...")], {"Back": function () { that.player(); }});
        $.ajax({
            type: "GET", url: Feedback.server() + "/notices/games", cache: false, dataType: "json", data: data,
            success: function (answer) { that.thankOne(answer.games, !!data.gameId); },
            error: function (xhr) {
                if (xhr.status === 404 && data.gameId) {
                    ui.gameIsOver = "closed";
                    data = {};
                    $.ajax({type: "GET", url: Feedback.server() + "/notices/games", cache: false, dataType: "json",
                        success: function (answer) { that.thankOne(answer.games, false); }, error: function (again) { that.trouble(that.problem(again.status)); }});
                } else
                    that.trouble(that.problem(xhr.status));
            }
        });
    },

    thankOne: function (games, justNow) {
        var that = this, back = {"Back": function () { that.player(); }};
        if (games.length === 0) {
            this.step("Thank a player", [$("<p></p>").text(justNow ? "There is nobody left to thank for this game."
                : "You can thank somebody after you finish a game with them, once for each game.")], back);
            return;
        }
        var who = $("<select id='thankPlayer'></select>"), chosen = null, name = $("<b></b>");
        $.each(games, function (i, game) {
            who.append($("<option></option>").attr("value", i).text(playerNameText(game.player) + (justNow ? "" : ", " + new Date(game.time).toLocaleDateString() + (game.format ? ", " + game.format : ""))));
        });
        var whom = function () { name.text(playerNameText(games[who.val() || 0].player)); };
        who.change(whom);
        whom();
        var words = $("<div class='fb-words' role='group' aria-label='What for?'></div>");
        $.each(this.THANKS, function (code, label) {
            $("<button type='button' aria-pressed='false'></button>").text(label).appendTo(words).click(function () {
                chosen = code;
                words.children().attr("aria-pressed", "false");
                $(this).attr("aria-pressed", "true");
            });
        });
        this.step("Thank a player", [$("<label for='thankPlayer'></label>").text("Who?"), who, $("<p></p>").text("What for?"), words,
            $("<p class='br-hint'></p>").append(name, document.createTextNode(" reads these words with your name. Nobody else sees them, and nothing is counted.")), this.message()], $.extend({
                "Send": function () {
                    var game = games[who.val() || 0];
                    if (chosen === null)
                        return that.trouble("Please choose what for.");
                    that.send("/notices/thanks", {game: game.game, player: game.playerId, words: chosen}, "Sent. " + playerNameText(game.player) + " will read it in the Game Hall.");
                }
            }, back));
    },

    // ---- notices

    noticeText: function (notice) {
        if (notice.kind === "thanks")
            return playerNameText(notice.from || "Somebody") + " thanked you: " + (this.THANKS[notice.words] || "Thank you") + ".";
        if (notice.kind === "gift")
            return playerNameText(notice.from || "Somebody") + " gave you " + (notice.gift ? (this.KINDS[notice.gift.kind] || "the look") + " " + notice.gift.name : "a look") + ". \"" + (this.GIFTS[notice.words] || "Enjoy it!") + "\"";
        return "You told us about this: \"" + notice.words + "\" It is fixed. Thank you.";
    },

    notices: function () {
        var that = this;
        this.step("For you", [this.message().text("Loading...")]);
        $.ajax({
            type: "GET", url: Feedback.server() + "/notices", cache: false, dataType: "json",
            success: function (answer) {
                var list = $("<ul class='fb-notices'></ul>"), shown = $.grep(answer.notices, Feedback.wanted);
                $.each(shown, function (i, notice) {
                    list.append($("<li></li>").toggleClass("fb-new", notice["new"]).append($("<span></span>").text(that.noticeText(notice)), notice.kind === "gift" ? $("<a href='merchant.html#looks'></a>").text("Put it on") : "", $("<small></small>").text(new Date(notice.time).toLocaleDateString())));
                });
                that.step("For you", [shown.length ? list : $("<p></p>").text("Nothing here yet. After a game, players can thank each other.")], {"Close": function () { that.box.dialog("close"); }});
                $("#notices-button").remove();
                if ($.grep(answer.notices, function (notice) { return notice["new"]; }).length)
                    $.ajax({type: "POST", url: Feedback.server() + "/notices/read", cache: false, dataType: "json", data: {read: true}});
            },
            error: function (xhr) { that.trouble(that.problem(xhr.status)); }
        });
    },

    // ---- the end of a game

    /** The log's line about the winner, said to the player: "You won: your opponent conceded." others: the others at the table; with several it names the winner. */
    ending: function (line, others) {
        var said = /^(.*?) (?:is the winner|are the winners) due to: (.*)$/.exec(line);
        if (!said)
            return line;
        if (others.length !== 1)
            return said[1].split(" and ").map(function (name) { return playerNameText(name); }).join(" and ") + " won: " + TableModel.why(said[2], false) + ".";
        var won = said[1] !== others[0];
        return (won ? "You won: " : playerNameText(others[0]) + " won: ") + TableModel.why(said[2], won) + ".";
    },

    /** The places in a game with more than two players: "2. Rey (out in round 3: Life Force depleted)". */
    places: function (ui) {
        var result = ui.allPlayerIds.length > 2 ? TableModel.result(ui) : null, list = $("<ol class='fb-places'></ol>");
        $.each(result ? result.order : [], function (i, place) {
            list.append($("<li></li>").attr("value", i + 1).text($.map(place, function (p) { return playerNameText(p.id) + (p.out ? " (" + p.out + ")" : ""); }).join(" and ")));
        });
        return list;
    },

    /** What the game paid, or why not: the server's answer of GET /notices/after as a sentence. */
    credits: function (paid) {
        var name = playerNameText(paid.opponent || "");
        switch (paid.why) {
            case "paid": return "+" + creditsText(paid.credits) + " for playing " + name + ".";
            case "same": return "No credits: you were already paid for a game with " + name + " this week.";
            case "week": return "No credits: you were paid for " + paid.opponents + " opponents this week already. A new week starts on Monday.";
            case "short": return "No credits: a game pays once it has had " + paid.turns + " turns, both players' together.";
            case "visitor": return "No credits: " + name + " plays without an account.";
            default: return "";
        }
    },

    /** The panel: how it ended, how it ran, and what one can do now. It stands beside the table and can be closed. */
    gameOver: function (where) {
        var that = this, ui = where.ui, others = Feedback.others(ui), box = $("<div id='afterGame'></div>");
        var button = function (words, run) { return $("<button type='button'></button>").text(words).button().click(run); };
        var ask = $("<div class='fb-ask'></div>"), answered = function (answer) {
            $.ajax({type: "POST", url: Feedback.server() + "/metrics/game", cache: false, dataType: "json", data: {gameId: getUrlParam("gameId"), answer: answer}});
        };
        // Who tells about a flagged moment has answered the question
        this.sayOff = function () {
            that.sayOff = null;
            answered("off");
            ask.empty();
        };
        ask.append($("<p></p>").text("How did the game run?"), button("Fine", function () {
            that.sayOff = null;
            answered("fine");
            ask.empty().append($("<p role='status'></p>").text("Good. Thank you."));
        }), " ", button("Something was off", function () {
            that.sayOff = null;
            answered("off");
            ask.empty().append($("<p role='status'></p>").text("Thank you for telling us."));
            that.open({ui: ui});
            that.words("broken");
        }));
        var more = $("<div class='fb-more'></div>");
        if (!ui.guestMode && others.length > 0)
            more.append(button(others.length === 1 ? "Thank " + playerNameText(others[0]) : "Thank a player", function () { that.open({ui: ui}, "thank"); }), " ");
        var flags = $("<div class='fb-flags'></div>"), money = $("<p class='fb-credits' role='status'></p>").hide();
        box.append($("<p class='fb-result'></p>").text(FeedbackForm.ending(ReplayControls.lineText(where.result), $.grep(ui.allPlayerIds, function (id) { return id !== ui.bottomPlayerId; }))), FeedbackForm.places(ui), money, ask, flags, more);
        // The log tells the places in a line of its own, which can come after the winner's
        setTimeout(function () { $(".fb-places", box).replaceWith(FeedbackForm.places(ui)); }, 1500);
        this.drawFlags(ui, flags);

        var buttons = {}, go = function (page) { return function () { location.href = GEMP_UI_ROOT + page; }; };
        if (ui.playNowMode)
            buttons["Play again"] = go("guest.html");
        else if (ui.allPlayerIds.length > 2)
            buttons["Play again"] = function () { ui.playAgain(); };
        if (ui.guestMode)
            buttons["Create an account"] = function () { location.href = PlayNow.accountUrl(); };
        else
            buttons["Go to Game Hall"] = goToHall;
        buttons["Stay here"] = function () { $(this).dialog("close"); };
        box.dialog({
            title: "Game over",
            dialogClass: "bug-report",
            resizable: false,
            width: Math.min(400, $(window).width() - 16),
            // Below the middle of a victory scene (#2018)
            position: window.gameViews && gameViews.celebrated ? {my: "center bottom", at: "center bottom-10", of: window} : {my: "center", at: "center", of: window},
            buttons: buttons,
            close: function () { $(this).dialog("destroy").remove(); }
        });
        if (!ui.guestMode && ui.allPlayerIds.length === 2 && others.length === 1)
            this.rematch(others[0], more);
        // A key that was meant for the game must not answer
        box.closest(".ui-dialog").attr("tabindex", -1).focus();
        this.findReplay(function (id) {
            more.append($("<a target='_blank' rel='noopener noreferrer'></a>").attr("href", GEMP_UI_ROOT + "game.html?replayId=" + encodeURIComponent(id)).text("Watch the replay").button());
        }, 3, !ui.guestMode && ui.allPlayerIds.length === 2 && others.length === 1 ? function (paid) {
            money.toggleClass("fb-paid", paid.credits > 0).text(FeedbackForm.credits(paid)).show();
        } : null);
    },

    /** The moments that were flagged during the game: each asks what was wrong. */
    drawFlags: function (ui, root) {
        var that = this, flags = Feedback.flags();
        root.empty();
        if (flags.length === 0)
            return;
        root.append($("<p></p>").text(flags.length === 1 ? "You flagged a moment. What was off?" : "You flagged " + flags.length + " moments. What was off?"));
        $.each(flags, function (i, moment) {
            $("<button type='button'></button>").text(Feedback.momentName(moment)).button().appendTo(root).click(function () {
                if (that.sayOff)
                    that.sayOff();
                that.open({ui: ui, flagged: moment}, "flagged");
            });
        });
    },

    unflag: function (ui, moment) {
        Feedback.keepFlags($.grep(Feedback.flags(), function (one) { return JSON.stringify(one) !== JSON.stringify(moment); }));
        this.drawFlags(ui, $("#afterGame .fb-flags"));
    },

    /** The same game again, once both ask for it. The panel asks the server every few seconds while it is open. */
    REMATCH_EVERY: 4000,

    /** For the hall, which may be open beside this page: this page goes to the rematch itself, so the hall must not open it too. */
    noteRematch: function (wants, gameId) {
        try {
            if (wants)
                localStorage.setItem("gemp.rematch", JSON.stringify({at: Date.now(), gameId: gameId || null}));
            else
                localStorage.removeItem("gemp.rematch");
        } catch (e) { /* then the hall opens it as well */ }
    },

    rematch: function (opponent, root) {
        var that = this, wants = false, going = false, name = playerNameText(opponent), timer = null;
        var button = $("<button type='button'></button>").text("Rematch").button(), said = $("<p class='fb-rematch' role='status'></p>").hide();
        var line = $("<div></div>").append(button, said).hide().prependTo(root);
        var ask = function () {
            clearTimeout(timer);
            if (!$("#afterGame").length) {
                that.noteRematch(false);
                return;
            }
            if (wants)
                that.noteRematch(true);
            $.ajax({
                type: "POST", url: Feedback.server() + "/hall/" + encodeURIComponent(getUrlParam("gameId")) + "/rematch", cache: false, dataType: "json", data: {wants: wants},
                success: function (answer) {
                    if (answer.gone) {
                        that.noteRematch(false);
                        button.hide();
                        said.toggle(wants).text(answer.gone);
                        return;
                    }
                    if (answer.gameId && wants) {
                        going = true;
                        that.noteRematch(true, answer.gameId);
                        location.href = GEMP_UI_ROOT + "game.html?gameId=" + encodeURIComponent(answer.gameId);
                        return;
                    }
                    line.show();
                    button.button("option", "label", wants ? "No rematch" : "Rematch");
                    said.toggle(wants || answer.opponentAsks).text(!wants ? name + " would like a rematch."
                        : answer.opponentLeft ? name + " has closed this window. To play somebody else, open a table in the Game Hall." : "Waiting for " + name + ". Same decks, same format.");
                    timer = setTimeout(ask, that.REMATCH_EVERY);
                },
                error: function () { timer = setTimeout(ask, that.REMATCH_EVERY); }
            });
        };
        // Who leaves does not want one any more, also not in the seconds that the server still counts the wish
        $(window).bind("pagehide", function () {
            if (wants && !going) {
                that.noteRematch(false);
                if (navigator.sendBeacon)
                    navigator.sendBeacon(Feedback.server() + "/hall/" + encodeURIComponent(getUrlParam("gameId")) + "/rematch", new URLSearchParams({wants: "false"}));
            }
        });
        button.click(function () {
            wants = !wants;
            that.noteRematch(wants);
            ask();
        });
        ask();
    },

    /**
     * The player's own replay, which is written when the game ends, and what the game paid them. The server never names the
     * opponent's. Asks again until both are there; money is null in a game that pays nothing.
     */
    findReplay: function (found, tries, money) {
        var that = this;
        $.ajax({
            type: "GET", url: Feedback.server() + "/notices/after", cache: false, dataType: "json", data: {gameId: getUrlParam("gameId")},
            success: function (answer) {
                that.replay = answer.replay;
                if (answer.credits && money) {
                    money(answer.credits);
                    money = null;
                }
                if (answer.replay && found) {
                    found(answer.replay);
                    found = null;
                }
                if ((found || money) && tries > 1)
                    setTimeout(function () { that.findReplay(found, tries - 1, money); }, 2000);
            }
        });
    }
};
