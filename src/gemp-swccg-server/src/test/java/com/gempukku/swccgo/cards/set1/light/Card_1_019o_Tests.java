package com.gempukku.swccgo.cards.set1.light;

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

/** Luke Skywalker (printed) */
public class Card_1_019o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_19o"); // ?
                    put("red5", "2_71"); // Red 5
                    put("red2", "2_70"); // Red 2
                    put("speeder", "3_66"); // Rogue 1
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>(),
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LukeSkywalkerPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Luke Skywalker", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.LUKE);
        }});
    }
    /** Light Side's Force pile after activating the maximum, with Luke at the given place. */
    private int GetForceActivated(boolean onTatooine) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(onTatooine ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToLSTurn();
        int force = scn.GetLSForcePileCount();
        scn.LSActivateMaxForceAndPass();
        return scn.GetLSForcePileCount() - force;
    }

    @Test
    public void LukeSkywalkerPrintedActivatesOneExtraForceWhenNotOnTatooine() {
        assertEquals(GetForceActivated(true) + 1, GetForceActivated(false));
    }

    @Test
    public void LukeSkywalkerPrintedAddsThreeToPowerOfStarshipAndTwoToManeuverOfRed5() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("red5"));
        scn.BoardAsPilot(scn.GetLSCard("red5"), scn.GetLSCard("card"));
        assertEquals(6, scn.GetPower(scn.GetLSCard("red5")));
        assertEquals(6, scn.GetManeuver(scn.GetLSCard("red5")));
    }

    @Test
    public void LukeSkywalkerPrintedAddsNoManeuverToOtherStarship() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("red2"));
        scn.BoardAsPilot(scn.GetLSCard("red2"), scn.GetLSCard("card"));
        assertEquals(6, scn.GetPower(scn.GetLSCard("red2")));
        assertEquals(4, scn.GetManeuver(scn.GetLSCard("red2")));
    }

    @Test
    public void LukeSkywalkerPrintedAddsNothingToPowerOfVehicle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("speeder"));
        scn.BoardAsPilot(scn.GetLSCard("speeder"), scn.GetLSCard("card"));
        assertEquals(3, scn.GetPower(scn.GetLSCard("speeder")));
    }

    @Test
    public void LukeSkywalkerPrintedImmuneToAttritionLessThanThree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
    }
}
