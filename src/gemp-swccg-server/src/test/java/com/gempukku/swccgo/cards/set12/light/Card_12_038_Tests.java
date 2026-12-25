package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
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
import static org.junit.Assert.assertTrue;

public class Card_12_038_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "12_38");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("plains", "12_170");
                    put("vader", "1_168");
                    put("saber", "1_324");
                }},
                20, 20,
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
    public void AVergenceInTheForceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("A Vergence In The Force", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
            add(Icon.CORUSCANT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Vader drains at the Battle Plains, adding 1 with his lightsaber if asked. */
    private VirtualTableScenario Drain(boolean three) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetDSCard("vader"));
        if (three)
            scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSCard("plains"));
        scn.LSPass();
        if (three)
            scn.DSUseCardAction(scn.GetDSCard("saber"));
        scn.PassAllResponses();
        assertEquals(three ? 3 : 2, scn.GetForceDrainTotal());
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            while (scn.GetCurrentDecision().getText().contains("ptional response") && !(scn.GetDecidingPlayer().equals(scn.LS) && scn.LSAnyActionsAvailable()))
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn;
    }

    @Test
    public void AVergenceInTheForceDeploysOnOpponentsLocationAfterLosingMoreThanTwoForceToForceDrain() {
        var scn = Drain(true);
        scn.LSDeployCard(scn.GetLSCard("card"));
        if (scn.LSHasCardChoiceAvailable(scn.GetDSCard("plains"))) {
            assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
            scn.LSChooseCard(scn.GetDSCard("plains"));
        }
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("plains"), scn.GetLSCard("card")));
    }

    @Test
    public void AVergenceInTheForceMayNotDeployAfterLosingTwoForce() {
        var scn = Drain(false);
        assertInHand(scn.GetLSCard("card"));
        scn.LSExpectDecision("Choose Control action");
    }

    @Test
    public void AVergenceInTheForceLimitsForceDrainsHereToOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("plains"), scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSCard("plains"));
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose Control action");
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void AVergenceInTheForceMayBePlacedInUsedPileToDrawTwoCards() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.AttachCardsTo(scn.GetDSCard("plains"), scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        int hand = scn.GetLSHandCount();
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
        assertEquals(hand + 2, scn.GetLSHandCount());
    }
}
