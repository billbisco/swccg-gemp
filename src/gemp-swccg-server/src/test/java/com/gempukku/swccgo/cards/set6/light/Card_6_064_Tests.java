package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Don't Forget The Droids */
public class Card_6_064_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_64"); // Don't Forget The Droids
                    put("r2d2", "2_14"); // R2-D2 (Artoo-Detoo)
                    put("r5", "2_15"); // R5-D4 (Arfive-Defour)
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("insert", "4_114"); // 3,720 To 1
                    put("vader", "1_168"); // Darth Vader
                    put("sense", "1_267"); // Sense
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DontForgetTheDroidsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Don't Forget The Droids", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side deploys 3,720 To 1 while Vader is on table and Sense is in hand. */
    private VirtualTableScenario GetInsertScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("insert"), scn.GetDSCard("sense"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("insert"));
        return scn;
    }

    @Test
    public void DontForgetTheDroidsUsedCancels3720To1JustInserted() {
        var scn = GetInsertScenario();
        scn.LSPlayUsedInterrupt(scn.GetLSCard("card"));
        scn.DSExpectDecision("Don't Forget The Droids");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("sense")));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("insert"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void DontForgetTheDroidsUsedIsOptional() {
        var scn = GetInsertScenario();
        assertTrue(scn.LSPlayUsedInterruptAvailable(scn.GetLSCard("card")));
        scn.LSDecline();
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("insert").isInserted());
        assertInZone(Zone.HAND, scn.GetLSCard("card"));
    }

    /** 3,720 To 1 reaches the top of Light Side's Reserve Deck; Luke (destiny 1) is on table with no Dark Side characters. */
    private VirtualTableScenario GetRevealedScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetDSCard("insert"));
        scn.GetDSCard("insert").setInserted(true);
        for (int i = 0; i < 10 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("card"))); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    @Test
    public void DontForgetTheDroidsUsedCancels3720To1JustRevealed() {
        var scn = GetRevealedScenario();
        scn.LSPlayUsedInterrupt(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("insert"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void DontForgetTheDroids3720To1TakesEffectWhenNotCanceledAsRevealed() {
        var scn = GetRevealedScenario();
        scn.LSDecline();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
        assertInZone(Zone.HAND, scn.GetLSCard("card"));
    }

    /** Dark Side draws a 4 for battle destiny; Luke is in the battle, with or without R2-D2. */
    private VirtualTableScenario GetDestinyScenario(boolean droidInBattle) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(droidInBattle ? site : scn.GetLSStartingLocation(), scn.GetLSCard("r2d2"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("r5"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(4);
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        return scn;
    }

    @Test
    public void DontForgetTheDroidsLostCancelsOpponentsBattleDestinyByLosingOneOfYourDroidsInThatBattle() {
        var scn = GetDestinyScenario(true);
        scn.LSPlayLostInterrupt(scn.GetLSCard("card"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("r5")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetLSCard("r2d2"));
        scn.PassAllResponsesUntil("Do you want to draw 1 battle destiny?");
        assertEquals(0, scn.GetDSTotalDestiny());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("r2d2"), scn.GetLSCard("card"));
    }

    @Test
    public void DontForgetTheDroidsLostRequiresOneOfYourDroidsInTheBattle() {
        var scn = GetDestinyScenario(false);
        scn.LSExpectDecision("ptional responses");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void DontForgetTheDroidsLostDoesNotCancelYourOwnBattleDestiny() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("r2d2"), scn.GetDSFiller(1));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        scn.LSExpectDecision("DESTINY_DRAWN");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
