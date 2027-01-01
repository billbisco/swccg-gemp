package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_1_190_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("saber", "1_155");
                    put("obiwan", "108_4");
                }},
                new HashMap<>() {{
                    put("ponda", "1_190");
                    put("evazan", "1_172");
                    put("destroyer", "1_302");
                    put("tatooine", "1_289");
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
    public void PondaBabaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ponda").getBlueprint();

        assertEquals("Ponda Baba", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
        assertEquals(Species.AQUALISH, card.getSpecies());
    }

    private int PowerInBattle(boolean withEvazan, String opponent, boolean armed) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("ponda"), scn.GetLSCard(opponent));
        if (withEvazan) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("evazan"));
        }
        if (armed) {
            scn.AttachCardsTo(scn.GetLSCard(opponent), scn.GetLSCard("saber"));
        }
        assertEquals(2, scn.GetPower(scn.GetDSCard("ponda")));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn.GetPower(scn.GetDSCard("ponda"));
    }

    @Test
    public void PondaBabaPowerPlusThreeWhenBattlingAtSameSiteAsDrEvazanUnlessOpponentHasLightsaberPresent() {
        //test1: with Dr. Evazan; test2: without; test3: lightsaber card; test4: permanent lightsaber
        assertEquals(5, PowerInBattle(true, "luke", false)); //test1
        assertEquals(2, PowerInBattle(false, "luke", false)); //test2
        assertEquals(2, PowerInBattle(true, "luke", true)); //test3
        assertEquals(2, PowerInBattle(true, "obiwan", false)); //test4
    }

    @Test
    public void PondaBabaAddsTwoToPowerOfAnythingPiloted() {
        var scn = GetScenario();
        var ponda = scn.GetDSCard("ponda");
        var destroyer = scn.GetDSCard("destroyer");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, destroyer);
        scn.BoardAsPilot(destroyer, ponda);
        assertEquals(10, scn.GetPower(destroyer));
    }
}
