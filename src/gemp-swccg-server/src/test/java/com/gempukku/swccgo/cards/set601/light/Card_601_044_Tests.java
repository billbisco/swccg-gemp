package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

/** Flash Of Insight */
public class Card_601_044_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "601_44"); // Flash Of Insight
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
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
    public void FlashOfInsightStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Flash Of Insight", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
            add(Icon.LEGACY_BLOCK_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void FlashOfInsightRevealsTopCardOfReserveDeckAndIsPlacedInUsedPileToRetrieveOneForce() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        assertFalse(scn.gameState().isTopCardOfReserveDeckRevealed(VirtualTableScenario.LS));
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(card);
        scn.PassAllResponses();
        assertTrue(scn.gameState().isTopCardOfReserveDeckRevealed(VirtualTableScenario.LS));
        scn.MoveCardsToTopOfLSLostPile(luke);
        scn.SkipToPhase(Phase.DRAW);
        scn.LSUseCardAction(card, "Used Pile");
        scn.PassAllResponses();
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertTrue(scn.GetLSUsedPile().contains(card));
        assertTrue(scn.GetLSUsedPile().contains(luke));
    }

    @Test
    public void FlashOfInsightIsPlacedInUsedPileAtEndOfDrawPhaseAndRetrievalMayBeDeclined() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(card);
        scn.MoveCardsToTopOfLSLostPile(luke);
        scn.SkipToLSTurn(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertFalse(card.getZone().isInPlay());
        assertInZone(Zone.TOP_OF_LOST_PILE, luke);
    }
}
