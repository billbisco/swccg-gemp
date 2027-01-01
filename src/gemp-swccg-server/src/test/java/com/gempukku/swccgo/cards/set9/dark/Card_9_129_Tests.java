package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_129_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("alter", "1_71");
                }},
                new HashMap<>() {{
                    put("points", "9_129");
                    put("bay", "1_291");
                    put("carida", "8_156");
                    put("executor", "4_167");
                    put("dantooine", "1_282");
                    put("trooper", "1_194");
                    put("waters", "1_227");
                }}
        );
    }

    @Test
    public void MobilizationPointsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("points").getBlueprint();

        assertEquals("Mobilization Points", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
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
    public void MobilizationPointsAddsOneAtDockingBayYouOccupyAndTwoIfYouControl() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var points = scn.GetDSCard("points");
        var bay = scn.GetDSCard("bay");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: neither
        //test2: control
        //test3: occupy only
        //test4: another site
        scn.MoveLocationToTable(bay);
        float unoccupied = scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), bay, scn.DS);
        scn.MoveCardsToDSSideOfTable(points);
        assertEquals(unoccupied, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), bay, scn.DS), scn.epsilon); //test1
        scn.MoveCardsToLocation(bay, trooper);
        assertEquals(unoccupied + 2, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), bay, scn.DS), scn.epsilon); //test2
        scn.MoveCardsToLocation(bay, luke);
        assertEquals(unoccupied + 1, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), bay, scn.DS), scn.epsilon); //test3
        float otherSite = scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), dsSite, scn.DS);
        scn.MoveCardsToLocation(dsSite, trooper);
        assertEquals(otherSite, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), dsSite, scn.DS), scn.epsilon); //test4
    }

    @Test
    public void MobilizationPointsTakesListedSystemOrExecutorOncePerGame() {
        var scn = GetScenario();
        var points = scn.GetDSCard("points");
        var carida = scn.GetDSCard("carida");
        var executor = scn.GetDSCard("executor");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        //test1: a listed system or Executor, no other system
        //test2: only once per game
        scn.MoveCardsToDSSideOfTable(points);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(carida, executor, dantooine);
        scn.DSUseCardAction(points);
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(carida, executor)); //test1
        assertEquals(2, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(executor);
        scn.PassAllResponses();
        assertInHand(executor);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(points)); //test2
    }

    @Test
    public void MobilizationPointsIsImmuneToAlter() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var alter = scn.GetLSCard("alter");
        var points = scn.GetDSCard("points");
        var waters = scn.GetDSCard("waters");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, luke);
        scn.MoveCardsToDSSideOfTable(points);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(alter));
        scn.AttachCardsTo(dsSite, waters);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(alter));
    }
}
