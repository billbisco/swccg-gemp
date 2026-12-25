var CardGroup = Class.extend({
    container:null,
    x:null,
    y:null,
    width:null,
    height:null,
    belongTestFunc:null,
    padding:3,
    maxCardHeight:210,
    maxCardWidth:150,
    descDiv:null,
    locationIndex:null,
    bottomPlayerId:null,

    init:function (container, belongTest, createDiv, locationIndex, bottomPlayerId) {
        this.container = container;
        this.belongTestFunc = belongTest;
        this.locationIndex = locationIndex;
        this.bottomPlayerId = bottomPlayerId;

        if (createDiv === undefined || createDiv) {
            this.descDiv = $("<div class='ui-widget-content'></div>");
            this.descDiv.css({"border-radius":"0px"});

            container.append(this.descDiv);
        }
    },

    getCardElems:function () {
        // Runs for every group at every layout, over every card: without jQuery's search it is several times faster
        var cardsToLayout = new Array();
        for (var c = 0; c < this.container.length; c++) {
            var elements = this.container[c].querySelectorAll(".card");
            for (var i = 0; i < elements.length; i++) {
                var cardElem = $(elements[i]);
                if (this.belongTestFunc($.data(elements[i], "card"), cardElem)) {
                    cardsToLayout.push(cardElem);
                }
            }
        }
        return cardsToLayout;
    },

    /** While the new table shows a game for more than two players, this table's cards are not placed, dialogs' cards are. */
    isNeverSeen:function () {
        return window.gameViews != null && window.gameViews.hidesTable() && this.container.attr("id") == "main";
    },

    cardBelongs:function (cardData) {
        return this.belongTestFunc(cardData);
    },

    setBounds:function (x, y, width, height) {
        this.x = x + 3;
        this.y = y + 3;
        this.width = width - 6;
        this.height = height - 6;
        if (this.descDiv != null) {
            this.descDiv.css({left:x + "px", top:y + "px", width:width, height:height, position:"absolute"});
            this.descDiv.css({display:""});
        }
        this.layoutCards();
    },

    hide:function () {
        if (this.descDiv != null)
            this.descDiv.css({display:"none"});
    },

    layoutCards:function () {
        alert("This should be overridden by the extending classes");
    },

    layoutCard:function (cardElem, x, y, width, height, index, cardData) {

        if (cardData != null) {
            var rotateToInvertValue = 0;
            if (cardData.inverted) {
                rotateToInvertValue = 180;
            }
            var rotateToSidewaysValue = 0;
            if (cardData.sideways) {
                rotateToSidewaysValue = 90;
            }

            var callRotate = false;

            // Check if card needs to be inverted from how it currently is
            if (cardData.zone != "ATTACHED" && cardData.zone != "STACKED" && cardData.zone != "STACKED_FACE_DOWN") {
                if (this.bottomPlayerId === undefined || this.bottomPlayerId == null || cardData.owner === undefined || cardData.owner == null) {
                    if (cardData.inverted!=cardData.upsideDown) {
                        callRotate = true;
                        rotateToInvertValue = (rotateToInvertValue + 180) % 360;
                        cardData.inverted = !cardData.inverted;
                    }
                } else if ((this.bottomPlayerId==cardData.owner) != (cardData.inverted==cardData.upsideDown)) {
                    callRotate = true;
                    rotateToInvertValue = (rotateToInvertValue + 180) % 360;
                    cardData.inverted = !cardData.inverted;
                }
            }

            // Check if card needs to be rotated sideways from how it currently is
            if (cardData.sideways!=cardData.onSide) {
                callRotate = true;
                rotateToSidewaysValue = (rotateToSidewaysValue + 90) % 180;
                cardData.sideways = !cardData.sideways;
            }

            // Call rotate if needed
            if (callRotate) {
                $(cardElem).rotate(rotateToInvertValue + rotateToSidewaysValue);
            }
        }

        layoutCardElem(cardElem, x, y, width, height, index, cardData);

        layoutTokens(cardElem);
    }
});


