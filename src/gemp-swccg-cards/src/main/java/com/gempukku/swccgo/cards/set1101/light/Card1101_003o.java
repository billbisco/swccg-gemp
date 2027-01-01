package com.gempukku.swccgo.cards.set1101.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerPhaseEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.ChooseEffectEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromBottomOfForcePileEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromTopOfForcePileEffect;
import com.gempukku.swccgo.logic.timing.StandardEffect;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Title: Gold 1 (V)
 * Text state: o (Original Virtual Set 1 slip (5 March 2002); docs/legacy-versions.md "Text states")
 * <p>
 * Anyone aboard may use the Force Pile action for 1 Force; it is free while Dutch is aboard.
 */
public class Card1101_003o extends Card1101_003 {
    public Card1101_003o() {
        super();
        setGameText("May add 2 pilots or passengers. Once per control phase, may use 1 Force (free if Dutch aboard) to take the top or bottom card of your Force Pile into hand. Power + 2 and immune to attrition < 4 while Dutch piloting.");
        setTextState(new TextState("1101_3", "Printed",
                "Original Virtual Set 1 slip (5 March 2002)",
                LocalDate.of(2002, 3, 5), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__GOLD_1_V__TAKE_FORCE_PILE_CARD;

        if ( GameConditions.isOnceDuringEitherPlayersPhase(game, self, playerId, gameTextSourceCardId, gameTextActionId, Phase.CONTROL)
                && GameConditions.hasForcePile(game, playerId)
                && (Filters.hasAboard(self, Filters.Dutch).accepts(game, self) || GameConditions.canUseForce(game, playerId, 1))) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Take top or bottom card of Force Pile into hand");
            action.appendUsage(
                    new OncePerPhaseEffect(action));
            if (!Filters.hasAboard(self, Filters.Dutch).accepts(game, self)) {
                action.appendCost(
                        new UseForceEffect(action, playerId, 1));
            }
            List<StandardEffect> effectsToChoose = new ArrayList<StandardEffect>();
            effectsToChoose.add(new TakeCardIntoHandFromTopOfForcePileEffect(action, playerId) {
                @Override
                public String getText(SwccgGame game) {
                    return "Take top card of Force Pile into hand";
                }
            });
            effectsToChoose.add(new TakeCardIntoHandFromBottomOfForcePileEffect(action, playerId));
            action.appendEffect(
                    new ChooseEffectEffect(action, playerId, effectsToChoose));
            return Collections.singletonList(action);
        }
        return null;
    }
}
