package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_202_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("artoo", "6_3");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("detector", "1_202");
                    put("warroom", "1_287");
                    put("droid", "1_175");
                }},
                60, 60,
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
    public void DroidDetectorStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("detector").getBlueprint();

        assertEquals("Droid Detector", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
    }

    @Test
    public void DroidDetectorDeploysOnlyAtAnInteriorSite() {
        var scn = GetScenario();
        var detector = scn.GetDSCard("detector");
        var warroom = scn.GetDSCard("warroom");

        scn.StartGame();
        scn.MoveLocationToTable(warroom);
        scn.MoveCardsToDSHand(detector);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(detector);
        assertTrue(scn.DSHasCardChoiceAvailable(warroom));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
    }

    @Test
    public void DroidDetectorKeepsDroidsFromDeployingHere() {
        var scn = GetScenario();
        var detector = scn.GetDSCard("detector");
        var warroom = scn.GetDSCard("warroom");
        var artoo = scn.GetLSCard("artoo");
        var rebel = scn.GetLSCard("rebel");

        scn.StartGame();
        scn.MoveLocationToTable(warroom);
        scn.MoveCardsToLocation(warroom, rebel);
        scn.AttachCardsTo(warroom, detector);
        scn.MoveCardsToLSHand(artoo);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(artoo);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        assertFalse(scn.LSHasCardChoiceAvailable(warroom));
    }

    @Test
    public void DroidDetectorMakesDroidsPresentLostAtEndOfEachTurnAfterTheTurnItDeployed() {
        var scn = GetScenario();
        var detector = scn.GetDSCard("detector");
        var warroom = scn.GetDSCard("warroom");
        var droid = scn.GetDSCard("droid");
        var artoo = scn.GetLSCard("artoo");
        var rebel = scn.GetLSCard("rebel");

        scn.StartGame();
        scn.MoveLocationToTable(warroom);
        scn.MoveCardsToLocation(warroom, artoo, rebel, droid);
        scn.MoveCardsToDSHand(detector);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(detector);
        scn.DSChooseCard(warroom);
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertAtLocation(warroom, artoo, rebel, droid); //the turn it deployed is over

        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        System.out.println("Z1 "+scn.DescribeDecision(scn.LS)+scn.DescribeDecision(scn.DS));
        scn.LSChooseCard(artoo);
        System.out.println("Z2 "+scn.DescribeDecision(scn.LS)+scn.DescribeDecision(scn.DS));
        scn.PassAllResponses();
        System.out.println("Z2 "+scn.DescribeDecision(scn.LS)+scn.DescribeDecision(scn.DS));
        assertInZone(Zone.LOST_PILE, artoo, droid);
        assertAtLocation(warroom, rebel);
    }
}
