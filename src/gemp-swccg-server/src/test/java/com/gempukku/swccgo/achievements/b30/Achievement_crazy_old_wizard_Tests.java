package com.gempukku.swccgo.achievements.b30;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Crazy Old Wizard (crazy-old-wizard), Ships and places, 3 points, Light Side.
 * Catalog wording: "Your Old Ben or Ben Kenobi revives a character you just forfeited."
 * <p>
 * Old Ben (1_100): "Use 1 Force if any of your characters (except Obi-Wan) was just forfeited from a Tatooine site.
 * Mysterious 'crazy wizard' steps in and revives (returns from Lost Pile) that character back to same site." Old Ben &amp;
 * Noble Sacrifice (15_115) has the same first half. Darth Vader (1_168, power 6) battles a Rebel Trooper (1_28, power
 * 1, forfeit 2) at Dark's Tatooine: Marketplace; nobody draws battle destiny; Light forfeits the trooper.
 * <p>
 * Ben Kenobi (7_4; printed 7_4o and Decipher errata 7_4d): "Once per turn, if a battle just ended here, may 'revive'
 * (place here from Lost Pile) your character forfeited from same site this turn." He revives at his own site, which need
 * not be a Tatooine site, so the tests put him at Light's Cloud City: Chasm Walkway as well as at the Marketplace. Light
 * forfeits Beru Lars (1_2) there.
 */
public class Achievement_crazy_old_wizard_Tests {
    private static final String ID = "crazy-old-wizard";

