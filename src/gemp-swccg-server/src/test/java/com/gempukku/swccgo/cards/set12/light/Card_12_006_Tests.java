package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_12_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("graxol", "12_6");
                    put("arena", "11_44");
                    put("podracer", "11_47");
                    put("one", "1_28");
                    put("two", "2_17");
                    put("five", "2_53");
                }},
                new HashMap<>() {{
                    put("race", "11_79");
                    put("dspodracer", "11_96");
                    put("dsone", "1_194");
                    put("dsfive", "1_318");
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
    public void GraxolKelvyynStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("graxol").getBlueprint();

        assertEquals("Graxol Kelvyyn", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.ANX, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** A Podrace is on; Anakin's Podracer and Dark Side's Podracer have the given race destinies. Dark Side's turn ends. Returns the change of Light Side's Lost Pile. */
    private int LostPileChange(VirtualTableScenario scn, String anakinsDestiny, String opponentsDestiny, boolean graxolAtArena) {
        var graxol = scn.GetLSCard("graxol");
        var arena = scn.GetLSCard("arena");
        var podracer = scn.GetLSCard("podracer");
        var race = scn.GetDSCard("race");
        var dspodracer = scn.GetDSCard("dspodracer");
        scn.StartGame();
        scn.MoveLocationToTable(arena);
        scn.AttachCardsTo(arena, race, podracer, dspodracer);
        scn.MoveCardsToLocation(graxolAtArena ? arena : scn.GetDSStartingLocation(), graxol);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(3));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(race, "Initiate a Podrace");
        scn.PassAllResponses();
        scn.StackCardsOn(podracer, scn.GetLSCard(anakinsDestiny));
        scn.GetLSCard(anakinsDestiny).setRaceDestinyForPlayer(VirtualTableScenario.LS);
        scn.StackCardsOn(dspodracer, scn.GetDSCard(opponentsDestiny));
        scn.GetDSCard(opponentsDestiny).setRaceDestinyForPlayer(VirtualTableScenario.DS);
        scn.SkipToPhase(Phase.DRAW);
        int lost = scn.GetLSLostPileCount();
        scn.PassDrawActions();
        scn.PassAllResponses();
        if (scn.AwaitingLSForceLossPayment()) scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(VirtualTableScenario.LS, scn.GetCurrentPlayer());
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void GraxolKelvyynRetrievesOneForceAtEndOfOpponentsTurnIfAnakinsPodracerIsLeading() {
        var scn = GetScenario();
        //test1: ahead
        //test2: a tie (Dud Bolt's Podracer adds 1) is also leading
        assertEquals(-1, LostPileChange(scn, "five", "dsone", true)); //test1
        assertEquals(-1, LostPileChange(GetScenario(), "two", "dsone", true)); //test2
    }

    @Test
    public void GraxolKelvyynLosesOneForceAtEndOfOpponentsTurnIfAnakinsPodracerIsLosing() {
        var scn = GetScenario();
        assertEquals(1, LostPileChange(scn, "one", "dsfive", true));
    }

    @Test
    public void GraxolKelvyynDoesNothingWhileNotAtPodraceArena() {
        var scn = GetScenario();
        assertEquals(0, LostPileChange(scn, "five", "dsone", false));
        assertEquals(0, LostPileChange(GetScenario(), "one", "dsfive", false));
    }
}