var NormalCardGroup = CardGroup.extend({

    init:function (container, belongTest, createDiv, locationIndex, bottomPlayerId) {
        this._super(container, belongTest, createDiv, locationIndex, bottomPlayerId);
    },

    layoutCards:function () {
        if (this.isNeverSeen()) {
            return;
        }
        var cardsToLayout = this.getCardElems();
        if (cardsToLayout.length == 0) {
            return;
        }
        if (cardsToLayout.some(function (elem) { return NormalCardGroup.isLarge(elem.data("card")); })) {
            this.layoutWithLargeCards(cardsToLayout);
            return;
        }

        var proportionsArray = this.getCardsWithAttachmentWidthProportion(cardsToLayout);

        var rows = 0;
        var result = false;
        do {
            rows++;
            result = this.layoutInRowsIfPossible(cardsToLayout, proportionsArray, rows);
        } while (!result);
    },

    /**
     * With a large card (~) in the group: rows of regular cards, and the large card at exactly twice their size over two
     * of the rows. The regular cards are as large as lets everything fit, so nothing lies on or outside anything else.
     */
    layoutWithLargeCards:function (cardsToLayout) {
        var that = this;
        var cards = cardsToLayout.map(function (elem) { return {elem: elem, data: elem.data("card")}; });
        var best = 0, places = null, bestRows = 0;
        for (var rows = 2; rows <= 2 * cards.length; rows++) {
            var most = Math.floor((this.height - this.padding * (rows - 1)) / rows);
            if (this.maxCardHeight != null)
                most = Math.min(most, this.maxCardHeight);
            if (most <= best)
                break;
            var low = best, high = most + 1;
            while (high - low > 1) {
                var size = (low + high) >> 1;
                var found = NormalCardGroup.placeInRows(cards.map(function (card) { return that.getSpace(card.data, size); }), rows, this.width, this.padding);
                if (found) { low = best = size; places = found; bestRows = rows; }
                else high = size;
            }
        }
        if (places == null) { // no room even for the smallest cards: one below the other, as small as it gets
            best = Math.max(1, best);
            bestRows = 2 * cards.length;
            places = cards.map(function (card, i) { return {row: 2 * i, x: 0}; });
        }
        var used = 0;
        places.forEach(function (place, i) { used = Math.max(used, place.row + that.getSpace(cards[i].data, best).rows); });
        var yBias = Math.max(0, Math.floor((this.height - used * best - (used - 1) * this.padding) / 2));
        cards.forEach(function (card, i) {
            var layoutVars = {x: places[i].x, index: 10}, y = yBias + places[i].row * (best + that.padding);
            that.layoutWithAttached(card.elem, card.data, y, best, layoutVars);
        });
    },

    /** Lays out the cards under this one, each showing a strip at the left, and then the card itself. */
    layoutWithAttached:function (cardElem, cardData, y, size, layoutVars) {
        for (var i = 0; i < cardData.attachedCards.length; i++) {
            var attachedData = cardData.attachedCards[i].data("card");
            this.layoutWithAttached(cardData.attachedCards[i], attachedData, y, size, layoutVars);
            layoutVars.x += Math.floor(NormalCardGroup.sizeOf(attachedData, size).width * 0.2);
            layoutVars.index++;
        }
        var own = NormalCardGroup.sizeOf(cardData, size);
        this.layoutCard(cardElem, this.x + layoutVars.x, this.y + y, own.width, own.height, layoutVars.index, cardData);
    },

    /** The width a card takes with the cards under it, and over how many rows. */
    getSpace:function (cardData, size) {
        var width = NormalCardGroup.sizeOf(cardData, size).width, under = 0, right = 0;
        (function walk(card) {
            card.attachedCards.forEach(function (elem) {
                var attached = elem.data("card");
                walk(attached);
                var attachedWidth = NormalCardGroup.sizeOf(attached, size).width;
                right = Math.max(right, under + attachedWidth);
                under += Math.floor(attachedWidth * 0.2);
            });
        })(cardData);
        return {width: Math.max(right, under + width), rows: NormalCardGroup.isLarge(cardData) ? 2 : 1};
    },

    getAttachedCardsWidth:function (maxDimension, cardData) {
        var result = 0;
        for (var i = 0; i < cardData.attachedCards.length; i++) {
            var attachedCardData = cardData.attachedCards[i].data("card");
            result += attachedCardData.getWidthForMaxDimension(maxDimension);
            result += this.getAttachedCardsWidth(maxDimension, attachedCardData);
        }
        return result;
    },

    getCardsWithAttachmentWidthProportion:function (cardsToLayout) {
        var proportionsArray = new Array();
        for (var cardIndex in cardsToLayout) {
            var cardData = cardsToLayout[cardIndex].data("card");
            var cardWithAttachmentWidth = cardData.getWidthForMaxDimension(1000);
            cardWithAttachmentWidth += this.getAttachedCardsWidth(1000, cardData) * 0.2;
            proportionsArray.push(cardWithAttachmentWidth / 1000);
        }
        return proportionsArray;
    },

    layoutInRowsIfPossible:function (cardsToLayout, proportionsArray, rowCount) {
        if (rowCount == 1) {
            var oneRowHeight = this.getHeightForLayoutInOneRow(proportionsArray);
            if (oneRowHeight * 2 + this.padding > this.height) {
                this.layoutInRow(cardsToLayout, oneRowHeight);
                return true;
            } else {
                return false;
            }
        } else {
            if (this.tryIfCanLayoutInRows(rowCount, proportionsArray)) {
                this.layoutInRows(rowCount, cardsToLayout);
                return true;
            } else {
                return false;
            }
        }
    },

    getHeightForLayoutInOneRow:function (proportionsArray) {
        var totalWidth = 0;
        for (var cardIndex in proportionsArray)
            totalWidth += proportionsArray[cardIndex] * this.height;

        var widthWithoutPadding = this.width - (this.padding * (proportionsArray.length - 1));
        if (totalWidth > widthWithoutPadding) {
            return Math.floor(this.height / (totalWidth / widthWithoutPadding));
        } else {
            return this.height;
        }
    },

    tryIfCanLayoutInRows:function (rowCount, proportionsArray) {
        var rowHeight = (this.height - (this.padding * (rowCount - 1))) / rowCount;
        if (this.maxCardHeight != null)
            rowHeight = Math.min(this.maxCardHeight, rowHeight);
        var totalWidth = 0;
        var row = 0;
        for (var cardIndex in proportionsArray) {
            var cardWidthWithAttachments = proportionsArray[cardIndex] * rowHeight;
            totalWidth += cardWidthWithAttachments;
            if (totalWidth > this.width) {
                row++;
                if (row >= rowCount)
                    return false;
                totalWidth = cardWidthWithAttachments;
            }
            totalWidth += this.padding;
        }
        return true;
    },

    layoutAttached:function (cardData, y, height, layoutVars) {
        for (var i = 0; i < cardData.attachedCards.length; i++) {
            var attachedCardData = cardData.attachedCards[i].data("card");
            var attachedCardWidth = attachedCardData.getWidthForMaxDimension(height);
            this.layoutAttached(attachedCardData, y, height, layoutVars);
            this.layoutCard(cardData.attachedCards[i], this.x + layoutVars.x, this.y + y, attachedCardWidth, attachedCardData.getHeightForWidth(attachedCardWidth), layoutVars.index, attachedCardData);
            layoutVars.x += Math.floor(attachedCardWidth * 0.2);
            layoutVars.index++;
        }
    },

    layoutInRow:function (cardsToLayout, height) {
        if (this.maxCardHeight != null)
            height = Math.min(this.maxCardHeight, height);
        var layoutVars = {};
        layoutVars.x = 0;
        var y = Math.floor((this.height - height) / 2);

        for (var cardIndex in cardsToLayout) {
            layoutVars.index = 10;
            var cardElem = cardsToLayout[cardIndex];
            var cardData = cardElem.data("card");
            var cardWidth = cardData.getWidthForMaxDimension(height);

            this.layoutAttached(cardData, y, height, layoutVars)

            this.layoutCard(cardElem, this.x + layoutVars.x, this.y + y, cardWidth, cardData.getHeightForWidth(cardWidth), layoutVars.index, cardData);
            layoutVars.x += Math.floor(cardWidth);
            layoutVars.x += this.padding;
        }
    },

    layoutInRows:function (rowCount, cardsToLayout) {
        var rowHeight = (this.height - ((rowCount - 1) * this.padding)) / rowCount;
        if (this.maxCardHeight != null)
            rowHeight = Math.min(this.maxCardHeight, rowHeight);
        var yBias = Math.floor((this.height - (rowHeight * rowCount) - (this.padding * (rowCount - 1))) / 2);
        var layoutVars = {};
        layoutVars.x = 0;
        var row = 0;
        var y = yBias;

        for (var cardIndex in cardsToLayout) {
            layoutVars.index = 10;
            var cardElem = cardsToLayout[cardIndex];
            var cardData = cardElem.data("card");
            var cardWidth = cardData.getWidthForMaxDimension(rowHeight);

            var attachmentWidths = this.getAttachedCardsWidth(rowHeight, cardData) * 0.2;
            var cardWidthWithAttachments = cardWidth + attachmentWidths;
            if (layoutVars.x + cardWidthWithAttachments > this.width) {
                row++;
                layoutVars.x = 0;
                y = yBias + row * (rowHeight + this.padding);
            }

            this.layoutAttached(cardData, y, rowHeight, layoutVars);
            this.layoutCard(cardElem, this.x + layoutVars.x, this.y + y, cardWidth, cardData.getHeightForWidth(cardWidth), layoutVars.index, cardData);
            layoutVars.x += Math.floor(cardWidth);
            if (layoutVars.x > this.width)
                return false;
            layoutVars.x += this.padding;
        }

        return true;
    }
});

