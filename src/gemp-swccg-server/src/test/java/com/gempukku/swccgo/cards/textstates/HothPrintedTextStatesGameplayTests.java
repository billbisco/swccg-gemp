package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Played tests of the Hoth cards whose printed text (state o) plays differently from the current card
 * (docs/legacy-versions.md, "Text states"). Each difference is played with the printed card and with the current card.
 */
public class HothPrintedTextStatesGameplayTests {
    private static VirtualTableScenario scenario(Map<String, String> light, Map<String, String> dark) {
        return new VirtualTableScenario(new HashMap<>(light), new HashMap<>(dark), 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
    }

    private static boolean lost(PhysicalCardImpl card) {
        return card.getZone() == Zone.LOST_PILE || card.getZone() == Zone.TOP_OF_LOST_PILE;
    }

    // ---------------------------------------------------------------- Snowtrooper

    /** The snowtrooper's power at the Ice Plains, at a Death Star site, or aboard a Star Destroyer at the Tatooine system. */
    private static int snowtrooperPower(String id, String place) {
        var scn = scenario(Map.of(), Map.of("trooper", id, "destroyer", "1_302", "system", "1_289", "hoth", "3_148", "site", "1_287"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveLocationToTable(scn.GetDSCard("site"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("destroyer"));
        if (place.equals("system"))
            scn.BoardAsPassenger(scn.GetDSCard("destroyer"), scn.GetDSCard("trooper"));
        else
            scn.MoveCardsToLocation(scn.GetDSCard(place), scn.GetDSCard("trooper"));
        return scn.GetPower(scn.GetDSCard("trooper"));
    }

    @Test
    public void SnowtrooperPrintedIsPowerMinusOneOnlyAtASite() {
        for (String id : new String[]{"3_91", "3_91o"}) {
            assertEquals(id, 2, snowtrooperPower(id, "hoth"));
            assertEquals(id, 1, snowtrooperPower(id, "site"));
            assertEquals(id, id.endsWith("o") ? 2 : 1, snowtrooperPower(id, "system"));
        }
    }

    // ---------------------------------------------------------------- Frozen Dinner

    private static VirtualTableScenario dinner(String id) {
        var scn = scenario(Map.of(), Map.of("dinner", id, "cave", "3_150", "trooper", "1_194"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cave"));
        scn.MoveCardsToLocation(scn.GetDSCard("cave"), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("dinner"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void FrozenDinnerPrintedDeploysOnYourOwnCharacterToo() {
        assertFalse(dinner("3_102").DSDeployAvailable(dinner("3_102").GetDSCard("dinner")));

        var scn = dinner("3_102o");
        var trooper = scn.GetDSCard("trooper");
        assertEquals(1, scn.GetPower(trooper));
        scn.DSDeployCard(scn.GetDSCard("dinner"));
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(trooper, scn.GetDSCard("dinner")));
        assertEquals(0, scn.GetPower(trooper));
    }

    // ---------------------------------------------------------------- Responsibility Of Command

    /** General Rieekan, the target, is at a Light Side site: on foot, or aboard a snowspeeder. Light Side's control phase. */
    private static VirtualTableScenario responsibility(String id, boolean aboard) {
        var scn = scenario(Map.of("rieekan", "3_10", "speeder", "3_69", "warroom", "1_139"), Map.of("responsibility", id));
        var rieekan = scn.GetLSCard("rieekan");
        var speeder = scn.GetLSCard("speeder");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("warroom"));
        scn.MoveCardsToLocation(site, rieekan, speeder);
        scn.MoveCardsToDSHand(scn.GetDSCard("responsibility"));
        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("responsibility"));
        scn.DSChooseCard(scn.GetLSCard("warroom"));
        scn.DSChooseCard(rieekan);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("warroom"), scn.GetDSCard("responsibility")));
        if (aboard)
            scn.BoardAsPassenger(speeder, rieekan);
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void ResponsibilityOfCommandPrintedStopsForceDrainsOnlyWhereTargetIsPresent() {
        for (String id : new String[]{"3_109", "3_109o"}) {
            var onFoot = responsibility(id, false);
            assertFalse(id, onFoot.LSForceDrainAvailable(onFoot.GetLSStartingLocation()));
            // Aboard a vehicle, he is at the site but not present there
            var aboard = responsibility(id, true);
            assertEquals(id, id.endsWith("o"), aboard.LSForceDrainAvailable(aboard.GetLSStartingLocation()));
        }
    }

    // ---------------------------------------------------------------- Crash Landing

    private static VirtualTableScenario crashLanding(String id) {
        var scn = scenario(Map.of(), Map.of("crash", id, "atat", "8_170", "atst", "8_171", "perimeter", "3_144"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("perimeter"));
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), scn.GetDSCard("atat"), scn.GetDSCard("atst"));
        scn.MoveCardsToDSHand(scn.GetDSCard("crash"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void CrashLandingPrintedMayCrashYourOwnVehicle() {
        var current = crashLanding("3_120");
        assertFalse(current.DSCardPlayAvailable(current.GetDSCard("crash")));

        var scn = crashLanding("3_120o");
        scn.PrepareDSDestiny(4);
        scn.DSPlayCard(scn.GetDSCard("crash"));
        scn.DSChooseCard(scn.GetDSCard("atat"));
        scn.DSChooseCard(scn.GetDSCard("atst"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("atst").isCrashed());
        assertFalse(scn.GetDSCard("atat").isCrashed());
    }

    // ---------------------------------------------------------------- I'd Just As Soon Kiss A Wookiee

    /** Light Side deploys the card to its starting site (or on table), and Dark Side returns it to hand for 3 Force. */
    private static VirtualTableScenario returned(String id, String card, boolean onTable) {
        var scn = scenario(Map.of("card", card), Map.of("wookiee", id));
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("wookiee"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(5);
        scn.DSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        if (!onTable)
            scn.LSChooseCard(scn.GetLSStartingLocation());
        // Pass until Dark Side may respond to the deployment (or the deployment is over)
        for (int i = 0; i < 10 && !mayReturn(scn) && !scn.AwaitingDSDeployPhaseActions(); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    private static boolean mayReturn(VirtualTableScenario scn) {
        return scn.DSDecisionAvailable("esponse") && scn.DSCardPlayAvailable(scn.GetDSCard("wookiee"));
    }

    private static VirtualTableScenario returnedTrooperOnNextTurn(String id) {
        var scn = returned(id, "1_28", false);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("wookiee"));
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetDSForcePileCount());
        assertInHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void IdJustAsSoonKissAWookieePrintedReturnsAnyJustDeployedCard() {
        // Traffic Control is an Effect
        assertFalse(mayReturn(returned("3_127", "1_61", true)));

        var scn = returned("3_127o", "1_61", true);
        var effect = scn.GetLSCard("card");
        assertTrue(mayReturn(scn));
        scn.DSPlayCard(scn.GetDSCard("wookiee"));
        scn.PassAllResponses();
        assertInHand(effect);
        // It was not at a location: it must be deployed for free on Light Side's next turn
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertInHand(effect);
        int force = scn.GetLSForcePileCount();
        scn.PassDeployActions();
        scn.PassAllResponses();
        assertFalse(effect.getZone() == Zone.HAND);
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void IdJustAsSoonKissAWookieePrintedMakesOpponentDeployTheCardToTheSameLocationForFree() {
        var scn = returnedTrooperOnNextTurn("3_127o");
        var trooper = scn.GetLSCard("card");
        int force = scn.GetLSForcePileCount();
        // Light Side does nothing in its deploy phase
        scn.PassDeployActions();
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), trooper);
        assertEquals(force, scn.GetLSForcePileCount());

        // On the current card, Light Side may keep it in hand
        var current = returnedTrooperOnNextTurn("3_127");
        current.PassDeployActions();
        current.PassAllResponses();
        assertInHand(current.GetLSCard("card"));
    }

    @Test
    public void IdJustAsSoonKissAWookieePrintedCardMayDeployOnlyToTheSameLocation() {
        var scn = returnedTrooperOnNextTurn("3_127o");
        var trooper = scn.GetLSCard("card");
        int force = scn.GetLSForcePileCount();
        assertTrue(scn.LSDeployAvailable(trooper));
        scn.LSDeployCard(trooper);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), trooper);
        assertEquals(force, scn.GetLSForcePileCount());
    }

    // ---------------------------------------------------------------- Oh, Switch Off

    /** Dark Side tramples its own droid (as Trample was printed), and may then cancel that. */
    private static VirtualTableScenario trampledOwnDroid(String id) {
        var scn = scenario(Map.of(), Map.of("off", id, "trample", "3_138o", "atst", "8_171", "droid", "1_193", "plains", "3_148"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetDSCard("atst"), scn.GetDSCard("droid"));
        scn.MoveCardsToDSHand(scn.GetDSCard("off"), scn.GetDSCard("trample"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(5);
        scn.DSPlayCard(scn.GetDSCard("trample"));
        scn.DSChooseCard(scn.GetDSCard("droid"));
        scn.LSPass();
        return scn;
    }

    @Test
    public void OhSwitchOffPrintedCancelsAnAttemptByEitherPlayerAndProtectsFromCapture() {
        var current = trampledOwnDroid("3_130");
        assertFalse(current.DSCardPlayAvailable(current.GetDSCard("off"), "Cancel"));

        var scn = trampledOwnDroid("3_130o");
        var droid = scn.GetDSCard("droid");
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("off"), "Cancel"));
        scn.DSPlayCard(scn.GetDSCard("off"), "Cancel");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("plains"), droid);
        assertFalse(scn.game().getModifiersQuerying().getModifiersAffectingCard(scn.gameState(), ModifierType.MAY_NOT_TARGET_TO_BE_CAPTURED, droid).isEmpty());
        assertFalse(scn.game().getModifiersQuerying().getModifiersAffectingCard(scn.gameState(), ModifierType.MAY_NOT_TARGET_TO_BE_LOST, droid).isEmpty());
    }

    // ---------------------------------------------------------------- Self-Destruct Mechanism

    /** Dark Side loses a battle with attrition of 5, and sacrifices its droid (forfeit 3). Returns the battle damage satisfied. */
    private static int damageSatisfiedByDroid(String id) {
        var scn = scenario(Map.of("luke", "1_19", "obi", "1_21"), Map.of("mechanism", id, "droid", "1_193", "tagge", "1_178"));
        var site = scn.GetLSStartingLocation();
        var droid = scn.GetDSCard("droid");
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("obi"), scn.GetLSCard("luke"), scn.GetDSCard("tagge"), scn.GetDSFiller(1), droid);
        scn.MoveCardsToDSHand(scn.GetDSCard("mechanism"));
        scn.EnsureDSForcePile(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(5);
        scn.PrepareDSDestiny(0);
        scn.SkipToDamageSegment(true);
        assertEquals(5, scn.GetUnpaidDSAttrition());
        scn.PassDamageSegmentActions();
        int damage = scn.GetUnpaidDSBattleDamage();
        assertTrue(damage > 3);
        scn.DSPlayCard(scn.GetDSCard("mechanism"), "droid to cancel all attrition");
        scn.DSChooseCard(droid);
        scn.PassAllResponses();
        assertTrue(lost(droid));
        assertEquals(0, scn.GetUnpaidDSAttrition());
        return damage - scn.GetUnpaidDSBattleDamage();
    }

    @Test
    public void SelfDestructMechanismPrintedForfeitsTheDroid() {
        assertEquals(0, damageSatisfiedByDroid("3_134"));
        assertEquals(3, damageSatisfiedByDroid("3_134o"));
    }

    // ---------------------------------------------------------------- Trample

    private static VirtualTableScenario trample(String id) {
        var scn = scenario(Map.of("rebel", "1_28", "speeder", "1_149", "speeder2", "3_69", "pilot", "1_27"),
                Map.of("trample", id, "atst", "8_171", "trooper", "1_194", "walker", "3_157", "plains", "3_148"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetDSCard("atst"), scn.GetDSCard("trooper"), scn.GetDSCard("walker"),
                scn.GetLSCard("rebel"), scn.GetLSCard("speeder"), scn.GetLSCard("speeder2"));
        scn.BoardAsPilot(scn.GetLSCard("speeder2"), scn.GetLSCard("pilot"));
        scn.MoveCardsToDSHand(scn.GetDSCard("trample"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(3);
        scn.DSPlayCard(scn.GetDSCard("trample"));
        return scn;
    }

    @Test
    public void TramplePrintedTargetsEitherPlayersCardsAtTheSite() {
        for (String id : new String[]{"3_138", "3_138o"}) {
            boolean printed = id.endsWith("o");
            var scn = trample(id);
            assertTrue(id, scn.DSHasCardChoicesAvailable(scn.GetLSCard("rebel"), scn.GetLSCard("speeder")));
            // Your own character, and a character aboard a vehicle (at the site, but not present)
            assertEquals(id, printed, scn.DSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
            assertEquals(id, printed, scn.DSHasCardChoiceAvailable(scn.GetLSCard("pilot")));
            // A piloted vehicle, and an unpiloted vehicle with armor instead of maneuver
            assertFalse(id, scn.DSHasCardChoiceAvailable(scn.GetLSCard("speeder2")));
            assertFalse(id, scn.DSHasCardChoiceAvailable(scn.GetDSCard("walker")));
        }

        var scn = trample("3_138o");
        scn.DSChooseCard(scn.GetLSCard("pilot"));
        scn.PassAllResponses();
        assertTrue(lost(scn.GetLSCard("pilot")));
        assertAtLocation(scn.GetDSCard("plains"), scn.GetLSCard("speeder2"));
    }

    @Test
    public void TramplePrintedNeedsAnExteriorSite() {
        for (String id : new String[]{"3_138", "3_138o"}) {
            var scn = scenario(Map.of("rebel", "1_28"), Map.of("trample", id, "atst", "8_171", "bay", "1_287"));
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("bay"));
            scn.MoveCardsToLocation(scn.GetDSCard("bay"), scn.GetDSCard("atst"), scn.GetLSCard("rebel"));
            scn.MoveCardsToDSHand(scn.GetDSCard("trample"));
            scn.SkipToPhase(Phase.CONTROL);
            // The Death Star: War Room is an interior site
            assertEquals(id, !id.endsWith("o"), scn.DSCardPlayAvailable(scn.GetDSCard("trample")));
        }
    }

    // ---------------------------------------------------------------- Walker Barrage

    private static VirtualTableScenario barrage(String id) {
        var scn = scenario(Map.of("leia", "1_17"), Map.of("barrage", id, "atat", "8_170", "eweb", "3_159", "perimeter", "3_144"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("perimeter"));
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), scn.GetDSCard("atat"), scn.GetDSCard("eweb"), scn.GetLSCard("leia"));
        scn.MoveCardsToDSHand(scn.GetDSCard("barrage"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void WalkerBarragePrintedMayTargetYourOwnArtilleryWeapon() {
        var current = barrage("3_140");
        assertFalse(current.DSCardPlayAvailable(current.GetDSCard("barrage")));

        var scn = barrage("3_140o");
        scn.PrepareDSDestiny(6);
        scn.DSPlayCard(scn.GetDSCard("barrage"));
        scn.DSChooseCard(scn.GetDSCard("atat"));
        scn.DSChooseCard(scn.GetDSCard("eweb"));
        scn.PassAllResponses();
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetDSCard("eweb"))) {
            scn.DSChooseCard(scn.GetDSCard("eweb"));
            scn.PassAllResponses();
        }
        assertTrue(lost(scn.GetDSCard("eweb")));
        assertTrue(lost(scn.GetLSCard("leia")));
    }

    // ---------------------------------------------------------------- Wall Of Fire

    /** An AT-AT, a Rebel Trooper and a stormtrooper at the 3rd marker; a Rebel Trooper at the 5th marker. */
    private static VirtualTableScenario wall(String id) {
        var scn = scenario(Map.of("rebel", "1_28", "rebel2", "1_28"),
                Map.of("wall", id, "atat", "8_170", "trooper", "1_194", "perimeter", "3_144", "plains", "3_148"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("perimeter"));
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        assertTrue(scn.IsAdjacentTo(scn.GetDSCard("perimeter"), scn.GetDSCard("plains")));
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), scn.GetDSCard("atat"), scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetLSCard("rebel2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("wall"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(3);
        scn.DSPlayCard(scn.GetDSCard("wall"));
        scn.DSChooseCard(scn.GetDSCard("atat"));
        return scn;
    }

    @Test
    public void WallOfFirePrintedTargetsEitherPlayersTroopersTogetherAtOneSite() {
        var current = wall("3_141");
        assertTrue(current.DSHasCardChoicesAvailable(current.GetLSCard("rebel"), current.GetLSCard("rebel2")));
        assertFalse(current.DSHasCardChoiceAvailable(current.GetDSCard("trooper")));

        var scn = wall("3_141o");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("perimeter"), scn.GetDSCard("plains")));
        scn.DSChooseCard(scn.GetDSCard("perimeter"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("rebel"), scn.GetDSCard("trooper")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("rebel2")));
        scn.DSChooseCards(scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        // Dark Side chooses which of the two is lost first
        scn.DSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();
        assertTrue(lost(scn.GetLSCard("rebel")));
        assertTrue(lost(scn.GetDSCard("trooper")));
        assertAtLocation(scn.GetDSCard("plains"), scn.GetLSCard("rebel2"));
    }

    // ---------------------------------------------------------------- Infantry Mine

    /** A Probe Droid (no ability, armor 3) moves to the site of the mine; destiny 0. */
    private static boolean mineMakesProbeDroidLost(String id) {
        var scn = scenario(Map.of(), Map.of("mine", id, "probe", "3_90", "perimeter", "3_144", "plains", "3_148"));
        var probe = scn.GetDSCard("probe");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("perimeter"));
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), probe);
        scn.AttachCardsTo(scn.GetDSCard("perimeter"), scn.GetDSCard("mine"));
        assertEquals(3, scn.GetDefense(probe));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        scn.PrepareDSDestiny(0);
        scn.DSMoveCard(probe, scn.GetDSCard("perimeter"));
        scn.PassAllResponses();
        assertTrue(lost(scn.GetDSCard("mine")));
        return lost(probe);
    }

    @Test
    public void InfantryMinePrintedComparesDestinyToAbility() {
        assertFalse(mineMakesProbeDroidLost("3_160"));
        assertTrue(mineMakesProbeDroidLost("3_160o"));
    }
}
