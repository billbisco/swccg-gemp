package com.gempukku.swccgo.cards.set12.light;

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

/** Master Qui-Gon */
public class Card_12_016_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("saber", "11_49"); // Qui-Gon Jinn's Lightsaber
                    put("square", "12_74"); // Coruscant: Docking Bay
                    put("card", "12_16"); // Master Qui-Gon
                }},
                new HashMap<>() {{
                    put("maul", "11_54"); // Darth Maul
                    put("yab", "5_163"); // You Are Beaten
                    put("vader", "1_168"); // Darth Vader
                    put("vsaber", "1_324"); // Vader's Lightsaber
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MasterQuiGonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Master Qui-Gon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(6, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(7, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(8, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(9, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.JEDI_MASTER);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    @Test
    public void MasterQuiGonDeploysForTwoLessOnCoruscant() {
        for (boolean coruscant : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("square"));
            scn.MoveCardsToLSHand(scn.GetLSCard("card"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(8);
            scn.SkipToPhase(Phase.DEPLOY);
            int force = scn.GetLSForcePileCount();
            scn.LSDeployCardAndPassResponses(scn.GetLSCard("card"), coruscant ? scn.GetLSCard("square") : scn.GetDSStartingLocation());
            assertEquals(force - (coruscant ? 6 : 8), scn.GetLSForcePileCount());
        }
    }

    @Test
    public void MasterQuiGonReturnsToHandWithHisCardsForFourForceIfADarkJediIsOnTable() {
        for (boolean darkJedi : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            var quigon = scn.GetLSCard("card");
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), quigon);
            scn.AttachCardsTo(quigon, scn.GetLSCard("saber"));
            if (darkJedi)
                scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("maul"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(5);
            scn.SkipToPhase(Phase.MOVE);
            assertEquals(darkJedi, scn.LSCardActionAvailable(quigon, "Return to hand"));
            if (darkJedi) {
                int force = scn.GetLSForcePileCount();
                scn.LSUseCardAction(quigon, "Return to hand");
                scn.PassAllResponses();
                assertInHand(quigon, scn.GetLSCard("saber"));
                assertEquals(force - 4, scn.GetLSForcePileCount());
            }
        }
    }

    @Test
    public void MasterQuiGonIsImmuneToAttritionAndYouAreBeaten() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("vsaber"));
        assertTrue(scn.IsImmuneToAttrition(scn.GetLSCard("card")));
        scn.MoveCardsToDSHand(scn.GetDSCard("yab"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("yab"), "Prevent"));
    }
}