/** A large card, or one with a large card under it. */
NormalCardGroup.isLarge = function (cardData) {
    return cardData.large === true || cardData.attachedCards.some(function (elem) { return NormalCardGroup.isLarge(elem.data("card")); });
};

/** A card where the longer side of a regular one is `size`: a large card is exactly twice the regular card. */
NormalCardGroup.sizeOf = function (cardData, size) {
    var width = cardData.getWidthForMaxDimension(size), scale = cardData.large === true ? 2 : 1;
    return {width: scale * width, height: scale * cardData.getHeightForWidth(width)};
};

/**
 * Puts spaces ({width, rows}) into `rowCount` rows, each in the first row, and there at the first x, where it lies on no
 * other. Returns [{row, x}], or null when something finds no place.
 */
NormalCardGroup.placeInRows = function (spaces, rowCount, width, padding) {
    var taken = []; // for each row [from, to], in order of from
    for (var r = 0; r < rowCount; r++)
        taken.push([]);
    var places = [];
    for (var i = 0; i < spaces.length; i++) {
        var space = spaces[i], place = null;
        for (var row = 0; row + space.rows <= rowCount && place == null; row++) {
            var there = [].concat.apply([], taken.slice(row, row + space.rows)).sort(function (a, b) { return a[0] - b[0]; });
            var x = 0;
            for (var t = 0; t < there.length && there[t][0] < x + space.width + padding; t++)
                x = Math.max(x, there[t][1] + padding);
            if (x + space.width <= width)
                place = {row: row, x: x};
        }
        if (place == null)
            return null;
        for (var own = place.row; own < place.row + space.rows; own++)
            taken[own].push([place.x, place.x + space.width]);
        places.push(place);
    }
    return places;
};

