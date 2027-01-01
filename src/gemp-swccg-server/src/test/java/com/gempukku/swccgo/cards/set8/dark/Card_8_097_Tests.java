package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Corporal Drelosyn */
public class Card_8_097_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "8_97"); // Corporal Drelosyn
                    put("speederBike", "8_169"); // Speeder Bike
                    put("tempestScout2", "8_173"); // Tempest Scout 2
                    put("floater", "2_157"); // Mobquet A-1 Deluxe Floater
                    put("irol", "8_113"); // Sergeant Irol
                    put("antechamber", "6_162"); // Jabba's Palace: Audience Chamber
                    put("mosEisley", "7_290"); // Spaceport Prefect's Office
                    put("corridor", "1_284"); // Death Star: Detention Block Corridor
                    put("dantooine", "1_282"); // Dantooine
                    put("devastator", "1_301"); // Devastator
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CorporalDrelosynStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Corporal Drelosyn", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BIKER_SCOUT);
        }});
    }

    /** Power Corporal Drelosyn adds to this vehicle, which he pilots, drives or rides. */
    private int GetPowerAboard(String vehicle, boolean asPassenger) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(vehicle));
        if (asPassenger) {
            scn.BoardAsPilot(scn.GetDSCard(vehicle), scn.GetDSFiller(1));
            scn.BoardAsPassenger(scn.GetDSCard(vehicle), scn.GetDSCard("card"));
        }
        else
            scn.BoardAsPilot(scn.GetDSCard(vehicle), scn.GetDSCard("card"));
        return scn.GetPower(scn.GetDSCard(vehicle));
    }

    @Test
    public void CorporalDrelosynAddsThreeToPowerOfASpeederBikeHePilots() {
        assertEquals(1 + 3, GetPowerAboard("speederBike", false));
    }

    @Test
    public void CorporalDrelosynAddsThreeToPowerOfAnythingHeDrives() {
        assertEquals(2 + 3, GetPowerAboard("floater", false));
    }

    @Test
    public void CorporalDrelosynDoesNotAddToPowerOfOtherVehiclesHePilotsOrWhenAPassenger() {
        assertEquals(3, GetPowerAboard("tempestScout2", false));
        assertEquals(2, GetPowerAboard("floater", true));
    }

    private int GetBattleDestinyCount(boolean atSite, String with) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        var location = atSite ? scn.GetDSStartingLocation() : scn.GetDSCard("dantooine");
        if (atSite)
            scn.MoveCardsToLocation(location, scn.GetDSCard("card"), scn.GetDSCard(with), scn.GetLSCard("luke"));
        else {
            scn.MoveCardsToLocation(location, scn.GetDSCard("devastator"), scn.GetLSCard("xwing"));
            scn.BoardAsPilot(scn.GetDSCard("devastator"), scn.GetDSCard("card"), scn.GetDSCard(with));
        }
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(location);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void CorporalDrelosynAddsOneBattleDestinyOnlyWhenInBattleWithIrolAtASite() {
        assertEquals(1 + 1, GetBattleDestinyCount(true, "irol"));
        assertEquals(1, GetBattleDestinyCount(true, "tarkin"));
        assertEquals(1, GetBattleDestinyCount(false, "irol"));
    }

    @Test
    public void CorporalDrelosynIsPowerPlusOneAtMobileInteriorOrSpaceportSites() {
        var scn = GetScenario();
        scn.StartGame();
        for (var site : new String[]{"antechamber", "mosEisley", "corridor"}) {
            scn.MoveLocationToTable(scn.GetDSCard(site));
            scn.MoveCardsToLocation(scn.GetDSCard(site), scn.GetDSCard("card"));
            assertEquals(1 + 1, scn.GetPower(scn.GetDSCard("card")));
        }
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(1 + 1, scn.GetPower(scn.GetDSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(1, scn.GetPower(scn.GetDSCard("card")));
    }
}
