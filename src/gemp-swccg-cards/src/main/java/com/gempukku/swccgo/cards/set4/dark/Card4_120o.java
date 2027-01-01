package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Dagobah
 * Title: Failure At The Cave
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed it targets an apprentice anywhere. Decipher's Glossary Supplement (29 January 2002) added "on
 * Dagobah" (the current card, Card4_120).
 */
public class Card4_120o extends Card4_120 {
    public Card4_120o() {
        super();
        setGameText("Deploy on Dagobah: Cave. Target an apprentice. All Jedi Test game text is suspended. If target present during any battle phase, opponent draws destiny. If destiny < 4, you retrieve 2 Force (also, if destiny = 0, target is lost). Otherwise, Utinni Effect canceled.");
        setTextState(new TextState("4_120", "Printed",
                "Dagobah printing (Decipher, April 1997)",
                LocalDate.of(1997, 4, 1), LocalDate.of(2002, 1, 29)));
    }

    @Override
    protected Filter getGameTextValidUtinniEffectTargetFilter(String playerId, SwccgGame game, PhysicalCard self, PhysicalCard deployTarget, TargetId targetId) {
        return Filters.apprentice;
    }
}