var CardPileGroup = NormalCardGroup.extend({

    init:function (container, belongTest, createDiv, locationIndex, bottomPlayerId) {
        this._super(container, belongTest, createDiv, locationIndex, bottomPlayerId);
    },

    setBounds:function (x, y, width, height) {
        this.x = x + 6;
        this.y = y + 3;
        this.width = width - 12;
        this.height = height - 10;
        if (this.descDiv != null) {
            this.descDiv.css({left:x + "px", top:y + "px", width:width, height:height, position:"absolute"});
            this.descDiv.css({display:""});
        }
        this.layoutCards();
    }
});

var TableCardGroup = CardGroup.extend({

    /**
     * Initializes variables
     */
     init:function (container, belongTest, createDiv, locationIndex, bottomPlayerId) {
        this._super(container, belongTest, createDiv, locationIndex, bottomPlayerId);
        this.heightPadding = 1;
        this.widthPadding = 5;
        this.columnWidthToAttachedHeightAboveRatio = 0.17;
    },

   /**
    * Performs laying out the cards in the group.
    */
    layoutCards:function () {
        if (this.isNeverSeen()) {
            return;
        }
        // Get the cards to layout
        var cardsToLayout = this.getCardElems();
        if (cardsToLayout.length == 0) {
            return;
        }

        var columnCount = 0;
        if (((this.width / this.height) / 1) > (this.maxCardWidth / this.maxCardHeight)) {
            columns = Math.floor(cardsToLayout.length / 3);
        }

        // Attempt to layout the cards in as few columns as possible, until enough columns to layout cards nicely
        var result = false;
        do {
            columnCount++;
            result = this.layoutInColumnsIfPossible(cardsToLayout, columnCount);
        } while (!result);
    },

   /**
    * Get the total height the attached cards extend above (and below) the specified card.
    * @param {Card} cardData the card
    * @param {Number} columnWidth the column width
    * @param {Number} totalHeightSoFar the combined height of the specified card and any attached cards looked at so far
    * @return {Number} the total height of the attached cards
    */
    getAttachedCardsHeight:function (cardData, columnWidth, totalHeightNotAboveSoFar) {
        var result = 0;
        var attachedCards = cardData.getCardsDrawnWithThis();
        for (var i = 0; i < attachedCards.length; i++) {
            var attachedCardData = attachedCards[i].data("card");
            var attachedCardHeight = attachedCardData.getHeightForColumnWidth(columnWidth);
            var attachedCardHeightAbove = Math.min(attachedCardHeight, (columnWidth * this.columnWidthToAttachedHeightAboveRatio));
            result += attachedCardHeightAbove;
            var attachedCardHeightBelow = Math.max(0, attachedCardHeight - attachedCardHeightAbove - totalHeightNotAboveSoFar);
            result += attachedCardHeightBelow;
            totalHeightNotAboveSoFar += attachedCardHeightBelow;
            result += this.getAttachedCardsHeight(attachedCardData, columnWidth, totalHeightNotAboveSoFar);
        }
        return result;
    },

   /**
    * Attempts to layout cards in the specified number of columns.
    * @param {Array} cardsToLayout the cards to layout
    * @param {Number} columnCount the number of columns in which to layout cards
    * @return {Boolean} true if layout was performed, otherwise false
    */
    layoutInColumnsIfPossible:function (cardsToLayout, columnCount) {
        // Determine column width if layout in multiple columns
        var columnWidth = this.getWidthForLayoutInColumns(cardsToLayout, columnCount);

        if (columnCount == 1) {
            // If only one card, or column width is wide enough, then just layout in one column
            if (cardsToLayout.length == 1 || (columnWidth * 2.5 > this.width)) {
                var xOffset = Math.max(this.widthPadding, Math.floor((this.width - columnWidth) / 2));
                this.layoutInColumn(cardsToLayout, columnWidth, xOffset);
                return true;
            } else {
                return false;
            }
        } else {
            // If same number of cards as columns, or cards can layout nicely, then layout cards
            if (cardsToLayout.length == columnCount || (columnWidth * columnCount * 2.5 > this.width)) {
                this.layoutInColumns(cardsToLayout, columnWidth, columnCount);
                return true;
            } else {
                return false;
            }
        }
    },

   /**
    * Determine the layout using the specified number of columns is valid.
    * @param {Array} cardsToLayout the cards to layout
    * @param {Number} columnCount the number of columns in which to layout cards
    * @return {Number} the column width, or 0 if not valid
    */
    getWidthForLayoutInColumns:function (cardsToLayout, columnCount) {
        var columnWidth = Math.min(this.maxCardWidth, (this.width - (this.widthPadding * columnCount)) / columnCount);
        var maxVerticalCardWidth = Math.min(this.maxCardWidth, columnWidth * Card.CardScale);
        var numColumnsRemainingToLayout = columnCount;
        var numCardsRemainingToLayout = cardsToLayout.length;
        var largestTotalCardHeight = 0;

        var numCardsInColumn = 0;
        var totalCardHeight = this.heightPadding;
        var overlappedHeight = 0;

        for (var cardIndex in cardsToLayout) {
            totalCardHeight -= overlappedHeight;
            var cardElem = cardsToLayout[cardIndex];
            var cardData = cardElem.data("card");
            var cardHeight = cardData.getHeightForColumnWidth(maxVerticalCardWidth);
            var cardWidth = cardData.getWidthForHeight(cardHeight);
            var attachmentHeights = this.getAttachedCardsHeight(cardData, maxVerticalCardWidth, cardHeight);
            var cardHeightWithAttachments = cardHeight + attachmentHeights;
            totalCardHeight += cardHeightWithAttachments;
            overlappedHeight = (cardHeight / 2);
            numCardsInColumn++;

            var cardsToPutInColumn = Math.ceil(numCardsRemainingToLayout / numColumnsRemainingToLayout);

            if (numCardsInColumn >= cardsToPutInColumn) {
                largestTotalCardHeight = Math.max(largestTotalCardHeight, totalCardHeight);
                numColumnsRemainingToLayout--;
                numCardsRemainingToLayout -= numCardsInColumn;
                numCardsInColumn = 0;
                totalCardHeight = this.heightPadding;
                overlappedHeight = 0;
            }
        }

        if (largestTotalCardHeight > this.height) {
            return Math.min(Math.floor(columnWidth / (largestTotalCardHeight / this.height)), this.maxCardWidth);
        } else {
            return Math.min(columnWidth, this.maxCardWidth);
        }
    },

   /**
    * Layout the cards in a single column.
    * @param {Array} cardsToLayout the cards to layout
    * @param {Number} the column width
    * @param {Number} the x-offset for the column
    */
    layoutInColumn:function (cardsToLayout, columnWidth, xOffset) {
        var maxVerticalCardWidth = Math.min(this.maxCardWidth, columnWidth * Card.CardScale);
        var totalCardHeight = this.heightPadding;
        var overlappedHeight = 0;

        // Determine the total height of the all the cards
        for (var cardIndex in cardsToLayout) {
            totalCardHeight -= overlappedHeight;
            var cardElem = cardsToLayout[cardIndex];
            var cardData = cardElem.data("card");
            var cardHeight = cardData.getHeightForColumnWidth(maxVerticalCardWidth);
            var cardWidth = cardData.getWidthForHeight(cardHeight);
            var attachmentHeights = this.getAttachedCardsHeight(cardData, maxVerticalCardWidth, cardHeight);
            var cardHeightWithAttachments = cardHeight + attachmentHeights;
            totalCardHeight += cardHeightWithAttachments;
            overlappedHeight = (cardHeight / 2);
        }

        // Initialize layout variables
        var layoutVars = {};
        layoutVars.index = 10;
        layoutVars.x = xOffset;
        layoutVars.y = Math.floor((this.height - (totalCardHeight)) / 2);

        // Layout the cards
        for (var cardIndex in cardsToLayout) {
            var cardElem = cardsToLayout[cardIndex];
            var cardData = cardElem.data("card");
            var cardHeight = cardData.getHeightForColumnWidth(maxVerticalCardWidth);
            var cardWidth = cardData.getWidthForHeight(cardHeight);
            var attachmentHeights = this.getAttachedCardsHeight(cardData, maxVerticalCardWidth, cardHeight);
            var cardHeightWithAttachments = cardHeight + attachmentHeights;

            // Layout the card (and attached cards)
            this.layoutAttached(cardData, maxVerticalCardWidth, layoutVars)
            this.layoutCard(cardElem, this.x + layoutVars.x, this.y + layoutVars.y, cardWidth, cardHeight, layoutVars.index, cardData);
            layoutVars.index++;

            // Update layout variables
            layoutVars.index++;
            layoutVars.x += (maxVerticalCardWidth / 10);
            layoutVars.y += (Math.floor(cardHeight) / 2);
        }
    },

   /**
    * Layout the attached cards.
    * @param {Card} cardData the card
    * @param {Number} the column width
    * @param {Object} the layout variables
    */
    layoutAttached:function (cardData, columnWidth, layoutVars) {
        var attachedCards = cardData.getCardsDrawnWithThis();
        for (var i = 0; i < attachedCards.length; i++) {
            var attachedCardData = attachedCards[i].data("card");
            var attachedCardHeight = attachedCardData.getHeightForColumnWidth(columnWidth);
            var attachedCardWidth = attachedCardData.getWidthForHeight(attachedCardHeight);

            // Layout cards attached to this card
            this.layoutAttached(attachedCardData, columnWidth, layoutVars);

            // Layout the card
            this.layoutCard(attachedCards[i], this.x + layoutVars.x, this.y + layoutVars.y, attachedCardWidth, attachedCardHeight, layoutVars.index, attachedCardData);

            // Update layout variables
            layoutVars.index++;
            layoutVars.y += Math.floor(columnWidth * this.columnWidthToAttachedHeightAboveRatio);
        }
    },

   /**
    * Layout the cards in a specified number of columns.
    * @param {Array} cardsToLayout the cards to layout
    * @param {Number} the column width
    * @param {Number} columnCount the number of columns in which to layout cards
    */
    layoutInColumns:function (cardsToLayout, columnWidth, columnCount) {
        var numCardsRemainingToLayout = cardsToLayout.length;
        var numColumnsRemainingToLayout = columnCount;

        var numCardsInColumn = 0;
        var cardsToLayoutInColumn = new Array();
        var maxCardsPerColumn = Math.ceil(numCardsRemainingToLayout / numColumnsRemainingToLayout);
        var xOffset = Math.max(this.widthPadding, Math.floor((this.width - (columnWidth * columnCount) - (this.widthPadding * columnCount)) / 2));

        for (var cardIndex in cardsToLayout) {
            var cardElem = cardsToLayout[cardIndex];
            cardsToLayoutInColumn.push(cardElem);
            numCardsInColumn++;
            var cardsToPutInColumn = Math.ceil(numCardsRemainingToLayout / numColumnsRemainingToLayout);

            if (numCardsInColumn >= cardsToPutInColumn) {
                // Layout the cards in a column
                this.layoutInColumn(cardsToLayoutInColumn, columnWidth, xOffset);
                xOffset += (columnWidth + this.widthPadding)
                numColumnsRemainingToLayout--;
                numCardsRemainingToLayout -= numCardsInColumn;
                numCardsInColumn = 0;
                cardsToLayoutInColumn = new Array();
            }
        }

        if (cardsToLayoutInColumn.length > 0) {
            xOffset += (columnWidth + this.widthPadding)
            this.layoutInColumn(cardsToLayoutInColumn, columnWidth, xOffset);
        }
    }
});

