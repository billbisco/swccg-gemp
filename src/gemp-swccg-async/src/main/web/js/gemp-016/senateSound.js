// The Senate page's sounds, made in the browser (no sound files but the music): the murmur of the chamber, which grows with the rancor,
// the gavel, applause, boos, and a roar. Nothing sounds before the player has clicked or pressed a key.
var SenateSound = (function () {
    /** How loud the music is beside the other sounds, and the rest between two times, in milliseconds. */
    var MUSIC_LEVEL = 0.3, MUSIC_REST = 20000;

    function SenateSound() {
        this.volume = 35;
        this.muted = false;
        this.musicOff = false;
        this.ctx = null;
        this.loud = 0;
        try {
            var saved = parseInt(window.localStorage.getItem("senateVolume"), 10);
            if (!isNaN(saved)) this.volume = Math.max(0, Math.min(100, saved));
            this.muted = window.localStorage.getItem("senateMuted") === "1";
            this.musicOff = window.localStorage.getItem("senateMusic") === "0";
        } catch (e) { }
    }
    var S = SenateSound.prototype;

    S.save = function () {
        try {
            window.localStorage.setItem("senateVolume", String(this.volume));
            window.localStorage.setItem("senateMuted", this.muted ? "1" : "0");
            window.localStorage.setItem("senateMusic", this.musicOff ? "0" : "1");
        } catch (e) { }
        this.level();
    };
    S.on = function () { return !this.muted && this.volume > 0; };
    S.level = function () {
        if (this.master)
            this.master.gain.setTargetAtTime(this.on() && !this.quiet ? this.volume / 100 * 0.6 : 0, this.ctx.currentTime, 0.05);
        this.playMusic();
    };

    /** The music of the page: softly under the murmur, with a rest before it starts again. It begins with the first click. */
    S.music = function (src) { this.musicSrc = src; };
    S.playMusic = function () {
        var that = this;
        if (!this.master || !this.musicSrc) return;
        if (!this.track) {
            this.track = new Audio(this.musicSrc);
            // through the mixer: a phone may ignore the volume of an audio element
            var gain = this.ctx.createGain();
            gain.gain.value = MUSIC_LEVEL;
            this.ctx.createMediaElementSource(this.track).connect(gain);
            gain.connect(this.master);
            this.track.addEventListener("ended", function () {
                that.resting = setTimeout(function () { that.resting = null; that.playMusic(); }, MUSIC_REST);
            });
        }
        if (this.musicOff || !this.on() || this.quiet) this.track.pause();
        else if (this.track.paused && !this.resting) {
            var playing = this.track.play();
            if (playing && playing.catch) playing.catch(function () { });
        }
    };
    /** Quiet while the page is hidden. */
    S.hush = function (quiet) { this.quiet = quiet; this.level(); };

    /** Called on a click or key. */
    S.wake = function () {
        var Context = window.AudioContext || window.webkitAudioContext;
        if (this.ctx) {
            if (this.ctx.state === "suspended") this.ctx.resume();
            return;
        }
        if (!Context) return;
        try {
            var c = this.ctx = new Context(), i;
            this.master = c.createGain();
            this.master.gain.value = 0;
            var limit = c.createDynamicsCompressor();
            this.master.connect(limit);
            limit.connect(c.destination);
            var buffer = this.noise = c.createBuffer(1, c.sampleRate * 3, c.sampleRate), data = buffer.getChannelData(0);
            for (i = 0; i < data.length; i++) data[i] = Math.random() * 2 - 1;
            // A murmur: noise in the range of voices, swelling at three slow rates so that it never sounds like wind
            this.crowd = c.createGain();
            this.crowd.gain.value = 0;
            this.crowd.connect(this.master);
            var that = this;
            [[310, 0.31, 5], [520, 0.47, 6], [840, 0.73, 7]].forEach(function (v, k) {
                var source = c.createBufferSource(), band = c.createBiquadFilter(), gain = c.createGain(), slow = c.createOscillator(), depth = c.createGain();
                source.buffer = buffer;
                source.loop = true;
                source.playbackRate.value = 0.8 + 0.17 * k;
                band.type = "bandpass";
                band.frequency.value = v[0];
                band.Q.value = v[2];
                gain.gain.value = 0.8;
                slow.frequency.value = v[1] * 4;
                depth.gain.value = 0.45;
                slow.connect(depth);
                depth.connect(gain.gain);
                source.connect(band);
                band.connect(gain);
                gain.connect(that.crowd);
                source.start();
                slow.start();
            });
            this.level();
            this.murmur(this.loud);
        } catch (e) { this.master = null; }
    };

    /** How loud the chamber is, from 0 to 1. */
    S.murmur = function (loud) {
        this.loud = loud;
        if (this.master) this.crowd.gain.setTargetAtTime(0.05 + 0.75 * loud * loud, this.ctx.currentTime, 0.4);
    };

    S.burst = function (at, length, hz, q, level, type) {
        var c = this.ctx, source = c.createBufferSource(), filter = c.createBiquadFilter(), gain = c.createGain();
        source.buffer = this.noise;
        filter.type = type || "bandpass";
        filter.frequency.value = hz;
        filter.Q.value = q;
        gain.gain.setValueAtTime(0.0001, at);
        gain.gain.exponentialRampToValueAtTime(level, at + Math.min(0.02, length / 4));
        gain.gain.exponentialRampToValueAtTime(0.0001, at + length);
        source.connect(filter);
        filter.connect(gain);
        gain.connect(this.master);
        source.start(at, Math.random() * 2);
        source.stop(at + length + 0.05);
        return filter;
    };
    S.tone = function (at, length, from, to, level, type) {
        var c = this.ctx, o = c.createOscillator(), gain = c.createGain();
        o.type = type || "sine";
        o.frequency.setValueAtTime(from, at);
        o.frequency.exponentialRampToValueAtTime(to, at + length);
        gain.gain.setValueAtTime(0.0001, at);
        gain.gain.exponentialRampToValueAtTime(level, at + 0.012);
        gain.gain.exponentialRampToValueAtTime(0.0001, at + length);
        o.connect(gain);
        gain.connect(this.master);
        o.start(at);
        o.stop(at + length + 0.05);
    };

    S.play = function (name) {
        if (!this.master || !this.on() || this.quiet) return;
        var t = this.ctx.currentTime + 0.01, i;
        switch (name) {
            case "tick": this.tone(t, 0.05, 1300, 900, 0.12, "triangle"); break;
            case "card": this.burst(t, 0.12, 2600, 0.8, 0.25); break;
            case "step": this.burst(t, 0.25, 500, 1, 0.2); this.tone(t, 0.3, 180, 320, 0.08); break;
            case "gavel":
                for (i = 0; i < 3; i++) { this.tone(t + i * 0.24, 0.12, 330, 120, 0.7, "triangle"); this.burst(t + i * 0.24, 0.06, 1900, 1.2, 0.5); }
                break;
            case "applause":
                for (i = 0; i < 70; i++) this.burst(t + Math.random() * 1.5, 0.05, 1100 + Math.random() * 1500, 1.4, 0.05 + 0.08 * Math.random());
                break;
            case "boo":
                for (i = 0; i < 6; i++) this.tone(t + i * 0.03, 0.9, 190 + 14 * i, 120 + 9 * i, 0.05, "sawtooth");
                break;
            case "gasp": this.burst(t, 0.5, 1500, 0.9, 0.22); break;
            case "thunder": this.tone(t, 0.5, 90, 45, 0.5); this.burst(t, 0.45, 300, 0.7, 0.35); break;
            case "roar": {
                var rough = this.burst(t, 2.3, 260, 1.3, 1.1);
                rough.frequency.exponentialRampToValueAtTime(110, t + 2.2);
                for (i = 0; i < 4; i++) this.tone(t + i * 0.02, 2.1, 105 + 7 * i, 48 + 3 * i, 0.22, "sawtooth");
                this.burst(t + 0.1, 1.8, 900, 0.8, 0.3);
                break;
            }
            case "win": [392, 494, 587, 784].forEach(function (hz, k) { this.tone(t + k * 0.14, 0.6, hz, hz, 0.16, "triangle"); }, this); break;
            case "lose": [392, 349, 311, 233].forEach(function (hz, k) { this.tone(t + k * 0.2, 0.6, hz, hz * 0.98, 0.16, "triangle"); }, this); break;
        }
    };
    return SenateSound;
})();
