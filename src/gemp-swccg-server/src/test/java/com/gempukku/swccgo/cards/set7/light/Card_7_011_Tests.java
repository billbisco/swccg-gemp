package com.gempukku.swccgo.cards.set7.light;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gospic", "7_11");
                    put("red1", "1_144");
                    put("jungle", "1_137");
                    put("warRoom", "1_139");
                    put("yavin", "1_135");
                    put("dantooine", "1_122");
                    put("tech", "2_19");
                    put("attackRun", "2_42");
                    put("planners", "1_60");
                    put("xwing1", "1_146");
                    put("xwing2", "1_146");
                }},
                new HashMap<>() {{
                    put("alter", "1_234");
                    put("vader", "1_168");
                    put("custom", "1_306");
                    put("pilot", "1_180");
                }}
        );
    }

    @Test
    public void ColonelFeynGospicStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("gospic").getBlueprint();

        assertEquals("Colonel Feyn Gospic", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ColonelFeynGospicAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var gospic = scn.GetLSCard("gospic");
        var red1 = scn.GetLSCard("red1");
        var dantooine = scn.GetLSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, red1);
        scn.BoardAsPilot(red1, gospic);
        assertEquals(3 + 2, scn.GetPower(red1));
    }

    @Test
    public void ColonelFeynGospicIsPowerPlusTwoOnYavin4Only() {
        var scn = GetScenario();
        var gospic = scn.GetLSCard("gospic");
        var jungle = scn.GetLSCard("jungle");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(dsSite, gospic);
        assertEquals(2, scn.GetPower(gospic));
        scn.MoveCardsToLocation(jungle, gospic);
        assertEquals(2 + 2, scn.GetPower(gospic));
    }

    @Test
    public void ColonelFeynGospicDoublesRebelTechBonusToAttackRunAtMassassiWarRoom() {
        var scn = GetScenario();
        var gospic = scn.GetLSCard("gospic");
        var jungle = scn.GetLSCard("jungle");
        var warRoom = scn.GetLSCard("warRoom");
        var tech = scn.GetLSCard("tech");
        var attackRun = scn.GetLSCard("attackRun");

        scn.StartGame();
        //test1: Rebel Tech alone adds 1
        //test2: 2 with Gospic at the war room
        //test3: 1 when he is on Yavin 4 elsewhere
        scn.MoveLocationToTable(warRoom);
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(warRoom, tech);
        scn.MoveCardsToLSSideOfTable(attackRun);
        assertEquals(1, scn.game().getModifiersQuerying().getEpicEventCalculationTotal(scn.gameState(), attackRun, 0), scn.epsilon); //test1
        scn.MoveCardsToLocation(warRoom, gospic);
        assertEquals(2, scn.game().getModifiersQuerying().getEpicEventCalculationTotal(scn.gameState(), attackRun, 0), scn.epsilon); //test2
        scn.MoveCardsToLocation(jungle, gospic);
        assertEquals(1, scn.game().getModifiersQuerying().getEpicEventCalculationTotal(scn.gameState(), attackRun, 0), scn.epsilon); //test3
    }

    @Test
    public void ColonelFeynGospicMakesRebelPlannersApplyToEverySystemWhilePresentWithIt() {
        var scn = GetScenario();
        var gospic = scn.GetLSCard("gospic");
        var warRoom = scn.GetLSCard("warRoom");
        var yavin = scn.GetLSCard("yavin");
        var dantooine = scn.GetLSCard("dantooine");
        var planners = scn.GetLSCard("planners");
        var xwing1 = scn.GetLSCard("xwing1");
        var xwing2 = scn.GetLSCard("xwing2");
        var custom = scn.GetDSCard("custom");
        var pilot = scn.GetDSCard("pilot");

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(dantooine);
        scn.AttachCardsTo(warRoom, planners);
        scn.MoveCardsToLocation(warRoom, gospic);
        scn.MoveCardsToLocation(dantooine, xwing1, xwing2, custom);
        scn.BoardAsPilot(custom, pilot);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dantooine);
        assertEquals(3 + 3 + 2, scn.GetLSTotalPower());
    }

    @Test
    public void ColonelFeynGospicLeavesRebelPlannersAtItsRelatedSystemWhenNotPresentWithIt() {
        var scn = GetScenario();
        var gospic = scn.GetLSCard("gospic");
        var jungle = scn.GetLSCard("jungle");
        var warRoom = scn.GetLSCard("warRoom");
        var yavin = scn.GetLSCard("yavin");
        var dantooine = scn.GetLSCard("dantooine");
        var planners = scn.GetLSCard("planners");
        var xwing1 = scn.GetLSCard("xwing1");
        var xwing2 = scn.GetLSCard("xwing2");
        var custom = scn.GetDSCard("custom");
        var pilot = scn.GetDSCard("pilot");

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveLocationToTable(jungle);
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(dantooine);
        scn.AttachCardsTo(warRoom, planners);
        scn.MoveCardsToLocation(jungle, gospic);
        scn.MoveCardsToLocation(dantooine, xwing1, xwing2, custom);
        scn.BoardAsPilot(custom, pilot);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dantooine);
        assertEquals(3 + 3, scn.GetLSTotalPower());
    }

    @Test
    public void ColonelFeynGospicMakesRebelPlannersImmuneToAlterWhilePresentWithIt() {
        var scn = GetScenario();
        var gospic = scn.GetLSCard("gospic");
        var jungle = scn.GetLSCard("jungle");
        var warRoom = scn.GetLSCard("warRoom");
        var planners = scn.GetLSCard("planners");
        var alter = scn.GetDSCard("alter");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveLocationToTable(jungle);
        scn.AttachCardsTo(warRoom, planners);
        scn.MoveCardsToLocation(warRoom, gospic);
        scn.MoveCardsToLocation(dsSite, vader);
        scn.MoveCardsToDSHand(alter);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(alter));
        scn.MoveCardsToLocation(jungle, gospic);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(alter));
    }
}
