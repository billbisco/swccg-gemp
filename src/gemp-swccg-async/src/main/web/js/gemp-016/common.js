var monthNames = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];

function formatToTwoDigits(no) {
    if (no < 10)
        return "0" + no;
    else
        return no;
}

function formatDate(date) {
    return monthNames[date.getMonth()] + " " + date.getDate() + " " + formatToTwoDigits(date.getHours()) + ":" + formatToTwoDigits(date.getMinutes()) + ":" + formatToTwoDigits(date.getSeconds());
}

// One stored unit is one credit, shown with the credit icon.
function creditIconHtml() {
    return "<img class='credit-icon' src='images/icons/credit.svg' alt=' credits' title='Credits'"
        + " style='width:1em;height:1em;vertical-align:-0.15em;margin-left:0.15em'/>";
}

function formatPrice(price) {
    var credits = parseInt(price, 10);
    if (isNaN(credits))
        credits = 0;
    return credits.toLocaleString("en-US") + creditIconHtml();
}

/** "150 credits", "1 credit": for sentences; formatPrice is for prices. */
function creditsText(amount) {
    return Number(amount || 0).toLocaleString("en-US") + (Number(amount) === 1 ? " credit" : " credits");
}

/** What a league or event asks to join. */
function joinPrice(cost) {
    return parseInt(cost, 10) > 0 ? formatPrice(cost) : "Free";
}

/** The amounts of credits that the site pays and asks (resources/credits.json on the server), asked from GET /credits. */
var SiteCredits = {
    /** done(amounts); never called when the server does not answer. */
    ask: function (done) {
        $.ajax({type: "GET", url: GEMP_SERVER + "/credits", cache: false, dataType: "json", timeout: 20000, success: done});
    },

    /** What a game between two people pays, for where a table is made. */
    gameLine: function (amounts) {
        if (!(amounts.game > 0 && amounts.opponentsPerWeek > 0))
            return "";
        var line = "A finished game between two people pays you both " + creditsText(amounts.game) + ", win or lose. Each opponent counts once a week, up to " + amounts.opponentsPerWeek + " a week.";
        if (amounts.opponentsThisWeek >= amounts.opponentsPerWeek)
            return line + " You have had them all this week.";
        return amounts.opponentsThisWeek > 0 ? line + " You have had " + amounts.opponentsThisWeek + " this week." : line;
    },

    /** Puts the amounts into a page: <span data-credits="weekly"></span>. data-times="opponentsPerWeek" multiplies it by another. */
    fill: function (root) {
        SiteCredits.ask(function (amounts) {
            $("[data-credits]", root).each(function () {
                var amount = amounts[$(this).attr("data-credits")], times = $(this).attr("data-times");
                $(this).text(Number(amount * (times ? amounts[times] : 1)).toLocaleString("en-US"));
            });
        });
    }
};

function getDateString(date) {
    return date.substring(0, 4) + "-" + date.substring(4, 6) + "-" + date.substring(6, 8);
}

function iterObj(obj, func) {
    for (var key in obj) {
        if (obj.hasOwnProperty(key)) {
            func(key, obj[key]);
        }
    }
}

function getUrlParam(param) {
    var search = window.location.search.substring(1);
    if (search.indexOf('&') > -1) {
        var params = search.split('&');
        for (var i = 0; i < params.length; i++) {
            var key_value = params[i].split('=');
            if (key_value[0] == param) return key_value[1];
        }
    } else {
        var params = search.split('=');
        if (params[0] == param) return params[1];
    }
    return null;
}

function getMapSize(map) {
    var size = 0, key;
    for (key in map)
        if (map.hasOwnProperty(key)) size++;
    return size;
}

function loadFromCookie(cookieName, defaultValue) {
    let cookie = $.cookie(cookieName);
    if (cookie === undefined || cookie === null){
        saveToCookie(cookieName, defaultValue);
        return defaultValue;
    } else {
        return cookie;
    }
}

function saveToCookie(cookieName, value) {
    $.cookie(cookieName, value, { expires: 365 });
}

function onTouchDevice() {
    return 'ontouchstart' in document.documentElement;
}

/**
 * From a game to the Game Hall. The hall that opened this window is usually still there: it comes to the front and this window
 * closes, because a second hall would shut out the first one. Otherwise the hall opens here.
 */
function goToHall() {
    try {
        var hall = window.opener;
        if (hall != null && !hall.closed && /\/hall\.html$/.test(hall.location.pathname)) {
            hall.focus();
            window.close();
        }
    } catch (e) { /* the window that opened this one shows another site now */ }
    if (!window.closed)
        location.href = GEMP_UI_ROOT + "hall.html";
}

/**
 * "Copy link", the same everywhere: a button that copies the full address of a page, and says so. Where the browser does not allow that, the address is
 * shown to be copied by hand. The posted link then shows a title and a text (docs/share-links.md).
 * page: such as "decks.html?deck=t12", or a full address from the root of the site
 */
function copyLinkButton(page) {
    var said = $("<span class='copy-link-said' role='status'></span>");
    return $("<span class='copy-link'></span>").append($("<button type='button'>Copy link</button>").bind("click", function () {
        var link = location.origin + (page.charAt(0) === "/" ? page : GEMP_UI_ROOT + page);
        var byHand = function () {
            said.empty().append($("<input type='text' readonly aria-label='Link to copy'>").val(link)).children("input").focus().select();
        };
        if (navigator.clipboard && navigator.clipboard.writeText)
            navigator.clipboard.writeText(link).then(function () { said.text("Link copied."); }, byHand);
        else
            byHand();
        return false;
    }), " ", said);
}

/**
 * The address of the page of one event, or of a player's or one game of it, for anybody (docs/event-page.md).
 * id: of a tournament, "league-" and the code of a league, or "lr3" for the Players Championship and the Challenger League, which have a page of their own.
 */
function eventPageUrl(id, player, game) {
    var league = /^lr(\d+)$/.exec(id), more = "";
    if (league && game)
        return GEMP_UI_ROOT + "includes/league-game.html?pairing=" + encodeURIComponent(game);
    if (player)
        more += "&player=" + encodeURIComponent(player);
    if (game)
        more += "&game=" + encodeURIComponent(game);
    return GEMP_UI_ROOT + (league ? "includes/league.html?event=" + league[1] : "event.html?event=" + encodeURIComponent(id)) + more;
}

/* The Play pause banner: new games are stopped, and the restart time is shown. */
if (typeof window !== "undefined") (function (root) {
    function apply(notice) {
        var paused = notice && notice.paused;
        var text = paused ? (notice.message || "") : "";
        var banner = document.getElementById("pauseBanner");
        if (banner) {
            banner.textContent = text;
            banner.style.display = paused ? "" : "none";
        }
        document.body.classList.toggle("play-paused", !!paused);
        if (paused) {
            $(".play-submit-button, .play-choice-button, #playNowButton, .join-table-button").each(function () {
                try { $(this).button("disable"); } catch (e) { $(this).prop("disabled", true); }
            });
        }
    }

    function pollGame() {
        if (!window.GEMP_SERVER)
            return;
        $.getJSON(GEMP_SERVER + "/deploy/notice", apply).always(function () {
            setTimeout(pollGame, 10000);
        });
    }

    root.PauseNotice = {apply: apply, pollGame: pollGame};
})(window);
