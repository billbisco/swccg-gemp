package com.gempukku.swccgo.cards.set1113.dark;

import com.gempukku.swccgo.cards.effects.usage.OncePerPhaseEffect;
import com.gempukku.swccgo.cards.AbstractSite;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.LegacySpiceCards;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.PutStackedCardInUsedPileEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseStackedCardEffect;
import com.gempukku.swccgo.logic.effects.choose.PlaceStackedCardOutOfPlayEffect;

import java.util.List;

/**
 * Set: Virtual Set 13: Remote Outpost
 * Type: Location
 * Subtype: Site
 * Title: Kessel: Spice Mines - Extraction Facility
 */
public class Card1113_021 extends AbstractSite {
    public Card1113_021() {
        super(Side.DARK, "Kessel: Spice Mines - Extraction Facility", Title.Kessel, Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_13, Rarity.V);
        setVirtualSuffix(true);
        setLocationLightSideGameText("If you occupy, may use 3 Force to place a 'spice' card out of play.");
        setLocationDarkSideGameText("During your control phase, may use 1 Force to place a 'spice' card in owner's Used Pile.");
        setGameText("Light: If you occupy, may use 3 Force to place a 'spice' card out of play. Dark: During your control phase, may use 1 Force to place a 'spice' card in owner's Used Pile.");
        addIcon(Icon.LIGHT_FORCE, 1);
        addIcon(Icon.DARK_FORCE, 2);
        addIcons(Icon.TATOOINE, Icon.EXTERIOR_SITE, Icon.PLANET);
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextDarkSideTopLevelActions(String playerId, SwccgGame game,
                                                                            PhysicalCard self, int gameTextSourceCardId) {
        if (!GameConditions.isOnceDuringYourPhase(game, self, playerId, gameTextSourceCardId, Phase.CONTROL)
                || !GameConditions.canUseForce(game, playerId, 1)
                || LegacySpiceCards.spiceCards(game, self, Filters.any).isEmpty()) {
            return null;
        }
        TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId);
        action.setText("Place a 'spice' card in owner's Used Pile");
        // Update usage limit(s)
        action.appendUsage(
                new OncePerPhaseEffect(action));
        action.appendCost(new UseForceEffect(action, playerId, 1));
        action.appendEffect(new ChooseStackedCardEffect(action, playerId, LegacySpiceCards.SPICE_MINE_OPERATIONS_FILTER, Filters.any) {
            @Override
            protected void cardSelected(PhysicalCard spice) {
                action.appendEffect(new PutStackedCardInUsedPileEffect(action, playerId, spice, false));
            }
        });
        return List.of(action);
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextLightSideTopLevelActions(String playerId, SwccgGame game,
                                                                             PhysicalCard self, int gameTextSourceCardId) {
        if (!GameConditions.occupies(game, playerId, self)
                || !GameConditions.canUseForce(game, playerId, 3)
                || LegacySpiceCards.spiceCards(game, self, Filters.any).isEmpty()) {
            return null;
        }
        TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId);
        action.setText("Place a 'spice' card out of play");
        action.appendCost(new UseForceEffect(action, playerId, 3));
        action.appendEffect(new PlaceStackedCardOutOfPlayEffect(action, playerId, LegacySpiceCards.SPICE_MINE_OPERATIONS_FILTER, Filters.any));
        return List.of(action);
    }
}
