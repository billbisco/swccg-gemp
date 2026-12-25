package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Red 7 */
public class Card_7_146_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("torp", "1_158"); // Proton Torpedoes
                    put("dutch", "2_23"); // Wedge Antilles
                    put("luke", "1_19"); // Luke Skywalker
                    put("match", "7_16"); // Elyhek Rue
                    put("home", "2_65"); // Ralltiir
                    put("other", "3_64"); // Ord Mantell
                    put("card", "7_146"); // Red 7
                }},
                new HashMap<>() {{
                    put("isd", "1_302"); // Imperial-Class Star Destroyer
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void Red7StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Red 7", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getForfeit(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getManeuver(), VirtualTableScenario.epsilon);
        assertEquals(5, card.getHyperspeed(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.SPECIAL_EDITION);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
        }});
    }

    @Test
    public void Red7DeploysFreeToItsSystem() {
        for (String system : new String[]{"home", "other"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("home"));
            scn.MoveLocationToTable(scn.GetLSCard("other"));
            scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("dutch"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            var querying = scn.game().getModifiersQuerying();
            assertEquals(system, system.equals("home") ? 0 : 2, querying.getDeployCost(scn.gameState(), scn.GetLSCard("card"), scn.GetLSCard("card"), scn.GetLSCard(system), false, null, false, 0, null, false),
                    VirtualTableScenario.epsilon);
        }
    }

    /** Proton Torpedoes cost 1 Force to deploy and 1 to fire elsewhere. */
    @Test
    public void Red7ProtonTorpedoesDeployAndFireFreeAboard() {
        for (String name : new String[]{"card", "xwing"}) {
            var scn = GetScenario();
            scn.StartGame();
            var ship = scn.GetLSCard(name);
            var system = scn.GetLSStartingLocation();
            scn.MoveCardsToLocation(system, ship, scn.GetDSCard("isd"));
            scn.BoardAsPilot(ship, scn.GetLSCard("dutch"));
            scn.MoveCardsToLSHand(scn.GetLSCard("torp"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.EnsureLSForcePile(4);
            int force = scn.GetLSForcePileCount();
            scn.LSDeployCard(scn.GetLSCard("torp"));
            scn.LSChooseCard(ship);
            scn.PassAllResponses();
            int cost = name.equals("card") ? 0 : 1;
            assertEquals(name, force - cost, scn.GetLSForcePileCount());
            scn.SkipToPhase(Phase.BATTLE);
            scn.LSInitiateBattle(system);
            scn.PassAllResponses();
            force = scn.GetLSForcePileCount();
            scn.LSUseCardAction(scn.GetLSCard("torp"));
            scn.LSChooseCard(scn.GetDSCard("isd"));
            scn.PassAllResponses();
            assertEquals(name, force - cost, scn.GetLSForcePileCount());
        }
    }

    /** Its matching pilot, against another Red Squadron pilot. */
    @Test
    public void Red7IsImmuneToAttritionLessThanFourWithItsMatchingPilot() {
        for (String pilot : new String[] {"match", "dutch"}) {
            var scn = GetScenario();
            scn.StartGame();
            var card = scn.GetLSCard("card");
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), card);
            scn.BoardAsPilot(card, scn.GetLSCard(pilot));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(pilot, pilot.equals("match") ? 4 : 0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card), VirtualTableScenario.epsilon);
        }
    }
}
