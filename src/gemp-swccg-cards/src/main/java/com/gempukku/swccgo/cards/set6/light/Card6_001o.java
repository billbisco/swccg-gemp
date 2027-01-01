package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;

import java.time.LocalDate;

/**
 * Set: Jabba's Palace
 * Title: 8D8
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed, there is no "once during each of your turns": 8D8 may draw destiny any number of times during your turn.
 */
public class Card6_001o extends Card6_001 {
    public Card6_001o() {
        super();
        setGameText("May cancel Torture, Aiiii! Aaa! Agggggggggg! or Sonic Bombardment targeting a character at same site. If with any imprisoned captives during your turn, may draw destiny; if destiny > 3, randomly select one captive there to be released.");
        setTextState(new TextState("6_1", "Printed",
                "Jabba's Palace printing (Decipher, 29 April 1998)",
                LocalDate.of(1998, 4, 29), LocalDate.of(2002, 1, 29)));
    }

    @Override
    protected boolean isReleaseAvailable(SwccgGame game, PhysicalCard self, String playerId, int gameTextSourceCardId, GameTextActionId gameTextActionId) {
        return GameConditions.isDuringYourTurn(game, playerId);
    }

    @Override
    protected void appendReleaseUsageLimit(TopLevelGameTextAction action) {
        // As printed: no once per turn limit
    }
}
