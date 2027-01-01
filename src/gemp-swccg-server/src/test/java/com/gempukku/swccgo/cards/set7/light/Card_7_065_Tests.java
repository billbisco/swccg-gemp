package com.gempukku.swccgo.cards.set7.light;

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

/** Imperial Atrocity */
public class Card_7_065_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_65"); // Imperial Atrocity
                    put("other", "7_65"); // Imperial Atrocity
                    put("guard1", "1_28"); // Rebel Trooper
                    put("guard2", "1_28"); // Rebel Trooper
                    put("room", "1_139"); // Yavin 4: Massassi War Room
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("presence", "1_227"); // Presence Of The Force
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ImperialAtrocityStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Imperial Atrocity", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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
        scn.MoveLocationToTable(scn.GetLSCard("room"));
        scn.AttachCardsTo(scn.GetLSCard("room"), scn.GetDSCard("presence"));
        scn.MoveCardsToLocation(scn.GetLSCard("room"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("guard1"));
        if (battlegrounds > 1) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("guard2"));
        if (otherOnTable) scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("other"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSCard("room"));
        scn.PassAllResponses();
        assertEquals(3, scn.GetForceDrainTotal());
        scn.LSPayRemainingForceLossFromReserveDeck();
        return scn;
    }

    @Test
    public void ImperialAtrocityDeploysOnDrainedLocationAndMakesOpponentLoseTwoForce() {
        var scn = GetDrained(2, false);
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("room"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("room"), scn.GetLSCard("card")));
        int life = scn.GetDSLifeForceRemaining();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(life - 2, scn.GetDSLifeForceRemaining());
    }

    @Test
    public void ImperialAtrocityMakesOpponentLoseTwoForceForEachCopyOnTable() {
        var scn = GetDrained(2, true);
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("room"));
        scn.PassAllResponses();
        int life = scn.GetDSLifeForceRemaining();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(life - 4, scn.GetDSLifeForceRemaining());
    }

    @Test
    public void ImperialAtrocityNeedsTwoOccupiedBattlegrounds() {
        var scn = GetDrained(1, false);
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("card"));
    }
}
