package com.gempukku.swccgo.cards.set3.light;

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
 * Set: Hoth
 * Title: Commander Luke Skywalker
 * Text state: o (as printed, November 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Commander Luke Skywalker]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed he adds 3 only to power of a starship he pilots (the errata: "anything he pilots"). "On Rogue 1" is played as
 * piloting Rogue 1, as the Glossary worded it.
 */
public class Card3_003o extends Card3_003 {
    public Card3_003o() {
        super();
        setGameText("Deploy only on Hoth, but may move elsewhere. Adds 3 to power of any starship he pilots. On Rogue 1, also adds 2 to maneuver. Immune to attrition < 3. Forfeit +1 to all other Rogue Squadron pilots and gunners at same Hoth site.");
        setTextState(new TextState("3_3", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>(super.getGameTextWhileActiveInPlayModifiers(game, self));
        modifiers.removeIf(modifier -> modifier instanceof AddsPowerToPilotedBySelfModifier);
        modifiers.add(new AddsPowerToPilotedBySelfModifier(self, 3, Filters.starship));
        return modifiers;
    }
}
