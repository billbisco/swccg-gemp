package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.MoveCostModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Premiere
 * Title: Tonnika Sisters
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Tonnika Sisters]] and its image (Premiere-D-tonnikasisters-decipher-archive.gif); superseded by Decipher's Glossary Supplement errata (29 January 2002).
 * As printed, the Sisters require double Force to move; the errata dropped that.
 * Otherwise this state plays as the bare card (Card1_195).
 */
public class Card1_195o extends Card1_195 {
    public Card1_195o() {
        super();
        setGameText("Twice each turn during your control phase, you may use 2 Force to draw 2 destiny for 2 chances at a destiny = 2. If successful, may steal or destroy up to 2 weapons or 2 devices present. (Sisters are targeted as one character, but require double Force to move.)");
        setTextState(new TextState("1_195", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(2002, 1, 29)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>(super.getGameTextWhileActiveInPlayModifiers(game, self));
        // Double Force: 1 more on top of the 1 Force a character uses to move.
        modifiers.add(new MoveCostModifier(self, 1));
        return modifiers;
    }
}
