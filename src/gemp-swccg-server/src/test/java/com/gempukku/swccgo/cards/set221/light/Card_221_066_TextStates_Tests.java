package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.StealCardAndAttachFromTableEffect;
import com.gempukku.swccgo.logic.modifiers.querying.Cards;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** His Destiny (221_66): older texts.  */
public class Card_221_066_TextStates_Tests extends ModernTextStateTestBase {
    private static final StartingSetup HE_IS_THE_CHOSEN_ONE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return cards("chosenOne", "208_25", "pyre", "217_34", "village", "208_23", "conflict", "9_34", "prophecy", "208_14");
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            for (int i = 0; i < 12 && !scn.AwaitingDSActivatePhaseActions(); ++i)
                scn.LSChoose("Left");
        }
    };

    private VirtualTableScenario start() {
        var scn = new VirtualTableScenario(cards("destiny", "221_66o", "luke", "15_18", "ben", "15_9", "wedge", "15_16", "saber", "9_90", "loss1", "1_28", "loss2", "1_28", "trooper", "1_28", "walkway", "213_56", "turbolift", "218_18"),
                cards("cantina", "1_290", "vader", "15_165", "guard", "15_161", "beaten", "5_163", "levitation", "5_160", "st", "1_194", "darkSaber", "1_324"),
                30, 30, HE_IS_THE_CHOSEN_ONE, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("destiny"));
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        return scn;
    }

    @Test
    public void HisDestinyPrintedText() {
        var destiny = start().GetLSCard("destiny");
        assertTextState(destiny, "221_66", "Printed", LocalDate.of(2023, 6, 18));
        assertGameText("If He Is The Chosen One on table, deploy on table. Opponent's total Force generation is -1 (and your total power everywhere is +1) for each [Endor] or [Death Star II] battleground you occupy (limit 2). Once per turn, if a card was just stacked on I Feel The Conflict, may peek at the top two cards of your Reserve Deck; take one into hand and shuffle your Reserve Deck. May lose 2 Force to cancel You Are Beaten or an attempt to steal Luke's Lightsaber. During your move phase, may turn a card stacked on I Feel The Conflict face up to relocate Luke between a battleground site and your Death Star II site.", destiny);
    }

    @Test
    public void HisDestinyPrintedLowersOpponentsForceGenerationAndRaisesYourPowerForEndorBattlegroundYouOccupy() {
        var scn = start();
        var village = scn.GetLSCard("village");
        var query = scn.game().getModifiersQuerying();
        float before = query.getTotalForceGeneration(scn.gameState(), DS);
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSCard("trooper"), scn.GetDSCard("st"));
        ready(scn, DS, Phase.BATTLE, 3);
        assertEquals(before, query.getTotalForceGeneration(scn.gameState(), DS), 0);
        scn.MoveCardsToLocation(village, scn.GetLSCard("wedge"));
        assertTrue(query.isBattleground(scn.gameState(), village, null));
        assertEquals(before - 1, query.getTotalForceGeneration(scn.gameState(), DS), 0);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("cantina"));
        assertEquals(1 + 1, scn.GetLSTotalPower());
    }

    @Test
    public void HisDestinyPrintedPeeksAtTopTwoCardsWhenACardIsStackedOnIFeelTheConflict() {
        // winning a battle stacks a card on I Feel The Conflict
        var scn = start();
        var cantina = scn.GetDSCard("cantina");
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("wedge"), scn.GetLSCard("ben"), scn.GetDSCard("guard"));
        ready(scn, LS, Phase.BATTLE, 3);
        scn.LSInitiateBattle(cantina);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        for (int i = 0; i < 60 && !offered(scn, LS, scn.GetLSCard("destiny"), "Peek"); i++) {
            if (scn.GetStackedCards(scn.GetLSCard("conflict")).isEmpty()) assertFalse(offered(scn, LS, scn.GetLSCard("destiny"), ""));
            step(scn);
        }
        assertEquals(1, scn.GetStackedCards(scn.GetLSCard("conflict")).size());
        int hand = scn.GetLSHandCount();
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("loss1"), scn.GetLSCard("trooper"));
        scn.LSUseCardAction(scn.GetLSCard("destiny"), "Peek");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetCardChoiceCount());
        scn.LSChooseCard(scn.GetLSCard("loss1"));
        scn.PassAllResponses();
        assertEquals(hand + 1, scn.GetLSHandCount());
    }

    @Test
    public void HisDestinyPrintedCancelsYouAreBeatenForTwoForce() {
        var scn = start();
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("darkSaber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("beaten"));
        ready(scn, DS, Phase.CONTROL, 5);
        scn.DSPlayCard(scn.GetDSCard("beaten"));
        if (mayChoose(scn, DS, scn.GetLSCard("luke"))) scn.DSChooseCard(scn.GetLSCard("luke"));
        int lost = scn.GetLSLostPileCount();
        useWhenOffered(scn, LS, scn.GetLSCard("destiny"), "Cancel");
        for (int i = 0; i < 20 && !scn.AwaitingLSControlPhaseActions(); i++) step(scn);
        assertEquals(lost + 2, scn.GetLSLostPileCount());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("beaten"));
        assertFalse(scn.game().getModifiersQuerying().mayNotMove(scn.gameState(), scn.GetLSCard("luke")));
    }

    @Test
    public void HisDestinyPrintedCancelsAnAttemptToStealLukesLightsaberForTwoForce() {
        var scn = start();
        var cantina = scn.GetDSCard("cantina");
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        ready(scn, DS, Phase.CONTROL, 5);
        int lost = scn.GetLSLostPileCount();
        var vader = scn.GetDSCard("vader");
        scn.ExecuteAdHocEffect(DS, vader, new StealCardAndAttachFromTableEffect(new TopLevelGameTextAction(vader, DS, vader.getCardId()), scn.GetLSCard("saber"), vader));
        useWhenOffered(scn, LS, scn.GetLSCard("destiny"), "Cancel attempt");
        for (int i = 0; i < 20 && scn.GetLSLostPileCount() < lost + 2; i++) step(scn);
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetLSLostPileCount());
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("saber")));
        assertEquals(LS, scn.GetLSCard("saber").getOwner());
    }

    @Test
    public void HisDestinyPrintedTurnsAStackedCardFaceUpToRelocateLukeToYourDeathStarIISite() {
        var scn = start();
        var cantina = scn.GetDSCard("cantina");
        var walkway = scn.GetLSCard("walkway");
        var destiny = scn.GetLSCard("destiny");
        scn.MoveLocationToTable(walkway);
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(destiny, "Relocate Luke"));
        scn.StackCardsFaceDownOn(scn.GetLSCard("conflict"), scn.GetLSCard("loss1"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(destiny, "Relocate Luke");
        for (int i = 0; i < 20 && !scn.AwaitingDSMovePhaseActions(); i++) {
            if (mayChoose(scn, LS, scn.GetLSCard("luke"))) scn.LSChooseCard(scn.GetLSCard("luke"));
            else if (mayChoose(scn, LS, walkway)) scn.LSChooseCard(walkway);
            else if (mayChoose(scn, LS, scn.GetLSCard("loss1"))) scn.LSChooseCard(scn.GetLSCard("loss1"));
            else step(scn);
        }
        assertAtLocation(walkway, scn.GetLSCard("luke"));
        assertEquals(Zone.STACKED, scn.GetLSCard("loss1").getZone());
    }
}
