package com.gempukku.swccgo.cards.set1100.dark;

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

public class Card_1100_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lsjedi", "1_19");
                    put("lssense", "1_109");
                    put("lsinterrupt", "13_43");
                    put("lsalter", "1_71");
                }},
                new HashMap<>() {{
                    put("shield", "1100_17");
                    put("dsjedi", "1_168");
                    put("dssense", "1_267");
                    put("dsinterrupt", "13_58");
                    put("dsalter", "1_234");
                    put("effect", "1_211");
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
    public void ThereIsNoTryStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shield").getBlueprint();

        assertEquals("There Is No Try", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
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
    public void ThereIsNoTryPlaysOnTable() {
        var scn = GetScenario();
        var shield = scn.GetDSCard("shield");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shield);
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }

    /** The player plays an Interrupt, the other one cancels it with Sense, drawing this destiny. */
    private VirtualTableScenario Sensed(String senser, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("lsjedi"), scn.GetDSCard("dsjedi"));
        scn.MoveCardsToLSHand(scn.GetLSCard("lssense"), scn.GetLSCard("lsinterrupt"));
        scn.MoveCardsToDSHand(scn.GetDSCard("dssense"), scn.GetDSCard("dsinterrupt"));
        if (senser.equals(scn.DS)) {
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.PrepareDSDestiny(destiny);
            scn.LSPlayCard(scn.GetLSCard("lsinterrupt"));
            scn.DSPlayCard(scn.GetDSCard("dssense"));
            scn.DSChooseCard(scn.GetDSCard("dsjedi"));
        } else {
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.PrepareLSDestiny(destiny);
            scn.DSPlayCard(scn.GetDSCard("dsinterrupt"));
            scn.LSPlayCard(scn.GetLSCard("lssense"));
            scn.LSChooseCard(scn.GetLSCard("lsjedi"));
        }
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void ThereIsNoTryMakesYouLoseTwoForceForYourSuccessfulSense() {
        var scn = Sensed(VirtualTableScenario.DS, 1);
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertEquals(1 + 2, scn.GetDSLostPileCount());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("dssense"));
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void ThereIsNoTryMakesOpponentLoseTwoForceForTheirSuccessfulSense() {
        var scn = Sensed(VirtualTableScenario.LS, 1);
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1 + 2, scn.GetLSLostPileCount());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("lssense"));
    }

    @Test
    public void ThereIsNoTryMakesFailedSenseLostWithoutForceLoss() {
        var scn = Sensed(VirtualTableScenario.LS, 7);
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertEquals(1, scn.GetLSLostPileCount());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("lssense"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("dsinterrupt"));
    }

    @Test
    public void ThereIsNoTryMakesAlterLostAndCostsTwoForceForItsSuccess() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"), scn.GetDSCard("effect"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("lsjedi"));
        scn.MoveCardsToLSHand(scn.GetLSCard("lsalter"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(scn.GetLSCard("lsalter"));
        scn.LSChooseCard(scn.GetDSCard("effect"));
        scn.LSChooseCard(scn.GetLSCard("lsjedi"));
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("lsalter"), scn.GetDSCard("effect"));
        assertEquals(1 + 2, scn.GetLSLostPileCount());
    }
}
