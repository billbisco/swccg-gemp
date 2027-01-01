package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_068_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("vision", "4_68");
                }},
                new HashMap<>() {{
                    put("sense", "1_267");
                    put("sense2", "1_267");
                    put("alter", "1_234");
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
    public void VisoredVisionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("vision").getBlueprint();

        assertEquals("Visored Vision", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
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

    /** Opponent's Used Pile holds two copies of Sense and one of Alter; Light Side names Sense. */
    private void NameSense(VirtualTableScenario scn) {
        var vision = scn.GetLSCard("vision");
        var sense = scn.GetDSCard("sense");
        var sense2 = scn.GetDSCard("sense2");
        var alter = scn.GetDSCard("alter");
        scn.MoveCardsToLSHand(vision);
        scn.MoveCardsToTopOfDSUsedPile(sense, sense2, alter);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.MoveCardsToTopOfDSUsedPile(sense, sense2, alter);
        scn.LSPlayCard(vision);
        scn.LSChoose("Sense");
        scn.PassAllResponses();
        scn.LSDismissRevealedCards();
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
    }

    @Test
    public void VisoredVisionUsedMakesOpponentLoseOneForceForEachCopyFound() {
        var scn = GetScenario();
        var vision = scn.GetLSCard("vision");
        var sense = scn.GetDSCard("sense");
        var sense2 = scn.GetDSCard("sense2");
        var alter = scn.GetDSCard("alter");

        scn.StartGame();
        NameSense(scn);
        scn.LSChoose("USED");
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(2, scn.GetDSLostPileCount());
        assertInZone(Zone.USED_PILE, vision, sense, sense2, alter);
    }

    @Test
    public void VisoredVisionLostMakesEachCopyFoundLost() {
        var scn = GetScenario();
        var vision = scn.GetLSCard("vision");
        var sense = scn.GetDSCard("sense");
        var sense2 = scn.GetDSCard("sense2");
        var alter = scn.GetDSCard("alter");

        scn.StartGame();
        NameSense(scn);
        scn.LSChoose("LOST");
        scn.PassAllResponses();
        scn.DSChooseCard(sense); // the order in which they are lost
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, vision, sense, sense2);
        assertInZone(Zone.USED_PILE, alter);
    }
}
