package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Luke Skywalker (V) */
public class Card_200_020_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "200_20"); // Luke Skywalker
                    put("spin", "7_85"); // Darklighter Spin
                    put("leia", "1_17"); // Leia Organa
                    put("xwing", "1_146"); // X-wing
                    put("red1", "9_81"); // Red Squadron 1
                    put("run", "2_42"); // Attack Run
                    put("torpedoes", "1_158"); // Proton Torpedoes
                    put("deathstar", "7_117"); // Death Star
                    put("trench", "2_62"); // Death Star: Trench
                    put("warroom", "1_139"); // Yavin 4: Massassi War Room
                    put("printed", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LukeSkywalkerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Luke Skywalker", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void LukeSkywalkerAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("card"));
        assertEquals(3 + 3, scn.GetPower(scn.GetLSCard("xwing")));
    }

    @Test
    public void LukeSkywalkerRetrievesOneForceOrTakesDarklighterSpinOncePerControlPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("card"));
        scn.SkipToLSTurn();
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Retrieve 1 Force");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSFiller(1));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void LukeSkywalkerTakesDarklighterSpinIntoHandInstead() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("spin"), scn.GetLSCard("leia"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Darklighter Spin");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("spin"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("spin"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    private boolean IsDeathStarBlownAway(String pilot) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("deathstar"));
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.MoveLocationToTable(scn.GetLSCard("warroom"));
        scn.AttachCardsTo(scn.GetLSCard("trench"), scn.GetLSCard("run"));
        scn.MoveCardsToLocation(scn.GetLSCard("deathstar"), scn.GetLSCard("red1"));
        scn.BoardAsPilot(scn.GetLSCard("red1"), scn.GetLSCard(pilot));
        scn.AttachCardsTo(scn.GetLSCard("red1"), scn.GetLSCard("torpedoes"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareLSDestiny(5);
        scn.PrepareLSDestiny(5);
        scn.LSUseCardAction(scn.GetLSCard("run"));
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose provide cover action");
        scn.PassResponses("Choose provide cover action");
        scn.PassAllResponses();
        return scn.AwaitingDSForceLossPayment();
    }

    @Test
    public void LukeSkywalkerAddsThreeToAttackRunTotalWhilePilotingLeadStarfighter() {
        assertTrue(IsDeathStarBlownAway("card"));
        assertFalse(IsDeathStarBlownAway("printed"));
    }
}
