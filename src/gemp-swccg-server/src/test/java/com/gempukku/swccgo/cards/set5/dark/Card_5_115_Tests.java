package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Dark Deal */
public class Card_5_115_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("casino", "7_111"); // Cloud City: Casino
                    put("plaza", "7_113"); // Cloud City: Downtown Plaza
                    put("luke", "1_19"); // Luke Skywalker
                    put("l2", "1_17"); // Leia Organa
                    put("l3", "1_11"); // Han Solo
                    put("l4", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("sector", "5_165"); // Bespin: Cloud City
                    put("tie", "1_304"); // TIE Fighter
                    put("pilot", "1_180"); // Imperial Pilot
                    put("gallery", "7_274"); // Cloud City: West Gallery
                    put("port", "7_272"); // Cloud City: Port Town District
                    put("t1", "1_194"); // Stormtrooper
                    put("t2", "1_194"); // Stormtrooper
                    put("t3", "1_194"); // Stormtrooper
                    put("card", "5_115"); // Dark Deal
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DarkDealStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Dark Deal", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    /** Dark Side controls Bespin: Cloud City and the given number of the sites Casino, West Gallery and Port Town District. */
    private VirtualTableScenario GetBespin(int sites) {
        var scn = GetScenario();
        scn.StartGame();
        PhysicalCardImpl[] places = {scn.GetLSCard("casino"), scn.GetDSCard("gallery"), scn.GetDSCard("port")};
        scn.MoveLocationToTable(scn.GetDSCard("sector"));
        for (var place : places)
            scn.MoveLocationToTable(place);
        scn.MoveCardsToLocation(scn.GetDSCard("sector"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("pilot"));
        for (int i = 0; i < sites; ++i)
            scn.MoveCardsToLocation(places[i], scn.GetDSCard("t" + (i + 1)));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        return scn;
    }

    @Test
    public void DarkDealDeploysOnlyIfYouControlTheSectorAndThreeRelatedSites() {
        var two = GetBespin(2);
        two.SkipToPhase(Phase.DEPLOY);
        assertFalse(two.DSDeployAvailable(two.GetDSCard("card")));
        var three = GetBespin(3);
        three.SkipToPhase(Phase.DEPLOY);
        three.DSDeployCard(three.GetDSCard("card"));
        three.DSChooseCard(three.GetDSCard("sector"));
        three.PassAllResponses();
        assertTrue(three.IsAttachedTo(three.GetDSCard("sector"), three.GetDSCard("card")));
    }

    @Test
    public void DarkDealAddsFourToPowerAndTwoToForceDrainsAtCloudCitySites() {
        var scn = GetBespin(3);
        var site = scn.GetLSCard("casino");
        var querying = scn.game().getModifiersQuerying();
        float drain = querying.getForceDrainAmount(scn.gameState(), site, scn.DS);
        float power = querying.getTotalPowerAtLocation(scn.gameState(), site, scn.DS, false, false);
        float elsewhere = querying.getForceDrainAmount(scn.gameState(), scn.GetDSStartingLocation(), scn.DS);
        scn.AttachCardsTo(scn.GetDSCard("sector"), scn.GetDSCard("card"));
        assertEquals(drain + 2, querying.getForceDrainAmount(scn.gameState(), site, scn.DS), VirtualTableScenario.epsilon);
        assertEquals(power + 4, querying.getTotalPowerAtLocation(scn.gameState(), site, scn.DS, false, false), VirtualTableScenario.epsilon);
        assertEquals(elsewhere, querying.getForceDrainAmount(scn.gameState(), scn.GetDSStartingLocation(), scn.DS), VirtualTableScenario.epsilon);
    }

    @Test
    public void DarkDealIsCanceledIfOpponentOccupiesFourBespinLocations() {
        var scn = GetBespin(3);
        scn.AttachCardsTo(scn.GetDSCard("sector"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSCard("casino"), scn.GetLSCard("l2"));
        scn.MoveCardsToLocation(scn.GetDSCard("gallery"), scn.GetLSCard("l3"));
        scn.DSPass();
        assertTrue(scn.GetDSCard("card").getZone().isInPlay());
        scn.MoveCardsToLocation(scn.GetDSCard("port"), scn.GetLSCard("l4"));
        scn.LSPass();
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("card").getZone().isInPlay());
    }
}
