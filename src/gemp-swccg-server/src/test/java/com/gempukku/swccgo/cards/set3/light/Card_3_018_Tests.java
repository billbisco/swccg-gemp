package com.gempukku.swccgo.cards.set3.light;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("romas", "3_18");
                    put("xwing", "1_146");
                    put("yavin", "1_135");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("bike", "8_169");
                    put("scout", "8_92");
                    put("trooper", "1_194");
                    put("mosEisley", "1_295");
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void RomasLockNavanderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("romas").getBlueprint();

        assertEquals("Romas \"Lock\" Navander", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.HOTH);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void RomasLockNavanderAddsOneToPowerAndManeuverOfAnythingPiloted() {
        var scn = GetScenario();
        var romas = scn.GetLSCard("romas");
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, xwing);
        scn.BoardAsPilot(xwing, romas);
        assertEquals(4, scn.GetPower(xwing));
        assertEquals(5, scn.GetManeuver(xwing));
    }

    private VirtualTableScenario SpeederBikeCouldReact(boolean romasAtBattle, boolean romasAtBike) {
        var scn = GetScenario();
        var romas = scn.GetLSCard("romas");
        var han = scn.GetLSCard("han");
        var bike = scn.GetDSCard("bike");
        var scout = scn.GetDSCard("scout");
        var trooper = scn.GetDSCard("trooper");
        var mosEisley = scn.GetDSCard("mosEisley");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(dsSite, bike);
        scn.BoardAsPilot(bike, scout);
        scn.MoveCardsToLocation(mosEisley, trooper, han);
        scn.MoveCardsToLocation(romasAtBattle ? mosEisley : romasAtBike ? dsSite : lsSite, romas);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.LSUseCardAction(mosEisley, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSExpectDecision("attle");
        return scn;
    }

    @Test
    public void RomasLockNavanderPreventsOpponentFromReactingToOrFromSameLocation() {
        //test1: Romas elsewhere; test2: at the battle; test3: at the Speeder Bike
        var scn = SpeederBikeCouldReact(false, false);
        var bike = scn.GetDSCard("bike");
        assertTrue(scn.DSCardActionAvailable(bike)); //test1
        scn = SpeederBikeCouldReact(true, false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("bike"))); //test2
        scn = SpeederBikeCouldReact(false, true);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("bike"))); //test3
    }
}
