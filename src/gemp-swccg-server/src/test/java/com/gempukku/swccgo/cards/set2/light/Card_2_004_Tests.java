package com.gempukku.swccgo.cards.set2.light;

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

/** Commander Evram Lajaie */
public class Card_2_004_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_4");
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                    put("yavin", "1_135");
                    put("jungle", "1_137");
                    put("dantooine", "1_122");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CommanderEvramLajaieStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Commander Evram Lajaie", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.C1, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
            add(Keyword.LEADER);
        }});
    }

    /** Dark Side battles an X-wing at Yavin 4 while another is at Dantooine; says whether Commander Evram Lajaie may move it there. */
    private boolean IsReactOffered(VirtualTableScenario scn, boolean atYavin4Site) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveLocationToTable(scn.GetLSCard("dantooine"));
        scn.MoveLocationToTable(scn.GetLSCard("jungle"));
        scn.MoveCardsToLocation(atYavin4Site ? scn.GetLSCard("jungle") : scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(scn.GetLSCard("dantooine"), scn.GetLSCard("xwing2"));
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetLSCard("yavin"), "Initiate battle");
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            boolean offeredNow = scn.GetDecidingPlayer().equals(VirtualTableScenario.LS) && scn.LSActionAvailable("react");
            if (offeredNow)
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void CommanderEvramLajaieLetsRebelStarshipMoveToRelatedSystemAsReactWhenAtYavin4Site() {
        var scn = GetScenario();
        assertTrue(IsReactOffered(scn, true));
        scn.LSUseCardAction(scn.GetLSCard("card"), "react");
        scn.LSChooseCard(scn.GetLSCard("xwing2"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("yavin"), scn.GetLSCard("xwing2"));
    }

    @Test
    public void CommanderEvramLajaieDoesNotLetStarshipsReactWhenAtTatooine() {
        assertFalse(IsReactOffered(GetScenario(), false));
    }
}