    private static VirtualTableScenario table() {
        var scn = B30Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");
                    put("oldBen", "1_100");
                    put("oldBenCombo", "15_115");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }});
        scn.StartGame();
        return scn;
    }

    /** Dark battles at the Marketplace; Light owes 5 and forfeits its Rebel Trooper. Dark passes the response. */
    private static void trooperForfeited(VirtualTableScenario scn, PhysicalCardImpl interrupt) {
        var marketplace = scn.GetDSStartingLocation();
        var rebel = scn.GetLSCard("rebel");
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("vader"), rebel);
        scn.MoveCardsToLSHand(interrupt);
        scn.DSActivateForceCheat(1);
        scn.EnsureLSForcePile(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.SkipToDamageSegment(false);
        // 6 against 1: Light owes 5.
        assertEquals(5, scn.GetUnpaidLSBattleDamage());
        scn.LSChooseCard(rebel);
        scn.DSPass();
        assertTrue(scn.LSCardPlayAvailable(interrupt));
    }

    /** Light plays the interrupt: the trooper returns to the Marketplace. Light pays the other 3 from its Reserve Deck. */
    private static void revive(VirtualTableScenario scn, PhysicalCardImpl interrupt) {
        var rebel = scn.GetLSCard("rebel");
        scn.LSPlayCard(interrupt);
        scn.PassAllResponsesUntil("Choose card from Lost Pile");
        scn.LSChooseCard(rebel);
        scn.PassAllResponses();
        assertTrue(scn.CardsAtLocation(scn.GetDSStartingLocation(), rebel));
        assertEquals(3, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void CrazyOldWizardCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Crazy Old Wizard", row.name());
        assertEquals("Your Old Ben or Ben Kenobi revives a character you just forfeited.", row.description());
        assertEquals(3, row.points());
        assertEquals("Locations", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void OldBenRevivingTheForfeitedTrooperEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var oldBen = scn.GetLSCard("oldBen");

        trooperForfeited(scn, oldBen);
        revive(scn, oldBen);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Rebel Trooper", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void OldBenAndNobleSacrificeRevivingEarnsIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var combo = scn.GetLSCard("oldBenCombo");

        trooperForfeited(scn, combo);
        revive(scn, combo);

        awards.AssertEarned(scn.LS, ID);
    }

    @Test
    public void LettingTheForfeitStandDoesNotEarnIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var rebel = scn.GetLSCard("rebel");

        trooperForfeited(scn, scn.GetLSCard("oldBen"));
        // Light doesn't play Old Ben: the trooper stays in the Lost Pile.
        scn.LSPass();
        scn.PassAllResponses();
        assertFalse(rebel.getZone().isInPlay());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        awards.AssertNobodyEarned(ID);
    }

    private static VirtualTableScenario benTable(String ben) {
        var scn = B30Table.open(
                new HashMap<>() {{
                    put("beru", "1_2");
                    put("ben", ben);
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                }});
        scn.StartGame();
        return scn;
    }

    /**
     * Dark battles at {@code site}, where Light has Ben Kenobi and Beru Lars. Light forfeits Beru, pays the
     * rest of the damage, and the battle ends.
     */
    private static void benLosesBeruAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        var beru = scn.GetLSCard("beru");
        scn.MoveCardsToLocation(site, scn.GetLSCard("ben"), beru, scn.GetDSCard("vader"), scn.GetDSCard("tarkin"));
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(beru);
        scn.PassAllResponses();
        assertFalse(beru.getZone().isInPlay());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassDamageSegmentActions();
    }

    /** Light uses Ben Kenobi's revive on Beru Lars; it returns to {@code site}. */
    private static void benRevives(VirtualTableScenario scn, PhysicalCardImpl site) {
        var beru = scn.GetLSCard("beru");
        scn.LSUseCardAction(scn.GetLSCard("ben"), "Revive");
        scn.LSChooseCard(beru);
        scn.PassAllResponses();
        assertTrue(scn.CardsAtLocation(site, beru));
    }

    @Test
    public void BenKenobiRevivingBeruAtANonTatooineSiteEarnsItForLightOnly() {
        var scn = benTable("7_4");
        var awards = AchievementRecorder.attach(scn);
        var chasmWalkway = scn.GetLSStartingLocation();

        benLosesBeruAt(scn, chasmWalkway);
        benRevives(scn, chasmWalkway);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Beru Lars", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void BenKenobiRevivingBeruAtATatooineSiteEarnsIt() {
        var scn = benTable("7_4");
        var awards = AchievementRecorder.attach(scn);
        var marketplace = scn.GetDSStartingLocation();

        benLosesBeruAt(scn, marketplace);
        benRevives(scn, marketplace);

        awards.AssertEarned(scn.LS, ID);
    }

    @Test
    public void PrintedBenKenobiRevivingAtANonTatooineSiteEarnsIt() {
        var scn = benTable("7_4o");
        var awards = AchievementRecorder.attach(scn);
        var chasmWalkway = scn.GetLSStartingLocation();

        benLosesBeruAt(scn, chasmWalkway);
        benRevives(scn, chasmWalkway);

        awards.AssertEarned(scn.LS, ID);
    }

    @Test
    public void DecipherErrataBenKenobiRevivingAtANonTatooineSiteEarnsIt() {
        var scn = benTable("7_4d");
        var awards = AchievementRecorder.attach(scn);
        var chasmWalkway = scn.GetLSStartingLocation();

        benLosesBeruAt(scn, chasmWalkway);
        benRevives(scn, chasmWalkway);

        awards.AssertEarned(scn.LS, ID);
    }

    @Test
    public void BenKenobiDecliningToReviveDoesNotEarnIt() {
        var scn = benTable("7_4");
        var awards = AchievementRecorder.attach(scn);
        var beru = scn.GetLSCard("beru");

        benLosesBeruAt(scn, scn.GetLSStartingLocation());
        // Light doesn't use Ben Kenobi's revive: Beru stays in the Lost Pile.
        scn.PassAllResponses();
        assertFalse(beru.getZone().isInPlay());

        awards.AssertNobodyEarned(ID);
    }

    /**
     * Negative: Field Dressing (1271_38) also returns a just-forfeited character from the Lost Pile to the same site, but
     * it is neither Old Ben nor Ben Kenobi, so it earns nothing.
     */
    @Test
    public void FieldDressingReturningTheForfeitedTrooperDoesNotEarnIt() {
        var scn = B30Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");
                    put("dressing", "1271_38");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }});
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var rebel = scn.GetLSCard("rebel");
        var dressing = scn.GetLSCard("dressing");

        trooperForfeited(scn, dressing);
        assertTrue(scn.LSCardActionAvailable(dressing, "Return just-forfeited character with Field Dressing"));
        scn.LSUseCardAction(dressing, "Return just-forfeited character with Field Dressing");
        scn.PassAllResponses();
        if (scn.LSHasCardChoiceAvailable(rebel)) {
            scn.LSChooseCard(rebel);
            scn.PassAllResponses();
        }
        assertTrue(scn.CardsAtLocation(scn.GetDSStartingLocation(), rebel));
        scn.PassAllResponses();
        if (scn.AwaitingLSBattleDamagePayment())
            scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        awards.AssertNobodyEarned(ID);
    }
}
