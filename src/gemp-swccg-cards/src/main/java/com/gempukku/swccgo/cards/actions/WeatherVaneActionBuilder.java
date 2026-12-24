package com.gempukku.swccgo.cards.actions;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.RelocateFromWeatherVaneToLocation;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.CaptureCharacterFromLostInSpaceOrWeatherVaneEffect;
import com.gempukku.swccgo.logic.effects.LoseCardsFromTableSimultaneouslyEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseCardOnTableEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.RelocateToWeatherVaneResult;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Weather Vane (V), all printings: "Character here lost if new character arrives. During owner's ... phase, they must
 * relocate character here to a Cloud City site ...". The owner is the character's owner: that player's phase, that
 * player's choice of site.
 */
public class WeatherVaneActionBuilder {
    private WeatherVaneActionBuilder() {
    }

    /** "Character here lost if new character arrives." */
    public static List<RequiredGameTextTriggerAction> loseEarlierCharacter(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        if (!TriggerConditions.justRelocatedToWeatherVane(game, effectResult, Filters.character))
            return null;
        PhysicalCard newCharacter = ((RelocateToWeatherVaneResult) effectResult).getCard();
        Collection<PhysicalCard> charactersToLose = Filters.filter(game.getGameState().getStackedCards(self), game, Filters.not(newCharacter));
        if (charactersToLose.isEmpty())
            return null;
        RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
        action.setText("Make character lost");
        action.setActionMsg("Make " + GameUtils.getAppendedNames(charactersToLose) + " lost");
        action.appendEffect(
                new LoseCardsFromTableSimultaneouslyEffect(action, charactersToLose, false, true));
        return Collections.singletonList(action);
    }

    /** The character that must leave now: it is the start of the phase of its owner. Null if there is none. */
    public static PhysicalCard characterToRelocate(SwccgGame game, EffectResult effectResult, PhysicalCard self, Phase phase) {
        for (PhysicalCard character : Filters.filter(game.getGameState().getStackedCards(self), game, Filters.character)) {
            if (TriggerConditions.isStartOfYourPhase(game, effectResult, phase, character.getOwner()))
                return character;
        }
        return null;
    }

    /** The owner of the character relocates it to a site. Null if there is no such site. */
    public static List<RequiredGameTextTriggerAction> relocate(SwccgGame game, final PhysicalCard character, PhysicalCard self, int gameTextSourceCardId, Filter siteFilter, String siteName) {
        Filter locationFilter = Filters.and(siteFilter, Filters.locationCanBeRelocatedTo(character, false, false, true, 0, false));
        if (!GameConditions.canSpotLocation(game, locationFilter))
            return null;
        final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
        action.setPerformingPlayer(character.getOwner());
        action.setText("Relocate character to " + siteName);
        action.appendTargeting(
                new ChooseCardOnTableEffect(action, character.getOwner(), "Choose " + siteName, locationFilter) {
                    @Override
                    protected void cardSelected(PhysicalCard selectedSite) {
                        action.appendEffect(
                                new RelocateFromWeatherVaneToLocation(action, character, selectedSite));
                    }
                }
        );
        return Collections.singletonList(action);
    }

    /**
     * "If a bounty hunter on Cloud City, character captured instead": by the player of this (Dark Side) Weather Vane, at
     * the location of a bounty hunter. Null if it does not apply.
     */
    public static List<RequiredGameTextTriggerAction> capture(SwccgGame game, final PhysicalCard character, PhysicalCard self, int gameTextSourceCardId) {
        Filter locationFilter = Filters.and(Filters.Cloud_City_location, Filters.sameLocationAs(self, Filters.bounty_hunter));
        if (character.getOwner().equals(self.getOwner()) || !GameConditions.canSpotLocation(game, locationFilter))
            return null;
        final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
        action.setPerformingPlayer(self.getOwner());
        action.setText("Capture character");
        action.setActionMsg("Capture " + GameUtils.getCardLink(character));
        action.appendTargeting(
                new ChooseCardOnTableEffect(action, self.getOwner(), "Choose bounty hunter's location", locationFilter) {
                    @Override
                    protected void cardSelected(PhysicalCard location) {
                        action.appendEffect(
                                new CaptureCharacterFromLostInSpaceOrWeatherVaneEffect(action, character, location));
                    }
                }
        );
        return Collections.singletonList(action);
    }
}
