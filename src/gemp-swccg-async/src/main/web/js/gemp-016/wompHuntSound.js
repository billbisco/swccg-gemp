// The Womp Hunt page's sounds, made in the browser (no sound files): a T-16 skyhopper, blaster cracks, hits, and chomps.
// Nothing sounds before the player has clicked or pressed a key. Volume and mute are remembered in this browser.
var WompHuntSound = (function () {
    function WompHuntSound() {
        this.volume = 45;
        this.muted = false;
        this.ctx = null;
        this.master = null;
        try {
            var saved = parseInt(window.localStorage.getItem("wompVolume"), 10);
            if (!isNaN(saved)) this.volume = Math.max(0, Math.min(100, saved));
            this.muted = window.localStorage.getItem("wompMuted") === "1";
        } catch (e) { }
    }

    WompHuntSound.prototype.save = function () {
        try {
            window.localStorage.setItem("wompVolume", String(this.volume));
            window.localStorage.setItem("wompMuted", this.muted ? "1" : "0");
        } catch (e) { }
        this.level();
    };

    WompHuntSound.prototype.on = function () { return !this.muted && this.volume > 0; };

    WompHuntSound.prototype.level = function () {
        if (this.track)
            this.track.volume = this.on() && !this.quiet ? Math.max(0.15, this.volume / 100 * 0.7) : 0;
        if (!this.master || !this.ctx) return;
        try {
            this.master.gain.setTargetAtTime(this.on() && !this.quiet ? this.volume / 100 * 0.5 : 0, this.ctx.currentTime, 0.05);
        } catch (e) { }
    };

    /** Quiet while the page is hidden. */
    WompHuntSound.prototype.hush = function (quiet) { this.quiet = quiet; this.level(); };

    /** Called on a click or key. Builds the engine once; later calls only resume a suspended context. */
    WompHuntSound.prototype.wake = function () {
        var Context = window.AudioContext || window.webkitAudioContext;
        if (this.ctx) {
            try {
                if (this.ctx.state === "suspended") this.ctx.resume();
            } catch (e) { }
            return;
        }
        if (!Context) return;
        var c;
        try {
            c = new Context();
            var master = c.createGain();
            master.gain.value = 0;
            var limit = c.createDynamicsCompressor();
            master.connect(limit);
            limit.connect(c.destination);
            var buffer = c.createBuffer(1, c.sampleRate, c.sampleRate), data = buffer.getChannelData(0), i;
            for (i = 0; i < data.length; i++) data[i] = Math.random() * 2 - 1;
            // Two saws around 55 Hz and 82 Hz, with a slow throb, behind a low-pass that opens with the throttle.
            var filter = c.createBiquadFilter();
            filter.type = "lowpass";
            filter.frequency.value = 140;
            var motor = c.createGain();
            motor.gain.value = 0;
            var voices = [55, 82].map(function (hz) {
                var o = c.createOscillator();
                o.type = "sawtooth";
                o.frequency.value = hz;
                o.connect(filter);
                return { osc: o, hz: hz };
            });
            var throb = c.createOscillator(), depth = c.createGain(), pulse = c.createGain();
            throb.frequency.value = 3.4;
            depth.gain.value = 0.35;
            pulse.gain.value = 0.65;
            throb.connect(depth);
            depth.connect(pulse.gain);
            filter.connect(pulse);
            pulse.connect(motor);
            motor.connect(master);
            voices.forEach(function (voice) { voice.osc.start(); });
            throb.start();
            this.ctx = c;
            this.master = master;
            this.noise = buffer;
            this.filter = filter;
            this.motor = motor;
            this.voices = voices;
            this.throb = throb;
            this.level();
        } catch (e) {
            this.master = null;
            this.motor = null;
            this.filter = null;
            this.voices = null;
            this.noise = null;
            this.throb = null;
            this.ctx = null;
            try { if (c && c.close) c.close(); } catch (ignore) { }
        }
    };

    function glide(sound, amount, seconds) {
        if (!sound.master || !sound.motor) return;
        amount = Math.max(0, Math.min(1, amount));
        sound.lastAmount = amount;
        try {
            var t = sound.ctx.currentTime;
            sound.motor.gain.setTargetAtTime((sound.musicOn ? 0.16 : 0.40) * amount, t, seconds);
            sound.filter.frequency.setTargetAtTime(140 + 1400 * amount, t, seconds);
            if (sound.throb) sound.throb.frequency.setTargetAtTime(3.4 + 4.6 * amount, t, seconds);
            sound.voices.forEach(function (voice) {
                voice.osc.frequency.setTargetAtTime(voice.hz * (1 + 0.9 * amount), t, seconds);
            });
        } catch (e) { }
    }

    /** Throttle from 0 to 1. Safe to call often; tiny changes are ignored. */
    WompHuntSound.prototype.engine = function (amount) {
        if (!this.master) return;
        amount = Math.max(0, Math.min(1, +amount || 0));
        if (this.lastAmount != null && Math.abs(amount - this.lastAmount) < 0.02) return;
        glide(this, amount, 0.1);
    };

    /** Parked ships spinning up. */
    WompHuntSound.prototype.spool = function () { glide(this, 0.35, 0.7); };

    /** Flying. */
    WompHuntSound.prototype.roar = function () { glide(this, 0.8, 0.4); };

    /** Rising hum while the heavy cannon charges. Safe to call every frame. */
    WompHuntSound.prototype.chargeTo = function (amount) {
        if (!this.master || !this.on()) return;
        amount = Math.max(0, Math.min(1, +amount || 0));
        try {
            var c = this.ctx, t = c.currentTime;
            if (!this.chargeOsc) {
                var osc = c.createOscillator(), osc2 = c.createOscillator(), gain = c.createGain();
                osc.type = "sawtooth";
                osc2.type = "sine";
                osc.frequency.value = 140;
                osc2.frequency.value = 210;
                gain.gain.value = 0.0001;
                osc.connect(gain);
                osc2.connect(gain);
                gain.connect(this.master);
                osc.start(t);
                osc2.start(t);
                this.chargeOsc = osc;
                this.chargeOsc2 = osc2;
                this.chargeGain = gain;
            }
            this.chargeOsc.frequency.setTargetAtTime(140 + 420 * amount, t, 0.05);
            this.chargeOsc2.frequency.setTargetAtTime(210 + 640 * amount, t, 0.05);
            this.chargeGain.gain.setTargetAtTime(0.04 + 0.10 * amount, t, 0.04);
        } catch (e) { }
    };

    WompHuntSound.prototype.chargeStop = function () {
        if (!this.chargeGain || !this.ctx) return;
        try {
            var t = this.ctx.currentTime;
            this.chargeGain.gain.setTargetAtTime(0.0001, t, 0.03);
            if (this.chargeOsc) this.chargeOsc.stop(t + 0.08);
            if (this.chargeOsc2) this.chargeOsc2.stop(t + 0.08);
        } catch (e) { }
        this.chargeOsc = null;
        this.chargeOsc2 = null;
        this.chargeGain = null;
    };

    /** Heavy cannon: a lower, longer blast than the pneumatic crack. */
    WompHuntSound.prototype.heavy = function () {
        if (!this.master || !this.on()) return;
        try {
            var c = this.ctx, t = c.currentTime;
            var o = c.createOscillator(), o2 = c.createOscillator(), g = c.createGain();
            o.type = "sawtooth";
            o2.type = "square";
            o.frequency.setValueAtTime(240, t);
            o.frequency.exponentialRampToValueAtTime(62, t + 0.28);
            o2.frequency.setValueAtTime(120, t);
            o2.frequency.exponentialRampToValueAtTime(38, t + 0.32);
            g.gain.setValueAtTime(0.0001, t);
            g.gain.exponentialRampToValueAtTime(0.34, t + 0.02);
            g.gain.exponentialRampToValueAtTime(0.0001, t + 0.36);
            o.connect(g);
            o2.connect(g);
            g.connect(this.master);
            o.start(t);
            o2.start(t);
            o.stop(t + 0.38);
            o2.stop(t + 0.38);
            if (this.noise) {
                var source = c.createBufferSource(), f = c.createBiquadFilter(), n = c.createGain();
                source.buffer = this.noise;
                f.type = "bandpass";
                f.frequency.setValueAtTime(900, t);
                f.frequency.exponentialRampToValueAtTime(180, t + 0.22);
                f.Q.value = 0.8;
                n.gain.setValueAtTime(0.0001, t);
                n.gain.exponentialRampToValueAtTime(0.28, t + 0.015);
                n.gain.exponentialRampToValueAtTime(0.0001, t + 0.26);
                source.connect(f);
                f.connect(n);
                n.connect(this.master);
                source.start(t);
                source.stop(t + 0.28);
            }
        } catch (e) { }
    };

    /** A laser bolt: a bright falling tone, not a noise crack. */
    WompHuntSound.prototype.shot = function () {
        if (!this.master || !this.on()) return;
        try {
            var c = this.ctx, t = c.currentTime;
            var o = c.createOscillator(), o2 = c.createOscillator(), g = c.createGain();
            o.type = "square";
            o2.type = "sawtooth";
            o.frequency.setValueAtTime(1480, t);
            o.frequency.exponentialRampToValueAtTime(320, t + 0.09);
            o2.frequency.setValueAtTime(740, t);
            o2.frequency.exponentialRampToValueAtTime(180, t + 0.09);
            g.gain.setValueAtTime(0.22, t);
            g.gain.exponentialRampToValueAtTime(0.0001, t + 0.1);
            o.connect(g);
            o2.connect(g);
            g.connect(this.master);
            o.start(t);
            o2.start(t);
            o.stop(t + 0.12);
            o2.stop(t + 0.12);
        } catch (e) { }
    };

    /** Stone crack when the heavy beam hits a wall or a rock. */
    WompHuntSound.prototype.impact = function () {
        if (!this.master || !this.on()) return;
        try {
            var c = this.ctx, t = c.currentTime;
            var o = c.createOscillator(), g = c.createGain();
            o.type = "triangle";
            o.frequency.setValueAtTime(180, t);
            o.frequency.exponentialRampToValueAtTime(48, t + 0.22);
            g.gain.setValueAtTime(0.0001, t);
            g.gain.exponentialRampToValueAtTime(0.38, t + 0.012);
            g.gain.exponentialRampToValueAtTime(0.0001, t + 0.28);
            o.connect(g);
            g.connect(this.master);
            o.start(t);
            o.stop(t + 0.3);
            if (this.noise) {
                var source = c.createBufferSource(), f = c.createBiquadFilter(), n = c.createGain();
                source.buffer = this.noise;
                f.type = "bandpass";
                f.frequency.setValueAtTime(1400, t);
                f.frequency.exponentialRampToValueAtTime(280, t + 0.18);
                f.Q.value = 0.7;
                n.gain.setValueAtTime(0.0001, t);
                n.gain.exponentialRampToValueAtTime(0.32, t + 0.01);
                n.gain.exponentialRampToValueAtTime(0.0001, t + 0.22);
                source.connect(f);
                f.connect(n);
                n.connect(this.master);
                source.start(t);
                source.stop(t + 0.24);
            }
        } catch (e) { }
    };

    /** A higher tick when a shot lands. */
    WompHuntSound.prototype.hit = function () {
        if (!this.master || !this.on()) return;
        try {
            var c = this.ctx, t = c.currentTime;
            var o = c.createOscillator(), g = c.createGain();
            o.type = "triangle";
            o.frequency.setValueAtTime(2100, t);
            o.frequency.exponentialRampToValueAtTime(1560, t + 0.06);
            g.gain.setValueAtTime(0.26, t);
            g.gain.exponentialRampToValueAtTime(0.0001, t + 0.07);
            o.connect(g);
            g.connect(this.master);
            o.start(t);
            o.stop(t + 0.1);
        } catch (e) { }
    };

    /** A low thud. */
    WompHuntSound.prototype.chomp = function () {
        if (!this.master || !this.on()) return;
        try {
            var c = this.ctx, t = c.currentTime;
            var o = c.createOscillator(), g = c.createGain();
            o.type = "sine";
            o.frequency.setValueAtTime(78, t);
            o.frequency.exponentialRampToValueAtTime(28, t + 0.24);
            g.gain.setValueAtTime(0.75, t);
            g.gain.exponentialRampToValueAtTime(0.0001, t + 0.32);
            o.connect(g);
            g.connect(this.master);
            o.start(t);
            o.stop(t + 0.36);
            if (this.noise) {
                var source = c.createBufferSource(), f = c.createBiquadFilter(), n = c.createGain();
                source.buffer = this.noise;
                source.loop = true;
                f.type = "lowpass";
                f.frequency.setValueAtTime(240, t);
                f.frequency.exponentialRampToValueAtTime(60, t + 0.16);
                n.gain.setValueAtTime(0.0001, t);
                n.gain.exponentialRampToValueAtTime(0.4, t + 0.012);
                n.gain.exponentialRampToValueAtTime(0.0001, t + 0.18);
                source.connect(f);
                f.connect(n);
                n.connect(this.master);
                source.start(t);
                source.stop(t + 0.22);
            }
        } catch (e) { }
    };

    /** Card leaving the deck. */
    WompHuntSound.prototype.flip = function () {
        if (!this.master || !this.on() || !this.noise) return;
        try {
            var c = this.ctx, t = c.currentTime;
            var source = c.createBufferSource(), f = c.createBiquadFilter(), g = c.createGain();
            source.buffer = this.noise;
            f.type = "bandpass";
            f.frequency.setValueAtTime(400, t);
            f.frequency.exponentialRampToValueAtTime(2200, t + 0.16);
            f.Q.value = 0.7;
            g.gain.setValueAtTime(0.0001, t);
            g.gain.exponentialRampToValueAtTime(0.22, t + 0.03);
            g.gain.exponentialRampToValueAtTime(0.0001, t + 0.2);
            source.connect(f);
            f.connect(g);
            g.connect(this.master);
            source.start(t);
            source.stop(t + 0.22);
        } catch (e) { }
    };

    /** A shot that drops a creature. Louder for a boss. */
    WompHuntSound.prototype.kill = function (boss) {
        if (!this.master || !this.on()) return;
        try {
            var c = this.ctx, t = c.currentTime;
            var o = c.createOscillator(), g = c.createGain();
            o.type = "triangle";
            o.frequency.setValueAtTime(boss ? 180 : 240, t);
            o.frequency.exponentialRampToValueAtTime(50, t + 0.22);
            g.gain.setValueAtTime(boss ? 0.4 : 0.28, t);
            g.gain.exponentialRampToValueAtTime(0.0001, t + 0.26);
            o.connect(g);
            g.connect(this.master);
            o.start(t);
            o.stop(t + 0.28);
            this.hit();
        } catch (e) { }
    };

    /** A sour low interval. Being eaten should feel bad. */
    WompHuntSound.prototype.doom = function () {
        if (!this.master || !this.on()) return;
        try {
            var c = this.ctx, t = c.currentTime;
            var a = c.createOscillator(), b = c.createOscillator(), g = c.createGain();
            a.type = "sine";
            b.type = "sine";
            a.frequency.setValueAtTime(98, t);
            b.frequency.setValueAtTime(104, t);
            a.frequency.exponentialRampToValueAtTime(46, t + 0.55);
            b.frequency.exponentialRampToValueAtTime(49, t + 0.55);
            g.gain.setValueAtTime(0.0001, t);
            g.gain.exponentialRampToValueAtTime(0.32, t + 0.04);
            g.gain.exponentialRampToValueAtTime(0.0001, t + 0.7);
            a.connect(g);
            b.connect(g);
            g.connect(this.master);
            a.start(t);
            b.start(t);
            a.stop(t + 0.72);
            b.stop(t + 0.72);
        } catch (e) { }
    };

    WompHuntSound.prototype.stopMusic = function () {
        this.musicOn = false;
        if (this.track) {
            try { this.track.pause(); } catch (e) { }
        }
    };

    /** CC0 loops: Desert Loop by iamoneabe for the start, Chase! by Wolfgang_ for Mission 1. */
    WompHuntSound.prototype.music = function (kind) {
        var src = kind === "canyon" ? "audio/womp-canyon.mp3" : "audio/womp-brief.mp3";
        if (!this.track) {
            this.track = new Audio();
            this.track.loop = true;
        }
        if (this.track.getAttribute("data-kind") !== kind) {
            this.track.src = src;
            this.track.setAttribute("data-kind", kind);
        }
        this.musicOn = true;
        this.musicKind = kind;
        this.track.volume = this.on() ? Math.max(0.15, this.volume / 100 * 0.7) : 0;
        try { this.track.play(); } catch (e) { }
        this.level();
    };

    /** Comic squeak when a rat goes down. */
    WompHuntSound.prototype.squeak = function () {
        if (!this.master || !this.on()) return;
        try {
            var c = this.ctx, t = c.currentTime;
            var o = c.createOscillator(), g = c.createGain();
            var start = 720 + Math.random() * 480;
            o.type = "square";
            o.frequency.setValueAtTime(start, t);
            o.frequency.exponentialRampToValueAtTime(start * 1.7, t + 0.05);
            o.frequency.exponentialRampToValueAtTime(180, t + 0.16);
            g.gain.setValueAtTime(0.0001, t);
            g.gain.exponentialRampToValueAtTime(0.16, t + 0.015);
            g.gain.exponentialRampToValueAtTime(0.0001, t + 0.18);
            o.connect(g);
            g.connect(this.master);
            o.start(t);
            o.stop(t + 0.2);
        } catch (e) { }
    };

    return WompHuntSound;
})();
