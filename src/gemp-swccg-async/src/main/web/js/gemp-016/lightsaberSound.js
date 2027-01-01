// The Lightsaber Combat page's sounds, made in the browser (no sound files): the hum of two blades, swings, clashes,
// lightning, hits, cards. Nothing sounds before the player has clicked or pressed a key. Volume and mute are remembered.
var LightsaberSound = (function () {
    function LightsaberSound() {
        this.volume = 35;
        this.muted = false;
        this.ctx = null;
        this.blades = 0;
        try {
            var saved = parseInt(window.localStorage.getItem("lightsaberVolume"), 10);
            if (!isNaN(saved)) this.volume = Math.max(0, Math.min(100, saved));
            this.muted = window.localStorage.getItem("lightsaberMuted") === "1";
        } catch (e) { }
    }
    var S = LightsaberSound.prototype;

    S.save = function () {
        try {
            window.localStorage.setItem("lightsaberVolume", String(this.volume));
            window.localStorage.setItem("lightsaberMuted", this.muted ? "1" : "0");
        } catch (e) { }
        this.level();
    };
    S.on = function () { return !this.muted && this.volume > 0; };
    S.level = function () {
        if (this.master)
            this.master.gain.setTargetAtTime(this.on() && !this.quiet ? this.volume / 100 * 0.5 : 0, this.ctx.currentTime, 0.05);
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
            var buffer = this.noise = c.createBuffer(1, c.sampleRate, c.sampleRate), data = buffer.getChannelData(0);
            for (i = 0; i < data.length; i++) data[i] = Math.random() * 2 - 1;
            // Two blades: each a pair of low notes that beat against each other, behind a low-pass that opens under strain
            this.filter = c.createBiquadFilter();
            this.filter.type = "lowpass";
            this.filter.frequency.value = 260;
            this.hum = c.createGain();
            this.hum.gain.value = 0;
            this.voices = [[92, "sawtooth"], [93.4, "sawtooth"], [118, "triangle"], [119.1, "triangle"]].map(function (v) {
                var o = c.createOscillator();
                o.type = v[1];
                o.frequency.value = v[0];
                o.connect(this.filter);
                o.start();
                return { osc: o, hz: v[0] };
            }, this);
            this.filter.connect(this.hum);
            this.hum.connect(this.master);
            this.level();
            this.strain(this.blades, this.tension || 0);
        } catch (e) { this.master = null; }
    };

    /** The hum: how many blades are lit, and how hard they press on each other (0 to 1). */
    S.strain = function (blades, tension) {
        this.blades = blades;
        this.tension = tension;
        if (!this.master) return;
        var t = this.ctx.currentTime;
        this.hum.gain.setTargetAtTime(blades ? 0.035 + 0.02 * blades + 0.07 * tension : 0, t, 0.2);
        this.filter.frequency.setTargetAtTime(240 + 700 * tension, t, 0.15);
        this.voices.forEach(function (v) { v.osc.frequency.setTargetAtTime(v.hz * (1 + 0.16 * tension), t, 0.12); });
    };
    /** A blade moving fast bends its hum. */
    S.bend = function () {
        if (!this.master) return;
        var t = this.ctx.currentTime, tension = this.tension || 0;
        this.voices.forEach(function (v) {
            v.osc.frequency.setTargetAtTime(v.hz * 1.55, t, 0.05);
            v.osc.frequency.setTargetAtTime(v.hz * (1 + 0.16 * tension), t + 0.2, 0.12);
        });
    };

    S.burst = function (type, from, to, seconds, gain, q, late) {
        if (!this.master || !this.on()) return;
        var c = this.ctx, t = c.currentTime + (late || 0), source = c.createBufferSource(), f = c.createBiquadFilter(), g = c.createGain();
        source.buffer = this.noise;
        source.loop = true;
        f.type = type;
        f.Q.value = q || 1;
        f.frequency.setValueAtTime(from, t);
        f.frequency.exponentialRampToValueAtTime(to, t + seconds);
        g.gain.setValueAtTime(0.0001, t);
        g.gain.exponentialRampToValueAtTime(gain, t + Math.min(0.03, seconds / 3));
        g.gain.exponentialRampToValueAtTime(0.0001, t + seconds);
        source.connect(f);
        f.connect(g);
        g.connect(this.master);
        source.start(t);
        source.stop(t + seconds + 0.05);
    };
    S.tone = function (type, from, to, seconds, gain, late) {
        if (!this.master || !this.on()) return;
        var c = this.ctx, t = c.currentTime + (late || 0), o = c.createOscillator(), g = c.createGain();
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

    S.play = function (name) {
        var that = this, i;
        if (name === "flip") this.burst("highpass", 2600, 5200, 0.09, 0.22);
        else if (name === "tick") this.tone("triangle", 520, 700, 0.08, 0.18);
        else if (name === "ignite") { this.burst("bandpass", 300, 3200, 0.35, 0.45, 1.2); this.tone("sawtooth", 60, 190, 0.4, 0.12); }
        else if (name === "off") this.tone("sawtooth", 190, 50, 0.4, 0.12);
        else if (name === "swing") { this.bend(); this.burst("bandpass", 260, 900, 0.32, 0.4, 1.4); this.tone("sawtooth", 110, 190, 0.28, 0.09); }
        else if (name === "clash") { this.burst("highpass", 1400, 5200, 0.22, 0.5); this.tone("square", 900, 210, 0.2, 0.09); this.burst("bandpass", 2400, 700, 0.5, 0.28, 2); }
        else if (name === "lightning")
            for (i = 0; i < 7; i++) this.burst("bandpass", 1200 + Math.random() * 3000, 500, 0.05 + Math.random() * 0.09, 0.45, 2.5, i * 0.07 + Math.random() * 0.04);
        else if (name === "hit") { this.burst("lowpass", 2400, 90, 0.6, 0.9); this.tone("sine", 150, 40, 0.5, 0.7); this.burst("highpass", 2000, 6000, 0.3, 0.3); }
        else if (name === "final") { this.play("hit"); this.tone("sine", 80, 28, 1.6, 0.8); this.burst("lowpass", 900, 60, 1.6, 0.6); }
        else if (name === "cut") { this.burst("highpass", 5200, 1500, 0.18, 0.42); this.tone("sawtooth", 420, 90, 0.2, 0.1); }
        else if (name === "sweep") { this.burst("bandpass", 240, 1500, 0.7, 0.45, 0.9); this.bend(); }
        else if (name === "charge") { this.tone("sine", 90, 420, 0.42, 0.3); this.burst("bandpass", 200, 2600, 0.4, 0.3, 3); }
        // a feint: a blade that whips past, a beat of nothing, and a bright ping
        else if (name === "feint") { this.burst("bandpass", 900, 4200, 0.16, 0.45, 2.2); this.tone("sawtooth", 260, 90, 0.18, 0.1); this.tone("triangle", 1320, 1310, 0.5, 0.2, 0.17); this.tone("sine", 1980, 1970, 0.42, 0.1, 0.17); }
        else if (name === "drive") { this.play("clash"); this.tone("sine", 170, 45, 0.35, 0.55); }
        else if (name === "win" || name === "lose") (name === "win" ? [294, 392, 440, 587] : [294, 277, 220, 147]).forEach(function (hz, k) { that.tone("triangle", hz, hz, 0.7, 0.18, 0.15 * k); });
    };

    return LightsaberSound;
})();
