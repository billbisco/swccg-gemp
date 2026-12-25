package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.List;

/**
 * Set: Set 8
 * Text state: 208_25o_BACK (docs/legacy-versions.md "Text states")
 * <p>
 * He Will Bring Balance as first published: the stacked card is face up, and no re-circulating after Luke wins a battle.
 */
public class Card208_025o_BACK extends Card208_025o2_BACK {
    public Card208_025o_BACK() {
        super();
        setTextState(new TextState("208_25_BACK", "Printed",
                "PC card images uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 8 released 30 November 2017",
                LocalDate.of(2017, 11, 30), LocalDate.of(2021, 3, 14)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(String playerId, SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        // The 0 side does not yet say "If Luke just won a battle, may re-circulate and shuffle Reserve Deck"
        return null;
    }
}
