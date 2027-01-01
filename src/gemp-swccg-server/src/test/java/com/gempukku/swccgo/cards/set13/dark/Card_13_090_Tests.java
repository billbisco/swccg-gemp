package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

public class Card_13_090_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lsense", "1_109");
                    put("luke", "1_19");
                    put("alter", "1_71");
                }},
                new HashMap<>() {{
                    put("shield", "13_90");
                    put("crew", "1_266");
                    put("sense", "1_267");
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
    public void ThereIsNoTryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shield").getBlueprint();

        assertEquals("There Is No Try", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side plays Sense against Scanning Crew with the given destiny. */
    private VirtualTableScenario PlaySense(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("crew"));
        scn.MoveCardsToLSHand(scn.GetLSCard("lsense"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("crew"));
        scn.PassForceUseResponses();
        scn.LSPlayCard(scn.GetLSCard("lsense"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void ThereIsNoTryMakesPlayerLoseTwoForceAfterASuccessfulSense() {
        var scn = PlaySense(1);
        assertTrue(scn.AwaitingLSForceLossPayment());
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("lsense"));
    }

    @Test
    public void ThereIsNoTryCostsNothingAfterAnUnsuccessfulSense() {
        var scn = PlaySense(7);
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("lsense"));
    }

    @Test
    public void ThereIsNoTryMakesSenseAndAlterLostInterrupts() {
        var scn = GetScenario();
        var lsense = scn.GetLSCard("lsense");
        var alter = scn.GetLSCard("alter");
        var shield = scn.GetDSCard("shield");
        var sense = scn.GetDSCard("sense");

        scn.StartGame();
        scn.MoveCardsToLSHand(alter, lsense);
        scn.MoveCardsToDSHand(sense);
        assertEquals(CardSubtype.USED, scn.game().getModifiersQuerying().getInterruptType(scn.gameState(), alter));
        scn.MoveCardsToDSSideOfTable(shield);
        assertEquals(CardSubtype.LOST, scn.game().getModifiersQuerying().getInterruptType(scn.gameState(), alter));
        assertEquals(CardSubtype.LOST, scn.game().getModifiersQuerying().getInterruptType(scn.gameState(), sense));
        assertEquals(CardSubtype.LOST, scn.game().getModifiersQuerying().getInterruptType(scn.gameState(), lsense));
    }
}
