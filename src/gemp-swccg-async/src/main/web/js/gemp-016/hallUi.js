// Slice 1.3: Hall connection readout — mirrored from PlayersCouncil/gemp-lotr
// gemp-lotr-async/src/main/web/js/gemp-022/hallUi.js (HallConnectionIndicator).
// States: connecting / connected / reconnecting / disconnected. Hover/focus/click opens details popup.
// Wired into SWCCG's existing getHall/updateHall/hallErrorMap (no full LOTR poll rewrite).
var GUEST_ADOPT_FAILED_NOTICE = "Your account was created, but we couldn't move your Play now game to it. "
    + "The game is still saved for you as a guest: log out and open Play now in this browser to carry on.";

// #264 AC6: the name in a hall table's player entry: "Name (Side: deck)" -> "Name"; "(Side)" (a hidden seat) -> "".
// Names never hold "(" (#249), so the first " (" ends the name.
function tablePlayerName(entry) {
    var s = entry == null ? "" : String(entry);
    if (s.charAt(0) === "(")
        return "";
    var at = s.indexOf(" (");
    return at < 0 ? s : s.substring(0, at);
}

/** This page among the player's open halls. */
var HALL_PAGE = String(Math.random());

var HallConnectionIndicator = Class.extend({
	root: null,
	button: null,
	label: null,
	live: null,
	popup: null,

	state: null,
	lastUpdate: null,
	detail: null,
	pinned: false,

	LABELS: {
		connecting: "Connecting",
		connected: "Connected",
		reconnecting: "Reconnecting",
		disconnected: "Disconnected",
		loggedout: "Not logged in"
	},

	STATUS: {
		connecting: "Connecting to the Game Hall…",
		connected: "Connected: the Game Hall is updating live.",
		reconnecting: "Reconnecting: the Game Hall lost contact with the server and is retrying.",
		disconnected: "Disconnected: the Game Hall is not updating.",
		loggedout: "Not logged in: log in to see the Game Hall's tables and chat and to play."
	},

	init: function (root) {
		var that = this;
		this.root = root;
		this.button = root.find(".hall-connection-readout");
		this.label = root.find(".hall-connection-label");
		this.live = root.find(".hall-connection-live");
		this.popup = root.find(".hall-connection-popup");
		this.signin = root.find(".hall-connection-signin");
		this.signin.bind("click", function () {
			this.href = HallConnectionIndicator.loginUrl();
		});

		root.bind("mouseenter", function () {
			that.open(false);
		});
		root.bind("mouseleave", function () {
			if (!that.pinned && !that.keyboardFocusInside())
				that.close();
		});
		root.bind("focusin", function () {
			if (that.keyboardFocusInside())
				that.open(false);
		});
		root.bind("focusout", function (event) {
			if (!that.pinned && !(event.relatedTarget && $.contains(root[0], event.relatedTarget)))
				that.close();
		});
		this.button.bind("click", function () {
			if (that.pinned)
				that.close();
			else
				that.open(true);
		});
		root.bind("keydown", function (event) {
			var isEsc = event.key === "Escape" || event.keyCode === 27;
			if (isEsc && that.isOpen()) {
				that.close();
				that.button.trigger("focus");
			}
		});
		$(document).bind("click", function (event) {
			if (that.pinned && root.length && !$.contains(root[0], event.target) && root[0] !== event.target)
				that.close();
		});

		this.set("connecting");
	},

	keyboardFocusInside: function () {
		var active = document.activeElement;
		if (active == null || !this.root.length || !$.contains(this.root[0], active))
			return false;
		try {
			return active.matches(":focus-visible");
		} catch (e) {
			return true;
		}
	},

	isOpen: function () {
		return this.popup.length > 0 && !this.popup.prop("hidden");
	},

	open: function (pin) {
		this.pinned = this.pinned || pin;
		this.render();
		this.popup.prop("hidden", false);
		this.button.attr("aria-expanded", "true");
	},

	close: function () {
		this.pinned = false;
		this.popup.prop("hidden", true);
		this.button.attr("aria-expanded", "false");
	},

	set: function (state, detail) {
		var changed = state !== this.state;
		this.state = state;
		this.detail = detail || null;
		this.root.attr("data-state", state);
		this.label.text(this.LABELS[state] || state);
		if (this.signin != null)
			this.signin.prop("hidden", state !== "loggedout");
		if (changed) {
			var spoken = state === "loggedout" ? "Not logged in." : "Game Hall " + (this.LABELS[state] || state).toLowerCase() + ".";
			if (state === "disconnected" && this.detail != null && this.detail.message)
				spoken += " " + this.detail.message;
			this.live.text(spoken);
		}
		this.render();
	},

	updated: function (detail, serverTime) {
		this.lastUpdate = serverTime || null;
		if (this.state === "connected" && detail == null)
			detail = this.detail;
		this.set("connected", detail);
	},

	render: function () {
		if (!this.popup.length)
			return;
		this.popup.find(".hall-connection-popup-status").text(this.STATUS[this.state] || "");
		this.popup.find(".hall-connection-popup-updated").text("Last update: "
			+ (this.lastUpdate == null ? "none yet" : this.lastUpdate + " (server time)"))
			.prop("hidden", this.state === "loggedout" && this.lastUpdate == null);

		var message = this.popup.find(".hall-connection-popup-message").empty();
		if (this.detail != null && this.detail.message)
			message.append($("<span></span>").text(this.detail.message));
		if (this.detail != null && this.detail.action === "reload") {
			message.append(" ", $("<a class='hall-connection-reload'></a>")
				.attr("href", window.location.href)
				.text("Reload the page")
				.bind("click", function (event) {
					event.preventDefault();
					window.location.reload();
				}));
		} else if (this.detail != null && this.detail.action === "login") {
			message.append(" ", $("<a class='hall-connection-login'></a>")
				.attr("href", HallConnectionIndicator.loginUrl())
				.text(this.state === "loggedout" ? "Log in or register" : "Go to the main page to log in")
				.bind("click", function () {
					this.href = HallConnectionIndicator.loginUrl();
				}));
		}
		message.prop("hidden", message.is(":empty"));
	}
});

HallConnectionIndicator.loginUrl = function () {
	return GEMP_UI_ROOT;
};

// The bar along the top edge of the chat: drag it (or focus it and use the Up / Down arrow keys) to make the chat
// taller or shorter.  The height is kept in the chatResize cookie.
// Ported from PlayersCouncil/gemp-lotr hallUi.js HallChatResizer.  The height is applied at most once per animation
// frame, and while dragging nothing on the page takes the pointer or gets selected.
var HallChatResizer = Class.extend({
    chat: null,
    handle: null,
    drag: null,
    frame: null,

    COOKIE: "chatResize",
    DEFAULT_HEIGHT: 300,
    MIN_HEIGHT: 100,
    // room the rest of the page keeps when the chat is made as tall as it goes
    PAGE_RESERVE: 260,
    KEY_STEP: 20,

    init: function (chat) {
        var that = this;
        this.chat = chat;
        if (!chat.length)
            return;
        this.handle = $("<div class='ui-resizable-handle ui-resizable-n hall-chat-resizer' role='separator' tabindex='0'></div>")
            .attr("aria-orientation", "horizontal")
            .attr("aria-label", "Resize the chat")
            .attr("title", "Drag to resize the chat");
        chat.prepend(this.handle);

        // Without a stored height the chat takes its default, but never more than a third of a short window: on a
        // laptop screen the tables would otherwise be squeezed into a couple of rows before anything is dragged.
        var stored = parseInt($.cookie(this.COOKIE), 10);
        this.apply(isNaN(stored) ? Math.min(this.DEFAULT_HEIGHT, Math.round($(window).height() / 3)) : stored);

        this.handle.on("pointerdown", function (event) {
            that.start(event.originalEvent || event);
        });
        this.handle.on("lostpointercapture", function () {
            that.end();
        });
        this.handle.on("keydown", function (event) {
            var step = event.key === "ArrowUp" ? that.KEY_STEP : event.key === "ArrowDown" ? -that.KEY_STEP : 0;
            if (step === 0)
                return;
            event.preventDefault();
            that.apply(that.chat.height() + step);
            that.save();
        });
        $(window).on("resize.hallChatResize", function () {
            that.apply(that.chat.height());
        });
    },

    maxHeight: function () {
        return Math.max(this.MIN_HEIGHT, $(window).height() - this.PAGE_RESERVE);
    },

    apply: function (height) {
        var clamped = Math.round(Math.min(this.maxHeight(), Math.max(this.MIN_HEIGHT, height)));
        this.chat.height(clamped);
        this.handle.attr({"aria-valuemin": this.MIN_HEIGHT, "aria-valuemax": this.maxHeight(), "aria-valuenow": clamped});
        return clamped;
    },

    save: function () {
        $.cookie(this.COOKIE, this.chat.height(), {expires: 365});
    },

    start: function (event) {
        if (this.drag != null || (event.button != null && event.button !== 0))
            return;
        var that = this;
        // no text selection, no native drag
        if (event.preventDefault)
            event.preventDefault();
        this.drag = {startY: event.clientY, y: event.clientY, startHeight: this.chat.height(), pointerId: event.pointerId};
        try {
            if (event.pointerId != null && this.handle[0].setPointerCapture)
                this.handle[0].setPointerCapture(event.pointerId);
        } catch (e) {
            // capture is a nicety: the document listeners below do the work without it
        }
        $("body").addClass("hall-chat-resizing");
        $(document)
            .on("pointermove.hallChatResize", function (e) {
                that.move(e.originalEvent || e);
            })
            .on("pointerup.hallChatResize pointercancel.hallChatResize", function (e) {
                that.move(e.originalEvent || e);
                that.end();
            });
    },

    move: function (event) {
        if (this.drag == null || event.clientY == null)
            return;
        var that = this;
        this.drag.y = event.clientY;
        if (this.frame == null) {
            this.frame = window.requestAnimationFrame(function () {
                that.frame = null;
                that.applyDrag();
            });
        }
    },

    applyDrag: function () {
        if (this.drag != null)
            this.apply(this.drag.startHeight + (this.drag.startY - this.drag.y));
    },

    end: function () {
        if (this.drag == null)
            return;
        if (this.frame != null) {
            window.cancelAnimationFrame(this.frame);
            this.frame = null;
        }
        this.applyDrag();
        var pointerId = this.drag.pointerId;
        this.drag = null;
        $(document).off(".hallChatResize");
        $("body").removeClass("hall-chat-resizing");
        try {
            if (pointerId != null && this.handle[0].hasPointerCapture && this.handle[0].hasPointerCapture(pointerId))
                this.handle[0].releasePointerCapture(pointerId);
        } catch (e) {
            // already released
        }
        this.save();
    }
});

