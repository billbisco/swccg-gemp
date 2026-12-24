package com.gempukku.swccgo.cards.set107.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_107_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rapid", "107_3");
                    put("t1", "1_28");
                    put("t2", "1_28");
                    put("t3", "1_28");
                    put("t4", "1_28");
                    put("t5", "1_28");
                    put("t6", "1_28");
                    put("echo", "8_10");
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("xwing", "1_146");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("forest", "8_161");
                    put("vader", "1_168");
                }},
                20, 20,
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
    public void RapidDeploymentStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rapid").getBlueprint();

        assertEquals("Rapid Deployment", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SECOND_ANTHOLOGY, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void Occupy(VirtualTableScenario scn, PhysicalCardImpl site) {
        var rapid = scn.GetLSCard("rapid");
        var t1 = scn.GetLSCard("t1");
        var t2 = scn.GetLSCard("t2");
        var t3 = scn.GetLSCard("t3");
        var t4 = scn.GetLSCard("t4");
        var t5 = scn.GetLSCard("t5");
        var t6 = scn.GetLSCard("t6");
        var echo = scn.GetLSCard("echo");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var xwing = scn.GetLSCard("xwing");
        var blaster = scn.GetLSCard("blaster");
        var forest = scn.GetDSCard("forest");
        scn.StartGame();
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(site, luke);
        scn.MoveCardsToLSHand(rapid, han, xwing, blaster);
        scn.MoveCardsToBottomOfLSReserveDeck(t1, t2, t3, t4, t5, t6, echo);
        scn.LSActivateForceCheat(10);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PassControlActions();
    }

    @Test
    public void RapidDeploymentDeploysUpToFiveTroopersFromReserveDeckForOneLessEach() {
        var scn = GetScenario();
        //test1: five troopers, then no more
        //test2: all at the chosen site; the Rebel Troopers are free, the Endor Scout Trooper costs 1
        //test3: no other character or starship this turn; a weapon may be deployed
        var rapid = scn.GetLSCard("rapid");
        var t1 = scn.GetLSCard("t1");
        var t2 = scn.GetLSCard("t2");
        var t3 = scn.GetLSCard("t3");
        var t4 = scn.GetLSCard("t4");
        var echo = scn.GetLSCard("echo");
        var han = scn.GetLSCard("han");
        var xwing = scn.GetLSCard("xwing");
        var blaster = scn.GetLSCard("blaster");
        var forest = scn.GetDSCard("forest");

        Occupy(scn, forest);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(rapid);
        scn.LSChooseCard(forest);
        scn.PassAllResponses();
        for (var trooper : new PhysicalCardImpl[] { t1, t2, t3, t4, echo }) {
            scn.LSChooseCard(trooper);
            scn.PassAllResponses();
        }
        assertFalse(scn.LSDecisionAvailable("Choose card to deploy")); //test1
        assertAtLocation(forest, echo); //test2
        assertEquals(6, scn.GetCardsAtLocation(forest).size());
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, rapid);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSDeployAvailable(han)); //test3
        assertFalse(scn.LSDeployAvailable(xwing));
        assertTrue(scn.LSDeployAvailable(blaster));
    }

    @Test
    public void RapidDeploymentRestrictionEndsAtEndOfTurn() {
        var scn = GetScenario();
        var rapid = scn.GetLSCard("rapid");
        var t1 = scn.GetLSCard("t1");
        var han = scn.GetLSCard("han");
        var forest = scn.GetDSCard("forest");

        Occupy(scn, forest);
        scn.LSPlayCard(rapid);
        scn.LSChooseCard(forest);
        scn.PassAllResponses();
        scn.LSChooseCard(t1);
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(han));
    }

    @Test
    public void RapidDeploymentNeedsEndorOrRebelBaseSiteThatYouOccupy() {
        var scn = GetScenario();
        var rapid = scn.GetLSCard("rapid");

        Occupy(scn, scn.GetLSStartingLocation());
        assertEquals(Phase.DEPLOY, scn.GetCurrentPhase());
        assertFalse(scn.LSCardPlayAvailable(rapid));
    }

    @Test
    public void RapidDeploymentCannotBePlayedAfterBeginningOfDeployPhase() {
        var scn = GetScenario();
        var rapid = scn.GetLSCard("rapid");
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var forest = scn.GetDSCard("forest");

        Occupy(scn, forest);
        assertTrue(scn.LSCardPlayAvailable(rapid));
        scn.LSDecline();
        scn.PassAllResponses();
        scn.LSDeployCard(blaster);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(rapid));
    }
}
