// Scenes for the Sabacc campaign's playable prologue (swccg-guild/work#1802; Bill, 25 Dec 2026). Data-driven: a scene
// is a list of beats from prologue.json, played one after another over the whole screen. A beat may have:
//   bg          a background (a path, or "card:<blueprintId>" for a card's picture)
//   transition  how the background arrives: "cut" (default), "fade", "transform" (a red flash and a shake: Lando
//               turning to the Dark side), "eyelid" (black, opening from the middle, like waking up), "flash"
//   speaker, portrait, text    a line of dialogue. The portrait is the speaker's picture (the art cut out of the card,
//               never the card itself: Bill, 25 Dec 2026), shown large in the middle with the dialogue box below it.
//               It stays on screen, dimmed, while the player answers, until someone else speaks or the place changes
//   cast        up to 3 people side by side: [{name, portrait}, …]; the one named as speaker is lit, the others
//               dimmed (the Dark Side Lobot and two troopers walking you to the landing platform)
//   stake       {image, label, credits}: something slides onto the table and a credits counter fills
//   travel      {from, to, label}: the first picture shrinks away, the second grows in; or a chain,
//               {steps: [{image, zoom: "in"|"out", hold}], label}: each picture in turn, zooming in (growing from
//               small) or out (starting big and shrinking) — Cloud City, the cloud sectors, Bespin shrinking away,
//               then Tatooine growing
//   effect      "shake" or "flash" on top of the rest
//   music       a track to switch to (path); the volume and mute are the table's (kept in this browser)
//   hold        milliseconds to wait, then go on without a click
// A beat with text waits for a click (or Enter/Space); one without text goes on by itself once its animation ends.
// "{ship}" (or any {name} in opts.vars) in a beat's text or caption is replaced (the ship's fixed name).
// Skip (always shown when the page allows it) leaves the whole prologue.
var SabaccScenes = (function () {
    var VOLUME_KEY = "sabaccVolume", MUTED_KEY = "sabaccMuted";

    function resolve(src) {
        if (!src)
            return null;
        src = String(src);
        if (src.indexOf("card:") === 0) {
            var id = src.substring(5);
            if (typeof Card !== "undefined" && Card.getImageUrl) {
                return Card.getImageUrl(id) || null;
            }
            return null;
        }
        return src;
    }

    // A track that isn't there yet (the prologue's CC0 music before it's added) or a blocked autoplay plays silence
    function quiet(p) {
        if (p && p.catch)
            p.catch(function () { /* silence */ });
    }

    // ---- music: one track at a time, at the volume the tables use
    var Music = {
        audio: null,
        src: null,
        level: function () {
            var volume = 100, muted = false;
            try {
                var saved = window.localStorage.getItem(VOLUME_KEY);
                if (saved !== null && !isNaN(parseInt(saved, 10)))
                    volume = Math.max(0, Math.min(100, parseInt(saved, 10)));
                muted = window.localStorage.getItem(MUTED_KEY) === "1";
            } catch (e) { /* storage off */ }
            return muted ? 0 : volume;
        },
        play: function (src) {
            if (!src)
                return;
            if (!this.audio) {
                this.audio = new Audio();
                this.audio.loop = true;
            }
            if (this.src !== src) {
                this.src = src;
                this.audio.src = src;
            }
            this.audio.volume = this.level() / 100;
            if (this.level() === 0) {
                this.audio.pause();
                return;
            }
            var audio = this.audio;
            var p = audio.play();
            if (p && p.then)
                p.then(null, function () {
                    // the browser waits for a click before it plays sound
                    $(document).one("click keydown", function () { if (Music.level() > 0) quiet(audio.play()); });
                });
        },
        toggle: function () {
            var on = this.level() > 0;
            try {
                window.localStorage.setItem(MUTED_KEY, on ? "1" : "0");
                if (!on && window.localStorage.getItem(VOLUME_KEY) === "0")
                    window.localStorage.setItem(VOLUME_KEY, "100");
            } catch (e) { /* storage off */ }
            if (this.audio) {
                this.audio.volume = this.level() / 100;
                if (this.level() === 0)
                    this.audio.pause();
                else if (this.src)
                    quiet(this.audio.play());
            }
            return this.level() > 0;
        },
        stop: function () {
            if (this.audio)
                this.audio.pause();
        }
    };

    function fill(text, vars) {
        if (text == null)
            return text;
        return String(text).replace(/\{(\w+)\}/g, function (all, key) {
            return vars && vars[key] != null ? String(vars[key]) : all;
        });
    }

    function el(tag, cls) {
        return $("<" + tag + "></" + tag + ">").addClass(cls || "");
    }

    /**
     * Plays a scene. opts: onDone() when the last beat is over; onBeat(at, count) as each starts; onSkip() for the Skip button (left out: no Skip);
     * skipLabel; music (a track to start with).
     */
    function play(scene, opts) {
        opts = opts || {};
        var beats = (scene && scene.beats) || [];
        var root = el("div", "ss-overlay").attr("role", "dialog").attr("aria-modal", "true");
        var bgA = el("div", "ss-bg ss-bg-on"), bgB = el("div", "ss-bg");
        var flash = el("div", "ss-flash"), lids = el("div", "ss-lids").append(el("div", "ss-lid ss-lid-top")).append(el("div", "ss-lid ss-lid-bottom"));
        var stage = el("div", "ss-stage");
        var castRow = el("div", "ss-cast");
        var vars = opts.vars || {};
        var dialog = el("div", "ss-dialog").hide();
        var who = el("div", "ss-who"), text = el("div", "ss-text");
        dialog.append(el("div", "ss-words").append(who).append(text)).append(el("div", "ss-next").text("Next \u203a"));
        var top = el("div", "ss-top");
        var sound = $("<button type='button' class='ss-sound'></button>");
        var paint = function () { sound.text(Music.level() > 0 ? "Sound on" : "Sound off"); };
        paint();
        sound.bind("click", function (e) { e.stopPropagation(); Music.toggle(); paint(); });
        top.append(sound);
        if (opts.onSkip) {
            var skip = $("<button type='button' class='ss-skip'></button>").text(opts.skipLabel || "Skip prologue");
            skip.bind("click", function (e) {
                e.stopPropagation();
                finish(true);
            });
            top.append(skip);
        }
        root.append(bgA).append(bgB).append(castRow).append(stage).append(flash).append(lids).append(dialog).append(top);
        $("body").append(root).addClass("ss-playing");
        if (opts.music || scene.music)
            Music.play(scene.music || opts.music);

        var at = -1, waiting = false, timer = null, done = false;
        var front = bgA, back = bgB;

        function finish(skipped) {
            if (done)
                return;
            done = true;
            clearTimeout(timer);
            $(document).unbind("keydown.ss");
            root.addClass("ss-out");
            setTimeout(function () {
                root.remove();
                $("body").removeClass("ss-playing");
            }, 450);
            if (skipped && opts.onSkip)
                opts.onSkip();
            else if (!skipped && opts.onDone)
                opts.onDone();
        }

        function setBg(src, transition) {
            var url = resolve(src);
            if (!url)
                return 0;
            var css = "url('" + url + "')";
            if (transition === "fade") {
                back.css("background-image", css).addClass("ss-bg-on");
                front.removeClass("ss-bg-on");
                var t = front; front = back; back = t;
                return 900;
            }
            if (transition === "transform") {
                root.addClass("ss-shake");
                flash.removeClass("ss-flash-red").addClass("ss-flash-red");
                setTimeout(function () { front.css("background-image", css); }, 260);
                setTimeout(function () { root.removeClass("ss-shake"); flash.removeClass("ss-flash-red"); }, 1100);
                return 1200;
            }
            if (transition === "eyelid") {
                front.css("background-image", css);
                lids.removeClass("ss-lids-open").addClass("ss-lids-shut");
                setTimeout(function () { lids.removeClass("ss-lids-shut").addClass("ss-lids-open"); }, 450);
                return 2200;
            }
            if (transition === "flash") {
                flash.removeClass("ss-flash-white").addClass("ss-flash-white");
                setTimeout(function () { front.css("background-image", css); }, 150);
                setTimeout(function () { flash.removeClass("ss-flash-white"); }, 700);
                return 700;
            }
            front.css("background-image", css);
            return 0;
        }

        // who stands on screen now: [{name, portrait}], and which of them is speaking
        var people = [];

        function showPeople(now, speaker) {
            var same = now.length === people.length && now.every(function (p, i) { return p.name === people[i].name; });
            if (!same) {
                castRow.empty();
                $.each(now, function () {
                    castRow.append(el("div", "ss-person").append(el("div", "ss-person-art")).append(el("div", "ss-person-name")));
                });
            }
            people = now;
            castRow.attr("data-people", now.length);
            root.toggleClass("ss-has-people", now.length > 0);
            castRow.children().each(function (i) {
                var url = resolve(now[i].portrait);
                $(this).toggleClass("ss-person-dim", now[i].name !== speaker && !(now.length > 1 && !speaker))
                    .find(".ss-person-art").css("background-image", url ? "url('" + url + "')" : "none");
                $(this).find(".ss-person-name").text(fill(now[i].name || "", vars));
            });
        }

        function peopleFor(beat) {
            if (beat.cast)
                return beat.cast.slice(0, 3);
            var here = beat.cast === null || beat.bg || beat.stake || beat.travel ? [] : people;
            if (!beat.speaker || !beat.portrait)
                return here;
            var known = false;
            here = here.map(function (p) {
                if (p.name !== beat.speaker)
                    return p;
                known = true;
                return { name: p.name, portrait: beat.portrait };
            });
            return known ? here : [{ name: beat.speaker, portrait: beat.portrait }];
        }

        function showStake(stake) {
            var box = el("div", "ss-stake");
            var url = resolve(stake.image);
            if (url)
                box.append(el("div", "ss-stake-art").append($("<img alt=''>").attr("src", url)));
            if (stake.label)
                box.append(el("div", "ss-caption").text(fill(stake.label, vars)));
            var counter = el("div", "ss-credits").text("+0");
            box.append(counter);
            stage.append(box);
            var total = parseInt(stake.credits, 10) || 0, start = null, length = 1600;
            function tick(now) {
                if (done)
                    return;
                if (start === null)
                    start = now;
                var share = Math.min(1, (now - start) / length);
                counter.text("+" + Math.round(total * share).toLocaleString("en-US") + " credits");
                if (share < 1)
                    window.requestAnimationFrame(tick);
            }
            setTimeout(function () { window.requestAnimationFrame(tick); }, 700);
            return 2400;
        }

        function showTravelChain(travel) {
            var steps = travel.steps || [], t = 50;
            $.each(steps, function (i, step) {
                var url = resolve(step.image);
                var zoomIn = step.zoom === "in";
                var pic = el("div", "ss-travel ss-chain " + (zoomIn ? "ss-chain-in" : "ss-chain-out"));
                if (url)
                    pic.css("background-image", "url('" + url + "')");
                stage.append(pic);
                var hold = parseInt(step.hold, 10) || 1500;
                setTimeout(function () { pic.addClass("ss-chain-go"); }, t);
                // each picture gives way to the next as it finishes
                if (i < steps.length - 1)
                    setTimeout(function () { pic.addClass("ss-chain-gone"); }, t + hold);
                t += hold;
            });
            if (travel.label)
                stage.append(el("div", "ss-travel-label").text(fill(travel.label, vars)));
            return t + 400;
        }

        function showTravel(travel) {
            if (travel.steps)
                return showTravelChain(travel);
            var from = resolve(travel.from), to = resolve(travel.to);
            var a = el("div", "ss-travel ss-travel-from"), b = el("div", "ss-travel ss-travel-to");
            if (from)
                a.css("background-image", "url('" + from + "')");
            if (to)
                b.css("background-image", "url('" + to + "')");
            stage.append(a).append(b);
            if (travel.label)
                stage.append(el("div", "ss-travel-label").text(travel.label));
            setTimeout(function () { a.addClass("ss-travel-go"); }, 50);
            setTimeout(function () { b.addClass("ss-travel-go"); }, 1500);
            return 3200;
        }

        function next() {
            if (done)
                return;
            clearTimeout(timer);
            waiting = false;
            at++;
            if (at >= beats.length) {
                finish(false);
                return;
            }
            var beat = beats[at] || {};
            if (opts.onBeat)
                opts.onBeat(at, beats.length);
            stage.empty();
            if (beat.music)
                Music.play(beat.music);
            var wait = 0;
            if (beat.bg)
                wait = Math.max(wait, setBg(beat.bg, beat.transition || "cut"));
            if (beat.effect === "shake") {
                root.removeClass("ss-shake");
                setTimeout(function () { root.addClass("ss-shake"); }, 10);
                setTimeout(function () { root.removeClass("ss-shake"); }, 800);
            } else if (beat.effect === "flash") {
                flash.addClass("ss-flash-white");
                setTimeout(function () { flash.removeClass("ss-flash-white"); }, 600);
            }
            if (beat.stake)
                wait = Math.max(wait, showStake(beat.stake));
            if (beat.travel)
                wait = Math.max(wait, showTravel(beat.travel));
            showPeople(peopleFor(beat), beat.speaker);
            if (beat.text) {
                who.toggle(!!beat.speaker).text(beat.speaker || "");
                text.text(fill(beat.text, vars));
                dialog.toggleClass("ss-narration", !beat.speaker).show()
                    .removeClass("ss-in");
                setTimeout(function () { dialog.addClass("ss-in"); }, 20);
            } else {
                dialog.hide();
            }
            if (beat.hold)
                timer = setTimeout(next, Math.max(wait, parseInt(beat.hold, 10)));
            else if (!beat.text)
                timer = setTimeout(next, wait || 1200);
            else
                waiting = true;
        }

        root.bind("click", function () {
            if (waiting)
                next();
        });
        $(document).bind("keydown.ss", function (e) {
            if (waiting && (e.which === 13 || e.which === 32 || e.which === 39)) {
                e.preventDefault();
                next();
            }
        });
        next();
        return { finish: finish };
    }

    return { play: play, music: Music, resolve: resolve, fill: fill };
})();
