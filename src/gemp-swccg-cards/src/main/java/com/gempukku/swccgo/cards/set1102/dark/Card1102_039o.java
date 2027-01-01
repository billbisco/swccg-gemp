package com.gempukku.swccgo.cards.set1102.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.MayNotDeployToTargetModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotExistAtTargetModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Kitik Keed'kak (V)
 * Text state: o (Original Virtual Set 2 slip (by 4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * May not be aboard any starship, capital starships included.
 */
public class Card1102_039o extends Card1102_039 {
    public Card1102_039o() {
        super();
        setGameText("You may add X to attrition in battles at same site, where X = total number of opponent's characters present. May not be aboard starships or enclosed vehicles.");
        setTextState(new TextState("1102_39", "Printed",
                "Original Virtual Set 2 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayNotDeployToTargetModifier(self, Filters.or(Filters.starship, Filters.enclosed_vehicle)));
        return modifiers;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayNotExistAtTargetModifier(self, Filters.or(Filters.starship, Filters.enclosed_vehicle)));
        return modifiers;
    }
}
