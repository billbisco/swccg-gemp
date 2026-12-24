package com.gempukku.swccgo.cards.set105.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** X-wing Assault Squadron */
public class Card_105_003_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwingAssaultSquadron", "105_3");
                    put("a", "1_146"); // X-wing
                    put("b", "1_146"); // X-wing
                    put("c", "1_146"); // X-wing
                    put("yavin", "1_135"); // Yavin 4
                    put("ywing", "1_147"); // Y-wing
                    put("kessel", "1_126"); // Kessel
                }},
                new HashMap<>() {{ }},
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
    public void XwingAssaultSquadronStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("xwingAssaultSquadron").getBlueprint();
        
        assertEquals("X-wing Assault Squadron", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.FIRST_ANTHOLOGY, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(9, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(12, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void XwingAssaultSquadronHasThreeOfEachPrintedIcon() {
        var scn = GetScenario();
        var xwingAssaultSquadron = scn.GetLSCard("xwingAssaultSquadron");
        scn.StartGame();
        assertEquals(3, scn.GetIconCount(xwingAssaultSquadron, Icon.PILOT));
        assertEquals(3, scn.GetIconCount(xwingAssaultSquadron, Icon.NAV_COMPUTER));
        assertEquals(3, scn.GetIconCount(xwingAssaultSquadron, Icon.SCOMP_LINK));
    }

    @Test
    public void XwingAssaultSquadronReplacesThreeXwingsAtOneLocation() {
        var scn = GetScenario();
        //test1: X-wings go to Used Pile, no Force used
        //test2: total ability of 3
        var xwingAssaultSquadron = scn.GetLSCard("xwingAssaultSquadron");
        var a = scn.GetLSCard("a");
        var b = scn.GetLSCard("b");
        var c = scn.GetLSCard("c");
        var yavin = scn.GetLSCard("yavin");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLSHand(xwingAssaultSquadron);
        scn.MoveCardsToLocation(yavin, a, b, c);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(xwingAssaultSquadron, "Replace cards");
        scn.LSChooseCard(yavin);
        scn.LSChooseCards(a, b, c);
        scn.PassAllResponses();
        scn.LSChooseCard(a);
        scn.PassAllResponses();
        scn.LSChooseCard(b);
        scn.PassAllResponses();
        assertAtLocation(yavin, xwingAssaultSquadron);
        assertInZone(Zone.USED_PILE, a, b, c); //test1
        assertEquals(force, scn.GetLSForcePileCount());
        assertEquals(3, scn.GetLSAbilityAtLocation(yavin)); //test2
    }

    @Test
    public void XwingAssaultSquadronMayNotDeployWithOnlyTwoXwingsAtTheLocation() {
        var scn = GetScenario();
        var xwingAssaultSquadron = scn.GetLSCard("xwingAssaultSquadron");
        var a = scn.GetLSCard("a");
        var b = scn.GetLSCard("b");
        var c = scn.GetLSCard("c");
        var yavin = scn.GetLSCard("yavin");
        var ywing = scn.GetLSCard("ywing");
        var kessel = scn.GetLSCard("kessel");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLSHand(xwingAssaultSquadron);
        scn.MoveCardsToLocation(yavin, a, b, ywing);
        scn.MoveCardsToLocation(kessel, c);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(xwingAssaultSquadron));
    }
}
