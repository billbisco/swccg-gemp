package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardSubtype;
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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_241_Tests {
    /** Plays the card as the Starting Interrupt, draws 8 cards and then goes on to the given number. */
    private static StartingSetup startingWith(int cards) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() { return new HashMap<>(); }

            @Override
            public void Setup(VirtualTableScenario scn) {
                scn.LSExpectDecision("Choose starting interrupt");
                scn.LSChooseCard(scn.GetLSCard("card"));
                scn.PassAllResponses();
                for (int drawn = 8; drawn < 12; drawn++) {
                    scn.LSExpectDecision("Draw another card into your starting hand (up to " + (12 - drawn) + " more)?");
                    assertEquals(drawn, scn.GetLSHandCount());
                    if (drawn == cards) {
                        scn.LSChooseNo();
                        break;
                    }
                    scn.LSChooseYes();
                }
                assertFalse(scn.LSDecisionAvailable("Draw another card"));
            }
        };
    }

    private VirtualTableScenario GetScenario() {
        return GetScenario(StartingSetup.DeclineLSStartingInterrupt);
    }

    private VirtualTableScenario GetScenario(StartingSetup startingInterrupt) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "601_241");
                    put("effect", "7_60");
                    put("notImmune", "8_38");
                    put("withCost", "12_49");
                    put("conditional", "7_72");
                }},
                new HashMap<>(),
                30, 30,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                startingInterrupt,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DontTreadOnMeVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("card").getBlueprint();
        assertEquals("Don't Tread On Me", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.LIGHT, bp.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, bp.getUniqueness());
        assertEquals(5, bp.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_STARTING, bp.getCardSubtype());
        assertEquals(ExpansionSet.LEGACY, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.LEGACY_BLOCK_1);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>());
    }

    /** True if the shown card may be chosen (a Reserve Deck search shows every card, legal or not). */
    private boolean canSelect(VirtualTableScenario scn, PhysicalCardImpl card) {
        int index = scn.LSGetBPChoices().indexOf(card.getBlueprintId(true));
        return index >= 0 && Boolean.parseBoolean(scn.LSGetADParamAsList("selectable").get(index));
    }

    private static final String DEPLOY = "Deploy an Effect from Reserve Deck";

    @Test
    public void DontTreadOnMeVUsesOneForceToDeployFreeEffectAlwaysImmuneToAlterOnTable() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        scn.StartGame();
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(card, DEPLOY);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertTrue(canSelect(scn, scn.GetLSCard("effect")));
        assertFalse(canSelect(scn, scn.GetLSCard("notImmune")));
        assertFalse(canSelect(scn, scn.GetLSCard("withCost")));
        assertFalse(canSelect(scn, scn.GetLSCard("conditional")));
        scn.LSChooseCard(scn.GetLSCard("effect"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("effect"));
        assertTrue(scn.GetLSUsedPile().contains(card));
    }

    private void checkStartingHand(int cards) {
        var scn = GetScenario(startingWith(cards));
        scn.StartGame(false);
        assertEquals(cards, scn.GetLSHandCount());
        assertEquals(8, scn.GetDSHandCount());
        // It went to Reserve Deck before the hand was drawn, so it may have been drawn
        assertTrue(scn.GetLSHand().contains(scn.GetLSCard("card")) || scn.gameState().getReserveDeck(scn.LS).contains(scn.GetLSCard("card")));
        assertEquals(0, scn.GetLSLostPileCount());
        assertEquals(0, scn.GetLSUsedPileCount());
    }

    @Test
    public void DontTreadOnMeVDrawsUpToTwelveCardsInStartingHandAndReturnsToReserveDeck() {
        checkStartingHand(12);
    }

    @Test
    public void DontTreadOnMeVMayStopAtEightCardsInStartingHand() {
        checkStartingHand(8);
    }

    @Test
    public void DontTreadOnMeVMayStopAfterTwoMoreCardsInStartingHand() {
        checkStartingHand(10);
    }

    @Test
    public void DontTreadOnMeVDrawsNormalStartingHandWhenNotPlayed() {
        var scn = GetScenario();
        scn.StartGame(false);
        assertEquals(8, scn.GetLSHandCount());
    }
}
