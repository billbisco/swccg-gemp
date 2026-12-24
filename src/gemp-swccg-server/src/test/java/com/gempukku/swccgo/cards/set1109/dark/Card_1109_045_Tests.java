package com.gempukku.swccgo.cards.set1109.dark;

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

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertNotAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1109_045_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("wolfman", "1_30");
                    put("sentry", "8_11");
                    put("mask8", "1108_22");
                    put("mask4", "1240_92");
                    put("landing", "8_77");
                }},
                new HashMap<>() {{
                    put("pinned", "1109_45");
                    put("vader", "1_168");
                    put("mosEisley", "1_291");
                }},
                10, 10,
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
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertFalse(card.isLegacy());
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
    public void PinnedDownCancelsAMoveAsAReactByGoingToUsedPile() {
        var scn = MoveAsReact();
        scn.DSUseCardAction(scn.GetDSCard("pinned"), "cancel 'react'");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("pinned"));
        assertAtLocation(scn.GetDSCard("mosEisley"), scn.GetLSCard("wolfman"));
    }

    @Test
    public void PinnedDownMayLetAReactHappen() {
        var scn = MoveAsReact();
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("pinned"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("wolfman"));
    }

    /** Vader battles Luke at the Dark Side's Tatooine site and Shistavanen Wolfman starts to 'react' from the adjacent one. */
    private VirtualTableScenario MoveAsReact() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("mosEisley"));
        assertTrue(scn.IsAdjacentTo(site, scn.GetDSCard("mosEisley")));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("pinned"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSCard("mosEisley"), scn.GetLSCard("wolfman"));
        scn.EnsureLSForcePile(3);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.LSUseCardAction(scn.GetLSCard("wolfman"), "react");
        scn.LSChooseCard(site);
        PassUntilCancelOffered(scn);
        return scn;
    }

    private void PassUntilCancelOffered(VirtualTableScenario scn) {
        while (!(scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardActionAvailable(scn.GetDSCard("pinned"), "cancel 'react'"))) {
            assertTrue(scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    @Test
    public void PinnedDownCancelsADeployAsAReact() {
        var scn = GetScenario();
        var landing = scn.GetLSCard("landing");
        scn.StartGame();
        scn.MoveLocationToTable(landing);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("pinned"));
        scn.MoveCardsToLocation(landing, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sentry"));
        scn.EnsureLSForcePile(3);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(landing);
        scn.LSUseCardAction(scn.GetLSCard("sentry"), "react");
        scn.LSChooseCard(landing);
        PassUntilCancelOffered(scn);
        scn.DSUseCardAction(scn.GetDSCard("pinned"), "cancel 'react'");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("pinned"));
        assertNotAtLocation(landing, scn.GetLSCard("sentry"));
    }

    @Test
    public void PinnedDownSetsXToFourOnVirtualSet8TuskenBreathMaskOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("mask8"), scn.GetLSCard("mask4"));
        var modifiers = scn.game().getModifiersQuerying();
        assertEquals(2, modifiers.getVariableValue(scn.gameState(), scn.GetLSCard("mask8"), Variable.X, 2), scn.epsilon);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("pinned"));
        assertEquals(4, modifiers.getVariableValue(scn.gameState(), scn.GetLSCard("mask8"), Variable.X, 2), scn.epsilon);
        assertEquals(2, modifiers.getVariableValue(scn.gameState(), scn.GetLSCard("mask4"), Variable.X, 2), scn.epsilon);
    }
}
