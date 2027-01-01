package com.gempukku.swccgo.cards.set2220.dark;

import com.gempukku.swccgo.common.CardSubtype;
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
import com.gempukku.swccgo.logic.GameUtils;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** I'm Sorry: PC-E1 (card list, 2012) version of 1220_36. */
public class Card_2220_1036_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("imsorry", "2220_1036");
                    put("refinery", "7_216");
                    put("clouds1", "5_174");
                    put("clouds2", "5_174");
                    put("bespin", "5_164");
                    put("tie1", "1_304");
                    put("tie2", "1_304");
                    put("obsidian", "5_176");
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
    public void ImSorryStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("imsorry").getBlueprint();

        assertEquals("I'm Sorry", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ImSorryDeploysOnTable() {
        var scn = GetScenario();
        var imsorry = scn.GetDSCard("imsorry");

        scn.StartGame();
        scn.MoveCardsToDSHand(imsorry);
        scn.SkipToDSTurn(Phase.DEPLOY);

        assertTrue(scn.DSDeployAvailable(imsorry));
        scn.DSDeployCard(imsorry);
        scn.PassAllResponses();

        assertInZone(Zone.SIDE_OF_TABLE, imsorry);
    }

    @Test
    public void ImSorryDeploysFloatingRefineryFromReserveOncePerPhase() {
        var scn = GetScenario();
        var imsorry = scn.GetDSCard("imsorry");
        var refinery = scn.GetDSCard("refinery");
        var clouds1 = scn.GetDSCard("clouds1");
        var bespin = scn.GetDSCard("bespin");
        var obsidian = scn.GetDSCard("obsidian");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(clouds1);
        scn.MoveCardsToDSSideOfTable(imsorry);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(refinery, obsidian);

        assertTrue(scn.DSCardActionAvailable(imsorry, "Floating Refinery"));
        scn.DSUseCardAction(imsorry, "Floating Refinery");
        assertTrue(scn.DSDecisionAvailable("Choose card"));
        scn.DSChooseCard(refinery);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(clouds1, refinery));
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(imsorry, "Floating Refinery"));
        assertFalse(scn.DSCardActionAvailable(imsorry, "cloud sector"));
        assertFalse(scn.DSCardActionAvailable(imsorry, "Obsidian squadron TIE"));
    }

    @Test
    public void ImSorrySuspendsFloatingRefineryOnOpponentsTurn() {
        var scn = GetScenario();
        var imsorry = scn.GetDSCard("imsorry");
        var refinery = scn.GetDSCard("refinery");
        var clouds1 = scn.GetDSCard("clouds1");
        var bespin = scn.GetDSCard("bespin");

        scn.StartGame();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(clouds1);
        scn.MoveCardsToDSSideOfTable(imsorry);
        scn.AttachCardsTo(clouds1, refinery);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(refinery.isSuspended());
        scn.SkipToDSTurn(Phase.ACTIVATE);
        assertFalse(refinery.isSuspended());
    }

    @Test
    public void ImSorryDeploysCloudSectorToBespinFromReserve() {
        var scn = GetScenario();
        var imsorry = scn.GetDSCard("imsorry");
        var clouds2 = scn.GetDSCard("clouds2");
        var bespin = scn.GetDSCard("bespin");

        var clouds1 = scn.GetDSCard("clouds1");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToDSSideOfTable(imsorry);
        scn.MoveOutOfPlay(clouds1);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(clouds2);

        assertTrue(scn.DSCardActionAvailable(imsorry, "cloud sector"));
        scn.DSUseCardAction(imsorry, "cloud sector");
        scn.PassAllResponses();
        assertTrue(scn.DSDecisionAvailable("Reserve Deck"));
        assertTrue(scn.DSHasCardChoiceAvailable(clouds2));
        scn.DSChooseCard(clouds2);
        scn.PassAllResponses();

        assertEquals(Zone.LOCATIONS, clouds2.getZone());
        assertEquals("Bespin", clouds2.getPartOfSystem());
    }

    @Test
    public void ImSorryDeploysObsidianSquadronTIEFromReserve() {
        var scn = GetScenario();
        var imsorry = scn.GetDSCard("imsorry");
        var obsidian = scn.GetDSCard("obsidian");
        var clouds1 = scn.GetDSCard("clouds1");
        var bespin = scn.GetDSCard("bespin");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(clouds1);
        scn.MoveCardsToDSSideOfTable(imsorry);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(obsidian);

        assertTrue(scn.DSCardActionAvailable(imsorry, "Obsidian squadron TIE"));
        scn.DSUseCardAction(imsorry, "Obsidian squadron TIE");
        assertTrue(scn.DSHasCardChoiceAvailable(obsidian));
        scn.DSChooseCard(obsidian);
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoiceAvailable(clouds1));
        scn.DSChooseCard(clouds1);
        scn.PassAllResponses();

        assertAtLocation(clouds1, obsidian);
    }

    @Test
    public void ImSorryMakesOpponentLoseOneForceWhenControllingTwoCloudSectorsWithTies() {
        var scn = GetScenario();
        var imsorry = scn.GetDSCard("imsorry");
        var clouds1 = scn.GetDSCard("clouds1");
        var clouds2 = scn.GetDSCard("clouds2");
        var bespin = scn.GetDSCard("bespin");
        var tie1 = scn.GetDSCard("tie1");
        var tie2 = scn.GetDSCard("tie2");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToDSHand(clouds1, clouds2);
        scn.MoveCardsToDSSideOfTable(imsorry);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPlayCard(clouds1);
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSPlayCard(clouds2);
        scn.DSChoose("Left");
        scn.PassAllResponses();
        scn.MoveCardsToLocation(clouds1, tie1);
        scn.MoveCardsToLocation(clouds2, tie2);
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertTrue(scn.DSCardActionAvailable(imsorry, "Make opponent lose"));
        int lsForceBefore = scn.GetLSForcePileCount();
        scn.DSUseCardAction(imsorry, "Make opponent lose");
        scn.PassAllResponses();
        assertTrue(scn.LSDecisionAvailable("Choose Force to lose"));
        scn.LSChooseCard(scn.GetTopOfLSForcePile());
        scn.PassAllResponses();

        assertEquals(lsForceBefore - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void ImSorryRequiresOpponentLoseOneForceAtEndOfTurnIfNotUsed() {
        var scn = GetScenario();
        var imsorry = scn.GetDSCard("imsorry");
        var clouds1 = scn.GetDSCard("clouds1");
        var clouds2 = scn.GetDSCard("clouds2");
        var bespin = scn.GetDSCard("bespin");
        var tie1 = scn.GetDSCard("tie1");
        var tie2 = scn.GetDSCard("tie2");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToDSHand(clouds1, clouds2);
        scn.MoveCardsToDSSideOfTable(imsorry);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPlayCard(clouds1);
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSPlayCard(clouds2);
        scn.DSChoose("Left");
        scn.PassAllResponses();
        scn.MoveCardsToLocation(clouds1, tie1);
        scn.MoveCardsToLocation(clouds2, tie2);
        scn.LSPass();
        scn.SkipToPhase(Phase.DRAW);

        int lsForceBefore = scn.GetLSForcePileCount();
        scn.DSPass();
        scn.LSPass();
        scn.PassResponses("RECIRCULATED");
        scn.PassResponses("RECIRCULATED");
        scn.PassAllResponses();
        assertTrue(scn.LSDecisionAvailable("Choose Force to lose"));
        scn.LSChooseCard(scn.GetTopOfLSForcePile());
        scn.PassAllResponses();

        assertEquals(lsForceBefore - 1, scn.GetLSForcePileCount());
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{

                }},
                new HashMap<>() {{
                    put("clouds", "5_174");
                    put("cloudcity", "5_165");
                    put("bespin", "5_164");
                    put("version", "2220_1036");
                    put("current", "1220_36");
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
    public void ImSorryVersionHasTheOldTextAndVersionInfo() {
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
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertTrue(card.isLegacy());
        assertEquals("Deploy on table. Floating Refinery is suspended on opponent's turn. During your deploy phase, may deploy one Floating Refinery, a non-unique cloud sector, or an Obsidian squadron TIE from Reserve Deck; reshuffle. During your turn, if you control two cloud sectors with TIEs, opponent loses 1 Force. (Immune to Alter.)",
                card.getGameText());
        var version = card.getLegacyVersion();
        assertEquals("1220_36", version.currentPrintingId());
        assertEquals("PC-E1", version.label());
        assertEquals(LocalDate.of(2012, 7, 21), version.printedOn());
        assertEquals(LocalDate.of(2013, 2, 25), version.supersededOn());
        assertEquals(GameUtils.getFullName(current) + " [PC-E1]", GameUtils.getFullName(card));
    }

    @Test
    public void ImSorryVersionIsTheSameUniqueCardAsTheCurrentPrinting() {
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
                scn.EnsureDSForcePile(5);
                assertEquals(!otherOut, scn.DSCardPlayAvailable(inHand));
            }
        }
    }

    private static boolean selectable(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl card) {
        int i = scn.DSGetBPChoices().indexOf(card.getBlueprintId(true));
        return i >= 0 && Boolean.parseBoolean(scn.DSGetADParamAsList("selectable").get(i));
    }
    @Test
    public void ImSorryDeploysOnlyANonUniqueCloudSector() {
        var scn = GetVersionScenario();
        var imsorry = scn.GetDSCard("version");
        var clouds = scn.GetDSCard("clouds");
        var cloudcity = scn.GetDSCard("cloudcity");
        var bespin = scn.GetDSCard("bespin");

        //test1: the unique Bespin: Cloud City (a cloud sector the current card may deploy) is not a choice
        //test2: non-unique Clouds is
        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToDSSideOfTable(imsorry);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(clouds, cloudcity);
        assertTrue(scn.DSCardActionAvailable(imsorry, "cloud sector"));
        scn.DSUseCardAction(imsorry, "cloud sector");
        scn.PassAllResponses();
        assertFalse(selectable(scn, cloudcity)); //test1
        assertTrue(selectable(scn, clouds)); //test2
        scn.DSChooseCard(clouds);
        scn.PassAllResponses();
        assertEquals(Zone.LOCATIONS, clouds.getZone());
    }
}
