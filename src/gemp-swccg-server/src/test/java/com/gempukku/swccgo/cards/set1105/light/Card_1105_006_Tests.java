package com.gempukku.swccgo.cards.set1105.light;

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
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1105_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("flash", "1105_6");
                    put("luke", "1_19");
                    put("other", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                10, 10,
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
    public void FlashOfInsightStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("flash").getBlueprint();

        assertEquals("Flash Of Insight", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void FlashOfInsightOnTableRevealsTopOfReserveDeck() {
        var scn = GetScenario();
        var flash = scn.GetLSCard("flash");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(flash);
        assertInZone(Zone.SIDE_OF_TABLE, flash);
        assertTrue(scn.game().getModifiersQuerying().hasFlagActive(
                scn.gameState(), ModifierFlag.TOP_OF_RESERVE_DECK_REVEALED, scn.LS));
    }

    @Test
    public void FlashOfInsightRevealsOnlyYourReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("flash"));
        assertFalse(scn.game().getModifiersQuerying().hasFlagActive(
                scn.gameState(), ModifierFlag.TOP_OF_RESERVE_DECK_REVEALED, scn.DS));
    }

    private VirtualTableScenario withFlashAndALostCard() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("flash"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("other"));
        return scn;
    }

    @Test
    public void FlashOfInsightInYourDrawPhaseGoesToUsedPileAndRetrievesOneForce() {
        var scn = withFlashAndALostCard();
        scn.SkipToLSTurn(Phase.DRAW);
        scn.LSUseCardAction(scn.GetLSCard("flash"));
        scn.PassAllResponsesUntil("Retrieve 1 Force?");
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("flash")));
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("other")));
        assertEquals(0, scn.GetLSLostPileCount());
    }

    @Test
    public void FlashOfInsightRetrievalMayBeDeclined() {
        var scn = withFlashAndALostCard();
        scn.SkipToLSTurn(Phase.DRAW);
        scn.LSUseCardAction(scn.GetLSCard("flash"));
        scn.PassAllResponsesUntil("Retrieve 1 Force?");
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("flash")));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("other"));
    }

    @Test
    public void FlashOfInsightCannotStayOnTableAfterYourDrawPhase() {
        var scn = withFlashAndALostCard();
        scn.SkipToLSTurn(Phase.DRAW);
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponsesUntil("Retrieve 1 Force?");
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("flash").getZone().isInPlay());
        assertEquals(0, scn.GetLSLostPileCount());
    }

    @Test
    public void FlashOfInsightStaysOnTableDuringOpponentsDrawPhaseAndYourOtherPhases() {
        var scn = withFlashAndALostCard();
        var flash = scn.GetLSCard("flash");
        scn.SkipToPhase(Phase.DRAW);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(flash));
        scn.SkipToLSTurn(Phase.MOVE);
        assertInZone(Zone.SIDE_OF_TABLE, flash);
        assertFalse(scn.LSCardActionAvailable(flash));
    }
}
