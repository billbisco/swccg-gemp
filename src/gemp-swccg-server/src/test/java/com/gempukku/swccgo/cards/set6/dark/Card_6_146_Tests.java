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

/** Quick Reflexes */
public class Card_6_146_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "6_146"); // Quick Reflexes
                    put("hidden", "6_154"); // Hidden Weapons
                    put("blaster", "1_317"); // Imperial Blaster
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void QuickReflexesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Quick Reflexes", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** It is Dark Side's draw phase with the card on table and three cards in the Lost Pile. */
    private void SearchLostPile(VirtualTableScenario scn) {
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(1));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("hidden"), scn.GetDSCard("blaster"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn.SkipToPhase(Phase.DRAW);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Search Lost Pile");
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertEquals(2, scn.DSGetSelectableCount());
    }

    @Test
    public void QuickReflexesTakesHiddenWeaponsIntoHandFromLostPileForTwoForce() {
        var scn = GetScenario();
        scn.StartGame();
        SearchLostPile(scn);
        scn.DSChooseCard(scn.GetDSCard("hidden"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("hidden"));
    }

    @Test
    public void QuickReflexesDeploysBlasterFromLostPileForFree() {
        var scn = GetScenario();
        scn.StartGame();
        SearchLostPile(scn);
        int force = scn.GetDSForcePileCount();
        scn.DSChooseCard(scn.GetDSCard("blaster"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSFiller(1), scn.GetDSCard("blaster")));
        assertEquals(force, scn.GetDSForcePileCount());
    }
}
