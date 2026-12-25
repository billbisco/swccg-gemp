package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.modifiers.MayNotDeployModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.NoForceLossFromCardModifier;
import com.gempukku.swccgo.logic.modifiers.NoForceLossFromForceDrainModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Imperial Entanglements (V)
 * Text state: o2 (PC errata, 17 July 2017; docs/legacy-versions.md "Text states")
 * <p>
 * Admiral's Orders are banned on your first turn only.
 */
public class Card201_039o2 extends Card201_039 {
    public Card201_039o2() {
        super();
        setGameText("Deploy Tatooine system (with Devastator there) and a Tatooine battleground site. For remainder of game, you may not deploy Sandwhirl, non-Imperial characters or starships, Jabba's Palace sites, or systems. While this side up, opponent loses no Force to Tatooine Occupation or your Force drains at Tatooine system. Once per turn, may [download] a Tatooine battleground site. You may not deploy Admiral's Orders on your first turn. Flip this card if you control three Tatooine sites and opponent controls fewer than three Tatooine sites.");
        setTextState(new TextState("201_39", "PC-E2",
                "PC errata, 17 July 2017",
                LocalDate.of(2017, 7, 17), LocalDate.of(2019, 2, 2)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new NoForceLossFromCardModifier(self, Filters.Tatooine_Occupation, opponent));
        modifiers.add(new NoForceLossFromForceDrainModifier(self, Filters.Tatooine_system, opponent));
        modifiers.add(new MayNotDeployModifier(self, Filters.Admirals_Order, new Condition() {
            @Override
            public boolean isFulfilled(GameState gameState, ModifiersQuerying modifiersQuerying) {
                return gameState.getPlayersLatestTurnNumber(self.getOwner()) <= 1;
            }
        }, playerId));
        return modifiers;
    }
}
