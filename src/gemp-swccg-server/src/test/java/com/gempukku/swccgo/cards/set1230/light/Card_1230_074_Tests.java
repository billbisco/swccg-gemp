package com.gempukku.swccgo.cards.set1230.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_074_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("blount", "1230_74");
                    put("agent", "2_48");
                    put("agent2", "2_48");
                    put("tatooine", "1_127");
                    put("ywing", "1_147");
                }},
                new HashMap<>() {{
                    put("spy", "1_177");
                    put("hunter", "5_91");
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
    public void LieutenantBlountStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("blount").getBlueprint();
        assertEquals("Lieutenant Blount", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
            add(Keyword.SCOUT);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.BLOUNT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.DEATH_STAR_II);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void LieutenantBlountAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var system = scn.GetLSCard("tatooine");
        var ywing = scn.GetLSCard("ywing");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, ywing);
        int power = scn.GetPower(ywing);
        scn.BoardAsPilot(ywing, scn.GetLSCard("blount"));
        scn.SkipToLSTurn();
        assertEquals(power + 2, scn.GetPower(ywing));
    }

    @Test
    public void LieutenantBlountTakesDoubleAgentIntoHandOncePerGame() {
        var scn = GetScenario();
        var blount = scn.GetLSCard("blount");
        var agent = scn.GetLSCard("agent");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), blount);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(agent);
        scn.LSUseCardAction(blount, "Double Agent");
        scn.PassAllResponses();
        scn.LSChooseCard(agent);
        scn.PassAllResponses();
        assertInHand(agent);
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(blount, "Double Agent"));
    }

    private void blountWith(VirtualTableScenario scn, String targetKey) {
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("blount"), scn.GetDSCard(targetKey));
        scn.MoveCardsToLSHand(scn.GetLSCard("agent"), scn.GetLSCard("agent2"));
        scn.SkipToLSTurn(Phase.CONTROL);
    }

    private void playDoubleAgent(VirtualTableScenario scn, String agentKey, String targetKey, int destiny) {
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(scn.GetLSCard(agentKey));
        scn.LSChooseCard(scn.GetLSCard("blount"));
        scn.LSChooseCard(scn.GetDSCard(targetKey));
    }

    @Test
    public void LieutenantBlountMakesDoubleAgentAUsedInterrupt() {
        var scn = GetScenario();
        blountWith(scn, "spy");
        playDoubleAgent(scn, "agent", "spy", 3);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("spy")));
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("agent")));
    }

    @Test
    public void LieutenantBlountMayAddTwoToTotalDestinyOfDoubleAgent() {
        var scn = GetScenario();
        var blount = scn.GetLSCard("blount");
        blountWith(scn, "spy");
        playDoubleAgent(scn, "agent", "spy", 1);
        assertTrue(offered(scn, scn.LS, blount, "Add 2"));
        scn.LSUseCardAction(blount, "Add 2");
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("spy")));
        scn.DSPass();
        // the once per game choice is spent
        assertFalse(scn.LSCardActionAvailable(blount, "Double Agent"));
    }

    @Test
    public void LieutenantBlountMayDeclineToAddToDestiny() {
        var scn = GetScenario();
        blountWith(scn, "spy");
        playDoubleAgent(scn, "agent", "spy", 1);
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("spy"));
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("blount"), "Double Agent"));
    }

    @Test
    public void LieutenantBlountMayTargetABountyHunterInsteadOncePerGame() {
        var scn = GetScenario();
        var blount = scn.GetLSCard("blount");
        blountWith(scn, "hunter");
        playDoubleAgent(scn, "agent", "hunter", 2);
        assertFalse(offered(scn, scn.LS, blount, "Add 2"));
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("hunter"));
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("agent2")));
        assertFalse(scn.LSCardActionAvailable(blount, "Double Agent"));
    }

    @Test
    public void LieutenantBlountDoubleAgentMakesTheBountyHunterLost() {
        var scn = GetScenario();
        blountWith(scn, "hunter");
        playDoubleAgent(scn, "agent", "hunter", 3);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("hunter")));
    }

    /** Passes optional responses until this response is offered to this player; false if there are none left. */
    private boolean offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 80; i++) {
            var decision = scn.GetCurrentDecision();
            if (decision == null || !decision.getText().contains("ptional response")) {
                return false;
            }
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, text)) {
                return true;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
