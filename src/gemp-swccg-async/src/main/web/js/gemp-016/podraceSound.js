// The Podrace page's sounds, made in the browser: engines, whoosh, cards, start lights, hits; and the music (audio/podrace).
// Nothing sounds before the player has clicked or pressed a key. Volume and mute are remembered in this browser.
var PodraceSound = (function () {
    // One race begins with the one, the next with the other, and each follows the other
    var TRACKS = ["desert-race", "darbuka-chase"];
    // On the grid the music comes from behind the stands; on the last lap it hurries
    var MOODS = { grid: { gain: 0.65, clear: 700, rate: 1 }, race: { gain: 1.1, clear: 20000, rate: 1 }, last: { gain: 1.2, clear: 20000, rate: 1.07 }, over: { gain: 0.65, clear: 20000, rate: 1 } };

    function PodraceSound() {
        this.volume = 40;
        this.muted = false;
        this.musicOn = true;
        this.ctx = null;
        this.next = 0;
        try {
            var saved = parseInt(window.localStorage.getItem("podraceVolume"), 10);
            if (!isNaN(saved)) this.volume = Math.max(0, Math.min(100, saved));
            this.muted = window.localStorage.getItem("podraceMuted") === "1";
            this.musicOn = window.localStorage.getItem("podraceMusic") !== "0";
        } catch (e) { }
    }

    PodraceSound.prototype.save = function () {
        try {
            window.localStorage.setItem("podraceVolume", String(this.volume));
            window.localStorage.setItem("podraceMuted", this.muted ? "1" : "0");
            window.localStorage.setItem("podraceMusic", this.musicOn ? "1" : "0");
        } catch (e) { }
        this.level();
    };

    PodraceSound.prototype.on = function () { return !this.muted && this.volume > 0; };

    PodraceSound.prototype.level = function () {
        if (this.master)
            this.master.gain.setTargetAtTime(this.on() && !this.quiet ? this.volume / 100 * 0.5 : 0, this.ctx.currentTime, 0.05);
        this.playMusic();
    };

    /** Where the race is: "grid", "race", "last" (lap) or "over". A race begins with its music at the first bar. */
    PodraceSound.prototype.mood = function (mood) {
        if (mood === this.at) return;
        var before = this.at;
        this.at = mood;
        if (this.track && before === "grid" && mood !== "over") this.track.currentTime = 0;
        if (this.track && before === "over") this.startTrack(); // the next race has the other music
        this.playMusic();
    };
    PodraceSound.prototype.startTrack = function () {
        this.track.src = "audio/podrace/" + TRACKS[this.next++ % TRACKS.length] + ".mp3";
        this.track.currentTime = 0;
    };
    /** Loaded when it is first heard, so who has the sound or the music off loads nothing. */
    PodraceSound.prototype.playMusic = function () {
        if (!this.master) return;
        var heard = this.on() && this.musicOn && !this.quiet && !!this.at, c = this.ctx, that = this, mood = MOODS[this.at], t = c.currentTime;
        if (heard && !this.track) {
            try {
                this.track = new Audio();
                this.tune = c.createGain();
                this.tune.gain.value = 0;
                this.clear = c.createBiquadFilter();
                this.clear.type = "lowpass";
                this.clear.frequency.value = mood.clear;
                // through the mixer: a phone may ignore the volume of an audio element
                c.createMediaElementSource(this.track).connect(this.clear);
                this.clear.connect(this.tune);
                this.tune.connect(this.master);
                this.track.addEventListener("ended", function () { that.startTrack(); that.playMusic(); });
                this.startTrack();
            } catch (e) { this.track = null; this.musicOn = false; return; }
        }
        if (!this.track) return;
        if (!heard) { this.track.pause(); return; }
        this.tune.gain.setTargetAtTime(mood.gain, t, 0.5);
        this.clear.frequency.setTargetAtTime(mood.clear, t, 0.25);
        this.track.defaultPlaybackRate = this.track.playbackRate = mood.rate;
        if (this.track.paused) {
            var playing = this.track.play();
            if (playing && playing.catch) playing.catch(function () { });
        }
    };

    /** Quiet while the page is hidden. */
    PodraceSound.prototype.hush = function (quiet) { this.quiet = quiet; this.level(); };

    /** Called on a click or key. */
    PodraceSound.prototype.wake = function () {
        var Context = window.AudioContext || window.webkitAudioContext;
        if (this.ctx) {
            if (this.ctx.state === "suspended") this.ctx.resume();
            return;
        }
        if (!Context) return;
        try {
            var c = this.ctx = new Context();
            this.master = c.createGain();
            this.master.gain.value = 0;
            var limit = c.createDynamicsCompressor();
            this.master.connect(limit);
            limit.connect(c.destination);
            var buffer = this.noise = c.createBuffer(1, c.sampleRate, c.sampleRate), data = buffer.getChannelData(0);
            for (var i = 0; i < data.length; i++) data[i] = Math.random() * 2 - 1;
            // Two engines a little out of tune, with a slow throb, behind a low-pass that opens with speed
            this.filter = c.createBiquadFilter();
            this.filter.type = "lowpass";
            this.filter.frequency.value = 160;
            this.engine = c.createGain();
            this.engine.gain.value = 0;
            this.voices = [46, 69.5].map(function (hz) {
                var o = c.createOscillator();
                o.type = "sawtooth";
                o.frequency.value = hz;
                o.connect(this.filter);
                o.start();
                return { osc: o, hz: hz };
            }, this);
            var throb = c.createOscillator(), depth = c.createGain(), pulse = c.createGain();
            throb.frequency.value = 9;
            depth.gain.value = 0.35;
            pulse.gain.value = 0.65;
            throb.connect(depth);
            depth.connect(pulse.gain);
            throb.start();
            this.filter.connect(pulse);
            pulse.connect(this.engine);
            this.engine.connect(this.master);
            this.level();
        } catch (e) { this.master = null; }
    };

    /** Engine note for a speed from 0 to 1. */
    PodraceSound.prototype.speed = function (v) {
        if (!this.master || Math.abs(v - (this.lastSpeed || 0)) < 0.02) return;
        this.lastSpeed = v;
        var t = this.ctx.currentTime;
        this.engine.gain.setTargetAtTime((0.10 + 0.30 * v) * (this.musicOn ? 0.65 : 1), t, 0.12);
        this.filter.frequency.setTargetAtTime(150 + 1100 * v, t, 0.12);
        this.voices.forEach(function (o) { o.osc.frequency.setTargetAtTime(o.hz * (1 + 1.1 * v), t, 0.15); });
    };

    PodraceSound.prototype.burst = function (type, from, to, seconds, gain, q) {
        if (!this.master || !this.on()) return;
        var c = this.ctx, t = c.currentTime, source = c.createBufferSource(), f = c.createBiquadFilter(), g = c.createGain();
        source.buffer = this.noise;
        source.loop = true;
        f.type = type;
        f.Q.value = q || 1;
        f.frequency.setValueAtTime(from, t);
        f.frequency.exponentialRampToValueAtTime(to, t + seconds);
        g.gain.setValueAtTime(0.0001, t);
        g.gain.exponentialRampToValueAtTime(gain, t + Math.min(0.04, seconds / 3));
        g.gain.exponentialRampToValueAtTime(0.0001, t + seconds);
        source.connect(f);
        f.connect(g);
        g.connect(this.master);
        source.start(t);
        source.stop(t + seconds + 0.05);
    };

    PodraceSound.prototype.tone = function (type, from, to, seconds, gain) {
        if (!this.master || !this.on()) return;
        var c = this.ctx, t = c.currentTime, o = c.createOscillator(), g = c.createGain();
        o.type = type;
        o.frequency.setValueAtTime(from, t);
        o.frequency.exponentialRampToValueAtTime(to, t + seconds);
        g.gain.setValueAtTime(gain, t);
        g.gain.exponentialRampToValueAtTime(0.0001, t + seconds);
        o.connect(g);
        g.connect(this.master);
        o.start(t);
        o.stop(t + seconds + 0.05);
    };

    PodraceSound.prototype.play = function (name) {
        var that = this;
        if (name === "flip") this.burst("highpass", 2600, 5200, 0.09, 0.25);
        else if (name === "tick") this.tone("triangle", 620, 880, 0.09, 0.22);
        else if (name === "whoosh") this.burst("bandpass", 300, 1700, 0.7, 0.5, 0.8);
        else if (name === "light") this.tone("square", 330, 328, 0.22, 0.12);
        else if (name === "go") this.tone("square", 660, 655, 0.55, 0.14);
        else if (name === "repair") { this.tone("triangle", 380, 760, 0.18, 0.2); this.burst("highpass", 4000, 6000, 0.12, 0.12); }
        else if (name === "hit") { this.burst("lowpass", 1800, 90, 0.8, 1); this.tone("sine", 120, 35, 0.6, 0.8); }
        else if (name === "win") [392, 523, 659, 784].forEach(function (hz, i) {
            setTimeout(function () { that.tone("triangle", hz, hz, 0.5, 0.22); }, i * 130);
        });
    };

    return PodraceSound;
})();
