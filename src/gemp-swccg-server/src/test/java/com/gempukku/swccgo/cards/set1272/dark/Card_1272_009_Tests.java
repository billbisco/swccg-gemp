package com.gempukku.swccgo.cards.set1272.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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
import java.util.Map;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1272_009_Tests {
    private static final String TAKE = "Take Immediate Effect into hand";

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(Map.ofEntries(
                        Map.entry("engage", "4_30"),
                        Map.entry("scramble", "4_37"),
                        Map.entry("staging", "9_40"),
                        Map.entry("litw", "8_57"),
                        Map.entry("xwing", "1_146"),
                        Map.entry("luke", "1_19"))),
                new HashMap<>(Map.ofEntries(
                        Map.entry("fanfare", "1272_9"),
                        Map.entry("immediate", "3_98"),
                        Map.entry("other", "1_221"),
                        Map.entry("trooper", "1_194"),
                        Map.entry("pilot", "1_180"),
                        Map.entry("kessel", "1_288"))),
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void FanfareStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("fanfare").getBlueprint();
        assertEquals("Fanfare", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals("The Boonta Eve crowds are always looking for new and exciting developments at every Podrace.", card.getLore());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.DEFENSIVE_SHIELD)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.DEFENSIVE_SHIELD, Icon.TATOOINE, Icon.EPISODE_I, Icon.LEGACY_BLOCK_D)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Started(boolean fanfare) {
        var scn = GetScenario();
        scn.StartGame();
        if (fanfare) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("fanfare"));
        return scn;
    }

    private boolean EffectStaysOnTable(String key, boolean fanfareFirst, boolean fanfareLater) {
        var scn = Started(fanfareFirst);
        var effect = scn.GetLSCard(key);
        // Scramble needs an opponent's pilot at a site
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("pilot"));
        scn.MoveCardsToLSHand(effect);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(effect);
        scn.PassAllResponses();
        if (fanfareLater) {
            assertTrue(effect.getZone().isInPlay());
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("fanfare"));
        }
        scn.SkipToPhase(Phase.MOVE);
        return effect.getZone().isInPlay();
    }

    @Test
    public void FanfareCancelsOrderToEngageAndScrambleBeingDeployed() {
        for (String key : List.of("engage", "scramble")) {
            assertTrue(EffectStaysOnTable(key, false, false));
            assertFalse(EffectStaysOnTable(key, true, false));
        }
    }

    @Test
    public void FanfareCancelsOrderToEngageAndScrambleAlreadyOnTable() {
        for (String key : List.of("engage", "scramble")) assertFalse(EffectStaysOnTable(key, false, true));
    }

    @Test
    public void FanfareTakesAnImmediateEffectIntoHandOncePerGame() {
        var scn = Started(true);
        var fanfare = scn.GetDSCard("fanfare");
        var immediate = scn.GetDSCard("immediate");
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(immediate, scn.GetDSCard("other"));
        scn.DSUseCardAction(fanfare, TAKE);
        scn.PassAllResponses();
        var ids = scn.DSGetADParamAsList("blueprintId");
        assertEquals("false", scn.DSGetADParamAsList("selectable").get(ids.indexOf(scn.GetDSCard("other").getBlueprintId(true))));
        scn.DSChooseCard(immediate);
        scn.PassAllResponses();
        assertInHand(immediate);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(fanfare, TAKE));
    }

    @Test
    public void FanfareSuspendsStagingAreasWhileOpponentOccupiesNoBattlegroundSystem() {
        var scn = Started(true);
        var staging = scn.GetLSCard("staging");
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToLSSideOfTable(staging);
        // A battleground site does not count
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(staging.isSuspended());
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(staging.isSuspended());
    }

    private VirtualTableScenario LostInTheWildernessPlayed(boolean fanfare) {
        var scn = Started(fanfare);
        var site = scn.GetDSStartingLocation();
        var litw = scn.GetLSCard("litw");
        var trooper = scn.GetDSCard("trooper");
        scn.MoveCardsToLocation(site, trooper);
        scn.MoveCardsToLSHand(litw);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.PrepareLSDestiny(5);
        scn.DSForceDrainAt(site);
        if (scn.DSDecisionAvailable("optional")) scn.DSPass();
        scn.LSPlayCard(litw);
        for (int i = 0; i < 6; i++) {
            scn.PassAllResponses();
            if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(trooper)) scn.LSChooseCard(trooper);
        }
        assertInZone(Zone.LOST_PILE, litw);
        return scn;
    }

    @Test
    public void FanfareTurnsMissingOnLostInTheWildernessIntoLandspeedZeroForTheTurn() {
        var scn = LostInTheWildernessPlayed(true);
        var trooper = scn.GetDSCard("trooper");
        assertFalse(trooper.isMissing());
        assertEquals(0, scn.GetLandspeed(trooper));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(1, scn.GetLandspeed(trooper));
        assertTrue(LostInTheWildernessPlayed(false).GetDSCard("trooper").isMissing());
    }
}
