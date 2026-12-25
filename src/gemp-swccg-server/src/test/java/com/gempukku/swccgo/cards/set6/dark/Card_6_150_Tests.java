package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Well Guarded */
public class Card_6_150_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("grimtaash", "2_49"); // Grimtaash
                    put("alter", "12_54"); // Alter
                    put("obi", "1_21"); // Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("card", "6_150"); // Well Guarded
                    put("elis1", "1_243"); // Elis Helrot
                    put("elis2", "1_243"); // Elis Helrot
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WellGuardedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Well Guarded", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side holds the given number of Stormtroopers, and Light Side plays Grimtaash to reveal that hand. */
    private void RevealHand(VirtualTableScenario scn, int troopers) {
        for (int i = 1; i <= troopers; i++) scn.MoveCardsToDSHand(scn.GetDSFiller(i));
        scn.MoveCardsToLSHand(scn.GetLSCard("grimtaash"));
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("grimtaash"), "Reveal opponent's hand");
        scn.PassAllResponses();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
    }

    @Test
    public void WellGuardedProtectsNonUniqueCardsButNotInterruptsInHandFromGrimtaash() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("elis1"), scn.GetDSCard("elis2"));
        RevealHand(scn, 2);
        scn.DSChooseCard(scn.GetDSCard("elis1"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSFiller(1), scn.GetDSFiller(2));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("elis1")));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("elis2")));
    }

    @Test
    public void WellGuardedLeavesNonUniqueCardsUnprotectedWhenNotOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        RevealHand(scn, 2);
        assertEquals(0, scn.GetDSHandCount());
    }

    @Test
    public void WellGuardedProtectsHandOfTwelveCards() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        RevealHand(scn, 12);
        assertEquals(12, scn.GetDSHandCount());
    }

    @Test
    public void WellGuardedDoesNotProtectHandOfThirteenCards() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        RevealHand(scn, 13);
        assertEquals(0, scn.GetDSHandCount());
    }

    @Test
    public void WellGuardedIsImmuneToAlterOnlyWhileOwnerOccupiesTwoBattlegrounds() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(1), scn.GetLSCard("obi"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSFiller(2));
        scn.LSPass();
        scn.DSPass();
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
    }
}
