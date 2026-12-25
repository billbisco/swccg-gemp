package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.SuspendsCardModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 23
 * Type: Effect
 * Title: Ominous Rumors (V)
 * Text state: o1 (Players Committee errata E1): also suspends Perimeter Patrol
 */
public class Card223_019o1 extends Card223_019o {
    public Card223_019o1() {
        setGameText("Deploy on Bunker; may immediately take any one [Endor] or [Death Star II] card into hand from Force Pile; reshuffle. While an Imperial leader here, your total Force generation is +1. Perimeter Patrol is suspended. If opponent controls Bunker, place Effect in Used Pile. [Immune to Alter.]");
        setTextState(new TextState("223_19", "PC-E1",
                "Players Committee errata (E1), 29 December 2024",
                LocalDate.of(2024, 12, 29), LocalDate.of(2026, 3, 9)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>(super.getGameTextWhileActiveInPlayModifiers(game, self));
        modifiers.add(new SuspendsCardModifier(self, Filters.Perimeter_Patrol));
        return modifiers;
    }
}
