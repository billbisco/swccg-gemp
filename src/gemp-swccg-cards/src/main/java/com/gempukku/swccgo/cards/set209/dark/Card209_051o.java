package com.gempukku.swccgo.cards.set209.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.RetrieveCardIntoHandEffect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 9
 * Type: Location
 * Subtype: Site
 * Title: Xizor's Palace: Sewer
 * Text state: o (Printed, 6 July 2018; docs/legacy-versions.md "Text states")
 * <p>
 * As first printed: Light Side retrieves [Reflections II] Dash into hand (the only Dash there was); Dark Side
 * needs three battlegrounds and retrieves a Black Sun agent (a spy too) into hand without giving up an alien.
 */
public class Card209_051o extends Card209_051 {
    public Card209_051o() {
        super();
        setLocationDarkSideGameText("Once per game, if you occupy three battlegrounds, may retrieve a Black Sun agent into hand.");
        setLocationLightSideGameText("Once per game, if you control, may retrieve [Reflections II] Dash into hand.");
        setTextState(new TextState("209_51", "Printed",
                "PC card image by 8 July 2018 (Virtual Set 9, 6 July 2018)",
                LocalDate.of(2018, 7, 6), LocalDate.of(2020, 3, 22)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextDarkSideTopLevelActions(final String playerOnDarkSideOfLocation, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.XIZORS_PALACE_SEWER__EXCHANGE_ALIEN_FOR_BLACK_SUN_AGENT;

        // Check condition(s)
        if (GameConditions.isOncePerGame(game, self, gameTextActionId)
                && GameConditions.occupies(game, playerOnDarkSideOfLocation, 3, Filters.battleground)
                && GameConditions.canTakeCardsIntoHandFromLostPile(game, playerOnDarkSideOfLocation, self, gameTextActionId)) {
            return Collections.singletonList(retrieveIntoHand(self, playerOnDarkSideOfLocation, gameTextSourceCardId, gameTextActionId, "a Black Sun agent", Filters.Black_Sun_agent));
        }
        return null;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextLightSideTopLevelActions(final String playerOnLightSideOfLocation, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.XIZORS_PALACE_SEWER__RETRIEVE_CORELLIAN;

        // Check condition(s)
        if (GameConditions.isOncePerGame(game, self, gameTextActionId)
                && GameConditions.controls(game, playerOnLightSideOfLocation, self)
                && GameConditions.canTakeCardsIntoHandFromLostPile(game, playerOnLightSideOfLocation, self, gameTextActionId)) {
            return Collections.singletonList(retrieveIntoHand(self, playerOnLightSideOfLocation, gameTextSourceCardId, gameTextActionId, "[Reflections II] Dash", Filters.and(Icon.REFLECTIONS_II, Filters.Dash)));
        }
        return null;
    }

    private static TopLevelGameTextAction retrieveIntoHand(PhysicalCard self, String playerId, int gameTextSourceCardId, GameTextActionId gameTextActionId, String what, Filter filter) {
        TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId, gameTextActionId);
        action.setText("Retrieve " + what + " into hand");
        action.setActionMsg("Retrieve " + what + " into hand");
        // Update usage limit(s)
        action.appendUsage(
                new OncePerGameEffect(action));
        // Perform result(s)
        action.appendEffect(
                new RetrieveCardIntoHandEffect(action, playerId, filter));
        return action;
    }
}
