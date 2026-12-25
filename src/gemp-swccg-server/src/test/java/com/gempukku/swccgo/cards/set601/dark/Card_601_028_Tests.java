package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.cards.effects.RevealOpponentsHandEffect;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Tarkin's Bounty (V) (Legacy Block 6.1, 1261_40 / 601_28); text per the release sheet. */
public class Card_601_028_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("court", "12_45");
                    put("amidala", "12_22");
                    put("karrde", "10_24");
                    put("grimtaash", "2_49");
                    put("recoil", "4_58");
                }},
                new HashMap<>() {{
                    put("bounty", "601_28");
                    put("shortage", "1210_31");
                    put("oldshortage", "2_116");
                    put("copya", "1_196");
                    put("copyb", "1_196");
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void TarkinsBountyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bounty").getBlueprint();
        
        assertEquals("Tarkin's Bounty", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY);
        }});
    }

    @Test
    public void TarkinsBountyVCurrentTextIsTheLatestVersion() {
        var card = GetScenario().GetDSCard("bounty").getBlueprint();
        assertTrue(card.hasVirtualSuffix());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertNull(card.getLegacyVersion());
        assertEquals("Deploy on table. Each Amidala stacked on a Political Effect is a senator. While you have < 13 cards in hand, opponent may not peek at or remove them (except with Grimtaash). Once per turn, may ▲ [Virtual] Astromech Shortage or lose 2 Force to cancel a Political Effect. (Immune to Alter.)", card.getGameText());
    }

    @Test
    public void TarkinsBountyVMakesAmidalaASenatorOnlyWhileStackedOnAPoliticalEffect() {
        //test1: Amidala at a site is no senator
        //test2: stacked on a Political Effect she is, once Tarkin's Bounty is deployed
        var scn = GetScenario();
        var bounty = scn.GetDSCard("bounty");
        var court = scn.GetLSCard("court");
        var amidala = scn.GetLSCard("amidala");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(court);
        scn.StackCardsOn(court, amidala);
        scn.MoveCardsToDSHand(bounty);
        assertFalse(scn.HasKeyword(amidala, Keyword.SENATOR));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCardAndPassResponses(bounty);
        assertInZone(Zone.SIDE_OF_TABLE, bounty);
        assertTrue(scn.HasKeyword(amidala, Keyword.SENATOR)); //test2
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), amidala);
        assertFalse(scn.HasKeyword(amidala, Keyword.SENATOR)); //test1
    }

    private void PeekWithKarrde(VirtualTableScenario scn, int cardsInHand) {
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("bounty"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("karrde"));
        while (scn.GetDSHandCount() < cardsInHand)
            scn.MoveCardsToDSHand(scn.GetTopOfDSReserveDeck());
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(cardsInHand, scn.GetDSHandCount());
        scn.LSUseCardAction(scn.GetLSCard("karrde"), "Peek at card in opponent's hand");
    }

    @Test
    public void TarkinsBountyVKeepsOpponentFromPeekingAtTwelveCardsInHandButNotThirteen() {
        //test1: 12 cards in hand: Talon Karrde sees nothing
        //test2: 13 cards in hand: he does
        var scn = GetScenario();
        PeekWithKarrde(scn, 12);
        scn.PassAllResponses();
        assertFalse(scn.LSDecisionAvailable("Random card")); //test1

        scn = GetScenario();
        PeekWithKarrde(scn, 13);
        scn.PassAllResponsesUntil("Random card");
        assertTrue(scn.LSDecisionAvailable("Random card")); //test2
    }

    @Test
    public void TarkinsBountyVKeepsOpponentFromRemovingCardsFromHandExceptWithGrimtaash() {
        //test1: Recoil In Fear leaves your hand alone
        //test2: Grimtaash still makes duplicates lost
        var scn = GetScenario();
        var recoil = scn.GetLSCard("recoil");
        var grimtaash = scn.GetLSCard("grimtaash");
        var copya = scn.GetDSCard("copya");
        var copyb = scn.GetDSCard("copyb");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("bounty"));
        scn.MoveCardsToDSHand(copya, copyb);
        scn.MoveCardsToLSHand(recoil, grimtaash, scn.GetLSFiller(1));
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(recoil);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, recoil);
        assertInHand(copya, copyb); //test1

        scn.MoveCardsToLSHand(grimtaash);
        scn.EnsureLSForcePile(4);
        scn.DSPass();
        scn.LSPlayCard(grimtaash, "Reveal");
        scn.PassAllResponsesUntil("Opponent's hand");
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        assertNotEquals(Zone.HAND, copya.getZone()); //test2
        assertNotEquals(Zone.HAND, copyb.getZone()); //test2
    }

    @Test
    public void TarkinsBountyVTakesOnlyVirtualAstromechShortageAndThenMayNotCancelThatTurn() {
        //test1: the Decipher Astromech Shortage may not be chosen
        //test2: both options share one use per turn
        //test3: available again next turn
        var scn = GetScenario();
        var bounty = scn.GetDSCard("bounty");
        var shortage = scn.GetDSCard("shortage");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(bounty);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("court"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(bounty, "Cancel"));
        scn.DSUseCardAction(bounty, "Astromech Shortage");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(shortage);
        scn.PassAllResponses();
        assertInHand(shortage);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(bounty)); //test2
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(bounty, "Cancel")); //test3
    }

    @Test
    public void TarkinsBountyVLoses2ForceToCancelAPoliticalEffectOnTable() {
        var scn = GetScenario();
        var bounty = scn.GetDSCard("bounty");
        var court = scn.GetLSCard("court");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(bounty);
        scn.MoveCardsToLSSideOfTable(court);
        scn.SkipToPhase(Phase.CONTROL);
        int life = scn.GetDSLifeForceRemaining();
        scn.DSUseCardAction(bounty, "Cancel");
        scn.PassAllResponsesUntil("lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(life - 2, scn.GetDSLifeForceRemaining());
        assertInZone(Zone.TOP_OF_LOST_PILE, court);
    }

    @Test
    public void TarkinsBountyVMayCancelAPoliticalEffectBeingDeployed() {
        //test1: accepted, it costs 2 Force and the Political Effect is canceled
        //test2: declined, the Political Effect deploys
        var scn = GetScenario();
        int life = DeployCourtUntilResponse(scn);
        scn.DSChooseAction("Cancel");
        scn.PassAllResponsesUntil("lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(life - 2, scn.GetDSLifeForceRemaining()); //test1
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("court")); //test1

        scn = GetScenario();
        life = DeployCourtUntilResponse(scn);
        scn.DSPass();
        scn.PassAllResponses();
        assertEquals(life, scn.GetDSLifeForceRemaining()); //test2
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("court")); //test2
    }

    private int DeployCourtUntilResponse(VirtualTableScenario scn) {
        var court = scn.GetLSCard("court");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("bounty"));
        scn.MoveCardsToLSHand(court);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int life = scn.GetDSLifeForceRemaining();
        scn.LSPlayCard(court);
        assertTrue(scn.DSActionAvailable("Cancel"));
        return life;
    }

    @Test
    public void TarkinsBountyVCancelsAPoliticalEffectOnlyOncePerTurnAndThenTakesNoAstromechShortage() {
        var scn = GetScenario();
        var bounty = scn.GetDSCard("bounty");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(bounty);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("court"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(bounty, "Cancel");
        scn.PassAllResponsesUntil("lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(bounty));
    }

    @Test
    public void TarkinsBountyVKeepsOpponentFromRevealingTwelveCardsInHandButNotThirteen() {
        for (int inHand : new int[]{12, 13}) {
            var scn = GetScenario();
            var karrde = scn.GetLSCard("karrde");
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("bounty"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), karrde);
            while (scn.GetDSHandCount() < inHand)
                scn.MoveCardsToDSHand(scn.GetTopOfDSReserveDeck());
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSExecuteAdHocEffect(karrde, new RevealOpponentsHandEffect(new TopLevelGameTextAction(karrde, scn.LS, karrde.getCardId()), scn.LS));
            if (inHand == 13) scn.PassAllResponsesUntil("Opponent's hand");
            else scn.PassAllResponses();
            assertEquals(inHand == 13, scn.LSDecisionAvailable("Opponent's hand"));
        }
    }
}
