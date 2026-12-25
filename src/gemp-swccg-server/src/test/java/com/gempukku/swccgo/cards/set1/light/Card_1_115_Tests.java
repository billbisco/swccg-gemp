package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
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
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/** The Bith Shuffle */
public class Card_1_115_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_115"); // The Bith Shuffle
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TheBithShuffleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("The Bith Shuffle", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** The pile on table that the given card is on top of is chosen and shuffled. */
    private void Shuffle(VirtualTableScenario scn, PhysicalCardImpl topOfPile) {
        scn.LSPlayCard(scn.GetLSCard("card"), "Shuffle");
        scn.LSChooseCard(topOfPile);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void TheBithShuffleShufflesOpponentsReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        var before = new ArrayList<>(scn.GetDSReserveDeck());
        Shuffle(scn, scn.GetTopOfDSReserveDeck());
        var after = new ArrayList<>(scn.GetDSReserveDeck());
        assertEquals(before.size(), after.size());
        assertTrue(after.containsAll(before));
        assertNotEquals(before, after);
    }

    @Test
    public void TheBithShuffleShufflesOwnersLostPile() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(10));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        var before = new ArrayList<>(scn.GetLSLostPile());
        Shuffle(scn, scn.GetTopOfLSLostPile());
        var after = new ArrayList<>(scn.GetLSLostPile());
        assertTrue(after.containsAll(before));
        assertNotEquals(before, after);
    }
}
