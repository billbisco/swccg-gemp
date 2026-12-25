package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.cards.effects.usage.ForcePerTurnEffect;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.asking.AskHint;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.RetrieveCardEffect;
import com.gempukku.swccgo.logic.effects.choose.StackCardFromLostPileEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 3
 * Text state: 203_12o (docs/legacy-versions.md "Text states")
 * <p>
 * Toryn Farr (V) as first published: usable when any battle just ended (not only one here), and the Rebel may be stacked
 * on a [Set 0] Evacuation Control instead of being retrieved.
 */
public class Card203_012o extends Card203_012 {
    public Card203_012o() {
        setGameText("[Pilot] 2. Your total battle destiny here is +1 (+2 if piloting a transport). Once per turn, if a battle just ended, may 'rescue' (retrieve from Lost Pile OR stack on [Set 0] Evacuation Control) a Rebel of ability < 3 forfeited from same location this turn.");
        setTextState(new TextState("203_12", "Printed",
                "PC card image uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 3 released 4 December 2015",
                LocalDate.of(2015, 12, 4), LocalDate.of(2021, 3, 18)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        List<OptionalGameTextTriggerAction> actions = new LinkedList<>();
        GameTextActionId gameTextActionId = GameTextActionId.TORYN_FARR__RESCUE_REBEL;

        Filter rebelFilter = Filters.and(Filters.your(self), Filters.Rebel, Filters.abilityLessThan(3));

        // Check condition(s)
        if (TriggerConditions.battleEnded(game, effectResult)
                && GameConditions.isOncePerTurnForForce(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canSearchLostPile(game, playerId, self, gameTextActionId)
                && GameConditions.wasForfeitedFromLocationThisTurn(game, rebelFilter, Filters.sameLocation(self))) {

            final Filter forfeitedRebelFilter = Filters.and(rebelFilter, Filters.forfeitedFromLocationThisTurn(Filters.sameLocation(self)));

            final OptionalGameTextTriggerAction action1 = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
            action1.setText("Retrieve forfeited Rebel");
            action1.setAskHint(AskHint.GAIN);
            // Update usage limit(s)
            action1.appendUsage(
                    new ForcePerTurnEffect(action1));
            // Perform result(s)
            action1.appendEffect(
                    new RetrieveCardEffect(action1, playerId, forfeitedRebelFilter));
            actions.add(action1);

            PhysicalCard evacuationControl = Filters.findFirstActive(game, self, Filters.and(Filters.title(Title.Evacuation_Control), Icon.VIRTUAL_SET_0));
            if (evacuationControl != null) {

                final OptionalGameTextTriggerAction action2 = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
                action2.setText("Stack forfeited Rebel on Evacuation Control");
                action2.setActionMsg("Stack a forfeited Rebel from Lost Pile on " + GameUtils.getCardLink(evacuationControl));
                // Update usage limit(s)
                action2.appendUsage(
                        new ForcePerTurnEffect(action2));
                // Perform result(s)
                action2.appendEffect(
                        new StackCardFromLostPileEffect(action2, evacuationControl, forfeitedRebelFilter, false));
                actions.add(action2);
            }
        }
        return actions;
    }
}
