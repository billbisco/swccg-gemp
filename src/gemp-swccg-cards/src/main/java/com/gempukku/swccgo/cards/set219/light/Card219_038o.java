package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.cards.conditions.HereCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.conditions.UnlessCondition;
import com.gempukku.swccgo.logic.modifiers.DeployCostToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.EachBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.ForceDrainModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 19
 * Type: Location (System)
 * Title: Lothal
 * Text state: o (as first published)
 */
public class Card219_038o extends Card219_038 {
    public Card219_038o() {
        setLocationDarkSideGameText("Unless Chimaera or Thrawn here, Force drain -1 here.");
        setLocationLightSideGameText("Ghost deploys -2 here. While Ghost piloted here, opponent's battle destiny draws are -1 here.");
        setTextState(new TextState("219_38", "Printed",
                "PC card image, 10 August 2022",
                LocalDate.of(2022, 8, 10), LocalDate.of(2022, 12, 12)));
    }

    @Override
    protected List<Modifier> getGameTextDarkSideWhileActiveModifiers(String playerOnDarkSideOfLocation, SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new ForceDrainModifier(self, new UnlessCondition(new HereCondition(self, Filters.or(Filters.Thrawn, Filters.Chimaera))), -1, playerOnDarkSideOfLocation));
        return modifiers;
    }

    @Override
    protected List<Modifier> getGameTextLightSideWhileActiveModifiers(String playerOnLightSideOfLocation, SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new DeployCostToLocationModifier(self, Filters.Ghost, -2, Filters.here(self)));
        modifiers.add(new EachBattleDestinyModifier(self, self, new HereCondition(self, Filters.and(Filters.Ghost, Filters.piloted)), -1, game.getOpponent(playerOnLightSideOfLocation)));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextLightSideTopLevelActions(String playerOnLightSideOfLocation, SwccgGame game, PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }
}
