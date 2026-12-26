package com.gempukku.swccgo.cards.set702.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.DS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.LS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.inLostPile;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.inReserveDeck;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.offered;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.passUntil;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.setup;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.stepTo;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.table;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Ralltiir Operations / In The Hands Of The Empire (V), PC id 210_42 until July 2023: as first printed
 * (702_210042o) and PC-E1 (702_210042o1).
 */
public class Card_702_210042_TextStates_Tests {
    private static VirtualTableScenario started(String objective) {
        var scn = table("trooper=1_28 trooper2=1_28 xwing=1_146 luke=1_19 dune=1_130", "wastes=1_293 stomach=8_135 city=7_288 prefect=7_290 street=7_291 st1=1_194 st2=1_194 st3=1_194 vader=1_168 card=1_249 hand1=1_210 lost1=1_216 lost2=1_190",
                StartingSetup.DefaultLSGroundLocation, setup("objective=" + objective + " ralltiir=" + (objective.equals("702_210042") ? "220_3" : "2_148"), s -> { }));
        scn.StartGame();
        return scn;
    }

    private static void deployRalltiirSites(VirtualTableScenario scn) {
        for (String site : new String[]{"city", "prefect", "street"}) {
            var card = scn.GetDSCard(site);
            scn.MoveLocationToTable(card, scn.gameState().getLocationPlacement(scn.game(), card, "Ralltiir", null).getFirst());
        }
    }

