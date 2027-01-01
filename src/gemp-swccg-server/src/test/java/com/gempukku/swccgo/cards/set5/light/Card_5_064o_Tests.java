package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Punch It! (printed) */
public class Card_5_064o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_64o"); // ?
                    put("falcon", "1_143"); // Millennium Falcon
                    put("han", "1_11"); // Han Solo
                    put("ywing", "1_147"); // Y-wing
                    put("lando", "5_5"); // Lando Calrissian
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("tie2", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void PunchItPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Punch It!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    private VirtualTableScenario GetBattle(boolean lightSideDefends, PhysicalCardImpl[] cards, VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), cards[0], scn.GetDSCard("tie"), scn.GetDSCard("tie2"));
        scn.BoardAsPilot(cards[0], cards[1]);
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        if (lightSideDefends) scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        else scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void PunchItPrintedAddsTwoBattleDestinyAndImmunityToAttritionForFalcon() {
        var scn = GetScenario();
        GetBattle(true, new PhysicalCardImpl[] {scn.GetLSCard("falcon"), scn.GetLSCard("han")}, scn);
        scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("falcon"));
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSBattleDestinyCount());
        assertTrue(scn.IsImmuneToAttrition(scn.GetLSCard("falcon")));
    }

    @Test
    public void PunchItPrintedAddsOneBattleDestinyForOtherStarfighterPilotedByLando() {
        var scn = GetScenario();
        GetBattle(true, new PhysicalCardImpl[] {scn.GetLSCard("ywing"), scn.GetLSCard("lando")}, scn);
        scn.DSPass();
        int draws = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("ywing"));
        scn.PassAllResponses();
        assertEquals(draws + 1, scn.GetLSBattleDestinyCount());
        assertTrue(scn.IsImmuneToAttrition(scn.GetLSCard("ywing")));
    }

    @Test
    public void PunchItPrintedMayNotBePlayedWhenNotDefending() {
        var scn = GetScenario();
        GetBattle(false, new PhysicalCardImpl[] {scn.GetLSCard("falcon"), scn.GetLSCard("han")}, scn);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void PunchItPrintedMayNotBePlayedForAnotherPilot() {
        var scn = GetScenario();
        GetBattle(true, new PhysicalCardImpl[] {scn.GetLSCard("falcon"), scn.GetLSCard("luke")}, scn);
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
