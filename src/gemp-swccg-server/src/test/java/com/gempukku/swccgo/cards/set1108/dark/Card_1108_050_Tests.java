package com.gempukku.swccgo.cards.set1108.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1108_050_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("wooof", "1108_50");
                    put("devastator", "1_301");
                    put("tatooine", "1_289");
                    put("cruiser", "7_304");
                    put("jabba", "6_109");
                    put("tie", "1_300");
                    put("system", "1_282");
                    put("response", "9_121");
                    put("trooper", "1_194");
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
    public void WooofStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("wooof").getBlueprint();
        assertEquals("Wooof", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.JABBAS_PALACE);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void WooofAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var wooof = scn.GetDSCard("wooof");
        var devastator = scn.GetDSCard("devastator");
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, devastator);
        int before = scn.GetPower(devastator);
        scn.BoardAsPilot(devastator, wooof);
        assertEquals(before + 3, scn.GetPower(devastator));
    }

    /** Passes optional responses until the card has one to offer the player. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(player) && scn.ActionAvailable(player, card, null))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void WooofAddsThreeToPowerOfWhatHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("wooof"));
        assertEquals(4, scn.GetPower(scn.GetDSCard("tie")));
    }

    private VirtualTableScenario JustDeployed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("wooof"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("trooper"));
        scn.DSDeployCard(scn.GetDSCard("wooof"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        assertTrue(Offered(scn, scn.DS, scn.GetDSCard("wooof")));
        return scn;
    }

    @Test
    public void WooofMayDrawTopCardOfReserveDeckWhenDeployed() {
        var scn = JustDeployed();
        scn.DSUseCardAction(scn.GetDSCard("wooof"), "Draw top card");
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("trooper"));
    }

    @Test
    public void WooofMayDeclineToDraw() {
        var scn = JustDeployed();
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("wooof"), "Draw top card"));
        scn.PassAllResponses();
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("trooper"));
    }

    private VirtualTableScenario DeployPhaseAboard(String ship) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard(ship));
        scn.BoardAsPilot(scn.GetDSCard(ship), scn.GetDSCard("wooof"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("jabba"));
        return scn;
    }

    @Test
    public void WooofPilotingJabbasSpaceCruiserMayDeployJabbaAboardForFree() {
        var scn = DeployPhaseAboard("cruiser");
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("wooof"), "Deploy Jabba aboard");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("jabba"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(scn.GetDSCard("cruiser"), scn.GetDSCard("jabba")));
        assertEquals(force, scn.GetDSForcePileCount());
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("wooof"), "Deploy Jabba"));
    }

    @Test
    public void WooofPilotingAnotherShipMayNotDeployJabba() {
        var scn = DeployPhaseAboard("tie");
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("wooof"), "Deploy Jabba"));
    }
}
