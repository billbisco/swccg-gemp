package com.gempukku.swccgo.cards.set4.dark;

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

/** Knowledge And Defense */
public class Card_4_125_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "4_125"); // Knowledge And Defense
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void KnowledgeAndDefenseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Knowledge And Defense", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side inserts the Effect, and it is put on top of Light Side's Reserve Deck with Luke and Vader at Marketplace. */
    private void InsertAndSkipToLightSidesTurn(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.DRAW);
        int above = scn.gameState().getReserveDeck(scn.LS, false).indexOf(scn.GetDSCard("card"));
        for (int i = 0; i < above - 1; i++) scn.MoveCardsToBottomOfLSReserveDeck(scn.GetTopOfLSReserveDeck());
        scn.SkipToLSTurn();
        scn.LSActivateMaxForceAndPass();
        scn.PassAllResponses();
        scn.PassActivateActions();
        scn.SkipToPhase(Phase.BATTLE);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void KnowledgeAndDefenseIsLostWhenItReachesTopAndOpponentMayNotInitiateBattlesForRemainderOfTurn() {
        var scn = GetScenario();
        scn.StartGame();
        InsertAndSkipToLightSidesTurn(scn);
        assertFalse(scn.LSCanInitiateBattle(scn.GetDSStartingLocation()));
    }

    @Test
    public void KnowledgeAndDefenseLetsOwnerInitiateBattleOnNextTurnAndOpponentOnTurnAfterThat() {
        var scn = GetScenario();
        scn.StartGame();
        InsertAndSkipToLightSidesTurn(scn);
        scn.SkipToDSTurn(Phase.BATTLE);
        assertTrue(scn.DSCanInitiateBattle(scn.GetDSStartingLocation()));
        scn.SkipToLSTurn(Phase.BATTLE);
        assertTrue(scn.LSCanInitiateBattle(scn.GetDSStartingLocation()));
    }
}
