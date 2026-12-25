package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_14_029_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ric", "14_29");
                    put("bravo2", "14_54");
                    put("fighter", "14_58");
                    put("xwing", "1_146");
                    put("bravo3", "14_55");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void RicOlieBravoLeaderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ric").getBlueprint();

        assertEquals("Ric Olie, Bravo Leader", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.REPUBLIC);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.BRAVO_SQUADRON);
        }});
    }

    /** Ric pilots Bravo 2 in a battle together with the other starfighter. */
    private VirtualTableScenario BattleBeside(String other) {
        var scn = GetScenario();
        var ric = scn.GetLSCard("ric");
        var bravo2 = scn.GetLSCard("bravo2");
        var tie = scn.GetDSCard("tie");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, bravo2, scn.GetLSCard(other), tie);
        scn.BoardAsPilot(bravo2, ric);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        return scn;
    }

    @Test
    public void RicOlieBravoLeaderAddsThreeToPowerOfAnythingHePilots() {
        var scn = BattleBeside("xwing");
        assertEquals(5, scn.GetPower(scn.GetLSCard("bravo2")));
    }

    @Test
    public void RicOlieBravoLeaderAddsTwoBattleDestinyWithTwoPilotedBravoSquadronStarfighters() {
        assertEquals(3, BattleBeside("fighter").GetLSBattleDestinyCount());
    }

    @Test
    public void RicOlieBravoLeaderAddsNoBattleDestinyWhenSecondStarfighterIsNotBravoSquadronOrNotPiloted() {
        assertEquals(1, BattleBeside("xwing").GetLSBattleDestinyCount());
        assertEquals(0, BattleBeside("bravo3").GetLSBattleDestinyCount());
    }
}
