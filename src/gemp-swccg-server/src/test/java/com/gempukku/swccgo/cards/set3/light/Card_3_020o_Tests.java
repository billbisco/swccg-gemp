package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tamizander Rey */
public class Card_3_020o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_20o");
                    put("xwing", "1_146");
                    put("bay", "3_59");
                    put("trooper", "1_28");
                    put("speeder", "1_149");
                }},
                new HashMap<>() {{
                    put("doors", "3_111");
                    put("hoth", "3_143");
                    put("perimeter", "3_144");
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
    public void TamizanderReyPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Tamizander Rey", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.U2, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.HOTH);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TamizanderReyPrintedAddsTwoToPowerOfStarshipHePilotsOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveCardsToLocation(scn.GetDSCard("hoth"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("card"));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("xwing")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("speeder"));
        scn.BoardAsPilot(scn.GetLSCard("speeder"), scn.GetLSCard("card"));
        assertEquals(1, scn.GetPower(scn.GetLSCard("speeder")));
    }

    @Test
    public void TamizanderReyPrintedLetsYourStarshipTakeOffFromSameExteriorSiteForFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveLocationToTable(scn.GetDSCard("perimeter"));
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), scn.GetLSCard("card"), scn.GetLSCard("xwing"));
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("xwing"), "Take off");
        scn.LSChooseCard(scn.GetDSCard("hoth"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("hoth"), scn.GetLSCard("xwing"));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void TamizanderReyPrintedAllowsImmunityToShieldDoorsOncePerTurnAtEchoDockingBay() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveLocationToTable(scn.GetDSCard("perimeter"));
        scn.AttachCardsTo(scn.GetLSCard("bay"), scn.GetDSCard("doors"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();
        assertTrue(Filters.immuneToCardTitle(Title.The_Shield_Doors_Must_Be_Closed).accepts(scn.game(), scn.GetLSCard("trooper")));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
