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
 * Played tests of the Light Side Premiere and A New Hope text states (docs/legacy-versions.md, "Text states"): each test
 * plays the same situation with the bare card and with the older text and checks what differs.
 */
public class PremiereNewHopePrintedLightGameplayTests {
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

    // ---------------------------------------------------------------- Han Solo (1_11o)

    private static int[] hanAboardFalcon(String id, boolean piloting) {
        var scn = space(Map.of("han", id, "falcon", "1_143", "pilot", "1_27"), Map.of());
        var falcon = scn.GetLSCard("falcon");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), falcon);
        if (piloting) {
            scn.BoardAsPilot(falcon, scn.GetLSCard("han"));
        } else {
            scn.BoardAsPilot(falcon, scn.GetLSCard("pilot"));
            scn.BoardAsPassenger(falcon, scn.GetLSCard("han"));
        }
        return new int[]{scn.GetPower(falcon), scn.GetManeuver(falcon)};
    }

    @Test
    public void HanSoloPrintedAddsManeuverToFalconAlsoAsPassenger() {
        assertArrayEquals(new int[]{3 + 2, 4 + 2}, hanAboardFalcon("1_11", true));
        assertArrayEquals(new int[]{3 + 2, 4 + 2}, hanAboardFalcon("1_11o", true));
        assertEquals(4, hanAboardFalcon("1_11", false)[1]);
        assertEquals(4 + 2, hanAboardFalcon("1_11o", false)[1]);
    }

    private static int hanPilotingSpeederBike(String id) {
        var scn = ground(Map.of("han", id, "bike", "8_83"), Map.of());
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("bike"));
        scn.BoardAsPilot(scn.GetLSCard("bike"), scn.GetLSCard("han"));
        return scn.GetPower(scn.GetLSCard("bike"));
    }

    @Test
    public void HanSoloPrintedAddsPowerOnlyToStarships() {
        assertEquals(hanPilotingSpeederBike("1_11") - 2, hanPilotingSpeederBike("1_11o"));
    }

    // ---------------------------------------------------------------- Wioslea (1_33o)

    @Test
    public void WiosleaPrintedPurchasesAnyVehicleAndHasNoLimitPerControlPhase() {
        for (String id : new String[]{"1_33", "1_33o"}) {
            boolean printed = id.endsWith("o");
            var scn = ground(Map.of("wioslea", id), Map.of("speeder", "1_310", "atst", "8_172"));
            var wioslea = scn.GetLSCard("wioslea");
            var speeder = scn.GetDSCard("speeder");
            var atst = scn.GetDSCard("atst");
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), wioslea, speeder, atst);
            scn.EnsureLSForcePile(8);
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.PrepareLSDestiny(0);
            scn.LSUseCardAction(wioslea, "'Purchase'");
            if (printed) {
                assertTrue(scn.LSHasCardChoicesAvailable(speeder, atst));
                scn.LSChooseCard(atst);
            } else {
                assertFalse(scn.LSHasCardChoiceAvailable(atst));
                if (scn.LSHasCardChoiceAvailable(speeder))
                    scn.LSChooseCard(speeder);
            }
            scn.PassAllResponses();
            scn.DSPass();
            // the draw of 0 failed; the printed card may try again in the same control phase
            assertEquals(id, printed, scn.LSCardActionAvailable(wioslea, "'Purchase'"));
            if (printed) {
                scn.PrepareLSDestiny(6);
                scn.LSUseCardAction(wioslea, "'Purchase'");
                scn.LSChooseCard(atst);
                scn.PassAllResponses();
                assertEquals(scn.LS, atst.getOwner());
            }
        }
    }

    // ---------------------------------------------------------------- Fusion Generator Supply Tanks (1_36o)

    @Test
    public void FusionGeneratorSupplyTanksPrintedDeploysAtSystemButNotAtSector() {
        for (String id : new String[]{"1_36", "1_36o"}) {
            var scn = space(Map.of("tanks", id, "bespin", "5_76", "sector", "5_77", "bay", "5_83", "xwing", "1_146", "xwing2", "1_146"), Map.of());
            var tanks = scn.GetLSCard("tanks");
            scn.MoveLocationToTable(scn.GetLSCard("bespin"));
            scn.MoveLocationToTable(scn.GetLSCard("sector"));
            scn.MoveLocationToTable(scn.GetLSCard("bay"));
            scn.MoveCardsToLocation(scn.GetLSCard("bespin"), scn.GetLSCard("xwing"));
            scn.MoveCardsToLocation(scn.GetLSCard("sector"), scn.GetLSCard("xwing2"));
            scn.MoveCardsToLSHand(tanks);
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.LSDeployCard(tanks);
            assertTrue(id, scn.LSHasCardChoiceAvailable(scn.GetLSCard("xwing")));
            assertEquals(id, !id.endsWith("o"), scn.LSHasCardChoiceAvailable(scn.GetLSCard("xwing2")));
        }
    }

    // ---------------------------------------------------------------- Hydroponics Station (1_37o)

    @Test
    public void HydroponicsStationPrintedDrawsForceActivatedOutsideTheActivatePhase() {
        for (String id : new String[]{"1_37", "1_37o"}) {
            var scn = ground(Map.of("station", id), Map.of());
            var station = scn.GetLSCard("station");
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.AttachCardsTo(scn.GetDSStartingLocation(), station);
            var activated = scn.GetTopOfLSReserveDeck();
            scn.LSExecuteAdHocEffect(station, new ActivateForceEffect(new TopLevelGameTextAction(station, scn.LS, station.getCardId()), scn.LS, 1));
            while (scn.DSDecisionAvailable("Optional responses"))
                scn.DSPass();
            assertEquals(id, id.endsWith("o"), scn.LSDecisionAvailable("Optional responses") && scn.LSCardActionAvailable(station, "Draw activated Force"));
            if (id.endsWith("o")) {
                scn.LSUseCardAction(station, "Draw activated Force");
                scn.PassAllResponses();
                assertInHand((PhysicalCardImpl) activated);
            }
        }
    }

    // ---------------------------------------------------------------- Disarmed (1_48o)

    @Test
    public void DisarmedPrintedDeploysOnCharacterAboardVehicleAtSameSite() {
        for (String id : new String[]{"1_48", "1_48o"}) {
            var scn = ground(Map.of("disarmed", id, "blaster", "1_152"), Map.of("speeder", "1_310", "tagge", "1_178", "rifle", "1_312"));
            var tagge = scn.GetDSCard("tagge");
            var site = scn.GetLSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSFiller(1), scn.GetDSCard("speeder"));
            scn.AttachCardsTo(scn.GetLSFiller(1), scn.GetLSCard("blaster"));
            scn.BoardAsPassenger(scn.GetDSCard("speeder"), tagge);
            scn.AttachCardsTo(tagge, scn.GetDSCard("rifle"));
            scn.MoveCardsToLSHand(scn.GetLSCard("disarmed"));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(id, id.endsWith("o"), scn.LSCardPlayAvailable(scn.GetLSCard("disarmed")));
            if (id.endsWith("o")) {
                scn.LSPlayCard(scn.GetLSCard("disarmed"));
                scn.LSChooseCard(tagge);
                scn.PassAllResponses();
                assertInZone(Zone.LOST_PILE, scn.GetDSCard("rifle"));
                assertTrue(scn.IsAttachedTo(tagge, scn.GetLSCard("disarmed")));
            }
        }
    }

    // ---------------------------------------------------------------- Ellorrs Madak (1_49o)

    @Test
    public void EllorrsMadakPrintedDeploysOnEitherPlayersCharacter() {
        for (String id : new String[]{"1_49", "1_49o"}) {
            var scn = ground(Map.of("madak", id), Map.of());
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSFiller(1), scn.GetDSFiller(1));
            scn.MoveCardsToLSHand(scn.GetLSCard("madak"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.LSUseCardAction(scn.GetLSCard("madak"), "non-pilot");
            if (id.endsWith("o")) {
                assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSFiller(1), scn.GetDSFiller(1)));
                scn.LSChooseCard(scn.GetDSFiller(1));
                scn.PassAllResponses();
                assertEquals(1, scn.GetIconCount(scn.GetDSFiller(1), Icon.PILOT));
            } else {
                assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSFiller(1)));
            }
        }
    }

    /** Power that Ellorrs Madak adds to what a Rebel Trooper with him pilots. */
    private static int madakPower(String id, boolean starship) {
        var scn = ground(Map.of("madak", id, "bike", "8_83", "xwing", "1_143"), Map.of());
        var trooper = scn.GetLSFiller(1);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper);
        scn.MoveCardsToLSHand(scn.GetLSCard("madak"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(scn.GetLSCard("madak"), "non-pilot");
        if (scn.LSHasCardChoiceAvailable(trooper))
            scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(trooper, scn.GetLSCard("madak")));
        var craft = scn.GetLSCard(starship ? "xwing" : "bike");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), craft);
        int before = scn.GetPower(craft);
        scn.BoardAsPilot(craft, trooper);
        return scn.GetPower(craft);
    }

    @Test
    public void EllorrsMadakPrintedAddsPowerOnlyToStarship() {
        assertEquals(madakPower("1_49", true), madakPower("1_49o", true));
        assertEquals(madakPower("1_49", false) - 2, madakPower("1_49o", false));
    }

    // ---------------------------------------------------------------- Plastoid Armor (1_59o)

    /** General Tagge fires a Blaster Rifle (destiny +1) at Leia Organa, who wears Plastoid Armor. */
    private static boolean armoredLeiaIsHit(String id, int destiny) {
        var scn = ground(Map.of("armor", id, "leia", "1_17"), Map.of("tagge", "1_178", "rifle", "1_312"));
        var leia = scn.GetLSCard("leia");
        var armor = scn.GetLSCard("armor");
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, leia, scn.GetDSCard("tagge"));
        scn.AttachCardsTo(scn.GetDSCard("tagge"), scn.GetDSCard("rifle"));
        scn.AttachCardsTo(leia, armor);
        armor.setTargetedCard(TargetId.UTINNI_EFFECT_TARGET_1, 0, leia, Filters.any);
        armor.setUtinniEffectStatus(UtinniEffectStatus.REACHED);
        assertEquals(3 + 2, scn.GetPower(leia));
        assertEquals(6 + 2, scn.GetForfeit(leia));
        assertTrue(scn.HasKeyword(leia, Keyword.SPY));
        assertEquals(id, id.endsWith("o") ? 3 : 5, scn.GetDefense(leia));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        if (scn.DSHasCardChoiceAvailable(leia))
            scn.DSChooseCard(leia);
        scn.PassAllResponses();
        return leia.isHit();
    }

    @Test
    public void PlastoidArmorPrintedIsImmuneToWeaponDestinyLessThanSix() {
        // Blaster Rifle: hit if destiny +1 > defense value
        assertFalse(armoredLeiaIsHit("1_59o", 5)); // 5 + 1 > ability 3, but weapon destiny 5 < 6
        assertTrue(armoredLeiaIsHit("1_59o", 6));
        assertFalse(armoredLeiaIsHit("1_59", 4)); // armor = 5
        assertTrue(armoredLeiaIsHit("1_59", 5));
    }

    // ---------------------------------------------------------------- Combined Attack (1_75o)

    private static boolean combinedAttackAvailable(String id, boolean atSector) {
        var scn = space(Map.of("ca", id, "xwing", "1_146", "xwing2", "1_146", "laser", "7_162", "laser2", "7_162", "bespin", "5_76", "sector", "5_77"), Map.of("tie", "1_304"));
        var location = scn.GetLSStartingLocation();
        if (atSector) {
            scn.MoveLocationToTable(scn.GetLSCard("bespin"));
            scn.MoveLocationToTable(scn.GetLSCard("sector"));
            location = scn.GetLSCard("sector");
        }
        scn.MoveCardsToLocation(location, scn.GetLSCard("xwing"), scn.GetLSCard("xwing2"), scn.GetDSCard("tie"));
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("laser"));
        scn.AttachCardsTo(scn.GetLSCard("xwing2"), scn.GetLSCard("laser2"));
        scn.MoveCardsToLSHand(scn.GetLSCard("ca"));
        scn.EnsureLSForcePile(6);
        scn.LSStartBattleAndSkipToWeaponsSegment(location);
        return scn.LSCardPlayAvailable(scn.GetLSCard("ca"));
    }

    @Test
    public void CombinedAttackPrintedNeedsBattleAtSystem() {
        assertTrue(combinedAttackAvailable("1_75", false));
        assertTrue(combinedAttackAvailable("1_75o", false));
        assertTrue(combinedAttackAvailable("1_75", true));
        assertFalse(combinedAttackAvailable("1_75o", true));
    }

    // ---------------------------------------------------------------- Escape Pod (1_79o)

    @Test
    public void EscapePodPrintedSavesCharactersOfEitherPlayerFromAnyCapitalStarship() {
        for (String id : new String[]{"1_79", "1_79o"}) {
            var scn = space(Map.of("escape", id, "cantina", "1_128", "homeone", "9_74"), Map.of("vcsd", "2_155", "pilot", "1_180"));
            var system = scn.GetDSStartingLocation();
            var pilot = scn.GetDSCard("pilot");
            scn.MoveCardsToLSHand(scn.GetLSCard("escape"));
            scn.MoveLocationToTable(scn.GetLSCard("cantina"));
            scn.MoveCardsToLocation(system, scn.GetDSCard("vcsd"), scn.GetLSCard("homeone"));
            scn.BoardAsPilot(scn.GetDSCard("vcsd"), pilot);
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(system);
            scn.SkipToDamageSegment(false);
            scn.DSPayBattleDamageFromCardInPlay(scn.GetDSCard("vcsd"));
            scn.DSChooseYes();
            for (int i = 0; i < 3 && !scn.LSCardPlayAvailable(scn.GetLSCard("escape")) && scn.DSDecisionAvailable("Optional responses"); i++)
                scn.DSPass();
            assertEquals(id, id.endsWith("o"), scn.LSCardPlayAvailable(scn.GetLSCard("escape")));
            if (id.endsWith("o")) {
                scn.LSPlayCard(scn.GetLSCard("escape"));
                scn.LSChooseCard(scn.GetLSCard("cantina"));
                scn.PassAllResponses();
                assertAtLocation(scn.GetLSCard("cantina"), pilot);
                assertInZone(Zone.LOST_PILE, scn.GetDSCard("vcsd"));
            }
        }
    }

    // ---------------------------------------------------------------- Hyper Escape (1_88o, 1_88d)

    /** Dark initiates a battle against an X-wing; returns whether Hyper Escape canceled it (the X-wing moves away). */
    private static boolean hyperEscapeCancels(String id) {
        var scn = space(Map.of("escape", id, "xwing", "1_146"), Map.of("tie", "1_304"));
        var system = scn.GetLSStartingLocation();
        var xwing = scn.GetLSCard("xwing");
        scn.MoveCardsToLocation(system, xwing, scn.GetDSCard("tie"));
        scn.MoveCardsToLSHand(scn.GetLSCard("escape"));
        scn.EnsureLSForcePile(4);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.LSPlayCard(scn.GetLSCard("escape"));
        boolean canceled = false;
        for (int i = 0; i < 20 && scn.GetCurrentPhase() == Phase.BATTLE; i++) {
            var battle = scn.gameState().getBattleState();
            canceled |= battle != null && battle.isCanceled();
            if (scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()))
                scn.LSChooseCard(scn.GetDSStartingLocation());
            else if (scn.DSAnyDecisionsAvailable() && !scn.DSDecisionAvailable("Choose Battle action"))
                scn.DSPass();
            else if (scn.LSAnyDecisionsAvailable())
                scn.LSPass();
            else
                break;
        }
        assertEquals(id, scn.GetDSStartingLocation(), xwing.getAtLocation());
        return canceled;
    }

    @Test
    public void HyperEscapePrintedAndDecipherCancelTheBattle() {
        assertFalse(hyperEscapeCancels("1_88"));
        assertTrue(hyperEscapeCancels("1_88o"));
        assertTrue(hyperEscapeCancels("1_88d"));
    }

    private static boolean hyperEscapeAvailableAtSector(String id) {
        var scn = space(Map.of("escape", id, "xwing", "1_146", "bespin", "5_76", "sector", "5_77"), Map.of("tie", "1_304"));
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveLocationToTable(scn.GetLSCard("sector"));
        scn.MoveCardsToLocation(scn.GetLSCard("sector"), scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.MoveCardsToLSHand(scn.GetLSCard("escape"));
        scn.EnsureLSForcePile(4);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("sector"));
        return scn.LSDecisionAvailable("Optional responses") && scn.LSCardPlayAvailable(scn.GetLSCard("escape"));
    }

    @Test
    public void HyperEscapePrintedDoesNotWorkAtSector() {
        assertTrue(hyperEscapeAvailableAtSector("1_88"));
        assertTrue(hyperEscapeAvailableAtSector("1_88d"));
        assertFalse(hyperEscapeAvailableAtSector("1_88o"));
    }

    // ---------------------------------------------------------------- Nabrun Leids (1_97o)

    @Test
    public void NabrunLeidsPrintedMayBePlayedDuringBattle() {
        for (String id : new String[]{"1_97", "1_97o"}) {
            var scn = ground(Map.of("nabrun", id, "luke", "1_19", "leia", "1_17"), Map.of("vader", "1_168"));
            var site = scn.GetLSStartingLocation();
            var luke = scn.GetLSCard("luke");
            scn.MoveCardsToLocation(site, luke, scn.GetLSCard("leia"), scn.GetDSCard("vader"));
            scn.MoveCardsToLSHand(scn.GetLSCard("nabrun"));
            scn.EnsureLSForcePile(6);
            scn.LSStartBattleAndSkipToWeaponsSegment(site);
            assertEquals(id, id.endsWith("o"), scn.LSCardPlayAvailable(scn.GetLSCard("nabrun")));
            if (id.endsWith("o")) {
                scn.PrepareLSDestiny(1);
                scn.LSPlayCard(scn.GetLSCard("nabrun"));
                if (scn.LSHasCardChoiceAvailable(site))
                    scn.LSChooseCard(site);
                if (scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()))
                    scn.LSChooseCard(scn.GetDSStartingLocation());
                scn.LSChooseCard(luke);
                for (int i = 0; i < 10 && !scn.LSDecisionAvailable("Do you want to use"); i++) {
                    if (scn.DSAnyDecisionsAvailable())
                        scn.DSPass();
                    else
                        scn.LSPass();
                }
                scn.LSChooseYes();
                scn.PassAllResponses();
                assertAtLocation(scn.GetDSStartingLocation(), luke);
                assertAtLocation(site, scn.GetLSCard("leia"));
                assertFalse(scn.IsParticipatingInBattle(luke));
                assertTrue(scn.IsActiveBattle());
            }
        }
    }

    // ---------------------------------------------------------------- This Is All Your Fault (1_117o)

    /** Battle damage left after Light uses a droid (forfeit 3) to cancel all attrition. */
    private static int[] faultDamage(String id) {
        var scn = ground(Map.of("fault", id, "droid", "1_24", "leia", "1_17"), Map.of("vader", "1_168", "tagge", "1_178"));
        var site = scn.GetLSStartingLocation();
        var droid = scn.GetLSCard("droid");
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("tagge"), scn.GetLSCard("leia"), scn.GetLSFiller(1), droid);
        scn.MoveCardsToLSHand(scn.GetLSCard("fault"));
        scn.EnsureLSForcePile(1);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(5);
        scn.PrepareLSDestiny(0);
        scn.SkipToDamageSegment(true);
        scn.PassDamageSegmentActions();
        int damage = scn.GetUnpaidLSBattleDamage();
        assertEquals(6, scn.GetUnpaidLSAttrition());
        scn.LSPlayCard(scn.GetLSCard("fault"), "Lose droid");
        scn.LSChooseCard(droid);
        scn.PassAllResponses();
        assertTrue(id, droid.getZone() == Zone.LOST_PILE || droid.getZone() == Zone.TOP_OF_LOST_PILE);
        assertEquals(id, 0, scn.GetUnpaidLSAttrition());
        return new int[]{damage, scn.GetUnpaidLSBattleDamage()};
    }

    @Test
    public void ThisIsAllYourFaultPrintedForfeitsTheDroidWhichAlsoSatisfiesBattleDamage() {
        int[] bare = faultDamage("1_117");
        int[] printed = faultDamage("1_117o");
        assertEquals(bare[0], bare[1]);
        assertEquals(printed[0] - 3, printed[1]);
    }

    // ---------------------------------------------------------------- Death Star: Detention Block Control Room (1_123o)

    @Test
    public void DetentionBlockControlRoomPrintedReleasesEscortedCaptives() {
        for (String id : new String[]{"1_123", "1_123o"}) {
            var scn = ground(Map.of("control", id, "bay", "1_124", "leia", "1_17", "luke", "1_19"), Map.of("vader", "1_168"));
            var leia = scn.GetLSCard("leia");
            scn.MoveLocationToTable(scn.GetLSCard("bay"));
            scn.MoveLocationToTable(scn.GetLSCard("control"));
            scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetDSCard("vader"), leia);
            scn.CaptureCardWith(scn.GetDSCard("vader"), leia);
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertTrue(leia.isCaptive());
            // Luke takes control of the site
            scn.MoveCardsToLocation(scn.GetLSCard("control"), scn.GetLSCard("luke"));
            scn.LSPass();
            for (int i = 0; i < 12 && leia.isCaptive() && scn.GetCurrentPhase() == Phase.DEPLOY; i++) {
                if (scn.LSReleaseDecisionAvailable())
                    scn.LSChooseRally();
                else if (scn.DSAnyDecisionsAvailable())
                    scn.DSPass();
                else
                    scn.LSPass();
            }
            assertEquals(id, !id.endsWith("o"), leia.isCaptive());
        }
    }

    // ---------------------------------------------------------------- Tagge Seeker, Tarkin Seeker (1_160o, 1_161o)

    @Test
    public void SeekersPrintedMoveDuringYourControlPhase() {
        for (String id : new String[]{"1_160", "1_160o", "1_161", "1_161o"}) {
            boolean printed = id.endsWith("o");
            var scn = ground(Map.of("seeker", id, "cantina", "1_128"), Map.of());
            var seeker = scn.GetLSCard("seeker");
            var cantina = scn.GetLSCard("cantina");
            scn.MoveLocationToTable(cantina);
            scn.MoveCardsToOpponentLocation(cantina, seeker);
            scn.EnsureLSForcePile(4);
            scn.SkipToPhase(Phase.MOVE); // Dark Side's move phase
            scn.DSPass();
            assertEquals(id, !printed, scn.LSMoveAvailable(seeker));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(id, printed, scn.LSMoveAvailable(seeker));
            if (printed) {
                int force = scn.GetLSForcePileCount();
                scn.LSMoveCard(seeker, scn.GetDSStartingLocation());
                scn.PassAllResponses();
                assertAtLocation(scn.GetDSStartingLocation(), seeker);
                assertEquals(force - 1, scn.GetLSForcePileCount());
            }
        }
    }

    @Test
    public void SeekersPrintedFindTargetAboardEnclosedVehicle() {
        for (String[] ids : new String[][]{{"1_160", "1_194"}, {"1_160o", "1_194"}, {"1_161", "1_189"}, {"1_161o", "1_189"}}) {
            boolean printed = ids[0].endsWith("o");
            var scn = ground(Map.of("seeker", ids[0]), Map.of("target", ids[1], "speeder", "1_310"));
            var site = scn.GetDSStartingLocation();
            var target = scn.GetDSCard("target");
            scn.MoveCardsToLocation(site, scn.GetDSCard("speeder"));
            scn.BoardAsPassenger(scn.GetDSCard("speeder"), target);
            scn.SkipToPhase(Phase.CONTROL);
            scn.MoveCardsToOpponentLocation(site, scn.GetLSCard("seeker"));
            scn.PassControlActions();
            for (int i = 0; i < 8 && target.getZone() != Zone.LOST_PILE && target.getZone() != Zone.TOP_OF_LOST_PILE && !scn.AwaitingDSDeployPhaseActions(); i++) {
                if (scn.DSHasCardChoiceAvailable(target))
                    scn.DSChooseCard(target);
                else if (scn.LSHasCardChoiceAvailable(target))
                    scn.LSChooseCard(target);
                else
                    scn.PassAllResponses();
            }
            assertEquals(ids[0], printed, target.getZone() == Zone.LOST_PILE || target.getZone() == Zone.TOP_OF_LOST_PILE);
        }
    }
}
