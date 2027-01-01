package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_12_121_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("yavin", "1_135");
                    put("kessel", "1_126");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("how", "12_121");
                    put("flagship", "14_114");
                    put("vsd", "2_155");
                    put("dantooine", "1_282");
                    put("ralltiir", "2_148");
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
    public void TeyHowStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("how").getBlueprint();

        assertEquals("Tey How", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.NEIMOIDIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.PILOT);
            add(Icon.EPISODE_I);
            add(Icon.REPUBLIC);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    @Test
    public void TeyHowAddsTwoToPowerOfAnythingShePilots() {
        var scn = GetScenario();
        var tatooine = scn.GetLSCard("tatooine");
        var how = scn.GetDSCard("how");
        var vsd = scn.GetDSCard("vsd");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, vsd);
        scn.BoardAsPilot(vsd, how);
        assertEquals(6 + 2, scn.GetPower(vsd));
    }

    /** Light Side Force drains at Yavin 4 (parsec 4, 2 Force) while How is aboard the starship at the system. Is she offered to reduce the loss? */
    private boolean MayReduce(VirtualTableScenario scn, PhysicalCardImpl starship, PhysicalCardImpl system) {
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");
        var how = scn.GetDSCard("how");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, starship);
        scn.BoardAsPilot(starship, how);
        scn.MoveCardsToLocation(yavin, xwing);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(yavin);
        return Offered(scn, VirtualTableScenario.DS, how);
    }

    @Test
    public void TeyHowMayUseForceToReduceForceLossFromForceDrainAtSystemWithinTwoParsecsWhileAboardBattleship() {
        var scn = GetScenario();
        var how = scn.GetDSCard("how");
        var flagship = scn.GetDSCard("flagship");
        var dantooine = scn.GetDSCard("dantooine");
        //test1: up to the Force lost
        assertTrue(MayReduce(scn, flagship, dantooine));
        int force = scn.GetDSForcePileCount();
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(how, "Reduce Force loss");
        scn.DSExpectDecision("Choose amount of Force to use");
        assertEquals(1, scn.DSGetChoiceMax()); //test1
        scn.DSDecided(1);
        scn.PassAllResponses();
        assertEquals(1, force - scn.GetDSForcePileCount());
        assertEquals(lost, scn.GetDSLostPileCount());
    }

    @Test
    public void TeyHowCannotReduceForceLossAtSystemMoreThanTwoParsecsAway() {
        var scn = GetScenario();
        //Tatooine is parsec 7
        assertFalse(MayReduce(scn, scn.GetDSCard("flagship"), scn.GetLSCard("tatooine")));
    }

    @Test
    public void TeyHowCannotReduceForceLossWhileNotAboardBattleship() {
        var scn = GetScenario();
        assertFalse(MayReduce(scn, scn.GetDSCard("vsd"), scn.GetDSCard("dantooine")));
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
