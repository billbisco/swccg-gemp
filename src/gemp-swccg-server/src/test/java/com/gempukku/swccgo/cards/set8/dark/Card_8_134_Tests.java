package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_134_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("blaster", "1_152");
                    put("lsswoop", "7_151");
                }},
                new HashMap<>() {{
                    put("accelerate", "8_134");
                    put("bike", "8_169");
                    put("biker", "8_92");
                    put("swoop", "7_314");
                    put("merc", "7_207");
                    put("trooper", "1_194");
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
    public void AccelerateStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("accelerate").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void AccelerateHelpsSpeederBikePilotedByBikerScoutForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: maneuver +2, power +1, landspeed +1
        //test2: gone next turn
        var accelerate = scn.GetDSCard("accelerate");
        var bike = scn.GetDSCard("bike");
        var biker = scn.GetDSCard("biker");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, bike);
        scn.BoardAsPilot(bike, biker);
        scn.MoveCardsToDSHand(accelerate);
        scn.SkipToPhase(Phase.CONTROL);
        int maneuver = scn.GetManeuver(bike);
        int power = scn.GetPower(bike);
        int landspeed = scn.GetLandspeed(bike);
        scn.DSPlayCard(accelerate);
        scn.DSChooseCard(bike);
        scn.PassAllResponses();
        assertEquals(maneuver + 2, scn.GetManeuver(bike)); //test1
        assertEquals(power + 1, scn.GetPower(bike));
        assertEquals(landspeed + 1, scn.GetLandspeed(bike));
        assertInZone(Zone.USED_PILE, accelerate);
        scn.SkipToLSTurn();
        assertEquals(maneuver, scn.GetManeuver(bike)); //test2
        assertEquals(power, scn.GetPower(bike));
        assertEquals(landspeed, scn.GetLandspeed(bike));
    }

    @Test
    public void AccelerateHelpsYourSwoop() {
        var scn = GetScenario();
        var accelerate = scn.GetDSCard("accelerate");
        var swoop = scn.GetDSCard("swoop");
        var merc = scn.GetDSCard("merc");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, swoop);
        scn.BoardAsPilot(swoop, merc);
        scn.MoveCardsToDSHand(accelerate);
        scn.SkipToPhase(Phase.CONTROL);
        int maneuver = scn.GetManeuver(swoop);
        int power = scn.GetPower(swoop);
        int landspeed = scn.GetLandspeed(swoop);
        scn.DSPlayCard(accelerate);
        scn.DSChooseCard(swoop);
        scn.PassAllResponses();
        assertEquals(maneuver + 2, scn.GetManeuver(swoop));
        assertEquals(power + 1, scn.GetPower(swoop));
        assertEquals(landspeed + 1, scn.GetLandspeed(swoop));
    }

    @Test
    public void AccelerateCannotHelpSwoopWithoutDriver() {
        var scn = GetScenario();
        var accelerate = scn.GetDSCard("accelerate");
        var swoop = scn.GetDSCard("swoop");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), swoop);
        scn.MoveCardsToDSHand(accelerate);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(accelerate));
    }

    @Test
    public void AccelerateCannotHelpSpeederBikeWithoutBikerScoutPilotOrOpponentsVehicles() {
        var scn = GetScenario();
        var lsswoop = scn.GetLSCard("lsswoop");
        var accelerate = scn.GetDSCard("accelerate");
        var bike = scn.GetDSCard("bike");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, bike, lsswoop);
        scn.BoardAsPilot(bike, trooper);
        scn.MoveCardsToDSHand(accelerate);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(accelerate));
    }

    /** Luke fires a blaster at the vehicle (maneuver 5) in battle; stops when Dark Side may respond to the destiny of 6 just drawn. */
    private void LukeFiresAt(VirtualTableScenario scn, PhysicalCardImpl vehicle, PhysicalCardImpl rider) {
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var accelerate = scn.GetDSCard("accelerate");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, vehicle);
        scn.BoardAsPilot(vehicle, rider);
        scn.AttachCardsTo(luke, blaster);
        scn.MoveCardsToDSHand(accelerate);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(blaster);
        scn.LSChooseCard(vehicle);
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(accelerate)); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
    }

    @Test
    public void AccelerateSavesSpeederBikeAfterDestinyWasDrawnAgainstItsManeuver() {
        var scn = GetScenario();
        //test1: 6 against 5 + 2
        var accelerate = scn.GetDSCard("accelerate");
        var bike = scn.GetDSCard("bike");
        var biker = scn.GetDSCard("biker");

        scn.StartGame();
        LukeFiresAt(scn, bike, biker);
        scn.DSPlayCard(accelerate);
        scn.PassAllResponsesUntil("");
        assertFalse(bike.isHit()); //test1
    }

    @Test
    public void AccelerateSavesSwoopAfterDestinyWasDrawnAgainstItsManeuver() {
        var scn = GetScenario();
        //test1: 6 against 5 + 2
        var accelerate = scn.GetDSCard("accelerate");
        var swoop = scn.GetDSCard("swoop");
        var merc = scn.GetDSCard("merc");

        scn.StartGame();
        LukeFiresAt(scn, swoop, merc);
        scn.DSPlayCard(accelerate);
        scn.PassAllResponsesUntil("");
        assertFalse(swoop.isHit()); //test1
    }

    @Test
    public void AccelerateDeclinedLetsDestinyHitSwoop() {
        var scn = GetScenario();
        var swoop = scn.GetDSCard("swoop");
        var merc = scn.GetDSCard("merc");

        scn.StartGame();
        LukeFiresAt(scn, swoop, merc);
        scn.PassAllResponsesUntil("");
        assertTrue(swoop.isHit());
    }
}
