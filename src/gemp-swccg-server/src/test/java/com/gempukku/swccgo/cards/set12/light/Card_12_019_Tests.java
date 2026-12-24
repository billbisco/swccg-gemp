package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_12_019_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("pilot", "12_19");
                    put("n1", "12_90");
                    put("ywing", "1_147");
                    put("naboo", "12_78");
                    put("tatooine", "1_127");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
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
    public void NabooFighterPilotStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("pilot").getBlueprint();

        assertEquals("Naboo Fighter Pilot", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.PILOT);
            add(Icon.EPISODE_I);
            add(Icon.REPUBLIC);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Deploys the pilot aboard the starfighter at the system. Returns the Force before. */
    private int DeployAboard(VirtualTableScenario scn, String starfighter, String system) {
        var pilot = scn.GetLSCard("pilot");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard(system));
        scn.MoveCardsToLocation(scn.GetLSCard(system), scn.GetLSCard(starfighter));
        scn.MoveCardsToLSHand(pilot);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(pilot);
        scn.LSChooseCard(scn.GetLSCard(starfighter));
        if (starfighter.equals("ywing")) scn.LSChoose("Pilot");
        return force;
    }

    @Test
    public void NabooFighterPilotMayActivateOneForceWhenDeployedAboardN1StarfighterAndDeploysForTwoLessAtNaboo() {
        var scn = GetScenario();
        var pilot = scn.GetLSCard("pilot");
        //test1: 2 - 2
        //test2: 1 Force activated
        int force = DeployAboard(scn, "n1", "naboo");
        assertTrue(Offered(scn, VirtualTableScenario.LS, pilot));
        assertEquals(force, scn.GetLSForcePileCount()); //test1
        scn.LSUseCardAction(pilot, "Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetLSForcePileCount()); //test2
    }

    @Test
    public void NabooFighterPilotMayDeclineToActivateForceAndDeploysAtNormalCostElsewhere() {
        var scn = GetScenario();
        var pilot = scn.GetLSCard("pilot");

        int force = DeployAboard(scn, "n1", "tatooine");
        assertTrue(Offered(scn, VirtualTableScenario.LS, pilot));
        scn.LSPass();
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void NabooFighterPilotDoesNotActivateForceWhenDeployedAboardAnotherStarfighter() {
        var scn = GetScenario();
        var pilot = scn.GetLSCard("pilot");
        var ywing = scn.GetLSCard("ywing");

        DeployAboard(scn, "ywing", "naboo");
        assertFalse(Offered(scn, VirtualTableScenario.LS, pilot));
        assertTrue(scn.IsAboard(ywing, pilot));
    }

    @Test
    public void NabooFighterPilotAddsThreeToPowerOfN1StarfighterAndOneToForfeitWhilePiloting() {
        var scn = GetScenario();
        var pilot = scn.GetLSCard("pilot");
        var n1 = scn.GetLSCard("n1");
        var tatooine = scn.GetLSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, n1);
        assertEquals(2, scn.GetPower(n1));
        scn.BoardAsPilot(n1, pilot);
        assertEquals(2 + 3, scn.GetPower(n1));
        assertEquals(3 + 1, scn.GetForfeit(pilot));
    }

    @Test
    public void NabooFighterPilotAddsTwoToPowerOfAnotherStarfighter() {
        var scn = GetScenario();
        var pilot = scn.GetLSCard("pilot");
        var ywing = scn.GetLSCard("ywing");
        var tatooine = scn.GetLSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, ywing);
        scn.BoardAsPilot(ywing, pilot);
        assertEquals(2 + 2, scn.GetPower(ywing));
    }

    @Test
    public void NabooFighterPilotForfeitIsNotIncreasedAtSite() {
        var scn = GetScenario();
        var pilot = scn.GetLSCard("pilot");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), pilot);
        assertEquals(3, scn.GetForfeit(pilot));
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
