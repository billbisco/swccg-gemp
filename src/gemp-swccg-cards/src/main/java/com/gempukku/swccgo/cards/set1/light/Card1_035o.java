package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.DefinedByGameTextDeployCostModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Electrobinoculars
 * Text state: o (Premiere Limited (Decipher, December 1995); docs/legacy-versions.md "Text states")
 * <p>
 * Costs 2 Force to deploy and 1 Force to peek; Premiere Unlimited (April 1996) swapped the two numbers.
 */
public class Card1_035o extends Card1_035 {
    public Card1_035o() {
        super();
        setGameText("Use 2 Force to deploy on any warrior. At any time, you may peek at the top card of your Reserve Deck by using 1 Force. You may choose to move that card to the top of your Force Pile.");
        setTextState(new TextState("1_35", "Printed",
                "Premiere Limited (Decipher, December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(1996, 4, 1)));
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new DefinedByGameTextDeployCostModifier(self, 2));
        return modifiers;
    }

    @Override
    protected int getForceToPeek() {
        return 1;
    }
}
