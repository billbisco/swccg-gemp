package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_087_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("assault", "7_87");
                    put("xwing", "1_146");
                    put("red5", "2_71");
                    put("cannon", "7_162");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("executor", "4_167");
                    put("tie", "1_304");
                    put("maneuvers", "1_241");
                    put("custom", "1_306");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DirectAssaultStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("assault").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Light Side's armed X-wing and an Executor immune to attrition < 12 are together at Tibrin. */
    private void XwingFacesExecutor(VirtualTableScenario scn) {
        var assault = scn.GetLSCard("assault");
        var xwing = scn.GetLSCard("xwing");
        var cannon = scn.GetLSCard("cannon");
        var executor = scn.GetDSCard("executor");
        var system = scn.GetLSStartingLocation();
        scn.MoveCardsToLSHand(assault);
        scn.MoveCardsToLocation(system, xwing, executor);
        scn.AttachCardsTo(xwing, cannon);
    }

    private float Immunity(VirtualTableScenario scn, PhysicalCardImpl starship) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), starship);
    }

    @Test
    public void DirectAssaultMakesOneStarshipLoseAllImmunityToAttritionForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: only opponent's starship with immunity present with your armed starship may be chosen
        //test2: no immunity for the rest of this turn
        //test3: immune again next turn
        var assault = scn.GetLSCard("assault");
        var red5 = scn.GetLSCard("red5");
        var luke = scn.GetLSCard("luke");
        var executor = scn.GetDSCard("executor");
        var custom = scn.GetDSCard("custom");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        XwingFacesExecutor(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), red5);
        scn.BoardAsPilot(red5, luke);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), custom);
        scn.BoardAsPilot(custom, vader);
        assertTrue(Immunity(scn, executor) > 0);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(assault);
        assertTrue(scn.LSHasCardChoicesNotAvailable(custom, red5)); //test1
        scn.LSChooseCard(executor);
        scn.PassAllResponses();
        assertEquals(0, Immunity(scn, executor), scn.epsilon); //test2
        assertInZone(Zone.USED_PILE, assault);
        scn.SkipToPhase(Phase.DRAW);
        assertEquals(0, Immunity(scn, executor), scn.epsilon);
        scn.SkipToDSTurn();
        assertTrue(Immunity(scn, executor) > 0); //test3
    }

    @Test
    public void DirectAssaultNeedsAPilotedStarshipArmedWithAStarshipWeapon() {
        var scn = GetScenario();
        //test1: an X-wing without a weapon
        //test2: an armed Red 5 without a pilot
        //test3: an armed Red 5 with a pilot
        var assault = scn.GetLSCard("assault");
        var xwing = scn.GetLSCard("xwing");
        var red5 = scn.GetLSCard("red5");
        var cannon = scn.GetLSCard("cannon");
        var luke = scn.GetLSCard("luke");
        var executor = scn.GetDSCard("executor");
        scn.StartGame();
        var system = scn.GetLSStartingLocation();
        scn.MoveCardsToLSHand(assault);
        scn.MoveCardsToLocation(system, xwing, executor);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(assault)); //test1
        scn.MoveCardsToLocation(system, red5);
        scn.AttachCardsTo(red5, cannon);
        scn.LSPass();
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(assault)); //test2
        scn.BoardAsPilot(red5, luke);
        scn.LSPass();
        scn.DSPass();
        assertTrue(scn.LSCardPlayAvailable(assault)); //test3
    }

    @Test
    public void DirectAssaultCannotTargetStarshipAtAnotherSystem() {
        var scn = GetScenario();
        var assault = scn.GetLSCard("assault");
        var executor = scn.GetDSCard("executor");
        scn.StartGame();
        XwingFacesExecutor(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), executor);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(assault));
    }

    @Test
    public void DirectAssaultCancelsDarkManeuvers() {
        var scn = GetScenario();
        //test1: the TIE keeps its maneuver
        var assault = scn.GetLSCard("assault");
        var tie = scn.GetDSCard("tie");
        var maneuvers = scn.GetDSCard("maneuvers");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tie);
        scn.MoveCardsToLSHand(assault);
        scn.MoveCardsToDSHand(maneuvers);
        int maneuver = scn.GetManeuver(tie);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(maneuvers);
        scn.DSChooseCard(tie);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(assault));
        scn.LSPlayCard(assault);
        scn.PassAllResponses();
        assertEquals(maneuver, scn.GetManeuver(tie)); //test1
        assertInZone(Zone.USED_PILE, assault);
        assertInZone(Zone.LOST_PILE, maneuvers);
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }
}
