/**
 * Simple graphics, for a slow device or for eyes that do not like movement. It changes looks only: every card, picture,
 * number and sign stays, for as long as before. Things jump to their place instead of moving there, foil does not
 * shimmer, and there are no soft shadows. Both tables follow it; the choice is kept with the new table's settings.
 */
const SimpleGraphics = {
    on: false,

    /** What the browser asks for ("reduce motion" in the computer's or the phone's settings), until the player chooses. */
    wanted: () => typeof window !== "undefined" && !!window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches === true,

    use: function (on) {
        $("body").toggleClass("simple-graphics", on);
        if (SimpleGraphics.on === on)
            return;
        SimpleGraphics.on = on;
        $(".foilOverlay img").attr("src", Card.getFoilOverlaySrc());
    },

    /**
     * Every movement of the classic table goes through here (the run of jQuery's Tween). The first step goes to the end at
     * once and the others do nothing; what follows still waits its time. What fades away stays whole until then, so it is
     * seen as long.
     */
    install: function (fx) {
        const run = fx.prototype.run;
        fx.prototype.run = function (done) {
            if (!SimpleGraphics.on || done >= 1)
                return run.call(this, done);
            if (this.jumped)
                return this;
            this.jumped = true;
            const leaves = this.end < this.start && (this.prop === "opacity" || this.end === 0);
            return run.call(this, leaves ? 0 : 1);
        };
    }
};
