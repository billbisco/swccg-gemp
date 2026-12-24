package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_216_028_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("combo", "216_28"); // Free Ride & Endor Celebration
                    put("wedge", "15_16"); // Wedge
                    put("solo", "15_14"); // Solo
                    put("spy", "3_26"); // Wyron Serper, a spy
                }},
                new HashMap<>() {{
                    put("tatooine", "1_289"); // Tatooine
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("eisley", "1_295"); // Tatooine: Mos Eisley
                    put("bespin", "5_164"); // Bespin
                    put("hoth", "3_143"); // Hoth
                    put("tatooineOccupation", "7_244"); // Tatooine Occupation
                    put("cityOccupation", "7_223"); // Cloud City Occupation
                    put("baseOccupation", "7_237"); // Rebel Base Occupation
                    put("sense", "1_267"); // Sense
                    put("emperor", "9_109"); // Emperor Palpatine
                    put("lightning", "9_136"); // Force Lightning
                    put("fett", "15_157"); // Boba Fett
                    put("garindan", "1_177"); // Garindan, a spy
                    put("droid", "1_163"); // 5D6-RA-7 (Fivedesix), a droid spy
                    put("switchOff", "3_130"); // Oh, Switch Off
                    put("bike", "8_169"); // Speeder Bike, no permanent pilot
                    put("scout", "8_171"); // Tempest Scout, permanent pilot
                    put("voices", "11_68"); // A Million Voices Crying Out
                    put("legion", "8_116"); // An Entire Legion Of My Best Troops
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void FreeRideAndEndorCelebrationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("combo").getBlueprint();
        assertEquals("Free Ride & Endor Celebration", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CORUSCANT);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Cancels the named Occupation while Dark Side holds Sense; Dark Side may not play Sense. */
    private void CancelOccupation(String system, String occupation, String actionText) {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var effect = scn.GetDSCard(occupation);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard(system));
        scn.AttachCardsTo(scn.GetDSCard(system), effect);
        scn.MoveCardsToLSHand(combo);
        scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("fett"));
        scn.LSPlayCard(combo, actionText);
        if (scn.LSAnyDecisionsAvailable())
            scn.LSChooseCard(effect);
        for (int i = 0; i < 6 && scn.DSDecisionAvailable("optional"); ++i) {
            assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("sense")));
            scn.PassResponses("optional");
        }
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, effect);
        assertInZone(Zone.USED_PILE, combo);
    }

    @Test
    public void FreeRideAndEndorCelebrationCancelsTatooineOccupationImmuneToSense() {
        CancelOccupation("tatooine", "tatooineOccupation", "Tatooine Occupation");
    }

    @Test
    public void FreeRideAndEndorCelebrationCancelsCloudCityOccupationImmuneToSense() {
        CancelOccupation("bespin", "cityOccupation", "Cloud City Occupation");
    }

    @Test
    public void FreeRideAndEndorCelebrationCancelsRebelBaseOccupationImmuneToSense() {
        CancelOccupation("hoth", "baseOccupation", "Rebel Base Occupation");
    }

    @Test
    public void FreeRideAndEndorCelebrationCancelsOccupationJustBeingDeployed() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var effect = scn.GetDSCard("tatooineOccupation");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(1));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSFiller(2));
        scn.MoveCardsToLSHand(combo);
        scn.MoveCardsToDSHand(effect);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(effect);
        if (scn.DSAnyDecisionsAvailable())
            scn.DSChooseCard(scn.GetDSCard("tatooine"));
        scn.LSPlayCard(combo);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, effect);
    }

    /** The Emperor plays Force Lightning at this Light Side character; may Light Side respond with the combo card? */
    private boolean MayCancelForceLightning(VirtualTableScenario scn, PhysicalCardImpl target, boolean undercover) {
        var site = scn.GetDSStartingLocation();
        var lightning = scn.GetDSCard("lightning");
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("emperor"), target);
        if (undercover)
            scn.MakeCardGoUndercover(target);
        scn.MoveCardsToLSHand(scn.GetLSCard("combo"));
        scn.MoveCardsToDSHand(lightning);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayUsedInterrupt(lightning);
        if (scn.DSAnyDecisionsAvailable())
            scn.DSChooseCard(target);
        scn.LSExpectDecision("Force Lightning");
        return scn.LSCardPlayAvailable(scn.GetLSCard("combo"));
    }

    @Test
    public void FreeRideAndEndorCelebrationCancelsForceLightning() {
        var scn = GetScenario();
        assertTrue(MayCancelForceLightning(scn, scn.GetLSCard("wedge"), false));
        scn.LSPlayCard(scn.GetLSCard("combo"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("lightning"));
    }

    @Test
    public void FreeRideAndEndorCelebrationMayNotCancelForceLightningTargetingUndercoverSpy() {
        var scn = GetScenario();
        assertFalse(MayCancelForceLightning(scn, scn.GetLSCard("spy"), true));
    }

    @Test
    public void FreeRideAndEndorCelebrationCancelsCombatVehicleMovingAsReact() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var scout = scn.GetDSCard("scout");
        var eisley = scn.GetDSCard("eisley");
        var market = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(eisley, scn.GetDSCard("fett"), scn.GetLSCard("wedge"), scn.GetLSCard("solo"));
        scn.MoveCardsToLocation(market, scout);
        scn.MoveCardsToLSHand(combo);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(3);
        scn.LSUseCardAction(eisley, "Initiate battle");
        scn.PassForceUseResponses();
        for (int i = 0; i < 4 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scout)); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scout);
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(eisley))
            scn.DSChooseCard(eisley);
        for (int i = 0; i < 4 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(combo)); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(combo, "Cancel 'react'");
        scn.PassAllResponses();
        assertAtLocation(market, scout);
        assertInZone(Zone.USED_PILE, combo);
    }

    @Test
    public void FreeRideAndEndorCelebrationMakesSpyOrUnpilotedCombatVehicleLostAtSiteYouControlDuringYourTurn() {
        var scn = GetScenario();
        //test1: a spy (even undercover) or an unpiloted combat vehicle at a site you control
        //test2: not a piloted vehicle, a character who is no spy, or a spy at a site you do not control
        //test3: the target is lost
        var combo = scn.GetLSCard("combo");
        var market = scn.GetDSStartingLocation();
        var walkway = scn.GetLSStartingLocation();
        var cantina = scn.GetDSCard("cantina");
        var garindan = scn.GetDSCard("garindan");
        var bike = scn.GetDSCard("bike");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLSHand(combo);
        scn.MoveCardsToLocation(market, scn.GetLSCard("wedge"), garindan, bike);
        scn.MakeCardGoUndercover(garindan);
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("solo"), scn.GetDSCard("droid"), scn.GetDSCard("scout"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(combo, "Make spy or combat vehicle lost");
        assertTrue(scn.LSHasCardChoicesAvailable(garindan, bike)); //test1
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetDSCard("scout"), scn.GetDSCard("droid"))); //test2
        scn.LSChooseCard(garindan);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, garindan); //test3
        assertAtLocation(market, bike);
    }

    @Test
    public void FreeRideAndEndorCelebrationMayNotMakeSpyLostDuringOpponentsTurn() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        scn.StartGame();
        scn.MoveCardsToLSHand(combo);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("wedge"), scn.GetDSCard("droid"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(combo, "Make spy or combat vehicle lost"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(combo, "Make spy or combat vehicle lost"));
    }

    @Test
    public void FreeRideAndEndorCelebrationIsImmuneToOhSwitchOffWhenMakingDroidSpyLost() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var droid = scn.GetDSCard("droid");
        var switchOff = scn.GetDSCard("switchOff");
        scn.StartGame();
        scn.MoveCardsToLSHand(combo);
        scn.MoveCardsToDSHand(switchOff);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("wedge"), droid);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(combo, "Make spy or combat vehicle lost");
        if (scn.LSAnyDecisionsAvailable())
            scn.LSChooseCard(droid);
        scn.DSExpectDecision("Playing");
        assertFalse(scn.DSCardPlayAvailable(switchOff));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, droid);
    }

    @Test
    public void FreeRideAndEndorCelebrationSuspendsTwoEffectsForRemainderOfTurn() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var voices = scn.GetDSCard("voices");
        var legion = scn.GetDSCard("legion");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(voices, legion);
        scn.MoveCardsToLSHand(combo);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(voices.isSuspended());
        scn.LSPlayCard(combo, "Suspend");
        scn.PassAllResponses();
        assertTrue(voices.isSuspended());
        assertTrue(legion.isSuspended());
        scn.SkipToPhase(Phase.DRAW);
        assertTrue(voices.isSuspended());
        scn.PassDrawActions();
        scn.PassAllResponses();
        scn.DSChooseAction("Un-suspend A Million Voices Crying Out");
        scn.PassAllResponses();
        assertFalse(voices.isSuspended());
        assertFalse(legion.isSuspended());
    }
}
