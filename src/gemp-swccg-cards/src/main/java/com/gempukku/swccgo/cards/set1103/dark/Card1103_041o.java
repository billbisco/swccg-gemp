package com.gempukku.swccgo.cards.set1103.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfBattleModifierEffect;
import com.gempukku.swccgo.logic.effects.DrawsBattleDestinyIfUnableToOtherwiseEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.modifiers.MayNotDrawMoreThanBattleDestinyModifier;
import com.gempukku.swccgo.logic.timing.Action;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Oo-ta Goo-ta, Solo? (V)
 * Text state: o (Original Virtual Set 3 slip (by 4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * The Lost function draws two battle destiny only if you are not able to otherwise, instead of adding one.
 */
public class Card1103_041o extends Card1103_041 {
    public Card1103_041o() {
        super();
        setGameText("USED: If your alien bounty hunter (except Fett) is in battle at a site with opponent's smuggler, opponent may not draw more than one battle destiny. LOST: If your alien bounty hunter is in battle at a site, draws two battle destiny if not able to otherwise.");
        setTextState(new TextState("1103_41", "Printed",
                "Original Virtual Set 3 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self) {
        List<PlayInterruptAction> actions = new LinkedList<PlayInterruptAction>();
        final String opponent = game.getOpponent(playerId);

        Filter yourAlienBountyHunterExceptBobaFett = Filters.and(Filters.your(self), Filters.alien, Filters.bounty_hunter,
                Filters.not(Filters.Boba_Fett), Filters.participatingInBattle,
                Filters.with(self, Filters.and(Filters.opponents(self), Filters.smuggler)));

        // Check condition(s)
        if (GameConditions.isDuringBattleAt(game, Filters.site)
                && GameConditions.canSpot(game, self, yourAlienBountyHunterExceptBobaFett)) {

            final PlayInterruptAction action = new PlayInterruptAction(game, self, CardSubtype.USED);
            action.setAboutSideOfBattle();
            action.setText("Limit opponent to one battle destiny");
            // Allow response(s)
            action.allowResponses("Make opponent draw no more than one battle destiny",
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            // Perform result(s)
                            action.appendEffect(
                                    new AddUntilEndOfBattleModifierEffect(action,
                                            new MayNotDrawMoreThanBattleDestinyModifier(self, 1, opponent),
                                            "Opponent may not draw more than one battle destiny"));
                        }
                    }
            );
            actions.add(action);
        }

        // Check condition(s)
        if (GameConditions.isDuringBattleAt(game, Filters.site)
                && GameConditions.isDuringBattle(game)
                && GameConditions.isDuringBattleWithParticipant(game, Filters.and(Filters.your(self), Filters.alien, Filters.bounty_hunter))) {

            final PlayInterruptAction action = new PlayInterruptAction(game, self, CardSubtype.LOST);
            action.setText("Draw two battle destiny if unable to otherwise");
            // Allow response(s)
            action.allowResponses(
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            // Perform result(s)
                            action.appendEffect(
                                    new DrawsBattleDestinyIfUnableToOtherwiseEffect(action, playerId, 2));
                        }
                    }
            );
            actions.add(action);
        }

        return actions;
    }
}
