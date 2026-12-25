package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_076_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cocky", "1_76");
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("chewie", "2_3");
                    put("dantooine", "1_122");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tie", "1_304");
                    put("tie2", "1_304");
                    put("advanced", "1_303");
                    put("clouds", "5_174");
                    put("bespin", "5_164");
                }}
        );
    }

    @Test
    public void DontGetCockyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("cocky").getBlueprint();

        assertEquals("Don't Get Cocky", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void DontGetCockyAddsTwoBattleDestinyWhenLukeAndHanBattleTogether() {
        var scn = GetScenario();
        var cocky = scn.GetLSCard("cocky");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, vader, luke, han);
        scn.MoveCardsToLSHand(cocky);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(1, scn.GetLSBattleDestinyCount());
        scn.LSPlayCard(cocky);
        scn.PassAllResponses();
        assertEquals(1 + 2, scn.GetLSBattleDestinyCount());
        assertEquals(1, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, cocky);
    }

    @Test
    public void DontGetCockyAddsNothingWhenHanBattlesWithoutLuke() {
        var scn = GetScenario();
        var cocky = scn.GetLSCard("cocky");
        var han = scn.GetLSCard("han");
        var chewie = scn.GetLSCard("chewie");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, vader, han, chewie);
        scn.MoveCardsToLSHand(cocky);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(cocky));
    }

    @Test
    public void DontGetCockyMakesOneTieLnLostWhenOpponentInitiatesAtSystem() {
        var scn = GetScenario();
        var cocky = scn.GetLSCard("cocky");
        var dantooine = scn.GetLSCard("dantooine");
        var xwing = scn.GetLSCard("xwing");
        var tie = scn.GetDSCard("tie");
        var tie2 = scn.GetDSCard("tie2");
        var advanced = scn.GetDSCard("advanced");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, xwing, tie, tie2, advanced);
        scn.MoveCardsToLSHand(cocky);
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dantooine);
        scn.PassForceUseResponses();
        scn.LSPlayCard(cocky);
        assertTrue(scn.LSHasCardChoicesAvailable(tie, tie2));
        assertFalse(scn.LSHasCardChoiceAvailable(advanced));
        scn.LSChooseCard(tie);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, tie);
        assertAtLocation(dantooine, tie2, advanced);
    }

    @Test
    public void DontGetCockyAlsoWorksAtASector() {
        var scn = GetScenario();
        var cocky = scn.GetLSCard("cocky");
        var xwing = scn.GetLSCard("xwing");
        var tie = scn.GetDSCard("tie");
        var advanced = scn.GetDSCard("advanced");
        var clouds = scn.GetDSCard("clouds");
        var bespin = scn.GetDSCard("bespin");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(clouds);
        scn.MoveCardsToLocation(clouds, xwing, tie, advanced);
        scn.MoveCardsToLSHand(cocky);
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(clouds);
        scn.PassForceUseResponses();
        scn.LSPlayCard(cocky);
        scn.LSChooseCard(tie);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, tie);
    }

    @Test
    public void DontGetCockyLeavesTieAloneWhenYouInitiatedTheBattle() {
        var scn = GetScenario();
        var cocky = scn.GetLSCard("cocky");
        var dantooine = scn.GetLSCard("dantooine");
        var xwing = scn.GetLSCard("xwing");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, xwing, tie);
        scn.MoveCardsToLSHand(cocky);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dantooine);
        scn.PassForceUseResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(cocky));
    }
}
