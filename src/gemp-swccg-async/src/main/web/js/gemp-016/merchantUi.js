var GempSwccgMerchantUI = Class.extend({
    comm:null,

    cardsDiv:null,
    cardsGroup:null,

    filterDiv:null,
    cardFilter:null,

    pocketDiv:null,
    hideMerchantDiv:null,
    countDiv:null,

    cardInfoDialog: null,
    questionDialog:null,

    currencyCount:null,
    foilCost:null, // what a foil costs beside 4 copies of the card, from the server
    foilStraight:null, // and without any copies (#2003)
    ownedCompareSelect:'GREATER_THAN_OR_EQUAL_TO',
    ownedMin:0,
    hideMerchant:false,

    init:function (cardListElem, cardFilterElem) {
        var that = this;

        if (typeof Card !== "undefined" && Card.applyFoilPresentation)
            Card.applyFoilPresentation();

        this.comm = new GempSwccgCommunication(GEMP_SERVER, that.processError);

        this.cardFilter = new CardFilter(cardFilterElem, cardFilterElem,
                function (filter, start, count, callback) {
                    that.comm.getMerchant(filter, that.ownedCompareSelect, that.ownedMin, start, count, callback);
                },
                function (rootElem) {
                    that.clearList(rootElem);
                },
                function (elem, type, blueprintId, testingText, backSideTestingText, count) {
                    that.addCardToList(elem, type, blueprintId, testingText, backSideTestingText, count);
                },
                function () {
                    that.finishList();
                });
        if (window.FormatPicker)
            FormatPicker.attach($("#formatSelect"), this.comm);
        if (window.SetPicker)
            new SetPicker(this.comm, function () { return false; });
        if (window.PickerSettings)
            PickerSettings.of(this.comm).refresh();

        this.cardsDiv = cardListElem;
        this.cardsGroup = new NormalCardGroup(this.cardsDiv, function (card) {
            return true;
        });

        this.filterDiv = cardFilterElem;

        this.pocketDiv = $("<div class='pocket'></div>");

        this.hideMerchantDiv = $("<div class='hideMerchant'><label for='hideMerchantCheck'>Hide merchant</label><input type='checkbox' id='hideMerchantCheck' value='hideMerchant'/></div>");

        this.countDiv = $("<div class='countDiv'>Owned <select id='ownedCompareSelect'><option value='LESS_THAN_OR_EQUAL_TO'><=</option><option value='EQUALS'>=</option><option value='GREATER_THAN_OR_EQUAL_TO' selected>>=</option></select> <select id='ownedMin'><option value='0'>0</option><option value='1'>1</option><option value='2'>2</option><option value='3'>3</option><option value='4'>4</option><option value='5'>5</option><option value='6'>6</option><option value='7'>7</option><option value='8'>8</option><option value='9'>9</option><option value='10'>10</option></select></div>");

        this.filterDiv.append(this.pocketDiv);
        this.filterDiv.append(this.hideMerchantDiv);
        this.filterDiv.append(this.countDiv);

        $("#ownedMin").change(
                function () {
                    that.ownedMin = $("#ownedMin option:selected").prop("value");
                    that.cardFilter.getCollection();
                });

        $("#ownedCompareSelect").change(
                function () {
                    that.ownedCompareSelect = $("#ownedCompareSelect option:selected").prop("value");
                    that.cardFilter.getCollection();
                });

        $("#hideMerchantCheck").change(
                function () {
                    that.hideMerchant = $("#hideMerchantCheck").prop("checked");
                    that.cardFilter.getCollection();
                });

        this.cardInfoDialog = new CardInfoDialog(window.innerWidth, window.innerHeight);

        this.questionDialog = $("<div></div>")
                .dialog({
            autoOpen:false,
            closeOnEscape:true,
            resizable:false,
            modal:true,
            title:"Merchant operation"
        });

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
        $("body").mousedown(
                function (event) {
                    return that.dragStartCardFunction(event);
                });
        $("body").mouseup(
                function (event) {
                    return that.dragStopCardFunction(event);
                });

        if (window.merchantTouch)
            this.buildTouch();

        this.cardFilter.getCollection();
    },

    // A phone or a tablet: what stands beside the filters on a computer is in a bar, and on a phone the filters are
    // behind a button, so the cards have the screen.
    buildTouch:function () {
        var that = this;
        this.touchToggle = $("<button type='button' class='filtersToggle' aria-expanded='false'>Filters</button>").click(function () {
            that.filtersOpen = !that.filtersOpen;
            $(this).attr("aria-expanded", String(that.filtersOpen));
            that.layoutTouch($(window).width(), $(window).height() - MerchantTabs.height());
        });
        this.touchBar = $("<div class='merchantBar'></div>").append(this.touchToggle, this.pocketDiv, this.hideMerchantDiv, this.countDiv);
        this.filterDiv.append(this.touchBar);
    },

    touchToggle:null,
    touchBar:null,
    filtersOpen:false,

    layoutTouch:function (width, height) {
        var beside = width >= 700 && height >= 600;   // a tablet has the filters beside the cards
        var filtersWidth = beside ? 340 : width, open = beside || this.filtersOpen;
        this.touchToggle.toggle(!beside);
        $("body").toggleClass("filtersShown", open && !beside);   // the tabs give their place to the filters
        height = $(window).height() - MerchantTabs.height();
        this.filterDiv.css({position:"absolute", left:0, top:0, width:width});
        this.touchBar.css({position:"absolute", left:0, top:44, width:width});
        var top = 44 + this.touchBar.outerHeight();
        this.cardFilter.layoutUi(0, 0, width, 0);
        this.cardFilter.fullFilterDiv.css({top:top, width:filtersWidth, height:height - top}).toggle(open);

        var left = beside ? filtersWidth + 6 : 0;
        this.cardsDiv.css({position:"absolute", left:left, top:top, width:width - left, height:height - top, overflowX:"hidden", overflowY:"auto"})
            .toggle(beside || !open);
        this.layoutTouchCards();
    },

    // The cards are large enough to read their prices, two or more in a row, and the list scrolls.
    layoutTouchCards:function () {
        var cards = this.cardsGroup.getCardElems().length, width = this.cardsDiv.width() - 8;
        if (cards === 0 || width <= 0)
            return;
        var inRow = Math.max(2, Math.floor(width / 170)), rows = Math.ceil(cards / inRow), padding = this.cardsGroup.padding;
        var cardHeight = Math.floor((width - inRow * (padding + 1)) / inRow * 1.39);
        this.cardsGroup.maxCardHeight = cardHeight;
        this.cardsGroup.setBounds(4, 0, width, rows * cardHeight + (rows - 1) * padding);
        this.cardsGroup.layoutCards();
    },

    /** The buttons on a card, one above the other from its lower edge, high enough for a finger. */
    layoutTouchButtons:function (cardElem, width, height) {
        $(".owned", cardElem).css({position:"absolute", left:4, top:4, width:30, height:30});
        var bottom = height - 4;
        $.each([".tradeFoil", ".sellPrice", ".buyPrice", ".sellAll"], function (i, name) {
            var button = $(name, cardElem);
            if (button.length === 0)
                return;
            bottom -= 42;
            button.css({position:"absolute", left:4, top:bottom, width:width - 8, height:40, margin:0});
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
                this.cardInfoDialog.showCard(this.dragCardData);
                this.successfulDrag = true;
            }
            this.dragCardData = null;
            this.dragStartX = null;
            this.dragStartY = null;
            return false;
        }
        return true;
    },

    clickCardFunction:function (event) {
        var that = this;

        var tar = $(event.target);
        if (tar.length == 1 && tar[0].tagName == "A")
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
                    if (event.shiftKey || event.which > 1 || window.merchantTouch) {
                        this.cardInfoDialog.showCard(selectedCardElem.data("card"));
                        return false;
                    }
                    event.stopPropagation();
                }
            }
            return false;
        }
        return true;
    },

    clearList:function (rootElem) {
        $(".card", this.cardsDiv).remove();
        this.currencyCount = rootElem.getAttribute("currency");
        this.foilCost = rootElem.getAttribute("foilCost");
        this.foilStraight = rootElem.getAttribute("foilStraight");
        this.pocketDiv.html(formatPrice(this.currencyCount));
    },

    addCardToList:function (elem, type, blueprintId, testingText, backSideTestingText, count) {
        var buyPrice = elem.getAttribute("buyPrice");
        var sellPrice = elem.getAttribute("sellPrice");
        var tradeFoil = elem.getAttribute("tradeFoil");
        var horizontal = elem.getAttribute("horizontal");

        var that = this;
        var sizeListeners = new Array();
        sizeListeners[0] = {
            sizeChanged:function (cardElem, width, height) {
                if (window.merchantTouch) {
                    that.layoutTouchButtons(cardElem, width, height);
                    return;
                }
                $(".owned", cardElem).css({position:"absolute", left:5, top:height - 60, width:30, height:30});
                $(".buyPrice", cardElem).css({position:"absolute", left:40, top:height - 80, width:width - 45, height:25});
                $(".sellPrice", cardElem).css({position:"absolute", left:40, top:height - 50, width:width - 45, height:25});
                $(".tradeFoil", cardElem).css({position:"absolute", left:40, top:height - 20, width:width - 45, height:15});
                $(".sellAll", cardElem).css({position:"absolute", left:40, top:height - 100, width:width - 45, height:15});
            }
        };

        var cardDiv = null;
        var card = null;

        if (type == "pack") {
            card = new Card(blueprintId, null, null, false, "merchant", "collection", "player");
            cardDiv = Card.CreateCardDiv(card.imageUrl, card.testingText, null, false, true, true, card.incomplete, null);
            cardDiv.data("card", card);
            cardDiv.data("sizeListeners", sizeListeners);
            this.cardsDiv.append(cardDiv);
        } else if (type == "card") {
            card = new Card(blueprintId, testingText, backSideTestingText, horizontal, "merchant", "collection", "player");
            cardDiv = Card.CreateCardDiv(card.imageUrl, card.testingText, null, card.isFoil(), true, false, card.incomplete, null);
            cardDiv.data("card", card);
            cardDiv.data("sizeListeners", sizeListeners);
            this.cardsDiv.append(cardDiv);
        }

        if (cardDiv != null) {
            cardDiv.append("<div class='owned'>" + count + "</div>");
            if (!this.hideMerchant) {
                if (buyPrice != null) {
                    var formattedBuyPrice = formatPrice(buyPrice);
                    var buyBut = $("<div class='buyPrice'><span>Sell for<br/>" + formattedBuyPrice + "</span></div>").button();
                    buyBut.click(
                            function () {
                                that.displayMerchantAction(card, "Do you want to sell this card for " + formattedBuyPrice + "?",
                                        function () {
                                            that.comm.sellItem(blueprintId, buyPrice, function () {
                                                that.cardFilter.getCollection();
                                            });
                                        });
                            });
                    cardDiv.append(buyBut);

                    if (count > 1) {
                        var sellAllBut = $("<div class='sellAll'><span>Sell all</span></div>").button();
                        sellAllBut.click(
                                function() {
                                    that.displayMerchantAction(card, "Do you want to sell all of your copies of this card?",
                                            function () {
                                                that.comm.sellAll(blueprintId, buyPrice, function () {
                                                    that.cardFilter.getCollection();
                                                })
                                            }
                                    )
                                }
                        );
                        cardDiv.append(sellAllBut);
                    }
                }
                if (sellPrice != null) {
                    var formattedSellPrice = formatPrice(sellPrice);
                    var sellBut = $("<div class='sellPrice'><span>Buy for<br/>" + formattedSellPrice + "</span></div>").button();
                    sellBut.click(
                            function () {
                                that.displayMerchantAction(card, "If you buy this item, it will be added to your 'My Cards' collection, which can be accessed via the Deck Builder.<br/><br/>Do you want to buy this item for " + formattedSellPrice + "?",
                                        function () {
                                            that.comm.buyItem(blueprintId, sellPrice, function () {
                                                that.cardFilter.getCollection();
                                            });
                                        });
                            });
                    if (parseInt(sellPrice) > parseInt(this.currencyCount)) {
                        sellBut.button({disabled:true});
                        sellBut.css({color:"#ff0000"});
                    }
                    cardDiv.append(sellBut);
                }
                if (tradeFoil == "true" || elem.getAttribute("foil") == "true") {
                    var foilBut = $("<div class='tradeFoil'><span>Foil</span></div>").button();
                    foilBut.click(function () {
                        that.askFoil(card, blueprintId, tradeFoil == "true", elem.getAttribute("foil") == "true", count);
                    });
                    cardDiv.append(foilBut);
                }
            }
        }
    },

    /** The two ways to a foil: four copies and a fee, or credits alone. What is not possible now says what is missing. */
    askFoil:function (card, blueprintId, trades, sells, count) {
        var that = this, credits = parseInt(this.currencyCount, 10), again = function () { that.cardFilter.getCollection(); };
        var answers = [], missing = function (price) { return creditsText(price - credits) + " missing"; };
        if (trades || sells)
            answers.push({label: "Trade 4 copies and " + formatPrice(this.foilCost), why: trades ? "" : count < 4 ? "You have " + count + (count == 1 ? " copy" : " copies") : missing(this.foilCost),
                run: function () { that.comm.tradeInFoil(blueprintId, again); }});
        if (sells)
            answers.push({label: "Buy for " + formatPrice(this.foilStraight), why: credits < this.foilStraight ? missing(this.foilStraight) : "",
                run: function () { that.comm.buyFoil(blueprintId, that.foilStraight, again); }});
        this.displayMerchantAction(card, "A foil of this card. It plays the same and shines.", null, answers);
    },

    /** answers: in place of Yes, [{label, why, run}]; one with a why can't be pressed and says it. */
    displayMerchantAction:function (card, text, yesFunc, answers) {
        var that = this;
        this.questionDialog.html("");
        this.questionDialog.html("<div style='scroll: auto'></div>");
        var floatCardDiv = $("<div style='float: left;'></div>");
        floatCardDiv.append(Card.CreateFullCardDiv(card.imageUrl, null, card.foil, card.horizontal, card.isPack()));
        this.questionDialog.append(floatCardDiv);
        var questionDiv = $("<div id='cardEffects'>" + text + "</div>");
        questionDiv.append("<br/>");
        $.each(answers || [{label: "Yes", run: yesFunc}], function (i, answer) {
            questionDiv.append($("<button>" + answer.label + "</button>").button({disabled: !!answer.why}).click(
                function () {
                    that.questionDialog.dialog("close");
                    answer.run();
                }));
            if (answer.why)
                questionDiv.append($("<div class='foilMissing'></div>").text(answer.why));
            if (answers)
                questionDiv.append("<br/>");
        });
        questionDiv.append($("<button></button>").text(answers ? "Not now" : "No").button().click(
                function () {
                    that.questionDialog.dialog("close");
                }));
        this.questionDialog.append(questionDiv);

        var windowWidth = $(window).width();
        var windowHeight = $(window).height();

        var horSpace = 230;
        var vertSpace = 45;

        if (card.horizontal) {
            // 500x360
            this.questionDialog.dialog({width:Math.min(500 + horSpace, windowWidth), height:Math.min(380 + vertSpace, windowHeight)});
        } else {
            // 360x500
            this.questionDialog.dialog({width:Math.min(360 + horSpace, windowWidth), height:Math.min(520 + vertSpace, windowHeight)});
        }
        if (window.merchantTouch) {
            this.questionDialog.addClass("merchantAsk");
            this.questionDialog.dialog({width:Math.min(420, windowWidth - 8), height:"auto"});
        }
        this.questionDialog.dialog("open");
    },

    finishList:function () {
        if (window.merchantTouch) {
            this.layoutTouchCards();
            return;
        }
        this.cardsGroup.layoutCards();
    },

    layoutUI:function () {
        var filterWidth = $(this.filterDiv).width();
        var filterHeight = $(this.filterDiv).height();
        this.cardFilter.layoutUi(0, 0, filterWidth, filterHeight);

        var cardsGroupWidth = $(this.cardsDiv).width();
        var cardsGroupHeight = $(this.cardsDiv).height();
        this.cardsGroup.setBounds(0, 0, cardsGroupWidth, cardsGroupHeight);

        this.pocketDiv.css({position:"absolute", left:filterWidth - 60, top:35, width:60, height:18});
        this.hideMerchantDiv.css({position:"absolute", left:filterWidth - 130, top:62, width:130, height:18, textAlign:"right", whiteSpace:"nowrap"});
        this.countDiv.css({position:"absolute", left:filterWidth - 175, top:80, width:175, height:20});
    },

    processError:function (xhr, ajaxOptions, thrownError) {
        if (thrownError != "abort")
            alert("There was a problem during communication with server");
    }
});
