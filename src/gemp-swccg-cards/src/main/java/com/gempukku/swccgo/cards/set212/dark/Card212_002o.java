package com.gempukku.swccgo.cards.set212.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set 12: Moff Gideon
 * Text state: o (as first published) (docs/legacy-versions.md "Text states")
 */
public class Card212_002o extends Card212_002 {
    public Card212_002o() {
        super();
        setGameText("[Pilot] 2. Rebels here (and at adjacent sites if your E-web blaster here) are power -1. When deployed, may [download] an E-web blaster or an Imperial stormtrooper for -3 Force.");
        setTextState(new TextState("212_2", "Printed",
                "PC card image, 12 May 2020",
                LocalDate.of(2020, 5, 12), LocalDate.of(2020, 10, 15)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.MOFF_GIDEON__DOWNLOAD_E_WEB_OR_STORMTROOPER;
        if (TriggerConditions.justDeployed(game, effectResult, self)
                && GameConditions.canDeployCardFromReserveDeck(game, playerId, self, gameTextActionId)) {
            OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy an E-web blaster or Imperial stormtrooper");
            action.setActionMsg("Deploy an E-web blaster or Imperial stormtrooper from Reserve Deck");
            // Not only here
            action.appendEffect(
                    new DeployCardFromReserveDeckEffect(action, Filters.or(Filters.and(Filters.Imperial, Filters.stormtrooper), Filters.title(Title.E_web_Blaster)), -3, true));
            return Collections.singletonList(action);
        }
        return null;
    }
}
