package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.cards.effects.*;
import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.ActivateForceEffect;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/**
 * Played tests of the Dark Side Premiere and the A New Hope text states (docs/legacy-versions.md, "Text states"): each test
 * plays the same situation with the bare card and with the older text and checks what differs.
 */
public class PremiereNewHopePrintedDarkGameplayTests {
    private static VirtualTableScenario ground(Map<String, String> light, Map<String, String> dark) {
        return scenario(light, dark, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation);
    }

    private static VirtualTableScenario space(Map<String, String> light, Map<String, String> dark) {
        return scenario(light, dark, StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem);
    }

    private static VirtualTableScenario scenario(Map<String, String> light, Map<String, String> dark, StartingSetup ls, StartingSetup ds) {
        var scn = new VirtualTableScenario(new HashMap<>(light), new HashMap<>(dark), 20, 20, ls, ds,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
        scn.StartGame();
        return scn;
    }

    // ---------------------------------------------------------------- Admiral Motti (1_164o)

    private static int mottiPiloting(String id, String craftId, boolean starship) {
        var scn = starship ? space(Map.of(), Map.of("motti", id, "craft", craftId)) : ground(Map.of(), Map.of("motti", id, "craft", craftId));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("craft"));
        scn.BoardAsPilot(scn.GetDSCard("craft"), scn.GetDSCard("motti"));
        return scn.GetPower(scn.GetDSCard("craft"));
    }

    @Test
    public void AdmiralMottiPrintedAddsPowerOnlyToStarships() {
        assertEquals(mottiPiloting("1_164", "1_301", true), mottiPiloting("1_164o", "1_301", true));
        assertEquals(mottiPiloting("1_164", "8_172", false) - 2, mottiPiloting("1_164o", "8_172", false));
    }

    // ---------------------------------------------------------------- EG-6 (1_175o)

