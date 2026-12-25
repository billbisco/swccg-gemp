package com.gempukku.swccgo.cards.set1110.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Luke (V)
 * Text state: o (Original Virtual Set 10 slip (17 July 2005); docs/legacy-versions.md "Text states")
 * <p>
 * Immune to attrition < 3.
 */
public class Card1110_005o extends Card1110_005 {
    public Card1110_005o() {
        super();
        setGameText("[Pilot] 3. Adds one battle destiny if with Biggs or piloting a T-16. While piloting a T-16 alone at Beggar's Canyon, to draw a card from Force pile or retrieve a Force, opponent must first use 1 Force. Once per game [download] any T-16 here. Immune to attrition < 3.");
        setTextState(new TextState("1110_5", "Printed",
                "Original Virtual Set 10 slip (17 July 2005)",
                LocalDate.of(2005, 7, 17), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>(super.getGameTextWhileActiveInPlayModifiers(game, self));
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, 3));
        return modifiers;
    }
}
