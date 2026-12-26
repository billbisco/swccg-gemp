// The first script of every page that site.py hands out. It runs what the check asks for (over plain HTTP, so it works
// in any browser and needs no developer tools), remembers script errors, and can swallow one tap to learn where the
// page lies on the screen.
(function () {
    if (window !== window.top)
        return;
    var id = String(Date.now()) + Math.random().toString(36).slice(2, 8), done = {}, lab = window.LAB = {errors: [], tap: null, armed: false};
    window.SWCCG_RES_ORIGIN = location.origin; // the card pictures come from the stand-in server too

    function say(what) {
        lab.errors.push(String(what).slice(0, 300));
    }
    window.addEventListener("error", function (e) {
        if (e.message)
            say(e.message + " (" + String(e.filename).split("/").pop() + ":" + e.lineno + ")");
    });
    window.addEventListener("unhandledrejection", function (e) { say("promise: " + (e.reason && e.reason.stack || e.reason)); });
    var error = console.error;
    console.error = function () {
        say("console: " + Array.prototype.map.call(arguments, String).join(" "));
        error.apply(console, arguments);
    };

    ["touchstart", "touchmove", "touchend", "touchcancel", "pointerdown", "pointerup", "mousedown", "mouseup", "click"].forEach(function (kind) {
        window.addEventListener(kind, function (e) {
            if (!lab.armed)
                return;
            e.preventDefault();
            e.stopImmediatePropagation();
            if (kind === "touchstart" || (kind === "pointerdown" && !lab.tap)) {
                var t = e.touches ? e.touches[0] : e;
                lab.tap = [t.clientX, t.clientY];
            }
        }, {capture: true, passive: false});
    });

    // What can be seen of the page, in the numbers of getBoundingClientRect. With the keyboard up Safari may move the whole
    // window; then it tells the same way twice, in scrollY and in visualViewport.offsetTop.
    lab.seen = function () {
        var v = window.visualViewport, whole = Math.abs(window.innerHeight - v.height * (v.scale < 1.01 ? 1 : v.scale)) < 2 && Math.abs(v.offsetTop - window.scrollY) < 2;
        return {left: v.offsetLeft, top: whole ? 0 : v.offsetTop, width: v.width, height: v.height, scale: v.scale};
    };

    function sleep(ms) {
        return new Promise(function (go) { setTimeout(go, ms); });
    }
    lab.sleep = sleep;

    async function run() {
        for (;;) {
            try {
                var asked = await (await fetch("/lab/next?page=" + id + "&at=" + encodeURIComponent(location.pathname + location.search), {cache: "no-store"})).json();
                if (asked.gone)
                    return;
                if (!asked.id || done[asked.id])
                    continue;
                done[asked.id] = true;
                var answer;
                try {
                    answer = {value: await (0, eval)("(" + asked.code + ")").apply(null, asked.with)};
                } catch (e) {
                    answer = {error: String(e && e.stack || e)};
                }
                if (answer.value === undefined && !answer.error)
                    answer.value = null;
                for (var i = 0; i < 5; i++) {
                    try {
                        await fetch("/lab/answer?id=" + asked.id, {method: "POST", body: JSON.stringify(answer)});
                        break;
                    } catch (e) {
                        await sleep(300);
                    }
                }
            } catch (e) {
                await sleep(400); // the browser was in the background, or the page is going away
            }
        }
    }
    window.addEventListener("load", function () { run(); });
})();
