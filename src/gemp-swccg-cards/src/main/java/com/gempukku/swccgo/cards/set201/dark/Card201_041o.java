package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.MoveCardToFollowEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 1
 * Text state: 201_41o (docs/legacy-versions.md "Text states")
 * <p>
 * Stalker (V) as first published: may follow every opponent's starship that just moved from here (no once per game limit).
 */
public class Card201_041o extends Card201_041 {
    public Card201_041o() {
        setGameText("May add 6 pilots, 8 passengers, 2 vehicles and 4 TIEs. Permanent pilot provides ability of 1. If opponent's starship just moved from here, Stalker may follow it as a regular move (if within range).");
        setTextState(new TextState("201_41", "Printed",
                "PC card image uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 1 released 27 March 2015",
                LocalDate.of(2015, 3, 27), LocalDate.of(2021, 3, 18)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (TriggerConditions.movedFromLocation(game, effectResult, Filters.and(Filters.opponents(self), Filters.starship), Filters.here(self))) {
            MovedResult movedResult = (MovedResult) effectResult;
            Filter toLocation = Filters.sameLocation(movedResult.getMovedTo());
            if (Filters.movableToFollow(playerId, false, toLocation).accepts(game, self)) {
                PhysicalCard starshipMoved = movedResult.getMovedCards().iterator().next();

                final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, GameTextActionId.STALKER_FOLLOW_STARSHIP);
                action.setText("Follow " + GameUtils.getFullName(starshipMoved));
                action.setActionMsg("Follow " + GameUtils.getCardLink(starshipMoved) + " as a regular move");
                // Perform result(s)
                action.appendEffect(
                        new MoveCardToFollowEffect(action, playerId, self, false, toLocation));
                return Collections.singletonList(action);
            }
        }
        return null;
    }
}
