package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.LS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.inReserveDeck;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.offered;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.setup;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.table;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * They Have No Idea We're Coming / Until We Win, Or The Chances Are Spent: as first printed (209_29o), PC-E1
 * (209_29o1) and PC-E2 (209_29o2).
 */
public class Card_209_029_TextStates_Tests {
    private static final String LIGHT = "trooper=1_28 trooper2=1_28 pilot=1_27 leia=1_17 jedi=9_24 taking=9_5 rogue=206_7 xwing=1_146 home=9_74 beach=209_24 momaw=1_20 han=1_11 alien=5_6";

    private static VirtualTableScenario started(String objective) {
        var scn = table(LIGHT, "st1=1_194 vader=1_168 saber=1_324 raider=1_196 scout=8_172", setup("idea=" + objective + " scarif=209_23 vault=209_25 stardust=209_18 warroom=208_24", s -> { }),
                StartingSetup.DefaultDSGroundLocation);
        scn.StartGame();
        return scn;
    }

    /** The Objective is flipped by a trooper at Data Vault and one at Scarif: Beach. */
    private static VirtualTableScenario flipped(String objective) {
        var scn = started(objective);
        scn.MoveLocationToTable(scn.GetLSCard("beach"));
        scn.MoveCardsToLocation(scn.GetLSCard("vault"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSCard("beach"), scn.GetLSCard("trooper2"));
        return scn;
    }

    @Test
    public void TheyHaveNoIdeaWereComingOlderTextsTakeAnyRebelStarshipButHomeOne() {
        //the current card: Rogue One or a corvette; and it alone forbids Taking Them With Us
        for (String objective : new String[]{"209_29o", "209_29o1", "209_29o2", "209_29"}) {
            boolean older = !objective.equals("209_29");
            var scn = started(objective);
            scn.LSActivateForceCheat(20);
            scn.MoveCardsToLSHand(scn.GetLSCard("jedi"), scn.GetLSCard("taking"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertFalse(scn.LSDeployAvailable(scn.GetLSCard("jedi")));
            assertEquals(objective, !older, scn.game().getModifiersQuerying().isPlayingCardProhibited(scn.gameState(), scn.GetLSCard("taking"), false));
            inReserveDeck(scn, scn.GetLSCard("xwing"), scn.GetLSCard("home"), scn.GetLSCard("beach"));
            scn.LSUseCardAction(scn.GetLSCard("idea"), "Reserve Deck");
            assertEquals(objective, older, mayChoose(scn, LS, scn.GetLSCard("xwing")));
            assertFalse(mayChoose(scn, LS, scn.GetLSCard("home")));
            assertTrue(mayChoose(scn, LS, scn.GetLSCard("beach")));
        }
    }

    /** How much more the card costs to deploy to the site than to the Dark Side's starting location. */
    private static float costDifference(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl site) {
        return deployCost(scn, card, site) - deployCost(scn, card, scn.GetDSStartingLocation());
    }

    private static float deployCost(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl site) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), card, card, site, false, null, false, 0, null, false);
    }

    @Test
    public void TheyHaveNoIdeaWereComingPrintedTextAddsTwoToDeployToScarifSitesNotOccupied() {
        //test1: both players' characters and vehicles; test2: not Imperials, not spies; test3: not to a site its player occupies; test4: not on PC-E2
        for (String objective : new String[]{"209_29o", "209_29o1", "209_29o2"}) {
            int more = objective.equals("209_29o2") ? 0 : 2; //test4
            var scn = started(objective);
            var vault = scn.GetLSCard("vault");
            assertEquals(objective, 0 + more, costDifference(scn, scn.GetLSCard("alien"), vault), scn.epsilon); //test1
            assertEquals(objective, 0 + more, costDifference(scn, scn.GetDSCard("raider"), vault), scn.epsilon);
            assertEquals(objective, 0 + more, costDifference(scn, scn.GetDSCard("scout"), vault), scn.epsilon);
            assertEquals(objective, 0, costDifference(scn, scn.GetDSCard("st1"), vault), scn.epsilon); //test2
            assertEquals(objective, 0, costDifference(scn, scn.GetLSCard("leia"), vault), scn.epsilon);
            scn.MoveCardsToLocation(vault, scn.GetLSCard("trooper"));
            assertEquals(objective, 0, costDifference(scn, scn.GetLSCard("alien"), vault), scn.epsilon); //test3
            assertEquals(objective, 0 + more, costDifference(scn, scn.GetDSCard("raider"), vault), scn.epsilon);
        }
    }

    private static List<Boolean> movableSpies(String objective) {
        var scn = flipped(objective);
        scn.MoveCardsToLocation(scn.GetLSCard("vault"), scn.GetLSCard("momaw"));
        scn.MoveCardsToTopOfOwnLostPile(scn.GetLSCard("pilot"));
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.GetLSCard("idea").isFlipped());
        scn.LSUseCardAction(scn.GetLSCard("idea"), "out of play");
        var result = List.of(scn.LSHasCardChoiceAvailable(scn.GetLSCard("trooper")), scn.LSHasCardChoiceAvailable(scn.GetLSCard("momaw")));
        scn.LSChooseCard(scn.GetLSCard("trooper"));
        if (scn.GetLSCard("pilot").getZone() != Zone.OUT_OF_PLAY && mayChoose(scn, LS, scn.GetLSCard("pilot")))
            scn.LSChooseCard(scn.GetLSCard("pilot"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("pilot"));
        assertAtLocation(scn.GetLSCard("beach"), scn.GetLSCard("trooper"));
        return result;
    }

