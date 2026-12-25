package com.gempukku.swccgo.cards.set3.dark;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_3_111_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("nightfall", "1_56");
                    put("hoth", "3_55");
                }},
                new HashMap<>() {{
                    put("doors", "3_111");
                    put("bay", "3_147");
                    put("corridor", "3_146");
                    put("perimeter", "3_144");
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
    public void TheShieldDoorsMustBeClosedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("doors").getBlueprint();

        assertEquals("The Shield Doors Must Be Closed", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void stormtrooperAtEchoDockingBay(VirtualTableScenario scn, boolean nighttime) {
        var doors = scn.GetDSCard("doors");
        var bay = scn.GetDSCard("bay");
        var corridor = scn.GetDSCard("corridor");
        var perimeter = scn.GetDSCard("perimeter");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var hoth = scn.GetLSCard("hoth");
        var nightfall = scn.GetLSCard("nightfall");

        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(bay);
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(bay, stormtrooper);
        scn.MoveCardsToDSHand(doors);
        if (nighttime) {
            scn.AttachCardsTo(hoth, nightfall);
            assertTrue(scn.IsNighttimeAt(bay));
        }
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(doors);
        scn.DSChooseCard(bay);
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(stormtrooper, "Move");
        System.out.println("DBG "+scn.GetCurrentPlayer().charAt(0)+scn.GetCurrentPhase()+" "+scn.DescribeDecision("Dark Side Player")+" / "+scn.DescribeDecision("Light Side Player"));
    }

    @Test
    public void TheShieldDoorsMustBeClosedLetsCardsMoveOnlyToEchoSiteUnderNighttimeConditions() {
        var scn = GetScenario();
        var corridor = scn.GetDSCard("corridor");
        var perimeter = scn.GetDSCard("perimeter");

        stormtrooperAtEchoDockingBay(scn, true);
        assertTrue(scn.DSHasCardChoiceAvailable(corridor));
        assertTrue(scn.DSHasCardChoiceNotAvailable(perimeter));
    }

    @Test
    public void TheShieldDoorsMustBeClosedDoesNothingWithoutNighttimeConditions() {
        var scn = GetScenario();
        var corridor = scn.GetDSCard("corridor");
        var perimeter = scn.GetDSCard("perimeter");

        stormtrooperAtEchoDockingBay(scn, false);
        assertTrue(scn.DSHasCardChoicesAvailable(corridor, perimeter));
    }
}
