var GempSwccgGameUI = Class.extend({
    padding: 1,

    gameUiInitialized:false,
    rightClickListenerAdded:false,

    bottomPlayerId: null,
    bottomPlayerIndex: null,
    replayMode: null,
    spectatorMode: null,

    currentPlayerId: null,
    allPlayerIds: [],

    cardActionDialog: null,
    smallDialog: null,
    gameStateElem: null,
    alertBox: null,
    alertText: null,
    alertTextMsg: null,
    alertButtons: null,
    mouseInAlertBox: false,
    cardInfoDialog: null,
    cardInspector: null,
    // True while the events up to a moment of a replay are put on the table
    replaySeeking: false,

    sideOfTableOpponent: null,
    sideOfTablePlayer: null,

    hand: null,
    sabaccHand: null,
    showSabaccHand: false,
    revealedSabaccHandPlayer: null,
    revealedSabaccHandOpponent: null,
    showRevealedSabaccHands: false,
    darkSabaccHandTotal: null,
    lightSabaccHandTotal: null,
    darkRevealedSabaccHandTotal: null,
    lightRevealedSabaccHandTotal: null,

    extraActionsGroup: null,
    specialGroup: null,
    topOfReserveDeckPlayer: null,
    topOfForcePilePlayer: null,
    topOfUsedPilePlayer: null,
    topOfLostPilePlayer: null,
    topOfDrawnDestinyPlayer: null,
    topOfReserveDeckOpponent: null,
    topOfForcePileOpponent: null,
    frozenAssetsPlayer: null,
    frozenAssetsOpponent: null,
    lastFrozenAssetsLayoutState: null,
    lastLargeCardsLayoutState: "",
    topOfUsedPileOpponent: null,
    topOfLostPileOpponent: null,
    topOfDrawnDestinyOpponent: null,
    extraActionsGroupOpponent: null,

    locationDivs: null,
    locationCardGroups: null,
    playerSideOfLocationGroups: null,
    opponentSideOfLocationGroups: null,
    darkPowerAtLocationDivs: null,
    lightPowerAtLocationDivs: null,
    outOfPlayPileDialogs: null,
    outOfPlayPileGroups: null,

    zoomedInLocationIndex: null,
    clickToZoomLocationDisabled: false,

    battleLocationIndex: null,
    battleGroupDiv: null,
    playerInBattleGroups: null,
    opponentInBattleGroups: null,
    darkBattlePowerDiv: null,
    lightBattlePowerDiv: null,
    darkBattleNumDestinyToPowerDiv: null,
    lightBattleNumDestinyToPowerDiv: null,
    darkBattleNumBattleDestinyDiv: null,
    lightBattleNumBattleDestinyDiv: null,
    darkBattleNumDestinyToAttritionDiv: null,
    lightBattleNumDestinyToAttritionDiv: null,
    darkBattleDamageRemainingDiv: null,
    lightBattleDamageRemainingDiv: null,
    darkBattleAttritionRemainingDiv: null,
    lightBattleAttritionRemainingDiv: null,

    attackLocationIndex: null,
    playerIdAttacking: null,
    playerIdDefending: null,
    attackGroupDiv: null,
    attackingInAttackGroups: null,
    defendingInAttackGroups: null,
    attackingPowerOrFerocityInAttackDiv: null,
    defendingPowerOrFerocityInAttackDiv: null,
    attackingNumDestinyInAttackDiv: null,
    defendingNumDestinyInAttackDiv: null,

    duelOrLightsaberCombatLocationIndex: null,
    duelOrLightsaberCombatGroupDiv: null,
    playerInDuelOrLightsaberCombatGroups: null,
    opponentInDuelOrLightsaberCombatGroups: null,
    darkDuelOrLightsaberCombatTotalDiv: null,
    lightDuelOrLightsaberCombatTotalDiv: null,
    darkDuelOrLightsaberCombatNumDestinyDiv: null,
    lightDuelOrLightsaberCombatNumDestinyDiv: null,

    selectionFunction: null,
    decisionCountdownId: 0,
    decisionTimeoutFunction: null,
    isDecisionDuringYourTurn: false,
    decisionCountdownInProgress: false,
    decisionCountdownReadyToRestart: false,

    chatBoxDiv: null,
    chatBox: null,
    communication: null,
    channelNumber: null,

    settingsAutoAccept: false,
    settingsAlwaysDropDown: false,
    settingsAutoPassYourTurnEnabled: false,
    settingsAutoPassYourTurnCountdown: 5,
    settingsAutoPassOpponentsTurnEnabled: true,
    settingsAutoPassOpponentsTurnCountdown: 2,
    settingsMimicDecisionDelayEnabled: false,
    settingsMimicDecisionDelayTime: 1,
    settingsCardActionsSilent: false,
    animationSpeedValue: 0,

    timerAudioMuted: false,
    timerMuteToggle: null,
    timerAlertRules: [{below: 600, every: 30}, {below: 300, every: 10}, {below: 60, every: 1}],
    timerLastTickSeconds: null,
    decisionTime: 0,
    totalTime: 0,
    decisionLimit: 0,
    lastClockValues: {},
    ownDecisionPending: false,
    outOfGame: false, // conceded or out of time, while others play on
    questionCheckNotNeeded: false,
    gameEnded: false,
    // Play now game (game.html?playNow=1); guestMode when the player has no account (&guest=1)
    playNowMode: false,
    guestMode: false,
    lookCheckMode: false,
    guestStartPage: "guest.html",
    countdownIntervalId: 0,
    decisionLastRemaining: null,

    windowWidth: null,
    windowHeight: null,

    tabPane: null,
    autoZoom: null,

    animations: null,
    
    awaitActionSound: "awaitAction",

    achievementQueue: null,
    achievementSlot: null,
    achievementHoldTimer: null,
    achievementGapTimer: null,
    achievementBusy: false,
    achievementSeq: 0,
    tableAreaTop: null,

    init: function (url, replayMode) {
        this.replayMode = replayMode;
        this.replaySeekAchievement = replayMode && typeof getUrlParam === "function" ? getUrlParam("achievement") : null;
        this.watchMode = !replayMode && getUrlParam("watch") == "1";
        this.watchStarted = false;
        this.playNowMode = !replayMode && getUrlParam("playNow") == "1";
        this.lookCheckMode = !replayMode && getUrlParam("lookcheck") == "1";
        this.guestMode = (this.playNowMode || this.lookCheckMode) && getUrlParam("guest") == "1";
        this.guestStartPage = this.lookCheckMode ? "lookchecks.html" : "guest.html";
        this.achievementQueue = [];
        this.achievementSlot = null;
        this.achievementHoldTimer = null;
        this.achievementGapTimer = null;
        this.achievementBusy = false;
        this.achievementSeq = 0;

        log("ui initialized");
        var that = this;

        this.animations = new GameAnimations(this);

        this.serverBack = this.newServerBack();

        this.communication = new GempSwccgCommunication(url,
            function (xhr, ajaxOptions, thrownError) {
                if (!that.replayMode && thrownError != "abort") {
                    if (xhr != null) {
                        if (xhr.status == 404 && that.playNowMode) {
                            that.chatBox.appendMessage("This game was saved and put away while nobody was playing. <a href='guest.html'>Resume it</a>.", "warningMessage");
                            return;
                        } else if (xhr.status == 401 && that.guestMode) {
                            that.chatBox.appendMessage("This game isn't open in this browser any more. <a href='" + that.guestStartPage + "'>Start a new game</a>.", "warningMessage");
                            return;
                        } else if (xhr.status == 401) {
                            that.chatBox.appendMessage("You are signed out. <a href='" + that.signInHref() + "'>Sign in</a> again to go on.", "warningMessage");
                            return;
                        } else if (that.chatBox._tableClosing) {
                            that.chatBox.sayTableClosed();
                            return;
                        } else if (that.serverBack.failed(xhr.status)) {
                            return;
                        } else if (xhr.status == 404) {
                            that.sayGameGone();
                            return;
                        } else {
                            that.chatBox.appendMessage("There was a problem communicating with the server (" + xhr.status + "), if the game is finished, it has been removed, otherwise you have lost connection to the server.", "warningMessage");
                            that.chatBox.appendMessage("Refresh the page (press F5) to resume the game, or press back on your browser to get back to the Game Hall.", "warningMessage");
                            return;
                        }
                    }
                    if (that.chatBox._tableClosing) {
                        that.chatBox.sayTableClosed();
                        return;
                    }
                    that.chatBox.appendMessage("There was a problem communicating with the server, if the game is finished, it has been removed, otherwise you have lost connection to the server.", "warningMessage");
                    that.chatBox.appendMessage("Refresh the page (press F5) to resume the game, or press back on your browser to get back to the Game Hall.", "warningMessage");
                }
            });

        Card.fitsPictures = true;

        GameAnimations.goOnAfterErrors();
        $.expr.pseudos.cardId = function (obj, index, meta, stack) {
            var cardData = $.data(obj, "card"); // asked for every card on the page, dozens of times a move
            return cardData != null && (cardData.cardId === meta[3] || $.inArray(cardData.cardId, meta[3].split(",")) > -1);
        };

        if (this.replayMode) {
            var replayDiv = $("<div class='replay' style='position:absolute'></div>");
            var slowerBut = $("<button id='slowerButton'>Slower</button>").button({ icons: { primary: 'ui-icon-triangle-1-w' }, text: false });
            var fasterBut = $("<button id='fasterButton'>Faster</button>").button({ icons: { primary: 'ui-icon-triangle-1-e' }, text: false });
            slowerBut.click(
                function () {
                    that.animations.replaySpeed = Math.min(16, that.animations.replaySpeed * 2);
                });
            fasterBut.click(
                function () {
                    that.animations.replaySpeed = Math.max(0.0625, that.animations.replaySpeed / 2);
                });
            replayDiv.append(slowerBut);
            replayDiv.append(fasterBut);
            replayDiv.append("<br/>");

            var replayBut = $("<img id='replayButton' src='https://swccg.com/gemp/play.png' width='64' height='64'>").button();
            replayDiv.append(replayBut);

            $("#main").append(replayDiv);
            replayDiv.css({ "z-index": 1000 });
        }

        if (this.watchMode) {
            var watchPlay = $("<img id='watchPlayButton' class='watch-play' src='https://swccg.com/gemp/play.png' width='64' height='64' alt='Play'>");
            watchPlay.click(function () {
                if (that.watchStarted)
                    return;
                that.watchStarted = true;
                watchPlay.remove();
                that.pumpAchievements();
            });
            $("#main").append(watchPlay);
        }

        this.locationDivs = new Array();
        this.locationCardGroups = new Array();
        this.playerSideOfLocationGroups = new Array();
        this.opponentSideOfLocationGroups = new Array();
        this.darkPowerAtLocationDivs = new Array();
        this.lightPowerAtLocationDivs = new Array();
        this.playerInBattleGroups = new Array();
        this.opponentInBattleGroups = new Array();
        this.attackingInAttackGroups = new Array();
        this.defendingInAttackGroups = new Array();
        this.playerInDuelOrLightsaberCombatGroups = new Array();
        this.opponentInDuelOrLightsaberCombatGroups = new Array();
        this.outOfPlayPileDialogs = {};
        this.outOfPlayPileGroups = {};
        
        this.autoZoom = new AutoZoom("autoZoomInGame");
        this.initializeDialogs();
        this.addBottomLeftTabPane();
    },

    initializeGameUI: function () {

        var that = this;
        
        //The very first time we draw the game state, we don't
        // need to wipe anything out.
        //However, reverts assume that this redraw is happening,
        // as this code is downstream of the "Participant" event,
        // which is the only signal the UI receives that a revert
        // is happening before the game state is re-sent.  
        //We thus specifically exclude the bottom left tabs and
        // all dialogs from destruction, as that's pointless
        // (and also breaks the auto-zoom when its divs get eaten.)
        //TODO: If reverts are reworked to special events, the 
        // wipe and re-draw can be moved there instead of here.
        if(this.gameUiInitialized) {
            $('#main')
                .children('div')
                .not('.replay,#bottomLeftTabs')
                .remove();
            // A battle, duel or sabacc game that goes on is sent again; one that was undone is not
            this.battleLocationIndex = this.attackLocationIndex = this.duelOrLightsaberCombatLocationIndex = null;
            this.battleGroupDiv = this.attackGroupDiv = this.duelOrLightsaberCombatGroupDiv = null;
            this.showSabaccHand = this.showRevealedSabaccHands = false;
            this.zoomedInLocationIndex = null;
        }

        var playerSide = null;
        var opponentSide = null;
        if (that.bottomPlayerIndex == 0) {
            playerSide = "Dark";
            opponentSide = "Light";
        }
        else {
            playerSide = "Light";
            opponentSide = "Dark";
        }

        this.locationDivs = new Array();
        this.locationCardGroups = new Array();
        this.playerSideOfLocationGroups = new Array();
        this.opponentSideOfLocationGroups = new Array();
        this.darkPowerAtLocationDivs = new Array();
        this.lightPowerAtLocationDivs = new Array();
        this.playerInBattleGroups = new Array();
        this.opponentInBattleGroups = new Array();
        this.attackingInAttackGroups = new Array();
        this.defendingInAttackGroups = new Array();
        this.playerInDuelOrLightsaberCombatGroups = new Array();
        this.opponentInDuelOrLightsaberCombatGroups = new Array();
        this.outOfPlayPileDialogs = {};
        this.outOfPlayPileGroups = {};

        for (var i = 0; i < this.allPlayerIds.length; i++) {
            var outOfPlayPileDialog = $("<div></div>").dialog({
                autoOpen: false,
                closeOnEscape: true,
                resizable: true,
                title: "Out of play - " + playerNameText(this.allPlayerIds[i]),
                minHeight: 80,
                minWidth: 200,
                width: 600,
                height: 300
            });
            this.outOfPlayPileDialogs[this.allPlayerIds[i]] = outOfPlayPileDialog;
            this.outOfPlayPileGroups[this.allPlayerIds[i]] = new NormalCardGroup(outOfPlayPileDialog, function (card) {
                return true;
            }, false);

            this.outOfPlayPileGroups[this.allPlayerIds[i]].setBounds(this.padding, this.padding, 580 - 2 * (this.padding), 250 - 2 * (this.padding));

            outOfPlayPileDialog.bind("dialogresize", (function (dialog, index) {
                return function () {
                    that.dialogResize(dialog, that.outOfPlayPileGroups[that.allPlayerIds[index]]);
                }
            })(outOfPlayPileDialog, i));
        }

        this.sideOfTableOpponent = new NormalCardGroup($("#main"), function (card) {
            return ((card.zone == "SIDE_OF_TABLE" || card.zone == "SIDE_OF_TABLE_NOT_IN_PLAY" || card.zone == "SIDE_OF_TABLE_FACE_DOWN_NOT_IN_PLAY") && card.owner != that.bottomPlayerId);
        });

        this.sideOfTablePlayer = new NormalCardGroup($("#main"), function (card) {
            return ((card.zone == "SIDE_OF_TABLE" || card.zone == "SIDE_OF_TABLE_FACE_DOWN" || card.zone == "SIDE_OF_TABLE_FACE_DOWN_NOT_IN_PLAY") && card.owner == that.bottomPlayerId);
        });

        this.revealedSabaccHandOpponent = new NormalCardGroup($("#main"), function (card) {
            return (card.zone == "REVEALED_SABACC_HAND" && card.owner != that.bottomPlayerId);
        });

        this.revealedSabaccHandPlayer = new NormalCardGroup($("#main"), function (card) {
            return (card.zone == "REVEALED_SABACC_HAND" && card.owner == that.bottomPlayerId);
        });
        this.darkRevealedSabaccHandTotal = $("<div class='sabaccTotalDiv'></div>");
        $("#main").append(this.darkRevealedSabaccHandTotal);
        this.lightRevealedSabaccHandTotal = $("<div class='sabaccTotalDiv'></div>");
        $("#main").append(this.lightRevealedSabaccHandTotal);

        this.topOfReserveDeckPlayer = new CardPileGroup($("#main"), function (card, cardDiv) {
            return that.pileGroupBelongs(card, card.zone == "TOP_OF_RESERVE_DECK" && card.owner == that.bottomPlayerId, "top" + playerSide + "ReserveDeck", cardDiv);
        });

        this.topOfForcePilePlayer = new CardPileGroup($("#main"), function (card, cardDiv) {
            return that.forcePileGroupBelongs(card, card.owner == that.bottomPlayerId, "top" + playerSide + "ForcePile", cardDiv);
        });

        this.frozenAssetsPlayer = new CardPileGroup($("#main"), function (card, cardDiv) {
            return that.frozenAssetsGroupBelongs(card, card.owner == that.bottomPlayerId, "frozenAssets" + playerSide, cardDiv);
        });

        this.topOfUsedPilePlayer = new CardPileGroup($("#main"), function (card, cardDiv) {
            return that.pileGroupBelongs(card, card.zone == "TOP_OF_USED_PILE" && card.owner == that.bottomPlayerId, "top" + playerSide + "UsedPile", cardDiv);
        });

        this.topOfLostPilePlayer = new CardPileGroup($("#main"), function (card, cardDiv) {
            return that.pileGroupBelongs(card, card.zone == "TOP_OF_LOST_PILE" && card.owner == that.bottomPlayerId, "top" + playerSide + "LostPile", cardDiv);
        });

        this.topOfDrawnDestinyPlayer = new CardPileGroup($("#main"), function (card, cardDiv) {
            return that.pileGroupBelongs(card, card.zone == "TOP_OF_UNRESOLVED_DESTINY_DRAW" && card.owner == that.bottomPlayerId, "top" + playerSide + "DrawnDestiny", cardDiv);
        });

        this.topOfReserveDeckOpponent = new CardPileGroup($("#main"), function (card, cardDiv) {
            return that.pileGroupBelongs(card, card.zone == "TOP_OF_RESERVE_DECK" && card.owner != that.bottomPlayerId, "top" + opponentSide + "ReserveDeck", cardDiv);
        });

        this.topOfForcePileOpponent = new CardPileGroup($("#main"), function (card, cardDiv) {
            return that.forcePileGroupBelongs(card, card.owner != that.bottomPlayerId, "top" + opponentSide + "ForcePile", cardDiv);
        });

        this.frozenAssetsOpponent = new CardPileGroup($("#main"), function (card, cardDiv) {
            return that.frozenAssetsGroupBelongs(card, card.owner != that.bottomPlayerId, "frozenAssets" + opponentSide, cardDiv);
        });

        this.topOfUsedPileOpponent = new CardPileGroup($("#main"), function (card, cardDiv) {
            return that.pileGroupBelongs(card, card.zone == "TOP_OF_USED_PILE" && card.owner != that.bottomPlayerId, "top" + opponentSide + "UsedPile", cardDiv);
        });

        this.topOfLostPileOpponent = new CardPileGroup($("#main"), function (card, cardDiv) {
            return that.pileGroupBelongs(card, card.zone == "TOP_OF_LOST_PILE" && card.owner != that.bottomPlayerId, "top" + opponentSide + "LostPile", cardDiv);
        });

        this.topOfDrawnDestinyOpponent = new CardPileGroup($("#main"), function (card, cardDiv) {
            return that.pileGroupBelongs(card, card.zone == "TOP_OF_UNRESOLVED_DESTINY_DRAW" && card.owner != that.bottomPlayerId, "top" + opponentSide + "DrawnDestiny", cardDiv);
        });

        this.extraActionsGroup = new CardPileGroup($("#main"), function (card) {
            return (card.zone == "EXTRA");
        }, true);

        this.darkSabaccHandTotal = $("<div class='sabaccTotalDiv'></div>");
        this.lightSabaccHandTotal = $("<div class='sabaccTotalDiv'></div>");

        if (!this.spectatorMode) {
            this.hand = new NormalCardGroup($("#main"), function (card) {
                return (card.zone == "HAND" && (!that.allHandsMode || card.owner == that.bottomPlayerId));
            });
            // All hands: the other player's hand, face up, along the top of the table
            this.otherHand = !this.allHandsMode ? null : new NormalCardGroup($("#main"), function (card) {
                return (card.zone == "HAND" && card.owner != that.bottomPlayerId);
            });
            this.sabaccHand = new NormalCardGroup($("#main"), function (card) {
                return (card.zone == "SABACC_HAND");
            });
            $("#main").append(this.darkSabaccHandTotal);
            $("#main").append(this.lightSabaccHandTotal);
        }

        this.extraActionsGroupOpponent = new CardPileGroup($("#main"), function (card) {
            return (card.zone == "EXTRA_OPPONENT");
        }, true);

        this.specialGroup = new NormalCardGroup(this.cardActionDialog, function (card) {
            return (card.zone == "SPECIAL");
        }, false);
        this.specialGroup.setBounds(this.padding, this.padding, 580 - 2 * (this.padding), 250 - 2 * (this.padding));

        this.gameStateElem = $("<div class='ui-widget-content'></div>");
        this.gameStateElem.css({ "border-radius": "0px" });

        for (var i = 0; i < this.allPlayerIds.length; i++) {
            var handClass = null;
            var sabaccHandClass = null;
            var outOfPlayClass = null;
            var forceGenerationClass = null;
            var raceTotalClass = null;
            var politicsTotalClass = null;
            if (i == 0) {
                handClass = "darkHandsize";
                sabaccHandClass = "darkSabaccHandsize";
                outOfPlayClass = "darkOutOfPlayPileSize";
                forceGenerationClass = "darkForceGeneration";
                raceTotalClass = "darkRaceTotal";
                politicsTotalClass = "darkPoliticsTotal"
            }
            else {
                handClass = "lightHandsize";
                sabaccHandClass = "lightSabaccHandsize";
                outOfPlayClass = "lightOutOfPlayPileSize";
                forceGenerationClass = "lightForceGeneration";
                raceTotalClass = "lightRaceTotal";
                politicsTotalClass = "lightPoliticsTotal"
            }

            this.gameStateElem.append("<div class='player'>" + (i + 1) + ". " + $("<div/>").text(playerNameText(this.allPlayerIds[i])).html() + "<div id='clock" + i + "' class='clock'></div><div class='phase'></div>"
                + "<div class='playerStats'><div id='hand" + i + "' class='" + handClass + "'></div><div id='sabaccHand" + i + "' class='" + sabaccHandClass + "'></div><div id='showStats" + i + "' class='showStats'></div><div id='outOfPlay" + i + "' class='" + outOfPlayClass + "'></div><div id='forceGeneration" + i + "' class='" + forceGenerationClass + "'></div><div id='politicsTotal" + i + "' class='" + politicsTotalClass + "'></div><div id='raceTotal" + i + "' class='" + raceTotalClass + "'></div></div></div>");
        }
        this.gameStateElem.append("<div id='clock-1' class='decisionClock'></div>");
        if (this.playNowMode)
            $(".clock, .decisionClock", this.gameStateElem).hide(); // bot games have no timers

        $("#main").append(this.gameStateElem);
        this.initializeTimerUI();

        //        for (var i = 0; i < this.allPlayerIds.length; i++) {
        //            var showBut = $("<div class='slimButton'>+</div>").button().click(
        //                    (function (playerIndex) {
        //                        return function () {
        //                            $(".player").each(
        //                                    function (index) {
        //                                        if (index == playerIndex) {
        //                                            if ($(this).hasClass("opened")) {
        //                                                $(this).removeClass("opened");
        //                                                $("#outOfPlay" + playerIndex).css({display:"none"});
        //                                                $("#forceGeneration" + playerIndex).css({display:"none"});
        //                                            } else {
        //                                                $(this).addClass("opened");
        //                                                $("#outOfPlay" + playerIndex).css({display:"table-cell"});
        //                                                $("#forceGeneration" + playerIndex).css({display:"table-cell"});
        //                                            }
        //                                        }
        //                                    });
        //                        };
        //                    })(i));
        //
        //            $("#showStats" + i).append(showBut);
        //        }

        for (var i = 0; i < this.allPlayerIds.length; i++) {
            $("#outOfPlay" + i).addClass("clickable").click(
                (function (index) {
                    return function () {
                        openSizeDialog(that.outOfPlayPileDialogs[that.allPlayerIds[index]]);
                    };
                })(i)).attr({role: "button", tabindex: "0", "aria-label": "Cards out of play, " + playerNameText(this.allPlayerIds[i])}).keydown(function (event) {
                    if (event.which === 13)
                        $(this).click();
                });
        }

        if (!this.spectatorMode) {
            this.alertBox = $("<div class='ui-widget-content'></div>");
            this.alertBox.css({ "border-radius": "0px" });
            this.alertBox.mouseenter(
                function (event) {
                    that.mouseInAlertBox = true;
                    if (!that.decisionCountdownInProgress && that.decisionCountdownReadyToRestart) {
                        that.startDecisionCountdown(that.isDecisionDuringYourTurn, that.decisionTimeoutFunction);
                    }
                }).mouseleave(
                    function () {
                        that.mouseInAlertBox = false;
                        if (that.decisionCountdownInProgress) {
                            that.suspendDecisionCountdown();
                        }
                    });

            this.alertText = $("<div></div>");
            this.alertText.css({ position: "absolute", left: "0px", top: "0px", width: "100%", height: "50px", scroll: "auto" });

            this.alertButtons = $("<div class='alertButtons'></div>");
            this.alertButtons.css({ position: "absolute", left: "0px", bottom: "20px", width: "100%", height: "30px", scroll: "auto" });

            this.alertBox.append(this.alertText);
            this.alertBox.append(this.alertButtons);

            $("#main").append(this.alertBox);
        }

        var dragFunc = function (event) {
            return that.dragContinuesCardFunction(event);
        };

        $('body').unbind('click');
        $("body").click(
            function (event) {
                return that.clickCardFunction(event);
            });
        
        if (!this.rightClickListenerAdded) {
            $("body")[0].addEventListener("contextmenu",
                function (event) {
                    if(!that.clickCardFunction(event))
                    {
                        event.preventDefault();
                        return false;
                    }
                    return true;
                });
            this.rightClickListenerAdded = true;
        }

        $('body').unbind('mouseover');
        $("body").mouseover(
            function (event) {
                return that.autoZoom.handleMouseOver(event.originalEvent, 
                   that.dragCardId != null, that.cardInfoDialog.isOpen());
            });

        $('body').unbind('mouseout');
        $("body").mouseout(
            function (event) {
                return that.autoZoom.handleMouseOut(event.originalEvent);
            });

        $('body').unbind('keydown');
        $("body").keydown(
            function (event) {
                return that.autoZoom.handleKeyDown(event.originalEvent);
            });

        $('body').unbind('keyup');
        $("body").keyup(
            function (event) {
                return that.autoZoom.handleKeyUp(event.originalEvent);
            });

        $('body').unbind('mousedown');
        $("body").mousedown(
            function (event) {
                that.autoZoom.handleMouseDown(event.originalEvent);

                $("body").bind("mousemove", dragFunc);
                return that.dragStartCardFunction(event);
            });
        $('body').unbind('mouseup');
        $("body").mouseup(
            function (event) {
                $("body").unbind("mousemove", dragFunc);
                return that.dragStopCardFunction(event);
            });

        this.reloadMutedObserverState();

        ClassicSeats.begin(this); // more than two players (table/classicSeats.js)
        this.gameUiInitialized = true;
    },

    getReorganizableCardGroupForCardData: function (cardData) {
        var seatGroup = this.classicSeats ? this.classicSeats.groupOf(cardData) : null;
        if (seatGroup != null)
            return seatGroup;

        for (var i = 0; i < this.locationCardGroups.length; i++) {
            if (this.locationCardGroups[i].cardBelongs(cardData)) {
                return this.locationCardGroups[i];
            }
        }
        for (var i = 0; i < this.playerSideOfLocationGroups.length; i++) {
            if (this.playerSideOfLocationGroups[i].cardBelongs(cardData)) {
                return this.playerSideOfLocationGroups[i];
            }
        }
        for (var i = 0; i < this.opponentSideOfLocationGroups.length; i++) {
            if (this.opponentSideOfLocationGroups[i].cardBelongs(cardData)) {
                return this.opponentSideOfLocationGroups[i];
            }
        }
        for (var i = 0; i < this.playerInBattleGroups.length; i++) {
            if (this.playerInBattleGroups[i].cardBelongs(cardData)) {
                return this.playerInBattleGroups[i];
            }
        }
        for (var i = 0; i < this.opponentInBattleGroups.length; i++) {
            if (this.opponentInBattleGroups[i].cardBelongs(cardData)) {
                return this.opponentInBattleGroups[i];
            }
        }
        for (var i = 0; i < this.attackingInAttackGroups.length; i++) {
            if (this.attackingInAttackGroups[i].cardBelongs(cardData)) {
                return this.attackingInAttackGroups[i];
            }
        }
        for (var i = 0; i < this.defendingInAttackGroups.length; i++) {
            if (this.defendingInAttackGroups[i].cardBelongs(cardData)) {
                return this.defendingInAttackGroups[i];
            }
        }
        for (var i = 0; i < this.playerInDuelOrLightsaberCombatGroups.length; i++) {
            if (this.playerInDuelOrLightsaberCombatGroups[i].cardBelongs(cardData)) {
                return this.playerInDuelOrLightsaberCombatGroups[i];
            }
        }
        for (var i = 0; i < this.opponentInDuelOrLightsaberCombatGroups.length; i++) {
            if (this.opponentInDuelOrLightsaberCombatGroups[i].cardBelongs(cardData)) {
                return this.opponentInDuelOrLightsaberCombatGroups[i];
            }
        }
        if (this.sideOfTablePlayer.cardBelongs(cardData)) {
            return this.sideOfTablePlayer;
        }
        if (this.sideOfTableOpponent.cardBelongs(cardData)) {
            return this.sideOfTableOpponent;
        }
        if (this.topOfReserveDeckPlayer.cardBelongs(cardData)) {
            return this.topOfReserveDeckPlayer;
        }
        if (this.topOfForcePilePlayer.cardBelongs(cardData)) {
            return this.topOfForcePilePlayer;
        }
        if (this.topOfUsedPilePlayer.cardBelongs(cardData)) {
            return this.topOfUsedPilePlayer;
        }
        if (this.topOfLostPilePlayer.cardBelongs(cardData)) {
            return this.topOfLostPilePlayer;
        }
        if (this.topOfDrawnDestinyPlayer.cardBelongs(cardData)) {
            return this.topOfDrawnDestinyPlayer;
        }
        if (this.topOfReserveDeckOpponent.cardBelongs(cardData)) {
            return this.topOfReserveDeckOpponent;
        }
        if (this.topOfForcePileOpponent.cardBelongs(cardData)) {
            return this.topOfForcePileOpponent;
        }
        if (this.topOfUsedPileOpponent.cardBelongs(cardData)) {
            return this.topOfUsedPileOpponent;
        }
        if (this.topOfLostPileOpponent.cardBelongs(cardData)) {
            return this.topOfLostPileOpponent;
        }
        if (this.topOfDrawnDestinyOpponent.cardBelongs(cardData)) {
            return this.topOfDrawnDestinyOpponent;
        }
        if (this.hand != null) {
            if (this.hand.cardBelongs(cardData)) {
                return this.hand;
            }
        }
        if (this.otherHand != null && this.otherHand.cardBelongs(cardData)) {
            return this.otherHand;
        }
        if (this.sabaccHand != null) {
            if (this.sabaccHand.cardBelongs(cardData)) {
                return this.hand;
            }
        }
        if (this.revealedSabaccHandPlayer.cardBelongs(cardData)) {
            return this.revealedSabaccHandPlayer;
        }
        if (this.revealedSabaccHandOpponent.cardBelongs(cardData)) {
            return this.revealedSabaccHandOpponent;
        }

        return null;
    },

    /**
     * Marks the pile count of a card as that of this pile, or as not. A group testing every card on the page passes the
     * card's own element: finding it again by id searches the whole page, once per card for each of the twelve pile
     * groups (#1458). For the same reason without jQuery, and nothing is written that is so already.
     */
    pileGroupBelongs: function (card, belongs, countClass, knownCardDiv) {
        var cardDivs = knownCardDiv || $(".card:cardId(" + card.cardId + ")");
        for (var i = 0; i < cardDivs.length; i++) {
            for (var part = cardDivs[i].firstElementChild; part != null; part = part.nextElementSibling) {
                if (part.classList.contains("cardPileCount") && part.classList.contains(countClass) != belongs)
                    part.classList.toggle(countClass, belongs);
            }
        }
        return belongs;
    },

    /**
     * Force Pile slot membership. Frozen Pile cards are never in it: Frozen Assets has its own pile group
     * beside the Force Pile, and frozen Force stays hidden.
     */
    forcePileGroupBelongs: function (card, isThisSide, countClass, knownCardDiv) {
        return this.pileGroupBelongs(card, card.zone == "TOP_OF_FORCE_PILE" && isThisSide, countClass, knownCardDiv);
    },

    frozenAssetsGroupBelongs: function (card, isThisSide, countClass, knownCardDiv) {
        var belongs = card.zone == "TOP_OF_FROZEN_PILE" && isThisSide && this.isFaceUpFrozenAssets(card);
        if (belongs)
            (knownCardDiv || $(".card:cardId(" + card.cardId + ")")).show();
        return this.pileGroupBelongs(card, belongs, countClass, knownCardDiv);
    },

    /** The first card on the page for which test(data) is true, as {elem, data}, or null. */
    findCard: function (test) {
        var cards = CardGroup.cardsIn($(document.body));
        for (var i = 0; i < cards.length; i++)
            if (cards[i].data != null && test(cards[i].data))
                return cards[i];
        return null;
    },

    hasFrozenAssets: function (owner) {
        var that = this;
        return this.findCard(function (card) {
            return card.zone == "TOP_OF_FROZEN_PILE" && card.owner == owner && that.isFaceUpFrozenAssets(card);
        }) != null;
    },

    /** Where a large card (~) lies, so that its line of the table is higher: S my side of the table, O the opponent's, H my hand. */
    largeCardsLayoutState: function () {
        if (!Card.anyLarge || !this.gameUiInitialized)
            return "";
        var holdsLarge = function (group) {
            return group != null && group.getCardElems().some(function (elem) { return NormalCardGroup.isLarge(elem.data("card")); });
        };
        return (holdsLarge(this.sideOfTablePlayer) ? "S" : "") + (holdsLarge(this.sideOfTableOpponent) ? "O" : "") + (holdsLarge(this.hand) ? "H" : "");
    },

    frozenAssetsLayoutState: function () {
        var opponentId = null;
        for (var i = 0; i < this.allPlayerIds.length; i++) {
            if (this.allPlayerIds[i] != this.bottomPlayerId) {
                opponentId = this.allPlayerIds[i];
            }
        }
        return (this.hasFrozenAssets(this.bottomPlayerId) ? "P" : "") + (this.hasFrozenAssets(opponentId) ? "O" : "");
    },

    hasTopOfForcePile: function (owner) {
        return this.findTopOfForcePileDiv(owner) != null;
    },

    isFaceUpFrozenAssets: function (card) {
        return card != null && card.bareBlueprint == "5_23";
    },

    findTopOfForcePileDiv: function (owner) {
        var found = this.findCard(function (card) { return card.zone == "TOP_OF_FORCE_PILE" && card.owner == owner; });
        return found == null ? null : found.elem;
    },

    /**
     * Frozen Assets has its own slot left of the Force Pile. When it comes or goes, the Force Pile column widens or
     * narrows, so the whole UI is laid out again.
     */
    layoutFrozenAssetsBeside: function () {
        if (this.frozenAssetsPlayer == null) {
            return;
        }
        if (this.frozenAssetsLayoutState() != this.lastFrozenAssetsLayoutState) {
            this.layoutUI(false);
            return;
        }
        this.frozenAssetsPlayer.layoutCards();
        this.frozenAssetsOpponent.layoutCards();
        this.stackFrozenAssetsUnderForcePile();
        this.animations.updateFrozenAssetsLabels();
    },

    stackFrozenAssetsUnderForcePile: function () {
        var that = this;
        CardGroup.cardsIn($(document.body)).forEach(function (card) {
            var cardData = card.data;
            if (cardData == null || cardData.zone != "TOP_OF_FROZEN_PILE" || !that.isFaceUpFrozenAssets(cardData)) {
                return;
            }
            var topDiv = that.findTopOfForcePileDiv(cardData.owner);
            if (topDiv == null) {
                return;
            }
            var zIndex = parseInt(topDiv.css("zIndex"), 10) || 0;
            if (zIndex < 1) {
                zIndex = 1;
                topDiv.css({zIndex: zIndex});
            }
            card.elem.css({zIndex: zIndex - 1});
        });
    },

    layoutGroupWithCard: function (cardId) {
        if (this.largeCardsLayoutState() != this.lastLargeCardsLayoutState) {
            this.layoutUI(false);
            return;
        }
        this.layoutGroupWithCardOnly(cardId);
        this.layoutFrozenAssetsBeside();
    },

    layoutGroupWithCardOnly: function (cardId) {
        var cardData = $(".card:cardId(" + cardId + ")").data("card");
        if (this.classicSeats && this.classicSeats.layoutWith(cardData))
            return;

        for (var i = 0; i < this.locationCardGroups.length; i++) {
            if (this.locationCardGroups[i].cardBelongs(cardData)) {
                this.locationCardGroups[i].layoutCards();
                return;
            }
        }
        for (var i = 0; i < this.playerSideOfLocationGroups.length; i++) {
            if (this.playerSideOfLocationGroups[i].cardBelongs(cardData)) {
                this.playerSideOfLocationGroups[i].layoutCards();
                return;
            }
        }
        for (var i = 0; i < this.opponentSideOfLocationGroups.length; i++) {
            if (this.opponentSideOfLocationGroups[i].cardBelongs(cardData)) {
                this.opponentSideOfLocationGroups[i].layoutCards();
                return;
            }
        }
        for (var i = 0; i < this.playerInBattleGroups.length; i++) {
            if (this.playerInBattleGroups[i].cardBelongs(cardData)) {
                this.playerInBattleGroups[i].layoutCards();
                return;
            }
        }
        for (var i = 0; i < this.opponentInBattleGroups.length; i++) {
            if (this.opponentInBattleGroups[i].cardBelongs(cardData)) {
                this.opponentInBattleGroups[i].layoutCards();
                return;
            }
        }
        for (var i = 0; i < this.attackingInAttackGroups.length; i++) {
            if (this.attackingInAttackGroups[i].cardBelongs(cardData)) {
                this.attackingInAttackGroups[i].layoutCards();
                return;
            }
        }
        for (var i = 0; i < this.defendingInAttackGroups.length; i++) {
            if (this.defendingInAttackGroups[i].cardBelongs(cardData)) {
                this.defendingInAttackGroups[i].layoutCards();
                return;
            }
        }
        for (var i = 0; i < this.playerInDuelOrLightsaberCombatGroups.length; i++) {
            if (this.playerInDuelOrLightsaberCombatGroups[i].cardBelongs(cardData)) {
                this.playerInDuelOrLightsaberCombatGroups[i].layoutCards();
                return;
            }
        }
        for (var i = 0; i < this.opponentInDuelOrLightsaberCombatGroups.length; i++) {
            if (this.opponentInDuelOrLightsaberCombatGroups[i].cardBelongs(cardData)) {
                this.opponentInDuelOrLightsaberCombatGroups[i].layoutCards();
                return;
            }
        }
        if (this.sideOfTablePlayer.cardBelongs(cardData)) {
            this.sideOfTablePlayer.layoutCards();
            return;
        }
        if (this.sideOfTableOpponent.cardBelongs(cardData)) {
            this.sideOfTableOpponent.layoutCards();
            return;
        }
        if (this.topOfReserveDeckPlayer.cardBelongs(cardData)) {
            this.topOfReserveDeckPlayer.layoutCards();
            return;
        }
        if (this.topOfForcePilePlayer.cardBelongs(cardData)) {
            this.topOfForcePilePlayer.layoutCards();
            return;
        }
        if (this.topOfUsedPilePlayer.cardBelongs(cardData)) {
            this.topOfUsedPilePlayer.layoutCards();
            return;
        }
        if (this.topOfLostPilePlayer.cardBelongs(cardData)) {
            this.topOfLostPilePlayer.layoutCards();
            return;
        }
        if (this.topOfDrawnDestinyPlayer.cardBelongs(cardData)) {
            this.topOfDrawnDestinyPlayer.layoutCards();
            return;
        }
        if (this.topOfReserveDeckOpponent.cardBelongs(cardData)) {
            this.topOfReserveDeckOpponent.layoutCards();
            return;
        }
        if (this.topOfForcePileOpponent.cardBelongs(cardData)) {
            this.topOfForcePileOpponent.layoutCards();
            return;
        }
        if (this.topOfUsedPileOpponent.cardBelongs(cardData)) {
            this.topOfUsedPileOpponent.layoutCards();
            return;
        }
        if (this.topOfLostPileOpponent.cardBelongs(cardData)) {
            this.topOfLostPileOpponent.layoutCards();
            return;
        }
        if (this.topOfDrawnDestinyOpponent.cardBelongs(cardData)) {
            this.topOfDrawnDestinyOpponent.layoutCards();
            return;
        }
        if (this.hand != null) {
            if (this.hand.cardBelongs(cardData)) {
                this.hand.layoutCards();
                return;
            }
        }
        if (this.otherHand != null && this.otherHand.cardBelongs(cardData)) {
            this.otherHand.layoutCards();
            return;
        }
        if (this.sabaccHand != null) {
            if (this.sabaccHand.cardBelongs(cardData)) {
                this.sabaccHand.layoutCards();
                return;
            }
        }
        if (this.revealedSabaccHandPlayer.cardBelongs(cardData)) {
            this.revealedSabaccHandPlayer.layoutCards();
            return;
        }
        if (this.revealedSabaccHandOpponent.cardBelongs(cardData)) {
            this.revealedSabaccHandOpponent.layoutCards();
            return;
        }

        this.layoutUI(false);
    },

    addBottomLeftTabPane: function () {
        var that = this;
        this.loadTimerSettings();
        var tabsLabels = "<li><a href='#chatBox' class='slimTab'>Chat</a></li>";
        var tabsBodies = "<div id='chatBox' class='slimPanel'></div>";

        //if (!this.spectatorMode && !this.replayMode) {
            tabsLabels += "<li><a href='#settingsBox' class='slimTab'>Settings</a></li><li><a href='#gameOptionsBox' class='slimTab'>Options</a></li>";
            tabsBodies += "<div id='settingsBox' class='slimPanel'></div><div id='gameOptionsBox' class='slimPanel'></div>";
        //}
        if (!this.replayMode) {
            tabsLabels += "<li><a href='#playersInRoomBox' class='slimTab'>Players</a></li>";
            tabsBodies += "<div id='playersInRoomBox' class='slimPanel'></div>";
        }
        
        tabsLabels += "<li id='auto-zoom-li'></li>";
        
        var tabsStr = "<div id='bottomLeftTabs' style='border-radius: 0px'><ul>" + tabsLabels + "</ul>" + tabsBodies + "</div>";

        this.tabPane = $(tabsStr).tabs();
        
        $("#main").append(this.tabPane);

        if (this.autoZoom.autoZoomToggle != null) {
            $("<span>Auto-zoom: </span>").appendTo("#auto-zoom-li");
            this.autoZoom.autoZoomToggle.appendTo("#auto-zoom-li");
        }
        $("<span class='timer-control'> Timer: </span>").appendTo("#auto-zoom-li");
        $("<button type='button' id='timer-mute-toggle' class='timer-control' title='Mute timer sounds'>Mute timer sounds</button>").appendTo("#auto-zoom-li");

        this.renderGameRulesButton();
        this.chatBoxDiv = $("#chatBox");

        /*
         * Set the game background.
         * Try to load the game background from the cookie so the background choice persists across games.
         */
        var gameBackgroundSettingCookie = $.cookie("gameBackgroundSetting");
        console.log("Previous background set in cookie: "+gameBackgroundSettingCookie);

        var darkHiveSelected="";
        var darkHyperspeedSelected="";
        var hyperRouteSelected="";
        var blackSelected="";
        var darkGraySelected="";
        var GraySelected="";
        var lightGraySelected="";
        var systemsSelected="";

        /*
         * If the game background cookie was not previously set, use the default darkHive.
         * If the cookie WAS set previously, then set that value to "selected" in the select list.
         * When a new option is selected, the gameBackgroundSettingChange function will 
         * unload the previously set CSS and load the new CSS by name.
         * To add a new background theme, set the name in the list below,
         * then create a CSS file in the css/game directory that matches that name.
         */
        if ((gameBackgroundSettingCookie == "darkHive") || (gameBackgroundSettingCookie == "") || (gameBackgroundSettingCookie == null)) { darkHiveSelected="selected"; }
        if (gameBackgroundSettingCookie == "darkHyperspeed") { darkHyperspeedSelected="selected"; }
        if (gameBackgroundSettingCookie == "hyperRoute")     { hyperRouteSelected="selected"; }
        if (gameBackgroundSettingCookie == "black")          { blackSelected="selected"; }
        if (gameBackgroundSettingCookie == "darkGray")       { darkGraySelected="selected"; }
        if (gameBackgroundSettingCookie == "gray")           { GraySelected="selected"; }
        if (gameBackgroundSettingCookie == "lightGray")      { lightGraySelected="selected"; }
        if (gameBackgroundSettingCookie == "systems")        { systemsSelected="selected"; }

        var backgroundSettingsToAppend = "";
        backgroundSettingsToAppend = backgroundSettingsToAppend + "<br /><label for='gameBackgroundSetting'>Background: </label><select name='gameBackgroundSetting' id='gameBackgroundSetting' onchange='gameBackgroundSettingChange();'>";
        backgroundSettingsToAppend = backgroundSettingsToAppend + "<option value='darkHive' "+darkHiveSelected+">Dark Hive</option>";
        backgroundSettingsToAppend = backgroundSettingsToAppend + "<option value='darkHyperspeed' "+darkHyperspeedSelected+">Dark Hyperspeed</option>";
        backgroundSettingsToAppend = backgroundSettingsToAppend + "<option value='hyperRoute' "+hyperRouteSelected+">Hyper Route</option>";
        backgroundSettingsToAppend = backgroundSettingsToAppend + "<option value='black' "+blackSelected+">Black</option>";
        backgroundSettingsToAppend = backgroundSettingsToAppend + "<option value='darkGray' "+darkGraySelected+">Dark Gray</option>";
        backgroundSettingsToAppend = backgroundSettingsToAppend + "<option value='Gray' "+GraySelected+">Gray</option>";
        backgroundSettingsToAppend = backgroundSettingsToAppend + "<option value='lightGray' "+lightGraySelected+">Light Gray</option>";
        backgroundSettingsToAppend = backgroundSettingsToAppend + "<option value='systems' "+systemsSelected+">Systems</option>";
        backgroundSettingsToAppend = backgroundSettingsToAppend + "</select><br /><br />";
        $("#settingsBox").append(backgroundSettingsToAppend);
        if (window.GempHotkeys)
            $("#settingsBox").prepend(GempHotkeys.button());
        gameBackgroundSettingChange();

        var foilSettings = "<label for='foilPresentation'>Foil presentation: </label><select id='foilPresentation'>";
        foilSettings += "<option value='static'>Static layer</option>";
        foilSettings += "<option value='animated'>Animated layer</option>";
        foilSettings += "<option value='none'>None</option></select><br /><br />";
        $("#settingsBox").append(foilSettings);
        $("#foilPresentation").val(Card.getFoilPresentation());
        Card.applyFoilPresentation();
        $("#foilPresentation").bind("change", function () {
            saveToCookie("foilPresentation", "" + $("#foilPresentation").val());
            Card.applyFoilPresentation();
            that.persistGameSettings();
        });

        $("#settingsBox").append("<div class='setting-row'><label for='animation-slider'>Animation speed</label><div id='animation-slider'></div></div>");
        var animSpeed = parseInt(loadFromCookie("animation-speed", "0"), 10);
        if (isNaN(animSpeed))
            animSpeed = 0;
        that.animationSpeedValue = animSpeed;
        that.animations.replaySpeed = Math.pow(2, -1 * animSpeed);
        $("#animation-slider").slider({
            min: -4,
            max: 4,
            range: "min",
            value: animSpeed,
            slide: function (event, ui) {
                that.animationSpeedValue = ui.value;
                that.animations.replaySpeed = Math.pow(2, -1 * ui.value);
                saveToCookie("animation-speed", ui.value);
            },
            change: function (event, ui) {
                that.animationSpeedValue = ui.value;
                that.animations.replaySpeed = Math.pow(2, -1 * ui.value);
                $(ui.handle).attr("aria-valuenow", ui.value);
                that.persistGameSettings();
            }
        });
        $("#animation-slider .ui-slider-handle").attr({role: "slider", "aria-label": "Animation speed", "aria-valuemin": -4, "aria-valuemax": 4, "aria-valuenow": animSpeed});


        if (!this.spectatorMode && !this.replayMode) {

            //
            // Auto-pass (during your turn)
            //
            $("#settingsBox").append("<input id='autoPassYourTurnEnabled' type='checkbox' value='' /><label for='autoPassYourTurnEnabled'>Enable auto-pass during your turn</label><br /><div class='indentedSetting'><input id='autoPassYourTurnCountdown' type='number' min = '1' max='10' value='5'/><label id='autoPassYourTurnCountdownLabel' for='autoPassYourTurnCountdown'>&nbsp;seconds</label></div><br />");

            var autoPassYourTurnEnabledCookie = $.cookie("autoPassYourTurnEnabled");
            if (autoPassYourTurnEnabledCookie != null && autoPassYourTurnEnabledCookie == "true") {
                $("#autoPassYourTurnEnabled").prop("checked", true);
                this.settingsAutoPassYourTurnEnabled = true;
            }
            else {
                $("#autoPassYourTurnEnabled").prop("checked", false);
                this.settingsAutoPassYourTurnEnabled = false;
            }
            $.cookie("autoPassYourTurnEnabled", "" + this.settingsAutoPassYourTurnEnabled, { expires: 365 });

            $("#autoPassYourTurnEnabled").bind("change", function () {
                var selected = $("#autoPassYourTurnEnabled").prop("checked");
                that.settingsAutoPassYourTurnEnabled = selected;
                $("#autoPassYourTurnCountdown").prop("hidden", !that.settingsAutoPassYourTurnEnabled);
                $("#autoPassYourTurnCountdownLabel").prop("hidden", !that.settingsAutoPassYourTurnEnabled);
                that.persistGameSettings();
            });

            $("#autoPassYourTurnCountdown").prop("hidden", !this.settingsAutoPassYourTurnEnabled);
            $("#autoPassYourTurnCountdownLabel").prop("hidden", !this.settingsAutoPassYourTurnEnabled);

            var autoPassYourTurnCountdownCookie = $.cookie("autoPassYourTurnCountdown");
            if (autoPassYourTurnCountdownCookie == null || !(autoPassYourTurnCountdownCookie >= 1 && autoPassYourTurnCountdownCookie <= 10)) {
                $("#autoPassYourTurnCountdown").prop("value", 5);
            }
            else {
                $("#autoPassYourTurnCountdown").prop("value", autoPassYourTurnCountdownCookie);
            }
            var autoPassYourTurnCountdown = $("#autoPassYourTurnCountdown").prop("value");
            if (!(autoPassYourTurnCountdown >= 1 && autoPassYourTurnCountdown <= 10)) {
                this.settingsAutoPassYourTurnCountdown = 5;
            }
            else {
                this.settingsAutoPassYourTurnCountdown = autoPassYourTurnCountdown;
            }
            $.cookie("autoPassYourTurnCountdown", "" + this.settingsAutoPassYourTurnCountdown, { expires: 365 });

            $("#autoPassYourTurnCountdown").bind("change", function () {
                var autoPassYourTurnCountdown = $("#autoPassYourTurnCountdown").prop("value");
                if (!(autoPassYourTurnCountdown >= 1 && autoPassYourTurnCountdown <= 10)) {
                    that.settingsAutoPassYourTurnCountdown = 5;
                }
                else {
                    that.settingsAutoPassYourTurnCountdown = autoPassYourTurnCountdown;
                }
                that.persistGameSettings();
            });

            //
            // Auto-pass (during opponents turn)
            //
            $("#settingsBox").append("<input id='autoPassOpponentsTurnEnabled' type='checkbox' value='selected' /><label for='autoPassOpponentsTurnEnabled'>Enable auto-pass during opponent's turn</label><br /><div class='indentedSetting'><input id='autoPassOpponentsTurnCountdown' type='number' min = '1' max='10' value='5'/><label id='autoPassOpponentsTurnCountdownLabel' for='autoPassOpponentsTurnCountdown'>&nbsp;seconds</label></div><br />");

            var autoPassOpponentsTurnEnabledCookie = $.cookie("autoPassOpponentsTurnEnabled");
            if (autoPassOpponentsTurnEnabledCookie == null || autoPassOpponentsTurnEnabledCookie == "true") {
                $("#autoPassOpponentsTurnEnabled").prop("checked", true);
                this.settingsAutoPassOpponentsTurnEnabled = true;
            }
            else {
                $("#autoPassOpponentsTurnEnabled").prop("checked", false);
                this.settingsAutoPassOpponentsTurnEnabled = false;
            }
            $.cookie("autoPassOpponentsTurnEnabled", "" + this.settingsAutoPassOpponentsTurnEnabled, { expires: 365 });

            $("#autoPassOpponentsTurnEnabled").bind("change", function () {
                var selected = $("#autoPassOpponentsTurnEnabled").prop("checked");
                that.settingsAutoPassOpponentsTurnEnabled = selected;
                $("#autoPassOpponentsTurnCountdown").prop("hidden", !that.settingsAutoPassOpponentsTurnEnabled);
                $("#autoPassOpponentsTurnCountdownLabel").prop("hidden", !that.settingsAutoPassOpponentsTurnEnabled);
                that.persistGameSettings();
            });

            $("#autoPassOpponentsTurnCountdown").prop("hidden", !this.settingsAutoPassOpponentsTurnEnabled);
            $("#autoPassOpponentsTurnCountdownLabel").prop("hidden", !this.settingsAutoPassOpponentsTurnEnabled);

            var autoPassOpponentsTurnCountdownCookie = $.cookie("autoPassOpponentsTurnCountdown");
            if (autoPassOpponentsTurnCountdownCookie == null || !(autoPassOpponentsTurnCountdownCookie >= 1 && autoPassOpponentsTurnCountdownCookie <= 10)) {
                $("#autoPassOpponentsTurnCountdown").prop("value", 5);
            }
            else {
                $("#autoPassOpponentsTurnCountdown").prop("value", autoPassOpponentsTurnCountdownCookie);
            }
            var autoPassOpponentsTurnCountdown = $("#autoPassOpponentsTurnCountdown").prop("value");
            if (!(autoPassOpponentsTurnCountdown >= 1 && autoPassOpponentsTurnCountdown <= 10)) {
                this.settingsAutoPassOpponentsTurnCountdown = 2;
            }
            else {
                this.settingsAutoPassOpponentsTurnCountdown = autoPassOpponentsTurnCountdown;
            }
            $.cookie("autoPassOpponentsTurnCountdown", "" + this.settingsAutoPassOpponentsTurnCountdown, { expires: 365 });

            $("#autoPassOpponentsTurnCountdown").bind("change", function () {
                var autoPassOpponentsTurnCountdown = $("#autoPassOpponentsTurnCountdown").prop("value");
                if (!(autoPassOpponentsTurnCountdown >= 1 && autoPassOpponentsTurnCountdown <= 10)) {
                    that.settingsAutoPassOpponentsTurnCountdown = 5;
                }
                else {
                    that.settingsAutoPassOpponentsTurnCountdown = autoPassOpponentsTurnCountdown;
                }
                that.persistGameSettings();
            });

            //
            // Mimic decision delay (when no actions)
            //
            $("#settingsBox").append("<input id='mimicDecisionDelayEnabled' type='checkbox' value='selected' /><label for='mimicDecisionDelayEnabled'>Enable mimic decision delay</label><br /><div class='indentedSetting'><input id='mimicDecisionDelayTime' type='number' min = '1' max='10' value='2'/><label id='mimicDecisionDelayTimeLabel' for='mimicDecisionDelayTime'>&nbsp;seconds</label></div><br />");

            var mimicDecisionDelayEnabledCookie = $.cookie("mimicDecisionDelayEnabled");
            if (mimicDecisionDelayEnabledCookie == null || mimicDecisionDelayEnabledCookie == "false") {
                $("#mimicDecisionDelayEnabled").prop("checked", false);
                this.settingsMimicDecisionDelayEnabled = false;
            }
            else {
                $("#mimicDecisionDelayEnabled").prop("checked", true);
                this.settingsMimicDecisionDelayEnabled = true;
            }
            $.cookie("mimicDecisionDelayEnabled", "" + this.settingsMimicDecisionDelayEnabled, { expires: 365 });

            $("#mimicDecisionDelayEnabled").bind("change", function () {
                var selected = $("#mimicDecisionDelayEnabled").prop("checked");
                that.settingsMimicDecisionDelayEnabled = selected;
                $("#mimicDecisionDelayTime").prop("hidden", !that.settingsMimicDecisionDelayEnabled);
                $("#mimicDecisionDelayTimeLabel").prop("hidden", !that.settingsMimicDecisionDelayEnabled);
                that.persistGameSettings();
            });

            $("#mimicDecisionDelayTime").prop("hidden", !this.settingsMimicDecisionDelayEnabled);
            $("#mimicDecisionDelayTimeLabel").prop("hidden", !this.settingsMimicDecisionDelayEnabled);

            var mimicDecisionDelayTimeCookie = $.cookie("mimicDecisionDelayTime");
            if (mimicDecisionDelayTimeCookie == null || !(mimicDecisionDelayTimeCookie >= 1 && mimicDecisionDelayTimeCookie <= 5)) {
                $("#mimicDecisionDelayTime").prop("value", 1);
            }
            else {
                $("#mimicDecisionDelayTime").prop("value", mimicDecisionDelayTimeCookie);
            }
            var mimicDecisionDelayTime = $("#mimicDecisionDelayTime").prop("value");
            if (!(mimicDecisionDelayTime >= 1 && mimicDecisionDelayTime <= 2)) {
                this.settingsMimicDecisionDelayTime = 1;
            }
            else {
                this.settingsMimicDecisionDelayTime = mimicDecisionDelayTime;
            }
            $.cookie("mimicDecisionDelayTime", "" + this.settingsMimicDecisionDelayTime, { expires: 365 });

            $("#mimicDecisionDelayTime").bind("change", function () {
                var mimicDecisionDelayTime = $("#mimicDecisionDelayTime").prop("value");
                if (!(mimicDecisionDelayTime >= 1 && mimicDecisionDelayTime <= 2)) {
                    that.settingsMimicDecisionDelayTime = 1;
                }
                else {
                    that.settingsMimicDecisionDelayTime = mimicDecisionDelayTime;
                }
                that.persistGameSettings();
            });

            //
            // Auto-accept
            //
            $("#settingsBox").append("<input id='autoAccept' type='checkbox' value='selected' /><label for='autoAccept'>Auto-accept after selecting action or card</label><br />");

            var autoAccept = $.cookie("autoAccept");
            if (autoAccept == "true" || autoAccept == null) {
                $("#autoAccept").prop("checked", true);
                this.settingsAutoAccept = true;
            }

            $("#autoAccept").bind("change", function () {
                var selected = $("#autoAccept").prop("checked");
                that.settingsAutoAccept = selected;
                that.persistGameSettings();
            });

            //
            // Always drop-down
            //
            $("#settingsBox").append("<input id='alwaysDropDown' type='checkbox' value='selected' /><label for='alwaysDropDown'>Always display drop-down in answer selection</label><br />");

            var alwaysDropDown = $.cookie("alwaysDropDown");
            if (alwaysDropDown == "true") {
                $("#alwaysDropDown").prop("checked", true);
                this.settingsAlwaysDropDown = true;
            }


            $("#alwaysDropDown").bind("change", function () {
                var selected = $("#alwaysDropDown").prop("checked");
                that.settingsAlwaysDropDown = selected;
                that.persistGameSettings();
            });


            //
            // Silent card actions
            //
            $("#settingsBox").append("<input id='cardActionsSilent' type='checkbox' value='selected' /><label for='cardActionsSilent'>Do not highlight cards with eligible actions</label><br />");

            var cardActionsSilent = $.cookie("cardActionsSilent");
            if (cardActionsSilent == "true") {
                $("#cardActionsSilent").prop("checked", true);
                this.settingsCardActionsSilent = true;
            }

            $("#cardActionsSilent").bind("change", function () {
                var selected = $("#cardActionsSilent").prop("checked");
                that.settingsCardActionsSilent = selected;
                that.persistGameSettings();
            });

            var timerAlertHtml = "<div id='timerAlertSettings' class='timer-control'><div>Timer alert sound intervals</div>";
            timerAlertHtml += "<div class='timerAlertRule'>Below <input class='timerAlertBelow' type='number' min='0' max='999' /> min, every <input class='timerAlertEvery' type='number' min='0' max='600' /> s</div>";
            timerAlertHtml += "<div class='timerAlertRule'>Below <input class='timerAlertBelow' type='number' min='0' max='999' /> min, every <input class='timerAlertEvery' type='number' min='0' max='600' /> s</div>";
            timerAlertHtml += "<div class='timerAlertRule'>Below <input class='timerAlertBelow' type='number' min='0' max='999' /> min, every <input class='timerAlertEvery' type='number' min='0' max='600' /> s</div>";
            timerAlertHtml += "<div class='timerAlertHint'>(0 seconds disables a row)</div></div>";
            $("#settingsBox").append(timerAlertHtml);

            //$("#settingsBox").append("<br />Phases to auto-pass if no actions to perform<br />");
            //$("#settingsBox").append("<input id='autoPassACTIVATE' type='checkbox' value='selected' /><label for='autoPassACTIVATE'>Activate</label> ");
            //$("#settingsBox").append("<input id='autoPassCONTROL' type='checkbox' value='selected' /><label for='autoPassCONTROL'>Control</label> ");
            //$("#settingsBox").append("<input id='autoPassDEPLOY' type='checkbox' value='selected' /><label for='autoPassDEPLOY'>Deploy</label> ");
            //$("#settingsBox").append("<input id='autoPassBATTLE' type='checkbox' value='selected' /><label for='autoPassBATTLE'>Battle</label> ");
            //$("#settingsBox").append("<input id='autoPassMOVE' type='checkbox' value='selected' /><label for='autoPassMOVE'>Move</label> ");
            //$("#settingsBox").append("<input id='autoPassDRAW' type='checkbox' value='selected' /><label for='autoPassDRAW'>Draw</label> ");

            //var autoPassPhases = $.cookie("autoPassPhases");
            //if (autoPassPhases == null)
            //    autoPassPhases = "ACTIVATE0CONTROL0DEPLOY0BATTLE0MOVE0DRAW";

            //var passPhasesArr = autoPassPhases.split("0");
            //for (var i = 0; i < passPhasesArr.length; i++) {
            //    $("#autoPass" + passPhasesArr[i]).prop("checked", true);
            //}

            //$("#autoPassACTIVATE,#autoPassCONTROL,#autoPassDEPLOY,#autoPassBATTLE,#autoPassMOVE,#autoPassDRAW").bind("change", function () {
            //    var newAutoPassPhases = "";
            //    if ($("#autoPassACTIVATE").prop("checked"))
            //        newAutoPassPhases += "0ACTIVATE";
            //    if ($("#autoPassCONTROL").prop("checked"))
            //        newAutoPassPhases += "0CONTROL";
            //    if ($("#autoPassDEPLOY").prop("checked"))
            //        newAutoPassPhases += "0DEPLOY";
            //    if ($("#autoPassBATTLE").prop("checked"))
            //        newAutoPassPhases += "0BATTLE";
            //    if ($("#autoPassMOVE").prop("checked"))
            //        newAutoPassPhases += "0MOVE";
            //    if ($("#autoPassDRAW").prop("checked"))
            //        newAutoPassPhases += "0DRAW";
            //
            //    if (newAutoPassPhases.length > 0)
            //        newAutoPassPhases = newAutoPassPhases.substr(1);
            //    $.cookie("autoPassPhases", newAutoPassPhases, { expires:365 });
            //});
        }

        var playerListener = function (players, infos) {
            if (!this.replayMode) {
                var box = $("#playersInRoomBox").empty();
                for (var i = 0; i < players.length; i++) {
                    var entry = $("<div class='playerInRoom'></div>").html(chatListEntryHtml(players[i]));
                    // #264 AC6: a click shows the player menu (name, Player ID and Copy; Guest or Bot without an id)
                    if (infos && infos[i] && typeof PlayerMenu !== "undefined")
                        PlayerMenu.bind(entry[0], (function (info) { return function () { return info; }; })(infos[i]));
                    box.append(entry);
                }
                $("a[href='#playersInRoomBox']").html("Players(" + players.length + ")");
            }
        };

        var chatRoomName = (this.replayMode ? null : ("Game" + getUrlParam("gameId")));
        this.chatBox = new ChatBoxUI(chatRoomName, $("#chatBox"), this.communication.url, false, playerListener, false, true, this.allPlayerIds, false);
        this.chatBox.chatUpdateInterval = 3000;

        if (this.guestMode && this.chatBox.chatTalkDiv != null) {
            // Guests read the chat (spectators can coach them) but can't write in it.
            this.chatBox.chatTalkDiv.hide();
            if (!this.lookCheckMode)
                this.chatBox.appendMessage("Spectators can give you tips here. <a href='index.html' target='_blank'>Create an account</a> to chat back.", "systemMessage");
        }

        if (this.playNowMode && !this.spectatorMode) {
            this.addPlayNowOptions();
        } else if (!this.spectatorMode && !this.replayMode && !this.guestMode) {
            $("#gameOptionsBox").append("<button id='concedeGame'>Concede game</button><br/>");
            $("#concedeGame").button().click(
                function () {
                    that.concedeGame();
                });
            $("#gameOptionsBox").append("<button id='cancelGame'>Request game cancel</button><br/>");
            $("#gameOptionsBox").append("<br/>");
            $("#cancelGame").button().click(
                function () {
                    that.communication.cancel();
                });
            $("#gameOptionsBox").append("<button id='gameTimerExtend30Min'>Request game timer +30min</button><br/>");
            $("#gameTimerExtend30Min").button().click(
                function () {
                    that.communication.extendGameTimer(30);
                });
            $("#gameOptionsBox").append("<button id='disableActionTimer'>Request action timer disabled</button><br/>");
            $("#disableActionTimer").button().click(
                function () {
                    that.communication.disableActionTimer();
                });

            // Mute / Un-mute chat
            $("#gameOptionsBox").append("<br/>");
            $("#gameOptionsBox").append("<button id='muteObserversBtn'>Mute Observers</button>");
            $("#muteObserversBtn").button().click(
                function () {
                    that.toggleMuteObservers(true);
                });
            $("#gameOptionsBox").append("<button id='unmuteObserversBtn'>Unmute Observers</button>");
            $("#unmuteObserversBtn").button().click(
                function () {
                    that.toggleMuteObservers(false);
                });
        }
        this.persistGameSettings();
    },

    /** After a game for more than two players: a table with the same people, bots, decks and rules. The hall opens its seats. */
    playAgain: function () {
        var that = this;
        var refused = function (message) { that.showErrorDialog("Play again", message, false, false, true); };
        var failed = function () { refused("The server did not answer. Try again, or open a table in the hall."); };
        this.communication.playAgain(getUrlParam("gameId"), function (xml) {
            var root = xml != null ? xml.documentElement : null;
            var tableId = root != null ? root.getAttribute("tableId") : null;
            if (tableId)
                location.href = GEMP_UI_ROOT + "hall.html?seats=" + encodeURIComponent(tableId);
            else
                refused(root != null && root.getAttribute("message") || "That did not work. Open a table in the hall.");
        }, {"0": failed, "400": failed, "401": failed, "403": failed, "404": failed, "500": failed, "502": failed, "503": failed});
    },

    /** With more than two seats partners and opponents play on, so a misclick is asked about first. */
    concedeGame: function () {
        var that = this;
        var concede = function () {
            that.communication.concede(that.gameErrorMap(), function () {
                that.leaveQuestion(that.allPlayerIds.length > 2);
            });
        };
        if (this.allPlayerIds.length <= 2) {
            concede();
            return;
        }
        $("<div></div>").text("Concede this game? You are out, and the others play on.").dialog({
            title: "Concede",
            modal: true,
            resizable: false,
            width: 340,
            buttons: {
                "Concede": function () {
                    $(this).dialog("close");
                    concede();
                },
                "Keep playing": function () {
                    $(this).dialog("close");
                }
            },
            close: function () {
                $(this).remove();
            }
        });
    },

    /**
     * The question on the page is not open any more, although this player did not answer it: they conceded, ran out of
     * time, or the game ended. Takes it off the page and goes on receiving events; while a question is open the page
     * does not ask for them, so what happened since is still to come, in its order. After the events that are on their
     * way to the page, which can hold the question itself.
     * @param out the others play on without this player: nothing is asked any more
     */
    leaveQuestion: function (out) {
        var that = this;
        $("#main").queue(function (next) {
            if (out) {
                that.outOfGame = true;
                $("#concedeGame, #cancelGame, #gameTimerExtend30Min, #disableActionTimer").hide();
            }
            // No question: it was just answered, or the page is receiving events already
            if (that.ownDecisionPending && that.pendingDecisionId != null) {
                that.pendingDecisionId = null;
                that.ownDecisionPending = false;
                that.stopDecisionCountdown();
                that.stopAnimatingTitle();
                that.stopTimerTick();
                that.cleanupDecision();
                $("#arbitraryChoice").html("");
                $(".contextMenu").remove();
                that.clickToZoomLocationDisabled = false;
                that.layoutUI(false);
                that.updateGameState();
            }
            next();
        });
    },

    /**
     * Every 10 seconds while a question is open: does the server still wait for it? An opponent can concede or run out of
     * time meanwhile. Alone against a bot nothing can end it, and the first answer says not to ask again.
     */
    checkQuestion: function () {
        var that = this;
        var question = this.pendingDecisionId;
        if (!this.ownDecisionPending || question == null || this.questionCheckNotNeeded)
            return;
        this.communication.getQuestionStatus(function (xml) {
            var status = xml == null ? null : xml.documentElement;
            // Anything but a clear answer about the question that is still on the page changes nothing
            if (status == null || status.tagName != "status" || status.getAttribute("question") == null || that.pendingDecisionId !== question)
                return;
            if (status.getAttribute("again") == "false")
                that.questionCheckNotNeeded = true;
            if (status.getAttribute("question") != String(question))
                that.leaveQuestion(status.getAttribute("in") == "false" && that.allPlayerIds.length > 2);
        });
    },

    /** Play now games have no timers and nobody to ask for a cancel: just Concede and the chat mute. */
    addPlayNowOptions: function () {
        var that = this;
        $("#gameOptionsBox").append("<button id='concedeGame'>Concede game</button><br/><br/>");
        $("#concedeGame").button().click(
            function () {
                that.concedeGame();
            });
        $("#gameOptionsBox").append("<button id='muteObserversBtn'>Mute spectators</button>");
        $("#muteObserversBtn").button().click(
            function () {
                that.toggleMuteObservers(true);
                PlayNow.mute(getUrlParam("gameId"), true);
            });
        $("#gameOptionsBox").append("<button id='unmuteObserversBtn'>Unmute spectators</button>");
        $("#unmuteObserversBtn").button().click(
            function () {
                that.toggleMuteObservers(false);
                PlayNow.mute(getUrlParam("gameId"), false);
            });
    },

    toggleMuteObservers: function (muteObservers) {

        var mutedObserverGameString = this.getMutedObserverGameString();

        // We mute / un-mute observers by adding a parent class
        // which displays/hides observers messages based on the setting
        if (muteObservers) {
            $('#chatBox').addClass("muteObservers");
            $('#gameOptionsBox').addClass("muteObservers");
        } else {
            $('#chatBox').removeClass("muteObservers");
            $('#gameOptionsBox').removeClass("muteObservers");
            mutedObserverGameString = "";
        }

        // Store the fact that we muted (or unmuted) a game (if local-storage available on this browser)
        if (localStorage) {
            localStorage.setItem("lastMutedObserversGame", mutedObserverGameString);
        }
    },

    reloadMutedObserverState: function () {

        // Load the last-muted-game from local storage
        var currentGameMutedState = this.getMutedObserverGameString();
        if (localStorage) {

            var lastMutedGameString = localStorage.getItem("lastMutedObserversGame");
            var shouldMuteObserversThisGame = false;

            // If the last-muted-observers-game is the same as THIS game, then auto-mute observers
            // This allow us to auto-re-mute the observers if the user does a "refresh" of the browser
            if (lastMutedGameString == currentGameMutedState) {
                shouldMuteObserversThisGame = true;
            }
            this.toggleMuteObservers(shouldMuteObserversThisGame);
        }
    },

    getMutedObserverGameString: function () {

        // Build a string containing the Date and game ID:
        // ex: 2018-03-25_GameId=335

        var date = new Date();
        var day = date.getDate();
        var month = date.getMonth();
        var year = date.getFullYear();

        var dateAndGameString = year + "-" + month + "-" + day + "_GameId=" + getUrlParam("gameId");
        return dateAndGameString;
    },

    clickCardFunction: function (event) {
        this.suspendDecisionCountdown();

        var tar = $(event.target);
        // The wiki link in the card popup: returning false below would close the popup and stop the link from opening
        if (tar.closest(".card-wiki-link a").length > 0)
            return true;

        if (tar.hasClass("cardHint")) {
            var blueprintId = tar.attr("value");
            var testingText = tar.attr("data-testingText");
            var backSideTestingText = tar.attr("data-backSideTestingText");
            var horizontal = tar.attr("data-horizontal");
            var card = new Card(blueprintId, testingText, backSideTestingText, horizontal, "SPECIAL", "hint", "");
            this.displayCardInfo(card);
            event.stopPropagation();
            return false;
        }

        // The details are for reading; a click anywhere else closes them
        if (this.cardInfoDialog.isOpen() && tar.closest(".card-info-detailed #cardEffects").length > 0)
            return true;

        if (!this.successfulDrag && this.cardInfoDialog.isOpen()) {
            this.cardInfoDialog.mouseUp();
            event.stopPropagation();
            return false;
        }

        if (tar.hasClass("actionArea")) {
            var selectedCardElem = tar.closest(".card");
            if (!this.successfulDrag) {
                if (event.which > 1) {
                    var rcCard = selectedCardElem.data("card");
                    // Right-click Examine for face-down stacks the owner may examine (client-only; no server action/log)
                    if (rcCard && rcCard.canExamineFaceDown && rcCard.canExamineFaceDown()) {
                        this.createExamineContextMenu(event, rcCard);
                    } else {
                        this.displayCardInfo(rcCard);
                    }
                } else if (event.shiftKey) {
                    this.displayCardInfo(selectedCardElem.data("card"));
                } else if ((selectedCardElem.hasClass("selectableCard") || selectedCardElem.hasClass("selectedCard") || selectedCardElem.hasClass("actionableCard") || selectedCardElem.hasClass("actionableCardSilent")) && !this.replayMode && this.selectionFunction)
                    this.selectionFunction(selectedCardElem.data("card").cardId, event);
                event.stopPropagation();
            }
            return false;
        }

        if (!this.clickToZoomLocationDisabled && tar.hasClass("locationDiv")) {
            var locationIndex = tar.data("locationIndex");
            if (this.zoomedInLocationIndex == locationIndex) {
                this.zoomedInLocationIndex = null;
            }
            else {
                this.zoomedInLocationIndex = locationIndex;
            }
            event.stopPropagation();
            this.layoutUI(false);
            return false;
        }

        return true;
    },

    dragCardId: null,
    dragCardIndex: null,
    draggedCardIndex: null,
    dragStartX: null,
    dragStartY: null,
    successfulDrag: null,
    draggingHorizontaly: false,

    dragStartCardFunction: function (event) {
        this.successfulDrag = false;
        var tar = $(event.target);
        if (tar.hasClass("actionArea")) {
            var selectedCardElem = tar.closest(".card");
            if (event.which == 1) {
                var cardData = selectedCardElem.data("card");
                if (cardData) {
                    this.dragCardId = cardData.cardId;
                    this.dragStartX = event.clientX;
                    this.dragStartY = event.clientY;
                    return false;
                }
            }
        }
        return true;
    },

    dragContinuesCardFunction: function (event) {
        if (this.dragCardId != null) {
            if (!this.draggingHorizontaly && Math.abs(this.dragStartX - event.clientX) >= 20) {
                var cardElems = $(".card:cardId(" + this.dragCardId + ")");
                if (cardElems.length > 0) {
                    var cardElem = cardElems[0];
                    var cardData = $(cardElem).data("card");
                    this.draggingHorizontaly = true;
                    var cardGroup = this.getReorganizableCardGroupForCardData(cardData);
                    if (cardGroup != null) {
                        var cardsInGroup = cardGroup.getCardElems();
                        for (var i = 0; i < cardsInGroup.length; i++)
                            if (cardsInGroup[i].data("card").cardId == this.dragCardId) {
                                this.dragCardIndex = i;
                                this.draggedCardIndex = i;
                                break;
                            }
                    }
                }
            }
            if (this.draggingHorizontaly && this.dragCardId != null && this.dragCardIndex != null) {
                var cardElems = $(".card:cardId(" + this.dragCardId + ")");
                if (cardElems.length > 0) {
                    var cardElem = $(cardElems[0]);
                    var cardData = cardElem.data("card");
                    var cardGroup = this.getReorganizableCardGroupForCardData(cardData);
                    if (cardGroup != null) {
                        var cardsInGroup = cardGroup.getCardElems();
                        var width = cardElem.width();
                        var currentIndex;
                        if (event.clientX < this.dragStartX)
                            currentIndex = this.dragCardIndex - Math.floor((this.dragStartX - event.clientX) / width);
                        else
                            currentIndex = this.dragCardIndex + Math.floor((event.clientX - this.dragStartX) / width);

                        if (currentIndex < 0)
                            currentIndex = 0;
                        if (currentIndex >= cardsInGroup.length)
                            currentIndex = cardsInGroup.length - 1;

                        var cardIdAtIndex = $(cardsInGroup[currentIndex]).data("card").cardId;
                        if (cardIdAtIndex != this.dragCardId) {
                            //                            var sizeListeners = $(cardElem).data("sizeListeners");
                            if (currentIndex < this.draggedCardIndex)
                                $(".card:cardId(" + cardIdAtIndex + ")").before($(".card:cardId(" + this.dragCardId + ")"));
                            else
                                $(".card:cardId(" + cardIdAtIndex + ")").after($(".card:cardId(" + this.dragCardId + ")"));
                            //                            $(cardElem).data("card", cardData);
                            //                            $(cardElem).data("sizeListeners", sizeListeners);
                            cardGroup.layoutCards();
                            this.draggedCardIndex = currentIndex;
                        }
                    }
                }
            }
        }
    },

    dragStopCardFunction: function (event) {
        if (this.dragCardId != null) {
            if (this.dragStartY - event.clientY >= 20 && !this.draggingHorizontaly) {
                var cardElems = $(".card:cardId(" + this.dragCardId + ")");
                if (cardElems.length > 0) {
                    this.displayCardInfo($(cardElems[0]).data("card"));
                    this.successfulDrag = true;
                }
            }
            this.dragCardId = null;
            this.dragCardIndex = null;
            this.draggedCardIndex = null;
            this.dragStartX = null;
            this.dragStartY = null;
            this.draggingHorizontaly = false;
            return false;
        }
        return true;
    },

    displayCardInfo: function (card) {
        this.cardInspector.show(card);
    },

    /** Whether the server can say more about this card than its id does: a card of this game that the player sees the front of. */
    hasCardState: function (card) {
        var cardId = String(card.cardId);
        var hiddenFaceDown = card.zone == "STACKED_FACE_DOWN" && !(card.canExamineFaceDown && card.canExamineFaceDown());
        return cardId != "hint" && cardId.substring(0, 4) != "temp" && !hiddenFaceDown && !(this.replayMode && /^-1_/.test(card.bareBlueprint));
    },

    /** In a replay: what was written down about the card at this moment, or what the table shows. */
    replayCardState: function (card, callback) {
        var info = this.replay && this.replay.infoOf(card);
        if (info) {
            callback(info);
            return;
        }
        var all = $(".card").map(function () { return $(this).data("card"); }).get();
        var facts = this.replayFacts = this.replayFacts || new CardFacts(GEMP_SERVER, function () {});
        var idOf = function (c) { return CardDetailsPanel.idOf(c).replace(/[\^*~]/g, ""); };
        var tell = function () {
            callback(ReplayControls.describe(card, all, function (c) { var known = facts.get(idOf(c)); return known && known.title; }));
        };
        var ids = all.map(idOf);
        if (ids.every(function (id) { return facts.asked[id] || !/^\d+_\d+/.test(id); })) {
            tell();
            return;
        }
        facts.changed = tell;
        facts.want(ids);
    },

    /** What the player has to press to answer the question of the moment, if there is one. */
    decisionElements: function () {
        if (this.replayMode || this.pendingDecisionId == null)
            return [];
        var elements = [this.alertBox && this.alertBox[0], this.smallDialog.closest(".ui-dialog")[0], this.cardActionDialog.closest(".ui-dialog")[0]];
        elements = elements.concat($(".nt-whom").get()); // the new table's own question: which player
        return elements.filter(function (element) {
            return element && element.offsetWidth > 0 && window.getComputedStyle(element).visibility !== "hidden";
        });
    },

    /** For a screen reader: a new question is said, and the window that asks it has it as its name. */
    tellQuestion: function (text) {
        var words = $("<textarea></textarea>").html(String(text || "").replace(/<[^>]*>/g, " ")).val().replace(/\s+/g, " ").trim();
        if (this.questionSaid == null)
            this.questionSaid = $("<div class='onlySaid' role='status'></div>").appendTo("body");
        this.questionSaid.text(words);
        $.each([this.smallDialog, this.cardActionDialog], function (i, dialog) {
            if (dialog != null)
                dialog.closest(".ui-dialog").removeAttr("aria-labelledby").attr("aria-label", words || "Question");
        });
        // Where the page is larger than the window, a new question comes into sight once it is drawn
        var that = this;
        clearTimeout(this.questionShown);
        this.questionShown = setTimeout(function () {
            var larger = $("body").hasClass("new-table") ? $("body").hasClass("nt-low") : that.windowWidth > window.innerWidth || that.windowHeight > window.innerHeight;
            var asks = larger ? that.decisionElements().pop() : null;
            if (asks)
                asks.scrollIntoView({block: "nearest", inline: "nearest"});
        }, 100);
    },

    initializeDialogs: function () {
        this.smallDialog = $("<div></div>")
            .dialog({
                autoOpen: false,
                closeOnEscape: false,
                resizable: true,
                width: 425,
                height: 275
            });

        this.cardActionDialog = $("<div></div>")
            .dialog({
                autoOpen: false,
                closeOnEscape: false,
                titleHtml: true,
                resizable: true,
                width: 600,
                height: 400
            });

        var that = this;

        this.cardActionDialog.bind("dialogresize", function () {
            that.arbitraryDialogResize();
        });

        $(".ui-dialog-titlebar-close").hide();

        this.cardInfoDialog = new CardInfoDialog(window.innerWidth, window.innerHeight);
        this.cardInspector = new CardDetailsPanel(this.cardInfoDialog, {
            load: function (blueprintId, callback, failed) {
                that.communication.getInspectedCard(blueprintId, !that.replayMode, callback, {
                    "0": failed, "400": failed, "401": failed, "403": failed, "404": failed, "500": failed, "502": failed, "503": failed, "504": failed
                });
            },
            hasState: function (card) {
                return that.hasCardState(card);
            },
            loadState: function (card, callback) {
                if (that.replayMode)
                    that.replayCardState(card, callback);
                else
                    that.getCardModifiersFunction(card.cardId, callback);
            },
            feedback: function () {
                return {ui: that};
            },
            keepClear: function () {
                return that.decisionElements();
            }
        });
        // The new table has its own holding: there it also moves cards
        CardAccess.installHold($("body")[0], "#main .card, .ui-dialog .card", function (cardElem) {
            if (cardElem.data("card"))
                that.displayCardInfo(cardElem.data("card"));
        });
    },

    windowResized: function () {
        this.animations.windowResized();
        this.cardInspector.arrange();
    },

    // Performs the layout of the UI for the game.
    // sizeChanged is set to true if the size of the window was changed, otherwise false
    layoutUI: function (sizeChanged) {
        // On the way to a moment of a replay nobody sees the table; it is laid out once, there
        if (this.replaySeeking && !sizeChanged)
            return;
        var that = this;
        CardGroup.inOnePass(function () { that.layoutWholeUI(sizeChanged); });
    },

    // About as wide as a site
    NARROWEST_LOCATION: 92,

    /**
     * How wide each location is, as a part of the usual width; null when they are all the same. Up to three times as wide
     * for a crowded one; what it gets the others give, and none of them less than its cards need.
     */
    locationShares: function (isZoomedIn, usual) {
        var most = {}, shares = [], sum = 0, count = 0, crowded = false;
        CardGroup.cardsIn($("#main")).forEach(function (card) {
            if (card.data && card.data.zone === "AT_LOCATION") {
                var side = card.data.locationIndex + " " + card.data.owner;
                most[side] = (most[side] || 0) + 1;
            }
        });
        for (var i = 0; i < this.locationDivs.length; i++) {
            if (isZoomedIn(i)) {
                shares.push(1);
                continue;
            }
            var cards = Math.max.apply(null, this.allPlayerIds.map(function (id) { return most[i + " " + id] || 0; }));
            shares.push(cards > TableCardGroup.CROWDED ? Math.min(3, cards / TableCardGroup.CROWDED) : 1);
            crowded = crowded || shares[i] > 1;
            sum += shares[i];
            count++;
        }
        if (!crowded || count < 2 || usual <= this.NARROWEST_LOCATION)
            return null;
        // Each has the narrowest width, and its share of the rest
        var least = this.NARROWEST_LOCATION / usual;
        return shares.map(function (share, i) {
            return isZoomedIn(i) ? 1 : least + (1 - least) * share * count / sum;
        });
    },

    layoutWholeUI: function (sizeChanged) {
        var width = $(window).width();
        var height = $(window).height();

        if (sizeChanged) {
            // In a small window, or a page made much larger, the table keeps its least size (game.css) and the page scrolls
            width = Math.max(width, $("#main").width() || 0);
            height = Math.max(height, $("#main").height() || 0);
            this.windowWidth = width;
            this.windowHeight = height;
        } else {
            width = this.windowWidth;
            height = this.windowHeight;
        }

        var BORDER_PADDING = 2;
        var LOCATION_BORDER_PADDING = 4;

        // Defines the relative height of the opponent/player/table areas of the UI.
        var OPPONENT_AREA_HEIGHT_SCALE = 0.15;
        var PLAYER_AREA_HEIGHT_SCALE = 0.3;

        // Defines the minimum/maximum height of the opponent/player/table areas of the UI. No max for table area.
        var MIN_OPPONENT_AREA_HEIGHT = 114;
        var MAX_OPPONENT_AREA_HEIGHT = 140;
        var MIN_PLAYER_AREA_HEIGHT = MIN_OPPONENT_AREA_HEIGHT * Math.floor(PLAYER_AREA_HEIGHT_SCALE / OPPONENT_AREA_HEIGHT_SCALE);
        var MAX_PLAYER_AREA_HEIGHT = MAX_OPPONENT_AREA_HEIGHT * Math.floor(PLAYER_AREA_HEIGHT_SCALE / OPPONENT_AREA_HEIGHT_SCALE);

        // A line with a large card gets more height, at most a fifth of the window for all such lines together
        var largeCards = this.largeCardsLayoutState();
        this.lastLargeCardsLayoutState = largeCards;
        var LARGE_CARD_EXTRA = largeCards == "" ? 0 : Math.floor(Math.min(110, height * 0.2 / largeCards.length));
        var extraFor = function (line) { return largeCards.indexOf(line) >= 0 ? LARGE_CARD_EXTRA : 0; };

        // Sets the top and height of the opponent/player/table areas of the UI.
        // All hands: the other player's hand has a strip of its own above the opponent's area
        var OTHER_HAND_HEIGHT = this.allHandsMode ? Math.max(96, Math.min(128, Math.floor(height * 0.14))) : 0;
        var OPPONENT_AREA_TOP = OTHER_HAND_HEIGHT;
        var OPPONENT_AREA_HEIGHT = Math.min(MAX_OPPONENT_AREA_HEIGHT, Math.max(MIN_OPPONENT_AREA_HEIGHT, Math.floor(height * OPPONENT_AREA_HEIGHT_SCALE))) + extraFor("O");
        if (this.classicSeats)
            OPPONENT_AREA_HEIGHT = this.classicSeats.areaHeight(width, height, OPPONENT_AREA_HEIGHT);
        var OPPONENT_CARD_PILE_TOP_1 = OPPONENT_AREA_TOP;
        var OPPONENT_CARD_PILE_HEIGHT_1 = Math.floor(OPPONENT_AREA_HEIGHT / 2);
        var OPPONENT_CARD_PILE_TOP_2 = OPPONENT_AREA_TOP + OPPONENT_CARD_PILE_HEIGHT_1 + BORDER_PADDING - 1;
        var OPPONENT_CARD_PILE_HEIGHT_2 = OPPONENT_AREA_HEIGHT - OPPONENT_CARD_PILE_HEIGHT_1 - BORDER_PADDING + 1;
        var PLAYER_AREA_HEIGHT = Math.min(MAX_PLAYER_AREA_HEIGHT, Math.max(MIN_PLAYER_AREA_HEIGHT, Math.floor(height * PLAYER_AREA_HEIGHT_SCALE))) + extraFor("S") + extraFor("H");
        var PLAYER_AREA_TOP = height - BORDER_PADDING - PLAYER_AREA_HEIGHT;
        var PLAYER_CARD_PILES_AND_SIDE_OF_TABLE_HEIGHT = Math.floor((PLAYER_AREA_HEIGHT - extraFor("S") - extraFor("H")) / 2) + extraFor("S");
        var PLAYER_CARD_PILE_TOP_1 = PLAYER_AREA_TOP;
        var PLAYER_CARD_PILE_HEIGHT_1 = Math.floor(PLAYER_CARD_PILES_AND_SIDE_OF_TABLE_HEIGHT / 2);
        var PLAYER_CARD_PILE_TOP_2 = PLAYER_CARD_PILE_TOP_1 + PLAYER_CARD_PILE_HEIGHT_1 + BORDER_PADDING - 1;
        var PLAYER_CARD_PILE_HEIGHT_2 = PLAYER_CARD_PILES_AND_SIDE_OF_TABLE_HEIGHT - PLAYER_CARD_PILE_HEIGHT_1 - BORDER_PADDING + 1;
        var PLAYER_ACTION_AREA_AND_HAND_TOP = PLAYER_AREA_TOP + PLAYER_CARD_PILES_AND_SIDE_OF_TABLE_HEIGHT + BORDER_PADDING - 1;
        var PLAYER_ACTION_AREA_AND_HAND_HEIGHT = PLAYER_AREA_HEIGHT - PLAYER_CARD_PILES_AND_SIDE_OF_TABLE_HEIGHT - BORDER_PADDING;
        var TABLE_AREA_TOP = OPPONENT_AREA_TOP + OPPONENT_AREA_HEIGHT + BORDER_PADDING;
        var TABLE_AREA_HEIGHT = Math.max(0, PLAYER_AREA_TOP - LOCATION_BORDER_PADDING - TABLE_AREA_TOP);
        this.tableAreaTop = TABLE_AREA_TOP;

        // Defines the sizes of other items in the UI.
        var LEFT_SIDE = 0;
        var GAME_STATE_AND_CHAT_WIDTH = 425;
        var CARD_PILE_AND_ACTION_AREA_LEFT = GAME_STATE_AND_CHAT_WIDTH + BORDER_PADDING - 1;
        var CARD_PILE_AND_ACTION_AREA_WIDTH = 141;
        var CARD_PILE_LEFT_1 = CARD_PILE_AND_ACTION_AREA_LEFT;
        var CARD_PILE_WIDTH_1 = Math.floor(CARD_PILE_AND_ACTION_AREA_WIDTH / 3);
        var CARD_PILE_LEFT_2 = CARD_PILE_AND_ACTION_AREA_LEFT + CARD_PILE_WIDTH_1 + BORDER_PADDING - 1;
        var CARD_PILE_WIDTH_2 = CARD_PILE_WIDTH_1;
        var CARD_PILE_LEFT_3 = CARD_PILE_LEFT_2 + CARD_PILE_WIDTH_2 + BORDER_PADDING - 1;
        var CARD_PILE_WIDTH_3 = CARD_PILE_AND_ACTION_AREA_WIDTH - CARD_PILE_WIDTH_1 - CARD_PILE_WIDTH_2;
        // Frozen Assets on a Force Pile: that player's Force Pile column is a little wider. Frozen Assets sits
        // underneath, shifted left, and the Force Pile card sits on top of it, shifted right.
        var frozenAssetsState = (this.gameUiInitialized && this.frozenAssetsPlayer != null) ? this.frozenAssetsLayoutState() : "";
        this.lastFrozenAssetsLayoutState = frozenAssetsState;
        var FROZEN_ASSETS_EXTRA_WIDTH = Math.round(CARD_PILE_WIDTH_3 * 0.6);
        var OPPONENT_FROZEN_ASSETS_EXTRA = (frozenAssetsState.indexOf("O") >= 0) ? FROZEN_ASSETS_EXTRA_WIDTH : 0;
        var PLAYER_FROZEN_ASSETS_EXTRA = (frozenAssetsState.indexOf("P") >= 0) ? FROZEN_ASSETS_EXTRA_WIDTH : 0;
        var LARGE_STAT_BOX_SIZE = 25;
        var SMALL_STAT_BOX_SIZE = 20;
        var STAT_BOX_PADDING = 2;
        var TAB_PANE_HEIGHT = 25;
        var TAB_PANE_WIDTH_PADDING = 4;
        var CHAT_HEIGHT = PLAYER_AREA_HEIGHT - BORDER_PADDING + 1;
        var CHAT_TOP = PLAYER_AREA_TOP;
        if (this.classicSeats) {
            var ownLine = this.classicSeats.layoutMe(0, PLAYER_AREA_TOP, GAME_STATE_AND_CHAT_WIDTH);
            CHAT_TOP += ownLine;
            CHAT_HEIGHT -= ownLine;
        }
        var CHAT_WIDTH = GAME_STATE_AND_CHAT_WIDTH;

        // Sets the hand left and width (for with and without Sabacc)
        var HAND_LEFT = CARD_PILE_LEFT_3 + CARD_PILE_WIDTH_3 + BORDER_PADDING - 1;
        var HAND_WIDTH = (width - HAND_LEFT) - BORDER_PADDING;
        var SABACC_HAND_LEFT = CARD_PILE_LEFT_3 + CARD_PILE_WIDTH_3 + BORDER_PADDING - 1;
        var SABACC_HAND_WIDTH = Math.floor((width - SABACC_HAND_LEFT) / 3) - BORDER_PADDING;
        var HAND_WITH_SABACC_LEFT = SABACC_HAND_LEFT + SABACC_HAND_WIDTH + BORDER_PADDING - 1;
        var HAND_WITH_SABACC_WIDTH = (width - HAND_WITH_SABACC_LEFT) - BORDER_PADDING;

        // The hand ends before the buttons of a replay (or of watching) in the bottom right corner, placed below
        var CORNER_BUTTONS_WIDTH = this.replayMode ? 244 + 4 + BORDER_PADDING : this.watchMode ? 64 + 8 + BORDER_PADDING : 0;

        // Sets the side of table left and width (for with and without Sabacc)
        var SIDE_OF_TABLE_LEFT = CARD_PILE_LEFT_3 + CARD_PILE_WIDTH_3 + BORDER_PADDING - 1;
        var SIDE_OF_TABLE_WIDTH = (width - SIDE_OF_TABLE_LEFT) - BORDER_PADDING;
        var SIDE_OF_TABLE_WITH_SABACC_LEFT = SABACC_HAND_LEFT + SABACC_HAND_WIDTH + BORDER_PADDING - 1;
        var SIDE_OF_TABLE_WITH_SABACC_WIDTH = (width - SIDE_OF_TABLE_WITH_SABACC_LEFT) - BORDER_PADDING;

        if (!this.spectatorMode) {
            $("#bottomLeftTabs").css({ position: "absolute", left: LEFT_SIDE, top: CHAT_TOP, width: CHAT_WIDTH, height: CHAT_HEIGHT, padding: 0 });
            this.tabPane.css({ position: "absolute", left: LEFT_SIDE, top: CHAT_TOP, width: CHAT_WIDTH, height: CHAT_HEIGHT });
            this.chatBox.setBounds(BORDER_PADDING + TAB_PANE_WIDTH_PADDING, TAB_PANE_HEIGHT, CHAT_WIDTH - (2 * TAB_PANE_WIDTH_PADDING), CHAT_HEIGHT - TAB_PANE_HEIGHT);
        }
        else {
            $("#bottomLeftTabs").css({ position: "absolute", left: LEFT_SIDE, top: CHAT_TOP, width: CHAT_WIDTH, height: CHAT_HEIGHT, padding: 0 });
            this.tabPane.css({ position: "absolute", left: LEFT_SIDE, top: CHAT_TOP, width: CHAT_WIDTH, height: CHAT_HEIGHT });
            this.chatBox.setBounds(BORDER_PADDING + TAB_PANE_WIDTH_PADDING, TAB_PANE_HEIGHT, CHAT_WIDTH - (2 * TAB_PANE_WIDTH_PADDING), CHAT_HEIGHT - TAB_PANE_HEIGHT);
        }

        if (this.replayMode) {
            $(".replay").css({ position: "absolute", left: width - 244 - 4 - BORDER_PADDING, top: height - 97 - 2 - BORDER_PADDING, width: 244, height: 97, "z-index": 1000 });
        }
        if (this.watchMode) {
            $(".watch-play").css({ position: "absolute", left: width - 64 - 8 - BORDER_PADDING, top: height - 64 - 8 - BORDER_PADDING, width: 64, height: 64, "z-index": 12050 });
        }

        if (!this.gameUiInitialized) {
            return;
        }

        // Determine if it is the turn of the bottom player.
        var currentPlayerTurn = (this.currentPlayerId == this.bottomPlayerId);

        // Layout the UI elements
        if (this.gameStateElem != null) {

            // Layout the game state element
            this.gameStateElem.css({ position: "absolute", left: LEFT_SIDE, top: OPPONENT_AREA_TOP, width: GAME_STATE_AND_CHAT_WIDTH, height: OPPONENT_AREA_HEIGHT });
            this.topOfLostPileOpponent.setBounds(CARD_PILE_LEFT_1, OPPONENT_CARD_PILE_TOP_1, CARD_PILE_WIDTH_1, OPPONENT_CARD_PILE_HEIGHT_1);
            this.topOfReserveDeckOpponent.setBounds(CARD_PILE_LEFT_2, OPPONENT_CARD_PILE_TOP_1, CARD_PILE_WIDTH_2, OPPONENT_CARD_PILE_HEIGHT_1);
            this.frozenAssetsOpponent.setBounds(CARD_PILE_LEFT_3, OPPONENT_CARD_PILE_TOP_1, CARD_PILE_WIDTH_3, OPPONENT_CARD_PILE_HEIGHT_1);
            this.topOfForcePileOpponent.setBounds(CARD_PILE_LEFT_3 + OPPONENT_FROZEN_ASSETS_EXTRA, OPPONENT_CARD_PILE_TOP_1, CARD_PILE_WIDTH_3, OPPONENT_CARD_PILE_HEIGHT_1);
            this.extraActionsGroupOpponent.setBounds(CARD_PILE_LEFT_1, OPPONENT_CARD_PILE_TOP_2, CARD_PILE_WIDTH_1, OPPONENT_CARD_PILE_HEIGHT_2);
            this.topOfUsedPileOpponent.setBounds(CARD_PILE_LEFT_2, OPPONENT_CARD_PILE_TOP_2, CARD_PILE_WIDTH_2, OPPONENT_CARD_PILE_HEIGHT_2);
            this.topOfDrawnDestinyOpponent.setBounds(CARD_PILE_LEFT_3, OPPONENT_CARD_PILE_TOP_2, CARD_PILE_WIDTH_3 + OPPONENT_FROZEN_ASSETS_EXTRA, OPPONENT_CARD_PILE_HEIGHT_2);
            if (this.otherHand != null) {
                this.otherHand.setBounds(BORDER_PADDING, 0, width - 2 * BORDER_PADDING, OTHER_HAND_HEIGHT);
                this.otherHand.layoutCards();
            }

            if (this.showRevealedSabaccHands) {
                this.revealedSabaccHandOpponent.setBounds(SABACC_HAND_LEFT + OPPONENT_FROZEN_ASSETS_EXTRA, OPPONENT_AREA_TOP, SABACC_HAND_WIDTH - OPPONENT_FROZEN_ASSETS_EXTRA, OPPONENT_AREA_HEIGHT);
                this.revealedSabaccHandOpponent.layoutCards();

                if (this.bottomPlayerIndex == 0) {
                    this.lightRevealedSabaccHandTotal.css({ position: "absolute", left: SABACC_HAND_LEFT + SABACC_HAND_WIDTH - SMALL_STAT_BOX_SIZE - STAT_BOX_PADDING + "px", top: OPPONENT_AREA_TOP + OPPONENT_AREA_HEIGHT - SMALL_STAT_BOX_SIZE - STAT_BOX_PADDING + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                    this.lightRevealedSabaccHandTotal.show();
                }
                else {
                    this.darkRevealedSabaccHandTotal.css({ position: "absolute", left: SABACC_HAND_LEFT + SABACC_HAND_WIDTH - SMALL_STAT_BOX_SIZE - STAT_BOX_PADDING + "px", top: OPPONENT_AREA_TOP + OPPONENT_AREA_HEIGHT - SMALL_STAT_BOX_SIZE - STAT_BOX_PADDING + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                    this.darkRevealedSabaccHandTotal.show();
                }

                this.sideOfTableOpponent.setBounds(SIDE_OF_TABLE_WITH_SABACC_LEFT, OPPONENT_AREA_TOP, SIDE_OF_TABLE_WITH_SABACC_WIDTH, OPPONENT_AREA_HEIGHT);
                this.sideOfTableOpponent.layoutCards();
            }
            else {
                this.revealedSabaccHandOpponent.hide();
                this.darkRevealedSabaccHandTotal.hide();
                this.lightRevealedSabaccHandTotal.hide();
                this.sideOfTableOpponent.setBounds(SIDE_OF_TABLE_LEFT + OPPONENT_FROZEN_ASSETS_EXTRA, OPPONENT_AREA_TOP, SIDE_OF_TABLE_WIDTH - OPPONENT_FROZEN_ASSETS_EXTRA, OPPONENT_AREA_HEIGHT);
                this.sideOfTableOpponent.layoutCards();
            }

            if (this.classicSeats)
                this.classicSeats.layoutTop(width);

            // Location groups
            var locationsCount = this.locationDivs.length;

            // A fight of several players needs more room
            var zoomedInLocationDivWidth = (width / Math.min(this.classicSeats ? 2.4 : 3.25, locationsCount)) - (LOCATION_BORDER_PADDING / 2);
            var otherLocationDivWidth = zoomedInLocationDivWidth;
            if (locationsCount > 1) {
                var numZoomedInLocations = 0;
                if (this.zoomedInLocationIndex != null) {
                    numZoomedInLocations++;
                }
                if (this.battleLocationIndex != null && this.battleLocationIndex != this.zoomedInLocationIndex) {
                    numZoomedInLocations++;
                }
                if (this.attackLocationIndex != null && this.attackLocationIndex != this.zoomedInLocationIndex) {
                    numZoomedInLocations++;
                }
                if (this.duelOrLightsaberCombatLocationIndex != null && this.duelOrLightsaberCombatLocationIndex != this.zoomedInLocationIndex && this.duelOrLightsaberCombatLocationIndex != this.battleLocationIndex) {
                    numZoomedInLocations++;
                }
                otherLocationDivWidth = ((width - (zoomedInLocationDivWidth * numZoomedInLocations)) / (locationsCount - numZoomedInLocations)) - (LOCATION_BORDER_PADDING / 2);
            }
            // A crowded location is wider and the others narrower, so that its cards can be read
            var isZoomedIn = function (index) {
                return that.zoomedInLocationIndex == index || that.battleLocationIndex == index || that.attackLocationIndex == index || that.duelOrLightsaberCombatLocationIndex == index;
            };
            var that = this;
            var locationShares = this.classicSeats ? null : this.locationShares(isZoomedIn, otherLocationDivWidth);

            var x = 0;
            var y = TABLE_AREA_TOP;
            var locationDivWidth = otherLocationDivWidth;
            var seatHands = this.classicSeats ? this.classicSeats.handsHeight(TABLE_AREA_HEIGHT) : 0; // a line for sabacc hands or a Podrace
            var locationDivHeight = TABLE_AREA_HEIGHT - seatHands;
            var seatLocations = [];

            for (var locationIndex = 0; locationIndex < locationsCount; locationIndex++) {
                if (locationIndex == (locationsCount - 1)) {
                    locationDivWidth = (width - x) - LOCATION_BORDER_PADDING;
                }
                else if (this.zoomedInLocationIndex == locationIndex || this.battleLocationIndex == locationIndex || this.attackLocationIndex == locationIndex || this.duelOrLightsaberCombatLocationIndex == locationIndex) {
                    locationDivWidth = zoomedInLocationDivWidth;
                }
                else {
                    locationDivWidth = otherLocationDivWidth * (locationShares ? locationShares[locationIndex] : 1);
                }
                this.locationDivs[locationIndex].css({ left: x, top: y, width: locationDivWidth, height: locationDivHeight, position: "absolute" });

                var curSystemName = this.locationDivs[locationIndex].data("systemName");
                if (locationIndex > 0) {
                    var prevSystemName = this.locationDivs[locationIndex - 1].data("systemName");
                    if (curSystemName == prevSystemName) {
                        this.locationDivs[locationIndex].css({ "border-left-color": "#111111" });
                    }
                    else {
                        this.locationDivs[locationIndex].css({ "border-left-color": "#666666" });
                    }
                }
                else {
                    this.locationDivs[locationIndex].css({ "border-left-color": "#666666" });
                }

                if (locationIndex < (locationsCount - 1)) {
                    var nextSystemName = this.locationDivs[locationIndex + 1].data("systemName");
                    if (curSystemName == nextSystemName) {
                        this.locationDivs[locationIndex].css({ "border-right-color": "#111111" });
                    }
                    else {
                        this.locationDivs[locationIndex].css({ "border-right-color": "#666666" });
                    }
                }
                else {
                    this.locationDivs[locationIndex].css({ "border-right-color": "#666666" });
                }

                if (this.classicSeats) {
                    seatLocations.push([locationIndex, x, y, locationDivWidth, locationDivHeight]);
                }
                // Battle and duel at this location
                else if (this.battleLocationIndex == locationIndex && this.duelOrLightsaberCombatLocationIndex == locationIndex) {
                    this.opponentSideOfLocationGroups[locationIndex].setBounds(x, y, locationDivWidth, locationDivHeight / 10);
                    this.opponentSideOfLocationGroups[locationIndex].layoutCards();
                    this.opponentInBattleGroups[locationIndex].setBounds(x, y + locationDivHeight / 10, locationDivWidth, locationDivHeight / 10);
                    this.opponentInBattleGroups[locationIndex].layoutCards();
                    this.opponentInDuelOrLightsaberCombatGroups[locationIndex].setBounds(x, y + locationDivHeight / 5 + LARGE_STAT_BOX_SIZE, locationDivWidth, locationDivHeight / 5 - LARGE_STAT_BOX_SIZE);
                    this.opponentInDuelOrLightsaberCombatGroups[locationIndex].layoutCards();
                    this.locationCardGroups[locationIndex].setBounds(x, y + 2 * locationDivHeight / 5, locationDivWidth, locationDivHeight / 5);
                    this.locationCardGroups[locationIndex].layoutCards();
                    this.playerInDuelOrLightsaberCombatGroups[locationIndex].setBounds(x, y + 3 * locationDivHeight / 5, locationDivWidth, locationDivHeight / 5 - LARGE_STAT_BOX_SIZE);
                    this.playerInDuelOrLightsaberCombatGroups[locationIndex].layoutCards();
                    this.playerInBattleGroups[locationIndex].setBounds(x, y + 4 * locationDivHeight / 5, locationDivWidth, locationDivHeight / 10);
                    this.playerInBattleGroups[locationIndex].layoutCards();
                    this.playerSideOfLocationGroups[locationIndex].setBounds(x, y + 9 * locationDivHeight / 10, locationDivWidth, locationDivHeight / 10);
                    this.playerSideOfLocationGroups[locationIndex].layoutCards();

                    if (this.battleGroupDiv != null && this.duelOrLightsaberCombatGroupDiv != null) {
                        this.battleGroupDiv.css({ left: x, top: y + locationDivHeight / 10, width: locationDivWidth, height: 4 * locationDivHeight / 5, position: "absolute" });

                        this.duelOrLightsaberCombatGroupDiv.css({ left: x, top: y + locationDivHeight / 5, width: locationDivWidth - 4, height: 3 * locationDivHeight / 5, position: "absolute" });
                        if (this.bottomPlayerIndex == 0) {
                            this.lightDuelOrLightsaberCombatTotalDiv.css({ position: "absolute", left: 2 + "px", top: 2 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                            this.lightDuelOrLightsaberCombatNumDestinyDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + "px", top: 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                            this.darkDuelOrLightsaberCombatTotalDiv.css({ position: "absolute", left: 2 + "px", top: 3 * locationDivHeight / 5 - LARGE_STAT_BOX_SIZE - 2 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                            this.darkDuelOrLightsaberCombatNumDestinyDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + "px", top: 3 * locationDivHeight / 5 - SMALL_STAT_BOX_SIZE - 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                        }
                        else {
                            this.darkDuelOrLightsaberCombatTotalDiv.css({ position: "absolute", left: 2 + "px", top: 2 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                            this.darkDuelOrLightsaberCombatNumDestinyDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + "px", top: 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                            this.lightDuelOrLightsaberCombatTotalDiv.css({ position: "absolute", left: 2 + "px", top: 3 * locationDivHeight / 5 - LARGE_STAT_BOX_SIZE - 2 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                            this.lightDuelOrLightsaberCombatNumDestinyDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + "px", top: 3 * locationDivHeight / 5 - SMALL_STAT_BOX_SIZE - 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                        }
                    }
                }
                // Battle at this location
                else if (this.battleLocationIndex == locationIndex) {
                    this.opponentSideOfLocationGroups[locationIndex].setBounds(x, y, locationDivWidth, locationDivHeight / 10);
                    this.opponentSideOfLocationGroups[locationIndex].layoutCards();
                    this.opponentInBattleGroups[locationIndex].setBounds(x, y + locationDivHeight / 10 + LARGE_STAT_BOX_SIZE, locationDivWidth, 3 * locationDivHeight / 10 - LARGE_STAT_BOX_SIZE);
                    this.opponentInBattleGroups[locationIndex].layoutCards();
                    this.locationCardGroups[locationIndex].setBounds(x, y + 2 * locationDivHeight / 5, locationDivWidth, locationDivHeight / 5);
                    this.locationCardGroups[locationIndex].layoutCards();
                    this.playerInBattleGroups[locationIndex].setBounds(x, y + 3 * locationDivHeight / 5, locationDivWidth, 3 * locationDivHeight / 10 - LARGE_STAT_BOX_SIZE);
                    this.playerInBattleGroups[locationIndex].layoutCards();
                    this.playerSideOfLocationGroups[locationIndex].setBounds(x, y + 9 * locationDivHeight / 10, locationDivWidth, locationDivHeight / 10);
                    this.playerSideOfLocationGroups[locationIndex].layoutCards();

                    if (this.battleGroupDiv != null) {
                        this.battleGroupDiv.css({ left: x, top: y + locationDivHeight / 10, width: locationDivWidth, height: 4 * locationDivHeight / 5, position: "absolute" });
                        if (this.bottomPlayerIndex == 0) {
                            this.lightBattlePowerDiv.css({ position: "absolute", left: 2 + "px", top: 2 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                            this.lightBattleNumDestinyToPowerDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + "px", top: 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                            this.lightBattleNumBattleDestinyDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + SMALL_STAT_BOX_SIZE + 1 + "px", top: 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                            this.lightBattleNumDestinyToAttritionDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + (2 * (SMALL_STAT_BOX_SIZE + 1)) + "px", top: 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                            this.lightBattleDamageRemainingDiv.css({ position: "absolute", left: locationDivWidth - LARGE_STAT_BOX_SIZE - 2 + "px", top: 2 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                            this.lightBattleAttritionRemainingDiv.css({ position: "absolute", left: locationDivWidth - LARGE_STAT_BOX_SIZE - 2 + "px", top: 2 + LARGE_STAT_BOX_SIZE + 1 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                            this.darkBattlePowerDiv.css({ position: "absolute", left: 2 + "px", top: 4 * locationDivHeight / 5 - LARGE_STAT_BOX_SIZE - 2 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                            this.darkBattleNumDestinyToPowerDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + "px", top: 4 * locationDivHeight / 5 - SMALL_STAT_BOX_SIZE - 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                            this.darkBattleNumBattleDestinyDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + SMALL_STAT_BOX_SIZE + 1 + "px", top: 4 * locationDivHeight / 5 - SMALL_STAT_BOX_SIZE - 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                            this.darkBattleNumDestinyToAttritionDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + (2 * (SMALL_STAT_BOX_SIZE + 1)) + "px", top: 4 * locationDivHeight / 5 - SMALL_STAT_BOX_SIZE - 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                            this.darkBattleDamageRemainingDiv.css({ position: "absolute", left: locationDivWidth - LARGE_STAT_BOX_SIZE - 2 + "px", top: 4 * locationDivHeight / 5 - LARGE_STAT_BOX_SIZE - 2 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                            this.darkBattleAttritionRemainingDiv.css({ position: "absolute", left: locationDivWidth - LARGE_STAT_BOX_SIZE - 2 + "px", top: 4 * locationDivHeight / 5 - 2 * LARGE_STAT_BOX_SIZE - 3 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                        }
                        else {
                            this.darkBattlePowerDiv.css({ position: "absolute", left: 2 + "px", top: 2 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                            this.darkBattleNumDestinyToPowerDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + "px", top: 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                            this.darkBattleNumBattleDestinyDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + SMALL_STAT_BOX_SIZE + 1 + "px", top: 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                            this.darkBattleNumDestinyToAttritionDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + (2 * (SMALL_STAT_BOX_SIZE + 1)) + "px", top: 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                            this.darkBattleDamageRemainingDiv.css({ position: "absolute", left: locationDivWidth - LARGE_STAT_BOX_SIZE - 2 + "px", top: 2 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                            this.darkBattleAttritionRemainingDiv.css({ position: "absolute", left: locationDivWidth - LARGE_STAT_BOX_SIZE - 2 + "px", top: 2 + LARGE_STAT_BOX_SIZE + 1 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                            this.lightBattlePowerDiv.css({ position: "absolute", left: 2 + "px", top: 4 * locationDivHeight / 5 - LARGE_STAT_BOX_SIZE - 2 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                            this.lightBattleNumDestinyToPowerDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + "px", top: 4 * locationDivHeight / 5 - SMALL_STAT_BOX_SIZE - 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                            this.lightBattleNumBattleDestinyDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + SMALL_STAT_BOX_SIZE + 1 + "px", top: 4 * locationDivHeight / 5 - SMALL_STAT_BOX_SIZE - 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                            this.lightBattleNumDestinyToAttritionDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + (2 * (SMALL_STAT_BOX_SIZE + 1)) + "px", top: 4 * locationDivHeight / 5 - SMALL_STAT_BOX_SIZE - 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                            this.lightBattleDamageRemainingDiv.css({ position: "absolute", left: locationDivWidth - LARGE_STAT_BOX_SIZE - 2 + "px", top: 4 * locationDivHeight / 5 - LARGE_STAT_BOX_SIZE - 2 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                            this.lightBattleAttritionRemainingDiv.css({ position: "absolute", left: locationDivWidth - LARGE_STAT_BOX_SIZE - 2 + "px", top: 4 * locationDivHeight / 5 - 2 * LARGE_STAT_BOX_SIZE - 3 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                        }
                    }
                }
                // Duel or lightsaber combat at this location
                else if (this.duelOrLightsaberCombatLocationIndex == locationIndex) {

                    this.opponentSideOfLocationGroups[locationIndex].setBounds(x, y, locationDivWidth, locationDivHeight / 5);
                    this.opponentSideOfLocationGroups[locationIndex].layoutCards();
                    this.opponentInDuelOrLightsaberCombatGroups[locationIndex].setBounds(x, y + locationDivHeight / 5 + LARGE_STAT_BOX_SIZE, locationDivWidth, locationDivHeight / 5 - LARGE_STAT_BOX_SIZE);
                    this.opponentInDuelOrLightsaberCombatGroups[locationIndex].layoutCards();
                    this.locationCardGroups[locationIndex].setBounds(x, y + 2 * locationDivHeight / 5, locationDivWidth, locationDivHeight / 5);
                    this.locationCardGroups[locationIndex].layoutCards();
                    this.playerInDuelOrLightsaberCombatGroups[locationIndex].setBounds(x, y + 3 * locationDivHeight / 5, locationDivWidth, locationDivHeight / 5 - LARGE_STAT_BOX_SIZE);
                    this.playerInDuelOrLightsaberCombatGroups[locationIndex].layoutCards();
                    this.playerSideOfLocationGroups[locationIndex].setBounds(x, y + 4 * locationDivHeight / 5, locationDivWidth, locationDivHeight / 5);
                    this.playerSideOfLocationGroups[locationIndex].layoutCards();

                    if (this.duelOrLightsaberCombatGroupDiv != null) {
                        this.duelOrLightsaberCombatGroupDiv.css({ left: x, top: y + locationDivHeight / 5, width: locationDivWidth - 4, height: 3 * locationDivHeight / 5, position: "absolute" });

                        if (this.bottomPlayerIndex == 0) {
                            this.lightDuelOrLightsaberCombatTotalDiv.css({ position: "absolute", left: 2 + "px", top: 2 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                            this.lightDuelOrLightsaberCombatNumDestinyDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + "px", top: 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                            this.darkDuelOrLightsaberCombatTotalDiv.css({ position: "absolute", left: 2 + "px", top: 3 * locationDivHeight / 5 - LARGE_STAT_BOX_SIZE - 2 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                            this.darkDuelOrLightsaberCombatNumDestinyDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + "px", top: 3 * locationDivHeight / 5 - SMALL_STAT_BOX_SIZE - 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                        }
                        else {
                            this.darkDuelOrLightsaberCombatTotalDiv.css({ position: "absolute", left: 2 + "px", top: 2 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                            this.darkDuelOrLightsaberCombatNumDestinyDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + "px", top: 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                            this.lightDuelOrLightsaberCombatTotalDiv.css({ position: "absolute", left: 2 + "px", top: 3 * locationDivHeight / 5 - LARGE_STAT_BOX_SIZE - 2 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                            this.lightDuelOrLightsaberCombatNumDestinyDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + "px", top: 3 * locationDivHeight / 5 - SMALL_STAT_BOX_SIZE - 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                        }
                    }
                }
                // Attack at this location
                else if (this.attackLocationIndex == locationIndex) {

                    this.opponentSideOfLocationGroups[locationIndex].setBounds(x, y, locationDivWidth, locationDivHeight / 10);
                    this.opponentSideOfLocationGroups[locationIndex].layoutCards();
                    if (this.playerIdAttacking == this.playerIdDefending) {
                        if (this.bottomPlayerId == this.playerIdAttacking) {
                            this.locationCardGroups[locationIndex].setBounds(x, y + locationDivHeight / 10, locationDivWidth, locationDivHeight / 5);
                            this.locationCardGroups[locationIndex].layoutCards();
                            this.defendingInAttackGroups[locationIndex].setBounds(x, y + 3 * locationDivHeight / 10 + LARGE_STAT_BOX_SIZE, locationDivWidth, 3 * locationDivHeight / 10 - LARGE_STAT_BOX_SIZE);
                            this.defendingInAttackGroups[locationIndex].layoutCards();
                            this.attackingInAttackGroups[locationIndex].setBounds(x, y + 3 * locationDivHeight / 5, locationDivWidth, 3 * locationDivHeight / 10 - LARGE_STAT_BOX_SIZE);
                            this.attackingInAttackGroups[locationIndex].layoutCards();

                            if (this.attackGroupDiv != null) {
                                this.attackGroupDiv.css({ left: x, top: y + 3 * locationDivHeight / 10, width: locationDivWidth - 4, height: 3 * locationDivHeight / 5, position: "absolute" });
                                this.defendingPowerOrFerocityInAttackDiv.css({ position: "absolute", left: 2 + "px", top: 2 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                                this.defendingNumDestinyInAttackDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + "px", top: 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                                this.attackingPowerOrFerocityInAttackDiv.css({ position: "absolute", left: 2 + "px", top: 3 * locationDivHeight / 5 - LARGE_STAT_BOX_SIZE - 2 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                                this.attackingNumDestinyInAttackDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + "px", top: 3 * locationDivHeight / 5 - SMALL_STAT_BOX_SIZE - 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                            }
                        }
                        else {
                            this.attackingInAttackGroups[locationIndex].setBounds(x, y + locationDivHeight / 10 + LARGE_STAT_BOX_SIZE, locationDivWidth, 3 * locationDivHeight / 10 - LARGE_STAT_BOX_SIZE);
                            this.attackingInAttackGroups[locationIndex].layoutCards();
                            this.defendingInAttackGroups[locationIndex].setBounds(x, y + 3 * locationDivHeight / 5, locationDivWidth, 3 * locationDivHeight / 10 - LARGE_STAT_BOX_SIZE);
                            this.defendingInAttackGroups[locationIndex].layoutCards();
                            this.locationCardGroups[locationIndex].setBounds(x, y + 7 * locationDivHeight / 10, locationDivWidth, locationDivHeight / 5);
                            this.locationCardGroups[locationIndex].layoutCards();

                            if (this.attackGroupDiv != null) {
                                this.attackGroupDiv.css({ left: x, top: y + locationDivHeight / 10, width: locationDivWidth - 4, height: 3 * locationDivHeight / 5, position: "absolute" });
                                this.attackingPowerOrFerocityInAttackDiv.css({ position: "absolute", left: 2 + "px", top: 2 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                                this.attackingNumDestinyInAttackDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + "px", top: 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                                this.defendingPowerOrFerocityInAttackDiv.css({ position: "absolute", left: 2 + "px", top: 3 * locationDivHeight / 5 - LARGE_STAT_BOX_SIZE - 2 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                                this.defendingNumDestinyInAttackDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + "px", top: 3 * locationDivHeight / 5 - SMALL_STAT_BOX_SIZE - 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                            }
                        }
                    }
                    else {
                        this.locationCardGroups[locationIndex].setBounds(x, y + 2 * locationDivHeight / 5, locationDivWidth, locationDivHeight / 5);
                        this.locationCardGroups[locationIndex].layoutCards();
                        if (this.bottomPlayerId == this.playerIdAttacking) {
                            this.defendingInAttackGroups[locationIndex].setBounds(x, y + locationDivHeight / 10 + LARGE_STAT_BOX_SIZE, locationDivWidth, 3 * locationDivHeight / 10 - LARGE_STAT_BOX_SIZE);
                            this.defendingInAttackGroups[locationIndex].layoutCards();
                            this.attackingInAttackGroups[locationIndex].setBounds(x, y + 3 * locationDivHeight / 5, locationDivWidth, 3 * locationDivHeight / 10 - LARGE_STAT_BOX_SIZE);
                            this.attackingInAttackGroups[locationIndex].layoutCards();

                            if (this.attackGroupDiv != null) {
                                this.attackGroupDiv.css({ left: x, top: y + locationDivHeight / 10, width: locationDivWidth - 4, height: 4 * locationDivHeight / 5, position: "absolute" });
                                this.defendingPowerOrFerocityInAttackDiv.css({ position: "absolute", left: 2 + "px", top: 2 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                                this.defendingNumDestinyInAttackDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + "px", top: 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                                this.attackingPowerOrFerocityInAttackDiv.css({ position: "absolute", left: 2 + "px", top: 4 * locationDivHeight / 5 - LARGE_STAT_BOX_SIZE - 2 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                                this.attackingNumDestinyInAttackDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + "px", top: 4 * locationDivHeight / 5 - SMALL_STAT_BOX_SIZE - 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                            }
                        }
                        else {
                            this.attackingInAttackGroups[locationIndex].setBounds(x, y + locationDivHeight / 10 + LARGE_STAT_BOX_SIZE, locationDivWidth, 3 * locationDivHeight / 10 - LARGE_STAT_BOX_SIZE);
                            this.attackingInAttackGroups[locationIndex].layoutCards();
                            this.defendingInAttackGroups[locationIndex].setBounds(x, y + 3 * locationDivHeight / 5, locationDivWidth, 3 * locationDivHeight / 10 - LARGE_STAT_BOX_SIZE);
                            this.defendingInAttackGroups[locationIndex].layoutCards();

                            if (this.attackGroupDiv != null) {
                                this.attackGroupDiv.css({ left: x, top: y + locationDivHeight / 10, width: locationDivWidth - 4, height: 4 * locationDivHeight / 5, position: "absolute" });
                                this.attackingPowerOrFerocityInAttackDiv.css({ position: "absolute", left: 2 + "px", top: 2 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                                this.attackingNumDestinyInAttackDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + "px", top: 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                                this.defendingPowerOrFerocityInAttackDiv.css({ position: "absolute", left: 2 + "px", top: 4 * locationDivHeight / 5 - LARGE_STAT_BOX_SIZE - 2 + "px", width: LARGE_STAT_BOX_SIZE, height: LARGE_STAT_BOX_SIZE, "z-index": 50 });
                                this.defendingNumDestinyInAttackDiv.css({ position: "absolute", left: 2 + LARGE_STAT_BOX_SIZE + 1 + "px", top: 4 * locationDivHeight / 5 - SMALL_STAT_BOX_SIZE - 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                            }
                        }
                    }
                    this.playerSideOfLocationGroups[locationIndex].setBounds(x, y + 9 * locationDivHeight / 10, locationDivWidth, locationDivHeight / 10);
                    this.playerSideOfLocationGroups[locationIndex].layoutCards();
                }
                // Neither duel, lightsaber combat, battle, nor attack at this location
                else {
                    this.opponentSideOfLocationGroups[locationIndex].setBounds(x, y, locationDivWidth, 2 * locationDivHeight / 5);
                    this.opponentSideOfLocationGroups[locationIndex].layoutCards();
                    this.opponentInBattleGroups[locationIndex].hide();
                    this.locationCardGroups[locationIndex].setBounds(x, y + 2 * locationDivHeight / 5, locationDivWidth, locationDivHeight / 5);
                    this.locationCardGroups[locationIndex].layoutCards();
                    this.playerSideOfLocationGroups[locationIndex].setBounds(x, y + 3 * locationDivHeight / 5, locationDivWidth, 2 * locationDivHeight / 5);
                    this.playerSideOfLocationGroups[locationIndex].layoutCards();
                    this.playerInBattleGroups[locationIndex].hide();
                    this.attackingInAttackGroups[locationIndex].hide();
                    this.defendingInAttackGroups[locationIndex].hide();
                    if (this.bottomPlayerIndex == 0) {
                        this.lightPowerAtLocationDivs[locationIndex].css({ position: "absolute", left: 2 + "px", top: 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                        this.darkPowerAtLocationDivs[locationIndex].css({ position: "absolute", left: 2 + "px", top: locationDivHeight - SMALL_STAT_BOX_SIZE - 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                    }
                    else {
                        this.darkPowerAtLocationDivs[locationIndex].css({ position: "absolute", left: 2 + "px", top: 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                        this.lightPowerAtLocationDivs[locationIndex].css({ position: "absolute", left: 2 + "px", top: locationDivHeight - SMALL_STAT_BOX_SIZE - 2 + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                    }
                }

                // Update x-coordinate for the next location div
                x = (x + locationDivWidth + (LOCATION_BORDER_PADDING / 2));
            }

            if (this.classicSeats)
                this.classicSeats.layoutLocations(seatLocations, {x: 0, y: TABLE_AREA_TOP + locationDivHeight, width: width, height: seatHands});

            this.extraActionsGroup.setBounds(CARD_PILE_LEFT_1, PLAYER_CARD_PILE_TOP_1, CARD_PILE_WIDTH_1, PLAYER_CARD_PILE_HEIGHT_1);
            this.topOfUsedPilePlayer.setBounds(CARD_PILE_LEFT_2, PLAYER_CARD_PILE_TOP_1, CARD_PILE_WIDTH_2, PLAYER_CARD_PILE_HEIGHT_1);
            this.topOfDrawnDestinyPlayer.setBounds(CARD_PILE_LEFT_3, PLAYER_CARD_PILE_TOP_1, CARD_PILE_WIDTH_3 + PLAYER_FROZEN_ASSETS_EXTRA, PLAYER_CARD_PILE_HEIGHT_1);
            this.topOfLostPilePlayer.setBounds(CARD_PILE_LEFT_1, PLAYER_CARD_PILE_TOP_2, CARD_PILE_WIDTH_1, PLAYER_CARD_PILE_HEIGHT_2);
            this.topOfReserveDeckPlayer.setBounds(CARD_PILE_LEFT_2, PLAYER_CARD_PILE_TOP_2, CARD_PILE_WIDTH_2, PLAYER_CARD_PILE_HEIGHT_2);
            this.frozenAssetsPlayer.setBounds(CARD_PILE_LEFT_3, PLAYER_CARD_PILE_TOP_2, CARD_PILE_WIDTH_3, PLAYER_CARD_PILE_HEIGHT_2);
            this.topOfForcePilePlayer.setBounds(CARD_PILE_LEFT_3 + PLAYER_FROZEN_ASSETS_EXTRA, PLAYER_CARD_PILE_TOP_2, CARD_PILE_WIDTH_3, PLAYER_CARD_PILE_HEIGHT_2);

            if (this.showRevealedSabaccHands) {
                this.revealedSabaccHandPlayer.setBounds(SABACC_HAND_LEFT + PLAYER_FROZEN_ASSETS_EXTRA, PLAYER_AREA_TOP, SABACC_HAND_WIDTH - PLAYER_FROZEN_ASSETS_EXTRA, PLAYER_CARD_PILES_AND_SIDE_OF_TABLE_HEIGHT);
                this.revealedSabaccHandPlayer.layoutCards();

                if (this.bottomPlayerIndex == 0) {
                    this.darkRevealedSabaccHandTotal.css({ position: "absolute", left: SABACC_HAND_LEFT + SABACC_HAND_WIDTH - SMALL_STAT_BOX_SIZE - STAT_BOX_PADDING + "px", top: PLAYER_AREA_TOP + STAT_BOX_PADDING + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                    this.darkRevealedSabaccHandTotal.show();
                }
                else {
                    this.lightRevealedSabaccHandTotal.css({ position: "absolute", left: SABACC_HAND_LEFT + SABACC_HAND_WIDTH - SMALL_STAT_BOX_SIZE - STAT_BOX_PADDING + "px", top: PLAYER_AREA_TOP + STAT_BOX_PADDING + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                    this.lightRevealedSabaccHandTotal.show();
                }

                this.sideOfTablePlayer.setBounds(SIDE_OF_TABLE_WITH_SABACC_LEFT, PLAYER_AREA_TOP, HAND_WITH_SABACC_WIDTH, PLAYER_CARD_PILES_AND_SIDE_OF_TABLE_HEIGHT);
                this.sideOfTablePlayer.layoutCards();
            }
            else {
                this.revealedSabaccHandPlayer.hide();
                this.sideOfTablePlayer.setBounds(SIDE_OF_TABLE_LEFT + PLAYER_FROZEN_ASSETS_EXTRA, PLAYER_AREA_TOP, SIDE_OF_TABLE_WIDTH - PLAYER_FROZEN_ASSETS_EXTRA, PLAYER_CARD_PILES_AND_SIDE_OF_TABLE_HEIGHT);
                this.sideOfTablePlayer.layoutCards();
            }

            if (!this.spectatorMode) {

                this.alertBox.css({ position: "absolute", left: CARD_PILE_AND_ACTION_AREA_LEFT, top: PLAYER_ACTION_AREA_AND_HAND_TOP, width: CARD_PILE_AND_ACTION_AREA_WIDTH + 2, height: PLAYER_ACTION_AREA_AND_HAND_HEIGHT });

                if (this.showSabaccHand) {
                    this.sabaccHand.setBounds(SABACC_HAND_LEFT, PLAYER_ACTION_AREA_AND_HAND_TOP, SABACC_HAND_WIDTH, PLAYER_ACTION_AREA_AND_HAND_HEIGHT);
                    this.sabaccHand.layoutCards();

                    if (this.bottomPlayerIndex == 0) {
                        this.lightSabaccHandTotal.hide();
                        this.darkSabaccHandTotal.css({ position: "absolute", left: SABACC_HAND_LEFT + SABACC_HAND_WIDTH - SMALL_STAT_BOX_SIZE - STAT_BOX_PADDING + "px", top: PLAYER_ACTION_AREA_AND_HAND_TOP + STAT_BOX_PADDING + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                        this.darkSabaccHandTotal.show();
                    }
                    else {
                        this.darkSabaccHandTotal.hide();
                        this.lightSabaccHandTotal.css({ position: "absolute", left: SABACC_HAND_LEFT + SABACC_HAND_WIDTH - SMALL_STAT_BOX_SIZE - STAT_BOX_PADDING + "px", top: PLAYER_ACTION_AREA_AND_HAND_TOP + STAT_BOX_PADDING + "px", width: SMALL_STAT_BOX_SIZE, height: SMALL_STAT_BOX_SIZE, "z-index": 50 });
                        this.lightSabaccHandTotal.show();
                    }
                    this.hand.setBounds(HAND_WITH_SABACC_LEFT, PLAYER_ACTION_AREA_AND_HAND_TOP, HAND_WITH_SABACC_WIDTH - CORNER_BUTTONS_WIDTH, PLAYER_ACTION_AREA_AND_HAND_HEIGHT);
                    this.hand.layoutCards();
                }
                else {
                    this.sabaccHand.hide();
                    this.darkSabaccHandTotal.hide();
                    this.lightSabaccHandTotal.hide();
                    this.hand.setBounds(HAND_LEFT, PLAYER_ACTION_AREA_AND_HAND_TOP, HAND_WIDTH - CORNER_BUTTONS_WIDTH, PLAYER_ACTION_AREA_AND_HAND_HEIGHT);
                    this.hand.layoutCards();
                }
            }
        }

        for (var playerId in this.outOfPlayPileGroups)
            if (this.outOfPlayPileGroups.hasOwnProperty(playerId))
                this.outOfPlayPileGroups[playerId].layoutCards();

        this.stackFrozenAssetsUnderForcePile();
        if (this.animations != null && this.animations.updateFrozenAssetsLabels != null) {
            this.animations.updateFrozenAssetsLabels();
        }
    },

    startReplaySession: function (replayId) {
        var that = this;
        this.communication.getReplay(replayId,
            function (xml) {
                that.processXmlReplay(xml, true);
                if (replayId.indexOf("~game$") == 0)
                    that.showReplayViews(replayId);
            });
    },

    /**
     * A game link holds every view of the game. This lists them, and choosing one opens the same moment from that view.
     * The choice is kept in the address, so a copied link opens the same view.
     */
    showReplayViews: function (replayId) {
        var that = this;
        this.communication.getReplayViews(replayId, function (answer) {
            var views = answer && answer.views ? answer.views : [];
            if (views.length < 2)
                return;
            var current = getUrlParam("view") || answer.public;
            try { current = decodeURIComponent(current); } catch (e) { }
            that.replayViews = {replayId: replayId, views: views, publicView: answer.public, current: current};
            that.putReplayViewList();
        }, {});
    },

    /** The View list, put back after the replay bar is drawn again. */
    putReplayViewList: function () {
        var kept = this.replayViews;
        if (!kept)
            return;
        var that = this;
        $(".replayViewLabel").remove();
        var select = $("<select id='replayView' aria-label='View the game as'></select>");
        kept.views.forEach(function (view) {
            select.append($("<option></option>").attr("value", view).text(view == kept.publicView ? "Spectator" : view == "~all" ? "All hands" : view));
        });
        select.val(kept.current);
        select.change(function () {
            that.switchReplayView(kept.replayId, select.val(), kept.publicView);
        });
        var box = $(".replay");
        (box.length ? box : $("#main")).prepend($("<label class='replayViewLabel'>View </label>").append(select));
    },

    /**
     * Another view of the same replay, at the same place in the game log, without reloading the page.
     * If the replay was playing, it plays on.
     */
    switchReplayView: function (replayId, view, publicView) {
        var that = this;
        var replay = this.replay;
        var messages = 0;
        var playing = false;
        if (replay) {
            for (var i = 0; i < replay.at; i++)
                if (replay.types[i] == "M")
                    messages++;
            playing = replay.playing;
            replay.pause();
        }
        this.communication.getReplayView(replayId, view, function (xml) {
            var box = $(".replay");
            var slower = $("#slowerButton", box).detach();
            var faster = $("#fasterButton", box).detach();
            var play = $("#replayButton", box).detach();
            box.empty().append(slower, faster, "<br/>", play);
            that.processXmlReplay(xml, false);
            var seen = 0, place = 0;
            for (var j = 0; j < that.replay.types.length; j++) {
                if (that.replay.types[j] == "M") {
                    seen++;
                    if (seen == messages) {
                        place = j + 1;
                        break;
                    }
                }
            }
            if (messages > 0 && seen < messages)
                place = that.replay.events.length;
            that.replay.seek(place);
            if (playing)
                that.replay.play();
            if (that.replayViews)
                that.replayViews.current = view;
            that.putReplayViewList();
            var url = new URL(window.location.href);
            if (view == publicView)
                url.searchParams.delete("view");
            else
                url.searchParams.set("view", view);
            window.history.replaceState(null, "", url.toString());
        }, this.gameErrorMap ? this.gameErrorMap() : {});
    },

    /** After a restart of the server the page goes on by itself (serverBack.js). A replay has nothing to go on with. */
    newServerBack: function () {
        var that = this;
        if (this.replayMode || typeof ServerBack === "undefined")
            return { failed: function () { return false; } };
        var store = null;
        try { store = window.sessionStorage; } catch (e) { /* not kept over a reload */ }
        return new ServerBack({
            gameId: getUrlParam("gameId"),
            saved: function () { return that.playNowMode || that.allPlayerIds != null && that.allPlayerIds.length > 2; },
            say: function (text) { that.chatBox.appendMessage(text, "warningMessage"); },
            ask: function (done) { that.communication.askIfGameIsThere(done); },
            reload: function () { window.location.reload(); },
            giveUp: function (status) {
                if (status == 404)
                    that.sayGameGone();
                else
                    that.chatBox.appendMessage("The server still does not answer. Refresh the page (press F5) later to go on with the game.", "warningMessage");
            }
        }, null, null, store);
    },

    startGameSession: function () {
        var that = this;
        this.communication.startGameSession(
            function (xml) {
                that.processXml(xml, false);
                that.chatBox.beginGameChat();
                setInterval(function () { that.checkQuestion(); }, 10000);
            }, this.gameErrorMap());
    },

    updateGameState: function () {
        var that = this;
        this.communication.updateGameState(
            this.channelNumber,
            function (xml) {
                that.processXml(xml, true);
            }, this.gameErrorMap());
    },

    decisionFunction: function (decisionId, result) {
        var that = this;
        // Send at most one answer per decision, and never one for a decision that is no longer on screen: a timer
        // (empty decision, "no actions" pass, auto-pass countdown) or a double click can fire after the answer was
        // sent or after the next decision arrived (swccg-guild/work#1485).
        if (this.pendingDecisionId == null || String(decisionId) !== String(this.pendingDecisionId))
            return;
        this.pendingDecisionId = null;
        this.stopAnimatingTitle();
        this.stopTimerTick();
        this.communication.gameDecisionMade(decisionId, result,
            this.channelNumber,
            function (xml) {
                that.processXml(xml, true);
            }, this.gameErrorMap());
    },

    gameErrorMap: function () {
        var that = this;
        return {
            "0": function () {
                if (that.serverBack.failed(0))
                    return;
                that.showErrorDialog("Server connection error", "Unable to connect to server. Either server is down or there is a problem with your internet connection.", true, false, false);
            },
            "401": function () {
                if (that.guestMode)
                    that.showErrorDialog("Game not found", "This game isn't open in this browser any more.", false, false, false, true);
                else
                    that.showErrorDialog("You are signed out", "Please sign in again. If the server was restarted, a game for two players has ended with it.", false, true, false);
            },
            "403": function () {
                that.showErrorDialog("Game access forbidden", "This game is private and does not allow spectators.", false, false, true);
            },
            "409": function () {
                that.showErrorDialog("Concurrent access error", "This game is open in another browser or window. Close this one, or click \"Refresh page\" to go on here.", true, false, false);
            },
            "410": function () {
                that.showErrorDialog("Inactivity error", "You were inactive for too long and have been removed from observing this game. If you wish to start again, click \"Refresh page\".", true, false, false);
            }
        };
    },

    /** The sign-in page, which leads back to this game. */
    signInHref: function () {
        return GEMP_UI_ROOT + "index.html?return=" + encodeURIComponent(location.pathname + location.search);
    },

    /** On a phone the chat is closed, so it is said in the middle of the page; once, for every request says it. */
    sayGameGone: function () {
        if (this.gameGone)
            return;
        this.gameGone = true;
        this.showErrorDialog("This game is over", "It is no longer on the server. A finished game is cleared away after a few minutes, and a game for two players ends when the server is restarted.", false, false, true);
    },

    showErrorDialog: function (title, text, reloadButton, mainPageButton, gameHallButton, playNowButton) {
        var buttons = {};
        if (this.guestMode)
            gameHallButton = false;
        if (playNowButton) {
            var startPage = this.guestStartPage;
            buttons["Start a new game"] =
                function () {
                    location.href = GEMP_UI_ROOT + startPage;
                };
        }
        if (reloadButton) {
            buttons["Refresh page"] =
                function () {
                    location.reload(true);
                };
        }
        if (mainPageButton) {
            var signIn = this.signInHref();
            buttons["Sign in"] =
                function () {
                    location.href = signIn;
                };
        }
        if (gameHallButton) {
            buttons["Go to Game Hall"] =
                goToHall;
        }

        var dialog = $("<div></div>").dialog({
            title: title,
            resizable: false,
            height: 160,
            modal: true,
            buttons: buttons
        }).text(text);
    },

    getCardModifiersFunction: function (cardId, func) {
        this.communication.getGameCardModifiers(cardId, func);
    },

    // Setup is fixed by the host/event. Readers can inspect it, never change it here.
    readGameRules: function (root) {
        var rules = null;
        try {
            rules = JSON.parse(root.getAttribute("rules") || "null");
        } catch (e) {
            // malformed metadata must not stop a game
        }
        if (rules && (typeof rules.format !== "string" || !rules.options || typeof rules.options !== "object")) rules = null;
        // the rules a game started with stay: later messages do not bring them again
        if (rules == null && (this.gameRules || !this.replayMode)) return;
        this.gameRules = rules;
        this.rulesKnown = true;
        this.renderGameRulesButton();
    },

    /**
     * A line of the game's log. With more than two players most lines were "p1 activated 1 Force (9 total Force activated ...)";
     * such a series is one line, "p1 activated 9 Force", that opens to show each of them.
     */
    logMessage: function (message) {
        var one = this.allPlayerIds != null && this.allPlayerIds.length > 2 ? /^(.+) activated 1 Force \((\d+) total Force activated( from Force generation)?\)$/.exec(message) : null;
        if (one == null) {
            this.logSeries = null;
            this.chatBox.appendMessage(message, "gameMessage");
            return;
        }
        var who = one[1] + "|" + (one[3] || ""), total = Number(one[2]), series = this.logSeries, box = this.chatBox.chatMessagesDiv;
        var last = box.children(".message").last();
        if (series == null || series.who !== who || series.total + 1 !== total || series.line !== last[0]) {
            this.chatBox.appendMessage(message, "gameMessage");
            var line = box.children(".message").last()[0]; // the one before when this message is muted
            this.logSeries = line === last[0] ? null : {who: who, total: total, count: 1, first: message, line: line};
            return;
        }
        if (series.count === 1)
            last.empty().append($("<details></details>").append("<summary></summary>").append($("<div></div>").html(series.first)));
        series.total = total;
        series.count += 1;
        last.children("details").append($("<div></div>").html(message)).children("summary").html(one[1] + " activated " + series.count + " Force" + (one[3] || ""));
        if (!this.chatBox.lockChat)
            box.prop({scrollTop: box.prop("scrollHeight")});
    },

    /** More than two players: the rules this table has chosen, as sentences on top of the Options tab. The new table's help has them too. */
    showTableRules: function (sent) {
        if (!sent)
            return;
        this.tableRules = sent;
        $("#gameOptionsBox").find(".tableRules").remove().end().prepend($("<div class='tableRules'><b>Rules of this table</b></div>").append(BigGames.rulesHtml(sent)));
    },

    /** The rules of this game, or for an old replay that they were not saved. */
    showGameRules: function () {
        var that = this;
        var open = function () { GameRules.open("Game rules", function (found) { found(that.gameRules); }); };
        if (window.GameRules) return open();
        // few players open it, so the page does not load it before
        var script = document.createElement("script");
        script.src = "js/gemp-016/gameRules.js";
        script.onload = open;
        script.onerror = function () {
            $(script).remove();
            that.chatBox.appendMessage("The game rules could not be loaded. Try again.", "warningMessage");
        };
        document.head.appendChild(script);
    },

    renderGameRulesButton: function () {
        var that = this;
        var box = $("#gameOptionsBox");
        if (!this.rulesKnown || !box.length || box.find(".gameRulesButton").length) return;
        $("<button type='button' class='gameRulesButton'>Game rules</button>").button().click(function () { that.showGameRules(); }).prependTo(box);
        $("<br/>").insertAfter(box.find(".gameRulesButton"));
    },

    // A Podrace has its own page; send live races there (replays stay here)
    readPodrace: function (root) {
        if (!root.getAttribute("podrace") || this.replayMode || !getUrlParam("gameId"))
            return;
        var participant = getUrlParam("participantId");
        window.location.replace("podrace.html?gameId=" + encodeURIComponent(getUrlParam("gameId"))
            + (participant ? "&participantId=" + encodeURIComponent(participant) : ""));
    },

    // So has a Lightsaber Combat Dueling match
    readLightsaber: function (root) {
        if (!root.getAttribute("lightsaber") || this.replayMode || !getUrlParam("gameId"))
            return;
        var participant = getUrlParam("participantId");
        window.location.replace("lightsaber.html?gameId=" + encodeURIComponent(getUrlParam("gameId"))
            + (participant ? "&participantId=" + encodeURIComponent(participant) : ""));
    },

    // And a Senate battle, and a debate of the first version of Senate Politics
    readSenate: function (root) {
        var battle = root.getAttribute("senatebattle");
        if (!(battle || root.getAttribute("senate")) || this.replayMode || !getUrlParam("gameId"))
            return;
        var participant = getUrlParam("participantId");
        window.location.replace((battle ? "senate-battle.html" : "senate.html") + "?gameId=" + encodeURIComponent(getUrlParam("gameId"))
            + (participant ? "&participantId=" + encodeURIComponent(participant) : ""));
    },

    // swccg-guild/work#89: a sabacc table is dressed as the dealer's lair, with the dealer at the table and the
    // table's song (off until the player turns it on; browsers do not let pages start sound by themselves).
    readSabaccTable: function (root) {
        var value = root.getAttribute("sabacc");
        if (!value || this.sabaccTable)
            return;
        // A sabacc table has its own page; send live tables there (replays stay here)
        if (!this.replayMode && getUrlParam("gameId")) {
            var participant = getUrlParam("participantId");
            window.location.replace("sabacc.html?gameId=" + encodeURIComponent(getUrlParam("gameId"))
                + (participant ? "&participantId=" + encodeURIComponent(participant) : ""));
            this.sabaccTable = {};
            return;
        }
        try {
            this.sabaccTable = JSON.parse(value);
        } catch (e) {
            return;
        }
        var table = this.sabaccTable;
        $("body").addClass("sabacc-table");
        if (table.background)
            $("#main").css("background", "linear-gradient(rgba(0,0,0,0.55), rgba(0,0,0,0.55)), #000 url('" + table.background + "') center/cover no-repeat");
        var card = $("<div class='sabacc-dealer-card'></div>");
        if (table.portrait)
            card.append($("<img class='sabacc-dealer-portrait' alt=''/>").attr("src", table.portrait));
        var text = $("<div class='sabacc-dealer-text'></div>");
        text.append($("<div class='sabacc-dealer-name'></div>").text(table.dealer || "The dealer"));
        text.append($("<div class='sabacc-dealer-variant'></div>").text((table.variant || "") + " Sabacc"
            + (table.fairDecks ? ", no wild or clone cards" : "") + (table.stakes === "credits" ? " \u00b7 credits" : " \u00b7 for fun")
            + (table["private"] ? " \u00b7 private" : "")));
        // Music plays unless the player turned it off; that choice is kept in this browser for every table.
        // Browsers may refuse sound before the first click on the page: then it starts on that click.
        var music = $("<button type='button' class='sabacc-music-button'></button>");
        var audio = new Audio("audio/sabacc-song.m4a");
        audio.loop = true;
        var wantsMusic = true;
        try {
            wantsMusic = window.localStorage.getItem("sabaccMusic") !== "off";
        } catch (e) {
        }
        var label = function () {
            music.text(audio.paused ? (wantsMusic ? "Music: on (click to start)" : "Music: off") : "Music: on");
        };
        var start = function () {
            var played = audio.play();
            if (played && played["then"])
                played.then(label, function () {
                    label();
                    $(document).one("click keydown", function () {
                        if (wantsMusic && audio.paused)
                            audio.play().then(label, label);
                    });
                });
            label();
        };
        music.click(function (event) {
            event.stopPropagation();
            if (audio.paused) {
                wantsMusic = true;
                start();
            } else {
                wantsMusic = false;
                audio.pause();
                label();
            }
            try {
                window.localStorage.setItem("sabaccMusic", wantsMusic ? "on" : "off");
            } catch (e) {
            }
        });
        if (wantsMusic)
            start();
        else
            label();
        text.append(music);
        card.append(text);
        $("#main").append(card);
    },

    processXml: function (xml, animate) {
        log(xml);
        var root = xml.documentElement;
        if (root.tagName == 'gameState' || root.tagName == 'update') {
            this.readGameRules(root);
            this.readSabaccTable(root);
            this.readPodrace(root);
            this.readLightsaber(root);
            this.readSenate(root);
            this.processGameEventsXml(root, animate);
        }
    },

    /** The replay on this page (replayControls.js). */
    replay: null,

    processXmlReplay: function (xml, animate) {
        log(xml);
        var root = xml.documentElement;
        if (root.tagName == 'gameReplay') {
            this.readGameRules(root);
            this.replay = new ReplayControls(this, root.getElementsByTagName("ge"));
            this.replay.draw($(".replay"));
            var at = getUrlParam("at"), moment = getUrlParam("moment"), achievement = this.replaySeekAchievement;
            if (achievement) {
                // Up to the achievement; it shows when the replay is played on
                var earned = this.replay.types.findIndex(function (type, i) {
                    return type == "ACH" && root.getElementsByTagName("ge")[i].getAttribute("achievementId") == achievement;
                });
                if (earned >= 0)
                    this.replay.seek(earned);
            } else if (moment != null) {
                // A link of a report: a place in the log, which is the same in the replays of all seats
                this.replay.seek(this.replay.placeOf(decodeURIComponent(moment)));
            } else if (at != null && /^\d+$/.test(at)) {
                this.replay.seek(Number(at));
            }
        }
    },

    processGameEvent: function (gameEvent, animate) {
        var eventType = gameEvent.getAttribute("type");
        if (eventType == "PCIP" || eventType == "RCIP") {
            this.animations.putCardInPlay(gameEvent, animate);
        } else if (eventType == "PCIPAR") {
            this.animations.putCardInPlay(gameEvent, false);
        } else if (eventType == "FCIP") {
            this.animations.flipCardInPlay(gameEvent, animate);
        } else if (eventType == "MCIP") {
            this.animations.moveCardInPlay(gameEvent, animate);
        } else if (eventType == "ROCIP") {
            this.animations.rotateCardInPlay(gameEvent, animate);
        } else if (eventType == "TCO") {
            this.animations.turnCardOver(gameEvent, animate);
        } else if (eventType == "P") {
            this.participant(gameEvent);
            this.showTableRules(gameEvent.getAttribute("tableRules"));
        } else if (eventType == "RCFP") {
            this.animations.removeCardFromPlay(gameEvent, animate);
        } else if (eventType == "RLFP") {
            this.animations.removeLocationFromPlay(gameEvent, animate);
        } else if (eventType == "GPC") {
            this.animations.gamePhaseChange(gameEvent, animate);
        } else if (eventType == "TC") {
            this.animations.turnChange(gameEvent, animate);
        } else if (eventType == "SB") {
            this.animations.startBattle(gameEvent, animate);
        } else if (eventType == "ATB") {
            this.animations.addToBattle(gameEvent, animate);
        } else if (eventType == "RFB") {
            this.animations.removeFromBattle(gameEvent, animate);
        } else if (eventType == "EB") {
            this.animations.endBattle(animate);
        } else if (eventType == "SA") {
            this.animations.startAttack(gameEvent, animate);
        } else if (eventType == "EA") {
            this.animations.endAttack(animate);
        } else if (eventType == "SD" || eventType == "SLC") {
            this.animations.startDuelOrLightsaberCombat(gameEvent, animate);
        } else if (eventType == "ED" || eventType == "ELC") {
            this.animations.endDuelOrLightsaberCombat(animate);
        } else if (eventType == "SS") {
            this.animations.startSabacc(animate);
        } else if (eventType == "RSH") {
            this.animations.revealSabaccHands(animate);
        } else if (eventType == "ES") {
            this.animations.endSabacc(animate);
        } else if (eventType == "GS") {
            this.animations.gameStats(gameEvent, animate);
        } else if (eventType == "M") {
            this.animations.message(gameEvent, animate);
            Feedback.logged(this, gameEvent.getAttribute("message"));
        } else if (eventType == "W") {
            this.animations.warning(gameEvent, animate);
        } else if (eventType == "CAC") {
            this.animations.cardAffectsCard(gameEvent, animate);
        } else if (eventType == "IP") {
            this.animations.interruptPlayed(gameEvent, animate);
        } else if (eventType == "DD") {
            this.animations.destinyDrawn(gameEvent, animate);
        } else if (eventType == "CA") {
            this.animations.cardActivated(gameEvent, animate);
        } else if (eventType == "D") {
            if (this.watchMode) {
                this.watchHeldDecisionId = gameEvent.getAttribute("id");
            } else {
                this.animations.processDecision(gameEvent, animate);
            }
        } else if (eventType == "WF") {
            // Whom the table waits for, more than two players only; the new table shows it
            this.waitsFor = {players: gameEvent.getAttribute("allParticipantIds"), seconds: gameEvent.getAttribute("seconds"), at: Date.now()};
            if (this.classicSeats)
                this.classicSeats.update();
            if (window.gameViews)
                window.gameViews.changed();
        } else if (eventType == "PS") {
            if (this.passing)
                this.passing.event(gameEvent);
        } else if (eventType == "ACH") {
            this.enqueueAchievement(gameEvent);
        }
    },

    processGameEventsXml: function (element, animate) {
        try {
            this.channelNumber = element.getAttribute("cn");

            var gameEvents = element.getElementsByTagName("ge");

            var hasDecision = false;

            // More than two players: with bots moving one after another there can be a minute of animations at once
            var animateFrom = animate && !this.replayMode && this.allPlayerIds != null && this.allPlayerIds.length > 2
                ? this.animations.hurry(gameEvents) : 0;

            // Go through all the events
            for (var i = 0; i < gameEvents.length; i++) {
                var gameEvent = gameEvents[i];
                var eventType = gameEvent.getAttribute("type");
                // What a player who is out would be asked, the server answers itself
                if (eventType == "D" && this.outOfGame)
                    continue;
                if (i > 0 && i == animateFrom)
                    this.animations.layoutNow();
                this.processGameEvent(gameEvent, animate && i >= animateFrom);
                if (eventType == "D")
                    hasDecision = true;
            }

            if (animateFrom > 0 && animateFrom == gameEvents.length)
                this.animations.layoutNow();

            if (this.allPlayerIds != null) {
                var clocksXml = element.getElementsByTagName("clocks");
                if (clocksXml.length > 0) {
                    var clocks = clocksXml[0].getElementsByTagName("clock");
                    for (var i = 0; i < clocks.length; i++) {
                        var clock = clocks[i];
                        var participantId = clock.getAttribute("participantId");
                        var value = parseInt(clock.childNodes[0].nodeValue);

                        if (participantId == "decisionLimit") {
                            this.decisionLimit = value;
                            this.renderDecisionClock();
                            continue;
                        }
                        if (participantId == "decisionClock") {
                            this.decisionTime = value;
                            this.renderDecisionClock();
                            continue;
                        }

                        var index = this.getPlayerIndex(participantId);
                        if (index == -1)
                            continue;

                        var prev = this.lastClockValues[participantId];
                        if (prev != null && value > prev + 2 && (value - prev) < 25 * 60)
                            value = prev;
                        this.lastClockValues[participantId] = value;
                        if (this.bottomPlayerId == participantId) {
                            this.totalTime = value;
                            this.updateTimerVisual(value);
                        }
                        $("#clock" + index).text(this.parseTime(value));
                    }
                }
            }

            this.ownDecisionPending = hasDecision;
            if (!this.replayMode)
                this.startTimerTick();

            if (!hasDecision) {
                this.animations.updateGameState(animate);
            } else if (this.replayMode || this.allPlayerIds == null || this.allPlayerIds.length <= 2) {
                this.startAnimatingTitle();
            } else {
                // Only when the question can be answered
                var that = this;
                $("#main").queue(function (next) { that.startAnimatingTitle(); next(); });
            }
        } catch (e) {
            if (window.console && console.error)
                console.error(e);
            this.showErrorDialog("Game error", "There was an error while processing game events in your browser. Reload the game to continue", true, false, false);
        }
    },

    keepAnimating: false,

    startAnimatingTitle: function () {
        var that = this;
        this.keepAnimating = true;
        setTimeout(function () {
            that.setDecisionTitle();
        }, 500);
    },

    stopAnimatingTitle: function () {
        this.keepAnimating = false;
        window.document.title = "Game of Gemp-Swccg";
    },

    setDecisionTitle: function () {
        if (this.keepAnimating) {
            window.document.title = "Waiting for your decision";
            var that = this;
            setTimeout(function () {
                that.setNormalTitle();
            }, 500);
        }
    },

    setNormalTitle: function () {
        if (this.keepAnimating) {
            window.document.title = "Game of Gemp-Swccg";
            var that = this;
            setTimeout(function () {
                that.setDecisionTitle();
            }, 500);
        }
    },

    /** Where a card is on the screen: on the new table when that one is shown, otherwise the card's own place. */
    shownBox: function (cardElem) {
        var box = window.gameViews ? window.gameViews.boxOf($(cardElem).data("card").cardId) : null;
        if (box != null)
            return box;
        var pos = $(cardElem).position();
        return {left: pos.left, top: pos.top, width: $(cardElem).width(), height: $(cardElem).height()};
    },

    getPlayerIndex: function (playerId) {
        for (var plId = 0; plId < this.allPlayerIds.length; plId++)
            if (this.allPlayerIds[plId] == playerId)
                return plId;
        return -1;
    },

    layoutZones: function () {
        this.sideOfTablePlayer.layoutCards();
        this.sideOfTableOpponent.layoutCards();
        this.topOfReserveDeckPlayer.layoutCards();
        this.topOfReserveDeckOpponent.layoutCards();
        this.topOfForcePilePlayer.layoutCards();
        this.topOfForcePileOpponent.layoutCards();
        this.topOfUsedPilePlayer.layoutCards();
        this.topOfUsedPileOpponent.layoutCards();
        this.topOfLostPilePlayer.layoutCards();
        this.topOfLostPileOpponent.layoutCards();
        this.topOfDrawnDestinyPlayer.layoutCards();
        this.topOfDrawnDestinyOpponent.layoutCards();
        if (!this.spectatorMode) {
            this.hand.layoutCards();
            if (this.otherHand != null)
                this.otherHand.layoutCards();
            this.sabaccHand.layoutCards();
        }
        this.revealedSabaccHandPlayer.layoutCards();
        this.revealedSabaccHandOpponent.layoutCards();
        this.topOfUsedPilePlayer.layoutCards();
    },

    participant: function (element) {
        var participantId = element.getAttribute("participantId");
        this.allPlayerIds = element.getAttribute("allParticipantIds").split(",");
        this.playerTeams = element.getAttribute("teams"); // one per player, with more than two (swccg-guild/work#25)
        this.playerSides = element.getAttribute("sides");
        this.lastGameStats = null;
        this.bottomPlayerId = participantId;

        var that = this;

        this.bottomPlayerIndex = this.getPlayerIndex(this.bottomPlayerId);
        // The all-hands view of a replay (~all) is laid out as a spectator's, with every hand shown face up
        this.allHandsMode = participantId == "~all";
        if (this.bottomPlayerIndex == -1) {
            this.bottomPlayerId = this.allPlayerIds[1];
            this.bottomPlayerIndex = 1;
            this.spectatorMode = true;
        } else {
            this.spectatorMode = false;
        }
        if (this.allHandsMode)
            this.spectatorMode = false;

        this.initializeGameUI();
        this.layoutUI(true);
        if (window.gameViews)
            window.gameViews.seatsKnown(this.allPlayerIds.length);
        Feedback.addPlayerButton(this);
        // When the game asks this player: again after going back, which may have changed it
        if (!this.replayMode && !this.spectatorMode && this.communication) {
            if (!this.passing)
                this.passing = new Passing(this, function (method, data, done) { that.communication.passing(method, data, done); },
                    function () { if (window.gameViews) window.gameViews.changed(); });
            this.passing.load();
        }
    },

    getDecisionParameter: function (decision, name) {
        var parameters = decision.getElementsByTagName("parameter");
        for (var i = 0; i < parameters.length; i++)
            if (parameters[i].getAttribute("name") == name)
                return parameters[i].getAttribute("value");

        return null;
    },

    getDecisionParameters: function (decision, name) {
        var result = new Array();
        var parameters = decision.getElementsByTagName("parameter");
        for (var i = 0; i < parameters.length; i++)
            if (parameters[i].getAttribute("name") == name)
                result.push(parameters[i].getAttribute("value"));

        return result;
    },

    cleanupDecision: function () {
        this.smallDialog.dialog("close");
        this.cardActionDialog.dialog("close");
        this.clearSelection();
        if (this.alertText != null) {
            this.alertTextMsg = "";
            this.alertText.html(this.alertTextMsg);
        }
        if (this.alertButtons != null)
            this.alertButtons.html("");
        if (this.alertBox != null)
            this.alertBox.css({ "border-radius": "0px", "border-color": "" });

        $(".card").each(
            function () {
                var card = $(this).data("card");
                if (card.zone == "EXTRA")
                    $(this).remove();
            });
        if (this.extraActionsGroup != null)
            this.extraActionsGroup.layoutCards();
    },

    emptyDecision: function (decision) {
        var id = decision.getAttribute("id");
        var timeout = 1000;
        var timeoutValue = this.getDecisionParameter(decision, "timeoutValue");
        if (timeoutValue != null)
            timeout = parseInt(timeoutValue);

        var that = this;
        setTimeout(function () { that.decisionFunction(id, 0) }, timeout);
    },

    integerDecision: function (decision) {
        var id = decision.getAttribute("id");
        var text = decision.getAttribute("text");
        var val = 0;

        var min = this.getDecisionParameter(decision, "min");
        if (min == null)
            min = 0;
        var max = this.getDecisionParameter(decision, "max");
        if (max == null)
            max = 1000;

        var defaultValue = this.getDecisionParameter(decision, "defaultValue");
        if (defaultValue != null)
            val = parseInt(defaultValue);

        var that = this;
        // swccg-guild/work#89: a sabacc bet gets a box to type in and quick bets
        if (this.sabaccTable && !this.replayMode && text && text.indexOf("choose your bet") >= 0) {
            this.sabaccBetDecision(id, text, parseInt(min), parseInt(max), val);
            return;
        }
        this.smallDialog
            .html(text + "<br /><input id='integerDecision' type='text' value='0'>");

        if (!this.replayMode) {
            this.smallDialog.dialog("option", "buttons",
            {
                "OK":function () {
                    $(this).dialog("close");
                    that.decisionFunction(id, $("#integerDecision").val());
                }
            });
            this.playSound(this.awaitActionSound);
        }

        $("#integerDecision").SpinnerControl({
            type: 'range',
            typedata: {
                min: parseInt(min),
                max: parseInt(max),
                interval: 1,
                decimalplaces: 0
            },
            defaultVal: val,
            width: '50px',
            backColor: "#000000"
        });

        this.smallDialog.dialog("open");
        $('.ui-dialog :button').blur();
    },

    sabaccBetDecision: function (id, text, min, max, val) {
        var that = this;
        var balance = max;
        var least = 1;
        var m = /\((\d+) to (\d+)/.exec(text);
        if (m) {
            least = parseInt(m[1]);
            balance = parseInt(m[2]);
        }
        var last = this.sabaccLastBet || least;
        var box = $("<input type='number' class='sabacc-bet-box'/>").attr({min: least, max: balance}).val(Math.min(Math.max(last, least), balance));
        var quick = $("<div class='sabacc-quick-bets'></div>");
        var amounts = [[least, "Min"], [5, "5"], [10, "10"], [25, "25"], [Math.floor(balance / 2), "Half"], [balance, "All"]];
        var seen = {};
        for (var i = 0; i < amounts.length; i++) {
            var amount = amounts[i][0];
            if (amount < least || amount > balance || seen[amount])
                continue;
            seen[amount] = true;
            (function (amount, label) {
                quick.append($("<button type='button'></button>").text(label === String(amount) ? label : label + " (" + amount + ")")
                    .bind("click", function () { box.val(amount); }));
            })(amount, amounts[i][1]);
        }
        this.smallDialog.html("").append($("<div></div>").text(text.replace(/, or 0 to leave the table/, ""))).append(quick).append(box);
        var error = $("<div class='sabacc-bet-error'></div>");
        this.smallDialog.append(error);
        this.smallDialog.dialog("option", "buttons", {
            "Leave table": function () {
                $(this).dialog("close");
                that.decisionFunction(id, "0");
            },
            "Bet": function () {
                var bet = parseInt(box.val(), 10);
                if (isNaN(bet) || bet < least || bet > balance) {
                    error.text("Bet from " + least + " to " + balance + ".");
                    return;
                }
                that.sabaccLastBet = bet;
                $(this).dialog("close");
                that.decisionFunction(id, String(bet));
            }
        });
        this.playSound(this.awaitActionSound);
        this.smallDialog.dialog("open");
        $('.ui-dialog :button').blur();
    },

    /** A battle with several players on a side (docs/multiplayer-battles.md): the teammate who is asked if I pass; empty without one. */
    nextToAsk: function (decision) {
        return (this.getDecisionParameter(decision, "passTo") || "").split(",")[0];
    },

    /** One line under such a question: who is asked after a "No", or why I cannot pass. */
    passNote: function (decision, passTo) {
        var choose = this.getDecisionParameter(decision, "choose");
        var note = this.getDecisionParameter(decision, "passNote");
        if (!note && choose == "pay" && !passTo && this.getDecisionParameter(decision, "min") != "0")
            note = "You cannot pass: nobody after you can pay.";
        if (!note && choose == "destiny" && passTo)
            note = "If not, " + passTo + " is asked.";
        return note ? $("<div>").append($("<div class='passNote'>").text(note)).html() : "";
    },

    multipleChoiceDecision: function (decision) {
        var id = decision.getAttribute("id");
        var text = decision.getAttribute("text");
        text += this.passNote(decision, this.nextToAsk(decision));
        var results = this.getDecisionParameters(decision, "results");
        var defaultIndex = this.getDecisionParameter(decision, "defaultIndex");
        var asButtons = this.getDecisionParameter(decision, "asButtons") == "true";

        var that = this;
        this.smallDialog
            .html(text)
            .data("decision", decision); // the new table reads what it can show better (docs/multiplayer.md)

        if (!asButtons && (results.length > 2 || this.settingsAlwaysDropDown || defaultIndex >= 0)) {
            var html = "<br /><select id='multipleChoiceDecision'>";
            for (var i = 0; i < results.length; i++) {
                html += "<option " + (i == defaultIndex ? "selected='selected' " : "") + "value='" + i + "'>" + results[i] + "</option>";
            }
            html += "</select>";
            this.smallDialog.append(html);

            if (!this.replayMode) {
                this.smallDialog.dialog("option", "buttons",
                {
                    "OK":function () {
                        that.smallDialog.dialog("close");
                        that.decisionFunction(id, $("#multipleChoiceDecision").val());
                    }
                });
                this.playSound(this.awaitActionSound);
            }
        } else {
            this.smallDialog.append("<br />");
            for (var i = 0; i < results.length; i++) {
                if (i > 0)
                    this.smallDialog.append(" ");

                var but = $("<button></button>").html(results[i]).button();
                if (!this.replayMode) {
                    but.click(
                        (function (ind) {
                            return function () {
                                that.smallDialog.dialog("close");
                                that.decisionFunction(id, "" + ind);
                            }
                        })(i));
                }
                this.smallDialog.append(but);
            }
            if (!this.replayMode) {
                this.smallDialog.dialog("option", "buttons", {});
                this.playSound(this.awaitActionSound);
            }
        }

        this.smallDialog.dialog("open");
        $('.ui-dialog :button').blur();
    },

    createCardDiv: function (card, text) {
        // Face-down stacked: table shows card back; owner may still have real front blueprintId for hover/Examine
        var tableImage = (card.getTableImageUrl) ? card.getTableImageUrl() : card.imageUrl;
        var tableTestingText = (card.canExamineFaceDown && card.canExamineFaceDown()) ? null : card.testingText;
        var cardDiv = Card.CreateCardDiv(tableImage, tableTestingText, text, card.isFoil(), false, false, card.incomplete);

        cardDiv.data("card", card);

        var that = this;
        var swipeOptions = {
            threshold: 20,
            fallbackToMouseEvents: false,
            swipeUp: function (event) {
                var tar = $(event.target);
                if (tar.hasClass("actionArea")) {
                    var selectedCardElem = tar.closest(".card");
                    that.displayCardInfo(selectedCardElem.data("card"));
                }
                return false;
            },
            click: function (event) {
                return that.clickCardFunction(event);
            }
        };
        cardDiv.swipe(swipeOptions);

        return cardDiv;
    },

    attachSelectionFunctions: function (cardIds, selection, selected) {
        if (selected) {
            if (cardIds.length > 0) {
                $(".card:cardId(" + cardIds + ")").addClass("selectedCard");
            }
        }
        else if (selection) {
            if (cardIds.length > 0) {
                $(".card:cardId(" + cardIds + ")").addClass("selectableCard");
            }
        }
        else {
            if (cardIds.length > 0) {
                if (this.settingsCardActionsSilent) {
                    $(".card:cardId(" + cardIds + ")").addClass("actionableCardSilent");
                }
                else {
                    $(".card:cardId(" + cardIds + ")").addClass("actionableCard");
                }
            }
        }
        if (this.classicSeats)
            this.classicSeats.choicesChanged();
    },

    creditCostHtml: function (value) {
        // Only numeric server-provided costs enter this markup; retain a spoken unit.
        if (!/^[0-9]+$/.test(String(value))) return "";
        return value + creditIconHtml();
    },

    refreshCardSelection: function (eligibleIds, selectedIds, max) {
        $(".selectableCard").removeClass("selectableCard");
        $(".selectedCard").removeClass("selectedCard");
        if (selectedIds.length < max)
            this.attachSelectionFunctions(eligibleIds, true, false);
        if (selectedIds.length > 0)
            $(".card:cardId(" + selectedIds + ")").removeClass("selectableCard").addClass("selectedCard");
    },

    // Choosing cards from a predefined selection (for example starting cards)
    arbitraryCardsDecision: function (decision) {
        var id = decision.getAttribute("id");
        var startingCredits = this.getDecisionParameter(decision, "startingCredits");
        var text = decision.getAttribute("text");

        var min = this.getDecisionParameter(decision, "min");
        var max = this.getDecisionParameter(decision, "max");
        var returnAnyChange = this.getDecisionParameter(decision, "returnAnyChange");
        var cardIds = this.getDecisionParameters(decision, "cardId");
        if (text && /left[- ]to[- ]right/i.test(text)) {
            text = text + ". Click highlighted sites in order.";
        }
        var blueprintIds = this.getDecisionParameters(decision, "blueprintId");
        var preselected = this.getDecisionParameters(decision, "preselected");
        var selectable = this.getDecisionParameters(decision, "selectable");
        var cardTexts = this.getDecisionParameters(decision, "cardText");
        var testingTexts = this.getDecisionParameters(decision, "testingText");
        var backSideTestingTexts = this.getDecisionParameters(decision, "backSideTestingText");
        var horizontals = this.getDecisionParameters(decision, "horizontal");

        var that = this;

        var selectedCardIds = new Array();
        var creditCosts = {};
        var lockedCardIds = [];

        var selectableCardIds = new Array();

        this.cardActionDialog
            .html("<div id='arbitraryChoice'></div>")
            .dialog("option", "title", startingCredits != null ? "Choose opening-hand cards (or choose none)" : text);
        if (startingCredits != null)
            $("#arbitraryChoice").append("<div class='startingCreditBudget'>Budget: " + this.creditCostHtml(startingCredits) + "</div><div id='creditSelectionError' role='alert'></div>");

        if (blueprintIds.length < 6) {
            this.cardActionDialog
                .dialog("option", "height", 300)
                .dialog("option", "width", 600);
        }
        else if (blueprintIds.length < 12) {
            this.cardActionDialog
                .dialog("option", "height", 500)
                .dialog("option", "width", 600);
        }
        else {
            this.cardActionDialog
                .dialog("option", "height", 600)
                .dialog("option", "width", 800);
        }

        // Create the action cards and fill the dialog with them
        for (var i = 0; i < blueprintIds.length; i++) {
            var cardId = cardIds[i];
            var blueprintId = blueprintIds[i];
            var cardText = cardTexts[i];
            if (startingCredits != null && /^[0-9]+ credits$/.test(cardText)) {
                creditCosts[cardId] = Number(cardText.split(" ")[0]);
                cardText = this.creditCostHtml(creditCosts[cardId]);
            }
            var testingText = testingTexts[i];
            if (testingText == "null") {
                testingText = null;
            }
            var backSideTestingText = backSideTestingTexts[i];
            if (backSideTestingText == "null") {
                backSideTestingText = null;
            }
            var horizontal = horizontals[i] === "true";

            if (selectable[i] == "true")
                selectableCardIds.push(cardId);

            if (preselected[i] == "true") {
                selectedCardIds.push(cardId);
                if (selectable[i] != "true") lockedCardIds.push(cardId);
            }

            var card = new Card(blueprintId, testingText, backSideTestingText, horizontal, "SPECIAL", cardId, null);

            var cardDiv = this.createCardDiv(card, cardText);

            $("#arbitraryChoice").append(cardDiv);
        }

        var finishChoice = function () {
            if (startingCredits != null) {
                var spent = selectedCardIds.reduce(function (total, cardId) { return total + creditCosts[cardId]; }, 0);
                if (spent > Number(startingCredits)) {
                    $("#creditSelectionError").text("Too many credits selected. Please try again.");
                    return;
                }
            }
            that.cardActionDialog.dialog("close");
            $("#arbitraryChoice").html("");
            that.clearSelection();
            that.decisionFunction(id, "" + selectedCardIds);
        };

        var resetChoice = function () {
            selectedCardIds = lockedCardIds.slice();
            that.clearSelection();
            allowSelection();
            processButtons();
        };

        var processButtons = function () {
            var buttons = {};
            if (selectedCardIds.length > 0)
                buttons["Clear selection"] = function () {
                    // If return any change, then finish after any selection change.
                    if (returnAnyChange == "true") {
                        selectedCardIds = lockedCardIds.slice();
                        that.clearSelection();
                        finishChoice();
                        return;
                    }
                    resetChoice();
                    processButtons();
                };
            if (selectedCardIds.length >= min)
                buttons["Done"] = function () {
                    finishChoice();
                };
            that.cardActionDialog.dialog("option", "buttons", buttons);
        };

        var allowSelection = function () {
            that.selectionFunction = function (cardId) {
                if (selectableCardIds.indexOf(cardId) < 0) return;
                var index = selectedCardIds.indexOf(cardId);
                if (index >= 0) selectedCardIds.splice(index, 1);
                else if (selectedCardIds.length < max) selectedCardIds.push(cardId);
                else return;

                that.refreshCardSelection(selectableCardIds, selectedCardIds, max);
                processButtons();
                if (returnAnyChange == "true" || (index < 0 && selectedCardIds.length == max && that.settingsAutoAccept)) {
                    finishChoice();
                    return;
                }
            };
            that.refreshCardSelection(selectableCardIds, selectedCardIds, max);
        };

        allowSelection();
        if (!this.replayMode) {
            processButtons();
            this.playSound(this.awaitActionSound);
        }

        openSizeDialog(this.cardActionDialog);
        this.arbitraryDialogResize(false);
        $('.ui-dialog :button').blur();
    },

    // Starts a decision countdown.  If the countdown expires, then the decisionTimeout function is called.
    startDecisionCountdown: function (isDecisionDuringYourTurn, decisionTimeout) {
        var that = this;
        this.isDecisionDuringYourTurn = isDecisionDuringYourTurn;
        this.decisionTimeoutFunction = decisionTimeout;
        if (this.passing && !this.passing.countdownAllowed()) {
            this.decisionCountdownReadyToRestart = false;
            this.decisionCountdownInProgress = false;
            return;
        }

        if (this.mouseInAlertBox && ((isDecisionDuringYourTurn && this.settingsAutoPassYourTurnEnabled) || (!isDecisionDuringYourTurn && this.settingsAutoPassOpponentsTurnEnabled))) {
            this.decisionCountdownId++;
            var newDecisionCountdownId = this.decisionCountdownId;
            this.decisionCountdownReadyToRestart = false;
            this.decisionCountdownInProgress = true;
            var timeLeftInMs = (isDecisionDuringYourTurn ? that.settingsAutoPassYourTurnCountdown : that.settingsAutoPassOpponentsTurnCountdown) * 1000;

            if (this.alertText != null) {
                this.alertText.html(this.alertTextMsg + "<br/><br/>&nbsp;&nbsp;<strong>(Seconds remaining:&nbsp;" + (timeLeftInMs / 1000) + ")</strong>&nbsp;");
            }
            setTimeout(function () {
                that.decrementDecisionCountdown(newDecisionCountdownId, decisionTimeout, timeLeftInMs);
            }, 1000);
        }
        else {
            this.decisionCountdownReadyToRestart = true;
            this.decisionCountdownInProgress = false;
        }
    },

    // Suspend the decision countdown (and can be restarted).
    suspendDecisionCountdown: function () {
        if (this.decisionCountdownInProgress) {
            this.decisionCountdownReadyToRestart = true;
            this.decisionCountdownInProgress = false;
            if (this.alertText != null) {
                this.alertText.html(this.alertTextMsg);
            }
        }
    },

    // Stops the decision countdown.
    stopDecisionCountdown: function () {
        if (this.decisionCountdownInProgress || this.decisionCountdownReadyToRestart) {
            this.decisionCountdownReadyToRestart = false;
            this.decisionCountdownInProgress = false;
            if (this.alertText != null) {
                this.alertText.html(this.alertTextMsg);
            }
        }
    },

    // Decrements the decision countdown (by 1000ms), and if reached 0, then calls the decisionTimeout function.
    decrementDecisionCountdown: function (decisionCountdownId, decisionTimeout, timeLeftInMs) {
        var that = this;
        if (this.decisionCountdownInProgress && decisionCountdownId == this.decisionCountdownId) {
            var newTimeLeftInMs = timeLeftInMs - 1000;
            if (newTimeLeftInMs <= 0) {
                that.stopDecisionCountdown();
                decisionTimeout();
            }
            else {
                if (this.alertText != null) {
                    this.alertText.html(this.alertTextMsg + "<br/><br/>&nbsp;&nbsp;<strong>(Seconds remaining:&nbsp;" + (newTimeLeftInMs / 1000) + ")</strong>&nbsp;");
                }
                setTimeout(function () {
                    that.decrementDecisionCountdown(decisionCountdownId, decisionTimeout, newTimeLeftInMs);
                }, 1000);
            }
        }
    },

    // Choosing one action to resolve, for example phase actions
    cardActionChoiceDecision: function (decision) {
        var id = decision.getAttribute("id");
        var text = decision.getAttribute("text");

        var cardIds = this.getDecisionParameters(decision, "cardId");
        var blueprintIds = this.getDecisionParameters(decision, "blueprintId");
        var actionIds = this.getDecisionParameters(decision, "actionId");
        var actionTexts = this.getDecisionParameters(decision, "actionText");
        var isYourTurn = this.getDecisionParameters(decision, "yourTurn");
        var isAutoPassEligible = this.getDecisionParameters(decision, "autoPassEligible");
        var noPass = this.getDecisionParameters(decision, "noPass");
        var noLongDelay = this.getDecisionParameters(decision, "noLongDelay");
        var isRevertEligible = this.getDecisionParameters(decision, "revertEligible");
        var testingTexts = this.getDecisionParameters(decision, "testingText");
        var backSideTestingTexts = this.getDecisionParameters(decision, "backSideTestingText");
        var horizontals = this.getDecisionParameters(decision, "horizontal");

        var that = this;

        if (cardIds.length == 0) {
            if (!this.replayMode) {
                // If there are no valid actions, then wait a brief period of time before invoking decision.
                // This is to simulate a user choosing to 'Pass' as if there were actions to choose from.
                // Otherwise, the opponent will see the decision made so quickly that the opponent could infer that
                // there were no valid actions to choose from.
                setTimeout(function () {
                    that.decisionFunction(id, "");
                }, this.settingsMimicDecisionDelayEnabled ? ((noLongDelay ? 1 : this.settingsMimicDecisionDelayTime) * 1000) : 250);
            }
            return;
        }

        var selectedCardIds = new Array();

        if (this.alertText != null) {
            this.alertTextMsg = text;
            this.alertText.html(this.alertTextMsg);
        }
        if (this.alertBox != null)
            this.alertBox.css({ "border-radius": "0px", "border-color": "#7f7fff", "border-width": "1px" });

        var processButtons = function () {
            if (that.alertButtons != null)
                that.alertButtons.html("");
            if (noPass != "true" && selectedCardIds.length == 0) {
                if (that.alertButtons != null) {
                    that.alertButtons.append("<button id='Pass' style='font-size: 1.4em'>Pass</button>");
                    if (isRevertEligible == "true") {
                        that.alertButtons.append("<button id='Revert' style='float: right'>Revert</button>");
                    }
                }
                $("#Pass").button().click(function () {
                    finishChoice(false);
                });
                // The new table: nothing but what could be done at any time, so never again is an answer too
                var standing = that.passing && $("body").hasClass("new-table") ? that.passing.standingCards(decision) : [];
                if (standing.length > 0 && that.alertButtons != null) {
                    $("<button type='button' class='dontAskAgain'></button>").text(standing.length == 1 ? "Don't ask me about this again" : "Don't ask me about these again").appendTo(that.alertButtons).click(function () {
                        // The answer goes out once the server knows, or the same card could be asked about at once
                        var button = $(this).prop("disabled", true), left = standing.length;
                        standing.forEach(function (blueprintId) {
                            that.passing.mark(blueprintId, "NEVER", undefined, function () {
                                if (--left == 0 && button.closest("body").length && that.pendingDecisionId == id) finishChoice(false);
                            });
                        });
                    });
                }
                if (isRevertEligible == "true") {
                    $("#Revert").button().click(function () {
                        finishChoice(true);
                    });
                }
            }
            if (selectedCardIds.length > 0) {
                if (that.alertButtons != null) {
                    that.alertButtons.append("<button id='ClearSelection'>Reset choice</button>");
                    that.alertButtons.append("<button id='Done' style='float: right'>Done</button>");
                }
                $("#Done").button().click(function () {
                    finishChoice(false);
                });
                $("#ClearSelection").button().click(function () {
                    resetChoice();
                });
            }
        };

        var finishChoice = function (isRevert) {
            that.stopDecisionCountdown();
            if (that.alertText != null) {
                that.alertTextMsg = "";
                that.alertText.html(that.alertTextMsg);
            }
            if (that.alertBox != null)
                that.alertBox.css({ "border-radius": "0px", "border-color": "", "border-width": "1px" });
            if (that.alertButtons != null)
                that.alertButtons.html("");
            that.clearSelection();
            $(".card").each(
                function () {
                    var card = $(this).data("card");
                    if (card.zone == "EXTRA")
                        $(this).remove();
                });
            that.extraActionsGroup.layoutCards();
            if (isRevert) {
                that.decisionFunction(id, "revert");
            }
            else {
                that.decisionFunction(id, "" + selectedCardIds);
            }
        };

        var resetChoice = function () {
            selectedCardIds = new Array();
            that.clearSelection();
            // Rebuild temporary action cards from original IDs, not extra-prefixed IDs.
            $(".card").each(function () {
                if ($(this).data("card").zone == "EXTRA") $(this).remove();
            });
            cardIds = that.getDecisionParameters(decision, "cardId");
            allowSelection();
            processButtons();
        };

        var allowSelection = function () {
            var hasVirtual = false;

            for (var i = 0; i < cardIds.length; i++) {
                var cardId = cardIds[i];
                var actionId = actionIds[i];
                var actionText = actionTexts[i];
                var blueprintId = blueprintIds[i];
                var testingText = testingTexts[i];
                if (testingText == "null") {
                    testingText = null;
                }
                var backSideTestingText = backSideTestingTexts[i];
                if (backSideTestingText == "null") {
                    backSideTestingText = null;
                }
                var horizontal = horizontals[i] === "true";

                if (blueprintId == "inPlay") {
                    var cardIdElem = $(".card:cardId(" + cardId + ")");
                    if (cardIdElem.data("action") == null) {
                        cardIdElem.data("action", new Array());
                    }

                    var actions = cardIdElem.data("action");
                    actions.push({ actionId: actionId, actionText: actionText });
                } else {
                    hasVirtual = true;
                    cardIds[i] = "extra" + cardId;
                    var card = new Card(blueprintId, testingText, backSideTestingText, horizontal, "EXTRA", "extra" + cardId, null);

                    var cardDiv = that.createCardDiv(card);
                    $(cardDiv).css({ opacity: "0.8" });

                    $("#main").append(cardDiv);

                    var cardIdElem = $(".card:cardId(extra" + cardId + ")");
                    if (cardIdElem.data("action") == null) {
                        cardIdElem.data("action", new Array());
                    }

                    var actions = cardIdElem.data("action");
                    actions.push({ actionId: actionId, actionText: actionText });
                }
            }

            if (hasVirtual) {
                that.extraActionsGroup.layoutCards();
            }

            that.selectionFunction = function (cardId, event) {
                var cardIdElem = $(".card:cardId(" + cardId + ")");
                var actions = cardIdElem.data("action");

                var selectActionFunction = function (actionId) {
                    selectedCardIds.push(actionId);
                    if (that.settingsAutoAccept) {
                        finishChoice();
                    } else {
                        that.clearSelection();
                        $(".card:cardId(" + cardId + ")").addClass("selectedCard");
                        that.selectionFunction = function (selectedId) {
                            if (selectedId === cardId) resetChoice();
                        };
                        processButtons();
                    }
                };

                var card = cardIdElem.data("card");

                if (actions.length == 1 && (card.zone == "TOP_OF_RESERVE_DECK" || card.zone == "TOP_OF_FORCE_PILE")) {
                    var action = actions[0];
                    selectActionFunction(action.actionId);
                } else {
                    that.createActionChoiceContextMenu(actions, event, selectActionFunction, card);
                }
            };

            that.attachSelectionFunctions(cardIds, false, false);
            if (isAutoPassEligible == "true") {
                that.startDecisionCountdown(isYourTurn == "true", finishChoice);
            }
        };

        allowSelection();
        if (!this.replayMode) {
            processButtons();
            this.playSound(this.awaitActionSound);
        }

        $(':button').blur();
    },
    
    /*
    * Looks up a given element and, assuming it is the id of an <audio> tag, plays that sound
    * once. By default, only plays if the window currently has focus.
    */
    playSound: function(soundId, checkForFocus = true) {
        var myAudio = document.getElementById(soundId);
        if (myAudio == null)
            return;
        if(!checkForFocus || (!document.hasFocus() || document.hidden || document.msHidden || document.webkitHidden))
        {
            try {
                myAudio.currentTime = 0;
                var promise = myAudio.play();
                if (promise !== undefined)
                    promise.catch(function () {});
            } catch (e) {
            }
        }
    },

    createExamineContextMenu: function (event, card) {
        var that = this;

        // Remove context menus that may be showing
        $(".contextMenu").remove();

        var div = $("<ul class='contextMenu'></ul>");
        div.append("<li><a href='#examine'>Examine</a></li>");

        $("#main").append(div);

        var contextMenuWidth = 250;
        var x = event.pageX;
        var y = event.pageY;
        if ((x + contextMenuWidth) > this.windowWidth) {
            x = event.pageX - contextMenuWidth;
        }
        $(div).css({ left: x, top: y }).fadeIn(150);

        $(div).find('A').mouseover(
            function () {
                $(div).find('LI.hover').removeClass('hover');
                $(this).parent().addClass('hover');
            }).mouseout(function () {
                $(div).find('LI.hover').removeClass('hover');
            });

        // Capture-phase mousedown so a left-click on a card (which stops bubble) still dismisses.
        var getRidOfContextMenu = function (e) {
            if (e && $(e.target).closest(div).length) {
                return;
            }
            $(div).remove();
            document.removeEventListener("mousedown", getRidOfContextMenu, true);
            return false;
        };

        $(div).find('A').unbind('click');
        $(div).find('LI:not(.disabled) A').click(function () {
            document.removeEventListener("mousedown", getRidOfContextMenu, true);
            $(".contextMenu").remove();
            that.displayCardInfo(card);
            return false;
        });

        setTimeout(function () {
            document.addEventListener("mousedown", getRidOfContextMenu, true);
        }, 0);
    },

    createActionChoiceContextMenu: function (actions, event, selectActionFunction, card) {
        var that = this;

        // Remove context menus that may be showing
        $(".contextMenu").remove();

        var div = $("<ul class='contextMenu'></ul>");
        var prevActionText = null;
        for (var i = 0; i < actions.length; i++) {
            var action = actions[i];
            var text = action.actionText;
            if (text != prevActionText || (!card.zone == "TOP_OF_RESERVE_DECK" && !card.zone == "TOP_OF_FORCE_PILE")) {
                div.append("<li><a href='#" + action.actionId + "'>" + text + "</a></li>");
            }
            prevActionText = text;
        }

        // The new table, when it is another player's move: whether to be asked about this card at all
        if (this.passing && this.passing.state && (this.classicSeats || $("body").hasClass("new-table")) && this.currentPlayerId != this.bottomPlayerId && !/^TOP_OF_/.test(card.zone)) {
            var blueprintId = this.passing.blueprintOf(card), marked = (this.passing.markOf(blueprintId) || {}).value;
            div.append("<li class='askAbout'><a href='#' data-ask='" + (marked == "ALWAYS" ? "NONE" : "ALWAYS") + "'>" + (marked == "ALWAYS" ? "Take back: always ask me" : "Always ask me about this") + "</a></li>"
                + "<li class='askAbout'><a href='#' data-ask='" + (marked == "NEVER" ? "NONE" : "NEVER") + "'>" + (marked == "NEVER" ? "Take back: never ask me" : "Never ask me about this") + "</a></li>");
        }

        $("#main").append(div);
        // While an action choice menu is being shown, disable the click to zoom location
        that.clickToZoomLocationDisabled = true;

        var contextMenuWidth = 250;
        var x = event.pageX;
        var y = event.pageY;
        if ((x + contextMenuWidth) > this.windowWidth) {
            x = event.pageX - contextMenuWidth;
        }
        $(div).css({ left: x, top: y }).fadeIn(150);

        $(div).find('A').mouseover(
            function () {
                $(div).find('LI.hover').removeClass('hover');
                $(this).parent().addClass('hover');
            }).mouseout(function () {
                $(div).find('LI.hover').removeClass('hover');
            });

        var getRidOfContextMenu = function () {
            $(div).remove();
            $(document).unbind("click", getRidOfContextMenu);

            // Now that an action choice menu is no longer being shown, enable the click to zoom location
            that.clickToZoomLocationDisabled = false;

            return false;
        };

        // When items are selected
        $(div).find('A').unbind('click');
        $(div).find('LI:not(.disabled) A').click(function () {
            $(document).unbind('click', getRidOfContextMenu);
            $(".contextMenu").remove();

            // Now that an action choice menu is no longer being shown, enable the click to zoom location
            that.clickToZoomLocationDisabled = false;

            if ($(this).attr("data-ask")) {
                that.passing.mark(that.passing.blueprintOf(card), $(this).attr("data-ask"));
                return false;
            }
            var actionId = $(this).attr('href').substr(1);
            selectActionFunction(actionId);
            return false;
        });

        // Hide bindings
        setTimeout(function () { // Delay for Mozilla
            $(document).click(getRidOfContextMenu);
        }, 0);
    },

    // Choosing one action to resolve, for example required triggered actions
    actionChoiceDecision: function (decision) {
        var id = decision.getAttribute("id");
        var text = decision.getAttribute("text");

        var blueprintIds = this.getDecisionParameters(decision, "blueprintId");
        var actionIds = this.getDecisionParameters(decision, "actionId");
        var actionTexts = this.getDecisionParameters(decision, "actionText");
        var testingTexts = this.getDecisionParameters(decision, "testingText");
        var backSideTestingTexts = this.getDecisionParameters(decision, "backSideTestingText");
        var horizontals = this.getDecisionParameters(decision, "horizontal");

        var that = this;

        var selectedActionIds = new Array();

        this.cardActionDialog
            .html("<div id='arbitraryChoice'></div>")
            .dialog("option", "title", text);

        var cardIds = new Array();

        for (var i = 0; i < blueprintIds.length; i++) {
            var blueprintId = blueprintIds[i];
            var testingText = testingTexts[i];
            if (testingText == "null") {
                testingText = null;
            }
            var backSideTestingText = backSideTestingTexts[i];
            if (backSideTestingText == "null") {
                backSideTestingText = null;
            }
            var horizontal = horizontals[i] === "true";

            cardIds.push("temp" + i);
            var card = new Card(blueprintId, testingText, backSideTestingText, horizontal, "SPECIAL", "temp" + i, null);

            var cardDiv = this.createCardDiv(card, actionTexts[i]);

            $("#arbitraryChoice").append(cardDiv);
        }

        var finishChoice = function () {
            that.cardActionDialog.dialog("close");
            $("#arbitraryChoice").html("");
            that.clearSelection();
            that.decisionFunction(id, "" + selectedActionIds);
        };

        var resetChoice = function () {
            selectedActionIds = new Array();
            that.clearSelection();
            allowSelection();
            processButtons();
        };

        var processButtons = function () {
            var buttons = {};
            if (selectedActionIds.length > 0) {
                buttons["Clear selection"] = function () {
                    resetChoice();
                    processButtons();
                };
                buttons["Done"] = function () {
                    finishChoice();
                };
            }
            that.cardActionDialog.dialog("option", "buttons", buttons);
        };

        var allowSelection = function () {
            that.selectionFunction = function (cardId) {
                var actionId = actionIds[parseInt(cardId.substring(4))];
                selectedActionIds.push(actionId);

                that.clearSelection();

                if (this.settingsAutoAccept) {
                    finishChoice();
                } else {
                    processButtons();
                    $(".card:cardId(" + cardId + ")").addClass("selectedCard");
                        that.selectionFunction = function (selectedId) {
                            if (selectedId === cardId) resetChoice();
                        };
                }
            };

            that.attachSelectionFunctions(cardIds, true, false);
        };

        allowSelection();
        if (!this.replayMode) {
            processButtons();
            this.playSound(this.awaitActionSound);
        }

        openSizeDialog(this.cardActionDialog);
        this.arbitraryDialogResize(false);
        $('.ui-dialog :button').blur();
    },

    // Choosing some number of cards, for example to target
    cardSelectionDecision: function (decision) {
        var id = decision.getAttribute("id");
        var text = decision.getAttribute("text");

        var min = this.getDecisionParameter(decision, "min");
        var max = this.getDecisionParameter(decision, "max");
        var cardIds = this.getDecisionParameters(decision, "cardId");
        var passTo = this.nextToAsk(decision);
        text += this.passNote(decision, passTo);

        var that = this;

        if (this.alertText != null) {
            this.alertTextMsg = text;
            this.alertText.html(this.alertTextMsg);
        }
        if (this.alertBox != null)
            this.alertBox.css({ "border-radius": "0px", "border-color": "#7faf7f", "border-width": "2px" });

        var selectedCardIds = new Array();

        var finishChoice = function () {
            if (that.alertText != null) {
                that.alertTextMsg = "";
                that.alertText.html(that.alertTextMsg);
            }
            if (that.alertBox != null)
                that.alertBox.css({ "border-radius": "0px", "border-color": "", "border-width": "1px" });
            if (that.alertButtons != null)
                that.alertButtons.html("");
            that.clearSelection();
            that.decisionFunction(id, "" + selectedCardIds);
        };

        var resetChoice = function () {
            selectedCardIds = new Array();
            that.clearSelection();
            allowSelection();
            processButtons();
        };

        var processButtons = function () {
            if (that.alertButtons != null)
                that.alertButtons.html("");
            if (selectedCardIds.length > 0) {
                if (that.alertButtons != null)
                    that.alertButtons.append("<button id='ClearSelection'>Reset choice</button>");
                $("#ClearSelection").button().click(function () {
                    resetChoice();
                });
            }
            if (selectedCardIds.length >= min) {
                if (that.alertButtons != null)
                    that.alertButtons.append($("<button id='Done' style='float: right'>Done</button>").text(passTo && selectedCardIds.length == 0 ? "Pass to " + passTo : "Done"));
                $("#Done").button().click(function () {
                    finishChoice();
                });
            }
        };

        var allowSelection = function () {
            that.selectionFunction = function (cardId) {
                if (cardIds.indexOf(cardId) < 0) return;
                var index = selectedCardIds.indexOf(cardId);
                if (index >= 0) selectedCardIds.splice(index, 1);
                else if (selectedCardIds.length < max) selectedCardIds.push(cardId);
                else return;
                if (index < 0 && selectedCardIds.length == max && that.settingsAutoAccept) {
                    finishChoice();
                    return;
                }
                that.refreshCardSelection(cardIds, selectedCardIds, max);
                processButtons();
            };
            that.refreshCardSelection(cardIds, selectedCardIds, max);
        };

        allowSelection();
        if (!this.replayMode) {
            processButtons();
            this.playSound(this.awaitActionSound);
        }
    },

    addLocationDiv: function (index, systemName) {
        var that = this;
        if (index == null || index === "")
            return;
        index = parseInt(index, 10);
        if (isNaN(index))
            return;

        // Increment locationIndex for existing cards on the table to the right of the added location
        var locationBeforeCount = this.locationDivs.length;
        for (var i = locationBeforeCount - 1; i >= index; i--) {
            this.locationDivs[i].data("locationIndex", i + 1)

            var otherCards1 = this.opponentSideOfLocationGroups[i].getCardElems();
            for (var j = 0; j < otherCards1.length; j++) {
                var cardData = $(otherCards1[j]).data("card");
                cardData.locationIndex = i + 1;
            }
            this.opponentSideOfLocationGroups[i].locationIndex = i + 1;

            var otherCards2 = this.opponentInBattleGroups[i].getCardElems();
            for (var j = 0; j < otherCards2.length; j++) {
                var cardData = $(otherCards2[j]).data("card");
                cardData.locationIndex = i + 1;
            }
            this.opponentInBattleGroups[i].locationIndex = i + 1;

            var otherCards3 = this.opponentInDuelOrLightsaberCombatGroups[i].getCardElems();
            for (var j = 0; j < otherCards3.length; j++) {
                var cardData = $(otherCards3[j]).data("card");
                cardData.locationIndex = i + 1;
            }
            this.opponentInDuelOrLightsaberCombatGroups[i].locationIndex = i + 1;

            var otherCards4 = this.locationCardGroups[i].getCardElems();
            for (var j = 0; j < otherCards4.length; j++) {
                var cardData = $(otherCards4[j]).data("card");
                cardData.locationIndex = i + 1;
            }
            this.locationCardGroups[i].locationIndex = i + 1;

            var otherCards5 = this.playerInDuelOrLightsaberCombatGroups[i].getCardElems();
            for (var j = 0; j < otherCards5.length; j++) {
                var cardData = $(otherCards5[j]).data("card");
                cardData.locationIndex = i + 1;
            }
            this.playerInDuelOrLightsaberCombatGroups[i].locationIndex = i + 1;

            var otherCards6 = this.playerInBattleGroups[i].getCardElems();
            for (var j = 0; j < otherCards6.length; j++) {
                var cardData = $(otherCards6[j]).data("card");
                cardData.locationIndex = i + 1;
            }
            this.playerInBattleGroups[i].locationIndex = i + 1;

            var otherCards7 = this.playerSideOfLocationGroups[i].getCardElems();
            for (var j = 0; j < otherCards7.length; j++) {
                var cardData = $(otherCards7[j]).data("card");
                cardData.locationIndex = i + 1;
            }
            this.playerSideOfLocationGroups[i].locationIndex = i + 1;

            var otherCards8 = this.attackingInAttackGroups[i].getCardElems();
            for (var j = 0; j < otherCards8.length; j++) {
                var cardData = $(otherCards8[j]).data("card");
                cardData.locationIndex = i + 1;
            }
            this.attackingInAttackGroups[i].locationIndex = i + 1;

            var otherCards9 = this.defendingInAttackGroups[i].getCardElems();
            for (var j = 0; j < otherCards9.length; j++) {
                var cardData = $(otherCards9[j]).data("card");
                cardData.locationIndex = i + 1;
            }
            this.defendingInAttackGroups[i].locationIndex = i + 1;
        }

        if (this.zoomedInLocationIndex != null && this.zoomedInLocationIndex >= index) {
            this.zoomedInLocationIndex++;
        }

        if (this.battleLocationIndex != null && this.battleLocationIndex >= index) {
            this.battleLocationIndex++;
        }

        if (this.attackLocationIndex != null && this.attackLocationIndex >= index) {
            this.attackLocationIndex++;
        }

        if (this.duelOrLightsaberCombatLocationIndex != null && this.duelOrLightsaberCombatLocationIndex >= index) {
            this.duelOrLightsaberCombatLocationIndex++;
        }

        var newDiv = $("<div class='ui-widget-content locationDiv'></div>");
        newDiv.css({ "border-radius": "0px", "border-color": "#111111", "border-width": "2px" });
        newDiv.data("locationIndex", index);
        newDiv.data("systemName", systemName);
        $("#main").append(newDiv);

        this.locationDivs.splice(index, 0, newDiv);

        var newLightPowerAtLocationDiv = $("<div class='powerAtLocationDiv'></div>");
        newLightPowerAtLocationDiv.css({ visibility: "hidden" });
        newDiv.append(newLightPowerAtLocationDiv);
        this.lightPowerAtLocationDivs.splice(index, 0, newLightPowerAtLocationDiv);

        var newDarkPowerAtLocationDiv = $("<div class='powerAtLocationDiv'></div>");
        newDarkPowerAtLocationDiv.css({ visibility: "hidden" });
        newDiv.append(newDarkPowerAtLocationDiv);
        this.darkPowerAtLocationDivs.splice(index, 0, newDarkPowerAtLocationDiv);

        var newGrp1 = new TableCardGroup($("#main"), function (card) {
            return (card.zone == "AT_LOCATION" && card.locationIndex == this.locationIndex && card.owner != that.bottomPlayerId && card.inBattle != true && card.inDuelOrLightsaberCombat != true && card.attackingInAttack != true && card.defendingInAttack != true);
        }, false, index, null);
        this.opponentSideOfLocationGroups.splice(index, 0, newGrp1);

        var newGrp2 = new TableCardGroup($("#main"), function (card) {
            return ((card.zone == "AT_LOCATION" && card.locationIndex == this.locationIndex || card.battlesFromAboard && that.battleLocationIndex == this.locationIndex) && card.owner != that.bottomPlayerId && card.inBattle == true && card.inDuelOrLightsaberCombat != true);
        }, false, index, null);
        this.opponentInBattleGroups.splice(index, 0, newGrp2);

        var newGrp3 = new TableCardGroup($("#main"), function (card) {
            return (card.zone == "AT_LOCATION" && card.locationIndex == this.locationIndex && card.owner != that.bottomPlayerId && card.inDuelOrLightsaberCombat == true);
        }, false, index, null);
        this.opponentInDuelOrLightsaberCombatGroups.splice(index, 0, newGrp3);

        var newGrp4 = new TableCardGroup($("#main"), function (card) {
            return ((card.zone == "LOCATIONS" || card.zone == "BETWEEN_SITES") && card.locationIndex == this.locationIndex);
        }, false, index, this.bottomPlayerId);
        this.locationCardGroups.splice(index, 0, newGrp4);

        var newGrp5 = new TableCardGroup($("#main"), function (card) {
            return (card.zone == "AT_LOCATION" && card.locationIndex == this.locationIndex && card.owner == that.bottomPlayerId && card.inDuelOrLightsaberCombat == true);
        }, false, index, null);
        this.playerInDuelOrLightsaberCombatGroups.splice(index, 0, newGrp5);

        var newGrp6 = new TableCardGroup($("#main"), function (card) {
            return ((card.zone == "AT_LOCATION" && card.locationIndex == this.locationIndex || card.battlesFromAboard && that.battleLocationIndex == this.locationIndex) && card.owner == that.bottomPlayerId && card.inBattle == true && card.inDuelOrLightsaberCombat != true);
        }, false, index, null);
        this.playerInBattleGroups.splice(index, 0, newGrp6);

        var newGrp7 = new TableCardGroup($("#main"), function (card) {
            return (card.zone == "AT_LOCATION" && card.locationIndex == this.locationIndex && card.owner == that.bottomPlayerId && card.inBattle != true && card.inDuelOrLightsaberCombat != true && card.attackingInAttack != true && card.defendingInAttack != true);
        }, false, index, null);
        this.playerSideOfLocationGroups.splice(index, 0, newGrp7);

        var newGrp8 = new TableCardGroup($("#main"), function (card) {
            return (card.zone == "AT_LOCATION" && card.locationIndex == this.locationIndex && card.attackingInAttack == true);
        }, false, index, null);
        this.attackingInAttackGroups.splice(index, 0, newGrp8);

        var newGrp9 = new TableCardGroup($("#main"), function (card) {
            return (card.zone == "AT_LOCATION" && card.locationIndex == this.locationIndex && card.defendingInAttack == true);
        }, false, index, null);
        this.defendingInAttackGroups.splice(index, 0, newGrp9);

        this.layoutUI(false);
    },

    removeLocationDiv: function (index) {
        var that = this;

        // Remove the groups for this location index from the array (and the location div from the DOM)
        this.locationDivs.splice(index, 1)[0].remove();
        this.opponentSideOfLocationGroups.splice(index, 1);
        this.opponentInBattleGroups.splice(index, 1);
        this.opponentInDuelOrLightsaberCombatGroups.splice(index, 1);
        this.locationCardGroups.splice(index, 1);
        this.playerInDuelOrLightsaberCombatGroups.splice(index, 1);
        this.playerInBattleGroups.splice(index, 1);
        this.playerSideOfLocationGroups.splice(index, 1);
        this.darkPowerAtLocationDivs.splice(index, 1)[0].remove();
        this.lightPowerAtLocationDivs.splice(index, 1)[0].remove();
        this.attackingInAttackGroups.splice(index, 1);
        this.defendingInAttackGroups.splice(index, 1);

        // Decrement locationIndex for existing cards on the table to the right of the added location
        var locationAfterCount = this.locationDivs.length;
        for (var i = index; i < locationAfterCount; i++) {
            this.locationDivs[i].data("locationIndex", i)

            var otherCards1 = this.opponentSideOfLocationGroups[i].getCardElems();
            for (var j = 0; j < otherCards1.length; j++) {
                var cardData = $(otherCards1[j]).data("card");
                cardData.locationIndex = i;
            }
            this.opponentSideOfLocationGroups[i].locationIndex = i;

            var otherCards2 = this.opponentInBattleGroups[i].getCardElems();
            for (var j = 0; j < otherCards2.length; j++) {
                var cardData = $(otherCards2[j]).data("card");
                cardData.locationIndex = i;
            }
            this.opponentInBattleGroups[i].locationIndex = i;

            var otherCards3 = this.opponentInDuelOrLightsaberCombatGroups[i].getCardElems();
            for (var j = 0; j < otherCards3.length; j++) {
                var cardData = $(otherCards3[j]).data("card");
                cardData.locationIndex = i;
            }
            this.opponentInDuelOrLightsaberCombatGroups[i].locationIndex = i;

            var otherCards4 = this.locationCardGroups[i].getCardElems();
            for (var j = 0; j < otherCards4.length; j++) {
                var cardData = $(otherCards4[j]).data("card");
                cardData.locationIndex = i;
            }
            this.locationCardGroups[i].locationIndex = i;

            var otherCards5 = this.playerInDuelOrLightsaberCombatGroups[i].getCardElems();
            for (var j = 0; j < otherCards5.length; j++) {
                var cardData = $(otherCards5[j]).data("card");
                cardData.locationIndex = i;
            }
            this.playerInDuelOrLightsaberCombatGroups[i].locationIndex = i;

            var otherCards6 = this.playerInBattleGroups[i].getCardElems();
            for (var j = 0; j < otherCards6.length; j++) {
                var cardData = $(otherCards6[j]).data("card");
                cardData.locationIndex = i;
            }
            this.playerInBattleGroups[i].locationIndex = i;

            var otherCards7 = this.playerSideOfLocationGroups[i].getCardElems();
            for (var j = 0; j < otherCards7.length; j++) {
                var cardData = $(otherCards7[j]).data("card");
                cardData.locationIndex = i;
            }
            this.playerSideOfLocationGroups[i].locationIndex = i;

            var otherCards8 = this.attackingInAttackGroups[i].getCardElems();
            for (var j = 0; j < otherCards8.length; j++) {
                var cardData = $(otherCards8[j]).data("card");
                cardData.locationIndex = i;
            }
            this.attackingInAttackGroups[i].locationIndex = i;

            var otherCards9 = this.defendingInAttackGroups[i].getCardElems();
            for (var j = 0; j < otherCards9.length; j++) {
                var cardData = $(otherCards9[j]).data("card");
                cardData.locationIndex = i;
            }
            this.defendingInAttackGroups[i].locationIndex = i;
        }

        if (this.zoomedInLocationIndex != null && this.zoomedInLocationIndex > index) {
            this.zoomedInLocationIndex--;
        }

        if (this.battleLocationIndex != null && this.battleLocationIndex > index) {
            this.battleLocationIndex--;
        }

        if (this.attackLocationIndex != null && this.attackLocationIndex > index) {
            this.attackLocationIndex--;
        }

        if (this.duelOrLightsaberCombatLocationIndex != null && this.duelOrLightsaberCombatLocationIndex > index) {
            this.duelOrLightsaberCombatLocationIndex--;
        }
    },

    persistGameSettings: function () {
        saveToCookie("foilPresentation", Card.getFoilPresentation());
        saveToCookie("animation-speed", "" + this.animationSpeedValue);
        var bg = $("#gameBackgroundSetting").val();
        if (bg)
            saveToCookie("gameBackgroundSetting", bg);
        if (this.autoZoom)
            saveToCookie(this.autoZoom.cookieName, "" + this.autoZoom.showPreviewImage);
        if (!this.replayMode) {
            saveToCookie("autoPassYourTurnEnabled", "" + this.settingsAutoPassYourTurnEnabled);
            saveToCookie("autoPassYourTurnCountdown", "" + this.settingsAutoPassYourTurnCountdown);
            saveToCookie("autoPassOpponentsTurnEnabled", "" + this.settingsAutoPassOpponentsTurnEnabled);
            saveToCookie("autoPassOpponentsTurnCountdown", "" + this.settingsAutoPassOpponentsTurnCountdown);
            saveToCookie("mimicDecisionDelayEnabled", "" + this.settingsMimicDecisionDelayEnabled);
            saveToCookie("mimicDecisionDelayTime", "" + this.settingsMimicDecisionDelayTime);
            saveToCookie("autoAccept", "" + this.settingsAutoAccept);
            saveToCookie("alwaysDropDown", "" + this.settingsAlwaysDropDown);
            saveToCookie("cardActionsSilent", "" + this.settingsCardActionsSilent);
        }
        saveToCookie("timerAudioMuted", "" + this.timerAudioMuted);
        var serialized = [];
        for (var j = 0; j < this.timerAlertRules.length; j++)
            serialized.push(this.timerAlertRules[j].below + ":" + this.timerAlertRules[j].every);
        saveToCookie("timerAlertRules", serialized.join(","));
    },

    loadTimerSettings: function () {
        this.timerAudioMuted = loadFromCookie("timerAudioMuted", "false") === "true";
        var stored = loadFromCookie("timerAlertRules", "600:30,300:10,60:1");
        var parsed = [];
        var parts = ("" + stored).split(",");
        for (var i = 0; i < parts.length; i++) {
            var pair = parts[i].split(":");
            var below = parseInt(pair[0]);
            var every = parseInt(pair[1]);
            if (!isNaN(below) && !isNaN(every))
                parsed.push({below: below, every: every});
        }
        if (parsed.length > 0)
            this.timerAlertRules = parsed;
    },

    parseTime: function (value) {
        var sign = (value < 0) ? "-" : "";
        value = Math.abs(value);
        var hours = Math.floor(value / 3600);
        var minutes = Math.floor(value / 60) % 60;
        var seconds = value % 60;
        if (hours > 0)
            return sign + hours + ":" + ((minutes < 10) ? ("0" + minutes) : minutes) + ":" + ((seconds < 10) ? ("0" + seconds) : seconds);
        return sign + minutes + ":" + ((seconds < 10) ? ("0" + seconds) : seconds);
    },

    timerAlertsApply: function () {
        return this.spectatorMode === false && !this.replayMode;
    },

    initializeTimerUI: function () {
        if (!this.timerAlertsApply()) {
            $(".timer-control").remove();
            return;
        }
        if (this.timerMuteToggle == null) {
            this.initializeTimerMuteToggle();
            this.initializeTimerAlertSettings();
            $(".timer-control").show();
        }
    },

    getOwnClockElem: function () {
        if (this.allPlayerIds == null)
            return null;
        var index = this.getPlayerIndex(this.bottomPlayerId);
        if (index < 0)
            return null;
        return $("#clock" + index);
    },

    startTimerTick: function () {
        var that = this;
        if (this.gameEnded || !this.timerAlertsApply()) {
            this.stopTimerTick();
            return;
        }
        if (this.countdownIntervalId)
            return;
        this.timerLastTickSeconds = this.totalTime;
        this.decisionLastRemaining = this.decisionRemaining();
        this.countdownIntervalId = window.setInterval(function () {
            if (that.gameEnded) {
                that.stopTimerTick();
                return;
            }
            if (that.allPlayerIds == null)
                return;
            if (that.ownDecisionPending) {
                that.totalTime -= 1;
                that.decisionTime += 1;
                that.lastClockValues[that.bottomPlayerId] = that.totalTime;
                var decisionRemaining = that.decisionRemaining();
                if (that.totalTime <= -1 || (decisionRemaining != null && decisionRemaining <= -1)) {
                    that.renderDecisionClock();
                    var ownClock = that.getOwnClockElem();
                    if (ownClock != null)
                        ownClock.text(that.parseTime(that.totalTime));
                    that.markExpiredTimers();
                    that.stopTimerTick();
                    return;
                }
                that.renderDecisionClock();
                var clock = that.getOwnClockElem();
                if (clock != null)
                    clock.text(that.parseTime(that.totalTime));
                that.updateTimerVisual(that.totalTime);
                that.fireTimerCues(that.timerLastTickSeconds, that.totalTime);
                that.timerLastTickSeconds = that.totalTime;
                var remaining = that.decisionRemaining();
                that.fireDecisionCues(that.decisionLastRemaining, remaining);
                that.decisionLastRemaining = remaining;
            } else {
                for (var participantId in that.lastClockValues) {
                    if (!that.lastClockValues.hasOwnProperty(participantId))
                        continue;
                    if (participantId == that.bottomPlayerId)
                        continue;
                    that.lastClockValues[participantId] -= 1;
                    var index = that.getPlayerIndex(participantId);
                    if (index >= 0)
                        $("#clock" + index).text(that.parseTime(that.lastClockValues[participantId]));
                    if (that.lastClockValues[participantId] <= 0)
                        that.markExpiredTimers();
                }
            }
        }, 1000);
    },

    decisionRemaining: function () {
        if (!this.decisionLimit || this.decisionLimit <= 0)
            return null;
        return this.decisionLimit - this.decisionTime;
    },

    renderDecisionClock: function () {
        var clock = $("#clock-1");
        if (clock.length == 0)
            return;
        if (!this.timerAlertsApply() || !this.decisionLimit || this.decisionLimit <= 0
                || (!this.countdownIntervalId && this.decisionTime <= 0)) {
            clock.removeClass("has-limit timer-warn timer-danger timer-expired").text("");
            return;
        }
        var text = this.parseTime(this.decisionTime) + " / " + this.parseTime(this.decisionLimit);
        clock.addClass("has-limit").text(text);
        if (!this.timerAlertsApply() || this.gameEnded)
            return;
        var remaining = this.decisionRemaining();
        clock.removeClass("timer-warn timer-danger");
        if (remaining != null && remaining > 0)
            clock.removeClass("timer-expired");
        if (remaining != null) {
            if (remaining < 30)
                clock.addClass("timer-danger");
            else if (remaining < 60 || remaining < this.decisionLimit / 4)
                clock.addClass("timer-warn");
        }
    },

    fireDecisionCues: function (previousRemaining, remaining) {
        if (!this.timerAlertsApply() || previousRemaining == null || remaining == null || remaining >= previousRemaining)
            return;
        var cue = false;
        for (var s = remaining; s < previousRemaining; s++) {
            if (s == 60 || s == 30 || s == 10 || (s > 0 && s < 10)) {
                cue = true;
                break;
            }
        }
        if (!cue)
            return;
        this.pulseClock($("#clock-1"));
        if (!this.timerAudioMuted)
            this.playSound("timerAlert", false);
    },

    markExpiredTimers: function () {
        if (this.allPlayerIds == null)
            return;
        for (var participantId in this.lastClockValues) {
            if (!this.lastClockValues.hasOwnProperty(participantId))
                continue;
            var index = this.getPlayerIndex(participantId);
            if (index >= 0 && this.lastClockValues[participantId] <= 0)
                $("#clock" + index).removeClass("timer-warn timer-danger timer-pulse").addClass("timer-expired");
        }
        if (this.decisionLimit > 0 && this.decisionTime >= this.decisionLimit)
            $("#clock-1").removeClass("timer-warn timer-danger timer-pulse").addClass("timer-expired");
    },

    stopTimerTick: function () {
        if (this.countdownIntervalId) {
            clearInterval(this.countdownIntervalId);
            this.countdownIntervalId = 0;
        }
        this.timerLastTickSeconds = null;
    },

    updateTimerVisual: function (secondsLeft) {
        if (!this.timerAlertsApply())
            return;
        var clock = this.getOwnClockElem();
        if (clock == null || this.gameEnded)
            return;
        clock.addClass("timer-own");
        clock.removeClass("timer-warn timer-danger");
        if (secondsLeft > 0)
            clock.removeClass("timer-expired");
        if (secondsLeft < 300)
            clock.addClass("timer-danger");
        else if (secondsLeft < 600)
            clock.addClass("timer-warn");
    },

    pulseClock: function (clock) {
        if (clock == null || clock.length == 0)
            return;
        clock.removeClass("timer-pulse");
        void clock[0].offsetWidth;
        clock.addClass("timer-pulse");
    },

    fireTimerCues: function (previous, current) {
        if (!this.timerAlertsApply() || previous == null || current >= previous)
            return;
        var crossedMinute = false;
        for (var s = current; s < previous; s++) {
            if (s % 60 == 0 && s > 0) {
                crossedMinute = true;
                break;
            }
        }
        if (crossedMinute) {
            this.pulseClock(this.getOwnClockElem());
            return;
        }
        var rule = null;
        for (var i = 0; i < this.timerAlertRules.length; i++) {
            var candidate = this.timerAlertRules[i];
            if (current < candidate.below && candidate.every > 0 && (rule == null || candidate.below < rule.below))
                rule = candidate;
        }
        if (rule != null && current > 0 && current % rule.every == 0) {
            this.pulseClock(this.getOwnClockElem());
            if (!this.timerAudioMuted)
                this.playSound("timerAlert", false);
        }
    },

    initializeTimerMuteToggle: function () {
        var that = this;
        var onIcon = "ui-icon-volume-on";
        var offIcon = "ui-icon-volume-off";
        this.loadTimerSettings();
        this.timerMuteToggle = $("#timer-mute-toggle").button({
            icons: {primary: this.timerAudioMuted ? offIcon : onIcon},
            text: false
        }).toggleClass("muted", this.timerAudioMuted);
        this.timerMuteToggle.click(function () {
            that.timerAudioMuted = !that.timerAudioMuted;
            that.timerMuteToggle.button("option", "icons", {primary: that.timerAudioMuted ? offIcon : onIcon})
                .toggleClass("muted", that.timerAudioMuted)
                .attr("title", that.timerAudioMuted ? "Timer sounds are muted" : "Mute timer sounds");
            that.persistGameSettings();
        });
    },

    initializeTimerAlertSettings: function () {
        var that = this;
        this.loadTimerSettings();
        var belowInputs = $("#timerAlertSettings .timerAlertBelow");
        var everyInputs = $("#timerAlertSettings .timerAlertEvery");
        for (var r = 0; r < belowInputs.length; r++) {
            var rule = this.timerAlertRules[r] || {below: 0, every: 0};
            $(belowInputs[r]).val(Math.round(rule.below / 60));
            $(everyInputs[r]).val(rule.every);
        }
        $("#timerAlertSettings input").bind("change", function () {
            var rules = [];
            var belows = $("#timerAlertSettings .timerAlertBelow");
            var everys = $("#timerAlertSettings .timerAlertEvery");
            for (var i = 0; i < belows.length; i++) {
                var below = parseInt($(belows[i]).val()) * 60;
                var every = parseInt($(everys[i]).val());
                if (!isNaN(below) && !isNaN(every) && below > 0 && every > 0)
                    rules.push({below: below, every: every});
            }
            that.timerAlertRules = rules;
            that.persistGameSettings();
        });
    },

    clearSelection: function () {
        $(".selectableCard").removeClass("selectableCard").data("action", null);
        $(".actionableCard, .actionableCardSilent").removeClass("actionableCard").removeClass("actionableCardSilent").data("action", null);
        $(".selectedCard").removeClass("selectedCard");
        this.selectionFunction = null;
        if (this.classicSeats)
            this.classicSeats.choicesChanged();
    },

    dialogResize: function (dialog, group) {
        var width = dialog.width() + 10;
        var height = dialog.height() + 10;
        group.setBounds(this.padding, this.padding, width - 2 * this.padding, height - 2 * this.padding);
    },

    arbitraryDialogResize: function (texts) {
        if (texts) {
            var width = this.cardActionDialog.width() + 10;
            var height = this.cardActionDialog.height() - 10;
            this.specialGroup.setBounds(this.padding, this.padding, width - 2 * this.padding, height - 2 * this.padding);
        } else
            this.dialogResize(this.cardActionDialog, this.specialGroup);
    },

    enqueueAchievement: function (gameEvent) {
        if (gameEvent == null || typeof gameEvent.getAttribute != "function")
            return;
        if (this.achievementQueue == null)
            this.achievementQueue = [];

        var achievementId = gameEvent.getAttribute("achievementId");
        var achievementName = gameEvent.getAttribute("achievementName");
        if (achievementId == null)
            achievementId = "";
        if (achievementName == null || achievementName == "")
            achievementName = achievementId;

        var metal = gameEvent.getAttribute("metal");
        var detail = gameEvent.getAttribute("achievementDescription");
        this.achievementQueue.push({
            id: achievementId,
            name: achievementName,
            detail: detail != null ? detail : "",
            metal: metal
        });
        // Start the picture now, including the ones still waiting in line,
        // so the later toasts are not still downloading when they appear.
        this.preloadAchievementImage(this.achievementImageUrls(achievementName, metal));

        if (!(this.watchMode && !this.watchStarted))
            this.pumpAchievements();
    },

    pumpAchievements: function () {
        if (this.achievementPumping)
            return;
        this.achievementPumping = true;
        this.showNextAchievement();
    },

    preloadAchievementImage: function (urls) {
        if (urls == null || urls.length == 0)
            return;
        var url = urls[0];
        if (this.achievementImageLoads == null)
            this.achievementImageLoads = {};
        if (this.achievementImageLoads[url] != null)
            return;
        var loadOnce = function (url) {
            return new Promise(function (resolve) {
                var img = new Image();
                var settled = false;
                var timer = setTimeout(function () { finish(false); }, 8000);
                var finish = function (ok) {
                    if (settled)
                        return;
                    settled = true;
                    clearTimeout(timer);
                    img.onload = null;
                    img.onerror = null;
                    if (!ok) {
                        resolve(null);
                        return;
                    }
                    var decoded = (img.decode ? img.decode() : Promise.resolve());
                    decoded.then(function () { resolve(img); }, function () { resolve(img); });
                };
                img.onload = function () { finish(img.naturalWidth !== 0); };
                img.onerror = function () { finish(false); };
                img.src = url;
                if (img.complete)
                    finish(img.naturalWidth !== 0);
            });
        };
        // Each name in turn (the wiki's file names differ for a few achievements), then the first once more.
        var chain = loadOnce(urls[0]);
        urls.slice(1).concat([urls[0]]).forEach(function (next) {
            chain = chain.then(function (img) {
                return img != null ? img : loadOnce(next);
            });
        });
        this.achievementImageLoads[url] = chain;
    },

    // Every achievement's picture is on the wiki as "Achievement <name> <metal>.png"; a few files drop the "?" or
    // turn ": " into " - ", so those names are tried next (the same rule as the Achievements page, AchievementsUI.fileUrls).
    achievementImageUrls: function (name, metal) {
        if ((metal != "silver" && metal != "gold") || name == null || name == "")
            return [];
        var names = [String(name)];
        var plain = String(name).replace(/\?/g, "").replace(/: /g, " - ").replace(/:/g, " - ");
        if (plain != names[0])
            names.push(plain);
        return names.map(function (n) {
            var file = ("Achievement " + n + " " + metal + ".png").replace(/ /g, "_");
            return "https://swccg.com/wiki/Special:FilePath/" + encodeURI(file).replace(/'/g, "%27");
        });
    },

    ensureAchievementSlot: function () {
        if (this.achievementSlot != null && this.achievementSlot.parent().length > 0)
            return;
        this.achievementSlot = $("<div id='achievementPlaqueLayer'></div>");
        $(document.body).append(this.achievementSlot);
    },

    showNextAchievement: function () {
        var that = this;
        if (this.watchMode && !this.watchStarted) {
            this.achievementPumping = false;
            return;
        }
        if (this.achievementQueue == null || this.achievementQueue.length == 0) {
            this.achievementPumping = false;
            return;
        }
        var item = this.achievementQueue.shift();
        // The next toast waits until this one is fully on screen, so the bump
        // starts from a finished plaque instead of one whose picture is still arriving.
        this.prepareAchievementToast(item, function (plaque) {
            that.revealAchievementToast(plaque);
            that.playAchievementChime();
            that.achievementGapTimer = setTimeout(function () {
                that.achievementGapTimer = null;
                that.showNextAchievement();
            }, 2000);
        });
    },

    prepareAchievementToast: function (item, ready) {
        var that = this;
        var urls = this.achievementImageUrls(item.name, item.metal);
        var pending = (urls.length > 0 && this.achievementImageLoads != null) ? this.achievementImageLoads[urls[0]] : null;
        var mount = function (img) {
            that.mountAchievementToast(item, img, ready);
        };
        if (pending != null && pending.then)
            pending.then(mount, function () { mount(null); });
        else
            mount(null);
    },

    mountAchievementToast: function (item, preloaded, ready) {
        var that = this;
        var plaque = $("<div class='achievement-plaque'></div>");
        var art = $("<div class='achievement-plaque-art'></div>");
        if (preloaded != null) {
            var img = $(preloaded);
            img.addClass("achievement-plaque-img-ready");
            art.append(img);
        }
        plaque.append(art);
        var copy = $("<div class='achievement-plaque-copy'></div>");
        var nameEl = $("<div class='achievement-plaque-name'></div>");
        nameEl.text(item.name == null ? "" : item.name);
        copy.append(nameEl);
        if (item.detail) {
            var detailEl = $("<div class='achievement-plaque-detail'></div>");
            detailEl.text(item.detail);
            copy.append(detailEl);
        }
        plaque.append(copy);
        plaque.bind("mousedown mouseup click", function (event) {
            event.stopPropagation();
            if (event.type == "click") {
                event.preventDefault();
                that.dismissAchievementToast(plaque);
            }
        });
        ready(plaque);
    },

    revealAchievementToast: function (plaque) {
        var that = this;
        this.ensureAchievementSlot();
        var layer = this.achievementSlot;
        var before = [];
        $(".achievement-plaque", layer).each(function () {
            before.push({el: this, top: this.getBoundingClientRect().top});
        });
        while ($(".achievement-plaque", layer).length >= 4)
            $(".achievement-plaque", layer).first().remove();
        layer.append(plaque);
        plaque.addClass("achievement-toast-in");
        this.bumpAchievementStack(before);
        var hold = setTimeout(function () {
            that.dismissAchievementToast(plaque);
        }, 4500);
        plaque.data("hold", hold);
    },

    bumpAchievementStack: function (before) {
        var layer = this.achievementSlot;
        if (layer == null)
            return;
        $(".achievement-plaque", layer).each(function () {
            for (var i = 0; i < before.length; i++) {
                if (before[i].el !== this)
                    continue;
                var dy = before[i].top - this.getBoundingClientRect().top;
                if (!dy)
                    return;
                this.style.transition = "none";
                this.style.transform = "translateY(" + dy + "px)";
                var el = this;
                // Force the inverse position to paint. Without this read, the
                // first bump jumps and only a later bump slides.
                el.offsetHeight;
                requestAnimationFrame(function () {
                    el.style.transition = "transform 0.28s ease-out";
                    el.style.transform = "";
                });
                return;
            }
        });
    },

    dismissAchievementToast: function (plaque) {
        if (plaque == null || plaque.length == 0 || plaque.hasClass("achievement-toast-out"))
            return;
        var hold = plaque.data("hold");
        if (hold != null)
            clearTimeout(hold);
        plaque.addClass("achievement-toast-out");
        var that = this;
        setTimeout(function () {
            plaque.remove();
            if (that.achievementSlot != null && $(".achievement-plaque", that.achievementSlot).length == 0)
                that.removeAchievementSlot();
        }, 280);
    },

    removeAchievementSlot: function () {
        if (this.achievementGapTimer != null) {
            clearTimeout(this.achievementGapTimer);
            this.achievementGapTimer = null;
        }
        if (this.achievementSlot != null) {
            this.achievementSlot.remove();
            this.achievementSlot = null;
        }
        this.achievementPumping = false;
        if (this.achievementQueue != null && this.achievementQueue.length > 0)
            this.pumpAchievements();
    },

    // Not playSound: that helper plays when the window is unfocused.
    playAchievementChime: function () {
        if (this.timerAudioMuted)
            return;
        var that = this;
        try {
            if (!document.hasFocus() || document.hidden || document.msHidden || document.webkitHidden)
                return;
            var chime = document.getElementById("achievementChime");
            if (chime == null)
                return;
            chime.currentTime = 0;
            var promise = chime.play();
            if (promise !== undefined && promise !== null && promise.catch)
                promise.catch(function () {
                    that.armAchievementChimeUnlock();
                });
        } catch (e) {
        }
    },

    armAchievementChimeUnlock: function () {
        if (this.achievementChimeUnlock)
            return;
        var that = this;
        this.achievementChimeUnlock = function () {
            document.removeEventListener("pointerdown", that.achievementChimeUnlock, true);
            that.achievementChimeUnlock = null;
            that.playAchievementChime();
        };
        document.addEventListener("pointerdown", this.achievementChimeUnlock, true);
    }
});



function gameBackgroundSettingChange () {

    var gameBackgroundSettingOriginal = $.cookie("gameBackgroundSetting");
    if (gameBackgroundSettingOriginal == null) { gameBackgroundSettingOriginal="darkHive"; }

    var gameBackgroundSettingSelected = $("select#gameBackgroundSetting option:checked" ).val();
    console.log("Original background: "+gameBackgroundSettingOriginal);
    console.log("Changing background to: "+gameBackgroundSettingSelected);
    $.cookie("gameBackgroundSetting", "" + gameBackgroundSettingSelected, { expires:365 });

    $("link[href='css/gemp-001/game/"+gameBackgroundSettingOriginal+".css']").remove();
    $("<link/>", {
       rel: "stylesheet",
       type: "text/css",
       href: "css/gemp-001/game/"+gameBackgroundSettingSelected+".css"
    }).appendTo("head");

}


