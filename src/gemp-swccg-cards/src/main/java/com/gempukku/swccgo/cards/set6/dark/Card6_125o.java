package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.AddsPowerToPilotedBySelfModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Jabba's Palace
 * Title: Thul Fain
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed, the pilot bonus is "any starship"; Decipher's Glossary 2.0 (November 1998) made it "anything", so this state
 * adds power only to starships it pilots and otherwise plays as the current card.
 */
public class Card6_125o extends Card6_125 {
    public Card6_125o() {
        super();
        setGameText("Deploys free to your [Independent] starship. Adds 2 to power of any starship he pilots. When with Lieutenant Tanbris in a battle at a system, adds 2 to each of your battle destiny draws.");
        setTextState(new TextState("6_125", "Printed",
                "Jabba's Palace printing (Decipher, 29 April 1998)",
                LocalDate.of(1998, 4, 29), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        // As printed, the pilot bonus applies only to starships (the errata made it "anything").
        List<Modifier> modifiers = new LinkedList<Modifier>(super.getGameTextWhileActiveInPlayModifiers(game, self));
        modifiers.removeIf(modifier -> modifier instanceof AddsPowerToPilotedBySelfModifier);
        modifiers.add(0, new AddsPowerToPilotedBySelfModifier(self, 2, Filters.starship));
        return modifiers;
    }
}
