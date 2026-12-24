package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_173_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("sword", "9_173");
                    put("coruscant", "12_165");
                    put("dsii", "9_142");
                    put("endor", "8_157");
                    put("tatooine", "1_289");
                    put("emperor", "9_109");
                    put("bay", "7_276");
                    put("tie", "1_304");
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
    public void TheEmperorsSwordStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sword").getBlueprint();

        assertEquals("The Emperor's Sword", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.SQUADRON, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.NO_HYPERDRIVE);
        }});
        assertEquals(3, card.getIconCount(Icon.PILOT));
    }

    /** The systems are on table, Dark Side has the squadron in hand. Force used to deploy it to the system. */
    private int DeployTo(VirtualTableScenario scn, String system) {
        var sword = scn.GetDSCard("sword");
        var coruscant = scn.GetDSCard("coruscant");
        var dsii = scn.GetDSCard("dsii");
        var endor = scn.GetDSCard("endor");
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(coruscant);
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(dsii);
        scn.MoveCardsToDSHand(sword);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(sword, scn.GetDSCard(system));
        assertAtLocation(scn.GetDSCard(system), sword);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void TheEmperorsSwordDeploysForTwoLessToCoruscantOrDeathStarII() {
        var scn = GetScenario();
        //test1: Coruscant
        //test2: Death Star II
        //test3: another system
        assertEquals(5 - 2, DeployTo(scn, "coruscant")); //test1
        assertEquals(5 - 2, DeployTo(GetScenario(), "dsii")); //test2
        assertEquals(5, DeployTo(GetScenario(), "tatooine")); //test3
    }

    @Test
    public void TheEmperorsSwordPermanentPilotsProvideTotalAbilityOfThree() {
        var scn = GetScenario();
        var sword = scn.GetDSCard("sword");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, sword);
        assertEquals(3, scn.GetDSAbilityAtLocation(tatooine));
    }

    @Test
    public void TheEmperorsSwordPowerIsPlusThreeAtCoruscantOrWhenEmperorIsAtSameOrRelatedLocation() {
        var scn = GetScenario();
        var sword = scn.GetDSCard("sword");
        var coruscant = scn.GetDSCard("coruscant");
        var tatooine = scn.GetDSCard("tatooine");
        var emperor = scn.GetDSCard("emperor");
        var bay = scn.GetDSCard("bay");
        //test1: elsewhere with the Emperor at an unrelated location
        //test2: Emperor at a related site
        //test3: at Coruscant
        //test4: only once when both are true
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(coruscant);
        scn.MoveCardsToLocation(tatooine, sword);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), emperor);
        assertEquals(3, scn.GetPower(sword)); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), emperor);
        assertEquals(3 + 3, scn.GetPower(sword)); //test2
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), emperor);
        scn.MoveCardsToLocation(coruscant, sword);
        assertEquals(3 + 3, scn.GetPower(sword)); //test3
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, emperor);
        assertEquals(3 + 3, scn.GetPower(sword)); //test4
    }

    @Test
    public void TheEmperorsSwordMayDeployAsReact() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var sword = scn.GetDSCard("sword");
        var tatooine = scn.GetDSCard("tatooine");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, xwing, tie);
        scn.MoveCardsToDSHand(sword);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSUseCardAction(tatooine, "Initiate battle");
        assertTrue(Offered(scn, VirtualTableScenario.DS, sword));
        scn.DSUseCardAction(sword);
        scn.DSChooseCard(tatooine);
        System.out.println("DBG "+Thread.currentThread().getStackTrace()[1].getMethodName()+" DS:"+scn.DescribeDecision(VirtualTableScenario.DS)+" || LS:"+scn.DescribeDecision(VirtualTableScenario.LS)+scn.GetLSAvailableActions()+scn.GetDSAvailableActions());
        scn.PassAllResponses();
        System.out.println("DBG "+Thread.currentThread().getStackTrace()[1].getMethodName()+" DS:"+scn.DescribeDecision(VirtualTableScenario.DS)+" || LS:"+scn.DescribeDecision(VirtualTableScenario.LS)+scn.GetLSAvailableActions()+scn.GetDSAvailableActions());
        assertTrue(scn.IsParticipatingInBattle(sword));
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
