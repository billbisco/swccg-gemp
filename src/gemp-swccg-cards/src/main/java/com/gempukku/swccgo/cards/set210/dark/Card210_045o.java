package com.gempukku.swccgo.cards.set210.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 10
 * Type: Effect
 * Title: Silence Is Golden (V)
 * Text state: o (Printed, 7 January 2019; docs/legacy-versions.md "Text states")
 * <p>
 * As first printed Forced Servitude may be taken from Reserve Deck (PC-E1, 11 December 2022, cancels it instead),
 * and Levitation may cancel this Effect.
 * Superseded by the Players Committee errata sheet (12 December 2022).
 */
public class Card210_045o extends Card210_045 {
    public Card210_045o() {
        super();
        removeImmuneToCardTitle(Title.Levitation);
        setGameText("Deploy on table. Your droids are destiny +1. Once per turn, if you just drew a non-[Presence] droid for destiny, may take that droid into hand. Once per turn, may [download] Droid Workshop, Forced Servitude, Incinerator, or Wuher. [Immune to Alter.]");
        setTextState(new TextState("210_45", "Printed",
                "PC card image, 7 January 2019 (Virtual Set 10, 8 January 2019); same words on the image of 25 October 2022",
                LocalDate.of(2019, 1, 7), LocalDate.of(2022, 12, 12)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.SILENCE_IS_GOLDEN__DOWNLOAD_CARD;

        // Check condition(s)
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId,
                Arrays.asList(Title.Droid_Workshop, Title.Forced_Servitude, Title.Incinerator, Title.Wuher))) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy card from Reserve Deck");
            action.setActionMsg("Deploy Droid Workshop, Forced Servitude, Incinerator, or Wuher from Reserve Deck");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerTurnEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new DeployCardFromReserveDeckEffect(action, Filters.or(Filters.title(Title.Droid_Workshop), Filters.title(Title.Forced_Servitude),
                            Filters.title(Title.Incinerator), Filters.title(Title.Wuher)), true));
            return Collections.singletonList(action);
        }
        return null;
    }

    // Forced Servitude is not canceled by this text state

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredBeforeTriggers(SwccgGame game, Effect effect, PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }
}
