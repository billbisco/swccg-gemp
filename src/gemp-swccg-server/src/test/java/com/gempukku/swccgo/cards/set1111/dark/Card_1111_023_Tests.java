package com.gempukku.swccgo.cards.set1111.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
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
import static org.junit.Assert.assertTrue;

public class Card_1111_023_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("ready", "1111_23");
                    put("prepared", "9_139");
                    put("day", "1106_26");
                    put("trooper", "1_194");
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
    public void HeIsNotReadyStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ready").getBlueprint();
        assertEquals("He Is Not Ready", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void HeIsNotReadySitsOnTableImmuneToAlter() {
        var scn = GetScenario();
        var ready = scn.GetDSCard("ready");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(ready);
        assertInZone(Zone.SIDE_OF_TABLE, ready);
        assertTrue(ready.getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    /** Prepared Defenses starts these Effects; the opponent has drawn a starting hand. */
    private VirtualTableScenario StartedWith(String... effects) {
        var scn = GetScenario();
        scn.StartGame(false);
        scn.DSChooseCard(scn.GetDSCard("prepared"));
        for (String effect : effects) {
            scn.DSChooseCard(scn.GetDSCard(effect));
        }
        if (effects.length < 3 && !scn.AwaitingDSActivatePhaseActions() && !scn.LSAnyDecisionsAvailable())
            scn.DSPass();
        return scn;
    }

    @Test
    public void HeIsNotReadyMakesOpponentKeepOnlyFiveCardsOfStartingHand() {
        var scn = StartedWith("ready");
        assertEquals(8, scn.GetLSHandCount());
        for (int i = 0; i < 3; i++) {
            scn.LSChooseCard((PhysicalCardImpl) scn.GetLSHand().getFirst());
            scn.PassAllResponses();
        }
        assertEquals(5, scn.GetLSHandCount());
        // Re-circulated
        assertEquals(0, scn.GetLSUsedPileCount());
        assertTrue(scn.AwaitingDSActivatePhaseActions());
        assertEquals(8, scn.GetDSHandCount());
    }

    @Test
    public void HeIsNotReadyDoesNothingWhenYouAlsoDeployedAnotherEffect() {
        var scn = StartedWith("ready", "day");
        assertTrue(scn.AwaitingDSActivatePhaseActions());
        assertEquals(8, scn.GetLSHandCount());
    }

    @Test
    public void HeIsNotReadyDoesNothingWhenDeployedLater() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("ready"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("ready"));
        scn.PassAllResponses();
        for (int i = 1; i <= 8; i++)
            scn.MoveCardsToLSHand(scn.GetLSFiller(i));
        int hand = scn.GetLSHandCount();
        assertTrue(hand >= 8);
        scn.SkipToLSTurn();
        assertEquals(hand, scn.GetLSHandCount());
        assertTrue(scn.AwaitingLSActivatePhaseActions());
    }
}