function layoutCardElem(cardElem, x, y, width, height, index) {
    var cardData = cardElem.data("card");
    x = Math.floor(x);
    y = Math.floor(y);
    width = Math.floor(width);
    height = Math.floor(height);

    if (cardData != null && cardData.frozen)
        $(".frozenOverlay", cardElem).css({position:"absolute", left:0 + "px", top:0 + "px", width:width, height:height});
    else
        $(".frozenOverlay", cardElem).css({position:"absolute", left:0 + "px", top:0 + "px", width:0, height:0});

    if (cardData != null && cardData.suspended)
        $(".suspendedOverlay", cardElem).css({position:"absolute", left:0 + "px", top:0 + "px", width:width, height:height});
    else
        $(".suspendedOverlay", cardElem).css({position:"absolute", left:0 + "px", top:0 + "px", width:0, height:0});

    if (cardData != null && cardData.collapsed)
        $(".collapsedOverlay", cardElem).css({position:"absolute", left:0 + "px", top:0 + "px", width:width, height:height});
    else
        $(".collapsedOverlay", cardElem).css({position:"absolute", left:0 + "px", top:0 + "px", width:0, height:0});

    if (cardData != null && cardData.testingText != null)
        $(".testingTextOverlay", cardElem).css({position:"absolute", left:(width * 0.1) + "px", top:(height * 0.3) + "px", width:(width * 0.8), height:(height * 0.4)});
    else
        $(".testingTextOverlay", cardElem).css({position:"absolute", left:0 + "px", top:0 + "px", width:0, height:0});

    if (cardElem.css("left") == (x + "px") && cardElem.css("top") == (y + "px")
        && cardElem.css("width") == (width + "px") && cardElem.css("height") == (height + "px")
        && cardElem.css("zIndex") == index)
        return;

    cardElem.css({position:"absolute", left:x + "px", top:y + "px", width:width, height:height, zIndex:index });

    $(".incompleteOverlay", cardElem).css({position:"absolute", left:0 + "px", top:0 + "px", width:width, height:height});
    $(".foilOverlay", cardElem).css({position:"absolute", left:0 + "px", top:0 + "px", width:width, height:height});

    var maxDimension = Math.max(width, height);
    var borderWidth = Math.floor(maxDimension / 30);

    var borderOverlay = $(".borderOverlay", cardElem);
    if (borderOverlay.hasClass("noBorder"))
        borderWidth = 0;
    borderOverlay.css({position:"absolute", left:0 + "px", top:0 + "px", width:width - 2 * borderWidth, height:height - 2 * borderWidth, "border-width":borderWidth + "px"});

    var sizeListeners = cardElem.data("sizeListeners");
    if (sizeListeners != null)
        for (var i = 0; i < sizeListeners.length; i++)
            sizeListeners[i].sizeChanged(cardElem, width, height);

    // Handle rotation for horizontal cards on top of lost pile
    var img = $(cardElem).find("img")[0];
    if ((cardData.zone === "LOST_PILE" || cardData.zone === "TOP_OF_LOST_PILE") && cardData.blueprintHorizontal) {
        img.style.transform = "rotate(90deg) translateX(7px) translateY(6px)";
        img.style.height = "" + width + "px";
        img.style.width = "" + height + "px";
        img.style.marginBottom = "15px";
    } else {
        img.style.transform = "rotate(0deg) translate(0px, 0px)";
        img.style.width = "100%";
        img.style.height = "100%";
        img.style.marginBottom = "0px";
    }
}

