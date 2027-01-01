package com.gempukku.swccgo.cards.set9.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** The Emperor's Shield */
public class Card_9_172_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("kessel", "1_126"); // Kessel
                }},
                new HashMap<>() {{
                    put("deathStar", "9_142"); // Death Star II
                    put("endor", "8_157"); // Endor
                    put("forest", "8_161"); // Endor: Dark Forest
                    put("thrawn", "10_40"); // Grand Admiral Thrawn
                    put("emperor", "9_109"); // Emperor Palpatine
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("card", "9_172"); // The Emperor's Shield
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TheEmperorsShieldStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("The Emperor's Shield", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(5, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(6, card.getForfeit(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getManeuver(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.NO_HYPERDRIVE);
        }});
    }

    private int Cost(String system, boolean thrawn) {
        var scn = GetScenario();
        scn.StartGame();
        var location = system.equals("endor") ? scn.GetDSCard("endor") : scn.GetLSCard("kessel");
        scn.MoveLocationToTable(location);
        if (thrawn) {
            scn.MoveCardsToLocation(location, scn.GetDSCard("destroyer"));
            scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("thrawn"));
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("card"), location);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void TheEmperorsShieldDeploysForTwoLessToEndorOrToThrawn() {
        int full = Cost("kessel", false);
        assertEquals(full - 2, Cost("endor", false));
        assertEquals(full - 2, Cost("kessel", true));
    }

    @Test
    public void TheEmperorsShieldAddsThreeToPowerAtEndorOrWithTheEmperorAndHasAbilityOfThree() {
        for (String emperor : new String[] {"none", "forest"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("kessel"));
            scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetDSCard("card"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(3, scn.GetPower(scn.GetDSCard("card")));
            assertEquals(3, scn.game().getModifiersQuerying().getTotalAbilityAtLocation(scn.gameState(), scn.DS, scn.GetLSCard("kessel")), VirtualTableScenario.epsilon);
            if (emperor.equals("none")) {
                scn.MoveLocationToTable(scn.GetDSCard("endor"));
                scn.MoveCardsToLocation(scn.GetDSCard("endor"), scn.GetDSCard("card"));
            } else {
                scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetDSCard("destroyer"));
                scn.BoardAsPassenger(scn.GetDSCard("destroyer"), scn.GetDSCard("emperor"));
            }
            assertEquals(3 + 3, scn.GetPower(scn.GetDSCard("card")));
        }
    }

    @Test
    public void TheEmperorsShieldMayDeployAsAReact() {
        var scn = GetScenario();
        scn.StartGame();
        var system = scn.GetLSCard("kessel");
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetDSCard("destroyer"), scn.GetLSCard("xwing"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(9);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(system, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSUseCardAction(scn.GetDSCard("card"), "react");
        scn.DSChooseCard(system);
        scn.PassAllResponses();
        assertAtLocation(system, scn.GetDSCard("card"));
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void TheEmperorsShieldDeploysForTwoLessToDeathStarTwo() {
        var scn = GetScenario();
        scn.StartGame();
        var deathStar = scn.GetDSCard("deathStar");
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(deathStar);
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("card"), deathStar);
        assertAtLocation(deathStar, scn.GetDSCard("card"));
        assertEquals(Cost("kessel", false) - 2, force - scn.GetDSForcePileCount());
    }
}
