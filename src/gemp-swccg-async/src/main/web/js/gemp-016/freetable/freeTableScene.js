/**
 * The 3D table's picture (table/table3dScene.js) for a table where everybody moves the cards (#2017): a long table, the
 * camera at one seat of several, and cards that go with the mouse at once.
 */
import {Table3dScene} from "../table/table3dScene.js";

export class FreeTableScene extends Table3dScene {
    /** Everybody lays their cards as they like. */
    nudge() {
        return 0;
    }

    show(plan, settings) {
        this.place0 = settings.place || null;
        super.show(plan, settings);
    }

    /** What somebody else drags comes in steps: it goes evenly from one to the next. */
    glide(card, from, to, now, high) {
        super.glide(card, from, to, now, high);
        if (card.item && card.held) {
            card.move.time = 150;
            card.move.high = 0;
        }
    }

    dress(card, item, first) {
        card.held = item.held;
        super.dress(card, item, first);
    }

    /** What I drag myself is where my mouse is, without a way to go. spots: id -> {x, z} on the screen's table. */
    carry(spots) {
        spots.forEach((at, id) => {
            const card = this.cards.get(id);
            if (!card) return;
            card.move = null;
            card.at.x = card.to.x = card.item.x = at.x;
            card.at.z = card.to.z = card.item.z = at.z;
        });
        this.request();
    }

    /** My seat looks at my place and the one across; for somebody who watches, at everything. */
    table() {
        const p = this.plan, all = {x0: -p.width / 2 + .3, x1: p.width / 2 - .3, z0: -p.depth / 2 + .1, z1: p.depth / 2 - .1, high: .1};
        return this.place0 === null ? all : {x0: Math.max(all.x0, this.place0 - 8.6), x1: Math.min(all.x1, this.place0 + 8.6), z0: all.z0, z1: all.z1, high: .1};
    }

    all() {
        const at = this.place0;
        this.place0 = null;
        const box = this.table();
        this.place0 = at;
        return box;
    }

    home(jump) {
        super.home(jump);
        this.most = Math.max(this.most, this.fitting(this.all(), Table3dScene.TILT.seat, 0).far * 1.15);
    }

    preset(name) {
        if (name === "all") {
            this.own = true;
            // a long table is seen from beside its end, so that it goes across the whole screen and not in a thin line
            const box = this.all(), long = (box.x1 - box.x0) / (box.z1 - box.z0), wide = this.width / Math.max(200, this.height - this.insets.bottom - this.insets.top);
            if (long < wide * 1.5) return this.fly(this.fitting(box, .45, 0));
            const insets = this.insets;
            this.insets = Object.assign({}, insets, {left: Math.max(insets.left, this.width > 760 ? 100 : 0)}); // beside the buttons
            this.fly(this.fitting(box, .8, long > wide * 2 ? .5 : .35));
            this.insets = insets;
        } else
            super.preset(name);
    }

    /** To somebody's place. x: its middle; near: at my side of the table. */
    visitSeat(x, near) {
        this.own = true;
        const half = this.plan.depth / 2;
        this.fly(this.fitting({x0: x - 8.6, x1: x + 8.6, z0: near ? .9 : -half, z1: near ? half : -.9, high: .1}, .4, 0, 5));
    }

    /** Without my cards on their way, which hide what is under them. */
    pickBut(x, y, not) {
        if (!not || !not.size) return this.pick(x, y);
        const kept = this.cards;
        this.cards = new Map(Array.from(kept).filter(([id]) => !not.has(id)));
        const found = this.pick(x, y);
        this.cards = kept;
        return found;
    }

    /** The cards whose middle is inside a frame on the canvas. */
    inside(x0, y0, x1, y1) {
        const found = [];
        this.cards.forEach((card, id) => {
            const at = this.spot(card.item.x, card.item.y + card.item.thick, card.item.z);
            if (at.seen && at.x >= Math.min(x0, x1) && at.x <= Math.max(x0, x1) && at.y >= Math.min(y0, y1) && at.y <= Math.max(y0, y1)) found.push(id);
        });
        return found;
    }
}
