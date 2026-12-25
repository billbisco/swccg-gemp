package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.CancelCardActionBuilder;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 8
 * Text state: 208_49o (docs/legacy-versions.md "Text states")
 * <p>
 * Hoth: Ice Plains (5th Marker) (V) as first published: the Ice Storm sentence is Light Side game text of the site.
 */
public class Card208_049o extends Card208_049 {
    public Card208_049o() {
        setLocationDarkSideGameText("Once per game, may exchange an Interrupt from hand with bottom card of your Reserve Deck.");
        setLocationLightSideGameText("Ice Storm is canceled at Hoth sites.");
        setTextState(new TextState("208_49", "Printed",
                "PC card image uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 8 released 30 November 2017",
                LocalDate.of(2017, 11, 30), LocalDate.of(2022, 8, 30)));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextLightSideRequiredAfterTriggers(String playerOnLightSideOfLocation, SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        Filter iceStormAtHothSite = Filters.and(Filters.Ice_Storm, Filters.at(Filters.Hoth_site));

        // Check condition(s)
        if (TriggerConditions.isTableChanged(game, effectResult)
                && GameConditions.canTargetToCancel(game, self, iceStormAtHothSite)) {

            final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            // Build action using common utility
            CancelCardActionBuilder.buildCancelCardAction(action, iceStormAtHothSite, Title.Ice_Storm);
            return Collections.singletonList(action);
        }
        return null;
   }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextDarkSideRequiredAfterTriggers(String playerOnDarkSideOfLocation, SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }
}
