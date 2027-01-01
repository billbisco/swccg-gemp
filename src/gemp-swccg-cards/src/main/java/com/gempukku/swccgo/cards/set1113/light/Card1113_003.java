package com.gempukku.swccgo.cards.set1113.light;

import com.gempukku.swccgo.cards.AbstractSite;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.effects.choose.DeployCardFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.IgnoresLocationsInGameTextModifier;
import com.gempukku.swccgo.logic.modifiers.MayDeployAsLandedToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.util.List;

/**
 * Set: Virtual Set 13: Remote Outpost
 * Type: Location
 * Subtype: Site
 * Title: Coruscant: Senate Landing Platform
 */
public class Card1113_003 extends AbstractSite {
    public Card1113_003() {
        super(Side.LIGHT, "Coruscant: Senate Landing Platform", Title.Coruscant, Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_13, Rarity.V);
        setVirtualSuffix(true);
        setLocationLightSideGameText("Starships may deploy here. Once per turn, may deploy a starship site from Reserve Deck if its starship card on table; reshuffle.");
        setLocationDarkSideGameText("Unless you occupy, [Virtual Set 9] Wipe Them Out, All Of Them ignores starship and holosite sites.");
        setGameText("Light: Starships may deploy here. Once per turn, may deploy a starship site from Reserve Deck if its starship card on table; reshuffle. Dark: Unless you occupy, [Virtual Set 9] Wipe Them Out, All Of Them ignores starship and holosite sites.");
        addIcon(Icon.LIGHT_FORCE, 2);
        addIcon(Icon.DARK_FORCE, 1);
        addIcons(Icon.CORUSCANT, Icon.EPISODE_I, Icon.EXTERIOR_SITE, Icon.PLANET);
    }

    @Override
    protected List<Modifier> getGameTextLightSideWhileActiveModifiers(String playerId, SwccgGame game, PhysicalCard self) {
        return List.of(new MayDeployAsLandedToLocationModifier(self, Filters.starship, self));
    }

    @Override
    protected List<Modifier> getGameTextDarkSideWhileActiveModifiers(String playerId, SwccgGame game, PhysicalCard self) {
        Filter fromVirtualSet9 = new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                return physicalCard.getBlueprint().getExpansionSet() == ExpansionSet.VIRTUAL_ORIGINAL_SET_9;
            }
        };
        return List.of(new IgnoresLocationsInGameTextModifier(self,
                Filters.and(fromVirtualSet9, Filters.title("Wipe Them Out, All Of Them")),
                new Condition() {
                    @Override
                    public boolean isFulfilled(GameState state, ModifiersQuerying modifiers) {
                        return !GameConditions.occupies(game, playerId, self);
                    }
                },
                Filters.or(Filters.starship_site, Filters.holosite)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextLightSideTopLevelActions(String playerId, SwccgGame game,
            PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId id = GameTextActionId.LEGACY__SENATE_LANDING_PLATFORM__DEPLOY_STARSHIP_SITE;
        if (!GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, id)
                || !GameConditions.canDeployCardFromReserveDeck(game, playerId, self, id)) return null;

        Filter relatedShipOnTable = new Filter() {
            @Override
            public boolean accepts(GameState state, ModifiersQuerying modifiers, PhysicalCard site) {
                return Filters.canSpot(state.getGame(), self, Filters.and(Filters.starship, Filters.relatedStarshipOrVehicle(site)));
            }
        };
        TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId, id);
        action.setText("Deploy a starship site from Reserve Deck");
        action.appendUsage(new OncePerTurnEffect(action));
        action.appendEffect(new DeployCardFromReserveDeckEffect(action, Filters.and(Filters.starship_site, relatedShipOnTable), true));
        return List.of(action);
    }
}
