package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.cards.conditions.OccupiesCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.conditions.UnlessCondition;
import com.gempukku.swccgo.logic.modifiers.DeployCostToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotDeployToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.MoveCostToLocationModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 19
 * Type: Location (Site)
 * Title: Lothal: Jedi Temple
 * Text state: o (as first published): +3 Force instead of +2
 */
public class Card219_041o extends Card219_041 {
    public Card219_041o() {
        setLocationLightSideGameText("Ezra and Kanan deploy -1 here. Unless you occupy, Vader may not deploy here and opponent's characters, vehicles, and starships deploy and move to here for +3 Force.");
        setTextState(new TextState("219_41", "Printed",
                "PC card image, 10 August 2022",
                LocalDate.of(2022, 8, 10), LocalDate.of(2022, 10, 7)));
    }

    @Override
    protected List<Modifier> getGameTextLightSideWhileActiveModifiers(String playerOnLightSideOfLocation, SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        DeployCostToLocationModifier ezraAndKanan = new DeployCostToLocationModifier(self, Filters.or(Filters.Ezra, Filters.Kanan),  -1, self);
        ezraAndKanan.setClauseIdentity("ezra-and-kanan");
        modifiers.add(ezraAndKanan);
        Condition unlessYouOccupyCondition = new UnlessCondition(new OccupiesCondition(playerOnLightSideOfLocation, self));
        Filter opponentsCharacterVehicleOrStarship = Filters.and(Filters.opponents(playerOnLightSideOfLocation), Filters.or(Filters.character, Filters.vehicle, Filters.starship));
        modifiers.add(new MayNotDeployToLocationModifier(self, Filters.Vader, unlessYouOccupyCondition, self));
        DeployCostToLocationModifier opponentsCards = new DeployCostToLocationModifier(self, opponentsCharacterVehicleOrStarship, unlessYouOccupyCondition,3, self);
        opponentsCards.setClauseIdentity("opponents-cards");
        modifiers.add(opponentsCards);
        modifiers.add(new MoveCostToLocationModifier(self, opponentsCharacterVehicleOrStarship, unlessYouOccupyCondition, 3, self));
        return modifiers;
    }
}
