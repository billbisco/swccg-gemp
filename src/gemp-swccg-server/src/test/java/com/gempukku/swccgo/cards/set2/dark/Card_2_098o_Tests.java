package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Officer Evax */
public class Card_2_098o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("corellia", "2_61");
                }},
                new HashMap<>() {{
                    put("card", "2_98o");
                    put("tie", "1_304");
                    put("scout", "3_156");
                    put("shuttle", "8_168");
                    put("deathstar", "2_143");
                    put("corridor", "1_286");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void OfficerEvaxPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Officer Evax", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.C1, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.A_NEW_HOPE);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void OfficerEvaxPrintedAddsTwoToPowerOfStarshipHePilotsOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("corellia"));
        scn.MoveCardsToLocation(scn.GetLSCard("corellia"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("card"));
        assertEquals(1 + 2, scn.GetPower(scn.GetDSCard("tie")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("scout"));
        scn.BoardAsPilot(scn.GetDSCard("scout"), scn.GetDSCard("card"));
        assertEquals(3, scn.GetPower(scn.GetDSCard("scout")));
    }

    /** Light Side battles a TIE at the Death Star while a shuttle is at Corellia; says whether Evax may move the shuttle there. */
    private boolean IsReactOffered(VirtualTableScenario scn, boolean atDeathStarSite) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("deathstar"));
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveLocationToTable(scn.GetLSCard("corellia"));
        scn.MoveCardsToLocation(atDeathStarSite ? scn.GetDSCard("corridor") : scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("deathstar"), scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetLSCard("corellia"), scn.GetDSCard("shuttle"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(scn.GetDSCard("deathstar"), "Initiate battle");
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            boolean offeredNow = scn.GetDecidingPlayer().equals(VirtualTableScenario.DS) && scn.DSCardActionAvailable(scn.GetDSCard("card"), "react");
            if (offeredNow)
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void OfficerEvaxPrintedLetsImperialStarshipMoveToDeathStarSystemAsReactWhenAtDeathStarSite() {
        var scn = GetScenario();
        assertTrue(IsReactOffered(scn, true));
        scn.DSUseCardAction(scn.GetDSCard("card"), "react");
        scn.DSChooseCard(scn.GetDSCard("shuttle"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("deathstar"), scn.GetDSCard("shuttle"));
        assertFalse(IsReactOffered(GetScenario(), false));
    }
}
