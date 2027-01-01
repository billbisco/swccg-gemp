package com.gempukku.swccgo.cards.set1.dark;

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

/** Tusken Raider */
public class Card_1_196_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("t2", "1_196"); // Tusken Raider
                    put("t3", "1_196"); // Tusken Raider
                    put("t4", "1_196"); // Tusken Raider
                    put("card", "1_196"); // Tusken Raider
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TuskenRaiderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Tusken Raider", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    @Test
    public void TuskenRaiderIsPowerPlusOneWithAnotherNonUniqueTuskenRaider() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("card"));
        assertEquals(1, scn.GetPower(scn.GetDSCard("card")));
        scn.MoveCardsToLocation(site, scn.GetDSCard("t2"));
        assertEquals(2, scn.GetPower(scn.GetDSCard("card")));
    }

    /** Four of them: 4 x 2, and +2 in total, not +2 for each. */
    @Test
    public void TuskenRaiderFourAddTwoToYourTotalPower() {
        for (int raiders : new int[]{3, 4}) {
            var scn = GetScenario();
            scn.StartGame();
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("card"), scn.GetDSCard("t2"), scn.GetDSCard("t3"));
            if (raiders == 4)
                scn.MoveCardsToLocation(site, scn.GetDSCard("t4"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(site);
            scn.PassAllResponses();
            assertEquals(raiders == 4 ? 10 : 6, scn.GetDSTotalPower());
        }
    }
}
