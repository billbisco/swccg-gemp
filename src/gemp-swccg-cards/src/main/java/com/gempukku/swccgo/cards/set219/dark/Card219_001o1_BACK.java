package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set 19: The Result Is Often Resentment
 * Text state: o1 (PC-E1; this side prints the same words as o) (docs/legacy-versions.md "Text states")
 */
public class Card219_001o1_BACK extends Card219_001o_BACK {
    public Card219_001o1_BACK() {
        super();
        setTextState(new TextState("219_1_BACK", "PC-E1",
                "PC card data for the 12 December 2022 image",
                LocalDate.of(2022, 12, 12), LocalDate.of(2024, 12, 30)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(Card219_001o1.mayNotDeployChiraneau(self));
        return modifiers;
    }
}
