package com.gempukku.swccgo.cards.set1.dark;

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

/** Ommni Box */
public class Card_1_262_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "1_262"); // Ommni Box
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void OmmniBoxStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Ommni Box", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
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
        scn.DSPlayCard(scn.GetDSCard("card"), "Shuffle");
        scn.DSChooseCard(topOfPile);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void OmmniBoxShufflesOpponentsReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        var before = new ArrayList<>(scn.GetLSReserveDeck());
        Shuffle(scn, scn.GetTopOfLSReserveDeck());
        var after = new ArrayList<>(scn.GetLSReserveDeck());
        assertEquals(before.size(), after.size());
        assertTrue(after.containsAll(before));
        assertNotEquals(before, after);
    }

    @Test
    public void OmmniBoxShufflesOwnersLostPile() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFillerRange(10).toArray(new PhysicalCardImpl[0]));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        var before = new ArrayList<>(scn.GetDSLostPile());
        Shuffle(scn, scn.GetTopOfDSLostPile());
        var after = new ArrayList<>(scn.GetDSLostPile());
        assertTrue(after.containsAll(before));
        assertNotEquals(before, after);
    }
}
