package com.gempukku.swccgo.cards.set8.light;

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
import static org.junit.Assert.assertTrue;

/** Graak */
public class Card_8_016_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("forest", "8_74"); // Endor: Great Forest
                    put("luke", "1_19"); // Luke Skywalker
                    put("card", "8_16"); // Graak
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void GraakStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Graak", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(0, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    @Test
    public void GraakIsPowerAndForfeitPlusOneForEachLightSideIconAtAnEndorSite() {
        var scn = GetScenario();
        scn.StartGame();
        var ewok = scn.GetLSCard("card");
        var forest = scn.GetLSCard("forest");
        scn.MoveLocationToTable(forest);
        int icons = scn.GetLSIconsOnLocation(forest);
        assertTrue(icons > 0);
        scn.MoveCardsToLocation(forest, ewok);
        assertEquals(icons, scn.GetPower(ewok));
        assertEquals(1 + icons, scn.GetForfeit(ewok));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ewok);
        assertEquals(0, scn.GetPower(ewok));
        assertEquals(1, scn.GetForfeit(ewok));
    }

    @Test
    public void GraakDeploysOnlyOnEndor() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("forest")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
    }

    @Test
    public void GraakOpponentLosesForceDrainForceFromReserveDeck() {
        for (boolean graak : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            var forest = scn.GetLSCard("forest");
            scn.MoveLocationToTable(forest);
            scn.MoveCardsToLocation(forest, scn.GetLSCard("luke"));
            if (graak)
                scn.MoveCardsToLocation(forest, scn.GetLSCard("card"));
            scn.MoveCardsToDSHand(scn.GetDSCard("vader"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureDSForcePile(2);
            scn.LSForceDrainAt(forest);
            scn.PassAllResponses();
            assertTrue(scn.AwaitingDSForceLossPayment());
            assertEquals(!graak, scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        }
    }
}
