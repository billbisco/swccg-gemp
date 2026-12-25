package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.cards.evaluators.PresentEvaluator;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Premiere
 * Title: EG-6 (Eegee-Six)
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[EG-6 (Eegee-Six)]] and its image (Premiere-D-eg6-decipher-archive.gif); superseded by the Players Committee errata (upper bound: Advanced Rulebook 2023 Appendix A, 30 July 2023).
 * As printed, EG-6 itself is power +1 for each droid present (either player's) that is not a power droid; the errata adds 1 to the power of each of your droids present instead.
 * Otherwise this state plays as the bare card (Card1_175).
 */
public class Card1_175o extends Card1_175 {
    public Card1_175o() {
        super();
        setGameText("Power +1 for each droid present, except power droids. * Destiny equals zero, but if drawn as a battle destiny where you have less power than opponent, your total power present is doubled (once per battle).");
        setTextState(new TextState("1_175", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(2023, 7, 30)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new PowerModifier(self, new PresentEvaluator(self, Filters.and(Filters.droid, Filters.except(Filters.power_droid)))));
        return modifiers;
    }
}
