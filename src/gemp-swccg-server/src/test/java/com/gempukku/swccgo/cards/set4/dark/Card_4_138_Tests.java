package com.gempukku.swccgo.cards.set4.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/** Close Call */
public class Card_4_138_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("cantina", "1_128"); // Tatooine: Cantina
                    put("biggs", "1_3"); // Biggs Darklighter
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "4_138"); // Close Call
                    put("system", "1_282"); // Dantooine
                    put("field", "4_155"); // Asteroid Field
                    put("tie", "1_304"); // TIE Fighter
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CloseCallStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Close Call", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void CloseCallCancelsAsteroidDestinyAndCausesItToBeDrawnAgain() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveLocationToTable(scn.GetDSCard("field"));
        scn.MoveCardsToLocation(scn.GetDSCard("field"), scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(scn.GetDSCard("tie"), "Draw asteroid destiny");
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("card"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayCard(scn.GetDSCard("card"), "Cancel destiny");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("field"), scn.GetDSCard("tie"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
    }

    /** The Dark Side plays the Interrupt with the given cards on top of Light Side's Reserve Deck, Force Pile and Used Pile. */
    private void RevealTopCards(VirtualTableScenario scn, PhysicalCardImpl reserve, PhysicalCardImpl force, PhysicalCardImpl used) {
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToTopOfOwnUsedPile(used);
        scn.MoveCardsToTopOfOwnForcePile(force);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(reserve);
        scn.DSPlayCard(scn.GetDSCard("card"), "Reveal top");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
    }

    @Test
    public void CloseCallLosesOnlyRevealedCardWithLowestDestinyGreaterThanZero() {
        var scn = GetScenario();
        scn.StartGame();
        RevealTopCards(scn, scn.GetLSCard("biggs"), scn.GetLSCard("luke"), scn.GetLSCard("cantina"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("luke"));
        assertEquals(1, scn.GetLSLostPileCount());
        assertEquals(scn.GetLSCard("biggs"), scn.GetTopOfLSReserveDeck());
        assertEquals(scn.GetLSCard("cantina"), scn.GetTopOfLSUsedPile());
        assertEquals(2, scn.GetDSLostPileCount());
    }
}
