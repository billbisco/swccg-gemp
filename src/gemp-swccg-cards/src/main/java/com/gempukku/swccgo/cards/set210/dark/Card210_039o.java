package com.gempukku.swccgo.cards.set210.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 10
 * Type: Location
 * Subtype: System
 * Title: Mustafar
 * Text state: o (Printed, 7 January 2019; docs/legacy-versions.md "Text states")
 * <p>
 * As first printed the Dark Side takes a Mustafar site from Reserve Deck once per turn for 1 Force, and Vader or
 * Anakin adds no Force icons (PC-E1, 18 March 2021).
 */
public class Card210_039o extends Card210_039 {
    public Card210_039o() {
        super();
        setLocationDarkSideGameText("Once per turn, may use 1 Force to [download] a Mustafar site.");
        setLocationLightSideGameText("While Vader on table, unless Amidala at a Mustafar location, Force drain -1 here.");
        setTextState(new TextState("210_39", "Printed",
                "PC card image, 7 January 2019 (Virtual Set 10, 8 January 2019)",
                LocalDate.of(2019, 1, 7), LocalDate.of(2021, 3, 18)));
    }

    @Override
    protected List<Modifier> getGameTextDarkSideWhileActiveModifiers(String playerOnDarkSideOfLocation, SwccgGame game, PhysicalCard self) {
        return null;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextDarkSideTopLevelActions(final String playerOnDarkSideOfLocation, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.MUSTAFAR__DOWNLOAD_MUSTAFAR_SITE;

        // Check condition(s)
        if (GameConditions.isOncePerTurn(game, self, playerOnDarkSideOfLocation, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canUseForce(game, playerOnDarkSideOfLocation, 1)
                && GameConditions.canDeployCardFromReserveDeck(game, playerOnDarkSideOfLocation, self, gameTextActionId)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerOnDarkSideOfLocation, gameTextSourceCardId, gameTextActionId);
            action.setText("Deploy a Mustafar site from Reserve Deck");
            action.setActionMsg("Deploy a Mustafar site from Reserve Deck");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerTurnEffect(action));
            // Pay cost(s)
            action.appendCost(
                    new UseForceEffect(action, playerOnDarkSideOfLocation, 1));
            // Perform result(s)
            action.appendEffect(
                    new DeployCardFromReserveDeckEffect(action, Filters.Mustafar_site, true));
            return Collections.singletonList(action);
        }
        return null;
    }
}
