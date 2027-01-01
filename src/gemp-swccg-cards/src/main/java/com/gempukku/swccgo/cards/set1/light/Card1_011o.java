package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.cards.conditions.AboardCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.modifiers.AddsPowerToPilotedBySelfModifier;
import com.gempukku.swccgo.logic.modifiers.DrawsBattleDestinyIfUnableToOtherwiseModifier;
import com.gempukku.swccgo.logic.modifiers.ManeuverModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Premiere
 * Title: Han Solo
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Han Solo]] and its image (Premiere-L-hansolo-decipher-archive.gif); superseded by Decipher's Glossary Version 2.0 errata (November 1998).
 * As printed, the pilot bonus applies only to a starship he pilots ("any starship he pilots"); the errata made it anything he pilots, so vehicles too. "On Millennium Falcon" covers Han aboard it, also as a passenger; the errata says "when piloting Falcon".
 * Otherwise this state plays as the bare card (Card1_011).
 */
public class Card1_011o extends Card1_011 {
    public Card1_011o() {
        super();
        setGameText("Once during battle, may use 1 Force to cancel your previous destiny and draw again. Adds 2 to power of any starship he pilots. On Millennium Falcon, also adds 2 to maneuver and may draw one battle destiny if not able to otherwise.");
        setTextState(new TextState("1_11", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        Condition aboardFalcon = new AboardCondition(self, Filters.Falcon);

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new AddsPowerToPilotedBySelfModifier(self, 2, Filters.starship));
        modifiers.add(new ManeuverModifier(self, Filters.and(Filters.Falcon, Filters.hasAboard(self)), aboardFalcon, 2));
        modifiers.add(new DrawsBattleDestinyIfUnableToOtherwiseModifier(self, aboardFalcon, 1));
        return modifiers;
    }
}
