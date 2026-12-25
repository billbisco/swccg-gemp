package com.gempukku.swccgo.cards.set13.light;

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

public class Card_13_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shield", "13_15");
                    put("stew", "1_72");
                    put("lsense", "1_109");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("sense", "1_267");
                    put("alter", "1_234");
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
    public void DoOrDoNotStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("shield").getBlueprint();

        assertEquals("Do, Or Do Not", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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

    /** Dark Side plays Sense against Beru Stew with the given destiny. */
    private VirtualTableScenario PlaySense(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("stew"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);
        scn.LSPlayCard(scn.GetLSCard("stew"));
        scn.DSPlayCard(scn.GetDSCard("sense"));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void DoOrDoNotMakesPlayerLoseTwoForceAfterASuccessfulSense() {
        var scn = PlaySense(1);
        assertTrue(scn.AwaitingDSForceLossPayment());
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("sense"));
    }

    @Test
    public void DoOrDoNotCostsNothingAfterAnUnsuccessfulSense() {
        var scn = PlaySense(7);
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("sense"));
    }

    @Test
    public void DoOrDoNotMakesSenseAndAlterLostInterrupts() {
        var scn = GetScenario();
        var shield = scn.GetLSCard("shield");
        var lsense = scn.GetLSCard("lsense");
        var sense = scn.GetDSCard("sense");
        var alter = scn.GetDSCard("alter");

        scn.StartGame();
        scn.MoveCardsToDSHand(alter, sense);
        scn.MoveCardsToLSHand(lsense);
        assertEquals(CardSubtype.USED, scn.game().getModifiersQuerying().getInterruptType(scn.gameState(), alter));
        scn.MoveCardsToLSSideOfTable(shield);
        assertEquals(CardSubtype.LOST, scn.game().getModifiersQuerying().getInterruptType(scn.gameState(), alter));
        assertEquals(CardSubtype.LOST, scn.game().getModifiersQuerying().getInterruptType(scn.gameState(), sense));
        assertEquals(CardSubtype.LOST, scn.game().getModifiersQuerying().getInterruptType(scn.gameState(), lsense));
    }
}
