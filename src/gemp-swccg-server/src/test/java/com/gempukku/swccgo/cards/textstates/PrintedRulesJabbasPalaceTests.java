package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Played tests of the Jabba's Palace printed texts (text: PrintedRulesTextStatesTests); each clause is compared with the current card.
 */
public class PrintedRulesJabbasPalaceTests {

    private static VirtualTableScenario scenario(Map<String, String> ls, Map<String, String> ds) {
        return new VirtualTableScenario(new HashMap<>(ls), new HashMap<>(ds), 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation, // Chasm Walkway, Tatooine: Marketplace
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
    }

    // ---- 8D8: no "once during each of your turns" ----

    private static boolean mayDrawDestinyAgain(String id) {
        var scn = scenario(Map.of("droid", id, "leia", "1_17"), Map.of("dungeon", "6_164"));
        var droid = scn.GetLSCard("droid");
        var leia = scn.GetLSCard("leia");
        var dungeon = scn.GetDSCard("dungeon");
        scn.StartGame();
        scn.MoveLocationToTable(dungeon);
        scn.gameState().imprisonCharacter(scn.game(), leia, dungeon);
        scn.MoveCardsToLocation(dungeon, droid);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(droid, "Release a random captive");
        scn.PassAllResponses();
        assertTrue(leia.isCaptive());
        scn.DSPass();
        return scn.LSCardActionAvailable(droid, "Release");
    }

    @Test
    public void EightDEightPrintedMayDrawDestinyMoreThanOnceDuringYourTurn() {
        assertTrue(mayDrawDestinyAgain("6_1o"));
        assertFalse(mayDrawDestinyAgain("6_1"));
    }

    // ---- Devaronian, Tamtel Skreej, Thul Fain: add power to starships only ----

    private static int pilotedPower(String pilotId, boolean light, boolean vehicle) {
        Map<String, String> mine = Map.of("pilot", pilotId, "craft", vehicle ? (light ? "3_69" : "3_157") : (light ? "1_146" : "1_304"));
        var scn = light ? scenario(mine, Map.of("kessel", "1_288"))
                : scenario(Map.of("rebel", "1_28"), Map.of("pilot", pilotId, "craft", mine.get("craft"), "kessel", "1_288"));
        var pilot = light ? scn.GetLSCard("pilot") : scn.GetDSCard("pilot");
        var craft = light ? scn.GetLSCard("craft") : scn.GetDSCard("craft");
        scn.StartGame();
        if (vehicle) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), craft);
        } else {
            scn.MoveLocationToTable(scn.GetDSCard("kessel"));
            scn.MoveCardsToLocation(scn.GetDSCard("kessel"), craft);
        }
        scn.BoardAsPilot(craft, pilot);
        return scn.GetPower(craft);
    }

    private static void assertAddsTwoToStarshipsOnly(String bareId, boolean light) {
        assertEquals(pilotedPower(bareId, light, false), pilotedPower(bareId + "o", light, false));
        assertEquals(pilotedPower(bareId, light, true) - 2, pilotedPower(bareId + "o", light, true));
    }

    @Test
    public void DevaronianPrintedAddsPowerOnlyToStarships() {
        assertAddsTwoToStarshipsOnly("6_10", true);
    }

    @Test
    public void TamtelSkreejPrintedAddsPowerOnlyToStarships() {
        assertAddsTwoToStarshipsOnly("6_42", true);
    }

    @Test
    public void ThulFainPrintedAddsPowerOnlyToStarships() {
        assertAddsTwoToStarshipsOnly("6_125", false);
    }

    // ---- Elom: only the armor deployed because of him changes ----

    @Test
    public void ElomPrintedDeploysPlastoidArmorOnARebelAtHisMobileSiteAndOnlyThatArmorChanges() {
        var scn = scenario(Map.of("elom", "6_12o", "rebel1", "1_28", "rebel2", "1_28", "armor1", "1_59", "armor2", "1_59", "armor3", "1_59"), Map.of("trooper", "1_194"));
        var elom = scn.GetLSCard("elom");
        var rebel1 = scn.GetLSCard("rebel1");
        var rebel2 = scn.GetLSCard("rebel2");
        var site = scn.GetLSStartingLocation(); // mobile
        scn.StartGame();
        scn.MoveCardsToLocation(site, elom, rebel1, rebel2);
        scn.MoveCardsToLSHand(scn.GetLSCard("armor1"), scn.GetLSCard("armor2"), scn.GetLSCard("armor3"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("armor1")));

        PhysicalCardImpl[] rebels = {rebel1, rebel2};
        for (int i = 0; i < 2; i++) {
            var armor = scn.GetLSCard("armor" + (i + 1));
            assertTrue(scn.LSCardActionAvailable(elom, "Plastoid Armor"));
            scn.LSUseCardAction(elom, "Plastoid Armor");
            if (scn.LSHasCardChoiceAvailable(armor))
                scn.LSChooseCard(armor);
            scn.LSChooseCard(rebels[i]);
            scn.PassAllResponses();
            assertTrue(scn.IsAttachedTo(rebels[i], armor));
            assertEquals("disguised: power +2", 1 + 2, scn.GetPower(rebels[i]));
            if (!scn.LSAnyDecisionsAvailable())
                scn.DSPass();
        }
        var modifiers = scn.game().getModifiersQuerying();
        assertTrue(modifiers.isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("armor1"), Title.Alter));
        assertFalse("the armor in hand is unchanged", modifiers.hasGameTextModification(scn.gameState(), scn.GetLSCard("armor3"), ModifyGameTextType.PLASTOID_ARMOR__CHANGE_DEPLOYMENT));

        // The armor stays as it is after Elom leaves
        scn.MoveCardsToTopOfLSLostPile(elom);
        assertTrue(scn.IsAttachedTo(rebel1, scn.GetLSCard("armor1")));
        assertTrue(modifiers.isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("armor1"), Title.Alter));
        assertEquals(3, scn.GetPower(rebel1));
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("armor3")));
    }

    @Test
    public void ElomPrintedDoesNotDeployPlastoidArmorAwayFromAMobileSite() {
        var scn = scenario(Map.of("elom", "6_12o", "rebel", "1_28", "armor", "1_59"), Map.of("trooper", "1_194"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("elom"), scn.GetLSCard("rebel"));
        scn.MoveCardsToLSHand(scn.GetLSCard("armor"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("elom")));
    }

    // ---- Pucumir Thryss: Force drains at related sites, not at his own site ----

    private static float[] forceDrainsWithPucumir(String id) {
        var scn = scenario(Map.of("pucumir", id, "corridor", "5_82", "rebel", "1_28"), Map.of("trooper", "1_194"));
        var corridor = scn.GetLSCard("corridor");
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, scn.GetLSCard("rebel"));
        float corridorBefore = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), corridor, VirtualTableScenario.LS);
        float walkwayBefore = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), walkway, VirtualTableScenario.LS);
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("pucumir"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return new float[]{
                scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), walkway, VirtualTableScenario.LS) - walkwayBefore,
                scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), corridor, VirtualTableScenario.LS) - corridorBefore};
    }

    @Test
    public void PucumirThryssPrintedAddsToForceDrainsAtRelatedSitesButNotAtHisOwn() {
        float[] printed = forceDrainsWithPucumir("6_33o");
        assertEquals("his own site", 0, printed[0], 0);
        assertEquals("a related site", 1, printed[1], 0);
        float[] current = forceDrainsWithPucumir("6_33");
        assertEquals(1, current[0], 0);
        assertEquals(1, current[1], 0);
    }

    // ---- Fallen Portal: total ability, and characters aboard an enclosed vehicle ----

    /** Dark Side initiates a battle at Docking Bay 94; the target is Fett (ability 3, armor 5), present or aboard a walker. */
    private static VirtualTableScenario portalBattle(String id, boolean aboardWalker) {
        var scn = scenario(Map.of("portal", id, "han", "1_11", "bay", "1_129"), Map.of("boba", "105_4", "walker", "3_157"));
        var bay = scn.GetLSCard("bay");
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, scn.GetLSCard("han"));
        if (aboardWalker) {
            scn.MoveCardsToLocation(bay, scn.GetDSCard("walker"));
            scn.BoardAsPilot(scn.GetDSCard("walker"), scn.GetDSCard("boba"));
        } else {
            scn.MoveCardsToLocation(bay, scn.GetDSCard("boba"));
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("portal"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(bay);
        scn.PassForceUseResponses();
        scn.PrepareLSDestiny(2);
        return scn;
    }

    private static boolean portalMakesFettLost(String id) {
        var scn = portalBattle(id, false);
        scn.LSPlayCard(scn.GetLSCard("portal"));
        if (scn.LSHasCardChoiceAvailable(scn.GetDSCard("boba")))
            scn.LSChooseCard(scn.GetDSCard("boba"));
        scn.PassAllResponses();
        return scn.GetDSCard("boba").getZone() != Zone.AT_LOCATION;
    }

    @Test
    public void FallenPortalPrintedComparesTotalAbilityNotDefenseValue() {
        assertTrue("2 + 2 > ability 3", portalMakesFettLost("6_66o"));
        assertFalse("2 + 2 is not > armor 5", portalMakesFettLost("6_66"));
    }

    @Test
    public void FallenPortalPrintedTargetsACharacterAboardAnEnclosedVehicle() {
        var scn = portalBattle("6_66o", true);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("portal")));
        scn.LSPlayCard(scn.GetLSCard("portal"));
        if (scn.LSHasCardChoiceAvailable(scn.GetDSCard("boba")))
            scn.LSChooseCard(scn.GetDSCard("boba"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("boba"));

        scn = portalBattle("6_66", true);
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("portal")));
    }

    // ---- Taym Dren-garen: your printed Tusken Raiders are not limited to four per site ----

    private static boolean fifthPrintedTuskenRaiderMayDeploy(String taymId, boolean atAudienceChamber) {
        var ds = new HashMap<String, String>();
        ds.put("taym", taymId);
        ds.put("chamber", "6_162");
        for (int i = 1; i <= 5; i++)
            ds.put("tusken" + i, "1_196o");
        var scn = scenario(Map.of("rebel", "1_28"), ds);
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveCardsToLocation(atAudienceChamber ? scn.GetDSCard("chamber") : site, scn.GetDSCard("taym"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("tusken1"), scn.GetDSCard("tusken2"), scn.GetDSCard("tusken3"), scn.GetDSCard("tusken4"));
        scn.MoveCardsToDSHand(scn.GetDSCard("tusken5"));
        scn.EnsureDSForcePile(5);
        scn.SkipToDSTurn(Phase.DEPLOY);
        if (!scn.DSDeployAvailable(scn.GetDSCard("tusken5")))
            return false;
        scn.DSDeployCard(scn.GetDSCard("tusken5"));
        if (!scn.DSHasCardChoiceAvailable(site))
            return false;
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, scn.GetDSCard("tusken5"));
        assertEquals("power = 3", 3, scn.GetPower(scn.GetDSCard("tusken5")));
        return true;
    }

    @Test
    public void TaymDrenGarenPrintedLiftsThePrintedLimitOfFourTuskenRaidersPerSite() {
        assertTrue(fifthPrintedTuskenRaiderMayDeploy("6_124o", true));
        assertFalse("only while at Audience Chamber", fifthPrintedTuskenRaiderMayDeploy("6_124o", false));
        assertFalse("current text", fifthPrintedTuskenRaiderMayDeploy("6_124", true));
    }

    // ---- Weequay Marksman: may 'assassinate' a character 'hit' earlier ----

    /** The marksman hits Luke in battle, Dark Side declines the response and is asked for an action again. */
    private static VirtualTableScenario lukeHitEarlier(String id) {
        var scn = scenario(Map.of("luke", "1_19"), Map.of("marksman", id, "blaster", "1_317"));
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("marksman"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("marksman"), scn.GetDSCard("blaster"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.EnsureDSForcePile(6);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("blaster"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("luke").isHit());
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        return scn;
    }

    @Test
    public void WeequayMarksmanPrintedAssassinatesACharacterHitEarlierInTheBattle() {
        var scn = lukeHitEarlier("6_132o");
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("marksman"), "Assassinate");
        if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke")))
            scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("luke"));
        assertEquals(force - 2, scn.GetDSForcePileCount());

        scn = lukeHitEarlier("6_132");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("marksman")));
    }
}