    /** Three Stormtroopers control three Ralltiir sites: the Objective flips. */
    private static VirtualTableScenario flipping(String objective, Phase phase) {
        var scn = started(objective);
        deployRalltiirSites(scn);
        scn.MoveCardsToLocation(scn.GetDSCard("city"), scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(scn.GetDSCard("prefect"), scn.GetDSCard("st2"));
        scn.MoveCardsToLocation(scn.GetDSCard("street"), scn.GetDSCard("st3"));
        if (phase != null) {
            stepTo(scn, DS, phase);
            assertTrue(scn.GetDSCard("objective").isFlipped());
        }
        return scn;
    }

    @Test
    public void RalltiirOperationsOlderTextsStartWithAnyRalltiirAndAddForceAtTheSystemToo() {
        //the current card needs [Set 20] Ralltiir and adds to Force generation at sites only
        for (String objective : new String[]{"702_210042o", "702_210042o1", "702_210042"}) {
            var scn = started(objective);
            var ralltiir = scn.GetDSCard("ralltiir");
            assertInZone(Zone.LOCATIONS, ralltiir);
            assertEquals(objective, objective.equals("702_210042") ? 0 : 1,
                    scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), ralltiir, DS) - scn.GetDSIconsOnLocation(ralltiir), scn.epsilon);
        }
    }

    private static boolean immune(VirtualTableScenario scn, PhysicalCardImpl site, String title) {
        return Filters.immuneToCardTitle(title).accepts(scn.game(), site);
    }

    @Test
    public void RalltiirOperationsOlderTextsMakeSpaceportSitesImmune() {
        for (String objective : new String[]{"702_210042o", "702_210042o1"}) {
            var scn = started(objective);
            deployRalltiirSites(scn);
            var city = scn.GetDSCard("city");
            assertTrue(immune(scn, city, Title.He_Hasnt_Come_Back_Yet));
            assertTrue(immune(scn, city, Title.Ounee_Ta));
            assertEquals(objective.equals("702_210042o1"), immune(scn, city, Title.Always_Thinking_With_Your_Stomach));
        }
    }

    @Test
    public void InTheHandsOfTheEmpirePrintedTextTakesAnyOneCardWhenItFlips() {
        //test1: only the printed text; test2: any card into hand
        for (String objective : new String[]{"702_210042o", "702_210042o1"}) {
            var scn = flipping(objective, null);
            var card = scn.GetDSCard("objective");
            boolean offered = false;
            for (int i = 0; i < 40 && !offered && !scn.DSDecisionAvailable("Choose Deploy action"); i++) {
                offered = card.isFlipped() && offered(scn, DS, card, "into hand from Reserve Deck");
                if (!offered)
                    step(scn);
            }
            assertTrue(card.isFlipped());
            assertEquals(objective, objective.equals("702_210042o"), offered); //test1
            if (offered) {
                inReserveDeck(scn, scn.GetDSCard("card"));
                scn.DSUseCardAction(card, "into hand from Reserve Deck");
                scn.DSChooseCard(scn.GetDSCard("card"));
                scn.PassAllResponses();
                assertInHand(scn.GetDSCard("card")); //test2
            }
        }
    }

    private static int lightSideDrainAt(String objective, String where) {
        var scn = flipping(objective, Phase.CONTROL);
        var site = where.equals("yours") ? scn.GetLSStartingLocation() : scn.GetDSCard("wastes");
        if (!where.equals("yours"))
            scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetLSCard("trooper"));
        stepTo(scn, LS, Phase.CONTROL);
        scn.LSForceDrainAt(site);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void InTheHandsOfTheEmpirePrintedTextReducesForceDrainsAtEveryLocationNotOnRalltiir() {
        //PC-E1: at the opponent's own locations only
        assertEquals(lightSideDrainAt("702_210042o1", "mine") - 1, lightSideDrainAt("702_210042o", "mine"));
        assertEquals(lightSideDrainAt("702_210042o1", "yours"), lightSideDrainAt("702_210042o", "yours"));
    }

    private static VirtualTableScenario battleOnRalltiir(String objective) {
        var scn = started(objective);
        deployRalltiirSites(scn);
        scn.MoveCardsToLocation(scn.GetDSCard("city"), scn.GetDSCard("vader"), scn.GetLSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("hand1"));
        stepTo(scn, DS, Phase.BATTLE);
        scn.EnsureDSForcePile(2);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost1"), scn.GetDSCard("lost2"));
        scn.DSInitiateBattle(scn.GetDSCard("city"));
        return scn;
    }

    @Test
    public void RalltiirOperationsPrintedTextExchangesACardWhenYouDrawBattleDestiny() {
        //test1: an Effect in hand for an Effect, not a character, in Lost Pile; test2: once per battle; test3: not PC-E1
        for (String objective : new String[]{"702_210042o", "702_210042o1"}) {
            var scn = battleOnRalltiir(objective);
            var card = scn.GetDSCard("objective");
            boolean offered = false;
            for (int i = 0; i < 80 && !offered && scn.IsActiveBattle(); i++) {
                offered = offered(scn, DS, card, "Exchange");
                if (!offered)
                    step(scn);
            }
            assertEquals(objective, objective.equals("702_210042o"), offered); //test3
            if (!offered)
                continue;
            scn.DSUseCardAction(card, "Exchange");
            for (int i = 0; i < 12 && scn.GetDSCard("lost1").getZone() != Zone.HAND; i++) {
                if (mayChoose(scn, DS, scn.GetDSCard("lost1"))) {
                    assertFalse(mayChoose(scn, DS, scn.GetDSCard("lost2")));
                    scn.DSChooseCard(scn.GetDSCard("lost1"));
                }
                else if (mayChoose(scn, DS, scn.GetDSCard("hand1")))
                    scn.DSChooseCard(scn.GetDSCard("hand1"));
                else
                    step(scn);
            }
            assertInHand(scn.GetDSCard("lost1")); //test1
            assertTrue(inLostPile(scn.GetDSCard("hand1")));
            boolean again = false;
            for (int i = 0; i < 80 && scn.IsActiveBattle(); i++) {
                again |= offered(scn, DS, card, "Exchange");
                step(scn);
            }
            assertFalse(again); //test2
        }
    }

    @Test
    public void InTheHandsOfTheEmpirePrintedTextCancelsAlwaysThinkingWithYourStomach() {
        for (String objective : new String[]{"702_210042o", "702_210042o1"}) {
            var scn = flipping(objective, Phase.DEPLOY);
            scn.MoveLocationToTable(scn.GetLSCard("dune"));
            scn.MoveCardsToLocation(scn.GetLSCard("dune"), scn.GetLSCard("trooper"), scn.GetLSCard("trooper2"));
            scn.MoveCardsToDSHand(scn.GetDSCard("stomach"));
            stepTo(scn, LS, Phase.CONTROL);
            scn.PrepareDSDestiny(6);
            scn.LSForceDrainAt(scn.GetLSCard("dune"));
            assertTrue(passUntil(scn, DS, scn.GetDSCard("stomach"), ""));
            scn.DSPlayCard(scn.GetDSCard("stomach"));
            for (int i = 0; i < 40 && !scn.AwaitingDSControlPhaseActions(); i++)
                step(scn);
            assertTrue(scn.AwaitingDSControlPhaseActions());
            //not canceled, it makes one of the two troopers go missing (destiny 6 > 2)
            assertEquals(objective, objective.equals("702_210042o1"), scn.GetLSCard("trooper").isMissing() || scn.GetLSCard("trooper2").isMissing());
        }
    }

    @Test
    public void InTheHandsOfTheEmpirePrintedTextFlipsBackAndPlacesACardFromHandOnUsedPile() {
        for (String objective : new String[]{"702_210042o", "702_210042o1"}) {
            var scn = flipping(objective, Phase.CONTROL);
            scn.MoveCardsToDSHand(scn.GetDSCard("hand1"));
            scn.MoveCardsToLocation(scn.GetDSCard("city"), scn.GetLSCard("trooper"));
            scn.MoveCardsToLocation(scn.GetDSCard("prefect"), scn.GetLSCard("trooper2"));
            scn.RemoveCardZone(scn.GetDSCard("st1"));
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("st1"));
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("st2"));
            int hand = scn.GetDSHandCount();
            scn.DSPass();
            for (int i = 0; i < 20 && !scn.DSDecisionAvailable("Choose Deploy action"); i++) {
                if (mayChoose(scn, DS, scn.GetDSCard("hand1")))
                    scn.DSChooseCard(scn.GetDSCard("hand1"));
                else
                    step(scn);
            }
            assertFalse(scn.GetDSCard("objective").isFlipped());
            assertEquals(objective, objective.equals("702_210042o") ? hand - 1 : hand, scn.GetDSHandCount());
            assertEquals(objective, objective.equals("702_210042o"), scn.GetDSCard("hand1").getZone() != Zone.HAND);
        }
    }

    @Test
    public void RalltiirOperationsTextStates() {
        var o = started("702_210042o").GetDSCard("objective");
        assertState(o.getBlueprint(), "702_210042", "Printed", LocalDate.of(2019, 1, 7), "Deploy Ralltiir system. For remainder of game, spaceport sites are immune to He Hasn't Come Back Yet and Ounee Ta. Your Force generation is +1 at each Ralltiir location. Once per battle, when you draw battle destiny, may exchange a card in hand with a card of same card type in Lost Pile. While this side up, once per turn, may [download] a site (or non-unique Imperial) to Ralltiir. Flip this card if Imperials control at least three Ralltiir sites and opponent controls no Ralltiir locations.");
        assertState(o.getOtherSideBlueprint(), "702_210042_BACK", "Printed", LocalDate.of(2019, 1, 7), "Immediately, may [upload] any one card. While this side up, opponent's Force drains are -1 at non-Ralltiir locations. Your total battle destiny is +X, where X = number of Ralltiir locations your Imperials occupy. Always Thinking With Your Stomach is canceled. Flip this card and place a card from hand on Used Pile (if possible) if opponent controls at least two Ralltiir locations.");
        var o1 = started("702_210042o1").GetDSCard("objective");
        assertState(o1.getBlueprint(), "702_210042", "PC-E1", LocalDate.of(2019, 12, 8), "Deploy Ralltiir system. For remainder of game, spaceport sites are immune to Always Thinking With Your Stomach, He Hasn't Come Back Yet, and Ounee Ta. Your Force generation is +1 at each Ralltiir location. While this side up, once per turn, may [download] a site (or non-unique Imperial) to Ralltiir. Flip this card if Imperials control at least three Ralltiir sites and opponent controls no Ralltiir locations.");
        assertState(o1.getOtherSideBlueprint(), "702_210042_BACK", "PC-E1", LocalDate.of(2019, 12, 8), "While this side up, opponent's Force drains are -1 at their locations. Your total battle destiny is +X, where X = number of Ralltiir locations your Imperials occupy. Flip this card if opponent controls at least two Ralltiir locations.");
    }
}
