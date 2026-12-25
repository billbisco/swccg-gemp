package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.cards.conditions.AtCondition;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.AttemptToBlowAwayShieldGateTotalModifier;
import com.gempukku.swccgo.logic.modifiers.CancelImmunityToAttritionModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 9
 * Type: Starship
 * Subtype: Capital
 * Title: Lightmaker
 * Text state: o (Printed, 6 July 2018; docs/legacy-versions.md "Text states")
 * <p>
 * As first printed: adds 2 to attempts to 'blow away' Shield Gate while at Scarif, and does not add to attrition
 * (PC-E1, 30 December 2024).
 */
public class Card209_030o extends Card209_030 {
    public Card209_030o() {
        super();
        setGameText("Permanent pilot provides ability of 2. Cancels opponent's immunity to attrition here. While at Scarif, adds 2 to attempts to 'blow away' Shield Gate.");
        setTextState(new TextState("209_30", "Printed",
                "PC card image by 8 July 2018 (Virtual Set 9, 6 July 2018); same words on the image of 10 July 2022",
                LocalDate.of(2018, 7, 6), LocalDate.of(2024, 12, 30)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new CancelImmunityToAttritionModifier(self, Filters.and(Filters.opponents(self), Filters.atSameLocation(self))));
        modifiers.add(new AttemptToBlowAwayShieldGateTotalModifier(self, new AtCondition(self, Title.Scarif), 2));
        return modifiers;
    }
}
