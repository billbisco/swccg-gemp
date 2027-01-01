package com.gempukku.swccgo.cards.set6.dark;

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

public class Card_6_145_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("alter", "1_71");
                }},
                new HashMap<>() {{
                    put("exchange", "6_145");
                    put("broker", "7_176");
                    put("vader", "1_168");
                }},
                10,
                10,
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
    public void InformationExchangeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("exchange").getBlueprint();

        assertEquals("Information Exchange", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.JABBAS_PALACE);
        }});
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
    }


    /** Dark Side battles Luke at Marketplace with Vader and an information broker. */
    private void BattleWithBroker(VirtualTableScenario scn) {
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("exchange"));
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("broker"), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
    }

    @Test
    public void InformationExchangeDeploysOnYourSideOfTable() {
        var scn = GetScenario();
        var exchange = scn.GetDSCard("exchange");
        scn.StartGame();
        scn.MoveCardsToDSHand(exchange);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(exchange);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, exchange);
    }

    @Test
    public void InformationExchangeExaminesTopFourThenLosesOneForceToCancelBattle() {
        var scn = GetScenario();
        BattleWithBroker(scn);
        var top = scn.GetTopOfLSReserveDeck();
        int reserve = scn.GetLSReserveDeckCount();
        scn.DSUseCardAction(scn.GetDSCard("exchange"));
        assertEquals(4, scn.DSGetCardChoiceCount());
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        assertEquals(top, scn.GetTopOfLSReserveDeck());
        assertEquals(reserve, scn.GetLSReserveDeckCount());

        assertTrue(scn.DSDecisionAvailable("Lose 1 Force to cancel this battle?"));
        int lost = scn.GetDSLostPileCount();
        scn.DSChooseYes();
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        assertTrue(scn.AwaitingLSBattlePhaseActions());
    }

    @Test
    public void InformationExchangeMayExamineWithoutCancelingBattle() {
        var scn = GetScenario();
        BattleWithBroker(scn);
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(scn.GetDSCard("exchange"));
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertTrue(scn.IsActiveBattle());
        assertEquals(lost, scn.GetDSLostPileCount());
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void InformationExchangeCannotCancelBattleWithFewerThanFourCardsToExamine() {
        var scn = GetScenario();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("exchange"));
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("broker"), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSActivateForceCheat(scn.GetLSReserveDeckCount() - 3);
        assertEquals(3, scn.GetLSReserveDeckCount());
        scn.DSInitiateBattle(marketplace);
        scn.DSUseCardAction(scn.GetDSCard("exchange"));
        assertEquals(3, scn.DSGetCardChoiceCount());
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        scn.PassAllResponses();
        assertTrue(scn.IsActiveBattle());
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void InformationExchangeNeedsBrokerAtTheBattle() {
        var scn = GetScenario();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("exchange"));
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("broker"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("exchange")));
    }

    @Test
    public void InformationExchangeDoesNotWorkWhenOpponentInitiatesBattle() {
        var scn = GetScenario();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("exchange"));
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("broker"), scn.GetLSCard("luke"), scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(marketplace);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void InformationExchangeMayBeCanceledByAlter() {
        var scn = GetScenario();
        var exchange = scn.GetDSCard("exchange");
        var alter = scn.GetLSCard("alter");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(exchange);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(0);
        scn.LSPlayCard(alter);
        scn.LSChooseCard(exchange);
        if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke")))
            scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, exchange);
    }
}
