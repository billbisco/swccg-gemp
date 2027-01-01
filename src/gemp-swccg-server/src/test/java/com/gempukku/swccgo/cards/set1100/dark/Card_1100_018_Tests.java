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

public class Card_1100_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("anger", "4_16");
                    put("other", "8_35");
                }},
                new HashMap<>() {{
                    put("shield", "1100_18");
                    put("defense", "4_125");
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
    public void YouCannotHideForeverStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shield").getBlueprint();

        assertEquals("You Cannot Hide Forever", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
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
    public void YouCannotHideForeverPlaysOnTable() {
        var scn = GetScenario();
        var shield = scn.GetDSCard("shield");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shield);
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }

    @Test
    public void YouCannotHideForeverCancelsAnInsertCardOpponentJustInserted() {
        var scn = GetScenario();
        var anger = scn.GetLSCard("anger");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.MoveCardsToLSHand(anger);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(anger);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, anger);
        assertFalse(anger.isInserted());
    }

    @Test
    public void YouCannotHideForeverInsertCardIsInsertedWithoutTheShield() {
        var scn = GetScenario();
        var anger = scn.GetLSCard("anger");
        scn.StartGame();
        scn.MoveCardsToLSHand(anger);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(anger);
        scn.PassAllResponses();
        assertTrue(anger.isInserted());
    }

    @Test
    public void YouCannotHideForeverCancelsYourOwnInsertCard() {
        var scn = GetScenario();
        var defense = scn.GetDSCard("defense");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.MoveCardsToDSHand(defense);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPlayCard(defense);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, defense);
        assertFalse(defense.isInserted());
    }

    @Test
    public void YouCannotHideForeverDoesNotCancelAnotherEffect() {
        var scn = GetScenario();
        var other = scn.GetLSCard("other");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.MoveCardsToLSHand(other);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        scn.LSPlayCard(other);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, other);
    }

    /** Opponent's Anger, Fear, Aggression, inserted earlier, reaches the top of your Reserve Deck while you activate. */
    private VirtualTableScenario insertCardIsRevealed(boolean withShield) {
        var scn = GetScenario();
        var anger = scn.GetLSCard("anger");
        scn.StartGame();
        if (withShield) {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        }
        scn.MoveCardsToTopOfDSReserveDeck(anger, scn.GetDSFiller(1));
        anger.setInserted(true);
        scn.DSChooseAction("Activate Force");
        scn.DSDecided(1);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, anger);
        scn.LSPass();
        scn.DSPass();
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSPass();
        scn.LSPass();
        return scn;
    }

    @Test
    public void YouCannotHideForeverRevealedInsertCardWorksWithoutTheShield() {
        var scn = insertCardIsRevealed(false);
        scn.PassAllResponsesUntil("Force to lose");
        assertTrue(scn.AwaitingDSForceLossPayment());
    }

    @Test
    public void YouCannotHideForeverCancelsAnInsertCardJustRevealed() {
        var scn = insertCardIsRevealed(true);
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertEquals(Phase.MOVE, scn.GetCurrentPhase());
    }
}
