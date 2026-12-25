package com.gempukku.swccgo.cards.set1109.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfForceDrainModifierEffect;
import com.gempukku.swccgo.logic.modifiers.ForceDrainsMayNotBeCanceledModifier;
import com.gempukku.swccgo.logic.modifiers.ResetForceDrainModifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Title: Lieutenant Renz (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Adds to a Force drain you just initiated at any location, instead of initiating one where he is.
 */
public class Card1109_041o extends Card1109_041 {
    public Card1109_041o() {
        super();
        setGameText("Once per game, when at a battleground site, may add X to a Force drain (this Force drain may not be modified or canceled), where X = the number of unique (•) Stormtroopers at battleground sites.");
        setTextState(new TextState("1109_41", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__LIEUTENANT_RENZ_V__INITIATE_FORCE_DRAIN;
        if (TriggerConditions.forceDrainInitiatedBy(game, effectResult, playerId, Filters.any)
                && GameConditions.isOncePerGame(game, self, gameTextActionId)
                && GameConditions.isAtLocation(game, self, Filters.battleground_site)) {
            final PhysicalCard location = game.getGameState().getForceDrainLocation();
            int icons = game.getModifiersQuerying().getForceIconCount(game.getGameState(), self, location, Icon.LIGHT_FORCE);
            int x = Filters.countActive(game, self, Filters.and(Filters.unique, Filters.stormtrooper, Filters.at(Filters.battleground_site)));
            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, playerId, gameTextSourceCardId, gameTextActionId);
            action.setText("Add " + x + " to Force drain");
            action.setActionMsg("Add " + x + " to the Force drain at " + GameUtils.getCardLink(location) + ", which may not be modified or canceled");
            action.appendUsage(
                    new OncePerGameEffect(action));
            action.appendEffect(
                    new AddUntilEndOfForceDrainModifierEffect(action, new ResetForceDrainModifier(self, location, icons + x), null));
            action.appendEffect(
                    new AddUntilEndOfForceDrainModifierEffect(action, new ForceDrainsMayNotBeCanceledModifier(self, location, playerId), null));
            return Collections.singletonList(action);
        }
        return null;
    }
}
