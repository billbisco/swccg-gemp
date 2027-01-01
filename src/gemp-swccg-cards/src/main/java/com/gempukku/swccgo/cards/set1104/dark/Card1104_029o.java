package com.gempukku.swccgo.cards.set1104.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.CalculationTotalModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextModifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Blizzard 2 (V)
 * Text state: o (Original Virtual Set 4 slip (by 4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Walker Barrage at the same site need not target a weapon and may not randomly select Jedi.
 */
public class Card1104_029o extends Card1104_029 {
    public Card1104_029o() {
        super();
        setGameText("May add 1 pilot and 8 passengers. Immune to attrition < 4. Permanent pilot provides ability of 2. Once during your control phase, may [upload] Trample or Walker Barrage. Adds 2 to Walker Barrage at same site, which need not target a weapon and may not randomly select Jedi.");
        setTextState(new TextState("1104_29", "Printed",
                "Original Virtual Set 4 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new CalculationTotalModifier(self, Filters.and(Filters.Walker_Barrage, Filters.cardBeingPlayedTargeting(self, self)), 2));
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, 4));
                modifiers.add(new ModifyGameTextModifier(self, self, ModifyGameTextType.LEGACY__WALKER_BARRAGE__NEED_NOT_TARGET_WEAPON));
        return modifiers;
    }
}
