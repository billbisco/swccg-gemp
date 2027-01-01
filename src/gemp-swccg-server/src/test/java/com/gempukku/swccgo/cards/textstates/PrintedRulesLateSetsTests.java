package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Played tests of older Decipher texts of Special Edition, Coruscant and the Official Tournament Sealed Deck (text: PrintedRulesTextStatesTests); each clause is compared with the current card.
 */
public class PrintedRulesLateSetsTests {

    private static VirtualTableScenario scenario(Map<String, String> ls, Map<String, String> ds) {
        return new VirtualTableScenario(new HashMap<>(ls), new HashMap<>(ds), 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation, // Chasm Walkway, Tatooine: Marketplace
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
    }

    // ---- Ben Kenobi (Decipher errata): revives after a battle anywhere ----

    private static VirtualTableScenario battleElsewhereAfterForfeitAtBensSite(String benId) {
        var scn = scenario(Map.of("ben", benId, "rebel", "1_28"), Map.of("trooper", "1_194"));
        var battleSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("ben"));
        scn.MoveCardsToLocation(battleSite, scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(battleSite);
        scn.SkipToDamageSegment(false);
        for (int i = 0; i < 20 && scn.IsActiveBattle(); i++) {
            if (scn.LSAnyDecisionsAvailable()) scn.LSPass();
            else if (scn.DSAnyDecisionsAvailable()) scn.DSPass();
        }
        for (int i = 0; i < 5 && !scn.LSAnyDecisionsAvailable() && scn.DSAnyDecisionsAvailable(); i++)
            scn.DSPass();
        return scn;
    }

    @Test
    public void BenKenobiDecipherErrataMayReviveAfterABattleElsewhere() {
        var scn = battleElsewhereAfterForfeitAtBensSite("7_4d");
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("ben"), "Revive"));
        scn = battleElsewhereAfterForfeitAtBensSite("7_4");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("ben"), "Revive"));
    }

    // ---- Intruder Missile: any YT-class freighter ----

    private static VirtualTableScenario missile(String id) {
        var scn = scenario(Map.of("missile", id, "outrider", "10_17", "transport", "8_80", "corvette", "1_140", "han", "1_11"),
                Map.of("kessel", "1_288", "destroyer", "1_301"));
        var kessel = scn.GetDSCard("kessel");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, scn.GetLSCard("outrider"), scn.GetLSCard("transport"), scn.GetLSCard("corvette"), scn.GetDSCard("destroyer"));
        scn.MoveCardsToLSHand(scn.GetLSCard("missile"));
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("missile"));
        return scn;
    }

    @Test
    public void IntruderMissilePrintedDeploysOnAnyYTClassFreighterAndFiresFromIt() {
        var scn = missile("7_159o");
        var outrider = scn.GetLSCard("outrider");
        assertTrue(scn.LSHasCardChoicesAvailable(outrider, scn.GetLSCard("transport")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("corvette")));
        scn.LSChooseCard(outrider);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(outrider, scn.GetLSCard("missile")));
        scn.BoardAsPilot(outrider, scn.GetLSCard("han"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("kessel"));
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("missile"), "Fire"));

        scn = missile("7_159");
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("outrider")));
    }

    // ---- We're Leaving / Mind Tricks Don't Work On Me: only when you just forfeited your last card in the battle ----

    /** The opponent's Vader (or Luke) battles two of your troopers; you have the Effect on table and battle damage to satisfy. */
    private static VirtualTableScenario leavingBattle(String id, boolean light) {
        var scn = scenario(light ? Map.of("effect", id, "a", "1_28", "b", "1_28") : Map.of("luke", "1_19", "obiwan", "1_20", "han", "1_11"),
                light ? Map.of("vader", "1_168", "tarkin", "1_179") : Map.of("effect", id, "a", "1_194", "b", "1_194"));
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        if (light) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("effect"));
            scn.MoveCardsToLocation(site, scn.GetLSCard("a"), scn.GetLSCard("b"), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"));
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSInitiateBattle(site);
        } else {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("effect"));
            scn.MoveCardsToLocation(site, scn.GetDSCard("a"), scn.GetDSCard("b"), scn.GetLSCard("luke"), scn.GetLSCard("obiwan"), scn.GetLSCard("han"));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(site);
        }
        scn.SkipToDamageSegment(false);
        return scn;
    }

    private static PhysicalCardImpl mine(VirtualTableScenario scn, boolean light, String name) {
        return light ? scn.GetLSCard(name) : scn.GetDSCard(name);
    }

    /** Passes responses until the Effect may be used or battle damage is to be paid again; returns whether it may be used. */
    private static boolean effectOffered(VirtualTableScenario scn, boolean light) {
        for (int i = 0; i < 20; i++) {
            if (light ? scn.AwaitingLSBattleDamagePayment() : scn.AwaitingDSBattleDamagePayment())
                return false;
            boolean deciding = light ? scn.LSAnyDecisionsAvailable() : scn.DSAnyDecisionsAvailable();
            if (deciding && (light ? scn.LSCardActionAvailable(scn.GetLSCard("effect")) : scn.DSCardActionAvailable(scn.GetDSCard("effect"))))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    private static void forfeit(VirtualTableScenario scn, boolean light, String name) {
        if (light)
            scn.LSChooseCard(scn.GetLSCard(name));
        else
            scn.DSChooseCard(scn.GetDSCard(name));
    }

    private static void assertCancelsDamageAfterTheLastForfeit(String id, boolean light) {
        var scn = leavingBattle(id, light);
        assertFalse(effectOffered(scn, light));
        forfeit(scn, light, "a");
        assertFalse("one participant is left", effectOffered(scn, light));
        forfeit(scn, light, "b");
        assertTrue("just forfeited the last participant", effectOffered(scn, light));
        int life = light ? scn.GetLSLifeForceRemaining() : scn.GetDSLifeForceRemaining();
        if (light)
            scn.LSUseCardAction(scn.GetLSCard("effect"));
        else
            scn.DSUseCardAction(scn.GetDSCard("effect"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, mine(scn, light, "effect"));
        assertFalse(scn.IsActiveBattle() && (light ? scn.AwaitingLSBattleDamagePayment() : scn.AwaitingDSBattleDamagePayment()));
        assertEquals(life, light ? scn.GetLSLifeForceRemaining() : scn.GetDSLifeForceRemaining());
    }

    /** Both participants leave without being forfeited before damage is satisfied. */
    private static boolean offeredWhenNothingWasForfeited(String id, boolean light) {
        var scn = leavingBattle(id, light);
        assertFalse(effectOffered(scn, light));
        // One is forfeited, the other is then lost another way; the next damage step is the first one without cards
        forfeit(scn, light, "a");
        assertFalse(effectOffered(scn, light));
        if (light)
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("b"));
        else
            scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("b"));
        if (light)
            scn.LSPayBattleDamageFromReserveDeck();
        else
            scn.DSPayBattleDamageFromReserveDeck();
        return effectOffered(scn, light);
    }

    @Test
    public void WereLeavingPrintedCancelsDamageWhenYourLastParticipantWasJustForfeited() {
        assertCancelsDamageAfterTheLastForfeit("12_50o", true);
    }

    @Test
    public void WereLeavingPrintedIsNotUsedWhenTheLastParticipantWasNotForfeited() {
        assertFalse(offeredWhenNothingWasForfeited("12_50o", true));
        assertTrue(offeredWhenNothingWasForfeited("12_50", true));
    }

    @Test
    public void MindTricksDontWorkOnMePrintedCancelsDamageWhenYourLastParticipantWasJustForfeited() {
        assertCancelsDamageAfterTheLastForfeit("12_136o", false);
    }

    @Test
    public void MindTricksDontWorkOnMePrintedIsNotUsedWhenTheLastParticipantWasNotForfeited() {
        assertFalse(offeredWhenNothingWasForfeited("12_136o", false));
        assertTrue(offeredWhenNothingWasForfeited("12_136", false));
    }

    // ---- Rebel Trooper Recruit / Stormtrooper Cadet: adds 1 to power of one warrior all the time ----

    private static void assertAddsOneAllTheTime(String printedId, String currentId, boolean light) {
        String trooper = light ? "1_28" : "1_194";
        for (String id : new String[]{printedId, currentId}) {
            Map<String, String> cards = Map.of("recruit", id, "a", trooper, "b", trooper);
            var scn = light ? scenario(cards, Map.of("x", "1_194")) : scenario(Map.of("x", "1_28"), cards);
            var site = scn.GetDSStartingLocation();
            var a = mine(scn, light, "a");
            var b = mine(scn, light, "b");
            var recruit = mine(scn, light, "recruit");
            scn.StartGame();
            scn.MoveCardsToLocation(site, recruit, a);
            boolean printed = id.equals(printedId);
            assertEquals(id, printed ? 2 : 1, scn.GetPower(a));
            assertEquals(id, 1, scn.GetPower(recruit));
            scn.MoveCardsToLocation(site, b);
            assertEquals(id + ": one warrior only", printed ? 3 : 2, scn.GetPower(a) + scn.GetPower(b));
            if (!printed)
                continue;

            // The choice moves to the other warrior, and lasts past the end of the turn
            var other = scn.GetPower(a) == 2 ? b : a;
            if (light)
                scn.SkipToLSTurn(Phase.CONTROL);
            else
                scn.SkipToDSTurn(Phase.CONTROL);
            if (light) {
                scn.LSUseCardAction(recruit, "another warrior");
                if (scn.LSHasCardChoiceAvailable(other)) scn.LSChooseCard(other);
            } else {
                scn.DSUseCardAction(recruit, "another warrior");
                if (scn.DSHasCardChoiceAvailable(other)) scn.DSChooseCard(other);
            }
            scn.PassAllResponses();
            assertEquals(2, scn.GetPower(other));
            assertEquals(3, scn.GetPower(a) + scn.GetPower(b));
            scn.SkipToNextTurn();
            assertEquals("all the time", 2, scn.GetPower(other));

            // The chosen warrior leaves: the one still there gets it
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), other);
            assertEquals(1, scn.GetPower(other));
            assertEquals(2, scn.GetPower(other == a ? b : a));
        }
    }

    @Test
    public void RebelTrooperRecruitPrintedAddsOneToPowerOfOneWarriorPresentAllTheTime() {
        assertAddsOneAllTheTime("106_6o", "106_6", true);
    }

    @Test
    public void StormtrooperCadetPrintedAddsOneToPowerOfOneWarriorPresentAllTheTime() {
        assertAddsOneAllTheTime("106_16o", "106_16", false);
    }
}
