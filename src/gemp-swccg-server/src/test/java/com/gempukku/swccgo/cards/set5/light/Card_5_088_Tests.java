package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Cloud Car */
public class Card_5_088_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_88"); // Cloud Car
                    put("city", "5_77"); // Bespin: Cloud City
                    put("bespin", "5_76"); // Bespin
                    put("clouds", "5_85"); // Clouds
                    put("clouds2", "5_85"); // Clouds
                    put("xwing", "1_146"); // X-wing
                    put("pilot", "1_27"); // Rebel Pilot
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("avenger", "4_172"); // TIE Avenger
                    put("dpilot", "1_180"); // Imperial Pilot
                    put("cannon", "9_181"); // SFS L-s7.2 TIE Cannon
                    put("tie", "1_304"); // TIE Fighter
                    put("stormtrooper", "1_194"); // Stormtrooper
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
    public void CloudCarStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Cloud Car", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.CLOUD_CITY);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
        }});
    }

    @Test
    public void CloudCarAddsOneToPowerOnlyAtCloudSectorAndProvidesAbilityOfOne() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var city = scn.GetLSCard("city");
        var bespin = scn.GetLSCard("bespin");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(city);
        scn.MoveCardsToLocation(lsSite, card);
        assertEquals(2, scn.GetPower(card));
        assertEquals(1, scn.GetLSAbilityAtLocation(lsSite));
        scn.MoveCardsToLocation(city, card);
        assertEquals(2 + 1, scn.GetPower(card));
    }

    @Test
    public void CloudCarHoldsOnePilotOrPassenger() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var pilot = scn.GetLSCard("pilot");
        var trooper = scn.GetLSCard("trooper");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, card);
        scn.MoveCardsToLSHand(trooper, pilot);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(6);
        scn.LSDeployCard(trooper);
        scn.LSChooseCard(card);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPassenger(card, trooper));
        scn.DSPass();
        scn.LSDeployCard(pilot);
        assertTrue(scn.LSHasCardChoiceNotAvailable(card));
    }

    @Test
    public void CloudCarDeploysAsReactToCloudSector() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var city = scn.GetLSCard("city");
        var bespin = scn.GetLSCard("bespin");
        var xwing = scn.GetLSCard("xwing");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(city);
        scn.MoveCardsToLocation(city, tie, xwing);
        scn.MoveCardsToLSHand(card);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureLSForcePile(4);
        scn.DSInitiateBattle(city);
        scn.PassForceUseResponses();
        scn.LSUseCardAction(card);
        scn.LSChooseCard(city);
        scn.PassAllResponses();
        assertAtLocation(city, card);
    }

    @Test
    public void CloudCarDoesNotDeployAsReactToSite() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var trooper = scn.GetLSCard("trooper");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, trooper, stormtrooper);
        scn.MoveCardsToLSHand(card);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureLSForcePile(4);
        scn.DSInitiateBattle(lsSite);
        scn.PassForceUseResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions()); // no response was offered
    }

    @Test
    public void CloudCarMovesTwoCloudSectorsLikeStarfighter() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var city = scn.GetLSCard("city");
        var bespin = scn.GetLSCard("bespin");
        var clouds = scn.GetLSCard("clouds");
        var clouds2 = scn.GetLSCard("clouds2");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(city);
        scn.MoveLocationToTable(clouds);
        scn.MoveLocationToTable(clouds2);
        scn.MoveCardsToLocation(clouds, card);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(card, "Move");
        assertTrue(scn.LSHasCardChoicesAvailable(clouds2, city));
        scn.LSChooseCard(city);
        scn.PassAllResponses();
        assertAtLocation(city, card);
    }

    @Test
    public void CloudCarIsTargetedLikeStarfighterAtCloudSector() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var city = scn.GetLSCard("city");
        var bespin = scn.GetLSCard("bespin");
        var avenger = scn.GetDSCard("avenger");
        var dpilot = scn.GetDSCard("dpilot");
        var cannon = scn.GetDSCard("cannon");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(city);
        scn.MoveCardsToLocation(city, card, avenger);
        scn.BoardAsPilot(avenger, dpilot);
        scn.AttachCardsTo(avenger, cannon);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(city);
        scn.PrepareDSDestiny(4);
        scn.DSUseCardAction(cannon, "Fire");
        scn.DSChooseCard(card);
        scn.PassAllResponses();
        assertTrue(card.isHit());
    }
}
