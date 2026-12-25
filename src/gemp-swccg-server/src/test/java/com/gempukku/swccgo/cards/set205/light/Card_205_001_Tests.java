package com.gempukku.swccgo.cards.set205.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_205_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wedge", "205_1");
                    put("rogue3", "3_68");
                    put("speeder", "3_69");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("juno", "601_89");
                    put("galen", "601_81");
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
    public void CommanderWedgeAntillesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wedge").getBlueprint();

        assertEquals("Commander Wedge Antilles", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_5);
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
            add(Keyword.LEADER);
            add(Keyword.ROGUE_SQUADRON);
        }});
    }

    @Test
    public void CommanderWedgeAntillesEnhancesRogue3WhilePilotingIt() {
        var scn = GetScenario();
        var wedge = scn.GetLSCard("wedge");
        var rogue3 = scn.GetLSCard("rogue3");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, rogue3);
        scn.BoardAsPilot(rogue3, wedge);
        assertEquals(6, scn.GetPower(rogue3));
        assertEquals(6, scn.GetManeuver(rogue3));
        assertEquals(2, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), dsSite, scn.LS), scn.epsilon);
    }

    @Test
    public void CommanderWedgeAntillesAddsNothingToForceDrainsWhilePilotingAnotherSpeeder() {
        var scn = GetScenario();
        var wedge = scn.GetLSCard("wedge");
        var speeder = scn.GetLSCard("speeder");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, speeder);
        scn.BoardAsPilot(speeder, wedge);
        assertEquals(4, scn.GetManeuver(speeder));
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), dsSite, scn.LS), scn.epsilon);
    }

    @Test
    public void CommanderWedgeAntillesDrawsOneBattleDestinyAndMayCancelOpponentsSecondWhilePilotingAT47() {
        var scn = GetScenario();
        var wedge = scn.GetLSCard("wedge");
        var speeder = scn.GetLSCard("speeder");
        var juno = scn.GetDSCard("juno");
        var galen = scn.GetDSCard("galen");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, speeder, juno, galen);
        scn.BoardAsPilot(speeder, wedge);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(1, scn.GetLSBattleDestinyCount());
        assertEquals(2, scn.GetDSBattleDestinyCount());
        scn.PrepareDSDestiny(4);
        scn.PrepareDSDestiny(2);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        for (int draw = 1; draw <= 2; draw++) {
            scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
            scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
            scn.DSPass();
            if (draw == 1)
                scn.PassDestinyDrawResponses();
        }
        scn.LSUseCardAction(wedge, "Cancel opponent's destiny");
        scn.PassAllResponses();
        assertEquals(2, scn.GetDSTotalDestiny());
    }
}