    @Test
    public void UntilWeWinPrintedTextMovesAnyOfYourSpies() {
        //Momaw Nadon is a spy but not a Rebel
        assertEquals(List.of(true, true), movableSpies("209_29o"));
        assertEquals(List.of(true, true), movableSpies("209_29o1"));
        assertEquals(List.of(true, false), movableSpies("209_29o2"));
        assertEquals(List.of(true, false), movableSpies("209_29"));
    }

    /** What the back offers when Vader swings at Han, a Rebel who is not a spy: "target", "destiny" or "nothing". */
    private static String savesHan(String objective) {
        var scn = flipped(objective);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.GetLSCard("idea").isFlipped());
        scn.MoveCardsToTopOfOwnLostPile(scn.GetLSCard("pilot"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(0);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("han"));
        for (int i = 0; i < 40 && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            if (offered(scn, LS, scn.GetLSCard("idea"), "out of play")) {
                scn.LSUseCardAction(scn.GetLSCard("idea"), "out of play");
                if (mayChoose(scn, LS, scn.GetLSCard("pilot")))
                    scn.LSChooseCard(scn.GetLSCard("pilot"));
                for (int j = 0; j < 40 && !scn.AwaitingLSWeaponsSegmentActions(); j++)
                    step(scn);
                assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("pilot"));
                assertFalse(scn.GetLSCard("han").isHit());
                return "saved";
            }
            step(scn);
        }
        return scn.GetLSCard("han").isHit() ? "hit" : "missed";
    }

    @Test
    public void UntilWeWinPrintedTextCancelsADestinyTargetingAnyOfYourRebels() {
        assertEquals("saved", savesHan("209_29o"));
        assertEquals("saved", savesHan("209_29o1"));
        assertEquals("hit", savesHan("209_29o2"));
        assertEquals("hit", savesHan("209_29"));
    }

    @Test
    public void TheyHaveNoIdeaWereComingTextStates() {
        String[][] sides = {
                {"209_29o", "Printed", "Deploy Scarif system, Data Vault (with Stardust there), and Massassi War Room. For remainder of game, you may not deploy Jedi. Baze, Chirrut, and Rebel troopers are spies. While this side up, once per turn, may [download] a Rebel starship (except Home One or [Reflections III] Falcon) or a Scarif site. Each player's characters (except Imperials and spies) and vehicles deploy +2 to Scarif sites that player does not occupy. Flip this card if you control two Scarif locations.", "While this side up, your spies are defense value +2 (and power +1 if with Stardust) and are immune to Undercover. While Stardust on your spy, opponent may not cancel your Force drains at battlegrounds. Once per turn, may place a Rebel in your Lost Pile out of play to cancel a just drawn destiny targeting the ability or defense value of your Rebel or to make a regular move with your spy during your control phase. Flip this card if you do not occupy two Scarif locations (unless Rogue One at a Scarif site you occupy)."},
                {"209_29o1", "PC-E1", "Deploy Scarif system, Data Vault (with Stardust there), and Massassi War Room. For remainder of game, you may not deploy Jedi. Baze, Chirrut, and Rebel troopers are spies. While this side up, once per turn, may [download] a Rebel starship (except Home One or [Reflections III] Falcon) or a Scarif site. Each player's characters (except Imperials and spies) and vehicles deploy +2 to Scarif sites that player does not occupy. Flip this card if you control two Scarif locations.", "While this side up, your spies are defense value +2 (and power +1 if with Stardust) and are immune to Undercover. While Stardust on your spy, opponent may not cancel your Force drains at battlegrounds. Once per turn, may place a Rebel in your Lost Pile out of play to cancel a just drawn destiny targeting the ability or defense value of your non-Undercover Rebel or to make a regular move with your spy during your control phase. Flip this card if you do not occupy two Scarif locations (unless Rogue One at a Scarif site you occupy)."},
                {"209_29o2", "PC-E2", "Deploy Scarif system, Data Vault (with Stardust there), and Massassi War Room. For remainder of game, you may not deploy Jedi. Baze, Chirrut, and Rebel troopers are spies. While this side up, once per turn, may [download] a Rebel starship (except Home One or [Reflections III] Falcon) or a Scarif site. Flip this card if you control two Scarif locations.", "While this side up, your spies are defense value +2 (and power +1 if with Stardust) and are immune to Undercover. While Stardust on your spy, opponent may not cancel your Force drains at battlegrounds. Once per turn, may place a Rebel in your Lost Pile out of play to make a regular move with your Rebel spy during your control phase or cancel an attempt to target your non-Undercover Rebel spy with a weapon. Flip this card if you do not occupy two Scarif locations (unless Rogue One at a Scarif site you occupy)."}};
        LocalDate[] dates = {LocalDate.of(2018, 7, 6), LocalDate.of(2019, 9, 26), LocalDate.of(2020, 10, 14)};
        for (int i = 0; i < 3; i++) {
            var card = started(sides[i][0]).GetLSCard("idea");
            assertState(card.getBlueprint(), "209_29", sides[i][1], dates[i], sides[i][2]);
            assertState(card.getOtherSideBlueprint(), "209_29_BACK", sides[i][1], dates[i], sides[i][3]);
        }
    }
}
