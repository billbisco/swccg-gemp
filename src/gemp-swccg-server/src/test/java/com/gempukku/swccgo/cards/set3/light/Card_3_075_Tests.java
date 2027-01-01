package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardSubtype;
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
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Golan Laser Battery */
public class Card_3_075_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_75"); // Golan Laser Battery
                    put("rebel", "1_28"); // Rebel Trooper
                    put("guard", "1_26"); // Rebel Guard
                    put("pilot", "1_27"); // Rebel Pilot
                    put("eg4", "3_8"); // EG-4 (Eegee-Four)
                    put("dune", "1_130"); // Tatooine: Dune Sea
                    put("espa", "11_43"); // Tatooine: Mos Espa
                }},
                new HashMap<>() {{
                    put("bike", "8_169"); // Speeder Bike
                    put("biker", "8_95"); // Corporal Avarik
                    put("cantina", "1_290"); // Tatooine: Cantina
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void GolanLaserBatteryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Golan Laser Battery", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.ARTILLERY, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LASER_CANNON);
        }});
    }

    @Test
    public void GolanLaserBatteryDeploysOnExteriorPlanetSitesOnlyForThreeForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("dune"));
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(scn.GetLSCard("dune"), scn.GetLSCard("pilot"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("cantina")));
        scn.LSChooseCard(scn.GetLSCard("dune"));
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetLSForcePileCount());
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("dune"), scn.GetLSCard("card")));
    }

    /**
     * The battery and its gunner are at the Dark Side starting location. A Rebel Pilot battles Corporal Avarik on a Speeder
     * Bike (maneuver 5) at the same site, the site beside it, or the site beyond that.
     */
    private VirtualTableScenario GetToWeaponsSegment(String gunner, int sitesAway) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("dune"));
        scn.MoveLocationToTable(scn.GetLSCard("espa"));
        var near = scn.IsAdjacentTo(site, scn.GetLSCard("dune")) ? scn.GetLSCard("dune") : scn.GetLSCard("espa");
        var far = near == scn.GetLSCard("dune") ? scn.GetLSCard("espa") : scn.GetLSCard("dune");
        assertTrue(scn.IsAdjacentTo(site, near));
        assertFalse(scn.IsAdjacentTo(site, far));
        var battle = List.of(site, near, far).get(sitesAway);
        scn.MoveCardsToLocation(site, scn.GetLSCard(gunner), scn.GetLSCard("eg4"));
        scn.MoveCardsToLocation(battle, scn.GetLSCard("pilot"), scn.GetDSCard("bike"));
        scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("biker"));
        scn.AttachCardsTo(site, scn.GetLSCard("card"));
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(battle);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        return scn;
    }

    @Test
    public void GolanLaserBatteryTargetsVehicleAtSameOrAdjacentSiteForTwoForceWithoutAddingTwo() {
        //test1: destiny 5 does not exceed maneuver 5; test2: destiny 6 does
        for (int sitesAway = 0; sitesAway <= 1; ++sitesAway) {
            for (int destiny = 5; destiny <= 6; ++destiny) {
                var scn = GetToWeaponsSegment("rebel", sitesAway);
                scn.PrepareLSDestiny(destiny);
                int force = scn.GetLSForcePileCount();
                scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
                scn.LSChooseCard(scn.GetLSCard("rebel"));
                scn.LSChooseCard(scn.GetDSCard("bike"));
                scn.PassAllResponses();
                assertEquals(force - 2, scn.GetLSForcePileCount());
                assertEquals(destiny == 6, scn.GetDSCard("bike").isHit()); //test1 //test2
            }
        }
    }

    @Test
    public void GolanLaserBatteryMayNotTargetTwoSitesAwayOrFireWithoutYourWarriorPresent() {
        var scn = GetToWeaponsSegment("rebel", 2);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn = GetToWeaponsSegment("guard", 1);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
