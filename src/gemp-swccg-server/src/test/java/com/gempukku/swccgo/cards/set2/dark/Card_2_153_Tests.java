package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

public class Card_2_153_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("squadron", "2_153");
                    put("tie1", "1_304");
                    put("tie2", "1_304");
                    put("tie3", "1_304");
                    put("advanced", "1_303");
                    put("tatooine", "1_289");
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
    public void TIEAssaultSquadronStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("squadron").getBlueprint();

        assertEquals("TIE Assault Squadron", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.SQUADRON, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.NO_HYPERDRIVE);
        }});
    }

    @Test
    public void TIEAssaultSquadronReplacesThreeTIElnsWhichGoToUsedPile() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("tie1"), scn.GetDSCard("tie2"), scn.GetDSCard("tie3"));
        scn.MoveCardsToDSHand(scn.GetDSCard("squadron"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("squadron"), "Replace");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("tatooine"));
        scn.PassAllResponses();
        scn.DSChooseCards(scn.GetDSCard("tie1"), scn.GetDSCard("tie2"), scn.GetDSCard("tie3"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("tie1"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("tie2"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("squadron"));
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("tie1")));
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("tie2")));
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("tie3")));
        assertEquals(3, scn.game().getModifiersQuerying().getAbility(scn.gameState(), scn.GetDSCard("squadron"), true), scn.epsilon);
        assertEquals(3, scn.GetPower(scn.GetDSCard("squadron")));
    }

    @Test
    public void TIEAssaultSquadronRequiresThreeTIElns() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("tie1"), scn.GetDSCard("tie2"), scn.GetDSCard("advanced"));
        scn.MoveCardsToDSHand(scn.GetDSCard("squadron"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("squadron")));
    }
}
