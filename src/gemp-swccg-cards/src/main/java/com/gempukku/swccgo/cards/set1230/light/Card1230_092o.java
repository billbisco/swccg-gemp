package com.gempukku.swccgo.cards.set1230.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfBattleModifierEffect;
import com.gempukku.swccgo.logic.modifiers.DestinyWhenDrawnForDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotBeCanceledModifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Virtual Block 3
 * Title: Luke's Ultimatum
 * Text state: o (Virtual Set 8 text, 15 August 2008; docs/legacy-versions.md "Text states")
 * <p>
 * Released for Virtual Set 8. In one battle each turn at a Jabba's Palace site it applies by itself, and the owner's
 * Interrupts may not be canceled by any card; the Virtual Block 3 card has to be used and only makes them immune to Sense.
 */
public class Card1230_092o extends Card1230_092 {
    public Card1230_092o() {
        super();
        setGameText("Deploy on table. Once per turn, during a battle at a Jabba's Palace site, your destiny draws are each +1 and your Interrupts may not be canceled. May place this Effect out of play to cause a player to activate 2 Force.");
        setTextState(new TextState("1230_92", "Printed",
                "Virtual Set 8 (Players Committee errata post, 15 August 2008)",
                LocalDate.of(2008, 8, 15), LocalDate.of(2009, 10, 2)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(String playerId, SwccgGame game, PhysicalCard self, int gameTextSourceCardId) {
        return Collections.singletonList(getActivateForceAction(playerId, game, self, gameTextSourceCardId));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__LUKES_ULTIMATUM_V__FREE_US_OR_DIE;
        if (TriggerConditions.battleInitiatedAt(game, effectResult, Filters.Jabbas_Palace_site)
                && GameConditions.isOncePerTurn(game, self, self.getOwner(), gameTextSourceCardId, gameTextActionId)) {
            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
            action.setPerformingPlayer(self.getOwner());
            action.setText("Add 1 to destiny draws and protect Interrupts");
            action.appendUsage(
                    new OncePerTurnEffect(action));
            action.appendEffect(
                    new AddUntilEndOfBattleModifierEffect(action,
                            new DestinyWhenDrawnForDestinyModifier(self, Filters.your(self), 1),
                            "Your destiny draws are +1"));
            action.appendEffect(
                    new AddUntilEndOfBattleModifierEffect(action,
                            new MayNotBeCanceledModifier(self, Filters.and(Filters.your(self), Filters.Interrupt)),
                            "Your Interrupts may not be canceled"));
            return Collections.singletonList(action);
        }
        return null;
    }
}
