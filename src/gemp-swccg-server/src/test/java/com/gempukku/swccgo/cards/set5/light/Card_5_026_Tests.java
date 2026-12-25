package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Hindsight */
public class Card_5_026_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_26"); // Hindsight
                    put("threepio", "1_5"); // C-3PO (See-Threepio)
                    put("luke", "1_19"); // Luke Skywalker
                    put("chewie", "2_3"); // Chewbacca
                    put("professor", "4_40"); // The Professor
                    put("savrip", "1_55"); // Mantellian Savrip
                    put("eyes", "1_50"); // Eyes In The Dark
                    put("mad", "5_27"); // Hopping Mad
                    put("siesta", "1_51"); // Jawa Siesta
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("alter", "1_234"); // Alter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HindsightStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Hindsight", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void HindsightDeploysOnC3POOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("threepio"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertEquals(1, scn.LSGetCardChoiceCount());
        scn.LSChooseCard(scn.GetLSCard("threepio"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("threepio"), scn.GetLSCard("card")));
    }

    private VirtualTableScenario GetDrawPhase(boolean wookiee, boolean yourTurn) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("threepio"));
        scn.MoveCardsToLocation(wookiee ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), scn.GetLSCard("chewie"));
        scn.AttachCardsTo(scn.GetLSCard("threepio"), scn.GetLSCard("card"));
        if (yourTurn) scn.SkipToLSTurn();
        scn.MoveCardsToTopOfOwnUsedPile(scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DRAW);
        if (!yourTurn) scn.DSPass();
        return scn;
    }

    @Test
    public void HindsightExaminesUsedPileOnceDuringEachDrawPhase() {
        for (boolean yourTurn : new boolean[]{true, false}) {
            var scn = GetDrawPhase(false, yourTurn);
            int used = scn.GetLSUsedPileCount();
            scn.LSUseCardAction(scn.GetLSCard("card"), "Examine Used Pile");
            scn.PassAllResponses();
            assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke")));
            scn.LSDismissRevealedCards();
            scn.PassAllResponses();
            assertEquals(used, scn.GetLSUsedPileCount());
            scn.DSPass();
            assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        }
    }

    @Test
    public void HindsightMayNotExamineUsedPileWhileC3POPresentWithWookiee() {
        assertFalse(GetDrawPhase(true, true).LSCardActionAvailable(GetDrawPhase(true, true).GetLSCard("card")));
    }

    @Test
    public void HindsightMakesFourEffectsAndItselfImmuneToAlter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("threepio"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("threepio"), scn.GetLSCard("card"), scn.GetLSCard("mad"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("professor"), scn.GetLSCard("savrip"), scn.GetLSCard("eyes"), scn.GetLSCard("siesta"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("alter"));
        assertEquals(1, scn.DSGetCardChoiceCount());
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("siesta")));
    }
}
