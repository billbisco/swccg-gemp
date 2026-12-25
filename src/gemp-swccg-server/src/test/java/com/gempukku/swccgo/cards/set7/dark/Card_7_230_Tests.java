package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Imperial Propaganda */
public class Card_7_230_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kessel", "1_126"); // Kessel
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "7_230"); // Imperial Propaganda
                    put("other", "7_230"); // Imperial Propaganda
                    put("guard1", "1_194"); // Stormtrooper
                    put("guard2", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ImperialPropagandaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Imperial Propaganda", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    /** The opponent has drained for 3 while this player occupies the given number of battlegrounds. */
    private VirtualTableScenario GetDrained(int battlegrounds, boolean otherOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("guard1"));
        if (battlegrounds > 1) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("guard2"));
        if (otherOnTable) scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("other"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        assertEquals(3, scn.GetForceDrainTotal());
        scn.DSPayRemainingForceLossFromReserveDeck();
        return scn;
    }

    @Test
    public void ImperialPropagandaDeploysOnDrainedLocationAndMakesOpponentLoseTwoForce() {
        var scn = GetDrained(2, false);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("kessel"), scn.GetDSCard("card")));
        int life = scn.GetLSLifeForceRemaining();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(life - 2, scn.GetLSLifeForceRemaining());
    }

    @Test
    public void ImperialPropagandaMakesOpponentLoseTwoForceForEachCopyOnTable() {
        var scn = GetDrained(2, true);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        int life = scn.GetLSLifeForceRemaining();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(life - 4, scn.GetLSLifeForceRemaining());
    }

    @Test
    public void ImperialPropagandaNeedsTwoOccupiedBattlegrounds() {
        var scn = GetDrained(1, false);
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("card"));
    }
}
