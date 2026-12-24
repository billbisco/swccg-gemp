package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.cards.conditions.AboardCondition;
import com.gempukku.swccgo.cards.conditions.EscortingCaptiveCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.modifiers.AddsPowerToPilotedBySelfModifier;
import com.gempukku.swccgo.logic.modifiers.DefinedByGameTextLandspeedModifier;
import com.gempukku.swccgo.logic.modifiers.DrawsBattleDestinyIfUnableToOtherwiseModifier;
import com.gempukku.swccgo.logic.modifiers.ForfeitModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.ManeuverModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Cloud City
 * Title: Boba Fett
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed, Fett adds power only to starships he pilots (not vehicles), and the Slave I bonuses apply whenever he is
 * "on Slave I", even as a passenger (the errata made it "when piloting").
 */
public class Card5_091o extends Card5_091 {
    public Card5_091o() {
        super();
        setGameText("Adds 3 to power of any starship he pilots. On Slave I, also adds 2 to maneuver and draws one battle destiny if not able to otherwise. When escorting a captive, captive is forfeit +5. May 'fly' (landspeed = 3). Immune to attrition < 3.");
        setTextState(new TextState("5_91", "Printed",
                "Cloud City printing (Decipher, November 1997)",
                LocalDate.of(1997, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        Condition aboardSlaveI = new AboardCondition(self, Filters.Slave_I);

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new AddsPowerToPilotedBySelfModifier(self, 3, Filters.starship));
        modifiers.add(new ManeuverModifier(self, Filters.and(Filters.Slave_I, Filters.hasAboard(self)), aboardSlaveI, 2));
        modifiers.add(new DrawsBattleDestinyIfUnableToOtherwiseModifier(self, aboardSlaveI, 1));
        modifiers.add(new ForfeitModifier(self, Filters.escortedBy(self), new EscortingCaptiveCondition(self), 5));
        modifiers.add(new DefinedByGameTextLandspeedModifier(self, 3));
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, 3));
        return modifiers;
    }
}
