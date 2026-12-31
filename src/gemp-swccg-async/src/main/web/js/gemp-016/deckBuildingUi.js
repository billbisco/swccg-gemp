var GempSwccgDeckBuildingUI = Class.extend({
    comm:null,

    deckDiv:null,

    manageDecksDiv:null,

    collectionDiv:null,

    normalCollectionDiv:null,
    normalCollectionGroup:null,

    selectionFunc:null,
    drawDeckLabelDiv:null,
    drawDeckDiv:null,
    outsideDeckLabelDiv:null,
    outsideDeckDiv:null,

    deckGroup:null,
    outsideDeckGroup:null,

    start:0,
    count:18,
    filter:null,

    deckName:null,
    sampleDeck:false,

    filterDirty:false,
    deckDirty:false,

    checkDirtyInterval:1000,

    deckListDialog:null,
    libraryDeckListDialog:null,
    selectionDialog:null,
    selectionGroup:null,
    packSelectionId:null,

    cardFilter:null,

    collectionType:null,
    _deepLinkCollection:null,
    _deepLinkProduct:null,
    _collectionFetchGen:0,
    
    autoZoom: null,
    cardInfoDialog: null,
    cardDetails: null,

    // work#221: set when the page is the join screen's deck editor (deckBuild.html?joinFix=1&deckName=..&format=..)
    _joinFix: null,
    _joinFixState: null,

    // The deck opened from the wiki (deckBuild.html?wikideck=<file name>) until it is saved or replaced: {name, title}
    _wikiDeck: null,
    _unsavedChanges: false,
    // Undo and redo of the deck being worked on; the join editor has its own (deckDraftHistory.js)
    history: null,
    _restoredFromStash: false,
    // The Maybe pile, notes, earlier versions and compare (deckExtras.js); none in the join editor
    extras: null,
    // "Find in this deck", and the search on top of "My decks" (deckSearch.js); none in the join editor
    findInDeck: null,
    myDeckSearch: null,
    // The Defensive Shields that were legal on a day (deckShields.js); none in the join editor
    dayShields: null,

    init:function () {
        var that = this;

        if (typeof Card !== "undefined" && Card.applyFoilPresentation)
            Card.applyFoilPresentation();

        this.comm = new GempSwccgCommunication(GEMP_SERVER, function (xhr, ajaxOptions, thrownError) {
            that.processError(xhr, ajaxOptions, thrownError);
        });
        this.installSessionRestoreHook();

        this.collectionType = "default";

        // Parse deep-link query params BEFORE CardFilter so we can defer default fetches.
        var deepLinkParams = this.parseDeckBuildQueryParams();
        this._deepLinkCollection = deepLinkParams.collection || null;
        this._deepLinkProduct = deepLinkParams.product || null;
        this._collectionFetchGen = 0;
        this._joinFix = (deepLinkParams.joinFix === "1" && (deepLinkParams.deckName || deepLinkParams.newDeck === "1")) ? deepLinkParams : null;
        this._wikiDeckLink = this._joinFix == null && deepLinkParams.wikideck != null ? deepLinkParams.wikideck : null;
        // The same for a deck from the page decks.html: deckBuild.html?finddeck=<id>
        this._foundDeckLink = this._joinFix == null && this._wikiDeckLink == null && deepLinkParams.finddeck ? deepLinkParams.finddeck : null;
        // Someone who follows a wiki link without being signed in goes to the sign-in page, and comes back to this deck.
        window.swccgAskToSignIn = this._wikiDeckLink != null || this._foundDeckLink != null;

        var deferInitialCollection = !!this._deepLinkCollection || (!!window.DeckStartFormat && this._joinFix == null);

        this.cardFilter = new CardFilter($("#collectionDiv"), $("#collectionDiv"),
                function (filter, start, count, callback) {
                    // Ignore-stale guard: late default responses must not overwrite a newer league fetch.
                    that._collectionFetchGen += 1;
                    var fetchGen = that._collectionFetchGen;
                    var requestedType = that.collectionType;
                    that.sayCards("Loading the cards…");
                    that.comm.getCollection(requestedType, filter, start, count, function (xml) {
                        if (fetchGen !== that._collectionFetchGen) {
                            return;
                        }
                        var found = parseInt(xml.documentElement.getAttribute("count"), 10);
                        that.sayCards(!found ? "No card fits these filters." : found === 1 ? "1 card." : found + " cards.");
                        that.updateOpenAllPacksButton(xml, requestedType);
                        callback(xml);
                    }, {
                        "404":function () {
                            if (fetchGen !== that._collectionFetchGen) {
                                return;
                            }
                            that.setOpenAllPacksVisible(false);
                            alert("You don't have collection of that type.");
                        }
                    });
                }, 
                function () {
                    that.clearCollection();
                },
                function (elem, type, blueprintId, testingText, backSideTestingText, count) {
                    that.addCardToCollection(type, blueprintId, testingText, backSideTestingText, count, elem.getAttribute("side"), elem.getAttribute("contents"), elem.getAttribute("horizontal"), elem.getAttribute("title"));
                },
                function () {
                    that.finishCollection();
                },
                deferInitialCollection);
        if (window.FormatPicker)
            FormatPicker.attach($("#formatSelect"), this.comm);
        // The format it opens on. A table's join screen has a format of its own, so nothing is chosen or kept there.
        this.startFormat = window.DeckStartFormat && this._joinFix == null ? new DeckStartFormat(this.comm, function () { that.layoutUI(true); }) : null;
        if (this.startFormat == null && window.PickerSettings)
            PickerSettings.of(this.comm).refresh();
        
        // What is searched here, and what came of it. In the list of cards the same is said when there are none
        this.cardsHeading = $("<h2></h2>");
        this.cardsSaid = $("<span role='status'></span>");
        this.cardsNone = $("<p id='cardsNone' aria-hidden='true'></p>");
        this.cardsScope = $("<div id='cardsScope'></div>").append(this.cardsHeading, this.cardsSaid);
        this.cardFilter.fullFilterDiv.prepend(this.cardsScope);

        this.autoZoom = new AutoZoom("autoZoomInDeckbuilder");

        this.deckDiv = $("#deckDiv");

        this.manageDecksDiv = $("<div id='manageDecks'></div>");

        var collectionSelect = $("<select id='collectionSelect' aria-label='Cards to choose from'></select>");
        collectionSelect.append("<option value='default'>All cards</option>");
        collectionSelect.append("<option value='permanent'>My cards</option>");
        this.manageDecksDiv.append(collectionSelect);
        this.openAllPacksBut = $("<button type='button' id='openAllPacksBut' title='Open all packs that have no choice'>Open all packs</button>");
        this.openAllPacksBut.hide();
        this.manageDecksDiv.append(this.openAllPacksBut);
        this.openAllPacksBut.click(function () {
            that.startOpenAllPacks(false);
        });
        
        var newDeckBut = $("<button title='New deck'><span class='ui-icon ui-icon-document'></span></button>").button();
        this.manageDecksDiv.append(newDeckBut);

        var saveDeckBut = $("<button title='Save deck'><span class='ui-icon ui-icon-disk'></span></button>").button();
        this.manageDecksDiv.append(saveDeckBut);

        if (this._joinFix == null) {
            this.history = new DeckDraftHistory({deck: [], outside: []});
            this.undoBut = $("<button type='button' title='Undo'><span class='ui-icon ui-icon-arrowreturnthick-1-w'></span></button>").button();
            this.redoBut = $("<button type='button' title='Redo'><span class='ui-icon ui-icon-arrowreturnthick-1-e'></span></button>").button();
            this.undoBut.click(function () { that.showDraft(that.history.undo()); });
            this.redoBut.click(function () { that.showDraft(that.history.redo()); });
            this.manageDecksDiv.append(this.undoBut, this.redoBut);
            this.showHistory();
        }

        var renameDeckBut = $("<button title='Rename deck'><span class='ui-icon ui-icon-tag'></span></button>").button();
        this.manageDecksDiv.append(renameDeckBut);

        var copyDeckBut = $("<button title='Copy deck to new'><span class='ui-icon ui-icon-copy'></span></button>").button();
        this.manageDecksDiv.append(copyDeckBut);

        var deckListBut = $("<button title='Deck list'><span class='ui-icon ui-icon-suitcase'></span></button>").button();
        this.manageDecksDiv.append(deckListBut);

        var deckLibraryBut = $("<button title='Sample decks'><span class='ui-icon ui-icon-cart'></span></button>").button();
        this.manageDecksDiv.append(deckLibraryBut);

        var importDeckBut = $("<button title='Import Deck'><span class='ui-icon ui-icon-script'></span></button>").button();
        this.manageDecksDiv.append(importDeckBut);

        var exportDeckBut = $("<button title='Export deck'><span class='ui-icon ui-icon-arrowthickstop-1-s'></span></button>").button();
        this.manageDecksDiv.append(exportDeckBut);
        this.exportDeckBut = exportDeckBut;

        var validateDeckBut = $("<button title='Validate Deck'><span class='ui-icon ui-icon-check'></span></button>").button();
        this.manageDecksDiv.append(validateDeckBut);
        
        // Charlie Code
        var addLightShieldsBut = $("<button title='Add Light Shields'><span class='ui-icon ui-icon-squaresmall-plus'></span></button>").button();
        this.manageDecksDiv.append(addLightShieldsBut);

        // Charlie Code
        var addDarkShieldsBut = $("<button title='Add Dark Shields'><span class='ui-icon ui-icon-circlesmall-plus'></span></button>").button();
        this.manageDecksDiv.append(addDarkShieldsBut);

        if (this._joinFix == null)
            this.extras = new DeckExtras(this);
        if (this._joinFix == null) {
            this.dayShields = new DeckShields(this);
            this.findInDeck = new FindInDeck(this);
        }

        if(this.autoZoom.autoZoomToggle != null) {
            this.autoZoom.autoZoomToggle.appendTo(this.manageDecksDiv);
        }
        
        // Hidden file-input field for browsing for decks on the user's computer
        var browseInputDeckInput = $("<input type=file id='browseInputDeckInput' style='display:none'>");
        this.manageDecksDiv.append(browseInputDeckInput);
        this.manageDecksDiv.append("<span id='editingDeck'>New deck</span>");
        this.deckDiv.append(this.manageDecksDiv);
        if (this.findInDeck != null)
            this.deckDiv.append(this.findInDeck.bar);

        if (this._joinFix != null) {
            // The join editor edits one deck and saves only through its own Save changes / Save as new deck buttons.
            var standaloneOnly = [newDeckBut, saveDeckBut, renameDeckBut, copyDeckBut, deckListBut, deckLibraryBut, importDeckBut];
            for (var b = 0; b < standaloneOnly.length; b++)
                standaloneOnly[b].hide();
            $(".page-hall-links").hide();
        }

        newDeckBut.click(
                function () {
                    if (!that.okToReplaceDeck())
                        return;
                    that.deckName = null;
                    that.sampleDeck = false;
                    that.forgetWikiDeck();
                    that.clearDeck();
                    that.startHistory();
                    that.deckModified(false);
                });

        this.saveDeckBut = saveDeckBut;
        saveDeckBut.click(
                function () {
                    if (that._saving)
                        return;
                    if (that.deckName == null || that.sampleDeck) {
                        var newDeckName = prompt("Enter the name of the deck", that._wikiDeck != null ? SwccgWikiDeck.deckName(that._wikiDeck.name, that._wikiDeck.title)
                            : that.sampleDeck && that.deckName != null ? that.deckName.slice(0, 40) : "");
                        if (newDeckName == null)
                            return;
                        if (newDeckName.length < 3 || newDeckName.length > 40)
                            alert("Deck name has to have at least 3 characters and at most 40 characters.");
                        else
                            that.saveDeckAs(newDeckName, false);
                    } else {
                        that.saveDeck(false);
                    }
                });

        renameDeckBut.click(
                function () {
                    if (that.deckName == null) {
                        alert("You can't rename this deck, since it's not named (saved) yet.");
                        return;
                    }
                    var newDeckName = prompt("Enter new name for the deck", "");
                    if (newDeckName == null)
                        return;
                    if (newDeckName.length < 3 || newDeckName.length > 40) {
                        alert("Deck name has to have at least 3 characters and at most 40 characters.");
                    }
                    else if (that.sampleDeck)
                        that.saveDeckAs(newDeckName, false);
                    else if (newDeckName != that.deckName)
                        that.renameDeckTo(newDeckName);
                });

        copyDeckBut.click(
                function () {
                    that.deckName = null;
                    that.sampleDeck = false;
                    that.forgetWikiDeck();
                    $("#editingDeck").text("New deck");
                });

        deckListBut.click(
                function () {
                    that.loadDeckList();
                });

        deckLibraryBut.click(
                function () {
                    that.loadLibraryDeckList();
                });

        importDeckBut.click(
                function () {
                    if (that.okToReplaceDeck())
                        that.importDeck();
                });

        exportDeckBut.click(
                function () {
                    that.exportOpenDeck();
                });

        validateDeckBut.click(
                function () {
                    that.validateDeck();
                });
        
        // Charlie Code
        addLightShieldsBut.click(
            function () {
                that.loadShields("LIGHT");
            });


        // Charlie Code
        addDarkShieldsBut.click(
            function () {
                that.loadShields("DARK");
            });
        

        this.collectionDiv = $("#collectionDiv");

        $("#collectionSelect").change(
                function () {
                    that.collectionType = that.getCollectionType();
                    if (that.collectionType === "default" || that.collectionType === "permanent")
                        that.setOpenAllPacksVisible(false);
                    that.nameCardsScope();
                    that.cardFilter.getCollection();
                });

        this.normalCollectionDiv = $("<div id=\"normal-collection\"></div>");
        this.normalCollectionGroup = new NormalCardGroup(this.normalCollectionDiv, function (card) {
            return true;
        });
        this.normalCollectionGroup.maxCardHeight = 200;
        this.collectionDiv.append(this.normalCollectionDiv.append(this.cardsNone));
        this.nameCardsScope();

        this.drawDeckLabelDiv = $("<div id='deckZoneLabel'>Cards in deck <span class='card-details-hint'></span></div>");
        $(".card-details-hint", this.drawDeckLabelDiv).text(onTouchDevice() ? "(hold a card for its details)" : "(right-click a card for its details)");
        this.drawDeckLabelDiv.append(this.startLine());
        this.drawDeckDiv = $("<div id=\"cards-in-deck\"></div>");
        this.drawDeckDiv.click(
                function () {
                    that.selectionFunc = that.addCardToDeckAndLayout;
                });
        this.deckGroup = new NormalCardGroup(this.drawDeckDiv, function (card) {
            return (card.zone == "deck");
        });
        this.deckGroup.maxCardHeight = 250;

        this.outsideDeckLabelDiv = $("<div id='outsideDeckZoneLabel'> Cards outside of deck (e.g. Defensive Shields, 'Hidden' Base, etc.)</div>");
        this.outsideDeckDiv = $("<div id=\"cards-outside-deck\"></div>");
        this.outsideDeckDiv.click(
                function () {
                    that.selectionFunc = that.addCardToOutsideDeckAndLayout;
                });
        this.outsideDeckGroup = new NormalCardGroup(this.outsideDeckDiv, function (card) {
            return (card.zone == "outsideDeck");
        });
        this.outsideDeckGroup.maxCardHeight = 100;

        this.bottomBarDiv = $("<div id=\"bottom-bar-container\"></div>");
        this.bottomBarDiv.css({overflow:"auto"});
        this.bottomBarDiv.append("<div id='deckStats'></div>");
        this.deckDiv.append(this.bottomBarDiv);

        this.deckDiv.append(this.drawDeckLabelDiv);
        this.deckDiv.append(this.drawDeckDiv);
        this.deckDiv.append(this.outsideDeckLabelDiv);
        this.deckDiv.append(this.outsideDeckDiv);

        this.selectionFunc = this.addCardToDeckAndLayout;
        if (this.extras != null)
            this.extras.place();

        // The list view, the numbers and the test hand (deckWorkbench.js); the join screen's editor goes without on a computer
        if (this._joinFix == null || window.deckPhone || window.deckTablet)
            this.workbench = new DeckWorkbench(this);

        $("body").click(
                function (event) {
                    return that.clickCardFunction(event);
                });
        $("body")[0].addEventListener("contextmenu",
            function (event) {
                if(!that.clickCardFunction(event))
                {
                    event.preventDefault();
                    return false;
                }
                return true;
            });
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
        
        $("body").mousedown(
                function (event) {
                    that.autoZoom.handleMouseDown(event.originalEvent);
                    
                    return that.dragStartCardFunction(event);
                });
        $("body").mouseup(
                function (event) {
                    return that.dragStopCardFunction(event);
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


        this.cardInfoDialog = new CardInfoDialog(window.innerWidth, window.innerHeight);
        this.cardDetails = new CardDetailsPanel(this.cardInfoDialog, {
            load:function (blueprintId, callback, failed) {
                that.comm.getCardDetails(blueprintId, that.getDeckFormatCode(), callback, {
                    "0":failed, "400":failed, "404":failed, "500":failed, "502":failed, "503":failed, "504":failed
                });
            },
            // A league's cards come from its own list: only All cards and My cards can add any version
            canAdd:function () {
                return that.collectionType === "default" || that.collectionType === "permanent";
            },
            addLabel:function () {
                if (that.extras != null && that.extras.chosen())
                    return "Add to the Maybe pile";
                return that.selectionFunc === that.addCardToOutsideDeckAndLayout ? "Add outside of deck" : "Add to deck";
            },
            add:function (card) {
                that.addShownCard(card);
            },
            // With a finger, as a tap on the card in the deck may be a tap too far; a mouse has its click
            remove:!$("body").hasClass("deckTouch") ? null : function (card) {
                var where = card.zone === "outsideDeck" ? ".cardOutsideDeck" : card.zone === "maybe" ? null : ".cardInDeck";
                if (where == null)
                    return null;
                var copies = function () {
                    return $(where).filter(function () { return $(this).data("card").blueprintId === card.blueprintId; });
                };
                return {
                    text: "Take one out",
                    count: function () { return copies().get().reduce(function (sum, elem) { return sum + 1 + $(elem).data("card").attachedCards.length; }, 0); },
                    run: function () { that.removeCardFromDeckOrOutsideDeck(copies().last()); }
                };
            },
            other:function (card) {
                return that.extras == null ? null : [that.extras.action(card), {text: "My decks with this card", said: "", run: function () {
                    that.cardInfoDialog.close();
                    that.loadDeckList(card);
                    return true;
                }}];
            },
            feedback:function () {
                return {signedIn: true};
            }
        });
        CardAccess.install($("body"), function (cardElem) {
            that.showCardDetails(cardElem.data("card"));
        });

        // #1713: put a stashed deck back before the collection fetch counts copies.
        this.takeSessionRestore();

        // Product-only deep-link: apply now. Collection deep-link: defer product+collection
        // until getCollectionTypes → applyDeepLinkCollection (avoids default-fetch race).
        var firstCards = function () {
            if (!that._deepLinkCollection)
                that.cardFilter.getCollection();
        };
        if (!this._deepLinkCollection)
            this.applyDeckBuildDeepLinkProduct();
        if (this.startFormat != null)
            this.startFormat.open(firstCards);
        else
            firstCards();

        this.getCollectionTypes(false);

        this.checkDeckStatsDirty();

        if (this._joinFix != null)
            this.initJoinFix(this._joinFix);
        else if (this._wikiDeckLink != null)
            this.openWikiDeckLink(this._wikiDeckLink);
        else if (this._foundDeckLink != null)
            this.openFoundDeckLink(this._foundDeckLink);
    },

    /** The page was opened from a wiki deck page. A deck put back after a silent sign-in is this same deck, with edits. */
    openWikiDeckLink:function (fileName) {
        if (this._restoredFromStash) {
            if (this.deckName == null && SwccgWikiDeck.isValidName(fileName)) {
                this._wikiDeck = {name: fileName, title: SwccgWikiDeck.title(fileName)};
                this.deckModified(true);
            }
            return;
        }
        this.openWikiDeck(fileName);
    },

    openFoundDeckLink:function (id) {
        var that = this;
        // A deck put back after signing in again is this same deck, with edits
        if (this._restoredFromStash) {
            if (this.deckName == null)
                this.deckModified(true);
            return;
        }
        var failed = function (text) {
            return function () { that.showWikiDeckNotice([text]); };
        };
        var later = failed("The deck could not be loaded. Reload the page to try again.");
        this.comm.getFoundDeck(id, function (xml) {
            that.showFoundDeck(xml, xml.documentElement.getAttribute("name"));
        }, {
            "404": failed("This deck is not there any more. Look for it again with \"Find a deck\"."), "0": later, "500": later, "502": later, "503": later, "504": later,
            "401": function () { that.showSignInNotice(); }
        });
    },

    /** A deck that was found, as an unsaved one. The answer says whether it was opened: the player may want to keep the deck here. */
    showFoundDeck:function (xml, name) {
        return this.showWikiDeck(name + ".txt", xml, "not saved");
    },

    /** Find a deck, in a window. */
    openDeckFinder:function (likeThis) {
        var that = this;
        $(".ui-dialog-content:visible").dialog("close");
        if (this.finderDialog == null) {
            this.finderDialog = $("<div id='deckFinderDialog'></div>").dialog({title:"Find a deck", autoOpen:false, closeOnEscape:true, resizable:true, modal:true});
            this.finder = new DeckFinder($("<div></div>").appendTo(this.finderDialog), {
                mine: true,
                intro: "Searches the public decks and your own.",
                own: function () { return that.getDeckContents(); },
                buttons: function (deck) {
                    return deck.listed ? [] : [{text: deck.kind === "mine" ? "Open" : "Open a copy", run: function () {
                        if (deck.kind !== "mine") {
                            if (that.showFoundDeck(deck.xml, deck.name))
                                that.finderDialog.dialog("close");
                        } else if (that.okToReplaceDeck())
                            that.comm.getDeck(deck.name, function (xml) {
                                that.setupDeck(xml, deck.name, false);
                                that.finderDialog.dialog("close");
                            }, null, true);
                    }}, {text: "Compare with the deck here", run: function () {
                        that.finderDialog.dialog("close");
                        that.extras.compareWith(deck.xml, deck.name);
                    }}];
                }
            });
        }
        this.finderDialog.dialog("option", {width:Math.min(900, $(window).width() - 20), height:Math.min(720, $(window).height() - 20)});
        this.finderDialog.dialog("open");
        if (likeThis)
            this.finder.likeMine();
    },

    /** Shows a deck file from the wiki as an unsaved deck. The saved decks are not touched. */
    openWikiDeck:function (fileName) {
        var that = this;
        if (!SwccgWikiDeck.isValidName(fileName)) {
            this.showWikiDeckNotice([SwccgWikiDeck.problem(400)]);
            return;
        }
        var failed = function (status) {
            return function () { that.showWikiDeckNotice([SwccgWikiDeck.problem(status)]); };
        };
        this.comm.getWikiDeck(fileName, function (xml) {
            that.showWikiDeck(fileName, xml);
        }, {
            "0": failed(0), "400": failed(400), "404": failed(404), "422": failed(422),
            "500": failed(500), "502": failed(502), "503": failed(503), "504": failed(504),
            "401": function () { that.showSignInNotice(); }
        });
    },

    /** from: what stands behind the deck's name; false when the player keeps the deck that is here */
    showWikiDeck:function (fileName, xml, from) {
        var root = xml != null ? xml.documentElement : null;
        if (root == null || root.tagName !== "deck") {
            this.showWikiDeckNotice([SwccgWikiDeck.problem(422)]);
            return false;
        }
        var title = root.getAttribute("name") || SwccgWikiDeck.title(fileName);
        if (this._unsavedChanges && !confirm("The deck you're working on has unsaved changes. Replace it with \"" + title + "\" and lose them?"))
            return false;
        this._wikiDeck = {name: fileName, title: title, from: from || "from the wiki, not saved"};
        this.setupDeck(xml, null, false);
        var standIns = [], i;
        var leftOut = function (tag) {
            return $.map($.makeArray(root.getElementsByTagName(tag)), function (card) {
                return {title: card.getAttribute("title"), count: parseInt(card.getAttribute("count"), 10) || 1};
            });
        };
        var standInCards = root.getElementsByTagName("standIn");
        for (i = 0; i < standInCards.length; i++)
            standIns.push({title: standInCards[i].getAttribute("title"), played: standInCards[i].getAttribute("played")});
        this.showWikiDeckNotice(SwccgWikiDeck.lines({
            title: this._wikiDeck.title,
            missing: leftOut("missingCard"),
            unread: leftOut("unreadCard"),
            otherSide: leftOut("otherSideCard"),
            standIns: standIns,
            newerTexts: $.map($.makeArray(root.getElementsByTagName("newerText")), function (card) { return card.getAttribute("title"); }),
            outside: root.getElementsByTagName("cardOutsideDeck").length
        }));
        this.dayShields.offer(this.wikiDeckNotice, root);
        this.layoutUI(true);
        return true;
    },

    /** False when the deck being worked on has unsaved changes and the player wants to keep it. */
    okToReplaceDeck:function () {
        return !this._unsavedChanges || confirm("The deck you're working on has unsaved changes. Continue and lose them?");
    },

    /** The new name shows once the server has it. Another deck that already has the name is left alone. */
    renameDeckTo:function (newDeckName) {
        var that = this;
        this.comm.renameDeck(this.deckName, newDeckName, function () {
            that.deckName = newDeckName;
            that.extras.renamed(newDeckName);
            that.deckModified(!!that._unsavedChanges);
            if (that._unsavedChanges && confirm("Do you wish to save the changes to this deck?"))
                that.saveDeck(false);
        }, {
            "404":function () {
                alert("Couldn't find the deck to rename on the server.");
            },
            "409":function () {
                alert("You already have a deck of this name. Choose another name.");
            }
        });
    },

    /** Saves the deck under a new name. A deck the player already has under that name is replaced only after asking. */
    saveDeckAs:function (deckName, overwrite) {
        var that = this;
        var deckContents = this.getDeckContents(), draft = DeckDraftHistory.contentsOf(this.snapshotDeck()), now = this.extras.now();
        var history = this.history;
        if (deckContents == null) {
            alert("Deck has no cards");
            return;
        }
        this.saving(this.comm.saveDeck(deckName, deckContents, function (xml) {
            var all = true;
            // Another deck was opened since: its name stays
            if (history === that.history) {
                that.deckName = deckName;
                that.sampleDeck = false;
                that.forgetWikiDeck();
                all = that.deckSaved(draft, deckName, now, xml);
            }
            that.sayDeckSaved(all);
        }, {
            "400":function () {
                alert("Invalid deck format.");
            },
            "409":function () {
                if (confirm("You already have a deck of this name. Do you want to overwrite it?"))
                    that.saveDeckAs(deckName, true);
            }
        }, this.collectionType, $.extend({createOnly: !overwrite}, this.extras.toSend(deckName, overwrite))));
    },

    /** The page stays alive while a deck is on its way to the server; the button says so, and nothing is sent twice. */
    saving:function (request) {
        if (request == null || !request.always)
            return;
        var that = this, button = this.saveDeckBut;
        this._saving = request;
        if (button != null)
            button.addClass("deckSaving").attr({"data-word": "Saving", "aria-busy": "true"});
        request.always(function () {
            if (that._saving !== request)
                return;
            that._saving = null;
            if (button != null)
                button.removeClass("deckSaving").attr({"data-word": "Save"}).removeAttr("aria-busy");
        });
    },

    /**
     * This draft is on the server now. Changes made since it was sent stay unsaved.
     * @return false when the server could not store its Maybe pile and notes
     */
    deckSaved:function (draft, deckName, now, xml) {
        var all = this.extras.saved(deckName, now, xml);
        this.history.markSaved(draft);
        this.deckModified(this.history.isDirty() || this.extras.notesChanged());
        this.hideWikiDeckNotice();
        return all;
    },

    sayDeckSaved:function (all) {
        alert(all ? "Deck was saved" : "Deck was saved, but not its Maybe pile and notes. Keep a copy of the notes, and try again later.");
    },

    forgetWikiDeck:function () {
        this._wikiDeck = null;
        this.hideWikiDeckNotice();
    },

    /** A short notice between the buttons and the deck. The lines are plain text. */
    showWikiDeckNotice:function (lines) {
        var that = this;
        this.hideWikiDeckNotice();
        var close = $("<button type='button' class='wikiDeckNoticeClose' aria-label='Close'>&times;</button>").click(function () {
            that.hideWikiDeckNotice();
            return false;
        });
        this.wikiDeckNotice = $("<div id='wikiDeckNotice' role='status'></div>").append(close);
        for (var i = 0; i < lines.length; i++)
            this.wikiDeckNotice.append($("<p></p>").text(lines[i]));
        this.deckDiv.append(this.wikiDeckNotice);
        this.layoutUI(true);
        return this.wikiDeckNotice;
    },

    hideWikiDeckNotice:function () {
        if (this.wikiDeckNotice == null)
            return;
        this.wikiDeckNotice.remove();
        this.wikiDeckNotice = null;
        this.layoutUI(true);
    },

    showSignInNotice:function () {
        var link = $("<a>Sign in</a>").attr("href", SwccgWikiDeck.signInHref(GEMP_UI_ROOT, window.location.search));
        this.showWikiDeckNotice([]).append($("<p></p>").append(link).append(document.createTextNode(" to open this deck in GEMP. You'll come straight back to it.")));
        this.layoutUI(true);
    },

    /*
     * work#221: the deck editor opened from a failed join (in a frame over the hall's join screen). It edits the
     * player's saved deck with the Deckbuilder's own search, filter and card editing, keeps undo/redo of unsaved edits,
     * shows legality for the table's format, and saves as changes (checked against the revision it opened) or as a new
     * deck. With newDeck=1 it starts empty, for a player who has no deck for the table: a deck is built or imported, and
     * saved under a new name. The hall is told through postMessage: {type:"gemp-join-fix", action:"saved"|"cancel", deckName}.
     */
    initJoinFix:function (params) {
        var that = this;
        var fix = {
            deckName: params.deckName || null,
            format: params.format || "",
            formatName: params.formatName || "",
            revision: null,
            history: new DeckDraftHistory({deck: [], outside: []}),
            restoring: false,
            loaded: false
        };
        this._joinFixState = fix;

        var bar = $("<div id='joinFixBar' style='font-size:12px;line-height:16px;margin-top:2px'></div>");
        var buttons = $("<div></div>");
        fix.undoBut = $("<button type='button'>Undo</button>").button();
        fix.redoBut = $("<button type='button'>Redo</button>").button();
        fix.saveBut = $("<button type='button'>Save changes</button>").button();
        fix.saveAsBut = $("<button type='button'>Save as new deck</button>").button();
        fix.cancelBut = $("<button type='button'>Cancel</button>").button();
        buttons.append(fix.undoBut, fix.redoBut, fix.saveBut, fix.saveAsBut, fix.cancelBut);
        fix.reasonDiv = $("<div id='joinFixReason' class='deckstats-format-invalid'></div>");
        if (params.reason)
            fix.reasonDiv.text("Join failed: " + params.reason);
        else if (params.problem)
            fix.reasonDiv.text(params.problem);
        fix.legalityDiv = $("<div id='joinFixLegality'></div>");
        fix.statusDiv = $("<div id='joinFixStatus'></div>");
        var hint = $("<div class='joinFixHint' style='opacity:0.8'></div>").text(
            "Click a card in the collection to add it; click a deck card to remove it; Alt+click a deck card to move it between the deck and outside of deck. Saving does not need the deck to be legal for this table.");
        bar.append(buttons, fix.reasonDiv, fix.legalityDiv, fix.statusDiv, hint);
        this.manageDecksDiv.append(bar);
        this.manageDecksDiv.css({overflow:"auto"});
        if (fix.deckName == null) {
            fix.saveBut.hide();
            fix.saveAsBut.button("option", "label", "Save deck");
            var importBut = $("<button type='button'>Import a deck file</button>").button().insertBefore(fix.cancelBut);
            importBut.click(function () {
                if (!fix.history.isDirty() || confirm("Replace the cards you have here with the deck from a file?"))
                    that.importDeck();
            });
            fix.cancelBut.button("option", "label", "Back");
            $("<div class='joinFixNew'></div>").text("New deck for " + (fix.formatName || "this table") + ". Your table settings are kept while you are here.").insertAfter(buttons);
            hint.text("Click a card in the collection to add it; click a deck card to remove it. Undo takes back an import too.");
        }

        fix.undoBut.click(function () { that.joinFixRestore(fix.history.undo()); });
        fix.redoBut.click(function () { that.joinFixRestore(fix.history.redo()); });
        fix.saveBut.click(function () { that.joinFixSave(false); });
        fix.saveAsBut.click(function () { that.joinFixSave(true); });
        fix.cancelBut.click(function () {
            if (fix.history.isDirty() && !confirm("Discard your unsaved edits to this deck?"))
                return;
            that.joinFixNotify("cancel", fix.deckName);
        });

        if (fix.deckName == null) {
            // what was on the page before the browser signed in again is already back
            fix.history.reset({deck: [], outside: []});
            if (this._sessionRestore) {
                fix.history.record(this.snapshotDeck());
                this._sessionRestore = null;
            }
            fix.loaded = true;
            this.joinFixRefresh();
            return;
        }
        this.comm.getDeck(fix.deckName, function (xml) {
            var root = xml.documentElement;
            var serverCards = root == null ? [] : root.getElementsByTagName("card");
            var serverOutside = root == null ? [] : root.getElementsByTagName("cardOutsideDeck");
            if (root == null || serverCards.length + serverOutside.length === 0) {
                if (that._sessionRestore) {
                    fix.statusDiv.text("Could not load deck \"" + fix.deckName + "\". Your unsaved cards are still here.");
                    fix.history.reset(that.snapshotDeck());
                    fix.loaded = true;
                    that._sessionRestore = null;
                    that.joinFixRefresh();
                } else {
                    fix.statusDiv.text("Could not load deck \"" + fix.deckName + "\". It may have been renamed or deleted.");
                }
                return;
            }
            fix.revision = root.getAttribute("revision");
            if (that._sessionRestore) {
                // The stash is already on screen. Keep it, and let undo return to the saved deck.
                fix.history.reset({deck: that.cardsFromElements(serverCards), outside: that.cardsFromElements(serverOutside)});
                fix.history.record(that.snapshotDeck());
                that._sessionRestore = null;
                fix.loaded = true;
                that.joinFixRefresh();
                return;
            }
            fix.restoring = true;
            that.setupDeck(xml, fix.deckName, false);
            fix.restoring = false;
            fix.history.reset(that.snapshotDeck());
            fix.loaded = true;
            that.joinFixRefresh();
        }, {
            "0": function () { fix.statusDiv.text("Server unavailable or connection problem. Close and try again."); }
        });
        this.joinFixRefresh();
    },

    /** Card fields from a deck XML node list, for the join editor's undo baseline. */
    cardsFromElements:function (nodes) {
        var cards = [];
        for (var i = 0; i < nodes.length; i++) {
            cards.push({
                blueprintId: nodes[i].getAttribute("blueprintId"),
                testingText: nodes[i].getAttribute("testingText"),
                backSideTestingText: nodes[i].getAttribute("backSideTestingText"),
                horizontal: nodes[i].getAttribute("horizontal"),
                title: nodes[i].getAttribute("title")
            });
        }
        return cards;
    },

    /**
     * #1713: the silent sign-in reloads this page. Stash the on-screen deck in this tab
     * first, and put it back on the next load of the same URL. A second tab has its own
     * sessionStorage, so it does not open this deck.
     */
    installSessionRestoreHook:function () {
        var that = this;
        window.swccgDeckBuilderBeforeSessionRestore = function () {
            that._leavingToSignIn = true;
            that.stashSessionRestore();
        };
        // Leaving with unsaved changes: the browser asks first. Not when the page reloads by itself to sign in again.
        window.addEventListener("beforeunload", function (event) {
            if (!that._unsavedChanges || that._leavingToSignIn || that._joinFix != null)
                return;
            event.preventDefault();
            event.returnValue = "";
        });
    },

    stashSessionRestore:function () {
        if (typeof SwccgDeckSessionRestore === "undefined" || this.drawDeckDiv == null)
            return;
        try {
            var payload = SwccgDeckSessionRestore.payload(this.snapshotDeck(), {
                deckName: this.deckName,
                sampleDeck: this.sampleDeck,
                path: window.location.pathname + window.location.search,
                notes: this.extras != null ? this.extras.notes : null
            }, Date.now());
            if (payload == null)
                window.sessionStorage.removeItem(SwccgDeckSessionRestore.KEY);
            else
                window.sessionStorage.setItem(SwccgDeckSessionRestore.KEY, JSON.stringify(payload));
        } catch (e) {
        }
    },

    takeSessionRestore:function () {
        if (typeof SwccgDeckSessionRestore === "undefined")
            return;
        var raw = null;
        try {
            raw = window.sessionStorage.getItem(SwccgDeckSessionRestore.KEY);
            window.sessionStorage.removeItem(SwccgDeckSessionRestore.KEY);
        } catch (e) {
            return;
        }
        var payload = SwccgDeckSessionRestore.read(raw, Date.now(), window.location.pathname + window.location.search);
        if (payload == null)
            return;
        this.applySessionRestore(payload);
        if (this.workbench != null && this.workbench.wasSaved())
            this.deckModified(false);
        this._restoredFromStash = true;
        if (this._joinFix != null)
            this._sessionRestore = payload;
    },

    applySessionRestore:function (payload) {
        this.clearDeck();
        this.deckName = payload.deckName;
        this.sampleDeck = !!payload.sampleDeck;
        var i;
        for (i = 0; i < payload.deck.length; i++) {
            var card = payload.deck[i];
            this.addCardToDeck(card.blueprintId, card.testingText, card.backSideTestingText, card.horizontal);
        }
        for (i = 0; i < payload.outside.length; i++) {
            var outside = payload.outside[i];
            this.addCardToContainer(outside.blueprintId, outside.testingText, outside.backSideTestingText, outside.horizontal, "outsideDeck", this.outsideDeckDiv, false).addClass("cardOutsideDeck");
        }
        if (this.extras != null)
            this.extras.restore(payload.maybe, payload.notes);
        this.layoutUI(false);
        this.deckDirty = true;
        this.startHistory();
        if (this.history != null)
            this.history.forgetSaved();
        this.deckModified(true);
    },

    /** The deck as shown: cards in the deck, outside of it and in its Maybe pile, in display order. */
    snapshotDeck:function () {
        var collect = function (container) {
            var cards = [];
            $(".card", container).each(function () {
                var data = $(this).data("card");
                cards.push({blueprintId: data.blueprintId, testingText: data.testingText,
                    backSideTestingText: data.backSideTestingText,
                    horizontal: data.blueprintHorizontal != null ? data.blueprintHorizontal : data.horizontal, title: data.cardTitle});
            });
            return cards;
        };
        return {deck: collect(this.drawDeckDiv), outside: collect(this.outsideDeckDiv), maybe: this.extras != null ? collect(this.extras.pile) : []};
    },

    /** Puts the cards of a draft in the place of those on the page. */
    placeCards:function (state) {
        this.removeCards();
        for (var i = 0; i < state.deck.length; i++)
            this.addCardToDeck(state.deck[i].blueprintId, state.deck[i].testingText, state.deck[i].backSideTestingText, state.deck[i].horizontal, state.deck[i].title);
        for (var j = 0; j < state.outside.length; j++)
            this.addCardToContainer(state.outside[j].blueprintId, state.outside[j].testingText, state.outside[j].backSideTestingText, state.outside[j].horizontal, "outsideDeck", this.outsideDeckDiv, false, state.outside[j].title).addClass("cardOutsideDeck");
        if (this.extras != null) {
            for (var k = 0; k < state.maybe.length; k++)
                this.extras.add(state.maybe[k].blueprintId, state.maybe[k].testingText, state.maybe[k].backSideTestingText, state.maybe[k].horizontal, state.maybe[k].title);
            this.extras.tell();
            this.layoutUI(true);
        }
        this.layoutDeck();
        this.deckDirty = true;
    },

    /** Another deck is on the page: undo ends here. */
    startHistory:function () {
        if (this.history != null)
            this.history = new DeckDraftHistory(this.snapshotDeck());
    },

    /** After undo or redo: shows that draft. */
    showDraft:function (state) {
        if (state == null)
            return;
        // "is back on the page. ... Undo takes this back"
        if (this.wikiDeckNotice != null && this.wikiDeckNotice.hasClass("versionBack"))
            this.hideWikiDeckNotice();
        this.placeCards(state);
        this.countCopiesLeft();
        this.deckModified(this.history.isDirty() || this.extras.notesChanged());
    },

    /** On the cards in the search results: how many are left when those in the deck are taken away. */
    countCopiesLeft:function () {
        var copies = {}, deck = this.snapshotDeck();
        $.each(deck.deck.concat(deck.outside), function (i, card) { copies[card.blueprintId] = (copies[card.blueprintId] || 0) + 1; });
        $(".cardInCollection", this.normalCollectionDiv).each(function () {
            var card = $(this).data("card"), left = card.owned - (copies[card.blueprintId] || 0);
            if (left !== parseInt(card.tokens["count"])) {
                card.tokens = {count:left};
                layoutTokens($(this));
            }
        });
    },

    /** Undo and redo can be pressed when there is something to undo or redo. */
    showHistory:function () {
        var had = document.activeElement;
        this.undoBut.button(this.history.canUndo() ? "enable" : "disable");
        this.redoBut.button(this.history.canRedo() ? "enable" : "disable");
        // The keyboard does not stay on a button that can't be pressed any more
        if (had === this.undoBut[0] && !this.history.canUndo())
            this.redoBut.focus();
        else if (had === this.redoBut[0] && !this.history.canRedo())
            this.undoBut.focus();
    },

    joinFixRestore:function (state) {
        var fix = this._joinFixState;
        if (state == null || fix == null)
            return;
        fix.restoring = true;
        this.placeCards(state);
        this.cardFilter.getCollection();
        this.deckDirty = true;
        fix.restoring = false;
        if (this.workbench != null)
            this.workbench.changed();
        this.joinFixRefresh();
    },

    joinFixRefresh:function () {
        var fix = this._joinFixState;
        if (fix == null)
            return;
        fix.undoBut.button(fix.history.canUndo() ? "enable" : "disable");
        fix.redoBut.button(fix.history.canRedo() ? "enable" : "disable");
        fix.saveBut.button(fix.loaded ? "enable" : "disable");
        fix.saveAsBut.button(fix.loaded ? "enable" : "disable");
        $("#editingDeck").text((fix.deckName || "New deck") + (fix.history.isDirty() ? " - modified (unsaved)" : ""));
    },

    /** Legality for the table's format, read from the Deckbuilder's own validation of the current draft. */
    joinFixShowLegality:function (statsHtml) {
        var fix = this._joinFixState;
        if (fix == null || !fix.formatName)
            return;
        var found = null;
        $("<div></div>").html(statsHtml).find(".deckstats-format-container").each(function () {
            var name = $(this).find(".deckstats-format-name").text();
            if (name === fix.formatName + ":")
                found = $(this).find(".deckstats-format-valid, .deckstats-format-invalid");
        });
        if (found == null || found.length === 0) {
            fix.legalityDiv.text("Rules for " + fix.formatName + ": see the format list below; the table rechecks the deck when you retry.");
        } else if (found.hasClass("deckstats-format-valid")) {
            fix.legalityDiv.text("Draft is legal for " + fix.formatName + " (the table rechecks the saved deck when you retry).");
        } else {
            fix.legalityDiv.text("Draft is not legal for " + fix.formatName + ": " + found.text());
        }
    },

    joinFixSave:function (asNew) {
        var that = this;
        var fix = this._joinFixState;
        if (fix == null || !fix.loaded)
            return;
        var targetName = fix.deckName;
        if (asNew) {
            targetName = fix.deckName == null ? prompt("Name of the deck", fix.importedName || "")
                : prompt("Name for the new deck (the original \"" + fix.deckName + "\" stays unchanged)", fix.deckName + " (copy)");
            if (targetName == null)
                return;
            var problem = DeckDraftHistory.deckNameProblem(targetName, fix.deckName);
            if (problem != null) {
                fix.statusDiv.text(problem);
                return;
            }
        }
        var contents = this.getDeckContents();
        var options = asNew ? {createOnly: true} : {expectedRevision: fix.revision};
        var failed = function (text) {
            // The draft stays on screen untouched, so nothing is lost.
            fix.statusDiv.text("Not saved: " + text + " Your edits are still here.");
        };
        if (this._saving)
            return;
        fix.statusDiv.text("Saving...");
        this.saving(this.comm.saveDeck(targetName, contents, function (xml) {
            var root = xml != null ? xml.documentElement : null;
            if (root != null && root.getAttribute("revision"))
                fix.revision = root.getAttribute("revision");
            fix.deckName = targetName;
            that.deckName = targetName;
            fix.history.markSaved();
            that.deckModified(false);
            that.joinFixRefresh();
            fix.statusDiv.text("Saved \"" + targetName + "\".");
            that.joinFixNotify("saved", targetName);
        }, {
            "0": function () { failed("server unavailable or connection problem."); },
            "400": function (xhr) { failed(xhr.getResponseHeader("message") || "the server could not read this deck."); },
            "401": function () { failed("you are not logged in."); },
            "409": function (xhr) { failed(xhr.getResponseHeader("message") || "the deck changed on the server."); },
            "500": function () { failed("server error."); }
        }, this.collectionType, options));
    },

    joinFixNotify:function (action, deckName) {
        if (window.parent != null && window.parent !== window)
            window.parent.postMessage({type: "gemp-join-fix", action: action, deckName: deckName}, window.location.origin);
    },

    /** Alt+click in the join editor: move one copy of a card between the deck and outside of deck (one undo step). */
    moveCardBetweenZones:function (cardDiv) {
        var cardData = cardDiv.data("card");
        var toOutside = cardDiv.hasClass("cardInDeck");
        var horizontal = cardData.blueprintHorizontal != null ? cardData.blueprintHorizontal : cardData.horizontal;
        if (cardData.attachedCards.length > 0) {
            cardData.attachedCards[0].remove();
            cardData.attachedCards.splice(0, 1);
        } else {
            cardDiv.remove();
        }
        if (toOutside)
            this.addCardToContainer(cardData.blueprintId, cardData.testingText, cardData.backSideTestingText, horizontal, "outsideDeck", this.outsideDeckDiv, false).addClass("cardOutsideDeck");
        else
            this.addCardToDeck(cardData.blueprintId, cardData.testingText, cardData.backSideTestingText, horizontal);
        this.layoutDeck();
        this.deckDirty = true;
        this.deckModified(true);
    },

    parseDeckBuildQueryParams:function () {
        var params = {};
        var search = window.location.search;
        if (!search || search.length < 2) {
            return params;
        }
        var parts = search.substring(1).split("&");
        for (var i = 0; i < parts.length; i++) {
            var pair = parts[i].split("=");
            if (!pair[0]) {
                continue;
            }
            var key = decodeURIComponent(pair[0].replace(/\+/g, " "));
            var val = pair.length > 1 ? decodeURIComponent(pair[1].replace(/\+/g, " ")) : "";
            params[key] = val;
        }
        return params;
    },

    applyDeckBuildDeepLinkProduct:function () {
        // Product-only path (no collection deep-link). Collection path applies product in applyDeepLinkCollection.
        if (!this._deepLinkProduct) {
            return;
        }
        var product = this._deepLinkProduct;
        var matched = false;
        $("#productSelect option").each(function () {
            if ($(this).prop("value") === product) {
                matched = true;
                return false;
            }
        });
        if (matched) {
            $("#productSelect").val(product).change();
        }
    },

    // Set Product UI + filter / enablement without issuing a getCollection fetch.
    applyDeepLinkProductWithoutFetch:function () {
        if (!this._deepLinkProduct || !this.cardFilter) {
            return;
        }
        var product = this._deepLinkProduct;
        var matched = false;
        $("#productSelect option").each(function () {
            if ($(this).prop("value") === product) {
                matched = true;
                return false;
            }
        });
        if (!matched) {
            return;
        }
        this.cardFilter._suppressGetCollection = true;
        $("#productSelect").val(product).change();
        // If .change() did not call getCollection (filter unchanged), clear the suppress flag.
        this.cardFilter._suppressGetCollection = false;
    },

    getCollectionType:function () {
        return $("#collectionSelect option:selected").prop("value");
    },

    startOpenAllPacks:function (fromLeftoverDialog) {
        var collectionType = this.getCollectionType();
        if (collectionType == null || collectionType === "default") {
            alert("Open all packs is not available for All cards.");
            return;
        }
        if (this._openAllInFlight)
            return;
        if (!fromLeftoverDialog) {
            if (!confirm("Open every pack that has no choice? Selection packs stay closed."))
                return;
        }
        this.runOpenAllPacks(collectionType);
    },

    runOpenAllPacks:function (collectionType) {
        var that = this;
        this._openAllInFlight = true;
        this.openAllPacksBut.prop("disabled", true);
        this.comm.openAllPacks(collectionType, function (xml) {
            that.finishOpenAllPacksRequest();
            that.cardFilter.getCollection();
            that.maybeAskOpenNextBatch(xml, collectionType);
        }, {
            "404": function () {
                that.finishOpenAllPacksRequest();
                alert("That collection was not found.");
            },
            "503": function () {
                that.finishOpenAllPacksRequest();
                alert("The server is busy opening packs. Try again in a moment.");
            },
            complete: function () {
                that.finishOpenAllPacksRequest();
            }
        });
    },

    finishOpenAllPacksRequest:function () {
        this._openAllInFlight = false;
        if (this.openAllPacksBut != null)
            this.openAllPacksBut.prop("disabled", false);
    },

    maybeAskOpenNextBatch:function (xml, collectionType) {
        var root = xml != null ? xml.documentElement : null;
        if (root == null || root.tagName != "openAll")
            return;
        var opened = parseInt(root.getAttribute("opened"), 10);
        var remaining = parseInt(root.getAttribute("remaining"), 10);
        if (isNaN(opened) || isNaN(remaining) || remaining <= 0)
            return;
        var total = opened + remaining;
        var that = this;
        var dialog = $("<div></div>").text(
            "Opened " + opened + " of " + total + " packs. " + remaining + " left. Open the next batch?");
        dialog.dialog({
            title: "Open all packs",
            modal: true,
            closeOnEscape: true,
            resizable: false,
            buttons: {
                Yes: function () {
                    $(this).dialog("close");
                    that.startOpenAllPacks(true);
                },
                No: function () {
                    $(this).dialog("close");
                }
            },
            close: function () {
                $(this).dialog("destroy").remove();
            }
        });
    },

    updateOpenAllPacksButton:function (xml, collectionType) {
        if (collectionType == null || collectionType === "default") {
            this.setOpenAllPacksVisible(false);
            return;
        }
        var root = xml != null ? xml.documentElement : null;
        var n = root != null ? parseInt(root.getAttribute("openablePacks"), 10) : 0;
        this.setOpenAllPacksVisible(!isNaN(n) && n > 0);
    },

    setOpenAllPacksVisible:function (show) {
        if (this.openAllPacksBut == null)
            return;
        if (show)
            this.openAllPacksBut.show();
        else
            this.openAllPacksBut.hide();
    },

    getCollectionTypes:function (isRetry) {
        var that = this;
        this.comm.getCollectionTypes(
                function (xml) {
                    var root = xml.documentElement;
                    if (root.tagName == "collections") {
                        var collections = root.getElementsByTagName("collection");
                        for (var i = 0; i < collections.length; i++) {
                            var collection = collections[i];
                            var type = collection.getAttribute("type");
                            var already = false;
                            $("#collectionSelect option").each(function () {
                                if ($(this).prop("value") === type) {
                                    already = true;
                                    return false;
                                }
                            });
                            if (!already) {
                                $("#collectionSelect").append("<option value='" + type + "'>" + collection.getAttribute("name") + "</option>");
                            }
                        }
                        that.applyDeepLinkCollection(isRetry === true);
                    }
                });
    },

    applyDeepLinkCollection:function (isRetry) {
        var that = this;
        if (!this._deepLinkCollection) {
            return;
        }
        var code = this._deepLinkCollection;
        var matched = false;
        $("#collectionSelect option").each(function () {
            if ($(this).prop("value") === code) {
                matched = true;
                return false;
            }
        });
        if (matched) {
            // Order: select collection option → set Product (UI+filter, no fetch) →
            // then same path as manual collection change (one getCollection).
            $("#collectionSelect").val(code);
            this.applyDeepLinkProductWithoutFetch();
            $("#collectionSelect").val(code).change();
            return;
        }
        // Race right after join: collection may not be listed yet — retry once
        if (!isRetry) {
            setTimeout(function () {
                that.getCollectionTypes(true);
            }, 1500);
        }
    },

    /** card: from its details, to show the decks with it */
    loadDeckList:function (card) {
        var that = this;
        if (this.deckListDialog == null)
            this.deckListDialog = $("<div id='myDecks'></div>").dialog({
                title:"My decks",
                autoOpen:false,
                closeOnEscape:true,
                resizable:true,
                width:Math.min(480, $(window).width() - 20),
                height:Math.min(560, $(window).height() - 20),
                modal:true
            });
        // After a deck was deleted the search is still there
        if (this.myDeckSearch == null || card || !this.deckListDialog.dialog("isOpen")) {
            this.deckListDialog.empty();
            this.myDeckSearch = new MyDeckSearch(this, this.deckListDialog);
            this.deckListDialog.append(this.myDeckSearch.box);
            this.addDeckFinders(this.deckListDialog);
        }
        var search = this.myDeckSearch;
        search.set("loading");
        if (card)
            search.startWith(card);
        this.deckListDialog.dialog("open");
        var failed = function () { search.set("failed"); };
        this.comm.getDecks(function (xml) {
            if (search !== that.myDeckSearch)
                return;
            that.deckListDialog.find(".deckItem").remove();
            var root = xml.documentElement;
            if (root.tagName == "decks") {
                that.generateDeckRow(root.getElementsByTagName("darkDeck"), "[DARK] ", false);
                that.generateDeckRow(root.getElementsByTagName("lightDeck"), "[LIGHT] ", false);
                that.generateDeckRow(root.getElementsByTagName("otherDeck"), "[UNKNOWN] ", false);
            }
            search.set("ready");
        }, {"0": failed, "401": failed, "500": failed, "502": failed, "503": failed, "504": failed});
    },

    /** In an empty deck: the way to one that is ready to play. */
    startLine:function () {
        var that = this;
        return $("<div class='deckStart'></div>").toggle(this._joinFix == null)
            .append(document.createTextNode("Search for cards and add them, or start with a deck that is ready to play."),
                $("<button type='button'>Open a sample deck</button>").click(function () { that.loadLibraryDeckList(); }));
    },

    /** The deck is there to see; a list that covers it on a phone, or that was only opened for a start, is in the way. */
    closeDeckList:function (sampleDeck) {
        if (sampleDeck)
            this.libraryDeckListDialog.dialog("close");
        else if ($("body").hasClass("deckPhone"))
            this.deckListDialog.dialog("close");
    },

    loadLibraryDeckList:function () {
        var that = this;
        this.comm.getLibraryDecks(function (xml) {
            if (that.libraryDeckListDialog == null) {
                that.libraryDeckListDialog = $("<div></div>")
                        .dialog({
                    title:"Sample decks",
                    autoOpen:false,
                    closeOnEscape:true,
                    resizable:true,
                    width:400,
                    height:400,
                    modal:true
                });
            }
            that.libraryDeckListDialog.html("");
            that.addDeckSearch(that.libraryDeckListDialog);

            var root = xml.documentElement;
            if (root.tagName == "decks") {
                var darkDecks = root.getElementsByTagName("darkDeck");
                that.generateDeckRow(darkDecks, "[DARK] ", true);
                var lightDecks = root.getElementsByTagName("lightDeck");
                that.generateDeckRow(lightDecks, "[LIGHT] ", true);
                var otherDecks = root.getElementsByTagName("otherDeck");
                that.generateDeckRow(otherDecks, "[UNKNOWN] ", true);
            }
            // Those made for a first game come first, under a heading of their own
            var rows = that.libraryDeckListDialog.find(".deckItem");
            var first = rows.filter(function () { return /beginner/i.test($(this).attr("data-deck")); });
            if (first.length > 0 && first.length < rows.length) {
                var others = $("<h3 class='deckKind'>All other decks</h3>").insertBefore(rows.first());
                $("<h3 class='deckKind'>For a first game</h3>").insertBefore(others).after(first);
            }

            that.libraryDeckListDialog.dialog("open");
        });
    },

    /*
     * Popup box that is displayed when the user clicks on the "validate deck" button.
     */
    validateDeck:function () {
        var that = this;
        /* Create the validatedeck dialog box if it does not already exist */
        if (that.validateDeckDialog == null) {
            that.validateDeckDialog = $("<div id=\"validate-deck-dialog\"></div>").dialog({
                title:"Validate Deck",
                autoOpen:false,
                closeOnEscape:true,
                resizable:true,
                modal:true
            });
        } // if
        that.validateDeckDialog.dialog("option", {width:Math.min(800, $(window).width() - 20), height:Math.min(600, $(window).height() - 20)});
        that.validateDeckDialog.html("");
        that.validateDeckDialog.dialog("open");

        var deckContents = this.getDeckContents();
        if ((deckContents != null) && (deckContents != "|")) {
            this.comm.getDeckStats(deckContents,
                    function (html) {
                        $("#validate-deck-dialog").html(html);
                    }, {
                "400":function () {
                    $("#validate-deck-dialog").html("<span id=\"deckstats-invalid-deck\">Invalid deck for getting stats.</span>");
                }
            });
        } else {
            $("#validate-deck-dialog").html("<span id=\"deckstats-deck-has-no-cards\">Deck has no cards</span>");
        }





    }, // validateDeck function


    /** A field on top of the sample decks: only those whose name has the typed words stay. */
    addDeckSearch:function (dialog) {
        var that = this;
        var field = $("<input type='text' class='deckSearch' id='sampleDeckWords' maxlength='60' autocomplete='off'>");
        field.bind("input", function () {
            var words = $.trim(field.val()).toLowerCase().split(/\s+/);
            dialog.find(".deckItem").each(function () {
                var text = $(this).text().toLowerCase();
                $(this).toggle($.grep(words, function (word) { return text.indexOf(word) < 0; }).length === 0);
            });
            dialog.find(".deckKind").toggle($.trim(field.val()) === "");
        });
        dialog.append($("<h3>Search the sample decks</h3>"), $("<label for='sampleDeckWords'>Name or side</label>"), field);
        this.addDeckFinders(dialog);
    },

    addDeckFinders:function (dialog) {
        var that = this;
        if (this._joinFix == null)
            dialog.append($("<button type='button' class='deckFindMore'>Search public decks by card, event or player</button>").click(function () { that.openDeckFinder(); }),
                $("<button type='button' class='deckFindMore'>Decks like the one you are building</button>").click(function () { that.openDeckFinder(true); }));
    },

    /** The tags of one of my decks, as chips, and the button that changes them where they stand. */
    addDeckTags:function (deckElem, deckName, saved) {
        var that = this;
        var chips = $("<span class='deckTags'></span>");
        var show = function (tags) {
            saved = tags || "";
            chips.empty();
            $.each(saved ? saved.split(",") : [], function (i, tag) {
                chips.append($("<span class='deckTag'></span>").text(tag)).append(" ");
            });
        };
        show(saved);
        var button = $("<button title='Tags'><span class='ui-icon ui-icon-tag'></span></button>").button();
        button.click(function () {
            if (deckElem.find(".deckTagEdit").length)
                return;
            var form = $("<form class='deckTagEdit'></form>");
            var field = $("<input type='text' maxlength='200'>").val(saved.split(",").join(", ")).attr("aria-label", "Tags of " + deckName + ", separated by commas");
            var note = $("<div class='deckTagNote' role='status'></div>").text("Separate tags with commas, for example: control, tournament");
            var cancel = $("<button type='button'>Cancel</button>");
            var close = function () {
                form.remove();
                button.focus();
            };
            form.append(field).append($("<button type='submit'>Save tags</button>")).append(" ").append(cancel).append(note);
            cancel.click(close);
            form.keydown(function (event) {
                if (event.which === 27) {
                    event.stopPropagation();
                    close();
                }
            });
            form.submit(function (event) {
                event.preventDefault();
                var failed = function () { note.text("The tags could not be saved. Try again."); };
                that.comm.setDeckTags(deckName, field.val(), function (answer) {
                    show(answer.tags);
                    close();
                }, {"0": failed, "400": failed, "401": failed, "404": failed, "500": failed});
            });
            deckElem.append(form);
            field.focus();
        });
        deckElem.find(".ui-button").last().after(button);
        deckElem.append(chips);
    },

    generateDeckRow:function (decks, prefix, sampleDeck) {
        var that = this;
        for (var i = 0; i < decks.length; i++) {
            var deck = decks[i];

            // Sanity-check the deck
            if (!decks[i].childNodes || (decks[i].childNodes.length == 0)) {
                // This deck is messed up.  Just skip it
                continue;
            }


            var deckName = decks[i].childNodes[0].nodeValue;
            var deckDownloadName = deckName + ".txt";
            var openDeckBut = $("<button title='Open deck'><span class='ui-icon ui-icon-folder-open'></span></button>").button();
            var deckListBut = $("<button title='Deck list'><span class='ui-icon ui-icon-clipboard'></span></button>").button();
            var deleteDeckBut = $("<button title='Delete deck'><span class='ui-icon ui-icon-trash'></span></button>").button();
            var exportDeckBut = $("<button title='Export deck'><span class='ui-icon ui-icon-arrowthickstop-1-s'></span></button>").button();
            var hiddenDeckDownloadLink = $('<a style="height: 0px; width: 0px; display: inline-block"></a>');

            var deckElem = $("<div class='deckItem'></div>").attr({"data-deck": deckName, "data-words": prefix + deckName});
            deckElem.append(openDeckBut);
            deckElem.append(deckListBut);
            deckElem.append(exportDeckBut);
            deckElem.append(hiddenDeckDownloadLink);
            if (!sampleDeck) {
                deckElem.append(deleteDeckBut);
            }
            deckElem.append($("<button type='button' class='deckOpen'></button>").text(prefix + deckName).click((function (open) {
                return function () { open.click(); };
            })(openDeckBut)));
            if (!sampleDeck)
                this.addDeckTags(deckElem, deckName, deck.getAttribute("tags"));

            // Set up deck download button
            var deckLink = this.comm.getPrettyDeckLink(encodeURIComponent(deckName));
            hiddenDeckDownloadLink.attr('href', deckLink);
            hiddenDeckDownloadLink.attr('download', deckDownloadName);

            if (sampleDeck) {
                that.libraryDeckListDialog.append(deckElem);
            }
            else {
                that.deckListDialog.append(deckElem);
            }

            openDeckBut.click(
                    (function (deckName) {
                        return function () {
                            if (!that.okToReplaceDeck())
                                return;
                            if (sampleDeck) {
                                that.comm.getLibraryDeck(deckName,
                                        function (xml) {
                                            that.setupDeck(xml, deckName, sampleDeck);
                                            that.closeDeckList(sampleDeck);
                                        });
                            }
                            else {
                                that.comm.getDeck(deckName,
                                        function (xml) {
                                            that.setupDeck(xml, deckName, sampleDeck);
                                            that.closeDeckList(sampleDeck);
                                        }, null, true);
                            }
                        };
                    })(deckName));

            exportDeckBut.click(
                    (function (hiddenDeckDownloadLink) {
                        return function() {
                            /* Call to the DeckRequestHandler getDeck */
                            hiddenDeckDownloadLink[0].click();
                        };
                    })(hiddenDeckDownloadLink));
            deckListBut.click(
                    (function (deckName) {
                           if (sampleDeck) {
                                return function () {
                                    window.open(GEMP_SERVER + '/deck/libraryHtml?deckName=' + encodeURIComponent(deckName), "_blank");
                                    }
                            }
                            else {
                                return function () {
                                    window.open(GEMP_SERVER + '/deck/html?deckName=' + encodeURIComponent(deckName), "_blank");
                                    }
                            }
                    })(deckName));

            if (!sampleDeck) {
                deleteDeckBut.click(
                        (function (deckName) {
                            return function () {
                                if (confirm("Are you sure you want to delete this deck?")) {
                                    that.comm.deleteDeck(deckName,
                                            function () {
                                                if (that.deckName == deckName) {
                                                    that.deckName = null;
                                                    that.clearDeck();
                                                    that.startHistory();
                                                    that.deckModified(false);
                                                }

                                                that.loadDeckList();
                                            });
                                }
                            };
                        })(deckName));
            }
        }
    },

    clickCardFunction:function (event) {
        var that = this;

        var tar = $(event.target);
        if (tar.length == 1 && tar[0].tagName == "A")
            return true;

        // The details are for reading and pressing; a click anywhere else closes them
        if (this.cardInfoDialog.isOpen() && tar.closest(".card-info-detailed #cardEffects").length > 0)
            return true;

        if (!this.successfulDrag && this.cardInfoDialog.isOpen()) {
            this.cardInfoDialog.mouseUp();
            event.stopPropagation();
            return false;
        }

        if (tar.hasClass("actionArea")) {
            var selectedCardElem = tar.closest(".card");
            if (event.which >= 1) {
                if (!this.successfulDrag) {
                    if (event.shiftKey || event.which > 1) {
                        this.showCardDetails(selectedCardElem.data("card"));
                        return false;
                    } else if (selectedCardElem.hasClass("cardInCollection")) {
                        var cardData = selectedCardElem.data("card");
                        this.selectionFunc(cardData.blueprintId, cardData.testingText, cardData.backSideTestingText, cardData.horizontal, cardData.cardTitle);
                        if (this.extras == null || !this.extras.chosen()) {
                            cardData.tokens = {count:(parseInt(cardData.tokens["count"]) - 1)};
                            layoutTokens(selectedCardElem);
                        }
                    } else if (selectedCardElem.hasClass("packInCollection")) {
                        if (confirm("Would you like to open this pack/box?")) {
                            this.comm.openPack(this.getCollectionType(), selectedCardElem.data("card").blueprintId, function () {
                                that.cardFilter.getCollection();
                            }, {
                                "404":function () {
                                    alert("You have no pack of this type in your collection.");
                                }
                            });
                        }
                    } else if (selectedCardElem.hasClass("cardToSelect")) {
                        this.comm.openSelectionPack(this.getCollectionType(), this.packSelectionId, selectedCardElem.data("card").blueprintId, function () {
                            that.cardFilter.getCollection();
                        }, {
                            "404":function () {
                                alert("You have no pack/box of this type in your collection or that selection is not available for this pack/box.");
                            }
                        });
                        this.selectionDialog.dialog("close");
                    } else if (selectedCardElem.hasClass("selectionInCollection")) {
                        var selectionDialogResize = function () {
                            var width = that.selectionDialog.width() + 10;
                            var height = that.selectionDialog.height() + 10;
                            that.selectionGroup.setBounds(2, 2, width - 2 * 2, height - 2 * 2);
                        };

                        if (this.selectionDialog == null) {
                            this.selectionDialog = $("<div></div>")
                                    .dialog({
                                title:"Choose one",
                                autoOpen:false,
                                closeOnEscape:true,
                                resizable:true,
                                width:400,
                                height:200,
                                modal:true
                            });

                            this.selectionGroup = new NormalCardGroup(this.selectionDialog, function (card) {
                                return true;
                            }, false);

                            this.selectionDialog.bind("dialogresize", selectionDialogResize);
                        }
                        this.selectionDialog.html("");
                        var cardData = selectedCardElem.data("card");
                        this.packSelectionId = cardData.blueprintId;
                        var selection = selectedCardElem.data("selection");
                        var blueprintIds = selection.split("|");
                        for (var i = 0; i < blueprintIds.length; i++) {
                            var card = new Card(blueprintIds[i], cardData.testingText, cardData.backSideTestingText, cardData.horizontal, "selection", "selection" + i, "player");
                            var cardDiv = Card.CreateCardDiv(card.imageUrl, card.testingText, null, card.isFoil(), false, card.isPack(), card.incomplete);
                            cardDiv.data("card", card);
                            cardDiv.addClass("cardToSelect");
                            this.selectionDialog.append(cardDiv);
                        }
                        openSizeDialog(that.selectionDialog);
                        selectionDialogResize();
                    } else if (this._joinFix != null && event.altKey && (selectedCardElem.hasClass("cardInDeck") || selectedCardElem.hasClass("cardOutsideDeck"))) {
                        this.moveCardBetweenZones(selectedCardElem);
                    } else if (selectedCardElem.hasClass("cardInMaybe")) {
                        this.extras.use(selectedCardElem);
                    } else if (selectedCardElem.hasClass("cardInDeck") || selectedCardElem.hasClass("cardOutsideDeck")) {
                        this.removeCardFromDeckOrOutsideDeck(selectedCardElem);
                    }
                    event.stopPropagation();
                }
            }
            return false;
        }
        return true;
    },

    showCardDetails:function (card) {
        if (card != null)
            this.cardDetails.show(card);
    },

    /** The format the deck is built for: the table's in the join editor, otherwise the Format filter's; null for All. */
    getDeckFormatCode:function () {
        if (this._joinFixState != null && this._joinFixState.format)
            return this._joinFixState.format;
        var format = $("#formatSelect").val();
        return format && format !== "all" ? format : null;
    },

    /** Adds the card shown in the details, as a click on it in the collection does. */
    addShownCard:function (card) {
        this.selectionFunc(card.blueprintId, card.testingText, card.backSideTestingText, card.blueprintHorizontal, card.cardTitle);
        if (this.extras != null && this.extras.chosen())
            return;
        $(".cardInCollection", this.normalCollectionDiv).each(function () {
            var cardData = $(this).data("card");
            if (cardData.blueprintId === card.blueprintId) {
                cardData.tokens = {count:(parseInt(cardData.tokens["count"]) - 1)};
                layoutTokens($(this));
            }
        });
    },

    dragCardData:null,
    dragStartX:null,
    dragStartY:null,
    successfulDrag:null,

    dragStartCardFunction:function (event) {
        this.successfulDrag = false;
        var tar = $(event.target);
        if (tar.hasClass("actionArea")) {
            var selectedCardElem = tar.closest(".card");
            if (event.which == 1) {
                this.dragCardData = selectedCardElem.data("card");
                this.dragStartX = event.clientX;
                this.dragStartY = event.clientY;
                return false;
            }
        }
        return true;
    },

    dragStopCardFunction:function (event) {
        if (this.dragCardData != null) {
            if (this.dragStartY - event.clientY >= 20) {
                this.showCardDetails(this.dragCardData);
                this.successfulDrag = true;
            }
            this.dragCardData = null;
            this.dragStartX = null;
            this.dragStartY = null;
            return false;
        }
        return true;
    },

    getDeckContents:function () {
        var result = "";
        var cards = new Array();
        $(".card", this.drawDeckDiv).each(
                function () {
                    cards.push($(this).data("card").blueprintId);
                });
        result += cards;
        result += "|";

        var outsideDeckCards = new Array();
        $(".card", this.outsideDeckDiv).each(
                function () {
                    outsideDeckCards.push($(this).data("card").blueprintId);
                });
        result += outsideDeckCards;

        return result;
    },

    saveDeck:function (reloadList) {
        var that = this;

        var deckContents = this.getDeckContents(), draft = DeckDraftHistory.contentsOf(this.snapshotDeck()), now = this.extras.now(), deckName = this.deckName;
        var history = this.history;
        if (deckContents == null)
            alert("Deck must contain 60 cards");
        else if(this.deckName.length > 45)
            alert("Deck name cannot be longer than 45 characters.");
        else 
            this.saving(this.comm.saveDeck(this.deckName, deckContents, function (xml) {
                that.sayDeckSaved(history !== that.history || that.deckSaved(draft, deckName, now, xml));
            }, {
                "400":function () {
                    alert("Invalid deck format.");
                }
            }, this.collectionType, this.extras.toSend(deckName, false)));
    },

    addCardToContainer:function (blueprintId, testingText, backSideTestingText, horizontal, zone, container, tokens, title) {
        var card = new Card(blueprintId, testingText, backSideTestingText, horizontal, zone, "deck", "player");
        card.cardTitle = title;
        var cardDiv = Card.CreateCardDiv(card.imageUrl, card.testingText, null, card.isFoil(), tokens, card.isPack(), card.incomplete);
        cardDiv.data("card", card);
        CardAccess.describe(cardDiv, card);
        container.append(cardDiv);
        return cardDiv;
    },

    addCardToDeckAndLayout:function (blueprintId, testingText, backSideTestingText, horizontal, title) {
        var that = this;

        this.addCardToDeck(blueprintId, testingText, backSideTestingText, horizontal, title);
        that.deckGroup.layoutCards();

        that.deckModified(true);
    },

    addCardToOutsideDeckAndLayout:function (blueprintId, testingText, backSideTestingText, horizontal, title) {
        var that = this;
        var cardDiv = this.addCardToContainer(blueprintId, testingText, backSideTestingText, horizontal, "outsideDeck", that.outsideDeckDiv, false, title);
        cardDiv.addClass("cardOutsideDeck");
        that.outsideDeckGroup.layoutCards()
        that.deckDirty = true;
        that.deckModified(true);
    },

    addCardToMaybeAndLayout:function (blueprintId, testingText, backSideTestingText, horizontal, title) {
        if (this.extras.add(blueprintId, testingText, backSideTestingText, horizontal, title))
            this.extras.changed();
        else
            this.extras.full();
    },

    // Charlie Code
    loadShields: function (side) {
        var outside = $(".cardOutsideDeck").length;
        if (outside > 0 && !confirm("This replaces the " + outside + " card" + (outside == 1 ? "" : "s") + " outside the deck with all " + (side === "LIGHT" ? "Light" : "Dark") + " Defensive Shields. Continue?"))
            return;
        var that = this;
        var shieldUrl = GEMP_SERVER + "/collection/default?participantId=null&filter=side%3A" + side + "+format%3Aall+cardType%3ADEFENSIVE_SHIELD+sort%3Aname%2Cset%2CcardType+product%3Acard&start=0&count=100&_=1726509590294"
        this.comm.loadShields(shieldUrl, function (xml) {
              $(".cardOutsideDeck").remove();
              var $xml = $(xml);
              $xml.find('card').each(function() {
                  var cardDiv = that.addCardToContainer($(this).attr('blueprintId'), null, null, false, "outsideDeck", that.outsideDeckDiv, false, $(this).attr('title'));
                  cardDiv.addClass("cardOutsideDeck");
              });
              if (side === "LIGHT") {
                var addMythrol = that.addCardToContainer("200_16", null, null, false, "outsideDeck", that.outsideDeckDiv, false);
                addMythrol.addClass("cardOutsideDeck");
              };
              that.outsideDeckGroup.layoutCards();
              that.countCopiesLeft();
              that.deckDirty = true;
              that.deckModified(true);
          }, {
                "400":function ()
                {
                    alert("Could not locate shields");
                }
          });
    },
    deckModified:function (value) {
        var fix = this._joinFixState;
        if (fix != null && !fix.restoring) {
            // Every Deckbuilder edit ends here; each call is one undo step (work#221).
            if (value)
                fix.history.record(this.snapshotDeck());
            if (this.workbench != null)
                this.workbench.changed();
            this.joinFixRefresh();
            return;
        }
        if (this.dayShields != null)
            this.dayShields.changed();
        if (this.history != null) {
            // One edit is one step. Back at the deck that was opened or saved last, nothing is unsaved.
            if (value) {
                this.history.record(this.snapshotDeck());
                // Notes have the undo of their own field; here they only count as unsaved
                value = this.history.isDirty() || this.extras.notesChanged();
            } else {
                this.history.markSaved();
                this.extras.savedNotes = this.extras.notes;
            }
            this.showHistory();
        }
        this._unsavedChanges = value;
        if (this.workbench != null)
            this.workbench.changed();
        if (this.findInDeck != null)
            this.findInDeck.mark();
        var name = (this.deckName == null) ? "New deck" : this.deckName;
        if (this.deckName == null && this._wikiDeck != null)
            name = this._wikiDeck.title + " (" + (this._wikiDeck.from || "from the wiki, not saved") + ")";
        if (this.sampleDeck) {
            name = "[Sample Deck] " + name;
        }

        if (value)
            $("#editingDeck").text(name + " - modified");
        else
            $("#editingDeck").text(name);
    },

    addCardToDeck:function (blueprintId, testingText, backSideTestingText, horizontal, title) {
        var that = this;
        blueprintId = Card.NormalizeBlueprintId(blueprintId);
        var added = false;
        $(".card.cardInDeck", this.drawDeckDiv).each(
                function () {
                    var cardData = $(this).data("card");
                    if (cardData.blueprintId == blueprintId) {
                        var attDiv = that.addCardToContainer(blueprintId, testingText, backSideTestingText, horizontal, "attached", that.drawDeckDiv, false, title);
                        cardData.attachedCards.push(attDiv);
                        added = true;
                    }
                });
        if (!added) {
            var div = this.addCardToContainer(blueprintId, testingText, backSideTestingText, horizontal, "deck", this.drawDeckDiv, false, title)
            div.addClass("cardInDeck");
        }

        this.deckDirty = true;
    },

    checkDeckStatsDirty:function () {
        if (this.deckDirty) {
            this.deckDirty = false;
            this.updateDeckStats();
        } else {
            var that = this;
            setTimeout(
                    function () {
                        that.checkDeckStatsDirty();
                    }, that.checkDirtyInterval);
        }
    },

    updateDeckStats:function () {
        var that = this;
        var deckContents = this.getDeckContents();
        // Checking goes on whatever the server answers. An answer for an earlier state of the deck is dropped.
        var request = this._statsRequest = (this._statsRequest || 0) + 1;
        setTimeout(
                function () {
                    that.checkDeckStatsDirty();
                }, that.checkDirtyInterval);
        if (deckContents != null) {
            this.comm.getDeckStats(deckContents,
                    function (html) {
                        if (request != that._statsRequest)
                            return;
                        $("#deckStats").html(html);
                        that.joinFixShowLegality(html);
                    }, {
                "400":function () {
                    if (request == that._statsRequest)
                        $("#deckStats").html("<span id=\"deckstats-invalid-deck\">Invalid deck for getting stats.</span>");
                }
            });
        } else {
            $("#deckStats").html("<span id=\"deckstats-deck-has-no-cards\">Deck has no cards</span>");
        }
    },

    /** One copy of the card leaves the deck, or the cards outside of it. */
    takeOut:function (cardDiv) {
        var cardData = cardDiv.data("card");
        if (cardData.attachedCards.length > 0) {
            cardData.attachedCards[0].remove();
            cardData.attachedCards.splice(0, 1);
        } else {
            cardDiv.remove();
        }
    },

    removeCardFromDeckOrOutsideDeck:function (cardDiv) {
        var cardData = cardDiv.data("card");
        this.takeOut(cardDiv);
        var cardInCollectionElem = null;
        $(".card", this.normalCollectionDiv).each(
                function () {
                    var tempCardData = $(this).data("card");
                    if (tempCardData.blueprintId == cardData.blueprintId)
                        cardInCollectionElem = $(this);
                });
        if (cardInCollectionElem != null) {
            var cardInCollectionData = cardInCollectionElem.data("card");
            cardInCollectionData.tokens = {count:(parseInt(cardInCollectionData.tokens["count"]) + 1)};
            layoutTokens(cardInCollectionElem);
        }

        this.layoutDeck();
        this.deckDirty = true;
        this.deckModified(true);
    },

    removeCards:function () {
        $(".cardInDeck").each(
                function () {
                    var cardData = $(this).data("card");
                    for (var i = 0; i < cardData.attachedCards.length; i++)
                        cardData.attachedCards[i].remove();
                });
        $(".cardInDeck").remove();
        $(".cardOutsideDeck").remove();
        $(".cardInMaybe").remove();
    },

    clearDeck:function () {
        this.removeCards();
        if (this.extras != null)
            this.extras.clear();
        if (this.workbench != null)
            this.workbench.opened();

        this.layoutUI(false);

        this.deckDirty = true;
    },

    setupDeck:function (xml, deckName, sampleDeck) {
        var root = xml.documentElement;
        if (root.tagName == "deck") {
            this.clearDeck();
            this.deckName = deckName;
            this.sampleDeck = sampleDeck;
            if (deckName != null)
                this.forgetWikiDeck();
            if (sampleDeck) {
                $("#editingDeck").text("[Sample Deck] " + deckName);
            }
            else {
                $("#editingDeck").text(deckName);
            }
            var cards = root.getElementsByTagName("card");
            for (var i = 0; i < cards.length; i++)
                this.addCardToDeck(cards[i].getAttribute("blueprintId"), cards[i].getAttribute("testingText"), cards[i].getAttribute("backSideTestingText"), cards[i].getAttribute("horizontal"), cards[i].getAttribute("title"));

            var cardsOutsideDeck = root.getElementsByTagName("cardOutsideDeck");
            for (var i = 0; i < cardsOutsideDeck.length; i++)
                this.addCardToContainer(cardsOutsideDeck[i].getAttribute("blueprintId"), cardsOutsideDeck[i].getAttribute("testingText"), cardsOutsideDeck[i].getAttribute("backSideTestingText"), cardsOutsideDeck[i].getAttribute("horizontal"), "outsideDeck", this.outsideDeckDiv, false, cardsOutsideDeck[i].getAttribute("title")).addClass("cardOutsideDeck");

            if (this.extras != null) {
                this.extras.read(root, sampleDeck ? null : deckName);
                this.layoutUI(true);
            }
            this.layoutUI(false);

            this.cardFilter.getCollection();
            this.startHistory();
        }
        this.deckModified(false);
    },

    sayCards:function (text) {
        this.cardsText = text;
        if (this.cardsSaid == null)
            return;
        this.cardsSaid.text(text);
        this.cardsNone.text(text);
    },

    /** "Search all cards", "Search my cards", or the cards of a league. */
    nameCardsScope:function () {
        var type = this.getCollectionType();
        this.cardsHeading.text(type === "default" || type == null ? "Search all cards" : type === "permanent" ? "Search my cards" : "Search the cards of " + $("#collectionSelect option:selected").text());
    },

    clearCollection:function () {
        $(".card", this.normalCollectionDiv).remove();
    },

    addCardToCollection:function (type, blueprintId, testingText, backSideTestingText, count, side, contents, horizontal, title) {
        if (type == "pack") {
            if (blueprintId.substr(0, 3) == "(S)") {
                var card = new Card(blueprintId, null, null, horizontal, "pack", "selection", "player");
                card.tokens = {"count":count};
                var cardDiv = Card.CreateCardDiv(card.imageUrl, card.testingText, null, false, true, true, false, card.incomplete);
                cardDiv.data("card", card);
                cardDiv.data("selection", contents);
                cardDiv.addClass("selectionInCollection");
            } else {
                var card = new Card(blueprintId, null, null, horizontal, "pack", "collection", "player");
                card.tokens = {"count":count};
                var cardDiv = Card.CreateCardDiv(card.imageUrl, card.testingText, null, false, true, true, false, card.incomplete);
                cardDiv.data("card", card);
                cardDiv.addClass("packInCollection");
            }
            this.normalCollectionDiv.append(cardDiv);
        } else if (type == "card") {
            var card = new Card(blueprintId, testingText, backSideTestingText, horizontal, "card", "collection", "player");
            card.cardTitle = title;
            var countInDeck = 0;
            $(".card", this.deckDiv).not(".cardInMaybe").each(
                    function () {
                        var tempCardData = $(this).data("card");
                        if (blueprintId == tempCardData.blueprintId)
                            countInDeck++;
                    });
            card.owned = count;
            card.tokens = {"count":count - countInDeck};
            var cardDiv = Card.CreateCardDiv(card.imageUrl, card.testingText, null, card.isFoil(), true, false, card.incomplete);
            cardDiv.data("card", card);
            cardDiv.addClass("cardInCollection");
            CardAccess.describe(cardDiv, card);
            this.normalCollectionDiv.append(cardDiv);
        }
    },

    finishCollection:function () {
        this.cardsNone.toggle($(".card", this.normalCollectionDiv).length === 0);
        this.normalCollectionGroup.layoutCards();
    },

    layoutUI:function (layoutDivs) {
        if (layoutDivs) {
            var manageHeight = this._joinFix != null ? 96 : 23;

            var padding = 5;
            var collectionWidth = this.collectionDiv.width();
            var collectionHeight = this.collectionDiv.height();

            var deckWidth = this.deckDiv.width();

            this.manageDecksDiv.css({position:"absolute", left:padding, top:padding, width:deckWidth, height:manageHeight});
            if (this.workbench != null)
                manageHeight = this.workbench.toolbarHeight(manageHeight);

            // The notice about a wiki deck takes its room from the deck below it
            if (this.wikiDeckNotice != null) {
                this.wikiDeckNotice.css({left:padding * 2, top:manageHeight + 2 * padding, width:deckWidth - 2 * padding});
                manageHeight += this.wikiDeckNotice.outerHeight() + padding;
            }

            if (this.findInDeck != null) {
                var seenWidth = this.workbench != null ? this.workbench.seenWidth(deckWidth) : deckWidth;
                manageHeight += this.findInDeck.place(padding * 2, manageHeight + 2 * padding, seenWidth - 3 * padding);
            }

            if (this.workbench != null)
                deckWidth -= this.workbench.sideWidth(deckWidth) + this.workbench.edge();
            // The line under the deck has the choice of the layout; on a touch screen that is in the toolbar
            var bottomLine = this.workbench != null && this.workbench.touch ? 4 : 50;

            var deckHeight = Math.max(this.deckDiv.height(), this.workbench != null ? this.workbench.leastHeight() : 0) - (manageHeight + padding);
            var rowHeight = Math.floor((deckHeight - 6 * padding) / 10);

            this.drawDeckLabelDiv.css({ position:"absolute", left:padding * 2 + 10, top:manageHeight + 2 * padding + 10, width:deckWidth - 2 * padding - 10, height:10 });
            this.drawDeckDiv.css({ position:"absolute", left:padding * 2, top:manageHeight + 2 * padding, width:deckWidth - 2 * padding, height:(5 * (deckHeight - 2 * padding - bottomLine) / 6) - padding });
            this.deckGroup.setBounds(0, 0, deckWidth - padding, (5 * (deckHeight - 2 * padding - bottomLine) / 6) - padding);

            // The Maybe pile shares the row with the cards outside the deck, while there is one
            var outsideWidth = deckWidth - 2 * padding;
            if (this.extras != null && this.workbench != null)
                outsideWidth = this.extras.layout(padding * 2, manageHeight + 2 * padding + (5 * (deckHeight - 2 * padding - bottomLine) / 6) + padding, outsideWidth, ((deckHeight - 2 * padding - bottomLine) / 6) - padding);

            this.outsideDeckLabelDiv.css({ position:"absolute", left:padding * 2 + 10, top:manageHeight + 2 * padding + (5 * (deckHeight - 2 * padding - bottomLine) / 6) + padding + 10, width:outsideWidth - 10, height:10 });
            this.outsideDeckDiv.css({ position:"absolute", left:padding * 2, top:manageHeight + 2 * padding + (5 * (deckHeight - 2 * padding - bottomLine) / 6) + padding, width:outsideWidth, height:((deckHeight - 2 * padding - bottomLine) / 6) - padding });
            this.outsideDeckGroup.setBounds(0, 0, outsideWidth + padding, ((deckHeight - 2 * padding - bottomLine) / 6) - padding);

            this.bottomBarDiv.css({ position:"absolute", left:padding * 2, top:manageHeight + padding + deckHeight - bottomLine, width:deckWidth - 2 * padding, height:bottomLine });

            // On a low window the filters scroll, so there is always room for a row of cards
            var filtersHeight = Math.max(200, Math.min(this.cardFilter.getFiltersHeight() + this.cardsScope.outerHeight(), collectionHeight - 40 - 180));
            if (this.workbench != null)
                filtersHeight = this.workbench.filtersHeight(filtersHeight, collectionHeight);
            var cardsTop = 40 + filtersHeight;
            this.cardFilter.layoutUi(padding, 0, collectionWidth - padding, filtersHeight);

            this.normalCollectionDiv.css({ position:"absolute", left:padding, top:cardsTop, width:collectionWidth - padding, height:collectionHeight - cardsTop });
            this.normalCollectionGroup.setBounds(padding, 0, collectionWidth, collectionHeight - cardsTop);

            if (this.workbench != null)
                this.workbench.place(padding * 2, manageHeight + 2 * padding, deckWidth - 2 * padding, deckHeight - bottomLine - 2 * padding);

        } else {
            this.layoutDeck();
            this.normalCollectionGroup.layoutCards();
        }
    },

    layoutDeck:function () {
        this.drawDeckLabelDiv.find(".deckStart").toggle(this._joinFix == null && $(".card", this.drawDeckDiv).length + $(".card", this.outsideDeckDiv).length === 0);
        this.outsideDeckGroup.layoutCards();
        this.deckGroup.layoutCards();
        if (this.extras != null)
            this.extras.group.layoutCards();
    },

    processError:function (xhr, ajaxOptions, thrownError) {
        if (this.cardsText === "Loading the cards…")
            this.sayCards("The cards could not be loaded. Change a filter to try again.");
        if (xhr != null && xhr.status === 401 && (this._wikiDeckLink != null || this._foundDeckLink != null)) {
            this.showSignInNotice();
            return;
        }
        if (thrownError != "abort")
            alert("There was a problem during communication with server");
    },

    /** Puts the cards of a deck file on the page, as if the deck had come from the server. */
    showImportedDeck:function (xml, deckName) {
        var xmlDocument = jQuery.parseXML(xml);
        // The overlay text of a playtest card is HTML that only the server may supply, never a file.
        $("card, cardOutsideDeck, maybeCard", xmlDocument).removeAttr("testingText").removeAttr("backSideTestingText").each(function () {
            this.setAttribute("blueprintId", Card.CurrentBlueprintId(this.getAttribute("blueprintId") || ""));
        });
        this.setupDeck(xmlDocument, deckName, false);
    },

    importDeck:function() {
        var that = this;

        // Register for change events on our hidden file-input <input type=file> element
        // We use this hidden element to open the file-picker
        $('#browseInputDeckInput').change('change', onInputChangeHandler);

        function unbindFileHandler() {
            $('#browseInputDeckInput').unbind('change', onInputChangeHandler);
        }

        // existing: the deck of this name that is replaced. The file's Maybe pile is kept; notes stay unless the file has them.
        function saveImportedNewDeck(xml, deckName, existing) {
            that.showImportedDeck(xml, deckName);
            if (existing != null && that.extras != null) {
                var fileNotes = jQuery.parseXML(xml).documentElement.getElementsByTagName("notes")[0];
                var savedNotes = existing.documentElement.getElementsByTagName("notes")[0];
                if (fileNotes == null && savedNotes != null) {
                    that.extras.notes = that.extras.savedNotes = $(savedNotes).text();
                    that.extras.stored = $.extend({name: deckName}, that.extras.now());
                }
                that.layoutUI(true);
                that.startHistory();
                that.deckModified(false);
            }

            // Give the screen a chance to re-layout before importing the deck
            setTimeout(function(){
                that.saveDeck(true);
            }, 1000);
        }

        function onInputChangeHandler() {

            // Immediately unsubscribe from the event so these don't stack up
            unbindFileHandler();

            // Get the 'file' object that the user picked (if any)
            var file = document.getElementById("browseInputDeckInput").files[0];
            if (file) {

                // Read the file as text.  Once we've read it, parse it back into an XML document
                // just as if we had gotten that XML document from the server
                var reader = new FileReader();
                reader.readAsText(file, "UTF-8");
                reader.onload = function (evt) {

                    // Finished reading. Release the file in case the user browses to the same file again later
                    $('#browseInputDeckInput').val('');

                    // Get the xml that we just read from the file
                    var importedXml = evt.target.result;

                    // Build a default deck name (Remove the extension from the deck name (if any))
                    var deckName = file.name;
                    var indexOfDot = deckName.indexOf('.');
                    deckName = deckName.substr(0, indexOfDot);

                    // If we couldn't get the deck name for some reason, generate a random name.
                    if (!deckName || deckName.length == 0) {
                        deckName = "importedDeck" + Math.floor(Math.random() * 100000)
                    }


                    // In the editor over a table nothing is saved before "Save deck": the cards are put on the page only
                    if (that._joinFixState != null) {
                        that._joinFixState.importedName = deckName.substr(0, 40);
                        try {
                            that.showImportedDeck(importedXml, null);
                            that.deckModified(true);
                            that._joinFixState.statusDiv.text("Imported. Save the deck to use it.");
                        } catch (e) {
                            that._joinFixState.statusDiv.text("This file is not a deck that GEMP can read.");
                        }
                        return;
                    }

                    // See if we already have a deck with this name. Ask if they want to overwrite
                    that.comm.getDeck(deckName, function (deckFromServerXml) {
                        // See if we have a deck with that name with any cards in it
                        if (deckFromServerXml.firstChild && deckFromServerXml.firstChild.childNodes.length > 0) {
                            var result = confirm("You already have a deck of this name. Do you want to overwrite it?");
                            if (result) {
                                saveImportedNewDeck(importedXml, deckName, deckFromServerXml);
                            }
                        } else {
                            saveImportedNewDeck(importedXml, deckName);
                        }
                    }, null, true);

                }
                reader.onerror = function (evt) {
                    // Finished reading (albeit an error). Release the file in case the user browses to the same file again later
                    $('#browseInputDeckInput').val('');

                    alert("Deck import failed.");
                }
            }
        }

        // After we have registered, click on the hidden file-input element
        $('#browseInputDeckInput').get(0).click();

    },

    /** The open deck as a file, including unsaved cards and the Maybe pile. */
    exportOpenDeck:function () {
        var xml = DeckFile.xml(this.snapshotDeck());
        var name = (this.deckName || "deck") + ".txt";
        var blob = new Blob([xml], {type: "text/plain;charset=UTF-8"});
        var url = URL.createObjectURL(blob);
        var link = document.createElement("a");
        link.href = url;
        link.download = name;
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        URL.revokeObjectURL(url);
    }
});
