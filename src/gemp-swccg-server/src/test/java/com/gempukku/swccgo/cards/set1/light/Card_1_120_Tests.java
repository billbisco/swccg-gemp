package com.gempukku.swccgo.cards.set1.light;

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

public class Card_1_120_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("doomed", "1_120");
                    put("r2d2", "2_14");
                    put("threepio", "1_5");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("cantina", "1_290");
                }},
                20,
                20,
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
    public void WereDoomedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("doomed").getBlueprint();

        assertEquals("We're Doomed", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private int LostToForceDrain(int icons, String droid) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("doomed"));
        if (droid != null) {
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(droid));
        }
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        var site = icons == 2 ? scn.GetDSCard("cantina") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(12));
        assertTrue(scn.GetLSLifeForceRemaining() < 15);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("doomed"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("doomed"));
        int lost = scn.GetLSLostPileCount();
        scn.DSForceDrainAt(site);
        scn.PassAllResponses();
        while (scn.LSDecisionAvailable("Force to lose")) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void WereDoomedCutsForceLossInHalfRoundedUp() {
        //test1: 2 becomes 1; test2: 1 stays 1
        assertEquals(1, LostToForceDrain(2, null)); //test1
        assertEquals(1, LostToForceDrain(1, null)); //test2
    }

    @Test
    public void WereDoomedCutsForceLossInHalfRoundedDownIfR2D2OrC3POOnTable() {
        //test1: 2 becomes 1; test2: 1 becomes 0
        assertEquals(1, LostToForceDrain(2, "r2d2")); //test1
        assertEquals(0, LostToForceDrain(1, "r2d2")); //test2
        assertEquals(0, LostToForceDrain(1, "threepio")); //test2
    }

    @Test
    public void WereDoomedMayBePlayedOnlyDuringOpponentsControlPhaseWithLessThanFifteenLifeForce() {
        var scn = GetScenario();
        var doomed = scn.GetLSCard("doomed");

        //test1: too much Life Force; test2: during own control phase
        scn.StartGame();
        scn.MoveCardsToLSHand(doomed);
        assertTrue(scn.GetLSLifeForceRemaining() >= 15);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSExpectDecision("ontrol");
        assertFalse(scn.LSCardPlayAvailable(doomed)); //test1

        scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("doomed"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(12));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSExpectDecision("ontrol");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("doomed"))); //test2
    }
}
