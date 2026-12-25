package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.game.DeploymentRestrictionsOption;
import com.gempukku.swccgo.game.DeployAsCaptiveOption;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

/**
 * The abstract class providing the common implementation for devices.
 */
public abstract class AbstractDevice extends AbstractDeployable {

    /**
     * Creates a blueprint for a device.
     * @param side the side of the Force
     * @param destiny the destiny value
     * @param playCardZoneOption the zone option for playing the card, or null if card has multiple play options
     * @param title the card title
     * @param uniqueness the uniqueness
     * @param expansionSet the expansionSet
     * @param rarity the rarity
     */
    protected AbstractDevice(Side side, float destiny, PlayCardZoneOption playCardZoneOption, String title, Uniqueness uniqueness, ExpansionSet expansionSet, Rarity rarity) {
        super(side, destiny, playCardZoneOption, null, title, uniqueness, expansionSet, rarity);
        setCardCategory(CardCategory.DEVICE);
        addCardType(CardType.DEVICE);
        addIcon(Icon.DEVICE);
    }

    /**
     * Gets a filter for the cards that are valid to use the specified device.
     * @param playerId the player
     * @param game the game
     * @param self the device
     * @return the filter
     */
    @Override
    public Filter getValidToUseDeviceFilter(String playerId, final SwccgGame game, final PhysicalCard self) {
        return Filters.or(getGameTextValidToUseDeviceFilter(game, self), Filters.grantedToUseDevice(self), Filters.grantedToDeployTo(self, null));
    }

    /**
     * Gets the valid place card target filter based on the game rules for this type, subtype, etc. of card.
     * This method is overridden when a card type, subtype, etc. has special rules about where it can be placed to.
     * @param game the game
     * @param self the card
     * @return the place card to target filter based on the card type, subtype, etc.
     */
    @Override
    protected Filter getValidPlaceCardTargetFilterForCardType(final SwccgGame game, final PhysicalCard self) {
        return getValidToUseDeviceFilter(self.getOwner(), game, self);
    }

    /**
     * Determines if the game text specifically allows this device to deploy on opponent's cards (e.g. "Deploy on
     * opponent's starship").
     */
    protected boolean canBeDeployedOnOpponentsCard() {
        return false;
    }

    /**
     * Gets the valid deploy target filter based on the game rules for this type, subtype, etc. of card.
     * "You may not deploy weapons or devices on your opponent's character, vehicle, or starship (unless specifically
     * allowed to by the card itself)" (Advanced Rulebook, "Weapons - Deploying And Carrying"). "Any" starship is not such
     * a permission, just as "any warrior" is not on a weapon.
     *
     * @param playerId the player
     * @param game the game
     * @param self the card
     * @param isSimDeployAttached true if during simultaneous deployment of pilot/weapon, otherwise false
     * @param ignorePresenceOrForceIcons true if this deployment ignores presence or Force icons requirement
     * @param deploymentRestrictionsOption specifies which deployment restrictions are to be ignored, or null
     * @param deployAsCaptiveOption specifies the way to deploy the card as a captive, or null
     * @return the deploy to target filter based on the card type, subtype, etc.
     */
    @Override
    protected Filter getValidDeployTargetFilterForCardType(String playerId, final SwccgGame game, final PhysicalCard self, boolean isSimDeployAttached, boolean ignorePresenceOrForceIcons, DeploymentRestrictionsOption deploymentRestrictionsOption, DeployAsCaptiveOption deployAsCaptiveOption) {
        if (canBeDeployedOnOpponentsCard())
            return Filters.any;
        else
            return Filters.or(Filters.your(self), Filters.not(Filters.or(Filters.character, Filters.vehicle, Filters.starship)));
    }
}
