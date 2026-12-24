package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

public class Card_12_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("madakor", "12_1");
                    put("radiant", "12_92");
                    put("corvette", "1_140");
                    put("xwing", "1_146");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("devastator", "1_302");
                    put("vader", "1_168");
                    put("tie", "1_304");
                }},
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
    public void CaptainMadakorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("madakor").getBlueprint();

        assertEquals("Captain Madakor", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
            add(Icon.CORUSCANT);
            add(Icon.REPUBLIC);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.CAPTAIN);
        }});
    }

    /** Dark Side's battle destiny limit at Tatooine against Madakor's starship. */
    private int BattleDestinyLimit(String starship, boolean otherStarship) {
        var scn = GetScenario();
        var system = scn.GetLSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetLSCard(starship), scn.GetDSCard("devastator"));
        if (otherStarship)
            scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard(starship), scn.GetLSCard("madakor"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.PassAllResponses();
        return scn.GetDSBattleDestinyLimit();
    }

    @Test
    public void CaptainMadakorLimitsOpponentToOneBattleDestinyWhenRadiantSevenIsYourOnlyStarship() {
        assertEquals(1, BattleDestinyLimit("radiant", false));
        assertEquals(Integer.MAX_VALUE, BattleDestinyLimit("radiant", true));
        assertEquals(Integer.MAX_VALUE, BattleDestinyLimit("corvette", false));
    }

    @Test
    public void CaptainMadakorAddsTwoToPowerOfAnythingShePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("corvette"));
        scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard("madakor"));
        assertEquals(7, scn.game().getModifiersQuerying().getPower(scn.gameState(), scn.GetLSCard("corvette")), scn.epsilon);
    }
}
