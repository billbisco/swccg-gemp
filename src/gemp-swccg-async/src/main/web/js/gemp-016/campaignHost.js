// The campaign host (ticket 1849): a campaign's page stays loaded and runs each single game inside itself, in a
// full-screen frame, so there is no page load, no new tab and no break in the music between the story, the map and a
// game. It knows nothing about any one game or campaign: the Sabacc campaign uses it now, and an overworld map that
// starts full games (game.html) is meant to use it the same way (ticket 92).
//
// The campaign's page:
//   var game = CampaignHost.play({
//       page: "sabacc.html", gameId: id, params: {campaign: 1},     // the frame's address
//       cover: "images/…",         // a picture shown until the game is (left out: the map stays in sight)
//       hold: true,                // load it out of sight now; game.show() brings it on (preloading)
//       back: true,                // the browser's Back leaves the game for the map
//       onReady: function () {},   // it is on the screen
//       onFinished: function (result, done) {}   // over (or left: result null). The game's last picture stays until
//   });                                          // done() is called, once the page has put what comes next behind it
//   CampaignHost.setMusic({play: function (src) {}, stop: function () {}});   // the page's own player: see "music"
// One game at a time: play() lets go of the one before. A finished one may be followed by play() instead of done(): its
// last picture then stays until the next game is on the screen.
//
// The messages (postMessage, same origin, each is {campaignHost: 1, type: …}):
//   game → host   "ready"      the game is drawn and may be shown. Without it the frame is shown READY_WITHIN ms after
//                              its page has loaded, so a page that never says it still works
//                 "finished"   {result: {…}} the game is over; any plain object, handed on to onFinished
//                 "music"      {src, playing} the track the game wants (the host plays it: one player for everything)
//                 "wake"       the player clicked or typed: the browser allows sound from now on
//   host → game   "enter"      the game is on the screen now: start its timers, its voices, its opening scene
//
// The game's page loads this file too and uses CampaignHost.game (below): hosted, ready(), finish(result),
// whenShown(what), and Audio, which stands in for the browser's Audio for the music. The host adds hosted=1 to the
// frame's address; opened by itself, a page is not hosted and works as it always did.
//
// What game.html will need (its file budget is full, so into a file it loads already): with hosted=1 in its address and
// window.parent !== window, post "ready" after the first draw of the table, post "finished" with {winner, reason} in
// place of its "back to the Hall" when the game ends, and leave its music to the host. On the server, call
// SwccgGameMediator.setCampaignPage("<the campaign's page>") before the game starts, so the Hall does not announce it.
var CampaignHost = (function () {
    var READY_WITHIN = 8000;   // after the frame's page has loaded
    var LOAD_WITHIN = 25000;   // for the page itself
    var DONE_WITHIN = 10000;   // for the page to put the next thing up after a game
    var FADE = 600;            // as in campaignHost.css

    function post(target, type, more) {
        var message = { campaignHost: 1, type: type };
        for (var key in more || {})
            message[key] = more[key];
        target.postMessage(message, window.location.origin);
    }

    function read(event, source) {
        var data = event.data;
        return event.origin === window.location.origin && event.source === source && data && data.campaignHost === 1 ? data : null;
    }

    function fileOf(path) {
        return String(path).split(/[?#]/)[0].split("/").pop();
    }

    // ==== the campaign's page

    var current = null;
    var fadeLast = null;       // takes away the last picture of the game before
    var music = null;
    var coverEl = null;
    var coverTimer = null;

    function add(tag, cls) {
        var el = document.createElement(tag);
        el.className = cls;
        document.body.appendChild(el);
        return el;
    }

    /** Hides the page behind a picture (or plain black) until uncover(): at once, or fading in over the map. */
    function cover(image, softly) {
        clearTimeout(coverTimer);
        if (!coverEl)
            coverEl = add("div", "ch-cover");
        if (image)
            coverEl.style.backgroundImage = "url('" + image + "')";
        if (softly && coverEl.className === "ch-cover") {
            coverEl.offsetWidth; // so that the change below is a transition
            coverEl.className = "ch-cover ch-cover-soft";
        } else {
            coverEl.className = "ch-cover ch-cover-on";
        }
    }

    function uncover() {
        if (!coverEl)
            return;
        var el = coverEl;
        el.className = "ch-cover";
        clearTimeout(coverTimer);
        coverTimer = setTimeout(function () {
            if (el.parentNode)
                el.parentNode.removeChild(el);
            if (coverEl === el)
                coverEl = null;
        }, FADE);
    }

    /** While a game is on, the page behind it takes no keys (Tab would walk into it). */
    function pageAsleep(asleep, frame) {
        var all = document.body.children;
        for (var i = 0; i < all.length; i++) {
            if (all[i] === frame)
                continue;
            if (asleep)
                all[i].setAttribute("inert", "");
            else
                all[i].removeAttribute("inert");
        }
        document.body.classList.toggle("ch-playing", asleep);
        if (typeof ViewMode !== "undefined")
            ViewMode.pause(asleep);  // the game has its own view switch (#1962)
    }

    function play(opts) {
        if (current && !current.isOver())
            current.remove();
        var game = { gameId: opts.gameId, shown: false };
        var ready = false, wanted = !opts.hold, over = false, gone = false, timers = [];
        var backTo = document.activeElement;
        var lastMusic = null;
        var address = opts.page + "?gameId=" + encodeURIComponent(opts.gameId) + "&hosted=1";
        for (var key in opts.params || {})
            if (opts.params[key] != null)
                address += "&" + key + "=" + encodeURIComponent(opts.params[key]);
        // The address is set before the frame joins the page: a later change would add a step to the browser's Back
        var frame = document.createElement("iframe");
        frame.className = "ch-frame";
        frame.title = opts.title || "Game";
        frame.setAttribute("allow", "autoplay; fullscreen");
        frame.setAttribute("aria-hidden", "true");
        frame.src = address;
        if (wanted && opts.cover)
            cover(opts.cover, true);

        function later(what, ms) {
            timers.push(setTimeout(what, ms));
        }

        function playMusic() {
            if (!music || !lastMusic || !game.shown)
                return;
            if (lastMusic.playing)
                music.play(lastMusic.src);
            else
                music.stop();
        }

        function enter() {
            if (game.shown || gone || over || !ready || !wanted)
                return;
            game.shown = true;
            frame.className = "ch-frame ch-frame-on";
            frame.removeAttribute("aria-hidden");
            pageAsleep(true, frame);
            if (opts.back && !(window.history.state && window.history.state.campaignGame))
                window.history.pushState({ campaignGame: true }, "");
            frame.contentWindow.focus();
            post(frame.contentWindow, "enter");
            playMusic();
            var before = fadeLast;
            later(function () {
                uncover();
                if (before)
                    before();
            }, FADE);
            if (opts.onReady)
                opts.onReady();
        }

        function isReady() {
            if (ready)
                return;
            ready = true;
            enter();
        }

        function finished(result) {
            if (over || gone)
                return;
            if (!wanted) {
                game.remove(); // never shown: show() finds it gone, and the page asks its server again
                return;
            }
            over = true;
            pageAsleep(false, frame);
            // the last picture lies over everything while the page puts up what comes next, then fades
            frame.className += " ch-frame-over";
            var done = function () {
                if (gone || frame.className.indexOf("ch-frame-out") >= 0)
                    return;
                if (fadeLast === done)
                    fadeLast = null;
                frame.className += " ch-frame-out";
                if (current === game) {
                    uncover();
                    window.focus();
                }
                if (backTo && backTo.focus && document.body.contains(backTo) && document.activeElement === frame)
                    backTo.focus();
                later(function () { game.remove(); }, FADE);
            };
            fadeLast = done;
            later(done, DONE_WITHIN);
            if (opts.onFinished)
                opts.onFinished(result === undefined ? null : result, done);
            else
                done();
        }

        function heard(event) {
            var message = read(event, frame.contentWindow);
            if (!message)
                return;
            if (message.type === "ready") {
                // a frame that loaded itself again ("Play here instead") is told again that it is on the screen
                if (game.shown)
                    post(frame.contentWindow, "enter");
                isReady();
            } else if (message.type === "finished") {
                finished(message.result);
            } else if (message.type === "music") {
                lastMusic = message;
                if (!over)
                    playMusic();
            } else if (message.type === "wake") {
                playMusic();
            }
        }

        frame.addEventListener("load", function () {
            if (over || gone)
                return;
            var where;
            try {
                where = frame.contentWindow.location;
                where = where.href;
            } catch (e) {
                where = null; // the browser's own error page
            }
            if (where && fileOf(where) === fileOf(opts.page)) {
                later(isReady, READY_WITHIN);
                return;
            }
            // Not the game: a link back to this page is a game left, any other page takes the whole window
            if (where && fileOf(where) !== fileOf(window.location.href) && where !== "about:blank")
                window.location.href = where;
            else
                finished(null);
        });
        later(function () {
            if (!ready)
                finished(null);
        }, LOAD_WITHIN);

        /** Brings a game that was loaded out of sight onto the screen, as soon as it is ready. */
        game.show = function (image) {
            wanted = true;
            if (!game.shown && !over && (image || opts.cover))
                cover(image || opts.cover);
            enter();
        };
        /** Leaves the game (the browser's Back): it goes on running on the server. */
        game.leave = function () { finished(null); };
        game.isOver = function () { return over || gone; };
        /** Takes the game away at once: its polling and its sounds stop with its page. */
        game.remove = function () {
            if (gone)
                return;
            gone = true;
            for (var i = 0; i < timers.length; i++)
                clearTimeout(timers[i]);
            window.removeEventListener("message", heard);
            if (!over && game.shown)
                pageAsleep(false, frame);
            if (frame.parentNode)
                frame.parentNode.removeChild(frame);
            if (current === game)
                current = null;
        };

        window.addEventListener("message", heard);
        document.body.appendChild(frame);
        current = game;
        return game;
    }

    window.addEventListener("popstate", function () {
        if (current && current.shown && !current.isOver())
            current.leave();
    });

    // ==== the game's page

    var hosted = window.parent !== window && /[?&]hosted=1(&|$)/.test(window.location.search);
    var onScreen = !hosted, waiting = [];

    /** In place of the browser's Audio for a game's music: the host plays it. Only what music needs. */
    function HostedAudio(src) {
        this.src = src || "";
        this.volume = 1;
        this.loop = false;
        this.paused = true;
    }
    HostedAudio.prototype.play = function () {
        this.paused = false;
        HostedAudio.last = this.src;
        post(window.parent, "music", { src: this.src, playing: true });
        return Promise.resolve();
    };
    HostedAudio.prototype.pause = function () {
        this.paused = true;
        HostedAudio.last = this.src;
        post(window.parent, "music", { src: this.src, playing: false });
    };

    var game = {
        hosted: hosted,
        Audio: hosted ? HostedAudio : window.Audio,
        ready: function () {
            if (hosted)
                post(window.parent, "ready");
        },
        finish: function (result) {
            post(window.parent, "finished", { result: result || null });
        },
        /** The player changed the volume or the mute, which this browser keeps for every page: the host looks again. */
        musicLevelChanged: function () {
            if (hosted && HostedAudio.last)
                post(window.parent, "music", { src: HostedAudio.last, playing: true });
        },
        isShown: function () { return onScreen; },
        /** Runs it once the player sees the game: at once when it isn't hosted. */
        whenShown: function (what) {
            if (onScreen)
                what();
            else
                waiting.push(what);
        }
    };

    if (hosted) {
        window.addEventListener("message", function (event) {
            var message = read(event, window.parent);
            if (!message || message.type !== "enter" || onScreen)
                return;
            onScreen = true;
            window.focus();
            for (var i = 0; i < waiting.length; i++)
                waiting[i]();
            waiting = [];
        });
        var wake = function () {
            window.removeEventListener("click", wake, true);
            window.removeEventListener("keydown", wake, true);
            post(window.parent, "wake");
        };
        window.addEventListener("click", wake, true);
        window.addEventListener("keydown", wake, true);
    }

    return {
        play: play,
        current: function () { return current; },
        cover: cover,
        uncover: uncover,
        setMusic: function (player) { music = player; },
        game: game
    };
})();
