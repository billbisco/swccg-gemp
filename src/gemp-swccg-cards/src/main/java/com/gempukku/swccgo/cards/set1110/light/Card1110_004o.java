package com.gempukku.swccgo.cards.set1110.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.DuringBattleAtCondition;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfTurnModifierEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import com.gempukku.swccgo.logic.modifiers.SpecialFlagModifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Han Solo (V)
 * Text state: o (Original Virtual Set 10 slip (17 July 2005); docs/legacy-versions.md "Text states")
 * <p>
 * For 1 Force in opponent's turn you take the first weapons segment action in every battle at Han's location that turn.
 */
public class Card1110_004o extends Card1110_004 {
    public Card1110_004o() {
        super();
        setGameText("[Pilot] 3, 4: Falcon. May use 1 Force to cancel Jabba or Boba Fett's game text for remainder of turn. Cards with \"Han\" in title are destiny +3. During opponent's turn, may use 1 Force: For remainder of turn, in battles at Han's location Light Side always gets the first weapons phase action.");
        setTextState(new TextState("1110_4", "Printed",
                "Original Virtual Set 10 slip (17 July 2005)",
                LocalDate.of(2005, 7, 17), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        List<TopLevelGameTextAction> cancelGameText = super.getGameTextTopLevelActions(playerId, game, self, gameTextSourceCardId);
        if (cancelGameText != null)
            actions.addAll(cancelGameText);
        GameTextActionId id1 = GameTextActionId.OTHER_CARD_ACTION_1;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, id1)
                && !GameConditions.isDuringYourTurn(game, self) && GameConditions.canUseForce(game, playerId, 1)) {
            final TopLevelGameTextAction action1 = new TopLevelGameTextAction(self, gameTextSourceCardId, id1);
            action1.setText("Take first weapons segment actions this turn");
            action1.appendUsage(
                    new OncePerTurnEffect(action1));
            action1.appendCost(
                    new UseForceEffect(action1, playerId, 1));
            action1.appendEffect(
                    new AddUntilEndOfTurnModifierEffect(action1,
                            new SpecialFlagModifier(self, new DuringBattleAtCondition(Filters.here(self)), ModifierFlag.TAKES_FIRST_BATTLE_WEAPONS_SEGMENT_ACTION, playerId),
                            "Takes the first weapons segment action in battles here"));
            actions.add(action1);
        }
        return actions;
    }
}
