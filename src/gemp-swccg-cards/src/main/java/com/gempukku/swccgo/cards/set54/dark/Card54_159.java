package com.gempukku.swccgo.cards.set54.dark;

import com.gempukku.swccgo.cards.conditions.ControlsCondition;
import com.gempukku.swccgo.cards.conditions.OccupiesWithCondition;
import com.gempukku.swccgo.cards.set4.dark.Card4_159;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.modifiers.MayDeployOtherCardsAsReactToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.MayMoveOtherCardsAsReactToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.MayMoveOtherCardsAwayAsReactToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Revised Dagobah
 * Title: Executor: Comm Station
 * Text state: white-border reprint (as reprinted; docs/legacy-versions.md "Text states")
 * <p>
 * The Revised reprint says "Executor's location", so it works at a sector too, and on the Light Side "your
 * starships may move away from battle at Executor's location as a 'react'": they move away from a battle where
 * Executor is. On the current card (Card4_159) it is Executor's system, and the Light Side starships 'react' from
 * there to another location.
 */
public class Card54_159 extends Card4_159 {
    public Card54_159() {
        super();
        setLocationDarkSideGameText("If you occupy with Tarkin, Piett or any admiral, your starships may 'react' to Executor's location.");
        setLocationLightSideGameText("If you control, your starships may move away from battle at Executor's location as a 'react.'");
        setTextState(new TextState("4_159", "Revised",
                "Revised Dagobah reprint (Decipher, December 1999)",
                LocalDate.of(1999, 12, 1), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected List<Modifier> getGameTextDarkSideWhileActiveModifiers(String playerOnDarkSideOfLocation, SwccgGame game, PhysicalCard self) {
        Condition occupyWithTarkinPiettOrAnyAdmiral = new OccupiesWithCondition(playerOnDarkSideOfLocation, self,
                Filters.or(Filters.Tarkin, Filters.Piett, Filters.admiral));
        Filter yourStarship = Filters.and(Filters.your(playerOnDarkSideOfLocation), Filters.starship);
        Filter executorsLocation = Filters.sameLocationAs(self, Filters.Executor);

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayDeployOtherCardsAsReactToLocationModifier(self, "Deploy starship as a 'react'", occupyWithTarkinPiettOrAnyAdmiral, playerOnDarkSideOfLocation, yourStarship, executorsLocation));
        modifiers.add(new MayMoveOtherCardsAsReactToLocationModifier(self, "Move starship as a 'react'", occupyWithTarkinPiettOrAnyAdmiral, playerOnDarkSideOfLocation, yourStarship, executorsLocation));
        return modifiers;
    }

    @Override
    protected List<Modifier> getGameTextLightSideWhileActiveModifiers(String playerOnLightSideOfLocation, SwccgGame game, PhysicalCard self) {
        Filter yourStarshipAtExecutorsLocation = Filters.and(Filters.your(playerOnLightSideOfLocation), Filters.starship,
                Filters.at(Filters.sameLocationAs(self, Filters.Executor)));

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayMoveOtherCardsAwayAsReactToLocationModifier(self, "Move starship away as a 'react'", new ControlsCondition(playerOnLightSideOfLocation, self), playerOnLightSideOfLocation, yourStarshipAtExecutorsLocation, Filters.any));
        return modifiers;
    }
}
