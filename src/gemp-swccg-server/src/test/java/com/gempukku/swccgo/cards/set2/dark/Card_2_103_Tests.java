package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_2_103_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("reserve", "2_103");
                    put("reserve2", "2_103");
                    put("black2", "1_299");
                    put("black3", "1_300");
                    put("black4", "2_151");
                    put("custom", "1_306");
                    put("dantooine", "1_282");
                }}
        );
    }

    @Test
    public void ReservePilotStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("reserve").getBlueprint();

        assertEquals("Reserve Pilot", card.getTitle());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLACK_SQUADRON);
        }});
    }

    @Test
    public void ReservePilotAddsPowerManeuverAndBattleDestinyWhenPilotingBlack2() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var reserve = scn.GetDSCard("reserve");
        var black2 = scn.GetDSCard("black2");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, black2, xwing);
        scn.BoardAsPilot(black2, reserve);
        assertEquals(1 + 1, scn.GetPower(black2));
        assertEquals(4 + 1, scn.GetManeuver(black2));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dantooine);
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void ReservePilotAddsManeuverToBlack3AndBlack4() {
        var scn = GetScenario();
        var reserve = scn.GetDSCard("reserve");
        var reserve2 = scn.GetDSCard("reserve2");
        var black3 = scn.GetDSCard("black3");
        var black4 = scn.GetDSCard("black4");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, black3, black4);
        scn.BoardAsPilot(black3, reserve);
        assertEquals(1 + 1, scn.GetPower(black3));
        assertEquals(3 + 1, scn.GetManeuver(black3));
        scn.BoardAsPilot(black4, reserve2);
        assertEquals(3 + 1, scn.GetManeuver(black4));
    }

    @Test
    public void ReservePilotAddsOnlyPowerToAnotherStarship() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var reserve = scn.GetDSCard("reserve");
        var custom = scn.GetDSCard("custom");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, custom, xwing);
        scn.BoardAsPilot(custom, reserve);
        assertEquals(2 + 1, scn.GetPower(custom));
        assertEquals(3, scn.GetManeuver(custom));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dantooine);
        assertEquals(0, scn.GetDSBattleDestinyCount());
    }
}
