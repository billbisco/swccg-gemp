package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Yoda, Master Of The Force */
public class Card_13_048_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "13_48"); // Yoda, Master Of The Force
                    put("sense", "1_109"); // Sense
                    put("control", "4_48"); // Control
                    put("alter", "1_71"); // Alter
                    put("coruscantDockingBay", "12_74"); // Coruscant: Docking Bay
                    put("obiwan", "108_4"); // Obi-Wan With Lightsaber
                    put("kiAdiMundi", "12_10"); // Ki-Adi-Mundi
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.LSStartingLocation("12_81"), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void YodaMasterOfTheForceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Yoda, Master Of The Force", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(7, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(7, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.JEDI_MASTER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JEDI_COUNCIL_MEMBER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.YODA);
        }});
    }

    @Test
    public void YodaMasterOfTheForceDeploysOnlyToNabooOrCoruscant() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("coruscantDockingBay"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("han"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("coruscantDockingBay")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        scn.LSChooseCard(scn.GetLSCard("coruscantDockingBay"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("coruscantDockingBay"), scn.GetLSCard("card"));
    }

    private float GetImmunity(VirtualTableScenario scn, String character) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard(character));
    }

    @Test
    public void YodaMasterOfTheForceMakesYourJediPresentImmuneToAttrition() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("obiwan"), scn.GetLSCard("kiAdiMundi"), scn.GetLSCard("han"));
        assertEquals(4, GetImmunity(scn, "obiwan"), VirtualTableScenario.epsilon);
        assertEquals(5, GetImmunity(scn, "kiAdiMundi"), VirtualTableScenario.epsilon);
        assertEquals(0, GetImmunity(scn, "han"), VirtualTableScenario.epsilon);
    }

    @Test
    public void YodaMasterOfTheForceDoesNotMakeJediElsewhereImmuneToAttrition() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"), scn.GetLSCard("kiAdiMundi"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(0, GetImmunity(scn, "obiwan"), VirtualTableScenario.epsilon);
        assertEquals(0, GetImmunity(scn, "kiAdiMundi"), VirtualTableScenario.epsilon);
    }

    @Test
    public void YodaMasterOfTheForceIsImmuneToAttrition() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(Float.MAX_VALUE, GetImmunity(scn, "card"), VirtualTableScenario.epsilon);
    }

    private VirtualTableScenario TakeIntoHand(String chosen) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("sense"), scn.GetLSCard("control"), scn.GetLSCard("alter"));
        scn.LSUseCardAction(scn.GetLSCard("card"));
        assertEquals(3, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard(chosen));
        scn.PassAllResponses();
        assertInZone(Zone.HAND, scn.GetLSCard(chosen));
        assertEquals(1, scn.GetLSHandCount());
        return scn;
    }

    @Test
    public void YodaMasterOfTheForceMayTakeSenseIntoHandOncePerGame() {
        var scn = TakeIntoHand("sense");
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void YodaMasterOfTheForceMayTakeControlIntoHand() {
        TakeIntoHand("control");
    }

    @Test
    public void YodaMasterOfTheForceMayTakeAlterIntoHand() {
        TakeIntoHand("alter");
    }
}
