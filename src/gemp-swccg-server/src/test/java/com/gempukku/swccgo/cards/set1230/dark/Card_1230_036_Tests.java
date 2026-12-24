package com.gempukku.swccgo.cards.set1230.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Variable;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertNotAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1230_036_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mask", "1240_92");
                    put("dune", "1_130");
                    put("snivvian", "6_41");
                    put("speeder", "1_149");
                    put("rider", "1_28");
                }},
                new HashMap<>() {{
                    put("pinned", "1230_36");
                    put("vader", "1_168");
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
    public void PinnedDownStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("pinned").getBlueprint();
        assertEquals("Pinned Down", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void PinnedDownDeploysOnTable() {
        var scn = GetScenario();
        var pinned = scn.GetDSCard("pinned");
        scn.StartGame();
        scn.MoveCardsToDSHand(pinned);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(pinned));
        scn.DSPlayCard(pinned);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, pinned);
    }

    @Test
    public void PinnedDownSetsXToFourOnVirtualBlockFourTuskenBreathMask() {
        var scn = GetScenario();
        var mask = scn.GetLSCard("mask");
        var querying = scn.game().getModifiersQuerying();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("dune"));
        scn.AttachCardsTo(scn.GetLSCard("dune"), mask);
        scn.SkipToLSTurn();
        assertEquals(1, querying.getVariableValue(scn.gameState(), mask, Variable.X, 1), scn.epsilon);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("pinned"));
        assertEquals(4, querying.getVariableValue(scn.gameState(), mask, Variable.X, 1), scn.epsilon);
    }

    /** Dark Side drains at Marketplace and Snivvian deploys there as a 'react'. */
    private boolean pinnedDownMayAnswerAReact(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        var snivvian = scn.GetLSCard("snivvian");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("pinned"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(snivvian);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.DSForceDrainAt(site);
        assertTrue(offered(scn, scn.LS, snivvian, "react"));
        scn.LSUseCardAction(snivvian, "react");
        if (scn.LSHasCardChoiceAvailable(site)) {
            scn.LSChooseCard(site);
        }
        return offered(scn, scn.DS, scn.GetDSCard("pinned"), "react");
    }

    @Test
    public void PinnedDownMayBePlacedInUsedPileToCancelADeployingReact() {
        var scn = GetScenario();
        var pinned = scn.GetDSCard("pinned");
        assertTrue(pinnedDownMayAnswerAReact(scn));
        scn.DSUseCardAction(pinned, "react");
        scn.PassAllResponses();
        assertTrue(scn.GetDSUsedPile().contains(pinned));
        assertNotAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("snivvian"));
    }

    @Test
    public void PinnedDownMayLetTheReactHappen() {
        var scn = GetScenario();
        assertTrue(pinnedDownMayAnswerAReact(scn));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("snivvian"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("pinned"));
    }

    @Test
    public void PinnedDownMayBePlacedInUsedPileToCancelAMovingReact() {
        var scn = GetScenario();
        var pinned = scn.GetDSCard("pinned");
        var site = scn.GetDSStartingLocation();
        var dune = scn.GetLSCard("dune");
        var speeder = scn.GetLSCard("speeder");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(pinned);
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(dune, speeder);
        scn.BoardAsPilot(speeder, scn.GetLSCard("rider"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.DSForceDrainAt(site);
        assertTrue(offered(scn, scn.LS, speeder, "react"));
        scn.LSUseCardAction(speeder, "react");
        if (scn.LSHasCardChoiceAvailable(site)) {
            scn.LSChooseCard(site);
        }
        assertTrue(offered(scn, scn.DS, pinned, "react"));
        scn.DSUseCardAction(pinned, "react");
        scn.PassAllResponses();
        assertAtLocation(dune, speeder);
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
