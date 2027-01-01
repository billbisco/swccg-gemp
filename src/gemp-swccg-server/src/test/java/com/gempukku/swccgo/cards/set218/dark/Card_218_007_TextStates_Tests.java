package com.gempukku.swccgo.cards.set218.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.RetrieveForceEffect;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static org.junit.Assert.assertEquals;

/** A Dark Time For The Rebellion & Tarkin's Orders: original text (2022). */
public class Card_218_007_TextStates_Tests {
    @Test
    public void ADarkTimeForTheRebellionAndTarkinsOrdersOriginalText() {
        info("218_7o", "Printed", LocalDate.of(2022, 4, 21),
                "For remainder of turn, opponent's Force retrieval using Resistance characters' game text is canceled. OR For remainder of turn, opponent may not cancel your battle destiny draws. OR Search opponent's Lost Pile; place one device you find there out of play. OR Cancel It Could Be Worse. OR Cancel Projection Of A Skywalker at an opponent's planet site.");
    }

    @Test
    public void ADarkTimeForTheRebellionPlacesOneDeviceFromOpponentsLostPileOutOfPlay() {
        var scn = scenario("D:orders=218_7o", "L:bolt=1_38", "L:luke=1_19", "D:x=1_194");
        var orders = scn.GetDSCard("orders");
        scn.StartGame();
        scn.MoveCardsToDSHand(orders);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("bolt"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(orders, "Search opponent's Lost Pile");
        stepUntil(scn, () -> scn.AwaitingLSControlPhaseActions());
        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("bolt").getZone());
        assertEquals(Zone.LOST_PILE, zone(scn.GetLSCard("luke")));
        assertEquals(Zone.USED_PILE, zone(orders));
    }

    @Test
    public void ADarkTimeForTheRebellionCancelsRetrievalUsingResistanceCharactersGameText() {
        for (String retriever : new String[]{"207_5", "1_19"}) {
            var scn = scenario("D:orders=218_7o", "L:retriever=" + retriever, "L:a=1_28", "D:x=1_194");
            var card = scn.GetLSCard("retriever");
            scn.StartGame();
            scn.MoveCardsToDSHand(scn.GetDSCard("orders"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), card);
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("a"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSPlayCard(scn.GetDSCard("orders"), "Cancel opponent's Force retrieval");
            stepUntil(scn, () -> scn.AwaitingLSControlPhaseActions());
            var action = new TopLevelGameTextAction(card, card.getCardId());
            scn.LSExecuteAdHocEffect(card, new RetrieveForceEffect(action, scn.LS, 1));
            stepUntil(scn, () -> scn.AwaitingDSControlPhaseActions() || scn.GetCurrentPhase() != Phase.CONTROL);
            assertEquals(retriever, retriever.equals("207_5") ? Zone.LOST_PILE : Zone.USED_PILE, zone(scn.GetLSCard("a")));
        }
    }

    @Test
    public void ADarkTimeForTheRebellionCancelsProjectionOnlyAtOpponentsPlanetSite() {
        for (boolean opponentsSite : new boolean[]{true, false}) {
            // Tatooine: Dune Sea (Light) or your Tatooine: Jundland Wastes
            var scn = scenario("D:orders=218_7o", "D:wastes=1_293", "L:dunes=1_130", "L:projection=6_56", "D:x=1_194");
            var projection = scn.GetLSCard("projection");
            var site = opponentsSite ? scn.GetLSCard("dunes") : scn.GetDSCard("wastes");
            scn.StartGame();
            scn.MoveLocationToTable(site);
            scn.MoveCardsToDSHand(scn.GetDSCard("orders"));
            scn.MoveCardsToLSHand(projection);
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.LSPlayCard(projection, "Deploy on any planet site");
            scn.LSChooseCard(site);
            stepUntil(scn, () -> scn.AwaitingDSDeployPhaseActions());
            assertEquals(opponentsSite, scn.DSCardPlayAvailable(scn.GetDSCard("orders"), "Cancel Projection"));
        }
    }

    @Test
    public void ADarkTimeForTheRebellionHasNeitherTotalPowerNorNabrunLeidsText() {
        for (String id : new String[]{"218_7o", "218_7"}) {
            var scn = scenario("D:orders=" + id, "D:b1=1_290", "D:b2=1_293", "L:x=1_28");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("b1"));
            scn.MoveLocationToTable(scn.GetDSCard("b2"));
            scn.MoveCardsToDSHand(scn.GetDSCard("orders"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(id, !id.endsWith("o"), scn.DSCardPlayAvailable(scn.GetDSCard("orders"), "to total power"));
        }
    }

    @Test
    public void ADarkTimeForTheRebellionProtectsYourBattleDestinyDrawsForTheTurn() {
        for (boolean played : new boolean[]{false, true}) {
            // General Solo with Chewie may use 2 Force to cancel one opponent's battle destiny just drawn
            var scn = scenario("D:orders=218_7o", "D:vader=1_168", "L:solo=8_15", "L:chewie=2_3");
            var orders = scn.GetDSCard("orders");
            var solo = scn.GetLSCard("solo");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToDSHand(orders);
            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), solo, scn.GetLSCard("chewie"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.EnsureLSForcePile(4);
            if (played) {
                scn.DSPlayCard(orders, "Affect battle destiny draws");
                again(scn, scn.DS);
            }
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(site);
            boolean[] mayCancel = new boolean[1];
            stepUntil(scn, () -> (mayCancel[0] |= offered(scn, scn.LS, solo, "Cancel")) || scn.GetDSTotalDestiny() > 0 || !scn.IsActiveBattle());
            assertEquals(!played, mayCancel[0]);
        }
    }

    @Test
    public void ADarkTimeForTheRebellionCancelsItCouldBeWorse() {
        var scn = scenario("D:orders=218_7o", "D:trooper=1_194", "L:worse=1_90", "L:x=1_28");
        var orders = scn.GetDSCard("orders");
        var worse = scn.GetLSCard("worse");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(orders);
        scn.MoveCardsToLSHand(worse);
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        int life = scn.GetLSLifeForceRemaining();
        scn.DSForceDrainAt(site);
        stepUntil(scn, () -> offered(scn, scn.LS, "Reduce Force loss"));
        scn.LSPlayCard(worse);
        stepUntil(scn, () -> scn.LSDecisionAvailable("Force to use") || offered(scn, scn.DS, "Cancel It Could Be Worse"));
        if (!offered(scn, scn.DS, "Cancel It Could Be Worse"))
            scn.LSDecided(1);
        stepUntil(scn, () -> offered(scn, scn.DS, "Cancel It Could Be Worse"));
        scn.DSPlayCard(orders, "Cancel It Could Be Worse");
        again(scn, scn.DS);
        assertEquals(Zone.LOST_PILE, zone(worse));
        assertEquals(Zone.USED_PILE, zone(orders));
        // the Force drain is not reduced (1 Force from Life Force)
        assertEquals(life - 1, scn.GetLSLifeForceRemaining());
    }
}