function layoutTokens(cardElem) {
    var tokenOverlay = $(".tokenOverlay", cardElem);

    if (tokenOverlay.length > 0) {
        var width = cardElem.width();
        var height = cardElem.height();
        var maxDimension = Math.max(width, height);

        var tokenSize = Math.floor(maxDimension / 13) * 2;

        // Remove all existing tokens
        $(".token", tokenOverlay).remove();

        var tokens = cardElem.data("card").tokens;
        if (tokens != null) {
            var tokenInColumnMax = 10;
            var tokenColumns = 0;

            for (var token in tokens)
                if (tokens.hasOwnProperty(token) && tokens[token] > 0) {
                    tokenColumns += (1 + Math.floor((tokens[token] - 1) / tokenInColumnMax));
                }

            var tokenIndex = 1;
            for (var token in tokens)
                if (tokens.hasOwnProperty(token)) {
                    if (token == "count") {
                        var countValue = parseInt(tokens[token], 10);
                        var cardData = cardElem.data("card");
                        var deliveryBadge = cardData != null && cardData.deliveryCountBadge;
                        if (deliveryBadge && (isNaN(countValue) || countValue <= 1))
                            continue;
                        var label = isNaN(countValue) ? String(tokens[token]) : String(countValue);
                        var boxWidth = Math.max(20, 8 * label.length + 6);
                        var left;
                        var top;
                        if (deliveryBadge) {
                            left = Math.max(0, width - boxWidth - 2);
                            top = Math.max(0, height - 20);
                        } else {
                            left = (width - boxWidth) / 2;
                            top = (height - 18) / 2;
                        }
                        var tokenElem = $("<div class='cardCount token'>" + label + "</div>");
                        if (deliveryBadge)
                            tokenElem.addClass("deliveryCorner");
                        tokenElem.css({position:"absolute", left:left + "px", top:top + "px", width:boxWidth + "px"});
                        tokenOverlay.append(tokenElem);
                    }
                }
        }
    }
}

