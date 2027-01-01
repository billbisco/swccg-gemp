package com.gempukku.swccgo.cards.set4.light;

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

/** Levitation */
public class Card_4_054_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "4_54"); // Levitation
                    put("bactaTank", "3_32"); // Bacta Tank
                    put("r2d2", "2_14"); // R2-D2 (Artoo-Detoo)
                    put("binoculars", "1_35"); // Electrobinoculars
                    put("stonePile", "4_39"); // Stone Pile
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("silence", "3_110"); // Silence Is Golden
                    put("shutHimUp", "4_147"); // Shut Him Up Or Shut Him Down
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LevitationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Levitation", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(6, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void LevitationUsedCancelsSilenceIsGoldenOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("silence"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayUsedInterrupt(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetDSCard("silence"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("silence"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void LevitationUsedCancelsSilenceIsGoldenBeingDeployed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("silence"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("silence"));
        scn.PassForceUseResponses();
        scn.LSPlayUsedInterrupt(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("silence"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
    }

    /** Dark Side plays Shut Him Up Or Shut Him Down to cancel your Bacta Tank. */
    private VirtualTableScenario GetShutHimUpScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("bactaTank"));
        scn.MoveCardsToDSHand(scn.GetDSCard("shutHimUp"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("shutHimUp"));
        scn.DSChooseCard(scn.GetLSCard("bactaTank"));
        return scn;
    }

    @Test
    public void LevitationUsedCancelsShutHimUpOrShutHimDown() {
        var scn = GetShutHimUpScenario();
        scn.LSPlayUsedInterrupt(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("bactaTank"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("shutHimUp"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void LevitationCancelingShutHimUpOrShutHimDownIsOptional() {
        var scn = GetShutHimUpScenario();
        assertTrue(scn.LSPlayUsedInterruptAvailable(scn.GetLSCard("card")));
        scn.LSDecline();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("bactaTank"));
        assertInZone(Zone.HAND, scn.GetLSCard("card"));
    }

    private void TakeFromUsedPile(String chosen) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn();
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("r2d2"), scn.GetLSCard("binoculars"), scn.GetLSCard("stonePile"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.LSPlayUsedInterruptAvailable(scn.GetLSCard("card")));
        scn.LSPlayLostInterrupt(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(3, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard(chosen));
        scn.PassAllResponses();
        assertInZone(Zone.HAND, scn.GetLSCard(chosen));
        assertEquals(1, scn.GetLSHandCount());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("luke"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void LevitationLostTakesADroidFromUsedPileIntoHand() {
        TakeFromUsedPile("r2d2");
    }

    @Test
    public void LevitationLostTakesADeviceFromUsedPileIntoHand() {
        TakeFromUsedPile("binoculars");
    }

    @Test
    public void LevitationLostTakesAStonePileFromUsedPileIntoHand() {
        TakeFromUsedPile("stonePile");
    }

    @Test
    public void LevitationLostMayNotBePlayedWithAnEmptyUsedPile() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(0, scn.GetLSUsedPileCount());
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
