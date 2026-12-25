package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

/** Dagobah: Cave */
public class Card_4_158_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yoda", "4_2"); // Yoda
                    put("luke", "1_19"); // Luke Skywalker
                    put("clearing", "4_85"); // Dagobah: Bog Clearing
                }},
                new HashMap<>() {{
                    put("cave", "4_158"); // Dagobah: Cave
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DagobahCaveStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("cave").getBlueprint();

        assertEquals("Dagobah: Cave", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.UNDERGROUND);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(2, card.getIconCount(Icon.DARK_FORCE));
    }

    @Test
    public void DagobahCaveCancelsYourForceIconsHereIfOpponentHasPresence() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cave"));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("cave")));
        scn.MoveCardsToLocation(scn.GetDSCard("cave"), scn.GetLSCard("luke"));
        assertEquals(0, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetDSCard("cave"), VirtualTableScenario.DS), scn.epsilon);
    }

    /** Yoda is at the Cave (on Dagobah) or at Chasm Walkway in Light Side's control phase. */
    private VirtualTableScenario GetYoda(boolean onDagobah) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cave"));
        scn.MoveCardsToLocation(onDagobah ? scn.GetDSCard("cave") : scn.GetLSStartingLocation(), scn.GetLSCard("yoda"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }
    @Test
    public void DagobahCaveMakesLightSideLoseOneForceDuringControlPhaseIfYodaNotOnDagobah() {
        var scn = GetYoda(false);
        int lost = scn.GetLSLostPileCount();
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponsesUntil("Force to lose");
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetLSLostPileCount());
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertEquals(lost + 1, scn.GetLSLostPileCount());
    }
    @Test
    public void DagobahCaveDoesNotMakeLightSideLoseForceWhileYodaIsOnDagobahOrNotOnTable() {
        var scn = GetYoda(true);
        int lost = scn.GetLSLostPileCount();
        assertFalse(scn.LSCardActionAvailable(scn.GetDSCard("cave"), "Lose 1 Force"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(lost, scn.GetLSLostPileCount());
    }
}
