package com.gempukku.swccgo.cards.set1103.dark;

import com.gempukku.swccgo.cards.conditions.OccupiesMoreThanOpponentCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.NotCondition;
import com.gempukku.swccgo.logic.modifiers.ForceRetrievalFromCardMayNotBeCanceledModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextModifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import com.gempukku.swccgo.logic.modifiers.NoForceLossFromCardModifier;
import com.gempukku.swccgo.logic.modifiers.SuspendsCardModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Reactor Terminal (V)
 * Text state: o (Original Virtual Set 3 slip (by 4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * I Did It! is suspended when both players occupy the same number of battlegrounds too.
 */
public class Card1103_042o extends Card1103_042 {
    public Card1103_042o() {
        super();
        setGameText("Plays on table. You lose no Force to opponent's Boonta Eve Podrace. Opponent's Force retrieval from Boonta Eve Podrace may not be canceled. Unless opponent occupies more battlegrounds than you do, I Did It! is suspended. When played from Fear Is My Ally, does not count against your thrice per game limit.");
        setTextState(new TextState("1103_42", "Printed",
                "Original Virtual Set 3 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new ModifyGameTextModifier(self, Filters.title(Title.Fear_Is_My_Ally), ModifyGameTextType.LEGACY__FEAR_IS_MY_ALLY__THREE_IS_FOUR));
        modifiers.add(new NoForceLossFromCardModifier(self, Filters.Boonta_Eve_Podrace, playerId));
        modifiers.add(new ForceRetrievalFromCardMayNotBeCanceledModifier(self, Filters.Boonta_Eve_Podrace, opponent));
        modifiers.add(new SuspendsCardModifier(self, Filters.I_Did_It, new NotCondition(new OccupiesMoreThanOpponentCondition(opponent, Filters.battleground))));
        return modifiers;
    }
}
