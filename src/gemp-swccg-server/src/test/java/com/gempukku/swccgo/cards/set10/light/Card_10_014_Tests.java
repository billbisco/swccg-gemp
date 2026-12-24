package com.gempukku.swccgo.cards.set10.light;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** No Questions Asked */
public class Card_10_014_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("order", "10_14"); // No Questions Asked
                    put("falcon", "1_143"); // Millennium Falcon
                    put("outrider", "10_17"); // Outrider
                    put("chewie", "2_3"); // Chewbacca
                    put("boshek", "1_4"); // BoShek
                    put("han", "1_11"); // Han Solo
                    put("blaster", "1_152"); // Blaster
                    put("luke", "1_19"); // Luke Skywalker
                    put("system", "1_127"); // Tatooine
                    put("eisley", "1_133"); // Tatooine: Mos Eisley
                    put("camp", "1_131"); // Tatooine: Jawa Camp
                    put("xwing", "1_146"); // X-wing
                    put("field", "4_81"); // Asteroid Field
                }},
                new HashMap<>() {{
                    put("slave", "5_177"); // Slave I
                    put("bossk", "4_92"); // Bossk
                    put("fett", "109_8"); // Boba Fett In Slave I
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void NoQuestionsAskedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("order").getBlueprint();

        assertEquals("No Questions Asked", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ADMIRALS_ORDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ADMIRALS_ORDER);
            add(Icon.REFLECTIONS_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private void PutOnTable(VirtualTableScenario scn, String... names) {
        for (String name : names)
            scn.MoveLocationToTable(scn.GetLSCard(name));
    }

    private float GetForceGeneration(VirtualTableScenario scn, PhysicalCardImpl location, String player) {
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), location, player);
    }

    @Test
    public void NoQuestionsAskedAddsOneToForceGenerationAtSectorsForEachPlayerThatOccupies() {
        var scn = GetScenario();
        var field = scn.GetLSCard("field");
        scn.StartGame();
        PutOnTable(scn, "system", "field");
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("order"));
        assertEquals(1, GetForceGeneration(scn, field, scn.LS), scn.epsilon);
        assertEquals(1, GetForceGeneration(scn, field, scn.DS), scn.epsilon);

        scn.MoveCardsToLocation(field, scn.GetDSCard("tie"));
        assertEquals(1, GetForceGeneration(scn, field, scn.LS), scn.epsilon);
        assertEquals(2, GetForceGeneration(scn, field, scn.DS), scn.epsilon);

        scn.MoveCardsToLocation(field, scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("chewie"));
        assertEquals(2, GetForceGeneration(scn, field, scn.LS), scn.epsilon);
        assertEquals(2, GetForceGeneration(scn, field, scn.DS), scn.epsilon);

        // a system is not a sector
        scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetLSCard("falcon"));
        assertEquals(2, GetForceGeneration(scn, scn.GetLSCard("system"), scn.LS), scn.epsilon);
        assertEquals(1, GetForceGeneration(scn, field, scn.LS), scn.epsilon);
    }

    private float GetImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void NoQuestionsAskedMakesIndependentStarshipsWithAlienPilotImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        var slave = scn.GetDSCard("slave");
        var outrider = scn.GetLSCard("outrider");
        var system = scn.GetLSCard("system");
        scn.StartGame();
        PutOnTable(scn, "system");
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("order"));
        scn.MoveCardsToLocation(system, slave, outrider);
        assertEquals(0, GetImmunity(scn, slave), scn.epsilon);

        // "any": also the opponent's
        scn.BoardAsPilot(slave, scn.GetDSCard("bossk"));
        assertEquals(4, GetImmunity(scn, slave), scn.epsilon);

        // a Rebel pilot is not an alien pilot
        scn.BoardAsPilot(outrider, scn.GetLSCard("luke"));
        assertEquals(0, GetImmunity(scn, outrider), scn.epsilon);
    }

    @Test
    public void NoQuestionsAskedDoesNotMakeOtherStarshipsWithAlienPilotImmune() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        PutOnTable(scn, "system");
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("order"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), xwing);
        scn.BoardAsPilot(xwing, scn.GetLSCard("boshek"));

        assertEquals(0, GetImmunity(scn, xwing), scn.epsilon);
    }

    @Test
    public void NoQuestionsAskedAddsTwoToImmunityOfIndependentStarshipThatHasIt() {
        var scn = GetScenario();
        var fett = scn.GetDSCard("fett");
        scn.StartGame();
        PutOnTable(scn, "system");
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("order"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), fett);
        // the permanent pilot is not a pilot character
        assertEquals(5, GetImmunity(scn, fett), scn.epsilon);

        scn.BoardAsPassenger(fett, scn.GetDSCard("bossk"));
        assertEquals(5 + 2, GetImmunity(scn, fett), scn.epsilon);
    }

    /** Han with a blaster and a stormtrooper at Mos Eisley, the Falcon at the related system. */
    private VirtualTableScenario GetSmugglerScenario(boolean falcon) {
        var scn = GetScenario();
        var eisley = scn.GetLSCard("eisley");
        scn.StartGame();
        PutOnTable(scn, "system", "eisley", "camp");
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("order"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), falcon ? scn.GetLSCard("falcon") : scn.GetLSCard("xwing"));
        scn.BoardAsPilot(falcon ? scn.GetLSCard("falcon") : scn.GetLSCard("xwing"), scn.GetLSCard("chewie"));
        scn.MoveCardsToLocation(eisley, scn.GetLSCard("han"), scn.GetLSCard("luke"), scn.GetDSFiller(1));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("blaster"));
        scn.SkipToLSTurn();
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void NoQuestionsAskedMovesSmugglerInYourControlPhaseInsteadOfFiring() {
        var scn = GetSmugglerScenario(true);
        var order = scn.GetLSCard("order");
        var han = scn.GetLSCard("han");
        int force = scn.GetLSForcePileCount();

        assertTrue(scn.LSCardActionAvailable(order, "Fire a blaster"));
        assertTrue(scn.LSCardActionAvailable(order, "Move smuggler"));
        scn.LSUseCardAction(order, "Move smuggler");
        assertTrue(scn.LSHasCardChoiceAvailable(han));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("luke")));
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("camp"), han);
        assertEquals(force - 1, scn.GetLSForcePileCount());

        // "either ... or", and "one of your smugglers"
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(order));

        // it was Han's regular move for the turn
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSMoveAvailable(han));
    }

    @Test
    public void NoQuestionsAskedFiresSmugglersBlasterInYourControlPhaseInsteadOfMoving() {
        var scn = GetSmugglerScenario(true);
        var order = scn.GetLSCard("order");
        var target = scn.GetDSFiller(1);
        int force = scn.GetLSForcePileCount();

        scn.PrepareLSDestiny(4);
        scn.LSUseCardAction(order, "Fire a blaster");
        scn.LSChooseCard(scn.GetLSCard("blaster"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, target);
        // the blaster is fired for its usual cost
        assertEquals(force - 1, scn.GetLSForcePileCount());

        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(order));

        // Han may still move in the move phase
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(scn.GetLSCard("han")));
    }

    @Test
    public void NoQuestionsAskedNeedsFreighterOrIndependentStarshipAtRelatedSystem() {
        var scn = GetSmugglerScenario(false);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("order")));
    }

    @Test
    public void NoQuestionsAskedSmugglerActionIsOnlyInYourControlPhase() {
        var scn = GetSmugglerScenario(true);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("order")));

        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("order")));
    }
}
