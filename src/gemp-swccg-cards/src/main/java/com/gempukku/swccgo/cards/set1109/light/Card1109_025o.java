package com.gempukku.swccgo.cards.set1109.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.MovesForFreeModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Wicket (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Rebel scouts and Ewoks move for free on Endor.
 */
public class Card1109_025o extends Card1109_025 {
    public Card1109_025o() {
        super();
        setGameText("Deploys only on Endor. Rebel scouts and Ewoks on Endor move for free. Once during your deploy phase, may use 1 Force to [download] a unique (•) Ewok or Ewok weapon. Once per game, may use 3 Force to release a Rebel captive present on Endor.");
        setTextState(new TextState("1109_25", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MovesForFreeModifier(self, Filters.and(Filters.or(Filters.Ewok, Filters.and(Filters.Rebel, Filters.scout)), Filters.on(Title.Endor))));
        return modifiers;
    }
}
