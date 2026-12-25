package com.gempukku.swccgo.cards.set2.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertNotAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_2_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tzizvvt", "2_22");
                    put("compactor", "1_125");
                    put("mosEisley", "1_133");
                    put("cantina", "1_128");
                    put("bay", "1_129");
                }},
                new HashMap<>() {{
                    put("tarkin", "1_179");
                    put("waters", "2_119");
                    put("cave", "4_158");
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
    public void TzizvvtStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tzizvvt").getBlueprint();

        assertEquals("Tzizvvt", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TzizvvtFliesUpToTwoSitesDuringDeployPhaseOnly() {
        var scn = GetScenario();
        var tzizvvt = scn.GetLSCard("tzizvvt");
        var mosEisley = scn.GetLSCard("mosEisley");
        var cantina = scn.GetLSCard("cantina");
        var bay = scn.GetLSCard("bay");

        scn.StartGame();
        //test1: two sites away for 1 Force; test2: not in the move phase
        scn.MoveLocationToTable(mosEisley);
        scn.MoveLocationToTable(cantina);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(mosEisley, tzizvvt);
        assertEquals(2, scn.GetLandspeed(tzizvvt));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(tzizvvt, "Move");
        scn.LSChooseCard(bay);
        scn.PassAllResponses();
        assertNotAtLocation(mosEisley, tzizvvt);
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test1
    }

    @Test
    public void TzizvvtMayNotMoveDuringMovePhase() {
        var scn = GetScenario();
        var tzizvvt = scn.GetLSCard("tzizvvt");
        var mosEisley = scn.GetLSCard("mosEisley");
        var cantina = scn.GetLSCard("cantina");

        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(mosEisley, tzizvvt);
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.LSMoveAvailable(tzizvvt));
    }

    @Test
    public void TzizvvtAddsOneToPowerAtTrashCompactorDagobahSitesAndWithDarkWatersOrTarkin() {
        var scn = GetScenario();
        var tzizvvt = scn.GetLSCard("tzizvvt");
        var compactor = scn.GetLSCard("compactor");
        var tarkin = scn.GetDSCard("tarkin");
        var waters = scn.GetDSCard("waters");
        var cave = scn.GetDSCard("cave");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(compactor);
        scn.MoveLocationToTable(cave);
        scn.MoveCardsToLocation(lsSite, tzizvvt);
        assertEquals(2, scn.GetPower(tzizvvt));
        scn.MoveCardsToLocation(compactor, tzizvvt);
        assertEquals(3, scn.GetPower(tzizvvt));
        scn.MoveCardsToLocation(cave, tzizvvt);
        assertEquals(3, scn.GetPower(tzizvvt));
        scn.MoveCardsToLocation(lsSite, tzizvvt, tarkin);
        assertEquals(3, scn.GetPower(tzizvvt));
        scn.MoveCardsToLocation(dsSite, tarkin);
        assertEquals(2, scn.GetPower(tzizvvt));
        scn.AttachCardsTo(lsSite, waters);
        assertEquals(3, scn.GetPower(tzizvvt));
    }
}
