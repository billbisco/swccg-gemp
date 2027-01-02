var GempSwccgCommunication = Class.extend({
    url:null,
    failure:null,

    init:function (url, failure) {
        this.url = url;
        this.failure = failure;
    },

    errorCheck:function (errorMap) {
        var that = this;
        return function (xhr, status, request) {
            var errorStatus = "" + xhr.status;
            // #518: Play forgot this session (restart, idle) but swccg.com may still be signed in: restore it
            // with a full-page silent sign-in instead of showing errors. At most once every 2 minutes per tab.
            if (swccgSigningOut())
                return;
            if (errorStatus == "401" && swccgSilentSignIn())
                return;
            if (errorMap != null && errorMap[errorStatus] != null)
                errorMap[errorStatus](xhr, status, request);
            else if (""+xhr.status != "200")
                that.failure(xhr, status, request);
        };
    },

    logout:function (callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/logout",
            cache:false,
            data:{
                participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap)
        });
    },

    getDelivery:function (callback) {
        $.ajax({
            type:"GET",
            url:this.url + "/delivery",
            cache:false,
            data:{
                participantId:getUrlParam("participantId") },
            success:callback,
            error:null,
            dataType:"xml"
        });
    },

    deliveryCheck:function (callback) {
        var that = this;
        return function (xml, status, request) {
            var delivery = request.getResponseHeader("Delivery-Service-Package");
            if (delivery == "true" && window.deliveryService != null)
                that.getDelivery(window.deliveryService);
            callback(xml);
        };
    },
    
    deliveryCheckStatus:function (callback) {
        var that = this;
        return function (xml, status, request) {
            var delivery = request.getResponseHeader("Delivery-Service-Package");
            if (delivery == "true" && window.deliveryService != null)
                that.getDelivery(window.deliveryService);
            callback(xml, request.status, request);
        };
    },

    // filters (optional): {format, opponent, opponentExact, event, side, result, from, to}; empty values are left out
    getGameHistory:function (start, count, callback, errorMap, filters) {
        var data = {
            start:start,
            count:count,
            participantId:getUrlParam("participantId") };
        if (filters) {
            $.each(["format", "opponent", "opponentExact", "event", "side", "result", "from", "to"], function (i, key) {
                var value = filters[key];
                if (value !== undefined && value !== null && value !== "" && value !== false)
                    data[key] = value;
            });
        }
        $.ajax({
            type:"GET",
            url:this.url + "/gameHistory",
            cache:false,
            data:data,
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },

    // -> {formats: [...], events: [...]}
    // the player's games for more than two players: {playerId, total, games: [...]} (GameHistoryRequestHandler)
    getBigGames:function (start, count, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/gameHistory/big",
            cache:false,
            data:{
                start:start,
                count:count,
                participantId:getUrlParam("participantId") },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },

    getGameHistoryFilters:function (callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/gameHistory/filters",
            cache:false,
            data:{
                participantId:getUrlParam("participantId") },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },

    getStats:function (startDay, length, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/stats",
            cache:false,
            data:{
                startDay:startDay,
                length:length,
                participantId:getUrlParam("participantId") },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },

    getPlayerStats:function (callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/playerStats",
            cache:false,
            data:{
                participantId:getUrlParam("participantId") },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },

    getCollectionStats:function (callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/playerCollectionStats",
            cache:false,
            data:{
                participantId:getUrlParam("participantId") },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    // ---- Event calendar (GET /calendar?from=yyyy-MM-dd&to=yyyy-MM-dd -> {from, to, eventAdmin, events:[...]}) ----
    getCalendar:function (from, to, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/calendar",
            cache:false,
            data:{
                participantId:getUrlParam("participantId"),
                from:from,
                to:to
            },
            success:callback,
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },

    // ---- Completed event browser (Events tab; one kind, one month of finished events per call) ----
    // kind is "league" or "tournament"; each Events sub-tab asks only for its own kind.
    // GET /eventHistory/months?kind= -> {kind, months:["2026-09","2026-08",...]}, descending, only months with a
    // completed event of that kind
    getEventHistoryMonths:function (kind, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/eventHistory/months",
            cache:false,
            data:{
                participantId:getUrlParam("participantId"),
                kind:kind
            },
            success:callback,
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },

    // GET /eventHistory?month=YYYY-MM&kind= -> {month, kind, isAdmin, events:[{id, name, startDate, endDate, format,
    // playerCount, rounds, adminLinks:[{label, text, url}]}]}.  isAdmin is decided by the server and is the only thing
    // the client may gate admin extras on; adminLinks is present only when it is true.  Details are fetched with
    // getLeague(id) / getTournament(id).
    getEventHistory:function (month, kind, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/eventHistory",
            cache:false,
            data:{
                participantId:getUrlParam("participantId"),
                month:month,
                kind:kind
            },
            success:callback,
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },

    getLiveTournaments:function (callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/tournament",
            cache:false,
            data:{
                participantId:getUrlParam("participantId") },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },

    getHistoryTournaments:function (callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/tournament/history",
            cache:false,
            data:{
                participantId:getUrlParam("participantId") },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },

    getTournament:function (tournamentId, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/tournament/" + tournamentId,
            cache:false,
            data:{
                participantId:getUrlParam("participantId") },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },

    getLeagues:function (callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/league",
            cache:false,
            data:{
                participantId:getUrlParam("participantId") },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },

    getLeague:function (type, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/league/" + type,
            cache:false,
            data:{
                participantId:getUrlParam("participantId") },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },

    joinLeague:function (code, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/league/" + code,
            cache:false,
            data:{
                participantId:getUrlParam("participantId") },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    /** One view of a game link, without reading the address. */
    getReplayView:function (replayId, view, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/replay/" + replayId + (view && view != "~public" ? "?view=" + encodeURIComponent(view) : ""),
            cache:false,
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    getReplay:function (replayId, callback, errorMap) {
        // A game link (~game$<game id>) opens the view the page names; without one, the public view
        var view = replayId.indexOf("~game$") == 0 ? getUrlParam("view") : null;
        if (view != null) {
            try { view = decodeURIComponent(view); } catch (e) { }
        }
        $.ajax({
            type:"GET",
            url:this.url + "/replay/" + replayId + (view ? "?view=" + encodeURIComponent(view) : ""),
            cache:false,
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    startGameSession:function (callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/game/" + getUrlParam("gameId"),
            cache:false,
            data:{ participantId:getUrlParam("participantId") },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    updateGameState:function (channelNumber, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/game/" + getUrlParam("gameId"),
            cache:false,
            data:{
                channelNumber:channelNumber,
                participantId:getUrlParam("participantId") },
            success:this.deliveryCheck(callback),
            timeout: 20000,
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    getGameCardModifiers:function (cardId, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/game/" + getUrlParam("gameId") + "/cardInfo",
            cache:false,
            data:{
                cardId:cardId,
                participantId:getUrlParam("participantId") },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    /** The game text of a card by its id (inspector); a replay has no game to ask, and needs no sign-in. */
    getInspectedCard:function (blueprintId, inGame, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + (inGame ? "/game/" + getUrlParam("gameId") + "/cardDetails" : "/replay/cardDetails"),
            cache:false,
            data:{
                participantId:getUrlParam("participantId"),
                blueprintId:blueprintId},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },
    gameDecisionMade:function (decisionId, response, channelNumber, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/game/" + getUrlParam("gameId"),
            cache:false,
            data:{
                channelNumber:channelNumber,
                participantId:getUrlParam("participantId"),
                decisionId:decisionId,
                decisionValue:response },
            success:this.deliveryCheck(callback),
            timeout: 20000,
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    /** Whether the question on the page is still open: <status question="id or empty" in="true|false" again="true|false"/>. Takes no events. */
    getQuestionStatus:function (callback) {
        $.ajax({
            type:"GET",
            url:this.url + "/game/" + getUrlParam("gameId") + "/question",
            cache:false,
            data:{ participantId:getUrlParam("participantId") },
            timeout:10000,
            success:this.deliveryCheck(callback),
            dataType:"xml" // no error handling: it is asked again later
        });
    },
    /** The status the server answers for this game, 0 without an answer; no error is shown (serverBack.js). */
    askIfGameIsThere:function (done) {
        $.ajax({
            type:"GET",
            url:this.url + "/game/" + getUrlParam("gameId") + "/question",
            cache:false,
            data:{ participantId:getUrlParam("participantId") },
            timeout:10000,
            complete:function (xhr) { done(xhr.status); }
        });
    },
    concede:function (errorMap, done) {
        $.ajax({
            type:"POST",
            url:this.url + "/game/" + getUrlParam("gameId") + "/concede",
            cache:false,
            data:{
                participantId:getUrlParam("participantId")},
            error:this.errorCheck(errorMap),
            // not "success": the answer is empty, which is no xml
            complete:function (xhr) { if (xhr.status >= 200 && xhr.status < 300 && done) done(); },
            dataType:"xml"
        });
    },
    /** Passing in advance (docs/passing.md). done gets the answer, or null: an old server, or not a player of this game. */
    passing:function (method, data, done) {
        $.ajax({
            type:method,
            url:this.url + "/game/" + getUrlParam("gameId") + "/passing",
            cache:false,
            data:$.extend({participantId:getUrlParam("participantId")}, data),
            success:function (answer) { done(answer); },
            error:function () { done(null); },
            dataType:"json"
        });
    },
    cancel:function (errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/game/" + getUrlParam("gameId") + "/cancel",
            cache:false,
            data:{
                participantId:getUrlParam("participantId")},
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    extendGameTimer:function (minutesToExtend, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/game/" + getUrlParam("gameId") + "/extendGameTimer",
            cache:false,
            data:{
                participantId:getUrlParam("participantId"),
                minutesToExtend:minutesToExtend},
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    disableActionTimer:function (errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/game/" + getUrlParam("gameId") + "/disableActionTimer",
            cache:false,
            data:{
                participantId:getUrlParam("participantId")},
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    /** withIllegal: also the decks that can't be played there, each with its reason (deckPicker.js). */
    getDecks:function (callback, errorMap, format, collection, anySize, setupContext, withIllegal) {
        var data = {
            participantId:getUrlParam("participantId")
        };
        if (format)
            data.format = format;
        if (collection)
            data.collection = collection;
        if (anySize)
            data.anySize = "true";
        if (withIllegal)
            data.withIllegal = "true";
        if (setupContext) {
            if (setupContext.gameOptions) data.gameOptions = JSON.stringify(setupContext.gameOptions);
            if (setupContext.tableId) data.tableId = setupContext.tableId;
            if (setupContext.eventId) data.eventId = setupContext.eventId;
        }
        $.ajax({
            type:"GET",
            url:this.url + "/deck/list",
            cache:false,
            data:data,
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    /** Tags of a saved deck, separated by commas; answers {"tags": "as,stored"}. */
    setDeckTags:function (deckName, tags, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/deck/tags",
            cache:false,
            data:{participantId:getUrlParam("participantId"), deckName:deckName, tags:tags},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },
    getPrettyDeckLink: function(deckName) {
        var cacheBreaker = Math.round(Math.random()*1000000);
        return this.url + "/deck?deckName="+deckName+"&cacheBreaker=" + cacheBreaker + "&pretty=true";
    },
    /** What my deck was before each of the last saves: {"available", "versions": [{"id", "saved", "replaced", "contents"}]}. */
    getDeckVersions:function (deckName, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/deck/versions",
            cache:false,
            data:{participantId:getUrlParam("participantId"), deckName:deckName},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },
    getDeckVersion:function (deckName, id, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/deck/version",
            cache:false,
            data:{participantId:getUrlParam("participantId"), deckName:deckName, id:id},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    /** withExtras: also the Maybe pile and the notes (deckExtras.js). */
    getDeck:function (deckName, callback, errorMap, withExtras) {
        var data = {participantId:getUrlParam("participantId"), deckName:deckName};
        if (withExtras)
            data.extras = "true";
        $.ajax({
            type:"GET",
            url:this.url + "/deck",
            cache:false,
            data:data,
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    getLibraryDecks:function (callback, errorMap, format, collection, anySize, setupContext) {
        var data = {
            participantId:getUrlParam("participantId")
        };
        if (format)
            data.format = format;
        if (collection)
            data.collection = collection;
        if (anySize)
            data.anySize = "true";
        if (setupContext) {
            if (setupContext.gameOptions) data.gameOptions = JSON.stringify(setupContext.gameOptions);
            if (setupContext.tableId) data.tableId = setupContext.tableId;
            if (setupContext.eventId) data.eventId = setupContext.eventId;
        }
        $.ajax({
            type:"GET",
            url:this.url + "/deck/libraryList",
            cache:false,
            data:data,
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    getLibraryDeck:function (deckName, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/deck/library",
            cache:false,
            data:{
                deckName:deckName },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    /** One of the decks that deckFinder.js finds, to be opened here; it is not one of the player's decks and is not saved. */
    getFoundDeck:function (id, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/deck/found",
            cache:false,
            data:{participantId:getUrlParam("participantId"), id:id, open:"true"},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    /** What the public decks with this Objective have in them, all or those around a year: {"decks", "from", "to", "cards": [{"title", "id", "decks", "horizontal"}]}. */
    getPlayedCards:function (start, year, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/deck/played",
            data:year ? {start:start, year:year} : {start:start},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },
    /** A deck file from the wiki, by its file name; it is not one of the player's decks and is not saved. */
    getWikiDeck:function (fileName, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/deck/wiki",
            cache:false,
            data:{
                participantId:getUrlParam("participantId"),
                file:fileName },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    getCollectionTypes:function (callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/collection",
            cache:false,
            data:{
                participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    getMerchant:function (filter, ownedCompareSelect, ownedMin, start, count, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/merchant",
            cache:false,
            data:{
                participantId:getUrlParam("participantId"),
                filter:filter,
                ownedCompareSelect:ownedCompareSelect,
                ownedMin:ownedMin,
                start:start,
                count:count},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    buyItem:function (blueprintId, price, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/merchant/buy",
            cache:false,
            data:{
                participantId:getUrlParam("participantId"),
                blueprintId:blueprintId,
                price:price},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    sellItem:function (blueprintId, price, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/merchant/sell",
            cache:false,
            data:{
                participantId:getUrlParam("participantId"),
                blueprintId:blueprintId,
                price:price},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    sellAll:function (blueprintId, price, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/merchant/sellAll",
            cache:false,
            data:{
                participantId:getUrlParam("participantId"),
                blueprintId:blueprintId,
                price:price},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    buyFoil:function (blueprintId, price, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/merchant/buyFoil",
            cache:false,
            data:{
                participantId:getUrlParam("participantId"),
                blueprintId:blueprintId,
                price:price},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    tradeInFoil:function (blueprintId, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/merchant/tradeFoil",
            cache:false,
            data:{
                participantId:getUrlParam("participantId"),
                blueprintId:blueprintId},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    getCollection:function (collectionType, filter, start, count, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/collection/" + collectionType,
            cache:false,
            data:{
                participantId:getUrlParam("participantId"),
                filter:filter,
                start:start,
                count:count},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    openPack:function (collectionType, pack, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/collection/" + collectionType,
            cache:false,
            data:{
                participantId:getUrlParam("participantId"),
                pack:pack},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    openSelectionPack:function (collectionType, pack, selection, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/collection/" + collectionType,
            cache:false,
            data:{
                participantId:getUrlParam("participantId"),
                pack:pack,
                selection:selection},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    // options (work#221): {createOnly:true} never replaces an existing deck; {expectedRevision:r} refuses (409) an
    // overwrite when the stored deck changed since revision r was loaded.
    saveDeck:function (deckName, contents, callback, errorMap, collectionType, options) {
        var data = {
            participantId:getUrlParam("participantId"),
            deckName:deckName,
            deckContents:contents,
            collectionType:collectionType || "default"};
        if (options != null && options.createOnly)
            data.createOnly = "true";
        if (options != null && options.expectedRevision)
            data.expectedRevision = options.expectedRevision;
        if (options != null && options.maybe != null)
            data.maybe = options.maybe;
        if (options != null && options.notes != null)
            data.notes = options.notes;
        $.ajax({
            type:"POST",
            url:this.url + "/deck",
            cache:false,
            async:false,
            data:data,
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    renameDeck:function (oldDeckName, deckName, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/deck/rename",
            cache:false,
            data:{
                participantId:getUrlParam("participantId"),
                oldDeckName:oldDeckName,
                deckName:deckName},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    deleteDeck:function (deckName, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/deck/delete",
            cache:false,
            data:{
                participantId:getUrlParam("participantId"),
                deckName:deckName},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    getDeckStats:function (contents, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/deck/stats",
            cache:false,
            data:{
                participantId:getUrlParam("participantId"),
                deckContents:contents},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    /** The text GEMP plays for a card, where it is legal and its other versions; format may be null. */
    getCardDetails:function (blueprintId, format, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/deck/cardDetails",
            cache:false,
            data:{
                participantId:getUrlParam("participantId"),
                blueprintId:blueprintId,
                format:format || ""},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },
    // Charlie Code
    loadShields:function (shieldUrl, callback, errorMap) {
        $.ajax({
            type:"GET",
            url: shieldUrl,
            cache:false,
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
       });
    },
    startChat:function (room, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/chat/" + room,
            cache:false,
            data:{
                participantId:getUrlParam("participantId")},
            success:callback,
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    chatErrorCheckWithRetry:function (room, latestMsgId, callback, errorMap, tryNum, maxTries) {
        var that = this;
        return function (xhr, status, request) {
            var errorStatus = "" + xhr.status;
            if (errorStatus == "0") {
                // Try again
                setTimeout(function() {
                    that.updateChat(room, latestMsgId, callback, errorMap, tryNum + 1, maxTries);
                });
                return;
            }
            if (errorMap != null && errorMap[errorStatus] != null)
                errorMap[errorStatus](xhr, status, request);
            else if (errorStatus != "200")
                that.failure(xhr, status, request);
        };
    },
    updateChat:function (room, latestMsgId, callback, errorMap, tryNum, maxTries) {
        $.ajax({
            type:"POST",
            url:this.url + "/chat/" + room,
            cache:false,
            async:true,
            data:{
                participantId:getUrlParam("participantId"),
                latestMsgIdRcvd:latestMsgId},
            success:callback,
            timeout: 40000,
            error:this.chatErrorCheckWithRetry(room, latestMsgId, callback, errorMap, tryNum, maxTries),
            dataType:"xml"
        });
    },
    sendChatMessage:function (room, messages, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/chat/" + room,
            cache:false,
            async:false,
            data:{
                participantId:getUrlParam("participantId"),
                message:messages},
            traditional:true,
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    getHall:function (callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/hall",
            cache:false,
            data:{
                participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    updateHall:function (callback, channelNumber, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/hall/update",
            cache:false,
            data:{
                channelNumber:channelNumber,
                participantId:getUrlParam("participantId") },
            success:this.deliveryCheck(callback),
            timeout: 40000,
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    joinQueue:function (queueId, deckName, sampleDeck, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/hall/queue/" + queueId,
            cache:false,
            data:{
                deckName:deckName,
                sampleDeck:sampleDeck,
                participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    joinPlayerMadeQueue:function (queueId, lightDeckName, lightSampleDeck, darkDeckName, darkSampleDeck, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/hall/queue/" + queueId,
            cache:false,
            data:{
                lightDeckName:lightDeckName,
                lightSampleDeck:lightSampleDeck,
                darkDeckName:darkDeckName,
                darkSampleDeck:darkSampleDeck,
                participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    createTournament:function (params, callback, errorMap) {
        var data = {
            type: params.type || "constructed",
            formatCode: params.formatCode,
            productCode: params.productCode,
            draftMode: params.draftMode,
            packCount: params.packCount,
            pairing: params.pairing,
            totalGames: params.totalGames,
            maxPlayers: params.maxPlayers,
            readyCheckSeconds: params.readyCheckSeconds,
            privateEvent: params.privateEvent,
            titlePrefix: params.titlePrefix,
            lightDeckName: params.lightDeckName,
            lightSampleDeck: params.lightSampleDeck,
            darkDeckName: params.darkDeckName,
            darkSampleDeck: params.darkSampleDeck,
            gameOptions: params.gameOptions || "{}",
            // #222: optional custom card pool, JSON {"sets":[..],"allow":[..],"ban":[..]}; empty for the format's own
            cardPool: params.cardPool || "",
            participantId:getUrlParam("participantId")
        };
        $.ajax({
            type:"POST",
            url:this.url + "/tournament/create",
            cache:false,
            data:data,
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    /** #222: cards for the Create Tournament form's pool search, <cards><card id title side set label/></cards>. */
    searchPoolCards:function (query, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/tournament/cardSearch",
            cache:false,
            data:{
                q:query,
                participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    /** #222: what the saved event will show for this pool, <rules>..., or <error message/> when it would be refused. */
    previewCardPool:function (formatCode, cardPool, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/tournament/poolPreview",
            cache:false,
            data:{
                formatCode:formatCode,
                cardPool:cardPool,
                participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    /** #222: the public rules summary of a player-made event, <rules><rule text="..."/></rules>. */
    /** All the rules of a table or an event (HallRequestHandler). where: {tableId} or {eventId}; callback(rules) */
    getRules:function (where, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/hall/rules",
            cache:false,
            data:$.extend({participantId:getUrlParam("participantId")}, where),
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },
    /** The views a game link can open: callback({views: [seat names and ~public], public: "~public"}). */
    getReplayViews:function (replayId, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/replay/" + encodeURIComponent(replayId) + "/views",
            cache:false,
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },
    /** The rules a recorded game was played with; callback(null) when its recording has none (ReplayRequestHandler). */
    getReplayRules:function (replayId, callback, errorMap) {
        var view = replayId.indexOf("~game$") == 0 ? getUrlParam("view") : null;
        if (view != null) {
            try { view = decodeURIComponent(view); } catch (e) { }
        }
        $.ajax({
            type:"GET",
            url:this.url + "/replay/" + encodeURIComponent(replayId) + "/rules" + (view ? "?view=" + encodeURIComponent(view) : ""),
            cache:false,
            success:this.deliveryCheck(function (json) { callback(json && json.format ? json : null); }),
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },
    getEventRules:function (eventId, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/tournament/rules/" + encodeURIComponent(eventId),
            cache:false,
            data:{
                participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    startQueue:function (queueId, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/hall/queue/" + queueId + "/start",
            cache:false,
            data:{
                participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    readyQueue:function (queueId, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/hall/queue/" + queueId + "/ready",
            cache:false,
            data:{
                participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    cancelQueue:function (queueId, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/hall/queue/" + queueId + "/cancel",
            cache:false,
            data:{
                participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    leaveQueue:function (queueId, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/hall/queue/" + queueId + "/leave",
            cache:false,
            data:{
                participantId:getUrlParam("participantId")},
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    dropFromTournament:function(tournamentId, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/hall/tournament/" + tournamentId + "/leave",
            cache:false,
            data:{
                participantId:getUrlParam("participantId")},
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    /** seat: the seat to take at a table for more than two players, from 1; leave it out at a table for two. offeredDeck: true to play the deck that the table has for whoever joins. */
    joinTable:function (tableId, deckName, sampleDeck, callback, errorMap, seat, offeredDeck) {
        var data = {
            deckName:deckName,
            sampleDeck:sampleDeck,
            participantId:getUrlParam("participantId")};
        if (seat != null)
            data.seat = seat;
        if (offeredDeck)
            data.offeredDeck = "true";
        $.ajax({
            type:"POST",
            url:this.url + "/hall/" + tableId,
            cache:false,
            data:data,
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    addSeatBot:function (tableId, seat, aiSkill, deckName, sampleDeck, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/hall/" + tableId + "/seat/" + seat + "/bot",
            cache:false,
            data:{
                aiSkill:aiSkill,
                deckName:deckName,
                sampleDeck:sampleDeck,
                participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    /** what: "removeBot" or "removePerson" */
    emptySeat:function (tableId, seat, what, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/hall/" + tableId + "/seat/" + seat + "/" + what,
            cache:false,
            data:{
                participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    playAgain:function (gameId, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/hall/" + gameId + "/again",
            cache:false,
            data:{
                participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    startTable:function (tableId, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/hall/" + tableId + "/start",
            cache:false,
            data:{
                participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    leaveTable:function (tableId, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/hall/"+tableId+"/leave",
            cache:false,
            data:{
                participantId:getUrlParam("participantId")},
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    /** Gives up a game that is being played; a game against bots is called off. done gets what the server says against it, or null. */
    leaveGame:function (tableId, done) {
        $.ajax({
            type:"POST",
            url:this.url + "/hall/" + encodeURIComponent(tableId) + "/leaveGame",
            cache:false,
            data:{
                participantId:getUrlParam("participantId")},
            complete:function (xhr) {
                var error = xhr.responseXML && xhr.responseXML.getElementsByTagName("error")[0];
                done(error ? error.getAttribute("message") : xhr.status >= 200 && xhr.status < 300 ? null : "The server did not answer. Try again in a moment.");
            },
            dataType:"xml"
        });
    },
    createTable:function (format, deckName, sampleDeck, tableDesc, isPrivate, playVsAi, aiSkill, aiDeckName, aiDeckSample, timer, isInviteOnly, startingCredits, callback, errorMap, gameOptions, access) {
        $.ajax({
            type:"POST",
            url:this.url + "/hall",
            cache:false,
            data:{
                format:format,
                deckName:deckName,
                sampleDeck:sampleDeck,
                tableDesc:tableDesc,
                isPrivate:isPrivate,
                playVsAi:playVsAi,
                aiSkill:aiSkill,
                aiDeckName:aiDeckName,
                aiDeckSample:aiDeckSample,
                timer:timer,
                startingCredits:startingCredits,
                // #116: {optionId: value} of the options that differ from the format's defaults
                gameOptions:(gameOptions && !$.isEmptyObject(gameOptions)) ? JSON.stringify(gameOptions) : "",
                isInviteOnly:isInviteOnly,
                // who may join and watch (tableAccess.js): names separated by commas
                invited:access ? access.invited : "",
                watch:access ? access.watch : "anyone",
                watchers:access ? access.watchers : "",
                participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    /** The host invites more players to a waiting table that only invited players can join. */
    invitePlayers:function (tableId, names, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/hall/" + tableId + "/invite",
            cache:false,
            data:{invited:names, participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    searchHallPlayers:function (prefix, limit, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/hall/players",
            cache:false,
            data:{
                prefix:prefix,
                limit:limit,
                participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },
    setShutdownMode:function (enabled, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/shutdown",
            cache:false,
            data:{
                enabled:enabled
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    clearServerCache:function (callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/clearcache",
            cache:false,
            data:{},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    

    setAiTablesEnabled:function (enabled, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/settings/aitables",
            cache:false,
            data:{
                enabled:enabled
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    
    setNewAccountRegistration:function (enabled, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/settings/newaccounts",
            cache:false,
            data:{
                enabled:enabled
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    
    setInGameStatTracking:function (enabled, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/settings/stattracking",
            cache:false,
            data:{
                enabled:enabled
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    
    purgeInGameStatisticsListeners:function (callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/settings/purgestattrackers",
            cache:false,
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    
    setBonusAbilities:function (enabled, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/settings/bonusabilities",
            cache:false,
            data:{
                enabled:enabled
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    
    getMOTD:function (callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/admin/motd/get",
            cache:false,
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },
    
    /** The announcement this player should see now; without one an empty object. Trouble is not shown: the hall asks again. */
    getAnnouncement:function (callback, failed) {
        $.ajax({type:"GET", url:this.url + "/announcement", cache:false, success:callback, error:failed, dataType:"json"});
    },

    /** answer: read or later. */
    answerAnnouncement:function (answer, id) {
        $.ajax({type:"POST", url:this.url + "/announcement/" + answer, cache:false, data:{id:id}, dataType:"json"});
    },

    /** action: "" for the current announcement, /preview, /post or /end. */
    adminAnnouncement:function (action, data, callback, failed) {
        $.ajax({type:data ? "POST" : "GET", url:this.url + "/admin/announcement" + action, cache:false, data:data,
            success:callback, error:failed || this.errorCheck(), dataType:"json"});
    },

    setMOTD:function (motd, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/motd/update",
            cache:false,
            data:{
                motd:motd
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    addItems:function (collectionType, product, players, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/collections/additems",
            cache:false,
            data:{
                collectionType:collectionType,
                product:product,
                players:players
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    
    addItemsToAllPlayers:function (collectionType, reason, product, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/collections/additemstoall",
            cache:false,
            data:{
                collectionType:collectionType,
                reason:reason,
                product:product
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    addCurrency:function (players, currencyAmount, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/collections/addcurrency",
            cache:false,
            data:{
                players:players,
                currencyAmount:currencyAmount
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    resetUserPassword:function (login, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/user/passwordreset",
            cache:false,
            data:{
                login:login
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    
    permabanUser:function (login, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/user/ban/permanent",
            cache:false,
            data:{
                login:login
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    
    tempbanUser:function (login, duration, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/user/ban/temporary",
            cache:false,
            data:{
                login:login,
                duration:duration
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    
    unbanUser:function (login, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/user/ban/acquit",
            cache:false,
            data:{
                login:login
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    
    susUserSearch:function (login, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/users/detailedsearch",
            cache:false,
            data:{
                login:login
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    
    banMultiple:function (logins, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/users/ban/permanent",
            cache:false,
            data:{
                logins:logins
            },
            traditional: true,
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    
    deactivateMultiple:function (logins, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/users/deactivate",
            cache:false,
            data:{
                logins:logins
            },
            traditional: true,
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    
    
    showUsersWithFlag:function (flag, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/users/findwithflag",
            cache:false,
            data:{
                flag:flag
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    
    showPlaytesters:function (callback, errorMap) {
      this.showUsersWithFlag("PLAYTESTER", callback, errorMap)  
    },
    
    showCommentators:function (callback, errorMap) {
      this.showUsersWithFlag("COMMENTATOR", callback, errorMap)  
    },
    
    addFlagToUser:function (login, flag, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/user/addflag",
            cache:false,
            data:{
                login:login,
                flag:flag
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    
    addPlaytesterToUser:function (login, callback, errorMap) {
      this.addFlagToUser(login, "PLAYTESTER", callback, errorMap)  
    },
    
    addCommentatorToUser:function (login, callback, errorMap) {
      this.addFlagToUser(login, "COMMENTATOR", callback, errorMap)  
    },
    
    removeFlagFromUsers:function (logins, flag, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/users/removeflag",
            cache:false,
            data:{
                logins:logins,
                flag:flag
            },
            traditional:true,
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    
    removeFlagFromUser:function (logins, flag, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/users/removeflag",
            cache:false,
            data:{
                logins:logins,
                flag:flag
            },
            traditional:false,
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    
    removePlaytesterFromUsers:function (logins, callback, errorMap) {
      this.removeFlagFromUsers(logins, "PLAYTESTER", callback, errorMap)  
    },
    
    removeCommentatorFromUsers:function (logins, callback, errorMap) {
      this.removeFlagFromUsers(logins, "COMMENTATOR", callback, errorMap)  
    },
    
    reactivateUser:function (logins, callback, errorMap) {
      this.removeFlagFromUser(logins, "DEACTIVATED", callback, errorMap)  
    },
    
    
    
    previewSealedLeague:function (name, cost, start, format, serieDuration, maxMatches, 
                              allowTimeExtensions, allowSpectators, showPlayerNames, 
                              invitationOnly, registrationInfo, decisionTimeoutSeconds, 
                              timePerPlayerMinutes,
                              callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/league/sealed/preview",
            cache:false,
            data:{
                name:name,
                cost:cost,
                start:start,
                format:format,
                serieDuration:serieDuration,
                maxMatches:maxMatches,
                allowTimeExtensions:allowTimeExtensions,
                allowSpectators:allowSpectators,
                showPlayerNames:showPlayerNames,
                invitationOnly:invitationOnly,
                registrationInfo:registrationInfo,
                decisionTimeoutSeconds:decisionTimeoutSeconds,
                timePerPlayerMinutes:timePerPlayerMinutes
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    
    addSealedLeague:function (name, cost, start, format, serieDuration, maxMatches, 
                              allowTimeExtensions, allowSpectators, showPlayerNames, 
                              invitationOnly, registrationInfo, decisionTimeoutSeconds, 
                              timePerPlayerMinutes,
                              callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/league/sealed/create",
            cache:false,
            data:{
                name:name,
                cost:cost,
                start:start,
                format:format,
                serieDuration:serieDuration,
                maxMatches:maxMatches,
                allowTimeExtensions:allowTimeExtensions,
                allowSpectators:allowSpectators,
                showPlayerNames:showPlayerNames,
                invitationOnly:invitationOnly,
                registrationInfo:registrationInfo,
                decisionTimeoutSeconds:decisionTimeoutSeconds,
                timePerPlayerMinutes:timePerPlayerMinutes
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },


    previewSoloDraftLeague:function (name, cost, start, format, serieDuration, maxMatches,
                              allowTimeExtensions, allowSpectators, showPlayerNames,
                              invitationOnly, registrationInfo, decisionTimeoutSeconds,
                              timePerPlayerMinutes,
                              callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/league/solodraft/preview",
            cache:false,
            data:{
                name:name,
                cost:cost,
                start:start,
                format:format,
                serieDuration:serieDuration,
                maxMatches:maxMatches,
                allowTimeExtensions:allowTimeExtensions,
                allowSpectators:allowSpectators,
                showPlayerNames:showPlayerNames,
                invitationOnly:invitationOnly,
                registrationInfo:registrationInfo,
                decisionTimeoutSeconds:decisionTimeoutSeconds,
                timePerPlayerMinutes:timePerPlayerMinutes
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },

    addSoloDraftLeague:function (name, cost, start, format, serieDuration, maxMatches,
                              allowTimeExtensions, allowSpectators, showPlayerNames,
                              invitationOnly, registrationInfo, decisionTimeoutSeconds,
                              timePerPlayerMinutes,
                              callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/league/solodraft/create",
            cache:false,
            data:{
                name:name,
                cost:cost,
                start:start,
                format:format,
                serieDuration:serieDuration,
                maxMatches:maxMatches,
                allowTimeExtensions:allowTimeExtensions,
                allowSpectators:allowSpectators,
                showPlayerNames:showPlayerNames,
                invitationOnly:invitationOnly,
                registrationInfo:registrationInfo,
                decisionTimeoutSeconds:decisionTimeoutSeconds,
                timePerPlayerMinutes:timePerPlayerMinutes
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },


    previewConstructedLeague:function (name, cost, start, collectionType,
                              allowTimeExtensions, allowSpectators, showPlayerNames,
                              invitationOnly, registrationInfo, decisionTimeoutSeconds,
                              timePerPlayerMinutes, lockedDeckType, formats, serieDurations, maxMatches,
                              callback, errorMap, serieOptions) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/league/constructed/preview",
            cache:false,
            traditional: true,
            data:{
                name:name,
                cost:cost,
                start:start,
                collectionType:collectionType,
                allowTimeExtensions:allowTimeExtensions,
                allowSpectators:allowSpectators,
                showPlayerNames:showPlayerNames,
                invitationOnly:invitationOnly,
                registrationInfo:registrationInfo,
                decisionTimeoutSeconds:decisionTimeoutSeconds,
                timePerPlayerMinutes:timePerPlayerMinutes,
                lockedDeckType:lockedDeckType,
                formats:formats,
                serieDurations:serieDurations,
                maxMatches:maxMatches,
                serieOptions:serieOptions || []
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },

    addConstructedLeague:function (name, cost, start, collectionType,
                              allowTimeExtensions, allowSpectators, showPlayerNames,
                              invitationOnly, registrationInfo, decisionTimeoutSeconds,
                              timePerPlayerMinutes, lockedDeckType, formats, serieDurations, maxMatches,
                              callback, errorMap, serieOptions) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/league/constructed/create",
            cache:false,
            traditional: true,
            data:{
                name:name,
                cost:cost,
                start:start,
                collectionType:collectionType,
                allowTimeExtensions:allowTimeExtensions,
                allowSpectators:allowSpectators,
                showPlayerNames:showPlayerNames,
                invitationOnly:invitationOnly,
                registrationInfo:registrationInfo,
                decisionTimeoutSeconds:decisionTimeoutSeconds,
                timePerPlayerMinutes:timePerPlayerMinutes,
                lockedDeckType:lockedDeckType,
                formats:formats,
                serieDurations:serieDurations,
                maxMatches:maxMatches,
                serieOptions:serieOptions || []
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    
    addPlayersToLeague:function (leagueType, players, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/league/addplayers",
            cache:false,
            traditional: true,
            data:{
                leagueType:leagueType,
                players:players
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    
    // ---- league schedules (League Admin): recurring leagues the server creates on its own ----

    getLeagueSchedules:function (callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/admin/league/schedules",
            cache:false,
            data:{
                participantId:getUrlParam("participantId")
            },
            success:callback,
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },

    // definition: {id, name, leagueType, template (JSON string), events (JSON string), namePattern, nextEventDate
    // (yyyy-mm-dd), nextEventIndex, intervalMonths, leadDays, enabled}.  preview = true stores nothing and returns
    // the upcoming occurrences and the next league; otherwise the stored schedule comes back.
    saveLeagueSchedule:function (preview, definition, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/league/schedule/" + (preview ? "preview" : "save"),
            cache:false,
            data:{
                participantId:getUrlParam("participantId"),
                id:definition.id,
                name:definition.name,
                leagueType:definition.leagueType,
                template:definition.template,
                events:definition.events,
                namePattern:definition.namePattern,
                nextEventDate:definition.nextEventDate,
                nextEventIndex:definition.nextEventIndex,
                intervalMonths:definition.intervalMonths,
                leadDays:definition.leadDays,
                enabled:definition.enabled ? "true" : "false"
            },
            success:callback,
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },

    enableLeagueSchedule:function (id, enabled, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/league/schedule/enable",
            cache:false,
            data:{
                participantId:getUrlParam("participantId"),
                id:id,
                enabled:enabled ? "true" : "false"
            },
            success:callback,
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },

    deleteLeagueSchedule:function (id, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/league/schedule/delete",
            cache:false,
            data:{
                participantId:getUrlParam("participantId"),
                id:id
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },

    runLeagueSchedule:function (id, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/league/schedule/run",
            cache:false,
            data:{
                participantId:getUrlParam("participantId"),
                id:id
            },
            success:callback,
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },

    leagueDeckCheck:function (leagueId, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/league/deckcheck",
            cache:false,
            data:{
                leagueId:leagueId
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    
    addTables:function (name, tournament, format, timer, playerones, playertwos, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/admin/addTables",
            cache:false,
            data:{
                name:name,
                tournament:tournament,
                format:format,
                timer:timer,
                playerones:playerones,
                playertwos:playertwos
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    //NEVER EVER EVER use this for actual authentication
    // This is strictly to simplify things like auto-hiding
    // of the admin panel.  If you actually need functionality
    // gated behind authorization, it goes on the server
    // and not in here.
    
    getPlayerInfo:function (callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/playerStats/playerInfo",
            cache:false,
            data:{
                participantId:getUrlParam("participantId")
            },
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },
    
    /** The account's saved game settings (#135): {"play|open": {"deckSize": "100"}, ...}. */
    getGameSettings:function (callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/playerStats/gameSettings",
            cache:false,
            data:{participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },

    /** What the format picker shows: [{code, name, family, description, wiki}, ...]. */
    getFormatCatalog:function (callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/hall/formats/json",
            cache:false,
            data:{participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },

    /** The choices of the Set filter: {all: cards in the format, sets: [{era, value, label, name, words, wiki, whole, count}, ...]}. */
    getSetCatalog:function (format, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/hall/sets/json",
            cache:false,
            data:{participantId:getUrlParam("participantId"), format:format},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },

    /** The whole definitions: {formats: [...], cards: {id: {name, side, set, ...}}}. */
    getFormatDefinitions:function (callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/hall/formats/json",
            cache:false,
            data:{participantId:getUrlParam("participantId"), details:"true"},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },

    /** The card names that have the typed words. */
    getFormatCardNames:function (typed, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/hall/formats/cards",
            cache:false,
            data:{participantId:getUrlParam("participantId"), q:typed},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },

    /** What every format says about the card with this whole name. */
    getFormatsOfCard:function (name, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/hall/formats/cards",
            cache:false,
            data:{participantId:getUrlParam("participantId"), name:name},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },

    /** Saves one form's settings for one format on the account (#135); empty options remove them. */
    saveGameSettings:function (form, format, options, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/playerStats/gameSettings",
            cache:false,
            data:{participantId:getUrlParam("participantId"), form:form, format:format, options:JSON.stringify(options || {})},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },

    /** When games ask the player, as kept with the account (docs/passing.md): {kept, two, more, cards: [{card, title, value}]}. */
    getKeptPassing:function (callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/playerStats/passing",
            cache:false,
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },

    /** what: "two" or "more" with a preset, or "card" with the card's blueprint id and ALWAYS, NEVER or NONE. Answers as getKeptPassing. */
    saveKeptPassing:function (what, value, card, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/playerStats/passing",
            cache:false,
            data:{"do":what, value:value, card:card || ""},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"json"
        });
    },

    getFormat:function (formatCode, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/hall/format/" + formatCode,
            cache:false,
            data:{
                participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    getStatus:function (callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/",
            cache:false,
            data:{
                participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    getRegistrationForm:function (callback, errorMap) {
        $.ajax({
            type:"POST",
            url:GEMP_UI_ROOT + "includes/registrationForm.html",
            cache:false,
            async:false,
            data:{
                participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"html"
        });
    },
    getTournamentProducts:function (callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/tournament/products",
            cache:false,
            data:{
                participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    openAllPacks:function (collectionType, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/collection/" + collectionType + "/openAll",
            cache:false,
            data:{
                participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            complete:function () {
                if (errorMap != null && errorMap.complete != null)
                    errorMap.complete();
            },
            dataType:"xml"
        });
    },
    lockTournamentDecks:function (tournamentId, lightDeckName, lightSampleDeck, darkDeckName, darkSampleDeck, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/hall/tournament/" + tournamentId + "/lockDecks",
            cache:false,
            data:{
                lightDeckName:lightDeckName,
                lightSampleDeck:lightSampleDeck,
                darkDeckName:darkDeckName,
                darkSampleDeck:darkSampleDeck,
                participantId:getUrlParam("participantId")},
            success:this.deliveryCheck(callback),
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    getHallDraft:function (tournamentId, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/hall/draft/" + tournamentId,
            cache:false,
            data:{
                participantId:getUrlParam("participantId")},
            success:callback,
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    updateHallDraft:function (tournamentId, channelNumber, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/hall/draft/" + tournamentId + "/update",
            cache:false,
            data:{
                channelNumber:channelNumber,
                participantId:getUrlParam("participantId")},
            success:callback,
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    pickHallDraft:function (tournamentId, blueprintId, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/hall/draft/" + tournamentId + "/pick",
            cache:false,
            data:{
                blueprintId:blueprintId,
                participantId:getUrlParam("participantId")},
            success:callback,
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    getDraft:function (leagueType, callback, errorMap) {
        $.ajax({
            type:"GET",
            url:this.url + "/soloDraft/"+leagueType,
            cache:false,
            data:{
                participantId:getUrlParam("participantId")},
            success:callback,
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    },
    makeDraftPick:function (leagueType, choiceId, callback, errorMap) {
        $.ajax({
            type:"POST",
            url:this.url + "/soloDraft/"+leagueType,
            cache:false,
            data:{
                choiceId:choiceId,
                participantId:getUrlParam("participantId")},
            success:callback,
            error:this.errorCheck(errorMap),
            dataType:"xml"
        });
    }
});

/**
 * #504: the page is leaving through Sign out. Errors from requests still in flight (401 once the Play session
 * has ended) are expected then and must neither show a dialog nor start a silent sign-in.
 */
function swccgMarkSigningOut() {
    window.swccgSigningOutAt = Date.now();
}

function swccgSigningOut() {
    return window.swccgSigningOutAt != null && Date.now() - window.swccgSigningOutAt < 30000;
}

/**
 * #518: a full-page silent (prompt=none) sign-in through swccg.com that comes back to this page.
 * Only on swccg.com's /play/ pages, only for pages with a signed-in look (hall, deck builder, game, merchant),
 * and at most once every 2 minutes per tab so a signed-out reader never loops.
 * #1713: the deck builder stashes the on-screen deck first, because this navigation reloads the page.
 * @return true when the page is navigating away
 */
function swccgSilentSignIn() {
    try {
        if (swccgSigningOut())
            return false;
        if (typeof GEMP_UI_ROOT === "undefined" || GEMP_UI_ROOT !== "/play/" || typeof GEMP_SERVER === "undefined")
            return false;
        if (!/^\/play\/(hall|deckBuild|game|merchant|draft|soloDraft)\.html$/.test(window.location.pathname))
            return false;
        var key = "swccg_silent_signin", last = parseInt(window.sessionStorage.getItem(key) || "0", 10);
        if (Date.now() - last < 120000)
            return false;
        if (window.location.pathname.indexOf("/deckBuild.html") !== -1 &&
                typeof window.swccgDeckBuilderBeforeSessionRestore === "function") {
            try {
                window.swccgDeckBuilderBeforeSessionRestore();
            } catch (ignore) {
            }
        }
        window.sessionStorage.setItem(key, "" + Date.now());
        // A page someone was sent to on purpose (a wiki deck) asks for the sign-in instead of trying quietly first;
        // someone who is signed in at swccg.com passes straight through either way.
        window.location.href = GEMP_SERVER + "/oidc/start?" + (window.swccgAskToSignIn === true ? "" : "prompt=none&") + "return=" +
            encodeURIComponent(window.location.pathname + window.location.search);
        return true;
    } catch (e) {
        return false;
    }
}
