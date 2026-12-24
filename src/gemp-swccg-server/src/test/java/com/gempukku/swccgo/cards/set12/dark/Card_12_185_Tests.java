package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Trade Federation Droid Control Ship */
public class Card_12_185_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("controlShip", "12_185");
                    put("fighter", "12_181"); // Droid Starfighter
                    put("tie", "1_304"); // TIE Fighter
                    put("naboo", "12_169"); // Naboo
                    put("p1", "1_164"); // Admiral Motti
                    put("p2", "1_165"); // Chief Bast
                    put("p3", "1_167"); // Commander Praji
                    put("p4", "1_173"); // DS-61-2
                    put("p5", "1_174"); // DS-61-3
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
    public void TradeFederationDroidControlShipStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("controlShip").getBlueprint();
        
        assertEquals("Trade Federation Droid Control Ship", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(7, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        assertEquals(ModelType.TRADE_FEDERATION_BATTLESHIP, card.getModelTypes().iterator().next());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.TRADE_FEDERATION);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DROID_CONTROL_SHIP);
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    @Test
    public void TradeFederationDroidControlShipPermanentPilotProvidesAbilityOfTwo() {
        var scn = GetScenario();
        var controlShip = scn.GetDSCard("controlShip");
        var naboo = scn.GetDSCard("naboo");
        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(naboo, controlShip);
        assertEquals(2, scn.GetDSAbilityAtLocation(naboo));
    }

    private int GetBattleDestinies(String companion) {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var controlShip = scn.GetDSCard("controlShip");
        var naboo = scn.GetDSCard("naboo");
        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(naboo, controlShip, scn.GetDSCard(companion), xwing);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(naboo);
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void TradeFederationDroidControlShipAddsOneBattleDestinyWhileADroidStarfighterHere() {
        var scn = GetScenario();
        assertEquals(1, GetBattleDestinies("fighter"));
        assertEquals(0, GetBattleDestinies("tie"));
    }

    @Test
    public void TradeFederationDroidControlShipMayAddFourPassengers() {
        var scn = GetScenario();
        var controlShip = scn.GetDSCard("controlShip");
        var naboo = scn.GetDSCard("naboo");
        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(naboo, controlShip);
        assertEquals(4, scn.GetPassengerCapacity(controlShip));
    }
}
