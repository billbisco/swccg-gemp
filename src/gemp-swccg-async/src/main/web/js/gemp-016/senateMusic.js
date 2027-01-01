// The music of the Senate battle page. Nothing sounds before the player has clicked or pressed a key.
var SenateMusic = (function () {
    /** The gain at full volume (the track is a loud one), and the rest between two times, in milliseconds. */
    var LEVEL = 0.3, REST = 20000;

    /** @param rest the silence before it plays again, in milliseconds, if not 20 seconds */
    function SenateMusic(src, rest) {
        this.src = src;
        this.rest = rest != null ? rest : REST;
        this.volume = 35;
        this.muted = false;
        try {
            var saved = parseInt(window.localStorage.getItem("senateVolume"), 10);
            if (!isNaN(saved)) this.volume = Math.max(0, Math.min(100, saved));
            this.muted = window.localStorage.getItem("senateMuted") === "1" || window.localStorage.getItem("senateMusic") === "0";
            window.localStorage.removeItem("senateMusic"); // it had a switch of its own for a day
        } catch (e) { }
    }
    var M = SenateMusic.prototype;

    M.on = function () { return !this.muted && this.volume > 0; };
    M.save = function () {
        try {
            window.localStorage.setItem("senateVolume", String(this.volume));
            window.localStorage.setItem("senateMuted", this.muted ? "1" : "0");
        } catch (e) { }
        this.level();
    };
    /** Quiet while the page is hidden. */
    M.hush = function (quiet) { this.quiet = quiet; this.level(); };

    /** Called on a click or key. */
    M.wake = function () {
        var Context = window.AudioContext || window.webkitAudioContext, that = this;
        if (this.ctx) {
            if (this.ctx.state === "suspended") this.ctx.resume();
            return;
        }
        if (!Context) return;
        try {
            // through a mixer: a phone may ignore the volume of an audio element
            this.ctx = new Context();
            this.gain = this.ctx.createGain();
            this.gain.gain.value = 0;
            this.gain.connect(this.ctx.destination);
            this.track = new Audio(this.src);
            this.ctx.createMediaElementSource(this.track).connect(this.gain);
            this.track.addEventListener("ended", function () {
                that.resting = setTimeout(function () { that.resting = null; that.level(); }, that.rest);
            });
            this.level();
        } catch (e) { this.track = null; }
    };
    M.level = function () {
        if (!this.track) return;
        this.gain.gain.setTargetAtTime(this.volume / 100 * LEVEL, this.ctx.currentTime, 0.05);
        if (!this.on() || this.quiet) this.track.pause();
        else if (this.track.paused && !this.resting) {
            var playing = this.track.play();
            if (playing && playing.catch) playing.catch(function () { });
        }
    };
    return SenateMusic;
})();
