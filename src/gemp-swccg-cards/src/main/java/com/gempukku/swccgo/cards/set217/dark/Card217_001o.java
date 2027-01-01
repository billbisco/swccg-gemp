package com.gempukku.swccgo.cards.set217.dark;

import com.gempukku.swccgo.cards.conditions.BlownAwayCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.TotalBattleDestinyModifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set 17: An Effective Demonstration
 * Text state: o (as first published) (docs/legacy-versions.md "Text states")
 */
public class Card217_001o extends Card217_001 {
    public Card217_001o() {
        super();
        setGameText("Deploy on table. Attempts to 'blow away' Alderaan are +5. If Alderaan has been 'blown away,' adds one [Light Side] icon at Death Star system and opponent's total battle destiny is -1. Once per game, may [upload] Superlaser. [Immune to Alter.]");
        setTextState(new TextState("217_1", "Printed",
                "PC card image, 21 December 2021",
                LocalDate.of(2021, 12, 21), LocalDate.of(2022, 12, 12)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>(super.getGameTextWhileActiveInPlayModifiers(game, self));
        modifiers.add(new TotalBattleDestinyModifier(self, new BlownAwayCondition(Filters.title(Title.Alderaan, true)), -1, game.getOpponent(self.getOwner())));
        return modifiers;
    }
}
