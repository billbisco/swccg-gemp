package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.MoveCostFromLocationUsingLandspeedModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: No One To Stop Us This Time (V)
 * Text state: o2 (PC errata, 17 July 2017; docs/legacy-versions.md "Text states")
 * <p>
 * Admiral's Orders are banned on your first turn only.
 */
public class Card201_039o2_BACK extends Card201_039_BACK {
    public Card201_039o2_BACK() {
        super();
        setGameText("While this side up, once during your control phase, may peek at up to X cards from the top of your Reserve Deck, where X = number of Tatooine locations you occupy; take one into hand and shuffle your Reserve Deck. Once per turn, may [download] a Tatooine battleground site. Opponent's characters require +1 Force to move from Tatooine sites using their landspeed. During your draw phase, you may retrieve one trooper. Flip this card if opponent controls more Tatooine sites than you.");
        setTextState(new TextState("201_39_BACK", "PC-E2",
                "PC errata, 17 July 2017",
                LocalDate.of(2017, 7, 17), LocalDate.of(2019, 2, 2)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MoveCostFromLocationUsingLandspeedModifier(self, Filters.and(Filters.opponents(self), Filters.character), 1, Filters.Tatooine_site));
        return modifiers;
    }
}
