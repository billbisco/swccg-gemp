package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Program Trap (2_124, Dark Effect): "... 1 on your droid. When either player draws a destiny matching the number of
 * characters at same site, droid 'explodes' (all characters present with Effect are lost)." It is on Dark's
 * WED15-I7 'Septoid' Droid (2_109, power 1) at Light's Cloud City: Chasm Walkway with Darth Vader (1_168, power 6,
 * "adds 1 to each of your battle destiny draws") and Light's Luke Skywalker (1_19, power 3, forfeit 7): 3 characters.
 * Dark battles there and draws one battle destiny.
 */
final class TrapTable {
    private TrapTable() {
    }

    static VirtualTableScenario table() {
        return B21Table.open(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("trap", "2_124");
                    put("septoid", "2_109");
                    put("vader", "1_168");
                }});
    }

    /** Dark battles at the Chasm Walkway and draws a battle destiny of {@code destiny} (+1 from Vader). */
    static void darkDrawsBattleDestiny(VirtualTableScenario scn, int destiny) {
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSCard("septoid"));
        scn.AttachCardsTo(scn.GetDSCard("septoid"), scn.GetDSCard("trap"));
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(destiny);
        scn.DSChooseYes();
    }

    /**
     * After {@link #darkDrawsBattleDestiny} with 2 (+1 = 3, the 3 characters): the droid 'explodes'. Dark loses the
     * Septoid (with the trap), then Luke; Vader is lost last.
     */
    static void trapExplodes(VirtualTableScenario scn) {
        scn.PassAllResponsesUntil("Choose card to be lost");
        scn.DSChooseCard(scn.GetDSCard("septoid"));
        scn.PassAllResponsesUntil("Choose card to put on Lost Pile");
        scn.DSChooseCard(scn.GetDSCard("septoid"));
        scn.PassAllResponsesUntil("Choose card to be lost");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponsesUntil("Choose Battle action");
    }

    /**
     * After {@link #darkDrawsBattleDestiny} with 3 (+1 = 4): no explosion. Light draws no destiny; Dark's 7 + 4 = 11
     * against Luke's 3 leaves Light 4 attrition and 8 battle damage: Light forfeits Luke (forfeit 7) and loses 1 Force.
     */
    static void lukeIsForfeited(VirtualTableScenario scn) {
        scn.PassAllResponsesUntil("Do you want to draw 1 battle destiny?");
        scn.LSChooseNo();
        scn.PassAllResponsesUntil("Choose Force to lose or a card from battle to forfeit");
        assertEquals(4, scn.GetUnpaidLSAttrition());
        assertEquals(8, scn.GetUnpaidLSBattleDamage());
        scn.LSPayBattleDamageFromCardInPlay(scn.GetLSCard("luke"));
        scn.PassAllResponsesUntil("Choose Force to lose or a card from battle to forfeit");
        assertEquals(1, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
    }
}
