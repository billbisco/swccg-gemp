package com.gempukku.swccgo.cards.set1111.light;

import com.gempukku.swccgo.cards.conditions.AtCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.DrawDestinyEffect;
import com.gempukku.swccgo.logic.effects.LoseCardsFromTableEffect;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import com.gempukku.swccgo.logic.modifiers.SpecialFlagModifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Green Squadron 1 (V)
 * Text state: o (Original Virtual Set 11 slip (24 December 2005); docs/legacy-versions.md "Text states")
 * <p>
 * While at a battleground, opponent must first use 2 Force to [upload] or [download]; the destiny may be drawn after any battle here, and this starship is then lost with or without Executor.
 */
public class Card1111_005o extends Card1111_005 {
    public Card1111_005o() {
        super();
        setGameText("May add Green Leader as a pilot. While at a battleground, opponent must first use 2 Force to [upload] or [download]. If a battle here just ended, you may draw destiny. Executor (if here) and this starship are lost if destiny > 5.");
        setTextState(new TextState("1111_5", "Printed",
                "Original Virtual Set 11 slip (24 December 2005)",
                LocalDate.of(2005, 12, 24), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        if (TriggerConditions.battleEndingAt(game, effectResult, Filters.here(self))) {
            final PhysicalCard executor = Filters.findFirstActive(game, self, Filters.and(Filters.Executor, Filters.here(self)));
            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId);
            action.setText("Draw destiny");
            action.appendEffect(
                    new DrawDestinyEffect(action, playerId) {
                        @Override
                        protected void destinyDraws(SwccgGame game, List<PhysicalCard> destinyCardDraws, List<Float> destinyDrawValues, Float totalDestiny) {
                            if (totalDestiny != null && totalDestiny > 5) {
                                action.appendEffect(new LoseCardsFromTableEffect(action, executor != null ? List.of(executor, self) : List.of(self)));
                            }
                        }
                    });
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new SpecialFlagModifier(self, new AtCondition(self, Filters.battleground), ModifierFlag.LEGACY__RESERVE_DECK_SEARCHES_COST_TWO_FORCE, opponent));
        return modifiers;
    }
}
