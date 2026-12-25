package com.gempukku.swccgo.cards.set1103.dark;

import com.gempukku.swccgo.cards.conditions.CardsInHandEqualToOrMoreThanCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.NotCondition;
import com.gempukku.swccgo.logic.modifiers.MayNotBePlacedInUsedPileModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Hyperwave Scan (V)
 * Text state: o (Original Virtual Set 3 slip (by 4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Opponent may not place any card in your Used Pile (the later slip protects only Political Effects and the cards on them).
 */
public class Card1103_034o extends Card1103_034 {
    public Card1103_034o() {
        super();
        setGameText("Deploy on table. Once during opponent's move phase, you may use 3 Force to look at opponent's hand or place a Political Effect (and all cards on it) in owner's Used Pile. Opponent may not place cards in your Used Pile while you have fewer than 13 cards in hand. [Immune to Alter]");
        setTextState(new TextState("1103_34", "Printed",
                "Original Virtual Set 3 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        String playerId = self.getOwner();
        modifiers.add(new MayNotBePlacedInUsedPileModifier(self, Filters.your(playerId),
                new NotCondition(new CardsInHandEqualToOrMoreThanCondition(playerId, 13))));
        return modifiers;
    }
}
