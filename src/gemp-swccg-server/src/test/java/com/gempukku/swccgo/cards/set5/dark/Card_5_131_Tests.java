package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Atmospheric Assault */
public class Card_5_131_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lcar", "5_88"); // Cloud Car
                }},
                new HashMap<>() {{
                    put("atmosphericAssault", "5_131");
                    put("cloudcity", "5_165"); // Bespin Cloud City
                    put("bespin", "5_164"); // Bespin
                    put("car", "5_178"); // Cloud Car
                    put("squadron", "2_153"); // TIE Assault Squadron
                    put("clouds", "5_174"); // Clouds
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
    public void AtmosphericAssaultStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("atmosphericAssault").getBlueprint();
        
        assertEquals("Atmospheric Assault", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void AtmosphericAssaultAddsOneBattleDestinyIfYouJustInitiatedABattleAtACloudCitySector() {
        var scn = GetScenario();
        var lcar = scn.GetLSCard("lcar");
        var atmosphericAssault = scn.GetDSCard("atmosphericAssault");
        var cloudcity = scn.GetDSCard("cloudcity");
        var bespin = scn.GetDSCard("bespin");
        var car = scn.GetDSCard("car");
        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(cloudcity);
        scn.MoveCardsToDSHand(atmosphericAssault);
        scn.MoveCardsToLocation(cloudcity, car, lcar);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(cloudcity);
        while (!scn.DSDecisionAvailable("Optional responses") || !scn.DSCardPlayAvailable(atmosphericAssault)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        int draws = scn.GetDSBattleDestinyCount();
        scn.DSPlayCard(atmosphericAssault);
        scn.PassAllResponses();
        assertEquals(draws + 1, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.LOST_PILE, atmosphericAssault);
    }

    @Test
    public void AtmosphericAssaultMayNotAddBattleDestinyWhenOpponentInitiatesTheBattle() {
        var scn = GetScenario();
        var lcar = scn.GetLSCard("lcar");
        var atmosphericAssault = scn.GetDSCard("atmosphericAssault");
        var cloudcity = scn.GetDSCard("cloudcity");
        var bespin = scn.GetDSCard("bespin");
        var car = scn.GetDSCard("car");
        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(cloudcity);
        scn.MoveCardsToDSHand(atmosphericAssault);
        scn.MoveCardsToLocation(cloudcity, car, lcar);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(cloudcity);
        while (!(scn.AwaitingDSWeaponsSegmentActions() || scn.AwaitingLSWeaponsSegmentActions())) {
            assertFalse(scn.DSDecisionAvailable("Optional responses") && scn.DSCardPlayAvailable(atmosphericAssault));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInHand(atmosphericAssault);
    }

    @Test
    public void AtmosphericAssaultDeploysOneTIEAssaultSquadronForFreeWithoutReplacement() {
        var scn = GetScenario();
        //test1: only during your deploy phase
        var atmosphericAssault = scn.GetDSCard("atmosphericAssault");
        var bespin = scn.GetDSCard("bespin");
        var squadron = scn.GetDSCard("squadron");
        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToDSHand(atmosphericAssault, squadron);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(atmosphericAssault)); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(squadron));
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(atmosphericAssault);
        scn.PassAllResponses();
        assertAtLocation(bespin, squadron);
        assertEquals(force, scn.GetDSForcePileCount());
        assertInZone(Zone.LOST_PILE, atmosphericAssault);
    }
}
