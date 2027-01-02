/*
 * Visitors: people who play the minigames and the Sabacc story without an account (ticket 1988). Everything a
 * page says to them about accounts is here: the button that is always in sight, the card after a game, and the reminder
 * after a boss. None of it ever stands between a visitor and the next game.
 */
var Visitor = {
    KEY: "gempVisitor",
    asked: null,

    /** Whether nobody is signed in here, as far as this browser knew when the page opened. */
    guest: function () {
        try {
            return window.localStorage.getItem(Visitor.KEY) === "1";
        } catch (e) {
            return Visitor.me != null && Visitor.me.guest;
        }
    },

    /** Asks the server who plays here, once a page; a visitor gets a guest id in a cookie. done(who) or done(null). */
    visit: function (done) {
        if (Visitor.asked == null)
            Visitor.asked = $.ajax({ type: "POST", url: GEMP_SERVER + "/guest/visit", dataType: "json", timeout: 20000 });
        Visitor.asked.then(function (who) {
            Visitor.me = who;
            try {
                window.localStorage.setItem(Visitor.KEY, who.guest ? "1" : "0");
            } catch (e) {
                // storage is blocked: this page knows, the next one asks again
            }
            $("body").toggleClass("is-visitor", who.guest === true);
            if (who.guest)
                $(".cp-back").text("\u2039 Minigames");
            if (done)
                done(who);
        }, function () {
            Visitor.asked = null;
            if (done)
                done(null);
        });
    },

    /** swccg.com's sign-up page signs a new account in here and brings the visitor's story along; the Test server has only its start page. */
    accountUrl: function () {
        return GEMP_SERVER.indexOf("/play/") === 0 ? "https://swccg.com/login/signup" : "index.html";
    },

    /** Where "back" leads: the Game Hall needs an account, so a visitor goes to the minigames. */
    hall: function () {
        return Visitor.guest() ? "minigames.html" : "hall.html";
    },

    button: function (text) {
        return $("<a class='visitor-account'></a>").attr("href", Visitor.accountUrl()).text(text || "Create free account");
    },

    /** What each minigame has to do with the card game it comes from (Senate Politics says it on its own page). */
    NEXT: {
        sabacc: "In the full game, sabacc is a card you play in the middle of a battle for Cloud City, and the winner takes a card.",
        podrace: "In the full game the Podrace runs while your armies fight, and you draw race destiny just like this.",
        lightsaber: "In the full game Luke and Vader meet like this too, with a whole war around them.",
        asteroids: "In the full game, asteroids are one corner of a war over whole planets, and you draw asteroid destiny just like this.",
        odds: "In the full game an insert works just like this, but nobody shows you the totals: you keep count of your deck yourself.",
        womphunt: "In the full game creatures prowl the table, and destiny decides their ferocity too."
    },

    /** "You earned Lucky. ..." for what waits for a visitor's account, or null. */
    waiting: function (names) {
        if (!names || !names.length)
            return null;
        var last = names[names.length - 1], more = names.length - 1;
        return "You earned " + last + (more ? " and " + more + (more === 1 ? " other achievement" : " other achievements") : "")
            + ". A free account keeps " + (more ? "them" : "it") + ", and your Sabacc story.";
    },

    /** Somebody has to sign up before they can go on: where to, once they come back to Play with an account. */
    comeBackTo: function (page) {
        try {
            window.localStorage.setItem("gempAfterAccount", JSON.stringify({ page: page, at: Date.now() }));
        } catch (e) {
            // storage is blocked: they find the way from the minigames page
        }
    },

    /** The page kept by comeBackTo within the last hour, once; else null. */
    comingBack: function () {
        try {
            var kept = JSON.parse(window.localStorage.getItem("gempAfterAccount"));
            window.localStorage.removeItem("gempAfterAccount");
            return kept && Date.now() - kept.at < 3600000 && /^(friend|sabacc-full|podrace-eight|freetable)\.html\?code=[A-Z0-9]+$|^freetable\.html$|^friend\.html(\?game=[a-z]+(&many=8)?)?$/.test(kept.page) ? kept.page : null;
        } catch (e) {
            return null;
        }
    },

    /** The end of a game: a visitor's links lead to the minigames, and one card says what an account adds. */
    ending: function (box, game) {
        if (!Visitor.guest())
            return;
        box = $(box);
        box.find("a[href^='hall.html']").each(function () {
            var again = $(this).attr("href").indexOf("?") > 0;
            $(this).attr("href", again && game ? "minigames.html?play=" + game : "minigames.html");
            if (!again)
                $(this).text("More minigames");
        });
        if (box.find(".visitor-card").length)
            return;
        var card = $("<div class='visitor-card'></div>").appendTo(box);
        var next = Visitor.NEXT[game];
        if (next)
            card.append($("<p class='visitor-next'></p>").text(next + " ").append("<a href='guest.html?side=light&amp;bot=ozzel'>Try the full game</a>"));
        var why = $("<p></p>").text("A free account lets you earn achievements, bet credits and play other people.").appendTo(card);
        var button = Visitor.button().appendTo(card);
        // The server has just put away what this game earned
        setTimeout(function () {
            $.ajax({ type: "POST", url: GEMP_SERVER + "/guest/visit", dataType: "json", timeout: 20000, success: function (who) {
                var text = Visitor.waiting(who.earned);
                if (text) {
                    why.text(text);
                    button.text(who.earned.length > 1 ? "Keep them" : "Keep it");
                }
            } });
        }, 1200);
    },

    /** After a boss: go on, or keep the story for good. Going on is the big button. credits: what an account gets for the chapter. */
    afterBoss: function (boss, goOn, credits) {
        var days = Visitor.me && Visitor.me.days || 15;
        var layer = $("<div class='visitor-layer' role='dialog' aria-modal='true' aria-labelledby='visitor-boss'></div>");
        var close = function () {
            layer.remove();
            if (goOn)
                goOn();
        };
        $("<div class='visitor-boss'></div>")
            .append($("<h2 id='visitor-boss'></h2>").text("You broke " + boss + "'s bank"))
            .append($("<button type='button' class='visitor-go'>Continue the story</button>").on("click", close))
            .append($("<div class='visitor-keep'></div>")
                .append("<h3>Want to keep this?</h3>")
                .append($("<p></p>").text("This browser remembers your story for " + days + " days. A free account keeps it for good, on any device" + (credits > 0 ? ", and gets " + credits + " credits for this chapter." : ".")))
                .append(Visitor.button("Save my story")))
            .appendTo(layer);
        $("body").append(layer);
        layer.find(".visitor-go").trigger("focus");
        layer.on("keydown", function (e) {
            if (e.key === "Escape")
                close();
        });
    }
};

if (typeof $ !== "undefined" && typeof document !== "undefined")
    $(function () {
        $("body").toggleClass("is-visitor", Visitor.guest());
        $(".cp-account").attr("href", Visitor.accountUrl());
        Visitor.visit();
        // Any other link to the Hall on a minigame's page
        document.addEventListener("click", function (e) {
            var link = e.target && e.target.closest ? e.target.closest("a[href='hall.html']") : null;
            if (link && Visitor.guest())
                link.setAttribute("href", "minigames.html");
        }, true);
    });

if (typeof module !== "undefined")
    module.exports = Visitor;
