package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Premiere
 * Title: Hydroponics Station
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Hydroponics Station]] and its image (Premiere-L-hydroponicsstation-decipher-archive.gif); superseded by Decipher's Glossary Supplement errata (29 January 2002).
 * As printed, the card may be drawn whenever you activate Force (also outside your activate phase); the errata limits it to your activate phase.
 * Otherwise this state plays as the bare card (Card1_037).
 */
public class Card1_037o extends Card1_037 {
    public Card1_037o() {
        super();
        setGameText("Use 1 Force to deploy on any exterior Tatooine site. Cannot be moved. When activating Force, the first card may be drawn directly into your hand. If a Vaporator is on the table, the second card may also be drawn directly into your hand.");
        setTextState(new TextState("1_37", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(2002, 1, 29)));
    }

    @Override
    protected boolean mayDrawForceActivatedNow(SwccgGame game, String playerId) {
        return true;
    }

    /** GameConditions.forceActivatedThisPhase counts the whole turn; here each phase in which you activate Force counts anew. */
    @Override
    protected int getForceActivatedCount(SwccgGame game, String playerId) {
        return game.getModifiersQuerying().getForceActivatedThisPhase(playerId);
    }
}
