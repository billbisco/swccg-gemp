package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2_074_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("squadron", "2_74");
                    put("y1", "1_147");
                    put("y2", "1_147");
                    put("y3", "1_147");
                    put("xwing", "1_146");
                    put("p1", "1_3");
                    put("p2", "1_13");
                    put("p3", "1_23");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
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
    public void YWingAssaultSquadronStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("squadron").getBlueprint();

        assertEquals("Y-wing Assault Squadron", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.SQUADRON, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void YwingAssaultSquadronReplacesThreeYwingsWhichGoToUsedPile() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("y1"), scn.GetLSCard("y2"), scn.GetLSCard("y3"));
        scn.MoveCardsToLSHand(scn.GetLSCard("squadron"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(scn.GetLSCard("squadron"), "Replace");
        scn.LSChooseCard(scn.GetLSCard("tatooine"));
        scn.PassAllResponses();
        scn.LSChooseCards(scn.GetLSCard("y1"), scn.GetLSCard("y2"), scn.GetLSCard("y3"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("y1"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("y2"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("squadron"));
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("y1")));
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("y2")));
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("y3")));
        assertEquals(3, scn.game().getModifiersQuerying().getAbility(scn.gameState(), scn.GetLSCard("squadron"), true), scn.epsilon);
        scn.BoardAsPilot(scn.GetLSCard("squadron"), scn.GetLSCard("p1"), scn.GetLSCard("p2"), scn.GetLSCard("p3"));
        assertTrue(scn.IsAboardAsPilot(scn.GetLSCard("squadron"), scn.GetLSCard("p1"), scn.GetLSCard("p2"), scn.GetLSCard("p3")));
    }

    @Test
    public void YwingAssaultSquadronRequiresThreeYwings() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("y1"), scn.GetLSCard("y2"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLSHand(scn.GetLSCard("squadron"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("squadron")));
    }
}
