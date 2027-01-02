/**
 * Games for more than two players in plain words, for the hall and for the game page
 * (docs/multiplayer.md, docs/multiplayer-battles.md).
 */
var BigGames = {
    /**
     * The table a player chose for the game page ("original" is called Classic there), apart for games for two and for
     * bigger ones, in this browser. With nothing chosen a game for two opens in the classic table, a bigger one in the new;
     * on a phone every game opens in the new one, which has a layout for phones. Guests and new accounts start on the new
     * one everywhere (1885); who played before keeps what they know.
     */
    savedTable: function (big, store) {
        var saved = null, fresh = false;
        try {
            store = store || window.localStorage;
            saved = store.getItem(big ? "gempTableViewBig" : "gempTableView");
            fresh = store.getItem(BigGames.NEWCOMER) === "1" || typeof location !== "undefined" && /[?&]guest=1(&|$)/.test(location.search);
        } catch (e) { /* the usual one */ }
        return saved === "new" || saved === "original" || saved === "3d" ? saved : big || fresh || typeof PhoneScreen !== "undefined" && PhoneScreen.is() ? "new" : "original";
    },
    NEWCOMER: "gempNewcomer",
    /**
     * Asked in the hall: has this player any game in their history? Kept in this browser: "1" if not, and it stays so.
     * Who came as a newcomer is looked up again on each visit: noGame() is called while there is still none.
     */
    meetNewcomer: function (url, noGame) {
        var store, known;
        try {
            store = window.localStorage;
            known = store.getItem(BigGames.NEWCOMER);
            if (known === null ? store.getItem("gempTableView") !== null : known !== "1" || !noGame || BigGames.firstGameHidden())
                return;
        } catch (e) {
            return;
        }
        $.ajax({type: "GET", url: url + "/gameHistory", data: {start: 0, count: 1}, dataType: "xml", success: function (xml) {
            var total = xml && xml.documentElement ? xml.documentElement.getAttribute("total") : null;
            if (total !== null && known === null)
                try { store.setItem(BigGames.NEWCOMER, total === "0" ? "1" : "0"); } catch (e) { /* asked again next time */ }
            if (total === "0") {
                if (noGame)
                    noGame();
            } else if (total !== null)
                BigGames.hideFirstGame();
        }});
    },
    /** The hall's "New here?" was closed in this browser, or the first game is played. */
    firstGameHidden: function () {
        try { return window.localStorage.getItem("gempFirstGameHidden") === "1"; } catch (e) { return false; }
    },
    hideFirstGame: function () {
        try { window.localStorage.setItem("gempFirstGameHidden", "1"); } catch (e) { /* this visit only */ }
    },
    /** The table that the address asks for (?view=classic, new or 3d), else the saved one. */
    wantedTable: function (big, search, store) {
        var asked = /[?&]view=(classic|original|new|3d)(&|$)/.exec(search || "");
        return asked == null ? BigGames.savedTable(big, store) : asked[1] === "classic" ? "original" : asked[1];
    },
    saveTable: function (big, id, store) {
        try { (store || window.localStorage).setItem(big ? "gempTableViewBig" : "gempTableView", id); } catch (e) { /* this page only */ }
    },
    /** The hall asks in two places, the table form and the seats panel: both show the same choice (#1806). */
    showSavedTable: function () {
        $(".big-table-choice select").val(BigGames.savedTable(true));
    },

    /** What a player should know before the first big game; a table may have chosen other rules, see RULES. */
    HOW: [
        "Players take turns in seat order. A round is one turn for everybody.",
        "You are out when you have no Life Force left or concede. The last player or team wins.",
        "Everybody shares the locations. You control one if you have presence there and no opponent has.",
        "Force drain: you choose which opponent loses the Force. A team can drain the same player only once a round from one location.",
        "Battle: you choose whom to battle. A team defends together; your own teammates stay out of your attack.",
        "Without teams, others at that location may join either side or stay out. The original attacker and defenders are asked first, players who joined after them.",
        "A side adds up its power, and pays attrition and battle damage together. Whoever paid most so far chooses first and may pass; the last one has to pay.",
        "When your card says \"opponent\", you pick one. A lasting effect counts for all your opponents.",
        "Unique cards: each player may have their own, and a card out of play is out for its owner only.",
        "These games do not count for ratings, leagues or statistics. You find them, with your replay, in My Game History."
    ],

    /** The options of a table (GameOptions), as they are grouped on the form of a new table. teams: only with teams; teamChoice: a choice only with teams. */
    OPTIONS: {
        partnersJoinAttack: {group: "Battles", label: "Teammates may join an attack", teams: true},
        battlePayments: {group: "Battles", label: "Who pays for a battle first"},
        teamForceDrains: {group: "Force", label: "Force drains by a team", teams: true},
        teamNoDuplicates: {group: "Cards", label: "No duplicates in a team", teams: true},
        trueOutOfPlay: {group: "Cards", label: "Cards out of play"},
        uniqueCards: {group: "Cards", label: "Unique cards", teamChoice: "perTeam"},
        sideCards: {group: "Cards", label: "Cards on one opponent's side"},
        everyTurnLosses: {group: "Cards", label: "Visage Of The Emperor, Mournful Roar"},
        opponentsTurnForce: {group: "Cards", label: "Force in opponents' turns"},
        insertCards: {group: "Cards", label: "Insert cards"},
        podraces: {group: "Cards", label: "Podraces"},
        podraceLosers: {group: "Cards", label: "Podrace losers"},
        presenceAllies: {group: "Cards", label: "Jedi Presence counts allies"}
    },

    /** What each choice means while playing. The first choice is the usual one. */
    RULES: {
        partnersJoinAttack: {
            "false": "Attacks: teammates of the attacker stay out of the battle.",
            "true": "Attacks: teammates with cards there are asked whether they join."
        },
        battlePayments: {
            mostPaid: "Attrition and battle damage: whoever of the side paid most so far in the battle chooses first and may pass.",
            lastPayer: "Attrition and battle damage: whoever of the side paid last chooses first and may pass.",
            fixed: "Attrition and battle damage: a side always chooses in the same order; the first may pass."
        },
        teamForceDrains: {
            once: "Force drains: a team can drain the same player once a round from one location.",
            noLimit: "Force drains: every teammate may drain the same player from one location."
        },
        teamNoDuplicates: {
            "false": "Decks: teammates may have the same cards.",
            "true": "Decks: teammates may not share a unique card or an Objective."
        },
        trueOutOfPlay: {
            owner: "Cards out of play: only their owner cannot play them again.",
            everyone: "Cards out of play: nobody can play them again. Copies already on the table stay."
        },
        uniqueCards: {
            perPlayer: "Unique cards: each player may have their own on the table, for example every player a Darth Vader.",
            perTeam: "Unique cards: a team may have only one of the same unique card on the table; the other team may have its own.",
            oneForAll: "Unique cards: only one of the same unique card may be on the whole table. While one player has Lando there, nobody else can deploy a Lando, Dark or Light. Everybody can still start with their starting cards.",
            unlimited: "Unique cards: no limit. Everybody may have several of the same unique card on the table. Locations, Objectives and Defensive Shields stay as usual."
        },
        sideCards: {
            onePlayer: "Cards on one opponent's side of the table (Goo Nee Tay, Bad Feeling Have I and similar) work against that opponent only.",
            eachOpponent: "Cards on one opponent's side of the table (Goo Nee Tay, Bad Feeling Have I and similar) work against each of your opponents."
        },
        everyTurnLosses: {
            usual: "Visage Of The Emperor and Mournful Roar cost Force as often as in a game for two, not at the end of every turn.",
            everyTurn: "Visage Of The Emperor and Mournful Roar cost Force at the end of every player's turn."
        },
        opponentsTurnForce: {
            oncePerRound: "Another Pathetic Lifeform, \"Wipe Them Out, All Of Them\" and similar: you activate the Force in one opponent's turn of your choice, once between two turns of your own. Cards that say \"once per turn\" and give or cost Force (We Have A Plan and similar) work once in your own turn and once between two of your turns.",
            eachTurn: "Another Pathetic Lifeform, \"Wipe Them Out, All Of Them\" and similar: you activate the Force in each opponent's turn. Cards that say \"once per turn\" and give or cost Force (We Have A Plan and similar) work in every player's turn."
        },
        insertCards: {
            one: "Insert cards: opponents can put only one of the same name in a Reserve Deck.",
            eachPlayer: "Insert cards: each opponent can put one of the same name in a Reserve Deck."
        },
        podraces: {
            perGame: "Podraces: one in the whole game.",
            perPlayer: "Podraces: one for each player who has the card, one at a time.",
            unlimited: "Podraces: as many as you like, one at a time."
        },
        podraceLosers: {
            one: "Podrace: the player with the lowest total loses, never a teammate of the winner.",
            everybody: "Podrace: everybody who is not on the winner's team loses."
        },
        presenceAllies: {
            "false": "Jedi Presence and Dark Jedi Presence double the power of your own other Rebels or Imperials in the battle, not those of allies.",
            "true": "Jedi Presence and Dark Jedi Presence double the power of all other Rebels or Imperials on your side of the battle, allies' too."
        }
    },

    /**
     * "battlePayments:mostPaid,trueOutOfPlay:owner" as sentences; what this page does not know is left out.
     * @param onlyChanged only the rules that are not the usual ones
     */
    rulesOf: function (sent, onlyChanged) {
        var lines = [];
        (sent || "").split(",").forEach(function (rule) {
            var at = rule.indexOf(":"), choices = BigGames.RULES[rule.slice(0, at)], choice = rule.slice(at + 1);
            if (choices && choices[choice] && !(onlyChanged && choice === Object.keys(choices)[0]))
                lines.push(choices[choice]);
        });
        return lines;
    },
    GROUPS: ["Battles", "Force", "Cards"],

    /** The same as html: the rules that are not the usual ones, and all of them by group behind "Show all rules". */
    rulesHtml: function (sent) {
        var list = function (lines) { return "<ul>" + lines.map(function (line) { return "<li>" + line + "</li>"; }).join("") + "</ul>"; };
        var parts = (sent || "").split(","), changed = BigGames.rulesOf(sent, true);
        if (!BigGames.rulesOf(sent).length)
            return "";
        return (changed.length ? list(changed) : "<p>The usual rules.</p>") + "<details><summary>Show all rules</summary>" + BigGames.GROUPS.map(function (group) {
            var lines = BigGames.rulesOf(parts.filter(function (part) { return (BigGames.OPTIONS[part.split(":")[0]] || {}).group === group; }).join(","));
            return lines.length ? "<h4>" + group + "</h4>" + list(lines) : "";
        }).join("") + "</details>";
    }
};

if (typeof module !== "undefined" && module.exports)
    module.exports = BigGames;
