package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_111_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("throne", "12_83");
                    put("system", "1_127");
                }},
                new HashMap<>() {{
                    put("battleship", "12_184");
                    put("destroyer", "1_302");
                    put("walker", "104_5");
                    put("transport", "14_122");
                    put("card", "12_111");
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
    public void NeimoidianPilotStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();
        assertEquals("Neimoidian Pilot", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(Species.NEIMOIDIAN, card.getSpecies());
    }

    private int forceUsedToDeployTo(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSActivateForceCheat(4);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("card"), site);
        assertAtLocation(site, scn.GetDSCard("card"));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void NeimoidianPilotDeploysMinus2AtNaboo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        scn.MoveCardsToLocation(scn.GetLSCard("throne"), scn.GetDSCard("walker"));
        assertEquals(0, forceUsedToDeployTo(scn, scn.GetLSCard("throne")));
    }

    @Test
    public void NeimoidianPilotDeploysForUsualCostElsewhere() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(2, forceUsedToDeployTo(scn, scn.GetDSStartingLocation()));
    }

    private VirtualTableScenario deployingAboard(String ship) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetDSCard(ship));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSActivateForceCheat(4);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard(ship));
        if (scn.DSDecisionAvailable("Choose")) {
    scn.DSChoose("Pilot");
}
        return scn;
    }

    @Test
    public void NeimoidianPilotMayActivate1ForceWhenDeployedAboardYourBattleship() {
        var scn = GetScenario();
        scn = deployingAboard("battleship");
        assertTrue(offered(scn, scn.DS, scn.GetDSCard("card")));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetDSForcePileCount());
    }

    @Test
    public void NeimoidianPilotDoesNotActivateForceAboardAnotherStarship() {
        var scn = GetScenario();
        scn = deployingAboard("destroyer");
        assertFalse(offered(scn, scn.DS, scn.GetDSCard("card")));
        assertTrue(scn.IsAboard(scn.GetDSCard("destroyer"), scn.GetDSCard("card")));
    }

    /** Passes responses until the player is offered an action of the card, and returns if that happened. */
    private boolean offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision() != null && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, null)) {
                return true;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void NeimoidianPilotAdds2ToPowerOfStarshipOnlyAndIsForfeitPlus2WhilePiloting() {
        //test1: a starship; test2: not a vehicle; test3: forfeit +2 piloting either
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetDSCard("destroyer"));
        assertEquals(8, scn.GetPower(scn.GetDSCard("destroyer")));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("card"));
        assertEquals(8 + 2, scn.GetPower(scn.GetDSCard("destroyer"))); //test1
        assertEquals(2 + 2, scn.GetForfeit(scn.GetDSCard("card"))); //test3

        scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("transport"));
        scn.BoardAsPilot(scn.GetDSCard("transport"), scn.GetDSCard("card"));
        assertEquals(2, scn.GetPower(scn.GetDSCard("transport"))); //test2
        assertEquals(2 + 2, scn.GetForfeit(scn.GetDSCard("card"))); //test3
    }
}
