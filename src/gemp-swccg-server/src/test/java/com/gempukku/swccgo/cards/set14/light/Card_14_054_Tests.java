package com.gempukku.swccgo.cards.set14.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

/** Bravo 2 */
public class Card_14_054_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("naboo", "12_78"); // Naboo (Light)
                    put("kessel", "1_126"); // Kessel
                    put("dolphe", "14_20"); // Officer Dolphe
                    put("luke", "1_19"); // Luke Skywalker
                    put("ric", "14_29"); // Ric Olie, Bravo Leader
                    put("card", "14_54"); // Bravo 2
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void Bravo2StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Bravo 2", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getManeuver(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getHyperspeed(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.NAV_COMPUTER);
            add(Icon.REPUBLIC);
            add(Icon.STARSHIP);
            add(Icon.THEED_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BRAVO_SQUADRON);
        }});
    }

    /** The Force needed to deploy it to this system together with Luke. */
    private int Cost(String system) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard(system));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.LSChooseCard(scn.GetLSCard(system));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard(system), scn.GetLSCard("card"));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void Bravo2DeploysForOneLessToNaboo() {
        assertEquals(Cost("kessel") - 1, Cost("naboo"));
    }

    @Test
    public void Bravo2IsImmuneToAttritionWithDolpheAndAddsForfeitToBravoPilotsAtNaboo() {
        for (String system : new String[] {"naboo", "kessel"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard(system));
            var card = scn.GetLSCard("card");
            scn.MoveCardsToLocation(scn.GetLSCard(system), card);
            scn.BoardAsPilot(card, scn.GetLSCard("dolphe"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card), VirtualTableScenario.epsilon);
            assertEquals(system.equals("naboo") ? 4 + 2 : 4, scn.GetForfeit(scn.GetLSCard("dolphe")));
            var other = GetScenario();
            other.StartGame();
            other.MoveLocationToTable(other.GetLSCard(system));
            other.MoveCardsToLocation(other.GetLSCard(system), other.GetLSCard("card"));
            other.BoardAsPilot(other.GetLSCard("card"), other.GetLSCard("luke"));
            other.SkipToPhase(Phase.CONTROL);
            assertEquals(0, other.game().getModifiersQuerying().getImmunityToAttritionLessThan(other.gameState(), other.GetLSCard("card")), VirtualTableScenario.epsilon);
            // Whoever pilots a Bravo Squadron starfighter is a Bravo Squadron pilot
            assertEquals(system.equals("naboo") ? 7 + 2 : 7, other.GetForfeit(other.GetLSCard("luke")));
        }
    }
}
