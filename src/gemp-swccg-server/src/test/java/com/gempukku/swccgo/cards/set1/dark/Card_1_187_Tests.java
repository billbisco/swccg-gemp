package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** M'iiyoom Onith */
public class Card_1_187_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("rebel", "1_28"); // Rebel Trooper
                    put("momaw", "1_20"); // Momaw Nadon
                    put("leesub", "1_16"); // Leesub Sirln
                    put("threepio", "1_5"); // C-3PO (See-Threepio)
                }},
                new HashMap<>() {{
                    put("card", "1_187"); // M'iiyoom Onith
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MiiyoomOnithStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("M'iiyoom Onith", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
        assertEquals(Species.HNEMTHE, card.getSpecies());
    }

    @Test
    public void MiiyoomOnithRevealsHandForForceEqualToCardsThereAndUniqueMaleRebelsAndAliensAreLost() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetLSCard("rebel"), scn.GetLSCard("momaw"), scn.GetLSCard("leesub"), scn.GetLSCard("threepio"));
        scn.EnsureDSForcePile(7);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Reveal");
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(force - 6, scn.GetDSForcePileCount());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("luke"), scn.GetLSCard("momaw"));
        assertInHand(scn.GetLSCard("leia"), scn.GetLSCard("rebel"), scn.GetLSCard("leesub"), scn.GetLSCard("threepio"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void MiiyoomOnithMayNotRevealHandWithoutEnoughForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetLSCard("rebel"), scn.GetLSCard("momaw"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertEquals(3, scn.GetDSForcePileCount());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Reveal"));
    }
}
