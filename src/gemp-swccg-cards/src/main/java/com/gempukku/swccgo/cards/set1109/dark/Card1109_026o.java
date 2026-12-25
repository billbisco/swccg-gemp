package com.gempukku.swccgo.cards.set1109.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.ForceRetrievalImmuneToSecretPlansModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: A Bright Center To The Universe (V)
 * Text state: o (Original Virtual Set 9 slip (May 2005); docs/legacy-versions.md "Text states")
 * <p>
 * The retrieval is free: opponent's Secret Plans does not make you use Force for it.
 */
public class Card1109_026o extends Card1109_026 {
    public Card1109_026o() {
        super();
        setGameText("Deploy on table. While you control more battlegrounds than opponent, if you just lost Force to a Force drain, once per turn you may retrieve (for free, and may not be canceled) X Force, where X is the total bonus associated with that Force drain.");
        setTextState(new TextState("1109_26", "Printed",
                "Original Virtual Set 9 slip (May 2005)",
                LocalDate.of(2005, 5, 1), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new ForceRetrievalImmuneToSecretPlansModifier(self, self));
        return modifiers;
    }
}
