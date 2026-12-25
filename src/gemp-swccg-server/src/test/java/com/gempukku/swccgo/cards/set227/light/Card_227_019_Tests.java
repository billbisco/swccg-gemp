package com.gempukku.swccgo.cards.set227.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_227_019_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "227_19");
                    put("luke", "4_1");
                    put("clearing", "4_85");
                    put("sense", "1_109");
                    put("other", "1_28");
                    put("yoda", "4_2");
                    put("ahsoka", "211_59");
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("fett", "5_91");
                    put("barrier", "1_249");
                    put("leader", "2_140");
                    put("sense", "1_267");
                    put("alter", "1_234");
                    put("have", "1_248");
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
    public void DoOrDoNotAndWiseAdviceVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Do, Or Do Not & Wise Advice", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_27, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_27);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DoOrDoNotAndWiseAdviceVMakesSenseLostInterrupt() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("have"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPlayCard(scn.GetDSCard("have"));
        scn.PrepareLSDestiny(7);
        scn.LSPlayCard(scn.GetLSCard("sense"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("sense"));
    }

    @Test
    public void DoOrDoNotAndWiseAdviceVMakesPlayerLoseTwoForceForSuccessfulSenseDestiny() {
        for (boolean success : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
            scn.MoveCardsToDSHand(scn.GetDSCard("have"));
            scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            scn.DSPlayCard(scn.GetDSCard("have"));
            scn.PrepareLSDestiny(success ? 1 : 7);
            scn.LSPlayCard(scn.GetLSCard("sense"));
            scn.LSChooseCard(scn.GetLSCard("luke"));
            scn.PassAllResponses();
            assertEquals(success, scn.AwaitingLSForceLossPayment());
        }
    }

    @Test
    public void DoOrDoNotAndWiseAdviceVDeploysBogClearing() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("clearing"), scn.GetLSCard("other"));
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("clearing"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("clearing").getZone().isInPlay());
    }

    @Test
    public void DoOrDoNotAndWiseAdviceVMakesDagobahLukePadawanWhoMovesForFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("other"));
        assertFalse(Filters.padawan.accepts(scn.game(), scn.GetLSCard("luke")));
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        assertTrue(Filters.padawan.accepts(scn.game(), scn.GetLSCard("luke")));
        assertFalse(Filters.padawan.accepts(scn.game(), scn.GetLSCard("other")));
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("luke"), Title.Imperial_Barrier));
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("luke"), Title.Stunning_Leader));
        assertFalse(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("other"), Title.Imperial_Barrier));
        assertEquals(0, scn.game().getModifiersQuerying().getMoveUsingLandspeedCost(scn.gameState(), scn.GetLSCard("luke"), scn.GetLSStartingLocation(), scn.GetDSStartingLocation(), false, 0), scn.epsilon);
        assertEquals(1, scn.game().getModifiersQuerying().getMoveUsingLandspeedCost(scn.gameState(), scn.GetLSCard("other"), scn.GetLSStartingLocation(), scn.GetDSStartingLocation(), false, 0), scn.epsilon);
    }

    @Test
    public void DoOrDoNotAndWiseAdviceVMayLoseOneForceToCancelInterruptOnceWhileDagobahLukeInBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("have"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPlayCard(scn.GetDSCard("have"));
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSLostPileCount());
        assertEquals(1, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("have"));
    }
}
