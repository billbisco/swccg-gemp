package com.gempukku.swccgo.cards.set213.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.choose.DeployCardToTargetFromReserveDeckEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 13
 * Type: Starship
 * Subtype: Capital
 * Title: Leia's Resistance Transport
 * Text state: o, as first published (9 November 2020; same words on the image of 2 January 2023) (docs/legacy-versions.md "Text states")
 * <p>
 * The female Resistance character deploys aboard for free.
 */
public class Card213_058o extends Card213_058 {
    public Card213_058o() {
        super();
        setGameText("May add 2 pilots and 5 passengers. Permanent pilot provides ability of 2. Deploys and moves like a starfighter. When deployed, may [download] a female Resistance character aboard for free.");
        setTextState(new TextState("213_58", "Printed",
                "PC card image, 9 November 2020 (Virtual Set 13)",
                LocalDate.of(2020, 11, 9), LocalDate.of(2024, 12, 29)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggersEvenIfUnpiloted(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.LEIAS_RESISTANCE_TRANSPORT__DOWNLOAD_RESISTANCE_FEMALE;

        // Check condition(s)
        if (TriggerConditions.justDeployed(game, effectResult, self)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId)) {

            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy Resistance female from Reserve Deck");
            action.setActionMsg("Deploy a Resistance female aboard " + GameUtils.getCardLink(self) + " from Reserve Deck");
            // Perform result(s)
            action.appendEffect(
                    new DeployCardToTargetFromReserveDeckEffect(action, Filters.and(Filters.female, Filters.Resistance_character), Filters.sameCardId(self), true, true));
            return Collections.singletonList(action);
        }
        return null;
    }
}
