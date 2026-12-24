package com.gempukku.swccgo.cards.set1100.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1100_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shield", "1100_4");
                    put("lsjedi", "1_19");
                    put("lssense", "1_109");
                    put("lsinterrupt", "13_43");
                    put("lsalter", "1_71");
                    put("effect", "1_45");
                }},
                new HashMap<>() {{
                    put("dsjedi", "1_168");
                    put("dssense", "1_267");
                    put("dsinterrupt", "13_58");
                    put("dsalter", "1_234");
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
    public void DoOrDoNotStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("shield").getBlueprint();

        assertEquals("Do, Or Do Not", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SHIELDS, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void DoOrDoNotPlaysOnTable() {
        var scn = GetScenario();
        var shield = scn.GetLSCard("shield");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(shield);
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }

    /** The player plays an Interrupt, the other one cancels it with Sense, drawing this destiny. */
    private VirtualTableScenario Sensed(String senser, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("dsjedi"), scn.GetLSCard("lsjedi"));
        scn.MoveCardsToDSHand(scn.GetDSCard("dssense"), scn.GetDSCard("dsinterrupt"));
        scn.MoveCardsToLSHand(scn.GetLSCard("lssense"), scn.GetLSCard("lsinterrupt"));
        if (senser.equals(scn.LS)) {
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.PrepareLSDestiny(destiny);
            scn.DSPlayCard(scn.GetDSCard("dsinterrupt"));
            scn.LSPlayCard(scn.GetLSCard("lssense"));
            scn.LSChooseCard(scn.GetLSCard("lsjedi"));
        } else {
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.PrepareDSDestiny(destiny);
            scn.LSPlayCard(scn.GetLSCard("lsinterrupt"));
            scn.DSPlayCard(scn.GetDSCard("dssense"));
            scn.DSChooseCard(scn.GetDSCard("dsjedi"));
        }
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void DoOrDoNotMakesYouLoseTwoForceForYourSuccessfulSense() {
        var scn = Sensed(VirtualTableScenario.LS, 1);
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertEquals(1 + 2, scn.GetLSLostPileCount());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("lssense"));
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void DoOrDoNotMakesOpponentLoseTwoForceForTheirSuccessfulSense() {
        var scn = Sensed(VirtualTableScenario.DS, 1);
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1 + 2, scn.GetDSLostPileCount());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("dssense"));
    }

    @Test
    public void DoOrDoNotMakesFailedSenseLostWithoutForceLoss() {
        var scn = Sensed(VirtualTableScenario.DS, 7);
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertEquals(1, scn.GetDSLostPileCount());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("dssense"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("lsinterrupt"));
    }

    @Test
    public void DoOrDoNotMakesAlterLostAndCostsTwoForceForItsSuccess() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"), scn.GetLSCard("effect"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("dsjedi"));
        scn.MoveCardsToDSHand(scn.GetDSCard("dsalter"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(1);
        scn.DSPlayCard(scn.GetDSCard("dsalter"));
        scn.DSChooseCard(scn.GetLSCard("effect"));
        scn.DSChooseCard(scn.GetDSCard("dsjedi"));
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("dsalter"), scn.GetLSCard("effect"));
        assertEquals(1 + 2, scn.GetDSLostPileCount());
    }
}
