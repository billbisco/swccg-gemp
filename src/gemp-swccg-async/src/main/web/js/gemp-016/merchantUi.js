// The merchant's price for trading 4 copies of a card for a foil (MerchantService.TRADE_FOIL_COST), in credits
var TRADE_FOIL_COST_CREDITS = 500;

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
        // Only the picture is shown here: on a phone the room for words beside it would leave none for the card
        if (window.merchantTouch)
            this.cardInfoDialog.detailsRoom = 0;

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
            that.layoutTouch($(window).width(), $(window).height());
        });
        this.touchBar = $("<div class='merchantBar'></div>").append(this.touchToggle, this.pocketDiv, this.hideMerchantDiv, this.countDiv);
        this.filterDiv.append(this.touchBar);
    },

    touchToggle:null,
    touchBar:null,
    filtersOpen:false,
    touchBeside:false,

    showCard:function (card) {
        if (window.merchantTouch)
            this.cardInfoDialog.updateMaxBoundaries(window.innerWidth, window.innerHeight);
        this.cardInfoDialog.showCard(card);
    },

    layoutTouch:function (width, height) {
        // A tablet has the filters beside the cards, also while its keyboard takes the lower half
        var typing = this.touchBeside && $(document.activeElement).is("input") && $.contains(this.filterDiv[0], document.activeElement);
        var beside = width >= 700 && (height >= 600 || typing);
        this.touchBeside = beside;
        var filtersWidth = beside ? 340 : width, open = beside || this.filtersOpen;
        this.touchToggle.toggle(!beside);
        this.filterDiv.css({position:"absolute", left:0, top:0, width:width});
        this.touchBar.css({position:"absolute", left:0, top:44, width:width});
        var top = 44 + this.touchBar.outerHeight();
        this.cardFilter.layoutUi(0, 0, width, 0);
        this.cardFilter.fullFilterDiv.css({top:top, width:filtersWidth, height:height - top}).toggle(open);

        var left = beside ? filtersWidth + 6 : 0;
        this.cardsDiv.css({position:"absolute", left:left, top:top, width:width - left, height:height - top, overflowX:"hidden", overflowY:"auto"})
            .toggle(beside || !open);
        if (height < 600 && $(document.activeElement).is("input") && $.contains(this.filterDiv[0], document.activeElement))
            document.activeElement.scrollIntoView({block: "nearest"});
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
                this.showCard(this.dragCardData);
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
                        this.showCard(selectedCardElem.data("card"));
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
                if (tradeFoil == "true") {
                    var tradeFoilBut = $("<div class='tradeFoil'><span>Trade 4 for foil</span></div>").button();
                    tradeFoilBut.click(
                            function () {
                                that.displayMerchantAction(card, "Do you want to trade 4 of this card and " + formatPrice(TRADE_FOIL_COST_CREDITS) + " for a foil version of the card?",
                                        function () {
                                            that.comm.tradeInFoil(blueprintId, function () {
                                                that.cardFilter.getCollection();
                                            });
                                        });
                            });
                    cardDiv.append(tradeFoilBut);
                }
            }
        }
    },

    displayMerchantAction:function (card, text, yesFunc) {
        var that = this;
        this.questionDialog.html("");
        this.questionDialog.html("<div style='scroll: auto'></div>");
        var floatCardDiv = $("<div style='float: left;'></div>");
        floatCardDiv.append(Card.CreateFullCardDiv(card.imageUrl, null, card.foil, card.horizontal, card.isPack()));
        this.questionDialog.append(floatCardDiv);
        var questionDiv = $("<div id='cardEffects'>" + text + "</div>");
        questionDiv.append("<br/>");
        questionDiv.append($("<button>Yes</button>").button().click(
                function () {
                    that.questionDialog.dialog("close");
                    yesFunc();
                }));
        questionDiv.append($("<button>No</button>").button().click(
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
        this.hideMerchantDiv.css({position:"absolute", left:filterWidth - 100, top:56, width:100, height:18});
        this.countDiv.css({position:"absolute", left:filterWidth - 175, top:80, width:175, height:20});
    },

    processError:function (xhr, ajaxOptions, thrownError) {
        if (thrownError != "abort")
            alert("There was a problem during communication with server");
    }
});
