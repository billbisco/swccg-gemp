package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Zev Senesca (printed) */
public class Card_3_027o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_27o"); // ?
                    put("rogue2", "3_67"); // Rogue 2
                    put("rogue1", "3_66"); // Rogue 1
                    put("xwing", "2_70"); // Red 2
                    put("perimeter", "3_56"); // Hoth: Defensive Perimeter (3rd Marker)
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ZevSenescaPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Zev Senesca", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.HOTH);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ROGUE_SQUADRON);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.ZEV);
        }});
    }

    @Test
    public void ZevSenescaPrintedAddsTwoToPowerOfStarshipOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("card"));
        assertEquals(5, scn.GetPower(scn.GetLSCard("xwing")));
    }

    @Test
    public void ZevSenescaPrintedAddsThreeToManeuverButNoPowerOnRogue2() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("perimeter"));
        scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetLSCard("rogue2"));
        scn.BoardAsPilot(scn.GetLSCard("rogue2"), scn.GetLSCard("card"));
        assertEquals(3, scn.GetPower(scn.GetLSCard("rogue2")));
        assertEquals(7, scn.GetManeuver(scn.GetLSCard("rogue2")));
    }

    /** Zev pilots the given snowspeeder in a battle against a stormtrooper. */
    private VirtualTableScenario GetBattle(String vehicle) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("perimeter"));
        scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetLSCard(vehicle), scn.GetDSCard("trooper"));
        scn.BoardAsPilot(scn.GetLSCard(vehicle), scn.GetLSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetLSCard("perimeter"));
        scn.SkipToPowerSegment();
        return scn;
    }

    @Test
    public void ZevSenescaPrintedDrawsOneBattleDestinyOnRogue2WhenUnableOtherwise() {
        var scn = GetBattle("rogue2");
        scn.LSExpectDecision("battle destiny?");
        scn.LSChooseYes();
        scn.PassDestinyDrawResponses();
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void ZevSenescaPrintedDrawsNoBattleDestinyOnOtherSnowspeeder() {
        var scn = GetBattle("rogue1");
        assertFalse(scn.LSDecisionAvailable("battle destiny?"));
    }
}
