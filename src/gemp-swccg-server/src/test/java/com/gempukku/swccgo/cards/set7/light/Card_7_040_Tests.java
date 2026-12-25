package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Ryle Torsyn */
public class Card_7_040_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gold", "7_141"); // Gold 3
                    put("ywing", "1_147"); // Y-wing
                    put("home", "1_122"); // Dantooine
                    put("card", "7_40"); // Ryle Torsyn
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void RyleTorsynStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ryle Torsyn", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.REBEL);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GOLD_SQUADRON);
        }});
    }
    @Test
    public void RyleTorsynAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("gold"), scn.GetLSCard("ywing"));
        int power = scn.GetPower(scn.GetLSCard("ywing"));
        scn.BoardAsPilot(scn.GetLSCard("ywing"), scn.GetLSCard("card"));
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("ywing")));
    }
    private VirtualTableScenario BattleAboard(String ship) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(ship), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard(ship), scn.GetLSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.PrepareLSDestiny(5);
        scn.SkipToPowerSegment();
        return scn;
    }
    @Test
    public void RyleTorsynAddsOneDestinyToTotalPowerOnlyWhenPilotingHisShip() {
        var scn = BattleAboard("gold");
        assertEquals(4, scn.GetLSTotalPower());
        scn.PassAllResponses();
        //4 + 5 power against 1, and no attrition from the destiny
        assertEquals(4 + 5 - 1, scn.GetUnpaidDSBattleDamage());
        assertEquals(0, scn.GetUnpaidDSAttrition());
    }
    @Test
    public void RyleTorsynAddsNoDestinyWhenPilotingAnotherShip() {
        var scn = BattleAboard("ywing");
        assertFalse(scn.LSDecisionAvailable("destiny?"));
        assertEquals(0, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void RyleTorsynAddsOneToYourForceDrainsAtHisSystemOnlyWhileThere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("home"));
        scn.MoveCardsToLocation(scn.GetLSCard("home"), scn.GetLSCard("ywing"));
        var modifiers = scn.game().getModifiersQuerying();
        float without = modifiers.getForceDrainAmount(scn.gameState(), scn.GetLSCard("home"), scn.LS);
        scn.BoardAsPilot(scn.GetLSCard("ywing"), scn.GetLSCard("card"));
        assertEquals(without + 1, modifiers.getForceDrainAmount(scn.gameState(), scn.GetLSCard("home"), scn.LS), scn.epsilon);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSCard("home"));
        scn.PassForceDrainStartResponses();
        assertEquals((int) without + 1, scn.GetForceDrainTotal());
    }

    @Test
    public void RyleTorsynDoesNotAddToForceDrainsAtOtherSystems() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("ywing"));
        var modifiers = scn.game().getModifiersQuerying();
        float without = modifiers.getForceDrainAmount(scn.gameState(), scn.GetLSStartingLocation(), scn.LS);
        scn.BoardAsPilot(scn.GetLSCard("ywing"), scn.GetLSCard("card"));
        assertEquals(without, modifiers.getForceDrainAmount(scn.gameState(), scn.GetLSStartingLocation(), scn.LS), scn.epsilon);
    }
}
