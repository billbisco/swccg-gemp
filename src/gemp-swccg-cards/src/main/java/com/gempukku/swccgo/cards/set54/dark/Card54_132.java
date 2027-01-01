package com.gempukku.swccgo.cards.set54.dark;

import com.gempukku.swccgo.cards.set4.dark.Card4_132;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.StandardEffect;

import java.time.LocalDate;

/**
 * Set: Revised Dagobah
 * Title: Sudden Impact
 * Text state: white-border reprint (as reprinted; docs/legacy-versions.md "Text states")
 * <p>
 * On the Revised reprint the owner chooses to lose 1 Force or to lose the Effect. On the printed and current card
 * (Card4_132) the owner voluntarily cancels it, which is not possible for an Effect that may not be canceled.
 */
public class Card54_132 extends Card4_132 {
    public Card54_132() {
        super();
        setGameText("Deploy on any Effect or Utinni Effect (except those immune to Alter). Once during each of owner's draw phases, if you occupy an asteroid sector, owner must choose to either lose 1 Force or lose that Effect or Utinni Effect. (Immune to Alter.)");
        setTextState(new TextState("4_132", "Revised",
                "Revised Dagobah reprint (Decipher, December 1999)",
                LocalDate.of(1999, 12, 1), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected boolean mayLeaveTable(SwccgGame game, PhysicalCard effect) {
        return true;
    }

    @Override
    protected String getLeaveTableVerb() {
        return "lose";
    }

    @Override
    protected String getLeaveTableChoice() {
        return "Lose";
    }

    @Override
    protected StandardEffect getLeaveTableEffect(Action action, PhysicalCard effect) {
        return new LoseCardFromTableEffect(action, effect);
    }
}
