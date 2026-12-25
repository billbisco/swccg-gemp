package com.gempukku.swccgo.cards.set2261.dark;

import com.gempukku.swccgo.cards.set601.dark.Card601_028;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.LegacyVersion;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.time.LocalDate;

/**
 * Set: Virtual Block 6.1
 * Type: Effect
 * Title: Tarkin's Bounty (V)
 * Preview of 1261_40: the Players Committee posted its text on 2009-05-30 (Virtual Set 18 preview set).
 * It takes the Astromech Shortage of Virtual Set 3 (1103_27); the released card takes the one of Virtual Block 1.
 * The preview is known as text only; no picture of it survives. Anything Goes only (docs/legacy-versions.md).
 */
public class Card2261_4040 extends Card601_028 {
    public Card2261_4040() {
        super();
        setGameText("Deploy on table. While you have 12 or fewer cards in hand, opponent may not peek at or remove those cards (except with Grimtaash). Each Amidala stacked on a Political Effect is a senator. Once per turn, may ▲ [Virtual Set 3] Astromech Shortage or lose 2 Force to cancel a Political Effect. (Immune to Alter.)");
        setLegacyVersion(new LegacyVersion("1261_40", "Preview",
                "PC preview of Virtual Set 18 (text posted 2009-05-30)", LocalDate.of(2009, 5, 30), LocalDate.of(2009, 9, 4)));
    }

    @Override
    protected Filter astromechShortage() {
        return Filters.and(Filters.title(Title.Astromech_Shortage), new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                return physicalCard.getBlueprint().getExpansionSet() == ExpansionSet.VIRTUAL_ORIGINAL_SET_3;
            }
        });
    }
}
