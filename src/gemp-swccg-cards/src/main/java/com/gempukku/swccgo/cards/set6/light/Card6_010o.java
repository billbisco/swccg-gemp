package com.gempukku.swccgo.cards.set6.light;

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
 * Title: Devaronian
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed, the pilot bonus is "any starship"; Decipher's Glossary 2.0 (November 1998) made it "anything", so this state
 * adds power only to starships it pilots and otherwise plays as the current card.
 */
public class Card6_010o extends Card6_010 {
    public Card6_010o() {
        super();
        setGameText("Power +2 at Mos Eisley, any mobile site or any docking bay. Adds 2 to power of any starship he pilots. When playing sabacc, may use clone cards to 'clone' his own destiny number.");
        setTextState(new TextState("6_10", "Printed",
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
