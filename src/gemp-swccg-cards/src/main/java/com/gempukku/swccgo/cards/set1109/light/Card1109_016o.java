package com.gempukku.swccgo.cards.set1109.light;

import com.gempukku.swccgo.cards.conditions.DuringBattleAtCondition;
import com.gempukku.swccgo.cards.conditions.OccupiesCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.AndCondition;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.conditions.InBattleCondition;
import com.gempukku.swccgo.logic.modifiers.AddsDestinyToPowerModifier;
import com.gempukku.swccgo.logic.modifiers.ForceDrainModifier;
import com.gempukku.swccgo.logic.modifiers.ForceGenerationModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.TotalBattleDestinyModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: No Questions Asked (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Starships piloted by aliens are immune too; while you occupy Corellia, a Corellian or alien pilot in a system or sector battle adds a destiny to power only and 3 to total battle destiny.
 */
public class Card1109_016o extends Card1109_016 {
    public Card1109_016o() {
        super();
        setGameText("Players generate +1 Force at every system they occupy. Any starship piloted by a Corellian (or alien) is immune to attrition < 4. While you occupy Corellia system: You may add 1 to your Force drains at Corellia battleground sites; During battles at a system or sector, your Corellian or alien pilot may add one destiny draw to power only and add 3 to your total battle destiny.");
        setTextState(new TextState("1109_16", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        Filter pilot = Filters.or(Filters.Corellian, Filters.alien);
        modifiers.add(new ForceGenerationModifier(self, Filters.and(Filters.system, Filters.occupies(playerId)), 1, playerId));
        modifiers.add(new ForceGenerationModifier(self, Filters.and(Filters.system, Filters.occupies(opponent)), 1, opponent));
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, Filters.and(Filters.starship, Filters.hasPiloting(self, pilot)), 4));
        Condition corelliaOccupied = new OccupiesCondition(playerId, Filters.Corellia_system);
        modifiers.add(new ForceDrainModifier(self, Filters.and(Filters.battleground_site, Filters.relatedSiteTo(self, Filters.Corellia_system)), corelliaOccupied, 1, playerId));
        Condition pilotInBattle = new AndCondition(corelliaOccupied, new DuringBattleAtCondition(Filters.or(Filters.system, Filters.sector)),
                new InBattleCondition(self, Filters.and(Filters.your(self), pilot, Filters.piloting(Filters.any))));
        modifiers.add(new AddsDestinyToPowerModifier(self, pilotInBattle, 1, playerId));
        modifiers.add(new TotalBattleDestinyModifier(self, pilotInBattle, 3, playerId));
        return modifiers;
    }
}
