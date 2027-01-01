package com.gempukku.swccgo.cards.set213.light;

import com.gempukku.swccgo.cards.AbstractSystem;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.OccupiesCondition;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.ForRemainderOfGameData;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.CancelCardActionBuilder;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.modifiers.ForceDrainModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotBeCanceledModifier;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 13
 * Type: Location
 * Subtype: System
 * Title: Kessel (V)
 * Text state: o, as first published (9 November 2020) (docs/legacy-versions.md "Text states")
 * <p>
 * The Light Side text works only while you occupy Kessel, but for the remainder of the game. Dark Side text as printed on the image.
 */
public class Card213_057o extends AbstractSystem {
    public Card213_057o() {
        super(Side.LIGHT, Title.Kessel, 8, ExpansionSet.SET_13, Rarity.V);
        setLocationDarkSideGameText("If you control, Kessel Run is prevented (canceled).");
        setLocationLightSideGameText("For remainder of game, while you occupy Kessel, Force drain +1 there and Kessel Run may not be canceled.");
        addIcon(Icon.DARK_FORCE, 2);
        addIcon(Icon.LIGHT_FORCE, 1);
        addIcons(Icon.PLANET, Icon.VIRTUAL_SET_13);
        setVirtualSuffix(true);
        setTextState(new TextState("213_57", "Printed",
                "PC card image, 9 November 2020 (Virtual Set 13)",
                LocalDate.of(2020, 11, 9), LocalDate.of(2022, 8, 15)));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextDarkSideRequiredBeforeTriggers(String playerOnDarkSideOfLocation, SwccgGame game, Effect effect, PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (TriggerConditions.isPlayingCard(game, effect, Filters.Kessel_Run)
                && GameConditions.canCancelCardBeingPlayed(game, self, effect)
                && GameConditions.controls(game, playerOnDarkSideOfLocation, self)) {

            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            // Build action using common utility
            CancelCardActionBuilder.buildCancelCardBeingPlayedAction(action, effect);
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextDarkSideRequiredAfterTriggers(String playerOnDarkSideOfLocation, SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (TriggerConditions.isTableChanged(game, effectResult)
                && GameConditions.canTargetToCancel(game, self, Filters.Kessel_Run)
                && GameConditions.controls(game, playerOnDarkSideOfLocation, self)) {

            final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            // Build action using common utility
            CancelCardActionBuilder.buildCancelCardAction(action, Filters.Kessel_Run, Title.Kessel_Run);
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextLightSideRequiredAfterTriggers(String playerOnLightSideOfLocation, SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (!GameConditions.cardHasAnyForRemainderOfGameDataSet(self)) {

            self.setForRemainderOfGameData(self.getCardId(), new ForRemainderOfGameData());
            // Add modifier here without creating an action
            game.getModifiersEnvironment().addUntilEndOfGameModifier(
                    new ForceDrainModifier(self, Filters.Kessel_system, new OccupiesCondition(playerOnLightSideOfLocation, Filters.Kessel_system), 1, playerOnLightSideOfLocation)
            );
            game.getModifiersEnvironment().addUntilEndOfGameModifier(
                    new MayNotBeCanceledModifier(self, Filters.Kessel_Run, new OccupiesCondition(playerOnLightSideOfLocation, Filters.Kessel_system))
            );
        }
        return null;
    }
}
