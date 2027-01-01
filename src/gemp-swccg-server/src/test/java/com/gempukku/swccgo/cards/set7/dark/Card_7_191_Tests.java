package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_191_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("nebit", "7_191");
                    put("jawa", "1_182");
                    put("jawa2", "1_182");
                    put("jawa3", "12_108");
                    put("djas", "1_171");
                    put("vader", "1_168");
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
    public void NebitStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("nebit").getBlueprint();

        assertEquals("Nebit", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.JAWA, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    private int BattleDestiniesWith(VirtualTableScenario scn, PhysicalCardImpl... others) {
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var nebit = scn.GetDSCard("nebit");
        var djas = scn.GetDSCard("djas");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), others);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), nebit, djas, luke, leia);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn.GetDSBattleDestinyCount();
    }

    private void DrawBattleDestinies(VirtualTableScenario scn, int dark, int light) {
        var jawa = scn.GetDSCard("jawa");
        BattleDestiniesWith(scn, jawa);
        scn.PrepareDSDestiny(dark);
        scn.PrepareLSDestiny(light);
        scn.SkipToDamageSegment(true);
    }

    @Test
    public void NebitDeploysOnlyOnTatooine() {
        var scn = GetScenario();
        var nebit = scn.GetDSCard("nebit");

        scn.StartGame();
        scn.MoveCardsToDSHand(nebit);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(nebit);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
    }

    @Test
    public void NebitAddsOneBattleDestinyWithTwoOfYourOtherJawas() {
        var scn = GetScenario();
        var jawa = scn.GetDSCard("jawa");
        var jawa2 = scn.GetDSCard("jawa2");

        assertEquals(2, BattleDestiniesWith(scn, jawa, jawa2));
    }

    @Test
    public void NebitAddsNothingWithOnlyOneOfYourOtherJawas() {
        var scn = GetScenario();
        var jawa = scn.GetDSCard("jawa");

        assertEquals(1, BattleDestiniesWith(scn, jawa));
    }

    @Test
    public void NebitReducesAttritionByThreeWhenYourTotalBattleDestinyIsGreater() {
        var scn = GetScenario();

        DrawBattleDestinies(scn, 5, 4);
        assertEquals(1, scn.GetUnpaidDSAttrition());
    }

    @Test
    public void NebitDoesNotReduceAttritionWhenTotalsAreEqual() {
        var scn = GetScenario();

        DrawBattleDestinies(scn, 4, 4);
        assertEquals(4, scn.GetUnpaidDSAttrition());
    }
}
