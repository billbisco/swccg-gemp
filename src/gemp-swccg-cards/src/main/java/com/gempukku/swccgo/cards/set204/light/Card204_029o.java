package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.DeployCostToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotBeTargetedByWeaponsModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 4
 * Text state: 204_29o (docs/legacy-versions.md "Text states")
 * <p>
 * Jakku: Rey's Encampment as first published: Rey's protection from weapons is Dark Side game text of the site.
 */
public class Card204_029o extends Card204_029 {
    public Card204_029o() {
        setLocationDarkSideGameText("If Rey present, she may not be targeted by weapons.");
        setLocationLightSideGameText("Once per game, may deploy Rey here from Reserve Deck; reshuffle. Rey deploys -2 here.");
        setTextState(new TextState("204_29", "Printed",
                "PC card image uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 4 released 29 June 2016",
                LocalDate.of(2016, 6, 29), LocalDate.of(2022, 8, 26)));
    }

    @Override
    protected List<Modifier> getGameTextDarkSideWhileActiveModifiers(String playerOnDarkSideOfLocation, SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new MayNotBeTargetedByWeaponsModifier(self, Filters.and(Filters.Rey, Filters.present(self))));
        return modifiers;
    }

    @Override
    protected List<Modifier> getGameTextLightSideWhileActiveModifiers(String playerOnLightSideOfLocation, SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new DeployCostToLocationModifier(self, Filters.Rey, -2, self));
        return modifiers;
    }
}