var GempSwccgHallUI = Class.extend({
    div:null,
    comm:null,
    chat:null,
    supportedFormatsInitialized:false,
    supportedFormatsSelect:null,
    decksSelect:null,
    opponentSelect:null,
    aiSkillSelect:null,
    aiDeckSelect:null,
    aiControlsDiv:null,
    aiTablesEnabled:true,
    lastAiDeckPlayerSide:null,
    deckOptions:[],
    tableDescInput:null,
    createTableButton:null,
    watchScenariosAsked:false,
    playerDeckSelect:null,
    libraryDeckSelect:null,
    playerDeckLabel:null,
    libraryDeckLabel:null,
    botPlayerDeckSelect:null,
    botLibraryDeckSelect:null,
    timerSelect:null,
    descRow:null,
    timerRow:null,
    tableAccess:null,
    keepOpenCheckbox:null,
    defaultFlowCheckbox:null,
    aiSkillRow:null,
    botPlayerDeckRow:null,
    botLibraryDeckRow:null,
    playerDeckRow:null,
    libraryDeckRow:null,
    playFormResult:null,
    hallPlayerNames:null,

    tablesDiv:null,
    buttonsDiv:null,
    controlsLeft:null,
    controlsRight:null,
    adminTab:null,
    userInfo:null,

    pocketDiv:null,
    pocketValue:null,
    hallChannelId: null,

    // Slice 1.3: LOTR-mirrored connection + Server Time on primary bar
    connection:null,
    connectionDiv:null,
    serverTimeDiv:null,
    serverTimeValue:null,

    // Slice 1: Deck-builder + Play primary chrome / overlay
    deckBuilderButton:null,
    playButton:null,
    playOverlay:null,
    playSelectionPanel:null,
    playFormPanel:null,
    playBotPanel:null,
    playBotFieldsHost:null,
    playFormTitle:null,
    playFormFields:null,
    playCasualChoice:null,
    playAiChoice:null,
    playLeagueChoice:null,
    playTournamentChoice:null,
    playTournamentSelectionPanel:null,
    playConstructedChoice:null,
    playSealedChoice:null,
    playDraftChoice:null,
    playCubeChoice:null,
    playTournamentPanel:null,
    playTournamentHeading:null,
    playLeagueEmpty:null,
    playLeaguePanel:null,
    leagueFormatSelect:null,
    leagueDecksSelect:null,
    leagueLibraryDecksSelect:null,
    leagueLibraryRow:null,
    leagueLibraryHelp:null,
    _leagueLibraryDeckVisible:false,
    leagueCreateButton:null,
    leagueResultDiv:null,
    playLeagueNextSteps:null,
    playLeagueList:null,
    playLeagueUI:null,
    leagueCache:null, // [{type,name,member,start,end}, ...]
    playBackButton:null,
    playMode:null, // "casual" | "ai" | "league" | "tournament"
    openedGameIds:null,
    pendingBotWin:null,
    leagueTypesLoaded:false,

    // Slice 1.1: Join table / queue deck picker overlay
    joinOverlay:null,
    joinPlayerDeckSelect:null,
    joinLibraryDeckSelect:null,
    joinLibraryDeckRow:null,
    _joinLibraryDeckVisible:true,
    joinSubmitButton:null,
    joinResultDiv:null,
    joinContextDiv:null,
    joinTitleEl:null,
    joinPending:null, // {kind:"table"|"queue", id, formatName, formatCode, collectionCode, contextLabel}
    // #90: deck size is chosen at setup; the server publishes the supported range on the hall element
    minSupportedDeckSize:40,
    maxSupportedDeckSize:100,
    deckLoadGen:0,
    joinDeckLoadGen:0,
    lastServerTime:null,
    serverClockOffset:null,
    AGE_REFRESH_MS:1000,

    init:function (div, url, chat) {
        this.div = div;
        if (typeof Card !== "undefined" && Card.applyFoilPresentation)
            Card.applyFoilPresentation();
        this.comm = new GempSwccgCommunication(url, function (xhr, ajaxOptions, thrownError) {
            if (thrownError != "abort") {
                if (xhr != null) {
                    if (xhr.status == 401) {
                        chat.appendMessage("Game hall problem - You're not signed in. <a href='index.html?return=" + encodeURIComponent(window.location.pathname + window.location.search) + "'>Sign in</a> and you'll come back here.", "warningMessage");
                        return;
                    } else {
                        chat.appendMessage("The game hall had a problem communicating with the server (" + xhr.status + "), no new updates will be displayed.", "warningMessage");
                        chat.appendMessage("Reload the browser page (press F5) to resume the game hall functionality.", "warningMessage");
                        return;
                    }
                }
                chat.appendMessage("The game hall had a problem communicating with the server, no new updates will be displayed.", "warningMessage");
                chat.appendMessage("Reload the browser page (press F5) to resume the game hall functionality.", "warningMessage");
            }
        });
        this.chat = chat;
        if (getUrlParam("scenario") == "battle-damage-30") {
            window.location.replace(GEMP_UI_ROOT + "game.html?replayId=scenario$battle-damage-30");
            return;
        }
        this.showGuestCarryOverNotice();
        this.readyChecks = {};
        this.readyModals = {};
        this.invites = TableInvites.onPage(this);
        this.offeredGames = {};
        this.signedUpEvents = {};
        this.inTournament = false;
        var thatHall = this;
        this.chat.tournamentCallback = function(from, message) {
            var thisName = (thatHall.userInfo && thatHall.userInfo.name) ? thatHall.userInfo.name : null;
            if (from == "TournamentSystem" && thatHall.inTournament) {
                thatHall.showDialog("Tournament Update", message, 400);
            } else if (from && from.indexOf("TournamentSystemTo:") == 0) {
                var users = from.substring("TournamentSystemTo:".length).split(";");
                if (thisName != null && $.inArray(thisName, users) >= 0)
                    thatHall.showDialog("Tournament Update", message, 400);
            }
        };
        this.hallPlayerNames = [];
        var thatChat = this;
        this.chat.playerListener = function (players) {
            var names = [];
            var i;
            for (i = 0; i < (players || []).length; i++) {
                var bare = thatChat.bareHallPlayerName(players[i]);
                if (bare)
                    names.push(bare);
            }
            thatChat.hallPlayerNames = names;
        };

        // The hall's own chrome is markup in hall.html (the shell ported from the LOTR hall): the collapsible table
        // sections, the main bar (connection readout, Deck-builder, Play, server clock) and the chat.  This class
        // fills them in and wires them up; it no longer builds or positions them.
        this.tablesDiv = $("#tablesDiv");

        var hallSettings = this.readHallSettings();
        for (var slot = 0; slot < this.HALL_SETTINGS_SLOTS.length; slot++) {
            var section = this.HALL_SETTINGS_SLOTS[slot];
            if (section != null)
                this.initTable(hallSettings[slot] == "1", section.header, section.content);
        }

        var that = this;

        // The main bar: connection readout at the left, Deck-builder and Play in the middle, the server clock at the
        // right (LOTR hall.html .buttons-gutter).
        this.connectionDiv = $("#hall-connection");
        this.controlsLeft = $(".hall-primary-actions");
        this.deckBuilderButton = $("#deckbuilder-button");
        this.playButton = $("#open-table-button");
        $(this.playButton).button().click(function () {
            that.openPlayOverlay();
        });
        $(this.deckBuilderButton).button();
        $("#find-decks-button, #find-decks-more").button();

        this.serverTimeDiv = $(".hall-server-time");
        this.serverTimeValue = $(".hall-server-time-value");

        // The Game Hall sub-bar: Feedback, the SWCCG Wiki and the Merchant, as buttons.
        $("#feedback-button").button().click(function () { Feedback.open({hall: that}); });
        $("#how-to-test-button").button().toggle(GEMP_UI_ROOT !== "/play/"); // not on the live site
        $("#wiki-button").button();
        $("#merchant-button").button();
        // #504: Sign out posts to Play's own server path (older hosts serve it at the root).
        $("#signout-form").attr("action", GEMP_SERVER + "/oidc/logout");
        // #504: once Sign out is pressed the Play session ends at once, so a pending hall request comes back 401.
        // Mark the page as signing out so that 401 does not start a silent sign-in that would replace the sign-out landing.
        $("#signout-form").on("submit", function () {
            swccgMarkSigningOut();
        });
        $("#signout-button").button();
        $("#account-link").button();

        this.connection = new HallConnectionIndicator(this.connectionDiv);
        // Drag (or focus and arrow) the bar on top of the chat to make it taller or shorter.
        this.chatResizer = new HallChatResizer($("#chat"));
        // Server Time and waiting/playing table clocks tick locally every second.
        setInterval(function () {
            that.refreshTableAges();
        }, this.AGE_REFRESH_MS);
        // Currency / pocket removed from primary bar (still tracked for merchant elsewhere via pocketValue)

        // Create-table form controls live in the Play overlay (not the always-visible strip)
        this.supportedFormatsSelect = $("<select class='play-form-select' style='width: 175px'></select>");
        this.supportedFormatsSelect.hide();
        this.supportedFormatsSelect.change(function () {
            that.updateGameOptions();
            var fmt = that.playFormatCode();
            if (fmt)
                that.updateDecks(fmt, "default");
        });

        this.createTableButton = $("<button type='button' class='play-submit-button'>Create table</button>");
        $(this.createTableButton).button().click(function () {
            that.submitCreateTable();
        });
        this.createTableButton.hide();


        this.decksSelect = $("<select class='play-form-select' style='width: 300px'></select>");
        this.decksSelect.hide();

        this.playerDeckSelect = $("<select class='play-form-select'></select>");
        this.libraryDeckSelect = $("<select class='play-form-select'></select>");
        this.botPlayerDeckSelect = $("<select class='play-form-select'></select>");
        this.botLibraryDeckSelect = $("<select class='play-form-select'></select>");
        this.aiDeckSelect = $("<select class='play-form-select' style='width: 280px'></select>");
        this.aiDeckSelect.hide();

        this.bindExclusiveDeckPair(this.playerDeckSelect, this.libraryDeckSelect, function () {
            that.updateBotDeckSelects();
        });
        this.bindExclusiveDeckPair(this.botPlayerDeckSelect, this.botLibraryDeckSelect, function () {
            // the library deck offered to the player is of the other side
            $.each(that.playPickers || [], function (i, picker) { if (picker.help) picker.help.draw(); });
        });

        // Kept as hidden state for the shared createTable API (submenu picks human vs AI)
        this.opponentSelect = $("<select style='width: 110px'></select>");
        this.opponentSelect.append("<option value='human'>vs Human</option>");
        this.opponentSelect.append("<option value='ai'>vs Bot</option>");
        this.opponentSelect.hide();
        this.opponentSelect.change(function () { that.updateAiDecksForSelection(); });

        this.aiSkillSelect = $("<select class='play-form-select' style='width: 160px'></select>");
        this.aiSkillSelect.append("<option value='BEGINNER'>Beginner (OzzelBot)</option>");
        this.aiSkillSelect.append("<option value='ADVANCED'>Advanced (YodaBot)</option>");
        this.aiSkillSelect.append("<option value='RANDO'>Elite (Rando_Cal)</option>");

        this.aiControlsDiv = $("<div class='play-ai-controls'></div>");
        this.aiSkillRow = $("<div class='play-form-row'></div>");
        this.aiSkillRow.append("<span class='play-form-label'>Bot skill</span>");
        this.aiSkillRow.append(this.aiSkillSelect);
        this.aiControlsDiv.append(this.aiSkillRow);
        this.aiControlsDiv.hide();

        this.timerSelect = $("<select class='play-form-select'></select>");
        this.timerSelect.append("<option value='default'>Default (45m/6m)</option>");
        this.timerSelect.append("<option value='blitz'>Blitz! (25m/3m)</option>");
        this.timerSelect.append("<option value='WC'>Championship (20m/10m)</option>");
        this.timerSelect.append("<option value='slow'>Slow (80m/10m)</option>");
        this.timerSelect.append("<option value='glacial'>Glacial (1d/1d)</option>");
        var lastTimer = $.cookie("unranked-table-last-timer");
        if (lastTimer)
            this.timerSelect.val(lastTimer);
        this.timerSelect.change(function () {
            $.cookie("unranked-table-last-timer", that.timerSelect.val(), { expires:365 });
        });

        this.keepOpenCheckbox = $("<label class='play-private-label'><input type='checkbox' id='keepWindowOpenCheckbox'> Keep this window open</label>");
        this.defaultFlowCheckbox = $("<label class='play-private-label'><input type='checkbox' id='defaultFlowCheckbox'> Always start with this choice</label>");
        this.defaultFlowCheckbox.find("input").change(function () {
            if (this.checked) {
                $.cookie("play-default-flow", that.playMode, { expires:365 });
            } else if ($.cookie("play-default-flow") === that.playMode) {
                $.cookie("play-default-flow", "", { expires:365 });
            }
        });

        this.tableDescInput = $("<input id='tableDescInput' class='play-form-input' type='text' maxlength='50' style='width: 220px;' placeHolder='Description (optional)'>");

        this.buildPlayOverlay();
        this.buildJoinOverlay();
        // the bar that filters and sorts the table lists
        this.lists = window.HallLists && window.FormatPicker && window.PickerSettings
            ? new HallLists(this.tablesDiv, this.supportedFormatsSelect, this.comm) : null;
        // tables for more than two players (docs/multiplayer.md)
        this.seatsPanel = typeof TableSeatsPanel !== "undefined" && TableSeatsPanel ? new TableSeatsPanel(this) : null;
        // "Race again" after a Podrace leads here
        if (this.podracePanel != null && getUrlParam("podrace"))
            this.showPodracePanel();
        // "Duel again" after a lightsaber match leads here
        if (this.lightsaberPanel != null && getUrlParam("lightsaber"))
            this.showLightsaberPanel();
        // "Play again" after a Senate battle leads here
        if (this.senatePanel != null && getUrlParam("senate"))
            this.showSenatePanel();
        // and after an Asteroid Dogfight here
        if (this.asteroidPanel != null && getUrlParam("asteroids"))
            this.showAsteroidPanel();
        // "Play again" in a finished game leads here
        if (this.seatsPanel != null && getUrlParam("seats"))
            this.seatsPanel.openNew(getUrlParam("seats"));

        this.adminTab = $("#admin-tab");
        this.adminTab.hide();
        
        this.comm.getPlayerInfo(function(json)
            { 
                that.userInfo = json;
                // #135: game settings saved on the account, used by the Play and Create Tournament forms
                that.comm.getGameSettings(function (settings) {
                    that.accountGameSettings = settings || {};
                    if (window.PickerSettings)
                        PickerSettings.of(that.comm).take(that.accountGameSettings);
                    if (that.playMode === "tournament")
                        that.tournamentOptionsForm.settingsArrived();
                    else if (that.playMode === "casual" || that.playMode === "ai")
                        that.gameOptionsForm.settingsArrived();
                }, {"0": function () {}, "401": function () {}, "404": function () {}, "500": function () {}});
                if(    that.userInfo.type.includes("a")      //admin
                    || that.userInfo.type.includes("l")  //league admin
                    || that.userInfo.type.includes("p")  //playtesting admin
                    || that.userInfo.type.includes("m")) //commentator admin
                {
                    that.adminTab.show();
                }
                else
                {
                    that.adminTab.hide();
                }
            });

        this.updateCreateTableLabel();

        this.getHall();
        this.refreshUnfinishedGames();
    },

    refreshUnfinishedGames: function () {
        var that = this;
        var participantId = getUrlParam("participantId");
        $.getJSON(GEMP_SERVER + "/hall/unfinished" + (participantId ? "?participantId=" + encodeURIComponent(participantId) : ""), function (games) {
            var box = $("#unfinishedGames").empty();
            that.unfinishedCount = games ? games.length : 0;
            that.showYours();
            if (!that.unfinishedCount)
                return;
            games.forEach(function (game) {
                var row = $("<div class='hall-unfinished'></div>");
                var label = "Saved: " + (game.event || "Casual") + " vs " + game.opponent + ", turn " + game.turn;
                if (game.canContinue === false)
                    label += ". This game can't be continued from where it stopped. The cards no longer play the same way. Putting the table up starts the pairing again from the beginning.";
                row.append($("<span></span>").text(label));
                row.append($("<button type='button'></button>").text("Put up table").button().click(function () {
                    $.post(GEMP_SERVER + "/hall/unfinished/table", {gameId: game.gameId, participantId: participantId})
                        .fail(function (xhr) { alert(xhr.getResponseHeader("message") || "The table could not be put up."); })
                        .done(function () { that.refreshUnfinishedGames(); });
                }));
                row.append($("<button type='button'></button>").text("Concede").button().click(function () {
                    if (!confirm("Concede this unfinished game? You lose and your opponent wins."))
                        return;
                    $.post(GEMP_SERVER + "/hall/unfinished/concede", {gameId: game.gameId, participantId: participantId})
                        .fail(function (xhr) { alert(xhr.getResponseHeader("message") || "The game could not be conceded."); })
                        .done(function () { that.refreshUnfinishedGames(); });
                }));
                box.append(row);
            });
        });
    },


    /** "Your tables" is there while the player has any, saved games included. */
    showYours: function () {
        var count = $("table.yourTables tr", this.tablesDiv).length - 1 + (this.unfinishedCount || 0);
        $("#yourTables").prop("hidden", count === 0);
        $("#yourTablesHeader .count").text("(" + count + ")");
    },

    // Cookie "hallSettings": one "1" / "0" per section, in this order, telling whether it was left open.  The order
    // is the one the hall has always written, so cookies from before the shell was rebuilt still line up.
    HALL_SETTINGS_DEFAULT: "0|0|1|1|0",
    HALL_SETTINGS_SLOTS: [
        {header: "queuesHeader", content: "queuesContent"},
        {header: "tournamentsHeader", content: "tournamentsContent"},
        {header: "waitingTablesHeader", content: "waitingTablesContent"},
        {header: "playingTablesHeader", content: "playingTablesContent"},
        {header: "finishedTablesHeader", content: "finishedTablesContent"}
    ],

    readHallSettings: function() {
        return ($.cookie("hallSettings") || this.HALL_SETTINGS_DEFAULT).split("|");
    },

    // A collapsible section of the hall: the header in hall.html is a <button class="eventHeader"> (so Enter and
    // Space work like a click, and screen readers hear whether it is open) in front of its content div.
    initTable: function(displayed, headerID, contentID) {
        var header = $("#" + headerID);
        var content = $("#" + contentID);
        var that = this;
        if (!header.length || !content.length)
            return;

        if (header.find(".disclosureTriangle").length === 0)
            header.prepend("<span class='disclosureTriangle' aria-hidden='true'></span>");
        header.attr("aria-controls", contentID);

        header.off("click").on("click", function () {
            content.toggleClass("hidden").toggle("blind", {}, 200);
            header.toggleClass("expanded");
            header.attr("aria-expanded", header.hasClass("expanded") ? "true" : "false");
            that.updateHallSettings();
        });

        if (displayed) {
            content.removeClass("hidden").show();
            header.addClass("expanded");
        } else {
            content.addClass("hidden").hide();
            header.removeClass("expanded");
        }
        header.attr("aria-expanded", displayed ? "true" : "false");
    },

    updateHallSettings: function() {
        var settings = this.readHallSettings();
        for (var i = 0; i < this.HALL_SETTINGS_SLOTS.length; i++) {
            var content = $("#" + this.HALL_SETTINGS_SLOTS[i].content);
            if (content.length)
                settings[i] = content.hasClass("hidden") ? "0" : "1";
        }
        $.cookie("hallSettings", settings.join("|"), { expires:365 });
    },

    // Tournaments in Progress and Recurring Events are server-run events this hall does not always have: their
    // sections show only while the server is sending rows for them, so an ordinary hall is not full of empty
    // headers.  (In the old hall those two sections were commented out altogether, which hid the rows as well.)
    OPTIONAL_SECTIONS: [
        {header: "tournamentsHeader", content: "tournamentsContent", table: "table.tournaments"},
        {header: "queuesHeader", content: "queuesContent", table: "table.queues"}
    ],

    syncSectionVisibility: function() {
        for (var i = 0; i < this.OPTIONAL_SECTIONS.length; i++) {
            var section = this.OPTIONAL_SECTIONS[i];
            var header = $("#" + section.header);
            var content = $("#" + section.content);
            if (!header.length)
                continue;
            var rows = $("tr", $(section.table, this.tablesDiv)).length - 1;
            if (rows > 0) {
                header.show();
                if (header.hasClass("expanded"))
                    content.show();
            } else {
                header.hide();
                content.hide();
            }
        }
    },

    buildPlayOverlay:function() {
        var that = this;

        // Prefer markup in hall.html when present; otherwise build the overlay at runtime
        var existing = $("#create-table-popup");
        if (existing.length > 0) {
            this.playOverlay = existing;
            this.playOverlay.empty();
        } else {
            this.playOverlay = $("<div id='create-table-popup' class='play-flow' style='display:none'></div>");
            $("body").append(this.playOverlay);
        }

        var backdrop = $("<div class='play-flow-backdrop' aria-hidden='true'></div>");
        backdrop.click(function () { that.closePlayOverlay(); });

        var panel = $("<div class='play-flow-panel' role='dialog' aria-modal='true' aria-label='Play'></div>");

        var header = $("<div class='play-flow-header'></div>");
        this.playBackButton = $("<button type='button' id='create-table-back-button' class='play-back-button'>&lt; Back</button>");
        this.playBackButton.click(function () {
            if (that.playTournamentPanel != null && that.playTournamentPanel.is(":visible")) {
                that.showTournamentInfo();
            } else if (that.playSabaccPanel != null && that.playSabaccPanel.is(":visible")) {
                that.showPlaySelection();
            } else if (that.podracePanel != null && that.podracePanel.isOpen()) {
                that.showPlaySelection();
            } else if (that.lightsaberPanel != null && that.lightsaberPanel.isOpen()) {
                that.showPlaySelection();
            } else if (that.senatePanel != null && that.senatePanel.isOpen()) {
                that.showPlaySelection();
            } else if (that.asteroidPanel != null && that.asteroidPanel.isOpen()) {
                that.showPlaySelection();
            } else if (that.wompHuntPanel != null && that.wompHuntPanel.isOpen()) {
                that.showPlaySelection();
            } else if (that.playFormPanel.is(":visible")
                    || (that.playBotPanel != null && that.playBotPanel.is(":visible"))
                    || (that.playTournamentSelectionPanel != null && that.playTournamentSelectionPanel.is(":visible"))
                    || (that.playLeaguePanel != null && that.playLeaguePanel.is(":visible"))) {
                that.showPlaySelection();
            } else {
                that.closePlayOverlay();
            }
        });
        header.append(this.playBackButton);
        this.playFlowTitle = $("<span class='play-flow-title'>What do you want to play?</span>");
        header.append(this.playFlowTitle);
        header.append($("<button type='button' class='play-close-button' title='Close'>×</button>").click(function () {
            that.closePlayOverlay();
        }));
        panel.append(header);

        // Slice 1.4: LOTR-mirrored 4-way Create Table selection (Bot, Casual, League, Tournament)

        this.playSelectionPanel = $("<div id='create-table-selection' class='play-selection'></div>");
        this.playAiChoice = $("<button type='button' id='create-bot-table-button' class='play-choice-button'><span class='play-choice-title'><span class='bigger-icon icon-bot' aria-hidden='true'></span><span>Play Against Bots (Beta)</span></span><span class='play-subtitle'>A practice game against a computer opponent.</span></button>");
        this.playCasualChoice = $("<button type='button' id='create-unranked-table-button' class='play-choice-button'><span class='play-choice-title'><span class='bigger-icon icon-unranked' aria-hidden='true'></span><span>Open Casual Table</span></span><span class='play-subtitle'>A 1-on-1 game against another player.</span></button>");
        this.playLeagueChoice = $("<button type='button' id='create-league-table-button' class='play-choice-button'><span class='play-choice-title'><span class='bigger-icon icon-league' aria-hidden='true'></span><span>Open League Table</span></span><span class='play-subtitle'>Join a multi-week league and participate in themed Sealed or Constructed events of all kinds.</span></button>");
        this.playTournamentChoice = $("<button type='button' id='create-tournament-button' class='play-choice-button'><span class='play-choice-title'><span class='bigger-icon icon-tournament' aria-hidden='true'></span><span>Create Tournament</span></span><span class='play-subtitle'>Host an event that other players sign up for.</span></button>");
        this.playAiChoice.button().click(function () { that.showPlayForm("ai"); });
        this.playCasualChoice.button().click(function () { that.showPlayForm("casual"); });
        this.playLeagueChoice.button().click(function () { that.showLeaguePanel(); });
        this.playTournamentChoice.button().click(function () { that.showTournamentInfo(); });
        // LOTR order: Bot, Casual, League, Tournament
        this.playSelectionPanel.append(this.playAiChoice);
        this.playSelectionPanel.append(this.playCasualChoice);
        this.playSelectionPanel.append(this.playLeagueChoice);
        this.playSabaccChoice = $("<button type='button' id='create-sabacc-button' class='play-choice-button'><span class='play-choice-title'><svg width='28' height='28' viewBox='0 0 42 42' aria-hidden='true'><g fill='none' stroke='#b388ff' stroke-width='2'><rect x='6' y='12' width='14' height='20' rx='2' transform='rotate(-16 13 22)'/><rect x='22' y='12' width='14' height='20' rx='2' transform='rotate(16 29 22)'/></g><rect x='14' y='8' width='14' height='22' rx='2' fill='#b388ff'/></svg><span>Sabacc</span><span class='sabacc-beta-tag'>Beta</span></span><span class='play-subtitle'>Play a hand of sabacc. Closest to 11 wins.</span></button>");
        this.playSabaccChoice.button().click(function () { that.showSabaccPanel(); });
        this.playSelectionPanel.append(this.playTournamentChoice);
        // The free table (ticket 2017) has a page of its own
        this.playSelectionPanel.append($("<button type='button' id='free-table-button' class='play-choice-button'><span class='play-choice-title'><svg width='28' height='28' viewBox='0 0 42 42' aria-hidden='true'><path d='M9 12h24l7 20H2z' fill='#2f5f8f'/><rect x='13' y='6' width='10' height='14' rx='1.5' fill='#f2c14e' transform='rotate(-12 18 13)'/><rect x='22' y='15' width='10' height='14' rx='1.5' fill='#dfeaf6' transform='rotate(9 27 22)'/></svg><span>Free Table</span><span class='sabacc-beta-tag'>Beta</span></span><span class='play-subtitle'>No rules: lay down your decks and move the cards yourselves. For one to eight.</span></button>")
            .button().click(function () { window.location.href = "freetable.html"; }));
        // Sabacc is a Beta on Test and Play (ticket 1641)
        this.playSelectionPanel.append(this.playSabaccChoice);
        // The Light Side Campaign has a page of its own; shown once the server has it
        this.playStoryChoice = $("<button type='button' id='story-campaign-button' class='play-choice-button'><span class='play-choice-title'><svg width='28' height='28' viewBox='0 0 42 42' aria-hidden='true'><circle cx='15' cy='16' r='7' fill='#ffd27a'/><circle cx='28' cy='12' r='4' fill='#ff9c5a'/><path d='M2 34 Q14 25 24 31 T40 28 V38 H2 Z' fill='#d99a33'/></svg><span>SWCCG: The Greater Cause</span><span class='sabacc-beta-tag'>Beta</span></span><span class='play-subtitle'>The Light Side campaign: a story played with SWCCG games against the computer.</span></button>");
        this.playStoryChoice.button().click(function () { that.openCampaign("story-campaign.html"); }).hide();
        this.playSelectionPanel.append(this.playStoryChoice);
        $.ajax({ type: "GET", url: GEMP_SERVER + "/story", cache: false, dataType: "json",
            data: getUrlParam("participantId") != null ? { participantId: getUrlParam("participantId") } : {},
            // the server answers only those who may see it (docs/story-campaign.md)
            success: function () { that.playStoryChoice.show(); } });
        // Podracing: its panel is in podraceSetup.js
        if (typeof PodracePanel !== "undefined" && PodracePanel) {
            this.podracePanel = new PodracePanel(this);
            this.playSelectionPanel.append(this.podracePanel.choiceButton());
        }
        // Lightsaber Combat Dueling: its panel is in lightsaberSetup.js
        if (typeof LightsaberPanel !== "undefined" && LightsaberPanel) {
            this.lightsaberPanel = new LightsaberPanel(this);
            this.playSelectionPanel.append(this.lightsaberPanel.choiceButton());
        }
        // Senate Politics: its panel is in senateBattleSetup.js
        if (typeof SenateBattlePanel !== "undefined" && SenateBattlePanel) {
            this.senatePanel = new SenateBattlePanel(this);
            this.playSelectionPanel.append(this.senatePanel.choiceButton());
        }
        // Asteroid Dogfight: its panel is in asteroidSetup.js
        if (typeof AsteroidPanel !== "undefined" && AsteroidPanel) {
            this.asteroidPanel = new AsteroidPanel(this);
            this.playSelectionPanel.append(this.asteroidPanel.choiceButton());
        }
        // Never Tell Me The Odds: its choices are on its own page; shown where the server has it open
        var oddsButton;
        this.playSelectionPanel.append(oddsButton = $("<button type='button' id='create-odds-button' class='play-choice-button'><span class='play-choice-title'>"
            + "<svg width='28' height='28' viewBox='0 0 42 42' style='flex:none' aria-hidden='true'>"
            + "<rect x='6' y='9' width='20' height='27' rx='3' fill='#6b7d71'/><rect x='11' y='6' width='20' height='27' rx='3' fill='#98b3a1'/>"
            + "<rect x='16' y='3' width='20' height='27' rx='3' fill='#ffb32e'/><text x='26' y='22' font-size='14' font-weight='700' text-anchor='middle' fill='#1b1303'>3</text></svg>"
            + "<span>Never Tell Me The Odds</span><span class='sabacc-beta-tag senate-beta-tag'>Beta</span></span>"
            + "<span class='play-subtitle'>An insert ticks inside your deck. Droids have the numbers, but only the others can Force drain.</span></button>")
            .button().click(function () { window.location.href = "odds.html"; }).hide());
        $.ajax({ url: GEMP_SERVER + "/odds/setup", dataType: "json", timeout: 20000, success: function () { oddsButton.show(); } });
        if (typeof WompHuntPanel !== "undefined" && WompHuntPanel) {
            this.wompHuntPanel = new WompHuntPanel(this);
            this.playSelectionPanel.append(this.wompHuntPanel.choiceButton());
        }
        panel.append(this.playSelectionPanel);

        this.playTournamentSelectionPanel = $("<div id='create-tournament-selection' class='play-selection' style='display:none'></div>");
        this.playConstructedChoice = $("<button type='button' id='create-constructed-tournament-button' class='play-choice-button'><span class='play-choice-title'><span class='bigger-icon icon-constructed' aria-hidden='true'></span><span>Constructed</span></span><span class='play-subtitle'>Host an event where players bring their own Light and Dark decks.</span></button>");
        this.playSealedChoice = $("<button type='button' id='create-sealed-tournament-button' class='play-choice-button'><span class='play-choice-title'><span class='bigger-icon icon-sealed' aria-hidden='true'></span><span>Sealed</span></span><span class='play-subtitle'>Players open a product, build decks from those cards, and play.</span></button>");
        this.playDraftChoice = $("<button type='button' id='create-draft-tournament-button' class='play-choice-button'><span class='play-choice-title'><span class='bigger-icon icon-draft' aria-hidden='true'></span><span>Draft</span></span><span class='play-subtitle'>Players draft cards in order, build decks, and play.</span></button>");
        this.playCubeChoice = $("<button type='button' id='create-cube-tournament-button' class='play-choice-button'><span class='play-choice-title'><span class='bigger-icon icon-cube' aria-hidden='true'></span><span>Cube</span></span><span class='play-subtitle'>Players draft from a cube, build decks, and play.</span></button>");
        this.playConstructedChoice.button().click(function () { that.showTournamentForm("constructed"); });
        this.playSealedChoice.button().click(function () { that.showTournamentForm("sealed"); });
        this.playDraftChoice.button().click(function () { that.showTournamentForm("draft"); });
        this.playCubeChoice.button().click(function () { that.showTournamentForm("cube"); });
        this.playTournamentSelectionPanel.append(this.playConstructedChoice);
        this.playTournamentSelectionPanel.append(this.playSealedChoice);
        this.playTournamentSelectionPanel.append(this.playDraftChoice);
        this.playTournamentSelectionPanel.append(this.playCubeChoice);
        panel.append(this.playTournamentSelectionPanel);

        // Sabacc (ticket 89): a table is a GEMP game. The AI dealer deals on the game engine; others may
        // watch and chat unless Private Mode is on. This panel only sets the table up.
        this.sabaccHouseSelect = $("<select class='play-form-select'></select>");
        this.sabaccYourSelect = $("<select class='play-form-select'></select>");
        this.sabaccLibrarySelect = $("<select class='play-form-select'></select>");
        this.playSabaccPanel = $("<div id='create-sabacc-table' class='table-form inner-table-form' style='display:none'></div>");
        this.playSabaccPanel.append("<h1 class='play-form-heading'>Sabacc <span class='sabacc-beta-tag'>Beta</span></h1>");
        this.sabaccMoney = $("<p class='play-subtitle'></p>");
        this.playSabaccPanel.append(this.sabaccMoney);
        // The campaign (ticket 1802): Lando left you stranded on Tatooine; win your way back to Cloud City
        var campaignBanner = $("<div class='sabacc-campaign-banner'></div>");
        campaignBanner.append($("<div class='sabacc-campaign-text'></div>")
            .append($("<div class='sabacc-campaign-title'></div>").text("Campaign: The Long Way Back"))
            .append($("<div class='sabacc-campaign-blurb'></div>").text("Lando left you stranded on Tatooine. Win your way to Cloud City.")));
        var campaignButton = $("<button type='button'>Campaign</button>");
        campaignButton.button().click(function () { that.openCampaign("campaign.html"); });
        campaignBanner.append(campaignButton);
        this.playSabaccPanel.append(campaignBanner);
        this.playSabaccPanel.append("<p class='play-subtitle'><a href='friend.html'>Play with friends instead</a>: two, or up to eight at one table.</p>");
        // shown once the server has the campaign (Test first, then Play)
        campaignBanner.hide();
        $.ajax({ type: "GET", url: GEMP_SERVER + "/sabacc/campaign", cache: false, dataType: "json",
            data: getUrlParam("participantId") != null ? { participantId: getUrlParam("participantId") } : {},
            success: function () { campaignBanner.show(); } });
        this.sabaccDealerRow = $("<div class='play-form-row'></div>");
        this.sabaccDealerRow.append("<span class='play-form-label'>Dealer</span>");
        this.sabaccDealerSelect = $("<select class='play-form-select'></select>");
        this.sabaccDealerRow.append(this.sabaccDealerSelect);
        this.playSabaccPanel.append(this.sabaccDealerRow);
        this.sabaccStakesRow = $("<div class='play-form-row'></div>");
        this.sabaccStakesRow.append("<span class='play-form-label'>Stakes</span>");
        this.sabaccStakesSelect = $("<select class='play-form-select'></select>");
        this.sabaccStakesSelect.append("<option value='credits'>Credits</option><option value='fun'>For fun</option>");
        this.sabaccStakesRow.append(this.sabaccStakesSelect);
        this.playSabaccPanel.append(this.sabaccStakesRow);
        // One deck of three (Bill, 24 Dec 2026): a Sabacc Deck (any dealer's; the table's dealer's own deck is the
        // default and recommended), one of your decks, or a GEMP library deck. Picking from a list chooses that row;
        // the lists stay clickable (a disabled list could not be).
        this.sabaccDeckRows = {};
        var sabaccDeckGroup = $("<div class='sabacc-deck-choice' role='radiogroup' aria-label='Deck'></div>");
        var thatDeck = this;
        var addDeckRow = function (value, label, control) {
            var row = $("<label class='play-form-row play-form-deck-row sabacc-deck-row'></label>");
            var radio = $("<input type='radio' name='sabaccDeckChoice'>").attr("value", value);
            row.append(radio).append($("<span class='play-form-label'></span>").text(label));
            if (control) {
                row.append(control);
                control.bind("mousedown focus", function () { thatDeck.sabaccChooseDeck(value); });
                control.bind("change", function () { thatDeck.sabaccChooseDeck(value); });
            }
            radio.bind("change", function () { thatDeck.sabaccChooseDeck(value); });
            thatDeck.sabaccDeckRows[value] = { row: row, radio: radio, control: control };
            sabaccDeckGroup.append(row);
            return row;
        };
        addDeckRow("sabacc", "Sabacc Deck", this.sabaccHouseSelect);
        this.sabaccHouseSelect.bind("change", function () { thatDeck.sabaccHousePicked = true; });
        addDeckRow("own", "Your Deck", this.sabaccYourSelect);
        addDeckRow("library", "Library Deck", this.sabaccLibrarySelect);
        this.playSabaccPanel.append(sabaccDeckGroup);
        this.sabaccFairCheckbox = $("<label class='play-private-label'><input type='checkbox' id='sabaccFairDecks'> No wild or clone cards (every card counts its destiny)</label>");
        this.sabaccPrivateCheckbox = $("<label class='play-private-label'><input type='checkbox' id='sabaccPrivate'> Private Mode (no one may watch)</label>");
        this.playSabaccPanel.append($("<div class='play-form-row'></div>").append(this.sabaccFairCheckbox));
        // A game option (Bill and WormTime, 24 Dec 2026): players learn to set their own values, so the aid is off
        this.sabaccAidCheckbox = $("<label class='play-private-label'><input type='checkbox' id='sabaccBestValuesAid'> Aid: Best values (the table can set your wild and clone values for you)</label>");
        this.playSabaccPanel.append($("<div class='play-form-row'></div>").append(this.sabaccAidCheckbox));
        this.playSabaccPanel.append($("<div class='play-form-row'></div>").append(this.sabaccPrivateCheckbox));
        this.sabaccResult = $("<div class='play-form-result' role='status'></div>");
        this.playSabaccPanel.append(this.sabaccResult);
        var sabaccSitRow = $("<div class='play-form-row play-form-actions'></div>");
        this.sabaccSitButton = $("<button type='button'>Sit down</button>");
        this.sabaccSitButton.button().click(function () { that.sabaccOpenTable(); });
        sabaccSitRow.append(this.sabaccSitButton);
        this.playSabaccPanel.append(sabaccSitRow);
        panel.append(this.playSabaccPanel);
        if (this.podracePanel != null)
            panel.append(this.podracePanel.panel);
        if (this.lightsaberPanel != null)
            panel.append(this.lightsaberPanel.panel);
        if (this.senatePanel != null)
            panel.append(this.senatePanel.panel);
        if (this.asteroidPanel != null)
            panel.append(this.asteroidPanel.panel);
        if (this.wompHuntPanel != null)
            panel.append(this.wompHuntPanel.panel);
        var thatSabacc = this;
        this.sabaccDealerSelect.bind("change", function () { thatSabacc.fillSabaccDecks(); });
        this.sabaccStakesSelect.bind("change", function () { thatSabacc.sabaccRefreshStakeNote(); });

        this.playFormPanel = $("<div id='create-unranked-table' class='table-form' style='display:none'></div>");
        this.playFormTitle = $("<h1 class='play-form-heading'>Open Casual Table</h1>");
        this.playFormPanel.append(this.playFormTitle);

        this.playBotPanel = $("<div id='create-bot-table' class='table-form' style='display:none'></div>");
        this.playBotPanel.append("<h1 class='play-form-heading'>Open Bot Table</h1>");
        var botBlurb = $("<div class='flex-vert table-blurb'></div>");
        botBlurb.append(document.createTextNode("Welcome to the future! Here you may open a match against a computer opponent. This is an experimental feature, and so can go wrong in many ways."));
        botBlurb.append(document.createTextNode(" Remember:"));
        var botList = $("<ul></ul>");
        botList.append("<li>Bots will concede if they get confused or have an error.</li>");
        botList.append("<li>Bots will sometimes make dumb decisions that a human never would.</li>");
        botBlurb.append(botList);
        botBlurb.append(document.createTextNode("Please report a bug for any matches where you encounter a crash or other concession by the bot. Don't bother reporting bad gameplay; we already know they are dumb. :)"));
        this.playBotPanel.append(botBlurb);
        this.playBotFieldsHost = $("<div id='bot-table-options' class='inner-table-form'></div>");
        this.playBotPanel.append(this.playBotFieldsHost);

        this.playFormFields = $("<div class='inner-table-form'></div>");

        var formatRow = $("<div class='play-form-row'></div>");
        formatRow.append("<span class='play-form-label'>Format</span>");
        formatRow.append(this.supportedFormatsSelect);
        this.attachFormatPicker(formatRow, this.supportedFormatsSelect);

        this.botPlayerDeckRow = $("<div class='play-form-row play-form-deck-row'></div>");
        this.botPlayerDeckRow.append("<span class='play-form-label'>Bot Deck from your Decks</span>");
        this.botPlayerDeckRow.append(this.botPlayerDeckSelect);

        this.botLibraryDeckRow = $("<div class='play-form-row play-form-deck-row'></div>");
        this.botLibraryDeckRow.append("<span class='play-form-label'>Bot Deck from Library</span>");
        this.botLibraryDeckRow.append(this.botLibraryDeckSelect);

        this.playerDeckRow = $("<div class='play-form-row play-form-deck-row'></div>");
        this.playerDeckLabel = $("<span class='play-form-label'>Your Deck</span>");
        this.playerDeckRow.append(this.playerDeckLabel);
        this.playerDeckRow.append(this.playerDeckSelect);

        this.libraryDeckRow = $("<div class='play-form-row play-form-deck-row'></div>");
        this.libraryDeckLabel = $("<span class='play-form-label'>Library Deck</span>");
        this.libraryDeckRow.append(this.libraryDeckLabel);
        this.libraryDeckRow.append(this.libraryDeckSelect);

        this.descRow = $("<div class='play-form-row'></div>");
        this.tableDescInput.attr("id", "create-table-description");
        this.descRow.append("<label class='play-form-label' for='create-table-description'>Description</label>");
        this.descRow.append(this.tableDescInput);

        // #116: game options (deck size, starting credits, timer, ...) come from the server's option registry
        this.gameOptionsRows = $("<div class='game-options-rows'></div>");
        var accountName = function () { return (that.userInfo && that.userInfo.name) ? that.userInfo.name : ""; };
        // #135: saved settings live on the account; the browser copy is the fallback
        var accountStore = {
            get: function (form, format) {
                if (that.accountGameSettings == null)
                    return undefined;
                var value = that.accountGameSettings[form + "|" + format];
                return value == null ? null : value;
            },
            set: function (form, format, values, done) {
                if (that.accountGameSettings != null) {
                    if (values == null || $.isEmptyObject(values))
                        delete that.accountGameSettings[form + "|" + format];
                    else
                        that.accountGameSettings[form + "|" + format] = values;
                }
                that.comm.saveGameSettings(form, format, values, function () {
                    if (done) done(true);
                }, {"0": function () { if (done) done(false); }, "400": function () { if (done) done(false); },
                    "401": function () { if (done) done(false); }, "500": function () { if (done) done(false); }});
            }
        };
        this.accountGameSettingsStore = accountStore;
        this.gameOptionsRows.bind("gameoptionschange", function () { that.syncPlayersRows(); });
        this.gameOptionsForm = new GameOptionsForm(this.gameOptionsRows, function (optionId) {
            // #177: "Deck: same side allowed" widens the bot deck list
            if (optionId === "sameSide")
                that.updateAiDecksForSelection();
            if (GameOptionsForm.DECK_OPTIONS.indexOf(optionId) >= 0) {
                var fmt = that.playFormatCode();
                if (fmt)
                    that.updateDecks(fmt, "default");
            }
        }, {saveKey: "play", userName: accountName, accountStore: accountStore,
            formatSelect: function () { return that.supportedFormatsSelect; }});

        // who can join and who can watch; tables with bots are open to all, as before
        this.tableAccess = new TableAccessForm(this);

        var keepOpenRow = $("<div class='play-form-row play-form-row-check'></div>");
        keepOpenRow.append(this.keepOpenCheckbox);

        var defaultFlowRow = $("<div class='play-form-row play-form-row-check'></div>");
        defaultFlowRow.append(this.defaultFlowCheckbox);

        this.playFormResult = $("<div class='play-form-result' role='status' aria-live='polite'></div>");

        var submitRow = $("<div class='play-form-row play-form-actions'></div>");
        submitRow.append(this.createTableButton);

        // where the server offers more than two players, their two choices sit here instead of among the optional rules
        this.playersRows = $("<div class='players-rows'></div>").hide();
        this.playersHint = $("<div class='play-subtitle players-hint'></div>");

        this.playFormFields.append(formatRow);
        this.playFormFields.append(this.playersRows);
        this.playFormFields.append(this.aiControlsDiv);
        this.playFormFields.append(this.botPlayerDeckRow);
        this.playFormFields.append(this.botLibraryDeckRow);
        this.playFormFields.append(this.playerDeckRow);
        this.playFormFields.append(this.libraryDeckRow);
        this.playFormFields.append(this.descRow);
        this.playFormFields.append(this.tableAccess.root);
        this.playFormFields.append(keepOpenRow);
        this.playFormFields.append(defaultFlowRow);
        this.casualCreditsLine = $("<p class='play-subtitle game-credits'></p>").hide();
        this.playFormFields.append(this.casualCreditsLine);
        this.playFormFields.append(this.playFormResult);
        this.playFormFields.append(submitRow);
        this.playFormPanel.append(this.playFormFields);

        this.playLeagueEmpty = $("<div class='play-league-empty' style='display:none'></div>");
        this.playLeagueEmpty.append("<p class='play-subtitle'>You are not in any active league that offers a table format right now.</p>");
        this.playLeagueEmpty.append("<p class='play-subtitle'>Join a league from the <b>Events</b> tab (league results / join), then return here to open a league table.</p>");
        this.playFormPanel.append(this.playLeagueEmpty);

        panel.append(this.playFormPanel);
        panel.append(this.playBotPanel);

        // Slice 1.5b: LOTR CreateLeagueTable parity (hall.html #create-league-table + tables.css)
        this.playLeaguePanel = $("<div id='create-league-table' class='table-form play-league-panel-root flex-vert' style='display:none'></div>");

        var leagueOptions = $("<div id='league-table-options' class='inner-table-form'></div>");
        leagueOptions.append("<h1 class='play-form-heading play-league-heading'>Open League Table <span class='info-toggle' data-for='help-league' role='button' tabindex='0' title='What is this?' aria-expanded='false'>i</span></h1>");
        leagueOptions.append("<div id='help-league' class='info-text' style='display:none'>League games are ranked: each win or loss counts toward the league's standings, within the league's limits on games per series and per opponent. They always use the Competitive timer and cannot be private or invite-only.</div>");

        var blurb = $("<div class='flex-vert table-blurb'></div>");
        blurb.append(document.createTextNode("Leagues are multi-week or multi-month events where players compete in many matches across days to improve their skills and hone their craft."));
        blurb.append($("<br/>"));
        blurb.append($("<br/>"));
        blurb.append(document.createTextNode("Join leagues below or using the Events tab at the top of the main hall. If you enter a Limited league (Sealed or Draft), you will need to receive your cards and construct a new deck using those cards before you can participate."));
        leagueOptions.append(blurb);

        this.leagueFormatSelect = $("<select id='league-format' class='flex-fill play-form-select'></select>");
        // Rebuild full multi next-steps on dropdown change (membership-driven; does not drop other leagues)
        this.leagueFormatSelect.change(function () {
            that.restoreLeagueNextSteps();
            that.refreshLeagueDecksForSelectedLeague();
        });
        var leagueFmtRow = $("<div class='flex-horiz play-form-row'></div>");
        leagueFmtRow.append("<div class='label-column'>League: </div>");
        leagueFmtRow.append(this.leagueFormatSelect);
        if (window.SearchPicker)
            new SearchPicker(this.leagueFormatSelect, {title: "Choose a league", empty: "You have not joined a league yet."});
        leagueOptions.append(leagueFmtRow);
        this.leagueRulesDiv = $("<div class='play-subtitle league-table-rules'></div>").hide();
        leagueOptions.append(this.leagueRulesDiv);
        this.leagueCreditsLine = $("<p class='play-subtitle game-credits'></p>").hide();
        leagueOptions.append(this.leagueCreditsLine);

        var playerDeckBlock = $("<div class='player-deck flex-vert'></div>");
        this.leagueDecksSelect = $("<select id='league-deck' class='player-deck-dropdown flex-fill play-form-select'></select>");
        var leagueDeckRow = $("<div class='flex-horiz play-form-row play-form-deck-row'></div>");
        leagueDeckRow.append("<div class='label-column'>Deck: </div>");
        leagueDeckRow.append(this.leagueDecksSelect);
        playerDeckBlock.append(leagueDeckRow);

        // SWCCG has getLibraryDecks / sample decks — wire Select Library Deck like LOTR SelectDeck.
        // Hidden for sealed / draft / cube (issued-card leagues); shown for constructed.
        this.leagueLibraryDecksSelect = $("<select id='league-library-deck' class='library-deck-dropdown flex-fill play-form-select'></select>");
        this.leagueLibraryRow = $("<div class='flex-horiz play-form-row play-form-deck-row'></div>");
        this.leagueLibraryRow.append("<div class='label-column'>Library Deck: <span class='info-toggle' data-for='help-library-league' role='button' tabindex='0' title='What is this?' aria-expanded='false'>i</span></div>");
        this.leagueLibraryRow.append(this.leagueLibraryDecksSelect);
        playerDeckBlock.append(this.leagueLibraryRow);
        this.leagueLibraryHelp = $("<div id='help-library-league' class='info-text' style='display:none'>The Deck Library contains sample decks you can use, including starter decks, past championship decks, and more.</div>");
        playerDeckBlock.append(this.leagueLibraryHelp);
        this.setLeagueLibraryDeckVisible(false);
        leagueOptions.append(playerDeckBlock);

        this.bindExclusiveDeckPair(this.leagueDecksSelect, this.leagueLibraryDecksSelect, null);

        this.leagueCreateButton = $("<button type='button' id='submit-league-table-button' class='table-create-button'>Create Table</button>");
        $(this.leagueCreateButton).button().click(function () {
            that.submitLeagueTable();
        });
        leagueOptions.append(this.leagueCreateButton);

        var resultRow = $("<div id='league-result-label' class='flex-horiz result-label'></div>");
        resultRow.append("<div class='label'><b>Result:</b></div>");
        this.leagueResultDiv = $("<div id='league-result' class='flex-fill result-box' role='status' aria-live='polite'>Ready.</div>");
        resultRow.append(this.leagueResultDiv);
        leagueOptions.append(resultRow);

        this.playLeaguePanel.append(leagueOptions);

        this.playLeaguePanel.append("<h1 class='play-form-heading'>Join Leagues</h1>");
        var playLeagueInner = $("<div id='play-league-panel' class='inner-table-form play-league-join-panel'></div>");
        this.playLeagueNextSteps = $("<div id='play-league-next-steps' class='play-next-steps' style='display:none'></div>");
        playLeagueInner.append(this.playLeagueNextSteps);
        playLeagueInner.append("<div class='page-hint'>All times are server time (UTC / GMT). Open a league for its details, standings and Join button.</div>");
        this.playLeagueList = $("<div id='play-league-list' class='event-list play-league-list'></div>");
        playLeagueInner.append(this.playLeagueList);
        this.playLeaguePanel.append(playLeagueInner);

        this.bindLeagueInfoToggles(this.playLeaguePanel);
        this.bindLeagueInfoToggles(this.playFormFields);
        this.bindLeagueInfoToggles(this.playBotPanel);

        panel.append(this.playLeaguePanel);

        this.playTournamentPanel = $("<div id='create-tournament-info' class='table-form play-tournament-info' style='display:none'></div>");
        this.playTournamentHeading = $("<h2 class='play-form-heading'>Create Tournament</h2>");
        this.playTournamentPanel.append(this.playTournamentHeading);
        var tFields = $("<div class='inner-table-form'></div>");

        var typeRow = $("<div class='play-form-row' style='display:none'></div>");
        typeRow.append("<span class='play-form-label'>Type</span>");
        this.tournamentTypeSelect = $("<select id='tournament-type' class='play-form-select'></select>");
        this.tournamentTypeSelect.append("<option value='constructed' selected='selected'>Constructed</option>");
        this.tournamentTypeSelect.append("<option value='sealed'>Sealed</option>");
        this.tournamentTypeSelect.append("<option value='draft'>Draft</option>");
        this.tournamentTypeSelect.append("<option value='cube'>Cube</option>");
        typeRow.append(this.tournamentTypeSelect);
        this.tournamentTypeRow = typeRow;
        tFields.append(typeRow);

        var tFormatRow = $("<div class='play-form-row'></div>");
        tFormatRow.append("<span class='play-form-label'>Format</span>");
        this.tournamentFormatSelect = $("<select id='tournament-format' class='play-form-select'></select>");
        tFormatRow.append(this.tournamentFormatSelect);
        this.attachFormatPicker(tFormatRow, this.tournamentFormatSelect);
        tFields.append(tFormatRow);
        // #119: a tournament's game options (deck size, starting credits, ...) from the same registry as tables
        var thatSize = this;
        this.tournamentDeckSizeRow = $("<div class='game-options-rows tournament-game-options'></div>");
        this.tournamentOptionsForm = new GameOptionsForm(this.tournamentDeckSizeRow, function (optionId) {
            if (GameOptionsForm.DECK_OPTIONS.indexOf(optionId) >= 0) {
                var fmt = thatSize.tournamentFormatCode();
                if (fmt)
                    thatSize.updateDecks(fmt, "default");
            }
        }, {saveKey: "tournament", formatSelect: function () { return thatSize.tournamentFormatSelect; },
            hasCustomPool: function () { return thatSize.tournamentCardPoolForm != null && thatSize.tournamentCardPoolForm.toggle.prop("checked"); }, userName: function () {
            return (thatSize.userInfo && thatSize.userInfo.name) ? thatSize.userInfo.name : "";
        }, accountStore: {
            get: function (form, format) {
                return thatSize.accountGameSettingsStore ? thatSize.accountGameSettingsStore.get(form, format) : undefined;
            },
            set: function (form, format, values, done) {
                if (thatSize.accountGameSettingsStore)
                    thatSize.accountGameSettingsStore.set(form, format, values, done);
                else if (done)
                    done(false);
            }
        }});
        if (this.gameOptionsRoot != null)
            this.tournamentOptionsForm.setRegistry(this.gameOptionsRoot);
        tFields.append(this.tournamentDeckSizeRow);
        // #222: an optional custom card pool on top of the format (Constructed only); locked once the event opens
        if (typeof CardPoolForm !== "undefined") {
            this.tournamentCardPoolForm = new CardPoolForm.Form(this.comm, tFields, function () {
                return thatSize.tournamentFormatCode();
            });
            this.tournamentCardPoolForm.root.on("change input", function () { thatSize.tournamentOptionsForm.syncPreset(); });
        }

        this.tournamentProductRow = $("<div class='play-form-row' style='display:none'></div>");
        this.tournamentProductRow.append("<span class='play-form-label'>Product</span>");
        this.tournamentProductSelect = $("<select id='tournament-product' class='play-form-select'></select>");
        this.tournamentProductRow.append(this.tournamentProductSelect);
        tFields.append(this.tournamentProductRow);

        this.tournamentModeRow = $("<div class='play-form-row' style='display:none'></div>");
        this.tournamentModeRow.append("<span class='play-form-label'>Mode</span>");
        this.tournamentModeSelect = $("<select id='tournament-draft-mode' class='play-form-select'></select>");
        this.tournamentModeSelect.append("<option value='solo' selected='selected'>Solo</option>");
        this.tournamentModeSelect.append("<option value='live'>Live</option>");
        this.tournamentModeRow.append(this.tournamentModeSelect);
        tFields.append(this.tournamentModeRow);

        this.tournamentPacksRow = $("<div class='play-form-row' style='display:none'></div>");
        this.tournamentPacksRow.append("<span class='play-form-label'>Packs per side <span class='info-toggle' data-for='help-tournament-packs' role='button' tabindex='0' title='What is this?' aria-expanded='false'>i</span></span>");
        this.tournamentPacksSelect = $("<select id='tournament-pack-count' class='play-form-select'></select>");
        this.tournamentPacksRow.append(this.tournamentPacksSelect);
        tFields.append(this.tournamentPacksRow);
        tFields.append("<div id='help-tournament-packs' class='info-text' style='display:none'>Recommended pack count is selected by default. Cube uses 9-card packs. Live Cube has no AI seats.</div>");

        var pairRow = $("<div class='play-form-row'></div>");
        pairRow.append("<span class='play-form-label'>Pairing</span>");
        this.tournamentPairingSelect = $("<select id='tournament-pairing' class='play-form-select'></select>");
        this.tournamentPairingSelect.append("<option value='swiss'>Swiss</option>");
        this.tournamentPairingSelect.append("<option value='matchPlay'>Single Elimination Match Play</option>");
        pairRow.append(this.tournamentPairingSelect);
        tFields.append(pairRow);

        this.tournamentGamesRow = $("<div class='play-form-row'></div>");
        this.tournamentGamesRow.append("<span class='play-form-label'>Total Games <span class='info-toggle' data-for='help-tournament-games' role='button' tabindex='0' title='What is this?' aria-expanded='false'>i</span></span>");
        this.tournamentGamesSelect = $("<select id='tournament-total-games' class='play-form-select'></select>");
        var gi;
        for (gi = 2; gi <= 14; gi += 2)
            this.tournamentGamesSelect.append("<option value='" + gi + "'" + (gi === 4 ? " selected='selected'" : "") + ">" + gi + "</option>");
        this.tournamentGamesRow.append(this.tournamentGamesSelect);
        tFields.append(this.tournamentGamesRow);
        tFields.append("<div id='help-tournament-games' class='info-text' style='display:none'>SWCCG Tournaments need to have an equal amount of Dark Side and Light Side games played by each player to be fair.</div>");

        var maxRow = $("<div class='play-form-row'></div>");
        maxRow.append("<span class='play-form-label'>Number of Players</span>");
        this.tournamentPlayerCountInput = $("<input type='number' id='tournament-player-count' class='play-form-number' min='2' max='128' step='1' value='4' />");
        var playerCountWrap = $("<div class='play-form-number-wrap'></div>");
        playerCountWrap.append(this.tournamentPlayerCountInput);
        var playerCountSpinners = $("<span class='play-form-number-spinners'></span>");
        this.tournamentPlayerCountUp = $("<button type='button' class='play-form-number-up' aria-label='Increase number of players'>▲</button>");
        this.tournamentPlayerCountDown = $("<button type='button' class='play-form-number-down' aria-label='Decrease number of players'>▼</button>");
        playerCountSpinners.append(this.tournamentPlayerCountUp);
        playerCountSpinners.append(this.tournamentPlayerCountDown);
        playerCountWrap.append(playerCountSpinners);
        maxRow.append(playerCountWrap);
        tFields.append(maxRow);

        var readyRow = $("<div class='play-form-row'></div>");
        readyRow.append("<span class='play-form-label'>Ready check</span>");
        this.tournamentReadySelect = $("<select id='tournament-ready-check' class='play-form-select'></select>");
        this.tournamentReadySelect.append("<option value='0'>Off</option>");
        this.tournamentReadySelect.append("<option value='30'>30 seconds to Confirm</option>");
        this.tournamentReadySelect.append("<option value='60' selected='selected'>60 seconds to Confirm</option>");
        this.tournamentReadySelect.append("<option value='120'>2 minutes to Confirm</option>");
        readyRow.append(this.tournamentReadySelect);
        tFields.append(readyRow);

        var titleRow = $("<div class='play-form-row'></div>");
        titleRow.append("<span class='play-form-label'>Title prefix</span>");
        this.tournamentTitleInput = $("<input type='text' id='tournament-title-prefix' class='play-form-select' maxlength='80' placeholder=\"optional, e.g. cstyx's Friday Night SWCCG\" />");
        titleRow.append(this.tournamentTitleInput);
        tFields.append(titleRow);

        this.tournamentPrivateRow = $("<div class='play-form-row play-form-row-check'></div>");
        this.tournamentPrivateCheckbox = $("<input type='checkbox' id='tournament-private' />");
        this.tournamentPrivateRow.append(this.tournamentPrivateCheckbox);
        this.tournamentPrivateRow.append("<label class='play-form-label' for='tournament-private'>Private (no spectators)</label>");
        tFields.append(this.tournamentPrivateRow);

        this.tournamentLightPlayerSelect = $("<select class='play-form-select'></select>");
        this.tournamentLightLibrarySelect = $("<select class='play-form-select'></select>");
        this.bindExclusiveDeckPair(this.tournamentLightPlayerSelect, this.tournamentLightLibrarySelect, null);
        this.tournamentLightPlayerRow = $("<div class='play-form-row play-form-deck-row'></div>");
        this.tournamentLightPlayerRow.append("<span class='play-form-label'>Your Light Deck</span>");
        this.tournamentLightPlayerRow.append(this.tournamentLightPlayerSelect);
        tFields.append(this.tournamentLightPlayerRow);
        this.tournamentLightLibraryRow = $("<div class='play-form-row play-form-deck-row'></div>");
        this.tournamentLightLibraryRow.append("<span class='play-form-label'>Library Light Deck</span>");
        this.tournamentLightLibraryRow.append(this.tournamentLightLibrarySelect);
        tFields.append(this.tournamentLightLibraryRow);

        this.tournamentDarkPlayerSelect = $("<select class='play-form-select'></select>");
        this.tournamentDarkLibrarySelect = $("<select class='play-form-select'></select>");
        this.bindExclusiveDeckPair(this.tournamentDarkPlayerSelect, this.tournamentDarkLibrarySelect, null);
        this.tournamentDarkPlayerRow = $("<div class='play-form-row play-form-deck-row'></div>");
        this.tournamentDarkPlayerRow.append("<span class='play-form-label'>Your Dark Deck</span>");
        this.tournamentDarkPlayerRow.append(this.tournamentDarkPlayerSelect);
        tFields.append(this.tournamentDarkPlayerRow);
        this.tournamentDarkLibraryRow = $("<div class='play-form-row play-form-deck-row'></div>");
        this.tournamentDarkLibraryRow.append("<span class='play-form-label'>Library Dark Deck</span>");
        this.tournamentDarkLibraryRow.append(this.tournamentDarkLibrarySelect);
        tFields.append(this.tournamentDarkLibraryRow);

        this.tournamentResultDiv = $("<div class='play-form-result' role='status' aria-live='polite'></div>");
        tFields.append(this.tournamentResultDiv);

        var tSubmitRow = $("<div class='play-form-row play-form-actions'></div>");
        this.tournamentCreateButton = $("<button type='button' id='submit-tournament-button' class='table-create-button'>Create Tournament</button>");
        tSubmitRow.append(this.tournamentCreateButton);
        tFields.append(tSubmitRow);

        this.playTournamentPanel.append(tFields);
        this.bindLeagueInfoToggles(this.playTournamentPanel);
        panel.append(this.playTournamentPanel);

        var thatTourney = this;
        this.tournamentPairingSelect.change(function () {
            thatTourney.syncTournamentPairingUi();
        });
        var onPlayerCountChange = function () {
            thatTourney.clampTournamentPlayerCountInput();
            thatTourney.prefillTournamentGamesFromMax();
        };
        this.tournamentPlayerCountInput.change(onPlayerCountChange);
        this.tournamentPlayerCountInput.blur(onPlayerCountChange);
        this.tournamentPlayerCountUp.click(function () {
            thatTourney.nudgeTournamentPlayerCount(1);
        });
        this.tournamentPlayerCountDown.click(function () {
            thatTourney.nudgeTournamentPlayerCount(-1);
        });
        this.tournamentTypeSelect.change(function () {
            thatTourney.syncTournamentTypeUi();
        });
        this.tournamentProductSelect.change(function () {
            thatTourney.syncTournamentProductUi();
        });
        this.tournamentModeSelect.change(function () {
            thatTourney.syncTournamentProductUi();
        });
        this.tournamentFormatSelect.change(function () {
            thatTourney.updateTournamentDeckSize();
            var fmt = thatTourney.tournamentFormatCode();
            if (fmt)
                thatTourney.updateDecks(fmt, "default");
            if (thatTourney.tournamentCardPoolForm != null)
                thatTourney.tournamentCardPoolForm.refreshPreview();
        });
        $(this.tournamentCreateButton).button().click(function () {
            thatTourney.submitCreateTournament();
        });
        this.loadTournamentProducts();

        this.playOverlay.append(backdrop);
        this.playOverlay.append(panel);
        this.gameOptionsPanel = new GameOptionsPanel(this.gameOptionsForm, panel, this.playOverlay);
        if (typeof WindowKeys !== "undefined")
            WindowKeys.watch(this.playOverlay[0], function () { that.closePlayOverlay(); });
        this.libraryDeckRow.after(this.gameOptionsPanel.trigger, this.gameOptionsForm.noticeBox, this.gameOptionsPanel.summary);
    },


    buildJoinOverlay:function() {
        var that = this;
        var existing = $("#join-table-popup");
        if (existing.length > 0) {
            this.joinOverlay = existing;
            this.joinOverlay.empty();
        } else {
            this.joinOverlay = $("<div id='join-table-popup' class='play-flow' style='display:none'></div>");
            $("body").append(this.joinOverlay);
        }

        var backdrop = $("<div class='play-flow-backdrop' aria-hidden='true'></div>");
        backdrop.click(function () { that.closeJoinOverlay(); });

        var panel = $("<div class='play-flow-panel' role='dialog' aria-modal='true' aria-label='Join'></div>");

        var header = $("<div class='play-flow-header'></div>");
        header.append($("<button type='button' class='play-back-button'>&lt; Back</button>").click(function () {
            that.closeJoinOverlay();
        }));
        header.append($("<button type='button' class='play-close-button' title='Close'>×</button>").click(function () {
            that.closeJoinOverlay();
        }));
        panel.append(header);

        var form = $("<div class='table-form join-table-form'></div>");
        this.joinTitleEl = $("<h2 class='play-form-heading'>Join Table</h2>");
        form.append(this.joinTitleEl);

        this.joinContextDiv = $("<div class='play-subtitle join-context'></div>");
        form.append(this.joinContextDiv);

        // a bot for a seat at a table for more than two players: the same screen, with a skill
        this.seatBotRows = $("<div class='seat-bot-rows' style='display:none'></div>");
        this.seatBotSkill = $("<select id='seat-bot-skill' class='play-form-select'></select>").html(this.aiSkillSelect.html());
        this.seatBotRows.append($("<div class='play-form-row'><label class='play-form-label' for='seat-bot-skill'>Bot skill</label></div>").append(this.seatBotSkill));
        this.seatBotEvery = $("<input type='checkbox'>");
        this.seatBotRows.append($("<label class='play-form-row'></label>").append(this.seatBotEvery)
            .append(" Also fill the other open seats this deck suits"));
        form.append(this.seatBotRows);

        this.joinPlayerDeckSelect = $("<select class='play-form-select'></select>");
        this.joinLibraryDeckSelect = $("<select class='play-form-select'></select>");
        this.bindExclusiveDeckPair(this.joinPlayerDeckSelect, this.joinLibraryDeckSelect, null);

        this.joinSingleDeckBlock = $("<div class='join-single-deck'></div>");
        var deckRow = $("<div class='play-form-row play-form-deck-row'></div>");
        this.joinDeckLabel = $("<span class='play-form-label'>Your Deck</span>");
        deckRow.append(this.joinDeckLabel);
        deckRow.append(this.joinPlayerDeckSelect);
        this.joinSingleDeckBlock.append(deckRow);

        this.joinLibraryDeckRow = $("<div class='play-form-row play-form-deck-row'></div>");
        this.joinLibraryDeckRow.append("<span class='play-form-label'>Library Deck</span>");
        this.joinLibraryDeckRow.append(this.joinLibraryDeckSelect);
        this.joinSingleDeckBlock.append(this.joinLibraryDeckRow);

        // work#221: list the player's decks that fail this format too, so one can be picked, refused and fixed here.
        this.joinShowAllDecksBox = $("<input type='checkbox'/>");
        var showAllRow = $("<label class='play-form-row join-show-all-decks'></label>");
        showAllRow.append(this.joinShowAllDecksBox);
        showAllRow.append(" Also list my decks not legal here (to fix them)");
        this.joinShowAllDecksBox.change(function () {
            if (that.joinPending != null)
                that.loadJoinDecks(that.joinPending.formatCode, that.joinPending.collectionCode, that.joinPending.requiredSide);
        });
        this.joinSingleDeckBlock.append(showAllRow);
        form.append(this.joinSingleDeckBlock);

        this.joinDualDeckBlock = $("<div class='join-dual-deck' style='display:none'></div>");
        this.joinLightPlayerSelect = $("<select class='play-form-select'></select>");
        this.joinLightLibrarySelect = $("<select class='play-form-select'></select>");
        this.bindExclusiveDeckPair(this.joinLightPlayerSelect, this.joinLightLibrarySelect, null);
        this.joinDarkPlayerSelect = $("<select class='play-form-select'></select>");
        this.joinDarkLibrarySelect = $("<select class='play-form-select'></select>");
        this.bindExclusiveDeckPair(this.joinDarkPlayerSelect, this.joinDarkLibrarySelect, null);

        var lightPlayerRow = $("<div class='play-form-row play-form-deck-row'></div>");
        lightPlayerRow.append("<span class='play-form-label'>Your Light Deck</span>");
        lightPlayerRow.append(this.joinLightPlayerSelect);
        this.joinDualDeckBlock.append(lightPlayerRow);
        this.joinLightLibraryRow = $("<div class='play-form-row play-form-deck-row'></div>");
        this.joinLightLibraryRow.append("<span class='play-form-label'>Library Light Deck</span>");
        this.joinLightLibraryRow.append(this.joinLightLibrarySelect);
        this.joinDualDeckBlock.append(this.joinLightLibraryRow);

        var darkPlayerRow = $("<div class='play-form-row play-form-deck-row'></div>");
        darkPlayerRow.append("<span class='play-form-label'>Your Dark Deck</span>");
        darkPlayerRow.append(this.joinDarkPlayerSelect);
        this.joinDualDeckBlock.append(darkPlayerRow);
        this.joinDarkLibraryRow = $("<div class='play-form-row play-form-deck-row'></div>");
        this.joinDarkLibraryRow.append("<span class='play-form-label'>Library Dark Deck</span>");
        this.joinDarkLibraryRow.append(this.joinDarkLibrarySelect);
        this.joinDualDeckBlock.append(this.joinDarkLibraryRow);
        form.append(this.joinDualDeckBlock);

        this.joinResultDiv = $("<div class='join-result warningMessage' style='display:none'></div>");
        form.append(this.joinResultDiv);

        var submitRow = $("<div class='play-form-row play-form-actions'></div>");
        this.joinSubmitButton = $("<button type='button' class='play-submit-button table-create-button'>Join table</button>");
        $(this.joinSubmitButton).button().click(function () {
            that.submitJoin();
        });
        submitRow.append(this.joinSubmitButton);
        form.append(submitRow);

        panel.append(form);
        this.joinOverlay.append(backdrop);
        this.joinOverlay.append(panel);
        if (typeof WindowKeys !== "undefined")
            WindowKeys.watch(this.joinOverlay[0], function () { that.closeJoinOverlay(); });
        this.buildDeckPickers();
    },

    /** The searchable list of formats, and below it what the chosen one is. */
    attachFormatPicker:function(row, select) {
        if (!window.FormatPicker)
            return;
        var about = window.FormatAbout ? $("<div class='format-about'></div>") : null;
        FormatPicker.attach(select, this.comm, about);
        row.append(about);
    },

    /** One searchable list (deckPicker.js) for every pair of "Your Deck" and "Library Deck". */
    buildDeckPickers:function() {
        var that = this;
        this.playPickers = [];
        this.joinPickers = [];
        if (!window.DeckPicker || !window.SearchPicker || !window.PickerSettings)
            return;
        this.playDeckList = new DeckList();
        this.joinDeckList = new DeckList();
        var edit = function (request) {
            return function (deck, saved) { that.openDeckEditor(Object.assign({deck: deck, saved: saved}, request())); };
        };
        var chosenText = function (select) { return select.find("option:selected").text(); };
        var side = function (name) { return function () { return name; }; };
        var play = function (mine, library, format, code, suffix, forSide, prefer) {
            that.playPickers.push(new DeckPicker(mine, library, that.comm, {list: that.playDeckList, prefer: prefer,
                format: function () { return chosenText(format()); },
                key: function () { return code() ? code() + suffix : null; }, side: forSide,
                rules: function () { return that.chosenRulesText(chosenText(format())); },
                bot: function () { return suffix === " bot"; },
                retry: function () { that.reloadPlayDecks(); },
                options: function () { that.showWrongOption(); },
                edit: edit(function () { return that.playDeckRequest || {}; })}));
        };
        var tableFormat = function () { return that.supportedFormatsSelect; };
        var tableCode = function () { return that.supportedFormatsSelect.val(); };
        play(this.playerDeckSelect, this.libraryDeckSelect, tableFormat, tableCode, "", side(null), function () {
            // Against a bot a beginner is better off with the other side, also where both may play the same
            var bot = that.playMode === "ai" ? that.selectedDeckFromPair(that.botPlayerDeckSelect, that.botLibraryDeckSelect) : null;
            return bot != null ? that.oppositeSide(bot.side) : null;
        });
        play(this.botPlayerDeckSelect, this.botLibraryDeckSelect, tableFormat, tableCode, " bot", function () { return that.botDeckSide(); });
        var tournamentFormat = function () { return that.tournamentFormatSelect; };
        var tournamentCode = function () { return that.tournamentFormatSelect.val(); };
        play(this.tournamentLightPlayerSelect, this.tournamentLightLibrarySelect, tournamentFormat, tournamentCode, " light", side("light"));
        play(this.tournamentDarkPlayerSelect, this.tournamentDarkLibrarySelect, tournamentFormat, tournamentCode, " dark", side("dark"));
        play(this.leagueDecksSelect, this.leagueLibraryDecksSelect, function () { return that.leagueFormatSelect; },
            function () { return that.leagueFormatSelect.val(); }, "", side(null));
        var join = function (mine, library, suffix, forSide) {
            that.joinPickers.push(new DeckPicker(mine, library, that.comm, {list: that.joinDeckList,
                format: function () {
                    // asked for all decks (work#221): the list does not say which are legal
                    return that.joinPending == null || that.joinShowAllDecksBox.is(":checked") ? null : String(that.joinPending.formatName || "").split(" \u00b7 ")[0];
                },
                key: function () { return that.joinPending != null && that.joinPending.formatCode ? that.joinPending.formatCode + suffix() : null; },
                side: forSide,
                rules: function () { return that.joinPending != null ? String(that.joinPending.formatName || "this format").split(" \u00b7 ").join(", ") : "this format"; },
                bot: function () { return that.joinPending != null && that.joinPending.kind === "bot"; },
                retry: function () { that.reloadJoinDecks(); },
                edit: edit(function () { return {format: that.joinPending.formatCode, formatName: that.joinPending.formatName, collection: that.joinPending.collectionCode}; })}));
        };
        var needed = function () { return that.joinPending != null ? that.joinPending.requiredSide : null; };
        join(this.joinPlayerDeckSelect, this.joinLibraryDeckSelect,
            function () { return (needed() ? " " + needed() : "") + (that.joinPending.kind === "bot" ? " bot" : ""); }, needed);
        join(this.joinLightPlayerSelect, this.joinLightLibrarySelect, function () { return " light"; }, side("light"));
        join(this.joinDarkPlayerSelect, this.joinDarkLibrarySelect, function () { return " dark"; }, side("dark"));
        this.botPlayerDeckRow.find(".play-form-label").text("Bot's Deck");
        // sabacc has a row for each of its three decks: a list of its own for two of them
        new SearchPicker(this.sabaccYourSelect, {title: "Choose a deck", empty: "You have no decks yet.", onOpen: function () { that.sabaccChooseDeck("own"); }});
        new SearchPicker(this.sabaccLibrarySelect, {title: "Choose a library deck", onOpen: function () { that.sabaccChooseDeck("library"); }});
    },

    /** The format with the options that decide which decks fit, e.g. "Open with Deck size: 100". */
    chosenRulesText:function(format) {
        var form = this.playMode === "tournament" ? this.tournamentOptionsForm : this.playMode === "league" ? null : this.gameOptionsForm;
        var chosen = form == null || !form.options ? [] : $.map(GameOptionsForm.DECK_OPTIONS, function (id) {
            return form.value(id) !== "" ? form.valueText(id).replace(/: On$/, "") : null;
        });
        return format + (chosen.length ? " with " + chosen.join(", ") : "");
    },

    reloadPlayDecks:function() {
        if (this.playMode === "league")
            return this.refreshLeagueDecksForSelectedLeague();
        var fmt = this.playMode === "tournament" ? this.tournamentFormatCode() : this.playFormatCode();
        if (fmt)
            this.updateDecks(fmt, "default");
    },

    reloadJoinDecks:function() {
        if (this.joinPending != null)
            this.loadJoinDecks(this.joinPending.formatCode, this.joinPending.collectionCode, this.joinPending.requiredSide);
    },

    /** Goes to the option that has to be corrected before decks can be checked. */
    showWrongOption:function() {
        var form = this.playMode === "tournament" ? this.tournamentOptionsForm : this.gameOptionsForm;
        var message = form.validate();
        if (message != null && form === this.gameOptionsForm && this.gameOptionsPanel)
            this.gameOptionsPanel.showValidation(message);
        else
            form.showInvalid();
    },

    /** The deck lists are complete: choose the deck last used in this format. */
    useLastDecks:function(list, pickers) {
        if (list == null)
            return;
        list.complete = true;
        $.each(pickers, function (i, picker) { picker.useLast(); });
    },

    /** "name (DARK)": the name filter for display drops the brackets, and with them the side the joiner must play. */
    playersWithSides:function(players) {
        return $.map(players, function (entry) {
            var name = tablePlayerName(entry);
            return (name ? playerNameText(name) : "") + String(entry).substring(name.length);
        }).join(", ");
    },

    parseHostSideFromPlayersStr:function(playersStr) {
        // Server embeds host side as "name (DARK)" / "name (LIGHT: Archetype)" / "(DARK)" when hidden.
        if (playersStr == null || playersStr === "")
            return null;
        if (/\(LIGHT/i.test(playersStr))
            return "light";
        if (/\(DARK/i.test(playersStr))
            return "dark";
        return null;
    },

    /** #176: whether a table takes a deck of the host's side: its chip says so, or its format allows it by default. */
    tableAllowsSameSide:function(formatCode, tableOptions) {
        var chips = tableOptions || "";
        if (chips.indexOf("Deck: same side allowed") >= 0)
            return true;
        if (chips.indexOf("Deck: opposite sides") >= 0)
            return false;
        if (!this.supportedFormatsSelect || !formatCode)
            return false;
        var option = this.supportedFormatsSelect.find("option").filter(function () { return $(this).val() === formatCode; });
        return option.length > 0 && option.attr("data-opt-sameSide-default") === "true";
    },

    oppositeForceSide:function(side) {
        if (side === "light")
            return "dark";
        if (side === "dark")
            return "light";
        return null;
    },

    setJoinSubmitEnabled:function(enabled) {
        var button = $(this.joinSubmitButton);
        if (button == null || button.length === 0)
            return;
        if (button.hasClass("ui-button")) {
            button.button(enabled ? "enable" : "disable");
        } else {
            button.prop("disabled", !enabled);
        }
    },

    openJoinTablePopup:function(tableId, formatName, playersStr, formatCode, collectionCode, tableOptions, offeredDeck) {
        var hostSide = this.parseHostSideFromPlayersStr(playersStr);
        var requiredSide = this.tableAllowsSameSide(formatCode, tableOptions) ? null : this.oppositeForceSide(hostSide);
        this.openJoinPopup({
            kind: "table",
            id: tableId,
            offeredDeck: offeredDeck || null,
            formatName: formatName || "",
            formatCode: formatCode || null,
            collectionCode: collectionCode || null,
            hostSide: hostSide,
            requiredSide: requiredSide,
            contextLabel: this.buildJoinContextLabel(formatName, playersStr, null, hostSide, requiredSide)
        });
    },

    /** Pick a deck for a seat at a table for more than two players: action "join" for yourself, "bot" for a bot. */
    openSeatPopup:function(action, tableId, seat, info) {
        var needs = seat.needs ? seat.needs.toLowerCase() : null;
        var label = "Format: <b>" + $("<div>").text(info.formatName).html() + "</b> · Seat <b>" + seat.seat + "</b>"
            + (needs ? " · needs a <b>" + TableSeats.sideName(seat.needs) + "</b> deck" : "");
        this.openJoinPopup({
            kind: action === "bot" ? "bot" : "table",
            id: tableId,
            seat: seat.seat,
            changing: seat.state !== "open",
            formatName: info.formatName,
            formatCode: info.formatCode,
            collectionCode: info.collectionCode,
            hostSide: null,
            requiredSide: needs,
            contextLabel: label
        });
    },

    openJoinQueuePopup:function(queueId, formatName, queueName, formatCode) {
        // Queues have no host side — show all decks legal for the queue format.
        this.openJoinPopup({
            kind: "queue",
            id: queueId,
            formatName: formatName || "",
            formatCode: formatCode || null,
            collectionCode: null,
            hostSide: null,
            requiredSide: null,
            contextLabel: this.buildJoinContextLabel(formatName, null, queueName, null, null)
        });
    },

    buildJoinContextLabel:function(formatName, playersStr, queueName, hostSide, requiredSide) {
        var parts = [];
        if (formatName)
            parts.push("Format: <b>" + $("<div>").text(formatName).html() + "</b>");
        if (playersStr)
            parts.push("Waiting: <b>" + $("<div>").text(playersStr).html() + "</b>");
        if (queueName)
            parts.push("Queue: <b>" + $("<div>").text(queueName).html() + "</b>");
        if (hostSide != null && requiredSide != null) {
            parts.push("Host: <b>" + hostSide.toUpperCase() + "</b> · you must play <b>" + requiredSide.toUpperCase() + "</b>");
        }
        return parts.join(" · ");
    },

    openJoinPopup:function(pending) {
        if (this.joinOverlay == null) {
            return;
        }
        this.joinPending = pending;
        this.joinPreferDeck = null;
        this.joinWasRefused = false;
        $.each(this.joinPickers, function (i, picker) { picker.reset(); });
        if (this.joinShowAllDecksBox != null)
            this.joinShowAllDecksBox.prop("checked", false);
        this.joinResultDiv.hide().empty();
        this.setJoinSubmitEnabled(false);
        this.setJoinLibraryVisible(pending.kind !== "lockDecks");
        if (this.joinLightLibraryRow != null)
            pending.kind === "lockDecks" ? this.joinLightLibraryRow.hide() : this.joinLightLibraryRow.show();
        if (this.joinDarkLibraryRow != null)
            pending.kind === "lockDecks" ? this.joinDarkLibraryRow.hide() : this.joinDarkLibraryRow.show();
        this.joinPlayerDeckSelect.empty();
        this.joinLibraryDeckSelect.empty();
        var loading = $("<option></option>");
        loading.attr("value", "");
        loading.prop("disabled", true);
        loading.prop("selected", true);
        loading.text("Loading decks...");
        this.joinPlayerDeckSelect.append(loading);
        this.joinLibraryDeckSelect.append($("<option></option>").attr("value", "").text("Select a Library Deck"));

        var isQueue = pending.kind === "queue" || pending.kind === "playerTournament" || pending.kind === "lockDecks";
        var isDual = pending.kind === "playerTournament" || pending.kind === "lockDecks";
        var isBot = pending.kind === "bot";
        this.seatBotRows.toggle(isBot);
        this.joinDeckLabel.text(isBot ? (this.joinDeckList != null ? "The bot's deck" : "The bot's deck, from your decks") : "Your Deck");
        this.seatBotEvery.prop("checked", false).closest("label").toggle(isBot && !pending.changing);
        this.joinTitleEl.text(isBot ? (pending.changing ? "Change bot" : "Add bot")
            : pending.seat ? (pending.changing ? "Change Deck" : "Take Seat " + pending.seat)
            : pending.kind === "lockDecks" ? "Lock Tournament Decks" : (isDual ? "Join Tournament" : (isQueue ? "Join Queue" : "Join Table")));
        var button = $(this.joinSubmitButton);
        var label = isBot ? (pending.changing ? "Change bot" : "Add bot") : pending.seat ? (pending.changing ? "Use this deck" : "Take seat")
            : pending.kind === "lockDecks" ? "Lock decks" : (isDual ? "Join tournament" : (isQueue ? "Join queue" : "Join table"));
        if (this.joinSingleDeckBlock != null) {
            if (isDual)
                this.joinSingleDeckBlock.hide();
            else
                this.joinSingleDeckBlock.css("display", "flex");
        }
        if (this.joinDualDeckBlock != null) {
            if (isDual)
                this.joinDualDeckBlock.css("display", "flex");
            else
                this.joinDualDeckBlock.hide();
        }
        if (button.hasClass("ui-button")) {
            button.button("option", "label", label);
        } else {
            button.text(label);
        }

        if (pending.contextLabel) {
            this.joinContextDiv.html(pending.contextLabel).show();
        } else {
            this.joinContextDiv.hide().empty();
        }
        // what is played there, before the player picks a deck; the table's own settings stand after the format's name
        if (window.FormatAbout && pending.formatCode) {
            var about = $("<div class='format-about'></div>").appendTo(this.joinContextDiv.show());
            FormatAbout.show(about, pending.formatCode, this.comm, String(pending.formatName || "").split(" \u00b7 ").slice(1));
        }
        if (window.GameRules && (pending.kind !== "queue" || pending.id != null)) {
            var isEvent = pending.kind === "queue" || pending.kind === "playerTournament" || pending.kind === "lockDecks";
            var opener = this.rulesOpener(isEvent ? {eventId: pending.id} : {tableId: pending.id});
            $("<button type='button' class='join-all-rules'>All the rules of this game</button>").on("click", opener).appendTo(this.joinContextDiv.show());
        }
        // "Play this deck" of Find a deck: the host has chosen a deck for the other side
        if (pending.offeredDeck) {
            var offer = this;
            $("<div class='join-offered-deck'></div>").append($("<span></span>").text("This table has a deck for you: " + pending.offeredDeck + "."),
                $("<button type='button' class='join-all-rules'>Join with this deck</button>").click(function () { offer.submitJoin(true); }),
                $("<span></span>").text("Or choose one of your own below.")).appendTo(this.joinContextDiv.show());
        }
        // #222: a custom card pool's rules, before the player picks decks
        if (pending.kind === "playerTournament" && pending.hasCardPool && typeof CardPoolForm !== "undefined") {
            var rulesDiv = $("<div class='join-card-pool-rules'></div>");
            this.joinContextDiv.append(rulesDiv).show();
            CardPoolForm.showRules(this.comm, pending.id, rulesDiv);
        }

        this.joinOverlay.css("display", "flex");
        $("body").addClass("play-flow-open");
        if (isDual)
            this.joinLightPlayerSelect.focus();
        else
            this.joinPlayerDeckSelect.focus();
        this.refreshExclusiveDeckPairHighlight(this.joinPlayerDeckSelect, this.joinLibraryDeckSelect);
        this.loadJoinDecks(pending.formatCode, pending.collectionCode, pending.requiredSide);
    },

    setJoinLibraryVisible:function(visible) {
        this._joinLibraryDeckVisible = !!visible;
        if (this.joinLibraryDeckRow != null) {
            if (visible) {
                this.joinLibraryDeckRow.show();
            } else {
                this.joinLibraryDeckRow.hide();
                if (this.joinLibraryDeckSelect != null)
                    this.joinLibraryDeckSelect.val("");
            }
        }
        this.refreshExclusiveDeckPairHighlight(this.joinPlayerDeckSelect, this.joinLibraryDeckSelect);
    },

    resolveJoinLibraryVisible:function(format, callback) {
        if (this.joinPending != null && this.joinPending.kind === "queue") {
            callback(true);
            return;
        }
        if (format == null || format === "" || this.selectHasValue(this.supportedFormatsSelect, format)) {
            callback(true);
            return;
        }
        var that = this;
        this.comm.getLeague(format, function (xml) {
            callback(!that.leagueUsesIssuedCards(xml));
        }, {
            "0": function() { callback(true); },
            "404": function() { callback(true); }
        });
    },

    loadJoinDecks:function(format, collection, requiredSide) {
        var that = this;
        var pending = this.joinPending;
        var setupContext = pending && (pending.kind === "table" || pending.kind === "bot") ? {tableId: pending.id}
                : pending && (pending.kind === "queue" || pending.kind === "playerTournament" || pending.kind === "lockDecks")
                ? {eventId: pending.id} : null;
        // work#221: no format filter on the player's own decks when asked to list ones that are not legal here
        var playerFormat = (this.joinShowAllDecksBox != null && this.joinShowAllDecksBox.is(":checked")) ? null : format;
        var gen = (this.joinDeckLoadGen || 0) + 1;
        this.joinDeckLoadGen = gen;
        var list = this.joinDeckList;
        var failed = function(message, final) {
            if (gen !== that.joinDeckLoadGen)
                return;
            that.applyJoinDeckXml(null, null, requiredSide, false);
            list.set({state: "failed", message: message, final: final});
        };
        var errorMap = list != null ? DeckHelp.failures(failed, "This table or event is not open any more. Close this and choose another one.") : {
            "0": function() {
                if (gen !== that.joinDeckLoadGen)
                    return;
                that.showJoinError("Could not load decks. Try again.");
            }
        };
        if (list != null) {
            list.clear();
            list.set({state: "loading"});
        }
        var fetchDecks = function(showLibrary) {
            if (gen !== that.joinDeckLoadGen)
                return;
            that.setJoinLibraryVisible(showLibrary);
            that.comm.getDecks(function (xml) {
                if (gen !== that.joinDeckLoadGen)
                    return;
                if (list != null)
                    list.take(xml);
                if (!showLibrary) {
                    that.applyJoinDeckXml(xml, null, requiredSide, false);
                    if (list != null)
                        list.set({library: "off"});
                    return;
                }
                // the library can fail while the player's own decks are there
                var noLibrary = list != null ? DeckHelp.failures(function() {
                    if (gen !== that.joinDeckLoadGen)
                        return;
                    that.applyJoinDeckXml(xml, null, requiredSide, true);
                    list.set({library: "failed"});
                }) : errorMap;
                that.comm.getLibraryDecks(function (xml2) {
                    if (gen !== that.joinDeckLoadGen)
                        return;
                    that.applyJoinDeckXml(xml, xml2, requiredSide, true);
                    if (list != null)
                        list.set({library: "ready"});
                }, noLibrary, format, collection, false, setupContext);
            }, errorMap, playerFormat, collection, false, playerFormat ? setupContext : null, that.joinDeckList != null && playerFormat);
        };
        this.resolveJoinLibraryVisible(format, fetchDecks);
    },

    applyJoinDeckXml:function(playerXml, libraryXml, requiredSide, showLibrary) {
        if (this.joinOverlay == null || !this.joinOverlay.is(":visible") || this.joinPending == null) {
            return;
        }
        if (showLibrary == null)
            showLibrary = this._joinLibraryDeckVisible !== false;
        var playerSelect = this.joinPlayerDeckSelect;
        var libSelect = this.joinLibraryDeckSelect;
        playerSelect.empty();
        libSelect.empty();
        libSelect.append($("<option></option>").attr("value", "").text("Select a Library Deck"));
        var playerCount = 0;
        var libCount = 0;
        if (playerXml != null) {
            var root = playerXml.documentElement;
            if (root != null && root.tagName == "decks") {
                playerCount += this.generateDeckRow(root.getElementsByTagName("darkDeck"), "[DARK] ", "false", "dark", playerSelect, requiredSide);
                playerCount += this.generateDeckRow(root.getElementsByTagName("lightDeck"), "[LIGHT] ", "false", "light", playerSelect, requiredSide);
                playerCount += this.generateDeckRow(root.getElementsByTagName("otherDeck"), "[UNKNOWN] ", "false", "other", playerSelect, requiredSide);
            }
        }
        if (showLibrary && libraryXml != null) {
            var libRoot = libraryXml.documentElement;
            if (libRoot != null && libRoot.tagName == "decks") {
                libCount += this.generateDeckRow(libRoot.getElementsByTagName("darkDeck"), "[DARK] ", "true", "dark", libSelect, requiredSide);
                libCount += this.generateDeckRow(libRoot.getElementsByTagName("lightDeck"), "[LIGHT] ", "true", "light", libSelect, requiredSide);
                libCount += this.generateDeckRow(libRoot.getElementsByTagName("otherDeck"), "[UNKNOWN] ", "true", "other", libSelect, requiredSide);
            }
        }
        if (playerCount === 0) {
            playerSelect.empty();
            playerSelect.append($("<option></option>").attr("value", "").text(this.noDecksText(this.joinDeckList, requiredSide)));
        } else {
            playerSelect.prepend($("<option></option>").attr("value", "").text("Choose one of your decks"));
            playerSelect.val(playerSelect.find("option").eq(1).attr("value"));
            libSelect.val("");
        }
        if (playerCount === 0 && showLibrary && libCount > 0)
            this.chooseStarter(libSelect);

        this.joinResultDiv.hide().empty();
        if (this.joinPending != null && (this.joinPending.kind === "playerTournament" || this.joinPending.kind === "lockDecks")) {
            this.fillJoinDualDeckSelects(playerXml, libraryXml, this.joinPending.kind !== "lockDecks" && showLibrary);
            if (playerXml != null)
                this.useLastDecks(this.joinDeckList, this.joinPickers);
            return;
        }
        var total = playerCount + (showLibrary ? libCount : 0);
        if (total === 0) {
            if (this.joinDeckList != null) {
                // the lines below the field say why, and what can be done (deckHelp.js)
            } else if (requiredSide != null && requiredSide !== "") {
                this.showJoinError("No opposite-side decks found. Build or import a " +
                    requiredSide.toUpperCase() +
                    " deck legal for this event, then try again.");
            } else {
                this.showJoinError("No decks found for this format. Build or import a deck, then try again.");
            }
            this.setJoinSubmitEnabled(false);
        } else {
            this.setJoinSubmitEnabled(true);
        }
        if (playerXml == null)
            return;
        this.useLastDecks(this.joinDeckList, this.joinPickers);
        this.applyJoinPreferredDeck(playerSelect, libSelect);
        this.refreshExclusiveDeckPairHighlight(playerSelect, libSelect);
    },

    /*
     * work#221: after the join screen's deck editor saved a deck, select it (listing it even when it is still not legal
     * here, so the table can say why) and offer Retry join. The join itself rechecks the saved deck on the server.
     */
    applyJoinPreferredDeck:function(playerSelect, libSelect) {
        var name = this.joinPreferDeck;
        if (name == null)
            return;
        this.joinPreferDeck = null;
        var exists = false;
        playerSelect.find("option").each(function () {
            if ($(this).attr("value") === name)
                exists = true;
        });
        if (!exists) {
            if (playerSelect.find("option").length === 1 && playerSelect.find("option").eq(0).attr("value") === "")
                playerSelect.empty();
            var opt = $("<option></option>").attr("value", name).attr("data-sample-deck", "false").text(name);
            if (this.joinPreferDeckSide)
                opt.attr("data-side", this.joinPreferDeckSide);
            playerSelect.append(opt);
        }
        playerSelect.val(name);
        if (libSelect != null)
            libSelect.val("");
        this.setJoinSubmitEnabled(true);
        if (!this.joinWasRefused) {
            this.joinResultDiv.text("Saved \"" + name + "\". The table checks it against its rules when you join.").show();
            return;
        }
        var button = $(this.joinSubmitButton);
        if (button.hasClass("ui-button"))
            button.button("option", "label", "Retry join");
        else
            button.text("Retry join");
        this.joinResultDiv.text("Saved \"" + name + "\". Press Retry join: the table checks the saved deck against its current rules.").show();
    },

    showJoinDeckFix:function(message, deckName, deckSide) {
        var that = this;
        this.joinWasRefused = true;
        this.joinResultDiv.empty();
        this.joinResultDiv.append($("<div></div>").text(message));
        var edit = $("<button type='button' class='join-edit-deck-button'>Edit deck</button>");
        edit.button().click(function () {
            that.openJoinDeckEditor(deckName, deckSide, message);
        });
        this.joinResultDiv.append(edit);
        this.joinResultDiv.show();
    },

    /** Opens the Deckbuilder for this deck and this table's rules in a frame over the join screen (same tab). */
    openJoinDeckEditor:function(deckName, deckSide, reason) {
        var that = this;
        var pending = this.joinPending;
        if (pending == null)
            return;
        this.openDeckEditor({deck: {name: deckName, reason: reason, refused: true}, format: pending.formatCode, formatName: pending.formatName, saved: function (name) {
            if (that.joinPending == null)
                return;
            that.joinPreferDeck = name;
            that.joinPreferDeckSide = deckSide || null;
            that.reloadJoinDecks();
        }});
    },

    /**
     * The Deckbuilder in a frame over the form the player is in, which stays as it is. request: {deck: {name, reason,
     * refused} or null for a new deck, format, formatName, collection, saved: function (deck name)}
     */
    openDeckEditor:function(request) {
        var that = this;
        if (this.joinEditorOverlay == null) {
            this.joinEditorOverlay = $("<div class='join-deck-editor' style='display:none;position:fixed;left:0;top:0;right:0;bottom:0;z-index:20000;background:#000'></div>");
            $("body").append(this.joinEditorOverlay);
            window.addEventListener("message", function (event) {
                if (event.origin !== window.location.origin || that.joinEditorFrame == null
                        || event.source !== that.joinEditorFrame[0].contentWindow)
                    return;
                var data = event.data || {};
                if (data.type !== "gemp-join-fix")
                    return;
                var saved = that.deckEditorSaved;
                that.closeJoinDeckEditor();
                if (data.action === "saved" && saved != null)
                    saved(data.deckName);
            });
        }
        this.deckEditorSaved = request.saved;
        var deck = request.deck;
        var url = "deckBuild.html?joinFix=1"
            + (deck != null ? "&deckName=" + encodeURIComponent(deck.name) : "&newDeck=1")
            + "&format=" + encodeURIComponent(request.format || "")
            + "&formatName=" + encodeURIComponent(request.formatName || "")
            + (deck != null ? "&" + (deck.refused ? "reason" : "problem") + "=" + encodeURIComponent(deck.reason || "") : "")
            + (deck == null && request.collection && request.collection !== "default" ? "&collection=" + encodeURIComponent(request.collection) : "");
        var participantId = getUrlParam("participantId");
        if (participantId)
            url += "&participantId=" + encodeURIComponent(participantId);
        this.joinEditorFrame = $("<iframe style='width:100%;height:100%;border:0'></iframe>").attr({src: url, title: deck != null ? "Edit deck" : "New deck"});
        this.joinEditorOverlay.empty().append(this.joinEditorFrame).show();
    },

    /** The player has no deck of their own here: a library deck is chosen, and the lines below the field say so. */
    chooseStarter:function(select) {
        // Both may play the same side in some formats; a beginner is better off with the other one
        var host = this.joinPending != null ? this.joinPending.hostSide : null;
        var starter = window.DeckHelp ? DeckHelp.starter(select[0], host === "light" ? "dark" : host === "dark" ? "light" : null) : select.find("option")[1];
        select.val(starter != null ? starter.value : "");
    },

    closeJoinDeckEditor:function() {
        if (this.joinEditorOverlay != null)
            this.joinEditorOverlay.hide().empty();
        this.joinEditorFrame = null;
    },

    closeJoinOverlay:function() {
        if (this.joinOverlay == null) {
            return;
        }
        this.joinOverlay.hide();
        this.joinPending = null;
        this.joinDeckLoadGen = (this.joinDeckLoadGen || 0) + 1;
        this.joinResultDiv.hide().empty();
        var seatsOpen = this.seatsPanel != null && this.seatsPanel.tableId != null;
        if ((this.playOverlay == null || !this.playOverlay.is(":visible")) && !seatsOpen) {
            $("body").removeClass("play-flow-open");
        }
        if (seatsOpen)
            this.seatsPanel.panel.find("#table-seats-title").focus();
    },

    showJoinError:function(message) {
        if (this.joinResultDiv == null) {
            this.chat.appendMessage(message, "warningMessage");
            return;
        }
        this.joinResultDiv.text(message).show();
    },

    /** offered: true to play the deck that the table has for whoever joins */
    submitJoin:function(offered) {
        var that = this;
        if (this.joinPending == null) {
            return;
        }
        var pending = this.joinPending;
        if (pending.kind === "playerTournament" || pending.kind === "lockDecks") {
            this.submitPlayerMadeJoin(pending);
            return;
        }
        offered = offered === true;
        var picked = offered ? {name: pending.offeredDeck, sample: "false", side: null} : this.selectedDeckFromPair(this.joinPlayerDeckSelect, this.joinLibraryDeckSelect);
        if (picked == null || picked.name == null || picked.name === "") {
            this.showJoinError("You must select a deck.");
            return;
        }
        if (this.joinPending.requiredSide != null && picked.side != null && picked.side !== this.joinPending.requiredSide) {
            this.showJoinError("That deck is the wrong Force side. You must play " +
                this.joinPending.requiredSide.toUpperCase() + ".");
            return;
        }
        var deck = picked.name;
        var sampleDeck = picked.sample;
        var button = $(this.joinSubmitButton);
        if (button.hasClass("ui-button")) {
            button.button("disable");
        }

        var onDone = function() {
            setTimeout(function() {
                if (button.hasClass("ui-button")) {
                    button.button("enable");
                }
            }, 1500);
        };

        var errorMap = {
            "0": function() { that.showJoinError("Server unavailable or connection problem."); onDone(); },
            "400": function(xhr) {
                var message = xhr.getResponseHeader("message");
                that.showJoinError(message != null ? message : "Bad request. Check your deck and try again.");
                onDone();
            },
            "401": function() { that.showJoinError("You are not logged in."); onDone(); },
            "403": function() { that.showJoinError("You do not have permission to join."); onDone(); },
            "404": function() { that.showJoinError("Table or queue not found."); onDone(); },
            "410": function() { that.showJoinError("Session expired. Refresh the page."); onDone(); },
            "500": function() { that.showJoinError("Server error. Try again."); onDone(); }
        };

        var handleXml = function(xml) {
            onDone();
            if (xml != null) {
                var root = xml.documentElement;
                if (root != null && root.tagName == "error") {
                    var message = root.getAttribute("message");
                    if (!offered && sampleDeck !== "true" && DeckDraftHistory.isDeckJoinFailure(message))
                        that.showJoinDeckFix(message, deck, picked.side);
                    else
                        that.showJoinError(message != null ? message : "Unable to join.");
                    that.chat.appendMessage(message, "warningMessage");
                    return;
                }
                if (root != null && root.tagName == "response") {
                    var msg = root.getAttribute("message");
                    if (msg)
                        that.chat.appendMessage(msg, "warningMessage");
                }
            }
            that.closeJoinOverlay();
        };

        if (pending.kind === "queue") {
            that.comm.joinQueue(pending.id, deck, sampleDeck, handleXml, errorMap);
        } else if (pending.kind === "bot") {
            var known = that.seatsPanel.known[pending.id];
            if (known == null) {
                that.showJoinError("This table was closed.");
                onDone();
                return;
            }
            // one request after the other; the first refusal is shown and stops the rest
            var seats = TableSeats.seatsForBot(known.table, pending.seat, picked.side, that.seatBotEvery.is(":checked"));
            var skill = that.seatBotSkill.val();
            var addNext = function(xml) {
                var refused = xml != null && xml.documentElement != null && xml.documentElement.tagName == "error";
                if (refused || seats.length === 0)
                    handleXml(xml);
                else
                    that.comm.addSeatBot(pending.id, seats.shift(), skill, deck, sampleDeck, addNext, errorMap);
            };
            addNext(null);
        } else if (offered) {
            that.comm.joinTable(pending.id, "", "false", handleXml, errorMap, null, true);
        } else if (pending.seat) {
            that.comm.joinTable(pending.id, deck, sampleDeck, handleXml, errorMap, pending.seat);
        } else {
            that.comm.joinTable(pending.id, deck, sampleDeck, handleXml, errorMap);
        }
    },


    openPlayOverlay:function() {
        if (this.playOverlay == null) {
            return;
        }
        var flow = $.cookie("play-default-flow");
        if (flow === "ai") {
            this.showPlayForm("ai");
        } else if (flow === "casual") {
            this.showPlayForm("casual");
        } else {
            this.showPlaySelection();
        }
        this.playOverlay.css("display", "flex");
        $("body").addClass("play-flow-open");
        this.playBackButton.focus();
    },

    closePlayOverlay:function() {
        if (this.gameOptionsPanel) this.gameOptionsPanel.activate(false);
        if (this.playOverlay == null) {
            return;
        }
        this.playOverlay.hide();
        $("body").removeClass("play-flow-open");
        this.playMode = null;
        if (this.playBotPanel != null) {
            this.playBotPanel.hide();
        }
        if (this.playTournamentPanel != null) {
            this.playTournamentPanel.hide();
        }
        if (this.playTournamentSelectionPanel != null) {
            this.playTournamentSelectionPanel.hide();
        }
        if (this.playLeaguePanel != null) {
            this.playLeaguePanel.hide();
        }
        this.hideSabaccPanels();
        this.playOverlay.removeClass("play-flow-league");
    },

    // LOTR Gemp port: the hall user-menu item "Invite to table" opens Casual with a table that
    // only this player can join. The host still chooses format, deck and timer, then creates
    // the table. Always Casual, even if "Open this flow by default" is Bot.
    openCasualInvite:function(playerName) {
        var name = this.bareHallPlayerName(playerName);
        if (!name || this.playOverlay == null)
            return false;
        this.showPlayForm("casual");
        this.playOverlay.css("display", "flex");
        $("body").addClass("play-flow-open");
        this.tableAccess.inviteOnly(name);
        return true;
    },

    /** For who has never played here: where to begin. It goes with the first game, or when it is not wanted. */
    showFirstGame:function() {
        var that = this, box = $("#firstGame");
        if (!box.length || !box.prop("hidden") || BigGames.firstGameHidden())
            return;
        box.prop("hidden", false);
        $("#first-game-button").button().click(function () {
            that.showPlayForm("ai");
            that.playOverlay.css("display", "flex");
            $("body").addClass("play-flow-open");
            that.playBackButton.focus();
        });
        $("#first-game-close").button().click(function () {
            BigGames.hideFirstGame();
            box.prop("hidden", true);
        });
    },

    setPlayFlowTitle:function(suffix) {
        if (this.playFlowTitle == null) {
            return;
        }
        if (suffix == null || suffix === "") {
            this.playFlowTitle.text("What do you want to play?");
        } else {
            this.playFlowTitle.text("Play ▸ " + suffix);
        }
    },

    bindLeagueInfoToggles:function(root) {
        $(root).find(".info-toggle").each(function () {
            var toggle = $(this);
            if (!toggle.attr("role")) {
                toggle.attr("role", "button");
            }
            if (!toggle.attr("tabindex")) {
                toggle.attr("tabindex", "0");
            }
            toggle.unbind("click.leagueInfo").bind("click.leagueInfo", function (event) {
                if (event && event.preventDefault) {
                    event.preventDefault();
                }
                var id = toggle.attr("data-for");
                if (!id) {
                    return;
                }
                var target = $("#" + id);
                if (target.is(":visible")) {
                    target.hide();
                    toggle.attr("aria-expanded", "false");
                } else {
                    target.show();
                    toggle.attr("aria-expanded", "true");
                }
            });
        });
    },

    /** Hides the panels of the minigames. */
    hideSabaccPanels:function() {
        if (this.playSabaccPanel != null)
            this.playSabaccPanel.hide();
        if (this.podracePanel != null)
            this.podracePanel.hide();
        if (this.lightsaberPanel != null)
            this.lightsaberPanel.hide();
        if (this.senatePanel != null)
            this.senatePanel.hide();
        if (this.asteroidPanel != null)
            this.asteroidPanel.hide();
        if (this.wompHuntPanel != null)
            this.wompHuntPanel.hide();
    },

    showWompHuntPanel:function() {
        if (this.wompHuntPanel == null)
            return;
        this.showPlaySelection();
        this.playMode = "womphunt";
        this.playSelectionPanel.hide();
        this.setPlayFlowTitle("Womp Hunt");
        this.wompHuntPanel.show();
        this.playOverlay.css("display", "flex");
        $("body").addClass("play-flow-open");
    },

    showAsteroidPanel:function() {
        if (this.asteroidPanel == null)
            return;
        this.showPlaySelection();
        this.playMode = "asteroids";
        this.playSelectionPanel.hide();
        this.setPlayFlowTitle("Asteroid Dogfight");
        this.asteroidPanel.show();
        this.playOverlay.css("display", "flex");
        $("body").addClass("play-flow-open");
    },

    showSenatePanel:function() {
        if (this.senatePanel == null)
            return;
        this.showPlaySelection();
        this.playMode = "senate";
        this.playSelectionPanel.hide();
        this.setPlayFlowTitle("Senate Politics");
        this.senatePanel.show();
        this.playOverlay.css("display", "flex");
        $("body").addClass("play-flow-open");
    },

    showLightsaberPanel:function() {
        if (this.lightsaberPanel == null)
            return;
        this.showPlaySelection();
        this.playMode = "lightsaber";
        this.playSelectionPanel.hide();
        this.setPlayFlowTitle("Lightsaber Combat");
        this.lightsaberPanel.show();
        this.playOverlay.css("display", "flex");
        $("body").addClass("play-flow-open");
    },

    showPodracePanel:function() {
        if (this.podracePanel == null)
            return;
        this.showPlaySelection();
        this.playMode = "podrace";
        this.playSelectionPanel.hide();
        this.setPlayFlowTitle("Podracing");
        this.podracePanel.show();
        this.playOverlay.css("display", "flex");
        $("body").addClass("play-flow-open");
    },

    showSabaccPanel:function() {
        if (this.gameOptionsPanel) this.gameOptionsPanel.activate(false);
        this.playMode = "sabacc";
        this.playSelectionPanel.hide();
        this.playFormPanel.hide();
        if (this.playBotPanel != null)
            this.playBotPanel.hide();
        if (this.playTournamentPanel != null)
            this.playTournamentPanel.hide();
        if (this.playTournamentSelectionPanel != null)
            this.playTournamentSelectionPanel.hide();
        if (this.playLeaguePanel != null)
            this.playLeaguePanel.hide();
        this.playOverlay.removeClass("play-flow-league");
        this.parkPlayFormFields();
        this.setPlayFlowTitle("Sabacc");
        this.sabaccShowResult("");
        this.playSabaccPanel.show();
        this.loadSabaccInfo();
    },

    loadSabaccInfo:function() {
        var that = this;
        var token = (this.sabaccLoadToken || 0) + 1;
        this.sabaccLoadToken = token;
        $.ajax({
            url: GEMP_SERVER + "/sabacc/setup",
            dataType: "json",
            timeout: 20000,
            success: function (body) {
                if (token !== that.sabaccLoadToken)
                    return;
                that.sabaccInfo = body || {};
                that.sabaccMoney.text((body.credits || 0).toLocaleString() + " credits");
                that.fillSabaccDealers();
            },
            error: function () {
                if (token !== that.sabaccLoadToken)
                    return;
                that.sabaccShowResult("The table could not be reached.", true);
            }
        });
    },

    sabaccDealerLabel:function(dealer) {
        return dealer.name + " \u2014 " + dealer.variant + " Sabacc (" + (dealer.side === "DARK" ? "Dark" : "Light") + ")";
    },

    fillSabaccDealers:function() {
        var info = this.sabaccInfo || {};
        var dealers = info.dealers || [];
        var current = this.sabaccDealerSelect.val();
        this.sabaccDealerSelect.empty();
        var i;
        for (i = 0; i < dealers.length; i++)
            this.sabaccDealerSelect.append($("<option></option>").attr("value", dealers[i].id).text(this.sabaccDealerLabel(dealers[i])));
        if (current)
            this.sabaccDealerSelect.val(current);
        this.fillSabaccDecks();
    },

    sabaccDealer:function(id) {
        var dealers = (this.sabaccInfo || {}).dealers || [];
        var i;
        for (i = 0; i < dealers.length; i++)
            if (dealers[i].id === id)
                return dealers[i];
        return null;
    },

    fillSabaccDecks:function() {
        var info = this.sabaccInfo || {};
        var dealers = info.dealers || [];
        var dealer = this.sabaccDealer(this.sabaccDealerSelect.val());
        var houseValue = this.sabaccHouseSelect.val();
        var yourValue = this.sabaccYourSelect.val();
        var libraryValue = this.sabaccLibrarySelect.val();
        var i;
        // Sabacc Deck: every dealer's deck; the table's dealer's own deck is the default (until the player picks one)
        this.sabaccHouseSelect.empty();
        for (i = 0; i < dealers.length; i++) {
            var mine = dealer != null && dealers[i].id === dealer.id;
            this.sabaccHouseSelect.append($("<option></option>").attr("value", dealers[i].id)
                .text(dealers[i].name + "'s deck (" + dealers[i].variant + ")" + (mine ? " \u00b7 recommended" : "")));
        }
        if (this.sabaccHousePicked && houseValue)
            this.sabaccHouseSelect.val(houseValue);
        else if (dealer != null)
            this.sabaccHouseSelect.val(dealer.id);
        // Your Deck
        this.sabaccYourSelect.empty();
        this.sabaccYourSelect.append($("<option></option>").attr("value", "").text((info.decks || []).length ? "Choose one of your decks" : "You have no decks yet"));
        for (i = 0; i < (info.decks || []).length; i++)
            this.sabaccYourSelect.append($("<option></option>").attr("value", info.decks[i]).text(info.decks[i]));
        if (yourValue)
            this.sabaccYourSelect.val(yourValue);
        // Library Deck: GEMP's library
        this.sabaccLibrarySelect.empty();
        var library = info.libraryDecks || [];
        this.sabaccLibrarySelect.append($("<option></option>").attr("value", "").text(library.length ? "Choose a library deck" : "No library decks"));
        for (i = 0; i < library.length; i++)
            this.sabaccLibrarySelect.append($("<option></option>").attr("value", library[i]).text(library[i]));
        if (libraryValue)
            this.sabaccLibrarySelect.val(libraryValue);
        this.sabaccChooseDeck(this.sabaccDeckChoice || "sabacc");
        this.sabaccRefreshStakeNote();
    },

    /** Choose one of the three decks: "sabacc", "own" or "library". Only one is ever chosen. */
    sabaccChooseDeck:function(choice) {
        if (this.sabaccDeckRows == null || this.sabaccDeckRows[choice] == null)
            return;
        this.sabaccDeckChoice = choice;
        for (var key in this.sabaccDeckRows) {
            if (!this.sabaccDeckRows.hasOwnProperty(key))
                continue;
            var entry = this.sabaccDeckRows[key];
            var on = key === choice;
            entry.radio.prop("checked", on);
            entry.row.toggleClass("play-form-row--selected", on).toggleClass("play-form-row--dim", !on);
        }
    },

    sabaccCredits:function() {
        var info = this.sabaccInfo || {};
        return info.credits || 0;
    },

    sabaccRefreshStakeNote:function() {
        var credits = this.sabaccStakesSelect.val() === "credits";
        if (credits && this.sabaccInfo != null && this.sabaccCredits() <= 0)
            this.sabaccShowResult("You have no credits left. For fun does not spend credits.", true);
        else
            this.sabaccShowResult("");
    },

    sabaccShowResult:function(message, isError) {
        if (this.sabaccResult == null)
            return;
        this.sabaccResult.removeClass("result-error result-success");
        if (message)
            this.sabaccResult.addClass(isError ? "result-error" : "result-success").text(message);
        else
            this.sabaccResult.text("");
    },

    sabaccOpenTable:function() {
        var that = this;
        var dealer = this.sabaccDealerSelect.val();
        if (!dealer) {
            this.sabaccShowResult("Choose a dealer.", true);
            return;
        }
        var choice = this.sabaccDeckChoice || "sabacc";
        var sabaccDeck = choice === "sabacc" ? (this.sabaccHouseSelect.val() || "") : "";
        var deckName = choice === "own" ? (this.sabaccYourSelect.val() || "") : "";
        var libraryDeck = choice === "library" ? (this.sabaccLibrarySelect.val() || "") : "";
        if (choice === "own" && !deckName) {
            this.sabaccShowResult("Choose one of your decks, or play with a Sabacc Deck.", true);
            return;
        }
        if (choice === "library" && !libraryDeck) {
            this.sabaccShowResult("Choose a library deck, or play with a Sabacc Deck.", true);
            return;
        }
        var stakes = this.sabaccStakesSelect.val();
        if (stakes === "credits" && this.sabaccCredits() <= 0) {
            this.sabaccShowResult("You have no credits left. For fun does not spend credits.", true);
            return;
        }
        // Open the window now, while the click still counts, so the browser does not block it
        var gameWin = null;
        try {
            gameWin = window.open("about:blank", "_blank");
        } catch (e) {
            gameWin = null;
        }
        this.pendingBotWin = gameWin;
        this.sabaccSitButton.button("disable");
        this.sabaccShowResult("Opening the table...", false);
        this.sabaccOpening = true;
        var data = {
            dealer: dealer,
            deckChoice: choice,
            sabaccDeck: sabaccDeck,
            deckName: deckName,
            libraryDeck: libraryDeck,
            stakes: stakes,
            fairDecks: this.sabaccFairCheckbox.find("input").prop("checked") ? "true" : "false",
            isPrivate: this.sabaccPrivateCheckbox.find("input").prop("checked") ? "true" : "false",
            bestValuesAid: this.sabaccAidCheckbox.find("input").prop("checked") ? "true" : "false"
        };
        var participantId = getUrlParam("participantId");
        if (participantId != null)
            data.participantId = participantId;
        $.ajax({
            type: "POST",
            url: GEMP_SERVER + "/sabacc/table",
            data: data,
            dataType: "json",
            timeout: 30000,
            success: function (body) {
                that.sabaccSitButton.button("enable");
                that.sabaccOpening = false;
                if (body && body.gameId) {
                    that.sabaccShowResult("");
                    that.markSabaccGame(body.gameId);
                    that.openStartedGame(body.gameId, gameWin);
                    that.closePlayOverlay();
                } else {
                    if (gameWin && !gameWin.closed)
                        gameWin.close();
                    that.sabaccShowResult((body && body.error) || "The table could not be opened.", true);
                }
            },
            error: function () {
                that.sabaccSitButton.button("enable");
                that.sabaccOpening = false;
                if (gameWin && !gameWin.closed)
                    gameWin.close();
                that.sabaccShowResult("The table could not be opened.", true);
            }
        });
    },

    showPlaySelection:function() {
        if (this.gameOptionsPanel) this.gameOptionsPanel.activate(false);
        this.playMode = null;
        this.playFormPanel.hide();
        if (this.playBotPanel != null) {
            this.playBotPanel.hide();
        }
        if (this.playTournamentPanel != null) {
            this.playTournamentPanel.hide();
        }
        if (this.playTournamentSelectionPanel != null) {
            this.playTournamentSelectionPanel.hide();
        }
        if (this.playLeaguePanel != null) {
            this.playLeaguePanel.hide();
        }
        this.hideSabaccPanels();
        this.playOverlay.removeClass("play-flow-league");
        this.parkPlayFormFields();
        this.playSelectionPanel.show();
        this.setPlayFlowTitle(null);
        this.playBackButton.html("&lt; Back");
        // LOTR always offers Play Against Bots as the first Create Table option.
        if (this.playAiChoice != null) {
            this.playAiChoice.show();
        }
    },

    parkPlayFormFields:function() {
        if (this.playFormFields != null && this.playFormPanel != null)
            this.playFormPanel.append(this.playFormFields);
    },

    showTournamentInfo:function() {
        if (this.gameOptionsPanel) this.gameOptionsPanel.activate(false);
        this.playMode = "tournament";
        this.playSelectionPanel.hide();
        this.playFormPanel.hide();
        if (this.playBotPanel != null) {
            this.playBotPanel.hide();
        }
        if (this.playTournamentPanel != null) {
            this.playTournamentPanel.hide();
        }
        if (this.playLeaguePanel != null) {
            this.playLeaguePanel.hide();
        }
        this.hideSabaccPanels();
        this.playOverlay.removeClass("play-flow-league");
        this.parkPlayFormFields();
        this.setPlayFlowTitle("Tournament");
        if (this.playTournamentSelectionPanel != null)
            this.playTournamentSelectionPanel.show();
    },

    showTournamentForm:function(type) {
        if (this.gameOptionsPanel) this.gameOptionsPanel.activate(false);
        this.playMode = "tournament";
        this.playSelectionPanel.hide();
        this.playFormPanel.hide();
        if (this.playBotPanel != null) {
            this.playBotPanel.hide();
        }
        if (this.playTournamentSelectionPanel != null) {
            this.playTournamentSelectionPanel.hide();
        }
        if (this.playLeaguePanel != null) {
            this.playLeaguePanel.hide();
        }
        this.hideSabaccPanels();
        this.playOverlay.removeClass("play-flow-league");
        this.parkPlayFormFields();
        if (this.tournamentTypeSelect != null)
            this.tournamentTypeSelect.val(type || "constructed");
        if (this.tournamentTypeRow != null)
            this.tournamentTypeRow.hide();
        var label = this.tournamentTypeLabel(type);
        this.setPlayFlowTitle(label);
        if (this.playTournamentHeading != null)
            this.playTournamentHeading.text("Create " + label + " Tournament");
        this.populateTournamentFormats();
        this.syncTournamentTypeUi();
        this.syncTournamentPairingUi();
        this.updateTournamentDeckSize();
        var fmt = this.tournamentFormatCode();
        if (fmt)
            this.updateDecks(fmt, "default");
        this.fillTournamentDeckSelects();
        this.playTournamentPanel.show();
    },

    tournamentTypeLabel:function(type) {
        if (type === "sealed")
            return "Sealed";
        if (type === "draft")
            return "Draft";
        if (type === "cube")
            return "Cube";
        return "Constructed";
    },

    loadTournamentProducts:function() {
        var that = this;
        if (this.comm == null)
            return;
        this.comm.getTournamentProducts(function (xml) {
            that.tournamentProducts = [];
            if (xml == null || xml.documentElement == null)
                return;
            var nodes = xml.documentElement.getElementsByTagName("product");
            for (var i = 0; i < nodes.length; i++) {
                var node = nodes[i];
                that.tournamentProducts.push({
                    code: node.getAttribute("code"),
                    kind: node.getAttribute("kind"),
                    name: node.getAttribute("name"),
                    formatCode: node.getAttribute("formatCode"),
                    liveMax: parseInt(node.getAttribute("liveMax"), 10) || 128,
                    defaultPacks: parseInt(node.getAttribute("defaultPacks"), 10) || 1,
                    jsonCube: node.getAttribute("jsonCube") == "true",
                    wattoCube: node.getAttribute("wattoCube") == "true",
                    packChoices: node.getAttribute("packChoices") || ""
                });
            }
            that.syncTournamentTypeUi();
        }, {
            "0": function() {}
        });
    },

    tournamentTypeValue:function() {
        return this.tournamentTypeSelect != null ? (this.tournamentTypeSelect.val() || "constructed") : "constructed";
    },

    isLimitedTournamentType:function() {
        var type = this.tournamentTypeValue();
        return type === "sealed" || type === "draft" || type === "cube";
    },

    selectedTournamentProduct:function() {
        if (this.tournamentProducts == null || this.tournamentProductSelect == null)
            return null;
        var code = this.tournamentProductSelect.val();
        for (var i = 0; i < this.tournamentProducts.length; i++) {
            if (this.tournamentProducts[i].code === code)
                return this.tournamentProducts[i];
        }
        return null;
    },

    populateTournamentFormats:function() {
        if (this.tournamentFormatSelect == null || this.supportedFormatsSelect == null)
            return;
        if (this.isLimitedTournamentType())
            return;
        var prev = this.tournamentFormatSelect.val();
        this.tournamentFormatSelect.empty();
        var that = this;
        this.supportedFormatsSelect.find("option").each(function () {
            var opt = $(this);
            var value = opt.attr("value");
            var label = opt.text();
            if (value == null || value === "")
                return;
            if (/sealed|draft|cube/i.test(label) || /sealed|draft|cube/i.test(value))
                return;
            if (opt.attr("data-league-format") === "true" || opt.attr("data-league") === "1")
                return;
            that.tournamentFormatSelect.append($("<option></option>").attr("value", value).text(label)
                .attr("data-min-deck-size", opt.attr("data-min-deck-size"))
                .attr("data-max-deck-size", opt.attr("data-max-deck-size")));
            // #119: the format's per-option defaults and ranges, for the tournament options form
            var copy = that.tournamentFormatSelect.find("option").last();
            $.each(this.attributes, function (i, a) {
                if (a.name.indexOf("data-opt-") === 0)
                    copy.attr(a.name, a.value);
            });
        });
        if (that.selectHasValue(that.tournamentFormatSelect, "anything_goes"))
            that.tournamentFormatSelect.val("anything_goes");
        else if (prev && that.selectHasValue(that.tournamentFormatSelect, prev))
            that.tournamentFormatSelect.val(prev);
        else
            that.tournamentFormatSelect.val(that.tournamentFormatSelect.find("option").eq(0).attr("value"));
    },

    populateTournamentProducts:function() {
        if (this.tournamentProductSelect == null)
            return;
        var type = this.tournamentTypeValue();
        var prev = this.tournamentProductSelect.val();
        this.tournamentProductSelect.empty();
        var products = this.tournamentProducts || [];
        for (var i = 0; i < products.length; i++) {
            var product = products[i];
            if (product.kind !== type)
                continue;
            this.tournamentProductSelect.append($("<option></option>").attr("value", product.code).text(product.name));
        }
        if (prev && this.selectHasValue(this.tournamentProductSelect, prev))
            this.tournamentProductSelect.val(prev);
        else
            this.tournamentProductSelect.val(this.tournamentProductSelect.find("option").eq(0).attr("value"));
    },

    syncTournamentTypeUi:function() {
        var limited = this.isLimitedTournamentType();
        var type = this.tournamentTypeValue();
        if (this.tournamentProductRow != null)
            limited ? this.tournamentProductRow.show() : this.tournamentProductRow.hide();
        if (this.tournamentModeRow != null)
            (type === "draft" || type === "cube") ? this.tournamentModeRow.show() : this.tournamentModeRow.hide();
        if (this.tournamentPacksRow != null)
            (type === "draft" || type === "cube") ? this.tournamentPacksRow.show() : this.tournamentPacksRow.hide();
        var deckDisplay = limited ? "none" : "";
        if (this.tournamentLightPlayerRow != null) this.tournamentLightPlayerRow.css("display", deckDisplay);
        if (this.tournamentLightLibraryRow != null) this.tournamentLightLibraryRow.css("display", deckDisplay);
        if (this.tournamentDarkPlayerRow != null) this.tournamentDarkPlayerRow.css("display", deckDisplay);
        if (this.tournamentDarkLibraryRow != null) this.tournamentDarkLibraryRow.css("display", deckDisplay);
        if (this.tournamentCardPoolForm != null)
            this.tournamentCardPoolForm.show(!limited);
        if (limited)
            this.populateTournamentProducts();
        else
            this.populateTournamentFormats();
        this.syncTournamentProductUi();
    },

    syncTournamentProductUi:function() {
        var product = this.selectedTournamentProduct();
        var type = this.tournamentTypeValue();
        if (this.tournamentFormatSelect != null && product != null && product.formatCode)
            this.tournamentFormatSelect.val(product.formatCode);
        if (this.tournamentPacksSelect != null && (type === "draft" || type === "cube")) {
            var prev = this.tournamentPacksSelect.val();
            this.tournamentPacksSelect.empty();
            var choices = product && product.packChoices ? product.packChoices.split(",") : ["4", "6", "8"];
            var def = product ? String(product.defaultPacks) : "6";
            for (var i = 0; i < choices.length; i++) {
                var value = $.trim(choices[i]);
                if (!value)
                    continue;
                this.tournamentPacksSelect.append($("<option></option>").attr("value", value).text(value));
            }
            if (this.selectHasValue(this.tournamentPacksSelect, def))
                this.tournamentPacksSelect.val(def);
            else if (prev && this.selectHasValue(this.tournamentPacksSelect, prev))
                this.tournamentPacksSelect.val(prev);
        }
        this.clampTournamentMaxForLiveCube();
        this.updateTournamentDeckSize();
        if (this.tournamentFormatSelect != null && this.tournamentFormatCode())
            this.updateDecks(this.tournamentFormatCode(), "default");
    },

    tournamentPlayerCountCap:function() {
        var product = this.selectedTournamentProduct();
        var live = this.tournamentModeSelect != null && this.tournamentModeSelect.val() === "live";
        var cap = 128;
        if (live && product != null && this.tournamentTypeValue() === "cube")
            cap = product.liveMax || cap;
        return cap;
    },

    tournamentPlayerCount:function() {
        var n = parseInt(this.tournamentPlayerCountInput.val(), 10);
        if (isNaN(n))
            n = 4;
        var cap = this.tournamentPlayerCountCap();
        if (n < 2)
            n = 2;
        if (n > cap)
            n = cap;
        return n;
    },

    clampTournamentPlayerCountInput:function() {
        if (this.tournamentPlayerCountInput == null)
            return this.tournamentPlayerCount();
        var n = this.tournamentPlayerCount();
        this.tournamentPlayerCountInput.val(String(n));
        return n;
    },

    nudgeTournamentPlayerCount:function(delta) {
        var n = this.tournamentPlayerCount() + delta;
        this.tournamentPlayerCountInput.val(String(n));
        this.clampTournamentPlayerCountInput();
        this.prefillTournamentGamesFromMax();
    },

    clampTournamentMaxForLiveCube:function() {
        if (this.tournamentPlayerCountInput == null)
            return;
        var cap = this.tournamentPlayerCountCap();
        this.tournamentPlayerCountInput.attr("max", String(cap));
        if (this.tournamentPlayerCount() > cap) {
            this.clampTournamentPlayerCountInput();
            this.prefillTournamentGamesFromMax();
        }
    },

    recommendedTournamentGames:function(playerCount) {
        var n = parseInt(playerCount, 10);
        if (isNaN(n) || n <= 2)
            return 2;
        if (n <= 4)
            return 4;
        if (n <= 8)
            return 6;
        if (n <= 16)
            return 8;
        if (n <= 32)
            return 10;
        if (n <= 64)
            return 12;
        return 14;
    },

    prefillTournamentGamesFromMax:function() {
        if (this.tournamentGamesSelect == null || this.tournamentPlayerCountInput == null)
            return;
        if (this.tournamentPairingSelect != null && this.tournamentPairingSelect.val() === "matchPlay")
            return;
        var rec = this.recommendedTournamentGames(this.tournamentPlayerCount());
        this.tournamentGamesSelect.val(String(rec));
    },

    syncTournamentPairingUi:function() {
        var matchPlay = this.tournamentPairingSelect != null && this.tournamentPairingSelect.val() === "matchPlay";
        if (this.tournamentGamesRow != null) {
            if (matchPlay)
                this.tournamentGamesRow.hide();
            else
                this.tournamentGamesRow.show();
        }
        if (!matchPlay)
            this.prefillTournamentGamesFromMax();
    },

    fillTournamentDeckSelects:function() {
        if (this.tournamentLightPlayerSelect == null)
            return;
        this.fillDeckSelect(this.tournamentLightPlayerSelect, false, "light", "Choose one of your Light decks", true);
        this.fillDeckSelect(this.tournamentLightLibrarySelect, true, "light", "Select a Library Light Deck", false);
        this.fillDeckSelect(this.tournamentDarkPlayerSelect, false, "dark", "Choose one of your Dark decks", true);
        this.fillDeckSelect(this.tournamentDarkLibrarySelect, true, "dark", "Select a Library Dark Deck", false);
        this.refreshExclusiveDeckPairHighlight(this.tournamentLightPlayerSelect, this.tournamentLightLibrarySelect);
        this.refreshExclusiveDeckPairHighlight(this.tournamentDarkPlayerSelect, this.tournamentDarkLibrarySelect);
    },

    fillJoinDualDeckSelects:function(playerXml, libraryXml, showLibrary) {
        var that = this;
        var fillSide = function(playerSelect, libSelect, side, playerXml, libraryXml, showLibrary, generate) {
            playerSelect.empty();
            libSelect.empty();
            libSelect.append($("<option></option>").attr("value", "").text("Select a Library Deck"));
            var tag = side === "light" ? "lightDeck" : "darkDeck";
            var prefix = side === "light" ? "[LIGHT] " : "[DARK] ";
            var playerCount = 0;
            var libCount = 0;
            if (playerXml != null && playerXml.documentElement != null)
                playerCount = generate(playerXml.documentElement.getElementsByTagName(tag), prefix, "false", side, playerSelect, side);
            if (showLibrary && libraryXml != null && libraryXml.documentElement != null)
                libCount = generate(libraryXml.documentElement.getElementsByTagName(tag), prefix, "true", side, libSelect, side);
            if (playerCount === 0) {
                playerSelect.append($("<option></option>").attr("value", "").text(that.noDecksText(that.joinDeckList, side)));
            } else {
                playerSelect.prepend($("<option></option>").attr("value", "").text("Choose one of your decks"));
                playerSelect.val(playerSelect.find("option").eq(1).attr("value"));
                libSelect.val("");
            }
            if (playerCount === 0 && showLibrary && libCount > 0)
                that.chooseStarter(libSelect);
            return playerCount + (showLibrary ? libCount : 0);
        };
        var generate = $.proxy(this.generateDeckRow, this);
        var lightTotal = fillSide(this.joinLightPlayerSelect, this.joinLightLibrarySelect, "light", playerXml, libraryXml, showLibrary, generate);
        var darkTotal = fillSide(this.joinDarkPlayerSelect, this.joinDarkLibrarySelect, "dark", playerXml, libraryXml, showLibrary, generate);
        this.refreshExclusiveDeckPairHighlight(this.joinLightPlayerSelect, this.joinLightLibrarySelect);
        this.refreshExclusiveDeckPairHighlight(this.joinDarkPlayerSelect, this.joinDarkLibrarySelect);
        if (lightTotal === 0 || darkTotal === 0) {
            if (playerXml != null)
                this.showJoinError("You need both a Light Side deck and a Dark Side deck legal for this format.");
            this.setJoinSubmitEnabled(false);
        } else {
            this.setJoinSubmitEnabled(true);
        }
    },

    submitPlayerMadeJoin:function(pending) {
        var that = this;
        var light = this.selectedDeckFromPair(this.joinLightPlayerSelect, this.joinLightLibrarySelect);
        var dark = this.selectedDeckFromPair(this.joinDarkPlayerSelect, this.joinDarkLibrarySelect);
        if (light == null || dark == null) {
            this.showJoinError("Select both a Light Side deck and a Dark Side deck.");
            return;
        }
        if (light.side != null && light.side !== "light") {
            this.showJoinError("The Light Side selection must be a Light Side deck.");
            return;
        }
        if (dark.side != null && dark.side !== "dark") {
            this.showJoinError("The Dark Side selection must be a Dark Side deck.");
            return;
        }
        var button = $(this.joinSubmitButton);
        if (button.hasClass("ui-button"))
            button.button("disable");
        var onDone = function() {
            setTimeout(function() {
                if (button.hasClass("ui-button"))
                    button.button("enable");
            }, 1500);
        };
        var errorMap = {
            "0": function() { that.showJoinError("Server unavailable or connection problem."); onDone(); },
            "400": function(xhr) {
                var message = xhr.getResponseHeader("message");
                that.showJoinError(message != null ? message : "Bad request. Check your decks and try again.");
                onDone();
            },
            "401": function() { that.showJoinError("You are not logged in."); onDone(); },
            "404": function() { that.showJoinError("Tournament not found."); onDone(); },
            "500": function() { that.showJoinError("Server error. Try again."); onDone(); }
        };
        var submitFn = pending.kind === "lockDecks"
            ? function(cb, errors) { that.comm.lockTournamentDecks(pending.id, light.name, light.sample, dark.name, dark.sample, cb, errors); }
            : function(cb, errors) { that.comm.joinPlayerMadeQueue(pending.id, light.name, light.sample, dark.name, dark.sample, cb, errors); };
        submitFn(function (xml) {
            onDone();
            if (xml != null && xml.documentElement != null && xml.documentElement.tagName == "error") {
                that.showJoinError(xml.documentElement.getAttribute("message") || "Unable to join.");
                return;
            }
            that.closeJoinOverlay();
        }, errorMap);
    },

    openLimitedTournamentTab:function(kind, tournamentId, collectionCode, cubeSoloType) {
        var url;
        if (kind === "draft") {
            if (cubeSoloType)
                url = GEMP_UI_ROOT + "soloDraft.html?leagueType=" + encodeURIComponent(collectionCode || cubeSoloType);
            else
                url = GEMP_UI_ROOT + "draft.html?tournamentId=" + encodeURIComponent(tournamentId)
                    + (collectionCode ? "&collection=" + encodeURIComponent(collectionCode) : "");
        } else {
            url = GEMP_UI_ROOT + "deckBuild.html?collection=" + encodeURIComponent(collectionCode || "")
                + "&product=" + encodeURIComponent("all");
        }
        window.open(url, "_blank");
    },

    maybePromptLimitedStart:function(tournamentId, stage, collectionCode, cubeSoloType, name) {
        if (this.promptedLimited == null)
            this.promptedLimited = {};
        if (stage !== "Drafting" && stage !== "Deck building")
            return;
        var key = tournamentId + ":" + stage;
        if (this.promptedLimited[key])
            return;
        this.promptedLimited[key] = true;
        var that = this;
        var kind = stage === "Drafting" ? "draft" : "deck";
        var label = stage === "Drafting" ? "Open draft" : "Open deck builder";
        var content = $("<div></div>");
        content.append($("<p></p>").text((name || "Your tournament") + " is in " + stage.toLowerCase() + "."));
        content.dialog({
            title: stage,
            modal: true,
            resizable: false,
            width: 360,
            closeText: "",
            buttons: [
                {
                    text: label,
                    click: function () {
                        that.openLimitedTournamentTab(kind, tournamentId, collectionCode, cubeSoloType);
                        $(this).dialog("close");
                    }
                },
                {
                    text: "Later",
                    click: function () {
                        $(this).dialog("close");
                    }
                }
            ],
            close: function () {
                content.dialog("destroy").remove();
            }
        });
    },

    submitCreateTournament:function() {
        var that = this;
        var type = this.tournamentTypeValue();
        var limited = this.isLimitedTournamentType();
        var light = limited ? {name: "", sample: "false"} : this.selectedDeckFromPair(this.tournamentLightPlayerSelect, this.tournamentLightLibrarySelect);
        var dark = limited ? {name: "", sample: "false"} : this.selectedDeckFromPair(this.tournamentDarkPlayerSelect, this.tournamentDarkLibrarySelect);
        if (!limited && (light == null || dark == null)) {
            this.showTournamentError("Select both a Light Side deck and a Dark Side deck.");
            return;
        }
        var product = this.selectedTournamentProduct();
        if (limited && product == null) {
            this.showTournamentError("Choose a " + type + " product.");
            return;
        }
        var pairing = this.tournamentPairingSelect.val() || "swiss";
        var tournamentFormat = product != null ? product.formatCode
            : this.tournamentFormatCode(function (message) { that.showTournamentError(message); });
        if (tournamentFormat == null)
            return;
        var params = {
            type: type,
            formatCode: tournamentFormat,
            productCode: product != null ? product.code : "",
            draftMode: (type === "draft" || type === "cube") ? (this.tournamentModeSelect.val() || "solo") : "",
            packCount: (type === "draft" || type === "cube") ? (this.tournamentPacksSelect.val() || "0") : "0",
            pairing: pairing,
            totalGames: this.tournamentGamesSelect.val() || "4",
            maxPlayers: String(this.clampTournamentPlayerCountInput()),
            readyCheckSeconds: this.tournamentReadySelect.val() || "60",
            privateEvent: this.tournamentPrivateCheckbox != null && this.tournamentPrivateCheckbox.is(":checked") ? "true" : "false",
            titlePrefix: this.tournamentTitleInput != null ? this.tournamentTitleInput.val() : "",
            lightDeckName: light.name,
            lightSampleDeck: light.sample,
            darkDeckName: dark.name,
            darkSampleDeck: dark.sample,
            gameOptions: this.tournamentGameOptions(),
            cardPool: ""
        };
        if (!limited && this.tournamentCardPoolForm != null) {
            try {
                params.cardPool = this.tournamentCardPoolForm.json();
            } catch (e) {
                this.showTournamentError(e.message);
                return;
            }
        }
        var button = $(this.tournamentCreateButton);
        if (button.hasClass("ui-button"))
            button.button("disable");
        var onDone = function() {
            setTimeout(function() {
                if (button.hasClass("ui-button"))
                    button.button("enable");
            }, 1500);
        };
        this.comm.createTournament(params, function (xml) {
            onDone();
            if (xml != null && xml.documentElement != null && xml.documentElement.tagName == "error") {
                that.showTournamentError(xml.documentElement.getAttribute("message") || "Unable to create tournament.");
                return;
            }
            that.closePlayOverlay();
        }, {
            "0": function() { that.showTournamentError("Server unavailable or connection problem."); onDone(); },
            "400": function() { that.showTournamentError("Bad request. Check your decks and options."); onDone(); },
            "401": function() { that.showTournamentError("You are not logged in."); onDone(); },
            "500": function() { that.showTournamentError("Server error. Try again."); onDone(); }
        });
    },

    showTournamentError:function(message) {
        if (this.tournamentResultDiv == null) {
            this.chat.appendMessage(message, "warningMessage");
            return;
        }
        this.tournamentResultDiv.text(message);
        this.chat.appendMessage(message, "warningMessage");
    },

    showPlayForm:function(mode) {
        // Slice 1.5: league uses its own full panel
        if (mode === "league") {
            this.showLeaguePanel();
            return;
        }
        this.playMode = mode;
        if (this.gameOptionsPanel) this.gameOptionsPanel.activate(true);
        this.playSelectionPanel.hide();
        if (this.playTournamentPanel != null) {
            this.playTournamentPanel.hide();
        }
        if (this.playTournamentSelectionPanel != null) {
            this.playTournamentSelectionPanel.hide();
        }
        if (this.playLeaguePanel != null) {
            this.playLeaguePanel.hide();
        }
        this.hideSabaccPanels();
        this.playOverlay.removeClass("play-flow-league");

        if (this.playLeagueEmpty != null) {
            this.playLeagueEmpty.hide();
        }
        this.playFormFields.show();

        if (mode === "ai") {
            this.setPlayFlowTitle("Bot");
            this.opponentSelect.val("ai");
            this.casualCreditsLine.hide();
            if (this.libraryDeckLabel)
                this.libraryDeckLabel.text("Your Deck from Library");
            this.playFormPanel.hide();
            if (this.playBotFieldsHost != null)
                this.playBotFieldsHost.append(this.playFormFields);
            this.playBotPanel.show();
        } else {
            this.setPlayFlowTitle("Casual");
            this.playFormTitle.text("Open Casual Table");
            this.showGameCredits(this.casualCreditsLine);
            this.opponentSelect.val("human");
            if (this.libraryDeckLabel)
                this.libraryDeckLabel.text("Library Deck");
            if (this.playBotPanel != null)
                this.playBotPanel.hide();
            this.playFormPanel.append(this.playFormFields);
            this.playFormPanel.show();
        }

        this.applyCasualBotFieldVisibility();
        this.syncDefaultFlowCheckbox();
        this.clearPlayFormResult();

        this.filterFormatsForPlayMode(mode);
        this.updateGameOptions();
        var fmt = this.playFormatCode();
        this.updateDecks(fmt, "default");
        this.updateAiDecksForSelection();
        this.updateCreateTableLabel();

        if (this.supportedFormatsInitialized) {
            this.supportedFormatsSelect.css("display", "");
            this.createTableButton.css("display", "");
        }
    },

    /**
     * #116: resets the Play form's option rows for the selected format and mode. Changing format resets every option
     * to that format's default, so a hidden control can't keep a previous table's value. League tables are locked.
     */
    updateGameOptions:function() {
        if (!this.gameOptionsForm || !this.supportedFormatsSelect)
            return;
        var option = this.supportedFormatsSelect.find("option:selected");
        var league = this.playMode === "league" || option.attr("data-league") === "1" || option.attr("data-league-format") === "true";
        this.gameOptionsForm.refresh(option, this.playMode === "ai" ? "BOT" : "CASUAL", league, option.attr("data-options"));
    },

    /** What a player should know before the first big game: the text is in bigGames.js, shared with the game page. */
    howBigGamesWork:function() {
        return $("<details class='players-help'><summary>How big games work</summary></details>").append(
            $("<ul></ul>").append($.map(BigGames.HOW, function (line) { return $("<li></li>").text(line)[0]; })));
    },

    /** Art, Classic or 3D table for this player's big games, in this browser; the game page has the same choice (gameViews.js). */
    bigGameTableChoice:function() {
        var select = $("<select><option value='new'>Art</option><option value='original'>Classic</option><option value='3d'>3D</option></select>")
            .val(BigGames.savedTable(true))
            .change(function () {
                BigGames.saveTable(true, $(this).val());
                BigGames.showSavedTable();
            });
        return $("<div class='big-table-choice'></div>").append($("<label>How your screen shows the game: </label>").append(select),
            "<div class='play-subtitle'>Only for you. You can change it during the game.</div>");
    },

    /** Moves the "players" rows of the game options up under Format. Does nothing where the server doesn't offer them. */
    placePlayersRows:function() {
        var rows = this.gameOptionsForm.rows;
        this.playersRows.empty();
        if (rows.players == null)
            return;
        rows.players.row.find(".play-form-label").text("Players");
        this.playersHelp = this.howBigGamesWork();
        this.playersRules = $("<details class='players-help'><summary>Rules for big games (optional)</summary></details>");
        this.tableChoice = this.bigGameTableChoice();
        this.playersRows.append(rows.players.row, this.playersHint, this.tableChoice, this.playersHelp, this.playersRules);
        this.playersRuleGroups = {};
        for (var id in BigGames.OPTIONS)
            if (rows[id] != null) {
                var option = BigGames.OPTIONS[id];
                if (this.playersRuleGroups[option.group] == null)
                    this.playersRuleGroups[option.group] = (option.group === "Cards" // the long one starts folded
                        ? $("<details class='players-rule-group'></details>").append($("<summary></summary>").text(option.group))
                        : $("<fieldset class='players-rule-group'></fieldset>").append($("<legend></legend>").text(option.group))).appendTo(this.playersRules);
                rows[id].row.find(".play-form-label").text(option.label);
                this.playersRuleGroups[option.group].append(rows[id].row);
            }
    },

    /** Whether the Play form is set to more than two players. */
    isMoreThanTwo:function() {
        return this.gameOptionsForm != null && this.playMode !== "league" && this.gameOptionsForm.value("players") !== "";
    },

    /** Shows what goes with the chosen number of players. Runs after every change to the game options. */
    syncPlayersRows:function() {
        var form = this.gameOptionsForm;
        if (form == null || form.rows == null || form.rows.players == null || this.playersRows == null)
            return;
        this.playersRows.toggle(!form.rows.players.input.prop("disabled"));
        if (!form.rows.players.input.prop("disabled"))
            this.playCasualChoice.find(".play-subtitle").text("A game with other players: 1 against 1, or up to 8 players and bots.");
        var more = this.isMoreThanTwo();
        var show = /^[2-9]v/.test(form.value("players")); // 2v2, 3v3, 2v2v2
        var used = {}, changed = 0, changedIn = {};
        for (var id in BigGames.OPTIONS)
            if (form.rows[id] != null) {
                var fits = BigGames.OPTIONS[id].teams ? show : more;
                form.rows[id].row.toggle(fits);
                form.rows[id].input.prop("disabled", !fits);
                var teamChoice = BigGames.OPTIONS[id].teamChoice;
                if (teamChoice) {
                    if (!show && form.value(id) === teamChoice)
                        form.rows[id].input.val("");
                    form.rows[id].input.find("option").filter(function () { return this.value === teamChoice; }).prop({hidden: !show, disabled: !show});
                }
                used[BigGames.OPTIONS[id].group] = used[BigGames.OPTIONS[id].group] || fits;
                if (fits && form.value(id) !== "") {
                    changed++;
                    changedIn[BigGames.OPTIONS[id].group] = (changedIn[BigGames.OPTIONS[id].group] || 0) + 1;
                }
            }
        for (var group in this.playersRuleGroups || {})
            this.playersRuleGroups[group].toggle(!!used[group])
                .children("summary").text(group + " (" + (changedIn[group] ? changedIn[group] + " changed" : "optional") + ")");
        if (this.playersRules != null)
            this.playersRules.children("summary").text("Rules for big games (" + (changed ? changed + " changed" : "optional") + ")");
        if (this.playersHelp != null)
            this.playersHelp.add(this.playersRules).add(this.tableChoice).toggle(more);
        this.playersHint.text(!more ? "" : this.playMode === "ai"
            ? "You and this bot take a seat first. After you create the table, add more bots or let other players join."
            : "You take a seat first. After you create the table, others choose a seat and you can add bots.").toggle(more);
        if (more !== this.wasMoreThanTwo) {
            this.wasMoreThanTwo = more;
            if (this.playMode === "ai")
                this.updateBotDeckSelects();
        }
    },

    /** Kept for older callers; the starting credits row is now one of the game options. */
    updateStartingCredits:function() {
        this.updateGameOptions();
    },

    /**
     * #90: a "Deck size" number input. Empty means the format's own size; any other value must be in the
     * supported range, which comes from the server (hall attributes minSupportedDeckSize / maxSupportedDeckSize).
     */
    buildDeckSizeControl:function(id, onChange) {
        var that = this;
        var row = $("<div class='play-form-row play-form-deck-size-row'></div>");
        row.append("<label class='play-form-label' for='" + id + "'>Deck size</label>");
        var input = $("<input type='number' step='1' class='play-form-select play-deck-size-input' id='" + id + "'>");
        input.attr("min", this.minSupportedDeckSize).attr("max", this.maxSupportedDeckSize);
        var note = $("<span class='play-deck-size-note'></span>");
        row.append(input);
        row.append(note);
        var timer = null;
        input.on("input change", function () {
            if (timer != null)
                clearTimeout(timer);
            timer = setTimeout(function () {
                timer = null;
                if (onChange)
                    onChange();
            }, 400);
        });
        return {row: row, input: input, note: note};
    },

    /** The format's own size as text: "60", or "10–60" for a range. */
    formatDeckSizeLabel:function(option) {
        var min = option != null ? option.attr("data-min-deck-size") : null;
        var max = option != null ? option.attr("data-max-deck-size") : null;
        if (!min || !max)
            return "";
        return min === max ? min : (min + "–" + max);
    },

    /** Resets a deck size control to the selected format's default. */
    resetDeckSizeControl:function(input, note, option, fixed) {
        if (input == null)
            return;
        var label = this.formatDeckSizeLabel(option);
        input.attr("min", this.minSupportedDeckSize).attr("max", this.maxSupportedDeckSize);
        input.val("");
        input.attr("placeholder", label || "default");
        input.prop("disabled", !!fixed);
        if (fixed)
            note.text("Set by the league for all its games.");
        else
            note.text((label ? "Format default " + label + ". " : "Leave empty for the format default. ")
                + "Any size from " + this.minSupportedDeckSize + " to " + this.maxSupportedDeckSize + ".");
    },

    updateDeckSize:function() {
        this.updateGameOptions();
        if (!this.deckSizeRow)
            return;
        var option = this.supportedFormatsSelect.find("option:selected");
        var league = this.playMode === "league" || option.attr("data-league") === "1" || option.attr("data-league-format") === "true";
        this.resetDeckSizeControl(this.deckSizeInput, this.deckSizeNote, option, league);
    },

    /**
     * The format code to send for a base format and a typed deck size: the base code when the size is left empty or
     * is the format's own fixed size, otherwise "<format>@<size>". Returns null (and reports) for a size out of range.
     */
    sizedFormatCode:function(baseCode, input, option, report) {
        if (!baseCode || input == null || input.prop("disabled"))
            return baseCode;
        var value = $.trim(input.val() || "");
        if (value === "")
            return baseCode;
        var size = Number(value);
        if (!/^[0-9]{1,4}$/.test(value) || size < this.minSupportedDeckSize || size > this.maxSupportedDeckSize) {
            if (report)
                report("Deck size must be a whole number from " + this.minSupportedDeckSize + " to " + this.maxSupportedDeckSize + ".");
            return null;
        }
        var min = option != null ? option.attr("data-min-deck-size") : null;
        var max = option != null ? option.attr("data-max-deck-size") : null;
        if (min && min === max && Number(min) === size)
            return baseCode;
        return baseCode + "@" + size;
    },

    /** The Play form's format code, with the chosen deck size (#90). */
    playFormatCode:function(report) {
        var base = this.supportedFormatsSelect != null ? this.supportedFormatsSelect.val() : null;
        if (this.playMode === "league" || this.gameOptionsForm == null)
            return base;
        var message = this.gameOptionsForm.validate();
        if (message != null) {
            if (report) {
                if (this.gameOptionsPanel) this.gameOptionsPanel.showValidation(message);
                report(message);
            }
            return report ? null : base;
        }
        return this.gameOptionsForm.deckListCode(base);
    },

    /** The tournament form's format code, with the chosen deck size (#90). */
    tournamentFormatCode:function(report) {
        var base = this.tournamentFormatSelect != null ? this.tournamentFormatSelect.val() : null;
        if (this.isLimitedTournamentType())
            return base;
        if (this.tournamentOptionsForm == null)
            return base;
        var message = this.tournamentOptionsForm.validate();
        if (message != null) {
            if (report) {
                report(message);
                this.tournamentOptionsForm.showInvalid();
            }
            return report ? null : base;
        }
        return this.tournamentOptionsForm.deckListCode(base);
    },

    /** What a press on the option chips of a table or event does: all its rules, as the server has them. */
    rulesOpener:function(where, name) {
        var that = this;
        return !window.GameRules ? null : function () {
            GameRules.open(name ? name + ": rules" : "Rules of this table", function (found, failed) {
                that.comm.getRules(where, found, GameRules.failures(failed));
            }, where.eventId ? "Set by the event." : "");
        };
    },

    /** #222: a "Rules" link on a hall row whose event has a custom card pool, showing the saved rules to anyone. */
    appendCardPoolRulesLink:function(cell, eventId, optionsText, eventName) {
        if (typeof CardPoolForm === "undefined" || !CardPoolForm.hasPool(optionsText))
            return;
        var that = this;
        var link = $("<a href='#' class='card-pool-rules-link'>Rules</a>");
        link.click(function (e) {
            e.preventDefault();
            CardPoolForm.showRulesDialog(that.comm, eventId, eventName ? eventName + ": rules" : "Event rules");
        });
        cell.append(" ").append(link);
    },

    /** The tournament form's non-default game options, as the JSON the server reads (#119). */
    tournamentGameOptions:function() {
        if (this.isLimitedTournamentType() || this.tournamentOptionsForm == null)
            return "{}";
        return JSON.stringify(this.tournamentOptionsForm.values());
    },

    updateTournamentDeckSize:function() {
        if (!this.tournamentDeckSizeRow)
            return;
        var limited = this.isLimitedTournamentType();
        this.tournamentDeckSizeRow.css("display", limited ? "none" : "");
        if (this.tournamentOptionsForm != null) {
            if (this.gameOptionsRoot != null && $.isEmptyObject(this.tournamentOptionsForm.rows))
                this.tournamentOptionsForm.setRegistry(this.gameOptionsRoot);
            this.tournamentOptionsForm.refresh(this.tournamentFormatSelect.find("option:selected"), "TOURNAMENT", false);
        }
    },

    applyCasualBotFieldVisibility:function() {
        var ai = this.playMode === "ai";
        if (this.aiControlsDiv) {
            if (ai)
                this.aiControlsDiv.show();
            else
                this.aiControlsDiv.hide();
        }
        if (this.botPlayerDeckRow)
            ai ? this.botPlayerDeckRow.show() : this.botPlayerDeckRow.hide();
        if (this.botLibraryDeckRow)
            ai ? this.botLibraryDeckRow.show() : this.botLibraryDeckRow.hide();
        if (this.descRow)
            ai ? this.descRow.hide() : this.descRow.show();
        if (this.tableAccess)
            this.tableAccess.root.toggle(!ai);
    },

    syncDefaultFlowCheckbox:function() {
        if (this.defaultFlowCheckbox == null)
            return;
        var flow = $.cookie("play-default-flow");
        this.defaultFlowCheckbox.find("input").prop("checked", flow === this.playMode);
    },

    clearPlayFormResult:function() {
        if (this.playFormResult == null)
            return;
        this.playFormResult.removeClass("result-error result-success").text("");
    },

    showPlayFormResult:function(message, isError) {
        if (this.playFormResult == null)
            return;
        this.playFormResult.removeClass("result-error result-success")
            .addClass(isError ? "result-error" : "result-success")
            .text(message || "");
    },

    bareHallPlayerName:function(raw) {
        if (raw == null)
            return "";
        var s = String(raw).replace(/&[a-zA-Z0-9#]+;/g, "");
        s = s.replace(/^[*+]+/, "");
        s = $.trim(s);
        if (s === "")
            return "";
        // Role markers are gone now; the rest is the name, which may contain spaces (#249, t122u).
        return s;
    },

    bindExclusiveDeckPair:function(playerSelect, librarySelect, onChange) {
        var that = this;
        playerSelect.change(function () {
            if (playerSelect.val())
                librarySelect.val("");
            that.refreshExclusiveDeckPairHighlight(playerSelect, librarySelect);
            that.applyDeckSizeOfSelectedDeck(playerSelect);
            if (typeof onChange == "function")
                onChange();
        });
        librarySelect.change(function () {
            if (librarySelect.val())
                playerSelect.val("");
            that.refreshExclusiveDeckPairHighlight(playerSelect, librarySelect);
            that.applyDeckSizeOfSelectedDeck(librarySelect);
            if (typeof onChange == "function")
                onChange();
        });
    },

    /**
     * #120: picking a deck listed at another size ("(100 cards)") sets the form's deck size to it and reloads the deck
     * lists at that size; the picked deck stays selected.
     */
    applyDeckSizeOfSelectedDeck:function(select) {
        var size = select.find(":selected").attr("data-deck-size");
        if (!size)
            return;
        var tournament = this.playMode === "tournament";
        var form = tournament ? this.tournamentOptionsForm : this.gameOptionsForm;
        var sizeBefore = form != null ? form.effective("deckSize") : "", deckName = select.val();
        if (form == null || !form.setValue("deckSize", size))
            return;
        form.tell("\u201c" + deckName + "\u201d has " + size + " cards, so every deck at this table must have " + size + (sizeBefore ? " now, not " + sizeBefore : "") + ".");
        var fmt = tournament ? this.tournamentFormatCode() : this.playFormatCode();
        if (fmt)
            this.updateDecks(fmt, "default");
    },

    refreshExclusiveDeckPairHighlight:function(playerSelect, librarySelect) {
        if (playerSelect == null || librarySelect == null)
            return;
        var playerRow = playerSelect.closest(".play-form-row");
        var libraryRow = librarySelect.closest(".play-form-row");
        playerRow.removeClass("play-form-row--selected play-form-row--dim");
        libraryRow.removeClass("play-form-row--selected play-form-row--dim");
        var playerVal = playerSelect.val();
        var libraryVal = librarySelect.val();
        var libraryVisible = libraryRow.length > 0 && libraryRow.is(":visible");
        if (playerVal) {
            playerRow.addClass("play-form-row--selected");
            if (libraryVisible)
                libraryRow.addClass("play-form-row--dim");
        } else if (libraryVal && libraryRow.hasClass("sp-merged")) {
            playerRow.addClass("play-form-row--selected");      // one field for both (deckPicker.js)
        } else if (libraryVal && libraryVisible) {
            libraryRow.addClass("play-form-row--selected");
            playerRow.addClass("play-form-row--dim");
        }
    },

    selectedDeckFromPair:function(playerSelect, librarySelect) {
        var libVal = librarySelect != null ? librarySelect.val() : null;
        if (libVal != null && libVal !== "") {
            var libOpt = librarySelect.find(":selected");
            return {
                name:libVal,
                sample:"true",
                side:libOpt.attr("data-side")
            };
        }
        var playerVal = playerSelect != null ? playerSelect.val() : null;
        if (playerVal != null && playerVal !== "") {
            var playerOpt = playerSelect.find(":selected");
            return {
                name:playerVal,
                sample:"false",
                side:playerOpt.attr("data-side")
            };
        }
        return null;
    },

    selectHasValue:function(select, value) {
        var found = false;
        if (select == null)
            return false;
        select.find("option").each(function () {
            if ($(this).attr("value") === value)
                found = true;
        });
        return found;
    },

    fillDeckSelect:function(select, sampleOnly, requiredSide, placeholder, selectDefault) {
        if (select == null)
            return 0;
        // a deck that was chosen before a failed request comes back with the next answer
        var prev = select.val() || select.data("keptDeck");
        if (this.deckOptions.length > 0)
            select.removeData("keptDeck");
        select.empty();
        select.append($("<option></option>").attr("value", "").text(placeholder));
        var count = 0;
        var i;
        for (i = 0; i < this.deckOptions.length; i++) {
            var opt = this.deckOptions[i];
            if (sampleOnly && !opt.sample)
                continue;
            if (!sampleOnly && opt.sample)
                continue;
            if (requiredSide != null && requiredSide !== "" && opt.side !== requiredSide && opt.side !== "other")
                continue;
            var option = $("<option></option>");
            option.attr("value", opt.name);
            option.attr("data-sample-deck", opt.sample ? "true" : "false");
            option.attr("data-side", opt.side);
            if (opt.deckSize)
                option.attr("data-deck-size", opt.deckSize);
            var label = opt.label;
            if (sampleOnly && label.indexOf("Sample: ") === 0)
                label = label.substring(8);
            option.text(label);
            select.append(option);
            count++;
        }
        if (count == 0 && !sampleOnly) {
            select.empty();
            select.append($("<option></option>").attr("value", "").text(this.noDecksText(this.playDeckList, requiredSide)));
            return 0;
        }
        if (prev != null && prev !== "") {
            var found = false;
            select.find("option").each(function () {
                if ($(this).attr("value") === prev)
                    found = true;
            });
            if (found) {
                select.val(prev);
                return count;
            }
        }
        // never a deck that would need another deck size: that is the player's choice
        if (selectDefault && count > 0)
            select.val(select.find("option:not([data-deck-size])").eq(1).attr("value") || "");
        return count;
    },

    /** The empty field: decks that are only not legal here are still the player's. */
    noDecksText:function(list, side) {
        var sideName = side === "light" ? "Light " : side === "dark" ? "Dark " : "";
        if (list != null && (list.state === "loading" || list.state === "failed"))
            return list.state === "loading" ? "Loading your decks\u2026" : "Decks not loaded";
        if (list != null && $.grep(list.illegal, function (deck) { return !side || deck.side === side; }).length > 0)
            return "None of your " + sideName + "decks is legal here";
        return sideName ? "You have no " + sideName + "decks yet" : "You have no decks yet";
    },

    fillSplitDeckSelects:function() {
        this.fillDeckSelect(this.playerDeckSelect, false, null, "Choose one of your decks", true);
        this.fillDeckSelect(this.libraryDeckSelect, true, null, "Select a Library Deck", false);
        this.updateBotDeckSelects();
        this.refreshExclusiveDeckPairHighlight(this.playerDeckSelect, this.libraryDeckSelect);
        this.fillTournamentDeckSelects();
    },

    oppositeSide:function(side) {
        if (side === "dark")
            return "light";
        if (side === "light")
            return "dark";
        return null;
    },

    /** The side the bot's deck must have, null for either. */
    botDeckSide:function() {
        // #177: with "Deck: same side allowed" the bot may play a deck of either side
        var sameSide = this.gameOptionsForm != null && this.gameOptionsForm.effective("sameSide") === "true";
        // with more than two players the bot may be a teammate
        return sameSide || this.isMoreThanTwo() ? null : this.oppositeSide(this.getSelectedDeckSide());
    },

    updateBotDeckSelects:function() {
        var required = this.botDeckSide();
        var prevBotPlayer = this.botPlayerDeckSelect != null ? this.botPlayerDeckSelect.val() : null;
        var prevBotLib = this.botLibraryDeckSelect != null ? this.botLibraryDeckSelect.val() : null;
        var playerCount = this.fillDeckSelect(this.botPlayerDeckSelect, false, required, "Choose one of your decks", false);
        var libCount = this.fillDeckSelect(this.botLibraryDeckSelect, true, required, "Select a Library Deck", false);
        if (prevBotLib != null && prevBotLib !== "" && this.selectHasValue(this.botLibraryDeckSelect, prevBotLib)) {
            this.botLibraryDeckSelect.val(prevBotLib);
            this.botPlayerDeckSelect.val("");
        } else if (prevBotPlayer != null && prevBotPlayer !== "" && this.selectHasValue(this.botPlayerDeckSelect, prevBotPlayer)) {
            this.botPlayerDeckSelect.val(prevBotPlayer);
            this.botLibraryDeckSelect.val("");
        } else if (playerCount > 0 && this.botPlayerDeckSelect.find("option:not([data-deck-size])").length > 1) {
            this.botPlayerDeckSelect.val(this.botPlayerDeckSelect.find("option:not([data-deck-size])").eq(1).attr("value"));
            this.botLibraryDeckSelect.val("");
        } else if (libCount > 0) {
            this.chooseStarter(this.botLibraryDeckSelect);
            this.botPlayerDeckSelect.val("");
        }
        this.refreshExclusiveDeckPairHighlight(this.botPlayerDeckSelect, this.botLibraryDeckSelect);
    },

    // Slice 1.5b — LOTR CreateLeagueTable parity: Open League Table + Join Leagues
    /** What a game against a person pays (#2001); asked each time, as the week goes on. */
    showGameCredits:function(line) {
        var that = this;
        SiteCredits.ask(function (amounts) {
            var text = SiteCredits.gameLine(amounts);
            line.text(text).toggle(text !== "" && that.playMode !== "ai");
        });
    },

    showLeaguePanel:function() {
        if (this.gameOptionsPanel) this.gameOptionsPanel.activate(false);
        this.playMode = "league";
        this.playSelectionPanel.hide();
        this.playFormPanel.hide();
        if (this.playBotPanel != null) {
            this.playBotPanel.hide();
        }
        if (this.playTournamentPanel != null) {
            this.playTournamentPanel.hide();
        }
        if (this.playTournamentSelectionPanel != null) {
            this.playTournamentSelectionPanel.hide();
        }
        this.hideSabaccPanels();
        this.parkPlayFormFields();
        this.playOverlay.addClass("play-flow-league");
        this.setPlayFlowTitle("League");
        if (this.playLeagueNextSteps != null) {
            this.playLeagueNextSteps.hide().empty();
        }
        if (this.leagueResultDiv != null) {
            this.leagueResultDiv.removeClass("result-error result-success").text("Ready.");
        }
        this.showGameCredits(this.leagueCreditsLine);
        this.refreshLeagueDropdownAndList();
        this.playLeaguePanel.show();
    },

    syncLeagueDecksFromCreateSelect:function() {
        if (this.leagueDecksSelect == null || this.decksSelect == null) {
            return;
        }
        var prevPlayer = this.leagueDecksSelect.val();
        var showLibrary = this._leagueLibraryDeckVisible;
        var prevLib = (showLibrary && this.leagueLibraryDecksSelect != null) ? this.leagueLibraryDecksSelect.val() : null;
        var playerSelect = this.leagueDecksSelect;
        var libSelect = this.leagueLibraryDecksSelect;
        playerSelect.empty();
        if (libSelect != null) {
            libSelect.empty();
            libSelect.append($("<option></option>").attr("value", "").text("Select a Library Deck"));
        }
        var playerCount = 0;
        this.decksSelect.find("option").each(function () {
            var src = $(this);
            var sample = src.attr("data-sample-deck");
            var isSample = (sample === "true" || sample === true);
            var opt = $("<option></option>");
            opt.attr("value", src.attr("value"));
            if (sample != null) {
                opt.attr("data-sample-deck", sample);
            }
            var side = src.attr("data-side");
            if (side != null) {
                opt.attr("data-side", side);
            }
            var label = src.text();
            if (isSample && libSelect != null && showLibrary) {
                // strip "Sample: " prefix for library dropdown (LOTR uses Deck.formatDeck)
                if (label.indexOf("Sample: ") === 0) {
                    label = label.substring(8);
                }
                opt.text(label);
                libSelect.append(opt);
            } else if (!isSample) {
                opt.text(label);
                playerSelect.append(opt);
                playerCount++;
            }
        });
        if (playerCount == 0) {
            playerSelect.append($("<option></option>").attr("value", "").text(this.noDecksText(this.playDeckList, null)));
        } else {
            // placeholder like LOTR SelectDeck
            playerSelect.prepend($("<option></option>").attr("value", "").text("Choose one of your decks"));
        }
        if (prevPlayer != null && prevPlayer !== "") {
            var foundP = false;
            playerSelect.find("option").each(function () {
                if ($(this).attr("value") === prevPlayer) {
                    foundP = true;
                }
            });
            if (foundP) {
                playerSelect.val(prevPlayer);
            } else if (playerCount > 0) {
                playerSelect.val(playerSelect.find("option").eq(1).attr("value"));
            }
        } else if (playerCount > 0) {
            playerSelect.val(playerSelect.find("option").eq(1).attr("value"));
        }
        if (showLibrary && libSelect != null && prevLib != null && prevLib !== "") {
            var foundL = false;
            libSelect.find("option").each(function () {
                if ($(this).attr("value") === prevLib) {
                    foundL = true;
                }
            });
            if (foundL) {
                libSelect.val(prevLib);
                playerSelect.val("");
            }
        }
        this.refreshExclusiveDeckPairHighlight(playerSelect, libSelect);
    },

    leagueUsesIssuedCards:function (xml) {
        var root = xml && xml.documentElement;
        if (root == null || root.tagName != "league") {
            return true;
        }
        if (root.getAttribute("isSoloDraft") == "true") {
            return true;
        }
        var series = root.getElementsByTagName("serie");
        for (var si = 0; si < series.length; si++) {
            if (series[si].getAttribute("limited") == "true") {
                return true;
            }
        }
        return false;
    },

    setLeagueLibraryDeckVisible:function (visible) {
        this._leagueLibraryDeckVisible = !!visible;
        if (this.leagueLibraryRow != null) {
            if (visible) {
                this.leagueLibraryRow.show();
            } else {
                this.leagueLibraryRow.hide();
                if (this.leagueLibraryDecksSelect != null) {
                    this.leagueLibraryDecksSelect.val("");
                }
                if (this.leagueLibraryHelp != null) {
                    this.leagueLibraryHelp.hide();
                }
            }
        }
        this.refreshExclusiveDeckPairHighlight(this.leagueDecksSelect, this.leagueLibraryDecksSelect);
    },

    refreshLeagueDropdownAndList:function() {
        var that = this;
        if (this.comm == null) {
            return;
        }
        this.comm.getLeagues(function (xml) {
            that.applyLeagueCache(xml);
            that.populateLeagueDropdown(null);
            that.ensurePlayLeagueListUI();
            // Re-entry: restore next-steps for selected enrolled league (cleared on panel open)
            that.restoreLeagueNextSteps();
            that.refreshLeagueDecksForSelectedLeague();
        }, {
            "0": function () {
                that.populateLeagueDropdown(null);
                that.ensurePlayLeagueListUI();
                that.restoreLeagueNextSteps();
                that.refreshLeagueDecksForSelectedLeague();
            }
        });
    },

    applyLeagueCache:function(xml) {
        this.leagueCache = [];
        if (xml == null) {
            return;
        }
        var root = xml.documentElement;
        if (root == null || root.tagName != "leagues") {
            return;
        }
        var leagues = root.getElementsByTagName("league");
        var types = {};
        for (var i = 0; i < leagues.length; i++) {
            var type = leagues[i].getAttribute("type");
            var name = leagues[i].getAttribute("name");
            var member = leagues[i].getAttribute("member") == "true";
            var start = leagues[i].getAttribute("start");
            var end = leagues[i].getAttribute("end");
            if (type != null && type.length > 0) {
                this.leagueCache.push({type: type, name: name, member: member, start: start, end: end});
                types[type] = true;
            }
        }
        // Keep casual/ai format tags in sync
        if (this.supportedFormatsSelect != null) {
            this.supportedFormatsSelect.find("option").each(function () {
                var val = $(this).attr("value");
                if (types[val]) {
                    $(this).attr("data-league", "1");
                }
            });
            this.leagueTypesLoaded = true;
        }
    },

    // Mirror LOTR FormatManager.registerLeagueDropdownUpdate: only enrolled leagues
    populateLeagueDropdown:function(preferType) {
        if (this.leagueFormatSelect == null) {
            return;
        }
        var current = preferType != null ? preferType : this.leagueFormatSelect.val();
        this.leagueFormatSelect.empty();
        var count = 0;
        var cache = this.leagueCache || [];
        for (var i = 0; i < cache.length; i++) {
            var league = cache[i];
            if (!league.member) {
                continue;
            }
            var opt = $("<option></option>");
            opt.attr("value", league.type);
            opt.text(league.name != null ? league.name : league.type);
            this.leagueFormatSelect.append(opt);
            count++;
        }
        if (count == 0) {
            var empty = $("<option></option>");
            empty.attr("disabled", "disabled");
            empty.attr("value", "");
            empty.text("You have not joined a league yet; join one below");
            this.leagueFormatSelect.append(empty);
            this.leagueFormatSelect.val("");
        } else if (current != null && current !== "") {
            var found = false;
            this.leagueFormatSelect.find("option").each(function () {
                if ($(this).attr("value") === current) {
                    found = true;
                }
            });
            if (found) {
                this.leagueFormatSelect.val(current);
            }
        }
    },

    ensurePlayLeagueListUI:function() {
        var that = this;
        if (this.playLeagueList == null) {
            return;
        }
        if (this.playLeagueUI == null) {
            this.playLeagueUI = new LeagueResultsUI(GEMP_SERVER,
                function (leagueCode) { that.leagueJoined(leagueCode); },
                {
                    list: this.playLeagueList,
                    autoLoad: true,
                    idPrefix: "playLeague",
                    onJoinError: function (leagueCode, message) {
                        that.showLeagueNextStepsMessage("Could not join the league: " + message, true);
                    }
                });
        } else {
            this.playLeagueUI.loadResults();
        }
    },

    leagueJoined:function(leagueCode) {
        var that = this;
        // Refresh membership + select the new league; rebuild ALL enrolled next-steps
        this.comm.getLeagues(function (xml) {
            that.applyLeagueCache(xml);
            that.populateLeagueDropdown(leagueCode);
            that.renderAllLeagueNextSteps(leagueCode);
            that.refreshLeagueDecksForSelectedLeague();
        }, {
            "0": function () {
                that.populateLeagueDropdown(leagueCode);
                that.renderAllLeagueNextSteps(leagueCode);
                that.refreshLeagueDecksForSelectedLeague();
            }
        });
    },

    // Rebuild next-steps for EVERY enrolled league (panel re-entry / dropdown change)
    restoreLeagueNextSteps:function() {
        this.renderAllLeagueNextSteps(null);
    },

    showLeagueNextStepsMessage:function(text, isError) {
        if (this.playLeagueNextSteps == null) {
            return;
        }
        this._leagueNextStepsGen = (this._leagueNextStepsGen || 0) + 1;
        this.playLeagueNextSteps.empty();
        if (isError) {
            this.playLeagueNextSteps.addClass("play-error");
        } else {
            this.playLeagueNextSteps.removeClass("play-error");
        }
        this.playLeagueNextSteps.append($("<div></div>").text(text));
        this.playLeagueNextSteps.show();
    },

    // Multi-league: one stacked box per enrolled (member:true) league at top of Join Leagues.
    // freshJoinCode: that league gets "You joined NAME. Next:"; others "Next for NAME:".
    renderAllLeagueNextSteps:function(freshJoinCode) {
        if (this.playLeagueNextSteps == null) {
            return;
        }
        this._leagueNextStepsGen = (this._leagueNextStepsGen || 0) + 1;
        var gen = this._leagueNextStepsGen;
        this.playLeagueNextSteps.removeClass("play-error");
        this.playLeagueNextSteps.empty();
        var cache = this.leagueCache || [];
        var members = [];
        for (var i = 0; i < cache.length; i++) {
            if (cache[i].member && cache[i].type) {
                members.push(cache[i].type);
            }
        }
        if (members.length === 0) {
            this.playLeagueNextSteps.hide();
            return;
        }
        for (var j = 0; j < members.length; j++) {
            var code = members[j];
            var fresh = (freshJoinCode != null && freshJoinCode !== "" && code === freshJoinCode);
            this.appendLeagueNextStepsBlock(this.playLeagueNextSteps, code, fresh, gen);
        }
        this.playLeagueNextSteps.show();
    },

    // One per-league next-steps block (Create table always; draft / deck builder when applicable)
    appendLeagueNextStepsBlock:function(container, leagueCode, freshJoin, gen) {
        var that = this;
        if (leagueCode == null || leagueCode === "") {
            return;
        }
        var name = leagueCode;
        var cache = this.leagueCache || [];
        for (var i = 0; i < cache.length; i++) {
            if (cache[i].type === leagueCode && cache[i].name) {
                name = cache[i].name;
                break;
            }
        }
        var header = freshJoin ? ("You joined " + name + ". Next:") : ("Next for " + name + ":");
        var block = $("<div class='play-next-steps-league'></div>");
        if (freshJoin) {
            block.addClass("play-next-steps-fresh");
        }
        block.append($("<div class='play-next-steps-header'></div>").text(header));
        var buttons = $("<div class='play-next-buttons'></div>");
        // Capture code for this block (Create table targets THIS league)
        (function (codeForBlock) {
            buttons.append($("<button type='button'></button>").text("Create a table in this league").button().click(function () {
                that.populateLeagueDropdown(codeForBlock);
                that.leagueFormatSelect.focus();
                var form = $("#league-table-options")[0];
                if (form && form.scrollIntoView) {
                    form.scrollIntoView(true);
                }
            }));
        })(leagueCode);
        block.append(buttons);
        container.append(block);

        // Draft / limited next-steps (SWCCG soloDraft.html + deckBuild.html); gen guards stale async
        this.comm.getLeague(leagueCode, function (xml) {
            if (gen != null && that._leagueNextStepsGen !== gen) {
                return;
            }
            var root = xml && xml.documentElement;
            if (root == null || root.tagName != "league") {
                return;
            }
            if (root.getAttribute("draftable") == "true") {
                (function (codeForDraft) {
                    buttons.append($("<button type='button'></button>").text("Go to draft").button().click(function () {
                        var win = window.open("soloDraft.html?leagueType=" + encodeURIComponent(codeForDraft), "_blank");
                        if (win) {
                            win.focus();
                        }
                    }));
                })(leagueCode);
            }
            var limited = false;
            var collectionCode = null;
            var series = root.getElementsByTagName("serie");
            for (var si = 0; si < series.length; si++) {
                if (series[si].getAttribute("limited") == "true") {
                    limited = true;
                    if (collectionCode == null) {
                        var ct = series[si].getAttribute("collectionType");
                        if (ct) {
                            collectionCode = ct;
                        }
                    }
                }
            }
            if (limited) {
                var deckHref = "deckBuild.html?product=" + encodeURIComponent("all");
                if (collectionCode) {
                    deckHref = "deckBuild.html?collection=" + encodeURIComponent(collectionCode)
                        + "&product=" + encodeURIComponent("all");
                }
                buttons.append($("<a href='" + deckHref + "' target='_blank' rel='noopener'></a>")
                    .text("Open the deck builder").button());
                block.append($("<div class='page-hint play-subtitle'></div>").text(
                    "This league issues its own cards: in the deck builder, choose the league's collection to open your packs and build a deck from them. League tables only accept such decks."));
            }
        }, {});
    },

    // Compat: single-league callers → multi render (freshJoin highlights that code)
    showLeagueNextSteps:function(leagueCode, freshJoin) {
        if (freshJoin !== false && leagueCode != null && leagueCode !== "") {
            this.renderAllLeagueNextSteps(leagueCode);
        } else {
            this.renderAllLeagueNextSteps(null);
        }
    },

    submitLeagueTable:function() {
        var that = this;
        var format = this.leagueFormatSelect != null ? this.leagueFormatSelect.val() : null;
        if (format == null || format === "") {
            this.showLeagueCreateResult("You must select a league. If you are not enrolled in one, join one below.", true);
            return;
        }
        var deck = null;
        var sampleDeck = "false";
        var libVal = (this._leagueLibraryDeckVisible && this.leagueLibraryDecksSelect != null)
            ? this.leagueLibraryDecksSelect.val() : null;
        if (libVal != null && libVal !== "") {
            deck = libVal;
            sampleDeck = "true";
        } else if (this.leagueDecksSelect != null) {
            deck = this.leagueDecksSelect.val();
            if (deck != null && deck !== "" && this.leagueDecksSelect[0].selectedIndex >= 0) {
                var attr = this.leagueDecksSelect[0][this.leagueDecksSelect[0].selectedIndex].getAttribute("data-sample-deck");
                sampleDeck = attr != null ? attr : "false";
            }
        }
        if (deck == null || deck === "") {
            this.showLeagueCreateResult("You must select a deck. Remember that if this is a sealed or draft league, you may only use cards issued by this league.", true);
            return;
        }
        $(this.leagueCreateButton).button("disable");
        // League tables: human, not private (server rejects otherwise)
        this.comm.createTable(format, deck, sampleDeck, "", false, false, null, null, null, null, false, null,
            function (xml) {
                $(that.leagueCreateButton).button("enable");
                if (xml != null) {
                    var root = xml.documentElement;
                    if (root.tagName == "error") {
                        that.showLeagueCreateResult(root.getAttribute("message") || "Could not create league table.", true);
                        return;
                    }
                    if (root.tagName == "response") {
                        that.showLeagueCreateResult(root.getAttribute("message") || "Table created.", false);
                        that.closePlayOverlay();
                        return;
                    }
                }
                that.closePlayOverlay();
            }, {
                "409": function (xhr, status, error) {
                    // Collection / HallException usually arrives as XML <error> on success; bare 409 has empty body.
                    var msg = that.extractCreateTableErrorMessage(xhr,
                        "Could not create league table (conflict). If this is a sealed/draft league, use only cards from that league collection.");
                    that.showLeagueCreateResult(msg, true);
                    $(that.leagueCreateButton).button("enable");
                },
                "400": function (xhr) {
                    var msg = that.extractCreateTableErrorMessage(xhr,
                        "Could not create league table (bad request). Check your deck and league selection.");
                    that.showLeagueCreateResult(msg, true);
                    $(that.leagueCreateButton).button("enable");
                },
                "0": function () {
                    that.showLeagueCreateResult("Network error creating table.", true);
                    $(that.leagueCreateButton).button("enable");
                }
            });
    },

    // Prefer server body / XML error message; fall back to a sealed-aware default when body is empty.
    extractCreateTableErrorMessage:function(xhr, fallback) {
        if (xhr == null) {
            return fallback;
        }
        var text = xhr.responseText;
        if (text != null && text !== "") {
            // Try XML <error message="..."> (dataType xml may still leave responseText)
            try {
                var xml = xhr.responseXML;
                if (xml != null && xml.documentElement != null && xml.documentElement.tagName == "error") {
                    var m = xml.documentElement.getAttribute("message");
                    if (m != null && m !== "") {
                        return m;
                    }
                }
            } catch (e) { /* ignore parse */ }
            // Strip trivial HTML/XML wrappers if present
            var stripped = String(text).replace(/^\s+|\s+$/g, "");
            if (stripped.indexOf("<") === 0) {
                var match = /message\s*=\s*["']([^"']+)["']/.exec(stripped);
                if (match && match[1]) {
                    return match[1];
                }
            }
            return stripped;
        }
        return fallback;
    },

    showLeagueCreateResult:function(text, isError) {
        if (this.leagueResultDiv == null) {
            return;
        }
        this.leagueResultDiv.text(text != null ? text : "Ready.");
        this.leagueResultDiv.removeClass("warningMessage result-error result-success");
        if (isError) {
            this.leagueResultDiv.addClass("result-error warningMessage");
        } else if (text != null && text !== "Ready.") {
            this.leagueResultDiv.addClass("result-success");
        }
        this.leagueResultDiv.show();
    },


    countLeagueFormatOptions:function() {
        var n = 0;
        this.supportedFormatsSelect.find("option").each(function () {
            if ($(this).attr("data-league") === "1" && !$(this).prop("disabled")) {
                n++;
            }
        });
        return n;
    },

    filterFormatsForPlayMode:function(mode) {
        var that = this;
        var firstEnabled = null;
        this.supportedFormatsSelect.find("option").each(function () {
            var opt = $(this);
            var isLeague = opt.attr("data-league") === "1" || opt.attr("data-league-format") === "true";
            var enable;
            if (mode === "league") {
                enable = isLeague;
            } else {
                // Casual + AI: hall formats only (hide league types)
                enable = !isLeague;
            }
            // disable non-matching options
            opt.prop("disabled", !enable);
            if (enable && firstEnabled == null) {
                firstEnabled = opt.attr("value");
            }
        });
        var preferred = "anything_goes";
        var preferredEnabled = false;
        this.supportedFormatsSelect.find("option").each(function () {
            var opt = $(this);
            if (!opt.prop("disabled") && opt.attr("value") === preferred)
                preferredEnabled = true;
        });
        if (mode !== "league" && preferredEnabled) {
            this.supportedFormatsSelect.val(preferred);
        } else if (firstEnabled != null) {
            this.supportedFormatsSelect.val(firstEnabled);
        }
    },

    tagLeagueFormats:function() {
        var that = this;
        if (this.leagueTypesLoaded || this.comm == null) {
            return;
        }
        this.comm.getLeagues(function (xml) {
            if (xml == null) {
                return;
            }
            var root = xml.documentElement;
            if (root == null || root.tagName != "leagues") {
                return;
            }
            var leagues = root.getElementsByTagName("league");
            var types = {};
            for (var i = 0; i < leagues.length; i++) {
                var type = leagues[i].getAttribute("type");
                if (type != null && type.length > 0) {
                    types[type] = true;
                }
            }
            that.supportedFormatsSelect.find("option").each(function () {
                var val = $(this).attr("value");
                if (types[val]) {
                    $(this).attr("data-league", "1");
                }
            });
            that.leagueTypesLoaded = true;
            // If league panel is open, refresh enrolled dropdown
            if (that.playMode === "league") {
                that.refreshLeagueDropdownAndList();
            }
        }, {});
    },

    submitCreateTable:function() {
        var that = this;
        // #116: the table is created with the format's own code plus its game options
        if (that.playFormatCode(function (message) { that.showPlayFormResult(message, true); }) == null)
            return;
        var format = that.supportedFormatsSelect.val();
        var playerDeck = that.selectedDeckFromPair(that.playerDeckSelect, that.libraryDeckSelect);
        if (playerDeck == null || playerDeck.name == null || playerDeck.name === "") {
            that.showPlayFormResult("You must select a deck.", true);
            return;
        }
        var deck = playerDeck.name;
        var sampleDeck = playerDeck.sample;
        var tableDesc = that.tableDescInput.val();
        // only a casual table can be for some players; leagues have their own rules, and a bot's table is open to all
        var access = that.playMode === "casual" ? that.tableAccess.values() : TableAccess.OPEN;
        if (access.error) {
            that.showPlayFormResult(access.error, true);
            return;
        }
        var playVsAi = that.playMode === "ai";
        if (playVsAi) {
            that.opponentSelect.val("ai");
        }
        var aiSkill = that.aiSkillSelect.val();
        var aiDeckName = null;
        var aiDeckSample = null;
        if (playVsAi) {
            var botDeck = that.selectedDeckFromPair(that.botPlayerDeckSelect, that.botLibraryDeckSelect);
            if (botDeck == null || botDeck.name == null || botDeck.name === "") {
                that.showPlayFormResult("You must select a bot deck.", true);
                return;
            }
            aiDeckName = botDeck.name;
            aiDeckSample = botDeck.sample;
        }
        var timer = null;
        var startingCredits = null;
        var gameOptions = (that.playMode === "league" || that.gameOptionsForm == null) ? {} : that.gameOptionsForm.values();
        var keepOpen = that.keepOpenCheckbox != null && that.keepOpenCheckbox.find("input").is(":checked");
        that.clearPlayFormResult();
        $(that.createTableButton).button("disable");
        var gameWin = null;
        var moreThanTwo = that.isMoreThanTwo();
        if (playVsAi && !moreThanTwo)
            gameWin = window.open("about:blank", "_blank");
        that.pendingBotWin = gameWin;

        var enableCreate = function() {
            setTimeout(function() {
                $(that.createTableButton).button("enable");
            }, 2000);
        };
        var finishOk = function(started) {
            if (keepOpen)
                that.showPlayFormResult(started || (playVsAi && !moreThanTwo) ? "Bot game started." : "Table created.", false);
            else
                that.closePlayOverlay();
            enableCreate();
        };
        var finishErr = function(message) {
            that.closePendingBotWin();
            if (message) {
                that.chat.appendMessage(message, "warningMessage");
                that.showPlayFormResult(message, true);
            }
            enableCreate();
        };
        var onCreateError = function(xhr) {
            finishErr(that.extractCreateTableErrorMessage(xhr, "Could not create table."));
        };

        that.comm.createTable(format, deck, sampleDeck, tableDesc, access.isPrivate, playVsAi, aiSkill, aiDeckName, aiDeckSample, timer, access.isInviteOnly, startingCredits, function (xml) {
            var started = false;
            if (xml != null && xml.documentElement != null) {
                var root = xml.documentElement;
                if (root.tagName == "error") {
                    finishErr(root.getAttribute("message"));
                    return;
                }
                if (root.tagName == "response") {
                    var gameId = root.getAttribute("gameId");
                    var message = root.getAttribute("message");
                    if (gameId)
                        started = that.openStartedGame(gameId, gameWin);
                    var tableId = root.getAttribute("tableId");
                    if (tableId) {
                        if (!keepOpen && that.seatsPanel != null)
                            that.seatsPanel.openNew(tableId);
                    }
                    if (message) {
                        that.chat.appendMessage(message, "warningMessage");
                        that.showDialog("Info", message, 320);
                    }
                    finishOk(started);
                    return;
                }
            }
            finishOk(false);
        }, {
            "0": onCreateError,
            "400": onCreateError,
            "401": onCreateError,
            "403": onCreateError,
            "409": onCreateError,
            "500": onCreateError,
            "502": onCreateError,
            "503": onCreateError
        }, gameOptions, access);
    },

    closePendingBotWin:function() {
        var win = this.pendingBotWin;
        this.pendingBotWin = null;
        if (win && !win.closed)
            win.close();
    },

    /** A sabacc table's game: opened on the sabacc page, never the game page first (ticket 89). */
    markSabaccGame:function(gameId) {
        if (gameId == null || gameId === "")
            return;
        if (this.sabaccGameIds == null)
            this.sabaccGameIds = {};
        this.sabaccGameIds[gameId] = true;
    },

    /** A Podrace's game: opened on the race page. */
    markPodraceGame:function(gameId) {
        if (gameId == null || gameId === "")
            return;
        if (this.podraceGameIds == null)
            this.podraceGameIds = {};
        this.podraceGameIds[gameId] = true;
    },

    /** A Lightsaber Combat Dueling match's game: opened on its own page. */
    markLightsaberGame:function(gameId) {
        if (gameId == null || gameId === "")
            return;
        if (this.lightsaberGameIds == null)
            this.lightsaberGameIds = {};
        this.lightsaberGameIds[gameId] = true;
    },

    /** A Senate debate's game: opened on its own page. */
    markSenateGame:function(gameId) {
        if (gameId == null || gameId === "")
            return;
        if (this.senateGameIds == null)
            this.senateGameIds = {};
        this.senateGameIds[gameId] = true;
    },

    /** A Senate battle's game: opened on its own page. */
    markSenateBattleGame:function(gameId) {
        if (gameId == null || gameId === "")
            return;
        if (this.senateBattleGameIds == null)
            this.senateBattleGameIds = {};
        this.senateBattleGameIds[gameId] = true;
    },

    /** An Asteroid Dogfight's game: opened on its own page. */
    markAsteroidGame:function(gameId) {
        if (gameId == null || gameId === "")
            return;
        if (this.asteroidGameIds == null)
            this.asteroidGameIds = {};
        this.asteroidGameIds[gameId] = true;
    },

    markOddsGame:function(gameId) {
        if (gameId == null || gameId === "")
            return;
        if (this.oddsGameIds == null)
            this.oddsGameIds = {};
        this.oddsGameIds[gameId] = true;
    },

    /** The page a game opens on: "sabacc.html" for a sabacc table, "podrace.html" for a Podrace, "lightsaber.html" for a lightsaber match, "senate-battle.html" for a Senate battle, "senate.html" for a debate of its first version, else "game.html". */
    gamePage:function(gameId) {
        if (this.podraceGameIds != null && this.podraceGameIds[gameId])
            return "podrace.html";
        if (this.lightsaberGameIds != null && this.lightsaberGameIds[gameId])
            return "lightsaber.html";
        if (this.asteroidGameIds != null && this.asteroidGameIds[gameId])
            return "asteroids.html";
        if (this.oddsGameIds != null && this.oddsGameIds[gameId])
            return "odds.html";
        if (this.senateBattleGameIds != null && this.senateBattleGameIds[gameId])
            return "senate-battle.html";
        if (this.senateGameIds != null && this.senateGameIds[gameId])
            return "senate.html";
        if (this.sabaccGameIds != null && this.sabaccGameIds[gameId])
            return "sabacc.html";
        // The table being opened from the Sabacc panel (its newGame can come before the panel's answer)
        if (this.sabaccOpening)
            return "sabacc.html";
        if (this.podracePanel != null && this.podracePanel.starting)
            return "podrace.html";
        if (this.lightsaberPanel != null && this.lightsaberPanel.starting)
            return "lightsaber.html";
        if (this.asteroidPanel != null && this.asteroidPanel.starting)
            return "asteroids.html";
        if (this.senatePanel != null && this.senatePanel.starting)
            return "senate-battle.html";
        return "game.html";
    },

    REMATCH_FRESH: 15000,

    /**
     * After a game the page of that game goes to its rematch by itself (feedback.js). While one is asked for there, the hall
     * waits a moment for that page, and opens the game only when the page did not take it: two pages of one game shut each other out.
     */
    openUnlessRematch:function(gameId) {
        var that = this, until = Date.now() + 6000;
        var look = function () {
            var note = null;
            try {
                note = JSON.parse(localStorage.getItem("gemp.rematch"));
            } catch (e) {
            }
            if (note != null && note.gameId === gameId)
                return;
            if (note == null || note.gameId != null || Date.now() - note.at > that.REMATCH_FRESH || Date.now() > until)
                that.openStartedGame(gameId, null);
            else
                setTimeout(look, 500);
        };
        look();
    },

    /**
     * The server names a player's running games to every new Hall page. One that has its tab already is left alone; one that
     * a panel of this page is starting right now goes to the window which that panel holds ready.
     */
    openUnlessShown:function(gameId) {
        var that = this;
        if (this.pendingBotWin && !this.pendingBotWin.closed) {
            this.openStartedGame(gameId, null);
            return;
        }
        GameTab.openUnlessShown(gameId, getUrlParam("participantId"), function () {
            that.openUnlessRematch(gameId);
        });
    },

    campaignUrl:function(page) {
        var participantId = getUrlParam("participantId");
        return page + (participantId != null ? "?participantId=" + encodeURIComponent(participantId) : "");
    },

    /** A campaign has one tab: the one this Hall opened comes forward as it is, with the game that is running in it. */
    openCampaign:function(page) {
        var url = this.campaignUrl(page);
        // by name, so that it is found again after the Hall is refreshed; one tab a seat for an admin who plays both
        var name = "gemp-" + url.replace(/[^a-zA-Z0-9]+/g, "-");
        var win = window.open("", name);
        if (!win) {
            this.openOrOffer("campaign:" + url, url, "Your campaign", "Your browser blocked the new window.", "Open the campaign");
            return;
        }
        var there = false;
        try {
            there = win.location.pathname.split("/").pop() === page;
        } catch (e) {
        }
        if (!there)
            win.location.href = url;
        win.focus();
    },

    openStartedGame:function(gameId, existingWin) {
        if (gameId == null || gameId === "") {
            if (existingWin && !existingWin.closed)
                existingWin.close();
            return false;
        }
        if (this.openedGameIds == null)
            this.openedGameIds = {};
        if (this.openedGameIds[gameId]) {
            if (existingWin && !existingWin.closed && existingWin !== this.openedGameIds[gameId])
                existingWin.close();
            return true;
        }
        var win = existingWin;
        if ((!win || win.closed) && this.pendingBotWin && !this.pendingBotWin.closed)
            win = this.pendingBotWin;
        this.pendingBotWin = null;
        this.openedGameIds[gameId] = win || true;
        var participantId = getUrlParam("participantId");
        var url = GEMP_UI_ROOT + this.gamePage(gameId) + "?gameId=" + encodeURIComponent(gameId);
        if (participantId != null)
            url += "&participantId=" + encodeURIComponent(participantId);
        if (win && !win.closed) {
            GameTab.opening(gameId, participantId);
            win.location.href = url;
            win.focus();
            return true;
        }
        var opened = this.openOrOffer("game:" + gameId, url, "Your game is ready",
            "Your game has started, but your browser blocked the new window.", "Open game");
        if (opened)
            GameTab.opening(gameId, participantId);
        return opened;
    },

    openOrOffer:function(key, url, title, text, label) {
        var win = null;
        try {
            win = window.open(url, "_blank");
        } catch (e) {
            win = null;
        }
        if (win != null && !win.closed) {
            try {
                win.focus();
            } catch (e) {
            }
            return true;
        }
        this.showReadyModal(key, url, title, text, label);
        return false;
    },

    showReadyModal:function(key, url, title, text, label) {
        if (this.readyModals[key] != null)
            return;
        var that = this;
        var content = $("<div class='hall-ready-modal'></div>");
        content.append($("<p></p>").text(text));
        var link = $("<a class='hall-ready-open' target='_blank'></a>").attr("href", url).text(label);
        content.append($("<p class='hall-ready-actions'></p>").append(link));
        this.readyModals[key] = content;
        content.dialog({
            title: title,
            modal: true,
            resizable: false,
            closeOnEscape: false,
            width: 360,
            closeText: "",
            dialogClass: "hall-ready-dialog",
            open: function () {
                $(this).closest(".ui-dialog").find(".ui-dialog-titlebar-close").hide();
            },
            close: function () {
                if (that.readyModals[key] === content)
                    delete that.readyModals[key];
                content.dialog("destroy").remove();
            }
        });
        link.button().click(function () {
            content.dialog("close");
        });
    },

    closeReadyModal:function(key) {
        var content = this.readyModals[key];
        if (content != null)
            content.dialog("close");
    },

    // The hall sizes itself: hall.html lays the shell out with flexbox, and the chat's height is the one the player
    // dragged it to (HallChatResizer).  Both methods are kept because pages loaded into the hall's tabs call them.
    refreshLayout:function() {
    },

    hallResized:function (width, height) {
    },

    getHall: function() {
        var that = this;

        this.comm.getHall(
            function(xml) {
                BigGames.meetNewcomer(that.comm.url, function () { that.showFirstGame(); });
                that.processHall(xml);
            }, this.hallErrorMap());
    },

    updateHall:function () {
        var that = this;

        this.comm.updateHall(
            function (xml) {
                that.processHall(xml);
            }, this.hallChannelId, this.hallErrorMap());
    },

    hallErrorMap:function() {
        var that = this;
        return {
            "0": function() {
                if (that.connection)
                    that.connection.set("disconnected", {message: "Unable to connect to server.", action: "reload"});
                that.showErrorDialog("Server connection error", "Unable to connect to server. Either server is down or there is a problem with your internet connection.", true, false);
            },
            "401":function() {
                if (that.connection)
                    that.connection.set("disconnected", {message: "You are not logged in.", action: "login"});
                that.showErrorDialog("Sign in to play", "The Game Hall is for players with an account, and an account is free. Sign in or make one, and you come back here.", false, true, true);
            },
            "410":function() {
                // The server has not heard from this page for a minute (a computer that slept, a tab the browser put to
                // rest). A tab nobody looks at says nothing, and is there again when it is looked at
                if (document.hidden) {
                    $(document).one("visibilitychange", function () { window.location.reload(); });
                    return;
                }
                if (that.connection)
                    that.connection.set("disconnected", {message: "Removed from Game Hall due to inactivity.", action: "reload"});
                that.showErrorDialog("Inactivity error", "You were inactive for too long and have been removed from the Game Hall. If you wish to re-enter, click \"Refresh page\".", true, false);
            }
        };
    },

    showErrorDialog:function(title, text, reloadButton, mainPageButton, signInButton) {
        var buttons = {};
        if (signInButton) {
            buttons["Sign in"] =
                function () {
                    location.href = "index.html?return=" + encodeURIComponent(window.location.pathname + window.location.search);
                };
        }
        if (reloadButton) {
            buttons["Refresh page"] =
                function () {
                    location.reload(true);
                };
        }
        if (mainPageButton) {
            buttons["Go to main page"] =
                function() {
                    location.href = GEMP_UI_ROOT;
                };
        }

        var dialog = $("<div></div>").dialog({
            title: title,
            resizable: false,
            height: "auto",
            modal: true,
            buttons: buttons
        }).text(text);
    },
    
    showDialog:function(title, text, height) {
        if(height == null)
            height = 200
        var dialog = $("<div></div>").dialog({
            title: title,
            resizable: true,
            height: height,
            modal: true,
            closeOnEscape: true,
            buttons: [
                {
                    text: "OK",
                    click: function() {
                        $( this ).dialog( "close" );
                    }
                }
            ],
            closeText: ''
        }).html(text);  
    },

    // Fetches player + library decks into decksSelect (GET /deck/list + library).
    // Optional format/collection query params filter on the server (cached valid_formats).
    // skipLibrary: sealed / draft / cube league tables do not offer sample decks.
    updateDecks:function (format, collection, skipLibrary) {
        var that = this;
        var form = this.playMode === "tournament" ? this.tournamentOptionsForm : this.playMode === "league" ? null : this.gameOptionsForm;
        var setupContext = form && !form.locked ? {gameOptions: form.values()} : null;
        // #120: at a format's own deck size, also offer decks legal at another size it allows (labelled with it)
        var anySize = format && String(format).indexOf("@") < 0 && collection === "default" && this.playMode !== "league";
        var gen = (this.deckLoadGen || 0) + 1;
        this.deckLoadGen = gen;
        var list = this.playDeckList;
        // options that are out of range have no deck list: the decks shown stay, and are asked for again when it is corrected
        var wrong = form && !form.locked ? form.validate() : null;
        if (wrong != null) {
            if (list != null)
                list.set({state: "options", message: wrong, complete: false});
            return;
        }
        this.playDeckRequest = {format: format, formatName: this.playMode === "league" ? this.leagueFormatSelect.find(":selected").text()
            : (this.playMode === "tournament" ? this.tournamentFormatSelect : this.supportedFormatsSelect).find(":selected").text(), collection: collection};
        if (list != null) {
            list.clear();
            list.set({state: "loading"});
        }
        this.deckOptions = [];
        this.decksSelect.html("");
        this.aiDeckSelect.html("");
        var filled = function (library) {
            if (list != null)
                list.set({library: library});
            that.updateAiDecksForSelection();
            that.useLastDecks(list, that.playPickers);
        };
        this.comm.getDecks(function (xml) {
            if (gen !== that.deckLoadGen)
                return;
            if (list != null)
                list.take(xml);
            that.processDecks(xml);
            if (skipLibrary) {
                if (that.playLeaguePanel != null && that.playLeaguePanel.is(":visible")) {
                    that.syncLeagueDecksFromCreateSelect();
                }
                that.fillSplitDeckSelects();
                filled("off");
                return;
            }
            that.comm.getLibraryDecks(function (xml2) {
                if (gen !== that.deckLoadGen)
                    return;
                that.processLibraryDecks(xml2);
                filled("ready");
            }, list == null ? null : DeckHelp.failures(function () {
                if (gen !== that.deckLoadGen)
                    return;
                that.syncLeagueDecksIfOpen();
                filled("failed");
            }), format, collection, anySize, setupContext);
        }, list == null ? null : DeckHelp.failures(function (message, final) {
            if (gen === that.deckLoadGen)
                that.playDecksFailed(message, final);
        }), format, collection, anySize, setupContext, list != null);
    },

    /** The lists can't be had: none of the decks from before is left to choose, but each field's own is kept for the next try. */
    playDecksFailed:function (message, final) {
        this.deckLoadGen = (this.deckLoadGen || 0) + 1;
        this.deckOptions = [];
        this.decksSelect.html("");
        var fields = [];
        $.each(this.playPickers, function (i, picker) { fields.push($(picker.mine), $(picker.library)); });
        $.each(fields, function (i, select) {
            if (select.val())
                select.data("keptDeck", select.val());
        });
        this.fillSplitDeckSelects();
        this.syncLeagueDecksIfOpen();
        this.playDeckList.clear();
        this.playDeckList.set({state: "failed", message: message, final: !!final});
    },

    syncLeagueDecksIfOpen:function () {
        if (this.playMode === "league")
            this.syncLeagueDecksFromCreateSelect();
    },

    currentDateYyyymmdd:function() {
        var s = this.lastServerTime;
        if (s != null && s.length >= 10) {
            var n = parseInt(s.substring(0, 10).replace(/-/g, ""), 10);
            if (!isNaN(n))
                return n;
        }
        var d = new Date();
        return d.getFullYear() * 10000 + (d.getMonth() + 1) * 100 + d.getDate();
    },

    currentSerieFromLeagueXml:function(xml) {
        if (xml == null || xml.documentElement == null)
            return null;
        var series = xml.documentElement.getElementsByTagName("serie");
        if (series.length === 0)
            return null;
        var today = this.currentDateYyyymmdd();
        var last = series[series.length - 1];
        for (var i = 0; i < series.length; i++) {
            var start = parseInt(series[i].getAttribute("start"), 10);
            var end = parseInt(series[i].getAttribute("end"), 10);
            if (!isNaN(start) && !isNaN(end) && start <= today && today <= end)
                return series[i];
        }
        return last;
    },

    refreshLeagueDecksForSelectedLeague:function() {
        var that = this;
        if (this.leagueFormatSelect == null) {
            return;
        }
        var type = this.leagueFormatSelect.val();
        // an answer that comes after another league or another kind of game was chosen must not fill the lists
        var gen = this.deckLoadGen = (this.deckLoadGen || 0) + 1;
        this.leagueRulesDiv.hide().empty();
        if (type == null || type === "") {
            this.setLeagueLibraryDeckVisible(false);
            this.deckOptions = [];
            this.decksSelect.html("");
            this.syncLeagueDecksFromCreateSelect();
            if (this.playDeckList != null)
                this.playDeckList.clear();
            return;
        }
        if (this.playDeckList != null) {
            this.playDeckList.clear();
            this.playDeckList.set({state: "loading"});
        }
        this.comm.getLeague(type, function (xml) {
            if (gen !== that.deckLoadGen)
                return;
            var issued = that.leagueUsesIssuedCards(xml);
            that.setLeagueLibraryDeckVisible(!issued);
            var serie = that.currentSerieFromLeagueXml(xml);
            var format = serie != null ? serie.getAttribute("formatType") : null;
            if (serie != null && serie.getAttribute("format"))
                that.leagueRulesDiv.empty().append("Format: ", gameFormatWithChips(serie.getAttribute("format"), serie.getAttribute("options"), format), ". Set by the league.").show();
            var collection = serie != null ? serie.getAttribute("collectionType") : null;
            that.updateDecks(format, collection, issued);
        }, this.playDeckList != null ? DeckHelp.failures(function (message, final) {
            if (gen === that.deckLoadGen)
                that.playDecksFailed(message, final);
        }, "This league is not there any more.") : {
            "0": function () {
                that.setLeagueLibraryDeckVisible(false);
                that.updateDecks(null, null, true);
            },
            "404": function () {
                that.setLeagueLibraryDeckVisible(false);
                that.updateDecks(null, null, true);
            }
        });
    },

    processResponse:function (xml) {
        if (xml != null) {
            var root = xml.documentElement;
            if (root.tagName == "error") {
                var message = root.getAttribute("message");
                this.chat.appendMessage(message, "warningMessage");
            }
        }
    },

    processDecks:function (xml) {
        this.decksSelect.html("");
        var root = xml.documentElement;
        if (root.tagName == "decks") {
            var darkDecks = root.getElementsByTagName("darkDeck");
            this.generateDeckRow(darkDecks, "[DARK] ", "false", "dark");
            var lightDecks = root.getElementsByTagName("lightDeck");
            this.generateDeckRow(lightDecks, "[LIGHT] ", "false", "light");
            var otherDecks = root.getElementsByTagName("otherDeck");
            this.generateDeckRow(otherDecks, "[UNKNOWN] ", "false", "other");
        }
        this.fillSplitDeckSelects();
    },

    processLibraryDecks:function (xml) {
        var root = xml.documentElement;
        if (root.tagName == "decks") {
            var darkDecks = root.getElementsByTagName("darkDeck");
            this.generateDeckRow(darkDecks, "Sample: [DARK] ", "true", "dark");
            var lightDecks = root.getElementsByTagName("lightDeck");
            this.generateDeckRow(lightDecks, "Sample: [LIGHT] ", "true", "light");
            var otherDecks = root.getElementsByTagName("otherDeck");
            this.generateDeckRow(otherDecks, "Sample: [UNKNOWN] ", "true", "other");
        }
        if (this.playLeaguePanel != null && this.playLeaguePanel.is(":visible")) {
            this.syncLeagueDecksFromCreateSelect();
        }
        this.fillSplitDeckSelects();
    },

    generateDeckRow:function (decks, prefix, sampleDeck, side, targetSelect, requiredSide) {
        if (requiredSide != null && requiredSide !== "" && side !== requiredSide)
            return 0;
        var select = targetSelect != null ? targetSelect : this.decksSelect;
        var added = 0;
        for (var i = 0; i < decks.length; i++) {
            // Sanity-check the deck
            if (!decks[i].childNodes || (decks[i].childNodes.length == 0)) {
                // This deck is messed up.  Just skip it
                continue;
            }

            var deckName = decks[i].childNodes[0].nodeValue;
            var deckSize = decks[i].getAttribute ? decks[i].getAttribute("deckSize") : null;
            var label = prefix + deckName + (deckSize ? " (" + deckSize + " cards)" : "");
            var deckElem = $("<option></option>");
            deckElem.attr("value", deckName);
            deckElem.attr("data-sample-deck", sampleDeck);
            deckElem.attr("data-side", side);
            if (deckSize)
                deckElem.attr("data-deck-size", deckSize);
            deckElem.text(label);
            select.append(deckElem);
            added++;

            // Track for AI selection only when filling the create-table dropdown
            if (targetSelect == null) {
                this.deckOptions.push({name: deckName, sample: sampleDeck === "true", side: side, label: label, deckSize: deckSize});
            }
        }
        return added;
    },

    getSelectedDeckSide:function() {
        var picked = this.selectedDeckFromPair(this.playerDeckSelect, this.libraryDeckSelect);
        if (picked == null)
            return null;
        return picked.side;
    },

    updateCreateTableLabel:function() {
        if (this.createTableButton == null || this.opponentSelect == null) {
            return false;
        }
        var label = "Create Table";
        var button = $(this.createTableButton);
        var currentLabel = button.hasClass("ui-button") ? button.button("option", "label") : button.text();
        if (currentLabel === label) {
            return false;
        }
        if (button.hasClass("ui-button")) {
            button.button("option", "label", label);
        } else {
            button.text(label);
        }
        return true;
    },

    updateAiDecksForSelection:function() {
        this.updateCreateTableLabel();
        if (this.playMode === "ai")
            this.updateBotDeckSelects();
        this.applyCasualBotFieldVisibility();
    },

    setAiTablesEnabled:function(enabled) {
        if (this.aiTablesEnabled === enabled) {
            return;
        }
        this.aiTablesEnabled = enabled;

        var aiOption = this.opponentSelect.find("option[value='ai']");
        if (this.playAiChoice != null) {
            this.playAiChoice.show();
        }
        if (aiOption.length === 0) {
            this.opponentSelect.append("<option value='ai'>vs Bot</option>");
        }
        this.updateAiDecksForSelection();
    },

    // A <td> holding a server-provided string as text.  Table descriptions, tournament titles and player names come
    // from players, so a row must never be built by pasting them into HTML (LOTR's hall draws every cell this way).
    cell: function(text) {
        return $("<td></td>").text(text == null ? "" : text);
    },

    // #264 R6/AC3: after a new membership's first sign-in (the sign-in service), the server sends the hall
    // "?guest_notice=adopt_failed" when this browser's Play now game couldn't be moved to the account. Same text as
    // a classic signup's notice (RegisterRequestHandler.SIGNUP_ADOPT_FAILED_NOTICE).
    showGuestCarryOverNotice: function() {
        if (!/[?&]guest_notice=adopt_failed(&|$)/.test(window.location.search))
            return;
        try {
            window.history.replaceState(null, "", window.location.pathname + window.location.hash);
        } catch (e) { /* old browser: the parameter stays */ }
        alert(GUEST_ADOPT_FAILED_NOTICE);
    },

    // #264 AC6: a table's players, each name opening the player menu (name, Player ID, Copy). An entry is
    // "Name (Side: deck)", or "(Side)" when the table hides who sits there (no menu then). ids[i] is the player id
    // of players[i] from the hall's "playerIds" ("" for guests, bots and hidden seats).
    playersCell: function(players, ids) {
        var td = $("<td></td>");
        for (var i = 0; i < players.length; i++) {
            if (i > 0)
                td.append(document.createTextNode(", "));
            var entry = String(players[i]), name = tablePlayerName(entry);
            if (!name || typeof PlayerMenu === "undefined") {
                td.append(document.createTextNode(playerNameText(entry)));
                continue;
            }
            var shown = playerNameText(entry);
            var nameShown = playerNameText(name);
            var span = $("<span class='table-player'></span>").text(nameShown);
            PlayerMenu.bind(span[0], this.menuInfo(name, ids[i]), this.menuActions(name, ids[i]));
            td.append(span);
            if (shown.length > nameShown.length && shown.indexOf(nameShown) === 0)
                td.append(document.createTextNode(shown.substring(nameShown.length)));
        }
        return td;
    },

    // The players of a table for more than two: how many seats are taken while it waits, and the teams where there are any.
    seatsCell: function(table, players, ids, status) {
        var that = this;
        var td = $("<td class='seats-cell'></td>");
        if (status == "WAITING")
            td.append($("<div class='seats-count'></div>").text(TableSeats.count(table)));
        $.each(TableSeats.groups(table), function (i, group) {
            if (group.players.length === 0)
                return;
            var line = $("<div></div>");
            if (group.label)
                line.append($("<b></b>").text(group.label + ": "));
            line.append(that.playersCell($.map(group.players, function (p) { return players[p]; }),
                $.map(group.players, function (p) { return ids[p] || ""; })).contents());
            td.append(line);
        });
        return td;
    },

    appendSeatsButtons: function(field, tableId, table, row) {
        var that = this;
        var mayJoin = !table.removedBy && table.taken < table.total && TableAccess.mayJoin(row);
        $("<button type='button' class='seats-button table-join'></button>").text(!table.yourSeat && mayJoin ? "Choose a seat" : "Seats")
            .button().click(function () { that.seatsPanel.open(tableId); }).appendTo(field);
        if (table.yourSeat)
            $("<button type='button'>Leave table</button>").button().click(function () { that.comm.leaveTable(tableId); }).appendTo(field);
        field.append(TableAccess.inviteButton(this, tableId, row));
    },

    menuInfo: function(name, id) {
        var info = {name: name, kind: PlayerMenu.kindOf(name), playerId: id && /^[0-9]+$/.test(id) ? id : null};
        return function () { return info; };
    },

    // Hall table seats (and a finished table's winner): Invite to table when the viewer may invite this player.
    menuActions: function(name, id) {
        var that = this;
        return function () {
            var info = that.menuInfo(name, id)();
            var selfName = (that.userInfo && that.userInfo.name) ? that.userInfo.name : "";
            if (typeof PlayerMenu !== "undefined" && PlayerMenu.canInviteToTable(info, selfName))
                return [{label: "Invite to table", run: function () { that.openCasualInvite(info.name); }}];
            return [];
        };
    },

    // A comma-separated list of player names from the server, each ready to show (#249).
    playerListText: function(list) {
        if (!list)
            return "";
        var parts = String(list).split(", ");
        for (var i = 0; i < parts.length; i++)
            parts[i] = playerNameText(parts[i]);
        return parts.join(", ");
    },

    /** What the player is asked before a running game is left from the hall. */
    leaveGameQuestion: function (costs, people) {
        if (costs === "nothing")
            return "The game is called off. Nobody wins or loses.";
        if (costs === "bet")
            return "You lose this game, and any bet on it.";
        return people > 2 ? "You are out of the game and lose it. The others play on." : "You lose this game, and your opponent wins.";
    },

    leaveGameButton: function (tableId, formatName, eventName, costs, people) {
        var that = this;
        return $("<button type='button' class='hall-leave-game'>Leave game</button>").button().click(function () {
            var box = $("<div></div>").append($("<p></p>").text(formatName + (eventName ? " \u00b7 " + eventName : "")), $("<p></p>").text(that.leaveGameQuestion(costs, people)));
            var problem = $("<p role='alert' class='hall-leave-problem'></p>").appendTo(box);
            box.dialog({
                title: "Leave this game?", modal: true, resizable: false, width: Math.min(360, $(window).width() - 16),
                buttons: {
                    "Keep playing": function () { $(this).dialog("close"); },
                    "Leave game": function () {
                        that.comm.leaveGame(tableId, function (error) {
                            if (error)
                                problem.text(error);
                            else
                                box.dialog("close");
                        });
                    }
                },
                close: function () { $(this).dialog("destroy").remove(); }
            });
        });
    },

    animateRowUpdate: function(rowSelector) {
        $(rowSelector, this.tablesDiv)
            .css({borderTopColor:"#000000", borderLeftColor:"#000000", borderBottomColor:"#000000", borderRightColor:"#000000"})
            .animate({borderTopColor:"#ffffff", borderLeftColor:"#ffffff", borderBottomColor:"#ffffff", borderRightColor:"#ffffff"}, "fast");
    },
    
    playSound: function(soundObj) {
        try {
            // with the hall open in several tabs, one of them is heard
            var last = JSON.parse(localStorage.getItem("gemp.hallSound"));
            if (last != null && last.page !== HALL_PAGE && Math.abs(Date.now() - last.at) < 3000)
                return;
            localStorage.setItem("gemp.hallSound", JSON.stringify({page: HALL_PAGE, at: Date.now()}));
        } catch (e) {
        }
        try {
            var myAudio = document.getElementById(soundObj);
            if (myAudio)
                myAudio.play();
        } catch (e) {
        }
    },

    formatAge:function(ageMs) {
        var total = Math.floor(Math.max(0, ageMs) / 1000);
        var two = function (n) {
            return (n < 10 ? "0" : "") + n;
        };
        var hours = Math.floor(total / 3600);
        var minutes = Math.floor(total / 60) % 60;
        var seconds = total % 60;
        return (hours > 0 ? hours + ":" + two(minutes) : two(minutes)) + ":" + two(seconds);
    },

    formatServerEpoch:function(ms) {
        var d = new Date(ms);
        var two = function (n) {
            return (n < 10 ? "0" : "") + n;
        };
        return d.getUTCFullYear() + "-" + two(d.getUTCMonth() + 1) + "-" + two(d.getUTCDate())
            + " " + two(d.getUTCHours()) + ":" + two(d.getUTCMinutes()) + ":" + two(d.getUTCSeconds());
    },

    renderTableAge:function(span) {
        var createdAt = +span.attr("data-created-at");
        if (isNaN(createdAt))
            return;
        var shown = parseInt(span.attr("data-shown-seconds"), 10);
        if (!isNaN(shown)) {
            shown += 1;
        } else {
            var offset = this.serverClockOffset == null ? 0 : this.serverClockOffset;
            shown = Math.floor(Math.max(0, Date.now() + offset - createdAt) / 1000);
        }
        span.attr("data-shown-seconds", shown);
        span.text(this.formatAge(shown * 1000));
        if (span.attr("data-title-for") !== String(createdAt)) {
            span.attr("data-title-for", createdAt);
            var prefix = span.attr("data-age-kind") == "playing" ? "Started " : "Open since ";
            span.attr("title", prefix + this.formatServerEpoch(createdAt) + " (server time)");
        }
    },

    refreshServerTime:function() {
        if (this.serverClockOffset == null)
            return;
        var text = this.formatServerEpoch(Date.now() + this.serverClockOffset);
        this.lastServerTime = text;
        if (this.serverTimeValue)
            this.serverTimeValue.html(text.replace(" ", "<br>"));
    },

    adoptClockSpan:function(oldRow, newRow) {
        var oldSpan = $(".table-age", oldRow);
        var newSpan = $(".table-age", newRow);
        if (!oldSpan.length || !newSpan.length)
            return;
        if (oldSpan.attr("data-created-at") !== newSpan.attr("data-created-at"))
            return;
        var shown = oldSpan.attr("data-shown-seconds");
        if (shown != null) {
            newSpan.attr("data-shown-seconds", shown);
            newSpan.text(oldSpan.text());
        }
        var title = oldSpan.attr("title");
        if (title) {
            newSpan.attr("title", title);
            newSpan.attr("data-title-for", oldSpan.attr("data-title-for"));
        }
    },

    refreshTableAges:function() {
        var that = this;
        this.refreshServerTime();
        $(".table-age", this.tablesDiv).each(function () {
            that.renderTableAge($(this));
        });
        if (typeof PlayersAway !== "undefined")
            PlayersAway.refresh(this.tablesDiv, this.serverClockOffset);
        this.refreshReadyCheckLabels();
    },

    refreshReadyCheckLabels:function() {
        if (this.readyChecks == null)
            return;
        for (var id in this.readyChecks) {
            if (!this.readyChecks.hasOwnProperty(id))
                continue;
            var check = this.readyChecks[id];
            this.tickReadyCheck(check);
            var secs = Math.max(0, Math.round((check.deadline - Date.now()) / 1000));
            var row = $(".queue" + id, this.tablesDiv);
            $("button", row).each(function () {
                var button = $(this);
                if (!button.hasClass("ui-button"))
                    return;
                var label = button.button("option", "label") || "";
                if (label.indexOf("READY CHECK") == 0)
                    button.button("option", "label", "READY CHECK - " + secs + " s");
                else if (label.indexOf("Waiting for others") == 0)
                    button.button("option", "label", "Waiting for others - " + secs + " s");
            });
        }
    },

    renderPlayerMadeQueueRow:function(queue, id, action) {
        var that = this;
        var formatName = queue.getAttribute("format") || "";
        var queueName = queue.getAttribute("queue") || "";
        var statusText = queue.getAttribute("start") || "Waiting for players";
        var playersStr = queue.getAttribute("players") || "";
        var joined = queue.getAttribute("signedUp") == "true";
        var joinable = queue.getAttribute("joinable") == "true";
        var isHost = queue.getAttribute("isHost") == "true";
        var startable = queue.getAttribute("startable") == "true";
        var canCancel = queue.getAttribute("canCancel") == "true";
        var readyCheck = queue.getAttribute("readyCheck") == "true";
        var formatCode = queue.getAttribute("formatCode");

        var row = $("<tr class='queue" + id + "'></tr>");
        row.append($("<td></td>").append(gameFormatWithChips(formatName, queue.getAttribute("options"), queue.getAttribute("formatCode"), this.rulesOpener({eventId: id}, queueName))));
        this.appendCardPoolRulesLink(row.children().last(), id, queue.getAttribute("options"), queueName);
        row.append(this.cell(queueName));
        var statusCell = $("<td></td>");
        statusCell.text(statusText);
        var ageAt = parseInt(queue.getAttribute("ageAt"), 10);
        if (!isNaN(ageAt) && ageAt > 0) {
            statusCell.append(" ");
            var ageSpan = $("<span class='table-age'></span>").attr("data-created-at", ageAt);
            statusCell.append(ageSpan);
            this.renderTableAge(ageSpan);
        }
        row.append(statusCell);
        row.append(this.cell(this.playerListText(playersStr)));

        var lastField = $("<td></td>");
        if (joinable && !joined) {
            var joinBut = $("<button>Join</button>");
            var requiresDeck = queue.getAttribute("requiresDeck") != "false";
            $(joinBut).button().click((function(queueId, fmt, qname, fmtCode, needsDeck) {
                return function () {
                    if (!needsDeck) {
                        that.comm.joinPlayerMadeQueue(queueId, "", false, "", false, function (xml) {
                            that.processResponse(xml);
                        }, {
                            "0": function() { that.chat.appendMessage("Could not join tournament.", "warningMessage"); }
                        });
                        return;
                    }
                    that.openJoinPopup({
                        kind: "playerTournament",
                        id: queueId,
                        formatName: fmt,
                        formatCode: fmtCode,
                        collectionCode: null,
                        hostSide: null,
                        requiredSide: null,
                        contextLabel: that.buildJoinContextLabel(fmt, null, qname, null, null),
                        hasCardPool: typeof CardPoolForm !== "undefined" && CardPoolForm.hasPool(queue.getAttribute("options"))
                    });
                };
            })(id, formatName, queueName, formatCode, requiresDeck));
            lastField.append(joinBut);
        }
        if (joined) {
            var leaveBut = $("<button>Leave</button>");
            $(leaveBut).button().click((function(queueId) {
                return function() {
                    that.comm.leaveQueue(queueId, function (xml) {
                        that.processResponse(xml);
                    });
                };
            })(id));
            lastField.append(leaveBut);
        }
        if (startable) {
            var startBut = $("<button>Start</button>");
            $(startBut).button().click((function(queueId) {
                return function() {
                    that.comm.startQueue(queueId, function (xml) {
                        that.processResponse(xml);
                    }, {
                        "0": function() { that.chat.appendMessage("Could not start tournament.", "warningMessage"); }
                    });
                };
            })(id));
            lastField.append(startBut);
        }
        if (canCancel) {
            var cancelBut = $("<button>Cancel</button>");
            $(cancelBut).button().click((function(queueId) {
                return function() {
                    that.comm.cancelQueue(queueId, function (xml) {
                        that.processResponse(xml);
                    }, {
                        "0": function() { that.chat.appendMessage("Could not cancel tournament.", "warningMessage"); }
                    });
                };
            })(id));
            lastField.append(cancelBut);
        }
        var secs = parseInt(queue.getAttribute("readyCheckSecsRemaining"), 10);
        if (isNaN(secs))
            secs = readyCheck ? 0 : -1;
        if (joined && secs > -1) {
            var checkBut = $("<button type='button'></button>").text("READY CHECK - " + secs + " s");
            checkBut.button().click((function(queueId) {
                return function() {
                    that.confirmReadyCheck(queueId);
                };
            })(id));
            if (queue.getAttribute("confirmedReadyCheck") == "true")
                checkBut.button("option", "label", "Waiting for others - " + secs + " s").button("disable");
            lastField.append(checkBut);
        }
        row.append(lastField);
        if (this.lists != null)
            this.lists.describe(row, {status: "WAITING", format: formatName, formatCode: formatCode, players: [this.playerListText(playersStr)],
                since: ageAt || 0, mine: joined || isHost, open: joinable && !joined});
        this.updateReadyCheck(queue);

        if (action == "add") {
            $("table.waitingTables", this.tablesDiv).append(row);
        } else if (action == "update") {
            var existingQueue = $(".queue" + id, this.tablesDiv);
            if ($(".queue" + id, $("table.waitingTables")).length > 0) {
                this.adoptClockSpan(existingQueue, row);
                existingQueue.replaceWith(row);
            } else {
                existingQueue.remove();
                $("table.waitingTables", this.tablesDiv).append(row);
            }
        }
    },

    markSignedUp:function(kind, id, signed) {
        if (this.signedUpEvents == null)
            this.signedUpEvents = {};
        var key = kind + ":" + id;
        if (signed)
            this.signedUpEvents[key] = true;
        else
            delete this.signedUpEvents[key];
    },

    refreshInTournament:function() {
        this.inTournament = false;
        if (this.signedUpEvents == null)
            return;
        for (var key in this.signedUpEvents) {
            if (this.signedUpEvents.hasOwnProperty(key)) {
                this.inTournament = true;
                return;
            }
        }
    },

    updateReadyCheck:function(queue) {
        var id = queue.getAttribute("id");
        var secs = parseInt(queue.getAttribute("readyCheckSecsRemaining"), 10);
        if (isNaN(secs))
            secs = -1;
        if (queue.getAttribute("signedUp") != "true" || !(secs > -1)) {
            this.endReadyCheck(id);
            return;
        }
        if (this.readyChecks == null)
            this.readyChecks = {};
        var check = this.readyChecks[id];
        if (check == null)
            check = this.readyChecks[id] = {shown: false, dialog: null, deadline: 0, timer: null};
        var fromServer = Date.now() + secs * 1000;
        if (check.deadline <= 0 || fromServer < check.deadline)
            check.deadline = fromServer;
        if (queue.getAttribute("confirmedReadyCheck") == "true") {
            check.shown = true;
            this.closeReadyCheckDialog(check);
            return;
        }
        if (!check.shown) {
            check.shown = true;
            this.showReadyCheckDialog(id, queue.getAttribute("queue"), check);
            this.playSound("gamestart");
        }
        this.tickReadyCheck(check);
    },

    showReadyCheckDialog:function(queueId, queueName, check) {
        var that = this;
        var content = $("<div class='hall-ready-check'></div>");
        content.append($("<p></p>").text("Ready Check started for the ").append($("<b></b>").text(queueName)).append(" tournament."));
        content.append($("<p></p>").text("Confirm you are present within ")
            .append($("<span class='hall-ready-check-secs'></span>"))
            .append(" seconds."));
        content.append($("<p></p>").text("Players who do not click Ready are dropped when the timer ends. If fewer than two remain, the tournament is cancelled."));
        check.dialog = content;
        content.dialog({
            title: "Ready Check",
            modal: true,
            resizable: false,
            closeOnEscape: true,
            width: 360,
            closeText: "",
            buttons: [
                {
                    text: "Ready",
                    "class": "hall-ready-check-confirm",
                    click: function () {
                        that.confirmReadyCheck(queueId);
                    }
                },
                {
                    text: "OK",
                    click: function () {
                        $(this).dialog("close");
                    }
                }
            ],
            close: function () {
                if (check.timer != null)
                    clearInterval(check.timer);
                check.timer = null;
                check.dialog = null;
                content.dialog("destroy").remove();
            }
        });
        check.timer = setInterval(function () {
            that.tickReadyCheck(check);
        }, 1000);
        this.tickReadyCheck(check);
    },

    tickReadyCheck:function(check) {
        if (check.dialog != null)
            check.dialog.find(".hall-ready-check-secs").text(Math.max(0, Math.round((check.deadline - Date.now()) / 1000)));
    },

    confirmReadyCheck:function(queueId) {
        var that = this;
        var check = this.readyChecks ? this.readyChecks[queueId] : null;
        if (check != null)
            this.closeReadyCheckDialog(check);
        this.comm.readyQueue(queueId, function (xml) {
            that.processResponse(xml);
        }, {
            "0": function() { that.chat.appendMessage("Could not confirm ready.", "warningMessage"); }
        });
    },

    closeReadyCheckDialog:function(check) {
        if (check.dialog != null)
            check.dialog.dialog("close");
    },

    endReadyCheck:function(queueId) {
        if (this.readyChecks == null)
            return;
        var check = this.readyChecks[queueId];
        if (check != null) {
            this.closeReadyCheckDialog(check);
            delete this.readyChecks[queueId];
        }
    },

    loadWatchScenarios:function () {
        if (this.watchScenariosAsked || this.comm == null)
            return;
        this.watchScenariosAsked = true;
        var that = this;
        $.ajax({
            type:"GET",
            url:this.comm.url + "/watchScenarios",
            cache:false,
            dataType:"xml",
            success:function (xml) {
                that.showWatchScenarioButtons(xml);
            },
            error:function (xhr) {
                if (!xhr || xhr.status !== 404)
                    that.watchScenariosAsked = false;
            }
        });
    },

    showWatchScenarioButtons:function (xml) {
        if (this.createTableButton == null || xml == null || xml.documentElement == null)
            return;
        var nodes = xml.getElementsByTagName("scenario");
        var found = false;
        for (var i = 0; i < nodes.length; i++) {
            if (nodes[i].getAttribute("id") == "battle-damage-30")
                found = true;
        }
        if (!found || this.watchScenarioButton != null)
            return;
        var that = this;
        this.watchScenarioButton = $("<button type='button' class='play-submit-button'>Watch this</button>");
        this.takeOverButton = $("<button type='button' class='play-submit-button'>Take over</button>");
        this.watchScenarioButton.button().click(function () {
            that.startWatchScenario("watch");
        });
        this.takeOverButton.button().click(function () {
            that.startWatchScenario("takeover");
        });
        this.createTableButton.after(this.takeOverButton);
        this.createTableButton.after(this.watchScenarioButton);
        var lookChecks = $("<button type='button' class='play-submit-button'>Look checks</button>");
        lookChecks.button().click(function () {
            window.open(GEMP_UI_ROOT + "lookchecks.html", "_blank");
        });
        this.takeOverButton.after(lookChecks);

        // hall.html?scenario=battle-damage-30 opens that game in this tab.
        var asked = getUrlParam("scenario");
        if (!asked || this.scenarioAutoStarted)
            return;
        var listed = false;
        for (var j = 0; j < nodes.length; j++) {
            if (nodes[j].getAttribute("id") == asked)
                listed = true;
        }
        if (!listed)
            return;
        this.scenarioAutoStarted = true;
        this.startWatchScenario("watch", true);
    },

    startWatchScenario:function (checkpoint, sameWindow) {
        var that = this;
        var win = null;
        if (!sameWindow) {
            try {
                win = window.open("about:blank", "_blank");
            } catch (e) {
                win = null;
            }
        }
        $.ajax({
            type:"POST",
            url:this.comm.url + "/watchScenarios",
            cache:false,
            data:{
                checkpoint:checkpoint,
                participantId:getUrlParam("participantId")
            },
            dataType:"xml",
            success:function (xml) {
                var gameId = null;
                if (xml != null && xml.documentElement != null) {
                    gameId = xml.documentElement.getAttribute("id");
                    if (gameId == null || gameId === "")
                        gameId = xml.documentElement.getAttribute("gameId");
                }
                if (gameId == null || gameId === "") {
                    if (win && !win.closed)
                        win.close();
                    if (that.chat != null)
                        that.chat.appendMessage("Could not start the watch scenario.", "warningMessage");
                    return;
                }
                if (sameWindow) {
                    var participantId = getUrlParam("participantId");
                    var url = GEMP_UI_ROOT + "game.html?gameId=" + encodeURIComponent(gameId) + "&watch=1";
                    if (participantId != null)
                        url += "&participantId=" + encodeURIComponent(participantId);
                    window.location.href = url;
                    return;
                }
                that.openStartedGame(gameId, win);
            },
            error:function (xhr) {
                if (win && !win.closed)
                    win.close();
                if (that.chat == null)
                    return;
                document.documentElement.style.visibility = "";
                if (sameWindow && xhr && xhr.status == 401)
                    that.chat.appendMessage("Log in, then open this link again.", "warningMessage");
                else
                    that.chat.appendMessage("Could not start the watch scenario.", "warningMessage");
            }
        });
    },

    processHall:function (xml) {
        var that = this;

        var root = xml.documentElement;
        if (root.tagName == "hall") {
            this.loadWatchScenarios();
            this.hallChannelId = root.getAttribute("channelNumber");

            var currency = parseInt(root.getAttribute("currency"));
            if (!isNaN(currency))
                this.pocketValue = currency; // kept for merchant; no longer shown on primary bar

            var minDeckSize = parseInt(root.getAttribute("minSupportedDeckSize"));
            var maxDeckSize = parseInt(root.getAttribute("maxSupportedDeckSize"));
            if (!isNaN(minDeckSize) && !isNaN(maxDeckSize)
                    && (minDeckSize !== this.minSupportedDeckSize || maxDeckSize !== this.maxSupportedDeckSize)) {
                this.minSupportedDeckSize = minDeckSize;
                this.maxSupportedDeckSize = maxDeckSize;
                this.updateDeckSize();
                this.updateTournamentDeckSize();
            }

            this.applyCasualBotFieldVisibility();

            var aiTablesEnabled = root.getAttribute("aiTablesEnabledBoolean");
            if (aiTablesEnabled != null && aiTablesEnabled.length > 0) {
                this.setAiTablesEnabled(aiTablesEnabled == "true");
            }


            var motd = root.getAttribute("motd");
            if (motd != null)
                $("#motd").html("<b>MOTD:</b> " + motd);

            var pause = root.getAttribute("pause");
            if (window.PauseNotice)
                PauseNotice.apply({paused: !!(pause && pause.length), message: pause || ""});

            Announcement.update(root.getAttribute("announcement"), this.comm);
            Feedback.noticed(root.getAttribute("notices"), this);
            this.refreshUnfinishedGames();

            var serverTimeMs = parseInt(root.getAttribute("serverTimeMs"), 10);
            if (!isNaN(serverTimeMs)) {
                var newOffset = serverTimeMs - Date.now();
                if (this.serverClockOffset == null || Math.abs(newOffset - this.serverClockOffset) > 2000) {
                    this.serverClockOffset = newOffset;
                    $(".table-age", this.tablesDiv).removeAttr("data-shown-seconds");
                }
            }
            this.refreshServerTime();
            if (this.connection)
                this.connection.updated(null, this.lastServerTime || this.connection.lastUpdate);

            var queues = root.getElementsByTagName("queue");
            for (var i = 0; i < queues.length; i++) {
                var queue = queues[i];
                var id = queue.getAttribute("id");
                var action = queue.getAttribute("action");
                if (action == "add" || action == "update") {
                    if (queue.getAttribute("playerMade") == "true") {
                        this.markSignedUp("queue", id, queue.getAttribute("signedUp") == "true");
                        this.renderPlayerMadeQueueRow(queue, id, action);
                        this.animateRowUpdate(".queue" + id);
                    } else {
                    var actionsField = $("<td></td>");

                    var joined = queue.getAttribute("signedUp");
                    this.markSignedUp("queue", id, joined == "true");
                    if (joined != "true" && queue.getAttribute("joinable") == "true") {
                        var but = $("<button>Join queue</button>");
                        $(but).button().click((
                            function(queueId, fmt, qname, fmtCode) {
                                return function () {
                                    that.openJoinQueuePopup(queueId, fmt, qname, fmtCode);
                                };
                            }
                            )(id, queue.getAttribute("format"), queue.getAttribute("queue"), queue.getAttribute("formatCode")));
                        actionsField.append(but);
                    } else if (joined == "true") {
                        var but = $("<button>Leave queue</button>");
                        $(but).button().click((
                            function(queueId) {
                                return function() {
                                    that.comm.leaveQueue(queueId, function (xml) {
                                        that.processResponse(xml);
                                    });
                                }
                            })(id));
                        actionsField.append(but);
                    }

                    var row = $("<tr class='queue" + id + "'></tr>");
                    row.append($("<td></td>").append(gameFormatWithChips(queue.getAttribute("format"), queue.getAttribute("options"), queue.getAttribute("formatCode"), this.rulesOpener({eventId: id}))));
                    row.append(this.cell(queue.getAttribute("collection")));
                    row.append(this.cell(queue.getAttribute("queue")));
                    row.append(this.cell(queue.getAttribute("start")));
                    row.append(this.cell(queue.getAttribute("system")));
                    row.append(this.cell(queue.getAttribute("playerCount")));
                    row.append($("<td align='right'></td>").html(joinPrice(queue.getAttribute("cost"))));
                    // the prize description is written by an administrator, not by a player
                    row.append($("<td></td>").html(queue.getAttribute("prizes") || ""));

                    row.append(actionsField);

                    if (action == "add") {
                        $("table.queues", this.tablesDiv)
                            .append(row);
                    } else if (action == "update") {
                        $(".queue" + id, this.tablesDiv).replaceWith(row);
                    }

                    this.animateRowUpdate(".queue" + id);
                    }
                } else if (action == "remove") {
                    $(".queue" + id, this.tablesDiv).remove();
                    this.markSignedUp("queue", id, false);
                    this.endReadyCheck(id);
                }
            }

            var tournaments = root.getElementsByTagName("tournament");
            for (var i = 0; i < tournaments.length; i++) {
                var tournament = tournaments[i];
                var id = tournament.getAttribute("id");
                var action = tournament.getAttribute("action");
                if (action == "add" || action == "update") {
                    var actionsField = $("<td></td>");

                    var joined = tournament.getAttribute("signedUp");
                    this.markSignedUp("tournament", id, joined == "true");
                    var stage = tournament.getAttribute("stage") || "";
                    var collectionCode = tournament.getAttribute("collectionCode");
                    var cubeSoloType = tournament.getAttribute("cubeSoloType");
                    var decksLocked = tournament.getAttribute("decksLocked") == "true";
                    if (joined == "true") {
                        if (stage === "Drafting") {
                            var draftBut = $("<button>Open draft</button>");
                            $(draftBut).button().click((function(tournamentId, collection, cubeType) {
                                return function () {
                                    that.openLimitedTournamentTab("draft", tournamentId, collection, cubeType);
                                };
                            })(id, collectionCode, cubeSoloType));
                            actionsField.append(draftBut);
                        }
                        if (stage === "Deck building") {
                            var unpackBut = $("<button>Open deck builder</button>");
                            $(unpackBut).button().click((function(collection) {
                                return function () {
                                    that.openLimitedTournamentTab("deck", null, collection, null);
                                };
                            })(collectionCode));
                            actionsField.append(unpackBut);
                            if (!decksLocked) {
                                var lockBut = $("<button>Lock decks</button>");
                                $(lockBut).button().click((function(tournamentId, fmt, fmtCode, collection) {
                                    return function () {
                                        that.openJoinPopup({
                                            kind: "lockDecks",
                                            id: tournamentId,
                                            formatName: fmt,
                                            formatCode: fmtCode,
                                            collectionCode: collection,
                                            hostSide: null,
                                            requiredSide: null,
                                            contextLabel: "Lock Light and Dark decks for this tournament."
                                        });
                                    };
                                })(id, tournament.getAttribute("format"), tournament.getAttribute("formatCode"), collectionCode));
                                actionsField.append(lockBut);
                            }
                        }
                        var but = $("<button>Drop from tournament</button>");
                        $(but).button().click((
                            function(tournamentId) {
                                return function () {
                                    that.comm.dropFromTournament(tournamentId, function (xml) {
                                        that.processResponse(xml);
                                    });
                                };
                            }
                            )(id));
                        actionsField.append(but);
                        that.maybePromptLimitedStart(id, stage, collectionCode, cubeSoloType, tournament.getAttribute("name"));
                    }

                    var row = $("<tr class='tournament" + id + "'></tr>");
                    row.append($("<td></td>").append(gameFormatWithChips(tournament.getAttribute("format"), tournament.getAttribute("options"), tournament.getAttribute("formatCode"), this.rulesOpener({eventId: id}, tournament.getAttribute("name")))));
                    this.appendCardPoolRulesLink(row.children().last(), id, tournament.getAttribute("options"), tournament.getAttribute("name"));
                    row.append(this.cell(tournament.getAttribute("collection")));
                    if (tournament.getAttribute("private") == "true")
                        row.append(this.cell(tournament.getAttribute("name")));
                    else
                        row.append($("<td></td>").append($("<a class='event-page-link' target='_blank' title='Standings and all games'></a>").attr("href", eventPageUrl(id)).text(tournament.getAttribute("name"))));
                    row.append(this.cell(tournament.getAttribute("system")));
                    row.append(this.cell(tournament.getAttribute("stage")));
                    row.append(this.cell(tournament.getAttribute("round")));
                    row.append(this.cell(tournament.getAttribute("playerCount")));

                    row.append(actionsField);

                    if (action == "add") {
                        $("table.tournaments", this.tablesDiv)
                            .append(row);
                    } else if (action == "update") {
                        $(".tournament" + id, this.tablesDiv).replaceWith(row);
                    }

                    this.animateRowUpdate(".tournament" + id);
                } else if (action == "remove") {
                    $(".tournament" + id, this.tablesDiv).remove();
                    this.markSignedUp("tournament", id, false);
                }
            }

            var tables = root.getElementsByTagName("table");
            for (var i = 0; i < tables.length; i++) {
                var table = tables[i];
                var id = table.getAttribute("id");
                var action = table.getAttribute("action");
                if (action == "add" || action == "update") {
                    var status = table.getAttribute("status");

                    var gameId = table.getAttribute("gameId");
                    var statusDescription = table.getAttribute("statusDescription");
                    var watchable = table.getAttribute("watchable");
                    var playersAttr = table.getAttribute("players");
                    var formatName = table.getAttribute("format");
                    var tournamentName = table.getAttribute("tournament");
                    var players = new Array();
                    if (playersAttr.length > 0)
                        players = playersAttr.split(",");
                    var playing = table.getAttribute("playing");
                    var winner = table.getAttribute("winner");

                    var row = $("<tr class='table" + id + "'></tr>").attr("data-status", status);
                    // #116: the format name, plus chips for the options that differ from its defaults
                    var tableOptions = table.getAttribute("options") || "";

                    row.append($("<td></td>").append(gameFormatWithChips(formatName, tableOptions, table.getAttribute("formatCode"), this.rulesOpener({tableId: id}))));
                    var infoCell = this.cell(tournamentName);
                    TableAccess.show(infoCell, table);
                    row.append(infoCell);
                    var statusCell = $("<td></td>");
                    if (statusDescription)
                        statusCell.text(statusDescription);
                    var ageAt = parseInt(table.getAttribute("ageAt"), 10);
                    if ((status == "WAITING" || status == "PLAYING") && !isNaN(ageAt) && ageAt > 0) {
                        if (statusDescription)
                            statusCell.append(" ");
                        var ageSpan = $("<span class='table-age'></span>").attr("data-created-at", ageAt);
                        if (status == "PLAYING")
                            ageSpan.attr("data-age-kind", "playing");
                        statusCell.append(ageSpan);
                        this.renderTableAge(ageSpan);
                    }
                    row.append(statusCell);

                    var playersStr = "";
                    for (var playerI = 0; playerI < players.length; playerI++) {
                        if (playerI > 0)
                            playersStr += ", ";
                        playersStr += playerNameText(players[playerI]);
                    }
                    var playerIdsAttr = table.getAttribute("playerIds");
                    var tablePlayerIds = playerIdsAttr ? playerIdsAttr.split(",") : [];
                    // a table for more than two players says who sits where; null for a table for two
                    var tableSeats = typeof TableSeats === "undefined" ? null : TableSeats.parse(table.getAttribute("seats"));
                    if (tableSeats != null)
                        row.append(this.seatsCell(tableSeats, players, tablePlayerIds, status));
                    else
                        row.append(this.playersCell(players, tablePlayerIds));
                    if (typeof PlayersAway !== "undefined")
                        PlayersAway.show(row.children().last(), table.getAttribute("away"), this.serverClockOffset);

                    var lastField = $("<td></td>");
                    if (this.seatsPanel != null) {
                        if (tableSeats != null && status == "WAITING")
                            this.seatsPanel.update(id, {table: tableSeats, options: tableOptions,
                                mayJoin: TableAccess.mayJoin(table),
                                formatName: formatName, formatCode: table.getAttribute("formatCode"), collectionCode: table.getAttribute("collectionCode")});
                        else
                            this.seatsPanel.removed(id);
                    }
                    if (status == "WAITING" && tableSeats != null) {
                        this.appendSeatsButtons(lastField, id, tableSeats, table);
                    } else if (status == "WAITING") {
                        if (playing == "true") {
                            var that = this;

                            var but = $("<button>Leave table</button>");
                            $(but).button().click((
                                function(tableId) {
                                    return function() {
                                        that.comm.leaveTable(tableId);
                                    };
                                })(id));
                            lastField.append(but);
                            lastField.append(TableAccess.inviteButton(this, id, table));
                        } else if (TableAccess.mayJoin(table)) {
                            var that = this;

                            var formatCode = table.getAttribute("formatCode");
                            var collectionCode = table.getAttribute("collectionCode");
                            var but = $("<button class='table-join'>Join table</button>");
                            $(but).button().click((
                                function(tableId, fmt, owners, fmtCode, collCode, opts, offered) {
                                    return function() {
                                        that.openJoinTablePopup(tableId, fmt, owners, fmtCode, collCode, opts, offered);
                                    };
                                })(id, tableOptions ? formatName + " · " + tableOptions : formatName, that.playersWithSides(players), formatCode, collectionCode, tableOptions, table.getAttribute("offeredDeck")));
                            lastField.append(but);
                        }
                    } else if (status == "PLAYING") {
                        // a sabacc table opens on its own page (ticket 89)
                        var gamePage = "game.html";
                        if (table.getAttribute("formatCode") === "sabacc") {
                            gamePage = "sabacc.html";
                            this.markSabaccGame(gameId);
                        } else if (table.getAttribute("formatCode") === "podrace") {
                            gamePage = "podrace.html";
                            this.markPodraceGame(gameId);
                        } else if (table.getAttribute("formatCode") === "lightsaber") {
                            gamePage = "lightsaber.html";
                            this.markLightsaberGame(gameId);
                        } else if (table.getAttribute("formatCode") === "asteroids") {
                            gamePage = "asteroids.html";
                            this.markAsteroidGame(gameId);
                        } else if (table.getAttribute("formatCode") === "odds") {
                            gamePage = "odds.html";
                            this.markOddsGame(gameId);
                        } else if (table.getAttribute("formatCode") === "senatebattle") {
                            gamePage = "senate-battle.html";
                            this.markSenateBattleGame(gameId);
                        } else if (table.getAttribute("formatCode") === "senate") {
                            gamePage = "senate.html";
                            this.markSenateGame(gameId);
                        }
                        if (playing == "true" && table.getAttribute("campaignPage")) {
                            // a campaign's game: its own page shows it (ticket 1849)
                            (function (page, hall) {
                                lastField.append($("<a class='hall-row-link'></a>").attr("href", hall.campaignUrl(page))
                                    .text("Back to the campaign").button()
                                    .click(function (e) { e.preventDefault(); hall.openCampaign(page); }));
                            })(table.getAttribute("campaignPage"), this);
                        } else if (playing == "true") {
                            var participantId = getUrlParam("participantId");
                            var participantIdAppend = "";
                            if (participantId != null)
                                participantIdAppend = "&participantId=" + participantId;

                            lastField.append($("<a class='hall-row-link' target='_blank' rel='noopener noreferrer'></a>")
                                .attr("href", gamePage + "?gameId=" + gameId + participantIdAppend)
                                .text("Play the game")
                                .button());
                            if (table.getAttribute("leavingCosts"))
                                lastField.append(this.leaveGameButton(id, formatName, tournamentName, table.getAttribute("leavingCosts"), players.length));
                        } else if (watchable == "true") {
                            var participantId = getUrlParam("participantId");
                            var participantIdAppend = "";
                            if (participantId != null)
                                participantIdAppend = "&participantId=" + participantId;

                            lastField.append($("<a class='hall-row-link' target='_blank' rel='noopener noreferrer'></a>")
                                .attr("href", gamePage + "?gameId=" + gameId + participantIdAppend)
                                .text("Watch game")
                                .button());
                        }
                    } else if (status == "FINISHED") {
                        if (winner != null) {
                            // a team that won is several names
                            if (tableSeats != null)
                                lastField.text(this.playerListText(winner));
                            else
                                lastField.text(playerNameText(winner));
                            var winnerI = $.inArray(winner, $.map(players, function (p) { return tablePlayerName(p); }));
                            if (winner && typeof PlayerMenu !== "undefined")
                                PlayerMenu.bind(lastField.wrapInner("<span></span>").children()[0],
                                    this.menuInfo(winner, winnerI >= 0 ? tablePlayerIds[winnerI] : null),
                                    this.menuActions(winner, winnerI >= 0 ? tablePlayerIds[winnerI] : null));
                        }
                        if (gameId)
                            this.closeReadyModal("game:" + gameId);
                    }

                    row.append(lastField);

                    if (action == "add") {
                        if (status == "WAITING") {
                            $("table.waitingTables", this.tablesDiv)
                                .append(row);
                        } else if (status == "PLAYING") {
                            $("table.playingTables", this.tablesDiv)
                                .append(row);
                        } else if (status == "FINISHED") {
                            $("table.finishedTables", this.tablesDiv)
                                .append(row);
                        }
                    } else if (action == "update") {
                        var existingTable = $(".table" + id, this.tablesDiv);
                        this.adoptClockSpan(existingTable, row);
                        if (status == "WAITING") {
                            if ($(".table" + id, $("table.waitingTables")).length > 0) {
                                existingTable.replaceWith(row);
                            } else {
                                existingTable.remove();
                                $("table.waitingTables", this.tablesDiv)
                                    .append(row);
                            }
                        } else if (status == "PLAYING") {
                            if ($(".table" + id, $("table.playingTables")).length > 0) {
                                existingTable.replaceWith(row);
                            } else {
                                existingTable.remove();
                                $("table.playingTables", this.tablesDiv)
                                    .append(row);
                            }
                        } else if (status == "FINISHED") {
                            if ($(".table" + id, $("table.finishedTables")).length > 0) {
                                existingTable.replaceWith(row);
                            } else {
                                existingTable.remove();
                                $("table.finishedTables", this.tablesDiv)
                                    .append(row);
                            }
                        }

                        this.animateRowUpdate(".table" + id);
                    }

                    if (playing == "true")
                        row.addClass("played");
                    if (table.getAttribute("invitedYou") === "true")
                        row.addClass("invitedYou");
                    var seatOpen = status == "WAITING" && (tableSeats != null ? tableSeats.taken < tableSeats.total : players.length < 2);
                    this.invites.update(id, seatOpen && playing != "true" && table.getAttribute("invitedYou") === "true"
                        ? {host: tableSeats != null ? tableSeats.host : players.length ? tablePlayerName(players[0]) : "", format: formatName, words: tableOptions} : null);
                    if (this.lists != null) {
                        this.lists.describe(row, {status: status, format: formatName, formatCode: table.getAttribute("formatCode"),
                            players: $.map(players, function (p) { return playerNameText(p); }), since: ageAt || 0,
                            mine: playing == "true" && status != "FINISHED", invited: table.getAttribute("invitedYou") === "true",
                            open: seatOpen && TableAccess.mayJoin(table),
                            watchable: status == "PLAYING" && watchable == "true"});
                    }
                } else if (action == "remove") {
                    $(".table" + id, this.tablesDiv).remove();
                    this.invites.update(id, null);
                    if (this.seatsPanel != null)
                        this.seatsPanel.removed(id);
                }
            }

            $(".count", $(".eventHeader.queues")).html("(" + ($("tr", $("table.queues")).length - 1) + ")");
            $(".count", $(".eventHeader.tournaments")).html("(" + ($("tr", $("table.tournaments")).length - 1) + ")");
            $(".count", $(".eventHeader.waitingTables")).html("(" + ($("tr", $("table.waitingTables")).length - 1) + ")");
            $(".count", $(".eventHeader.playingTables")).html("(" + ($("tr", $("table.playingTables")).length - 1) + ")");
            $(".count", $(".eventHeader.finishedTables")).html("(" + ($("tr", $("table.finishedTables")).length - 1) + ")");
            if (this.lists != null)
                this.lists.apply();
            this.showYours();
            this.syncSectionVisibility();
            this.refreshTableAges();
            this.invites.ready();

            var games = root.getElementsByTagName("newGame");
            var started = false;
            if (this.offeredGames == null)
                this.offeredGames = {};
            for (var i=0; i<games.length; i++) {
                var gameId = games[i].getAttribute("id");
                if (gameId == null || this.offeredGames[gameId])
                    continue;
                this.offeredGames[gameId] = true;
                // a minigame against the computer begins because this player has just clicked: nothing to call them for
                started = started || that.gamePage(gameId) === "game.html";
                that.openUnlessShown(gameId);
            }
            if (started) {
                this.playSound("gamestart");
            }
            this.refreshInTournament();

            if (!this.supportedFormatsInitialized) {
                var formats = root.getElementsByTagName("format");
                for (var i = 0; i < formats.length; i++) {
                    var format = formats[i].childNodes[0].nodeValue;
                    var type = formats[i].getAttribute("type");
                    var optionElem = $("<option></option>").val(type).text(format)
                        .attr("data-starting-credits", formats[i].getAttribute("startingCredits"))
                        .attr("data-default-starting-credits", formats[i].getAttribute("defaultStartingCredits"))
                        .attr("data-min-deck-size", formats[i].getAttribute("minDeckSize"))
                        .attr("data-max-deck-size", formats[i].getAttribute("maxDeckSize"))
                        .attr("data-league-format", formats[i].getAttribute("league"))
                        .attr("data-options", formats[i].getAttribute("options") || "");
                    // #116: per-format option availability, defaults and ranges (opt-<id>-...)
                    for (var a = 0; a < formats[i].attributes.length; a++) {
                        var attrName = formats[i].attributes[a].name;
                        if (attrName.indexOf("opt-") === 0)
                            optionElem.attr("data-" + attrName, formats[i].attributes[a].value);
                    }
                    this.supportedFormatsSelect.append(optionElem);
                }
                this.supportedFormatsInitialized = true;
                this.gameOptionsRoot = root;
                if (this.gameOptionsForm != null)
                    this.gameOptionsForm.setRegistry(root);
                if (this.gameOptionsForm != null)
                    this.placePlayersRows();
                if (this.tournamentOptionsForm != null)
                    this.tournamentOptionsForm.setRegistry(root);
                this.updateGameOptions();
                this.updateDeckSize();
                // Mark league-type options via /league list (hall emits both as plain <format>)
                this.tagLeagueFormats();
                this.populateTournamentFormats();
            }

            if (this.supportedFormatsSelect.css("display") == "none")
                this.supportedFormatsSelect.css("display", "");
            if (this.createTableButton.css("display") == "none")
                this.createTableButton.css("display", "");

            setTimeout(function () {
                that.updateHall();
            }, 100);
        }
    }
});

// The hall user list's "Invite to table" calls this when it exists (LOTR Gemp contract C1).
window.gempOpenCasualInvite = function (playerName) {
    var hall = window.hall;
    if (hall == null || typeof hall.openCasualInvite !== "function")
        return false;
    return hall.openCasualInvite(playerName);
};
