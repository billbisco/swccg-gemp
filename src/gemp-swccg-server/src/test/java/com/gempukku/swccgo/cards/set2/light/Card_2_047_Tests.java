package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_2_047_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("slip", "2_47");
                    put("xwing", "1_146");
                    put("yavin", "1_135");
                    put("luke", "1_19");
                    put("red", "1_145");
                }},
                new HashMap<>() {{
                    put("tallon", "1_270");
                    put("tie", "1_304");
                    put("isd", "1_302");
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
    public void CorellianSlipStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("slip").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Dark Side plays Tallon Roll with a TIE Fighter (power 1, maneuver 3) and Red 3 (power 3, maneuver 4) piloted by Luke (ability 4, +3 power). */
    private void DSPlaysTallonRoll(VirtualTableScenario scn) {
        var slip = scn.GetLSCard("slip");
        var yavin = scn.GetLSCard("yavin");
        var luke = scn.GetLSCard("luke");
        var red = scn.GetLSCard("red");
        var tallon = scn.GetDSCard("tallon");
        var tie = scn.GetDSCard("tie");
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, tie, red);
        scn.BoardAsPilot(red, luke);
        scn.MoveCardsToDSHand(tallon);
        scn.MoveCardsToLSHand(slip);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(tallon);
        scn.DSChooseCard(tie);
        scn.DSChooseCard(red);
        scn.LSExpectDecision("ptional responses");
    }

    @Test
    public void CorellianSlipAddsManeuverAndPilotsAbilityToYourTotalInTallonRoll() {
        var scn = GetScenario();
        //test1: Dark Side has 7 + 1 + 3; Light Side has 1 + 6 for Red 3 and Luke, + 4 + 4
        var slip = scn.GetLSCard("slip");
        var yavin = scn.GetLSCard("yavin");
        var red = scn.GetLSCard("red");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        DSPlaysTallonRoll(scn);
        scn.PrepareDSDestiny(7);
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(slip, "Add maneuver");
        scn.PassAllResponsesUntil("");
        assertInZone(Zone.LOST_PILE, tie); //test1
        assertAtLocation(yavin, red);
    }

    @Test
    public void CorellianSlipDeclinedLeavesTallonRollAlone() {
        var scn = GetScenario();
        //test1: 11 against 1 + 6
        var yavin = scn.GetLSCard("yavin");
        var luke = scn.GetLSCard("luke");
        var red = scn.GetLSCard("red");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        DSPlaysTallonRoll(scn);
        scn.PrepareDSDestiny(7);
        scn.PrepareLSDestiny(1);
        scn.PassAllResponsesUntil("Choose card to put on Lost Pile");
        scn.LSDecided("temp0");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, red, luke); //test1
        assertAtLocation(yavin, tie);
    }

    @Test
    public void CorellianSlipDecreasesManeuverOfOpponentsStarfighterByOneForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: not your own starfighter or a capital starship
        //test2: back to normal next turn
        var slip = scn.GetLSCard("slip");
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");
        var tie = scn.GetDSCard("tie");
        var isd = scn.GetDSCard("isd");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, tie, isd, xwing);
        scn.MoveCardsToLSHand(slip);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(slip);
        assertTrue(scn.LSHasCardChoiceAvailable(tie));
        assertTrue(scn.LSHasCardChoicesNotAvailable(isd, xwing)); //test1
        scn.LSChooseCard(tie);
        scn.PassAllResponses();
        assertEquals(3 - 1, scn.GetManeuver(tie));
        assertInZone(Zone.USED_PILE, slip);
        scn.SkipToDSTurn();
        assertEquals(3, scn.GetManeuver(tie)); //test2
    }
}
