package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;

/**
 * Set: Set 21
 * Type: Effect
 * Title: I Can't Believe He's Gone (V)
 * Text state: o1 (the pre-release image of 5 March 2023; docs/legacy-versions.md "Text states")
 * <p>
 * As Card221_005o, but 1 may be added to any destiny just drawn during the battle (e.g. a weapon destiny).
 */
public class Card221_005o1 extends Card221_005o {
    public Card221_005o1() {
        super();
        setGameText("If Obi-Wan 'communing,' deploy on table. Once per battle, may activate 1 Force or add 1 to a just drawn destiny. Once per game, if a battle at a Tatooine site just ended, may 'revive' (return to that site from Lost Pile) a Rebel forfeited from that site this turn. [Immune to Alter.]");
        setTextState(new TextState("221_5", "Playtest",
                "PC card image published before release, 5 March 2023",
                LocalDate.of(2023, 3, 5), LocalDate.of(2023, 5, 31)));
    }

    @Override
    protected boolean isDestinyThatMayBeAddedTo(SwccgGame game, EffectResult effectResult) {
        return TriggerConditions.isDestinyJustDrawn(game, effectResult);
    }
}
