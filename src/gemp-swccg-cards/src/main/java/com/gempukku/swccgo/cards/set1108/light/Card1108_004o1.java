package com.gempukku.swccgo.cards.set1108.light;

import com.gempukku.swccgo.cards.evaluators.CardMatchesEvaluator;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.DeployCostModifier;
import com.gempukku.swccgo.logic.modifiers.ForfeitModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Bargaining Table (V)
 * Text state: o1 (Original Virtual Set 8 slip (4 December 2006); docs/legacy-versions.md "Text states")
 * <p>
 * Smugglers get the deploy and forfeit bonus too.
 */
public class Card1108_004o1 extends Card1108_004 {
    public Card1108_004o1() {
        super();
        setGameText("Deploy on table. Your unique (•) aliens are forfeit +1. Your unique (•) aliens with printed deploy costs greater than or equal to printed forfeit are deploy -1 and forfeit +1. During your deploy phase, may [download] one Attark, Crell, Ghoel, Laudica, Leslomy, Loje, or Vul. [Immune to Alter]");
        setTextState(new TextState("1108_4", "PC-E1",
                "Original Virtual Set 8 slip (4 December 2006)",
                LocalDate.of(2006, 12, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        Filter uniqueAliens = Filters.and(Filters.your(self), Filters.unique, Filters.alien);
        Filter printedDeployAtLeastForfeit = new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                Float deploy = physicalCard.getBlueprint().getDeployCost();
                Float forfeit = physicalCard.getBlueprint().getForfeit();
                return deploy != null && forfeit != null && deploy >= forfeit;
            }
        };

        List<Modifier> modifiers = new LinkedList<Modifier>();
        Filter costlyNonSmugglers = Filters.and(uniqueAliens, printedDeployAtLeastForfeit);
        modifiers.add(new ForfeitModifier(self, uniqueAliens, new CardMatchesEvaluator(1, 2, costlyNonSmugglers)));
        modifiers.add(new DeployCostModifier(self, costlyNonSmugglers, -1));
        return modifiers;
    }
}
