package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Flash Of Insight */
public class Card_4_023_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("flashOfInsight", "4_23");
                    put("slug", "4_6"); // Space Slug
                    put("bigone", "4_82"); // Big One
                    put("luke", "1_19"); // Luke Skywalker
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{ }},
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
        var card = scn.GetLSCard("flashOfInsight").getBlueprint();
        
        assertEquals("Flash Of Insight", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void FlashOfInsightDrawsTopCardOfReserveDeckForThreeForce() {
        var scn = GetScenario();
        var flashOfInsight = scn.GetLSCard("flashOfInsight");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(flashOfInsight);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(7);
        scn.MoveCardsToTopOfLSReserveDeck(luke);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(flashOfInsight);
        scn.PassAllResponses();
        assertInHand(luke);
        assertEquals(force - 3, scn.GetLSForcePileCount());
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(flashOfInsight));
    }

    @Test
    public void FlashOfInsightNeedsThreeForce() {
        var scn = GetScenario();
        var flashOfInsight = scn.GetLSCard("flashOfInsight");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(flashOfInsight);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(flashOfInsight));
    }

    @Test
    public void FlashOfInsightMayDeployADrawnSpaceCreatureForFree() {
        var scn = GetScenario();
        var flashOfInsight = scn.GetLSCard("flashOfInsight");
        var slug = scn.GetLSCard("slug");
        var bigone = scn.GetLSCard("bigone");
        var tatooine = scn.GetLSCard("tatooine");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(flashOfInsight);
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(bigone);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.MoveCardsToTopOfLSReserveDeck(slug);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(flashOfInsight);
        scn.PassAllResponses();
        scn.LSExpectDecision("for free?");
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertAtLocation(bigone, slug);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }
}
