package com.gempukku.swccgo.cards.set1200.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1200_008_Tests {
    /** The printing under test (the Tatooine printing overrides both). */
    protected String shieldId() { return "1200_8"; }

    protected List<Icon> printedIcons() { return List.of(Icon.DEFENSIVE_SHIELD, Icon.EPISODE_I, Icon.LEGACY_BLOCK_D); }

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dont", shieldId());
                    put("immediate", "9_44");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("icestorm", "3_104");
                    put("sandwhirl", "6_148");
                    put("stomach", "8_135");
                    put("mob", "9_129");
                    put("tie", "1_304");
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
    public void DontDoThatAgainVStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("dont").getBlueprint();

        assertEquals("Don't Do That Again", card.getTitle());
        assertEquals("Plays on table. Once per game, may take an Immediate Effect into hand from Reserve Deck; reshuffle. While opponent occupies no battleground systems, Mobilization Points is suspended. 'Missing' on Always Thinking With Your Stomach is treated as 'landspeed = 0 for remainder of turn.'", card.getGameText());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>(printedIcons()));
        assertEquals(ExpansionSet.VIRTUAL_SHIELDS, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void DontDoThatAgainVNoLongerCancelsIceStormOrSandwhirl() {
        // Master List 2014 and card image: no "are canceled" clause.
        var scn = GetScenario();
        var dont = scn.GetLSCard("dont");
        var icestorm = scn.GetDSCard("icestorm");
        var sandwhirl = scn.GetDSCard("sandwhirl");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(dont);
        // Past the control phase, so the mobile Effects do not try to move.
        scn.SkipToPhase(Phase.DEPLOY);
        scn.AttachCardsTo(scn.GetLSStartingLocation(), icestorm);
        scn.AttachCardsTo(scn.GetDSStartingLocation(), sandwhirl);
        scn.SkipToPhase(Phase.BATTLE);
        assertInZone(Zone.ATTACHED, icestorm, sandwhirl);
    }

    private VirtualTableScenario alwaysThinkingSucceedsAgainstLuke(boolean dontOnTable) {
        var scn = GetScenario();
        var dont = scn.GetLSCard("dont");
        var stomach = scn.GetDSCard("stomach");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        if (dontOnTable)
            scn.MoveCardsToLSSideOfTable(dont);
        scn.MoveCardsToLocation(site, luke);
        scn.MoveCardsToDSHand(stomach);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        assertTrue(scn.LSForceDrainAvailable(site));
        scn.LSForceDrainAt(site);
        scn.LSPass();
        assertTrue(dsMayPlay(scn, stomach, "Cancel Force drain"));
        scn.DSPlayCard(stomach, "Cancel Force drain");
        scn.PrepareDSDestiny(5);
        var q = scn.game().getModifiersQuerying();
        // Luke is the only character there, so he is chosen automatically once the destiny (5 > 1) succeeds.
        for (int i = 0; i < 40 && !luke.isMissing() && q.getLandspeed(scn.gameState(), luke) != 0; i++) {
            if (scn.GetDecidingPlayer() == null)
                break;
            if (scn.DSHasCardChoiceAvailable(luke))
                scn.DSChooseCard(luke);
            else
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, stomach);
        return scn;
    }

    @Test
    public void DontDoThatAgainVTurnsAlwaysThinkingMissingIntoLandspeedZero() {
        var scn = alwaysThinkingSucceedsAgainstLuke(true);
        var luke = scn.GetLSCard("luke");
        assertFalse(luke.isMissing());
        assertEquals(0, scn.game().getModifiersQuerying().getLandspeed(scn.gameState(), luke), scn.epsilon);
    }

    @Test
    public void WithoutDontDoThatAgainVAlwaysThinkingMakesTheCharacterMissing() {
        var scn = alwaysThinkingSucceedsAgainstLuke(false);
        assertTrue(scn.GetLSCard("luke").isMissing());
    }

    @Test
    public void DontDoThatAgainVTakesAnImmediateEffectFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        var dont = scn.GetLSCard("dont");
        var immediate = scn.GetLSCard("immediate");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(dont);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(immediate);

        assertTrue(scn.LSCardActionAvailable(dont, "Immediate Effect"));
        scn.LSUseCardAction(dont, "Immediate Effect");
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoiceAvailable(immediate));
        scn.LSChooseCard(immediate);
        scn.PassAllResponses();
        assertInHand(immediate);

        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(dont, "Immediate Effect"));
    }

    @Test
    public void DontDoThatAgainVSuspendsMobilizationPointsUnlessOpponentOccupiesABattlegroundSystem() {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("dont", shieldId());
                    put("corellia", "2_61");
                }},
                new HashMap<>() {{
                    put("mob", "9_129");
                    put("tie", "1_304");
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
        var dont = scn.GetLSCard("dont");
        var mob = scn.GetDSCard("mob");
        var corellia = scn.GetLSCard("corellia");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(dont);
        scn.MoveCardsToDSSideOfTable(mob);
        scn.MoveLocationToTable(corellia);
        AdvanceTableChanged(scn);
        assertTrue(mob.isSuspended());

        scn.MoveCardsToLocation(corellia, tie);
        AdvanceTableChanged(scn);
        assertFalse(mob.isSuspended());
    }

    private boolean dsMayPlay(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl card, String text) {
        if (scn.GetAwaitingDecision(scn.DS) == null) {
            return false;
        }
        String[] cardIds = scn.DSGetADParam("cardId");
        String[] actionTexts = scn.DSGetADParam("actionText");
        if (cardIds == null || actionTexts == null) {
            return false;
        }
        String id = String.valueOf(card.getCardId());
        for (int i = 0; i < cardIds.length; i++) {
            if (cardIds[i].equals(id) && (text == null || actionTexts[i].contains(text))) {
                return true;
            }
        }
        return false;
    }

    private void AdvanceTableChanged(VirtualTableScenario scn) {
        if (scn.gameState().getCurrentPhase() == Phase.DEPLOY) {
            scn.SkipToPhase(Phase.BATTLE);
        } else {
            scn.SkipToPhase(Phase.DEPLOY);
        }
    }
}
