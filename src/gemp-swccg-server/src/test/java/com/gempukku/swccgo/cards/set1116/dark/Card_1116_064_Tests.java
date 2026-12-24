package com.gempukku.swccgo.cards.set1116.dark;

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

public class Card_1116_064_Tests {
    /** Plays the card as the Starting Interrupt and draws the given number of cards. */
    private static StartingSetup startingWith(int cards) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() { return new HashMap<>(); }

            @Override
            public void Setup(VirtualTableScenario scn) {
                scn.DSExpectDecision("Choose starting interrupt");
                scn.DSChooseCard(scn.GetDSCard("card"));
                scn.DSExpectDecision("Choose number of cards to draw in starting hand");
                assertEquals(8, scn.DSGetChoiceMin());
                assertEquals(12, scn.DSGetChoiceMax());
                scn.DSDecided(cards);
                scn.PassAllResponses();
            }
        };
    }

    private VirtualTableScenario GetScenario() {
        return GetScenario(StartingSetup.DeclineDSStartingInterrupt);
    }

    private VirtualTableScenario GetScenario(StartingSetup startingInterrupt) {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("card", "1116_64");
                    put("effect", "8_126");
                    put("notImmune", "1_210");
                    put("withCost", "12_132");
                    put("conditional", "6_150");
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                startingInterrupt,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void SurfaceDefenseVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("card").getBlueprint();
        assertEquals("Surface Defense", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, bp.getUniqueness());
        assertEquals(5, bp.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_STARTING, bp.getCardSubtype());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>());
    }

    /** True if the shown card may be chosen (a Reserve Deck search shows every card, legal or not). */
    private boolean canSelect(VirtualTableScenario scn, PhysicalCardImpl card) {
        int index = scn.DSGetBPChoices().indexOf(card.getBlueprintId(true));
        return index >= 0 && Boolean.parseBoolean(scn.DSGetADParamAsList("selectable").get(index));
    }

    private static final String DEPLOY = "Deploy an Effect from Reserve Deck";

    @Test
    public void SurfaceDefenseVUsesOneForceToDeployFreeEffectAlwaysImmuneToAlterOnTable() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveCardsToDSHand(card);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(card, DEPLOY);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertTrue(canSelect(scn, scn.GetDSCard("effect")));
        assertFalse(canSelect(scn, scn.GetDSCard("notImmune")));
        assertFalse(canSelect(scn, scn.GetDSCard("withCost")));
        assertFalse(canSelect(scn, scn.GetDSCard("conditional")));
        scn.DSChooseCard(scn.GetDSCard("effect"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("effect"));
        assertTrue(scn.GetDSUsedPile().contains(card));
    }

    private void checkStartingHand(int cards) {
        var scn = GetScenario(startingWith(cards));
        scn.StartGame(false);
        assertEquals(cards, scn.GetDSHandCount());
        assertEquals(8, scn.GetLSHandCount());
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("card"));
    }

    @Test
    public void SurfaceDefenseVDrawsUpToTwelveCardsInStartingHandAndReturnsToReserveDeck() {
        checkStartingHand(12);
    }

    @Test
    public void SurfaceDefenseVMayStopAtEightCardsInStartingHand() {
        checkStartingHand(8);
    }

    @Test
    public void SurfaceDefenseVDrawsNormalStartingHandWhenNotPlayed() {
        var scn = GetScenario();
        scn.StartGame(false);
        assertEquals(8, scn.GetDSHandCount());
    }
}
