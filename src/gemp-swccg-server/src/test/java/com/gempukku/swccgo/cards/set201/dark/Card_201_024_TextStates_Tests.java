package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.filters.Filters;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Djas Puhr (V): the first published text (201_24o) against today's card (201_24). */
public class Card_201_024_TextStates_Tests extends ModernTextStateSupport {
    @Test
    public void DjasPuhrOriginalTextIsNotAnAssassin() {
        var card = identity("201_24o", "Printed", "Power, defense value, and forfeit +1 for each [Dark Force] icon here. Your total ability may not be reduced at same site. Your Force drains here may not be canceled by [Reflections III] Leia.",
                Icon.ALIEN, Icon.WARRIOR, Icon.VIRTUAL_SET_1);
        characterStats(card, 4, 2, 4, 4);
        assertTrue(card.hasKeyword(Keyword.BOUNTY_HUNTER));
        assertFalse(card.hasKeyword(Keyword.ASSASSIN));
        assertTrue(LIBRARY.getSwccgoCardBlueprint("201_24").hasKeyword(Keyword.ASSASSIN));
    }

    @Test
    public void DjasPuhrOriginalIsNotAssassinInPlayAndGrowsWithDarkSideIcons() {
        for (String id : List.of("201_24o", "201_24")) {
            var scn = table(cards("leia=13_29", "door=8_69"), cards("djas=" + id));
            scn.MoveLocationToTable(scn.GetLSCard("door"));
            scn.MoveCardsToLocation(scn.GetLSCard("door"), scn.GetDSCard("djas"), scn.GetLSCard("leia"));
            assertEquals(!id.endsWith("o"), Filters.assassin.accepts(scn.game(), scn.GetDSCard("djas")));
            assertEquals(2 + 2, scn.GetPower(scn.GetDSCard("djas")));
            assertEquals(4 + 2, scn.GetDefense(scn.GetDSCard("djas")));
            assertEquals(4 + 2, scn.GetForfeit(scn.GetDSCard("djas")));
            assertEquals(4, querying(scn).getTotalAbilityAtLocation(scn.gameState(), DS, scn.GetLSCard("door")), E);
        }
    }
}
