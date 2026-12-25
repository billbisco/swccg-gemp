package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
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
import static org.junit.Assert.assertTrue;

/** The Empire's Back */
public class Card_1_272_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "1_272"); // The Empire's Back
                    put("vader", "1_168"); // Darth Vader
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("motti", "1_164"); // Admiral Motti
                    put("tagge", "1_178"); // General Tagge
                    put("evram", "2_97"); // Mosep
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TheEmpiresBackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("The Empire's Back", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TheEmpiresBackRetrievesOneOfTheFourFromLostPileForTwoForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("vader"), scn.GetDSCard("tarkin"), scn.GetDSCard("motti"), scn.GetDSCard("tagge"), scn.GetDSCard("evram"));
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("card"), "Retrieve");
        scn.PassAllResponses();
        assertEquals(4, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("motti"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("motti")));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void TheEmpiresBackTakesOneOfTheFourIntoHandFromReserveDeckForFourForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("vader"), scn.GetDSCard("tarkin"), scn.GetDSCard("motti"), scn.GetDSCard("tagge"), scn.GetDSCard("evram"));
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("card"), "Take");
        scn.PassAllResponses();
        assertEquals(4, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("tarkin"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("tarkin"));
        assertEquals(force - 4, scn.GetDSForcePileCount());
    }
}
