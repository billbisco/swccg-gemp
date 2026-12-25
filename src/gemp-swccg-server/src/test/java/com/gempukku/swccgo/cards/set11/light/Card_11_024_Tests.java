package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_11_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "11_24");
                    put("arena", "11_44");
                    put("podracer", "11_47");
                }},
                new HashMap<>() {{
                    put("dud", "11_96");
                    put("trooper", "1_194");
                    put("darkrace", "11_79");
                }},
                60, 60,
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
    public void BoontaEvePodraceStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Boonta Eve Podrace", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.EPIC_EVENT);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    private void setUp(VirtualTableScenario scn) {
        var arena = scn.GetLSCard("arena");
        var card = scn.GetLSCard("card");
        var podracer = scn.GetLSCard("podracer");
        var dud = scn.GetDSCard("dud");
        scn.StartGame();
        scn.MoveLocationToTable(arena);
        scn.AttachCardsTo(arena, card, podracer, dud);
    }

    @Test
    public void BoontaEvePodraceDeploysOnPodraceArena() {
        var scn = GetScenario();
        var arena = scn.GetLSCard("arena");
        var card = scn.GetLSCard("card");
        var dsite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(arena);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(card);
        assertTrue(scn.LSHasCardChoiceAvailable(arena));
        assertFalse(scn.LSHasCardChoiceAvailable(dsite));
    }

    private void startRace(VirtualTableScenario scn) {
        var card = scn.GetLSCard("card");
        setUp(scn);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(card, "Initiate a Podrace");
        scn.PassAllResponses();
        scn.LSPass();
    }

    @Test
    public void BoontaEvePodraceEachPlayerDrawsOneRaceDestinyDuringOpponentsControlPhase() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");

        startRace(scn);
        scn.PrepareDSDestiny(7);
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(3);
        scn.DSUseCardAction(card, "Draw race destiny");
        scn.PassAllResponses();
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(8, scn.game().getModifiersQuerying().getHighestRaceTotal(scn.gameState(), scn.DS), scn.epsilon); //Dud Bolt's Podracer adds 1
        scn.LSUseCardAction(card, "Draw race destiny");
        scn.PassAllResponses();
        dbg(scn);
        scn.LSChooseYes();
        scn.PassAllResponses();
        dbg(scn);
        scn.PassAllResponses();
        dbg(scn);
    }


    private static void dbg(VirtualTableScenario scn) {
        for (String p : new String[]{scn.DS, scn.LS}) {
            var d = scn.GetAwaitingDecision(p);
            if (d == null) continue;
            var a = d.getDecisionParameters();
            var b = new StringBuilder();
            for (String k : new String[]{"actionText", "results", "cardId", "blueprintId", "selectable", "max"}) if (a.get(k) != null) b.append(" ").append(k).append("=").append(String.join(",", a.get(k)));
            System.out.println("DBG " + scn.GetCurrentPhase() + " " + p + " " + d.getText() + b);
        }
    }
}
