package com.gempukku.swccgo.cards.set2.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Krayt Dragon Bones */
public class Card_2_122_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28"); // Rebel Trooper
                    put("rescue", "5_59"); // Off The Edge
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("card", "2_122"); // Krayt Dragon Bones
                    put("vader", "1_168"); // Darth Vader
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void KraytDragonBonesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Krayt Dragon Bones", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void KraytDragonBonesUsesOneForceToDeployOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("card"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    /** The Effect is on table, Vader is in hand, and the opponent draws this destiny by targeting Han with Off The Edge. */
    private VirtualTableScenario OpponentDraws(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        scn.MoveCardsToLSHand(scn.GetLSCard("rescue"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToDSHand(scn.GetDSCard("vader"));
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(3), scn.GetDSFiller(4));
        scn.PrepareLSDestiny(destiny);
        _hand = scn.GetDSHandCount();
        _force = scn.GetDSForcePileCount();
        _lost = scn.GetDSLostPileCount();
        scn.LSPlayCard(scn.GetLSCard("rescue"));
        scn.LSChooseCard(scn.GetLSCard("han"));
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().contains("Optional responses"); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    private int _hand;
    private int _force;
    private int _lost;

    @Test
    public void KraytDragonBonesDestinyZeroPutsTopUsedCardInHand() {
        var scn = OpponentDraws(0);
        assertInHand(scn.GetDSFiller(2));
        assertInZone(Zone.USED_PILE, scn.GetDSFiller(1));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("card"));
    }

    @Test
    public void KraytDragonBonesDestinyOneMakesYouLoseOneForce() {
        var scn = OpponentDraws(1);
        assertTrue(scn.AwaitingDSForceLossPayment());
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertEquals(_lost + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void KraytDragonBonesDestinyTwoMakesYouActivateOneForce() {
        var scn = OpponentDraws(2);
        assertEquals(_force + 1, scn.GetDSForcePileCount());
        assertEquals(_hand, scn.GetDSHandCount());
    }

    @Test
    public void KraytDragonBonesDestinyThreeMakesThisEffectLost() {
        var scn = OpponentDraws(3);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void KraytDragonBonesDestinyFourRetrievesTopLostCard() {
        var scn = OpponentDraws(4);
        assertInZone(Zone.USED_PILE, scn.GetDSFiller(4));
        assertInZone(Zone.LOST_PILE, scn.GetDSFiller(3));
        assertEquals(_lost - 1, scn.GetDSLostPileCount());
    }

    @Test
    public void KraytDragonBonesDestinyFiveDeploysACharacterFromHandForFree() {
        var scn = OpponentDraws(5);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        assertEquals(_force, scn.GetDSForcePileCount());
    }

    @Test
    public void KraytDragonBonesDestinySixDoesNothing() {
        var scn = OpponentDraws(6);
        assertEquals(_hand, scn.GetDSHandCount());
        assertEquals(_force, scn.GetDSForcePileCount());
        assertEquals(_lost, scn.GetDSLostPileCount());
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("card"));
    }

    @Test
    public void KraytDragonBonesDoesNotRespondToYourOwnDestinyDraw() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("tarkin"), scn.GetDSFiller(1), scn.GetLSCard("trooper"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.PrepareDSDestiny(3);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(true);
        assertEquals(3, scn.GetDSTotalDestiny());
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("card"));
    }
}
