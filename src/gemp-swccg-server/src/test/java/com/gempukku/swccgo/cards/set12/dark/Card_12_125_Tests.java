package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Yade M'rak */
public class Card_12_125_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("yadeMrak", "12_125");
                    put("scout", "1_305"); // TIE Scout
                    put("yavin", "1_296"); // Yavin 4
                    put("arena", "11_94"); // Podrace Arena
                    put("boonta", "11_79"); // Boonta Eve Podrace
                    put("bolt", "11_96"); // Dud Bolt's Podracer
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
    public void YadeMrakStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("yadeMrak").getBlueprint();
        
        assertEquals("Yade M'rak", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.CORELLIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GAMBLER);
            add(Keyword.SMUGGLER);
        }});
    }

    @Test
    public void YadeMrakAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var yadeMrak = scn.GetDSCard("yadeMrak");
        var scout = scn.GetDSCard("scout");
        var yavin = scn.GetDSCard("yavin");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, scout);
        int power = scn.GetPower(scout);
        scn.BoardAsPilot(scout, yadeMrak);
        assertEquals(power + 2, scn.GetPower(scout));
    }

    @Test
    public void YadeMrakTakesAJustDrawnRaceDestinyIntoHandOncePerTurn() {
        var scn = GetScenario();
        var yadeMrak = scn.GetDSCard("yadeMrak");
        var arena = scn.GetDSCard("arena");
        var boonta = scn.GetDSCard("boonta");
        var bolt = scn.GetDSCard("bolt");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(arena);
        scn.MoveCardsToLocation(arena, bolt, boonta);
        scn.MoveCardsToLocation(dstart, yadeMrak);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(boonta);
        scn.PassAllResponses();
        scn.LSPass();
        scn.PrepareDSDestiny(5);
        var destiny = scn.GetTopOfDSReserveDeck();
        scn.DSUseCardAction(boonta);
        while (!scn.DSDecisionAvailable("Optional responses") || !scn.DSCardActionAvailable(yadeMrak)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSUseCardAction(yadeMrak);
        scn.PassAllResponses();
        assertInHand(destiny);
        assertTrue(scn.GetStackedCards(bolt).isEmpty());
    }

    /** Yade battles an X-wing at a system and draws the destiny for 2 Force. */
    private void DrawInBattle(VirtualTableScenario scn, int destiny) {
        var xwing = scn.GetLSCard("xwing");
        var yadeMrak = scn.GetDSCard("yadeMrak");
        var scout = scn.GetDSCard("scout");
        var yavin = scn.GetDSCard("yavin");
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, scout, xwing);
        scn.BoardAsPilot(scout, yadeMrak);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(yavin);
        scn.PrepareDSDestiny(destiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(yadeMrak, "Draw destiny");
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(yadeMrak));
    }

    @Test
    public void YadeMrakOddDestinyAddsOneBattleDestiny() {
        var scn = GetScenario();
        scn.StartGame();
        int hand = scn.GetDSHandCount();
        DrawInBattle(scn, 5);
        assertEquals(1, scn.GetDSBattleDestinyCount());
        assertEquals(hand, scn.GetDSHandCount());
    }

    @Test
    public void YadeMrakEvenDestinyIsTakenIntoHandInstead() {
        var scn = GetScenario();
        scn.StartGame();
        var six = scn.GetDSDestiny(6);
        DrawInBattle(scn, 6);
        assertEquals(0, scn.GetDSBattleDestinyCount());
        assertInHand(six);
    }

    @Test
    public void YadeMrakMayNotDrawInABattleAtASite() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var yadeMrak = scn.GetDSCard("yadeMrak");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, yadeMrak);
        scn.MoveCardsToLocation(dstart, trooper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dstart);
        assertFalse(scn.DSCardActionAvailable(yadeMrak));
    }
}
