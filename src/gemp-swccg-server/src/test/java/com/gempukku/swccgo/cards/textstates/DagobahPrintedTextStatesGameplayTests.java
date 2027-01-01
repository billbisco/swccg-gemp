package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Played tests of the Dagobah and Cloud City cards whose printed text (state o) or Decipher errata text (state d) plays
 * differently from the current card (docs/legacy-versions.md, "Text states"). Each difference is played with the older
 * text and with the current card.
 */
public class DagobahPrintedTextStatesGameplayTests {
    private static VirtualTableScenario scenario(Map<String, String> light, Map<String, String> dark) {
        return new VirtualTableScenario(new HashMap<>(light), new HashMap<>(dark), 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
    }

    private static boolean lost(PhysicalCard card) {
        return card.getZone() == Zone.LOST_PILE || card.getZone() == Zone.TOP_OF_LOST_PILE;
    }

    private static boolean older(String id) {
        return id.endsWith("o") || id.endsWith("d");
    }

    /** Passes responses until the player may play the card, or until someone may act in a phase. */
    private static boolean passUntilPlayable(VirtualTableScenario scn, boolean light, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && scn.GetCurrentDecision() != null; ++i) {
            boolean responds = light ? scn.LSDecisionAvailable("esponse") : scn.DSDecisionAvailable("esponse");
            if (responds && (light ? scn.LSCardPlayAvailable(card) : scn.DSCardPlayAvailable(card)))
                return true;
            if (!scn.GetCurrentDecision().getText().contains("esponse"))
                return false;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    // ---------------------------------------------------------------- "any starship he pilots"

    /** What the pilot adds to the power of a starship at a system, or of a vehicle at a site. */
    private static int pilotBonus(String id, boolean light, String craftId, boolean starship) {
        var mine = new HashMap<>(Map.of("pilot", id, "craft", craftId));
        var dark = new HashMap<>(Map.of("system", "1_289"));
        if (!light)
            dark.putAll(mine);
        var scn = scenario(light ? mine : Map.of(), dark);
        var craft = light ? scn.GetLSCard("craft") : scn.GetDSCard("craft");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(starship ? scn.GetDSCard("system") : scn.GetDSStartingLocation(), craft);
        scn.BoardAsPilot(craft, light ? scn.GetLSCard("pilot") : scn.GetDSCard("pilot"));
        return scn.GetPower(craft) - craft.getBlueprint().getPower().intValue();
    }

    private static void assertPilotBonus(String id, boolean light, String starship, String vehicle, int bonus, int vehicleBonus) {
        assertEquals(id, bonus, pilotBonus(id, light, starship, true));
        assertEquals(id, vehicleBonus, pilotBonus(id, light, vehicle, false));
    }

    @Test
    public void PrintedPilotsAddPowerOnlyToStarships() {
        // Son Of Skywalker and Captain Han Solo pilot a Y-wing and a snowspeeder
        assertPilotBonus("4_1", true, "1_147", "3_69", 2, 2);
        assertPilotBonus("4_1o", true, "1_147", "3_69", 2, 0);
        assertPilotBonus("5_1", true, "1_147", "3_69", 3, 3);
        assertPilotBonus("5_1o", true, "1_147", "3_69", 3, 0);
        // Bossk and Captain Needa pilot a Star Destroyer and an AT-AT
        assertPilotBonus("4_92", false, "1_302", "8_170", 2, 2);
        assertPilotBonus("4_92o", false, "1_302", "8_170", 2, 0);
        assertPilotBonus("4_93", false, "1_302", "8_170", 2, 2);
        assertPilotBonus("4_93d", false, "1_302", "8_170", 2, 2);
        assertPilotBonus("4_93o", false, "1_302", "8_170", 2, 0);
    }

    // ---------------------------------------------------------------- Son Of Skywalker

    @Test
    public void SonOfSkywalkerPrintedLightsaberMayDeployOnAnotherCharacterHere() {
        for (String id : new String[]{"4_1", "4_1o"}) {
            var scn = scenario(Map.of("son", id, "obi", "1_21", "saber", "1_155", "jungle", "4_86"), Map.of());
            var son = scn.GetLSCard("son");
            var obi = scn.GetLSCard("obi");
            var saber = scn.GetLSCard("saber");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("jungle"));
            scn.MoveCardsToLocation(scn.GetLSCard("jungle"), son, obi);
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.MoveCardsToTopOfLSReserveDeck(saber);
            int force = scn.GetLSForcePileCount();
            scn.LSUseCardAction(son, "Deploy lightsaber");
            scn.LSChooseCard(saber);
            if (older(id)) {
                assertTrue(scn.LSHasCardChoicesAvailable(son, obi));
                scn.LSChooseCard(obi);
            }
            else if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(son)) {
                assertFalse(scn.LSHasCardChoiceAvailable(obi));
                scn.LSChooseCard(son);
            }
            scn.PassAllResponses();
            assertTrue(id, scn.IsAttachedTo(older(id) ? obi : son, saber));
            assertEquals(id, force, scn.GetLSForcePileCount());
        }
    }

