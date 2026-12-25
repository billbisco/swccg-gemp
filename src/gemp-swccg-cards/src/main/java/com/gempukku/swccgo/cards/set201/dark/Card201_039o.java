package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.NoForceLossFromCardModifier;
import com.gempukku.swccgo.logic.modifiers.NoForceLossFromForceDrainModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Imperial Entanglements (V)
 * Text state: o (Virtual Set 1 (Players Committee, March 2015); docs/legacy-versions.md "Text states")
 * <p>
 * Your Admiral's Orders are not banned, and the 7 side has no [download].
 */
public class Card201_039o extends Card201_039 {
    public Card201_039o() {
        super();
        setGameText("Deploy Tatooine (with Devastator there) and a Tatooine battleground site. For remainder of game, you may not deploy Sandwhirl, Jabba's Palace sites, non-Imperial characters, non-Imperial starships, or systems. Once per turn, may [download] a Tatooine battleground site. While this side up, opponent loses no Force to Tatooine Occupation or your Force drains at Tatooine system. Flip this card if you control three Tatooine sites and opponent controls less than three Tatooine sites.");
        setTextState(new TextState("201_39", "Printed",
                "Virtual Set 1 (Players Committee, March 2015)",
                LocalDate.of(2015, 3, 1), LocalDate.of(2016, 7, 1)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new NoForceLossFromCardModifier(self, Filters.Tatooine_Occupation, opponent));
        modifiers.add(new NoForceLossFromForceDrainModifier(self, Filters.Tatooine_system, opponent));
        return modifiers;
    }
}
