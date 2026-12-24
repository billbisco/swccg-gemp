package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_023_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("amidala", "12_23");
                    put("trooper1", "1_28");
                    put("trooper2", "1_28");
                    put("senate", "12_75");
                    put("swamp", "12_80");
                    put("plains", "12_79");
                    put("defer", "12_43");
                    put("luke", "1_19");
                    put("palpatine", "12_29");
                }},
                new HashMap<>() {{
                    put("toonbuck", "12_126");
                    put("stormtrooper", "1_194");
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
    public void QueenAmidalaRulerOfNabooStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("amidala").getBlueprint();

        assertEquals("Queen Amidala, Ruler Of Naboo", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getPolitics(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.AMIDALA);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.WARRIOR);
            add(Icon.REPUBLIC);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.LEADER);
        }});
    }

    private float ImmuneToAttritionLessThan(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void QueenAmidalaRulerOfNabooHasJusticeAndPeaceAgendas() {
        var scn = GetScenario();
        var amidala = scn.GetLSCard("amidala");
        var senate = scn.GetLSCard("senate");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, amidala);
        var agendas = scn.game().getModifiersQuerying().getAgendas(scn.gameState(), amidala);
        assertEquals(2, agendas.size());
        assertTrue(agendas.contains(Agenda.JUSTICE));
        assertTrue(agendas.contains(Agenda.PEACE));
    }

    @Test
    public void QueenAmidalaRulerOfNabooImmuneToAttritionLessThanThree() {
        var scn = GetScenario();
        var amidala = scn.GetLSCard("amidala");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), amidala);
        assertEquals(3, ImmuneToAttritionLessThan(scn, amidala), scn.epsilon);
    }

    /** Amidala is at the Galactic Senate and Rebel Troopers control two Naboo sites. */
    private void Setup(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("senate"));
        scn.MoveLocationToTable(scn.GetLSCard("swamp"));
        scn.MoveLocationToTable(scn.GetLSCard("plains"));
        scn.MoveCardsToLocation(scn.GetLSCard("senate"), scn.GetLSCard("amidala"));
        scn.MoveCardsToLocation(scn.GetLSCard("swamp"), scn.GetLSCard("trooper1"));
        scn.MoveCardsToLocation(scn.GetLSCard("plains"), scn.GetLSCard("trooper2"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3), scn.GetLSFiller(4));
    }

    @Test
    public void QueenAmidalaRulerOfNabooRetrievesOneForceForEachNabooSiteYouControlWhileInSenateMajority() {
        var scn = GetScenario();
        //test1: two Naboo sites, 2 Force
        //test2: once during your control phase
        var amidala = scn.GetLSCard("amidala");

        Setup(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(amidala, "Retrieve 2 Force");
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSLostPileCount()); //test1
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(amidala)); //test2
    }

    @Test
    public void QueenAmidalaRulerOfNabooDoesNotCountNabooSiteYouDoNotControl() {
        var scn = GetScenario();
        var amidala = scn.GetLSCard("amidala");
        var plains = scn.GetLSCard("plains");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        Setup(scn);
        scn.MoveCardsToLocation(plains, stormtrooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(amidala, "Retrieve 1 Force"));
    }

    @Test
    public void QueenAmidalaRulerOfNabooCannotRetrieveWithoutSenateMajority() {
        var scn = GetScenario();
        //test1: equal politics is not a majority
        var amidala = scn.GetLSCard("amidala");
        var senate = scn.GetLSCard("senate");
        var toonbuck = scn.GetDSCard("toonbuck");

        Setup(scn);
        scn.MoveCardsToLocation(senate, toonbuck);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(amidala)); //test1
    }

    @Test
    public void QueenAmidalaRulerOfNabooCannotRetrieveOutsideYourControlPhase() {
        var scn = GetScenario();
        var amidala = scn.GetLSCard("amidala");

        Setup(scn);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(amidala));
    }

    @Test
    public void QueenAmidalaRulerOfNabooMayBePlacedOnYourPoliticalEffectInsteadOfSenator() {
        var scn = GetScenario();
        //test1: another character may not
        var amidala = scn.GetLSCard("amidala");
        var defer = scn.GetLSCard("defer");
        var luke = scn.GetLSCard("luke");
        var palpatine = scn.GetLSCard("palpatine");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(defer);
        scn.MoveCardsToLSHand(amidala, luke, palpatine);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(defer);
        System.out.println("DBG MayBePlacedOnYourPol DS: " + scn.DescribeDecision(scn.DS) + " | LS: " + scn.DescribeDecision(scn.LS) + " phase " + scn.GetCurrentPhase() + " ACTIONS " + (scn.DSAnyDecisionsAvailable() && scn.DSGetADParam("actionText") != null ? java.util.Arrays.toString(scn.DSGetADParam("actionText")) : "") + (scn.LSAnyDecisionsAvailable() && scn.LSGetADParam("actionText") != null ? java.util.Arrays.toString(scn.LSGetADParam("actionText")) : ""));
        assertTrue(scn.LSHasCardChoicesAvailable(amidala, palpatine));
        assertTrue(scn.LSHasCardChoiceNotAvailable(luke)); //test1
        scn.LSChooseCard(amidala);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(defer, amidala));
    }
}
