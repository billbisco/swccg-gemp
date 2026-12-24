package com.gempukku.swccgo.cards.set2210.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original version of 1210_127 (Anything Goes only). */
public class Card_2210_127_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("icbhg", "2210_127");
                    put("obi", "1_21");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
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
    public void ICantBelieveHesGoneStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("icbhg").getBlueprint();

        assertEquals("I Can't Believe He's Gone", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_1);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ICantBelieveHesGoneDeploysWhenObiWanIsOutOfPlay() {
        var scn = GetScenario();
        var icbhg = scn.GetLSCard("icbhg");
        var obi = scn.GetLSCard("obi");

        scn.StartGame();
        scn.MoveCardsToLSHand(icbhg);
        scn.MoveOutOfPlay(obi);
        scn.SkipToLSTurn(Phase.DEPLOY);

        int force = scn.GetLSForcePileCount();
        assertTrue(scn.LSCardPlayAvailable(icbhg));
        scn.LSPlayCard(icbhg);
        scn.PassAllResponses();

        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertInZone(Zone.SIDE_OF_TABLE, icbhg);
        assertEquals(Zone.OUT_OF_PLAY, obi.getZone());
    }

    @Test
    public void ICantBelieveHesGoneDoesNotDeployWhenObiWanIsInPlay() {
        var scn = GetScenario();
        var icbhg = scn.GetLSCard("icbhg");

        scn.StartGame();
        scn.MoveCardsToLSHand(icbhg);
        scn.SkipToLSTurn(Phase.DEPLOY);

        assertFalse(scn.LSCardPlayAvailable(icbhg));
        assertEquals(Zone.HAND, icbhg.getZone());
    }

    @Test
    public void ICantBelieveHesGoneAddsFiveTotalPowerOncePerBattle() {
        var scn = GetScenario();
        var icbhg = scn.GetLSCard("icbhg");
        var obi = scn.GetLSCard("obi");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveOutOfPlay(obi);
        scn.MoveCardsToLSSideOfTable(icbhg);
        scn.MoveCardsToLocation(site, luke, trooper);
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.BATTLE);
        assertTrue(scn.AwaitingLSBattlePhaseActions());
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertTrue(scn.LSCardActionAvailable(icbhg, "Add 5"));
        scn.LSUseCardAction(icbhg, "Add 5");
        scn.PassForceUseResponses();
        scn.PassAllResponses();
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(icbhg, "Add 5"));
        scn.PassWeaponsSegmentActions();
        scn.SkipBattleDestinyDraws(false);

        assertEquals(scn.GetPower(luke) + 5, scn.GetLSTotalPower());
    }

    @Test
    public void ICantBelieveHesGoneActivatesOneWhenLukeIsACaptive() {
        var scn = GetScenario();
        var icbhg = scn.GetLSCard("icbhg");
        var obi = scn.GetLSCard("obi");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveOutOfPlay(obi);
        scn.MoveCardsToLSSideOfTable(icbhg);
        scn.MoveCardsToLocation(site, luke, trooper);
        scn.CaptureCardWith(trooper, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        int forceBefore = scn.GetLSForcePileCount();
        assertTrue(scn.LSCardActionAvailable(icbhg, "Activate 1"));
        scn.LSUseCardAction(icbhg, "Activate 1");
        scn.PassAllResponses();

        assertEquals(forceBefore + 1, scn.GetLSForcePileCount());
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("version", "2210_127");
                    put("current", "1210_127");
                    put("obi1", "1_21");
                    put("obi2", "1210_107");
                }},
                new HashMap<>() {{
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
    public void ICantBelieveHesGoneVersionHasItsTextAndVersionInfo() {
        var scn = GetVersionScenario();
        var card = scn.GetLSCard("version").getBlueprint();
        var current = scn.GetLSCard("current").getBlueprint();

        assertEquals(current.getTitle(), card.getTitle());
        assertEquals(current.getUniqueness(), card.getUniqueness());
        assertEquals(current.getSide(), card.getSide());
        assertEquals(current.hasVirtualSuffix(), card.hasVirtualSuffix());
        assertEquals(current.getCardTypes(), card.getCardTypes());
        for (Icon icon : Icon.values())
            assertEquals(current.getIconCount(icon), card.getIconCount(icon));
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertTrue(card.isLegacy());
        assertEquals("If Obi-Wan is out of play (and not on table), use 1 Force to deploy on table. During battle, may use 1 Force to add 5 to your total power there for remainder of turn. Once per turn, if Luke a captive, may activate 1 Force. (Immune to Control.)",
                card.getGameText());
        // The current card (Master List, 2013) repeats these words (Bill 2026-11-11).
        assertEquals(current.getGameText(), card.getGameText());
        var version = card.getLegacyVersion();
        assertEquals("1210_127", version.currentPrintingId());
        assertEquals("", version.label());
        assertEquals(LocalDate.of(2009, 12, 7), version.printedOn());
        assertEquals(LocalDate.of(2012, 7, 21), version.supersededOn());
        assertEquals(GameUtils.getFullName(current), GameUtils.getFullName(card));
    }

    @Test
    public void ICantBelieveHesGoneOriginalMayNotDeployWhileAnotherObiWanIsOnTable() {
        //test1: one Obi-Wan out of play, another on table: the original may not deploy, the current card may
        //test2: no Obi-Wan on table: both may deploy
        for (boolean otherOnTable : java.util.List.of(true, false)) {
            var scn = GetVersionScenario();
            var version = scn.GetLSCard("version");
            var current = scn.GetLSCard("current");
            scn.StartGame();
            scn.MoveOutOfPlay(scn.GetLSCard("obi1"));
            if (otherOnTable)
                scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obi2"));
            scn.MoveCardsToLSHand(version, current);
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.EnsureLSForcePile(4);
            assertEquals(!otherOnTable, scn.LSCardPlayAvailable(version));
            assertEquals("current (Master List) has the same condition", !otherOnTable, scn.LSCardPlayAvailable(current));
        }
    }

    @Test
    public void ICantBelieveHesGoneVersionIsTheSameUniqueCardAsTheCurrentPrinting() {
        for (boolean currentOnTable : java.util.List.of(true, false)) {
            for (boolean otherOut : java.util.List.of(false, true)) {
                var scn = GetVersionScenario();
                var onTable = scn.GetLSCard(currentOnTable ? "current" : "version");
                var inHand = scn.GetLSCard(currentOnTable ? "version" : "current");
                scn.StartGame();
                scn.MoveOutOfPlay(scn.GetLSCard("obi1"));
                if (otherOut)
                    scn.MoveCardsToLSSideOfTable(onTable);
                scn.MoveCardsToLSHand(inHand);
                scn.SkipToLSTurn(Phase.DEPLOY);
                scn.EnsureLSForcePile(4);
                assertEquals(!otherOut, scn.LSCardPlayAvailable(inHand));
            }
        }
    }
}
