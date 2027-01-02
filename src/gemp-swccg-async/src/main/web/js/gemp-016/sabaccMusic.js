/*
 * The music of the sabacc tables: one song, a button and a slider. How loud it is, and whether it is on, is kept in this
 * browser for every sabacc table. A browser that lets nothing play before the first click gets it with that click.
 */
var SabaccMusic = (function () {
    var SPEAKER_ON = "<svg width='18' height='18' viewBox='0 0 24 24' aria-hidden='true'><path fill='currentColor' d='M4 9h4l5-4v14l-5-4H4z'/>"
        + "<path fill='none' stroke='currentColor' stroke-width='2' stroke-linecap='round' d='M16 9a4 4 0 0 1 0 6M18.5 6.5a7.5 7.5 0 0 1 0 11'/></svg>";
    var SPEAKER_OFF = "<svg width='18' height='18' viewBox='0 0 24 24' aria-hidden='true'><path fill='currentColor' d='M4 9h4l5-4v14l-5-4H4z'/>"
        + "<path fill='none' stroke='currentColor' stroke-width='2' stroke-linecap='round' d='M16.5 9.5l5 5M21.5 9.5l-5 5'/></svg>";

    /** Starts the music and wires its controls: box holds .sb-music-btn and .sb-volume. Gives the audio and its level (0 to 100). */
    function start(box) {
        var button = box.find(".sb-music-btn");
        var slider = box.find(".sb-volume");
        var audio = new Audio("audio/sabacc-song.m4a");
        audio.loop = true;
        var volume = 100, muted = false;
        try {
            var saved = window.localStorage.getItem("sabaccVolume");
            if (saved !== null && !isNaN(parseInt(saved, 10)))
                volume = Math.max(0, Math.min(100, parseInt(saved, 10)));
            muted = window.localStorage.getItem("sabaccMuted") === "1" || (saved === null && window.localStorage.getItem("sabaccMusic") === "off");
        } catch (e) { }
        var save = function () {
            try {
                window.localStorage.setItem("sabaccVolume", String(volume));
                window.localStorage.setItem("sabaccMuted", muted ? "1" : "0");
            } catch (err) { }
        };
        var level = function () { return muted ? 0 : volume; };
        var waitingForClick = false;
        var show = function () {
            var on = level() > 0;
            box.toggleClass("sb-music-off", !on);
            button.html(on ? SPEAKER_ON : SPEAKER_OFF)
                .attr("aria-label", on ? "Mute the music" : "Play the music")
                .attr("title", on ? (audio.paused ? "Music: click anywhere to start" : "Music: " + volume + "%") : "Music: off");
            slider.val(level());
        };
        var play = function () {
            audio.volume = level() / 100;
            if (level() === 0) {
                audio.pause();
                show();
                return;
            }
            var p = audio.play();
            if (p && p.then)
                p.then(show, function () {
                    show();
                    if (waitingForClick)
                        return;
                    waitingForClick = true;
                    $(document).one("click keydown", function () {
                        waitingForClick = false;
                        if (level() > 0 && audio.paused)
                            audio.play().then(show, show);
                    });
                });
            show();
        };
        button.bind("click", function (e) {
            e.stopPropagation();
            if (level() > 0)
                muted = true;
            else {
                muted = false;
                if (volume === 0)
                    volume = 100;
            }
            save();
            play();
        });
        slider.bind("input change", function (e) {
            e.stopPropagation();
            volume = parseInt(slider.val(), 10) || 0;
            muted = false;
            save();
            play();
        });
        slider.bind("click", function (e) { e.stopPropagation(); });
        play();
        return { audio: audio, level: level };
    }

    return { start: start };
})();

if (typeof module !== "undefined")
    module.exports = SabaccMusic;
