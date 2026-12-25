package com.gempukku.swccgo.cards.set1109.light;

import com.gempukku.swccgo.cards.effects.CancelWeaponTargetingEffect;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.Effect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Title: Corellian Retort (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * USED protects any Corellian, also an opponent's; the just lost character is taken into hand, not retrieved.
 */
public class Card1109_004o extends Card1109_004 {
    public Card1109_004o() {
        super();
        setGameText("USED: Cancel an attempt to target a Corellian (or starship piloted by a Corellian) with a weapon. LOST: Take a just lost Corellian (or character of ability < 4) into hand.");
        setTextState(new TextState("1109_4", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalBeforeActions(final String playerId, SwccgGame game, final Effect effect, final PhysicalCard self) {
        Filter corellianOrStarshipPilotedByCorellian = Filters.or(
                Filters.Corellian,
                Filters.and(Filters.starship, Filters.hasPiloting(self, Filters.Corellian)));

        // Check condition(s)
        if (TriggerConditions.isTargetedByWeapon(game, effect, corellianOrStarshipPilotedByCorellian, Filters.weapon)) {

            final PlayInterruptAction action = new PlayInterruptAction(game, self, CardSubtype.USED);
            action.setText("Cancel weapon targeting");
            // Allow response(s)
            action.allowResponses(
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            // Perform result(s)
                            action.appendEffect(
                                    new CancelWeaponTargetingEffect(action));
                        }
                    }
            );
            return Collections.singletonList(action);
        }
        return null;
    }
}
