package com.gempukku.swccgo.cards.set5.dark;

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
public class Card_5_178_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143"); // Millennium Falcon
                    put("han", "1_11"); // Han Solo
                    put("quad", "1_159"); // Quad Laser Cannon
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "5_178"); // Cloud Car
                    put("city", "5_165"); // Bespin: Cloud City
                    put("bespin", "5_164"); // Bespin
                    put("clouds", "5_174"); // Clouds
                    put("clouds2", "5_174"); // Clouds
                    put("tie", "1_304"); // TIE Fighter
                    put("pilot", "1_180"); // Imperial Pilot
                    put("trooper", "1_194"); // Stormtrooper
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
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Cloud Car", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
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
        var card = scn.GetDSCard("card");
        var city = scn.GetDSCard("city");
        var bespin = scn.GetDSCard("bespin");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(city);
        scn.MoveCardsToLocation(dsSite, card);
        assertEquals(2, scn.GetPower(card));
        assertEquals(1, scn.GetDSAbilityAtLocation(dsSite));
        scn.MoveCardsToLocation(city, card);
        assertEquals(2 + 1, scn.GetPower(card));
    }

    @Test
    public void CloudCarHoldsOnePilotOrPassenger() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var pilot = scn.GetDSCard("pilot");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card);
        scn.MoveCardsToDSHand(trooper, pilot);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(6);
        scn.DSDeployCard(trooper);
        scn.DSChooseCard(card);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPassenger(card, trooper));
        scn.LSPass();
        scn.DSDeployCard(pilot);
        assertTrue(scn.DSHasCardChoiceNotAvailable(card));
    }

    @Test
    public void CloudCarDeploysAsReactToCloudSector() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var xwing = scn.GetLSCard("xwing");
        var city = scn.GetDSCard("city");
        var bespin = scn.GetDSCard("bespin");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(city);
        scn.MoveCardsToLocation(city, tie, xwing);
        scn.MoveCardsToDSHand(card);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.LSInitiateBattle(city);
        scn.PassForceUseResponses();
        scn.DSUseCardAction(card);
        scn.DSChooseCard(city);
        scn.PassAllResponses();
        assertAtLocation(city, card);
    }

    @Test
    public void CloudCarDoesNotDeployAsReactToSite() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var han = scn.GetLSCard("han");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, trooper, han);
        scn.MoveCardsToDSHand(card);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.LSInitiateBattle(dsSite);
        scn.PassForceUseResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions()); // no response was offered
    }

    @Test
    public void CloudCarMovesTwoCloudSectorsLikeStarfighter() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var city = scn.GetDSCard("city");
        var bespin = scn.GetDSCard("bespin");
        var clouds = scn.GetDSCard("clouds");
        var clouds2 = scn.GetDSCard("clouds2");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(city);
        scn.MoveLocationToTable(clouds);
        scn.MoveLocationToTable(clouds2);
        scn.MoveCardsToLocation(clouds, card);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(card, "Move");
        assertTrue(scn.DSHasCardChoicesAvailable(clouds2, city));
        scn.DSChooseCard(city);
        scn.PassAllResponses();
        assertAtLocation(city, card);
    }

    @Test
    public void CloudCarIsTargetedLikeStarfighterAtCloudSector() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var quad = scn.GetLSCard("quad");
        var city = scn.GetDSCard("city");
        var bespin = scn.GetDSCard("bespin");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(city);
        scn.MoveCardsToLocation(city, card, falcon);
        scn.BoardAsPilot(falcon, han);
        scn.AttachCardsTo(falcon, quad);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(city);
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(quad, "Fire");
        scn.LSChooseCard(card);
        scn.PassAllResponses();
        assertTrue(card.isHit());
    }
}
