package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.cards.conditions.AtLeastNumberOfAlienSpeciesOnTableCondition;
import com.gempukku.swccgo.cards.evaluators.ConditionEvaluator;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.conditions.InBattleCondition;
import com.gempukku.swccgo.logic.modifiers.ForceDrainModifier;
import com.gempukku.swccgo.logic.modifiers.ForfeitModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.TotalBattleDestinyModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set 10: Ancient Watering Hole
 * Text state: o (as first published) (docs/legacy-versions.md "Text states")
 * Superseded by the Players Committee errata sheet (30 December 2024).
 */
public class Card210_007o extends Card210_007 {
    public Card210_007o() {
        super();
        setGameText("Deploy on table. Maz and your Rep are immune to attrition. While you have alien characters of five different species on table: your Force drains are +1, your total battle destiny is +1 (+2 if Maz or your Rep in battle), and your aliens are forfeit +1. [Immune to Alter.]");
        setTextState(new TextState("210_7", "Printed",
                "PC card image, 7 January 2019",
                LocalDate.of(2019, 1, 7), LocalDate.of(2024, 12, 30)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(final SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        PhysicalCard rep = game.getGameState().getRep(playerId);
        Filter yourRep = rep != null ? Filters.and(Filters.your(self), Filters.sameTitle(rep)) : Filters.none;
        Filter mazOrYourRep = Filters.or(Filters.Maz, yourRep);
        Condition fiveSpecies = new AtLeastNumberOfAlienSpeciesOnTableCondition(game, self, 5);

        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new ImmuneToAttritionModifier(self, mazOrYourRep));
        modifiers.add(new ForceDrainModifier(self, Filters.any, fiveSpecies, 1, playerId));
        modifiers.add(new TotalBattleDestinyModifier(self, Filters.any, fiveSpecies,
                new ConditionEvaluator(1, 2, new InBattleCondition(self, mazOrYourRep)), playerId));
        modifiers.add(new ForfeitModifier(self, Filters.and(Filters.your(self), Filters.alien), fiveSpecies, 1));
        return modifiers;
    }
}
