package com.gempukku.swccgo.cards.set2210.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.GameUtils;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Original version of 1210_45 (Anything Goes only). */
public class Card_2210_045_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corvette", "1_140");
                }},
                new HashMap<>() {{
                    put("maneuver", "2210_45");
                    put("alderaan", "1_281");
                    put("scout", "1_305");
                }},
                10, 10,
                StartingSetup.LSStartingLocation("1_127"),
                StartingSetup.DSStartingLocation("2_143"),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ManeuverCheckStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("maneuver").getBlueprint();

        assertEquals("Maneuver Check", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_1);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ManeuverCheckDeploysOnTable() {
        var scn = GetScenario();
        var maneuver = scn.GetDSCard("maneuver");

        scn.StartGame();
        scn.MoveCardsToDSHand(maneuver);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(4);

        assertTrue(scn.DSCardPlayAvailable(maneuver));
        scn.DSPlayCard(maneuver);
        scn.PassAllResponses();

        assertInZone(Zone.SIDE_OF_TABLE, maneuver);
    }

    @Test
    public void ManeuverCheckTreatsATargetedSystemAsSubjugatedIfAlderaanIsBlownAway() {
        var scn = GetScenario();
        var maneuver = scn.GetDSCard("maneuver");
        var alderaan = scn.GetDSCard("alderaan");
        var tatooine = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(maneuver);
        scn.MoveLocationToTable(alderaan);
        scn.game().getModifiersQuerying().blownAway(alderaan);
        alderaan.setBlownAway(true);
        scn.SkipToDSTurn(Phase.CONTROL);

        assertTrue(scn.DSCardActionAvailable(maneuver, "Target a system as Subjugated"));
        scn.DSUseCardAction(maneuver, "Target a system as Subjugated");
        scn.DSChooseCard(tatooine);
        scn.PassAllResponses();

        assertEquals("Tatooine", scn.gameState().getSubjugatedPlanet());
    }

    @Test
    public void ManeuverCheckDoesNotSubjugateASystemIfOpponentHasACapitalStarshipThere() {
        var scn = GetScenario();
        var maneuver = scn.GetDSCard("maneuver");
        var alderaan = scn.GetDSCard("alderaan");
        var corvette = scn.GetLSCard("corvette");
        var tatooine = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(maneuver);
        scn.MoveLocationToTable(alderaan);
        scn.MoveCardsToLocation(tatooine, corvette);
        scn.game().getModifiersQuerying().blownAway(alderaan);
        alderaan.setBlownAway(true);
        scn.SkipToDSTurn(Phase.CONTROL);

        assertTrue(scn.DSCardActionAvailable(maneuver, "Target a system as Subjugated"));
        scn.DSUseCardAction(maneuver, "Target a system as Subjugated");
        scn.DSChooseCard(tatooine);
        scn.PassAllResponses();

        assertNull(scn.gameState().getSubjugatedPlanet());
    }

    @Test
    public void ManeuverCheckPreventsStarshipsFromMovingTheTurnTheyDeployToDeathStar() {
        var scn = GetScenario();
        var maneuver = scn.GetDSCard("maneuver");
        var scout = scn.GetDSCard("scout");
        var deathStar = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(maneuver);
        scn.MoveCardsToDSHand(scout);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(2);
        assertTrue(scn.DSCardPlayAvailable(scout));
        scn.DSPlayCard(scout);
        scn.DSChooseCard(deathStar);
        scn.PassAllResponses();
        assertAtLocation(deathStar, scout);

        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.game().getModifiersQuerying().mayNotMove(scn.gameState(), scout));
    }

    @Test
    public void ManeuverCheckSystemIsSubjugatedOnlyWhileOpponentHasNoCapitalStarshipThere() {
        var scn = GetScenario();
        var maneuver = scn.GetDSCard("maneuver");
        var alderaan = scn.GetDSCard("alderaan");
        var corvette = scn.GetLSCard("corvette");
        var tatooine = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(maneuver);
        scn.MoveLocationToTable(alderaan);
        scn.game().getModifiersQuerying().blownAway(alderaan);
        alderaan.setBlownAway(true);
        scn.MoveCardsToLSHand(corvette);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(maneuver, "Target a system as Subjugated");
        scn.DSChooseCard(tatooine);
        scn.PassAllResponses();
        assertEquals("Tatooine", scn.gameState().getSubjugatedPlanet());
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(maneuver, "Target a system as Subjugated"));

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        scn.LSDeployCard(corvette);
        scn.LSChooseCard(tatooine);
        scn.PassAllResponses();
        assertAtLocation(tatooine, corvette);
        assertNull(scn.gameState().getSubjugatedPlanet());
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("version", "2210_45");
                    put("current", "1210_45");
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
    public void ManeuverCheckVersionHasItsTextAndVersionInfo() {
        var scn = GetVersionScenario();
        var card = scn.GetDSCard("version").getBlueprint();
        var current = scn.GetDSCard("current").getBlueprint();

        assertEquals(current.getTitle(), card.getTitle());
        assertEquals(current.getUniqueness(), card.getUniqueness());
        assertEquals(current.getSide(), card.getSide());
        assertEquals(current.hasVirtualSuffix(), card.hasVirtualSuffix());
        assertEquals(current.getCardTypes(), card.getCardTypes());
        for (Icon icon : Icon.values())
            assertEquals(current.getIconCount(icon), card.getIconCount(icon));
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertTrue(card.isLegacy());
        assertEquals("Deploy on table. Starships may not move the turn they are deployed (or carried) to Death Star. Once per game, if Alderaan 'blown away,' may target a system. Unless opponent has a capital (or [Episode I]) starship there, Objectives treat target as a Subjugated planet. (Immune to Alter.)",
                card.getGameText());
        assertEquals(current.getGameText(), card.getGameText()); // the Master List (2013-04-27, the current text) repeats it (batch R8)
        var version = card.getLegacyVersion();
        assertEquals("1210_45", version.currentPrintingId());
        assertEquals("", version.label());
        assertEquals(LocalDate.of(2009, 12, 7), version.printedOn());
        assertEquals(LocalDate.of(2012, 7, 21), version.supersededOn());
        assertEquals(GameUtils.getFullName(current), GameUtils.getFullName(card));
    }

    @Test
    public void ManeuverCheckVersionIsTheSameUniqueCardAsTheCurrentPrinting() {
        for (boolean currentOnTable : java.util.List.of(true, false)) {
            for (boolean otherOut : java.util.List.of(false, true)) {
                var scn = GetVersionScenario();
                var onTable = scn.GetDSCard(currentOnTable ? "current" : "version");
                var inHand = scn.GetDSCard(currentOnTable ? "version" : "current");
                scn.StartGame();

                if (otherOut)
                    scn.MoveCardsToDSSideOfTable(onTable);
                scn.MoveCardsToDSHand(inHand);
                scn.SkipToDSTurn(Phase.DEPLOY);
                scn.EnsureDSForcePile(8);
                assertEquals(!otherOut, scn.DSCardPlayAvailable(inHand));
            }
        }
    }
}
