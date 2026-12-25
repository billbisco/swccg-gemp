package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Strike Planning */
public class Card_9_041_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_41"); // Strike Planning
                    put("mothma", "8_22"); // Mon Mothma
                    put("dodonna", "1_10"); // General Dodonna
                    put("madine", "8_14"); // General Crix Madine
                    put("kenobi", "209_6"); // General Kenobi
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                ENDOR_OPERATIONS,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void StrikePlanningStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Strike Planning", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void StrikePlanningTakesMonMothmaOrGeneralExceptObiWanIntoHandTwicePerGame() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var mothma = scn.GetLSCard("mothma");
        var dodonna = scn.GetLSCard("dodonna");
        var madine = scn.GetLSCard("madine");
        var kenobi = scn.GetLSCard("kenobi");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(card);
        scn.PassAllResponses();
        scn.DSPass();
        scn.MoveCardsToTopOfOwnReserveDeck(mothma, dodonna, madine, kenobi, luke);
        scn.LSUseCardAction(card, "into hand");
        scn.PassAllResponses();
        assertEquals(3, scn.LSGetSelectableCount());
        assertTrue(scn.LSHasCardChoicesAvailable(mothma, dodonna, madine));
        scn.LSChooseCard(mothma);
        scn.PassAllResponses();
        assertInHand(mothma);
        scn.DSPass();
        scn.LSUseCardAction(card, "into hand");
        scn.PassAllResponses();
        scn.LSChooseCard(dodonna);
        scn.PassAllResponses();
        assertInHand(dodonna);
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(card, "into hand"));
    }

    @Test
    public void StrikePlanningCancelsOpponentsForceGenerationAtEndorSystemUnlessEndorOperationsOnTable() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");

        var endor = scn.GetDSCard("endor");
        var objective = scn.GetDSCard("objective");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(card);
        assertEquals(2, Generation(scn, endor, VirtualTableScenario.DS), scn.epsilon);
        scn.MoveOutOfPlay(objective);
        assertEquals(0, Generation(scn, endor, VirtualTableScenario.DS), scn.epsilon);
        assertEquals(2, Generation(scn, endor, VirtualTableScenario.LS), scn.epsilon);
    }

    private static final StartingSetup ENDOR_OPERATIONS = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "8_167"); // Endor Operations
                put("endor", "8_157"); // Endor
                put("bunker", "8_160"); // Endor: Bunker
                put("platform", "8_166"); // Endor: Landing Platform
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.DSExpectDecision("On which side");
            scn.DSChoose("Left");
        }
    };

    private float Generation(VirtualTableScenario scn, PhysicalCardImpl location, String player) {
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), location, player);
    }
}
