package com.gempukku.swccgo.cards.set2240.dark;

import com.gempukku.swccgo.cards.LegacyVersionAsserts;
import com.gempukku.swccgo.cards.set1240.dark.Block4DarkTestSupport;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original If The Trace Was Correct (V) (Dec 2009 sheet), a version of 1240_40. */
public class Card_2240_040_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rebel1", "1_28");
                    put("rebel2", "1_28");
                    put("rebel3", "1_28");
                }},
                new HashMap<>() {{
                    put("trace", "2240_40");
                    put("galen", "1117_13");
                    put("saber", "1117_15");
                    put("rogue", "601_95");
                    put("pilot", "1_180");
                    put("yavin", "1_296");
                    put("jungle", "1_298");
                    put("tatooine", "1_289");
                    put("moseisley", "1_295");
                }},
                10,
                10,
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
    public void IfTheTraceWasCorrectVStatsAndIconsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("trace").getBlueprint();

        assertEquals("If The Trace Was Correct", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.EPIC_EVENT, card.getCardCategory());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPIC_EVENT);
            add(Icon.TATOOINE);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void IfTheTraceWasCorrectVRogueShadowIsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        var trace = scn.GetDSCard("trace");
        var rogue = scn.GetDSCard("rogue");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, rogue);
        float before = scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), rogue);
        assertTrue(before < 4);

        scn.MoveCardsToSideOfTable(trace);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), rogue), scn.epsilon);
    }

    @Test
    public void IfTheTraceWasCorrectVRogueShadowMayDeployToSites() {
        var scn = GetScenario();
        var trace = scn.GetDSCard("trace");
        var rogue = scn.GetDSCard("rogue");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToHand(rogue);
        scn.MoveCardsToSideOfTable(trace);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(10);

        assertTrue(scn.DSDeployAvailable(rogue));
        scn.DSDeployCard(rogue);
        Block4DarkTestSupport.advanceUntil(scn, () -> scn.DSHasCardChoiceAvailable(site), 5);
        assertTrue(Block4DarkTestSupport.describe(scn), scn.DSHasCardChoiceAvailable(site));
    }

    @Test
    public void IfTheTraceWasCorrectVThrowGalensLightsaberHitsUpToHalfDestinyOfOpponentsLowAbilityCharacters() {
        var scn = GetScenario();
        var trace = scn.GetDSCard("trace");
        var galen = scn.GetDSCard("galen");
        var saber = scn.GetDSCard("saber");
        var luke = scn.GetLSCard("luke");
        var rebel1 = scn.GetLSCard("rebel1");
        var rebel2 = scn.GetLSCard("rebel2");
        var rebel3 = scn.GetLSCard("rebel3");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToSideOfTable(trace);
        scn.MoveCardsToLocation(site, galen, luke, rebel1, rebel2, rebel3);
        scn.AttachCardsTo(galen, saber);

        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(2);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertTrue(scn.DSCardActionAvailable(trace, "'Throw' Galen's Lightsaber"));
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(trace, "'Throw' Galen's Lightsaber");
        scn.PassAllResponses();
        assertEquals(Zone.USED_PILE, saber.getZone());
        assertTrue(scn.DSHasCardChoiceAvailable(rebel1));
        assertFalse(scn.DSHasCardChoiceAvailable(luke)); // ability 4
        scn.DSChooseCards(rebel1, rebel2);
        scn.PassAllResponses();

        assertTrue(rebel1.isHit() || rebel1.getZone() != Zone.AT_LOCATION);
        assertTrue(rebel2.isHit() || rebel2.getZone() != Zone.AT_LOCATION);
        assertFalse(rebel3.isHit());
    }

    @Test
    public void IfTheTraceWasCorrectVUseThreeForceToRelocateRogueShadowToBattlegroundSite() {
        var scn = GetScenario();
        var trace = scn.GetDSCard("trace");
        var rogue = scn.GetDSCard("rogue");
        var luke = scn.GetLSCard("luke");
        var dsSite = scn.GetDSStartingLocation();
        var lsSite = scn.GetDSCard("moseisley");

        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(lsSite);
        scn.MoveCardsToSideOfTable(trace);
        scn.MoveCardsToLocation(dsSite, rogue);
        scn.MoveCardsToLocation(lsSite, luke);

        scn.SkipToPhase(Phase.MOVE);
        scn.MoveCardsToTopOfOwnUsedPile(scn.GetDSFiller(1));
        scn.EnsureDSForcePile(6);
        int forceBefore = scn.GetDSForcePileCount();
        int handBefore = scn.GetDSHandCount();
        assertTrue(Block4DarkTestSupport.describe(scn), scn.DSCardActionAvailable(trace, "Relocate Rogue Shadow"));
        scn.DSUseCardAction(trace, "Relocate Rogue Shadow");
        scn.DSChooseCard(lsSite);
        assertTrue(Block4DarkTestSupport.describe(scn), Block4DarkTestSupport.advanceUntil(scn,
                () -> Block4DarkTestSupport.dsActionAvailable(scn, trace, "Take top card of Used Pile into hand"), 20));
        scn.DSUseCardAction(trace, "Take top card of Used Pile into hand");
        Block4DarkTestSupport.advanceUntil(scn, scn::AwaitingDSMovePhaseActions, 20);
        assertEquals(lsSite.getCardId(), scn.game().getModifiersQuerying().getLocationThatCardIsAt(scn.gameState(), rogue).getCardId());
        assertEquals(forceBefore - 3, scn.GetDSForcePileCount());
        assertEquals(handBefore + 1, scn.GetDSHandCount());
    }

    @Test
    public void IfTheTraceWasCorrectVRelocatesRogueShadowOnlyIfItHasNotMadeItsRegularMove() {
        var scn = GetScenario();
        var trace = scn.GetDSCard("trace");
        var rogue = scn.GetDSCard("rogue");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("moseisley"));
        scn.MoveCardsToSideOfTable(trace);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), rogue);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(trace, "Relocate Rogue Shadow");
        scn.DSChooseCard(scn.GetDSCard("moseisley"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSForcePileCount() >= 3);
        scn.LSPass();
        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertFalse(scn.DSCardActionAvailable(trace, "Relocate Rogue Shadow"));
    }

    @Test
    public void IfTheTraceWasCorrectVRogueShadowUsesHyperspeedAndLandsWithoutForceAfterTakingOff() {
        var scn = GetScenario();
        var rogue = scn.GetDSCard("rogue");
        scn.StartGame();
        for (String location : new String[]{"tatooine", "moseisley", "yavin", "jungle"}) scn.MoveLocationToTable(scn.GetDSCard(location));
        scn.MoveCardsToSideOfTable(scn.GetDSCard("trace"));
        scn.MoveCardsToLocation(scn.GetDSCard("moseisley"), rogue);
        scn.BoardAsPilot(rogue, scn.GetDSCard("pilot"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(rogue, "Take off");
        scn.DSChooseCard(scn.GetDSCard("tatooine"));
        while (!scn.GetCurrentDecision().getText().contains("Took ")) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(rogue, "Use hyperspeed and land");
        scn.DSChooseCard(scn.GetDSCard("jungle"));
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("jungle"), rogue.getAtLocation());
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("trace", "2240_40");
                    put("current", "1240_40");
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
    public void IfTheTraceWasCorrectIsTheSameCardWithTheOldText() {
        var scn = GetVersionScenario();
        LegacyVersionAsserts.assertVersionOf(scn.GetDSCard("current").getBlueprint(), scn.GetDSCard("trace").getBlueprint(),
                "Deploy on table. Instead of firing Galen's Lightsaber, may 'throw' it to Used Pile: draw destiny; choose up to half that number (round up) of opponent's ability < 3 characters present to be hit. Galen's Fighter may deploy to sites, moves for free (unless relocating), is immune to attrition < 4, and you may use 3 Force to relocate it to a battleground site (as a regular move during your move phase). If it just moved to a site opponent occupies, may take top card of Used Pile into hand (or if it just landed, any one card in Used Pile; reshuffle).",
                "1240_40", "", LocalDate.of(2009, 12, 7), LocalDate.of(2013, 4, 27));
    }
}
