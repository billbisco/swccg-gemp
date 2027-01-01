package com.gempukku.swccgo.cards.set1104.light;

import com.gempukku.swccgo.cards.conditions.AtCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.modifiers.AddsPowerToPilotedBySelfModifier;
import com.gempukku.swccgo.logic.modifiers.DefenseValueModifier;
import com.gempukku.swccgo.logic.modifiers.DockingBayTransitCostModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Tamizander Rey (V)
 * Text state: o (Original Virtual Set 4 slip (by 4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Characters who move with him use the reduced transit cost too.
 */
public class Card1104_018o extends Card1104_018 {
    public Card1104_018o() {
        super();
        setGameText("[Pilot] 2. Power and defense value + 2 at a docking bay. Your docking bay transit cost is - 3 for Rey and those moving with him.");
        setTextState(new TextState("1104_18", "Printed",
                "Original Virtual Set 4 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        Condition atDockingBay = new AtCondition(self, Filters.docking_bay);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new AddsPowerToPilotedBySelfModifier(self, 2));
        modifiers.add(new PowerModifier(self, atDockingBay, 2));
        modifiers.add(new DefenseValueModifier(self, atDockingBay, 2));
        modifiers.add(new DockingBayTransitCostModifier(self, Filters.or(self, Filters.and(Filters.your(self), Filters.atSameSite(self))), -3));
        return modifiers;
    }
}
