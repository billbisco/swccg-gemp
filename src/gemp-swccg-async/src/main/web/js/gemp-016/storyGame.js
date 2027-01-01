// A story campaign's game on game.html, inside the campaign's page (campaignHost.js, docs/story-campaign.md). Loaded by
// gameTab.js only when the page is hosted, so that other games load nothing more. It tells the host when the table is
// drawn and when the player is done with it, shows what people say, and the way out.
(function () {
    var said = [], showing = false, over = false;

    function post(type, more) {
        var message = { campaignHost: 1, type: type };
        for (var key in more || {})
            message[key] = more[key];
        window.parent.postMessage(message, window.location.origin);
    }

    /** One line at a time, beside the table: it covers nothing that has to be clicked, and takes no clicks itself. */
    function sayNext() {
        if (showing || !said.length)
            return;
        showing = true;
        var line = said.shift(), box = $("<div class='story-says' role='status'></div>").append($("<b></b>").text(line.who)).append($("<span></span>").text(line.text));
        $("body").append(box);
        setTimeout(function () { box.addClass("story-says-on"); }, 20);
        setTimeout(function () {
            box.removeClass("story-says-on");
            setTimeout(function () {
                box.remove();
                showing = false;
                sayNext();
            }, 300);
        }, Math.max(2600, line.text.length * 65));
    }

    function bar(label, cls, click) {
        return $("<button type='button'></button>").addClass("story-way " + cls).text(label).click(click);
    }

    function finish() {
        post("finished", { result: { over: over } });
    }

    function ended() {
        if (over)
            return;
        over = true;
        $(".story-leave").remove();
        $("body").append(bar("Continue the story", "story-on", finish));
        $(".story-on").focus();
    }

    function start() {
        var ui = window.ui;
        if (!ui || !ui.chatBox) {
            setTimeout(start, 100);
            return;
        }
        var log = ui.logMessage;
        ui.logMessage = function (message) {
            log.apply(this, arguments);
            hear(message);
        };
        // These games have no clock, so none is shown and nothing beeps
        ui.timerAlertsApply = function () { return false; };
        ui.initializeTimerUI();
        // what was said before this file was here: only the ending matters then
        ui.chatBox.chatMessagesDiv.children().each(function () { hear($(this).html(), true); });
        $("body").append(bar("Save and leave", "story-leave", finish));
        var goal = getUrlParam("goal");
        if (goal)
            said.unshift({ who: "Your goal", text: decodeURIComponent(goal) });
        post("ready");
        sayNext();
    }

    function hear(message, before) {
        if (/ is the winner due to: |^Game was cancel/.test(message))
            ended();
        if (before || String(message).indexOf("storyLine") < 0)
            return;
        var line = $("<div></div>").html(message);
        said.push({ who: line.find(".storySpeaker").text().replace(/:$/, ""), text: line.find(".storyText").text() });
        sayNext();
    }

    var css = document.createElement("style");
    css.textContent = ".clock,.nt-clock,.timer-control{display:none!important}"
        + ".story-says{position:fixed;left:50%;top:12px;transform:translate(-50%,-12px);z-index:5000;max-width:min(560px,90vw);box-sizing:border-box;padding:10px 16px;border-radius:8px;"
        + "background:rgba(24,16,9,.95);border:1px solid #d9a95b;color:#f4ead6;font:16px/1.4 Inter,'Segoe UI',Arial,sans-serif;pointer-events:none;opacity:0;transition:opacity .25s,transform .25s}"
        + ".story-says b{color:#ffd75e;margin-right:8px}.story-says-on{opacity:1;transform:translate(-50%,0)}"
        + ".story-way{position:fixed;z-index:5001;font:600 15px Inter,'Segoe UI',Arial,sans-serif;border-radius:8px;cursor:pointer}"
        + ".story-leave{right:8px;top:8px;padding:5px 10px;min-height:32px;background:#3b2a18;color:#f4ead6;border:1px solid #8a6a3e;opacity:.85}"
        + ".story-on{left:50%;bottom:20%;transform:translateX(-50%);padding:14px 26px;font-size:19px;background:#d99a33;color:#1d1206;border:1px solid #f3c36a;box-shadow:0 10px 40px rgba(0,0,0,.6)}"
        + "@media (max-width:720px){.story-leave{top:44px}.story-says{top:84px;width:calc(100vw - 16px);max-width:none}}"
        + "@media (prefers-reduced-motion:reduce){.story-says{transition:none}}";
    document.head.appendChild(css);
    $(start);
})();
