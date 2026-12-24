package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("spinning", "14_1");
                    put("naboo", "12_78");
                    put("n1", "12_90");
                    put("xwing", "1_146");
                    put("bay", "1_129");
                    put("falcon", "9_74");
                    put("speeder", "1_149");
                }},
                new HashMap<>() {{
                    put("droid", "12_181");
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void IllTrySpinningStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("spinning").getBlueprint();

        assertEquals("I'll Try Spinning", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ADMIRALS_ORDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.ADMIRALS_ORDER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private VirtualTableScenario AtNaboo() {
        var scn = GetScenario();
        var naboo = scn.GetLSCard("naboo");
        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(naboo, scn.GetLSCard("n1"), scn.GetDSCard("tie"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("spinning"));
        return scn;
    }

    private void Spin(VirtualTableScenario scn, int lightDestiny, int darkDestiny) {
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(lightDestiny);
        scn.PrepareDSDestiny(darkDestiny);
        scn.LSUseCardAction(scn.GetLSCard("spinning"));
        scn.LSChooseCard(scn.GetLSCard("n1"));
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.PassAllResponses();
    }

    @Test
    public void IllTrySpinningLosesStarshipWithLowestTotal() {
        //test1: 0 + power 3 + maneuver 4 is more than 5 + power 1
        //test2: 0 + 7 is less than 7 + 1
        //test3: 0 + 7 is equal to 6 + 1, nothing is lost
        var scn = AtNaboo();
        Spin(scn, 0, 5);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("tie")); //test1
        assertAtLocation(scn.GetLSCard("naboo"), scn.GetLSCard("n1"));
        scn = AtNaboo();
        Spin(scn, 0, 7);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("n1")); //test2
        assertAtLocation(scn.GetLSCard("naboo"), scn.GetDSCard("tie"));
        scn = AtNaboo();
        Spin(scn, 0, 6);
        assertAtLocation(scn.GetLSCard("naboo"), scn.GetLSCard("n1"), scn.GetDSCard("tie")); //test3
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("spinning")));
    }

    @Test
    public void IllTrySpinningTargetsOnlyN1StarfighterAtSameSystem() {
        var scn = GetScenario();
        //test1: the N-1 is at another system, the X-wing is no N-1
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("naboo"));
        scn.MoveCardsToLocation(scn.GetLSCard("naboo"), scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("n1"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("spinning"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("spinning"))); //test1
    }

    @Test
    public void IllTrySpinningMakesLandedStarfightersAndVehiclesAboardStarshipsForfeitZero() {
        //test1: landed starfighters of both players; test2: vehicle aboard a starship; test3: neither landed nor aboard
        var scn = GetScenario();
        var bay = scn.GetLSCard("bay");
        var speeder = scn.GetLSCard("speeder");
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, scn.GetLSCard("xwing"), scn.GetDSCard("tie"), speeder);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("n1"), scn.GetLSCard("falcon"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("spinning"));
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("xwing"))); //test1
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("tie")));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("n1"))); //test3
        assertEquals(4, scn.GetForfeit(speeder));
        scn.BoardAsVehicle(scn.GetLSCard("falcon"), speeder);
        assertEquals(0, scn.GetForfeit(speeder)); //test2
    }
}