    // ---------------------------------------------------------------- Han's Toolkit

    @Test
    public void HansToolkitPrintedCancelsEffectsButNotOtherKindsOfEffects() {
        for (String id : new String[]{"4_10", "4_10o"}) {
            // Lateral Damage is a Utinni Effect that targets the X-wing
            var scn = scenario(Map.of("toolkit", id, "xwing", "1_146"), Map.of("damage", "1_222", "system", "1_289", "destroyer", "1_302"));
            var xwing = scn.GetLSCard("xwing");
            var damage = scn.GetDSCard("damage");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("system"));
            scn.MoveCardsToLocation(scn.GetDSCard("system"), xwing);
            scn.AttachCardsTo(xwing, scn.GetLSCard("toolkit"));
            scn.AttachCardsTo(scn.GetDSCard("system"), damage);
            damage.setTargetedCard(TargetId.UTINNI_EFFECT_TARGET_1, null, xwing, Filters.sameCardId(xwing));
            scn.LSActivateForceCheat(2);
            scn.SkipToLSTurn(Phase.CONTROL);
            assertFalse(id, lost(damage));
            assertEquals(id, !older(id), scn.LSCardActionAvailable(scn.GetLSCard("toolkit")));
        }
    }

    // ---------------------------------------------------------------- Rebel Flight Suit

    private static VirtualTableScenario flightSuit(String id, String pilot, String craft, boolean asPassenger) {
        var scn = scenario(Map.of("suit", id, "pilot", pilot, "craft", craft), Map.of("system", "1_289"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        // Starships at the Tatooine system, vehicles at a site
        scn.MoveCardsToLocation(Filters.starship.accepts(scn.game(), scn.GetLSCard("craft")) ? scn.GetDSCard("system") : scn.GetDSStartingLocation(), scn.GetLSCard("craft"));
        if (asPassenger)
            scn.BoardAsPassenger(scn.GetLSCard("craft"), scn.GetLSCard("pilot"));
        else
            scn.BoardAsPilot(scn.GetLSCard("craft"), scn.GetLSCard("pilot"));
        scn.AttachCardsTo(scn.GetLSCard("pilot"), scn.GetLSCard("suit"));
        return scn;
    }

    private static int maneuver(VirtualTableScenario scn) {
        return scn.GetManeuver(scn.GetLSCard("craft"));
    }

    @Test
    public void RebelFlightSuitOlderTextsAddAtLeastTwoToManeuver() {
        for (String id : new String[]{"4_14", "4_14o", "4_14d"}) {
            // Biggs adds nothing to the maneuver of a Y-wing, so with the suit he adds 2
            assertEquals(id, maneuver(flightSuit("1_152", "1_3", "1_147", false)) + 2, maneuver(flightSuit(id, "1_3", "1_147", false)));
        }
        // Zev Senesca already adds 3 to Rogue 2: "at least 2" leaves that, "limit +2" makes it 2
        int withThree = maneuver(flightSuit("1_152", "3_27", "3_67", false));
        assertEquals(withThree - 1, maneuver(flightSuit("4_14", "3_27", "3_67", false)));
        assertEquals(withThree, maneuver(flightSuit("4_14d", "3_27", "3_67", false)));
        assertEquals(withThree, maneuver(flightSuit("4_14o", "3_27", "3_67", false)));
    }

    @Test
    public void RebelFlightSuitPrintedWorksWithStarfightersOnlyAndAboardThem() {
        for (String id : new String[]{"4_14", "4_14o", "4_14d"}) {
            boolean printed = id.endsWith("o");
            // Biggs pilots a Y-wing, or a snowspeeder
            var ywing = flightSuit(id, "1_3", "1_147", false);
            assertTrue(id, ywing.IsMatchingPilot(ywing.GetLSCard("craft"), ywing.GetLSCard("pilot")));
            var speeder = flightSuit(id, "1_3", "3_69", false);
            assertEquals(id, !printed, speeder.IsMatchingPilot(speeder.GetLSCard("craft"), speeder.GetLSCard("pilot")));
            assertEquals(id, printed ? 4 : 6, maneuver(speeder));
            // As a passenger of the Millennium Falcon
            var falcon = flightSuit(id, "1_3", "1_143", true);
            assertEquals(id, printed, falcon.IsMatchingPilot(falcon.GetLSCard("craft"), falcon.GetLSCard("pilot")));
        }
    }

    // ---------------------------------------------------------------- Retractable Arm

    @Test
    public void RetractableArmPrintedIsImmuneToTheCardDisarmedOnly() {
        for (String id : new String[]{"4_15", "4_15o"}) {
            var scn = scenario(Map.of("arm", id, "r2", "2_14", "blaster", "1_152"), Map.of("disarmed", "1_214", "vader", "1_168"));
            var r2 = scn.GetLSCard("r2");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), r2, scn.GetDSCard("vader"));
            scn.AttachCardsTo(r2, scn.GetLSCard("arm"), scn.GetLSCard("blaster"));
            scn.MoveCardsToDSHand(scn.GetDSCard("disarmed"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertFalse(id, scn.DSDeployAvailable(scn.GetDSCard("disarmed")));
            // Only the current card also stops other cards from making the droid Disarmed
            var querying = scn.game().getModifiersQuerying();
            assertEquals(id, older(id), querying.getModifiersAffectingCard(scn.gameState(), ModifierType.MAY_NOT_BE_DISARMED, r2).isEmpty());
        }
    }

    // ---------------------------------------------------------------- Asteroid Sanctuary

    private static VirtualTableScenario sanctuary(String id) {
        var scn = scenario(Map.of("sanctuary", id, "field", "4_81", "field2", "4_81"), Map.of("system", "1_289"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveLocationToTable(scn.GetLSCard("field"));
        scn.MoveLocationToTable(scn.GetLSCard("field2"));
        return scn;
    }

    @Test
    public void AsteroidSanctuaryPrintedDeploysOnAnyAsteroidSector() {
        for (String id : new String[]{"4_17", "4_17o"}) {
            var scn = sanctuary(id);
            scn.MoveCardsToLSHand(scn.GetLSCard("sanctuary"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertEquals(id, older(id), scn.LSDeployAvailable(scn.GetLSCard("sanctuary")));
        }
    }

    @Test
    public void AsteroidSanctuaryPrintedMakesOpponentLoseForceInOpponentsControlPhase() {
        for (String id : new String[]{"4_17", "4_17o"}) {
            var scn = sanctuary(id);
            scn.AttachCardsTo(scn.GetLSCard("field"), scn.GetLSCard("sanctuary"));
            scn.SkipToPhase(Phase.CONTROL);
            int lostPile = scn.GetDSLostPileCount();
            scn.PassControlActions();
            scn.PassAllResponses();
            assertEquals(id, older(id), scn.AwaitingDSForceLossPayment());
            if (older(id)) {
                scn.DSPayRemainingForceLossFromReserveDeck();
                // Two asteroid sectors that Dark Side does not occupy
                assertEquals(lostPile + 2, scn.GetDSLostPileCount());
            }
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(id, !older(id), scn.LSCardActionAvailable(scn.GetLSCard("sanctuary")));
        }
    }

    // ---------------------------------------------------------------- Descent Into The Dark

    private static VirtualTableScenario vaderDeploying(String id, boolean onTable) {
        var scn = scenario(Map.of("descent", id), Map.of("vader", "1_168"));
        scn.StartGame();
        if (onTable)
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("descent"));
        else
            scn.MoveCardsToLSHand(scn.GetLSCard("descent"));
        scn.MoveCardsToDSHand(scn.GetDSCard("vader"));
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("vader"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void DescentIntoTheDarkPrintedDeploysDuringOpponentsTurnToo() {
        for (String id : new String[]{"4_20", "4_20o"}) {
            var scn = vaderDeploying(id, false);
            assertEquals(id, older(id), passUntilPlayable(scn, true, scn.GetLSCard("descent")));
            if (older(id)) {
                scn.LSPlayCard(scn.GetLSCard("descent"));
                scn.PassAllResponses();
                assertEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard("descent").getZone());
                assertEquals(0, scn.GetDSUsedPileCount());
            }
        }
    }

    @Test
    public void DescentIntoTheDarkPrintedStaysAndRecirculatesEveryCardPlacedInAUsedPile() {
        var current = vaderDeploying("4_20", true);
        current.PassAllResponses();
        assertTrue(lost(current.GetLSCard("descent")));
        assertTrue(current.GetDSUsedPileCount() > 0);

        var scn = vaderDeploying("4_20o", true);
        int lifeForce = scn.GetDSLifeForceRemaining();
        scn.PassAllResponses();
        assertEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard("descent").getZone());
        assertEquals(0, scn.GetDSUsedPileCount());
        assertEquals(lifeForce, scn.GetDSLifeForceRemaining());
        assertTrue(scn.CardsAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader")));
    }

    // ---------------------------------------------------------------- Stone Pile

    private static VirtualTableScenario stonePile(String id) {
        var scn = scenario(Map.of("pile", id, "jungle", "4_86"), Map.of("vader", "1_168", "tarkin", "1_179", "trooper", "1_194"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("jungle"));
        scn.MoveCardsToDSHand(scn.GetDSCard("vader"), scn.GetDSCard("tarkin"));
        scn.MoveCardsToLSHand(scn.GetLSCard("pile"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("pile"));
        scn.LSChooseCard(scn.GetLSCard("jungle"));
        scn.PassAllResponses();
        assertEquals(2, scn.GetStackedCards(scn.GetLSCard("pile")).size());
        return scn;
    }

    @Test
    public void StonePilePrintedReturnsTheCardsOnlyIfCanceled() {
        for (String id : new String[]{"4_39", "4_39o"}) {
            // Dark Side occupies the site: canceled
            var canceled = stonePile(id);
            canceled.MoveCardsToLocation(canceled.GetLSCard("jungle"), canceled.GetDSCard("trooper"));
            canceled.DSPass();
            canceled.LSPass();
            canceled.PassAllResponses();
            assertTrue(id, lost(canceled.GetLSCard("pile")));
            assertInHand(canceled.GetDSCard("vader"), canceled.GetDSCard("tarkin"));

            // Lost, but not canceled
            var scn = stonePile(id);
            var pile = scn.GetLSCard("pile");
            scn.DSExecuteAdHocEffect(pile, new LoseCardFromTableEffect(new TopLevelGameTextAction(pile, 1), pile));
            scn.PassAllResponses();
            assertTrue(id, lost(pile));
            assertEquals(id, older(id) ? 0 : 2, scn.GetDSHandCount());
            assertEquals(id, older(id), scn.GetDSCard("vader").getZone() != Zone.HAND);
        }
    }

    // ---------------------------------------------------------------- Effective Repairs

    @Test
    public void EffectiveRepairsPrintedTakesOnlyTheNamedKindsOfEffectsFromLostPile() {
        for (String id : new String[]{"4_49", "4_49o"}) {
            // Traffic Control (Effect), Plea To The Court (Political Effect) and Bidding (Utinni Effect)
            var scn = scenario(Map.of("repairs", id, "effect", "1_61", "political", "12_45", "utinni", "4_42"), Map.of());
            scn.StartGame();
            scn.MoveCardsToLSHand(scn.GetLSCard("repairs"));
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("effect"), scn.GetLSCard("political"), scn.GetLSCard("utinni"));
            scn.LSActivateForceCheat(3);
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSPlayCard(scn.GetLSCard("repairs"), "Effect into hand");
            scn.PassAllResponsesUntil(older(id) ? "hoose card to take" : "etrieve");
            // The whole pile is shown; the Political Effect may be chosen only with the current card
            assertEquals(id, older(id) ? 2 : 3, scn.LSGetSelectableCount());
            scn.LSChooseCard(scn.GetLSCard("utinni"));
            scn.PassAllResponses();
            assertInHand(scn.GetLSCard("utinni"));
        }
    }

    // ---------------------------------------------------------------- Egregious Pilot Error, Moving To Attack Position

    @Test
    public void EgregiousPilotErrorPrintedNeedsStarshipsAtASystem() {
        for (String id : new String[]{"4_50", "4_50o"}) {
            for (boolean sector : new boolean[]{false, true}) {
                var scn = scenario(Map.of("error", id, "field", "4_81"), Map.of("system", "1_289", "destroyer", "1_302", "destroyer2", "2_155"));
                scn.StartGame();
                scn.MoveLocationToTable(scn.GetDSCard("system"));
                scn.MoveLocationToTable(scn.GetLSCard("field"));
                scn.MoveCardsToLocation(sector ? scn.GetLSCard("field") : scn.GetDSCard("system"), scn.GetDSCard("destroyer"), scn.GetDSCard("destroyer2"));
                scn.MoveCardsToLSHand(scn.GetLSCard("error"));
                scn.SkipToPhase(Phase.CONTROL);
                scn.DSPass();
                assertEquals(id, !sector || !older(id), scn.LSCardPlayAvailable(scn.GetLSCard("error")));
            }
        }
    }

    @Test
    public void MovingToAttackPositionPrintedNeedsABattleAtASystem() {
        for (String id : new String[]{"4_57", "4_57o"}) {
            for (boolean sector : new boolean[]{false, true}) {
                var scn = scenario(Map.of("position", id, "xwing", "1_146", "clouds", "5_85"), Map.of("system", "5_164", "tie", "1_304"));
                scn.StartGame();
                scn.MoveLocationToTable(scn.GetDSCard("system"));
                scn.MoveLocationToTable(scn.GetLSCard("clouds"));
                var place = sector ? scn.GetLSCard("clouds") : scn.GetDSCard("system");
                scn.MoveCardsToLocation(place, scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
                scn.MoveCardsToLSHand(scn.GetLSCard("position"));
                scn.LSActivateForceCheat(2);
                scn.SkipToLSTurn(Phase.BATTLE);
                scn.LSInitiateBattle(place);
                scn.PassAllResponses();
                assertTrue(id, scn.AwaitingLSWeaponsSegmentActions());
                assertEquals(id, !sector || !older(id), scn.LSCardPlayAvailable(scn.GetLSCard("position")));
            }
        }
    }

    // ---------------------------------------------------------------- Dagobah

    @Test
    public void DagobahPrintedCancelsOpponentsForceDrainThatWasInitiated() {
        for (String id : new String[]{"4_84", "4_84o"}) {
            var scn = scenario(Map.of("dagobah", id, "cruiser", "9_79"), Map.of("destroyer", "1_302"));
            var dagobah = scn.GetLSCard("dagobah");
            scn.StartGame();
            scn.MoveLocationToTable(dagobah);
            scn.MoveCardsToLocation(dagobah, scn.GetLSCard("cruiser"));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(id, older(id), scn.LSForceDrainAvailable(dagobah));
            if (older(id)) {
                int lostPile = scn.GetDSLostPileCount();
                scn.LSForceDrainAt(dagobah);
                scn.PassAllResponses();
                assertFalse(scn.IsActiveForceDrain());
                assertFalse(scn.AwaitingDSForceLossPayment());
                assertEquals(lostPile, scn.GetDSLostPileCount());
            }

            // Dark Side may not Force drain here
            var dark = scenario(Map.of("dagobah", id), Map.of("destroyer", "1_302"));
            dark.StartGame();
            dark.MoveLocationToTable(dark.GetLSCard("dagobah"));
            dark.MoveCardsToLocation(dark.GetLSCard("dagobah"), dark.GetDSCard("destroyer"));
            dark.SkipToPhase(Phase.CONTROL);
            assertFalse(id, dark.DSForceDrainAvailable(dark.GetLSCard("dagobah")));
        }
    }

    // ---------------------------------------------------------------- Captain Needa

    @Test
    public void CaptainNeedaOlderTextsMustBeForfeitedBeforeEvenAHitCharacter() {
        for (String id : new String[]{"4_93", "4_93o", "4_93d"}) {
            var scn = scenario(Map.of("luke", "1_19", "blaster", "1_152"), Map.of("needa", id));
            var site = scn.GetDSStartingLocation();
            var needa = scn.GetDSCard("needa");
            scn.StartGame();
            scn.MoveCardsToLocation(site, needa, scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetLSCard("luke"),
                    scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3), scn.GetLSFiller(4), scn.GetLSFiller(5));
            scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
            scn.LSActivateForceCheat(3);
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(site);
            scn.PassAllResponses();
            scn.LSUseCardAction(scn.GetLSCard("blaster"));
            scn.PrepareLSDestiny(6);
            scn.LSChooseCard(scn.GetDSFiller(1));
            scn.PassAllResponses();
            assertTrue(id, scn.GetDSFiller(1).isHit());
            scn.PassWeaponsSegmentActions();
            scn.SkipBattleDestinyDraws(false);
            scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
            assertTrue(id, scn.DSHasCardChoiceAvailable(needa));
            assertEquals(id, !older(id), scn.DSHasCardChoiceAvailable(scn.GetDSFiller(1)));
            assertFalse(id, scn.DSHasCardChoiceAvailable(scn.GetDSFiller(2)));
        }
    }

    // ---------------------------------------------------------------- Failure At The Cave

    @Test
    public void FailureAtTheCavePrintedTargetsAnApprenticeAnywhere() {
        for (String id : new String[]{"4_120", "4_120o"}) {
            var scn = scenario(Map.of("test", "4_77", "luke", "1_19", "jungle", "4_86"), Map.of("failure", id, "cave", "4_158"));
            var luke = scn.GetLSCard("luke");
            var test = scn.GetLSCard("test");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("jungle"));
            scn.MoveLocationToTable(scn.GetDSCard("cave"));
            // Luke, the apprentice, is on Tatooine
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
            scn.AttachCardsTo(scn.GetLSCard("jungle"), test);
            test.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, luke, Filters.sameCardId(luke));
            scn.MoveCardsToDSHand(scn.GetDSCard("failure"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(id, older(id), scn.DSDeployAvailable(scn.GetDSCard("failure")));
            if (older(id)) {
                scn.DSDeployCard(scn.GetDSCard("failure"));
                scn.DSChooseCard(scn.GetDSCard("cave"));
                scn.DSChooseCard(luke);
                scn.PassAllResponses();
                assertTrue(scn.IsAttachedTo(scn.GetDSCard("cave"), scn.GetDSCard("failure")));
                assertTrue(Filters.cardOnTableTargeting(luke).accepts(scn.game(), scn.GetDSCard("failure")));
            }
        }
    }

    // ---------------------------------------------------------------- Location, Location, Location and Civil Disorder

    @Test
    public void LocationLocationLocationPrintedPlayerMayLoseTheForceDuringTheirDeployPhase() {
        for (boolean light : new boolean[]{false, true}) {
            for (String id : new String[]{"4_126", "4_126o"}) {
                var scn = scenario(Map.of(), Map.of("location", id));
                var location = scn.GetDSCard("location");
                scn.StartGame();
                scn.MoveCardsToDSSideOfTable(location);
                if (light) {
                    // Dark Side pays at the end of its own deploy phase first
                    scn.SkipToPhase(Phase.DEPLOY);
                    scn.PassDeployActions();
                    scn.PassAllResponses();
                    scn.DSPayForceLossFromReserveDeck();
                    scn.SkipToLSTurn(Phase.DEPLOY);
                }
                else {
                    scn.SkipToPhase(Phase.DEPLOY);
                }
                assertEquals(id, older(id), light ? scn.LSCardActionAvailable(location) : scn.DSCardActionAvailable(location));
                int lostPile = light ? scn.GetLSLostPileCount() : scn.GetDSLostPileCount();
                if (older(id)) {
                    if (light) {
                        scn.LSUseCardAction(location, "Lose 1 Force");
                        scn.PassAllResponses();
                        scn.LSPayForceLossFromReserveDeck();
                    }
                    else {
                        scn.DSUseCardAction(location, "Lose 1 Force");
                        scn.PassAllResponses();
                        scn.DSPayForceLossFromReserveDeck();
                    }
                    scn.PassAllResponses();
                    assertEquals(lostPile + 1, light ? scn.GetLSLostPileCount() : scn.GetDSLostPileCount());
                    assertEquals(Phase.DEPLOY, scn.GetCurrentPhase());
                }
                // At the end of the phase it is lost only if they have done neither
                scn.PassDeployActions();
                scn.PassAllResponses();
                assertEquals(id, !older(id), light ? scn.AwaitingLSForceLossPayment() : scn.AwaitingDSForceLossPayment());
            }
        }
    }

    @Test
    public void LocationLocationLocationPrintedStillTakesTheForceAtTheEndOfThePhase() {
        var scn = scenario(Map.of(), Map.of("location", "4_126o"));
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("location"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassDeployActions();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
    }

    @Test
    public void CivilDisorderPrintedOpponentMayLoseTheForceDuringTheirDeployPhase() {
        for (String id : new String[]{"5_20", "5_20o"}) {
            for (boolean early : new boolean[]{false, true}) {
                if (early && !older(id))
                    continue;
                var scn = scenario(Map.of("disorder", id), Map.of());
                var disorder = scn.GetLSCard("disorder");
                scn.StartGame();
                scn.MoveCardsToLSHand(disorder);
                scn.SkipToLSTurn(Phase.DEPLOY);
                scn.LSDeployCard(disorder);
                scn.PassAllResponses();
                scn.SkipToDSTurn(Phase.DEPLOY);
                assertEquals(id, older(id), scn.DSCardActionAvailable(disorder));
                int lostPile = scn.GetDSLostPileCount();
                if (early) {
                    scn.DSUseCardAction(disorder, "Lose 2 Force");
                    scn.PassAllResponses();
                    scn.DSPayRemainingForceLossFromReserveDeck();
                    scn.PassAllResponses();
                    assertEquals(lostPile + 2, scn.GetDSLostPileCount());
                    scn.LSPass();
                    assertFalse(scn.DSCardActionAvailable(disorder));
                }
                scn.PassDeployActions();
                scn.PassAllResponses();
                assertEquals(id, !early, scn.AwaitingDSForceLossPayment());
            }
        }
    }

    // ---------------------------------------------------------------- Lost In Space

    /**
     * Luke is aboard a Y-wing or a Mon Calamari Star Cruiser at the Tatooine system. In a battle Light Side forfeits
     * him, or the starship he is aboard.
     */
    private static VirtualTableScenario lostPilot(String id, boolean aboardStarfighter, boolean starshipLost) {
        var scn = scenario(Map.of("luke", "1_19", "ywing", "1_147", "cruiser", "9_79"),
                Map.of("space", id, "system", "1_289", "destroyer", "1_302", "destroyer2", "2_155"));
        var system = scn.GetDSCard("system");
        var starship = scn.GetLSCard(aboardStarfighter ? "ywing" : "cruiser");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetDSCard("destroyer"), scn.GetDSCard("destroyer2"), starship);
        if (aboardStarfighter)
            scn.BoardAsPilot(starship, scn.GetLSCard("luke"));
        else
            scn.BoardAsPassenger(starship, scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("space"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(starshipLost ? starship : scn.GetLSCard("luke"));
        // A starship with Luke still aboard is forfeited only after a confirmation
        if (scn.LSDecisionAvailable("Do you still want to forfeit it?"))
            scn.LSChooseYes();
        return scn;
    }

    /** Passes responses until Dark Side may play Lost In Space, or until something else happens. */
    private static boolean mayPlayLostInSpace(VirtualTableScenario scn) {
        for (int i = 0; i < 40 && scn.GetCurrentDecision() != null; ++i) {
            if (scn.DSDecisionAvailable("esponse") && scn.DSCardPlayAvailable(scn.GetDSCard("space")))
                return true;
            if (scn.LSDecisionAvailable("Choose card to put on Lost Pile"))
                scn.LSChooseCard(scn.GetLSCard("luke"));
            else if (scn.GetCurrentDecision().getText().contains("esponse"))
                scn.PlayerPass(scn.GetDecidingPlayer());
            else
                return false;
        }
        return false;
    }

    @Test
    public void LostInSpacePrintedNeedsAPilotAboardAStarfighterThatWasJustLost() {
        for (String id : new String[]{"4_127", "4_127o"}) {
            assertTrue(id, mayPlayLostInSpace(lostPilot(id, true, true)));
            // Only the pilot was lost; or the pilot was aboard a capital starship
            assertEquals(id, !older(id), mayPlayLostInSpace(lostPilot(id, false, false)));
        }
    }

    @Test
    public void LostInSpacePrintedPilotDriftsAndMayBeTargetedDuringBattle() {
        for (String id : new String[]{"4_127", "4_127o"}) {
            var scn = lostPilot(id, true, true);
            var space = scn.GetDSCard("space");
            var luke = scn.GetLSCard("luke");
            assertTrue(mayPlayLostInSpace(scn));
            scn.DSPlayCard(space);
            scn.DSChooseCard(scn.GetDSCard("system"));
            for (int i = 0; i < 20 && !scn.IsStackedOn(space, luke); ++i)
                scn.PlayerPass(scn.GetDecidingPlayer());
            assertTrue(id, scn.IsStackedOn(space, luke));
            assertTrue(id, scn.IsActiveBattle());
            assertEquals(id, older(id), scn.game().getModifiersQuerying().canBeTargetedByWeaponsAsIfPresent(scn.gameState(), luke));
        }
    }

    // ---------------------------------------------------------------- Frustration

    /** Dark Side targets one of two Rebel Troopers in hand. Light Side deploys the other. Returns whether the target is lost. */
    private static boolean targetedTrooperIsLost(String id) {
        var scn = scenario(Map.of("trooper", "1_28", "trooper2", "1_28"), Map.of("frustration", id));
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("frustration"));
        scn.MoveCardsToLSHand(trooper, scn.GetLSCard("trooper2"));
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("frustration"));
        scn.PassAllResponses();
        if (scn.DSAnyDecisionsAvailable() && scn.DSGetDecision().getText().toLowerCase().contains("hand"))
            scn.DSDismissRevealedCards();
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("trooper2"), scn.GetLSStartingLocation());
        scn.SkipToDSTurn(Phase.DRAW);
        scn.PassDrawActions();
        for (int i = 0; i < 30 && !lost(trooper) && scn.GetCurrentDecision() != null && !scn.GetCurrentDecision().getText().contains("ction or"); ++i) {
            if (scn.LSDecisionAvailable("hoose"))
                scn.LSChooseCard(trooper);
            else
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return lost(trooper);
    }

    @Test
    public void FrustrationOlderTextsNeedTheTargetedCardItselfToBeDeployed() {
        assertFalse(targetedTrooperIsLost("4_142"));
        assertTrue(targetedTrooperIsLost("4_142o"));
        assertTrue(targetedTrooperIsLost("4_142d"));
    }

    /** The print shows the red icon, the Glossary of November 1998 and every later text say Light Side. */
    @Test
    public void FrustrationPrintedCountsDarkSideForceIcons() {
        for (String id : new String[]{"4_142", "4_142d", "4_142o"}) {
            // Obi-Wan's Hut has more Light Side than Dark Side icons
            var scn = scenario(Map.of("trooper", "1_28", "pilot", "1_27", "luke", "1_19", "hut", "1_134"), Map.of("frustration", id));
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("hut"));
            scn.MoveCardsToDSHand(scn.GetDSCard("frustration"));
            scn.MoveCardsToLSHand(scn.GetLSCard("trooper"), scn.GetLSCard("pilot"), scn.GetLSCard("luke"));
            float light = scn.game().getModifiersQuerying().getTotalForceIconCount(scn.gameState(), scn.LS);
            float dark = scn.game().getModifiersQuerying().getTotalForceIconCount(scn.gameState(), scn.DS);
            assertTrue(light + " Light, " + dark + " Dark", dark > 1 && light > dark && dark <= 3);
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSPlayCard(scn.GetDSCard("frustration"));
            scn.PassAllResponses();
            scn.DSDismissRevealedCards();
            float icons = id.endsWith("o") ? dark : light;
            for (String name : new String[]{"trooper", "pilot", "luke"}) {
                var card = scn.GetLSCard(name);
                assertEquals(id + " " + name, card.getBlueprint().getDeployCost() < icons, scn.DSHasCardChoiceAvailable(card));
            }
        }
    }
}
