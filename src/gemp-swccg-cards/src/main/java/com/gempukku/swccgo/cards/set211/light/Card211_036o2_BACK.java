package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 11
 * Type: Objective
 * Title: The Galaxy May Need A Legend / We Need Luke Skywalker
 * Text state: o2 (PC-E2, 18 March 2021; docs/legacy-versions.md "Text states")
 * <p>
 * The 7 side of 211_36o2. PC-E2: as printed (Card211_036o_BACK), but the redraw needs two unique (•) Resistance
 * characters in the battle, and where you have them opponent loses 1 Force once per turn when you Force drain
 * (instead of the drain +1).
 */
public class Card211_036o2_BACK extends Card211_036_BACK {
    public Card211_036o2_BACK() {
        super();
        setGameText("Immediately place Luke out of play (ignore [Death Star II] objective restrictions, if any). For remainder of battle, opponent may not fire weapons. While this side up, opponent's immunity to attrition is limited to < 5. Once during your turn, may peek at the top card of your Force Pile and Reserve Deck; place both cards (in any order) on top of one of those piles. Where you have two unique (•) Resistance characters: once per turn, if you just Force drained, opponent loses 1 Force; and once per turn during battle, may cancel an opponent's just drawn destiny to cause a re-draw.");
        setTextState(new TextState("211_36_BACK", "PC-E2",
                "PC card image, 18 March 2021",
                LocalDate.of(2021, 3, 18), LocalDate.of(2022, 12, 11)));
    }

    @Override
    protected Filter weaponsThatMayNotBeFired(PhysicalCard self) {
        return Filters.opponents(self);
    }

    @Override
    protected int opponentsImmunityToAttritionLimit() {
        return 5;
    }

    @Override
    protected boolean addsToForceDrains() {
        return false;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(final SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<RequiredGameTextTriggerAction> actions = new LinkedList<>(super.getGameTextRequiredAfterTriggers(game, effectResult, self, gameTextSourceCardId));
        String playerId = self.getOwner();
        GameTextActionId gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_3;

        // Check condition(s)
        if (TriggerConditions.forceDrainCompleted(game, effectResult, playerId, whereYouHaveTwoUniqueResistanceCharacters(self))
                && GameConditions.isOncePerTurn(game, self, gameTextSourceCardId, gameTextActionId)) {

            final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Make opponent lose 1 Force");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerTurnEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new LoseForceEffect(action, game.getOpponent(playerId), 1));
            actions.add(action);
        }
        return actions;
    }
}
