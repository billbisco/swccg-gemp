package com.gempukku.swccgo.cards.set205.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.AddsDestinyToPowerModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToTitleModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set 5: Han, Chewie, And The Falcon (V)
 * Text state: o1 (PC-E1; 2 passengers, immune to attrition < 5) (docs/legacy-versions.md "Text states")
 */
public class Card205_007o1 extends Card205_007 {
    public Card205_007o1() {
        super();
        setGameText("May add 2 passengers. Permanent pilots are •Han and •Chewie, who provide total ability of 5. While in battle, adds one destiny to total power. Immune to Come With Me, Life Debt, and attrition < 5.");
        setPassengerCapacity(2);
        setTextState(new TextState("205_7", "PC-E1",
                "Players Committee \"Current Rulings and Errata\", 22 March 2020 (Tweak Set); the card image is of 12 May 2020 (Holotable a5142dd)",
                LocalDate.of(2020, 3, 22), LocalDate.of(2023, 12, 11)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<>();
        modifiers.add(new ImmuneToTitleModifier(self, Title.Come_With_Me));
        modifiers.add(new ImmuneToTitleModifier(self, Title.Life_Debt));
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, 5));
        modifiers.add(new AddsDestinyToPowerModifier(self, 1));
        return modifiers;
    }
}
