package com.gempukku.swccgo.cards.set204.dark;

import com.gempukku.swccgo.cards.evaluators.HereEvaluator;
import com.gempukku.swccgo.cards.evaluators.MinLimitEvaluator;
import com.gempukku.swccgo.cards.evaluators.NegativeEvaluator;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.DefenseValueModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 4
 * Text state: 204_40o (docs/legacy-versions.md "Text states")
 * <p>
 * First Order Stormtrooper as first published: counts every First Order stormtrooper here (any title, either side's), not
 * only copies of this card.
 */
public class Card204_040o extends Card204_040o1 {
    public Card204_040o() {
        setGameText("Deploys free to same site as a First Order leader. Opponent's characters here are defense value -1 for each First Order stormtrooper here (limit -3).");
        setTextState(new TextState("204_40", "Printed",
                "Virtual Set 4, 29 June 2016; Virtual Card Slips Master List, 6 August 2016",
                LocalDate.of(2016, 6, 29), LocalDate.of(2016, 11, 16)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new DefenseValueModifier(self, Filters.and(Filters.opponents(self), Filters.character, Filters.here(self)),
                new MinLimitEvaluator(new NegativeEvaluator(new HereEvaluator(self, Filters.and(Filters.First_Order_character, Filters.stormtrooper))), -3)));
        return modifiers;
    }
}
