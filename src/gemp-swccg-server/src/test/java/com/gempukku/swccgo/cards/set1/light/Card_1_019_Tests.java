package com.gempukku.swccgo.cards.set1.light;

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

public class Card_1_019_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("redFive", "2_71");
                    put("corvette", "1_140");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("rendili", "7_287");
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
    public void LukeSkywalkerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("luke").getBlueprint();

        assertEquals("Luke Skywalker", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
        }});
    }

    /** The most Force that Light Side may activate on its first turn with Luke at this site. */
    private int ForceToActivate(boolean onTatooine) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(onTatooine ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToLSTurn();
        scn.LSChooseAction("Activate Force");
        return scn.LSGetChoiceMax();
    }

    @Test
    public void LukeSkywalkerAddsOneToForceGenerationWhileNotOnTatooine() {
        assertEquals(1, ForceToActivate(false) - ForceToActivate(true));
    }

    @Test
    public void LukeSkywalkerAddsThreeToPowerOfAnythingHePilotsAndTwoToManeuverOfRedFive() {
        var scn = GetScenario();
        var redFive = scn.GetLSCard("redFive");
        var corvette = scn.GetLSCard("corvette");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("rendili"));
        scn.MoveCardsToLocation(scn.GetDSCard("rendili"), redFive);
        scn.BoardAsPilot(redFive, scn.GetLSCard("luke"));
        var query = scn.game().getModifiersQuerying();
        assertEquals(6, query.getPower(scn.gameState(), redFive), scn.epsilon);
        assertEquals(6, query.getManeuver(scn.gameState(), redFive), scn.epsilon);
        var other = GetScenario();
        other.StartGame();
        other.MoveLocationToTable(other.GetDSCard("rendili"));
        other.MoveCardsToLocation(other.GetDSCard("rendili"), other.GetLSCard("corvette"));
        other.BoardAsPilot(other.GetLSCard("corvette"), other.GetLSCard("luke"));
        assertEquals(8, other.game().getModifiersQuerying().getPower(other.gameState(), other.GetLSCard("corvette")), other.epsilon);
    }

    @Test
    public void LukeSkywalkerIsImmuneToAttritionLessThanThree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("luke")), scn.epsilon);
    }
}
