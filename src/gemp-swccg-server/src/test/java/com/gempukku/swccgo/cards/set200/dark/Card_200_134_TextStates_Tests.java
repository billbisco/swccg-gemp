package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.textstates.TableStepper.assertTextState;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Elis In Hinthra: 200_134o (8 July 2018) and the current 200_134. */
public class Card_200_134_TextStates_Tests {
    private VirtualTableScenario Start(String id) {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("tibrin", "6_87"); // Tibrin (Light Side's system)
                }},
                new HashMap<>() {{
                    put("elis", id);
                    put("baba", "1_190"); // Ponda Baba (a smuggler)
                    put("dantooine", "1_282"); // Dantooine (Dark Side's system)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        return scn;
    }

    @Test
    public void ElisInHinthraFirstTextStateIsCorrect() {
        var card = Start("200_134o").GetDSCard("elis").getBlueprint();
        assertEquals("Elis In Hinthra", card.getTitle());
        assertEquals("May add 1 pilot and 3 passengers. Permanent pilot is •Elis, who provides ability of 2. Once per game, may [download] a smuggler aboard. While at opponent's system, adds one [Light Side] icon. Immune to attrition < 5.", card.getGameText());
        assertTextState(card, "200_134", "Printed", LocalDate.of(2018, 7, 8), LocalDate.of(2021, 6, 22));
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(5, card.getManeuver(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getHyperspeed(), VirtualTableScenario.epsilon);
        assertEquals(5, card.getForfeit(), VirtualTableScenario.epsilon);
    }

    private int IconsAddedAt(String id, boolean opponentsSystem) {
        var scn = Start(id);
        var system = opponentsSystem ? scn.GetLSCard("tibrin") : scn.GetDSCard("dantooine");
        int before = scn.GetIconCount(system, Icon.LIGHT_FORCE);
        int dark = scn.GetIconCount(system, Icon.DARK_FORCE);
        scn.MoveCardsToLocation(system, scn.GetDSCard("elis"));
        assertEquals(dark, scn.GetIconCount(system, Icon.DARK_FORCE));
        return scn.GetIconCount(system, Icon.LIGHT_FORCE) - before;
    }

    @Test
    public void ElisInHinthraFirstTextAddsALightSideIconAtOpponentsSystemOnly() {
        assertEquals(1, IconsAddedAt("200_134o", true));
        assertEquals(0, IconsAddedAt("200_134o", false));
        assertEquals(0, IconsAddedAt("200_134", true));
    }

    /** With no Force, may a smuggler be deployed aboard? Ponda Baba costs 2, so he needs Force of his own in both texts. */
    private VirtualTableScenario DeployWith(String id, int force) {
        var scn = Start(id);
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("elis"));
        scn.MoveCardsToDSHand(scn.GetDSCard("baba"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(force);
        scn.DrainDSForcePileTo(force);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("baba"));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void ElisInHinthraFirstTextDeploysASmugglerForItsOwnCostOnly() {
        for (String id : new String[]{"200_134o", "200_134"}) {
            var scn = DeployWith(id, 6);
            var baba = scn.GetDSCard("baba");
            scn.DSUseCardAction(scn.GetDSCard("elis"), "Deploy smuggler");
            scn.PassAllResponses();
            scn.DSChooseCard(baba);
            for (int i = 0; i < 5 && !scn.IsAboard(scn.GetDSCard("elis"), baba) && scn.DSGetDecision() != null; ++i) {
                if (scn.GetAwaitingDecisionParams(scn.DS).containsKey("results")) scn.PlayerDecided(scn.DS, "0");
                else scn.DSChooseCard(scn.GetDSCard("elis"));
                scn.PassAllResponses();
            }
            assertTrue(scn.IsAboard(scn.GetDSCard("elis"), baba));
            int cost = (int) (float) baba.getBlueprint().getDeployCost();
            assertEquals(id, 6 - cost - (id.equals("200_134") ? 1 : 0), scn.GetDSForcePileCount());
        }
    }

    @Test
    public void ElisInHinthraFirstTextIsOfferedWithoutForce() {
        var first = DeployWith("200_134o", 0);
        assertTrue(first.DSCardActionAvailable(first.GetDSCard("elis"), "Deploy smuggler"));
        var current = DeployWith("200_134", 0);
        assertFalse(current.DSCardActionAvailable(current.GetDSCard("elis"), "Deploy smuggler"));
    }
}
