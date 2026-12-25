package com.gempukku.swccgo.cards.set1103.light;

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
 * Title: Traffic Control (V)
 * Text state: o (Original Virtual Set 3 slip (by 4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Watto's Box is suspended unless opponent occupies more battlegrounds than you.
 */
public class Card1103_023o extends Card1103_023 {
    public Card1103_023o() {
        super();
        setGameText("Plays on table. You lose no Force to opponent's Boonta Eve Podrace. Opponent's Force retrieval from Boonta Eve Podrace may not be canceled. Unless opponent occupies more battlegrounds than you, Watto's Box is suspended. When played from An Unusual Amount Of Fear, does not count against your thrice per game limit.");
        setTextState(new TextState("1103_23", "Printed",
                "Original Virtual Set 3 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new ModifyGameTextModifier(self, Filters.title(Title.An_Unusual_Amount_Of_Fear), ModifyGameTextType.LEGACY__AN_UNUSUAL_AMOUNT_OF_FEAR__THREE_IS_FOUR));
        modifiers.add(new NoForceLossFromCardModifier(self, Filters.Boonta_Eve_Podrace, playerId));
        modifiers.add(new ForceRetrievalFromCardMayNotBeCanceledModifier(self, Filters.Boonta_Eve_Podrace, opponent));
        modifiers.add(new SuspendsCardModifier(self, Filters.Wattos_Box, new NotCondition(new OccupiesMoreThanOpponentCondition(opponent, Filters.battleground))));
        return modifiers;
    }
}
