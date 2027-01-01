package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.AddBattleDestinyEffect;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.Effect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 3
 * Text state: 203_18o (docs/legacy-versions.md "Text states")
 * <p>
 * The Force Is Strong With This One (V) as first published: only a padawan or a Skywalker of ability < 6, only against a
 * Dark Jedi.
 */
public class Card203_018o extends Card203_018 {
    public Card203_018o() {
        setGameText("If your padawan or Skywalker of ability < 6 is in battle with a Dark Jedi, either add one battle destiny or cancel I Have You Now.");
        setTextState(new TextState("203_18", "Printed",
                "PC card image uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 3 released 4 December 2015",
                LocalDate.of(2015, 12, 4), LocalDate.of(2020, 5, 12)));
    }

    private static boolean isPadawanOrSkywalkerWithDarkJedi(SwccgGame game, PhysicalCard self) {
        return GameConditions.isDuringBattleWithParticipant(game, Filters.and(Filters.your(self), Filters.or(Filters.padawan, Filters.Skywalker), Filters.abilityLessThan(6)))
                && GameConditions.isDuringBattleWithParticipant(game, Filters.Dark_Jedi);
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self) {
        // Check condition(s)
        if (isPadawanOrSkywalkerWithDarkJedi(game, self)
                && GameConditions.canAddBattleDestinyDraws(game, self)) {

            final PlayInterruptAction action = new PlayInterruptAction(game, self);
            action.setText("Add one battle destiny");
            // Allow response(s)
            action.allowResponses(
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            // Perform result(s)
                            action.appendEffect(
                                    new AddBattleDestinyEffect(action, 1));
                        }
                    });
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalBeforeActions(final String playerId, SwccgGame game, final Effect effect, final PhysicalCard self) {
        // Check condition(s)
        if (isPadawanOrSkywalkerWithDarkJedi(game, self))
            return super.getGameTextOptionalBeforeActions(playerId, game, effect, self);
        return null;
    }
}
