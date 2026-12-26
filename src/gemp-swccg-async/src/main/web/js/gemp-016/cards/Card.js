class Card {
    blueprintId = null;
    bareBlueprint = null;
    foil = null;
    // An oversized card (~), drawn at twice the size of a regular one
    large = false;
    alternateImage = null;
    blueprintHorizontal = null
    horizontal = null;
    imageUrl = null;
    backSideImageUrl = null;
    testingText = null;
    backSideTestingText = null;

    zone = null;
    cardId = null;
    owner = null;
    attachedCards = null;
    locationIndex = null;
    inverted = false;
    upsideDown = false;
    sideways = false;
    onSide = false;
    inBattle = false;
    // Besieged: this character fights from aboard a captured starship, so it is drawn in the battle and not with the ship
    battlesFromAboard = false;
    attackingInAttack = false;
    defendingInAttack = false;
    inDuelOrLightsaberCombat = false;
    incomplete = null;
    frozen = null;
    suspended = null;
    collapsed = null;
    
    static CardCache = {};
    // Whether this page has shown a large card: until then nobody has to look for one
    static anyLarge = false;
    static CardScale = 350 / 490;
    
    // Markers after an id: ^ alternate image, * foil, ~ large. This is their canonical order (BlueprintModifiers.java).
    static StripBlueprintId(blueprintId) {
        return blueprintId.replace(/[\^*~]/g, "");
    }

    /**
     * Card ids the Players Committee retired. GEMP has these cards under a new id, so a deck file from that time still
     * finds them. The same table as occupancy-virtual-modern.json ("blanked") on the server; a test compares the two.
     */
    static FormerBlueprintIds = {
        "200_25": "702_200025",
        "200_27": "702_200027",
        "200_30": "702_200030",
        "200_31": "702_200031",
        "200_37": "702_200037",
        "200_68": "702_200068",
        "200_93": "702_200093",
        "200_94": "702_200094",
        "200_96": "702_200096",
        "200_97": "702_200097",
        "200_98": "702_200098",
        "200_102": "702_200102",
        "203_16": "702_203016",
        "203_30": "702_203030",
        "208_12": "702_208012",
        "210_37": "702_210037",
        "210_42": "702_210042",
        "213_45": "702_213045",
        "213_48": "702_213048",
        "213_52": "702_213052",
        "217_43": "702_217043",
        "218_14": "702_218014",
        "225_4": "702_225004"
    };

    /** "200_93*" -> "702_200093*"; any other id stays as it is. */
    static CurrentBlueprintId(blueprintId) {
        var id = Card.StripBlueprintId(blueprintId);
        var now = Card.FormerBlueprintIds[id];
        return now ? now + blueprintId.substring(id.length) : blueprintId;
    }

    /** "7_297~*" -> "7_297*~". A name that is not a card id stays as it is. */
    static NormalizeBlueprintId(blueprintId) {
        if (!/^\d+_[^/]*[\^*~]/.test(blueprintId))
            return blueprintId;
        return Card.StripBlueprintId(blueprintId) + ["^", "*", "~"].filter(function (marker) {
            return blueprintId.includes(marker);
        }).join("");
    }

    static GetLarge(bpid) {
        return /^\d+_/.test(bpid) && bpid.includes("~");
    }
    
    static GetFoil(bpid) {
       //At the very smallest, a card id can be 3 characters, i.e. 1_1
        //Thus we start searching at the 2nd character
        return bpid.includes("*", 2); 
    }

    static FoilStaticImage = Card.resUrl("https://res.starwarsccg.org/cards/holo.jpg");
    static FoilAnimatedImage = "images/foil.gif";

    // static | animated | none. Default matches today's SWCCG holo overlay.
    static getFoilPresentation() {
        var foil = loadFromCookie("foilPresentation", "static");
        if (foil !== "static" && foil !== "animated" && foil !== "none") {
            foil = (foil === "true") ? "animated" : "static";
            saveToCookie("foilPresentation", foil);
        }
        return foil;
    }

    static getFoilOverlaySrc() {
        var still = typeof SimpleGraphics !== "undefined" && SimpleGraphics.on;
        return Card.getFoilPresentation() === "animated" && !still ? Card.FoilAnimatedImage : Card.FoilStaticImage;
    }

    static applyFoilPresentation() {
        var pres = Card.getFoilPresentation();
        saveToCookie("foilPresentation", pres);
        $("body").removeClass("foil-static foil-animated foil-none").addClass("foil-" + pres);
        $(".foilOverlay img").attr("src", Card.getFoilOverlaySrc());
    }
    
    static GetAlternateImage(bpid) {
        return bpid.includes("^", 2);
    }

    constructor (blueprintId, testingText, backSideTestingText, horizontal, zone, cardId, owner, locationIndex, upsideDown, onSide, frozen, suspended, collapsed) {
        this.blueprintId = blueprintId = Card.NormalizeBlueprintId(blueprintId);
        this.bareBlueprint = Card.StripBlueprintId(this.blueprintId);
        
        this.foil = Card.GetFoil(blueprintId);
        this.large = Card.GetLarge(blueprintId);
        Card.anyLarge = Card.anyLarge || this.large;
        this.alternateImage = Card.GetAlternateImage(blueprintId);
        
        if (this.alternateImage) {
            if (fixedImages[this.bareBlueprint + "ai"] != null)
                this.bareBlueprint = this.bareBlueprint + "ai";
        }


        this.testingText = null;
        if (testingText !== undefined) {
            this.testingText = testingText;
        }
        this.backSideTestingText = null;
        if (backSideTestingText !== undefined) {
            this.backSideTestingText = backSideTestingText;
        }

        this.zone = zone;
        this.cardId = cardId;
        this.owner = owner;
        if (locationIndex !== undefined) {
            this.locationIndex = parseInt(locationIndex);
        }
        this.inverted = false;
        if (upsideDown !== undefined) {
            this.upsideDown = upsideDown;
        }
        this.sideways = false;
        if (onSide !== undefined) {
            this.onSide = onSide;
        }
        this.frozen = false;
        if (frozen !== undefined) {
            this.frozen = frozen;
        }
        this.suspended = false;
        if (suspended !== undefined) {
            this.suspended = suspended;
        }
        this.collapsed = false;
        if (collapsed !== undefined) {
            this.collapsed = collapsed;
        }
        this.attachedCards = new Array();
        if (this.bareBlueprint == "rules") {
            this.imageUrl = Card.resUrl("https://res.starwarsccg.org/cards/rules.png");
            return;
        }

        this.blueprintHorizontal = horizontal === true || horizontal === 'true' || this.isHorizontalVirtualAiImage()
        this.horizontal = this.blueprintHorizontal && !Card.isZoneNeverHorizontal(zone);
        
        if (this.bareBlueprint != "-1_1" && this.bareBlueprint != "-1_2" && Card.CardCache[this.bareBlueprint] != null) {
            var cardFromCache = Card.CardCache[this.bareBlueprint];
            this.imageUrl = cardFromCache.imageUrl;
            this.backSideImageUrl = cardFromCache.backSideImageUrl;
            this.incomplete = cardFromCache.incomplete;
        } else {
            this.imageUrl = Card.getImageUrl(this.bareBlueprint);
            this.backSideImageUrl = Card.getBackSideUrl(this.bareBlueprint);
            this.incomplete = Card.isIncomplete(this.bareBlueprint);

            if (this.bareBlueprint != "-1_1" && this.bareBlueprint != "-1_2") {
                Card.CardCache[this.bareBlueprint] = {
                    imageUrl:this.imageUrl,
                    backSideImageUrl:this.backSideImageUrl,
                    incomplete:this.incomplete
                };
            }
        }
    }

    /**
     * The id of this card's article on the wiki. The wiki has one permanent address per GEMP card id, Card:<id>, that
     * forwards to the article of exactly this version. Never build the link from the title: article names carry the
     * set, side and errata version ("Artoo (Jabba's Palace)"), and articles get renamed.
     * Foils share the plain card's article, a back side its front's; an alternate image has its own id, <id>ai.
     * It is the id of the side now on the screen (bareBlueprint). blueprintId stays what it was when the card was
     * created, so it can still name a card that has been turned face down since.
     */
    getWikiCardId() {
        var id = String(this.bareBlueprint).replace(/_BACK$/, "");
        if (this.alternateImage && fixedImages[id + "ai"] != null)
            id += "ai";
        return id;
    }

    getWikiLink() {
        return "https://swccg.com/wiki/index.php?title=Card:" + encodeURIComponent(this.getWikiCardId());
    }

    /** Not for a card back (a card this player may not see), the rules card, a pack, or a playtest card (few have an article). */
    hasWikiInfo() {
        var id = this.getWikiCardId();
        return /^\d+_\d+\w*$/.test(id) && !Card.isIncomplete(id);
    }

    // Stays at the bottom of the popup while longer content scrolls under it; the shadow covers the popup's own padding
    static WikiFooterCss = { position: "sticky", bottom: 0, "z-index": 10, clear: "both", background: "#000", "box-shadow": "0 10px 0 #000" };

    /** For a finger the link takes more room than its words, and the popup stays as it is. */
    static WikiLinkCss() {
        const finger = typeof window !== "undefined" && window.matchMedia && window.matchMedia("(pointer: coarse)").matches;
        return finger ? { display: "inline-block", padding: "13px 12px", margin: "-13px -12px", "outline-offset": -8 } : {};
    }

    /** The "Go to Wiki Page" line for a popup that shows this card large, or null when the card has no link. */
    createWikiFooter() {
        if (!this.hasWikiInfo())
            return null;
        // Set the address as an attribute. Pasted into HTML, an apostrophe in it would cut the link short.
        return $("<div>").addClass("card-wiki-link").css(Card.WikiFooterCss).css({ padding: 5, "text-align": "center" }).append(
            $("<a>").attr({ href: this.getWikiLink(), target: "_blank", rel: "noopener" }).css(Card.WikiLinkCss()).text("Go to Wiki Page"));
    }

    flipOverCard() {
        this.bareBlueprint = Card.getBackSideBlueprintId(this.bareBlueprint);
        var tempText = this.testingText;
        this.testingText = this.backSideTestingText;
        this.backSideTestingText = tempText;

        if (this.bareBlueprint != "-1_1" && this.bareBlueprint != "-1_2" && Card.CardCache[this.bareBlueprint] != null) {
            var cardFromCache = Card.CardCache[this.bareBlueprint];
            this.imageUrl = cardFromCache.imageUrl;
            this.backSideImageUrl = cardFromCache.backSideImageUrl;
            this.incomplete = cardFromCache.incomplete;
        } else {
            this.imageUrl = Card.getImageUrl(this.bareBlueprint);
            this.backSideImageUrl = Card.getBackSideUrl(this.bareBlueprint);
            this.incomplete = Card.isIncomplete(this.bareBlueprint);

            if (this.bareBlueprint != "-1_1" && this.bareBlueprint != "-1_2") {
                Card.CardCache[this.bareBlueprint] = {
                    imageUrl:this.imageUrl,
                    backSideImageUrl:this.backSideImageUrl,
                    incomplete:this.incomplete
                };
            }
        }
        Card.setFaceSrc($(".card:cardId(" + this.cardId + ") > img"), this.getTableImageUrl());
    }

    turnCardOver(tempBlueprintId) {
        this.bareBlueprint = Card.StripBlueprintId(tempBlueprintId);
        var tempText = this.testingText;
        this.testingText = this.backSideTestingText;
        this.backSideTestingText = tempText;

        if (this.bareBlueprint != "-1_1" && this.bareBlueprint != "-1_2" && Card.CardCache[this.bareBlueprint] != null) {
            var cardFromCache = Card.CardCache[this.bareBlueprint];
            this.imageUrl = cardFromCache.imageUrl;
            this.backSideImageUrl = cardFromCache.backSideImageUrl;
            this.incomplete = cardFromCache.incomplete;
        } else {
            this.imageUrl = Card.getImageUrl(this.bareBlueprint);
            this.backSideImageUrl = Card.getBackSideUrl(this.bareBlueprint);
            this.incomplete = Card.isIncomplete(this.bareBlueprint);

            if (this.bareBlueprint != "-1_1" && this.bareBlueprint != "-1_2") {
                Card.CardCache[this.bareBlueprint] = {
                    imageUrl:this.imageUrl,
                    backSideImageUrl:this.backSideImageUrl,
                    incomplete:this.incomplete
                };
            }
        }
        Card.setFaceSrc($(".card:cardId(" + this.cardId + ") > img"), this.getTableImageUrl());
    }

    isFoil() {
        return this.foil;
    }

    /** A booster pack's picture, or null. The game table has no packs, so it does not load PackImages.js. */
    static packPicture(blueprintId) {
        return typeof packBlueprints === "undefined" ? null : packBlueprints[blueprintId];
    }

    isPack() {
        return Card.packPicture(this.blueprintId) != null;
    }

    /**
     * True when this client knows the real front of a face-down stacked card (server sent front blueprintId).
     * Used for hover preview and Examine; table still shows the back via getTableImageUrl().
     */
    canExamineFaceDown() {
        return this.zone == "STACKED_FACE_DOWN"
            && this.bareBlueprint != "-1_1"
            && this.bareBlueprint != "-1_2";
    }

    /**
     * Orientation for hover/right-click preview. Hidden face-down cards (generic back)
     * always preview as a regular vertical card back so a site vs Effect is not leaked.
     */
    previewAsHorizontal() {
        if (this.bareBlueprint == "-1_1" || this.bareBlueprint == "-1_2") {
            return false;
        }
        if (this.zone == "STACKED_FACE_DOWN" && !this.canExamineFaceDown()) {
            return false;
        }
        return this.blueprintHorizontal;
    }

    /**
     * Image for the table token. Face-down stacks keep showing the card back even when the owner
     * received the real front blueprintId for hover/Examine.
     */
    getTableImageUrl() {
        if (this.canExamineFaceDown() && this.backSideImageUrl) {
            return this.backSideImageUrl;
        }
        return this.imageUrl;
    }


    isHorizontalVirtualAiImage() {
        return this.bareBlueprint == "204_47ai"
                || this.bareBlueprint == "200_41ai"
                || this.bareBlueprint == "206_6ai";
    }

    static isZoneNeverHorizontal(zone) {
        if (zone == "RESERVE_DECK" || zone == "FORCE_PILE"
                || zone == "USED_PILE" || zone == "LOST_PILE"
                || zone == "TOP_OF_RESERVE_DECK" || zone == "TOP_OF_FORCE_PILE"
                || zone == "TOP_OF_USED_PILE" || zone == "TOP_OF_LOST_PILE"
                || zone == "STACKED" || zone == "STACKED_FACE_DOWN"
                || zone == "DESTINY_ANIMATION") {
            return true;
        }

        return false;
    }

    static isIncomplete(blueprintId) {
        var separator = blueprintId.indexOf("_");
        var setNo = parseInt(blueprintId.substr(0, separator));
        var cardNo = parseInt(blueprintId.substr(separator + 1));
        
        if (setNo >= 400 && setNo < 600) {
            return true;
        }

        return false;
    }

    static resOrigin() {
        if (typeof window !== "undefined" && window.SWCCG_RES_ORIGIN)
            return window.SWCCG_RES_ORIGIN;
        return "https://swccg.com";
    }

    static resUrl(url) {
        if (url == null)
            return url;
        var resourceUrl = String(url);
        var resourceOrigin = Card.resOrigin();
        // Rewrite official CDN hosts (including /cards/legacy/) to our origin.
        return resourceUrl.replace("https://res.starwarsccg.org", resourceOrigin);
    }

    // ~200px JPEG beside the scan. Zoom keeps the full imageUrl. A URL that is already
    // a thumb is returned unchanged so it is not wrapped a second time.
    static thumbnailUrl(url) {
        if (url == null)
            return url;
        var resourceUrl = Card.resUrl(String(url));
        if (resourceUrl.indexOf("/thumb/") !== -1)
            return resourceUrl;
        return resourceUrl.replace(
            /^(https?:\/\/[^/]+)\/(cards|packs|gemp)\/(?:(.+)\/)?([^/]+)\.(?:gif|png|jpe?g)(?:\?.*)?$/i,
            function (_all, origin, root, dir, name) {
                var folder = dir ? (root + "/" + dir) : root;
                return origin + "/" + folder + "/thumb/" + name + ".jpg";
            }
        );
    }

    static setFaceSrc(imgs, fullUrl) {
        if (imgs == null || fullUrl == null)
            return;
        var nodes = [];
        if (typeof imgs.each === "function")
            imgs.each(function () { nodes.push(this); });
        else
            nodes.push(imgs);
        var full = Card.resUrl(String(fullUrl));
        var thumb = Card.thumbnailUrl(fullUrl);
        for (var i = 0; i < nodes.length; i++) {
            var node = nodes[i];
            if (thumb !== full) {
                node.setAttribute("data-full", full);
                node.onerror = function () {
                    this.onerror = null;
                    var fallback = this.getAttribute("data-full");
                    if (fallback)
                        this.src = fallback;
                };
            } else {
                node.removeAttribute("data-full");
                node.onerror = null;
            }
            if (Card.fitsPictures)
                node.loading = "lazy";
            node.src = thumb;
            if (node.shortSide)
                Card.fitPicture(node, node.shortSide);
        }
    }

    // The game page sets this: pictures there get the size of their place (fitPicture) and load when they are on the screen
    static fitsPictures = false;
    // Scans that this page has already loaded: address -> [who waits for it], true when it is there, false when there is none
    static scans = {};

    /** Whether the small picture (200 pixels) looks blurred at this size in CSS pixels. Never on a connection that is slow or paid by the byte. */
    static isTooSmall(shortSide) {
        var net = typeof navigator !== "undefined" && navigator.connection || {};
        return shortSide * Math.min(2, window.devicePixelRatio || 1) > 260 && !net.saveData && !/2g|3g/.test(net.effectiveType || "");
    }

    /** Loads the whole scan, and calls done when it can be shown at once. */
    static loadScan(url, done) {
        if (Card.scans[url] === true)
            return done();
        if (Card.scans[url] === false) // there is none: the small picture stays
            return;
        if (Card.scans[url])
            return void Card.scans[url].push(done);
        Card.scans[url] = [done];
        var picture = new Image();
        picture.onload = function () {
            var waiting = Card.scans[url];
            Card.scans[url] = true;
            waiting.forEach(function (one) { one(); });
        };
        picture.onerror = function () { Card.scans[url] = false; };
        picture.src = url;
    }

    /** A card's picture gets a place this large: when the small one is not enough, the scan takes over once it is loaded. */
    static fitPicture(img, shortSide) {
        img.shortSide = shortSide;
        var scan = img.getAttribute("data-full");
        if (!scan || img.getAttribute("src") === scan || !Card.isTooSmall(shortSide))
            return;
        Card.loadScan(scan, function () {
            if (img.getAttribute("data-full") === scan)
                img.src = scan;
        });
    }

    getCardsDrawnWithThis() {
        return this.attachedCards.filter(function (attached) {
            return !attached.data("card").battlesFromAboard;
        });
    }

    static getImageUrl(blueprintId) {
        if (fixedImages[blueprintId] != null)
            return Card.resUrl(fixedImages[blueprintId]);

        var pack = Card.packPicture(blueprintId);
        if (pack != null)
            return Card.resUrl(pack);

        return null;
    }

    static getBackSideBlueprintId(blueprintId) {
        if (blueprintId.endsWith("_BACK")) {
            return blueprintId.substring(0, blueprintId.length - 5);
        }
        var backSideUrl = Card.getImageUrl(blueprintId.concat("_BACK"));
        if (backSideUrl != null) {
            return blueprintId.concat("_BACK");
        }
        var genericBackUrl = Card.getImageUrl(blueprintId);
        if (genericBackUrl != null) {
            if (Card.getImageUrl(blueprintId).includes("-Dark/"))
                    return "-1_2";
                else
                    return "-1_1";
        }
    }

    static getBackSideUrl(blueprintId) {
        return Card.getImageUrl(Card.getBackSideBlueprintId(blueprintId));
    }

    getHeightForWidth(width) {
        if (this.horizontal)
            return Math.floor(width * Card.CardScale);
        else
            return Math.floor(width / Card.CardScale);
    }

    getHeightForColumnWidth(columnWidth) {
        if (this.horizontal)
            return columnWidth;
        else
            return Math.floor(columnWidth / Card.CardScale);
    }

    getWidthForHeight(height) {
        if (this.horizontal)
            return Math.floor(height / Card.CardScale);
        else
            return Math.floor(height * Card.CardScale);
    }

    getWidthForMaxDimension(maxDimension) {
        if (this.horizontal)
            return maxDimension;
        else
            return Math.floor(maxDimension * Card.CardScale);
    }

    getHeightForMaxDimension(maxDimension) {
        if (this.horizontal)
            return Math.floor(maxDimension * Card.CardScale);
        else
            return maxDimension;
    }
    
    static CreateCardDiv(image, testingText, text, foil, tokens, noBorder, incomplete) {
        var cardDiv = $("<div class='card'></div>");
        var face = $("<img alt='' width='100%' height='100%'>");
        Card.setFaceSrc(face, image);
        cardDiv.append(face);
        if (text != null)
            cardDiv.append(text);

        if (incomplete) {
            var incompleteDiv = $("<div class='incompleteOverlay'><img alt='' src='" + Card.resUrl("https://res.starwarsccg.org/gemp/incompleteCard.png") + "' width='100%' height='100%'></div>");
            cardDiv.append(incompleteDiv);
        }

        if (foil) {
            var foilDiv = $("<div class='foilOverlay'><img alt='' src='" + Card.getFoilOverlaySrc() + "' width='100%' height='100%'></div>");
            cardDiv.append(foilDiv);
        }

        // These three load their picture when it is first shown (layoutCardElem)
        var frozenDiv = $("<div class='frozenOverlay'><img alt='' data-src='" + Card.resUrl("https://res.starwarsccg.org/cards/carbonite.gif") + "' width='100%' height='100%'></div>");
        cardDiv.append(frozenDiv);

        var suspendedDiv = $("<div class='suspendedOverlay'><img alt='' data-src='" + Card.resUrl("https://res.starwarsccg.org/gemp/gray.jpg") + "' width='100%' height='100%'></div>");
        cardDiv.append(suspendedDiv);

        var collapsedDiv = $("<div class='collapsedOverlay'><img alt='' data-src='" + Card.resUrl("https://res.starwarsccg.org/gemp/collapsed.jpg") + "' width='100%' height='100%'></div>");
        cardDiv.append(collapsedDiv);

        if (tokens === undefined || tokens) {
            var overlayDiv = $("<div class='tokenOverlay'></div>");
            cardDiv.append(overlayDiv);
        }

        if (testingText != null) {
            var testingTextDiv = $("<div class='testingTextOverlay'></div>");
            var firstPipe = testingText.indexOf('|');
            if (firstPipe !== -1) {
                testingTextDiv.html(testingText.substring(0, firstPipe));
            }
            else {
                testingTextDiv.html(testingText);
            }
            cardDiv.append(testingTextDiv);
        }

        var borderDiv = $("<div class='borderOverlay'><img alt='' class='actionArea' src='" + Card.resUrl("https://res.starwarsccg.org/gemp/pixel.png") + "' width='100%' height='100%'></div>");
        if (noBorder)
            borderDiv.addClass("noBorder");
        cardDiv.append(borderDiv);
        
        var cardPileCountDiv = $("<div class='cardPileCount'></div>");
        cardDiv.append(cardPileCountDiv);

        return cardDiv;
    }

    static CreateFullCardDiv(image, testingText, foil, horizontal, noBorder) {
        if (horizontal) {
            var cardDiv = $("<div style='position: relative;width:497px;height:357px;'></div>");
            cardDiv.append("<div class='fullcard' style='position:absolute'><img alt='' src='" + image + "' width='497' height='357'></div>");

            if (foil) {
                var foilDiv = $("<div class='foilOverlay' style='position:absolute;width:497px;height:357px'><img alt='' src='" + Card.getFoilOverlaySrc() + "' width='100%' height='100%'></div>");
                cardDiv.append(foilDiv);
            }

            if (testingText != null) {
                var testingTextDiv = $("<div class='testingTextOverlay' style='position:absolute;left:25px;width:449px;top:18px;height:321px'></div>");
                testingTextDiv.html(testingText.replace(/\|/g, "<br/>"));
                cardDiv.append(testingTextDiv);
            }

            if (noBorder) {
                var borderDiv = $("<div class='borderOverlay,noBorder' style='position:absolute;width:497px;height:357px;border-width:0px'><img alt='' class='actionArea' src='" + Card.resUrl("https://res.starwarsccg.org/gemp/pixel.png") + "' width='100%' height='100%'></div>");
                cardDiv.append(borderDiv);
            } else {
                var borderDiv = $("<div class='borderOverlay' style='position:absolute;width:465px;height:325px;border-width:16px'><img alt='' class='actionArea' src='" + Card.resUrl("https://res.starwarsccg.org/gemp/pixel.png") + "' width='100%' height='100%'></div>");
                cardDiv.append(borderDiv);
            }

        } else {
            var cardDiv = $("<div style='position: relative;width:357px;height:497px;'></div>");
            cardDiv.append("<div class='fullcard' style='position:absolute'><img alt='' src='" + image + "' width='357' height='497'></div>");

            if (foil) {
                var foilDiv = $("<div class='foilOverlay' style='position:absolute;width:357px;height:497px'><img alt='' src='" + Card.getFoilOverlaySrc() + "' width='100%' height='100%'></div>");
                cardDiv.append(foilDiv);
            }

            if (testingText != null) {
                var testingTextDiv = $("<div class='testingTextOverlay' style='position:absolute;left:36px;width:285px;top:50px;height:398px'></div>");
                testingTextDiv.html(testingText.replace(/\|/g, "<br/>"));
                cardDiv.append(testingTextDiv);
            }

            if (noBorder) {
                var borderDiv = $("<div class='borderOverlay,noBorder' style='position:absolute;width:357px;height:497px;border-width:0px'><img alt='' class='actionArea' src='" + Card.resUrl("https://res.starwarsccg.org/gemp/pixel.png") + "' width='100%' height='100%'></div>");
                cardDiv.append(borderDiv);
            } else {
                var borderDiv = $("<div class='borderOverlay' style='position:absolute;width:325px;height:465px;border-width:16px'><img alt='' class='actionArea' src='" + Card.resUrl("https://res.starwarsccg.org/gemp/pixel.png") + "' width='100%' height='100%'></div>");
                cardDiv.append(borderDiv);
            }
        }

        return cardDiv;
    }

    static CreateSimpleCardDiv(image, testingText, foil, incomplete, borderWidth) {
        var cardDiv = $("<div class='card'></div>");
        var face = $("<img width='100%' height='100%'>");
        Card.setFaceSrc(face, image);
        cardDiv.append(face);

        if (incomplete) {
            var incompleteDiv = $("<div class='incompleteOverlay' style='position:absolute;left:0px;top:0px;width:100%;height:100%'><img src='" + Card.resUrl("https://res.starwarsccg.org/gemp/incompleteCard.png") + "' width='100%' height='100%'></div>");
            cardDiv.append(incompleteDiv);
        }

        if (foil) {
            var foilDiv = $("<div class='foilOverlay' style='position:absolute;left:0px;top:0px;width:100%;height:100%'><img src='" + Card.getFoilOverlaySrc() + "' width='100%' height='100%'></div>");
            cardDiv.append(foilDiv);
        }

        if (testingText != null) {
            var testingTextDiv = $("<div class='testingTextOverlay' style='position:absolute;left:5%;top:5%;width:90%;height:90%'></div>");
            testingTextDiv.html(testingText.replace(/\|/g, "<br/>"));
            cardDiv.append(testingTextDiv);
        }

        var borderDiv = $("<div class='borderOverlay' style='position:absolute;left:0px;top:0px;width:100%;height:100%;border-width:" + borderWidth + "px;box-sizing:border-box'><img class='actionArea' src='" + Card.resUrl("https://res.starwarsccg.org/gemp/pixel.png") + "' width='100%' height='100%'></div>");
        cardDiv.append(borderDiv);

        return cardDiv;
    }
}
