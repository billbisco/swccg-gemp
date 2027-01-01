package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Hidden Base (as printed) */
public class Card_7_136o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kessel", "1_126"); // Kessel
                    put("xwing", "1_146"); // X-wing
                    put("luke", "1_19"); // Luke Skywalker
                    put("card", "7_136o"); // Hidden Base
                }},
                new HashMap<>() {{

                }},
                20, 20,
                HIDDEN_BASE,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void HiddenBaseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Hidden Base", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    /** Light Side starts with Rendezvous Point and Dantooine as the 'Hidden Base' indicator. */
    private static final StartingSetup HIDDEN_BASE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                    put("rendezvous", "7_123"); // Rendezvous Point
                    put("indicator", "1_122"); // Dantooine
                }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChooseCard(scn.GetLSCard("indicator"));
        }
    };

    @Test
    public void HiddenBaseStartsWithRendezvousPointAndFaceDownPlanetSystem() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("rendezvous"));
        assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), scn.GetLSCard("indicator")));
    }

    @Test
    public void HiddenBaseDeploysOneSystemFromReserveDeckDuringEachOfYourDeployPhases() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("kessel"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Deploy");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("kessel"));
    }

    @Test
    public void HiddenBaseOpponentLosesNoMoreThanOneForceFromYourForceDrainAtSystem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("xwing"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int life = scn.GetDSLifeForceRemaining();
        scn.LSForceDrainAt(scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(life - 1, scn.GetDSLifeForceRemaining());
        assertFalse(scn.AwaitingDSForceLossPayment());
    }
}
