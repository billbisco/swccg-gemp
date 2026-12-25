package com.gempukku.swccgo.cards.set6.light;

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

/** Yarna d'al' Gargan */
public class Card_6_059_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_59"); // Yarna d'al' Gargan
                    put("gift1", "1_108"); // Scomp Link Access
                    put("gift2", "1_108"); // Scomp Link Access
                }},
                new HashMap<>() {{
                    put("monnok", "2_135"); // Monnok
                    put("alter", "12_145"); // Alter
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void YarnaDalGarganStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Yarna d'al' Gargan", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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

    /** Light Side holds the given number of Rebel Troopers, and Dark Side plays Monnok to reveal that hand. */
    private void RevealHand(VirtualTableScenario scn, int troopers) {
        for (int i = 1; i <= troopers; i++) scn.MoveCardsToLSHand(scn.GetLSFiller(i));
        scn.MoveCardsToDSHand(scn.GetDSCard("monnok"));
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("monnok"), "Reveal opponent's hand");
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
    }

    @Test
    public void YarnaDalGarganProtectsNonUniqueCardsButNotInterruptsInHandFromMonnok() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("gift1"), scn.GetLSCard("gift2"));
        RevealHand(scn, 2);
        scn.LSChooseCard(scn.GetLSCard("gift1"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSFiller(1), scn.GetLSFiller(2));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("gift1")));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("gift2")));
    }

    @Test
    public void YarnaDalGarganLeavesNonUniqueCardsUnprotectedWhenNotOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        RevealHand(scn, 2);
        assertEquals(0, scn.GetLSHandCount());
    }

    @Test
    public void YarnaDalGarganProtectsHandOfTwelveCards() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        RevealHand(scn, 12);
        assertEquals(12, scn.GetLSHandCount());
    }

    @Test
    public void YarnaDalGarganDoesNotProtectHandOfThirteenCards() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        RevealHand(scn, 13);
        assertEquals(0, scn.GetLSHandCount());
    }

    @Test
    public void YarnaDalGarganIsImmuneToAlterOnlyWhileOwnerOccupiesTwoBattlegrounds() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSFiller(1), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSFiller(2));
        scn.DSPass();
        scn.LSPass();
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
    }
}
