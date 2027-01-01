package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.Agenda;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.AgendaModifier;
import com.gempukku.swccgo.logic.modifiers.DeploysFreeAboardModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 4
 * Text state: 204_10o (docs/legacy-versions.md "Text states")
 * <p>
 * Senator Mon Mothma as first published: deploys free (not -1) aboard your capital starship.
 * Superseded by the Players Committee errata sheet (8 December 2019).
 */
public class Card204_010o extends Card204_010 {
    public Card204_010o() {
        setGameText("Agenda: rebellion. Deploys free aboard your capital starship. Once per turn, while in a senate majority (or Stolen Data Tapes on table), may take your just drawn battle destiny into hand. Once per game, may [download] Chandrila.");
        setTextState(new TextState("204_10", "Printed",
                "PC card image uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 4 released 29 June 2016",
                LocalDate.of(2016, 6, 29), LocalDate.of(2019, 12, 8)));
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new AgendaModifier(self, Agenda.REBELLION));
        modifiers.add(new DeploysFreeAboardModifier(self, Filters.and(Filters.your(self), Filters.capital_starship)));
        return modifiers;
    }
}