    @Test
    public void EG6PrintedIsPowerPlusOneForEachDroidPresentOfEitherPlayer() {
        for (String id : new String[]{"1_175", "1_175o"}) {
            var scn = ground(Map.of("x2", "1_24"), Map.of("eg6", id, "eg6b", "1_175", "mse", "1_193"));
            var eg6 = scn.GetDSCard("eg6");
            var droid = scn.GetDSCard("mse");
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), eg6, droid, scn.GetLSCard("x2"));
            if (id.endsWith("o")) {
                assertEquals(2, scn.GetPower(eg6)); // its own droid and Light Side's R2-X2
                assertEquals(1, scn.GetPower(droid));
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("eg6b"));
                assertEquals(2, scn.GetPower(eg6)); // another power droid does not count
            } else {
                assertEquals(0, scn.GetPower(eg6));
                assertEquals(1 + 1, scn.GetPower(droid));
            }
        }
    }

    // ---------------------------------------------------------------- M'iiyoom Onith (1_187o)

    @Test
    public void MiiyoomOnithPrintedHasNoLimitPerControlPhase() {
        for (String id : new String[]{"1_187", "1_187o"}) {
            var scn = ground(Map.of("leia", "1_17"), Map.of("miiyoom", id));
            var miiyoom = scn.GetDSCard("miiyoom");
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), miiyoom);
            scn.EnsureDSForcePile(12);
            for (var card : new java.util.ArrayList<>(scn.GetLSHand()))
                scn.MoveCardsToTopOfLSReserveDeck((PhysicalCardImpl) card);
            scn.MoveCardsToLSHand(scn.GetLSCard("leia"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSUseCardAction(miiyoom, "Reveal");
            for (int i = 0; i < 8 && !scn.AwaitingLSControlPhaseActions(); i++) {
                if (scn.DSDecisionAvailable("hand") || scn.DSDecisionAvailable("eveal"))
                    scn.DSPass();
                else
                    scn.PassAllResponses();
            }
            scn.LSPass();
            assertEquals(id, id.endsWith("o"), scn.DSCardActionAvailable(miiyoom, "Reveal"));
        }
    }

    // ---------------------------------------------------------------- MSE-6 'Mouse' Droid (1_188o)

    @Test
    public void MouseDroidPrintedDeploysAboardStarshipOfCharacterTargetedByKesselRun() {
        for (String id : new String[]{"1_188", "1_188o"}) {
            var scn = space(Map.of("run", "1_52", "han", "1_11"), Map.of("mouse", id, "necklace", "1_226", "kessel", "1_288", "shuttle", "1_301", "tarkin", "1_179"));
            var necklace = scn.GetDSCard("necklace");
            var destroyer = scn.GetDSCard("shuttle");
            var tarkin = scn.GetDSCard("tarkin");
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), destroyer);
            scn.BoardAsPassenger(destroyer, tarkin);
            scn.AttachCardsTo(scn.GetDSStartingLocation(), necklace);
            necklace.setTargetedCard(TargetId.UTINNI_EFFECT_TARGET_1, 0, tarkin, Filters.any);
            scn.MoveCardsToDSHand(scn.GetDSCard("mouse"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(id, id.endsWith("o"), scn.DSDeployAvailable(scn.GetDSCard("mouse")));
            if (id.endsWith("o")) {
                scn.DSDeployCard(scn.GetDSCard("mouse"));
                if (scn.DSHasCardChoiceAvailable(destroyer))
                    scn.DSChooseCard(destroyer);
                scn.PassAllResponses();
                assertTrue(scn.IsAboard(destroyer, scn.GetDSCard("mouse")));
            }
        }
    }

    @Test
    public void MouseDroidPrintedDeploysToSmugglerTargetedByKesselRun() {
        for (String id : new String[]{"1_188", "1_188o"}) {
            var scn = ground(Map.of("run", "1_52", "han", "1_11", "kesselL", "1_126"), Map.of("mouse", id));
            scn.MoveLocationToTable(scn.GetLSCard("kesselL"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
            scn.AttachCardsTo(scn.GetLSCard("kesselL"), scn.GetLSCard("run"));
            scn.GetLSCard("run").setTargetedCard(TargetId.UTINNI_EFFECT_TARGET_1, 0, scn.GetLSCard("han"), Filters.any);
            scn.MoveCardsToDSHand(scn.GetDSCard("mouse"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(id, id.endsWith("o"), scn.DSDeployAvailable(scn.GetDSCard("mouse")));
        }
    }

    // ---------------------------------------------------------------- Tonnika Sisters (1_195o)

    @Test
    public void TonnikaSistersPrintedRequireDoubleForceToMove() {
        for (String id : new String[]{"1_195", "1_195o"}) {
            var scn = ground(Map.of("cantina", "1_128"), Map.of("sisters", id));
            var sisters = scn.GetDSCard("sisters");
            scn.MoveLocationToTable(scn.GetLSCard("cantina"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), sisters);
            scn.EnsureDSForcePile(4);
            scn.SkipToPhase(Phase.MOVE);
            int force = scn.GetDSForcePileCount();
            scn.DSMoveCard(sisters, scn.GetLSCard("cantina"));
            scn.PassAllResponses();
            assertAtLocation(scn.GetLSCard("cantina"), sisters);
            assertEquals(id, force - (id.endsWith("o") ? 2 : 1), scn.GetDSForcePileCount());
        }
    }

    // ---------------------------------------------------------------- Blaster Scope (1_199o, 1_199d, 1_199o1)

    private static final String[] SCOPES = {"1_199", "1_199o", "1_199d", "1_199o1"};

    @Test
    public void BlasterScopeOlderTextsDeployOnFewerWeapons() {
        for (String id : SCOPES) {
            var scn = ground(Map.of(), Map.of("scope", id, "blaster", "1_317", "rifle", "1_312", "concussion", "4_174", "fett", "5_180", "vader", "1_168"));
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSCard("vader"));
            scn.AttachCardsTo(scn.GetDSFiller(1), scn.GetDSCard("blaster"));
            scn.AttachCardsTo(scn.GetDSFiller(2), scn.GetDSCard("rifle"));
            scn.AttachCardsTo(scn.GetDSFiller(3), scn.GetDSCard("concussion"));
            scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("fett"));
            assertTrue(Filters.blaster.accepts(scn.game(), scn.GetDSCard("fett")));
            scn.MoveCardsToDSHand(scn.GetDSCard("scope"));
            scn.SkipToPhase(Phase.DEPLOY);
            scn.DSDeployCard(scn.GetDSCard("scope"));
            assertTrue(id, scn.DSHasCardChoicesAvailable(scn.GetDSCard("blaster"), scn.GetDSCard("rifle")));
            assertEquals(id, id.equals("1_199"), scn.DSHasCardChoiceAvailable(scn.GetDSCard("concussion")));
            assertEquals(id, id.equals("1_199") || id.equals("1_199o1"), scn.DSHasCardChoiceAvailable(scn.GetDSCard("fett")));
        }
    }

    @Test
    public void BlasterScopePrintedTargetsAdjacentSiteOnlyDuringBattleWherePresent() {
        for (String id : SCOPES) {
            var scn = ground(Map.of("cantina", "1_128", "speeder", "1_149"), Map.of("scope", id, "rifle", "1_312"));
            var site = scn.GetDSStartingLocation();
            scn.MoveLocationToTable(scn.GetLSCard("cantina"));
            scn.MoveCardsToLocation(site, scn.GetDSFiller(1), scn.GetLSFiller(1));
            scn.AttachCardsTo(scn.GetDSFiller(1), scn.GetDSCard("rifle"));
            scn.AttachCardsTo(scn.GetDSCard("rifle"), scn.GetDSCard("scope"));
            var modifiers = scn.game().getModifiersQuerying();
            scn.SkipToPhase(Phase.BATTLE);
            assertEquals(id, !id.equals("1_199o"), modifiers.canWeaponTargetAdjacentSite(scn.gameState(), scn.GetDSCard("rifle")));
            scn.EnsureDSForcePile(4);
            scn.DSInitiateBattle(site);
            assertTrue(id, modifiers.canWeaponTargetAdjacentSite(scn.gameState(), scn.GetDSCard("rifle")));
        }
    }

    // ---------------------------------------------------------------- Fusion Generator Supply Tanks (1_203o)

    @Test
    public void DarkFusionGeneratorSupplyTanksPrintedDeploysAtSystemButNotAtSector() {
        for (String id : new String[]{"1_203", "1_203o"}) {
            var scn = space(Map.of("bespin", "5_76", "sector", "5_77", "bay", "5_83"), Map.of("tanks", id, "tie", "1_304", "tie2", "1_304"));
            for (String location : new String[]{"bespin", "sector", "bay"})
                scn.MoveLocationToTable(scn.GetLSCard(location));
            scn.MoveCardsToLocation(scn.GetLSCard("bespin"), scn.GetDSCard("tie"));
            scn.MoveCardsToLocation(scn.GetLSCard("sector"), scn.GetDSCard("tie2"));
            scn.MoveCardsToDSHand(scn.GetDSCard("tanks"));
            scn.SkipToPhase(Phase.DEPLOY);
            scn.DSDeployCard(scn.GetDSCard("tanks"));
            assertTrue(id, scn.DSHasCardChoiceAvailable(scn.GetDSCard("tie")));
            assertEquals(id, !id.endsWith("o"), scn.DSHasCardChoiceAvailable(scn.GetDSCard("tie2")));
        }
    }

    // ---------------------------------------------------------------- Baniss Keeg (1_209o)

    @Test
    public void BanissKeegPrintedDeploysOnEitherPlayersCharacter() {
        for (String id : new String[]{"1_209", "1_209o"}) {
            var scn = ground(Map.of(), Map.of("keeg", id));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSFiller(1), scn.GetDSFiller(1));
            scn.MoveCardsToDSHand(scn.GetDSCard("keeg"));
            scn.SkipToPhase(Phase.DEPLOY);
            scn.DSUseCardAction(scn.GetDSCard("keeg"), "non-pilot");
            assertEquals(id, id.endsWith("o"), scn.DSHasCardChoiceAvailable(scn.GetLSFiller(1)));
        }
    }

    private static int keegPower(String id, String craftId) {
        var scn = ground(Map.of(), Map.of("keeg", id, "craft", craftId));
        var trooper = scn.GetDSFiller(1);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper);
        scn.MoveCardsToDSHand(scn.GetDSCard("keeg"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("keeg"), "non-pilot");
        if (scn.DSHasCardChoiceAvailable(trooper))
            scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(trooper, scn.GetDSCard("keeg")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("craft"));
        scn.BoardAsPilot(scn.GetDSCard("craft"), trooper);
        return scn.GetPower(scn.GetDSCard("craft"));
    }

    @Test
    public void BanissKeegPrintedAddsPowerOnlyToStarship() {
        assertEquals(keegPower("1_209", "1_301"), keegPower("1_209o", "1_301"));
        assertEquals(keegPower("1_209", "8_172") - 2, keegPower("1_209o", "8_172"));
    }

    // ---------------------------------------------------------------- Blaster Rack (1_211o)

    @Test
    public void BlasterRackPrintedRedeploysTheWeaponWithJustDeployedResponses() {
        var scn = ground(Map.of(), Map.of("rack", "1_211o", "saber", "214_3", "gideon", "223_18"));
        var rack = scn.GetDSCard("rack");
        var saber = scn.GetDSCard("saber");
        var gideon = scn.GetDSCard("gideon");
        scn.MoveCardsToDSSideOfTable(rack);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), gideon);
        scn.StackCardsOn(rack, saber);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetTopOfDSReserveDeck());
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(rack, "Transfer stacked weapon"));
        scn.DSUseCardAction(rack, "Re-deploy stacked weapon");
        if (scn.DSHasCardChoiceAvailable(gideon))
            scn.DSChooseCard(gideon);
        // Moff Gideon responds to a just deployed Darksaber (the bare card transfers: Card_1_211_Tests)
        boolean offered = false;
        for (int i = 0; i < 8 && !scn.AwaitingLSDeployPhaseActions() && !offered; i++) {
            if (scn.DSDecisionAvailable("Optional responses") && scn.DSCardActionAvailable(gideon))
                offered = true;
            else if (scn.DSAnyDecisionsAvailable())
                scn.DSPass();
            else
                scn.LSPass();
        }
        assertTrue(offered);
        assertTrue(scn.IsAttachedTo(gideon, saber));
    }

    // ---------------------------------------------------------------- Dark Hours (1_212o)

    @Test
    public void DarkHoursPrintedSleepingCharacterMayMove() {
        for (String id : new String[]{"1_212", "1_212o"}) {
            var scn = ground(Map.of("luke", "1_19", "cantina", "1_128", "tatooine", "1_127", "nightfall", "1_56"), Map.of("hours", id));
            var luke = scn.GetLSCard("luke");
            var site = scn.GetDSStartingLocation();
            scn.MoveLocationToTable(scn.GetLSCard("cantina"));
            scn.MoveCardsToLocation(site, luke);
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            scn.AttachCardsTo(scn.GetLSCard("tatooine"), scn.GetLSCard("nightfall"));
            scn.MoveCardsToDSHand(scn.GetDSCard("hours"));
            scn.SkipToPhase(Phase.DEPLOY);
            scn.PrepareDSDestiny(6);
            scn.DSDeployCard(scn.GetDSCard("hours"));
            if (scn.DSHasCardChoiceAvailable(site))
                scn.DSChooseCard(site);
            for (int i = 0; i < 40 && !scn.AwaitingLSDeployPhaseActions(); i++) {
                if (scn.DSHasCardChoiceAvailable(luke))
                    scn.DSChooseCard(luke);
                else if (scn.DSAnyDecisionsAvailable())
                    scn.DSPass();
                else
                    scn.LSPass();
            }
            assertEquals(id, 0, scn.GetPower(luke));
            assertEquals(id, 0, scn.GetAbility(luke));
            assertEquals(id, 0, scn.GetForfeit(luke));
            scn.EnsureLSForcePile(4);
            scn.SkipToLSTurn(Phase.MOVE);
            assertEquals(id, id.endsWith("o"), scn.LSMoveAvailable(luke));
        }
    }

    // ---------------------------------------------------------------- Disarmed (1_214o)

    @Test
    public void DarkDisarmedPrintedDeploysOnCharacterAboardVehicleAtSameSite() {
        for (String id : new String[]{"1_214", "1_214o"}) {
            var scn = ground(Map.of("speeder", "1_151", "luke", "1_19", "blaster", "1_152"), Map.of("disarmed", id, "rifle", "1_312"));
            var luke = scn.GetLSCard("luke");
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(1), scn.GetLSCard("speeder"));
            scn.AttachCardsTo(scn.GetDSFiller(1), scn.GetDSCard("rifle"));
            scn.BoardAsPassenger(scn.GetLSCard("speeder"), luke);
            scn.AttachCardsTo(luke, scn.GetLSCard("blaster"));
            scn.MoveCardsToDSHand(scn.GetDSCard("disarmed"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(id, id.endsWith("o"), scn.DSCardPlayAvailable(scn.GetDSCard("disarmed")));
        }
    }

    // ---------------------------------------------------------------- I've Lost Artoo! (1_218o)

    @Test
    public void IveLostArtooPrintedReducesHyperspeedToZeroAndTheAstromechStays() {
        for (String id : new String[]{"1_218", "1_218o"}) {
            var scn = space(Map.of("xwing", "1_146", "x2", "1_24"), Map.of("artoo", id));
            var xwing = scn.GetLSCard("xwing");
            var x2 = scn.GetLSCard("x2");
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), xwing);
            scn.BoardAsPassenger(xwing, x2);
            scn.MoveCardsToDSHand(scn.GetDSCard("artoo"));
            scn.EnsureDSForcePile(3);
            scn.SkipToPhase(Phase.DEPLOY);
            scn.PrepareDSDestiny(2);
            scn.DSDeployCard(scn.GetDSCard("artoo"));
            for (int i = 0; i < 40 && !scn.AwaitingLSDeployPhaseActions(); i++) {
                if (scn.DSDecisionAvailable("Choose target"))
                    scn.DSChooseOption("Astromech");
                else if (scn.DSHasCardChoiceAvailable(xwing))
                    scn.DSChooseCard(xwing);
                else if (scn.DSHasCardChoiceAvailable(x2))
                    scn.DSChooseCard(x2);
                else if (scn.DSAnyDecisionsAvailable())
                    scn.DSPass();
                else
                    scn.LSPass();
            }
            if (id.endsWith("o")) {
                assertTrue(scn.IsAttachedTo(xwing, scn.GetDSCard("artoo")));
                assertTrue(scn.IsAboard(xwing, x2));
                assertEquals(0, scn.GetHyperspeed(xwing));
            } else {
                assertFalse(scn.IsAboard(xwing, x2));
                assertTrue(scn.GetHyperspeed(xwing) > 0);
            }
        }
    }

    @Test
    public void IveLostArtooPrintedIsLostIfDestinyIsOne() {
        var scn = space(Map.of("xwing", "1_146", "x2", "1_24"), Map.of("artoo", "1_218o"));
        var xwing = scn.GetLSCard("xwing");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), xwing);
        scn.BoardAsPassenger(xwing, scn.GetLSCard("x2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("artoo"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int hyperspeed = scn.GetHyperspeed(xwing);
        scn.PrepareDSDestiny(1);
        scn.DSDeployCard(scn.GetDSCard("artoo"));
        if (scn.DSHasCardChoiceAvailable(xwing))
            scn.DSChooseCard(xwing);
        scn.PassAllResponses();
        assertFalse(scn.IsAttachedTo(xwing, scn.GetDSCard("artoo")));
        assertEquals(hyperspeed, scn.GetHyperspeed(xwing));
    }

    // ---------------------------------------------------------------- Elis Helrot (1_243o)

    @Test
    public void ElisHelrotPrintedMayBePlayedDuringBattle() {
        for (String id : new String[]{"1_243", "1_243o"}) {
            var scn = ground(Map.of("luke", "1_19"), Map.of("elis", id, "vader", "1_168", "tagge", "1_178"));
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSCard("tagge"));
            scn.MoveCardsToDSHand(scn.GetDSCard("elis"));
            scn.EnsureDSForcePile(6);
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            assertEquals(id, id.endsWith("o"), scn.DSCardPlayAvailable(scn.GetDSCard("elis")));
        }
    }

    // ---------------------------------------------------------------- Evacuate? (1_245o)

    @Test
    public void EvacuatePrintedSavesCharactersOfEitherPlayerButOnlyToASite() {
        for (String id : new String[]{"1_245", "1_245o"}) {
            var scn = space(Map.of("cantina", "1_128", "corvette", "1_140", "leia", "1_17"), Map.of("evac", id, "executor", "4_167", "vcsd", "2_155"));
            var system = scn.GetLSStartingLocation();
            var leia = scn.GetLSCard("leia");
            var evac = scn.GetDSCard("evac");
            scn.MoveLocationToTable(scn.GetLSCard("cantina"));
            scn.MoveCardsToLocation(system, scn.GetLSCard("corvette"), scn.GetDSCard("executor"), scn.GetDSCard("vcsd"));
            scn.BoardAsPassenger(scn.GetLSCard("corvette"), leia);
            scn.MoveCardsToDSHand(evac);
            scn.EnsureLSForcePile(3);
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(system);
            scn.SkipToDamageSegment(false);
            scn.LSPayBattleDamageFromCardInPlay(scn.GetLSCard("corvette"));
            scn.LSChooseYes();
            for (int i = 0; i < 4 && !scn.DSDecisionAvailable("Optional responses") && scn.LSDecisionAvailable("Optional responses"); i++)
                scn.LSPass();
            assertEquals(id, id.endsWith("o"), scn.DSDecisionAvailable("Optional responses") && scn.DSCardPlayAvailable(evac));
            if (id.endsWith("o")) {
                scn.DSPlayCard(evac);
                assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("vcsd")));
                scn.DSChooseCard(scn.GetLSCard("cantina"));
                scn.PassAllResponses();
                assertAtLocation(scn.GetLSCard("cantina"), leia);
            }
        }
    }

    // ---------------------------------------------------------------- Precise Attack (1_265o)

    private static boolean preciseAttackAvailable(String id, boolean atSector) {
        var scn = space(Map.of("car", "5_88", "speeder", "1_149", "bespin", "5_76", "sector", "5_77", "cantina", "1_128"),
                Map.of("pa", id, "tie", "1_304", "tie2", "1_304", "laser", "2_158", "laser2", "2_158", "rifle", "1_312", "rifle2", "1_312"));
        PhysicalCardImpl location;
        if (atSector) {
            scn.MoveLocationToTable(scn.GetLSCard("bespin"));
            scn.MoveLocationToTable(scn.GetLSCard("sector"));
            location = scn.GetLSCard("sector");
            scn.MoveCardsToLocation(location, scn.GetLSCard("car"), scn.GetDSCard("tie"), scn.GetDSCard("tie2"));
            scn.AttachCardsTo(scn.GetDSCard("tie"), scn.GetDSCard("laser"));
            scn.AttachCardsTo(scn.GetDSCard("tie2"), scn.GetDSCard("laser2"));
        } else {
            location = scn.GetLSCard("cantina");
            scn.MoveLocationToTable(location);
            scn.MoveCardsToLocation(location, scn.GetLSFiller(1), scn.GetDSFiller(1), scn.GetDSFiller(2));
            scn.AttachCardsTo(scn.GetDSFiller(1), scn.GetDSCard("rifle"));
            scn.AttachCardsTo(scn.GetDSFiller(2), scn.GetDSCard("rifle2"));
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("pa"));
        scn.EnsureDSForcePile(6);
        scn.DSStartBattleAndSkipToWeaponsSegment(location);
        return scn.DSCardPlayAvailable(scn.GetDSCard("pa"));
    }

    @Test
    public void PreciseAttackPrintedNeedsBattleAtSite() {
        assertTrue(preciseAttackAvailable("1_265", false));
        assertTrue(preciseAttackAvailable("1_265o", false));
        assertTrue(preciseAttackAvailable("1_265", true));
        assertFalse(preciseAttackAvailable("1_265o", true));
    }

    // ---------------------------------------------------------------- Tallon Roll (1_270o)

    private static boolean tallonRollAvailable(String id, String tieId, boolean atSector) {
        var scn = space(Map.of("xwing", "1_146", "bespin", "5_76", "sector", "5_77"), Map.of("roll", id, "tie", tieId));
        var location = scn.GetDSStartingLocation();
        if (atSector) {
            scn.MoveLocationToTable(scn.GetLSCard("bespin"));
            scn.MoveLocationToTable(scn.GetLSCard("sector"));
            location = scn.GetLSCard("sector");
        }
        scn.MoveCardsToLocation(location, scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.MoveCardsToDSHand(scn.GetDSCard("roll"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn.DSCardPlayAvailable(scn.GetDSCard("roll"));
    }

    @Test
    public void TallonRollPrintedUsesAnyImperialStarfighterAtSystemOnly() {
        assertTrue(tallonRollAvailable("1_270", "1_304", false));
        assertTrue(tallonRollAvailable("1_270o", "1_304", false));
        assertFalse(tallonRollAvailable("1_270", "1_303", false)); // TIE Advanced x1
        assertTrue(tallonRollAvailable("1_270o", "1_303", false));
        assertTrue(tallonRollAvailable("1_270", "1_304", true));
        assertFalse(tallonRollAvailable("1_270o", "1_304", true));
    }

    @Test
    public void TallonRollPrintedLowestTotalLosesItsStarfighter() {
        var scn = space(Map.of("xwing", "1_146"), Map.of("roll", "1_270o", "tie", "1_303"));
        var xwing = scn.GetLSCard("xwing");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), xwing, scn.GetDSCard("tie"));
        scn.MoveCardsToDSHand(scn.GetDSCard("roll"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(6);
        scn.PrepareLSDestiny(0);
        scn.DSPlayCard(scn.GetDSCard("roll"));
        if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("tie")))
            scn.DSChooseCard(scn.GetDSCard("tie"));
        if (scn.DSHasCardChoiceAvailable(xwing))
            scn.DSChooseCard(xwing);
        scn.PassAllResponses();
        assertTrue(xwing.getZone() == Zone.LOST_PILE || xwing.getZone() == Zone.TOP_OF_LOST_PILE);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tie"));
    }

    // ---------------------------------------------------------------- The Circle Is Now Complete (1_271o)

    @Test
    public void TheCircleIsNowCompletePrintedDuelsObiWanAboardVehicleAtSameSite() {
        for (String id : new String[]{"1_271", "1_271o"}) {
            var scn = ground(Map.of("obi", "1_21", "speeder", "1_151"), Map.of("circle", id, "vader", "1_168", "saber", "1_324"));
            var obi = scn.GetLSCard("obi");
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("speeder"));
            scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
            scn.BoardAsPassenger(scn.GetLSCard("speeder"), obi);
            scn.MoveCardsToDSHand(scn.GetDSCard("circle"));
            scn.EnsureDSForcePile(3);
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(id, id.endsWith("o"), scn.DSCardPlayAvailable(scn.GetDSCard("circle")));
            if (id.endsWith("o")) {
                scn.DSPlayCard(scn.GetDSCard("circle"));
                if (scn.DSHasCardChoiceAvailable(obi))
                    scn.DSChooseCard(obi);
                if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader")))
                    scn.DSChooseCard(scn.GetDSCard("vader"));
                scn.PassAllResponses();
                assertEquals(Zone.OUT_OF_PLAY, obi.getZone());
            }
        }
    }

    // ---------------------------------------------------------------- Dantooine (1_282o)

    @Test
    public void DantooinePrintedStarshipsMoveHereAtAnyTimeDuringOpponentsTurn() {
        for (String id : new String[]{"1_282", "1_282o"}) {
            var scn = scenario(Map.of(), Map.of("destroyer", "1_301"), StartingSetup.DefaultLSSpaceSystem, StartingSetup.DSStartingLocation(id));
            var dantooine = scn.GetDSStartingLocation();
            var destroyer = scn.GetDSCard("destroyer");
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), destroyer);
            scn.SkipToPhase(Phase.CONTROL);
            assertFalse(id, scn.DSCardActionAvailable(dantooine, "Move a starship here"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.EnsureDSForcePile(3);
            scn.LSPass();
            assertEquals(id, id.endsWith("o"), scn.DSCardActionAvailable(dantooine, "Move a starship here"));
            if (id.endsWith("o")) {
                int force = scn.GetDSForcePileCount();
                scn.DSUseCardAction(dantooine, "Move a starship here");
                if (scn.DSHasCardChoiceAvailable(destroyer))
                    scn.DSChooseCard(destroyer);
                if (scn.DSHasCardChoiceAvailable(dantooine))
                    scn.DSChooseCard(dantooine);
                scn.PassAllResponses();
                assertAtLocation(dantooine, destroyer);
                assertEquals(force - 1, scn.GetDSForcePileCount());
            }
        }
    }

    // ---------------------------------------------------------------- Han Seeker, Luke Seeker (1_316o, 1_321o, 1_321d)

    @Test
    public void DarkSeekersPrintedMoveDuringYourControlPhase() {
        for (String id : new String[]{"1_316", "1_316o", "1_321", "1_321o", "1_321d"}) {
            boolean older = id.endsWith("o") || id.endsWith("d");
            var scn = ground(Map.of("cantina", "1_128"), Map.of("seeker", id));
            var seeker = scn.GetDSCard("seeker");
            scn.MoveLocationToTable(scn.GetLSCard("cantina"));
            scn.MoveCardsToOpponentLocation(scn.GetLSCard("cantina"), seeker);
            scn.EnsureDSForcePile(4);
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(id, older, scn.DSMoveAvailable(seeker));
            scn.SkipToLSTurn(Phase.MOVE);
            scn.LSPass();
            assertEquals(id, !older, scn.DSMoveAvailable(seeker));
        }
    }

    private static boolean seekerFinds(String id, String targetId, boolean aboardVehicle) {
        var scn = ground(Map.of("target", targetId, "speeder", "1_151"), Map.of("seeker", id));
        var site = scn.GetLSStartingLocation();
        var target = scn.GetLSCard("target");
        if (aboardVehicle) {
            scn.MoveCardsToLocation(site, scn.GetLSCard("speeder"));
            scn.BoardAsPassenger(scn.GetLSCard("speeder"), target);
        } else {
            scn.MoveCardsToLocation(site, target);
        }
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToOpponentLocation(site, scn.GetDSCard("seeker"));
        scn.PassControlActions();
        for (int i = 0; i < 8 && !scn.AwaitingDSDeployPhaseActions(); i++) {
            if (scn.DSHasCardChoiceAvailable(target))
                scn.DSChooseCard(target);
            else if (scn.LSHasCardChoiceAvailable(target))
                scn.LSChooseCard(target);
            else
                scn.PassAllResponses();
        }
        return target.getZone() == Zone.LOST_PILE || target.getZone() == Zone.TOP_OF_LOST_PILE;
    }

    @Test
    public void DarkSeekersPrintedFindTargetAboardEnclosedVehicle() {
        assertFalse(seekerFinds("1_316", "2_1", true)); // Arcona, alien of ability 1
        assertTrue(seekerFinds("1_316o", "2_1", true));
        assertFalse(seekerFinds("1_321", "1_27", true)); // Rebel Pilot
        assertTrue(seekerFinds("1_321o", "1_27", true));
        assertTrue(seekerFinds("1_321d", "1_27", true));
    }

    @Test
    public void DarkSeekersPrintedFindHanAndLukeWhateverTheirAbility() {
        assertTrue(seekerFinds("1_316o", "1_11", false)); // Han Solo, ability 3
        assertTrue(seekerFinds("1_321o", "1_19", false)); // Luke Skywalker, ability 4
        assertFalse(seekerFinds("1_321d", "1_19", false));
        String lukeOfAbilityThree = "5_6"; // Luke Skywalker of ability 3 is found by every text
        var library = new com.gempukku.swccgo.game.SwccgCardBlueprintLibrary();
        if (library.getSwccgoCardBlueprint(lukeOfAbilityThree).getAbility() == 3 && library.getSwccgoCardBlueprint(lukeOfAbilityThree).hasPersona(Persona.LUKE)) {
            assertTrue(seekerFinds("1_321o", lukeOfAbilityThree, false));
            assertTrue(seekerFinds("1_321d", lukeOfAbilityThree, false));
        }
    }

    // ---------------------------------------------------------------- Eject! Eject! (2_32o)

    @Test
    public void EjectEjectPrintedLetsOnlyOnePilotBeAddedForTwoPermanentPilots() {
        for (String id : new String[]{"2_32", "2_32o"}) {
            // Zuckuss And 4-LOM In Mist Hunter: two permanent pilots, may add 1 pilot
            var scn = space(Map.of("eject", id), Map.of("hunter", "221_42"));
            var hunter = scn.GetDSCard("hunter");
            var pilot = scn.GetDSFiller(1);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), hunter);
            scn.MoveCardsToLSHand(scn.GetLSCard("eject"));
            scn.EnsureLSForcePile(4);
            scn.SkipToLSTurn(Phase.DEPLOY);
            int before = scn.gameState().getAvailablePilotCapacity(scn.game().getModifiersQuerying(), hunter, pilot);
            scn.PrepareLSDestiny(3);
            scn.LSDeployCard(scn.GetLSCard("eject"));
            if (scn.LSHasCardChoiceAvailable(hunter))
                scn.LSChooseCard(hunter);
            scn.PassAllResponses();
            assertTrue(scn.IsAttachedTo(hunter, scn.GetLSCard("eject")));
            assertEquals(id, 0, scn.GetPower(hunter)); // unpiloted
            int added = scn.gameState().getAvailablePilotCapacity(scn.game().getModifiersQuerying(), hunter, pilot) - before;
            assertEquals(id, id.endsWith("o") ? 1 : 2, added);
        }
    }

    // ---------------------------------------------------------------- RA-7 (2_16o)

    @Test
    public void RA7PrintedRedeploysWeaponsOnlyToWarriors() {
        for (String id : new String[]{"2_16", "2_16o"}) {
            var scn = ground(Map.of("ra7", id, "jawa", "1_12", "gun", "2_78", "leia", "1_17"), Map.of());
            var ra7 = scn.GetLSCard("ra7");
            var gun = scn.GetLSCard("gun");
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), ra7, scn.GetLSCard("jawa"));
            scn.AttachCardsTo(ra7, gun);
            scn.SkipToLSTurn(Phase.DEPLOY);
            // Jawa Ion Gun may be used by any Jawa; a Jawa is not a warrior
            assertEquals(id, !id.endsWith("o"), scn.LSCardActionAvailable(ra7, "Transfer weapon (for free) from"));
            scn.LSPass();
            scn.DSPass();
        }
        var scn = ground(Map.of("ra7", "2_16o", "gun", "2_78"), Map.of());
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("ra7"), scn.GetLSFiller(1));
        scn.AttachCardsTo(scn.GetLSCard("ra7"), scn.GetLSCard("gun"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("ra7"), "Transfer weapon (for free) from"));
    }

    // ---------------------------------------------------------------- Rebel Squad Leader (2_18o)

    private static VirtualTableScenario squad(String id) {
        var scn = ground(Map.of("leader", id, "guard", "1_26", "guard2", "1_26", "from", "3_58", "to", "3_59"), Map.of());
        scn.MoveLocationToTable(scn.GetLSCard("from"));
        scn.MoveLocationToTable(scn.GetLSCard("to"));
        scn.MoveCardsToLocation(scn.GetLSCard("from"), scn.GetLSCard("leader"), scn.GetLSCard("guard"), scn.GetLSCard("guard2"));
        scn.EnsureLSForcePile(6);
        scn.SkipToLSTurn(Phase.MOVE);
        return scn;
    }

    @Test
    public void RebelSquadLeaderPrintedRebelGuardsDoNotMoveOnTheirOwn() {
        var bare = squad("2_18");
        assertTrue(bare.LSMoveAvailable(bare.GetLSCard("guard")));
        var printed = squad("2_18o");
        assertFalse(printed.LSMoveAvailable(printed.GetLSCard("guard")));
    }

    @Test
    public void RebelSquadLeaderPrintedRebelGuardsMoveWithHimEachForOneForce() {
        var scn = squad("2_18o");
        var leader = scn.GetLSCard("leader");
        var guard = scn.GetLSCard("guard");
        var guard2 = scn.GetLSCard("guard2");
        var to = scn.GetLSCard("to");
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(leader, to);
        scn.PassForceUseResponses();
        while (scn.DSDecisionAvailable("Optional responses"))
            scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(leader, "Move with Rebel Guards"));
        scn.LSUseCardAction(leader, "Move with Rebel Guards");
        scn.LSChooseCards(guard, guard2);
        scn.PassAllResponses();
        assertAtLocation(to, leader, guard, guard2);
        assertEquals(force - 3, scn.GetLSForcePileCount());
        // they stay unable to move on their own afterwards
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSMoveAvailable(guard));
    }

    // ---------------------------------------------------------------- Fire Extinguisher (2_25o)

    @Test
    public void FireExtinguisherPrintedCancelsLateralDamageWhichMayStillBeDeployed() {
        for (String id : new String[]{"2_25", "2_25o"}) {
            var scn = space(Map.of("extinguisher", id, "x2", "1_24", "xwing", "1_146"), Map.of("lateral", "1_222"));
            var xwing = scn.GetLSCard("xwing");
            var lateral = scn.GetDSCard("lateral");
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), xwing);
            scn.BoardAsPassenger(xwing, scn.GetLSCard("x2"));
            scn.AttachCardsTo(scn.GetLSCard("x2"), scn.GetLSCard("extinguisher"));
            scn.MoveCardsToDSHand(lateral);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(id, id.endsWith("o"), scn.DSDeployAvailable(lateral));
            if (id.endsWith("o")) {
                scn.DSDeployCard(lateral);
                if (scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()))
                    scn.DSChooseCard(scn.GetDSStartingLocation());
                if (scn.DSHasCardChoiceAvailable(xwing))
                    scn.DSChooseCard(xwing);
                scn.PassAllResponses();
                assertTrue(lateral.getZone() == Zone.LOST_PILE || lateral.getZone() == Zone.TOP_OF_LOST_PILE);
                assertEquals(3 + 1, scn.GetPower(xwing));
            }
        }
    }

    @Test
    public void FireExtinguisherPrintedCancelsTheEffectsOfAnIonCannon() {
        for (String id : new String[]{"2_25", "2_25o"}) {
            var scn = space(Map.of("extinguisher", id, "x2", "1_24", "xwing", "1_146"), Map.of("destroyer", "1_302", "ion", "1_318"));
            var xwing = scn.GetLSCard("xwing");
            var ion = scn.GetDSCard("ion");
            var system = scn.GetLSStartingLocation();
            scn.MoveCardsToLocation(system, xwing, scn.GetDSCard("destroyer"));
            scn.BoardAsPassenger(xwing, scn.GetLSCard("x2"));
            scn.AttachCardsTo(scn.GetLSCard("x2"), scn.GetLSCard("extinguisher"));
            scn.AttachCardsTo(scn.GetDSCard("destroyer"), ion);
            scn.EnsureDSForcePile(4);
            int hyperspeed = scn.GetHyperspeed(xwing);
            scn.DSStartBattleAndSkipToWeaponsSegment(system);
            assertEquals(id, id.endsWith("o"), scn.DSCardActionAvailable(ion, "Fire"));
            if (id.endsWith("o")) {
                scn.PrepareDSDestiny(7);
                scn.DSUseCardAction(ion, "Fire");
                if (scn.DSHasCardChoiceAvailable(xwing))
                    scn.DSChooseCard(xwing);
                scn.PassAllResponses();
                assertFalse(scn.IsIonized(xwing));
                assertEquals(hyperspeed, scn.GetHyperspeed(xwing));
            }
        }
    }

    @Test
    public void FireExtinguisherPrintedOnArtooCancelsBattleAtAnyTimeDuringIt() {
        for (String id : new String[]{"2_25", "2_25o"}) {
            var scn = ground(Map.of("extinguisher", id, "r2", "2_14", "luke", "1_19"), Map.of("vader", "1_168"));
            var extinguisher = scn.GetLSCard("extinguisher");
            var site = scn.GetLSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSCard("r2"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
            scn.AttachCardsTo(scn.GetLSCard("r2"), extinguisher);
            scn.EnsureLSForcePile(3);
            scn.LSStartBattleAndSkipToWeaponsSegment(site);
            assertEquals(id, id.endsWith("o"), scn.LSCardActionAvailable(extinguisher, "Cancel battle"));
            if (id.endsWith("o")) {
                scn.LSUseCardAction(extinguisher, "Cancel battle");
                scn.PassAllResponses();
                assertFalse(scn.IsActiveBattle() && !scn.IsBattleCanceled());
                assertTrue(extinguisher.getZone() == Zone.LOST_PILE || extinguisher.getZone() == Zone.TOP_OF_LOST_PILE);
            }
        }
    }

    // ---------------------------------------------------------------- Rectenna (2_27o)

    private static boolean rectennaReact(String id, boolean atSector) {
        var scn = space(Map.of("rectenna", id, "xwing", "1_146", "xwing2", "1_146", "bespin", "5_76", "sector", "5_77"), Map.of("tie", "1_304"));
        var location = scn.GetLSStartingLocation();
        if (atSector) {
            scn.MoveLocationToTable(scn.GetLSCard("bespin"));
            scn.MoveLocationToTable(scn.GetLSCard("sector"));
            location = scn.GetLSCard("sector");
        }
        scn.MoveCardsToLocation(location, scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("rectenna"));
        scn.MoveCardsToLSHand(scn.GetLSCard("xwing2"));
        scn.EnsureLSForcePile(6);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(location);
        return scn.LSDecisionAvailable("Optional responses") && scn.LSCardActionAvailable(scn.GetLSCard("rectenna"));
    }

    @Test
    public void RectennaPrintedReactsOnlyAtSystem() {
        assertTrue(rectennaReact("2_27", false));
        assertTrue(rectennaReact("2_27o", false));
        assertTrue(rectennaReact("2_27", true));
        assertFalse(rectennaReact("2_27o", true));
    }

    // ---------------------------------------------------------------- Commence Recharging (2_31o)

    @Test
    public void CommenceRechargingPrintedIsCanceledWhenSuperlaserFiresAtStarship() {
        for (String id : new String[]{"2_31", "2_31o"}) {
            var scn = space(Map.of("recharging", id, "corvette", "1_140"), Map.of("deathstar", "2_143", "laser", "2_161", "destroyer", "1_301"));
            var deathStar = scn.GetDSCard("deathstar");
            var recharging = scn.GetLSCard("recharging");
            var laser = scn.GetDSCard("laser");
            scn.MoveLocationToTable(deathStar);
            scn.AttachCardsTo(deathStar, laser);
            scn.AttachCardsTo(laser, recharging);
            scn.MoveCardsToLocation(deathStar, scn.GetLSCard("corvette"), scn.GetDSCard("destroyer"));
            scn.EnsureDSForcePile(8);
            scn.DSStartBattleAndSkipToWeaponsSegment(deathStar);
            scn.PrepareDSDestiny(0);
            scn.DSUseCardAction(laser, "Fire");
            if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("corvette")))
                scn.DSChooseCard(scn.GetLSCard("corvette"));
            scn.PassAllResponses();
            assertEquals(id, !id.endsWith("o"), scn.IsAttachedTo(laser, recharging));
        }
    }
}
