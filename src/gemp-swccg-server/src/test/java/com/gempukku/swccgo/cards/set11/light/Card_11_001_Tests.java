package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.cards.ResponseSteps;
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
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/** Caldera Righim */
public class Card_11_001_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("gw", "4_77"); // Great Warrior
                    put("card", "11_1"); // Caldera Righim
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("motti", "1_164"); // Admiral Motti
                    put("emperor", "9_109"); // Emperor Palpatine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CalderaRighimStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Caldera Righim", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    private VirtualTableScenario GetBattlePhase(String... dark) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("luke"));
        for (String name : dark)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(name));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.EnsureLSForcePile(4);
        return scn;
    }

    /** Vader (6) alone may initiate; with the Emperor (7) the total is 13, not less than 8. */
    @Test
    public void CalderaRighimOpponentNeedsTotalAbilityLessThanEightToInitiateHere() {
        var low = GetBattlePhase("vader");
        assertTrue(low.DSCanInitiateBattle(low.GetDSStartingLocation()));
        var high = GetBattlePhase("vader", "emperor");
        assertFalse(high.DSCanInitiateBattle(high.GetDSStartingLocation()));
    }

    @Test
    public void CalderaRighimDoesNotLimitYou() {
        var scn = GetBattlePhase("vader");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("emperor"));
        scn.SkipToLSTurn(Phase.BATTLE);
        assertTrue(scn.LSCanInitiateBattle(scn.GetDSStartingLocation()));
    }

    @Test
    public void CalderaRighimBothPlayersMayDrawUpToTwoCardsWhenABattleIsInitiatedHere() {
        var scn = GetBattlePhase("vader");
        int dark = scn.GetDSHandCount(), light = scn.GetLSHandCount();
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        ResponseSteps.passUntilOffered(scn, scn.GetLSCard("card"));
        String first = scn.GetDecidingPlayer();
        scn.PlayerDecided(first, "0");
        scn.PlayerDecided(first, "2");
        ResponseSteps.passUntilOffered(scn, scn.GetLSCard("card"));
        String second = scn.GetDecidingPlayer();
        assertNotEquals(first, second);
        scn.PlayerDecided(second, "0");
        scn.PlayerDecided(second, "1");
        assertFalse(ResponseSteps.isOfferedInResponses(scn, scn.GetLSCard("card")));
        assertEquals(3, scn.GetDSHandCount() - dark + scn.GetLSHandCount() - light);
    }
}
